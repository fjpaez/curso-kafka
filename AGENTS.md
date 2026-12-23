# AGENTS.md

Instrucciones para agentes de IA que trabajen en este repositorio.

## Resumen

Proyecto base de curso para probar **producer** y **consumer** de Kafka con
**Java 25 + Gradle**, sin frameworks (solo `kafka-clients`).

- Coordenadas: `com.knowmadmood.kafka:curso-kafka:1.0.0`
- Paquete base: `com.knowmadmood.kafka`
- Topic por defecto: `curso-kafka-topic` (3 particiones, replicación 1)

## Stack

| Componente      | Versión |
| --------------- | ------- |
| Java            | 25 (toolchain de Gradle) |
| Gradle          | 9.7.1 (wrapper incluido) |
| kafka-clients   | 4.4.0 |
| SLF4J           | 2.0.20 (`slf4j-simple` en runtime) |
| Kafka local     | `localhost:9092` |

## Estructura

```
src/main/java/com/knowmadmood/kafka/
├── ProducerApp.java              # envía N mensajes al topic
├── OrderedProducerApp.java       # envía con clave alterna (orden por partición)
├── ConsumerApp.java              # consume hasta Ctrl+C y hace commitSync
├── AssignSeekConsumerApp.java    # assign + seek a partición/offset fijos
├── MultithreadConsumerApp.java   # N hilos, un KafkaConsumer por hilo
├── callbacks/
│   ├── CallbackProducerApp.java       # callback con clase anónima
│   └── InnerCallbackProducerApp.java  # callback en clase aparte
├── transactional/
│   ├── TransactionalProducerApp.java  # transacción con commit/abort
│   └── TransactionalConsumerApp.java  # lee solo transacciones confirmadas
└── config/KafkaSettings.java     # configuración vía variables de entorno
src/main/resources/simplelogger.properties
```

## Comandos

Siempre desde la raíz del proyecto, en PowerShell:

```powershell
.\gradlew.bat build                      # compilar
.\gradlew.bat runProducer                # 10 mensajes de prueba
.\gradlew.bat runProducer --args="hola"  # mensaje concreto
.\gradlew.bat runOrderedProducer         # 10 mensajes con clave alterna
.\gradlew.bat runOrderedProducer --args="uno dos tres"  # un mensaje por argumento
.\gradlew.bat runConsumer                # consumir (Ctrl+C para parar)
.\gradlew.bat runAssignSeekConsumer      # consumir partición 2 desde offset 88 (Ctrl+C para parar)
.\gradlew.bat runMultithreadConsumer     # consumir con 3 hilos (Ctrl+C para parar)
.\gradlew.bat runMultithreadConsumer --args="5"  # con 5 hilos
.\gradlew.bat runCallbackProducer        # callback con clase anónima
.\gradlew.bat runInnerCallbackProducer   # callback en clase aparte
.\gradlew.bat runTransactionalProducer   # envía una transacción
.\gradlew.bat runTransactionalConsumer   # solo transacciones confirmadas
.\gradlew.bat clean build installDist    # distribución en build/install/curso-kafka
```

No hay tests todavía: `gradle test` no ejecuta nada.

## Configuración

- `gradle.properties` define `org.gradle.java.installations.paths` con la ruta del
  JDK 25 local (`C:/Program Files/Amazon Corretto/jdk25.0.5_1`). Si esa ruta no
  existe, el plugin de Foojay en `settings.gradle` descarga el JDK automáticamente.
- `settings.gradle` usa `dependencyResolutionManagement` con
  `RepositoriesMode.PREFER_SETTINGS` y `mavenCentral()`. Es deliberado: el
  `init.gradle` global de Gradle apunta al mirror corporativo `nxs.mutua.es`,
  inaccesible fuera de la red de la empresa. Si se elimina ese bloque hay que
  volver a declarar `repositories { mavenCentral() }` en `build.gradle`.
- `KafkaSettings` lee variables de entorno:
  `KAFKA_BOOTSTRAP_SERVERS` (por defecto `localhost:9092`),
  `KAFKA_TOPIC` (`curso-kafka-topic`), `KAFKA_GROUP_ID` (`curso-kafka-group`) y
  `KAFKA_CONSUMER_THREADS` (`3`, hilos del consumidor multihilo) y
  `PRODUCER_TRANSACTIONAL_ID` (`curso-kafka-transactional-id`).

## Convenciones

- Código, comentarios, logs y documentación en **español**.
- Usar SLF4J (`LoggerFactory.getLogger(...)`), nunca `System.out` para logs.
- Cerrar los clientes Kafka con try-with-resources o en `finally`; el consumidor
  usa shutdown hook + `wakeup()` + `commitSync()`.
- Clases de utilidad `final` con constructor privado.
- No añadir Spring, Quarkus ni otros frameworks salvo que se pida: el objetivo
  del curso es `kafka-clients` puro.

## Notas y trampas

- El contenedor `kafka` que corre en el puerto 9092 es de **otro proyecto**:
  no detenerlo, borrarlo ni renombrarlo. Este proyecto lo usa solo como broker.
- El `docker-compose.yml` del repo levanta un contenedor `kafka-curso`, pero
  chocaría con el puerto 9092 si el otro broker está levantado. Úsalo solo si
  no hay ningún Kafka en ese puerto.
- En Windows, `java.exe` escribe el aviso `JAVA_TOOL_OPTIONS` por stderr;
  PowerShell puede mostrar "Exit code: 1" aunque el comando haya funcionado.
  Comprobar siempre la salida real.
- `AssignSeekConsumerApp` usa `assign(...)` + `seek(...)` con la partición 2 y el
  offset 88 fijados en el código: no participa del reparto de particiones del grupo
  (no hay rebalanceo) y, si no hay mensajes tras ese offset, se queda esperando.
- El consumer-group `curso-kafka-group` guarda offsets. Para releer desde el
  principio:
  ```powershell
  docker exec kafka kafka-consumer-groups --bootstrap-server localhost:9092 `
    --group curso-kafka-group --reset-offsets --to-earliest `
    --topic curso-kafka-topic --execute
  ```
  Requiere que el consumidor esté parado.

## Checklist antes de dar un cambio por terminado

1. `.\gradlew.bat build` termina en `BUILD SUCCESSFUL`.
2. Probar productor y consumidor contra `localhost:9092`.
3. Actualizar `README.md` si cambian comandos, variables o estructura.
