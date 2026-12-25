# Quest book (FTB Quests)

**Rewritten 2026-12-24: the book as it is now is in `docs/STORY.md`. What follows is history.**

Owner's polish item 3: a full chapter book walking the whole pack.

## Installed (2026-12-21 01:33, owner's yes)
FTB Quests 2101.1.42, FTB Library 2101.1.41 and FTB Teams 2101.1.12 for NeoForge 1.21.1, from FTB's own Maven (`maven.ftb.dev`, SHA-1 checked against the published sums). They need Architectury 13.0.11 or newer; the pack has 13.0.12. Staged copies in `custom mods/downloads/ftb-quests-20261221`. Backup `backups/mods-before-ftb-quests-20261221-0133`. Not launched yet.

## Quiz, round 1 (2026-12-21)
- **Layout: the hunter's path plus side books.** The main road in order: Awakening (stats, jobs, skills), gear and Silent Gear, gates and dungeons, the Spire, the Hollow Crown, dragons, endgame bosses. Side chapters to do any time: Silent Gear smithing, Croptopia cooking, exploration and structures, dragons.
- **Look: plain guide.** FTB Quests' default look and friendly guide text (no System skin, no System voice).
- **Rewards: System rewards, and some quests give just progress.** Solo Leveling's hunter XP, Reward Boxes, Mana Vials, Skill Runes and stat points on some quests; others are only steps on the road.

## Quiz, round 2 (2026-12-21)
- **The book on first join**: every new player gets the quest book in their inventory; the inventory button works too.
- **Unlocking: chapters open, quests chained.** All chapters visible from the start; inside a chapter each quest unlocks the next.
- **First build: the main road**, all seven main chapters, about 8 to 12 quests each; side books after.
- **Rewards at chapter ends only**: the last quest of each chapter gives a Reward Box, Mana Vial or Skill Rune plus hunter XP; every other quest is progress only.

## Built: the main road (2026-12-21, Solo Leveling 2.33.0 + `pack/config/ftbquests`)
- `tools/GenQuests.java` writes the book to `pack/config/ftbquests/quests` (copy it to the instance's `config/ftbquests/quests`). Seven chapters, 58 quests, all in one group, "The Hunter's Path": **Awakening** (start, level 5, stat points, daily quest, a skill, level 10, D rank), **Arms of a Hunter** (sword blueprint, sword, pickaxe, chestplate, a graded material, the Refinery, refining), **Gates and Raids** (hunt, party (optional), timed gate, boss raid, C rank, a job, sealed gate, B rank), **The Road to the Crown** (land 10, land 30, the Nether, a camp, land 60, level 85 + Mistward, the fog, land 100), **The Spire** (enter, floors 10/20/30/40, A rank), **Dragons** (encounter, scale, Codex, eight optional tames, Dragon Rider after any one, Dragonlord set), **Endgame** (Tempest Herald, Forgemaster Ignis, Leviathan, Hollow Sovereign, Equilibrium, the End, Ender Dragon, S rank, level 100).
- Order note: the Crown comes before the Spire in the book because the Spire's tower stands in the Crown.
- Rewards only on each chapter's last quest: Reward Boxes, Mana Vials, Skill Runes and hunter XP (`/system xp @p N`: 500, 2,000, 5,000, 15,000, 40,000, 20,000, 100,000; first guesses; flat since 2.34.4, the meal and home boosts do not apply, the owner's pick of 2026-12-21).
- Hunter milestones are 37 hidden advancements (`solo_leveling:milestone/*`, `Milestones.java`), checked every 5 seconds from saved progress, with no toast or chat line. Dragons use Saint's Dragons' own advancements; bosses are kill tasks.
- The FTB book is given once on first join (`questbook.given`).
- Text is inline in the chapter files; FTB Quests moves it to its lang files on first load. **Not yet loaded by FTB Quests in a game.**
- Self-test 627/0 (two clean runs; the raid-refresh and camp-secure checks failed on some runs before and are timing-flaky).
- **Seen in a client (2026-12-21, `gradle --offline -PwithQuests runQuestShotsClient`, `QuestShots.java`):** FTB Quests loads all 7 chapters and 58 quests; milestones tick themselves (level 5 at level 12). Fixes from the shots: ids kept positive (FTB reads them as signed), every quest has an icon (the default was wheat), milestone tasks show their quest's icon, the hunter XP reward shows an XP bottle instead of a command block. Shots in `docs/shots/quests/`. The fixed book was copied into the pack on the owner's "get to it" (backup `backups/ftbquests-before-fix-*`).

## Quiz, round 3: side books (2026-12-21)
- **Smithing: every station**, one quest each with what it does: Material Grader, Salvager, Alloy Forge, Starlight Charger, and the expansion's Infernal Kiln, Salvage Grinder, Conductive Anvil, Abyssal Crucible, Tidal Basin.
- **Cooking: hunter meals**, a short path from simple food to feast-tier meals (Solo Leveling's meal tiers and buffs).
- **Exploring: camps, biomes, structure raids by family, the Nether and the End.** The owner asked about adding Oh The Biomes We've Gone and Regions Unexplored; the biomes part waits on that answer.
- **Dragons: every dragon**: hatch and tame all eight kinds, with their eggs, binders and armour sets.

## Built: side books (2026-12-21, Solo Leveling 2.33.1)
A second chapter group, "Side Books", under the main road. 135 quests in all (main road 58).
- **The Smithy** (10): Material Grader, Salvager, Alloy Forge, Starlight Charger, Salvage Grinder, then the four elemental stations side by side (Conductive Anvil, Abyssal Crucible, Infernal Kiln, Tidal Basin; each finished by the expansion's own station advancement), ending at Equilibrium Alloy.
- **Hunter's Kitchen** (8): knife, cutting board, cooking pot, a stew (Comfort), a hearty meal (Nourishment), Croptopia's frying pan, an optional supreme pizza, a feast. The quiz option said "Solo Leveling's meal tiers"; there are none, so the path uses Farmer's Delight's own buffs instead.
- **The Wide World** (31; since 2.34.3 five raids are of the drakes family and sixteen of the forest family, the owner's pick of 2026-12-21, so all eight family quests can be done): camps 1, 3, 10 and 20; a raid of each of the eight monster families (open from the start) leading to "Seasoned Raider"; twelve optional rare lands (six Terralith, six Regions Unexplored); the Nether, a fortress, a bastion, the End, an End city, an elytra.
- **Dragonkind** (28): for seven kinds egg, hatch, tame; the Nulljaw tamed in the wild; "Master of Dragons" for all eight; then the Draconic Crucible, Dragonheart alloy, Worldroot, Blood Tempest and Dragonlord sets.
- New milestones in Solo Leveling for them: `camps_3/10/20` (counter `camps.secured`, kept through a guide reset; written since 2.34.2, with `guide.camps` counted for camps secured before that) and `raid_<family>` for the eight families (counter `raid.cleared.<family>`, written when a raid is cleared).
- Every item, advancement and biome id in the book was checked against the pack's jars before install.
