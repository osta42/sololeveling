# camp-foot-a: the stranded caravan and the fighting pit

Files: `FootCaravan.java` (`pass-foot`), `FootPit.java` (`verdant-foot`), and one new file the brief did not name, `FootFrame.java`: what the two share (pieces drawn in their own frame, worn ground, walls that follow the land, joined fences). Nothing else was changed.

## Built
**`pass-foot`, the caravan.** Five wagons of different makes and a handcart, drawn into a rough ring:
| Wagon | State | Cargo |
|---|---|---|
| Great tilt wagon (left) | one side of the canvas torn open, bows showing | provisions: barrels, hay |
| Boarded wagon (back) | whole; slate roof, lookout floor and a mast with rags | bunks, boxes |
| Bare tilt wagon (back right) | bows and rags only, one wheel gone, axle on a stone | raw copper |
| Freight dray (right) | front axle broken, bed down on the ground | timber, dressed stone |
| Overturned wagon (front right) | on its back, wheels in the air | cloth |

Breastworks of stone and cargo stop some of the gaps. Three tents and a lean-to stand under the wagons.

**`verdant-foot`, the pit.** A hole 14 across and 3 deep, its middle 14 right and 5 behind the waygate, shored with stone and posts. Behind it a covered stand of three benches, on the far side a high gallery with a ladder, over it a derrick with a cage. A beasts' cell opens under the stand. Command tent, three tents and stores to the left; palisade in three straight runs, not a ring.

## Choices made for the owner, and where to change them
| Choice | Where |
|---|---|
| Three canvas colours for the wagons (cream, pale, grey tents), so the camp shows against the ash; wheels in lighter wood than the beds | `BONE`, `PALE`, `wheel` in `FootCaravan` |
| The largest wagon stands beside the way in, side on, so the camp reads as a caravan from the road | `draw` in `FootCaravan` |
| Pit 14 across, 3 deep, middle at (14, -5) | `R`, `DEEP`, `PU`, `PV` in `FootPit` |
| Two stairs three wide out of the pit: one towards the fire, one towards the waygate | end of `pit()` |
| Two guards stand in the pit; the elite stands before the waygate, not in the pit, so it cannot be shot from the rim in safety | the `guard` lines |
| The garrison's banners: on the boarded wagon's side and the gate posts; on the stand's front beam, the command tent and the gate posts | `wallBanners`, `poleBanners` |
| No chests and no lit lights: lanterns are the only light, the fire stays cold until the camp is dressed or secured | |

## Checked, without the game
A small tool (not kept) read the finished plan of each camp over the real land:
- All 13 guard places in each camp: 3 by 3, open to the sky, no step over one block, at the camp's level or in the pit, and on foot from the elite's place.
- Pit: a walker gets out by either stair alone, and not at all with both shut, so there is no third way and no trap.
- No block without a joined path to the ground (0 in both camps).
- Every banner has its wall or post, every skull its stake, and all those places are empty.
- Nothing lies past 23 blocks. Ways in, both on foot: caravan front, left and back right; pit front, left and back.

The mod compiles with its own build. Not checked: a real run in the game, a fight, `dress` and `secure` in a world, shaders.

## For the lead
- `FootFrame.feather()` thins the loose ash round worn ground so it does not end in a ledge. It lays `Mat.ASH_LAYERS`; if ash-ground lays another kind near the camps, change that one line.
- `FootFrame.join()` joins fences and bars, which nothing does while a chunk is made. Other camps' fences stand as single posts unless they do the same.
- Both camps take their height from `Terrain.height`; if ash-land changes the ground at r 1570 they follow it, but look at them once more.
- The open ground round the waygate and fire is about 8 blocks, not 9, on two sides: a tent's edge in the caravan, and the pit's own edge (7 to the right of the waygate) in the other.

Pictures: `docs/shots/hollow-crown/outer-lands/camp-foot-a/`, three for each camp, drawn without the game.
