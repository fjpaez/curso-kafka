import { spawnSync } from "node:child_process"
import { existsSync, mkdirSync, statSync } from "node:fs"
import { dirname, join } from "node:path"

/**
 * Genera la documentación HTML de la API con Redocly a partir de
 * docs/openapi.yaml y la guarda en docs/index.html.
 *
 * Valida el documento antes de generarlo: si tiene errores, termina sin tocar
 * el HTML. Los avisos no impiden la generación.
 *
 * Uso, desde la raíz del proyecto:
 *   npx tsx .opencode/skills/update-openapi-doc/scripts/generate_docs.ts
 */

const SPEC = "docs/openapi.yaml"
const OUTPUT = "docs/index.html"

function main(): void {
  const root = buscar_raiz_del_proyecto()
  const spec = join(root, SPEC)
  const output = join(root, OUTPUT)
  const redocly = join(root, "node_modules", ".bin", "redocly")

  if (!existsSync(spec)) {
    abortar(`No existe ${SPEC}.`)
  }

  if (!existsSync(redocly)) {
    abortar(
      "No está instalado @redocly/cli. Ejecuta npm install en la raíz del proyecto."
    )
  }

  console.log(`Validando ${SPEC} con Redocly...`)
  if (!ejecutar(redocly, ["lint", SPEC], root)) {
    abortar(`El documento tiene errores. Corrige ${SPEC} antes de generar el HTML.`)
  }

  mkdirSync(dirname(output), { recursive: true })

  console.log(`Generando ${OUTPUT}...`)
  if (!ejecutar(redocly, ["build-docs", SPEC, "-o", OUTPUT], root)) {
    abortar("Redocly no ha podido generar la documentación.")
  }

  const tamano = existsSync(output) ? statSync(output).size : 0

  if (tamano === 0) {
    abortar(`Redocly no ha generado un archivo válido en ${OUTPUT}.`)
  }

  console.log(`Documentación generada en ${OUTPUT} (${tamano} bytes).`)
}

/**
 * Busca hacia arriba, desde el directorio actual, la carpeta que contiene
 * package.json.
 */
function buscar_raiz_del_proyecto(): string {
  let dir = process.cwd()

  while (!existsSync(join(dir, "package.json"))) {
    const padre = dirname(dir)

    if (padre === dir) {
      abortar(
        "No se ha encontrado package.json. Ejecuta el script desde dentro del proyecto."
      )
    }

    dir = padre
  }

  return dir
}

/**
 * Ejecuta un comando mostrando su salida y devuelve si terminó correctamente.
 */
function ejecutar(comando: string, args: string[], cwd: string): boolean {
  const resultado = spawnSync(comando, args, { cwd, stdio: "inherit" })

  if (resultado.error) {
    console.error(`No se ha podido ejecutar ${comando}: ${resultado.error.message}`)
  }

  return resultado.status === 0
}

function abortar(mensaje: string): never {
  console.error(`Error: ${mensaje}`)
  process.exit(1)
}

main()
