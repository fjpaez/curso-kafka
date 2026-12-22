package com.knowmadmood.kafka.callbacks;

import java.util.Properties;

import org.apache.kafka.clients.producer.Callback;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.knowmadmood.kafka.config.KafkaSettings;

/**
 * Productor de ejemplo.
 *
 * Uso:
 *   ./gradlew runProducer                 -> envía 10 mensajes de prueba
 *   ./gradlew runProducer --args="hola"   -> envía un mensaje con el texto indicado
 */
public final class CallbackProducerApp {

    private static final Logger log = LoggerFactory.getLogger(CallbackProducerApp.class);

    public static void main(String[] args) {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, KafkaSettings.BOOTSTRAP_SERVERS);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);

        int total = args.length > 0 ? args.length : 10;

        try (Producer<String, String> producer = new KafkaProducer<>(props)) {
            for (int i = 0; i < total; i++) {
                String key = "key-" + i;
                String value = args.length > 0 ? args[i] : "mensaje-" + i;

                ProducerRecord<String, String> record =
                        new ProducerRecord<>(KafkaSettings.TOPIC, key, value);

                producer.send(record, new Callback() {
                    @Override
                    public void onCompletion(org.apache.kafka.clients.producer.RecordMetadata metadata, Exception exception) {
                        if (exception != null) {
                            log.error("Error enviando mensaje", exception);
                        } else {
                            log.info("Enviado a topic={} partition={} offset={}",
                                    metadata.topic(), metadata.partition(), metadata.offset());
                        }
                    }
                });
            }
            producer.flush();
        }

        log.info("Productor cerrado. Topic: {}", KafkaSettings.TOPIC);
    }
}
