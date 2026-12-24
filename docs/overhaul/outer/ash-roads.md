# The four roads of the Greywaste (ash-roads)

The old stone roads now lead somewhere: a level bed, two dark kerbs, blue fire to steer by, signposts to every place, and faint trails to the near ones.

## What was built
- **The road.** About 5 wide with kerbs. Paved, cracked and sunken, or drifted over; ash lies across it in tongues. The kerbs are dark deepslate, standing half a block proud in runs, so two lines lead on even where the paving is gone. Level from side to side, rising in half blocks (slabs) or loose ash in eighths, with the ground at its edges eased back to the land.
- **Beside it**, 115 pieces placed by hand in uneven steps: 23 signposts, broken milestones, cairns, dead lamps (an empty chain, no head, or fallen), lamps still lit in blue, bowls of blue fire, four bases of fallen statues, two broken wagons.
- **Signposts.** 57 boards with a name, an arrow and the distance in paces. Every place in `Waste.SITES` and all twelve outer camps are named at least once, at the point of the road nearest to them.
- **Side trails** to the seven places within 300 blocks of a road: darker trodden ash, and small stones set beside it.
- **Eight stubs of older roads** that wear out 30 to 50 blocks from the road.

## Choices made for the owner
| Choice | Where to change it |
|---|---|
| Blue fire is the old kingdom's, a warm lantern is the hunters'; so signposts are timber with a warm lantern | `WasteRoadside.signpost`, `lamp`, `bowl` |
| What stands where, and what each post names | `Camps.ROADSIDE`, one line per road |
| The names on the boards (Broken Arches, Stone Trees, The Ring, Gatehouse Camp ...) | `WasteRoadside.NAMES` |
| Distances on the boards, in paces | end of `WasteRoadside.signpost` |
| How much of the road the ash has covered | `Land.wasteRoad` (the `tongue` line; the kerbs in the `run` line) |
| How far the bed may cut or fill: one block | `WasteRoads.CUT` |
| Trails reach places up to 300 blocks away | `WasteRoads.TRAIL_REACH` |
| Older roads | `WasteRoads.STUBS` |

`WasteRoadside.java` is a new file, split from `WasteRoads.java` for size.

## What was checked
`tools/road-check.sh` builds every chunk along the four roads without the game. Last full run, on the old ground: all well.
- Each road can be walked from the forest's foot (1,600) to the fog wall (2,985) without a jump. Ground inside places and camps is taken as passable, because it is their builders'.
- Every ten blocks of road show at least 26% stone; about 80% on the whole.
- Every signpost stands on whole blocks, has all its boards, and every board has words. Every place and outer camp is named.
- No piece stands in a place's or camp's reach, and none hangs low over the road.

An almost identical version (a little more drift) was also run on `ash-land`'s new ground, with its `WasteLand` and `Waste`: walkable the whole way, one stretch of ten blocks at 24% stone. The road near the palace (`waste == false`) gives the same result as before for all 18,867 columns compared.

## Not tested yet
Testing was stopped on 2026-12-23 while the owner plays. The last changes only compile: kerbs raised in runs instead of everywhere, more kerb stones in the drifts, a slimmer signpost, and a cairn where a third wagon stood on the south road. To do once testing is allowed again:
1. `bash hollowcrown/tools/slot.sh bash hollowcrown/tools/road-check.sh`, before and after the merge.
2. `bash hollowcrown/tools/test-game.sh :hollowcrown:runShotsClient -Pviews=hollowcrown/tools/road-views.txt -Pwait=300`. **The game has not been run at all.** Look at: words and arrows on the boards, blue lamps and fire at dusk, the side trails (the drawing tool shows all loose ash in one colour), the wagons' wheels.
3. New pictures. Those in `docs/shots/hollow-crown/outer-lands/ash-roads/` were drawn on `ash-land`'s ground **before** the last changes; that tool does not draw sign boards or lamp light.

## For the lead
- `Camps.SIGNS` now holds everything that stands beside the roads, not only signposts, so `Camps.near` keeps trees and finds off all of it.
- `Land.road` with `waste == true` is also used by `RangeGround` for the last of the forest, so the same stones start there.
- Inside the reach of `old-crossroads` and `channel-bridge` the road is only `Land.road`'s plain stones, without bed, slabs or raised kerbs.
- If a place moves, its boards and trail follow by themselves; the signpost that names it is placed by hand in `Camps.ROADSIDE`.
