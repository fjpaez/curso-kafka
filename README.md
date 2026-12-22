# curso-kafka

Proyecto base en **Java 25 + Gradle** para probar un **producer** y un **consumer** de Kafka
sin frameworks (solo `kafka-clients`). Incluye un consumidor de un solo hilo y otro multihilo.

- groupId: `com.knowmadmood.kafka`
- artifactId: `curso-kafka`
- version: `1.0.0`

## Requisitos

- **JDK 25**. `gradle.properties` apunta al JDK instalado en
  `C:/Program Files/Amazon Corretto/jdk25.0.5_1`. Si tu JDK está en otra ruta, ajústala
  (o borra esa línea y Gradle lo descargará automáticamente con el resolver de Foojay).
- **Kafka en `localhost:9092`**. En esta máquina ya hay un contenedor `kafka`
  (`confluentinc/cp-kafka`) corriendo y el proyecto lo usa directamente como broker.
  Si no hay ninguno levantado, puedes usar el `docker-compose.yml` incluido:
  `docker compose up -d` (levanta un contenedor llamado `kafka-curso`).
  Si el puerto 9092 ya está ocupado por otro broker, detén el otro o cambia el mapeo
  de puertos del compose.

## Estructura

```
curso-kafka/
├── build.gradle
├── settings.gradle
├── gradle.properties        # ruta del JDK 25
├── docker-compose.yml       # Kafka opcional (KRaft, un solo nodo)
├── src/main/java/com/knowmadmood/kafka/
│   ├── ProducerApp.java
│   ├── ConsumerApp.java
│   ├── MultithreadConsumerApp.java   # varios hilos, un consumidor por hilo
│   ├── callbacks/
│   │   ├── CallbackProducerApp.java        # callback con clase anónima
│   │   └── InnerCallbackProducerApp.java   # callback en clase aparte
│   ├── transactional/
│   │   ├── TransactionalProducerApp.java   # envía en una transacción
│   │   └── TransactionalConsumerApp.java   # solo lee transacciones confirmadas
│   └── config/KafkaSettings.java
└── src/main/resources/simplelogger.properties
```

## Uso

1. Compilar:

   ```powershell
   .\gradlew.bat build
   ```

2. Arrancar el consumidor (se queda escuchando; se detiene con `Ctrl+C`):

   ```powershell
   .\gradlew.bat runConsumer
   ```

3. En otra terminal, enviar mensajes con el productor:

   ```powershell
   # 10 mensajes de prueba
   .\gradlew.bat runProducer

   # o mensajes concretos
   .\gradlew.bat runProducer --args="hola kafka"
   ```

### Consumer multihilo

`MultithreadConsumerApp` arranca varios hilos y cada uno crea su propio `KafkaConsumer`
(`KafkaConsumer` no es thread-safe). Todos comparten `group.id`, así que Kafka reparte
las particiones del topic entre ellos:

```powershell
# 3 hilos (valor por defecto)
.\gradlew.bat runMultithreadConsumer

# número de hilos concreto
.\gradlew.bat runMultithreadConsumer --args="5"
```

Con 3 particiones, a partir del cuarto hilo algunos consumidores se quedan sin partición
asignada. El número de hilos también se puede fijar con `KAFKA_CONSUMER_THREADS`.

### Callbacks del productor

Dos formas de implementar `Callback`: con una clase anónima (`CallbackProducerApp`) o con
una clase aparte (`InnerCallbackProducerApp`). El callback se ejecuta en el hilo de I/O,
así que solo debe registrar el resultado, nunca bloquear.

```powershell
.\gradlew.bat runCallbackProducer        # clase anónima
.\gradlew.bat runInnerCallbackProducer   # clase aparte
```

### Productor y consumidor transaccionales

`TransactionalProducerApp` envía un lote de mensajes dentro de una única transacción
(commit o abort) y `TransactionalConsumerApp` los lee con `isolation.level=read_committed`,
de modo que nunca ve mensajes de transacciones abortadas:

```powershell
.\gradlew.bat runTransactionalProducer    # transacción con 10 mensajes
.\gradlew.bat runTransactionalConsumer    # solo transacciones confirmadas
```

El `transactional.id` debe ser único por instancia de productor: dos instancias vivas
con el mismo id se expulsan entre sí. Se configura con `PRODUCER_TRANSACTIONAL_ID`.

El consumer usa el grupo `curso-kafka-group` y `auto.offset.reset=earliest`, así que
la primera vez lee todo el topic. Si quieres volver a leer desde el principio:

```powershell
docker exec kafka kafka-consumer-groups --bootstrap-server localhost:9092 `
  --group curso-kafka-group --reset-offsets --to-earliest --topic curso-kafka-topic --execute
```

## Configuración

Valores por defecto en `KafkaSettings`, todos sobrescribibles por variable de entorno:

| Variable                  | Por defecto          |
| ------------------------- | -------------------- |
| `KAFKA_BOOTSTRAP_SERVERS`  | `localhost:9092`     |
| `KAFKA_TOPIC`             | `curso-kafka-topic`  |
| `KAFKA_GROUP_ID`          | `curso-kafka-group`  |
| `KAFKA_CONSUMER_THREADS`  | `3`                  |
| `PRODUCER_TRANSACTIONAL_ID` | `curso-kafka-transactional-id` |

Ejemplo:

```powershell
$env:KAFKA_TOPIC = "otro-topic"
.\gradlew.bat runConsumer
```

## Comandos útiles del broker

```powershell
# listar topics
docker exec kafka kafka-topics --bootstrap-server localhost:9092 --list

# ver mensajes en crudo
docker exec kafka kafka-console-consumer --bootstrap-server localhost:9092 `
  --topic curso-kafka-topic --from-beginning
```

## Nota sobre repositorios

`settings.gradle` fuerza la resolución directa contra **Maven Central** porque el
`init.gradle` global de Gradle apunta al mirror corporativo `nxs.mutua.es`, que solo
es accesible desde la red de la empresa. Si estás en esa red y quieres usar el mirror,
elimina el bloque `dependencyResolutionManagement` de `settings.gradle`.
