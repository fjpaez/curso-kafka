package com.knowmadmood.kafka.transactional;

import java.util.Properties;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.KafkaException;
import org.apache.kafka.common.errors.AuthorizationException;
import org.apache.kafka.common.errors.OutOfOrderSequenceException;
import org.apache.kafka.common.errors.ProducerFencedException;
import org.apache.kafka.common.serialization.StringSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.knowmadmood.kafka.config.KafkaSettings;

/**
 * Productor transaccional de ejemplo.
 *
 * Envía N mensajes dentro de una única transacción: o se confirman todos
 * (commitTransaction) o ninguno (abortTransaction). El transactional.id debe
 * ser estable y único por instancia de productor: dos instancias vivas con el
 * mismo id se expulsan entre sí (fencing).
 *
 * Uso:
 *   ./gradlew runTransactionalProducer                 -> 10 mensajes
 *   ./gradlew runTransactionalProducer --args="hola"   -> un mensaje concreto
 */
public final class TransactionalProducerApp {

    private static final Logger log = LoggerFactory.getLogger(TransactionalProducerApp.class);

    public static void main(String[] args) {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, KafkaSettings.BOOTSTRAP_SERVERS);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        props.put(ProducerConfig.LINGER_MS_CONFIG, 10);
        props.put(ProducerConfig.TRANSACTIONAL_ID_CONFIG, KafkaSettings.PRODUCER_TRANSACTIONAL_ID);

        int total = args.length > 0 ? args.length : 10;

        try (Producer<String, String> producer = new KafkaProducer<>(props)) {
            producer.initTransactions();
            try {
                producer.beginTransaction();
                for (int i = 0; i < total; i++) {
                    String key = "key-" + i;
                    String value = args.length > 0 ? args[i] : "mensaje-" + i;

                    ProducerRecord<String, String> record =
                            new ProducerRecord<>(KafkaSettings.TOPIC, key, value);

                    // El callback solo registra el resultado: se ejecuta en el hilo
                    // de I/O y no debe bloquear ni operar sobre la transacción.
                    producer.send(record, (metadata, error) -> {
                        if (error != null) {
                            log.error("Error enviando mensaje", error);
                        } else {
                            log.info("Enviado a topic={} partition={} offset={}",
                                    metadata.topic(), metadata.partition(), metadata.offset());
                        }
                    });
                }
                producer.commitTransaction();
                log.info("Transacción confirmada con {} mensajes", total);
            } catch (ProducerFencedException | OutOfOrderSequenceException
                    | AuthorizationException e) {
                // Errores fatales: el productor no puede recuperarse.
                log.error("Error fatal en la transacción; cerrando el productor", e);
                throw e;
            } catch (KafkaException e) {
                log.error("Error en la transacción, abortando", e);
                producer.abortTransaction();
            }
        }

        log.info("Productor transaccional cerrado. Topic: {}", KafkaSettings.TOPIC);
    }
}
