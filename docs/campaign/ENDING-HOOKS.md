# What chapters 6 to 8 can hold on to

Found in the code of Hollow Crown and Solo Leveling on 1 January 2027, and nothing of it changed. What these things *mean* in the story is **(kept back)**; the builders' page is `SEALED.md`.

## The ground
- Everything within about 3,000 blocks of 0, 0 is made by Hollow Crown's own code: **the same coordinates on every seed, also on 3220.** `com.hollowcrown.Terrain.height(x, z)` gives the land's height without loading anything. Land level 85 at the mist, 100 in the middle.
- The campaign does not compile against Hollow Crown. It asks through `com.sololeveling.Explored` (public) and, for the Citadel, `com.hollowcrown.CitadelState` by reflection.
- **The mist** (`FogWall`): a ring about 40 thick at 3,000. It lets in whoever has the skill Mistward, which comes by itself at **level 85** (`Mistward.LEVEL`). `FogWall.lifted(player)`.
- **Four roads** lead in. Route 0, the King's Road, comes from the west, from where chapter 5 ends. Points on it: `Waste.beside(0, distance, aside)` gives x and z.
- **Camps on each road,** with a fire: at 2,900 (`pass-edge`), 1,570 (`pass-foot`), 930 (`pass-mouth`), 322 (`pass-gate`). `CitadelState.place(name)` gives x and z of camps and places.

## Places in the ash the chapter uses
| Place | x, z | Reach | What is there |
|---|---|---|---|
| `caravanserai` | -2080, 300 | 36 | Walls, rooms with beds and fires; nothing hostile inside |
| `waiting-town` | -1500, 1250 | 64 | One street east to west, two lanes, 16 houses, 10 tents, one crooked inn 30 high whose chimney smokes; guarded |
| `rays-shoal` | -2380, -560 | 48 | A dry pool six deep with five rocks; Vael. The way in is from the south |
| `steam-terraces` | -1960, -900 | 34 | Warm water that heals, no guards |
| `open-graves` | 1700, 960 | 46 | Crake, the second Lord that is built. Not on the road |
| `cistern-deep` | -760, 2010 | 46 | Side trip |
| `windmill-row` | -650, 2520 | 44 | Side trip |
| `unfinished-king` | -1250, -2250 | 50 | Side trip |
| `headstone-quarry` | 2380, -640 | 52 | Side trip |
| `pale-kneel` | 1200, -2150 | 46 | Seen and not explained **(kept back)** |
| beacons | NW -1850, -1700 · NE 1600, -2050 · SE 1233, 2152 · SW -2229, 1471 | 16 | Watch fires |

`Explored.where(name)` is the middle of a place on its ground, `seen(hunter, name)` is saved once somebody has been within reach + 60 (in the valley + 24).

## Vael
- Called `vael`, body `solo_leveling:ava_lord`, 27,000 health. Rises when a hunter is within 176 blocks; gives up when nobody has been on the ground for 20 seconds; comes back 144,000 ticks after its fall. **Not on Peaceful.**
- **Won:** `Explored.beaten(hunter, "vael")`, saved for each hunter.

## The Citadel
`F`, the height of its ground floor, is `Terrain.height(280, 0) + 20` (`Palace.Y0 + 20`).

| Bit | Fight | x, z | Height |
|---|---|---|---|
| 0 | The Gate Warden on the causeway (from the west: the great blossom) | 0, 168 | on the ground |
| 1 | The Possessed Paladin, courtyard | 0, 58 | F + 1 |
| 2 | The Aptrgangr, great hall | 0, -4 | F + 1 |
| 3 | The Fractured Apostle, chapel | 2, 2 | F + 25 |
| 4 | The Withered Abomination | 0, -16 | F + 65 |
| 5 | Maledictus, throne room | 0, 10 | F + 97 |

- A boss stands up when a hunter is within 12 to 18 blocks and seven of its height, and is taken away when nobody is within 96.
- **Won:** `CitadelState.fallen(level)`, one bit each, for the whole world; 63 is all six. A bell where each fell brings it back for practice: the bit stays.
- **The way down:** crouch on the carved stone in the great hall (0, -16) to the vault; once all six have fallen, crouch on the middle of the vault to the lift hall (F - 40, the stone at z 19), where the car stands at 0, 0.

## The floors
- `com.sololeveling.Floors`, public. Twenty, in a world of their own. Nobody dies there: who falls is back in the lift hall.
- **Cleared:** `Floors.claimed(Sys.data(hunter), n)` for this hunter, `Floors.cleared(server)` for the world. `Floors.floor(hunter)`: where one is now, 0 for none.
- **How a floor opens:** floor n can be started when `n <= cleared + 1`. `Floors.setCleared(server, n)` is public, so the campaign can open the next floor of its road **without changing the mod:** it raises the number to one below it and never lowers it. What lies between stays open and still pays its first reward, because that is kept for each hunter on its own.
- **Weak spot:** after a win the mod offers the floor after it, not the road's next. Harmless (any order is allowed), but the goal line then says another number than the question. See "wishes" below.

## The ending
- It runs by itself as soon as floor 20 is won: `KingsBell.last`. What happens then is **(kept back)**.
- **One can tell:** `Floors.cleared(server) >= 20`. From then on the bell never rings by itself.

## How the campaign listens
It looks, twice a second, instead of waiting for a message: has the bit, the Lord or the floor been won? So it does not matter whether something was done before its step, in a game before this one, or out of order; nobody stands before a goal they have already reached.

Scenes of the stage only go on in the overworld. While the hunter is on a floor they stand still, and **no line of the campaign is ever said inside a floor or a gate.**

## Spots
`/campaign build ending` sets `ash.*`, `vale.*`, `keep.*` and `lift.*`. Nothing is built. If nobody calls it, they are set the first time a hunter reaches chapter 6, and once more exactly when the hunter comes near and the land is there.

## Wishes to the two mods (nothing changed)
1. `Floors.ask`: the question after a win could offer what the campaign names as the next floor.
