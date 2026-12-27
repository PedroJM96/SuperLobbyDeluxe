# SuperLobbyDeluxe

![Version](https://img.shields.io/badge/version-4.7.9-orange)
![Minecraft](https://img.shields.io/badge/Spigot%2FPaper-1.8--26.4-brightgreen)
![Java](https://img.shields.io/badge/Java-8%20%7C%2017%20%7C%2021-blue)
![Build](https://img.shields.io/badge/Maven-multi--module-red)
![ProtocolLib](https://img.shields.io/badge/ProtocolLib-No%20requerido-lightgrey)

Plugin modular para la gestión integral de lobbies en servidores Minecraft (Spigot / Paper).

---

## Descripción general

**SuperLobbyDeluxe** centraliza en un solo plugin las funciones esenciales de un lobby o hub:

- **Spawns:** soporte multi-mundo, spawns por permiso y rotación automática (round-robin), con radio de protección configurable.
- **Ítems de lobby y menús GUI:** entrega de ítems al entrar, reaparecer o cambiar de mundo, con cooldowns, brillo de encantamiento, cabezas personalizadas y apertura de menús con comandos dinámicos.
- **Scoreboard animado:** gestión por `UUID`, títulos y líneas animadas, soporte para colores **HEX** (`§x§R§R§G§G§B§B`) y longitud moderna de hasta 64 caracteres por parte en `1.13–26.4`.
- **Chat y comandos:** formato de chat por grupo/rango vía Vault, lista negra de comandos y comandos informativos personalizables.
- **Anuncios automáticos:** mensajes periódicos en chat, títulos, ActionBar y BossBar.
- **Primer ingreso y eventos personalizados:** mensajes de bienvenida/salida, sonidos, efectos de poción, fuegos artificiales, libros escritos, kits y comandos.
- **Protecciones y utilidades:** protección contra romper/colocar/quemar bloques, interacción con bloques/entidades (usando `org.bukkit.Tag`), trampolines (`jump-pads`) cacheados, teletransporte del vacío (`void-tp`), clima/hora fija y bloqueo de logros.
- **Filtrado de Tab-Complete:** lista blanca con bypass por permiso y OP, con recarga en caliente.

---

## Compatibilidad

| Aspecto | Soporte |
| :--- | :--- |
| **Bytecode objetivo** | Java **8** (`1.8`) |
| **Runtimes compatibles** | Java **8**, **17** y **21** |
| **Servidores** | **Spigot / Paper `1.8` – `26.4`** (`api-version: 1.13`) |
| **Retrocompatibilidad YAML** | 100 % compatible con las claves de configuración existentes |

---

## Dependencias

### Empaquetadas (`shaded`)
- **`CoreLibBukkit` (`2.1.4`)** — librería base del proyecto (compatibilidad de sonidos/pociones/partículas/materiales/fuegos artificiales/eventos, PlayerPoints, scoreboard, tab-complete, comandos, Vault y carga Jar-in-Jar), relocalizada en `com.pedrojm96.superlobby`.
- **`bStats` (`3.1.0`)** — métricas anónimas, relocalizada en `com.pedrojm96.superlobby.libs.org.bstats`.

### Opcionales (`softdepend`)
| Plugin | Versión API | Función |
| :--- | :--- | :--- |
| **PlaceholderAPI** | `2.11.6` | Variables dinámicas en mensajes, scoreboard, tab, menús y anuncios. |
| **Vault** | `1.7.1` | Permisos, prefijos/sufijos de chat y economía (`OfflinePlayer`). |
| **ViaVersion** | `5.1.1` | Verificación de versión de cliente en ítems y menús (`version-check`). |
| **PlayerPoints** | `3.2.7` | Soporte de puntos en ejecución de comandos. |

> **No requiere ProtocolLib.**
> El bloqueo de tab-complete está delegado a `CoreTabBlocker` (`CoreLibBukkit:2.1.4`):
> - **`1.13–26.4`:** utiliza la API nativa de Spigot/Paper (`PlayerCommandSendEvent` y `TabCompleteEvent`).
> - **`1.8–1.12.2`:** utiliza `CoreLegacyTabBlocker` (interceptor Netty `ChannelDuplexHandler` integrado, sin dependencias externas).

---

## Compilación (Build)

### Requisitos
- **JDK 8+** (el proyecto compila bytecode objetivo `1.8`).
- **Apache Maven 3.8+**.
- **`CoreLibBukkit:2.1.4`** instalado en el repositorio Maven local (`~/.m2`).

### Pasos
1. *(Si `CoreLibBukkit:2.1.4` aún no está en `~/.m2`)* Compila e instala la librería desde la raíz del proyecto `CoreLibBukkit`:
   ```bash
   mvn clean install
   ```
2. Compila y empaqueta **SuperLobbyDeluxe** desde la raíz del repositorio:
   ```bash
   mvn clean package
   ```
3. El build ejecutará los módulos en orden (`plugin` → `loader`), regenerando `loader/src/superlobby-plugin.jarinjar` y generando el archivo final listo para copiar en la carpeta `plugins/` del servidor:
   ```text
   loader/target/SuperLobbyDeluxe-4.7.9-shaded.jar
   ```

---

## Configuración principal

Todos los archivos de configuración se generan en `plugins/SuperLobby/`:

| Archivo | Propósito |
| :--- | :--- |
| `config.yml` | Ajustes generales, idioma, protecciones de mundo, `void-tp`, `jump-pads`, tab, títulos, bossbar, actionbar, MOTD, blacklist de comandos y `disable-tab-complete`. |
| `spawn.yml` | Ubicaciones de spawns, permisos asignados y radios de protección. |
| `items.yml` | Ítems entregados al jugador en el lobby, ranura, permisos, lore, cabezas y comandos. |
| `menus.yml` | Menús GUI configurables, filas, sonidos, cristal de relleno, mundos y comandos de apertura. |
| `board.yml` | Scoreboard animado por mundo, intervalo de actualización, títulos y líneas. |
| `chat.yml` | Formato de chat por grupo de permisos (vía Vault). |
| `announcer.yml` | Anuncios automáticos en chat, BossBar, Titles y ActionBar. |
| `firstjoin.yml` | Bienvenida de primer ingreso: broadcast, mensajes, sonido, efectos, fuegos artificiales, kit, libro y comandos. |
| `infocommands.yml` | Comandos informativos personalizados (por ejemplo `/info`, `/reglas`). |
| `customevents.yml` | Eventos personalizados de entrada/salida por permiso (mensajes, sonido, gamemode, fuegos artificiales, comandos). |
| `messages_*.yml` | Textos traducidos del plugin (`EN`, `ES`, `NL`, `RU`, `ZH`). |

---

## Comandos y permisos principales

### Comandos
| Comando | Alias | Descripción | Permiso |
| :--- | :--- | :--- | :--- |
| `/spawn [nombre] [jugador]` | — | Teletransporta al spawn del lobby (o a uno específico). | `superlobby.use` / `superlobby.admin` |
| `/superlobby reload` | `/sl reload` | Recarga configuraciones, spawns, ítems, menús, anuncios, scoreboard y tab-complete. | `superlobby.admin` |
| `/superlobby setspawn <nombre>` | `/sl setspawn` | Crea o actualiza un spawn en la ubicación actual. | `superlobby.admin` |
| `/superlobby remspawn <nombre\|all>` | `/sl remspawn` | Elimina un spawn específico o todos los spawns. | `superlobby.admin` |
| `/superlobby setspawnpermission <nombre> <permiso>` | `/sl setspawnpermission` | Asigna un permiso requerido para un spawn. | `superlobby.admin` |
| `/superlobby setspawnradius <nombre> <radio>` | `/sl setspawnradius` | Define el radio de protección de un spawn. | `superlobby.admin` |
| `/superlobby openmenu <jugador> <menú>` | `/sl openmenu` | Abre un menú GUI a un jugador en línea. | `superlobby.admin` |
| `/superlobby help` | `/sl ?` | Muestra la ayuda de comandos. | — |

### Permisos base (`plugin.yml`)
- **`superlobby.admin`** *(default: `op`)* — acceso a todos los comandos administrativos.
- **`superlobby.staff`** *(default: `op`)* — bypass de protecciones de lobby (en modo creativo) y de restricciones configurables.
- **`superlobby.use`** *(default: `true`)* — acceso a comandos básicos como `/spawn`.

---

## Notas de actualización para 1.13+ / Paper 26.4

- **Materiales en `.yml` (`items.yml`, `firstjoin.yml`, `config.yml`):** todas las búsquedas por nombre utilizan `CoreMaterial.matchMaterial(...)`. Para evitar advertencias o materiales no resueltos en `1.13+` y **Paper `26.4`**, utiliza nombres modernos (por ejemplo: `SIGN` → `OAK_SIGN`, `GRASS` → `GRASS_BLOCK` o `SHORT_GRASS`, `GOLD_PLATE` → `LIGHT_WEIGHTED_PRESSURE_PLATE`) o asegúrate de que el alias correspondiente exista en `CoreMaterial`.
- **Sonidos y efectos de poción:** en `1.21.3–26.4`, `CoreSoundCompat` y `CorePotionCompat` resuelven estrictamente mediante `Registry.SOUNDS` y `Registry.EFFECT` (incluyendo alias legacy habituales en `firstjoin.yml` como `INCREASE_DAMAGE` → `strength`, `SLOW` → `slowness`, `JUMP` → `jump_boost`, etc.).
- **Protecciones de bloques:** las categorías de botones, puertas, trampillas y vallas se detectan automáticamente mediante `org.bukkit.Tag` en `1.13–26.4` con fallback a listas legacy en `<1.13`.

---

## Licencia y autor

Desarrollado originalmente por **PedroJM96**.
Sitio web: [pedrojm96.com/minecraft-plugin/superlobby](https://pedrojm96.com/minecraft-plugin/superlobby/)
