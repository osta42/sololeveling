# Hollow Crown: design of the centre region

**Shown to players as Kingswake since 2026-12-24, with new names for its lands, roads and camps: `docs/STORY.md`. This file keeps the old names, as the code does.**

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
**The mountains' look below (glacier, plateaus, volcano, terraces) was replaced on 2026-12-23 by one dark forest range: `docs/overhaul/dark-range.md`. The four ways in keep their lines and their own shapes.**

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
- **Inner camps:** twelve (owner, 2026-12-23; the code still has twenty), three on each route: at the foot of the mountains, at the valley's mouth, and at each palace gate. The camps in the Greywaste and part-way through the mountains are dropped.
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
- Each camp is therefore fought once per world: 20 fights in all (12 inner, 8 edge).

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

**Building everywhere (owner, 2026-12-25: "allow building GLOBALLY AND IN DUNGEONS AND DESCENT"). This replaces the table above and the draft below for players.** Survival players may place, break, use buckets and pistons at the Citadel, the camps, the basement, in sealed gates and on the descent's floors. Kept on purpose, Claude's picks:
- Cannot be broken: the lift's dial, a camp's post, the outermost blocks of a floor and its lowest two layers, a gate's seal, anchor and Lord's chest, another hunter's reward chest, and Maledictus' sealed chest until he is beaten (nothing may be placed against it either).
- Explosions and monsters still break nothing at the Citadel, the camps, in gates and at a floor's edge.
- Floors and gates are wiped when they end or stand empty: what is built or stored there goes with them.

**Rough draft (owner, 2026-12-17; replaced for players on 2026-12-25): protection only.** Built: the Spire (its own rule in `Spire.java`), the palace to its outworks (322 blocks from 0,0) and each camp (12 blocks round its post) cannot be broken or built on, and explosions leave them whole. The mountain and valley rows above are NOT built for the draft: mountains, valley, beds, Nether portals, ender pearls, the no-fly zone and the palace gates are as they were.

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

## Redesign, round two: the owner's direction (2026-12-21 and 22)
The owner saw the first redesign (above) and answered two quizzes and a long form in the lead session. **These answers override the defaults M1 to M10 and W1 to W8 wherever they differ.** Nothing in this section is built yet: it is the record of what was chosen, the research the owner asked for, and the sizes still to be picked. Checklist: `docs/CHECKLIST.md` section G.

### What the owner said
- Mountains: "i want to downscale the enviroments, id rather have smaller moutnians that are more detailed and look more real". On the silhouette from afar: "nah im not worried about this". On sizes: "i mainly want smaller scale but alot more detail, you can show me inspo from pro builders and we can decide smth better".
- Meadow: "i loike the design it currently has but i want it to be more grand and beautiful with denser foliage and things like that ... you need to research and find inspo from pro builders to make the best image possible".
- Paths and camps: "my main knock is that the camps and paths are all very uniform, i dont want a straight path thru the meadow, making it wind thru the terrain and dense meadow would be alot more immserive, and then outside in the wastes if it was also not a pin straight path that would be best. then i want to overhaul the walls and wahts in them".
- Inside the walls: "i want the walls to be alot taller, and then the grounds inside to not be flat, i was also thinking of doing a complete redeseign and going for a more medival, darker style build where we go fight bosses in a castle after getting thru the walls and then proceed to the tower".

### What the owner picked
| Area | Picked | Not picked |
|---|---|---|
| Mountain look | Alpine: sharp ridges, snow, scree, a tree line | |
| Mountain details | Waterfalls and streams; forested lower slopes; rock strata and mixed stone; caves and overhangs; boulder fields and scree | Alpine lakes; ruins and watchtowers |
| Regions (Frost, Ember, Verdant) | Keep, but toned down | |
| Region size | 3,000 blocks from edge to Spire, as now (the owner moved it up from 2,000): the map keeps its size, the mountains shrink | |
| Meadow foliage | Density 9 of 10 | |
| Meadow colours | Lush green with wildflower patches | |
| Meadow contents | Water, ruins and camps, rolling ground | Lone giant trees |
| Meadow water | Small streams; ponds with reeds and lilies | A winding river, a large lake, marsh, waterfalls |
| Meadow ruins | Standing stones and shrines; old farmsteads and wells; broken bridges; statues of the old kingdom; overgrown watchtowers | Fallen walls and arches |
| Paths | By zone: remains of a broken old stone road in the Greywaste and near the palace, a soft worn dirt trail through the meadow. All winding, none straight | |
| Along the paths | Bridges over water; signposts and milestones; lanterns or braziers; forks and side trails to secrets; lookout points with a view | Stretches where the path is lost; wrecks and battle sites |
| Camps | Different layouts; camps fitted to their land (overhang, riverbank, ruin, hilltop, not a flat pad); different sizes | Stories in them |
| Walls | The palace wall and gates, and the grounds inside: phase two, below | |

**Left at the form's default, so not yet a real choice (to confirm):** highest peak y 300 (now about y 500); path winding 7 of 10; 12 inner camps (now 20, plus 8 at the edge).

### What this overrides in the first redesign
- M1, M4 to M7: peaks come down by a third to a half; the skyline's far-off silhouette no longer drives the design. Ember's tablelands and Verdant's terraces give way to the alpine look in every region; each region keeps its own colour and weather, toned down.
- W4, W6: the meadow goes from straw gold to lush green, flowers in patches. W5: denser still. W7: lone old oaks go; standing stones stay and are joined by the other ruins. W3: ponds stay and gain reeds and lilies; small streams are added.
- Kept: rolling ground, the meadow biome, the feathered wood edge, foothills, fall-line ridges, rock palettes by height, scree.
- The valley's woods: the owner has not said. **Question:** do the autumn woods (gold and crimson) stay beside a green meadow, or turn green too?

### Inspiration: options for the owner
Found by search and picked from the results' descriptions; the pages have not been studied block by block, and nothing was downloaded. Each line says what to borrow.

**Mountains**
- [Berotorm](https://www.planetminecraft.com/project/berotorm/) by McMeddon: an alpine world. Borrow: how the forest climbs to a tree line and thins, and rock showing only where it is steep.
- [Wolerian](https://www.planetminecraft.com/project/wolerian/) by McMeddon: a 4 km island with its own biomes. Borrow: mountains that are modest in height yet read as big because valleys, streams and cliffs are finely cut.
- [Vales of Amoril](https://pcgamer.com/this-hyper-realistic-minecraft-map-looks-as-good-as-the-real-deal) by qwryzu: snowy mountains, dense forest, lush valleys, every river laid by hand. Borrow: water that follows the low line of the ground all the way down.
- [Sunshine Mountain](https://www.planetminecraft.com/project/sunshine-mountain-map/): two peaks and a river with natural bends. Borrow: a small scene done fully, the scale the owner is asking for.
- [Capitol Peak, Colorado](https://www.sportskeeda.com/minecraft/fan-creates-colorado-s-capitol-peak-inside-minecraft): built from real survey data. Borrow: a real peak's knife ridge and scree aprons.

**Meadow**
- [Varlexos](https://www.planetminecraft.com/project/varlexos/) by McMeddon: flower fields under mixed alps. Borrow: flowers in fields of one kind, grass of several heights.
- [Vales of Amoril](https://pcgamer.com/this-hyper-realistic-minecraft-map-looks-as-good-as-the-real-deal): the valley floors. Borrow: green meadow broken by copses and streams, not one open lawn.
- [Minecraft Middle-earth, Ithilien](https://www.mcmiddleearth.com/community/threads/central-ithilien-revamp.7821): a landscape made first, then ruins, roads and streams worked into it by hand. Borrow: the order of work, and ruins that sit in the land as if it grew over them.

**Roads and ruins**
- [Minecraft Middle-earth](https://www.pcgamer.com/meet-the-team-who-dedicated-10-years-to-building-middle-earth-in-minecraft): ruined roads treated as their own job. Borrow: a road that is whole for a stretch, then broken, sunk and grown over.

**A dark medieval castle (phase two)**
- [Othrond Castle](https://www.planetminecraft.com/project/othrond-castle/): a gothic castle and cathedral in one, kept believable. Borrow: height and mass with a real plan behind it.
- [Dark Gothic Castle](https://www.planetminecraft.com/project/dark-gothic-castle/). Borrow: a dark palette that still shows its shapes.
- [The Bloodborne city build](https://pcgamer.com/this-massive-bloodborne-minecraft-build-is-more-majestic-than-the-blood-moon): Borrow: the mood only, spires and bridges stacked up a slope; nothing of its content.
- [Nameless Castle](https://www.minecraft.net/en-us/article/most-sinister-structure-0): Borrow: a castle that tells you what lives in it before you enter.

### What the research says to do
From the builders' pages, the terraforming guides ([Minecraft.net](https://www.minecraft.net/article/tutorial--tips-for-landscaping-and-terraforming), [Planet Minecraft landscaping guide](https://www.planetminecraft.com/blog/landscaping-guide---minecraft-tutorial/)) and a [World Machine thread on mountains](https://forum.world-machine.com/t/how-do-you-make-your-mountains/4064):
1. **Water shapes it.** Steep ground loses material, level ground collects it: gullies start at the crest, join, and end in fans; every stream runs down the lowest line. Today's ridges come from stretched noise; the new range should be cut by streams that are actually traced downhill.
2. **Rock shows only where it is steep.** Soil, grass and trees lie on everything gentler. Rock is in layers that run through the whole mountain, so the same band shows on both sides of a gully.
3. **Nothing regular.** No straight line longer than about seven blocks, no two peaks alike, no even spacing. Today's crest still has rows of similar teeth.
4. **Detail at walking scale.** Erosion channels and ledges read best in blocks; what looks good from the air often does not from the ground. So: features 5 to 30 blocks across (boulders, ledges, overhangs, small falls), not 100.
5. **Zones by height:** meadow, forest, thinning trees, turf and scree, bare rock, snow. The tree line is ragged and higher in sheltered hollows.
6. **Ground is never one block:** grass mixed with coarse dirt, moss and gravel near water and under trees.
7. **Landscape first, then what people left in it:** ruins, roads and streams are worked into finished ground, half buried.

### Sizes: three options for the owner
Today: highest peak y 500 (400 above the valley floor at y 100); the range is a ring 700 blocks deep (800 to 1,500 from the Spire); the valley is 800 across from the Spire to the mountains' foot. A hunter runs about 5.6 blocks a second and walks 4.3.

| | A: the form's default | B: the middle | C: lower range, wider valley (**picked by the owner**) |
|---|---|---|---|
| Highest peak | y 300 (200 above the valley) | y 360 | y 300 |
| Other great peaks | y 230 to 280 | y 270 to 330 | y 230 to 280 |
| Range depth | 700, as now | 700, as now | 550 (950 to 1,500) |
| Valley, Spire to foot | 800, as now | 800, as now | 950: about 40% more meadow and wood |
| A route through the range (winding) | about 950 blocks, 3 minutes running | the same | about 750 blocks, 2 to 2.5 minutes |
| Tree line / snow line (Frost lower) | about y 200 / y 250 | about y 230 / y 290 | about y 200 / y 250 |
| What it feels like | Broad, gentle range: long forested slopes, most of it climbable, rock only near the tops | Closer to today, still plainly a wall | Steeper, tighter alpine range with rock faces, and a grander valley to cross first |
| Cost | Camps keep their places | Camps keep their places | Every valley and range camp moves (they are being redone anyway) |

Whichever is picked, the detail goes in the same way: the sizes only decide how much slope there is to fill.

### Mountains, as proposed (after a size is picked)
- **One alpine look in all four regions**, each toned down to a colour and a weather: Frost is the snowiest, with ice and the glacier; the West is pale royal stone; Verdant is the wettest and greenest, mossy rock and the most waterfalls; Ember is dark volcanic rock with warm ground, steam and a few lava seeps, no black tablelands.
- **Questions:** do the Cauldron (Ember's volcano) and Verdant's Pillars stay? Neither is alpine; the proposal is to keep the Cauldron smaller as Ember's one landmark and drop the Pillars.
- **Streams and waterfalls:** each region gets traced streams from high hollows to the valley, with falls of 6 to 25 blocks where they cross rock bands, joining the meadow's streams.
- **Forested lower slopes:** the valley's woods climb the foothills; conifers above them; a ragged tree line.
- **Strata and mixed stone:** rock bands a few blocks thick, tilted a little, that carry through gullies; ledges where a hard band stands out.
- **Caves and overhangs:** shallow caves and undercut ledges in the rock bands (shelter-sized, not cave systems), some hiding a chest or a camp.
- **Boulder fields and scree:** fans under every face, single great boulders in the forest below.
- No alpine lakes, no ruins or watchtowers in the mountains (not picked).

### Meadow, as proposed
- **Lush green, density 9 of 10:** grass of three heights on nearly every block, ferns and bushes, flowering bushes; wildflowers in patches of one or two kinds, 10 to 40 blocks across, with green between them.
- **Rolling ground** as built, with the streams cut into it.
- **Small streams** (2 to 4 wide) from the mountains' foot to the two rivers, winding along the low ground; **ponds** with reeds (sugar cane, tall grass) and lily pads.
- **Ruins of the old kingdom,** each half buried and overgrown: standing stones and shrines, old farmsteads with wells and field walls, broken bridges over the streams, statues, overgrown watchtowers. About 20 to 30 sites in the valley, no two alike, placed where the land suggests (a tower on a knoll, a farm by a stream).
- No lone giant trees.

### Paths, as proposed
- **Winding 7 of 10** means: a path about a third longer than the straight line, bending every 60 to 120 blocks, swinging up to about 90 blocks either side to go round knolls, along streams and over saddles. To confirm.
- **Meadow:** a soft worn dirt trail 2 to 3 wide (path, coarse dirt, trodden grass), narrowing and widening.
- **Greywaste and near the palace:** a broken old stone road 4 to 5 wide: paved stretches, cracked and sunk stretches, kerbstones, gaps where ash has drifted over it (still followable: the owner did not pick stretches where the path is lost).
- **In the mountains:** the routes keep their corridors but wind inside them.
- **Along them:** bridges where a path meets water, signposts at forks and milestones at even distances, lanterns or braziers at bridges and camps, side trails forking off to secrets (a shrine, a cave, a ruin with a chest), lookout points on spurs with a view over the valley.

### Camps, as proposed
- **12 inner camps** (three on each route: at the mountains' mouth, mid-valley, near the palace gate) and the 8 edge camps. **Confirmed by the owner 2026-12-23.** The code still has 20 inner.
- **Each fitted to its site,** no levelled pad: under an overhang, on a riverbank, in a ruin, on a hilltop, in a wood clearing, at a bridge. The site decides the layout.
- **Three sizes** by what the site holds, not by distance from the Spire alone.
- No stories in them (not picked). This changes `Camps.java` and `CampBuild.java`; Solo Leveling reads camp positions from `Camps`, so the raid and self-test side must be run again after it.

### Phase two: the palace becomes a dark castle (proposal, nothing to build until the owner chooses)
The owner wants much taller walls, grounds that are not flat, and a darker medieval castle where hunters fight bosses on the way to the Spire. This replaces the palace as approved earlier, so every point is a question.
- **Layout (proposed):** a curtain wall 40 to 50 high (today's is far lower) on the 300-block ring, with four gatehouses where the four routes arrive. Inside, the ground climbs towards the Spire in three rings: the outer ward (ruined town, barracks, uneven ground and rock), the inner ward behind a second wall, and the keep at the Spire's foot.
- **Bosses (proposed): five, all original.** One gate warden at each of the four gatehouses (a hunter fights only the one on their route), one in the inner ward, and the lord of the keep, whose hall holds the Spire's door. So one run is three boss fights: gate, inner ward, keep.
- **Choices for the owner:** (1) three fights a run as above, or more; (2) are the gate wardens four different bosses or one kind in four colours; (3) do they come back for every hunter and every visit, or fall once per hunter; (4) does the castle replace the pale royal palace entirely or stand as its ruin, darkened; (5) how do the palace-gate camps sit against a wall with a boss in its gate.
- **Connection:** routes end at the gatehouses; the keep's hall is the only way to the Spire; the Mistward and fog wall are untouched.
- **Owner's picks (2026-12-22, quiz in the lead session):** (1) **three fights a run**: gate warden, inner ward, lord of the keep. (2) Bosses are **selected from the mods in the pack** (the owner's own words; this replaces "all original" for the castle's bosses), which ones at which gate still to be proposed and picked. (3) Each boss falls **once per hunter**; after that the way stays open for that hunter. (4) The castle **replaces the palace entirely**. (5) Not asked, default: the four palace-gate camps stay outside the gatehouses as the last safe ground before the warden.
- **Changed 2026-12-27 (owner: "remove him and ignis from the cirtadel jsut do the plant for the river"; "him" is the Ferrous Wroughtnaut):** the Void Blossom bars the causeway for whoever comes from the west, east or south; the Frostmaw keeps the north road. The Wroughtnaut and Ignis no longer stand at the Citadel. Their moves, their own quests and the red gates are as before. Hollow Crown 0.21.1.
- **Boss line-up, owner's picks (2026-12-22; the gate wardens changed 2026-12-27, see the line above):** gate wardens Frost: Frostmaw (`mowziesmobs:frostmaw`), Ember: Ignis (`cataclysm:ignis`), Verdant: Void Blossom (`bosses_of_mass_destruction:void_blossom`), Pass: Ferrous Wroughtnaut (`mowziesmobs:ferrous_wroughtnaut`); inner ward: Possessed Paladin (`legendary_monsters:posessed_paladin`); lord of the keep: Maledictus (`cataclysm:maledictus`). Not picked: Set B (Cloud Golem, Netherite Monstrosity, Umvuthi, Possessed Paladin at the gates), Wroughtnauts at every gate; Harbinger, Gauntlet, Lich for the ward; Obliterator, Ender Guardian, Lich for the keep.
- **Stage one built 2026-12-22 (branch `castle-1`, not merged, not installed; pictures `docs/shots/hollow-crown/castle-1/`):** the curtain wall stands 44 high (was 20) in dark stone: blackstone footing, deepslate brick body, tuff and stone brick upper courses, polished tuff bands at a third and two thirds, two rows of arrow loops, buttress piers to the parapet, a battered foot 18 high. Mural towers 56 high and 11 in radius, corner towers 66 and 14, gate drums 70 and 13, steeper cone roofs. Gatehouses 58 high with a 24-high arch; the gold crown stays over the gate. Defaults the owner can change: all of these numbers, the palette, the crown. Seen in the Hollow Crown test client without shaders. The first palette (deepslate to the top, blackstone bands) read as one black mass and was lightened. Not done: everything inside the wall is still the pale palace; the gate camps keep their pale stone; the bosses.
- **The Spire and the inside recoloured to match (owner, 2026-12-22: "change the spire and stuff to match"; branch `castle-1`, Solo Leveling 2.34.10, Spire design 3):** the Spire's walls are cobbled deepslate and tuff brick at the foot, deepslate brick below and polished deepslate above; frames, cornices and roofs polished blackstone, bands chiseled polished blackstone, pillars and mullions polished basalt, plaza polished deepslate and deepslate tiles. **Kept (defaults the owner can change): the gold bands and crown and the blue lit windows.** This replaces the white and gold tower the owner signed off earlier. Inside the wall the old palace's hill, stairs, halls, colonnade and paving stand in the castle's stone until the wards and keep replace them. Seen in the Hollow Crown test client without shaders. Not changed: the four gate camps' pale stone (camps are being redesigned in the other session).

#### The keep, stage A first pass (2026-12-22, branch `castle-1`, Solo Leveling 2.35.0)

The owner, 2026-12-22: "you can either remove or further downsize the spire but i want a huge multroom castle in the same stile there instead". Then picked: the Spire stays as a **small dark tower**; the castle is **whole and abandoned**; accents "your choice", so Claude picked **amethyst purple** (amethyst trim, purple glass, pale pink-white glow stones). Change any of these on the owner's word.

Built in `Keep.java` (Hollow Crown) as one function of a column, called from `Palace.interior`:
- The terraced hill, its stairs and the four old halls are gone (`Palace.LEVEL` is flat). The colonnade, gardens, avenue and ruins round it still stand until stage B.
- A stepped plinth 8 high, 225 across, with a stair on each of the four axes.
- The keep: a square 201 a side, four ranges round an open court 81 across. Three storeys of 12 under a steep tiled roof with an amethyst-studded ridge. Outer wall with buttresses and paired tall purple windows; court side an arcade on the ground and windows above.
- Each range, each storey: a corridor on the court side, three rooms 33 by 43 and a corner room 43 by 43 at each end. Sixteen rooms a storey, 44 rooms in all (the middle room of each range is an entrance hall on the ground and one great room two storeys high above it).
- Stairs: a flight in each range's corridor from the ground to the first storey and another on to the second.
- A round tower on each corner (radius 15, 64 to the eaves, cone roof) and a gatehouse with a great amethyst-framed window before each of the four doors.
- Light: glow stones in the pillar tops and on a grid in every floor, soul lanterns under the ceilings. Ceiling lights alone left the rooms black; seen and changed.
- The Spire (Solo Leveling `SpireDesign.GRAND`) is now 150 tall, 18 in radius at the foot, on a plaza of radius 30 in the court; it was 280. Its gold is amethyst, its glass purple (`Spire.DESIGN = 4`). The dais and floor menu are unchanged.

Not done in this pass: rooms are empty (no furniture, no room has a purpose yet); the corner towers' upper floors and the gatehouses' rooms have no stairs; no stair to the attic or wall walk; the old gardens and colonnade round the plinth do not fit it. Seen in the plain test client only, not with shaders, not in the whole pack.

#### The descent: the pack's ending goes down (owner, 2026-12-23; design only, nothing built)

Owner: "repurpose the spire menu into a basement of the citadel, that goes down and down. using the dimension feature", then "yes i love the ride idea. so once clearing the citadel, we can find the lift to a secret basement and then using the item inside that is used to 'change floors' the menu will pop up and we can then start clearing the floors". This replaces the idea of climbing the Spire. The floor rules under "The Spire" (shared progress, personal rewards, falling on a floor) stay unless changed here.

**The owner's flow**
1. Clear the Citadel.
2. Find the hidden lift and ride it to the secret basement.
3. Use the thing in the basement that changes floors; the menu opens.
4. Pick a floor, ride down to it, clear it, go deeper. Floor 20, the bottom, is the ending.

**Cleared for the whole server (owner, 2026-12-23):** "its like the end where when one person/ party completes it its completed for evryone and then anyone can enter the lift". This replaces the Citadel's "each falls once per hunter". `CitadelFights` still saves clears on each player, so it has to move to the world's save. Claude's default: each boss counts for everyone as it falls and does not come back.

**20 floors, two custom bosses (owner, 2026-12-23):** "not 40 floors but 20. two custom bosses. and floors inbetween". This replaces the 40 floors and the four boss floors under "The Spire"; the Cataclysm bosses leave the floors. The bosses stand on floors 10 and 20 (owner: "Yes, 10 and 20"). Claude's defaults: the second is the Sovereign and the ending; monster levels still run 101 to 200, about five a floor; the 18 floors between use each of the eight landscapes about twice.

**Claude's defaults, all changeable**
- "The item" is read as a fixture in the basement (a floor dial set in the lift), used with a right click, not something carried. It replaces standing on the dais.
- "Cleared" means all six Citadel fights, counting one causeway warden (whichever route was taken). Until then the lift stone does nothing but hint that something below is still held shut.
- The ride is a teleport dressed as a drop: a shaft slides past while the floor is built. No physical shaft: 20 floors of 26 blocks do not fit the dimension's 384.
- The menu lists the floors downward, floor 1 at the top and 20 at the bottom. Boss floor 10 is a landing.
- The look goes from cellars and crypts to stranger, darker places. The open-sky landscapes (jungle, forest ruin) need a sunken version or a later slot.
- The descent needs its own name; the text says Spire today.

**Claude's suggestions (2026-12-23, asked for by the owner, not yet approved)**
- The lift stays dead until the server's last Citadel boss falls, then wakes with a sound and a light in the hall floor.
- The eight landscapes get visibly stranger with depth, so repeats do not drag.

**Open:** the owner's word on the two environment drafts below. The four Silent Gear boss materials and Ender Guardian, Maledictus and Ignis rewards drop from today's boss floors and need a new home. Worlds that have already cleared floors above 20 need a rule.

##### As built, step two: the lift moves, twenty floors, both bosses, their halls (2026-12-24, branch `claude/descent-bosses`, Solo Leveling 2.40.0, Hollow Crown 0.15.0)

Owner: "start building the elevator animations and the boss phases", "also the boss environments". Everything not in the owner's own words above is Claude's pick, for the owner to change. Code: `Ride`, `Floors`, `Halls`, `HallProp`, `Deep`, `DeepBoss`, `HeadSurgeon`, `FirstPatient`; shapes in `Sculpt*`, `HallMath`; client `DeepArt`, `DeepRender`, `DeepMood`, `LiftView`.

- **The lift moves.** The gate slides (16 ticks), the winding wheels turn, the chains run, the hand of the great dial on the basement's wall goes to the floor. The shaft passes downward and, coming home, upward. Hunters arrive inside the car, can ride on to the next floor or back up, and the car waits 10 minutes on a cleared floor. The hall of a boss floor is laid a slice at a time during the ride.
- **Twenty floors** as in the table above; the menu goes down. First clears pay half a level, one level on floors 5 and 15, three on 10, five on 20; runes three and four. Floors 10 and 20 count as Rank A and Rank S fights. Progress starts again at 0 (new save keys `descent`, `descent.mine`).
- **Boss sizes, for the owner to change:** the Surgeon has 1,930 health and 20 damage before levels, the Patient 2,010 and 19.5: at their levels (148 and 200) about 36,000 and 50,000 health, and heaviest blows of about 112 and 131 before armour (raised in 2.48.0, see the end of `docs/GEAR.md`). As with every monster, a hunter many levels below takes more and one above takes less.
- **The Head Surgeon.** Scalpel (two quick cuts, parry), saw (a wide sweep, parry), hook (reaches 22 blocks and pulls), needle (poison pools), lantern (burning patches). What hits him while an arm is out counts against that arm: at 5.5% of his health it breaks and that attack is gone. At half health he goes to his table and stitches himself; 5% of his health in damage stops him. Then the great lamp goes out, the arms in the dome strike from above, and below a quarter a jar bursts and the green spreads.
- **The First Patient.** In bed (to 74%): crystals burst from the floor; every tube still fed takes a fifth off each blow, and tubes can be cut. Knight (to 40%): cleave, sweep, lunge, quake, the beds of the ward come down; a plate breaks off at each fifth and each makes him softer. Then the cathedral tears apart and the fight goes on in the Void: he rises, 27 tall, and only his open heart takes full damage. Tubes on the island, volley, hands, crown, and the island's edge giving way.
- **Rules of both.** Every attack is announced. A blow from a weapon can be parried; what lands from above or out of the floor cannot. No blow, however big, skips a phase.
- **A floor's land is held loaded** while it is fought (`Floors.hold`). Without it a boss 50 blocks off was unloaded and the floor counted as cleared.
- **Quitting:** the game's own saving could hang for ever if land was being put away and wanted again at the same moment (a loop in `ChunkMap.processUnloads`); `mixin/ChunkMapMixin` bounds it.
- **Shaders:** a shader pack paints the overworld's own sky in any world it does not know, and at noon its sun fell through the roofs (snow and walls glaring white with Bliss, a pale haze with Complementary). So the descent stands at midnight (`dimension_type/spire.json`, 2026-12-24). On the open floors (18, 19, 20) a pack is told it is in the End (`mixin/IrisDimensionMixin`): a violet sky with Complementary Reimagined. Not with Bliss, the owner's pack: its End is a thick blue fog that hides the hanging city. Tried and dropped for the halls: the Nether and the End for every floor. Floors 9 and 14 are dark with Complementary.
- **Tests:** `runDeepClient` takes the pictures and fights both bosses to their end; `boss-trial.sh <pack> lift` and `deep` do the ride and both boss floors in the whole pack (`-Ponly=` a comma list: surgeon, patient, void, churn, fight).
- **Not built:** the safe room on floor 10, sunken versions of the open landscapes (J5), a dark screen in place of "Loading terrain".

##### Step one, the full design: the lift, the basement, the dial, the menu and the ride (2026-12-23; built in part 2026-12-24, see "As built")

**As built (2026-12-24, Hollow Crown 0.14.0, Solo Leveling 2.39.0; Claude's picks, for the owner to change).** `Basement`, `Clears`, `FloorDial` in Hollow Crown; `Ride`, `client/LiftView` in Solo Leveling.
- **The way there:** the carved stone in the grand hall (0, -16), crouch, down to the vault. Two of the vault's twelve stones light for each fallen boss. With all six down the middle of the floor turns to crystal: crouch there to sink to the basement. Before that it answers with a thud and how many still stand. The carved stone in the basement (0, 19) goes back up.
- **Clears belong to the world.** What a hunter cleared before counts for it. Guarded rooms stay per hunter. `/hollowcrown citadel clear` and `reset` (operators) win or restore all six.
- **The hall:** eight-sided, 44 across, floor at y 80, dome 22 high; the shaft goes down 60 blocks. Nothing spawns there; it cannot be broken, built on or blown up in survival; whoever falls in the shaft is set back by the bridge.
- **The car:** copper and bars, nine across, hung on four chains. The dial (a block of its own, `hollow_crown:floor_dial`) opens the floor menu. Standing in the car opens nothing.
- **The ride:** a bell, three seconds to step out, the gate shuts; 12 seconds to a floor never cleared, 6 to one that has been. Everyone in the car goes. The car stands still and each rider's screen draws the shaft going by, so nobody is pushed about. With distortion effects at 0% the shaft stands still.
- **Marker:** a lodestone under the car with a waxed chiselled copper block below it tells Solo Leveling "lay no dais here".
- **Worlds made before it:** built into any world whose Citadel has the vault, once, when the world loads.
- **Not yet:** the menu still shows the 40 Spire floors and its wording; hunters arrive on the floor itself, not in the car, and come back up without a ride; the great dial on the wall does not move; no floor 10 landing.


Owner: "first of all design step one fully". Sheet: `docs/shots/hollow-crown/descent/lift-sheet.png`. The flow, the ride, the server-wide clear, the 20 floors and the boss floors are the owner's; everything else here is Claude's default.

**0. Fitted to the current Citadel (0.13.0, on `mc-1.21.1`)**
- The Citadel now has a finished vault under the hall: twelve leaning stones, two chests, one of them sealed until Maledictus falls. The owner's interior brief says to keep the vault's place and the lift stone's working, so both stay as they are. The basement goes **below** the vault, not in place of it. (An earlier draft of this step lit six grooves in the hall floor and replaced the vault; dropped.)

**1. The vault wakes**
- The lift stone in the grand hall and the way down to the vault stay as built, open to all from the start.
- The vault's twelve stones answer the six bosses: two stones, and the dry channels in front of them, light violet for each boss that falls. A hunter who finds the vault early sees how far the server has come.
- Before the sixth: the middle of the floor is shut. Crouching on it gives a dull thud and "Something below is held shut. N still stand."
- When the sixth falls: a deep sound for everyone in the Citadel, one System line to everyone online ("Something under the Citadel has started to move."), and the middle of the vault's floor sinks and stays lit from then on.
- Crouching in the sunken middle carries a hunter to the basement with a short fade and the sound of chains. A stone in the basement goes back up to the vault.
- The Spire's dais, which Solo Leveling lays in the middle of the vault today, is no longer laid; the marker under the floor is not needed once the dial stands.

**2. Cleared for the whole server**
- The six clears move from each player (`hc_citadel_cleared`) to the world's save. A player's old clears are added to the world's when they next log in, so nothing earned is lost.
- Each boss counts for everyone as it falls and does not come back. The route picks the causeway warden as today; any one warden counts. **Open: whether the 50-odd guarded rooms are also cleared for everyone, or stay per hunter as built.** Claude's default: they stay per hunter and are not needed for the lift.
- **The vault's sealed chest** reads the hunter's own Maledictus clear. It moves to the world's, so it opens for everyone once he falls.
- Hollow Crown owns the vault's floor, so nobody reaches the basement early. Operators get `/hollowcrown citadel clear|reset`.

**3. The basement**
- An eight-sided hall 45 across and about 23 high, under the vault. Its floor is 40 below the hall's (about y 80), which leaves four blocks of rock under the vault's floor; the shaft goes on down to about y 20. To check before building: that the crag's rock is solid that far down.
- The Citadel's old admissions hall: benches, a desk with a ledger, trolleys, a few crystals up from below. Warm light, violet from the shaft.
- The shaft is real for 60 blocks, 14 across, lit from below, with a rail. Falling in is not a death: the hunter is set back on the floor.
- On the north wall, a dial 13 across with twenty marks and a hand. It shows the world's depth and turns while the lift moves.
- Protected like the rest of the Citadel; no monsters spawn.

**4. The car and the floor dial**
- A round brass cage 9 across with a gate to the south, chains to winding gear overhead. Room for eight.
- The dial stands at the back of the car: a block of its own with a model in the pack's quality, twenty studs, a hand and a violet heart. Right-click opens the menu. It replaces standing on the dais, which is no longer laid.

**5. The menu**
- A System window the size of today's (420 x 238). Left: the shaft from floor 1 down to 20, the two boss floors larger. Cleared, next, locked, elite, and a gold mark where the hunter's own first-clear reward waits. Locked floors show no family; floor 20 stays "Unknown" until reached.
- Right: the chosen floor's picture, family and level, twist, the hunter's reward, who is in the car and who is ready, and DESCEND.
- Opened in a car on a floor it also offers RIDE UP.

**6. The ride**
- DESCEND asks the party as today's ready check does. Then everyone standing in the car goes: a bell, "The gate is closing" for three seconds, and anyone may step out.
- They are moved to a copy of the car in the pocket dimension. The car stands still; the shaft is drawn moving past it on each hunter's screen. Hunters can walk, look and talk. No pushing or falling, so it is safe with lag.
- The "Loading terrain" screen between dimensions is replaced by a dark one with the lift's sound carried through (NeoForge's `RegisterDimensionTransitionScreenEvent` is there in 21.1.268; not yet tried).
- About 12 seconds to a floor never cleared, 6 to a cleared one, and longer only if the floor is still being placed. The floor is placed a slice at a time during the ride, which the great arenas will need.
- What passes: brick and cellar for floors 1 to 9, frost and scorched stone from 11, crystal and gaps full of stars from 16. Cleared floors go by as lit doors.
- An option turns the moving shaft off for anyone it makes sick; they get a still car and the sound.

**7. Arriving, going deeper, coming back**
- The car stands at each floor's way in. The gate opens; monsters stay asleep until a hunter leaves the car.
- After a clear the car's dial lights up: deeper, or up. Nobody is thrown out: today's 45-second return goes. A cleared floor closes when its last hunter has left.
- Death, logging out and leaving work as they do today, with the basement in place of the hall.
- **The landing on floor 10:** once the Surgeon is dead, a safe room by the lift with beds, a campfire and an ender chest.

**8. The twenty floors**

| Floor | Held by | Floor | Held by |
|---|---|---|---|
| 1 | Undead | 11 | Frost |
| 2 | Undead | 12 | Frost |
| 3 | Constructs | 13 | Drakes |
| 4 | Beasts | 14 | Flame |
| 5 | Undead, elite | 15 | Drakes, elite |
| 6 | Constructs | 16 | Flame |
| 7 | Beasts | 17 | Drakes |
| 8 | Forest | 18 | Void |
| 9 | Forest | 19 | Void |
| **10** | **The Head Surgeon** | **20** | **The First Patient** |

- Levels run from 101 to 250: eleven a floor down to 200 on floor 10, then five (owner, 2026-12-27; was 101 to 200, floor 10 at 148). `docs/GEAR.md`, last section.
- First-clear XP keeps the old total of 18 levels: half a level for a floor, one for an elite, three for floor 10, five for floor 20 (that is 18: 16 floors make 8, two elites 2). Skill Runes keep their total of 7: three and four.
- The four Silent Gear boss materials go two to each boss.
- The landscapes are used as they are for now; sunken versions are step J5.
- **Until the custom bosses exist, floors 10 and 20 need stand-ins to test with: the Ender Guardian and Ignis, as today.** They leave when the real ones are built.
- Progress starts again at 0, because these are different floors. XP, runes and gear already earned stay.

**9. What it touches**
- Hollow Crown: `Lift`, `CitadelFights`, `CitadelLoot` (the sealed chest), `KeepVault` (only its middle and the light in its stones) and a new basement class. Solo Leveling: `Floors` (count, families, levels, rewards, leaving), `Pocket` (placing in slices, the ride's car), `Spire` (no dais where the dial stands), `SpireScreen`, `SpireTwists`, the HUD's Spire line, the quest book (quests on floors 10, 20, 30 and 40 become 5, 10, 15 and 20) and the self-tests.
- The basement only appears in newly made land, so the owner's pack needs a new world for it.

**10. Built in this order, each part tested before the next**
1. The world's clears and the waking vault.
2. The basement, the car and the dial.
3. Twenty floors and the new menu.
4. The ride, arriving in the car, going deeper.
5. Quests, self-tests, a full run in the test client with two hunters.

##### The two bosses (owner's pick, 2026-12-23: "Surgeon + Patient"; concept only, nothing built)

Claude offered three ideas a floor; the owner took the Head Surgeon for floor 10 and the First Patient for floor 20. Not chosen: the Choir Below, the Warden of Keys, the Heart of the Citadel, Your Reflection. Names are placeholders. Concept sheets: `docs/shots/hollow-crown/descent/surgeon-sheet.png` and `patient-sheet.png`, drawn by `java tools/BossConcept.java docs/shots/hollow-crown/descent 0.7 9` (cuboid models in sixteenths of a block, so shapes and sizes can carry over to Blockbench). The owner on seeing the pictures: "that looks INSANE now draft environments for each". The looks are taken as approved; attacks, phases and story below are Claude's defaults.

- **Story:** the Citadel was built to keep its king alive. The Surgeon still does that job; the king is the First Patient, who is the Sovereign.
- **The Head Surgeon, floor 10.** About 5 blocks tall, dark coat, stained apron, brass face with one large lens, four mechanical arms from a harness: saw (wide sweep, parry), hook (pulls a hunter in), needle (slow poison, dodge), lantern (burns a patch of floor). Each arm breaks on its own and takes its attack with it. At half health he goes to the table to stitch one arm back on and can be stopped. The great lamp swings and goes out for a few seconds; he is faster in the dark.
- **Operating theatre.** A round checkered floor 27 across, five rings of standings, wood ribs, one great lamp, table, tray, screens, drain.
- **The First Patient, floor 20.** One: a frail king in a bed that was his throne, fed by tubes; crystals burst from the floor and cutting tubes shortens the phase. Two: a crystal knight just under 5 blocks with a blade grown from his sceptre; parry, chip the armour. Three: about 11 blocks tall, six wings, four arms, open ribs, a broken crown; the heart is open after each big attack.
- **Throne room ward.** A pillared hall with beds down both sides, tall purple and blue windows, crystal growing through it. Between two and three it tears apart into a broken floor over a void; in three the edge crumbles inward with a warning first.
- **References and what was taken:** Padua's anatomical theatre of 1594 (steep rings closing on one table: the shape of the standings), London's Old Operating Theatre of 1822 (standings with rails, plain wood table under one light from above), Naica's Cave of Crystals (long beams crossing at angles instead of tidy points), boss design writing (every attack announced; each phase brings something new, not bigger numbers).

##### The two environments (drafts, 2026-12-23; waiting for the owner)

Owner: "draft environments for each right. its okay for you to go crazy dont worry about magnitude". Sheets: `theatre-sheet.png` and `cathedral-sheet.png` in `docs/shots/hollow-crown/descent/`; the same tool draws them (`grandTheatre`, `cathedral`, `unmoored`), block by block, so the shapes can be moved into the floor builder. These replace the small theatre and ward drawn on the boss sheets. All of it is Claude's proposal.

- **Floor 10, the Great Theatre:** 131 across, 107 high. Fighting floor 45 across in a channel of green fluid with four bridges; twelve rings of standings; a ring of sixteen arches with twelve specimen jars (20 tall) and four statues of the Surgeon (33 tall); a ribbed dome with clockwork, a skylight, four ceiling arms and a lamp 16 across. In the fight: ceiling arms strike in phase two, the lamp goes out, the channel burns, a jar cracks late.
- **Floor 20, the Buried Cathedral (phases one and two):** 65 wide, 109 long, 64 high. Nave with aisles, galleries, beds on the floor and hung from the vault, crystal through the walls, a round window, the bed-throne on a stair of 14 between two statues of the crystal knight.
- **Floor 20, the Void (phase three):** an island about 70 across with ruined bays on its rim; the great window adrift; the crystal he was fed from, as big as a moon; the Citadel upside down 128 blocks up with its lights on, tied to him by tubes. His last form grows to about 27 tall here (it was 11 on the boss sheet). Cutting tubes weakens him; when the last goes, the Citadel's lights go out.
- **To settle when building:** the drafts use half-blocks, thin bars and shards that blocks cannot make; jars, shards, gears, ceiling arms and statues' finer parts need display entities or custom models. The crystal moon and far debris belong in the sky, not in blocks. Each arena is roughly 60,000 to 100,000 visible blocks, far over the 65 x 26 x 65 landscapes, so it must be placed in slices during the ride down and its frame rate measured. Both fit the dimension's 384 height.

#### The Citadel (2026-12-22, branch `castle-1`, Hollow Crown 0.11.0, Solo Leveling 2.36.0)

**Bosses, loot chests, the lift and the stair rooms (2026-12-22).** Owner: "the spiral staircases lead nowhere and have nothing", "instead of book rooms on the spiral staircases add something different", "somewhere on the main floor add a hidden basement elevator and this elevator will have the menu for the 40s on from the spire", the library's galleries "have too much open space", then "add the loot chests and bosses now". Claude's defaults, all changeable:

- **Fights (`CitadelFights`).** Six places: the causeway (the warden of the route the hunter came by: frost Frostmaw, pass, ember and verdant Void Blossom, since 2026-12-27; the route is noted while the hunter is more than 400 blocks out), the courtyard (Possessed Paladin), the grand hall (Aptrgangr), the library (Fractured Apostle), the chapel (Withered Abomination), the throne room (Maledictus). A boss appears when a hunter who has not cleared it comes within 12 to 18 blocks on its floor; no order is enforced. When it dies every hunter within 64 blocks has cleared it for good (saved on the player, kept through death) and a chest of `hollow_crown:citadel/boss` loot stands where the boss first stood. A boss with no hunter within 96 blocks is removed and comes back whole. Room enemies from the roster are not built yet.
- **Loot chests.** Every chest the Citadel generates carries a `hollow_crown:citadel/` table chosen by where it stands (`CitadelLoot`: medical, research, military, common, rare; each for now one roll of a vanilla dungeon, stronghold or mansion table, so the pack's own additions to those come along, plus emeralds, gold, amethyst, bottles, a few diamonds). Placed so far: one in each of the nine stair-top rooms, two on the library's upper gallery, one behind the chapel's altar. The wings have none yet.
- **Stair-top rooms (`CitadelRooms.loft`).** Each winding stair now ends in a room under its spire: relic shrine, alchemist's eyrie, armoury and map room on the keep's four turrets; observatory and rookery behind the keep; a herb loft in the big south-west tower; guard rooms in the two gate towers.
- **The hidden lift (`Lift`) and the vault.** One carved stone in the grand hall's floor at 0, -16 and one in a vault cut into the crag under the hall. Crouch on either to be carried to the other. The Spire's marker moved from under the hall to under the vault, so Solo Leveling lays its dais, and with it the 40-floor menu, in the vault. Claude read "the menu for the 40s on" as the Spire's 40-floor menu; say so if something else was meant.
- **Library galleries.** A beam across the front of every aisle, a runner down each aisle, a desk with a lectern, candles or a plant at its end.

Seen in the whole pack with Bliss (`docs/shots/hollow-crown/citadel-rooms2/`, `citadel-fights/`): the vault with a dais laid in it, the lift stones, the fuller aisles, three stair-top rooms, a generated loot chest; all six bosses appearing by themselves and killing a level-1 test hunter; Maledictus killed and not returning for that hunter. Not seen: the lift ridden (the test client cannot crouch), the Spire menu opened in the vault, the wardens for the other three routes, loot actually rolled from a chest.

**Depth pass two and the grand library (2026-12-22).** Owner: "The walls and roof spires seem very flat... Especially outside of windows and things. The build lacks depth. Go fix it" and "The library also lacks the grandness of a library". Claude's defaults, all changeable. Big towers (`gallery`, `skirt`, `cone`, `lucarne`): a corbelled gallery ring with an amethyst band under each spire, eight ribs up the wall, a battered plinth, a band every twenty blocks, slit glass set back with trim above and below; spires flare at the foot, have a raised rib up each edge and a gabled window on four sides. Keep: glass set back; corner piers with pinnacles, sills, hoods and a corbelled cornice on the upper tiers (`skin`); the great spire flared, ribbed, with four gabled windows. Apse: glass set back, a stepped buttress with a pinnacle at each corner, ribs on its roof. Gatehouse: a porch of piers and a deep arch, a corbelled parapet over it. Wings: a slim shaft each side of every window; gable windows set back; a raised coping up each gable; gabled dormers along the eaves over every other bay (`dormer`). Library (`CitadelRooms.keep`, case 24): two galleries one over the other (floors 8 and 16 above the library floor; the turret stairs now open onto the upper one too), lantern-lit railings, book stacks standing out from the wall on all three floors, the four stair turrets clad in books to the vault, a wheel of lamps on four chains over the reading tables. Seen in the whole pack with Bliss: `docs/shots/hollow-crown/citadel-depth/`. Not seen: the roof dormers (no picture caught them), the galleries walked on foot. The white blob in several pictures is a Bliss cloud; clouds drift through the keep's upper rooms at this height, a shader setting, not a block.

**Installed build toured (2026-12-22).** 24 pictures of the installed state in the pack copy with Bliss: `docs/shots/hollow-crown/citadel-tour/`. Owner after seeing the install: the building "needs work and so does the meadow surrounding it"; "When you merge remove the trees at the base". Done in code after the install (not in the installed jar): spruces stand only on the crag's ledges (5 or more up), none round its foot; the meadow groves stay. Compiles; not yet seen.

**Meadow blending, pass one (2026-12-22).** Owner: "get moving to the meadow integration". Claude's defaults, all in `Citadel.outside` and changeable: the meadow rolls in swells up to 4 blocks (`lift`; flat at the crag's foot, the causeway, the brook and the outer edge); scree at the crag's foot and boulders about the meadow (`boulder`); dark spruce groves with needle and fern floors; a brook from the waterfall's pool east to a pond, with the ring road bridging it (`stream`); lantern posts and stretches of low broken wall along the roads. Seen in the whole pack with Bliss: `docs/shots/hollow-crown/citadel-meadow/`. After those pictures the broken walls were thinned (they cluttered the south road); that change is not yet seen. Weak points seen: the swells show long dirt-edged steps, the scree is thin and the crag still reads as a hard-edged drum, the groves are sparse.

**Wall depth (2026-12-22).** Owner: "the outer walls seem lacking in detail in depth". The wing facades now have: glass set back one block into the wall, a sloped plinth, two-stage buttresses, a projecting sill and hood at each window, and a cornice under the eave (`Citadel.face`, used in `grounds`). Seen in the whole pack with Bliss: `docs/shots/hollow-crown/citadel-walls/`. Not done: the keep, the towers, the gatehouse and the low rim wall have no such depth yet. In the same run the far views (350 blocks off) drew only part of the castle even after a long wait, so how it reads from across the meadow is not yet seen in the pack.

The owner sent a concept sheet ("Medical Castle") and a written brief ("Blackthorn Medical Citadel"), asked to see a schematic before any building, turned down two ("compare the schematic to the concept", "too boxy"), sent a second floor-plan sheet ("something along this") and approved the third: "that looks incredubel lets build it ... remove everything from teh center of the meadow and start fresh". The brief, both sheets and all three schematics are in `docs/shots/hollow-crown/citadel-brief/`; `citadel-schematic-3.svg` is the approved plan.

**The owner's choices (2026-12-22).** Change any of them by telling the lead session.
- Clear the whole centre, **the curtain wall too**. Keep the wall's code: "dont fully scarp the wall files, we might use them after". `Palace.java` and `Keep.java` are untouched and switched off by `Citadel.ENABLED`.
- Ground: **a rocky crag** about 20 high, cliffs, a waterfall, a causeway to the gate.
- Size: **as drawn** (about 160 wide, 200 deep, spire tip about 220 above the courtyard).
- Inside: **warm** (lanterns, candles, dark oak and spruce). **Purple light only in the alchemy and research rooms.** No glowing stones in the floors.
- Round it: **open meadow**, a road from each of the four routes. The owner will upgrade the meadow after the castle is done.
- Glass: **purple, blue and cyan** mixed in the tall windows, plain purple in the small ones. Trim stays amethyst.
- Fights: the route's gate warden **on the causeway**, the Possessed Paladin **in the courtyard**, Maledictus **in the throne room**. Not built yet.
- Inhabitants: none yet. **Loot chests come after the build** (owner). Whole but abandoned.
- Everything above ground: no cellars or dungeons (the brief).
- Claude's picks, not asked: roofs are dark slate (deepslate tiles), not the teal of the first keep, to match the concept sheet; the dais core is amethyst, not a light; the library gallery, the clock on the keep's south face and the bell made of copper blocks.

**What is built** (`Citadel.java` the shell, `CitadelRooms.java` what is in the rooms; x east, z south, the keep centred on 0, 0):
- The crag: flat top 20 above the meadow, sheer faces broken by ledges, a low wall on the rim, a waterfall and pool on the east face. The causeway climbs from the south on arches, 11 wide, to the gatehouse.
- The keep: eight-sided, 27 from the centre, stepping in to 19 at 80 up and to 12 at 120 up, a lantern stage to 152 and the great spire above it. Four stair turrets in its corners. Arms: an apse north (the chapel's end), a transept each side, the stair hall south with the grand stair in two flights.
  Floors: grand hall (24 high, the System's dais in the middle of its floor), royal library with a gallery, two low floors of physician's quarters and offices, the chapel, the throne room, the bell chamber, the observation room.
- Two wings round the courtyard, each three stepped blocks (four, three and two storeys of 10) with a corridor on the courtyard side and rooms off it. West, healing: infirmary ward, treatment and surgery, recovery suites, kitchen and dining hall, guest rooms. East, research: reception, alchemy laboratories, storage, research labs, apothecary, study and archives.
- South range and gatehouse (guard room, armoury, barracks above), rooms behind the keep each side, a round tower and an eight-sided tower behind them, a great round tower at the south-west corner, the eight-sided glass conservatory at the south-east.
- The courtyard: cloister walk, herb beds in four quarters, a fountain.
- The meadow: wild grass and flowers, a ring road, a road in from each route.

**The Spire.** Solo Leveling no longer raises a tower here. The Citadel leaves a lodestone under the grand hall's floor at 0, 0; Solo Leveling finds it at world start and lays only its dais into the floor above (`SpireDesign.SANCTUM`, `Spire.sanctum`). In a world without the Citadel the Spire is built as before. The floor menu, arrival point and protection follow the dais.

**Polish pass (2026-12-22, same day).** The owner: set the gate camps aside or move them, then finish the castle fully, then blend it into the land.
- The four palace-gate camps are **set aside** (not built while `Citadel.ENABLED`; one line in `Marks.place`, their code untouched). Claude chose "aside" over "move": they were designed to lean on the wall. Moving them belongs to the meadow work.
- Fixed: the grand stair had a two-step gap where it passes the keep's wall.
- Added: double dark-oak doors on every wing room, a raised portcullis in the gate, a sheerer crag with ledges and dark spruces on it and round its foot, a pinnacle on every corner of every block, sills and hoods on the windows, benches and potted herbs in the corridors, more light in the physician's quarters.
- Checked: the dark rectangle seen in the meadow was a chunk not yet loaded, not a hole.

**Interior pass two (2026-12-22).** The owner: "look up interior design and look through professional build references because they're a lot more detailed than what we have here ... an environment in each room that's immersive, other than just a blockish plan", and: "the main goal is the castle needs to feel like an immersive dungeon experience as we clear the floors". That second line is the brief for everything inside from here on: the Citadel is the dungeon the hunter climbs, floor by floor.
What the references say, and what was built from each (sources: the WesterosCraft builders' guide, https://westeroscraft.com/docs/building/fundamentals/interiors ; minecraft.how's castle and cathedral guides; several detailing guides):
- *Every room has a purpose, and big rooms are broken up, not furniture on a grid.* Each room has zones: a hearth corner with seats and a rug, a working middle, storage at the far end.
- *No flat plank ceilings; rafters across the short span.* Dark oak rafters every four blocks in every wing room and corridor, lanterns hanging under them, herbs drying from them in the kitchen and apothecary.
- *Break up flat walls.* Inner walls have dark oak skirting and a top plate, timber posts in line with the rafters, white plaster in the infirmary, dark brick in the labs, worn and mossy stone elsewhere.
- *Light in three layers.* Hanging lanterns, hearth fires and wall lights, candles on tables. Corners are left dark on purpose.
- *Every block earns its place; clutter tells what the room was for.* Real beds with a barrel and candle at each, banners over the beds, stills and crystals on lab benches, a ledger on the reception desk, kegs and a laid table in the dining hall, an enchanter's table at the end of each lab.
- *Vaults, not flat ceilings, in great halls.* Every pillar in the keep flares into the ceiling; ribs run to an amethyst boss; banners hang on the pillars; the chapel has an organ and a raised altar; the grand hall has two hearths.
- How: the Citadel now gives blocks their block entities the way the game's own worldgen does (a placeholder tag the chunk fills in), so beds, banners, barrels, lecterns, brewing stands and campfires are real.

**How the Citadel plays (owner 2026-12-22):** "just an open dungeon where we clear floor by floor room by room and then boss to boss". No locked ways up, no forced route: every door is open, the rooms hold enemies, and the bosses are met on the way (causeway, courtyard, throne room, and any more the owner adds). Not built yet; which enemies fill the rooms is the owner's pick.

**Dungeon choices (owner 2026-12-22):** enemies are **the pack's biggest monsters** (Legendary Monsters, Mutant Monsters, Cataclysm): fewer and much harder per room. **Cleared stays cleared**, once per hunter, like the bosses. **A mid-boss on each keep floor** (grand hall, library, chapel) before Maledictus in the throne room.
Roster, Claude's draft, **approved by the owner 2026-12-22** ("Nah it's good"); all ids are in the pack. Pictures of each boss standing in its room, whole pack, Bliss shaders, HUD on: `docs/shots/hollow-crown/citadel-bosses/` (bosses summoned by hand and frozen; no fight is built yet). That run found the keep's upper floors had never been laid (wrong test in `Citadel.keep` and `apse`); fixed and seen fixed in the same pictures.
- Gatehouse and south range: Guard, Knight (`legendary_monsters:guard`, `knights_armor`).
- Healing wing: Mutant Zombie in the wards (`mutantmonsters:mutant_zombie`), Haunted Guard, Beheaded Knight; Mutant Skeleton in surgery.
- Research wing: Fractured and Wandering Eye in the labs (`legendary_monsters:fractured`, `wandering_eye`), Mutant Enderman in the restricted rooms, Amethyst Crab in the alchemy laboratory (`cataclysm:amethyst_crab`), Mutant Creeper in storage.
- Keep: Haunted Knight, Resurrected Knight, Draugr, Elite Draugr and Royal Draugr (`cataclysm:draugr` and kin; Maledictus's own retinue).
- Owner 2026-12-22, on the Mutant Creeper: "can we turn off mutant creeper breaking blocks". Done for every explosion, not only that one: `Citadel.onExplosion` removes the castle's, crag's and causeway's blocks from any blast (they still hurt). Built, compiles; not yet tried in game.
- Mid-bosses: grand hall Aptrgangr (`cataclysm:aptrgangr`), library Fractured Apostle (`legendary_monsters:fractured_apostle`), chapel Withered Abomination (`legendary_monsters:withered_abomination`).

**Not built yet:** the three fights; loot; doors on the keep, towers and outer doorways (open arches); block-entity furniture (real beds, chests, bells, banners) because the land is written straight into the chunk.

### Chosen and built so far (Hollow Crown 0.7.0, 2026-12-22)
**The owner picked size C** (2026-12-22; their words to the lead session: "go with the wider valley and lower mountains"). The three form defaults were taken as they stood (highest peak y 300, winding 7 of 10; the camp count is not touched yet) and the three open questions were given their proposed answers for now (woods stay autumn, the Cauldron stays smaller, the Pillars stay smaller until the owner says to drop them). All can still be changed.

Built in 0.7.0:
- **Size C.** The valley now reaches 950 blocks from the Spire (`Region.RANGE_INNER`), the range is 550 deep. Highest points: Frost 300 (the Fang), Ember 292, West 280, Verdant 272. Every great peak, the glacier (y 240), the Cauldron (lava lake 38 across), the Pillars and Verdant's falls (11 pools, y 217 down to 97) moved outward and were scaled down; rock, snow and tree lines were scaled with them (Frost's snow starts at y 150 in its heart, 250 at its borders). The mountains' shapes are still the first redesign's, only smaller: the alpine rebuild with traced streams, strata, caves and scree is the next mountain step.
- **Winding routes.** No route is straight in the valley or the Greywaste: each swings up to about 100 blocks (valley) or 150 (Greywaste) to either side and is 1.3 to 1.5 times the straight length (`Terrain.wander`, `Terrain.WINDING` = 7). The bends were picked so no route runs into a lake, a pond or a ring of stones. Camps and signs sit on the routes, so they moved with them. In the range the routes keep their old winding corridors.
- **Paths by zone.** Through the meadow a soft dirt trail 3 to 5 wide that narrows and widens, with trodden grass beside it. Near the palace (to about 130 blocks from the wall) and across the Greywaste the old stone road, 5 to 6 wide: paved stretches (stone bricks, cracked and mossy bricks), broken stretches (cobble and gravel), and stretches drifted over where one stone in five still shows; kerbstones along it.
- **Bridges.** Where a route meets water (five crossings: four streams or rivers in the valley, one more on Verdant's route) a low timber deck on log piles carries it over, with posts along the sides. Plain for now.
- **Meadow.** Lush green biome (grass `#6CB63C`), foliage about 9 of 10: grass of three heights, ferns, large ferns, bushes (oak and azalea leaves, some in flower); wildflowers in patches 10 to 40 across, one family to a patch; no lone giant trees. The long swells now run under the trails too, so a path rises and falls.
- **Water.** Four small streams (3 to 4 wide) from the mountains' foot through the three ponds to the lakes; reeds (sugar cane on a shelf at the water's level) in stands along every bank; twice the lily pads.

Pictures: `docs/shots/hollow-crown/mm-round2/` (in-game `hc-mm-*`, among them `hc-mm-path-*` for the routes; `offline-*` drawn from the code). Known rough spots: the streams' banks are steep and show bare earth; the bridges are plain; Ember's ravine maze shows more now that the range is low.

Not built yet: the alpine rebuild of the mountains and their details; the meadow's ruins; signposts, milestones, lanterns, side trails and lookouts; proper stone bridges; the camps (layouts, sites, count); the castle. Standing stones from the first redesign stay.

### Claude's defaults, awaiting the owner's word
The owner did not answer these, so each is built the way Claude proposed and is one small change to undo:

| Question | Built as | To change |
|---|---|---|
| Highest peak | y 300 | the heights in `Terrain.PEAKS` and the four body heights in `Terrain.mountain` |
| Path winding | 7 of 10 | `Terrain.WINDING` |
| Inner camps | 12 (owner, 2026-12-23); the code still has 20 | `Camps.java`, with the camp overhaul |
| Autumn woods beside a green meadow | woods stay autumn | the wood's leaves in `Flora`/`Trees` |
| The Cauldron | stays, smaller (lava lake 38 across) | `Terrain.PEAKS` entry and `RIM`/`CRATER_DEPTH` |
| Verdant's Pillars | **dropped from 0.8.0 on** (karst towers are not alpine) | `Terrain.PILLARS = true` brings them back as they were |

### Mountains, alpine step one (Hollow Crown 0.8.0, 2026-12-22)
- **One alpine look, regions toned down.** Ember lost its stepped mesas and Verdant its terraces: both are ridged alpine ranges now (Ember dark and heavy with a few slot ravines left, Verdant the lowest and roundest under forest). Each region keeps its own stone, plants and landmarks. Highest points now: Frost 300, Ember 291, West 278, Verdant 252.
- **Rock strata.** Hard bands, a little tilted, stand out of every slope above the foothills as ledges about 11 blocks apart that carry on across gullies and come and go along the range.
- **Mountain streams.** Five streams run from springs high on the range (y 168 to 195) down to the heads of the valley's streams and the north river, each in a small V-shaped valley of its own, stepping down in short reaches with little falls between them (`Terrain.BROOKS`).
- **Caves and overhangs.** At the foot of rock faces seven or more high the rock is hollowed three deep and three to four high, in patches: shelters under a hanging ledge, not cave systems.
- **Boulder fields.** Boulders and big boulders gather in patches on the gentler ground under the faces (not in Ember, whose ground has its own rubble).
- Forest on the lower slopes was already there from 0.6.0 and is kept.

Known rough spots: a handful of stream columns (6 of about 3,100) have a bank one block low; the streams through Ember are water in an ash land, which the owner may or may not want.

### Foliage pass: a fuller meadow, a lined way to the bridge, tall trees round the castle (Hollow Crown 0.12.0, 2026-12-23)
The owner's words: "i want to increase the foliage variety and density of the meadow and then have it line the path that leads up the the castle bridge with tall custom trees in and about the forests that are around the tower". Branch `claude/crown-mountains-meadow-996490`, cut from `castle-1` (the Citadel). Nothing else was said, so every number below is Claude's default and is listed in `docs/CHECKLIST.md` section H with the place to change it.

**What was weak.** The castle's own meadow (inside the old palace ring, drawn by `Citadel.java`) was a different meadow from the valley's: straw-gold turf, a plant on one block in three, eight kinds, and groves of small plain spruces 6 to 11 tall that the castle dwarfed. The road up to the bridge crossed bare grass. The valley's meadow was dense already but had five flower families, no thickets and no trees by its water.

**Built.**
- **One meadow.** The castle's meadow now takes the valley meadow's planting from one shared rule (`Land.meadowPlant`) and the green `hollow_crown:meadow` biome (it was autumn gold inside the ring).
- **Density.** Something grows on about 96 blocks in 100 of open turf (castle meadow: was about 35; valley: was about 90).
- **Variety.** Seven flower families instead of five (red, orange, blue, white, pink, purple, gold), each drift led by one family, with daisies through all of them and a tall kind standing over it (rose bush, peony, lilac, sunflower). New kinds: pink and white tulips, peonies, rose bushes, carpets of fallen pink petals round the pink and white drifts. Single flowers are sprinkled through the grass between drifts. Thickets of hawthorn (a small flowering tree, new) and meadow bushes stand in loose clumps on open ground. Willows lean over the banks of the valley's water meadows. Under the castle's groves the floor is needles, moss and bare earth under fern.
- **The way up to the bridge.** Flower borders run along both sides of the road from the south, from 480 blocks out, in to the causeway and along the foot of its piers: about nine blocks deep, ragged, changing colour every few dozen blocks, with more of the tall kinds. The castle's other roads get a lighter border. An **avenue of cypresses** (new: one dark flame of foliage, 17 to 27 tall) lines the way: a pair of one height every 13 or 14 blocks, from 436 blocks out to where the crag's rock begins beside the causeway.
- **Tall trees.** New in the tree library (`Trees.java`): the **sentinel pine**, 32 to 47 tall, bare for half its height, then whorls of long boughs carrying flat pads of needles with sky between them; the **elder oak**, 24 to 32 tall with a high crown; snowless **dark spruces** (16 to 26) and **dark firs** (7 to 15). The castle's groves are rebuilt from the library in four layers (sentinels and elders first, then grown trees, young trees, bushes and logs), and sentinels stand singly round the groves' edges. In the valley the woods within 440 blocks of the castle (thinning out to 700) carry the same tall dark trees among the autumn ones.
- **Kept.** The owner's earlier word "remove the trees at the base" of the crag holds: nothing is planted within about 34 blocks of the crag's top. The small spruces on the crag's own ledges are the castle session's and are untouched. No tree stands on a road, on the brook, or where its crown would hang over the bridge.

Vanilla blocks only; no downloads. `CitadelFlora.ENABLED = false` brings back the castle meadow's first pass. **Needs a new world** (plants are part of how the land is made).

Pictures, before and after from the same spots: `docs/shots/hollow-crown/foliage-before/` and `foliage-after/` (run with `gradle --offline :hollowcrown:runTerrainShotsClient -Ponly=fol-,mm-meadow-1,mm-open-1,mm-pond-west`).

### The three overhauls: castle inside, castle outside, green valley (Hollow Crown 0.13.0, 2026-12-23)
Built by eleven sessions from the owner's three prompts (`docs/OVERHAUL-QUEUE.md`), joined on branch `citadel-interiors`. **It replaces what this file says further up about the Citadel's rooms, the golden meadow, the lakes and rivers of the valley, the ring road and the straight roads.** Each part has its own page with what was built, every choice made in the owner's place, and what was and was not tested:

| Part | Page |
|---|---|
| Keep, chapel, throne, vault rooms | `docs/overhaul/int-keep.md` |
| West wing, healing | `docs/overhaul/int-west.md` |
| East wing, research | `docs/overhaul/int-east.md` |
| Gatehouse, rear rooms, courtyard, glass garden | `docs/overhaul/int-grounds.md` |
| Room enemies, loot, the sealed vault chest | `docs/overhaul/enemies.md` |
| Masonry kit and the keep's walls | `docs/overhaul/ext-keep.md` |
| Rock, waterfall, causeway | `docs/overhaul/ext-rock.md` |
| Towers, spires, chapel's end | `docs/overhaul/ext-towers.md` |
| Gate, wings, garden shell | `docs/overhaul/ext-wings.md` |
| Valley: land, woods, meadow, no water | `docs/overhaul/valley-land.md` |
| Valley: routes, trails, lookouts, camps | `docs/overhaul/valley-paths.md` |

Needs a new world: the valley's land and the castle both change.

### The dark forest range (Hollow Crown 0.14.0, 2026-12-23)
The owner: one uniform dark forest theme, custom foliage, mountains that look good without being massive. Frost, Ember, Verdant and West are gone with their snow, lava, glacier, streams and jungle. What was built, every choice and where to change it: `docs/overhaul/dark-range.md`. Next in the whole visual overhaul, in the owner's own session: the Greywaste, the fog wall and the outer camps.

### Order of work from here
1. Mountains: done as the dark forest range (above).
2. The meadow's ruins, and what stands along the paths.
3. Camps: fitted to their sites, three sizes, the count the owner confirms.
4. Phase two, the castle, after its own choices.
Still for the owner: say whether the autumn woods, the Cauldron and the Pillars stay.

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

## The lift and the party (2026-12-25, Solo Leveling 2.75.0)
The owner: "thre party leader will say yes and then the others ready up and everyone is taken to the elvator and then to the next floor".

- After a clear only the party's leader is asked whether to go on. If the leader is not on that floor, the first of the party there is asked. The others read who decides.
- On a yes the whole party gets a ready check (30 seconds). When all are ready, everyone is put into the car, wherever they were, and rides down together. The floor stays open meanwhile.
- One no, or no answer, stops it, and the leader is asked again.
- The first ride from the basement works the same way: only the leader starts it, at the lift, and everyone who is ready is put into the car.
- A party member who comes to a floor by a command counts as on it: experience, chest and ride.

### The menus show up for the whole party (2026-12-26, Solo Leveling 2.76.0)
The owner: "okay so the menus need to show up to all party memebrs". The rest below are defaults the owner can change.

- Opened at the dais or the car's dial, the floor menu opens for every member in the game, each with their own first-clear rewards. The code is `FloorMenu`.
- **The leader goes to the lift and picks** (owner, same day, see "One leader, one ride" below). The others see the same menu read-only: who is choosing, and the leader's pick moving live. A member who uses the dial while the leader is away opens nothing: they read who picks, and the leader is told that they are wanted (once in ten seconds at most).
- The choice closes the others' menus and the ready check follows. The leader's stays open to show the answers, as before, and may choose again after a no. The leader closing it closes it for all; anyone else closes only their own.
- A screen is never taken from somebody who has given or taken a blow in the last 10 seconds, is dead, watching, on a floor, in a raid or a sealed gate, or has another screen open. They get a line in chat, and the ready check as always. If that is the leader, the menu opens for them once they are free.
- After a clear everyone of the party on that floor sees the "floor cleared" box. Only the one who decides has the keys; the others read "Waiting for <name>".
- Raids and sealed gates already asked every member who can join; that stays. A sealed gate leaves out who is watching, in another gate, barred from its rank, or on the other side of the Hollow Crown's edge. Personal screens (status, camp travel, respawn) stay personal.

### One leader, one ride (2026-12-26, Solo Leveling 2.76.0)
The owner: "there is a telport glitch with the lift, we need to sort out a party leader system for coherence and then when he goes to the lift to move floors everyone telerpots with him after the whoke party readys up".

- **One rule for who leads:** `Party.head`. The leader; while they are out of the game, the first member who is in it. The floor menu, the choice of a floor, the box after a clear and the approval of raids and gates all use it. After a clear, if the head is not on that floor, the first of the party there is asked, and the head must agree ("leader needs to apporve all parrty activiteis").
- **All who said ready go.** Whoever steps out while the gate shuts, or gets out on the way, is put back into the car. All arrive on the floor in the same tick. Before, only those standing in the car at that moment went, and the others stayed behind without a word.
- **On to the next floor** the car is looked for once for the whole party, at the floor's way in. All ride, or all are moved at once. Before, each hunter looked for it alone, and one could arrive long before the others.
- **Each rider has their own place in the car.** Before, everybody was put on one spot and pushed each other out, and the ride pulled them back every tick.
- Whoever leaves the game or dies on the way drops out, and the ride goes on for the rest. Who can't come (fallen, watching, inside a gate) is named, as before. A hunter without a party who stands in the car still rides along, as before.
- What the owner saw has not been reproduced: these are the faults found in the code.

### Raids and sealed gates: the leader's yes (2026-12-26)
The owner: "leader only but a member can request a raid with the laeaders approveale then everyoone can ready up kinda thing". The rules are in `docs/RAIDS.md`.
- Builder's choices: a yes also brings a hunter in from outside Kingswake (the rule that a summon does not is unchanged); a fallen, watching or gate-bound hunter is left behind and the party is told; hunters without a party choose for themselves as before.
- Whoever is left in the floors' space when a floor closes goes back to the hall instead of falling.
