# Quality check report (Fable, started 2026-12-21)

The full check asked for in `docs/FABLE-QC-PROMPT.md`. One line per finding. Severity: **crash**, **broken**, **ugly**,
**inconsistent**, **balance**, **nit**. "Fixed" means seen working after the fix; "changed, not yet seen" means the
change is in but its picture or test is still owed. Work is on branch `fable-qc`.

## Order of work (worst risk first)
1. Baseline: both self-tests, so later failures are mine.
2. **G** the owner's real play log, **F** quest book ids, **H** words: read-only audits, cheap and likely to hold real faults.
3. **A** every System screen (client self-test pictures at scale 2 and 3, then scale 4 and 2560x1440).
4. **B / C** Hollow Crown, the 28 camps, the Spire and gates: fresh pictures, since many in `docs/shots` are old.
5. **D / E** combat feel, graded gear in the balance run, Silent Gear Expansion, Saint's Dragons, Arcane Glow.
6. **J** performance: baseline, profile, one-at-a-time costs, then a target by quiz.
7. **I** docs brought in line; summary for the owner.

## What changed since the prompt was written
- The owner has now played (first play 2026-12-21, about 12:20 to 12:40). Jacaranda and Spatial GUI were removed at
  12:44 on the owner's word, so the Jacaranda items in the prompt (section 6, J3) no longer apply.
- Solo Leveling 2.34.0 and Silent Gear Expansion 2.5.2 were installed at 14:30.

## Baseline
| Check | Result |
|---|---|
| `runSelftestServer` on `mc-1.21.1` at 3a958fd (2.34.0) | 633 passed, 0 failed |
| `runSelftestClient -PwithTooltips -PwithJei -PwithPuffish` | 329 passed, **3 failed**: the stat-point checks still expected the costs from before 2.34.0. Test brought in line: 332 passed, 0 failed |
| PC | RTX 3060, i5-11400F (6 cores, 12 threads), 32 GB, 1920x1080 |

## Findings

### A. System UI
| # | Severity | Where | What | State |
|---|---|---|---|---|
| A1 | broken | `resourcepacks/names/assets/legendarytooltips/frame_definitions.json` | Grade-coloured tooltip frames never show (CHECKLIST A4). Cause found: the `[S] ` tag is written into tooltip line 0 by Silent Gear Expansion's tooltip event. Iceberg's `%` selector reads the item's real name (no tag) and its `^` selector skips line 0, so neither can ever see the tag. The grade line that follows (`Grade S` on materials, `System tier S` on gear) is in the text `^` does read. | Selectors changed to `^Grade X` and `^System tier X`. **Changed, not yet seen**: needs the whole-pack run. |

### B. Hollow Crown, built world
| # | Severity | Where | What | State |
|---|---|---|---|---|
| B1 | nit | `docs/shots/hollow-crown/hc-camps-pass-mouth.jpg` | The view sits inside a tree's leaves; the camp can't be judged from it. | Retake from a clear spot. |
| B2 | nit | `docs/shots/hollow-crown/hc-far-*`, `hc-mtn-*`, `hc-valley-*`, `hc-great-lake`, `hc-river`, `falls-*` | These pictures are from before the foliage and environment work (bare grey ranges, one tree kind). `hc-valley-from-south.png` is taken above the clouds. They no longer show what is built. | Retake all in the current build. |
| B3 | ugly | Greywaste, every waste and edge camp picture | The rolling added on 2026-12-21 is built from one-block steps, each traced by a line of darker blocks, so from any height the plain reads as a contour map; the camp rises are stacked plates. It is no longer a table, but it does not yet read as ash dunes. | Owner's call (art direction): quiz with pictures once fresh ones are taken. |
| B4 | ugly | Range seen from the Greywaste (`hc-camps-ember-edge`, `-ember-waste`, `-frost-waste`) | From the waste the range's outer face is a sheer flat-topped wall with vertical streaks. May be partly the render distance cutting the peaks. | Check in fresh pictures at a longer view distance before judging. |
| B5 | nit | Palace-gate camps (`hc-camps-*-gate`) | Path patches around the gate camps are scattered specks that don't form a road. | Look closer in a fresh picture. |


### A, continued: the 83 pictures from `runSelftestClient`, each looked at
Scale 2 is clean almost everywhere; nearly every fault is at GUI scale 3, where panels, trackers, cards, toasts and chat
compete for 533 GUI pixels of width. Finished as they are: title screen, Status at scale 2, job trial page, mastery,
boss ladder and guide layouts, quest offer card, camp tracker, Spire menu at scale 2, pause/options/world list, chest
panel, JEI skin, item tooltips, all skill and level-up effects, Spire exterior.
| # | Severity | Where | What | State |
|---|---|---|---|---|
| A2 | broken | `SystemHud.render`, `CombatHud.render` | **The HUD drew under every open window**: trackers, party frames, result cards, the level box, skill bar and System boxes showed through the Status, Raids, Camp and Spire panels at scale 3 and collided with JEI's page header in containers (about 25 of the 83 pictures). | **Fixed** (2.34.2): while a window other than chat is open the HUD layers wait; a System box that was showing keeps its remaining time. **Seen** in the fresh pictures (Status, Raids, Spire menu, chest): only fading chat lines still show behind a panel. |
| A3 | broken | `SystemHud.effectRows` | A harmful effect alone put the level box on top of its icon (Minecraft always draws harmful effects on the second row). | **Fixed, seen** (`sl-vitals-effects-scale2`, `sl-vitals-mount-scale3`). |
| A4 | broken | `Vitals` | The bottom chat line was drawn over the DEF bar at scale 3 when a third row of bars shows. | **Fixed, seen** (`sl-vitals-scale3`). The raised chat line now shares its row with Minecraft's "Press Left Shift to Dismount" line while mounted, as it already did at scale 2: open nit. |
| A5 | broken | `CombatFx` | Damage numbers piled on each other and on the nameplate: the sideways drift ran along the world's x axis, so seen from east or west every number rose in one column. | **Improved, not finished**: numbers now start at chest height and fan left and right as the camera sees it, clear of the nameplate; in `sl-fx-combat` (a burst of four hits on a small, distant mob) they still touch each other and the STAGGER flash. Open: space bursts by time. |
| A6 | broken | `RaidMarks` chat line | Raw "(the_nether)" in the raid-found line. | **Fixed, seen**. |
| A7 | broken | `SystemHud.label` | The "+20% XP" label ran into a boss bar's right end at scale 3. | **Fixed**: steps down under the level box, as it already did for System boxes. **Seen** (`sl-hud-combat-scale3`). |
| A8 | ugly | `Ceremony` | The big rank letter looked damaged: its drop shadow, scaled up, showed as dark blocks. | **Fixed**: drawn without the shadow. **Seen** (`sl-fx-rankup`). |
| A9 | ugly | `CampMapView` | The map's "N" was struck through by the outer ring and a camp marker. | **Fixed**: on a small dark plate. **Seen**. |
| A10 | ugly | `Vitals` | Gold "+8" absorption figure on the gold absorption strip. | **Fixed, seen**. |
| A11 | inconsistent | `StatusScreen` MP row | Could read "630 / 424" for a moment after a job change. | **Fixed**: shown value never exceeds the maximum. |
| A12 | inconsistent | chat prefix | "[SYSTEM]" in two keys, "[System]" in 71. | **Fixed**. |
| A13 | ugly | toasts | A long System box (over about 330 GUI px of text) spreads across the left trackers at scale 3. | **Fixed** (2.34.3): text wider than 280 GUI px wraps to a second row and the box grows downward. **Seen** in `sl-toast-long-scale3.png`; the client test checks the width. |
| A14 | ugly | recoloured vanilla screens | Leftovers: stone background and a stray pixel in the advancements and skill-tree windows, grey JEI arrows, green recipe-book button, dark empty flame and arrow in the furnace, white-on-black widget tooltips, yellow vanilla toast titles; vanilla toasts cover the level box. | Open: texture work. |
| A15 | ugly | Job, Job pick, Work pages; Spire detail column on cleared floors | The lower third of the panel is empty. | Owner's call what goes there. |
| A16 | nit | Status pages | Row cards 10 px wider than rules and buttons (Party, Job pick); REWARD row 5 px over (fixed in 2.34.6, seen); "MAX" off the cost column; passive bars read oddly beside "2 / 3"; tab names differ from page titles (ARMS/WEAPON MASTERY; QUEST and STATS were made QUESTS and STATUS in 2.34.6); list rows cut mid-glyph when scrolled; skill-bar key labels dim on grass; 3-digit cooldowns fill the slot. | Open. |
| A17 | nit | test pictures | `sl-page-skills-top-scale2` is taken mid-unfold; `sl-ui-inventory-scale3` shows the creative inventory, so the survival inventory has no picture; skill-tree tab icons show missing textures only because the test runs without the skill-tree mod's art. | Open: test changes. |

### D. Combat, skills and feel
| # | Severity | Where | What | State |
|---|---|---|---|---|
| D1 | inconsistent | `client/StatusScreen.java:723` | Blood Oath's row reads "0 MP" though it costs 20% of current health. | **Fixed** (2.34.2): the row reads "20% of your health". |
| D2 | inconsistent | lang 612 `job.solo_leveling.mage.desc` | Leaves out the Mage's +10% spell power (`Jobs.java:36`). | **Fixed** (2.34.2). |

### F. The quest book
Audit of all 135 quests against the pack's jars and our code: every item, entity, biome and advancement id exists; no
cycles, no duplicate ids, no overlapping icons. The faults are in what the quests wait for.
| # | Severity | Where | What | State |
|---|---|---|---|---|
| F1 | broken | `Milestones.java` `skill_learned`; quest "A Skill of Your Own" | Waited for a boss Skill Scroll (`Skills.learned`), so the first chapter stopped at its fifth quest until a raid boss dropped one, locking "Getting Stronger" and "D-Rank Hunter". | **Fixed** in 82b2958: any usable skill counts (Quickstep at level 5). Test added. |
| F2 | broken | `Milestones.java` `camps_3/10/28`; "Holding the Road", "Warden of the Roads", "Every Fire Lit" | Read `camps.secured`, which nothing writes. | **Fixed**: 82b2958 read `guide.camps`; 2.34.2 adds the lifetime count `camps.secured` the design named, so a guide reset no longer takes the camps back. |
| F3 | broken | `raids.json`; "Scale and Fang" (drakes), "The Old Woods" (forest), and so "Seasoned Raider" | No raid in the pack has the drakes or forest family (beasts 46, undead 42, flame 10, void 8, frost 3, constructs 1). | **Owner's pick (2026-12-21): sort existing raids into the two families.** Done in 2.34.3 (`raids.json` only): drakes = Dragon Arena, Flame Palace, Ice Palace, Skeletosaurus Nest, Dracoscorpius Nest; forest = 16 woodland, jungle and overgrown sites that had no family (Woodland Keep, Overgrown Outpost, Jungle Settlement, the two forest Dark Towers, Observation Tower, Jungle Tree House, Witch Hut, Mossy Temple, Umvuthana Grove, Jungle Tower, Jungle Ruins, Jungle Monument, Flower Forest Pyramid, Taiga Ruin, Forest Palace). Server self-test 635/0. Built, **not installed**. |
| F4 | broken | installed book | FTB Quests 2101 keeps all text in `lang/en_us.snbt` and migrates inline titles on first load, but it has no migration for reward titles and wipes the book title (read from its `BaseQuestFile`). So the installed book has no title and its 14 XP rewards have none: 15 keys missing. | **Fixed in the repo**: `pack/config/ftbquests/quests/lang/en_us.snbt` now ships in FTB's own format with all 305 keys (book title, 14 reward titles, the corrected text). Loaded in the whole-pack test (135 quests, no errors; FTB's own rewrite keeps the title and reward keys) and **installed 2026-12-21 16:02**. Not yet looked at on screen. |
| F5 | balance | `cooking.snbt:108` "A Feast" | 3,000 XP and a Reward Box for a day-one meal: six times the first chapter's reward, about nine levels for a new hunter. | **Owner's pick (2026-12-21): 500 XP and the Reward Box.** Changed in the book and installed. |
| F6 | balance | Dragonlord armour set | Pays in both Dragons and Dragonkind (30,000 XP in all). | **Owner's pick (2026-12-21): pay once.** The Dragonkind quest keeps its 10,000 XP; the copy in the Dragons chapter keeps its Reward Boxes and vials and loses its 20,000 XP. In the repo's book, **not installed**. |
| F7 | inconsistent | quest text | Wrong facts: "learn one" (skills unlock by level), "You can respec later" (operator command only), "rank follows your level" (ranks need a trial), "tougher the further from spawn" (it is toward the centre), "boss raid" for any raid, Comfort and Nourishment described wrongly, general cooking titles on one exact item, "Wear the full set" (having it is enough), endgame bosses give no hint they are summoned with sigils. | **Fixed** in the nine chapter files (text only; ids, tasks, rewards and links untouched, checked by diff). Comfort and Nourishment now say what Farmer's Delight 1.3.4 does; the five sigil bosses say how they are called; "Boss Raids" is "Raids"; the rank quests name the trial. One thing left: in Dragonkind, Dragonheart Alloy sits before Worldroot though its recipe needs Worldroot ingots (a link change, the owner's call). |
| F8 | nit | quest text | "a Ignivorus", "a Atroxiia" (10 places); two descriptions broken mid-sentence; seven empty descriptions; three checkmark quests that don't say to tick them; "Press the Status key (default: the key shown in Controls...)" should say K. | **Fixed**: a/an in 10 places, the two broken sentences, seven empty descriptions written, the three checkmark quests say to tick them, the Status key is K. |
| F9 | inconsistent | book and the six System quests | The book never mentions the System's own guide line and repeats all six steps; "Through the Fog" only ticks once the guide line passes its own fog step, which needs a raid cleared first. | **Fixed** (2.34.2): `fog_passed` also ticks for a hunter standing inside the wall; "A New Hunter" points at the QUEST tab for the System's own next step and the GUIDE tab for moves. |
| F10 | inconsistent | kill quests, Spire quests on a server | Kill credit goes to the last hitter's FTB team only; Spire progress is world-wide, so late joiners get the Spire chapter free. Single player is not affected. | Note for multiplayer. |
| F11 | balance | `Sys.addXp` | Quest XP is multiplied by the meal and home XP boosts. | **Owner's pick (2026-12-21): flat.** `/system xp` (the book's reward command) no longer applies the meal and home boosts (2.34.4, `Sys.addXp(player, amount, false)`); kills and work are boosted as before. Server self-test 636/0 with a new check. Built, **not installed**. |

### G. The pack as a whole (the owner's play log, 2026-12-21 12:19 to 12:40)
82 errors, 2,975 warnings. Session ran Solo Leveling 2.33.1.
| # | Severity | Where | What | State |
|---|---|---|---|---|
| G1 | broken | server thread | **The server ran behind the whole session**: 36 "Can't keep up" lines, worst 24 s (481 ticks) at 12:23:28, 15 of them over 7.5 s, about 10 ticks a second in steady play (spawn-watch: 1,917 ms a tick at join, 101 ms later). Same in the 00:06 session. | Profiling in the test copy (section J). |
| G2 | broken | `Rings.placeOnRing` | The hunter was placed twice: joined at the world spawn in the start band, then moved 17,600 blocks 38 s later, loading a second start area; the move lines up with the 24 s stall. | **Fixed** in 82b2958 for the owner of a single-player world. To be seen in the whole-pack run. |
| G3 | broken | every join | Levitation x24 for 1 s, 4.5 s after joining, in both sessions. SpawnWatch named Quark's login hook, which gives no effect: its trace skips Minecraft's own classes, where a mixin's handler would sit. | SpawnWatch now logs the whole stack (82b2958). Cause to be read from the whole-pack run. |
| G4 | broken | exit | The session ended with exit code 1 and no "Stopping server": the game was killed or died while paused (the pause save had finished). No crash report. | Ask the owner what happened. |
| G5 | ok | `spire/pack/jewelry_t4` | The log shows four missing `jewelry:unique_*` ids killing the floor-40 jewelry pool. The source and the installed 2.34.0 jar no longer name them. | Already fixed in 2.34.0; checked in the jar. |
| G6 | broken | Species mod data | `species:tide_monk` is named in the `minecraft:aquatic` entity tag but not registered, so the whole tag fails to load: Impaling's bonus hits nothing, and three other tags fall with it. | Open: a small data fix in our pack (the tag entry marked optional). |
| G7 | broken | Underground Worlds | `undergroundworlds:spider_cave` is an unreferenced biome key: Just Enough Resources' JEI plugin fails to start, and Ender Zoology and Mutant Monsters lose their generated data. | Open. Seen only in the owner's own log (Puzzles Lib's data generation for Ender Zoology and Mutant Monsters fails on this key); it does **not** happen in the test copy, so it could not be chased here. |
| G8 | ugly | Born in Chaos (about 42 block models), Legendary Monsters cloud projectiles, Species pedestal | Models point at files that don't exist: these show as the purple and black missing model. | Checked: the 41 Born in Chaos warnings are a leftover `"parent"` line in models that carry their own shapes, so those blocks draw normally. Six others (2 Alex's Caves plank models, 2 Going Underground items, a Silent Gear icon, one Born in Chaos block) were not looked at in game. |
| G9 | broken | `solo_leveling-server.toml` | NeoForge reports it "is not correct. Correcting" at each start: some key is reset to its default every launch. | Open: find the key. |
| G10 | nit | Quark | Stoneling and Toretoise are counted in the monster cap of every biome, the Crown's eight included. | No change: Quark adds these two as monster-cap spawns on purpose (they spawn in the dark underground). Left as it is. |
| G11 | nit | recipes | `grimoireofgaia:gaiapedia` needs Patchouli (not in the pack); `farmersdelight:integration/silentgear/cutting/netherwood` is malformed. | Note. |
| G12 | inconsistent | Stellarity | Turns off ImmediatelyFast's HUD batching and font atlas resizing (a frame-rate cost on the HUD); one dead void-fishing table. | Measure in J. |
| G13 | inconsistent | owner's `options.txt` | Master volume is 0 (it was 1.0 on 12-18, 0 in both backups of 12-21), though sound mods were installed that night. Fresh Animations, its add-ons, Better Leaves and Low Shield are no longer in the active pack list. | Ask the owner whether both are intended. |
| G14 | inconsistent | shader packs | The owner's Iris config has Complementary Unbound switched on; Bliss was tried in the session (244 warnings: it targets a newer Minecraft). No frame rate has ever been measured with a shader on. | Measure in J. |


### G, continued: what four whole-pack test runs found (2026-12-21, 14:50 to 15:26)
Each run: the copy of the pack in `hollowcrown/run/pack` with the owner's current mods, config, options and shader
(Complementary Unbound), a fresh world, three views in the Hollow Crown, a thread sampler on the server thread.
| Run | Change | Server ms a tick at the three views | "Can't keep up" lines | fps avg (min) |
|---|---|---|---|---|
| 1 | 2.34.1, pack as the owner has it | 120, 92, 81 | 6, up to 22 s | 30 (14), 42 (16), 24 (11) |
| 2 | + Quark told to skip Stellarity's five event recipes | 86, 60, 73 | 8, up to 21 s | 31 (16), 57 (28), 47 (22) |
| 3 | + the Deeper Dark and Immersive Sound overrides, tag fix | **30, 27, 44** | 2, both in the first 25 s, up to 9 s | 41 (17), 38 (20), 79 (9) |
| 4 | + the Spawn Animations override (2.34.2, each override in its own data pack) | **22, 27, 15** | 2, both while joining, up to 17 s | 28 (17), 60 (26), 67 (18) |

A tick should take 50 ms or less. The fps figures are taken while new terrain is still generating, so they are a floor,
not the steady figure; the proper fps baseline is in section J.
| # | Severity | Where | What | State |
|---|---|---|---|---|
| G1 | broken | server lag: cause found | About half the server thread's time went into **writing out the whole player** several times a tick. Three datapack mods test or read the player with NBT commands in their every-tick functions: Deeper Dark's `main` (nine `nbt={SelectedItem:...}` selectors), Immersive Sound's `ims/main` (`data get entity @s Pos[1]` for every player) and Spawn Animations' `run_activation_batch` (`data ... from entity @s Pos`). Each of those serialises the full player, and in this pack the player carries every recipe (Quark's Automatic Recipe Unlock), so each write is large. | **Fixed** in our always-on data pack (`datapacks/one_progression`): the three functions are overridden with copies that give the same result from predicates or a marker, without writing the player out. Server time a tick fell from 81 to 120 ms to 15 to 27 ms (runs 1 and 4), and the sampler no longer sees a single player write-out. Each override is its own data pack, added only beside the exact mod version it was made from; with another version the log says it was left out, so an update is safe but brings the lag back until the override is redone. Details in `docs/PERFORMANCE.md`. |
| G2 | broken | `Rings.placeOnRing` | Double placement. | **Seen fixed** in runs 2 and 3: one placement, at the world spawn, no second move. |
| G3 | broken | Levitation x24 on every join: giver found | The full stack shows it: Quark's Automatic Recipe Unlock gives the player every recipe at login, including Stellarity's five dummy "event" recipes (`stellarity:events/spellbooks/use_*`). Stellarity uses "recipe unlocked" advancements on those as triggers, so each login cast all five spellbooks on the player: Updraft (the Levitation), Light, Jinx, Conveyance, Return. | **Fixed in the test copy** by listing the five recipes in Quark's `Ignored Recipes` (`config/quark-common.toml`); no Levitation in runs 2 and 3. The same line went into the owner's pack on 2026-12-21 16:02 (on the owner's yes); to be confirmed in the next play. |
| G6 | broken | `minecraft:aquatic`, `minecraft:not_scary_for_pufferfish` | Species' unregistered `species:tide_monk`. A missing tag entry cannot be removed by a later pack (NeoForge still reports it), so both tags are replaced in our data pack: vanilla's list plus every pack mod's entries (Cataclysm, Alex's Caves, Alex's Mobs, Born in Chaos, Naturalist, Threateningly Mobs, SeaLife, Species' deepfish) as optional entries. | **Fixed**: run 3 logs no tag error at all (run 1 had five). A mod added later that puts mobs in these tags has to be added to the two files. |
| G9 | ok | `solo_leveling-server.toml` | The "Correcting" line was the one-time addition of `deeperDarkLevel` when 2.33 first ran; the file is complete and runs 2 and 3 do not log it. | No fault. |
| G15 | broken | "Saving worlds" on exit | One second in all three test runs (small fresh world, on a plain disk folder). The owner's whole Modrinth profile, saves included (1.2 GB in 11 worlds, the largest 507 MB), sits inside **OneDrive** (`OneDrive\Desktop\modrinth`). OneDrive uploads and locks region files as the game writes them, a well-known cause of long "Saving worlds" waits and of stutter while playing. | Owner's call: move the Modrinth folder out of OneDrive, or exclude it from sync. Not something to change without a yes. |
| G16 | nit | Spawn Animations | 16 functions for Pehkui fail to load (Pehkui is not in the pack). Harmless. | Note. |

### H. Words
Audit of both mods' lang files and every literal that reaches the player: no missing keys, no placeholders, all 26
skills' costs, cooldowns and formulas agree between `docs/SKILLS.md` and the code.
| # | Severity | Where | What | State |
|---|---|---|---|---|
| H1 | broken | `client/GateHud.java:82` | The sealed-gate prompt's "phases" row used its value text as its label (`%s phase(s)` shown raw). | **Fixed** in 82b2958 (new label key "Phases"). To be seen in `runGateShotsClient`. |
| H2 | inconsistent | lang `loading.solo_leveling.tip.8` | Said a raid refreshes after a day; the code and the Raids page say two. | **Fixed** in 82b2958. |
| H3 | inconsistent | lang `system.solo_leveling.rank_up` | "You are now a A-Rank Hunter." | **Fixed**: "Rank attained: %s-Rank Hunter." |
| H4 | inconsistent | lang 280, 290, 339, 575, 685, 130 | "Raid failed" on a gate; "rift" for a gate; "[SYSTEM]" where 70 lines say "[System]"; "the tower" for the Spire; "the Crown" where every other line says "the centre"; "Death 3 moves your gear". | **Fixed** in 82b2958. |
| H5 | inconsistent | `META-INF/neoforge.mods.toml` | Said 2.33.1 while the jar was 2.34.0: the Mods screen showed the wrong version. | **Fixed** (2.34.1 in both). |
| H6 | inconsistent | `Camps.java:684`, `Raids.java:80` | Camps and raids have no names of their own: "Pass Frost Edge Camp", "Ati Stoneworks", "Saintpalace". | **Owner's pick (2026-12-21): proper names, list first.** The list is `docs/NAMES.md` (28 camp names, cleaning rules and a table for the 299 raids). Waits for the owner's yes or changes; nothing built. |
| H7 | inconsistent | lang 801 `prompt.solo_leveling.gate.warning` | The wipe rule ("A wipe rewinds you and bars this rank") is written but never drawn in the prompt. | **Fixed** (2.34.3): drawn under the clear rule in a warning red, wrapped to two rows; the panel is 22 px taller. **Seen** in `gate-prompt.png`. |
| H8 | inconsistent | box headings | Six headings lack the "SYSTEM  -  X" form the other twenty use (DAILY QUEST, REWARD, JOB CHANGE, RANK TRIAL, RESTRICTED AREA, SYSTEM). | **Fixed** (2.34.3): all six now read "SYSTEM  -  X" (DAILY QUEST, REWARD, JOB CHANGE, RANK TRIAL, RESTRICTED AREA, SPIRE). Client test 333/0. |
| H9 | inconsistent | names and units | Rank written three ways ("C-Rank", "RANK C", "rank C"); raid/dungeon, posture/stagger/footing, HP/health/hearts, creature/monster/foe used for the same things; time units mixed; British and American spelling mixed. | Looked at 2026-12-21, left: the rank forms follow their place ("B-Rank" for a hunter, "RANK B GATE" in headings and where "a" or "an" would otherwise sit before the letter); "dungeon" is the place and "raid" the run. Units and spelling not unified. |
| H10 | nit | loading tips 0, 1, 5, 6, 7 | Key names are written into the text ("Left Alt", "Mouse 4"); wrong after a rebind. | **Fixed** (2.34.3): the five tips name the keys as the hunter has bound them. Not seen on the loading screen itself (the test picture shows one tip). |
| H11 | (owner) | originality | No names or lines from the manhwa's cast. Four distinctive terms from it are in the text: "DUNGEON BREAK", "RED GATE", "JOB CHANGE", and the mod's own display name "Solo Leveling System". | **Owner's pick (2026-12-21): keep all four.** |

### B, continued
| # | Severity | Where | What | State |
|---|---|---|---|---|
| B6 | ok | `:hollowcrown:runProofServer -Pseed=1` and `-Pseed=2` | All 16 sites inside the region (palace, pass, camps) have the same block hash in both seeds. | Checked 2026-12-21 15:33. |
| B7 | ok | whole-pack pictures with the owner's shader | Valley forest, the Ember gate camp and the Verdant mouth camp read well under Complementary Unbound. The gate camp's path patches are scattered specks (B5 stands). | Looked at. |
| B8 | open | the 28 camps, the stale `docs/shots/hollow-crown` pictures | Only three camps were looked at fresh in this pass. The pre-foliage pictures (`hc-far-*`, `hc-mtn-*`, `hc-valley-*`, lake, river, falls) and `hc-camps-pass-mouth` (taken from inside leaves) still need retaking. | **Done 2026-12-21**: all 28 camps retaken and looked at (three contact sheets); every camp is whole and stands on its ground. The 28 stored camp pictures and 9 region pictures in `docs/shots/hollow-crown` are replaced. Findings: B9, B10, B11. The `hc-far-*` pictures were not retaken (they need Distant Horizons in the picture run). |

| B9 | broken | Frost mouth camp | The camp's mound was a bare square of grass cut out of the snow around it: the valley's surface code skipped the snow near a camp. | **Fixed** (Hollow Crown 0.5.2, `Land.valley`): the snow creeps over the mound; the camp's own build still clears its ring. **Seen** in a fresh picture. Proof seeds 1 and 2 identical. New chunks only. |
| B10 | ugly | where Ember meets the valley (Ember mouth camp, `hc-env-valley-ember-edge`) | The ground is a per-block scatter of black, grey and brown blocks (soot, gravel, tuff, coarse dirt chosen block by block), which reads as static. A first try at patches a few blocks wide did not look better and was dropped. | Owner's call (art direction). |
| B11 | nit | picture tool | Camp views now lift the camera out of trees (Pass mouth was taken from inside leaves). Region views need `-Pwait=700` or more: at 400 the far range is still loading and shows as a cut-off slab. `env-verdant-forest` still sits in a canopy. | Tool fixed for camps; noted. |
### C. Spire and raids
| # | Severity | Where | What | State |
|---|---|---|---|---|
| C1 | broken | `client/GateHud` sealed-gate prompt | The clear rule ("Clear every room; the seal on the Lord's hall breaks.") was drawn on top of the Party row and ran off the panel's right edge; the Phases row read "3 phase(s)". | **Fixed** (2.34.2): panel 24 px taller, the rule wrapped under the rows, "Phases 3". **Seen** in `gate-prompt.png` from `runGateShotsClient`. |
| C2 | ok | the four sealed-gate environments | Barrow, Forge deep, Frozen reach and Hive each read as their own place in fresh pictures (entry, hall, room); the tracker shows rank, environment, clear rule, rooms and time. | Looked at. |
| C3 | open | Spire floors, found-dungeon raids in the whole pack | Not played through in this pass: Cataclysm bosses on Spire floors, Lootr on refreshed raids and the gear hand-off on death are still unseen in a game (as HANDOFF section 6 says). | **Done for the Spire 2026-12-21** in the whole pack (`runPackShotsClient -Ponly=spire,raid`, driven by the new test commands `/system spire enter` and `/system spire leave`): floor 1 spawns pack monsters; floors 10, 20 and 30 spawn Ender Guardian (5,248 HP, level 124), Maledictus (7,880, level 149) and Ignis (9,846, level 175) in their Cataclysm arenas with the System boss bar; a death on a floor returns the hunter to the hall alive with their items. A simulated raid (offer, enter, progress, clear) runs and levels the hunter. Findings: C4, C5, C6. Still unseen: Lootr chests on a refreshed raid and a death inside a found dungeon (they need a real structure walked through). |

| C4 | broken | Spire floor 20 (`Pocket.structure`) | Cataclysm's Frosted Prison starts one block below the world's floor in the Spire's dimension, so it was refused ("does not fit") and Maledictus was fought on a bare white slab under open sky. | **Fixed** (2.34.5): a structure that starts outside the world's height but is no taller than the world is moved to fit. **Seen**: floor 20 now stands in the prison with its Draugr. Server self-test 636/0. **Installed 19:21.** |
| C5 | broken | left trackers and Xaero's minimap | The minimap sits at the top left (`config/xaerohud.txt`: x 0, y 0) and the Spire, raid, hunt and gate trackers are drawn on top of it. | Owner 2026-12-21: "Trackers below the map". **Fixed** (2.34.7, `client/MinimapSpace`): the left column starts under the minimap and its coordinates line when Xaero's sits in the top left; Xaero's own public methods are called by name, so another Xaero version falls back to the old place. **Seen** in the whole pack (floor 1 and raid trackers under the map). Client self-test 334/0. Built, **not installed**. |
| C6 | nit | Maledictus | Cataclysm's own second bar (its rage meter) shows under the boss bar as an empty System frame reading "0%" with no label. | **Fixed** (2.34.6): a boss bar with no name is drawn as a slim gauge in the bar's own colour under the boss above it. **Seen** in `sl-hud-combat-scale3.png` (a nameless demo bar). Not yet seen on Maledictus itself. **Installed 19:21.** |
| C7 | broken | return to the Spire hall, whole pack | In the test copy the game froze 5 times out of 5 (floor 10 twice, floor 20 three times) when a hunter was sent back to the hall from a boss floor: 40 s and more with nothing moving, the hunter's own screen falling through the hall floor meanwhile; in some runs it never came back. **Cause:** a hunter keeps the block they last stood on (`mainSupportingBlockPos`), and the first tick after a change of dimension looks that block up in the new dimension at the old coordinates. Floor 10 is at x 10,256 in the Spire's dimension, so the server generated overworld land at x 10,256 on the spot while everything waited (which is why Streams Reflowing's river carver was in every dump: it was doing honest work a long way off). The hall's own chunks were loaded all along. Floor 1 is at x 1,024, near enough to be quick, which is why it passed. | **Fixed** (2.34.8, `Arrivals`): the remembered block is forgotten on every change of dimension, whichever mod makes it. **Seen**: the same run 3 of 3 clean (floor 10 twice, floor 20 once), hunter and server both at 0, 175, 6 four seconds after leaving, server thread idle, no watchdog line, hall in `hc-spire-hall.png`. Tried first and dropped: holding the hall's chunks, a helper for the server's chunk wait, loading the destination before moving. Streams Reflowing is not at fault. |
| C8 | slow | boss floors 10, 20, 30 | Building the arena stops the game for 2 to 11 seconds on entry (floor 10: 7 s, floor 20: 4 to 11 s, floor 30: 2 s), because the whole structure is placed in one tick. | Open: spread the placing over ticks, or build it before the hunter is moved. |
| C9 | nit | return to the hall | Once, 5 s after returning, the test client had dropped from y 175 to y 18 before being put back in the hall. The test harness closes screens every tick, so this may be the harness and not the game. | Unconfirmed. |
| C10 | broken | dying with camps secured, whole pack | The camp choice map did not show on death: the game's plain "You Died!" screen did (`hc-camp-real-3-die.png`, 23:29). The choice screen closed itself at once, because for a moment after the kill this game still counts the hunter as alive; the game then opened its own death screen. The single-mod self-test never saw it. | **Fixed** in 2.34.9 (the screen closes only once the hunter has been seen dead and is alive again) and **seen** in the whole pack: the map with "Rise at", nearest camp marked, 23:40. Not installed. |
| C11 | broken | camp travel on a mount | The horse was put on the hunter's arrival spot, against the camp's pillar: in the first run it arrived at 21 of 53 health, in the second the hunter arrived on foot. | **Fixed** in 2.34.9 (the mount lands on the nearest clear ground within 8 blocks; getting back in the saddle is retried for three seconds) and **seen**: riding, horse 53/53 half a minute after the trip (`hc-camp-real-6-rode.png`). Not installed. |
| C12 | checked | a found-dungeon raid in the whole pack, with a real client | Run end to end at a real mineshaft 480 blocks from the start band (`runPackShotsClient -Pstructures -Ponly=raid-real`): the entrance is recognised, the HUD shows "RAID D-RANK, Mineshaft, n monsters alive" with the timer, kills by the hunter count (59 against a quota of 15), the raid clears, the hunter went from level 1 to 14, and the HUD then reads "DUNGEON D-RANK, Mineshaft, Back in 48h". Camp travel and camp respawn were run the same way (C10, C11). | **Seen** working. Monsters keep spawning in the dark of a cleared mineshaft (23 to 34 alive afterwards): the game's own spawns, left alone. |
### D, continued
| # | Severity | Where | What | State |
|---|---|---|---|---|
| D3 | ok | `runBalanceServer` | Reran on 2.34.2: `docs/balance/measured.md` is unchanged apart from run-to-run noise in one row. | Checked. |
| D4 | unbalanced | Silent Gear and grades against the balance targets | **Measured** in the whole pack (`/system balance gear`, `GearBalance`; table in `docs/balance/measured-gear.md`): real Silent Gear swords and armour crafted through the pack's recipes, plain and at grades C to S, on the balance run's hunter. Target: a same-level monster takes 3 to 5 hits. At level 100: vanilla netherite 3.4 hits (the old baseline holds); **plain** Silent Gear already leaves the band from the mid materials up (crimson steel 2.6, tyrian steel 2.2, Skyforged 1.8); a full **grade B** set, which the Refinery lets anyone make, 0.7 to 2.0; a full **grade S** set 0.4 to 1.2, one swing for every material, iron included. Defence: blows to die go from 10.8 (netherite) to 19 at B and 26 at S; the low-armour materials (iron, azure silver) are far weaker than netherite when plain (4 to 5 blows). **Why grades run away:** a piece sums the bonuses of every material stack in it with no limit (`Grades.bonuses`), and a set holds 26 stacks: a full S set carries +49 Strength ranks, 60% crit chance, 32% lifesteal, +151% posture damage. The numbers are the same shape at level 300. | Owner's call (waiting list): how to bring gear back inside the targets. Nothing changed. |

### E. Our other mods
| # | Severity | Where | What | State |
|---|---|---|---|---|
| E1 | broken | Silent Gear Expansion grade tooltip frames | The six grade frames never showed: their selectors looked for "[S] " in the tooltip body, but Legendary Tooltips skips the first line, where that text is. | **Fixed** in 82b2958 and **seen** in the whole pack (`hc-tooltips-grades.png` from `runPackShotsClient -Ponly=tooltips-grades`): six graded materials, six different frames, E grey to S gold. |
| E2 | checked in part | Silent Gear Expansion, Saint's Dragons, Arcane Glow | Whole pack, real client: graded Silent Gear crafted through the real recipes keeps its grade and bonuses (D4); seven Saint's Dragons summoned with their textures and no error in the log, one ridden with its health bar on the HUD. Arcane Glow: an enchanted sword held at midnight, but the picture was taken among the dragons and shows no clear glow. | Dragons and graded gear **seen**. Arcane Glow **not seen** either way: needs a clean night picture. The Weapon Art slot was not looked at. |
| E4 | fault in the test | the whole-pack test world | Every whole-pack run of this pass used a world made with structures switched off (`Shots.startWorld`), so no village, mineshaft or other mod's dungeon was ever in it. The land, Spire, camps and frame rates were measured without them. | `-Pstructures` added to `runPackShotsClient` (off by default, so old numbers still compare). With it on, new land costs more: reading structure starts for 28 chunks round the start band took about eight minutes. The frame rate and tick numbers in `docs/PERFORMANCE.md` are **not** re-measured with structures. |
| E5 | slow | new land, whole pack | Correction to what was said after C7: Streams Reflowing was not the cause of the freeze on return from a boss floor, but it is where the time goes whenever new land is made. A teleport to unbuilt land held the server for 40 to 125 s in every run tonight; the world-making thread waits inside its river planning for each 768-block plate. | The owner's call (waiting list 15). Not measured with the mod out. |
| E6 | checked | whole pack, Hollow Crown 0.8.0 (merged 2026-12-22), `runPackShotsClient -Ponly=palace,camps-,env,far,mtn,camp-real,spire-arrive -Prd=12` | The redesigned Crown generates in the whole pack: 99 pictures, all 28 camps stand on the new land, camp travel, the death map, rising at a camp and mounted travel work as in 2.34.9. Open: `camps-ember-verdant-edge` shows only sky and `camps-ember-mid` sits in a dark pit (camera or camp, not looked at closer; camps are being redesigned in the other session); `env-verdant-falls` and `env-ember-ravine` still use the 0.5 coordinates and miss their subjects; the client ended with exit code -1073740791 after the world had saved (on close, cause not found). | Checked in part. |

### I. Docs
`HANDOFF.md` updated in place (what is built and not installed, the owner's open questions, the Levitation and lag
causes). `docs/PROGRESS-LOG.md` has the entry. `docs/QUESTS.md` corrected (31 Wide World quests, the camp counter).
`docs/PERFORMANCE.md` started.

| E3 | nit | server self-test | The camp check ("the camp is secured and its fire lit") fails once the test world in `run/server/world` has been reused many times: a block is left where the fire goes. A fresh world passes (635/0, twice). | Rotate the world (`world-old-<time>`) when it happens; the test now logs what it found there. |

### J. Performance
See `docs/PERFORMANCE.md`. Done: the server tick time (the lag) with its cause and fix; steady frame rate with the shader on and off and at the
owner's render distance; where the render thread's time goes. Finding: the game is limited by the graphics card, and
Interactive Foliage's re-meshing is the one mod that stands out in forest (the owner's call, it changes the look).
Not done: one-at-a-time costs of other client mods, a target, the "Saving worlds" wait on a large world.

## Waiting on the owner
1. **Installed 2026-12-21 16:02** on the owner's yes: Solo Leveling 2.34.2, the Quark line, the corrected quest book (backup `backups/before-sl-2.34.2-quark-quests-20261221-1602`). **Installed 2026-12-21 17:56**: Solo Leveling 2.34.3 and Hollow Crown 0.5.2 (backup `backups/before-sl-2.34.3-hc-0.5.2-20261221-1756`). **Installed 2026-12-21 18:31**: Solo Leveling 2.34.4 and the quest book (backup `backups/before-sl-2.34.4-quests-20261221-1831`). **Installed 2026-12-21 19:21**: Solo Leveling 2.34.6 (backup `backups/before-sl-2.34.6-20261221-1921`). **Installed 2026-12-21 20:43**: Solo Leveling 2.34.7 (backup `backups/before-sl-2.34.7-20261221-2043`). **Installed 2026-12-21 22:30**: Solo Leveling 2.34.8 (no freeze on return from a Spire boss floor, C7; backup `backups/before-sl-2.34.8-20261221-2230`). Nothing waits to be installed.
2. F3: answered (sort raids into the families), done in 2.34.3.
3. F5, F6: answered (500 XP; Dragonlord pays once).
4. H11: answered (keep the four terms).
5. **H6**: the name list in `docs/NAMES.md` waits for the owner's yes or changes.
6. **B3**: the Greywaste reads as a contour map of one-block terraces.
7. **A15**: what goes in the empty lower third of the Job, Job pick and Work pages.
8. **G13**: master volume is 0 and Fresh Animations, its two add-ons, Better Leaves and Low Shield are off in `options.txt`. Meant?
9. **G15**: the Modrinth folder is inside OneDrive. Move it out, or exclude it from sync?
10. **G4**: what ended the 12:40 session (the log stops without a shutdown).
11. Dragonkind: Dragonheart Alloy comes before Worldroot in the book, though its recipe needs Worldroot ingots.
12. **Interactive Foliage**: its foliage re-meshing is the likely cause of the frame dips in forest (`docs/PERFORMANCE.md`). Keep, shorten its distance, or turn its GPU renderer off?
13. **B10**: the scatter of single blocks where Ember meets the valley.
14. **D4 gear balance**: a full set of graded Silent Gear makes level-matched monsters die in one or two swings (grade B 0.7 to 2.0 swings, grade S 0.4 to 1.2; target 3 to 5), because every graded material in a piece adds its whole bonus. Options and numbers in `docs/balance/measured-gear.md`.
15. **Streams Reflowing** (E5): keep as it is, lower its accuracy settings, or take it out. It decides how long new land takes (40 to 125 s for a jump to unbuilt land in the test copy). Changes how rivers look, so it is the owner's choice; a with and without measurement can be run first.

## Not done in this pass
Arcane Glow's glow and the Weapon Art slot (E2), a party with a second player (needs a second client), the
`hc-far-*` pictures, GUI scale 4 and 2560x1440 (not run: 2560x1440 at scale 4 is 640x360 GUI pixels, between the two sizes that were tested), and the open rows above (A14, A16,
A17, F10, G7, G12, H9).
