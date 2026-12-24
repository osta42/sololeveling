# ash-arch: the broken arch

`WasteArch.java`, site `broken-arch` (-2093, -138), about 100 blocks north of the west road at its nearest and 210 where a traveller first has it before them. Coordinates below are dx, dz from the site's middle, heights over `base` (the mean ground under the eight piers), so the build rises and sinks with the land.

## What stands there
The end of a vaulted gallery that ran east and west, two rows of piers 28 apart, bays of 25.
- **South row (dz 14), the outline from the road.** Four piers. The first two arches still stand: true half circles in three stepped orders, crown of the ring 40 over the ground, walk on the cornice at 42. Over the second bay a piece of the upper window wall reaches 56, with sky through it. The third span is missing: springing stones hang out from both sides, and the last pier stands alone. Outline from west to east: horn, two arches, peak, gap, lone pier.
- **North row (dz -14).** Stumps 11, 18, 7 and 25 high. The third toppled north and lies drum by drum. The first stones of the vault's ribs still lean out over the hall.
- **The missing span** lies under its gap and out towards the road, in curved stretches of arch with their joints, not as loose rubble.
- **The drift.** One dune 14 high with its crest across the west bay, long to the west, steeper and hollowed to the east; small ones behind the wind of each pier. Its ash joins the land with thin layers, and it is nothing at the edge of the site.
- **Floor**: worn slabs in the hall where the drifts leave it bare.

## Why go in
A small door in the hall's side of the second pier (-9, 9) leads to a stair of whole steps, with slits to the south, up to the walk. West along it the wall ends in a ledge with a `vault` chest and a cold blue lamp: the view goes back to the fog. Below, by the fallen crown of the missing arch, a `ruin` chest at (27, 25).

## Choices made for the owner
| Choice | Where to change it |
|---|---|
| Pale dressed stone (calcite, polished diorite, damp andesite) over a dark core (cobbled deepslate, tuff, deepslate). The core shows only where a wall is broken or has lost its facing | the block names at the top, `face`, `core` |
| How the wall ends, left to right | `SKY`; stumps `STUMP` |
| How far the broken springers reach | `stands`, the numbers after `reach` |
| Where the facing has come away | `scar` |
| Drift height and crest | `heap` |
| Whole stones fall (4 long, 2 high, joints staggered), never single blocks; whatever is left unsupported is taken away | `stands`, `settle` |
| Fallen pieces: place, tilt, size | `fallen` |

## Places for a guardian (dx, dz; world x, z)
| Place | dx, dz | World | Clear radius |
|---|---|---|---|
| In the hall, before the door | 9, 0 | -2084, -138 | 6 |
| The forecourt, between the road and the arches | 9, 33 | -2084, -105 | 7 |
| Behind the gallery, by the toppled pier | 30, -33 | -2063, -171 | 7 |

## Checked
- **Climb**: a walker's route was searched cell by cell with the blocks' real shapes and head room, from open ground at (0, 45) to both chests, walking only, no jumps. It works on this branch's land and on the new dunes of `ash-land` (their pushed branch, tried without merging).
- **Support**: no powder, loose ash or lamp without a solid block below; stone the breaks left hanging is removed by `settle`.
- **Land**: footings, door and stair take their heights from the ground, so new dunes do not break them. The stair spreads its steps over as many turns as the rise needs.
- **Guardian places** measured on the dunes of `ash-land`.
- **Looked at** with the drawing tool over four rounds, the last on the dunes of `ash-land`. After those pictures the vault ribs were made longer: walked and support-checked, not yet drawn. The mod's own Gradle compile was still queued. Those pictures show the mod's own ash layers with a stand-in texture.
- **Not checked**: no game run was made. Light, the loose ash's own look, night and shaders wait for the test after the merge.

## For the lead
- Dead trees and boulders of the plain still stand inside the gallery (one in the second arch, one in the hall). `ash-flora` should keep out of `Waste.near(x, z, 0)`; nothing here removes them.
- `site.reach` 46 holds the drift short at its west foot. It joins well with the dunes of `ash-land`, so no change is needed.

Pictures: `docs/shots/hollow-crown/outer-lands/ash-arch/` (from the road at 200 and at 100 blocks, close, the ledge towards the fog, above, from the north), on the dunes of `ash-land`.

## Untested, for later
The owner stopped all testing on 2026-12-23 (play-testing on this PC). Still to do: a picture of the longer vault ribs (from the hall and from the north); the first look in the game (light, loose ash, the lamp at night, shaders); both chests opened in the game.
