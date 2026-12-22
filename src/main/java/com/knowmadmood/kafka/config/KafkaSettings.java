package com.knowmadmood.kafka.config;

/**
 * Configuración común del curso. Cada valor se puede sobrescribir con
 * variables de entorno sin tocar el código.
 */
public final class KafkaSettings {

    public static final String BOOTSTRAP_SERVERS =
            env("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092");
    public static final String TOPIC =
            env("KAFKA_TOPIC", "curso-kafka-topic");
    public static final String GROUP_ID =
            env("KAFKA_GROUP_ID", "curso-kafka-group");

    private KafkaSettings() {
    }

    private static String env(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
