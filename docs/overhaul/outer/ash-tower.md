# ash-tower: the sunken tower (`sunken-tower`, `WasteTower.java`)

A great bell tower that sank to its third storey and leans east. Its crown is broken, its side turret lies beside it, and its bell went down through every floor into the hall at the foot, where it still lies in black water.

## What was built
Everything is described upright in the tower's own frame and read through the lean, so courses, string lines, windows, floors and stairs all tilt together.

| Part | Height in the tower's frame | What is there |
|---|---|---|
| Crown, belfry | +24 to about +40 | tall pointed openings, highest on the leaning side, torn open to the north-west |
| Upper floor | +20 | half gone, open to the sky, a lookout over the road |
| Torn floor | +10 | one cold lamp in the tear, meant to be seen from the road at night |
| Way in | 0 | the great north window, level with the ash, over a drift |
| Ringers' room | -10 | barrels, a table, ash through the packed windows |
| Tomb | -20 | a stone tomb half under ash, a chest (`cache`) |
| Hall | -31 | eight piers with pointed arches, a walk round them, the bell, water on the low side, an apse to the south with the `vault` chest |

One stair makes a turn between each two floors, in half-block steps. The floors have a hole one above the other where the bell fell; one can look down it, and fall down it.

Outside: a high drift on the windward west side, the ground scoured under the lean, the turret broken in two to the north-east with its slate cap, six pieces of the crown sunk in the ash.

## Choices made for the owner
All are constants or one line in `WasteTower.java`.
| Choice | Where |
|---|---|
| Leans 12 degrees, due east, so it is seen side on from the road | `LEAN` |
| The floors tilt too | the frame (`a`, `h`) |
| A bell tower; the fallen bell is the hall's centrepiece, dark bronze | `bell()` |
| Shallow water in the hall. It stands level, which shows how far the tower leans | `SHORE` |
| The entrance looks north, and the stair also goes up two floors | `window()`, `FLOORS` |
| A second, small chest (`cache`) by the tomb | `furnish()` |
| Soul lanterns only | `furnish()` |

## For `ash-hostiles`: where guardians could stand
Offsets from the site's middle (`Waste.site("sunken-tower")`, 102, -1969): x east, z south, feet height above `WastePiece.y0 + 1`. World values are for today's ground (feet at 95 + height). All are reachable, with 2.9 blocks of headroom.
| Place | x, height, z | World | Role |
|---|---|---|---|
| Hall, before the apse | -6, -30.5, 6 | 96, 64.5, -1963 | the strongest, between the bell and the chest |
| Hall, east of the apse | -2, -31.5, 10 | 100, 63.5, -1959 | flank |
| Hall, west of the apse | -11, -29.5, 10 | 91, 65.5, -1959 | flank |
| Hall, foot of the stair | -6, -30.5, -11 | 96, 64.5, -1980 | behind whoever comes down |
| Tomb | -4, -19.5, -5 | 98, 75.5, -1974 | by the tomb |
| Ringers' room | 1, -10.5, -2 and 0, -9, 3 | 103, 84.5, -1971 and 102, 86, -1966 | one or two |
| Way in | 3, -0.5, -2 | 105, 94.5, -1971 | first sight from the window |
| Lookout | 8, 18.5, -2 | 110, 113.5, -1971 | an archer |

## What was checked
- Pictures without the game, six rounds: from the road, close from all sides, a cut through the middle, each floor.
- The walk, block by block, with collision shapes and 1.8 blocks of headroom: from the ash through the window to every floor, both chests and back. The way in and most of the stair go without a jump; two places on the stairs need a hop of one block or less.
- No block hangs loose, no loose ash lies over air. Hall floor at y 62 to 67 today (`y0` - 27 to -33), so it stays above 20 as long as the ground here is above 55.
- Block light: a few dark corners on purpose; no room without a lamp.

## For the lead
- **Not seen in the game yet.** The game slots were held for the owner's play. The views are ready to run: `road 1 95 -2128 -32 -6`, `near 96 99 -2016 -8 -16`, `west 62 101 -2001 -46 -10`, `door 102 97.5 -1987 0 2`, `f0 104 98.5 -1974 15 18`, `f1 101 88.5 -1974 5 18`, `f2 98 78 -1974 5 18`, `hall 96 67.5 -1979 0 8`, `apse 96 66 -1965 0 5`.
- Pictures: `docs/shots/hollow-crown/outer-lands/ash-tower/` (road, close, door, cut, ringers-room, hall), all drawn without the game.
- The land's own dead trees and boulders stand close to the tower and between it and the road; from some spots on the road they cover it. `ash-flora`: a few are half buried in its drifts now; please keep them out of the site's reach and thin on the line to the road (north-north-west).
- `.git/slot-1.lock` has been empty since 23:11 (see the shared notes); I left it.
