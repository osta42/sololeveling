# ash-ground: the Greywaste's ground

Code: `WasteGround.java` (what lies on each column), `AshLayers.java` (the blocks), `Land.ash` (plain ash by the fog and the forest). `Land.waste` is gone. Pictures, one a land: `docs/shots/hollow-crown/outer-lands/ash-ground/`, drawn by `tools/GroundView.java` on `ash-land`'s final relief, ground only (no trees, places or roads' extras).

**It needs `ash-land`'s branch to compile** (`WasteLand.crest`, `spine`, `floor` ...). Merge that one first, or both in one go.

## What was built
Every colour comes in streaks drawn out along `ash-land`'s wind, in beds of rock or in nets; none is single-block speckle. The lands reach into each other in tongues.
| Land | Ground | Where to change it (`WasteGround`) |
|---|---|---|
| Dunes | Grey ash combed by the wind, bleached pale on the crests; tuff, andesite and gravel in the hollows between | `dunes` |
| Ridges | Bare blackstone, basalt, deepslate and tuff in tilted beds, broken rock at their foot, hard dark cinder with soot around, ash only in the lee | `ridges` |
| Channels | Gravel floors with ribbons of brown earth, tuff and cinder; banks in bands of tuff, dry brown dripstone, stone and dark brown; thin grey ash above | `channels` |
| Craters | Cinder and shattered rock on the rims; in each bowl one of four deposits: soot and basalt, bone and pale ash, blackstone and basalt, brown earth | `craters` |
| Flats | Pale crust split into great plates, in places again into small ones, some plates worn to rock, some cracks filled by drifts | `flats` |
| Buried | The town's own street plan worn level with the ground: wall lines of stone brick, floors of cobble and gravel, lanes; pale caps on the hummocks | `buried` |

A face two blocks high or more shows the beds of its land (`BEDS`), and so does the ground under the first block, down to the lowest neighbour.

**Loose ash** (`layers`). The part of the height lost by rounding goes back on in eighths. On gentle ground it is ruffled first, and on the most level ground gathered into one low bank with a clean sweep before it, so no straight edge runs on. Rock, gravel and brick carry only a drift against the next step, and none on a slope. None on roads (`trail` under 4), then slowly more up to 10 blocks out. None in the last 26 blocks before the fog wall, where the ground is `Land.ash` alone, because `Fill.ashEdge` carries that on outside.

**Blocks.** Loose ash and loose cinders keep the game's own concrete powder texture: they lie on whole blocks of it, which all the other builders use too, and another texture would show every edge. They now turn four ways like the powder does, so no repeat shows. New: **pale ash**, whole and loose, with two tiles of its own in four turns (`tools/GenAsh.java` draws them and writes all models and drops).
- Drops one item a layer; piles up by hand to 8; fast with a shovel; goes when the block below goes, like snow; never melts.
- Any other block set on loose ash takes its place, so builders do not end up with floating walls.
- Monsters may appear on slopes of two layers and more. Without that the game would refuse most of the Greywaste.

**Sky, fog, grass** in `greywaste.json`: all a little warmer, dusty instead of blue-grey.

## Choices made for the owner
- A third, bleached ash. With only two greys the crests and the crust did not stand out.
- Brown only in channels, some craters, at the forest's foot and a little on buried land; mostly dripstone, because coarse dirt in quantity looked orange.
- The town's streets show from above and are only felt on foot: everything is worn level, walls are for the ruins sessions.
- Dead bushes stay rare (3 in 1,000 columns), none on the flats.

## Checked
- `tools/GroundCheck.java` (no game, seconds) on 160 by 160 blocks of each land: patches under four blocks make up 0.3 to 2.0 percent of the ground; the longest straight step with level ground on both sides is 6 to 11 blocks, 19 in the channels.
- Time, this thread's own, old ground against new on the same relief, taking turns: 0.5 to 0.9 ms a chunk before, 0.3 to 1.1 now. The clock ticks in 0.16, so no difference can be told.
- `tools/GroundView.java`: the ground with the game's textures, seconds a view, little memory, no slot. `tools/render-waste.sh`: like `render-valley.sh` (trees and places too), with the mod's own blocks in their own textures and less glare. It drew the second version; the last version waited too long for a slot.
- At the fog wall one line of a whole block can still show in the last 26 blocks, inside the fog, where nothing lies loose.

**Not checked: the game itself.** Game tests were on hold. The block behaviour above is therefore written and compiled but not tried, and the models and drops only checked as valid files. A ready test is `hollowcrown/tools/AshTry.java`. It has never been run, and was not compiled again after it was made to register itself. From the repository's root, in Git Bash:

```
mkdir -p hollowcrown/run
cp hollowcrown/tools/AshTry.java hollowcrown/src/main/java/com/hollowcrown/
bash hollowcrown/tools/test-game.sh :hollowcrown:runProofServer > hollowcrown/run/ash-try.log 2>&1
rm hollowcrown/src/main/java/com/hollowcrown/AshTry.java
grep "ash try" hollowcrown/run/ash-try.log
```

`test-game.sh` runs Gradle 9.2.1 offline, so a new PC needs one online build first. The test needs no window and no change to `HollowCrown.java`. Good is 19 lines with `ok` (six for each loose ash, one for whole pale ash) and none with `WRONG` or `FAILED`. Never commit the copy in the source folder.

**Still to test, when the owner allows tests again**
- A full mod compile with `ash-land` merged. The last one was before the final ground; since then only the ground code itself was compiled.
- In the game: all three loose ashes and whole pale ash (textures, four turns, item icons, names, creative tab).
- Drops by layer, piling up by hand, the shovel, falling away with the block below, another block taking a layer's place, monsters appearing on slopes.
- The new sky, fog and grass colours; the look with shader packs, above all shadows on steps of an eighth.
- The seam at the fog wall (`Fill.ashEdge`) and at the dying forest, on real chunks.
- The ground together with trees, roads, places and camps; time per chunk in the game against 0.13.0.

## For the lead
- Merge `ash-land` first (above).
- `Land.Ground` rounds away the exact heights it works out, and `WasteGround.layers` asks for them again. Keeping them there (`double[]` beside `y`) would save a height a column.
- `Terrain.wasteSwell` and `wasteRidge` are no longer read by the ground and can go if nothing else needs them.
- `render-valley.sh` draws every loose ash as light grey; `render-waste.sh` can take over for the outer lands.
- `Mat.PALE_ASH` and `Mat.PALE_ASH_LAYERS` are new: drifts against ruins on the flats or on crests should use them.
- The dying forest (`RangeGround`) has no loose ash, so its last steps into the Greywaste are whole blocks.
