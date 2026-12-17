# Hollow Crown: design of the centre region

Status on 2026-12-16: the owner has read this document and the map and confirmed them ("everything looks correct"), including the seven readings below. The terrain proof is done (identical under two seeds, build limit y 736 at no measurable generation cost); the terrain itself is a crude skeleton, see HANDOFF.md. The owner approved the design and said a new session should start the build; see "NEXT STEP" in HANDOFF.md. Names are placeholders; the story is parked.

![Concept map and height profile](hollow-crown-map.svg)

## What it is
A separate mod, working name **Hollow Crown**, added to the pack beside Solo Leveling. It fixes the centre of every world: whatever the seed and whatever terrain mods are installed, the land within 3,000 blocks of 0,0 comes out the same. Solo Leveling keeps levels, floors, rings and the System; Hollow Crown owns the place.

The world's other terrain is untouched. Tectonic and Terralith make the world; Hollow Crown replaces their result near the centre and blends its edge into theirs.

## The region, from outside in

| Zone | Blocks from centre | What it is |
|---|---|---|
| Fog wall | 3,000 | A wall of dense fog round the whole region. Lifts for a hunter at level 85. |
| Greywaste | 3,000 to 1,500 | Flat grey ash, broken dead trees, signposts leading in. Blends smoothly into the seed's terrain. |
| The range | 1,500 to 800 | An irregular horseshoe of mountains, not a ring: Frost, Ember, Verdant, and the Royal Pass opening in the west. |
| Valley | 800 to 300 | Golden autumn forest, rivers, several separate lakes, abandoned camps and settlements. Beautiful and deadly. |
| Palace | 300 to the Spire | Empty, abandoned palace grounds behind a wall with four gates. |
| The Spire | centre | White marble and gold tower, about 600 blocks tall and 140 across at the base. |

Nobody lives anywhere in the region.

## Heights

| | Height |
|---|---|
| Normal world's ceiling (unchanged) | y 320 |
| Greywaste | about y 72 at the fog wall, rising gently to about y 100 at the mountains |
| Valley floor | about y 100 |
| Verdant | about y 300 to 400 |
| Ember | about y 380 to 450 |
| Frost | up to about y 500 |
| Royal Pass shoulders | above y 450 |
| Spire top | about y 700 |
| Build limit | y 736 |

Only the build limit is raised. The terrain generator of the normal world keeps its usual range. Measured on 2026-12-16 with Tectonic and Terralith: a normal chunk takes 0 to 4% longer with the limit at y 736 than at y 320.

The valley floor sits at y 100, not y 70, to leave room underneath for the cavern (see "Underground").

## The four ways in
Each entrance has a built-in route that ends at one of the palace's four gates.

| Entrance | Shape | The way through |
|---|---|---|
| **Royal Pass** (west) | Two enormous shoulders framing a floor 120 blocks wide at its narrowest | The main road. Winds in S-bends so the valley stays hidden until the last bend. Side plateaus are kept for fortresses, bridges and boss arenas. Combat-focused. |
| **Frost** (north) | The tallest and sharpest: knife ridges, horn peaks, a glacier in a high basin | Short and steep: switchbacks over a col near y 300, exposed ledges. |
| **Ember** (east) | The heaviest: flat-topped plateaus split by deep, narrow ravines | Along the ravine floors, low and enclosed. Volcanic features later. |
| **Verdant** (south) | The lowest and most layered: rounded ridges in rows, terraces, stepped waterfalls | The longest: up a river valley and over a wooded saddle near y 200. |

- The Royal Pass is what players "should" take. The three trails are harder. Nothing forbids climbing elsewhere, but the mountains are tall and steep, so it is slow and dangerous.
- The regions must be recognisable by outline alone, before any snow, lava, trees or structures.
- Inner slopes fall irregularly into the valley (cliffs, hills, ridges, river sources), not as a smooth bowl. Outer slopes blend into the Greywaste.
- Frost, Ember and Verdant get their own environmental challenges later.
- Water: the main river comes from Verdant's falls, a meltwater stream from Frost, none from Ember.

## The fog wall
- A wall of thick fog at the region's outer edge only. The Greywaste inside it is clear.
- Under level 85 the System warns the hunter, then the wall pushes them back out. Damage, as a share of maximum health, is the backup if anyone gets inside. No movement speed gets through.
- A quest tells the player to reach level 85. Completing it gives a free System skill that makes the hunter immune; the fog lifts for them and the final quest line opens.
- It is per hunter: each friend's fog lifts when they earn it.
- A corpse left in the fog is moved to its edge.
- Ender pearls do not carry a hunter through it.
- A plain version must work without shaders; tuned versions for a couple of supported shaders come later. Distant Horizons is supported as a bonus, never required, and must not show the region through the fog.

## Camps and travel
- **Outside the fog wall** all transport works as normal.
- **Nothing teleports a hunter into the region from outside**, except to an edge camp.
- **Edge camps:** eight, just inside the fog wall, one at each entrance and one between each pair. They are held by monsters like every other camp.
- **Inner camps:** about twenty, at fixed places along the four routes: in the Greywaste, at the foot of the mountains, part-way through, at the valley's mouth, and at each palace gate.
- **Securing a camp:** clear the monsters holding it. For now camps are only marked locations; the owner has ideas for clearing them.
- **A secured camp is open to everyone.** Friends who join late can catch up.
- **Travel between camps:** to any secured camp. Edge camps can also be travelled to before they are secured, arriving into the fight.
- **A ridden horse travels with its rider** between camps.
- **Teleporting out of the region** works only from a camp.
- **Off inside the region:** beds setting a respawn point, Nether portals, and players' own Waystones.
- **No flying** from the fog wall inward (today the limit is 1,000 blocks).

## Death
- Keep inventory is off. The Corpse mod holds the hunter's items where they died.
- Dying inside the region returns the hunter to an edge camp. From there they travel to the secured camp nearest their corpse.
- Dying on a Spire floor is not a real death: the hunter is put out alive with everything they carry and the floor resets (as today).

## Levels
- Land level rises smoothly: 1 at 30,000 blocks, 85 at the fog wall, 100 at the Spire's foot.
- Normal spawning rules apply in the Greywaste; it is not made easier.
- The valley has very high level monsters everywhere and named elite patrols on the paths. It is the hardest open-world ground.
- The palace gates open at hunter level 100.

## Building and digging

| Where | What players may do |
|---|---|
| Greywaste | Build and dig freely |
| Mountains | Place blocks freely; dig only the top few blocks. The core cannot be broken, so no tunnelling through. |
| Valley | Build freely; dig up to 20 blocks down, then a bedrock roof |
| The Spire, palace and camps | Protected: nothing can be broken or placed |

Building shelters and fighting positions along the way is wanted. Roads and trails are not protected.

## The Spire
- A shell about 600 blocks tall. Its ground floor is a hall with a teleport menu.
- The menu lists all 100 floors; a hunter may go to any floor they have cleared, plus the next one.
- The 100 floors are arenas in their own space, so each can be any size and look.
- Floors 101 to 200 in monster level, a guardian every tenth floor, the Sovereign on floor 100 (as today).
- With friends, the player chooses per run whether to fight together or alone. The pack must be clearable solo; a party is more fun but not much easier.
- Clearing floor 100 is the ending.

## Underground (future, after everything above ground is finished)
- Entrances in the Greywaste near the camps, explained by a quest that points to a book found in a camp.
- Tunnels lead to a cavern under the valley holding a lot of endgame gear, with monsters that drop endgame crafting materials.
- Reserved now: the space under the whole valley from about y -52 to y 70, about 120 blocks tall, under a bedrock roof at about y 79. Underground is solid rock until then.

## Other mods and the pack
- No other mod's structures generate anywhere in the region.
- Where a seed has ocean at the region, the sea is cleared there and for a margin beyond, so the Greywaste always meets land.
- The normal world should be bolder (taller peaks, deeper valleys); tune after the owner has seen a first world.
- Quest lines are a later project, after the world design is fleshed out and every mod is added and ported.

## How the terrain is made (owner's workflow, 2026-12-16)
- The normal world being unaffected is by design.
- The centre is a fixed piece of land, so its skeleton terrain can be sculpted instead of only written as maths: a first pass generated from this design, refined in WorldPainter (or a similar tool), exported as a height image, and stamped by the mod into every world. Details are added after the skeleton is final, piece by piece: valley, Greywaste, mountains.
- Working loop: Claude produces a piece and reports with screenshots; the owner prompts changes; repeat until it matches.
- To check during the terrain proof, before relying on this: that WorldPainter can export and re-import heights up to y 736 for a 6,000 by 6,000 block area, and how large the height image makes the jar. WorldPainter is a download and needs the owner's approval. If it does not fit, the terrain stays generated by rules.
- For structures: Claude writes structure pieces by code; a tool that lets a script place blocks in a running world on NeoForge 1.21.1 is to be looked for; the owner's AI build tools (Moxel, Gen MC, Minetecture; links not yet given) may supply hero pieces if they export schematics; Axiom for the owner's hand polishing.

## Build order

**Foundation (first):**
1. The new mod jar.
2. Seed-independent terrain for the Greywaste, the horseshoe range with its four ways in, and the valley with rivers and lakes; the blend into the seed's world; ocean clearing.
3. The raised build limit.
4. Ash and autumn ground; bare rock on the mountains with the four distinct shapes.
5. Placeholders: palace wall with four gate gaps, signposts, camp markers, and today's tower at the centre.
6. Other mods' structures kept out; solid rock underground with the bedrock roof under the valley.
7. Tests: identical terrain under two seeds, and chunk speed at the raised build limit.

The owner reviews screenshots and an overview first; only then is it installed in the pack.

**Later, each its own step:** the new Spire and teleport menu; floor arenas in their own space; the palace; the fog wall and its skill; working camps and camp travel; building and digging rules; the level curve change; region themes (snow, volcanic, forest); valley monsters and patrols; Greywaste ruins, rifts, wandering boss and dust storms; shader support; the underground; quest lines; story and names.

## Building in parallel (owner's plan, 2026-12-16)
- **Until the foundation is finished and the owner has approved its screenshots, one session builds.** Everything rests on the terrain proof, so a second builder would be working on a core that may still change.
- Safe beside the builder at any time, because it touches no mod code: research (WorldPainter limits, in-game build tools for NeoForge 1.21.1, shader licences), design (the Spire's look, the palace, the region themes, story and names), and pack work (porting mods, restoring configs).
- **After the foundation is approved, the owner wants several sessions finishing the mod at once.** Sections separate enough for that: the Spire and its teleport menu, the floor arenas, the fog wall and its skill, camps and camp travel, the palace, each mountain region's theme, valley and Greywaste content.
- Rules for parallel sessions: each in its own worktree and branch; one section per session, named in the owner's first message; no two sessions edit the same files; each updates only its own part of the notes; merged one at a time; commit files by name, never everything at once; only one game test window at a time (monitor 1).
- **Owner, 2026-12-17: the environment must be as good as it can be made.** Use custom-built trees (several hand-designed shapes and sizes per region, not the game's stock trees or one repeated shape), and the same care for rocks, fallen logs, undergrowth and other ground detail. This applies to every session that shapes or dresses the land.
- **Owner, 2026-12-17, the most important rule for anything built (trees, rocks, palace, camps, arenas, the Spire, the fog wall): work from the best designs that can be found.** Before designing a build, research how the best Minecraft builders do that kind of thing (custom tree techniques, organic terrain, castle and palace architecture, block palettes, depth and detailing) and look at real-world references too. Show the owner the references and what is being taken from each before building in full. Learn technique and style from them; do not copy one specific build block for block. Using someone's actual files (schematics, tree packs) is a download: it needs the owner's approval and a licence that allows it.
- To keep files apart: the environment session owns `Terrain.java`, `Fill.java`, `Flora.java` and the biome files; the palace session moves the palace out of `Marks.java` into its own file; camps wait until the palace is merged; floor arenas wait until the Spire is merged. Other sessions add new files instead of editing these.

## The environment's references (environment session, 2026-12-17)
What the land's look is built from. Technique and style only; no build is copied and no files are used.

| Reference | What is taken from it |
|---|---|
| Bedporsche, "How to make custom trees?" (Planet Minecraft blog) | Skeleton first; a leaf cluster on every branch end, never one ball; clusters shrink towards the top; snow of mixed depth on conifers; two leaf kinds |
| lasagnaes, "How To: Build a Tree" | The trunk divides into limbs instead of thinning away; a wide base needs roots, more of them away from the lean; conifers show none |
| Petra Dolovski (DiamondLobby), custom tree guide | Leaning trunks, one counter-branch, domed clusters with more leaf above the branch than below, willows |
| Game.Guide, large and small trees | About four main limbs of different lengths; wood showing through the crown |
| LimeeFox (lodgepole spruce), DeliSpaceRanger (cypress) | Bark-on-all-sides wood blocks; tiers of boughs; pruning boxy corners |
| DreamWanderer and mg4015, forest tutorials | Big trees first and far apart, smaller kinds in the gaps, then undergrowth, logs and bushes |
| McMeddon, map update history | Every kind as an age series with rare giants; forests broken by open pockets; snow chosen apart from rock |
| Conquest Reforged and WesterosCraft gradient guides | Blocks change in ordered steps and patches of some size, never random speckle or flat bands |
| SkyblockSquad (Marvin), stone overhang tutorial | Moss and turf lapping over cliff tops; darker stone in the cracks |
| Polystruct, WorldPainter terrain notes | Rock on steep slopes, soil on level ones; forest floor of podzol, coarse dirt and grass in blobs |
| iTechGuides and G-Portal volcano guides | Magma in broken seams ringed by dark stone; lava in several small places, not one sheet |
| Real places: columnar basalt (Giant's Causeway), scree slopes, Zhangjiajie, Mount St Helens' blast zone, alpine glaciers, New England and aspen autumns | Upright basalt columns; stones at the foot of slopes; green on every ledge; standing and fallen dead trunks in ash; blue crevassed ice; colour in drifts by kind of tree |

Showcase maps looked at for style: McMeddon's Oxardar (alpine), Cekrastor (volcanic) and Racarion (stone pillars), lentebriesje's tree repository, Murokmakto's boreal tree pack. Links and the licence shortlist of tree and rock packs are in the sessions' shared notes file `environment-research.md`.

## Claude's readings, confirmed by the owner on 2026-12-16
These were filled in by Claude where the owner's answers left a gap or pulled two ways; the owner has confirmed them.

1. **Edge camps:** eight of them. Any edge camp can be travelled to once the fog has lifted, even uncleared; inner camps only once secured. (The owner wrote "teleport to ones you have already cleared" and also chose "travel to all four right away, arriving into the fight".)
2. **Respawn:** "always an edge camp" is read as the secured edge camp nearest to where the hunter died, or the nearest edge camp if none is secured.
3. **Valley floor at y 100** and build limit y 736, to make room for the cavern.
4. **Mountain digging:** "the top few blocks" is read as 6.
5. **Fog wall thickness:** about 40 blocks; thickness costs no performance.
6. **Frost's trail is on foot;** a horse left at a camp rejoins its rider at the next camp.
7. **Camp count** grew from "about 20" to 28 because of the extra edge camps the owner asked for.

## Not decided
- Story and all names (parked).
- How camps are held and cleared in detail (the owner has ideas).
- The three regions' environmental challenges.
- How much harder floors and camps get with a party.
- Which shaders are supported.
- How the quest lines are built.

## Technical approach and risks
- Run on 2026-12-16: the chunk generator is taken over near 0,0 for terrain, biomes and structure placement, after the terrain mods have done their work; two seeds give identical chunks at seven test sites.
- Checked 2026-12-16: Hollow Crown's build limit (y 736) holds with Tectonic 3.0.28 loaded, and Tectonic's terrain still stops at y 320.
- The mountains are far taller than normal terrain, so chunks in the range will be heavier to store and draw. To be measured.
- Distant Horizons 3.4.1 checked on 2026-12-16: it draws the range to y 500 and shows the whole crown from the palace, but only with its `generatorPlan` set to `CHUNKS_ONLY`; its default first pass shows the seed's land inside the region. Details in HANDOFF.md.
