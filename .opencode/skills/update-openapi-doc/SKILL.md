---
name: update-openapi-doc
description: Actualiza `docs/openapi.yaml` para que refleje los cambios de contrato hechos en el código de la API (rutas, parámetros, cuerpos, respuestas y errores) y después regenera la documentación HTML con Redocly usando `scripts/generate_docs.ts`. Úsala cuando el usuario haya cambiado o pida cambiar el contrato de la API y haya que sincronizar la especificación OpenAPI o regenerar su documentación (por ejemplo, «actualiza el openapi», «sincroniza la documentación de la api» o «regenera el html de la api»).
---

# Update OpenAPI Doc

Deja `docs/openapi.yaml` sincronizado con el código de la API y genera `docs/index.html` a partir de él con Redocly.

El documento OpenAPI es la única fuente de la documentación HTML: Redocly solo transforma lo que hay en el YAML. Por eso el orden es siempre el mismo, **primero el documento y después el HTML**, y el HTML no se regenera hasta que el documento es válido y coincide con el código.

## Reglas no negociables

1. **El código es la fuente de verdad.** El documento describe lo que la API hace, no lo que debería hacer. Cada ruta, estado, campo, tipo, restricción o ejemplo que escribas tiene que salir de un archivo leído en el paso 2, nunca de la memoria ni de lo que parece lógico.
2. **No cambies código.** Esta skill solo modifica `docs/openapi.yaml` y el HTML generado. Si el código se comporta de forma distinta a como debería (un bug), documenta lo que hace y avisa al usuario en el informe final: no lo arregles aquí.
3. **No documentes de más.** En cada operación van solo las respuestas que su código puede devolver. Una clase de error definida en `src/errors/http-error.ts` no se documenta hasta que algún endpoint la lanza.
4. **No generes HTML desde un documento con errores.** Si la validación de Redocly falla, corrige el documento y repite. No desactives reglas ni pases por alto errores para que la validación pase.
5. **No hagas commits ni push.** Deja los cambios en el árbol de trabajo para que el usuario los revise. Si te pide un commit, sigue `.opencode/commands/commit.md`.

## Flujo

Sigue estos pasos en orden.

### 1. Averiguar qué ha cambiado

1. Ejecuta `git status --short` y revisa los cambios sin commitear que afectan al contrato:

   ```bash
   git diff -- src/
   git diff --cached -- src/
   ```

   Los archivos nuevos sin rastrear (`??`) no aparecen en esos diffs: léelos directamente.

2. Para ver también lo que se commiteó desde la última actualización del documento, compara con el último commit que lo modificó:

   ```bash
   git diff "$(git log -1 --format=%H -- docs/openapi.yaml)" -- src/
   ```

   Ese diff reúne todo lo que cambió en `src/` sin que se revisara el documento.

3. Si el usuario te ha dicho qué cambió (un endpoint, un plan de `plans/` o una rama), úsalo para acotar la revisión. La comprobación de rutas del paso 3 se hace siempre sobre toda la API: es rápida y detecta endpoints olvidados.

Si no hay cambios en `src/`, el documento puede seguir sincronizado. Compruébalo con los pasos 2 y 3 en lugar de darlo por hecho.

### 2. Leer el código que define el contrato

Localiza los archivos afectados con `grep` y `glob` y léelos. Cada capa del proyecto aporta una parte distinta del documento:

| Archivo | Qué aporta al documento |
| --- | --- |
| `src/app.ts`, `src/routes/*.ts` | Las claves de `paths` y sus métodos. Un parámetro de ruta `:id` se escribe `{id}`. |
| `src/controllers/*.ts` | El `operationId`, en `snake_case` y derivado del nombre del handler (`list_vendehumos_handler` da `list_vendehumos`). También los estados de `res.status(...)`, las cabeceras de `res.set(...)`, los parámetros leídos de `req.query` y el uso de `req.body`. |
| `src/validators/*.ts` | Los esquemas de `requestBody`: campos obligatorios, tipos y restricciones. Sus mensajes de error sirven de ejemplos para la respuesta `400`. |
| `src/models/*.ts` | Los esquemas de `components.schemas`: el tipo de cada propiedad y los valores de `enum`, como `CATEGORIAS`. |
| `src/services/*.ts` | Los errores que lanza cada operación (`NotFoundError`, `ConflictError`...), que determinan sus respuestas `4xx`. |
| `src/errors/http-error.ts`, `src/middlewares/error-handler.ts` | El esquema `Error`, las respuestas reutilizables de `components.responses` y el `404` de las rutas no registradas. |
| `src/server.ts` | El puerto por defecto de `servers`, tomado de `PORT`. |
| `tests/*.test.ts` | Los estados y cuerpos esperados de cada endpoint: son la mejor fuente para los ejemplos. |

### 3. Comparar el documento con el código

1. Saca las rutas registradas en el código:

   ```bash
   grep -rnE "\.(get|post|put|patch|delete)\(" src/app.ts src/routes/
   ```

   Cada resultado tiene que tener su entrada en `paths`, con el mismo método y la misma ruta. Y al revés: una entrada de `paths` cuya ruta ya no exista en el código se elimina.

2. Para cada operación nueva o cambiada, revisa estos puntos y corrige lo que no coincida:
   - `summary`, `operationId` y, solo si aporta algo, `description`.
   - `parameters`: nombre, `in`, `required`, restricciones (`minimum`, `maximum`, `enum`) y valores por defecto.
   - `requestBody`: `required`, tipo de contenido y esquema, siempre como referencia a `components.schemas`.
   - `responses`: un estado por cada respuesta que el código pueda devolver, siguiendo la cadena desde el validador hasta el servicio. Incluye la cabecera `Location` donde se envíe y deja el `204` sin `content`.
   - `examples`: tomados de los tests o de respuestas reales, y coherentes con los esquemas.
3. Si la operación es un listado paginado, su esquema de respuesta sigue el patrón de `docs/api/api-pagination.md`.
4. Revisa también `info.description` y `tags`: deben mencionar los recursos que existen, ni más ni menos.

### 4. Actualizar `docs/openapi.yaml`

- Haz cambios dirigidos con la tool `edit`: modifica solo las operaciones y los componentes afectados y no reescribas el archivo completo.
- Respeta el estilo del archivo: sangrado de dos espacios, códigos de estado entre comillas, `operationId` en `snake_case`, nombres de esquemas y respuestas en `PascalCase` y `$ref` a `components` en lugar de esquemas repetidos.
- Si renombras o eliminas un esquema, un parámetro o una respuesta, comprueba que no quede ninguna referencia colgando:

  ```bash
  grep -n "#/components/" docs/openapi.yaml
  ```

### 5. Generar el HTML

Ejecuta el script desde la raíz del proyecto:

```bash
npx tsx .opencode/skills/update-openapi-doc/scripts/generate_docs.ts
```

El script valida el documento con `redocly lint` y, solo si no tiene errores, genera `docs/index.html` con `redocly build-docs`.

- Si falla la validación, el script no genera nada: vuelve al paso 4, corrige el error que indica y repite.
- Los avisos (`warning`) no impiden la generación. Corrige los que haya provocado tu cambio y no te detengas en los que ya existían; menciona estos últimos en el informe.

### 6. Comprobar y comunicar

Contrasta el documento con la API real en los endpoints que hayas tocado. El siguiente comando compila, levanta una instancia con base de datos en memoria, hace una petición y detiene la instancia. Si el puerto `3001` está ocupado, usa otro:

```bash
npm run build
DB_PATH=":memory:" PORT=3001 node dist/server.js &
servidor=$!
trap 'kill "$servidor" 2>/dev/null' EXIT
for intento in $(seq 1 20); do
  curl -sf http://localhost:3001/health >/dev/null && break
  sleep 0.25
done
curl -si "http://localhost:3001/vendehumos?page=1&limit=2"
```

Sustituye la última línea por las peticiones que necesites (por ejemplo, `curl -si -X POST http://localhost:3001/vendehumos ...`). Los estados, las cabeceras y los cuerpos tienen que coincidir con lo documentado.

Después responde al usuario de forma breve con:

- Qué ha cambiado en `docs/openapi.yaml`, operación por operación, o que no hubo que cambiar nada.
- El resultado de la validación y los avisos que sigan abiertos.
- La ruta del HTML generado.
- Los cambios incompatibles para los clientes de la API (rutas eliminadas o renombradas, campos o tipos que cambian).
- Las diferencias entre el código y lo esperado que hayas encontrado, por ejemplo endpoints sin test.
- Los archivos modificados que quedan sin commitear.
