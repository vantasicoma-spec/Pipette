# CurseForge Draft

## Upload assets

- Mod jar: `ports/neoforge-1.21.1/build/libs/precision_fluid_pipette-1.21.1-neoforge-1.0.0.jar`
- Project icon: `build/curseforge/precision-fluid-pipette-icon.png`

## Project

- Name: Precision Fluid Pipette
- Game: Minecraft
- Class: Mods
- Mod loaders: NeoForge, Forge
- Minecraft versions: 1.21.1, 1.20.1
- NeoForge 1.21.1: 21.1.0 or newer
- Forge 1.21.1: 52.x or newer
- NeoForge 1.20.1: 47.1.x or newer
- Forge 1.20.1: 47.x or newer
- License: MIT
- Categories: Technology, Utility & QoL
- Release type: Release

## Summary

Adds a compact fluid pipette that extracts, stores, and pours fluids in precise amounts up to 1000 mB — a precision alternative to the bucket.

## Description

Precision Fluid Pipette adds a compact tool for working with fluid tanks, machines, and the world.

The pipette can extract, store, and insert precise fluid amounts up to 1000 mB (one full bucket), making it useful when you need to move less than a full bucket or handle small leftover fluid amounts. It also doubles as a precision bucket: when full, it pours the stored fluid as a placed block, and an empty pipette can pick up a fluid source straight from the world.

Right-click a fluid-capable block to extract fluid into the pipette. Right-click a fluid source block (water, lava, mod fluids) with an empty pipette to pick it up like a bucket. Right-click any block while the pipette is full of a placeable fluid to pour the contents into the world. Left-click a compatible block to insert the stored fluid back. Hold Shift and left-click to empty the pipette completely.

The item uses the standard fluid handler capability provided by Forge and NeoForge, so it is designed to work with tanks and machines from other mods without requiring a specific dependency. Its mod id is `precision_fluid_pipette`, which avoids registry conflicts with other mods that already have their own pipette items, such as Mekanism.

### Features

- Stores fluid amounts from 1 mB to 1000 mB
- Works with any Forge/NeoForge fluid-handler compatible blocks
- Supports partial fluid transfer between tanks and the pipette
- Bucket-like world interactions: pick up fluid sources, pour into the world, empty on demand
- Lightweight and focused — adds a single item
- Built for **NeoForge 1.21.1**, **Forge 1.21.1**, **NeoForge 1.20.1**, **Forge 1.20.1**

## Changelog

Initial release.

- Fluid pipette item that stores partial fluid amounts from 1 mB up to 1000 mB.
- Right-click a tank/machine to extract; left-click to insert back.
- Right-click a fluid source block (water, lava, mod fluids) to pick it up like a bucket when the pipette is empty.
- Right-click any block with a full pipette to pour the contents into the world like a bucket (placeable fluids only).
- Shift + left-click empties the pipette completely.
- Shaped recipe: 4 glass panes in a diamond around a bucket.
- Available for NeoForge 1.21.1, Forge 1.21.1, NeoForge 1.20.1, and Forge 1.20.1.

## Upload checklist

1. Open https://authors.curseforge.com/#/projects/create/choose-game.
2. Create a Minecraft Mods project.
3. Fill the project fields above.
4. Upload the project icon from `build/curseforge/precision-fluid-pipette-icon.png`.
5. Upload the primary mod jar from `ports/neoforge-1.21.1/build/libs/precision_fluid_pipette-1.21.1-neoforge-1.0.0.jar`.
6. Set supported version to Minecraft 1.21.1 and loader to NeoForge for the primary file.
7. Upload the additional loader/version files listed below as separate file entries on the project.
8. Set release type to Release.
9. Paste the changelog above and submit for review.

## Additional loader/version files

Build extra CurseForge files from `ports/` when publishing multi-loader support:

- `ports/forge-1.21.1/build/libs/precision_fluid_pipette-1.21.1-forge-1.0.0.jar`: Minecraft 1.21.1, Forge 52.x.
- `ports/forge-1.20.1/build/libs/precision_fluid_pipette-1.20.1-forge-1.0.0.jar`: Minecraft 1.20.1, Forge 47.x.
- `ports/neoforge-1.20.1/build/libs/precision_fluid_pipette-1.20.1-neoforge-1.0.0.jar`: Minecraft 1.20.1, NeoForge 47.1.x.
