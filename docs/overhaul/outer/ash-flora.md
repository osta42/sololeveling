# ash-flora: what grows and lies on the open ash

Code: `Flora.java` (where, and what stands together), `WasteShapes.java` (the forms), `tools/FloraCheck.java` (the check). Pictures: `docs/shots/hollow-crown/outer-lands/ash-flora/`, one for each land from eye height and one from above. They were drawn with a small previewer of flat block colours (no textures), on `ash-land`'s finished relief with the old ground colours.

## How it works
The ash is cut into squares of 104 blocks (`CELL`). A square holds **one group or nothing**; the rest is open ground. The land at the group's middle decides what it is, and near a border the two lands share the squares. Each piece then looks for its own spot in the ground: in the lee, on the crest, on the channel floor, outside the crater's rim. Every shape is built for its spot, so it can lean with the wind or lie exactly where a blast threw it, and no two are alike. Ash drifts are laid first, deep on the west side, so whatever stands in them is buried by them.

## Density by land
| Land | Squares with a group (`FILLED`) | Things per hectare | What stands there |
|---|---|---|---|
| Dunes | 46 in 100 | 1.0 | Reefs of 1 to 3 rock fins in the troughs, all on one line, drifts to the west; 1 to 3 half-buried leaning trunks or drowned crowns; now and then one standing tree |
| Ridges | 82 | 3.4 | 3 to 7 dark trees bent over by the wind, in the lee; clusters of leaning shards or basalt columns on the crest |
| Channels | 72 | 3.9 | Log jams against a boulder, strings of washed boulders, a great stranded trunk; roots and leaning trunks where the bank is steep |
| Craters | 78 | 4.2 | 5 to 8 spots round the rim, one side left open: whole trees with their root plates thrown outward, snapped trunks, burnt stumps, split blocks with rubble beyond them |
| Flats | 30 | 1.0 | One lone tree, or one salt-white bole, or 2 to 5 plates of crust pushed up along one line |
| Buried | 74 | 5.4 | Dead orchards in rows with gaps and a wall to the west; house corners and wall stubs along one street; two rows of column ends |

A thing is one tree, rock or wall. In crater and buried land they stand in tight groups, so the ground between is as open as elsewhere.

## The forms
Fifteen of wood: lone tree, snag, wind-bent, crook, twin stem, snapped, leaner, drowned crown, candlestick, orchard tree, salt bole, burnt stump, thrown tree, driftwood, bank roots. Seven of rock: fin, shard, columns, washed boulder, split block, crust plate, rubble. Four of masonry: house corner, wall stub, column, fallen column. Trunks taper from three blocks across to one, then to fence twigs.

## Choices made for the owner
- Pale bone and grey wood everywhere; dark wood only on ridges and round craters (`WasteShapes.GREY`, `BONE`, `DARK`).
- Trees stand 8 to 19 high. The tallest wind-bent ones reach 19 because some limbs rise above the trunk.
- Trees lean to the east and a little south, with the same wind as the dunes (`WasteShapes.WIND`).
- Openness first: more or less of everything is one number for each land (`Flora.FILLED`).
- 25 blocks of bare ash are kept round `petrified-giants`, as its session asked.

## Checked
- `FloraCheck`, every block of 5,918 things on `ash-land`'s finished relief: none within 4 blocks of a road's middle, none on a camp or a place, none outside its square's reach. Two pieces of driftwood near 1686, 1489 stand clear of the ground by about a block; nothing else hangs in the air.
- 1,800 chunks of crater and buried land made in two orders, the second on several threads: no difference.
- The same check passes on the old relief of `outer-lands` (one loose piece of driftwood).
- Time: about 0.03 ms a chunk to work the groups out and under 0.1 ms to set them down, on a busy PC.
- An early version was drawn with real textures (`render-valley.sh`). That is why grey trees no longer have spruce twigs, which looked orange. **The final version was not**: the shared slots were out of memory. The full Gradle compile was not run for the same reason; `Land`, `Flora`, `WasteShapes` and all they use compile with `javac` against the mod's class path.

Not checked: the game itself (left for the test after the merge).

## For the lead
- `Flora.stands(x, z, more)` says whether one of these things is within `more` blocks. `Marks` writes after `Flora`, so a find or waymark can cut into a tree: `WasteFinds` could skip such spots.
- `Mat` has no pale grey twig. Dark oak fence stands in on grey trees and birch fence on bone ones. `andesite_wall` or `tuff_wall` as a material that joins its neighbours would be finer.
- `Land.waste` still scatters dead bushes evenly, 4 in 1,000 blocks; on the flats they work against the emptiness. That is `ash-ground`'s file.
- Everything looks for its spot in `Terrain.height`, so if the relief changes, the groups move with it.
