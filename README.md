# Precision Fluid Pipette

A small NeoForge 1.21.1 mod that adds one fluid pipette item.

## Features

- Stores any fluid amount from 1 to 1000 mB.
- Uses the standard NeoForge fluid handler capability for compatibility with tanks and machines from other mods.
- Right-click a fluid-capable block to extract fluid.
- Left-click a fluid-capable block to insert the stored fluid back.
- Uses a unique namespace, `precision_fluid_pipette`, so it does not conflict with Mekanism or other mods that also add a pipette.

## Crafting

Pattern:

```text
 G 
G G
 B 
```

`G` is a glass pane, `B` is a bucket.

## Build

Use Java 21 (Java 17 for the 1.20.1 ports) and run:

```sh
./gradlew
```

The built mod jars will be in `ports/<port-name>/build/libs/`. See [PORTS.md](PORTS.md) for the full list of supported loader/version combinations.
