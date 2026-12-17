# Final foliage design: note for the session that does it (2026-12-17)

Nothing here is built or decided. It collects what exists, what is known to be missing, and the questions the owner has to answer by quiz before the final foliage pass starts (CLAUDE.md, "Start here", step 3). The owner's standing rules for this work are in docs/HOLLOW_CROWN.md: the environment must be as good as it can be made, with custom shapes, and built from the best references that can be found, shown to the owner first.

## What exists now
- `Trees.java`: about 190 original shapes in age series (young, grown, old, rare giant): autumn oaks, maples, aspens; firs, spruces, snags, tree-line scrub; golden larches; rainforest trees with vines and buttress roots, willows, bamboo; dead trees; logs, stumps; boulders and crags.
- `Flora.java`: where the shapes stand. Giants first and far apart, then grown and young trees, then bushes and stones. Woods broken by meadow. Nothing on camps, trails, water or lava.
- `Land.java`: the small plants and the ground by slope for each region. Leaf colours come from eight biomes.
- Sources for the shapes and placement rules: the table "The environment's references" in docs/HOLLOW_CROWN.md.

## Known gaps
1. **Verdant's falls have no dressing.** The ten pools and their rock steps (x about 222 to 255, z about 808 to 927) are bare stone, sand and gravel. Nothing marks the spray zone, the wet rock or the pool banks.
2. **Trees do not know about the falls.** `Flora` only refuses a tree whose trunk column is water. A large tree beside a pool can hang its crown over the water or stand in front of a drop. The valley's river and lakes get a clear strip by `Terrain.shore`; the falls' pools get none.
3. **Never judged in the game since the last environment pass.** The forests' frame rate is not measured, and the look at night, in rain and with shaders is unseen (HANDOFF.md, environment section).
4. **No water plants** apart from lily pads on shallow valley water.

## What the falls need, whatever the style
- A clear strip round each pool and in front of each drop, so the falls can be seen from the valley and from the Verdant trail.
- Dressing that follows the water: the wettest plants at the foot of each drop, thinning away from it.
- A check that leaves, vines or logs never replace the water blocks: `Proof`'s `falls:` line must still read 1142 of 1142 and 66 of 66 after the pass.

## Questions for the owner's quiz
1. **Around the falls.** Now: bare rock and gravel. Directions: (a) rainforest gorge, with moss on every face, ferns, hanging vines beside the drops and big-leaved plants at the pools; (b) open mountain stream, with wet dark rock, a few shrubs and flowers at the pools and the forest held well back; (c) mixed, lush at the lower pools near the valley and thinning to bare rock at the spring.
2. **How close trees come to the water.** Now: trees can stand right at a pool's edge. Directions: (a) a wide clear strip so the whole staircase is visible from far off; (b) a narrow strip, so the falls are found on foot inside the forest; (c) clear on the valley side only, so they show from the valley and are hidden from above.
3. **Order of the final pass.** Now: every region has a first full dressing. Directions: (a) Verdant first, since the falls are new and bare; (b) the valley first, since every hunter sees it first; (c) all four regions in one pass after a client run shows which looks weakest.
4. **Leaf density against frame rate.** Now: not measured. Directions: (a) measure first and thin the forests only if needed; (b) keep the look and accept a lower frame rate in deep forest; (c) fewer but larger trees everywhere.

## Before building
- Run the client once on the primary display and look at Verdant, the valley forest and the falls. The pictures in `docs/shots/hollow-crown/falls-*.png` are offline renders of the terrain only and show no plants.
- New plant materials go in `Mat.java`; placement in `Flora.java` or `Land.java`. `Terrain.pools()` gives each pool's place, level and radius for a clear strip or a spray zone.
- Keep the two-seed proof passing: nothing in the foliage may depend on the world seed.
