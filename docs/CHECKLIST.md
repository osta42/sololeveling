# Checklist before the first playthrough

Written 2026-12-21 on the owner's word: "create a final massive checklist of things to do and work thru them overnight, no quizzes needed". There are no quizzes now: each item is decided from the design docs and the owner's earlier answers, and **every choice is written down here** so the owner can change it. Installs ran overnight on the owner's yes ("Yes, install overnight"), each after its tests and with a backup.

Marks: `[x]` done, `[~]` partly done or left with a note, `[ ]` open.

## A. Finish what is in flight
- [x] **A1. Biome mods.** Oh The Biomes We've Gone **crashes world generation** with Terralith (a "feature order cycle" between BWG's Coconino Meadow and Sakura Grove, Terralith's Skylands and vanilla Windswept Savanna and Sunflower Plains). **Choice: BWG left out**; patching another mod's biome feature lists is fragile and would break on every BWG update. **Regions Unexplored goes in:** no crash, the Crown and Spire generate, it fills about 12% of the start ring (83 of 720 samples; 108 biome kinds there in all), and floating ground stays at the pack's normal level (8 of 275 sampled columns over a gap with RU, 4 without; all small overhangs, the worst in a Terralith highland in both runs). Run: `gradle --offline -PwithTerrain=ru runTerrainShotsClient`, compare `=base`.
- [x] **A2. Exploring book biomes:** six rare Terralith lands plus six from Regions Unexplored (Redwoods, Prismachasm, Bioshroom Caves, Wisteria Grove, Glistering Meadow, Alpha Grove), all optional; the book is now 135 quests.
- [x] **A3. Side books seen in a client:** all four load in the whole pack (run log, 11 chapters, 135 quests); the exploring page was redone after its look (raids open from the start, lands in two rows).
- [~] **A4. Client check in the whole pack:** grade tooltips show "[S] Sovereign-Grade", the grade line and bonuses in the grade's colour; the Refinery stands and glows (`docs/shots/quests/pack-*.png`). **The grade-coloured frame does not show**: S gets the purple rarity frame, E the grey-blue common one. Tried: one selector per frame; `^`/`%` (Iceberg's help text swaps them: in its code `%` is the name, `^` the tooltip text); priority 999 below the rarity frames (Legendary Tooltips takes the lowest number first); `-1` first in the pack's priorities. None changed it. Left as a known problem for a day session.
- [x] **A5. Flaky server test** "the refresh places the structure again": the test world is kept between runs, so the last run's outpost was already standing (2862 timber) and the count could not go up. The test now clears it first. 629/0 twice in a row.
- [x] **A6. Solo Leveling 2.33.1** built (server test 629/0 twice) and installed with the book and Regions Unexplored, 2026-12-21 03:11.
- [x] **A7. Whole-pack launch test** (`gradle --offline runPackShotsClient`, the owner's 227 mods plus Regions Unexplored): loads and plays with no crash, three runs. Errors in the log are other mods' noise (Inventory Particles naming 1.21.4 items, missing subtitles) except one of ours, the Spire tier-4 jewelry table, now fixed.

## B. Loose ends in HANDOFF
- [x] **B1. Party invites:** not merged. The owner had the invites branch deleted on 2026-12-17 (commit 5f4f0cb), so open join stays as built.
- [~] **B2. Weapon Art slot:** not seen yet. It needs a crafted Silent Gear weapon whose type has an Art (a sword: Crosscut); building one from code for a picture is not reliable. **First play:** craft any Silent Gear sword and look left of the skill bar.
- [x] **B3. Sealed gates:** `runGateShotsClient` rerun 2026-12-21: all four environments with their Lords, the entrance panel, and a real C gate opened alone with its tracker (rooms 0/3, time limit). The Barrow, empty in the first run's pictures, now builds (`docs/shots/gates/`).
- [x] **B4. Client test:** `runSelftestClient` 330/0 on 2.33.1 (after fixing my own Refinery check, which looked beside the hunter after moving them). No pause screen, the hunter rides.
- [x] **B5. Croptopia:** loads in the whole pack; its items are in the cooking book (frying pan, supreme pizza), all ids checked.

## C. The pack's remaining checklist sections
These were going to be one quiz each. Now each is an audit: find clashes and loose ends in that area of the pack, fix them with config or small code, and write down what was chosen.
- [x] **C1. Nether and End:** the locks catch vanilla portals and every other way in (Waystones teleports included, through the travel event). **Choice:** Deeper Dark's dimension under the Ancient Cities is now sealed below level 60 like the End (`deeperDarkLevel` in the server config). Incendium and Moog's Nether structures sit behind the Nether lock already. Two more dimensions load in the pack and stay open: Bloxy's Structures' adventure realm and Threateningly Mobs' distortion dimension; **watch in play** whether either is reached too early.
- [~] **C2. Enchanting:** read through, no code change. NeoEnchant, Enchantments Expansion, Universal Enchants (Sharpness on axes and the like) and Thunder Strike add flat damage on top of the System's Strength; nothing doubles the System's crit. **Watch in play:** whether high Sharpness from Universal Enchants plus Strength makes same-level fights too short. The balance sim does not model enchantments. **2026-12-25:** 75 duplicate, weak or broken enchantments taken out of circulation on the owner's list (2.70.0, installed 13:49, `docs/ENCHANTMENTS.md`); not yet seen in a game.
- [x] **C3. Skills:** covered by the balance sim (D1): every skill's damage per mana is where the 2.28.0 pass left it.
- [x] **C4. Dungeons:** 920 structures in the pack, 5 new since the catalogue; all 5 left as scenery (dragon roosts, Ivy's house, the Draconian nucleus, a barn). Reasons in docs/STRUCTURES.md.
- [~] **C5. Non-combat:** no change. Farming (Farmer's Delight, Croptopia, Farming for Blockheads) and storage give no levels or stats, so nothing skips the System's progression; the cooking side book now points at the meals worth eating.
- [x] **C6. Mounts:** inside the Crown's no-fly zone (1000 blocks) any flying mount, dragons included, drops its rider after 2 seconds in the air, with Slow Falling; horses keep their rider speed and damage guard. Nothing to change.
- [x] **C7. World:** covered by A1 (start ring, Crown, Spire with the final terrain mods).
- [~] **C8. Performance:** the whole pack loads and runs; my shot run uses a flat world, so its frame rates would mean little. The real measure is the lead's pack frame-rate run (Hollow Crown `runPackShotsClient` on `mc-1.21.1`, logs average and lowest frame rate at every view) with Regions Unexplored added, or a spark profile from the owner's first play.
- [x] **C9. Presentation:** title and loading screens are in System style since 2.14.0. **Choice:** the quest book keeps FTB Quests' own dark theme (it already sits well beside the System windows, see `docs/shots/quests/`); it is titled "Hunter's Handbook", with the main road under "The Hunter's Path" and the four side books under "Side Books".

## D. Balance
- [x] **D1.** Balance sim rerun on 2026-12-21 with the current build: the same as the 2.28.0 pass (only Fanfire's random spread moved, under 2%). Every target still holds: 3 to 5 hits for a same-level monster, 1 to 3 minutes for a same-level boss.
- [x] **D2.** Nothing to fix from the sim. The graded-gear bonuses are not in the sim (it uses vanilla diamond and netherite), so they add on top for players who find graded materials; watch that in play.

## E. Hand-over
- [x] **E1.** HANDOFF.md, QUESTS.md, GEAR.md and PROGRESS-LOG brought up to date; everything committed and pushed on `claude/gear-grades` for the lead session to merge.
- [x] **E2.** A morning summary for the owner: what was installed, what was left and why, what to look at first in the playthrough. Done in the session's closing report, relayed to the lead.

## F. Hollow Crown: mountains and meadow redesign (2026-12-21, branch `claude/crown-mountains-meadow-6a6a63`)
The owner asked for the Crown's mountains and meadow to be redesigned and gave no detail. Every line is a default the owner can strike or change; the full text of each is in `docs/HOLLOW_CROWN.md`, "Mountains and meadow redesign". Pictures: `docs/shots/hollow-crown/mm-before/` and `mm-after/`. Built as Hollow Crown 0.6.0, **not installed**; it needs a new world (old chunks keep the old shapes).
- [x] **Checks.** `:hollowcrown:build` passes; `runProofServer` seeds 1 and 2 identical inside the region, falls 1142 of 1142 water columns wet; the Cauldron's lava cannot run out; camps stand where they stood. Not run: Solo Leveling self-tests, the whole pack.
- [x] **F0. Reading.** "Mountains" = the whole range, all four regions. "Meadow" = the valley's open gold grass between the woods; the woods themselves are not redesigned.
- [x] **M1. Skyline with great peaks and saddles.** Placeholder names: the Fang (Frost, y 499, the Crown's highest point), the North and South Shoulder (West, y 467 and about 450), the Cauldron (Ember, a volcano with a lava lake in its crater), the Three Sisters (Verdant domes, to y 391). Names are placeholders until the owner picks from `docs/NAMES.md`.
- [x] **M2. Foothills** on the Greywaste side and on the valley side, clear of the four routes and every camp.
- [x] **M3. Ridges and gullies run down the slope** instead of even lumps.
- [x] **M4. Frost:** horns with hollow faces; the glacier keeps its basin.
- [x] **M5. Ember:** tableland steps of uneven height (45 to 105) with scalloped edges; the Cauldron over them.
- [x] **M6. Verdant:** terraces of uneven height (10 to 38) that come and go; the Pillars, a field of stone towers with green caps around -330, 905.
- [x] **M7. West:** two separate Shoulders, so the Royal Pass reads as a gate.
- [x] **M8. Rock palette for each region by height:** Frost dark at the foot to pale at the top; West pale "royal" diorite and calcite; Verdant dark wet rock; Ember unchanged.
- [x] **M9. Scree fans and alpine shelves** with turf and mountain flowers on Frost and the West.
- [x] **M10. Kept as they were:** the route corridors, camp positions, the glacier, Verdant's falls, Ember's small lava lakes.
- [x] **W1. Fewer, larger meadows:** water meadows by the rivers and lakes, open downs in the middle; about 40% of the valley is open.
- [x] **W2. Rolling ground:** swells of about 6 blocks and knolls up to about 19, in the meadows only.
- [x] **W3. Three small ponds** (-544, 112; 184, 584; 528, 240).
- [x] **W4. Own biome `hollow_crown:meadow`**, straw-gold grass `#E2C45E`.
- [x] **W5. Thick grass:** about three quarters of the ground.
- [x] **W6. Flower drifts, one colour leading each meadow** (red, blue, white, purple, gold), vanilla flowers only.
- [x] **W7. Landmarks:** lone old oaks on knolls, three rings of standing stones (208, -624; -464, -264; 600, 150), aspen copses, mossy slabs, fallen logs.
- [x] **W8. Feathered wood edge:** bushes and young trees step down into the grass.

## G. Hollow Crown redesign, round two: the owner's direction (2026-12-21 and 22)
The owner answered two quizzes and a form after seeing section F's result. Their answers override F where they differ; the full record, the pro-builder inspiration links and the proposal are in `docs/HOLLOW_CROWN.md`, "Redesign, round two". Built so far as Hollow Crown 0.7.0 (not installed): size C, winding routes, paths by zone, plain bridges, the green dense meadow, streams and reeds.
- [x] **Checks on 0.8.0 (2026-12-22):** `:hollowcrown:build` passes; proof seeds 1 and 2 identical at all 16 sites, falls 1203 of 1203 wet; five mountain streams, no dry column; Cauldron lava held in; 38 in-game pictures. Solo Leveling self-tests on this branch after 0.8.0: server 636 passed, 0 failed; client 332 passed, 0 failed (jobs, skills, camps logic included). Those runs do not load Hollow Crown, so camps standing on the new land are checked only by the offline camp check (none in water; two mid camps on uneven ground, as before); `runSpireClient` and the camp pictures are still to rerun.
- [x] **Checks on 0.7.0:** `:hollowcrown:build` passes; `runProofServer` seeds 1 and 2 identical at all 16 region sites, falls 1203 of 1203 water columns wet; no route runs into a lake; the Cauldron's lava is held in. Pictures in `docs/shots/hollow-crown/mm-round2/`. Not run: Solo Leveling self-tests (camps moved), the whole pack.
- [x] **G0. Recorded** the owner's words and picks; research done and written up with links.
- [x] **G1. Size: the owner picked C** (2026-12-22, "go with the wider valley and lower mountains"): highest peak y 300, range 550 deep, valley 950 wide. Built.
- [~] **G2. Form defaults:** peak y 300 and winding 7 of 10 are built as they stood (change `Terrain.WINDING` for more or less). **Owner 2026-12-23: "Yes, twelve" inner camps** (20 in the code today; see G8).
- [~] **G3. Claude's defaults awaiting the owner's word (table in `docs/HOLLOW_CROWN.md`): woods stay autumn, Cauldron stays smaller, Pillars dropped (`Terrain.PILLARS = true` restores them); owner still to answer:** do the autumn woods stay beside a green meadow; does the Cauldron stay (proposed: smaller); do Verdant's Pillars stay (proposed: dropped). **Owner 2026-12-23: "all green no more gold stuff", so the autumn woods turn green in the queued valley job.**
- [x] **G4. Meadow (built; ruins are G7):** lush green, density 9 of 10, wildflower patches, small streams, ponds with reeds and lilies, rolling ground; no lone giant trees. (Overrides W4, W6, W7.) **Owner 2026-12-23: no water in the valley any more; lakes, rivers, streams and ponds go in the queued valley job.**
- [~] **G5. Paths (built: winding, both surfaces, plain timber bridges; not yet: signposts, milestones, lanterns, side trails, lookouts):** all winding; a soft dirt trail in the meadow, a broken old stone road in the Greywaste and near the palace; bridges, signposts and milestones, lanterns or braziers, side trails to secrets, lookout points.
- [x] **G6. Mountains (0.8.0: size C, one alpine look with Ember and Verdant toned down, strata ledges, five mountain streams, overhang shelters, boulder fields; a second pass for summit ridges and scree is optional):** alpine in all four regions, regions toned down; streams and waterfalls, forested lower slopes, strata and mixed stone, caves and overhangs, boulder fields and scree; no alpine lakes, no ruins. (Overrides M1, M4 to M7.)
- [x] **Dropped by the owner 2026-12-23 ("landmarks scrap"; `docs/MEADOW_VALLEY_BRIEF.md`). G7. Meadow ruins:** standing stones and shrines, old farmsteads and wells, broken bridges, statues of the old kingdom, overgrown watchtowers; no fallen walls and arches.
- [~] **G8. Camps:** different layouts fitted to the land (overhang, riverbank, ruin, hilltop), different sizes; no stories. **Owner 2026-12-23: 12 inner camps, so 20 in all with the 8 edge camps.** Kept on each route: foot, mouth, gate. Dropped: waste (r 2200) and mid (r 1225). **Built 2026-12-24 on branch `outer-lands`: 20 camps, the 12 outside the valley each with its own design (`docs/overhaul/outer/camp-*.md`), quest and milestone at 20, camps saved by name. Not tested in the game. Needs a new world.**
- [ ] **G9. Phase two, the palace as a dark medieval castle:** much taller walls, uneven grounds, bosses on the way to the Spire. Proposal and five choices for the owner are in the design doc; nothing is built until they choose. Bosses original. **Owner's picks 2026-12-22:** three fights a run; bosses chosen from the pack's mods (list to propose); each falls once per hunter; the castle replaces the palace entirely; gate camps stay outside the gatehouses (default, not asked). This work is in the lead session. **2026-12-22: the owner replaced the plan with their own design, the Citadel (a Gothic medical castle on a crag; curtain wall switched off, files kept). Shell and furnished rooms are built on `castle-1` (Hollow Crown 0.11.0, Solo Leveling 2.36.0), seen in the plain test client; fights, loot, doors and the meadow upgrade are still to do. Choices: `docs/HOLLOW_CROWN.md`, "The Citadel".**

## H. Hollow Crown foliage pass (2026-12-23, branch `claude/crown-mountains-meadow-996490`, Hollow Crown 0.12.0)
The owner's words: "increase the foliage variety and density of the meadow and then have it line the path that leads up the the castle bridge with tall custom trees in and about the forests that are around the tower". No more was said, so every line is Claude's default, with the place to change it. Full text in `docs/HOLLOW_CROWN.md`, "Foliage pass". Pictures: `docs/shots/hollow-crown/foliage-before/` and `foliage-after/`. Not installed, not merged; needs a new world.
- [x] **H0. Reading.** "The meadow" = the castle's own meadow inside the old palace ring and the valley's open meadows, as one. "The path that leads up to the castle bridge" = the road from the south (the Verdant route's last stretch), the short road from the ring road to the causeway's foot, and the ground beside the causeway. "The tower" = the Citadel; "the forests around it" = the groves on its meadow and the valley's woods nearest to it.
- [x] **H1. One meadow.** The castle's meadow uses the valley meadow's planting (`Land.meadowPlant`) and the green meadow biome; it was autumn gold. To undo the colour: the first line of the meadow test in `Land.biome`.
- [x] **H2. Density:** a plant on about 96 turf blocks in 100 (`Land.meadowPlant`, the last `return 0`).
- [x] **H3. Seven flower families** (red, orange, blue, white, pink, purple, gold), one leading each drift, daisies through all, a tall kind over each (rose bush, peony, lilac, sunflower). New: pink and white tulips, peonies, rose bushes. Vanilla flowers only (`Land.flower`).
- [x] **H4. Pink petal carpets** round the pink and white drifts; single flowers through the grass between drifts.
- [x] **H5. Thickets** of hawthorn (new small flowering tree) and meadow bushes in loose clumps on open ground (`Flora.thicket`).
- [x] **H6. Willows** on the banks of the valley's water meadows (`Flora.grown`).
- [x] **H7. Flower borders** about nine blocks deep along the road from the south, from 480 blocks out to the causeway and along its foot; lighter borders on the castle's other roads (`Land.verge`, `CitadelFlora.verge`). Not on the other three routes outside the ring.
- [x] **H8. An avenue of cypresses** (new, 17 to 27 tall), a pair of one height every 13 or 14 blocks, from 436 blocks out to the causeway's foot (`Flora.avenue`, `CitadelFlora.avenue`). Cypress and not a broad tree, so the view of the castle down the road stays open.
- [x] **H9. Tall trees:** sentinel pine 32 to 47 tall, elder oak 24 to 32, snowless dark spruce 16 to 26 and dark fir 7 to 15 (`Trees.java`, the last block of the list). Dark conifers were chosen to suit the dark castle.
- [x] **H10. The castle's groves rebuilt from the tree library** in four layers, sentinels also singly round their edges (`CitadelFlora`). The groves stand where they stood (`Flora.castleWood`).
- [x] **H11. The valley's woods near the castle** (full within 440 blocks, none past 700) carry sentinels, elders, dark spruces and firs among the autumn trees (`Flora.castle`).
- [x] **H12. Kept:** no trees within about 34 blocks of the crag (the owner's "remove the trees at the base"); the crag's ledge spruces untouched; no tree on a road or the brook, no crown over the bridge, and the groves keep back from the avenue.
- [x] **H13. Off switch:** `CitadelFlora.ENABLED = false` returns the castle meadow to its first pass.

## I. The three overhauls (2026-12-23, branch `citadel-interiors`, Hollow Crown 0.13.0)
The owner: "divide the work amoung as many sessions using opus 5.6 as needed and complete everything". Every default taken for the owner stands on the page named, with the place to change it.
- [x] **I1. Citadel interior** (prompt: `docs/CITADEL_INTERIOR_BRIEF.md`): choices in `docs/overhaul/int-keep.md`, `int-west.md`, `int-east.md`, `int-grounds.md`.
- [x] **I2. Room enemies and loot:** choices in `docs/overhaul/enemies.md`.
- [x] **I3. Citadel exterior** (`docs/CITADEL_EXTERIOR_BRIEF.md`): choices in `docs/overhaul/ext-keep.md`, `ext-rock.md`, `ext-towers.md`, `ext-wings.md`.
- [x] **I4. Meadow and valley** (`docs/MEADOW_VALLEY_BRIEF.md`): all green, no water, no ring road; choices in `docs/overhaul/valley-land.md`, `valley-paths.md`. Finishes G5's signposts, milestones, lanterns, side trails and lookouts in the valley.
- [ ] **I5. An endgame dungeon** (owner, 2026-12-23: "SG expansion loot and endgame gear, not cheap loot", "extremely difficult"): Silent Gear Expansion materials of grade B to S and finished gear in every castle chest, a fixed climb of monster levels to 100 (`docs/GEAR.md`, last section), about 46 more chests, about 14 more guarded rooms. No spawner blocks: they would refill cleared rooms (builder's choice). Valley chests stay at ten.
- [ ] **I6. Harder monsters** (owner, 2026-12-23): one-hit stagger, a steep climb past level 50 with a jump every 25, a defence stat and the Guardbreaker enchantment (`docs/balance/README.md`, last section). Numbers are first guesses from the measuring run, to change once played.

## J. The descent: the pack's ending under the Citadel (owner, 2026-12-23)
Design and defaults: `docs/HOLLOW_CROWN.md`, "The descent". **J1, J2 and the way down of J4 built 2026-12-24 on the owner's word ("push the lift into playable form because i want to find it"), Hollow Crown 0.14.0 and Solo Leveling 2.39.0; not yet tested in a game.**
- [x] **J1. Lift opens on a cleared Citadel:** one clear by anyone opens it for the whole server (owner); move `CitadelFights` clears from the player to the world's save, keeping clears already earned; the vault's twelve stones light two by two as the bosses fall.
- [x] **J2. Basement and floor dial:** a new hall below the finished vault (which stays); right click on the dial opens the floor menu, in place of the dais.
- [x] **J3. Menu turned downward:** 20 floors, floor 1 at the top, 20 at the bottom, the floor 10 landing marked; Spire wording replaced once the descent has a name. **Built 2026-12-24 (Solo Leveling 2.40.0).**
- [x] **J4. The ride:** the shaft sliding past while the floor is built, down and back up; gate, chains, winding wheels, the wall dial's hand; arriving in the car, riding on or back up. **Built and ridden both ways in the whole pack 2026-12-24.** Left, optional: a dark screen in place of "Loading terrain"; a safe room on floor 10.
- [ ] **J5. Floors that suit the depth:** landscapes reordered, sunken versions of the open-sky ones.
- [x] **J6. 20 floors and the floor 10 boss (owner):** cut 40 floors to 20, take the Cataclysm bosses off the floors, build the Head Surgeon (look approved) and the Great Theatre (draft, waiting for the owner); rehome the four Silent Gear boss materials. **Built 2026-12-24: phases, arms that break, the theatre.**
- [x] **J7. The First Patient (the Sovereign),** the second custom boss (look approved), with the Buried Cathedral and the Void (drafts, waiting for the owner), on floor 20 (already planned as its own build). **Built 2026-12-24: three forms, the cathedral, the Void.**

- [x] **J8. The 18 floors between the bosses:** designed, built, fought and won, installed 2026-12-24 (`docs/floors/`; numbers in `docs/FLOOR-STATS.md`). Claude's picks throughout; the owner changes what they like after playing.

## K. The dark forest range (2026-12-23, branch `claude/dark-forest-range`, Hollow Crown 0.14.0)
The owner: "lets do a mountain overhaul. i dont want it insanely massive just having aesthetic mountains with a uniform dark forest theme with all custom foliage and stuff is more then enough". Choices R1 to R7, each with the place to change it, stand in `docs/overhaul/dark-range.md`. (Section J, the descent, is on branch `castle-1`.)
- [x] **K1. One range** in place of Frost, Ember, Verdant and West: lower, twelve broken peaks, low saddles, the four ways in kept.
- [x] **K2. Custom dark forest:** twelve new kinds of tree, stump, fallen trunk and bush; undergrowth and glades; dying forest into the ash; blended into the green valley.
- [x] **K3. Falls** in an open gully; everything else dry.
- [x] **K4. Camps** on the range in one dark timber and slate style.
- [ ] **K4b. Last test runs:** seed 2 on the final code, in-game pictures of the final ground, whole pack with shaders and frame rates.
- [ ] **K5. For the owner:** look at the pictures; keep or drop the falls (R3) and the little snow (R2); new shown names for the Frost, Ember and Verdant camps (R7); a yes to merge, and later to install with a new world.

## L. The outer lands (2026-12-23 and 24, branch `outer-lands`, Hollow Crown 0.15.0, Solo Leveling 2.38.0)
The owner: "fix anythign you dont like about the prompt WITHOUT losing design detail then divide tasks into sessions as needed ... then merge it all and THEN test and bug fix". Spec: `docs/overhaul/OUTER_LANDS_SPEC.md`. Each part's choices, each with the place to change it, stand on its page in `docs/overhaul/outer/`.
- [x] **L1. The Greywaste's land:** six kinds of land, ground, dead plants, four roads with signs.
- [x] **L2. Places:** four landmarks, ten ruins, five ways down, three rifts, small finds, chests, guards and a wandering boss.
- [x] **L3. The air:** haze, ash fall, storms, clear spells.
- [x] **L4. Fog wall:** new face, new opening, the storm inside, sound. Its rules are unchanged.
- [x] **L5. Twelve outer camps** (see G8).
- [x] **L6. Merged:** 21 branches and the dark forest range, in one tree that compiles.
- [ ] **L7. The test round:** `docs/overhaul/outer/TESTS.md`. Sections 1 and 2 passed, the 20-camp trial and the ash blocks included; whole-pack run with 21 pictures passed (2026-12-24). Section 3 and the pack's own monsters: run 2026-12-24, faults fixed. Open: section 5, for a person. No frame-rate checks (owner).
- [ ] **L8. For the owner:** look at it; a yes to install (quest folder and new world with it). Merged into `mc-1.21.1` 2026-12-24.

## N. From the owner's play of the Citadel (2026-12-23 and 24)
- [x] **N1. Bosses stronger than their guards:** the six hold at least 12,000 to 16,000 health and hit for at least 90 (`docs/GEAR.md`, last section).
- [x] **N2. No stat points spent means the weapon's own damage, at any level** (owner).
- [x] **N3. Boss bars for bosses,** none for ordinary monsters. One bar per boss (owner, 2026-12-25; 2.69.1, built, test T26).
- [x] **N4. Modded ingots the shape of the game's own** (Silent Gear Expansion 2.5.3).
- [x] **N5. Tested in a game and installed** (2026-12-24 08:08), without the redrawn ingots, installed at 12:16 on the owner's yes. The boss damage limits were raised to 130 later that day, then to 500 (see `docs/PROGRESS-LOG.md`).

## O. After the descent (owner, 2026-12-24)
- [x] **O1. Whole-pack quality check in a session of its own,** once all 18 floors are merged and tested: settings, bugs, smoothness (`docs/QC-WHOLE-PACK.md`). Done 2026-12-24: `docs/QC-REPORT.md`; its last tests are T3 and T9 to T11 in the queue. Floors 11 and 15 need 10 chunks: see O6.
- [ ] **O2. The Citadel worth exploring** (owner, 2026-12-24: "make the citadel loot stronger and add more chests, some with weaker loot some with stronger loot. exploring it isnt very rewrading"). Built: 65 more chests (158), of them 26 small stashes and 14 hidden hoards; every kind of chest raised. Hollow Crown 0.17.0, Solo Leveling 2.43.0. Numbers: `docs/GEAR.md`; places: `docs/overhaul/enemies.md`. Chosen by the builder, easy to change: the line that counts the hoards found; old castles get the new chests too. Open: the owner's yes to install.
- [ ] **O3. The lift's loot** (owner, 2026-12-24: "yes better floor rewards"). Built as Solo Leveling 2.44.0: a chest for every hunter on all 18 ordinary floors, better every five floors; both floor bosses pay more than Maledictus; a replay about a quarter; an unopened chest's loot comes along. Numbers and choices, all the builder's: end of `docs/GEAR.md`. Open: tests T5 to T7 on the testing PC, then the owner's yes to install.
- [ ] **O4. No trees through the fog wall under shader packs** (owner, 2026-12-24: "Hide them"). Built as Hollow Crown 0.17.1: the wall now stands in the depth picture the packs work from. Look without a pack, soft top and ends, and the nine-second opening are meant to be unchanged. Details: `docs/overhaul/outer/fog-wall.md`. Open: test T8, then the owner's yes to install.
- [ ] **O5. Small faults from test T4** (all 18 floors won on 2.42.1): floor 14 leaves a hunter who stands still up to 102 seconds in an empty court without a word where to go (floor 18 does say it); the "SKILL ACQUIRED" box covers the right end of the descent's tracker.
- [ ] **O6. Floors 11 and 15 see farther by themselves** (owner, 2026-12-24: "Yes, just those"; the pack stays at 8 chunks). Built as Solo Leveling 2.45.0: 10 chunks while a hunter stands on them (`FloorPlan.sight`, `client/FarSight`). The saved setting is never touched; a server's own limit still holds, so a server needs `view-distance` 10 or more. Open: test T12, then the owner's yes to install.
- [ ] **O7. Reward Boxes grow with the hunter's level** (owner, 2026-12-24: "reward boxes are terrible past the first day of playing so make them scale with teh player level"; "puish the loot box cvhange im sure its fine"). Built as Solo Leveling 2.46.0, seven steps by rank and level 100: end of `docs/GEAR.md`. Pushed; not installed.
- [ ] **O8. The Citadel's bosses against its own mobs** (owner, 2026-12-24: "the mobs inside the castle end up stronger then the bridge bosses and then the stats of the library boss were terrible"). Read from the mods' code 2026-12-24, not measured in a game: every Legendary Monsters creature hits for fixed numbers and never reads its attack stat, so the least blow of 90 (`BOSS_BLOW`) does nothing for the Apostle (knife 14, dagger 4, the dagger past armour), the Paladin (9 to 20) or the Abomination (10 to 21). The mutants, the crab and the draugr do get stronger with level, and a room's monsters have up to 11,980 health at level 100 against 12,000 for the first bosses. **Built as Solo Leveling 2.47.1** on the owner's word: bosses 21,000 to 25,000 health and 150 to 180 attack, the three fixed, and at least 50 a blow from every castle and descent monster (last section of `docs/GEAR.md`). Open: tests T6 and T13.
- [ ] **O9. The descent matches the game's progress** (owner, 2026-12-24: "next step is tuining all the descent mobs and bosses to match with the game progression"). Built as Solo Leveling 2.48.0: floors and Citadel rise with a stronger hunter, bosses 36,000 and 50,000 health, elites 16,000 and 30,000, monsters' least blow 50 to 74 by floor. End of `docs/GEAR.md`. Open: tests T6 and T14, then the owner's play.
- [ ] **O10. Stronger stats** (owner, 2026-12-24: "improve the effectiveness of the stat upgrades so players can get tons of HP too", "upscale the other stats too", "60 ranks should give 300 percent at max", "lets remove the player swiftness"). Built as Solo Leveling 2.50.0: Vitality 150 health when full and healing out of a fight; Strength, Intelligence and Perception +300% damage at 60 bought ranks (gear ranks 1.2% each); no walking speed from Agility. The jobs' own +5% and +10% speed stay. Table in `DESIGN.md`. Open: tests T6 and T14, then the owner's play.
- [ ] **O11. Floor 1 marginally stronger than the castle, rank for rank** (owner, 2026-12-24: "make the floor 1s marginally stronger then a citadel mob of simialr rank"). Built as Solo Leveling 2.51.0: about 6 to 9% more health and 3 to 10% more damage than the castle's match, climbing each floor. End of `docs/GEAR.md`. Open: tests T6 and T14, then the owner's play.
- [ ] **O12. Stats to 100, all five full by level 120** (owner, 2026-12-24). Built as Solo Leveling 2.52.0: more points a level, 450 points a stat, spent points refunded once. `DESIGN.md`, "Stats". Open: test T6, then the owner's play.
- [ ] **O13. Every boss scales like the mobs** (owner, 2026-12-24: "Make all bosses scale like mobs too"). Built as Solo Leveling 2.52.0, end of `docs/GEAR.md`. Open: tests T6, T13 and T14; watch whether gate bosses at level 75 to 100 now take too long.
- [ ] **O14. The Head Surgeon and First Patient stronger than Maledictus at every level** (owner, 2026-12-24). Built as Solo Leveling 2.53.0, end of `docs/GEAR.md`. Open: tests T6 and T14.
- [ ] **O15. Damage limit 1,250, the descent's bosses too** (owner, 2026-12-24). Built as Solo Leveling 2.54.0 and in `pack/config`; Legendary Monsters allows only 1,000. The owner's own pack still has 500 until the next install. Open: test T3 at the new limits, T7, T14.
- [ ] **O16. Work pays like fighting, 100 ores a level; refining to S** (owner, 2026-12-24). Built as Solo Leveling 2.56.0, end of `DESIGN.md` and of `docs/GEAR.md`. Open: test T6, then the owner's play. Offered, not decided: half instead of a quarter for replayed floors, more stat points from daily quests and trials.

## P. One big update (owner, 2026-12-24)
The owner: "I think that the descent and citadel for the timing being can be called complete, I now need to match the player with the citadel", and "Let them run but once the test queue is done we should make one big coherent update".

- **The Citadel and the descent are locked:** only faults the tests find are mended; no new numbers, rooms or loot.
- **The list is closed** (owner, 2026-12-24: "Okay now I think the \"player\" update is complete"): P1 to P9, and P10 to P15 and P17 added by the owner the same night; nothing more goes in but mended faults.
- **No install before the test queue is done.** Then the player's side is matched to the Citadel, tested, and everything goes in as one update, on the owner's yes.
- **No new code is pushed while the queue runs,** so the testing PC stays on 2.56.0.
- [ ] **P1. Armour against the Citadel and the descent** (owner, 2026-12-24: "Let's do that"). Built as Solo Leveling 2.57.0 on `claude/player-update`, end of `docs/GEAR.md`. Compiled only.

- [ ] **P2. Stat points from daily quests and trials grow with the level** (owner, 2026-12-24: "Yes, scale daily quests and trials like that"). Built as Solo Leveling 2.58.0 on `claude/player-update`; `DESIGN.md`, stat points. Compiled only.

- [ ] **P3. Stats without a cap, half as strong past 100** (owner, 2026-12-24: "Add to list"). Built as Solo Leveling 2.59.0 on `claude/player-update`; `DESIGN.md`, stat points. Compiled only.
- [ ] **P4. Doubts about the player's side** (asked for by the owner). (1) The limit of 1,250 a second on Ignis, Maledictus and the descent's two bosses: worked out for swings without a pause, A gear passes it at level 100 (about 1,600 a second), so against those four better gear and Strength past 100 change nothing, while their health keeps growing. Kept at 1,250 a second by the owner (P6). (2) Mining from level 1: 10,000 ores are level 100, settled by P5: monsters no longer follow the hunter. (3) Only melee was worked out against the Citadel, not magic or bows. (4) Nothing since 2.42.1 has been played by the owner.

- [ ] **P5. Monsters follow the map's regions, hunters start 30,000 blocks out** (owner, 2026-12-24). Built as Solo Leveling 2.60.0, end of `DESIGN.md`. Compiled only.
- [ ] **P6. No limit on a blow, 1,250 a second kept** (owner, 2026-12-24). Built as Solo Leveling 2.60.0 and in `pack/config`, end of `docs/GEAR.md`. Compiled only.
- Seen on the testing PC (T3 on 2.56.0, 17:21): Ignis loses health to only 33 to 49 of 100 blows and goes long stretches without any loss, so 1,250 instead of 500 did not make Ignis die sooner (blows of 400: 94 s, then 99 s). Every blow counts on Maledictus (33 s). The cause is not looked into; the limit is not it at that blow.
- [ ] **P8. Dungeons 15% more common** (owner, 2026-12-24: "increase dungeon generation rates by 15 percent"). `pack/config/sparsestructures.json5`, made by `tools/DungeonRate.java`: every placement in the pack that is mostly dungeons (by `raids.json`) stands closer together, 134 of them, together x1.15 (single ones x1.11 to x1.19, whole chunks). Villages and small ruins stay. Not raised: strongholds (rings), mineshafts (they stand on a grid too fine for 15%), a few dungeons in sets that are mostly houses. Only new chunks change. Not tried in the game.
- [ ] **P9. Sealed gates 15% more common** (owner, 2026-12-24: "And make sealed gates more common too"; the 15% is taken from P8). Built as Solo Leveling 2.61.0: one roll in 415, 540, 720, 930, 1,190 and 1,555 new chunks for E to S (500 to 1,800 before). Cutting the odds by 15% alone gives only 11 to 14% more, since gates keep 160 blocks apart; these are worked out with that. Timed gates that come to a hunter are as they were. Compiled only.
- [ ] **P10. The End is level 50 and an enderman farm works as in the plain game** (owner, 2026-12-24). Built as Solo Leveling 2.62.0, end of `DESIGN.md`. Compiled only.
- [ ] **P11. Silent Gear Expansion trimmed** (owner, 2026-12-24: "I think we need to trim the content down, I like the new gears but I don't really like the bosses"). Silent Gear Expansion 2.6.0 (`osta42/sgexpansion`, branch `trim-content`) and Solo Leveling 2.63.0, end of `docs/GEAR.md`. Compiled only.
- [ ] **P12. The Mage's skills count staff power** (owner, 2026-12-24: "Yes, make the mage skills count staff power"). Solo Leveling 2.64.0 and Silent Gear Expansion 2.6.1: Arcane Lance +0.8 and Rimebind +0.3 of it, `docs/SKILLS.md`. Compiled only.
- [ ] **P13. Skills and magic beat clicking, and a job keeps to its style** (owner, 2026-12-24: "Let's go with your ideas ... pretty overpowered ... glass cannon"; "I want the other two to be fun as well"). Solo Leveling 2.65.0, top of `docs/SKILLS.md`. Compiled only.
- [ ] **P14. A Job Change Rune** (owner, 2026-12-24: "We can make a job change rune"). Solo Leveling 2.66.0, top of `docs/SKILLS.md`. Compiled only.
- [ ] **P15. New storyline, quest book and names** (owner, 2026-12-24: "completely overhaul the quest book and storyline ... guiding/well encouraged but not MANDATORY"; "Hallow crown don't fit"; "a regular forever world after the ending"). Solo Leveling 2.67.0 and Hollow Crown 0.18.0 (shown as Kingswake), `docs/STORY.md`. The whole `pack/config/ftbquests/quests` folder has to be replaced, `dragons.snbt` is gone. To look at in the game: the book opens with no missing icons, text and lines read well, a finished page pays its share.
- [ ] **P16. Bosses no longer roll Regenerating** (found by T9: 315 health a second on Ignis). They get another affix. Solo Leveling 2.67.0.
- [ ] **P17. Almost no told story: the bell, the valley, the Citadel's bells** (owner, 2026-12-24: "I do also like the idea of just having almost no story"; "lets do it buyild it all and then qeuee it"). Solo Leveling 2.68.0, Hollow Crown 0.19.0, numbers in `docs/STORY.md`. The king's bell is heard and stops at the end; the Stillvale flowers after the ending; a bell by each fallen boss of the Citadel calls it back; the lines per land and floor are gone and the book's story is one short line at most. Compiled only; queued as T15 and T16.
- [ ] **P18. Floors 2, 12, 13 and 19 seen to their far end** (found by T10; owner, 2026-12-24: "make those four floors raise the view distance too lets fix those little things"): 12, 10, 10 and 12 chunks by themselves, like 11 and 15. Solo Leveling 2.68.0; queued as T17.
- [ ] **P19. The fog wall under Bliss** (found by T8; "those little things"). **T19: far better, but the gap's edges are dotted while it opens; still to mend.** Soft sides and top, no holes, no jump while it opens; `docs/overhaul/outer/fog-wall.md`. Other packs unchanged. Hollow Crown 0.19.1; compiled, seen only in the preview; queued as T19.
- [ ] **P20. Voidstone and Ember Vein as rare as Stormite, ancient debris twice as common** (owner, 2026-12-25). Silent Gear Expansion 2.6.2, end of `docs/GEAR.md`. Installed 2026-12-25 13:51 on the owner's yes; not run in a game.
- [ ] **P7. The last test, on this branch once it is in `claude/floor-plans`:** both self-tests (expect 813 on the server, 335 on the client); in the whole pack a blow of 3,000 on each of the six bosses of P6 lands whole and a minute of blows takes about 1,250 a second (the mini-boss mixin must be in the log without an error); a new world starts 30,000 to 30,200 blocks out; monsters near a level 100 hunter there are level 1 to 7. Of P8: the pack starts with the new file without an error and `/locate` finds dungeons. Of P10, in the whole pack: over ten minutes on a platform in `minecraft:the_end` and one in `minecraft:end_barrens` only endermen and dragons spawn, as many as with the plain game's settings; dropped 43 blocks they live and die to one blow; green XP drops every time. Of P11: Silent Gear Expansion's own self-tests (0 failed), both mods in the whole pack without an error, and Scylla, the Ender Guardian, Ignis, the Leviathan and Maledictus each drop their essence or core. Of P12: Arcane Lance does more with a wizard's staff than bare-handed, and with a Silent Gear staff too. Of P13: damage a second of a sword, a shortbow, a longbow, Fire Blast, Fire Wall and a Silent Gear staff on the same dummy, each with its own job and with another; the job page's new line fits. **T18 found two faults, mended in 2.68.4 (T23):** the Possessed Paladin took 21 a blow at most, halved for quick blows, because he, the Cloud Golem and the Obliterator are another class than the mini-bosses: all three now take a blow whole, 1,250 a second at most. And Behenders and mutant endermen spawned in the End as "large" creatures: now only endermen and Saint's Dragons spawn in the open there, and in the End's added lands the plain game's own monsters. Nulljaws (a third of the spawns in `end_barrens`) count as monsters and never leave on their own, so they would in time have filled the room for monsters and stopped a farm: no more than four wild ones for each player in the End, and none is lost to a tamer (`EndSpawns.DRAGONS`, a default the owner can change).

**Everything in the update** (owner: "all features now will be listed into one big update the finalize the player"). In the pack today: Solo Leveling 2.42.1, Hollow Crown 0.16.1.

| Part | What | Where |
|---|---|---|
| The hunter | Stats to 100, all five full by level 120, much more health and damage, no walking speed, health back while fed | O10, O12 |
| | Armour stops at most 70, 80 or 90% of a Citadel or descent blow | P1 |
| | Daily quests give a third of a level's stat points, trials a whole level's | P2 |
| | Stats without a cap, half as strong past 100 | P3 |
| | Monsters follow the map, the start is 30,000 blocks out | P5 |
| | Dungeons and sealed gates 15% more common | P8, P9 |
| | The End at level 50, enderman farms work, no small modded mobs there | P10 |
| | Silent Gear Expansion without its five bosses and 39 filler materials; all gear stays | P11 |
| | Arcane Lance and Rimebind grow with the staff in hand | P12 |
| | Damage skills worth 3 to 9 sword hits, Mage a glass cannon, Ranger stronger, 40% outside the job's style | P13 |
| | A Job Change Rune: another job by its trial | P14 |
| Story | New storyline, quest book of 209 optional pages, Kingswake and new names for every land, road and camp | P15 |
| | Bosses never heal by the Regenerating affix | P16 |
| | A bell that grows louder and stops at the end, a valley that flowers, Citadel bosses called back by their bells, hardly any story text | P17 |
| | The far ends of floors 2, 12, 13 and 19 no longer missing | P18 |
| Farming | 100 ores a level, all work pays at any level, limits for farming, smelting and the rest | O16 |
| | Refining to A and S; Reward Boxes that grow with the hunter | O16, O7 |
| The Citadel (locked) | Bosses 21,000 to 25,000 health, least blow 50, 158 chests, 1,250 damage a second and no limit on a blow | O2, O8, O13, O15 |
| The descent (locked) | Floors that follow the hunter, a chest a floor, bosses above Maledictus, floors 11 and 15 see farther, the fog wall | O3, O4, O6, O9, O11, O14 |

Waits on the owner's word: the install. For later, not in this update: half pay for replayed floors, a name for the descent, floor 14's missing hint, floors 9 and 14 dark with shaders (O5).

**Order (changed by the owner, 2026-12-24: "Yes, test the newest"):** the rest of the 2.56.0 queue is skipped; this branch is in `claude/floor-plans` and gets one round, T15 to T20; the owner says yes; one install with a backup, both mods and `pack/config` together.

**Owner's three main issues (2026-12-25):**
- [ ] **O17. The lift takes the whole party.** Built as 2.75.0, `docs/HOLLOW_CROWN.md`, "The lift and the party". Not installed, not played.
- [ ] **O18. Harder and more varied mobs, better movement, throwing, targets for the whole party.** Plan in `docs/MOB-OVERHAUL.md`. Being built as 2.76.0 on the owner's word (2026-12-25), merged on their yes (2026-12-26); compiled only, not tested, not installed. Twice the health for everything (owner, 2026-12-26).
