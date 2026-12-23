# The meadow and valley: redesign brief

Queue number three (`docs/OVERHAUL-QUEUE.md`). **Not started; nothing starts until the owner says so.** Written on 2026-12-23 from the owner's prompt (`docs/MEADOW_VALLEY_ORIGINAL.md`) and the changes they made to it the same day. Where the two differ, this file wins. Claude's own choices are marked **(Claude)** and can be changed.

## 1. The owner's final word
| Subject | Decision |
|---|---|
| Colour | **All green, no more gold.** Meadow, castle meadow and woods |
| Water | **None in the valley.** Lakes, rivers, streams and ponds all go |
| Circular road | Removed |
| People | Nobody lives there |
| New landmarks | None: no farmsteads, shrines, statues, watchtowers, mills, inns or ruins |
| New camps | None. What to do with the present ones is left to Claude (section 9) |
| Roadside details | Few: milestones, signposts, lanterns, some lookouts |
| Earlier "no" list | Stands: no broken walls, no carts or wrecks, no lone giant trees, no stories in camps |
| Small chests | Yes, a few, to reward exploring |
| Pictures | Claude's call |

## 2. The vision
You are an expert Minecraft landscape builder and world designer. Turn the land round the Citadel into one breathtaking, natural, green valley: ancient, quiet, atmospheric and worth walking through. It should feel handcrafted, not like a flat biome with trees scattered on it, and not like a planned park.

From the castle the player looks out over a sea of green meadow and deep green forest, with tall trees rising above the canopy, wildflowers in the clearings, and old paths vanishing into the woods towards the mountains. The Citadel stays the centrepiece. The valley should be an experience of its own: the player is drawn on by what might lie behind the next hill.

**Make the meadow beautiful. Make the valley mysterious. Make walking through it worthwhile.**

## 3. Locked: do not touch
- **The mountains.** Shape, peaks, passes, slopes, rock, plants, biomes, structures, streams, waterfalls and settings all stay exactly as they are. This is the most important technical rule.
- **The Greywaste, the fog wall, the Citadel and its rock.**
- The valley's scale (about 1,900 across, floor near y 100), the bowl shape, and the four ways in: Royal Pass west, Frost north, Ember east, Verdant south.
- Every camp's fight, name, travel link and place.

**The exact mountain edge (Claude, from the code):** the edge wanders, so distance alone is not enough. A column is locked if it lies 950 or more from the centre, **or** if `Terrain.mountain(x, z)` is above 0 there. Heights, blocks, water and plants on locked columns stay identical. Improve only the valley side of the join. Two traps:
- `Terrain`, `Land`, `Flora` and `Trees` serve the valley and the mountains together. Never change a shared shape or number; give the valley its own.
- The foliage branch's last commit (`ede5afb`, the fir fix) also reshapes the mountains' golden larches. Limit it to the valley's trees before using it.

## 4. All green
- **One green from the castle to the mountains' foot.** No gold ring, no colour border at 300 blocks, no circular edge anywhere. The castle meadow keeps its own character through openness, shorter grass, flowers and its avenue, not through another colour.
- **The woods turn green too (Claude's reading of "all green no more gold stuff").** Autumn reds, oranges and golds become a rich mix of greens: deep, mossy, fresh, blue-green and pale, in large related groups that change gradually from wood to wood. No random patchwork. The golden undergrowth goes as well.
- The colour comes from three biomes, `valley`, `valley_amber` and `valley_crimson`. Recolour those. `range`, the gold grass of the western mountains, is locked and stays.
- **Flowers keep their variety:** wildflower drifts in red, blue, white, pink and purple. Yellow only as single flowers among the others, never as a whole golden drift **(Claude)**.
- Change is still welcome, as ecology and not paint: grass height, plant cover, flowers, tree kinds, shrubs, bare soil and forest density shift gradually and overlap.

## 5. No water
- **Remove** all four lakes, both rivers, the four streams, the three ponds, their beds, banks and reeds, and the castle meadow's brook and pond.
- **Fill them as real land.** No sunken outlines, no flat green discs. The old basins become broad shallow hollows, meadow or woodland that rolls on naturally with the ground round them. The great eastern lake was 260 across, so that area needs its own hills, woods and clearings.
- **Bridges over valley water go with it.** The trail runs on across the ground.
- **Willows** stay as groves in the hollows, with fern and moss below them.
- **What stays, because it is outside this job (Claude):** the castle's waterfall and the small pool at its foot, which belong to the Citadel; and all water in the mountains.
- **The join (Claude):** five mountain streams and the southern waterfalls run down to the valley's edge. On the valley side each one ends in a natural sink of boulders, gravel, moss and fern where the water goes underground. No cut-off water, no flooding, no change on the mountain side.
- The routes keep their present bends; they were chosen to miss the lakes and still work.

## 6. The land
- **Castle meadow (100 to 300):** open and gently rolling, swells of 1 to 5 blocks, small rises and natural dips, mossy boulders and natural rock outcrops, hidden clearings. Calm ground by the rock and the causeway. The castle must be visible from many sides.
- **Valley (300 to 950):** long swells of about 6 blocks, knolls up to about 19, ground climbing slowly to the mountains. Mix long hills, shallow valleys, ridges, raised meadows, wooded knolls, open slopes and dips. No repeated hill shape, no round mounds in rows, no terraces.
- **From far away:** a natural, varied skyline that still leaves useful views and walkable ways.

**No more dirt steps.** The slopes look like contour lines, the worst flaw today. Grass blocks have dirt sides, so more grass alone will not fix it **(Claude)**. Use together:
- gentler, less even slopes, so steps don't line up in long rings;
- plants, ferns, bushes and leaves against the foot of a step;
- blocks that are green or natural on every side where a step shows: moss, mossy stone, rooted earth, small rock outcrops;
- podzol and coarse dirt inside woods, exposed stone on steep spots, small erosion channels.

Different places get different ground. Don't swap everything for one block.

## 7. Plants
**Base:** the finished foliage pass on `claude/crown-mountains-meadow-996490`. Reuse it, don't rebuild it. Improve it where plants are badly spread, too dense, slow or in conflict with the new land. It brings plants on about 96% of open ground, more flowers, thickets, willows, flower borders, the cypress avenue, pines up to 47 tall and large oaks.

- **Cover:** about 96% of open ground, never one plant repeated and no checkerboard. Layer grass, tall grass, wildflowers, flower clusters, ferns, shrubs, low thickets, moss, small flowering plants and a few ornamental ones. Keep paths, entrances and main views clear.
- **Meadow and wood:** about 40% open meadow, 60% woodland, as a broad aim. Clearings, large woods, forest islands, wooded corridors, meadow pockets, hillside woods. Connected natural clusters, never even patches.
- **Forests in layers:** canopy; smaller trees and saplings; bushes, ferns, thickets and flowers; a floor of moss, leaf litter, coarse dirt, grass, roots and some stone. Dense hearts, open edges, small clearings.
- **Trees:** large oaks, tall pines, spruce, birch-like trees, willows, small ornamental and flowering trees, shrubs, saplings. All in green leaf, blossom allowed. The giants are used sparingly and stand in or at the edge of woods, never alone in the open. No grid, no heavy overlap, no repeated copies side by side.
- **Thickets** soften the edge between wood and meadow, and gather by hollows, hillside clearings and small paths. They must not block all movement.
- **Castle meadow trees:** small dark spruce groves, large oaks and some tall pines in natural groups, a few flowering trees. Nothing tall where it hides the castle from every approach. **No trees round the base of the rock.**
- **Cypress avenue:** frames the way to the causeway and leads the eye to the castle. Tall cypresses with slightly uneven spacing, low flowering borders, small shrubs, a few lanterns, natural groundcover. Prestigious, not a rigid corridor.

## 8. Paths
- **The circular road and the four straight roads inside 300 go.** The four routes wind on through the castle meadow and find their own way to the foot of the causeway (0, 214), no two alike and never forming a ring round the castle.
- **Main routes:** 3 to 5 wide, varied in width and surface, with gentle bends, rises and small clearings. Dirt, coarse dirt and gravel in the valley; more cobble, mossy cobble and old stone brick near the Citadel, better built the closer they come. Grass reclaims the edges.
- **Side trails:** a real network of small ones to the camps, stone rings, forest clearings, hilltops, lookouts and hidden spots. Some plain to see, others half lost in the plants. Not so many that the wild feels like a town.
- **Along the way, sparingly:** stone milestones, weathered signposts, lantern posts, and a few lookouts with a good view. Nothing at even spacing.

**Each route keeps a character:**
| Route | Its valley stretch |
|---|---|
| Royal Pass, west | Open meadows, woodland edges, remains of the old stone road |
| Frost, north | Cooler: more evergreens, muted greens, rockier clearings |
| Ember, east | Rich, deep woodland in the warmest greens, willow hollows |
| Verdant, south | The lushest: dense green, flowering meadows, then the cypress avenue |

## 9. What is already there
- **The three stone rings** (north, west, east) stay as they are. No new ones.
- **Camps (Claude):** no new camps and no new designs. The four inner ones, about 320 from the centre, were built to lean on a palace wall that is gone. Close that open side so each stands by itself, and make its ground, plants and path fit the new land. Same place, size, fight, waygate and look otherwise. The four outer ones are only blended into the new ground.
- **Small chests (Claude):** about ten in all, at about half of the quiet places a trail leads to: hidden clearings, lookouts, the stone rings. Modest loot. Solo Leveling can add a System find to structure chests, so keep the number low.

## 10. Composition
- Plan views on purpose: the Citadel through a gap in the forest, tall pines over the canopy, a path winding through open meadow, a stone ring on its hill, sunlit clearings in dark wood.
- Leave large stretches of plain nature. Not every clearing or hill needs something.
- Nothing symmetrical, no rings, no zones with clean edges, nothing at equal distance.

## 11. How the code limits the work
- **The valley is the same in every world, on purpose.** Everything depends on position, never on the world's seed. Good spots can be chosen by hand.
- Water is read through `Terrain.shore`, `water`, `LAKES`, `PONDS`, `RIVERS` and `reeds`; trees, plants, the ground's height and the bridges all use them. `shore` also works from 950 to 1,030, inside the locked mountains, so switch it off only on unlocked columns.
- The castle meadow, its roads and its brook are drawn in `Citadel.java` (`outside`), a file numbers one and two also edit. Move the meadow's part into its own file first, with no change in looks.
- The ground's height moves camps' levels: `Camps` reads it, and Solo Leveling reads `Camps`.
- One column at a time, no searches across the map, nothing placed twice. Large trees must match across chunk edges.
- No new mods or dependencies, vanilla blocks only, no rewriting of unrelated systems.

## 12. Order of work
1. **Inspect and plan.** Short report: how land, biomes, plants, water, paths and camps are made, what the foliage branch adds, what must stay locked. Save the locked columns' present state for the comparison in section 13.
2. **Base.** Bring in the foliage branch with its larch change limited. Move the castle meadow into its own file.
3. **Land and water.** Remove the water, fill the basins, build the sinks, shape hills, end the dirt steps.
4. **One sample.** A finished stretch from the castle meadow into the valley, with a filled basin, a wood and a path. **Stop: pictures to the owner. Nothing else starts until they approve.**
5. **Plants** across the whole valley, all green.
6. **Paths,** side trails, lookouts, chests.
7. **Camps:** the four inner ones closed, all eight blended in.
8. **Polish:** views, clearings, wood edges, repeats.
9. **Final check** (section 13).

## 13. Proof
**Pictures (Claude: one world, since every world is the same).** In the real pack with its shaders, before and after from the same spots:
1. Citadel in the valley from afar. 2. Castle meadow from the causeway. 3. Castle meadow looking in. 4. The old colour border at 300 blocks. 5. Cypress avenue. 6. Flower meadow. 7. Deep forest. 8. Wood's edge. 9. Tall pines and oaks. 10. Hills. 11. A slope that used to show dirt steps. 12. to 15. Where each lake was. 16. A mountain stream's sink. 17. The southern falls' end. 18. Each of the four routes. 19. A side trail. 20. A lookout. 21. The three stone rings. 22. The four inner camps. 23. An outer camp. 24. The mountains from the valley, unchanged.

**Ask of every picture:** Do the hills look natural, with no contour lines? Is it green all over? Are plants varied, with no repeats? Can you still tell where a lake was? (You shouldn't.) Is the Citadel still the main sight? Is there enough empty nature? If a part looks poor, redo it.

**Checks**
- Locked columns compared block by block, before and after: mountains, Greywaste and Citadel identical.
- No water block on any unlocked column except the castle's waterfall and its pool.
- Two seeds give the same valley.
- The project's falls check still passes. All camps can be entered, fought, secured and travelled between.
- Time to make new land and frame rate in deep forest, before and after.

## 14. Done when
- The valley is green, dry, rolling and natural, with no gold, no contour steps and no visible zones or rings.
- The foliage pass and the avenue are in; woods and meadows are about 60 and 40.
- The four routes wind to the causeway and side trails reward a walk.
- Mountains, Greywaste, Citadel and gameplay are proven unchanged.
- Everything in section 13 is in.

**Hand over:** a summary, changed files, how the foliage branch was brought in, what changed in land, plants, paths and camps, the comparison results, test results, speed, the pictures, and what is unfinished. Keep built, tested and unfinished apart. Never claim a feature works if it was not tested.

## 15. Sessions (Claude, ready but not started)
The rules in `docs/CITADEL_SESSIONS.md` apply here too. This job replaces the paused meadow work in `docs/PAUSED-WORK.md`, items 3 and 4.

| Session | Does | Starts when |
|---|---|---|
| Lead (`valley-land`) | Steps 1 to 5, 8, 9 | The owner says go. Step 2's move of the castle meadow waits for a free moment in `Citadel.java`, agreed with jobs one and two |
| Paths and camps (`valley-paths`) | Steps 6 and 7 | The owner approves the sample |

It needs a new world, so install it together with the Citadel jobs.
