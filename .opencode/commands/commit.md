---
description: Crea commits siguiendo la especificación de Conventional Commits
---

Crea uno o varios commits con los cambios actuales siguiendo la especificación de Conventional Commits (https://www.conventionalcommits.org/es/v1.0.0/).

Contexto del repositorio:

Estado: !`git status --short`
Cambios sin stage: !`git diff`
Cambios en stage: !`git diff --cached`
Últimos commits (para mantener el estilo): !`git log --oneline -15`

Reglas:

1. Si no hay cambios (ni staged ni unstaged), dilo y termina sin crear ningún commit.
2. Agrupa los cambios por intención. Si los cambios no están relacionados entre sí, crea un commit por grupo usando staging selectivo (`git add <rutas>`). Nunca uses `git add -A` ni `git add .` a ciegas.
3. Estructura del mensaje:

   ```
   <tipo>(<ámbito opcional>): <descripción>

   <cuerpo opcional>

   <footer opcional>
   ```

4. Tipos permitidos: `feat`, `fix`, `docs`, `style`, `refactor`, `perf`, `test`, `build`, `ci`, `chore`, `revert`.
5. El ámbito es opcional y describe la zona afectada (por ejemplo `controllers`, `services`, `repositories`, `routes`, `middlewares`, `pagination`).
6. La descripción va en imperativo, minúsculas, sin punto final y con un máximo de 72 caracteres en la cabecera.
7. El cuerpo es opcional: explica el qué y el porqué, no el cómo. Líneas de hasta 100 caracteres.
8. Si hay un cambio incompatible, añade un signo de exclamación (!) tras el tipo/ámbito y un footer `BREAKING CHANGE: <explicación>`.
9. Si el cambio cierra una incidencia, añade el footer correspondiente (`Refs #123` o `Closes #123`).
10. No añadas atribución de IA, `Co-Authored-By` ni firmas generadas automáticamente.
11. Usa la tool `question` para mostrarle al usuario el mensaje del commit y preguntarle si le parece correcto. Si te indica que no, proponle un nuevo mensaje y le vuelves a preguntar. Cuando te diga que lo ve bien, entonces continuas con los siguientes pasos.
12. Usa `git commit -F -` con heredoc para mensajes multilínea. No hagas `push`.
13. Al terminar, muestra el resultado con `git log -1 --stat` (o el de cada commit creado).
