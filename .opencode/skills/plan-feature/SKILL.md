---
name: plan-feature
description: Planifica una tarea, funcionalidad, arreglo de bug o cambio antes de implementarlo. Analiza la petición y el código del proyecto y escribe un plan en `plans/<yyyyMMdd>-<num_issue>-<breve_descripcion>.md` con metadatos, objetivo, alcance, contexto, tareas de 5-10 minutos, criterios de aceptación, decisiones tomadas y dudas abiertas. Úsala cuando el usuario pida planificar o desglosar un trabajo (por ejemplo, «planifícame...» o «hazme un plan de...»).
---

# Plan Feature

Crea un plan de implementación para una petición (tarea, funcionalidad, arreglo de un bug, refactor...) y guárdalo como Markdown en `plans/`, en la raíz del proyecto.

**Solo planifica**: no modifiques código, no ejecutes las tareas y no hagas commits. Al terminar, avisa en el canal `curso-oc2` de Slack de que el plan ya se puede revisar (paso 6).

Todos los planes siguen la plantilla `assets/template.md`: las mismas secciones, en el mismo orden y con los mismos campos de metadatos.

## Flujo

Sigue estos pasos en orden.

### 1. Entender la petición

Saca de la petición del usuario tres datos:

- **Tipo**: `feature` (funcionalidad nueva o mejora), `bugfix`, `refactor` o `chore`.
- **Número de issue**: el identificador del issue, sin `#`. Acepta cualquier forma (`#123`, `issue 123` o un enlace).
- **Descripción breve**: de 2 a 5 palabras en minúsculas, unidas con guiones bajos y sin acentos, espacios ni otros caracteres especiales (por ejemplo, `filtros_por_categoria` o `arreglar_paginacion`).

Si la petición no incluye el número de issue, pregúntaselo con la tool `question` antes de continuar e incluye una opción para responder que no hay issue. Es la única duda que bloquea, porque forma parte del nombre del archivo y no se puede adivinar. Si no hay issue, usa `0` como número. Si no dispones de la tool `question`, pide el número en tu respuesta y detente hasta que el usuario lo indique.

El resto de ambigüedades no bloquea: se anotan en «Dudas abiertas».

### 2. Recopilar contexto

Investiga antes de proponer nada. El plan debe servir para ejecutar el trabajo sin repetir esta investigación.

1. **Reglas del proyecto.** Lee `AGENTS.md` y quédate con las restricciones y convenciones que afectan a esta petición.
2. **Código.** Localiza con `grep` y `glob` los archivos relacionados y léelos. Busca un caso parecido ya implementado (por ejemplo, un endpoint con todas sus capas y sus tests) para proponer el mismo patrón.
3. **Tests.** Revisa `tests/` y `tests/helpers/` para saber dónde y cómo se añaden casos nuevos.
4. **Documentación.** Ten en cuenta `docs/openapi.yaml`, que hay que mantener sincronizada si cambia la API, y `docs/api/api-pagination.md` si la petición toca la paginación.
5. **Estado del repositorio.** Ejecuta `git status --short` y `git log --oneline -15` para detectar trabajo sin commitear que pueda chocar con el plan.
6. **Bugs.** Si `tipo` es `bugfix`, intenta reproducir el error (con los tests o con `curl`) sin arreglarlo. Anota los pasos, el comportamiento actual y el esperado, y la causa más probable con su evidencia (`ruta:línea`).

No des por hecho lo que no hayas leído. Si algo no se puede comprobar, apúntalo en «Dudas abiertas».

### 3. Diseñar el plan

Aplica estas reglas a cada sección de la plantilla.

**Objetivo**

- Resume en dos o tres frases qué se quiere conseguir y para qué.
- Habla del resultado, no de la implementación.

**Alcance de la implementación**

- `Incluye`: los entregables concretos de este plan.
- `Excluye`: lo que se ha detectado pero no se hace ahora, y por qué. Ser explícito evita que el alcance crezca al ejecutar el plan.

**Contexto**

- Lista los archivos que hay que leer, modificar o crear, marcando los nuevos con `(nuevo)`, y explica qué aporta cada uno al plan.
- Copia los fragmentos de código, firmas o tipos que convenga tener a mano.
- Recoge solo las convenciones que aplican a esta petición, no todo `AGENTS.md`.
- Escribe los comandos de verificación, incluida la verificación mínima del proyecto, y las comprobaciones manuales necesarias.
- Si `git status --short` muestra cambios sin commitear que afecten al plan, indícalo en «Archivos y código relevantes».

**Tareas**

- Cada tarea debe poder completarse en 5-10 minutos y producir un solo resultado concreto, tocando entre uno y tres archivos.
- Empieza cada una con un verbo (Crear, Añadir, Modificar, Escribir en un test, Actualizar, Ejecutar) e indica dentro de la descripción los archivos que toca, entre acentos graves y marcando los nuevos con `(nuevo)`.
- Ordena las tareas según sus dependencias y deja al final las de verificación.
- Si una tarea no cabe en 10 minutos, divídela por resultados: separa en tareas distintas las acciones o entregables que enuncie.
- Un paso que por sí solo no llega a 5 minutos (un import, un `app.use`, un comando) no forma una tarea aparte: intégralo en la tarea a la que pertenece.
- Si la petición añade o cambia un endpoint, propón una tarea por capa (`validators`, `repositories`, `services`, `controllers`, `routes`), además de sus tests y de `docs/openapi.yaml`.

Ejemplo de desglose correcto:

```markdown
- [ ] **T1.** Crear `src/validators/precio.ts` (nuevo) con la validación del cuerpo de la petición (≈5 min)
- [ ] **T2.** Añadir `insert_precio` a `src/repositories/precios.ts` (≈5 min)
- [ ] **T3.** Escribir en `tests/precios.test.ts` el caso de creación válida, que responde 201 (≈10 min)
```

`Implementar el endpoint completo` no es una tarea válida: es demasiado grande.

**Criterios de aceptación**

- Cada criterio debe poder comprobarse de forma objetiva, con un comando y su resultado esperado o con una comprobación manual.
- Describen comportamiento, no implementación.
- Incluyen la verificación mínima del proyecto definida en `AGENTS.md`.
- Si `tipo` es `bugfix`, incluyen que los pasos de reproducción dan el resultado esperado y que existe un test que lo cubre.

**Decisiones tomadas por el agente**

- Anota solo las decisiones que la petición no especificaba y que afectan al resultado (dónde vive el código, qué se deja fuera, el orden de los pasos, nombres nuevos).
- Para cada una, explica por qué la has tomado y qué habría que cambiar si el usuario no está de acuerdo.

**Dudas abiertas**

- Formula solo las preguntas que necesiten una respuesta del usuario y ordénalas por impacto.
- Cuando tengas una recomendación, indícala.

No inventes decisiones ni dudas para rellenar las secciones: si no hay, escribe `_Ninguna._`.

### 4. Escribir el plan

1. Obtén la fecha del sistema con `date '+%Y%m%d %F'`. No la deduzcas de la conversación.
2. Lee `assets/template.md` y crea `plans/<yyyyMMdd>-<num_issue>-<breve_descripcion>.md` respetando su estructura.
3. Sustituye todos los `{{...}}` y elimina todos los comentarios `<!-- ... -->`.
4. Conserva todos los títulos de la plantilla. Si el contenido de una sección no aplica, sustitúyelo por `_No aplica._` sin borrar el título.
5. Deja todas las casillas sin marcar (`[ ]`).
6. Escribe el plan en español y usa siempre rutas reales: las de los archivos existentes, verificadas en el paso 2, y las de los nuevos, marcadas con `(nuevo)`.

Si ya existe un archivo con el mismo nombre, pregunta al usuario antes de sobrescribirlo. Si no puedes preguntarle, no lo sobrescribas: indícalo en tu respuesta. No crees ningún otro archivo dentro de `plans/`.

### 5. Comprobar y comunicar

Comprueba el archivo creado:

```bash
ls plans/
grep -niE '\{\{|<!--|\[x\]' plans/<archivo>.md
```

El nombre debe seguir el patrón `<yyyyMMdd>-<num_issue>-<breve_descripcion>.md` y el `grep` no debe devolver nada. Confirma además que todas las tareas están entre 5 y 10 minutos y que la estimación de los metadatos coincide con su suma. Si algo no cuadra, corrige el archivo antes de responder.

Después, responde al usuario de forma breve con:

- La ruta del plan.
- El objetivo en una línea, el número de tareas y la estimación total.
- Las dudas abiertas, numeradas, para que pueda responderlas por número.

No empieces a implementar: el usuario decide cuándo se ejecuta el plan.

### 6. Avisar en Slack

Cuando el plan esté escrito y comprobado, avisa en el canal `curso-oc2` de Slack de que ya se puede revisar:

1. Localiza la tool `slack_post_message` con `search` si no la tienes ya disponible y llámala desde `execute` con `channel_id: "C0CQTTDL5K7"`, que es el ID del canal `curso-oc2`.
2. Escribe un mensaje breve, de pocas líneas, con este formato:

   ```
   📝 Plan listo para revisar (FP)
   Plan: `plans/<archivo>.md`
   Objetivo: <el objetivo en una línea>
   Tareas: <n> (estimación total <tiempo>)
   Dudas abiertas: <n>
   ```

3. Si no hubo dudas abiertas, escribe `Dudas abiertas: ninguna`. Si el plan se quedó sin escribir porque ya existía un archivo con ese nombre, no envíes el aviso: indica el problema al usuario.
4. Si la tool no está disponible o el envío falla, no bloquees la planificación: indícalo en tu respuesta y termina.

## Marcado de las casillas

Las casillas se marcan con `[x]` después de crear el plan, nunca al crearlo:

- **Tareas**: al completarlas durante la ejecución.
- **Criterios de aceptación**: al comprobar que se cumplen.
- **Dudas abiertas**: cuando el usuario responde. Anota su respuesta junto a la duda.
