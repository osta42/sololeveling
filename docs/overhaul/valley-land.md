# The green valley (session `valley-land`)

Branch `claude/valley-land-cb55ea`. Steps 1 to 5, 8 and 9 of `docs/MEADOW_VALLEY_BRIEF.md`. Paths and camps (6, 7) belong to `valley-paths`.

## What was built
- **Land.** New rolling ground from the castle's crag to the mountains' foot: long swells, broad hills with one steeper side, low ridges, shallow vales. It climbs a little towards the mountains.
- **No water.** The lakes, ponds, rivers and brook are gone and their basins filled. Where a mountain stream or river reaches the valley it stops at a low bar of boulders and moss and goes underground. The castle's waterfall and pool are untouched.
- **All green.** The valley's biomes (`meadow`, `valley`, `valley_amber`, `valley_crimson`) are four close greens, and the fog is pale blue-grey instead of golden. Larches no longer stand free in the valley.
- **Woods and meadows** in large joined shapes with clearings, thinning gradually towards the castle. Four layers of trees: giants, canopy, small trees, undergrowth. Willows stand in the old basins, now dry hollows.
- **Meadow.** Grass of three heights, flowers in drifts of one family. Yellow only as single flowers.
- **Routes** (`ValleyPaths`). The ring road and the four straight roads are gone. Each route winds from its gate camp to the causeway: north joins west, then west and east join south one after the other.

## Where it lives
| File | What |
|---|---|
| `Valley` | the lock line, the land's shape, where woods stand, open views, biomes |
| `ValleyPlants` | ground and small plants |
| `ValleyFlora` | trees, bushes, rocks, stone rings, the avenue |
| `ValleyPaths` | the routes: for `valley-paths` |
| `CastleMeadow` | only the 40 blocks at the crag's foot |
| `Terrain.old...`, `Flora`, `Land.column` | the old code, kept for the locked columns only |

`CitadelFlora.trees` is now empty but `Citadel` still calls it. The lead can drop that call.

## Choices the owner can change
- A column is locked from 950 out or where `Terrain.mountain` is above 0. Near that line the valley keeps the old ground's height, so no join shows.
- Old trees at the line that reach over a locked column stay whole, larches included. Cutting them would change the mountains.
- Woods are 59%, open land 41% (`Valley.woods`, the `+ 0.115`).
- West is more open, east more wooded. Evergreens are commonest in the north.
- Eight narrow openings in the woods give views of the castle from the routes (`Valley.VISTAS`).
- A few pink blossom trees, in groups only.
- The three stone rings keep their hills, made less round.
- The ground at 280, 0 stays at y 100, because the Citadel takes its level from it.

- Scree follows the real foot of the crag, so it fits `ext-rock`'s new spurs and bays. Fallen rocks take the paler stone of the upper beds. No boulder lies within 20 of the waterfall's pool. Checked in pictures with `ext-rock` and `valley-paths` merged in.

## Results
| Check | Result |
|---|---|
| Locked columns, whole region, land code (`LockCheck`) | 33,674,167 compared, none different |
| Water on the valley's 2,518,089 columns, land code | none |
| Camp list | identical |
| Saved game worlds before and after, seed 1 (`WorldCheck`, the 1,263 chunks the proof makes) | 178,252 locked and 35,489 Citadel columns, none different |
| Water in those chunks of the game world | the castle's pool, and the moat of the southern outer camp (0, 930) |
| Seeds 1 and 2 | same checksum at every site in the region |
| Falls check, both seeds | 1203 of 1203 water columns wet, 68 of 68 drops whole |
| Steps between neighbouring columns | 77% level, 23% one block, 0.03% two, none higher |
| Plants on open ground | 95% of columns |

**Making new land.** In game, the `valley` site took 10 and 14 ms a chunk, against 9.5 and 13 before. Other sessions' games ran at the same time, so read that as "no clear change". Without the game (`LandSpeed`), the new code took about half the old time in the valley proper and about the same near the mountains.

## Pictures
`docs/shots/hollow-crown/valley/`: old on the left, new on the right. `pack-*` are the new land in the whole pack with its shaders. The camera list is `hollowcrown/tools/valley-views.sh`.

Redone after looking: three paths ran side by side at the causeway; too many pink trees; bushes looked brown from afar; woods too thin; earth showed as lines on even slopes; rivers ended in a clean cut edge.

## Not done or not tested
- **Frame rate was not compared with the old land.** The shared shader slot stayed busy. The new land alone, with shaders and another game running: deep forest 14 frames a second on average (lowest 10), falls end 16, south basin 23, causeway 25, wood edge 44, hills 55. Deep forest is worth measuring on a quiet PC. If it is too slow, thin the woods in `ValleyFlora.canopy` and `middle`.
- Camps were not entered or fought in. Their list and heights are unchanged.
- The bare patches at the four gate camps, and the outer camps' moats, are left to `valley-paths`.
- The Citadel seen from across the valley: the pictures' render distance is too short to show it from 430 away.
- The world comparison covers the proof's sites, not every chunk. The land-code check covers the whole region.
