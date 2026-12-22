---
name: implement-plan
description: Implementa de principio a fin un plan de `plans/` con TDD estricto, una rama por plan, un commit por tarea y verificación de los criterios de aceptación. Úsala cuando el usuario pida implementar, ejecutar o llevar a cabo un plan ya escrito.
---

# Implement Plan

Implementa un plan de `plans/` de principio a fin. El plan es la fuente de verdad: no añadas alcance ni cambies lo acordado sin permiso del usuario.

A esta skill se le pasa el plan que se va a implementar: una ruta de `plans/`, el nombre de su archivo o su número de issue, en el mensaje con el que el usuario la invoca. El plan no es opcional.

## Reglas no negociables

1. **No empieces sin plan.** Si el usuario no indica qué plan implementar, pídelo con la tool `question` y no hagas nada más hasta que responda. Nunca lo adivines ni elijas uno por tu cuenta. Si no dispones de la tool `question`, pídelo en tu respuesta y detente.
2. **Una rama por plan.** Se crea a partir de `development`. Si `development` no existe, se crea antes a partir de `main` o `master`, la que exista.
3. **El nombre de la rama es el del plan sin la fecha.** Para `plans/20261210-0001-login_registro_usuarios.md`, la rama es `0001-login_registro_usuarios`.
4. **TDD estricto tarea a tarea.** Primero el test que falla, luego el código que lo hace pasar, luego refactor y de nuevo todos los tests.
5. **Una tarea completada, un commit.** Incluye el test, el código y la casilla marcada del plan.
6. **No preguntes por los mensajes de commit.** El usuario ha renunciado expresamente a revisarlos.
7. **No hagas `push`, `merge` ni abras pull requests.** El plan termina en su rama.
8. **Avisa en Slack al terminar.** Publica el resumen del paso 6 en el canal `curso-oc2`, haya terminado bien o con bloqueos.

## Flujo

Sigue estos pasos en orden.

### 1. Obtener y validar el plan

- Si el usuario ya indicó el plan (ruta, nombre del archivo o número de issue), identifícalo en `plans/`. Si la referencia no coincide con exactamente un plan, pregunta con `question` en vez de elegir por tu cuenta.
- Si no lo indicó, usa la tool `question` con una pregunta que permita escribir la ruta. Puedes ofrecer como opciones los planes que haya en `plans/`, pero **no empieces hasta tener respuesta**.
- Comprueba que el archivo existe, se puede leer y contiene la sección `## Tareas` con al menos una tarea. Si no es un plan válido, dilo y detente.
- Lee el plan completo: metadatos, objetivo, alcance, contexto, tareas, criterios de aceptación y dudas abiertas.
- Lee `AGENTS.md` y los archivos que el plan señale como relevantes.

### 2. Resolver bloqueos antes de tocar git

- **Dudas abiertas.** Si hay dudas sin responder que afecten a la implementación, pregúntalas con `question` y espera la respuesta. Anota la respuesta junto a la duda y marca la casilla `[x]`; ese cambio entrará en el primer commit.
- **Estado del repositorio.** Ejecuta `git status --short`.
  - Si hay cambios sin commitear en archivos **rastreados**, detente y pregunta con `question` si prefiere commitearlos, guardarlos en stash o cancelar. Nunca los descartes.
  - Si solo hay archivos sin rastrear ajenos al plan, avísalo y continúa sin tocarlos.
- **Tareas poco claras.** Si una tarea no se puede ejecutar tal como está escrita, pregunta antes de empezar. No la interpretes a tu manera ni la marques como hecha.

### 3. Preparar la rama

1. Comprueba que estás en un repositorio git: `git rev-parse --is-inside-work-tree`.
2. Comprueba si existe `development` en local con `git show-ref --verify --quiet refs/heads/development`. Si solo existe en remoto (`origin/development`), créala en local siguiendo esa rama.
3. Si `development` no existe en ningún sitio, averigua cuál existe de `main` o `master` y crea `development` desde ella:

   ```bash
   git checkout -b development main    # o master
   ```

   Si existen `main` y `master` a la vez, pregunta con `question` desde cuál crear `development`. Si no existe ninguna de las dos, detente y pide instrucciones.

4. Calcula el nombre de la rama a partir del archivo del plan:

   ```bash
   plan="plans/20261210-0001-login_registro_usuarios.md"
   rama="$(basename "$plan" .md | sed -E 's/^[0-9]{8}-//')"
   git check-ref-format --branch "$rama"
   ```

   El resultado para el ejemplo es `0001-login_registro_usuarios`. Si el nombre queda vacío o no es válido, detente y pide uno.

5. Si la rama ya existe, pregunta con `question` si quiere reanudarla o cancelar. Si decide reanudar, cámbiate a ella; si no, detente.
6. Crea la rama desde `development` y confirma dónde estás:

   ```bash
   git checkout -b "$rama" development
   git branch --show-current
   ```

### 4. Implementar las tareas

Trabaja de principio a fin sin pedir confirmación para empezar cada tarea ni para crear sus commits: el plan es la autorización y solo te detienes ante un bloqueo. Antes de la primera tarea, si el plan tiene el campo `Estado` en sus metadatos, cámbialo a `en curso`; entrará en el primer commit.

Recorre las tareas `[ ]` en el orden del plan. Para cada una:

1. **Leer.** Relee la tarea y el código o los tests que toca. Si el plan coloca los tests de esa capa en una tarea posterior, adelanta ahora el test mínimo de esta tarea; la tarea de tests posterior completará el resto de casos.
2. **Rojo.** Escribe el test más pequeño que exprese el resultado de la tarea y ejecútalo para comprobar que falla por la razón esperada:

   ```bash
   npx vitest run tests/<archivo>.test.ts -t "<caso>"
   ```

   Si falla por un error de sintaxis, un import mal puesto o un motivo distinto del esperado, corrige el test y repite. El rojo tiene que demostrar que el comportamiento aún no existe.

   Si la tarea no produce comportamiento cubrible por tests (dependencias, configuración, documentación), define antes una comprobación objetiva que falle ahora y pase al terminar, por ejemplo `test -f` del archivo nuevo o un `grep` de lo que la tarea pide añadir. Aplica el mismo ciclo rojo-verde.

   Las tareas que solo refactorizan o solo verifican no tienen un rojo nuevo: parte de la suite completa en verde, haz el cambio o ejecuta la comprobación y confirma que todo sigue en verde.

3. **Verde.** Implementa lo mínimo para que ese test pase, respetando las convenciones del proyecto: capas `validators`/`repositories`/`services`/`controllers`/`routes`, funciones en `snake_case` y sin punto y coma.
4. **Comprobar.** Ejecuta el test concreto y después la suite completa:

   ```bash
   npm test
   ```

   Todo tiene que estar en verde.

5. **Refactor.** Si hace falta limpiar el código, hazlo ahora y vuelve a ejecutar la suite completa. No cambies comportamiento en este paso.
6. **Marcar.** Cambia `[ ]` por `[x]` en esa tarea del plan. Si has tenido que desviarte del plan, anótalo brevemente junto a la tarea o en «Decisiones tomadas por el agente».
7. **Commit.** Prepara solo los archivos de la tarea y el plan, y crea un único commit siguiendo `.opencode/commands/commit.md`, **excepto la regla de preguntar el mensaje**: no preguntes nada. Usa Conventional Commits, cabecera de 72 caracteres como máximo, imperativo, sin atribuciones de IA y sin `push`.

   ```bash
   git add <archivos-de-la-tarea> "<plan>"
   git commit -F - <<'EOF'
   <tipo>(<ámbito>): <descripción>

   <cuerpo opcional>
   EOF
   ```

8. Pasa a la siguiente tarea. No agrupes varias tareas en un commit ni dejes una tarea a medias sin marcar.

Si una tarea se bloquea y no puedes resolverla, **no la marques ni la commitees a medias**: explica el bloqueo, deja el repositorio en un estado coherente, envía el aviso de bloqueo del paso 6 y detente.

### 5. Verificar los criterios de aceptación

Cuando todas las tareas estén marcadas:

1. Ejecuta la verificación completa del proyecto:

   ```bash
   npm run typecheck && npm run typecheck:test && npm test && npm run build
   ```

2. Recorre los criterios de aceptación en orden. Para cada uno:
   - Ejecuta la comprobación objetiva que indique el criterio (comando, test o comprobación manual).
   - Si se cumple, marca `[x]`.
   - Si no se cumple, **no lo marques**: trátalo como un fallo, escribe primero el test que lo demuestre, corrige, vuelve a pasar la suite y recompruébalo. Si no puedes corregirlo, déjalo sin marcar y repórtalo.
   - No marques ningún criterio sin evidencia: cita el comando y su resultado.

3. Si todos los criterios están marcados y el plan tiene el campo `Estado` en sus metadatos, cámbialo a `completado`, el valor final que define la plantilla de `plan-feature`. Si queda alguno pendiente, no toques el estado.
4. Haz un commit final solo con el plan, para guardar las casillas marcadas:

   ```bash
   git add "<plan>"
   git commit -F - <<'EOF'
   docs(plan): marcar criterios de aceptación

   <resumen de la verificación>
   EOF
   ```

   Si algún criterio queda pendiente, informa de lo que falta en el informe final.

### 6. Notificar en Slack

Cuando el trabajo haya terminado (completo o con bloqueos), publica un breve resumen en el canal `curso-oc2` de Slack:

1. Localiza la tool `slack_post_message` con `search` si no la tienes ya disponible y llámala desde `execute` con `channel_id: "C0CQTTDL5K7"`, que es el ID del canal `curso-oc2`.
2. Escribe un mensaje breve, de pocas líneas, con este formato:

   ```
   ✅ Plan implementado (FP): <descripción del plan sin la fecha>
   Rama: `<rama>`
   Commits: <n> (uno por tarea) + 1 del plan
   Tests: <n> en verde (`npm test`)
   Criterios de aceptación: <marcados>/<total>
   ```

3. Si algo quedó pendiente, añade una línea `⚠️ Pendiente: <qué falta y por qué>`. Si se bloqueó a mitad, usa `⚠️ Plan bloqueado:` en la primera línea y explica el bloqueo en una línea. Aun así, envía el mensaje.
4. Si la tool no está disponible o el envío falla, no bloquees la tarea: indícalo en el informe final y sigue.

Este aviso es independiente del informe final: el resumen del canal es para el equipo, no un sustituto de la respuesta al usuario.

### 7. Informe final

Responde de forma breve con:

- La rama creada y el commit del que parte.
- Los commits creados, uno por tarea, y el commit final del plan.
- El resultado de la verificación completa y el número de tests.
- Los criterios de aceptación marcados y los que hayan quedado pendientes, con su motivo.
- Cualquier desviación respecto al plan y los bloqueos encontrados.

No hagas `push`, no fusiones la rama y no abras una pull request salvo que el usuario lo pida expresamente.
