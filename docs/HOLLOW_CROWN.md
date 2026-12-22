# Hollow Crown: design of the centre region

Status on 2026-12-16: the owner has read this document and the map and confirmed them ("everything looks correct"), including the seven readings below. The terrain proof is done (identical under two seeds, build limit y 736 at no measurable generation cost); the terrain itself is a crude skeleton, see HANDOFF.md. The owner approved the design and said a new session should start the build; see "NEXT STEP" in HANDOFF.md. Names are placeholders; the story is parked. **2026-12-17: the camp, death and Spire sections were rewritten after a design discussion with the owner (40 floors, four bosses, shared progress, camp clearing, the respawn screen).**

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
| The Spire | centre | White marble and gold tower, about 280 blocks from the hall floor to the tip (10 tiers of 22 and a 60-block crown) and about 104 across at the plaza: a hollow shell with a hall; its 40 floors are elsewhere. |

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
- **The fog pictures, looked at 2026-12-20** (`hollowcrown/run/shots/screenshots/hc-fog-*.png`, taken 2026-12-17; the fog code has not changed since): from outside the wall reads well, a soft white dome of cloud over green land, dark navy at night, and it thins cleanly while lifting. Inside it the ash plain fades to grey at a short distance, as meant. Two things look weak: from high above (`hc-fog-from-above.png`) the fog covers only a patch near the camera, so the region shows as a flat square slab with straight, sheer edges; and inside the fog lifted (`hc-fog-inside.png`) the Greywaste is a very flat pale plain of dead trees and rock piles. Neither changed in this pass; both are for the owner's Hollow Crown polish.
- **The Greywaste's shape (2026-12-21, overnight, Claude's recommended pick under the owner's "use the recommended picks"; strike or tune freely):** the plain was a near-flat table (±2.5 blocks). It now has long ash swells (±7 blocks, about 230 blocks across), low ridges cut by the wind (up to 3.5 blocks, in some stretches only), and colour that follows them: cinders and soot gather in the hollows, the crests are bleached pale. All of it fades out over the last 260 blocks before the fog wall (so the blend into the seed's land is unchanged) and before the mountains' foot. Code: `Terrain.wasteFade`, `wasteSwell`, `wasteRidge`, `Land.waste`. Proof: seeds 1 and 2 match inside the region; only the Greywaste site and the two camps standing in it changed. Pictures: `hc-far-from-west-waste.png`, `hc-camps-*-waste.png`. The "square slab" seen from high above was the edge of the generated chunks in a test world, not the terrain; nothing to change there.

## Camps and travel
Camp and Spire rules were worked out with the owner on 2026-12-16 and 17 and replace the earlier, thinner version. Like the raid design (docs/RAIDS.md) they are open to improvement; numbers are placeholders. *(Claude)* marks a suggestion of Claude's the owner accepted in general ("go with your recommendations") without discussing it.

**Travel**
- **Outside the fog wall** all transport works as normal.
- **Nothing teleports a hunter into the region from outside**, except to an edge camp.
- **Edge camps:** eight, just inside the fog wall, one at each entrance and one between each pair. They are held by monsters like every other camp.
- **Inner camps:** about twenty, at fixed places along the four routes: in the Greywaste, at the foot of the mountains, part-way through, at the valley's mouth, and at each palace gate.
- **Each camp has a gate** that lights when the camp is secured. Stepping through shows the camp map: every secured camp can be chosen, and so can the next held camp on the hunter's route, marked hostile (arriving at its safe radius, facing the fight).
- **A ridden horse travels with its rider** between camps.
- **Teleporting out of the region** works only from a camp.
- **Off inside the region:** beds setting a respawn point, Nether portals, and players' own Waystones.
- **No flying** from the fog wall inward (today the limit is 1,000 blocks).

**Who holds a camp**
- A camp is a structure held by **one elite and its garrison**, with no spawners. The elite is any suitable monster from the pack's pool (the owner's example: an elite mutant zombie); the garrison is drawn from monsters of the same theme.
- Themes are **monster families** kept in a data file across all the pack's mob mods (undead, beasts, constructs, drakes, frost, flame, forest and so on), so a new mob mod is added by listing its monsters. *(Claude)* The region weights the roll: Frost camps lean to frost families, Ember to flame.
- A camp's elite and family are rolled once and stay until it is cleared, so a party can scout it and come back prepared. *(Claude)*
- Garrisons grow inward: about 8 at the edge, 20 or more at the palace gates (locked 2026-12-17). Difficulty is fixed per camp, not scaled to the party; tuned in the harmony stage.

**Clearing a camp**
- **A safe radius of 48 blocks** surrounds each held camp (locked 2026-12-17). On entering it the System prompts the hunter, in the style of a raid: a camp-clear quest showing the camp, the land's level, the elite's family, the party with a ready check, and what clearing unlocks (travel and a spawn point).
- **Declining is free;** the prompt returns on the next approach. **Walking in without accepting** finds an empty structure: no monsters, and its loot locked.
- **Accepting** makes the garrison appear and starts the tracker. **The elite fights from the start**, beside its garrison (locked 2026-12-17). *(Claude)* Monsters still alive after a while glow, and one stuck in a wall is pulled back.
- **Everything killed:** the camp's fire and gate light and the camp is secured.
- **Fleeing** (everyone leaves the radius) resets the fight with the same elite and family. Loot and XP already earned are kept.
- **XP** is split evenly inside a party; between parties it follows contribution. Another party may join a clear in progress.
- **A secured camp is safe forever and open to everyone.** Friends who join late inherit the whole network. *(Claude)* Monsters do not spawn or path inside one, and valley patrols turn away at its edge.
- Each camp is therefore fought once per world: 28 fights in all.

**What a secured camp offers (locked 2026-12-17): travel and spawning, nothing more.** Players may set up their own things there (crafting tables, chests and the like): placing blocks, and breaking the ones they placed, is allowed in a secured camp; the camp's own structure stays protected.

**Edge camps (locked 2026-12-17):** once a hunter's fog has lifted, any edge camp can be chosen on the camp map even while held, arriving at its safe radius facing the clear. Inner camps only once secured (or as the next held camp on the hunter's route, as above).

**Camps are locked by the owner (2026-12-17).** Still open, by design: the families and which elites belong to each (waits for the final mod list).

**Built for the rough draft (2026-12-17, branch `claude/camps-protection-2833bd`):** the question, the garrison and elite, fleeing, securing, travel from a camp's post, the respawn screen and protection, in Solo Leveling's `Camps.java`, `Wards.java` and `client/Camp*.java`. Camps then kept a placeholder look; since 2026-12-20 all 28 are built (docs/CAMP_DESIGN.md) and a secured camp lights its waygate and hearth. Every number not given above is a placeholder listed in HANDOFF.md ("Rough draft: camps, the respawn screen and protection").

## Death
- Keep inventory is off. The Corpse mod holds the hunter's items where they died.
- **Respawn screen** (a custom screen in the System's style): the nearest secured camp, offered first; any other secured camp; or the hunter's own spawn point (their last bed). Beds do not set a spawn inside the region, so that point is always outside the fog: a hunter going in for the first time sleeps just outside the wall, and wakes there if they die before securing a camp.
- **At a camp being cleared:** the corpse stays where the hunter fell; after a hunter's second death in the same attempt their corpses are moved to the edge of the safe radius.
- Gear is never lost for good: the rules for found dungeons and gates are in docs/RAIDS.md.
- Dying on a Spire floor is not a real death (see "The Spire").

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
| The Spire, palace and camps | Protected: nothing can be broken or placed. Exception: in a secured camp players may place their own blocks (crafting tables, chests) and break those again |

Building shelters and fighting positions along the way is wanted. Roads and trails are not protected.

**Rough draft (owner, 2026-12-17): protection only.** Built: the Spire (its own rule in `Spire.java`), the palace to its outworks (322 blocks from 0,0) and each camp (12 blocks round its post) cannot be broken or built on, and explosions leave them whole. The mountain and valley rows above are NOT built for the draft: mountains, valley, beds, Nether portals, ender pearls, the no-fly zone and the palace gates are as they were.

## The Spire
**The tower**
- A hollow shell about 280 blocks tall with one room: the ground-floor hall. Nothing else inside is loaded or walkable, for performance. A sealed stairwell and an open shaft above the hall are for show.
- The outside lights up with progress, so the valley can see how far the world has climbed.
- Concept of the hall: white marble and gold, dark and empty, with the System's crystal over a round dais as the only light. The teleport menu opens at the dais.

**Floors**
- **40 floors** (not 100), in their own pocket space, reached only by teleport. Fewer floors so each can be a place someone chose, not a slog.
- **Bosses on floors 10, 20, 30 and 40:** the Ender Guardian, Maledictus and Ignis (all from Cataclysm), then the Sovereign, who is the pack's own final boss and a separate build later. Each borrowed boss is fought in its own mod's arena structure, placed in the pocket space. *(Claude)* Their structures are switched off in the normal world, so the Spire is the only place they are met; the System supplies or triggers whatever wakes each boss.
- **An elite floor** at floor 5 of each ten: an elite and its garrison, as at a camp.
- **Monster levels 101 to 200** across the 40 floors, about two and a half levels a floor.
- **An ordinary floor** is a place held by boosted monsters of one family, sometimes with a twist (darkness, no natural healing and the like). Its place is an existing structure (vanilla, or from the pack's mods, chosen by size from the structure catalogue of docs/RAIDS.md) or a schematic, small and familiar low down and grand near the top. No loot chests: a floor's loot comes from its monsters.
- **How a floor exists:** it is placed when someone enters and wiped when it has been empty for a few minutes. One instance per floor; only floors in use exist.

**How floors look: locked 2026-12-17, option (a).** About eight handmade boxed landscapes, each with a structure dropped in, plus the four boss floors (10, 20, 30, 40), each in its own Cataclysm arena. That is 36 landscape floors plus 4 arena floors = 40. Each boxed landscape is designed in the research-first way. Options (b) and (c) are not chosen; the owner may revisit them later.

**Former parked text, kept for history:** The owner wants designed, boxed-in environments (a fixed-size box with its own scenery and natural-looking edges) and will decide how far to go after the Hollow Crown's environments show what this way of building costs in time and credits. Options kept open: (a) about eight handmade boxed landscapes with a structure dropped into each, giving 36 floors; (b) the same plus four to six fully handmade signature floors; (c) all 40 fully designed. Until then a structure on a plain slab with a fog wall is a valid floor. Any build follows the research-first rule under "Building in parallel".

**The menu**
- The tower drawn as 40 cells: cleared, next, locked, with the four boss floors marked. Selecting a floor shows its place, the family holding it, its twist and whether the hunter's own first-clear reward is still waiting, with a party ready check before anyone is teleported.
- After a clear the System offers the next floor or the hall, once everyone agrees. Both are teleports.

**Progress and rewards**
- **Progress is shared by the whole world:** a floor cleared by anyone is cleared for everyone, and anyone may enter any cleared floor plus the next one. A solo clear counts.
- **Loot (locked 2026-12-17): mob drops on every floor, plus a loot chest after each boss on floors 10, 20, 30 and 40.** Rewards are personal: a hunter's own first clear of a floor or boss pays in full, whenever it happens; replays pay less. What the rewards are waits for the final mod list.
- Clearing floor 40 is the ending (locked 2026-12-17: no credits screen; a plain message in the System window after floor 40). At launch floor 40 is an Ignis rematch in its Cataclysm arena until the Sovereign is built. The floor can be replayed.

**Rules on a floor**
- Other players may join a floor in progress. XP is split evenly inside a party and by contribution between parties.
- A hunter who dies spectates until the floor ends. When nobody is left alive the floor resets and everyone is returned alive with everything they carried. No ban, no tally, nothing lost: the Spire is where hunters are meant to keep trying.
- Logging out inside returns the hunter to the hall; a crash followed by a quick return puts them back in. If the last living hunter disconnects, the floor resets.
- Blocks may be broken and placed inside a floor (it is wiped anyway); its edge cannot be broken.
- Mounts and pets wait in the hall. (Shades were cut on 2026-12-17.) No timers, keys or entry costs, and no leaderboards.
- The pack must be clearable solo.

**The eight landscapes and their twists (built 2026-12-17, branch `claude/spire-landscapes-d36799`)**
Code-built, as the owner chose on 2026-12-18. `SpireLandscapes.java` draws each landscape on a 65 x 26 x 65 canvas, builds it in a test world and saves it as `data/solo_leveling/structure/spire/landscape_<n>.nbt` (run `gradle --offline runLandscapesServer`; it writes straight into `src/main/resources`). Fixed seeds, so a rerun gives the same templates; change the code and rerun to change a landscape. The outer faces are rock or barriers (the floor's unbreakable edge), the bottom layer is bedrock or rock, and the roof is barriers over the open-sky ones. Hunters arrive at the `entry` marker (x 32, z 53, looking north); each has 10 to 13 `spawn` markers on open ground. Vanilla blocks only, and nothing worth mining out (no ore blocks, anvils, gilded blackstone), since a floor is rebuilt on every climb.

| n | Family | Landscape | Twist (lang name / line) |
|---|---|---|---|
| 1 | Undead | Vaulted crypt: nave of columns with ribbed arches, aisles of tombs (some broken open), burial niches, soul-lantern chandeliers, two soul-fire ossuary pits, an altar dais in the north | **Grave Hush**: hunters heal half as much |
| 2 | Beasts | Sunken jungle: mossy hills, a stream with mud banks, a giant ribcage arching over it, six great 2x2 jungle trees with buttress roots and vines, bamboo, undergrowth, vine-hung cliffs | **Hunting Ground**: monsters get Speed I |
| 3 | Constructs | Forge hall: lava crucible under copper grates at the centre with a funnel hood, glowing lava channels under grates, copper gears on the walls, catwalk at y 10 with stairs, presses on chains, copper lamps | **Iron Hide**: monsters get Resistance I (a fifth less damage) |
| 4 | Drakes | Rock highland: canyon walls banded in granite, tuff, calcite and dripstone; four terraced mesas with log nests (hay and bones), four needles of stone, a wind-cut arch, a drake skeleton, scorched ground | **Hoard Fury**: monsters get Strength I |
| 5 | Frost | Ice cave: frozen lake (ice over water), ragged ice-and-stone roof with icicles and cracks that let the daylight in, ice spires, crystal clusters lit from within, lamps glowing through the ice, a frozen dead tree | **Bitter Cold**: hunters get Slowness I, with snowflakes |
| 6 | Flame | Burnt hall: basalt colonnade with shroomlight caps, lava moats in the side galleries (bridges every 14 blocks), brazier throne, lava falls behind iron bars, roof broken open over the middle, crying-obsidian obelisks | **Burning Ground**: every 6 s a patch near each hunter glows for 1.5 s, then bursts (4 damage and 3 s of fire within 1.8 blocks) |
| 7 | Forest | Forest ruin: stone-brick temple platform with a sunken lily pool, a ring of ten broken columns (two joined by an arch hung with glow berries and a spore blossom), fallen walls, great dark oaks, oaks and flowering azaleas | **Verdant Mending**: monsters heal 1% of their health a second |
| 8 | Void | Void rift: end-stone banks either side of a rift about 10 deep (end rods and amethyst at the bottom), three purpur bridges, obsidian spikes, floating isles with chorus, purpur ruins, floating glass shards | **Weightless**: hunters get Slow Falling and Jump Boost II (so the rift is a fall, not a death) |

- `SpireTwists.java`: `SpireTwists.of(family)`, `forFloor(floor)` (null on boss floors), `on(player)`. Lang keys `spire.solo_leveling.twist.<family>` and `.desc` (one line, at most 60 characters). Hunter effects are refreshed every second while on the floor and run out 2.5 s after leaving. Monster twists are applied once a second per floor. Spectating (fallen) hunters are left alone; creative hunters are never burned.
- Defaults chosen by the builder session, all first guesses for the balance pass: the twist numbers above, Burning Ground's timing, the 1% mending.
- Screenshots looked at (2026-12-17): all 24 views; the crypt was lit up, the roost recoloured and its smoke removed, the frost cave thinned and opened to the sky, the rift walls darkened and the flame hall roof opened after the first pass. The crypt stays dim on purpose.
- Screenshots: `gradle --offline runSpireClient -Ponly=land` (or `land-3` for one) saves `spire-land-<n>-a/b/c.png`: at the entry, above it, and from the north looking back.

**To check when it is built**
- Whether each boss's arena structure can be placed alone in a pocket space (they are large, built from many pieces, and at least one normally generates in another dimension). The fallback is a purpose-built arena.
- Boss behaviour and fight length at levels 125 to 200. No scaled hit may kill outright (docs/RAIDS.md).
- Today's Spire in the Solo Leveling mod (100 fights in ten physical tiers) is the placeholder this replaces.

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

## Mountains and meadow redesign (2026-12-21, branch `claude/crown-mountains-meadow-6a6a63`)
The owner asked for the mountains and the meadow to be redesigned and gave no detail, so every point below is Claude's default, numbered so the owner can strike or change any of them (the same list is in `docs/CHECKLIST.md`, section F). Nothing in the tables above changes: the four regions, their heights, the four ways in, the camps, the glacier, the falls and the lava lakes all stay where they are.

**How "mountains" and "meadow" were read.** Mountains: the whole range, all four regions. Meadow: the valley's open ground, the gold grass between its woods (the woods themselves are not redesigned). If the owner meant something narrower, say so and the rest is dropped.

**What was weak (pictures `docs/shots/hollow-crown/mm-before/`)**
- *One wall, no summits.* Every range was "a profile times noise": from the Greywaste Frost is a saw-blade of forty equal teeth, with no peak the eye goes to and no saddle between peaks.
- *No foothills.* The range stood straight up out of a flat plain on both sides; from the valley the west shoulders are one dark sheer curtain.
- *Lumps instead of ridges.* The detail was even noise, so nothing ran down the slope: no spurs, no gullies, no talus.
- *Verdant was a wedding cake.* Every terrace the same 26 blocks, level and unbroken for hundreds of blocks; Ember's 85-block steps the same.
- *One grey.* Three of the four ranges are the same mid-grey stone with thin seams; only snow, moss and basalt tell them apart.
- *The meadow was the forest floor without trees:* dead level (the 4-block roll shows only as contour rings), one saturated mustard, thin grass, flowers as a few dots, nothing to walk towards, and its outline was random blobs unrelated to the water or the hills.

**The mountains, new**

| | Choice |
|---|---|
| M1 | **A skyline with a hierarchy.** Each region gets one great peak and two or three lesser ones at fixed places; the crest between them drops to saddles at about two thirds of their height. Placeholder names (names stay parked): **the Fang** in Frost (the highest point of the Crown, about y 500, a horn with three arêtes), **the North and South Shoulder** either side of the Royal Pass (about y 470 and 450), **the Cauldron** in Ember (a breached volcano, rim about y 430 to 445, a lava lake 54 blocks across in its crater at y 408), **the Three Sisters** in Verdant (rounded green domes, about y 350 to 390). |
| M2 | **Foothills on both sides.** Outward, ridges run 150 to 250 blocks into the Greywaste and sink into the ash in steps. Inward, spurs and benches come down into the valley, so the wall is reached over rising ground. Foothills stay clear of the four routes and of every camp. |
| M3 | **Ridges and gullies follow the fall line.** The detail is stretched along the slope and warped, so spurs, couloirs and stream gullies run down from the crest instead of lumps lying anywhere. |
| M4 | **Frost:** the Fang and its neighbours are true horns (concave faces, sharp arêtes), with cirque bowls under them; the glacier keeps its basin. |
| M5 | **Ember:** the tablelands keep their flat tops and slot ravines, but the steps are of uneven height (about 40 to 110) and the plateau edges are scalloped. The Cauldron stands over them. |
| M6 | **Verdant:** terraces of uneven height (about 10 to 40) that come and go along the slope, with smooth forested ridge between; and **the Pillars**, a field of free-standing stone towers with green caps on the inner slope (the Zhangjiajie reference already in the table above). |
| M7 | **West:** the two Shoulders are separate buttressed massifs with a deep notch between them and the rest of the range, so the Pass reads as a gate from far off. |
| M8 | **A rock palette for each region, changing with height.** Frost: dark at the foot (deepslate, tuff), grey stone in the middle, pale near the top (andesite, diorite, calcite) under the snow. West: pale "royal" stone, diorite and calcite banded with andesite, so the Pass echoes the palace and the Spire. Verdant: dark wet rock (tuff, deepslate, mossy cobble) under the green. Ember unchanged. Changes come in ordered bands and patches, never speckle. |
| M9 | **Scree and alpine meadow.** Gravel and cobble fans at the foot of the big faces; under the snow line, level shelves on Frost and the West carry turf, short grass and mountain flowers (cornflower, oxeye, allium, azure bluet). |
| M10 | **Unchanged on purpose:** the route corridors (the cuts the four ways in run through), camp positions, the glacier, Verdant's falls and Ember's lava lakes. Camps re-level themselves into whatever ground they now stand on. |

**The meadow, new**

| | Choice |
|---|---|
| W1 | **Fewer, larger meadows with a reason to be where they are:** water meadows along the two rivers and the lake shores, and open downs across the valley's middle; the woods keep the higher ground towards the mountains' foot. |
| W2 | **Rolling ground.** Long swells (about ±6 blocks), rounded knolls up to about 19 blocks high and shallow dells, in the meadows only; the palace grounds, trails and camps stay as they are. |
| W3 | **Three small ponds** (still water at the valley's water level, sand and gravel shores; at -544, 112, at 184, 584 and at 528, 240). |
| W4 | **Its own biome, `hollow_crown:meadow`:** a softer straw gold (grass `#E2C45E`) against the forest floor's orange gold, so meadow and wood read apart from above. |
| W5 | **Thick grass.** About three quarters of the ground carries grass: short grass, tall grass in the lee of the swells, ferns at the wood's edge. |
| W6 | **Flowers in broad drifts, one colour leading each meadow:** red (poppy, red and orange tulip), blue (cornflower), white (oxeye, azure bluet, lily of the valley), purple (allium, lilac), gold (dandelion, sunflower). Drifts are 25 to 70 blocks across, thick at the heart and thinning out; two colours meet only at a drift's edge. Vanilla flowers only. |
| W7 | **Things to walk towards:** a lone old oak on some knolls; **standing stones** (three rings of rough menhirs, each on its own low mound with the trees held back around it, mossed, one stone fallen, no builder's blocks; at 208, -624 north, -464, -264 west and 600, 150 east); aspen copses of five to nine trees; mossy rock slabs breaking through on the knoll tops; fallen logs. |
| W8 | **The wood's edge is feathered:** bushes and young trees step down into the grass instead of the forest stopping on a line. |

**As built (Hollow Crown 0.6.0).** Heights: Frost 499, West 467, Ember about 445, Verdant 391 (before: 500, 454, 421, 390). About 40% of the valley is open meadow. The Pillars stand around -330, 905 (a field 350 blocks across). Pictures before and after: `docs/shots/hollow-crown/mm-before/` and `mm-after/` (`hc-mm-*` are in-game views from `gradle --offline :hollowcrown:runTerrainShotsClient`; `offline-*` are drawn straight from the terrain code with `hollowcrown/tools/RenderView.java` and `RenderScene.java`, which see further than the game's 512 blocks). Frost's snow still creeps onto the meadows nearest the Frost range, as it did before.

**Not touched:** the valley's woods and tree shapes, the Greywaste, the palace, camps' builds, the fog wall. Land already generated in an old save keeps the old shapes: use a new world.

## Claude's readings, confirmed by the owner on 2026-12-16
These were filled in by Claude where the owner's answers left a gap or pulled two ways; the owner has confirmed them.

1. **Edge camps:** eight of them. Any edge camp can be travelled to once the fog has lifted, even uncleared; inner camps only once secured. (The owner wrote "teleport to ones you have already cleared" and also chose "travel to all four right away, arriving into the fight".)
2. **Respawn (superseded on 2026-12-17 by the respawn screen under "Death"):** "always an edge camp" was read as the secured edge camp nearest to where the hunter died, or the nearest edge camp if none is secured.
3. **Valley floor at y 100** and build limit y 736, to make room for the cavern.
4. **Mountain digging:** "the top few blocks" is read as 6.
5. **Fog wall thickness:** about 40 blocks; thickness costs no performance.
6. **Frost's trail is on foot;** a horse left at a camp rejoins its rider at the next camp.
7. **Camp count** grew from "about 20" to 28 because of the extra edge camps the owner asked for.

## Not decided
- Story and all names (parked).
- What the Spire's floors look like (parked; see "The Spire").
- Spire and camp rewards (wait for the final mod list).
- The three regions' environmental challenges.
- Party difficulty: fixed per camp and floor for now; tuned in the harmony stage.
- Which shaders are supported.
- How the quest lines are built.

## Technical approach and risks
- Run on 2026-12-16: the chunk generator is taken over near 0,0 for terrain, biomes and structure placement, after the terrain mods have done their work; two seeds give identical chunks at seven test sites.
- Checked 2026-12-16: Hollow Crown's build limit (y 736) holds with Tectonic 3.0.28 loaded, and Tectonic's terrain still stops at y 320.
- The mountains are far taller than normal terrain, so chunks in the range will be heavier to store and draw. To be measured.
- Distant Horizons 3.4.1 checked on 2026-12-16: it draws the range to y 500 and shows the whole crown from the palace, but only with its `generatorPlan` set to `CHUNKS_ONLY`; its default first pass shows the seed's land inside the region. Details in HANDOFF.md.
