# Eyaculand — base del modpack

Esta carpeta es todo lo que necesitas para armar el instalador de **Eyaculand** (Minecraft 26.4 + Fabric).
Tú subes archivos aquí y GitHub construye solo el `.jar` instalador.

## Qué va en cada carpeta

| Carpeta / archivo | Para qué |
|---|---|
| `contenido/mods/` | Tus mods (`.jar`). Todo lo que subas aquí se instala. |
| `contenido/resourcepacks/` | El texture pack por defecto (`.zip`). Se activa solo al instalar. |
| `contenido/config/` | Configs de mods (por ejemplo `betterdifficulty/difficulty.json`). No pisa configs que el jugador ya tenga. |
| `contenido/icono.png` | (Opcional) icono del perfil en el launcher. |
| `modpack.properties` | Nombre, versión, **IP del servidor** y mods de Modrinth a descargar. |

Los archivos `LEEME*.txt` de las carpetas son solo instrucciones; no se incluyen en el instalador.

## Cómo subir archivos (sin instalar nada)

1. Entra a la carpeta en GitHub (ej. `eyaculand/contenido/mods`).
2. **Add file → Upload files**, arrastra tus `.jar` y pulsa **Commit changes**.
3. Espera ~5–10 minutos (pestaña **Actions**). Si todo sale bien, el instalador nuevo aparece en **Releases → Instalador de Eyaculand**.

## Poner la IP del servidor

Edita `eyaculand/modpack.properties` y completa `server_ip=` (ej. `play.midominio.com` o `1.2.3.4:25565`).
Mientras esté vacía, el botón **Jugar en Eyaculand** del menú principal aparece desactivado.
Los jugadores que ya instalaron deben volver a ejecutar el instalador para recibir la IP.

## Mods de otros autores

Mejor ponlos en `modrinth_mods=` (por su slug, separados por coma, ej. `sodium,lithium`): se descargan directo de Modrinth al instalar y así respetas sus licencias. Tus propios mods van en `contenido/mods/`.

## Usarlo

Descarga `Eyaculand-Instalador.jar` desde Releases, ábrelo con doble clic y pulsa Instalar. Luego abre el launcher oficial de Minecraft y elige el perfil **Eyaculand**. Requiere Java 25.
Todo se instala en su propia carpeta (`.minecraft/eyaculand`), sin tocar tu Minecraft normal.
