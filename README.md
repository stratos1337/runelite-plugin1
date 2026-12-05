# Plugin1

A sideloadable RuneLite plugin starter scaffolded from the official [example-plugin](https://github.com/runelite/example-plugin) template.

## Features

- **Prayer protection overlay** — Protect from Melee / Magic / Missiles icon on known boss attack anims/projectiles (incl. Fight Caves TzTok-Jad + Inferno JalTok-Jad). **Movable:** pick a snap corner in config, or hold **Alt and drag**; RuneLite saves the position. Enable **Prayer overlay preview** to drag between attacks. Tile overlays stay world-fixed.
- **Tile movement indicators** (`OverlayLayer.ABOVE_SCENE`) — highlights dangerous / safe tiles for boss and slayer movement mechanics while they are active. **Jad is prayer-only** — there are no tile hazard overlays for Fight Caves / Inferno Jad (the fight is overhead-prayer based).

### Tile mechanics currently wired

| Content | Highlights |
| --- | --- |
| **Vorkath** | Acid pools (proj 1483 + ground object), tick fire (1482), 3×3 bomb (1481), spawn (1484); player true tile while acid/mechanic active |
| **Alchemical Hydra** | Poison proj 1644 + landed pool GFX; lightning 1664/1665 |
| **Hunllef** | Tornado crystal NPC true tiles (9025 / 9039); anim 8418 arms helper |
| **Cerberus** | Lava pool proj 1247 landings |
| **Olm** | Acid 1354, firewall 1347/1348, crystal fall 1357, burn 1349, crystal bomb travel 1352; chat power cue logged |
| **Zebak** | Wave NPC true tiles (11738/11739) |
| **Ba-Ba** | Cracked boulder / rubble NPCs; rockfall GFX 2250–2252 |
| **Nightmare** | Spores 37739 (3×3), blossom/safe segments 37743–37745, unsafe segments, husks |
| **Muspah** | Darkness safespot marker (region 11330 @ 28,29) |
| **Demonic Gorilla** | Boulder proj 856 |
| **Zulrah** | Toxic cloud object 11700 (3×3) |
| **Mad Angel** | Bomb projectile landing |

TODOs remain for DT2 / Araxxor / Inferno blob orb / Muspah spike NPC IDs / Zebak poison ground objects (see research docs).

## Develop / run locally

Requires **JDK 11+** (the project compiles with `--release 11`).

```bash
./gradlew run
```

This launches the RuneLite client in **Developer Mode** with this plugin loaded as a builtin.

Jagex account login: follow [Using Jagex Accounts](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts).

### How to see tile indicators in-client

1. Run `./gradlew run` and log in.
2. Open **Configuration → Plugin1** and ensure **Tile / movement indicators** is enabled (on by default). **Prayer overlay** is a separate toggle.
3. Enter a wired fight (easiest smoke checks):
   - **Vorkath** — during acid phase, red tiles on pools + yellow player true tile; bomb shows a 3×3.
   - **Hydra** — poison splash / lightning tiles light up when specials fire.
   - **Gauntlet Hunllef** — cyan outlines on tornado crystals.
   - **Nightmare** — red spore footprints, green blossom/safe segments, cyan husks.
4. Optional: enable **Developer Tools → Graphics objects / Game objects** to verify IDs against the overlays.

Prayer overlay continues to work independently. Placement: **Configuration → Plugin1 → Prayer overlay placement**, or **Alt-drag** (persisted by RuneLite). For **Jad**, enable **Prayer overlay** (on by default): icons fire ASAP from attack animations (2652/2655/2656 or Inferno 7590/7592/7593); matching spit projectiles 448/449 and Fight Caves range GFX 451 confirm/extend. Stale mismatched secondaries after an attack ends are ignored so the icon clears instead of flickering to the wrong style.

Alternatively, enable Developer Mode in the RuneLite client and sideload the plugin from the Plugin Hub external plugins flow, or use `./gradlew shadowJar` and load the built jar.

## Build

```bash
./gradlew compileJava test
# or
./gradlew build
```
