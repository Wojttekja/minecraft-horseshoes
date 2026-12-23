# Horseshoes

A Minecraft 26.4.1 mod (Fabric + Fabric API). Adds horseshoes for horses, donkeys, mules, skeleton horses and zombie horses.
In multiplayer, the mod is needed on the server and on every player's client.

## Crafting

Copper ingots, iron ingots, gold ingots or diamonds (5 of one kind):

```
X . X
X . X
. X .
```

Netherite: diamond horseshoes + netherite upgrade template + netherite ingot in a smithing table.

## Usage

- Put on: right-click a tamed adult horse, use the slot below the armor in the horse's inventory, or use a dispenser.
- Take off: the horse's inventory or shears.
- Horseshoes have the same armor, durability and repair material as boots of the same material.

## Enchantments

Horseshoes accept exactly the enchantments that boots accept, and the enchantments work for the horse
(for example, Frost Walker freezes water under its hooves and Soul Speed makes it faster on soul sand).
Frost Walker is also available in the enchanting table, for both boots and horseshoes, from about level 10 (Frost Walker II from about level 20).
Frost Walker and Depth Strider can be combined on the same boots or horseshoes.
Mending repairs the horseshoes of the horse you are riding, using experience left over after repairing your own gear.

## Building

Requires JDK 25.

- `gradlew build` builds the mod into `build/libs/` and runs the server tests
- `gradlew runClientGameTest` starts the game, rides a horse across a lake and takes screenshots
