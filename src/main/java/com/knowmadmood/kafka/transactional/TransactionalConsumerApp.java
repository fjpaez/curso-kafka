package com.knowmadmood.kafka.transactional;

import java.time.Duration;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.knowmadmood.kafka.config.KafkaSettings;

/**
 * Consumidor de mensajes transaccionales. Se detiene con Ctrl+C.
 *
 * Usa isolation.level=read_committed: solo ve los registros de transacciones
 * confirmadas, nunca los abortados. No participa en la transacción del
 * productor; para exactly-once habría que confirmar los offsets dentro de una
 * transacción con sendOffsetsToTransaction.
 */
public final class TransactionalConsumerApp {

    private static final Logger log = LoggerFactory.getLogger(TransactionalConsumerApp.class);

    public static void main(String[] args) {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KafkaSettings.BOOTSTRAP_SERVERS);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, KafkaSettings.GROUP_ID);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        props.put(ConsumerConfig.ISOLATION_LEVEL_CONFIG, "read_committed");

        AtomicBoolean running = new AtomicBoolean(true);
        Consumer<String, String> consumer = new KafkaConsumer<>(props);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            running.set(false);
            consumer.wakeup();
        }));

        try {
            consumer.subscribe(List.of(KafkaSettings.TOPIC));
            log.info("Consumiendo topic={} group={} en {} (solo transacciones confirmadas)",
                    KafkaSettings.TOPIC, KafkaSettings.GROUP_ID, KafkaSettings.BOOTSTRAP_SERVERS);

            while (running.get()) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000));
                for (ConsumerRecord<String, String> record : records) {
                    log.info("Recibido key={} value={} partition={} offset={}",
                            record.key(), record.value(), record.partition(), record.offset());
                }
                if (!records.isEmpty()) {
                    consumer.commitSync();
                }
            }
        } catch (WakeupException e) {
            if (running.get()) {
                throw e;
            }
        } finally {
            consumer.close();
            log.info("Consumidor cerrado");
        }
    }
}
