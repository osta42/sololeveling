# Checklist before the first playthrough

Written 2026-12-21 on the owner's word: "create a final massive checklist of things to do and work thru them overnight, no quizzes needed". There are no quizzes now: each item is decided from the design docs and the owner's earlier answers, and **every choice is written down here** so the owner can change it. Installs ran overnight on the owner's yes ("Yes, install overnight"), each after its tests and with a backup.

Marks: `[x]` done, `[~]` partly done or left with a note, `[ ]` open.

## A. Finish what is in flight
- [ ] **A1. Biome mods.** Oh The Biomes We've Gone **crashes world generation** with Terralith (a "feature order cycle" between BWG's Coconino Meadow and Sakura Grove, Terralith's Skylands and vanilla Windswept Savanna and Sunflower Plains). Choice: **leave BWG out**; patching another mod's biome feature lists is fragile and would break on every BWG update. Regions Unexplored is tested on its own (`-PwithTerrain=ru runTerrainShotsClient`): no crash, floating ground and the Crown checked, then installed if clean.
- [ ] **A2. Exploring book biomes:** six rare Terralith lands now; add Regions Unexplored's best ones if it goes in.
- [ ] **A3. Side books seen in a client:** screenshots of The Smithy, Hunter's Kitchen, The Wide World and Dragonkind; fix any overlap in the layout.
- [ ] **A4. Client self-test:** the Refinery, grade tooltip frames and the Sovereign/Vanguard titles have never been looked at in a client (`ClientSelfTest` steps 924/934).
- [ ] **A5. Flaky server test** "the refresh places the structure again": fails about one run in three. Find the cause and fix it (test timing or a real bug).
- [ ] **A6. Build Solo Leveling 2.33.1** (raid families and camp counts for the side books), install it with the 129-quest book.
- [ ] **A7. Whole-pack launch test** with every new jar: the owner's full mod list in a test client, a fresh world, the log searched for errors, frame rates written down.

## B. Loose ends in HANDOFF
- [ ] **B1. Party invites** exist only on a stray branch (HANDOFF section 6): merge them or record why not.
- [ ] **B2. Weapon Art slot** never seen in a client: screenshot it.
- [ ] **B3. Sealed gates:** confirm the installed jar has them and a fresh gate opens and finishes.
- [ ] **B4. Client test flakes** (HANDOFF section 6): make "the hunter rides" and the pause screen reliable.
- [ ] **B5. Croptopia** "not launched yet": covered by A7, check its crops spawn and its recipes load.

## C. The pack's remaining checklist sections
These were going to be one quiz each. Now each is an audit: find clashes and loose ends in that area of the pack, fix them with config or small code, and write down what was chosen.
- [ ] **C1. Nether and End:** the level-30 and level-60 locks against Incendium's and other mods' structures; the End's boss mods.
- [ ] **C2. Enchanting:** enchantment mods against System stats (no double-dipping damage).
- [ ] **C3. Skills:** the 20 newer skills' numbers (first guesses) against the balance sim.
- [ ] **C4. Dungeons:** structure mods that place without a raid entry (new jars since the catalogue).
- [ ] **C5. Non-combat:** farming, cooking, storage: anything that skips progression.
- [ ] **C6. Mounts:** horses, dragons and the System mount bar together; dragon flight in no-fly zones.
- [ ] **C7. World:** spawn ring, Crown and camps with the final terrain mods.
- [ ] **C8. Performance:** the whole-pack frame rates from A7; turn off what costs most for least.
- [ ] **C9. Presentation:** title screen, loading screen, quest book icon and name all in System style.

## D. Balance
- [ ] **D1.** Run the balance sim (`BalanceSim`, docs/balance) with the current build and compare it with the targets in docs/balance.
- [ ] **D2.** Apply the clear fixes (outliers past the targets), write down each change.

## E. Hand-over
- [ ] **E1.** HANDOFF.md, QUESTS.md, GEAR.md and PROGRESS-LOG brought up to date; everything committed and pushed on `claude/gear-grades` for the lead session to merge.
- [ ] **E2.** A morning summary for the owner: what was installed, what was left and why, what to look at first in the playthrough.
