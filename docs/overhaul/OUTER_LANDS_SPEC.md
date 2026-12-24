# The outer lands: Greywaste, fog wall and outer camps (corrected master spec)

The owner's prompt is kept word for word in `OUTER_LANDS_ORIGINAL.md`. **Every design detail in it stands.** This page corrects facts, settles what clashed, and fixes places, names and files so many sessions can build at once. Where the two differ, this page wins. Owner, 2026-12-23: "fix anything you dont like about the prompt WITHOUT losing design detail then divide tasks into sessions ... merge it all and THEN test and bug fix". Its "wait for approval" step is therefore lifted; installing into the pack still needs a separate yes.

Goal: the quality of a hand-made fantasy RPG region. Rethink composition; do not just add blocks or particles. Tell the place's age through building, land and air, never through text.

## 0. What was corrected
| The prompt said or assumed | What is true, and what is built |
|---|---|
| The fog lies between the Greywaste and the valley | The fog is the outermost ring: normal world, fog (r 3,000), Greywaste (r 3,000 to about 1,650), dark forest range, valley, Citadel. It fills the Greywaste's outer horizon |
| A long walk inside the fog | Below level 85 a hunter is thrown out after about 6 blocks; at 85 the fog lifts for them. So everything planned for the interior is kept, and placed so it reads within the first blocks and seconds |
| The nine-second opening is seen at the wall | The unlock fires at level 85 wherever the hunter is. The client holds the show and plays it when they next come within sight of the wall. The server's unlock does not change |
| Recognisable from any distance | It is drawn only within render distance (owner, 2026-12-17: farther it looked like "a drum floating in the sky"). Kept. It must read as an endless wall from as far as it is drawn |
| Contour lines are a terrain shape problem | Partly. Whole blocks always step. A new block, loose ash in eighths of a block (`AshLayers`), carries the slope. Hollow Crown's first own block |
| Oculus | Iris only on NeoForge 1.21.1. Pack shaders: Complementary Reimagined and Unbound, BSL, Bliss, Photon, Solas, Kappa, Aurora Fantasy, I Like Vanilla, Rethinking Voxels |
| Garrison patrols "where supported" | Not supported. A garrison appears only when the fight is accepted. Each camp now names its guards' standing places (`OuterCamp.guard`) |
| Underground entrances into something larger | Small complete chambers now. The great cavern under the valley (y -52 to 70, r < 950) is not built and stays untouched |
| Rifts | Guarded landmarks with their own effect. No new rift system, no portals |
| Ground for landmarks: "hierarchy" | 4 major, 10 medium, 5 ways down, 3 rifts, and small finds between |
| 28 camps | 20: 8 edge, 4 foot, 4 mouth, 4 gate (owner: "Yes, twelve" inner camps). Waste and mid camps are gone. Mouth and gate camps are not touched |
| Region themes (snow, fire, ice) at the foot camps | Gone with the dark forest range: every foot camp stands where a dying dark forest meets the ash |
| Loot | Weaker than the Citadel's (docs/GEAR.md): this is the way there |
| Weather | Looks and sound only; no damage, no slowing |
| Concept art | Real pictures of the build, and maps |

Must not change: building and mining anywhere in the Greywaste, no other mods' structures inside the region, all fog rules in `FogWall`, waygates, camp fights, other regions.

## 1. The map (`Waste.java`, picture `docs/shots/hollow-crown/outer-lands/plan.png`)
Lands: `Waste.lands(x,z)` gives six weights. Places: `Waste.SITES`. Camps: `Camps.ALL`. **Positions are shared: do not move one alone; note a wish in your page and the lead session decides.** North is -z, west -x. Roads: PASS west, FROST north, EMBER east, VERDANT south (names of code only).

Palette of the whole: pale ash, charcoal, weathered stone, desaturated brown, faded bone; muted blue or violet only at rifts, shrine, singing stones. Not all grey, not all dark: each land has its own main tone, places stand out in value (dark on pale, pale on dark).

## 2. Greywaste, by kind of land
Broad smooth irregular shapes, no repeated hill, silhouettes that show at 200 blocks, walkable everywhere without being flat, natural routes kept, the fog wall and the forest's foot joined without a step. Roads stay walkable at every point.
| Land | Shape | Ground |
|---|---|---|
| Dunes | broad wind-shaped crescents, long windward side, steeper lee, up to about 14 high | pale ash in layers, exposed rock in the troughs, things half buried |
| Ridges | long irregular dark spines, uneven tops, 10 to 28 high, with natural gaps and passages | blackstone, basalt, deepslate, tuff; hard cinder; little loose ash |
| Channels | winding shallow valleys 6 to 14 deep, wide floors, terraced banks where rock is hard | gravel, coarse dirt, exposed stone and sediment bands; the walkable way |
| Craters | irregular bowls 16 to 70 across, broken rims, some overlapping, a different deposit in the middle | cinder and shattered rock, centre deposits (soot, magma-dead basalt, bone, ore) |
| Flats | large level spreads, under 1 block of relief | pale crust with a net of dark cracks, bare bedrock-like plates |
| Buried | low hummocks over a lost settlement | foundations, wall stubs, dead trunks standing out of drifts |

**Weather** (client looks and sound): always a far haze whose density and colour drift slowly; ash fall that varies; **storms** (stronger sideways particles, sight to about 60 blocks at worst for short times, low amber-grey light, wind sound); **clear spells** (little ash, long sight, hard contrast, landmarks show). Same for everyone in a world (from the world's time), never lasting poor sight. Few particles; nothing that breaks with Iris.

**Creatures**: ash-covered undead, wasteland predators, ancient guardians, rift creatures, wandering elites, one rare roaming boss. All from the pack's mods (docs/FAMILIES.md, `families.json`), vanilla stand-ins when a mod is missing. Few and memorable, each in its own land. The boss roams the eastern flats and dunes, with a clear silhouette and presence, and has its own ground (`wanderers-ring`).

**Places.** Each: a silhouette of its own, a reason to go in, one composition, joined to the land it stands in. Weathered by rule (tops broken, drifts on the windward west side, footings below ground), never random speckle.
- *Major.* `broken-arch`: two or three colossal broken stone arches of one lost gallery, 40+ high, a span missing. `sunken-tower`: a great round tower leaning and half buried, entered by an upper window, stairs down inside. `petrified-giants`: stone trees 35 to 50 tall, one fallen and hollow to walk through. `fallen-bastion`: a collapsed star of curtain walls with one standing gate and a breached keep.
- *Medium.* `west-watchtower`, `east-watchtower` (two different abandoned towers, one climbable), `ash-shrine` (faint blue), `old-crossroads` (a lost road crosses, statue plinths), `channel-bridge` (ancient bridge carrying the south road over a channel, one side span broken but the road whole), `mining-works` (headframe, spoil, ore), `crater-hold` (small keep in a crater's bowl), `singing-stones` (floating or leaning monoliths, violet-blue), `roofless-hall` (long hall, fallen columns), `wanderers-ring` (wide sunken fighting ground, ribs or stone teeth round it).
- *Ways down.* `drowned-stair` collapsed stairway; `under-ruin` cave mouth beneath a ruin; `stone-lift` broken stone lift shaft with a safe way round; `buried-arch`; `rock-crack`. Each leads to one to three rooms, y above 20, with a vault chest and a guard.
- *Rifts.* `rift-west`, `rift-east`, `rift-south`: a tear standing in the air over scorched, lifted ground; seen from far, stronger at night; each its own shape.
- *Finds.* Caches, wrecks, ore, skeletons, graves, cold camps: about one per 130 by 130 blocks, each fitted to its land; more near channels and craters, none on roads, near places or camps.
- *Roads.* The four old stone roads must guide: broken, drifted over, always readable. Waymarks at bends, cairns, broken milestones, dead lamps with a few still lit in cold blue, signposts where a place lies off the road, remains of older roads.

No questline, no written story, no journals.

## 3. Fog wall: looks only
Locked: position r 3,000, thickness about 40, height about 180 to 250, five drifting layers, all rules, damage, throw, Mistward, nine seconds, per player, quests.
- **What it is:** an ancient, deliberate storm standing still. Mist, dark ash, torn cloud, ethereal smoke, faint blue energy, bent light, upward currents. Not one round cloud, not a cylinder: one continuous wall.
- **Outside:** five layers, each its own density, transparency, direction, particles, vertical spread and tint. Dark and heavy at the foot, more torn and turbulent to a broken top. Slow vertical motion, far flashes of blue deep inside, thickness that varies. Glow is air, never an outline; stronger at night. No visible drum: folds, buttresses and hollows in the face, top never a level line.
- **Inside:** near mist, moving ash, huge far silhouettes (structures, unknown shapes), thin upright light shafts, faint blue disturbances, passing shadow forms, slight bending of sight where it is safe. Not blank and not blind: about 11 blocks clear, shapes to about 40.
- **Sound:** low wind, far rumble, faint resonance; closer and stronger inside.
- **Opening:** same nine seconds. The fog reacts to the player, layers draw apart one after another, the middle turns translucent, the wall recedes and parts, and the end is worth seeing: the Greywaste revealed.
- **Shaders:** main way: plain blended geometry and vanilla particle types, sorted by our own order. No custom passes, no reading of a shader pack's depth, few overlapping sheets, no reliance on a pack's lighting. Fallback when the core shader cannot load or a shader pack replaces it: the same sheets with a plain texture. Must look whole with shaders off.

## 4. The twelve camps
Abandoned hunter settlements: medieval outposts, frontier forts, weather-beaten expedition camps, hunting lodges, siege camps, ruined fortresses, mountain stations. Dark weathered wood, rough stone, cobble, stone brick, weathered logs, canvas, chain, iron, gear, lanterns, firelight. Same parts, own identity: every one has its own outline and centrepiece. No round stake rings, no pads, no stepped mounds, no floating footings, no bare dirt platforms.
Each has: the waygate at the centre (0,0), one central fire (`hearth`), an open fighting space of about 9 blocks round them, room for players' own blocks, two ways in or more, readable paths, 9 (edge) or 13 (foot) named guard places by position: elite centre, watch, cover, ambush. Reach: edge 17, foot 23.
| Camp | Design |
|---|---|
| `pass-edge` | Ruined gatehouse, occupied: broken gate arch and one tower, tents in the passage |
| `frost-edge` | Collapsed defensive wall: a long L of thick broken wall as windbreak, lean-tos along it |
| `ember-edge` | Broken watchtower: a stump of a square tower with a timber top, camp at its foot |
| `verdant-edge` | Ruined courtyard: three broken sides of a cloister, camp within |
| `pass-frost-edge` | Roadside line: one long row along an old road, carts, tents, a drying line |
| `frost-ember-edge` | Hunting lodge: small, strong, log and stone, trophy porch, palisade on one side |
| `ember-verdant-edge` | Split camp round a great natural rock, two halves, ladder and lookout on top |
| `verdant-pass-edge` | Abandoned checkpoint: barrier, guard hut, cage, stone kerbs, tent behind |
| `pass-foot` | **A. Stranded caravan:** several damaged wagons, broken cargo, makeshift defences, tent clusters |
| `frost-foot` | **B. Abandoned mine:** entrance in the slope, supports, ore carts and rails, storage sheds, uneven ground |
| `ember-foot` | **C. Black altar:** large central altar near the gate, broken standing stones, chains, torn tents, defensive places; strong contrast; looks only |
| `verdant-foot` | **D. Fighting pit:** sunken pit, rough stone and timber rim, viewing platforms, defences, tents, supplies; big enough to fight in, not so big it owns the camp |

Where the land needs it: small retaining walls, an excavation, footings that follow the ground. Terraces only when something stands on them.

## 5. Shared code
| File | What it gives |
|---|---|
| `Waste` | lands, places, `beside(route, r, off)`, `near` |
| `WastePiece` | world frame for one place: `set`, `ground`, `chest(kind)`; tables `waste/chests/{cache,ruin,vault,rift}` |
| `OuterCamp` | frame of a camp: `lie`, `on`, `floor`, `guard`, plus all of `CampBuild.Builder` (`tent`, `commandTent`, `crates`, `waygate`, `hearth`) |
| `AshLayers`, `Mat.ASH_LAYERS`, `Mat.CINDER_LAYERS` | loose ash, 1 to 8 eighths |
| `Marks.place` | order of writing: camps, signs, roads, finds, places |
`WasteLand`, `WasteGround`, `Terrain`, `Land`, `Flora`, `Trees`, `Waste` use no game classes. Everything is a pure function of position: same in every world, whatever the seed. No reading of the world while a chunk is made.

## 6. Rules for every session
1. Own only the files your brief names. If you need a change elsewhere, write it in your page under "For the lead" and go on.
2. Work in your own worktree and branch. Commit by file name, push your branch. Do not merge. Do not touch HANDOFF.md, CHECKLIST.md, HOLLOW_CROWN.md or PROGRESS-LOG.md.
3. Write `docs/overhaul/outer/<your name>.md`, short: what was built, each choice made for the owner and where to change it, what was checked, "For the lead". Pictures in `docs/shots/hollow-crown/outer-lands/<your name>/`, at most six, under 400 KB each.
4. Up to nineteen sessions share this PC. Heavy commands go through `bash hollowcrown/tools/slot.sh <command>` (compile: `slot.sh compile`), games through `bash hollowcrown/tools/test-game.sh <task>`. Start games in the background. Never start Gradle or a game any other way. Stop only what you started.
5. Look without the game first: `YLOW=50 YHIGH=145 bash hollowcrown/tools/slot.sh bash hollowcrown/tools/render-valley.sh <views> <out folder>`; a view line is `name x +up z yaw pitch` (yaw 0 south, 90 west, 180 north, -90 east), drawn about 110 blocks round a point ahead. Needs `hollowcrown/build/blocks-cp.txt`: run `bash hollowcrown/tools/make-cp.sh` once. Map: `java -cp hollowcrown/build/classes/java/main hollowcrown/tools/PlanMap.java <out.png>`. **Look at your pictures and improve the build until it is good; do not stop at the first version.**
6. In the game, one run at most for generated builds (`:hollowcrown:runShotsClient -Pviews=<file> -Pwait=300`); fog, weather and creatures need it more. The full tests come after the merge.
7. No install into the pack, no downloads, no version bump. Original designs only. No placeholders left behind. No spawner blocks.
8. No block of light without a source; water and lava only where contained; chests must be reachable; nothing floats unless it is meant to.

## 7. Checks after the merge
Two seeds must give identical chunks inside the region; no contour lines; roads whole and walkable; places and camps not overlapping; every chest reachable; time per chunk against 0.13.0; building and mining work; no foreign structures; all twelve camps: facing, waygate, fire, dress, secure, fight, guards' places, exits, room to build; fog by day and night, outside and in, opening once per player, rules unchanged, with shaders off and with Complementary Reimagined and Unbound; frame rate against before.
