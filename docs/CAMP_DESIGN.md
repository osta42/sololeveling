# Camp design: the look of the 28 camps (draft for the owner's quiz, 2026-12-17)

How the camps work is locked (docs/HOLLOW_CROWN.md, "Camps and travel"). This file is about how they **look**. Today each camp is a placeholder: a round stone pad with a lantern post (`Marks.camp`, picture `docs/shots/hollow-crown/hc-greywaste-camp.png`). Nothing here is built or decided until the owner has answered the quiz below. Concept plans: `docs/hollow-crown-camp-concepts.svg`.

Owner's rule (docs/HOLLOW_CROWN.md, 2026-12-17): build from the best designs that can be found, show the references and what is taken from each first, learn technique and style, copy no build and use no one's files.

## What the camps must carry
- One elite and a garrison of 8 (edge) to 20 (palace gates); room for them to fight in.
- A **waygate** that lights when the camp is secured and opens the camp map. It is the camp's focal point.
- A camp fire that lights with it.
- Room for players' own blocks once secured (crafting tables, chests).
- The story: "nobody lives anywhere in the region" and the valley holds "abandoned camps and settlements".

## References and what is taken from each
Technique and style only; no build is copied and no files are used.

| Reference | What is taken from it |
|---|---|
| Roman marching camp (castra): ditch, earth rampart, palisade, gates facing the roads | The earth bank with the palisade on top; the entrance facing the route the hunter walks in on; a cross of two paths inside |
| Medieval siege and field camps (manuscript depictions, camp histories) | The commander's pavilion as the centre of the camp, the largest and most colourful tent; tents packed close; supply carts and horse lines at the edge; some tents held up by branches instead of poles |
| Viking winter camps (Repton's D-shaped ditch; Torksey on high ground by the river; Irish longphorts) | A camp uses the land: set on a rise or against water, not on a flat disc. A deep ditch on one side and the natural slope on the other |
| Japanese jinmaku (camp curtains round a field headquarters) | The elite's quarter screened by tall cloth walls hung from poles, with a crest on the cloth: a strong, cheap silhouette and a place to show the monster family's colour |
| Mongol ger camps | Round felt tents with a lattice wall and a crown ring; the chief's tent at the centre; thicker felt in winter. Used for the Frost dressing |
| Planet Minecraft war camps: Neharan War Camp (Roman, working gate, spikes and cheval de frise), Military camp (supply tents and wagons) | Spikes and cheval-de-frise along the wall; wagons and crates as the story of supply; a gate that reads as working |
| Minecraft tent guides (Sportskeeda, DiamondLobby, PMC Viking tents) | Wool for canvas; fences as poles from ridge to ground; railings and tripwire hooks as guy ropes; spruce stairs and slabs as the frame. To go past them: a ridge that sags between poles, a torn flap, canvas colours in patches, not one colour |
| Vanilla abandoned camps (wool-stair tent, barrels, campfire) | What to beat: one tent and a fire reads as a picnic. Ours need layout, a wall and a focal point |
| Elden Ring soldier camps and Sites of Grace | Faded crests on tents and banners; a camp you can creep round; one golden light that means rest and guidance. The waygate is our Site of Grace |
| The environment's gradient references (Conquest Reforged and WesterosCraft gradient guides, see docs/HOLLOW_CROWN.md) | Blocks change in ordered steps and patches; no random speckle. Added for camps: trampled ground (coarse dirt, path, gravel) where feet go, clean ground where they do not |
| "Depth and detail" builder tutorials (Planet Minecraft) | No flat walls: posts pulled forward, panels set back, stairs and slabs at every edge, details in threes |

Links: [Castra](https://en.wikipedia.org/wiki/Castra) · [Roman camp](https://imperiumromanum.pl/en/roman-army/roman-camp/) · [Military camp in medieval northern Europe](https://www.worldhistory.org/image/14275/military-camp-in-medieval-northern-europe/) · [Repton and Torksey](https://eprints.whiterose.ac.uk/100285) · [Longphorts](https://historyireland.com/?p=5268) · [Jinmaku](https://en.wikipedia.org/wiki/Jinmaku) · [Yurt](https://en.wikipedia.org/wiki/Yurt) · [Neharan War Camp](https://www.planetminecraft.com/project/neharan-war-camp/) · [Military camp](https://www.planetminecraft.com/project/military-camp-1678946) · [Tent guide](https://diamondlobby.com/minecraft/how-to-build-a-tent-in-minecraft/) · [Viking tents](https://www.planetminecraft.com/project/large-viking-tent/) · [Abandoned camps](https://www.bisecthosting.com/blog/what-are-minecraft-abandoned-camps) · [Sites of Grace](https://eldenring.wiki.fextralife.com/Site+of+Grace) · [Depth and detail](https://www.planetminecraft.com/blog/how-to-become-a-better-builder-basic-depth-and-detail/)

## Three directions (concept plans in the SVG)
**A. The overrun expedition camp.** Camps of the hunters who came before, taken by monsters. Earth bank and palisade of sharpened logs; one entrance with two towers facing the route; canvas tents round a central fire; the elite in the command tent; the stone waygate at the back. Best fit for the story; reads as human at a glance.

**B. The monsters' own warcamp.** Built by the garrison round an old waygate. A ragged ring of stakes, bone and totems; round hide tents; a great fire pit; the elite on a raised mound. Dressed per family (frost: ice and hide; flame: blackstone and magma; undead: bone and soul fire). Most variety; eight family dressings to design.

**C. The System's waystone ring.** Eight standing stones round a paved court with the waygate at its heart; lean-tos and clutter outside. When secured the stones light one by one in the System's cyan. Clean, magical; reads as a shrine more than a camp.

Claude's recommendation: **A with B's family touches**. The camp is human-built and ruined; the garrison has added its own marks (banners, trophies, light and fire in its family's colour), so a hunter can read the family from the hill before entering, and once secured the family marks fall and the waygate glows. One plan to build well, with cheap dressing layers.

## Size and regional dressing (any direction)
- Grows inward with the garrison: edge camps small (2 tents, fire, waygate, low fence); waste and foot with a palisade; mid and mouth with bank, palisade, 5 tents and a watchtower; the four palace-gate camps built against the palace wall in pale stone and timber with two towers.
- The same plan in each region's blocks: Greywaste charred spruce, ash and torn grey canvas; Frost snowed tents, spruce, packed ice, hides; Ember blackstone, basalt, red canvas, soot; Verdant oak, moss, leaf litter; palace gates pale palace stone, slate, gold trim.

## Technical notes (for the builder, not the quiz)
- Today the land is levelled flat to 12 blocks from a camp's centre (`Camps.FLAT`, `REACH` 28). Bigger camps or camps set on a rise change the terrain: the two-seed proof (`runProofServer`) must be rerun.
- Build as code like the palace (a pure function of the block's place), so every world gets the same camp and no files are needed.
- The waygate's light and the fire are set by `src/.../Camps.java` when a camp is secured (today a campfire at `site + (2, 1, 0)`); the new build must leave fixed places for both.

## Quiz answers (owner, 2026-12-17): locked
1. **Look: A with family touches.** The hunters' old expedition camp, overrun. Earth bank, log palisade, canvas tents, the elite's command tent, the waygate at the back. The garrison adds banners, trophies and fire in its family's colour; these fall when the camp is secured.
2. **Waygate: an old stone arch,** older than the camp, dark while held. On securing, its keystone and runes light in the System's cyan and a soft glow fills the opening.
3. **Size grows inward** with the garrison: edge camps small (2 tents, fire, waygate, low fence); waste and foot with a palisade; mid and mouth with bank, palisade, 5 tents and a watchtower; the four palace-gate camps built against the palace wall in pale stone and timber with two towers.
4. **Region dressing and the land:** each camp in its region's blocks (as listed above), and set on a rise or against water where the land allows. This changes the terrain round the camps, so the two-seed proof must be rerun.

## First build: `verdant-mouth` (2026-12-18, branch `camp-look`, waiting for the owner's look)
One middle camp, built as the owner asked ("build one camp"), at the Verdant valley's mouth (0, 117, 780). The other 27 keep the placeholder pad until this one is approved.

- **Code:** `hollowcrown/.../CampBuild.java` (the camp as a pure function of the camp, written into each chunk by `Marks`); `Camps.BUILT` lists built camps, and the land is levelled flat to 20 blocks round a built camp (`Camps.BUILT_REACH`, blend out to 38). The camp faces out along its route.
- **What is built:** turf trampled in patches, a dirt-path avenue; an earth bank with a log palisade of uneven height and pointed tops, a broken stretch with logs fallen out over a shallow ditch; a causeway and two timber gate towers with a lintel; the waygate (tuff arch, chiselled rune courses, keystone, a cold brazier at each end of the lintel); a sunken stone hearth with log benches; four canvas tents (sloped smooth sandstone, weathered sandstone patches, poles, stakes, bedrolls, barrels, cobwebs, one torn); the elite's pavilion in smooth red sandstone over canvas walls with a red floor and a map lectern; crates, hay, a hitching rail, a weapon rack.
- **Run-time looks** (`CampBuild.dress` and `CampBuild.secure`, called by Solo Leveling's `Camps` by reflection): held, when a hunter is first asked to clear it: banners in the family's colour on the gate and the pavilion poles, skulls on the stakes outside the entrance, the garrison's fire in the hearth (soul fire for undead, frost, void). Secured: those come down, the keystone becomes a sea lantern, the braziers burn cyan soul fire, a light fills the arch, and the camp's own fire burns. Placeholder camps keep the old campfire. Garrison monsters whose spot falls on a tent or the arch are moved to open ground (`Camps.stand`).
- **Checks:** `runProofServer` seeds 1 and 2: all ten region sites identical, including a new `camp-verdant-mouth` site; falls 1142 of 1142 wet; 29 to 35 ms a chunk at the camp. `runSelftestServer`: 488 passed, 0 failed (Solo Leveling alone, so the reflection calls are not exercised there). Pictures `docs/shots/hollow-crown/hc-camp-*.png` (`runShotsClient -Ponly=camp`): as generated, dressed for an undead garrison, secured by day and at dusk. Looked at: it reads as the designed camp from above and inside, and the dressed and secured states show.
- **Weak, by Claude's own look (2026-12-18; reworked 2026-12-20, see below):** the gate towers are chunky corner posts; the palisade reads as a flat log wall; the pavilion is plain up close; the bank's outer face shows bare dirt. Not set on a rise or against water yet (the owner's answer 4): the land is only levelled.
- **Not checked:** a real fight in the camp with Solo Leveling and Hollow Crown together (the garrison spots, the dressing on approach, the lighting on securing); other families' colours; how it looks with shaders.

Note: `hollowcrown/.../CampRules.java` on branch `build-camps` predates the camp gameplay merged into `mc-1.21.1` (`src/.../Camps.java`) and duplicates it; it need not be merged.

## Weak spots reworked (2026-12-20, owner: "Fix weak spots" after seeing the pictures; branch `camp-fixes`)
- **On a rise:** a built camp now stands 5 blocks above the land round it (`Camps.RISE`), the ground falling back to the land over 22 blocks past the ditch (`Camps.BUILT_SLOPE`). The camp was not moved to the water's edge (the lake behind it): it keeps its place on the route.
- **Bank and ditch:** the bank is two blocks high under the palisade with a one-block grassy berm below it, grass and ferns over the outer steps, so no bare dirt face shows. The ditch is wet: standing water and bog with mud under it, lily pads, ferns in the bog.
- **Palisade:** logs in runs of one wood (fresh spruce, stripped, dark old oak) so the wall reads as built in stages and mended; uneven heights; tops cut to a point, slanted outward or left blunt; taller dark posts standing proud of the outer face every 20 degrees; inside braces with a post on each. The breach's bank is slumped a block.
- **Gate towers:** closed bases (dark corner posts, upright stripped-log walls, a dark band), a platform jutting a block all round on stair corbels, a railing, a steep three-ring roof with wide eaves (spruce eave, dark oak above) and a flag pole, lanterns under the front corners, a ladder up the inside through a hatch. A walkway on a dark beam joins the platforms over the entrance; the banners hang from the beam. The gate's fallen leaf lies on the causeway; the trophy stakes rise out of the ditch beside it.
- **Tents:** gable ends framed in dark timber, a dirty hem, the ridge sagging between its poles, one tent longer (7), the torn one with its canvas hanging down the side.
- **Pavilion:** dark corner posts with finials, posts along the long walls, a red and white striped valance, a carved crest on each gable, an awning over the door on two poles with a white hem, candles on the barrels.

## All 28 camps (2026-12-20, branch `all-camps`, Hollow Crown 0.5.0)
Owner's quiz the same day: build all 27 at once, then a picture of each; edge camps are a small overrun outpost; every
camp keeps its size's plan but its details shift; use the land.

**Sizes** (`Camps.Size`, by the camp's place on its route):
- SMALL, the 8 edge camps: reach 12. A ring of sharpened stakes (logs one or two high with a fence point, gaps, one
  stretch knocked flat), two tall posts at the way in carrying the garrison's banners, trophy stakes outside, two
  tents, the hearth, the waygate, a few crates. No bank, no towers.
- MEDIUM, waste and foot camps: reach 15. A palisade at r 12.5 to 13.5 with posts proud of it and a breach; a plain
  gate (two tall posts, a lintel, banners, one leaf fallen inward); three tents and a smaller elite's tent without
  the awning; waygate, hearth, props.
- LARGE, mid and mouth camps: the Verdant Mouth plan (bank, ditch, palisade, two gate towers, four tents, pavilion).
- GATE, the four palace-gate camps: the LARGE plan with a pale stone wall (diorite, merlons, timber posts proud of
  it, one fallen stretch spilt as rubble) instead of bank, ditch and palisade; stone-walled towers; an opening at the
  back onto the palace road. They never overwrite the palace's own wall, gatehouse or towers (`Palace.claims`).

**Regions** (`CampBuild.Style`, chosen from the camp's biome): Greywaste (ash, gravel, dark oak, grey canvas, slate
pavilion), with the foot camps stained by the mountain ahead (snow, cinder and soot, grass and moss); Range (stony
turf); Frost (snow, hide tents, a timber pavilion, an iced ditch); Ember (smooth basalt, blackstone, red canvas, a
black pavilion, a dry ditch glowing with magma); Verdant (oak and moss); valley mouths (as Verdant Mouth); palace
gates (pale stone, slate roofs, a gold crest on the pavilion).

**Variety** from a hash of the camp's name: the plan may be mirrored left to right, the breach moves round the back
half, the torn tent and the long tent change. Verdant Mouth keeps the layout the owner approved.

**Ground**: a camp whose land varies less than 30 blocks within 40 stands on a rise (5 large, 4 medium, 3 small);
on steeper land (frost-mid, ember-mid) it is cut into the hillside with no rise. Gate camps have no rise.

**After the first pictures:** Frost and Ember climb through slot gorges 100 to 220 blocks deep, and their part-way
camps sat at the bottom of pits. A survey along each route moved Frost-mid to r 1325 (a shoulder, 37 blocks of
relief within 30) and Ember-mid to r 1060 (the widest bay of its canyon, cliffs behind). Every camp now faces back
down its route, not just away from the centre (only Frost-mid turned). The foot of each rise wanders by up to 4
blocks so it does not read as rings. At the palace gates the right-hand back tent gives way to the elite's tent,
moved to the side, so the road from the camp's back opening to the palace gate is clear.

## Overhaul: sites, sizes, arrangements (2026-12-22, Hollow Crown 0.9.0)
The owner found the camps too uniform and picked: different layouts, fitted to the land (overhang, riverbank, ruin, hilltop), different sizes, no stories. The look locked above is kept; what changed is in `docs/HOLLOW_CROWN.md`, "The meadow's ruins and the camp overhaul". In short: 20 camps (8 edge, 12 inner: Claude's default), each slid along its route to a riverbank, hilltop, cliff, old walls or open ground (`Camps.Site`), which opens the wall, swaps it for stakes and a lookout, or stands masonry in for part of it; sizes follow the site; three arrangements of tents per size.

## Twelve inner camps, each its own (2026-12-22, Hollow Crown 0.10.0)
The owner: "Keep twelve inner camps but make them more grand and detailed. Unique designs per camp". The locked look, the waygate and the 0.9.0 sites stay. Each of the twelve now has one piece no other camp has (a landing with a barge, a smithy, totems, a beacon tower, a covered wagon, a mine, a black altar, a fighting pit, a ram, a trebuchet, a siege tower, ballistae), lesser pieces in its own combination (masts with a crow's nest and a banner yard, beast pens, cages, a cookhouse, an ore yard) and two fire bowls by the avenue. The full table is in `docs/HOLLOW_CROWN.md`, "Structures made special, what stands by the paths, twelve camps each its own".

For Solo Leveling nothing changes in the contract: names, order and `dress`/`secure` are the same. The new masts add banner places, the totems add skull places, and the fire bowls, the beacon and the altar's bowl light with the waygate on `secure`. A camp's landing or mine may run up to 16 blocks past its wall (`CampBuild.OUTWORKS`), so garrison code that assumes everything lies inside `Size.reach` still holds for the camp proper.

## The four gate camps moved into the meadow (owner, 2026-12-22; Hollow Crown 0.11.0)
The owner: the four camps "just sit in the meadow somewhats nearby and notblocking the thing", near enough to raid the castle from again. Each now stands 400 to 480 blocks from the middle and 50 to the side of its road, on the best ground there, and is built like any other camp for that ground (LARGE, or MEDIUM on a hilltop or in old walls). The GATE size, the pale stone wall and the PALACE style are no longer used by any camp; the code is left in place. Each gate camp keeps its siege engine. Names, order and what Solo Leveling reads are unchanged.
