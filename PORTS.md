# Multi-loader ports

This repository hosts every supported loader/version combination as a standalone port under `ports/`. The project root only provides the Gradle wrapper and the aggregating `buildAll` task.

## Targets

| Target | Project | Java | Loader range | Output jar |
| --- | --- | --- | --- | --- |
| Minecraft 1.21.1 NeoForge | `ports/neoforge-1.21.1` | 21 | NeoForge `[21.1.0,)` | `ports/neoforge-1.21.1/build/libs/precision_fluid_pipette-1.21.1-neoforge-1.0.0.jar` |
| Minecraft 1.21.1 Forge | `ports/forge-1.21.1` | 21 | Forge `[52,)` | `ports/forge-1.21.1/build/libs/precision_fluid_pipette-1.21.1-forge-1.0.0.jar` |
| Minecraft 1.20.1 Forge | `ports/forge-1.20.1` | 17 | Forge `[47,)` | `ports/forge-1.20.1/build/libs/precision_fluid_pipette-1.20.1-forge-1.0.0.jar` |
| Minecraft 1.20.1 NeoForge | `ports/neoforge-1.20.1` | 17 | NeoForge/Forge-compatible `[47.1,)` | `ports/neoforge-1.20.1/build/libs/precision_fluid_pipette-1.20.1-neoforge-1.0.0.jar` |

Naming pattern: `<mod_id>-<minecraft_version>-<loader>-<mod_version>.jar`. The `<mod_version>` segment tracks the `mod_version` property in `gradle.properties`, so bumping the mod version updates every jar name automatically.

## Build commands

```powershell
.\gradlew.bat
```

Без аргументов запускается `buildAll` — собираются все четыре порта одной командой (через `defaultTasks` в корневом `build.gradle`). Эквивалент: `.\gradlew.bat buildAll`. При необходимости можно собрать что-то отдельно:

```powershell
.\gradlew.bat -p ports\neoforge-1.21.1 build
.\gradlew.bat -p ports\forge-1.21.1 build
.\gradlew.bat -p ports\forge-1.20.1 build
.\gradlew.bat -p ports\neoforge-1.20.1 build
```

## Notes

- The 1.20.1 ports use Forge-style item capabilities because Minecraft 1.20.1 does not have the 1.21 data component API used by the NeoForge 1.21.1 port.
- The Forge ports use `META-INF/mods.toml`; the NeoForge 1.21.1 port uses `META-INF/neoforge.mods.toml`.
- The 1.20.1 resource pack format is set to `15`; the 1.21.1 resource pack format remains `34`.
