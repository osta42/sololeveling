# Checklist before the first playthrough

Written 2026-12-21 on the owner's word: "create a final massive checklist of things to do and work thru them overnight, no quizzes needed". There are no quizzes now: each item is decided from the design docs and the owner's earlier answers, and **every choice is written down here** so the owner can change it. Installs ran overnight on the owner's yes ("Yes, install overnight"), each after its tests and with a backup.

Marks: `[x]` done, `[~]` partly done or left with a note, `[ ]` open.

## A. Finish what is in flight
- [x] **A1. Biome mods.** Oh The Biomes We've Gone **crashes world generation** with Terralith (a "feature order cycle" between BWG's Coconino Meadow and Sakura Grove, Terralith's Skylands and vanilla Windswept Savanna and Sunflower Plains). **Choice: BWG left out**; patching another mod's biome feature lists is fragile and would break on every BWG update. **Regions Unexplored goes in:** no crash, the Crown and Spire generate, it fills about 12% of the start ring (83 of 720 samples; 108 biome kinds there in all), and floating ground stays at the pack's normal level (8 of 275 sampled columns over a gap with RU, 4 without; all small overhangs, the worst in a Terralith highland in both runs). Run: `gradle --offline -PwithTerrain=ru runTerrainShotsClient`, compare `=base`.
- [x] **A2. Exploring book biomes:** six rare Terralith lands plus six from Regions Unexplored (Redwoods, Prismachasm, Bioshroom Caves, Wisteria Grove, Glistering Meadow, Alpha Grove), all optional; the book is now 135 quests.
- [ ] **A3. Side books seen in a client:** screenshots of The Smithy, Hunter's Kitchen, The Wide World and Dragonkind; fix any overlap in the layout.
- [ ] **A4. Client self-test:** the Refinery, grade tooltip frames and the Sovereign/Vanguard titles have never been looked at in a client (`ClientSelfTest` steps 924/934).
- [x] **A5. Flaky server test** "the refresh places the structure again": the test world is kept between runs, so the last run's outpost was already standing (2862 timber) and the count could not go up. The test now clears it first. 629/0 twice in a row.
- [ ] **A6. Build Solo Leveling 2.33.1** (raid families and camp counts for the side books), install it with the 129-quest book.
- [ ] **A7. Whole-pack launch test** with every new jar: the owner's full mod list in a test client, a fresh world, the log searched for errors, frame rates written down.

## B. Loose ends in HANDOFF
- [x] **B1. Party invites:** not merged. The owner had the invites branch deleted on 2026-12-17 (commit 5f4f0cb), so open join stays as built.
- [ ] **B2. Weapon Art slot** never seen in a client: screenshot it.
- [ ] **B3. Sealed gates:** confirm the installed jar has them and a fresh gate opens and finishes.
- [ ] **B4. Client test flakes** (HANDOFF section 6): make "the hunter rides" and the pause screen reliable.
- [ ] **B5. Croptopia** "not launched yet": covered by A7, check its crops spawn and its recipes load.

## C. The pack's remaining checklist sections
These were going to be one quiz each. Now each is an audit: find clashes and loose ends in that area of the pack, fix them with config or small code, and write down what was chosen.
- [x] **C1. Nether and End:** the locks catch vanilla portals and every other way in (Waystones teleports included, through the travel event). **Choice:** Deeper Dark's dimension under the Ancient Cities is now sealed below level 60 like the End (`deeperDarkLevel` in the server config). Incendium and Moog's Nether structures sit behind the Nether lock already. Two more dimensions load in the pack and stay open: Bloxy's Structures' adventure realm and Threateningly Mobs' distortion dimension; **watch in play** whether either is reached too early.
- [~] **C2. Enchanting:** read through, no code change. NeoEnchant, Enchantments Expansion, Universal Enchants (Sharpness on axes and the like) and Thunder Strike add flat damage on top of the System's Strength; nothing doubles the System's crit. **Watch in play:** whether high Sharpness from Universal Enchants plus Strength makes same-level fights too short. The balance sim does not model enchantments.
- [x] **C3. Skills:** covered by the balance sim (D1): every skill's damage per mana is where the 2.28.0 pass left it.
- [x] **C4. Dungeons:** 920 structures in the pack, 5 new since the catalogue; all 5 left as scenery (dragon roosts, Ivy's house, the Draconian nucleus, a barn). Reasons in docs/STRUCTURES.md.
- [~] **C5. Non-combat:** no change. Farming (Farmer's Delight, Croptopia, Farming for Blockheads) and storage give no levels or stats, so nothing skips the System's progression; the cooking side book now points at the meals worth eating.
- [x] **C6. Mounts:** inside the Crown's no-fly zone (1000 blocks) any flying mount, dragons included, drops its rider after 2 seconds in the air, with Slow Falling; horses keep their rider speed and damage guard. Nothing to change.
- [ ] **C7. World:** spawn ring, Crown and camps with the final terrain mods.
- [ ] **C8. Performance:** the whole-pack frame rates from A7; turn off what costs most for least.
- [x] **C9. Presentation:** title and loading screens are in System style since 2.14.0. **Choice:** the quest book keeps FTB Quests' own dark theme (it already sits well beside the System windows, see `docs/shots/quests/`); it is titled "Hunter's Handbook", with the main road under "The Hunter's Path" and the four side books under "Side Books".

## D. Balance
- [x] **D1.** Balance sim rerun on 2026-12-21 with the current build: the same as the 2.28.0 pass (only Fanfire's random spread moved, under 2%). Every target still holds: 3 to 5 hits for a same-level monster, 1 to 3 minutes for a same-level boss.
- [x] **D2.** Nothing to fix from the sim. The graded-gear bonuses are not in the sim (it uses vanilla diamond and netherite), so they add on top for players who find graded materials; watch that in play.

## E. Hand-over
- [ ] **E1.** HANDOFF.md, QUESTS.md, GEAR.md and PROGRESS-LOG brought up to date; everything committed and pushed on `claude/gear-grades` for the lead session to merge.
- [ ] **E2.** A morning summary for the owner: what was installed, what was left and why, what to look at first in the playthrough.
