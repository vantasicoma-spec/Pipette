# Precision Fluid Pipette

Precision Fluid Pipette adds a compact tool for working with fluid tanks, machines, and the world.

The pipette can extract, store, and insert precise fluid amounts up to 1000 mB (one full bucket), making it useful when you need to move less than a full bucket or handle small leftover fluid amounts. It also doubles as a precision bucket: when full, it pours the stored fluid as a placed block, and an empty pipette can pick up a fluid source straight from the world.

The item uses the standard fluid handler capability provided by Forge and NeoForge, so it is designed to work with tanks and machines from other mods without requiring a specific dependency. Its mod id is `precision_fluid_pipette`, which avoids registry conflicts with other mods that already add their own pipette items (such as Mekanism).

## Interactions

- **Right-click a fluid-capable block** — extracts fluid into the pipette. Supports partial amounts: extracts up to the free space in the pipette.
- **Right-click a fluid source block** (water, lava, mod fluids) — picks up the source like a bucket. Requires the pipette to be empty; fills it with 1000 mB and removes the source block.
- **Right-click any block while the pipette is full of a placeable fluid** — pours the stored 1000 mB into the world as a fluid block, on the clicked face. Only works with fluids that have a placeable block form (`FlowingFluid`).
- **Left-click a fluid-capable block** — inserts the stored fluid back into the target's tank.
- **Shift + Left-click any block** — empties the pipette completely (discards the stored fluid).

## Features

- Stores fluid amounts from 1 mB to 1000 mB
- Works with any Forge/NeoForge fluid-handler compatible blocks
- Supports partial fluid transfer between tanks and the pipette
- Bucket-like world interactions: pick up fluid sources, pour into the world, empty on demand
- Lightweight and focused — adds a single item
- Built for **NeoForge 1.21.1**, **Forge 1.21.1**, **NeoForge 1.20.1**, **Forge 1.20.1** (Java 21 for 1.21.1, Java 17 for 1.20.1)

## Crafting

Pattern:

```text
 G 
G G
 B 
```

`G` is a glass pane, `B` is a bucket.

## Build

```sh
./gradlew
```

Builds all four loader/version JARs into `ports/<port-name>/build/libs/`. See [PORTS.md](PORTS.md) for the full list of supported loader/version combinations and the naming pattern of the output JARs.
