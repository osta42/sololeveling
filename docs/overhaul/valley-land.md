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
