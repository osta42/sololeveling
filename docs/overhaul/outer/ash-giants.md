# ash-giants: the petrified giants

`WasteGiants.java`, the major landmark `petrified-giants`, about 200 blocks north of the eastern road. A small grove gone to stone: four trees stand, a fifth lies hollow across the front.

## What stands there
Positions are dx, dz from the site's middle (north is -z).

| Tree | Where | Height | Its own shape |
|---|---|---|---|
| The great one | 2, -12 | 50 | Straight, broad crown like antlers; its greatest root arches towards the road, high enough to walk under |
| The wind-bent one | 23, -27 | 44 | Leans east, every limb swept the same way by the west wind |
| The twisted pair | 40, 6 | 38 | Two trunks wound round each other, limbs lifted like a candle stand |
| The snapped one | -27, -6 | about 30 to its splinters | Bark stripped to pale heartwood at the break; its top still hangs on and rests on the ground |
| The fallen one | from -24, 30 to 26, 34 | 50 long, 9 to 10 across | Hollow from its torn-up root plate to the break; walk in at either end, daylight through three holes in its roof |

- **Finds:** a `ruin` chest at the back of the bowl under the greatest root, and a `cache` chest inside the fallen trunk, about halfway.
- **Stone as wood:** bark is basalt, polished basalt and deepslate, laid along the grain. Inside are rings and streaks of bone, dripstone, calcite and tuff, which show wherever a tree is broken.
- **Ground:** the land is not flattened. Trunk feet start below the lowest ground round them, roots follow the land's height, and the fallen trunk's floor follows it smoothed.

## Choices made for the owner, and where to change them
All in `WasteGiants.java`.

| Choice | Where |
|---|---|
| Four standing trees and one fallen, and their places | constants at the top (`GREAT_X` ...) |
| Limbs: height, direction, pitch, length, thickness | the `limbs` tables in `great`, `bent`, `twisted` |
| How limbs grow (wander, rise, wind) | the `Habit` of each tree |
| Bark colours | `OLD`, `SLATE`, `PALE`, `FALLEN` |
| Heartwood colours | `stone` |
| No fences on the twigs, only walls and chains: the one stone fence in the game is dark red and stood out | `twig` |
| No light in the hollow or the trunk; daylight reaches both | - |
| Ash drifts on the windward (west) side of each standing tree | `drift` calls in `dens` |

## For `ash-hostiles`: places to stand (dx, dz)
| Who | Where |
|---|---|
| Guardian of the find | 8, 1: under the greatest root, in front of the hollow |
| Guardian at the fallen trunk | -36, 30 (root plate mouth) or 34, 35 (broken end) |
| Wandering elite | -8, 14: open ash between the great tree and the fallen trunk |
| Watcher | 24, 12: between the great and the twisted tree, seen from the road |

Take the height from the ground there.

## Checked
- The mod compiles with the final code.
- Three rounds of pictures without the game, the last on `ash-land`'s first relief (commit 3de1aa9) with loose trees and boulders kept out of the site: the outline from the road, the great root and the trunk's inside looked right, and roots and feet met the ground in every view.
- Pictures are in `docs/shots/hollow-crown/outer-lands/ash-giants/`. **They show the build one round before the final code.**

## Not looked at or tested (the owner stopped all testing on 2026-12-23)
1. The last changes, compiled but never drawn: a gap opened under the snapped tree's hanging top, the twisted pair set wider apart, a calmer and gentler floor in the hollow, and nothing of ours left low over a road (`onRoad`).
2. `hollowcrown/tools/GiantsCheck.java` compiles but has never been run. It checks for floating blocks, walks the fallen trunk from end to end, checks that both chests can be reached and opened, and looks for blocks on a road. So none of these is proven yet.
3. In the game: nothing. Chest loot, the look of walls and chains, light inside, chunk time.
4. `ash-land`'s relief after 3de1aa9.

## For the lead
- The land's own dead trees and boulders stand inside places, here against the trunks and in the trunk's mouths. The pictures leave them out. `Flora` needs to skip spots with `Waste.near(x, z, 6 + shape.reach)`, and about 25 here to keep the outline clean. A note to `ash-flora` is in the shared folder.
- A pale strip of stone runs under the crown pieces south-east of the fallen trunk. I did not find out whether it is the road or the ash's own rock; `onRoad` clears our blocks if it is the road.
