package com.knowmadmood.kafka;

import java.util.Properties;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.knowmadmood.kafka.config.KafkaSettings;

/**
 * Productor que envía cada mensaje con una clave que alterna entre "key-2.1" y
 * "key-3.1".
 *
 * Kafka calcula la partición a partir de la clave, así que todos los mensajes con
 * la misma clave caen siempre en la misma partición y se consumen en el orden en
 * que se enviaron (el productor mantiene el orden por partición aunque los envíos
 * sean asíncronos). Es la forma de ver en el consumidor que el orden se respeta
 * por clave, no globalmente.
 *
 * Uso:
 *   ./gradlew runOrderedProducer                 -> envía 10 mensajes de prueba
 *   ./gradlew runOrderedProducer --args="a b c"  -> envía un mensaje por argumento
 */
public final class OrderedProducerApp {

    private static final Logger log = LoggerFactory.getLogger(OrderedProducerApp.class);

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
                String key = (i%2 == 0) ? "key-2.1" : "key-3.1";
                String value = args.length > 0 ? args[i] : "mensaje-" + i;

                ProducerRecord<String, String> record =
                        new ProducerRecord<>(KafkaSettings.TOPIC, key, value);

                producer.send(record, (metadata, error) -> {
                    if (error != null) {
                        log.error("Error enviando mensaje", error);
                    } else {
                        log.info("Enviado a topic={} partition={} offset={}",
                                metadata.topic(), metadata.partition(), metadata.offset());
                    }
                });
                //.get(); (sincrono) para esperar a que se complete el envío antes de continuar
            }
            producer.flush();
        }

        log.info("Productor cerrado. Topic: {}", KafkaSettings.TOPIC);
    }
}
