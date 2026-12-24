# The dark forest range (Hollow Crown 0.14.0, 2026-12-23)

The owner: "i wanna get rid of the mountain environments", then "lets do a mountain overhaul. i dont want it insanely massive just having aesthetic mountains with a uniform dark forest theme with all custom foliage and stuff is more then enough".

It replaces the four mountain regions (Frost, Ember, Verdant and the pale west) with one range under one dark forest, all the way round. **It overrides everything older about the mountains' look** in `docs/HOLLOW_CROWN.md`: glacier, volcano, lava, jungle, Pillars, mountain streams, the region palettes. Needs a new world.

## What it is now
- **Size.** The ring keeps its place (950 to 1,500 from the centre) because the ways in and the camps stand on it. It stands lower than before: the highest top is about y 238 (it was 300), most of the crest y 145 to 200, with low saddles between.
- **Shape.** Twelve peaks, each with two uneven shoulders, over a wandering crest, spurs and gullies down the slopes, short bands of cliff where hard rock stands out, wooded foothills into the valley and broken ones into the ash.
- **One rock.** Dark slate and tuff in tilted beds, a paler bed here and there, lighter towards the tops so their shape reads.
- **Bare tops.** Trees thin out near y 190. A little snow lies only on the highest summits, from about y 207.
- **The edges.** On the valley side the green darkens in two steps and the valley's own trees mix with the dark ones. On the Greywaste side the forest dies: the living trees end in tongues, then dead trees, dry earth and ash.
- **The ways in** keep their lines. Pass: broad and low. North: a climb over a col. East: a ravine. South: a wooded saddle. No step on any of them is higher than one block.
- **Water.** Only the falls in the south stay: eleven pools down an open gully, seen from the valley, ending in a pool at the foot. The valley stays dry.

## The custom plants (`Trees.java`, drawn as shapes, no vanilla trees)
| Kind | Where |
|---|---|
| Weeping spruce, young and old (up to 47 tall): boughs that bow down in curtains | everywhere, most in the damp |
| Blackwood, young, grown and old: thick, rooted, twisted, hung with vines | damp ground, the giants of the forest |
| Bent pine, large and small | ledges, cliffs and the tree line |
| Dead blackwood, tall snag | the dying side by the ash |
| Fallen giant: mossy trunk with its root plate standing | the forest floor |
| Hollow stump: splintered ring with moss and mushrooms inside | the forest floor |
| Dark bush | undergrowth, thickest round the glades |

With them stand the sentinel pines, dark spruces, firs and boulders the valley already had. Floor: moss, needles, roots, fern in banks, mushrooms. Small glades with grass and white or blue flowers let light in.

## Choices made in the owner's place
| # | Choice | Where to change it |
|---|---|---|
| R1 | Height: peaks up to about y 238 | `Range.PEAKS` (third number), `96 * profile` in `Range.height` |
| R2 | Snow stays, only as an accent on the highest tops | `Range.SNOW_LINE` (320 = none) |
| R3 | The falls stay, everything else dry | `Terrain.water` |
| R4 | Density: a canopy tree about every 12 blocks | `RangeFlora.CELL` |
| R5 | Forest colour: dark blue-green | `range.json`, `range_foot.json` (grass and foliage colour) |
| R6 | All camps on the range share one style: dark timber, slate roofs; the camps at its outer foot stand on dead earth | `CampBuild.RANGE`, `GREY_FOOT` |
| R7 | Camp names still say Frost, Ember and Verdant. They are ids in saves and in Solo Leveling, so only the shown names could change; that is the owner's call | `docs/NAMES.md` |

## How it is made
`Range` (shape, where the forest begins and dies), `RangeGround` (ground and small plants), `RangeFlora` (trees), beside `Valley`, `ValleyPlants` and `ValleyFlora`. `Terrain`, `Land` and `Flora` lost the four regions' code (about 1,500 lines). The biome files `frost`, `ember` and `verdant` stay in the mod, unused, so worlds made with them still open.

## Tested (2026-12-23)
- Land check on the final code: 7,100 pairs across the valley join, none over one block; falls 11 pools, no leaks; all four trails step one block at most.
- Proof world, seed 1, on the final code: complete, falls 1,045 of 1,045 water columns wet. Seeds 1 and 2 matched inside the region on the build just before the last ground change (patches instead of speckle).
- Solo Leveling self-test: 644 passed, 0 failed.
- Speed of the land code: about 1 to 8 ms a chunk.
- Pictures: `docs/shots/hollow-crown/dark-range/`. The two in-game sheets were taken before the last ground change; `ground-final-drawing.png` is a drawing of the final code, not the game.

**Still to run** (stopped on 2026-12-23: the shared test slots were held while the owner was playing):
- seed 2 on the final code, against seed 1;
- in-game pictures of the final ground;
- the whole pack with shaders and its frame rates: `-Pviews=hollowcrown/tools/range-views.txt`. The first try ended while the world was loading because Gradle's daemon disappeared; no mod error or crash report was found, cause unknown. The valley's deep forest ran at about 14 fps before, so frame rate is the open question.
