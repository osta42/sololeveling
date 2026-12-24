# camp-edge: the four edge camps between the roads

Code: `EdgeCamps.java` (shared parts and the finish), `EdgeRoadside`, `EdgeLodge`, `EdgeRock`, `EdgeCheckpoint`. Check: `hollowcrown/tools/EdgeCampCheck.java`. Camera list: `hollowcrown/tools/edge-camp-views.txt`. No pictures are in the repo yet (see "Not checked").

## What was built
| Camp | Outline | Centrepiece | How it fights |
|---|---|---|---|
| `pass-frost-edge` roadside line | A row 34 long and about 20 deep, along an old paved road that runs straight across the camp in front of the fire | The road itself, with the covered wagon and the drying line on its far side, tents on its near side | Long sight up and down the road; cover behind the wagon and the tents |
| `frost-ember-edge` hunting lodge | One long low building across the back, a palisade down one side only | The porch: a weathered antlered skull on its gable | The lodge has one door; the yard is open on the front and on one side |
| `ember-verdant-edge` split camp | Two halves, left and right of a great tilted rock | The rock, 10 to 11 high, in beds that step down to the right; ladder and lookout on its high end | The rock closes the back; the two halves flank whoever comes to the fire |
| `verdant-pass-edge` checkpoint | Long and narrow, along a kerbed road that runs through the waygate itself | The striped barrier between the guard hut and the cage | You come in through the broken half of the barrier, or round the side |

No ring of stakes, no pad, no rise. Every piece asks the land for its height; buildings have footings down to it.

## Choices made for the owner, and where to change them
- **Tents** are new (`EdgeCamps.canvas`): walls one high, room to stand, a sagging ridge, a timbered front with tied-back cloth, bedrolls. Three cloths, `BONE`, `ASHEN` and `SLATE`, at the top of `EdgeCamps`. Lean-to, wagon, tipped cart, drying line and hide frames are new too.
- **Roads** in two camps are old paving, broken at the edges and going under the ash at both ends (`paving`).
- **Ash** lies in heaps on the west side of whatever stands (`drifts`) and thins out towards trodden ground (`thin`), so no path has a cut edge.
- **Fences, bars and stairs join** by the game's own rules (`knit`), because nothing updates while a chunk is made.
- **The skull** is a hunter's trophy of blocks, always there. The garrison's own skulls and banners still come and go with `dress` and `secure`.
- **The lookout** is reached by ladder but no guard is named there: guards must stand no higher than the camp's ground + 2.
- **No loot:** the barrels are scenery, as in the other camps.

## Checked (2026-12-23, without the game)
`EdgeCampCheck` on the code as committed: all good. It walks each camp on foot from beside the fire.
| Camp | Ways in (3 wide or more, at the rim) | Free ground within 9 of the gate and fire | Free ground in the whole camp |
|---|---|---|---|
| `pass-frost-edge` | 5 | 236 of 253 columns | 739 of 901 |
| `frost-ember-edge` | 2, one of them most of the way round | 239 of 253 | 685 of 901 |
| `ember-verdant-edge` | 3 | 231 of 253 | 565 of 901 |
| `verdant-pass-edge` | 3 | 238 of 253 | 756 of 901 |

Also in each: nine guard places, 3 by 3 clear, low enough and reached on foot; nothing floats; ladders, lanterns, candles, carpets and ash have what they need under or behind them; banners have a wall or post and room. The lookout is reached by its ladder.

Pictures were looked at for the first version of all four camps (the roadside twice). They led to a second version.

## Not checked: testing was stopped by the owner on 2026-12-23
The second version compiles against the mod and passes the check above, but **has not been looked at**. Still to do:
1. Draw `edge-camp-views.txt` (from above, eye height, centrepiece) and look at what changed: the skull and antlers, the bigger rock with its ledges, the small lookout, the grey and dark tent cloth, the ground without orange earth, the road's ends, the uneven palisade.
2. Improve what is weak, then put up to six pictures in `docs/shots/hollow-crown/outer-lands/camp-edge/`.
3. The land here is nearly level now (tilt 0.04 at most). If the merged land leans more (0.07 is allowed), run the check again.
4. In the game: `dress`, `secure`, a fight with the guards in their places, and fences and hanging hides after a player builds beside them.

Draw: `YLOW=50 YHIGH=145 bash hollowcrown/tools/slot.sh bash hollowcrown/tools/render-valley.sh hollowcrown/tools/edge-camp-views.txt <out folder>`. Check, after that run or a compile: `EdgeCampCheck.java` compiled and run with the mod's classes and `hollowcrown/build/blocks-cp.txt` as class path.

## For the lead
- No change is needed in `OuterCamp`, `CampBuild` or `Camps`.
- The roadside camp has no walls, so it has no wall banners, only two pole banners and two trophies.
- `CampBuild` leaves fences unjoined in the other camps. `EdgeCamps.knit` could serve them all if moved to `OuterCamp`.
