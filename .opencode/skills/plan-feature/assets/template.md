# Plan: {{titulo_del_plan}}

<!--
Plantilla de la skill `plan-feature`.
Para crear un plan, copia esta estructura en `plans/<yyyyMMdd>-<num_issue>-<breve_descripcion>.md`,
sustituye cada `{{...}}`, elimina los comentarios y deja todas las casillas como `[ ]`.
Si una sección no aplica, escribe `_No aplica._` en lugar de borrarla.
-->

## Metadatos

<!--
Rellena todos los campos.
`fecha`: día de creación del plan (yyyy-MM-dd).
`issue`: `#<número>` y, si el usuario lo ha proporcionado, su enlace; o `Ninguno`.
`tipo`: `feature`, `bugfix`, `refactor` o `chore`.
`estado`: siempre `borrador` al crear el plan (después, `aprobado`, `en curso` o `completado`).
`estimacion`: suma de los minutos de las tareas, con el formato `<minutos> min (<número> tareas)`.
-->

| Campo      | Valor          |
| ---------- | -------------- |
| Fecha      | {{fecha}}      |
| Issue      | {{issue}}      |
| Tipo       | {{tipo}}       |
| Estado     | {{estado}}     |
| Estimación | {{estimacion}} |

## Objetivo

<!-- Qué se quiere conseguir y para qué, en dos o tres frases como máximo. Habla del resultado, no de la implementación. Si es un bug, indica el comportamiento que se debe recuperar. -->

{{objetivo}}

## Alcance de la implementación

<!-- Delimita el trabajo: qué entra y qué no. -->

### Incluye

<!-- Entregables concretos de este plan. Si no hay ninguno, escribe `_Ninguna._`. -->
- {{entregable}}

### Excluye

<!-- Lo que se ha detectado pero no se hace en este plan, y por qué. Si no hay nada, escribe `_Ninguna._`. -->
- {{excluido}}

## Contexto

<!-- Todo lo que hace falta para ejecutar el plan sin repetir la investigación. Incluye solo información comprobada y deja el resto para «Dudas abiertas». -->

### Archivos y código relevantes

<!-- Archivos que hay que leer, modificar o crear. Marca los nuevos con `(nuevo)` e indica la línea de lo importante. Si hay cambios sin commitear que afecten al plan, indícalo aquí también. -->
- `{{ruta}}`: {{por_que_es_relevante}}

<!-- Firmas, tipos o fragmentos de código que convenga tener a mano. Añade un bloque por fragmento y borra este si no hace falta. -->
```ts
{{fragmento}}
```

### Convenciones y restricciones

<!-- Reglas de `AGENTS.md` y de la documentación del proyecto que aplican a este plan. Si no aplica ninguna, escribe `_No aplica._`. -->
- {{convencion}}

### Cómo verificarlo

<!-- Comandos y comprobaciones manuales (por ejemplo, con `curl`) que confirman que el cambio funciona. -->
- {{verificacion}}

### Detalles del bug

<!-- Solo si `tipo` es `bugfix`. En cualquier otro caso sustituye la lista por `_No aplica._`. -->
- **Comportamiento actual:** {{comportamiento_actual}}
- **Comportamiento esperado:** {{comportamiento_esperado}}
- **Pasos para reproducir:**
  1. {{paso}}
- **Causa más probable:** {{causa}} (evidencia: `{{ruta:línea}}`)

## Tareas

<!--
Una tarea por línea, en orden de ejecución. Cada una debe poder completarse en 5-10 minutos,
empezar con un verbo e indicar dentro de la descripción los archivos que toca, entre acentos graves.
Deja al final las de verificación.
Formato: `- [ ] **T<n>.** <acción con sus archivos entre acentos graves> (≈<min> min)`
-->

- [ ] **T1.** {{tarea con sus archivos entre acentos graves}} (≈{{min}} min)

## Criterios de aceptación

<!--
Condiciones objetivas que permiten dar el plan por terminado. Cada una debe poder comprobarse
con un comando y su resultado esperado, o con una comprobación manual. Incluye la verificación mínima del proyecto.
-->

- [ ] **CA1.** {{criterio}}

## Decisiones y dudas abiertas

### Decisiones tomadas por el agente

<!--
Decisiones que has tomado por tu cuenta porque la petición no las especificaba.
Para cada una: qué se ha decidido, por qué y qué habría que cambiar si el usuario no está de acuerdo.
Si no hay ninguna, escribe `_Ninguna._`.
-->

1. **{{decision}}**: {{por_que}}. Si no estás de acuerdo, {{que_cambiar}}.

### Dudas abiertas

<!--
Preguntas que necesitan respuesta del usuario, ordenadas por impacto.
Numéralas (D1, D2...) para que pueda responder por número e indica tu recomendación cuando la tengas.
Si no hay ninguna, escribe `_Ninguna._`.
-->

- [ ] **D1.** {{pregunta}} (Recomendación: {{recomendacion}})
