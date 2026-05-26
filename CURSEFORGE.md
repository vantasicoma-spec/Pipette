# CurseForge Draft

## Upload assets

- Mod jar: `ports/neoforge-1.21.1/build/libs/precision_fluid_pipette-1.21.1-neoforge-1.0.0.jar`
- Project icon: `build/curseforge/precision-fluid-pipette-icon.png`

## Project

- Name: Precision Fluid Pipette
- Game: Minecraft
- Class: Mods
- Mod loader: NeoForge
- Minecraft version: 1.21.1
- NeoForge version: 21.1.0 or newer
- License: MIT
- Categories: Technology, Utility & QoL
- Release type: Release

## Summary

Adds a compact fluid pipette that can extract and store any fluid amount up to 1000 mB.

## Description

Precision Fluid Pipette adds one small tool for working with fluid tanks and machines. The pipette stores partial fluid amounts, from tiny values like 1 mB to a full 1000 mB bucket.

Right-click a fluid-capable block to extract liquid into the pipette. Left-click a compatible block to insert the stored fluid back.

The item uses NeoForge's standard fluid handler capability, so it is designed to work with other mods' tanks and machines without depending on a specific mod. Its mod id is `precision_fluid_pipette`, which avoids registry conflicts with mods that already have their own pipette items, such as Mekanism.

## Changelog

Initial release for Minecraft 1.21.1 with NeoForge 21.1.0 or newer.

## Upload checklist

1. Open https://authors.curseforge.com/#/projects/create/choose-game.
2. Create a Minecraft Mods project.
3. Fill the project fields above.
4. Upload the project icon from `build/curseforge/precision-fluid-pipette-icon.png`.
5. Upload the mod jar from `ports/neoforge-1.21.1/build/libs/precision_fluid_pipette-1.21.1-neoforge-1.0.0.jar`.
6. Set supported version to Minecraft 1.21.1 and loader to NeoForge.
7. Set release type to Release.
8. Paste the changelog above and submit for review.

## Additional loader/version files

Build extra CurseForge files from `ports/` when publishing multi-loader support:

- `ports/forge-1.21.1/build/libs/precision_fluid_pipette-1.21.1-forge-1.0.0.jar`: Minecraft 1.21.1, Forge 52.x.
- `ports/forge-1.20.1/build/libs/precision_fluid_pipette-1.20.1-forge-1.0.0.jar`: Minecraft 1.20.1, Forge 47.x.
- `ports/neoforge-1.20.1/build/libs/precision_fluid_pipette-1.20.1-neoforge-1.0.0.jar`: Minecraft 1.20.1, NeoForge 47.1.x.
