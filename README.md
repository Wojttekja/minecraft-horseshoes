# Horseshoes - Paper plugin

A server-side version for Paper 26.4.1. Players join with a regular client and need no mods. The server offers them a small resource pack.
The Fabric mod is on the `main` branch.

Horseshoes are boots with a changed `equippable` component, which only lets horses, donkeys, mules, skeleton horses and zombie horses wear them.
This way the game itself handles every boots enchantment on them, including Frost Walker.

## Installation

Put `horseshoes-paper-1.1.1.jar` in the `plugins` folder and restart the server.

## Crafting

Copper ingots, iron ingots, gold ingots or diamonds (5 of one kind):

```
X . X
X . X
. X .
```

Netherite: diamond horseshoes + netherite upgrade template + netherite ingot in a smithing table.

## Usage

- Put on: right-click a tamed adult horse, use the slot in the horse screen, or use a dispenser.
- Take off: the horse screen or shears.
- Mending repairs the horseshoes of the horse you are riding, using experience left over after repairing your own gear.
- `/horseshoes <copper|iron|golden|diamond|netherite> [player]` gives horseshoes (permission `horseshoes.give`, op by default).

## Horse screen and resource pack

The horse screen is fixed in the regular client, so the plugin opens its own screen with a horseshoe slot instead.
Its slots point directly at the animal's equipment; nothing is copied.

The pack adds the horseshoe icons and the look of the screen. Players who decline it see boots and a plain chest screen, and everything still works.
It can be turned off in `plugins/Horseshoes/config.yml` (`resource-pack.enabled`).

Differences from the Fabric mod: horseshoes are not visible on the hooves, and the screen has no rotating preview of the horse.

## Building

Requires JDK 25: `gradlew build`, the result is in `build/libs/`.

Players download the pack from `dist/` on the `paper` branch of this repository, so that file has to be pushed to GitHub.
After any change in `resourcepack/`, raise `pack_version` in `gradle.properties` and keep the old pack in `dist/`,
because older versions of the plugin still use it.

The screen uses internal server code. If a new Paper version changes it, the plugin falls back to the regular horse screen and says so in the log.
