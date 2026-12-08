# Dual Coords

![Dual Coords icon](src/main/resources/assets/dual-coords/icon.png)

A lightweight, **client-side** Fabric mod for technical players: send your coordinates to chat with the **Overworld ↔ Nether conversion**, keep a searchable list of saved locations, and see **how your nether portals will link** before you light them.

Works in singleplayer and on any server: nothing needs to be installed server-side.

---

## Features

### Coordinates to chat with Nether conversion (`J`)
Press `J` and Dual Coords prints your current position and its equivalent in the other dimension:

```
[Dual Coords] Overworld: 1200, 64, -340  [Save] [Copy]
   → Nether: 150, 64, -43                [Copy]
```

- Conversion uses the vanilla 8:1 ratio and rounds negative coordinates exactly like the game does (`-340 ÷ 8 → -43`).
- **[Save]** pre-fills a command with the exact coordinates from the moment you pressed `J` and an automatic name. Edit the name or just press Enter.
- **[Copy]** copies `x y z` to the clipboard, ready for `/tp` or Discord.

![Chat](docs/chat.png)

### Saved locations menu (`K` or Mod Menu)
- **Search** by name as you type.
- **Sort** by distance, name or newest.
- **Distance** from your position, including across dimensions: from the Nether you see how far your Overworld base is in Nether blocks (marked with `≈`).
- **Create, edit and delete** locations. Double-click a row to edit; click *Delete* twice to confirm.
- Each row shows the coordinates and their Overworld/Nether conversion.

![Menu](docs/menu.png)

### Nether portal link detector
Mark a location as a portal (it is detected automatically when you save near portal blocks) and Dual Coords simulates the vanilla linking rules between your saved portals:

| Status | Meaning |
|---|---|
| ✔ ⇄ **Name** | Linked both ways. |
| ⚠ → **Name** | Conflict: it goes to a portal that leads somewhere else. The tooltip shows where to build for an exact link. |
| ✚ no partner | No saved portal in range: the game will create a new one. The tooltip shows the exact spot. |

Rules used (Java Edition): the arrival point is your position converted to the other dimension, the game searches a ±16 block square when arriving in the Nether and ±128 when arriving in the Overworld, and picks the closest portal.

> **Limitation:** the detector only knows about portals you have **saved**. Portals that exist in the world but are not in your list are not taken into account.

![Portals](docs/portals.png)

---

## Controls

| Key | Action |
|---|---|
| `J` | Send coordinates to chat |
| `K` | Open the saved locations menu |

Both can be rebound in *Options → Controls → Key Binds → Dual Coords*.

## Commands (client-side)

| Command | Description |
|---|---|
| `/dualcoords save <name>` | Save your current position |
| `/dualcoords add <x> <y> <z> <name>` | Save specific coordinates in the current dimension |
| `/dualcoords list` | List saved locations in chat |

## Storage

Locations are saved per world / server in:

```
.minecraft/config/dual-coords/sp_<world>.json   (singleplayer)
.minecraft/config/dual-coords/mp_<server>.json  (multiplayer)
```

Plain JSON: easy to back up, edit or share.

## Requirements

| Dependency | |
|---|---|
| Minecraft | 26.4, 26.3 (26.2 and 26.1 coming soon) |
| Fabric Loader | 0.20.1+ |
| Fabric API | Required |
| Mod Menu | Optional (adds a button to open the menu) |

## Languages

English, Español (España), Español (México).

## Building

Requires Java 25.

```bash
./gradlew build
```

The jar is generated in `build/libs/`.

## License

All Rights Reserved © jeancarlotecno09-ship-it
