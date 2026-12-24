# ash-land: the Greywaste's relief

Code: `WasteLand.java` (the shapes), `Waste.java` (`lands`, `raise`, how places hold the ground), `tools/PlanMap.java` (map), `tools/AshView.java` (the bare land from eye height, 700 blocks far), `tools/AshCheck.java` (the check). Pictures: `docs/shots/hollow-crown/outer-lands/ash-land/`.

Pictures: `map.jpg`; `close-from-above.jpg` (640 blocks across, `crater-hold` 320); `far-views.jpg` (the bare land, coloured by the functions below, not the final ground); `in-blocks.jpg` (real blocks, with the old ground, trees and boulders still on them). The thin dark lines in the last are steps of an eighth of a block under the drawing tool's low, hard sun; there are no whole-block lines. A shader pack with sharp shadows may show them faintly: look at that in the game test.

## What was built
One slow swell (up to 5 blocks) lies under everything but the flats. On it, by `Waste.lands`:
| Land | Shape | Where to change it (`WasteLand`) |
|---|---|---|
| Dunes | Crescents by one wind (from the west, a little north of it): long back, sharp crest, steep lee between two horns. Two sizes, 8 to 15 and 2 to 6 high, gathered into seas with quieter ground between. Low ash waves run between them | `dunes` |
| Ridges | Long bent spines in families that lie much the same way: loose talus below, steeper rock above, a narrow top to walk on, saddles as passes. Two sizes, 12 to 25 and 4 to 12 | `ridges`, `spines` |
| Channels | A net of winding valleys that never cross themselves, 6 to 14 deep, floors 10 to 30 wide, side gullies running in. Three ledges where the rock is hard, smooth banks elsewhere | `channels` |
| Craters | 16 to 70 across, a level middle with a small heave in it, a rim high on one side and breached on another. Young ones cut old ones | `craters`, `crater` |
| Flats | About 3 below their neighbours and dead level: the plain's own roll is taken out again | `make` |
| Buried | Hummocks 1 to 8 high along or across one lost street plan, each with a drift trailing down the wind. Whole quarters lie deeper or empty | `buried`, `houses` |

Nothing repeats: every dune, ridge, crater and hummock takes its own place, size and bend from its square of the map (`Cells`, worked out once each).

**The great channel** (`GREAT`, a drawn line from about 390, 1945 to -800, 2090) is the one shape set by hand. It runs under the south road at `channel-bridge` and on past `rock-crack`, which stands in a steep rocky bank of it.

**Kept quiet:** within 90 blocks of a road ridges and craters fade out, dunes and channels shrink to a third; within 150 blocks of the eight edge camps all relief shrinks to 15 percent. Both edges fade by `Terrain.wasteFade`, as before.

## For the other sessions: ask the land
All pure, 0 to 1, already 0 where a place holds the ground level. A column is worked out once and remembered per thread, so calls are nearly free.
| `WasteLand.` | Means |
|---|---|
| `crest`, `lee`, `trough` | a dune's sharp top line, its steep sheltered side, the low bare ground between dunes |
| `spine` | ridge: 1 along the top |
| `floor`, `bank`, `hard` | channel floor; its side; the part of the side that is terraced rock |
| `rim`, `bowl` | crater edge; 1 in a crater's middle |
| `flat`, `mound` | level crust; top of a hummock |
| `land(x, z, kind)` | `Waste.lands`, remembered |
| `WIND_X`, `WIND_Z` | where the wind blows to |

## Choices made for the owner
- One wind for the whole Greywaste, so dunes and drifts agree everywhere.
- Ridges may be steep: about 1 percent of their ground is steeper than 1 in 1. Saddles and ends give a way over or round.
- A levelled place now sits at the average height of its ground, not the height of its one middle column.
- Dunes stop at about 15 high; higher ones would hide the landmarks.

## Checked
`AshCheck` (javac it with the mod's classes, then `java -cp <classes> com.hollowcrown.AshCheck`; exit code 1 on a broken rule), all rules pass:
- Roads from the forest's foot to the fog, bridge span left out: steepest 0.15 along the middle line, 0.25 anywhere within 6 blocks (limit 1 in 3).
- Forest's foot and fog wall: relief exactly 0; steepest ground in the last 100 blocks before the fog 0.16.
- Borders: a land's share changes by at most 0.03 from one block to the next.
- Two-block steps on 0.05 percent of the ground, all on ridges, rocky channel banks and a few crater walls; none in dunes, flats or buried land.
- `channel-bridge` 9.6 deep, 26 wide halfway up; `crater-hold` 60 across, rim on average 10.8 above the bowl; `rock-crack` bank 9.6 high, rock; every levelled place within 1 block of level over its inner part.
- Time, one thread, old formula against new, taking turns on a busy PC: heights about 0.6 ms a chunk both; the whole land step about 1.07 before, 1.17 now.

Not checked here: the game itself (left for the test after the merge).

## For the lead
- `Land.waste` still paints by the old `Terrain.wasteSwell`, which no longer matches the relief. `ash-ground` should use the functions above; then `wasteSwell` and `wasteRidge` can go from `Terrain`.
- `make` takes the plain's own roll out of the flats with a copy of the line in `Terrain.base` (`2.5 * fbm(x / 140, z / 140, 61, 3)`). Change both together.
- `broken-arch` and `petrified-giants` stand on natural ground, so their footings must ask `ground` at every column.
- `slot.sh`: a slot folder left without its `pid` file is never freed. `slot-1.lock` was in that state at 23:19 on 2026-12-23, leaving three slots of four.
