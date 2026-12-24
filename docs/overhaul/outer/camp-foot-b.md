# camp-foot-b: the abandoned mine and the black altar

Two of the four foot camps, in `FootMine.java` (`frost-foot`, north) and `FootAltar.java` (`ember-foot`, east). Pictures: `docs/shots/hollow-crown/outer-lands/camp-foot-b/`.
In both, u runs to the right and v towards the way in; the waygate is at 0,0 and the hearth at v 6. Every piece stands on the land under it. No pad, no rise.

## The mine
A dark tor of tilted rock beds, up to about 18 high, with dead trees on it, stands at the back left. Under it:
- **Porch and drift.** A heavy gabled porch on stone feet, with dry-stone walls holding the cutting. The drift runs in, bends right past a bay of ore, and ends in a rock fall. Timber frames every three or four blocks, two lanterns.
- **Lower line.** Rails on sleepers from the drift, behind the waygate, to a loading chute and a buffer. Two rails are missing, one cart has left the line.
- **Trestle.** An upper line leaves a boarded mouth in the tor and crosses to a tipping stage over a spoil heap, with a hoist. Its ladder is at the end of the stage; the deck has holes.
- **Either side.** Left: an open store, stacked pit props, two tents. Right: the miners' hut, part of its roof gone.

## The black altar
- **Split stone.** One black stone 14 to 17 high above its steps, cracked from top to bottom, its halves leaning apart, chained together and out to two pale stones. The crack's inside is obsidian.
- **Table.** Nine long, on three broad steps with bitten edges, one end broken off.
- **Ground.** Scoured pale round it, with black cracks running out. Seven pale stones stand about it and one lies broken.
- **Camp.** Two tents, one flattened tent, a lookout, and two breastworks that face the altar.
- It uses no real-world sign, no text and no mechanic.

## Choices made for the owner
| Choice | Where to change it |
|---|---|
| The mine has its own tor, because the land there is almost level | `FootMine.ROCK`, one line per block of rock |
| The ore in the drift is real and can be mined: iron, coal, up to a few gold, three blocks of raw iron, some coal blocks | `FootMine.drift`, `line`, `trestle`, `store` |
| No loot chests in either camp | not built |
| The altar is a split stone, not a figure or a symbol | `FootAltar.split`, `LEAN`, `tall` |
| Pale stones are diorite, calcite and andesite, so the altar is the only black thing | `FootAltar.pale`, `PALE` |
| Grey canvas in both camps, as the forest's own style gave the altar yellow tents | `FootAltar.canvas` |
| Room for players' own blocks is front right in the mine, and either side of the path in front of the hearth at the altar | `yard`, `camp` |

## Checked
Without the game, by `bash hollowcrown/tools/foot-check.sh` (`FootCheck.java`), which walks the finished blocks over the land, on the final code of this branch (the script around the tool was tidied for the repository afterwards and has not been run in that form):
- All 13 guard places in each camp: reached on foot from outside, 3 by 3 open, 4 high, on ground no higher than the camp's y + 2.
- Ways in: the mine is open in front, front left and right; the altar all round except the split stone at the back. The drift can be walked to the rock fall.
- Nothing floats, nothing lies past the reach of 23, rails, lanterns, ladders and candles have what they need, and every banner and trophy place is free with something behind or under it.

Pictures: two rounds were drawn and looked at. **The six pictures here are the second round, not the final code.** Changed after them, and not seen:
- loose ash beside swept ground runs out in a slope;
- the pale stones are greyer;
- the parted chain on the altar was moved, because it crossed another chain and looked like a cross;
- guard places are swept, and the store's front beam is one lower.

**Not tested** (the owner stopped all tests and pictures on 2026-12-23 while playing):
- a third round of pictures, with the camera list `hollowcrown/tools/foot-check-views.txt` (its first line says how to draw it);
- the view of each camp from 60 blocks: the mine's was half hidden by a dead tree near the camera;
- anything in the running game: dress, secure, a fight, the look with shaders.


## For the lead
- `CampBuild.style` gives `ember-foot` the forest's style because of its biome. The altar swaps the canvas itself; `GREY_FOOT` for every foot camp would be simpler.
- `OuterCamp.floor` sweeps loose ash away, which can leave a bank almost a block high beside a path. `FootMine.settle(camp)` slopes it off and `FootMine.join(camp)` joins fences and walls. Both work for any outer camp. `settle` works out the ash depth itself, so look at it again once `ash-ground` is merged.
- The mine's rails, carts and trestle use blocks only; carts cannot be ridden.
