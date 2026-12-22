package com.knowmadmood.kafka;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRebalanceListener;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.knowmadmood.kafka.config.KafkaSettings;

/**
 * Consumidor multihilo de ejemplo. Se detiene con Ctrl+C.
 *
 * KafkaConsumer no es thread-safe: cada hilo crea su propio consumidor.
 * Todos comparten el mismo group.id, así que Kafka reparte las particiones
 * del topic entre ellos (una partición solo la consume un hilo del grupo).
 *
 * Uso:
 *   ./gradlew runMultithreadConsumer          -> 3 hilos (por defecto)
 *   ./gradlew runMultithreadConsumer --args="5"
 *   KAFKA_CONSUMER_THREADS=5 ./gradlew runMultithreadConsumer
 */
public final class MultithreadConsumerApp {

    private static final Logger log = LoggerFactory.getLogger(MultithreadConsumerApp.class);
    private static final Duration POLL_TIMEOUT = Duration.ofMillis(1000);

    public static void main(String[] args) {
        int threads = args.length > 0
                ? Integer.parseInt(args[0])
                : KafkaSettings.CONSUMER_THREADS;
        if (threads < 1) {
            throw new IllegalArgumentException("El número de hilos debe ser al menos 1: " + threads);
        }

        AtomicBoolean running = new AtomicBoolean(true);
        Set<Consumer<String, String>> consumers = ConcurrentHashMap.newKeySet();
        ExecutorService executor = Executors.newFixedThreadPool(threads);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("Parada solicitada, despertando consumidores...");
            running.set(false);
            consumers.forEach(Consumer::wakeup);
            executor.shutdown();
            try {
                if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                    log.warn("Algunos consumidores no terminaron a tiempo");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }));

        log.info("Arrancando {} hilos consumidores sobre topic={} group={}",
                threads, KafkaSettings.TOPIC, KafkaSettings.GROUP_ID);

        for (int i = 1; i <= threads; i++) {
            int threadId = i;
            executor.execute(() -> consume(threadId, running, consumers));
        }

        executor.shutdown();
        try {
            executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            executor.shutdownNow();
        }

        log.info("Todos los consumidores han terminado");
    }

    private static void consume(int threadId, AtomicBoolean running,
            Set<Consumer<String, String>> consumers) {
        Consumer<String, String> consumer = new KafkaConsumer<>(
                consumerProperties("multithread-consumer-" + threadId));
        consumers.add(consumer);

        try (consumer) {
            consumer.subscribe(List.of(KafkaSettings.TOPIC), new RebalanceLogger(threadId));
            log.info("[hilo {}] Suscrito, esperando particiones...", threadId);

            while (running.get()) {
                ConsumerRecords<String, String> records = consumer.poll(POLL_TIMEOUT);
                for (ConsumerRecord<String, String> record : records) {
                    log.info("[hilo {}] Recibido key={} value={} partition={} offset={}",
                            threadId, record.key(), record.value(),
                            record.partition(), record.offset());
                }
                if (!records.isEmpty()) {
                    // Commit manual: solo se confirma lo que ya se ha procesado.
                    consumer.commitSync();
                    log.info("[hilo {}] Commit de {} registros", threadId, records.count());
                }
            }
        } catch (WakeupException e) {
            if (running.get()) {
                log.error("[hilo {}] Wakeup inesperado", threadId, e);
            }
        } catch (RuntimeException e) {
            log.error("[hilo {}] Error inesperado en el consumidor", threadId, e);
        } finally {
            consumers.remove(consumer);
            log.info("[hilo {}] Consumidor cerrado", threadId);
        }
    }

    private static Properties consumerProperties(String clientId) {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KafkaSettings.BOOTSTRAP_SERVERS);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, KafkaSettings.GROUP_ID);
        props.put(ConsumerConfig.CLIENT_ID_CONFIG, clientId);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        return props;
    }

    /**
     * Muestra qué particiones recibe cada hilo en cada rebalanceo.
     */
    private static final class RebalanceLogger implements ConsumerRebalanceListener {

        private final int threadId;

        private RebalanceLogger(int threadId) {
            this.threadId = threadId;
        }

        @Override
        public void onPartitionsRevoked(Collection<TopicPartition> partitions) {
            log.info("[hilo {}] Particiones revocadas: {}", threadId, partitions);
        }

        @Override
        public void onPartitionsAssigned(Collection<TopicPartition> partitions) {
            log.info("[hilo {}] Particiones asignadas: {}", threadId, partitions);
        }
    }
}
