# Quest book (FTB Quests)

**Rewritten 2026-12-24: the book as it is now is in `docs/STORY.md`. What follows is history.**

## The System look (2026-12-27, branch `claude/quest-look`, Solo Leveling 2.85.0)
The owner: the quest menu is "kinda ugly imo", a quick UI overhaul. This replaces "Look: plain guide" of quiz round 1 below for the drawing only; the words, ids, progress and rewards of the book are untouched. Purely client-side.

How it is made: `QuestSkin` draws (on top of `Ui`, the System window's helpers and colours), the hooks in `com.sololeveling.questmixin` call it in place of FTB Quests' own drawing, `assets/ftbquests/ftb_quests_theme.txt` holds the colours and icons FTB still draws itself, `tools/GenQuestSkin.java` makes the node plates and glyphs (`textures/gui/quest`). The hooks have a mixin file of their own that is not required: without FTB Quests nothing loads, and if a later FTB version no longer fits, a hook falls away and that part keeps FTB's look instead of stopping the game. `src/ftb` holds FTB's names and signatures only, to compile against.

Choices, all the session's own picks, to be changed when the owner says so:
- **The chapter list is always there** beside the pages when the screen is at least 400 wide in GUI pixels (nearly every size and scale); before, it hid behind an arrow. The arrow in its first row puts it away until the game restarts. It takes at most 38% of the width (34% on a screen under 500 wide); a longer title is cut with dots and shows whole under the mouse.
- **Each chapter shows how far it is**: a percentage, a violet tick when done, a gold present while a reward waits, a lock while it has nothing to show. The book's first row shows the whole book.
- **The open chapter's name and progress** stand over the pages, and a key to the colours at the foot where it fits.
- **Page states**: locked slate with a lock and a darkened icon; available cyan with a slow glow; in progress cyan with a small bar; reward ready gold, pulsing, with a present; done violet with a tick. The shapes keep their meaning (six-sided story, diamond reading, gear dares).
- **An open page** is a System panel, wider than before (270 instead of 200), with its state on a tag above its upper edge, tasks and rewards in slots (gold while a reward can be taken, violet when done). Long titles break into lines; text no longer runs out of the bottom under a title of two lines.
- **In edit mode** pages and list headings keep FTB's own drawing, so its editing marks stay.
- **Left as it was**: the look of the pinned quests on the HUD, and FTB's completion toasts.

## Finished pins (2026-12-29, branch `claude/pinned-done-quests`, Solo Leveling 2.87.3)
The owner: "sidebar quests are completed but dont go away". FTB lists every quest pinned by hand, done or not, and counts on the pin being taken out in the moment the quest is done; a pin that outlives that, or is set on a finished quest, stood there for good. `PinnedTrackerMixin` passes over finished quests, so the list holds open ones only and goes away when none is left. Choice, to be changed when the owner says so: a finished quest leaves even while its reward still waits; the book shows the waiting reward in gold. The pin itself is not deleted, so a quest that is reset stands in the list again.

Pictures: `gradle --offline -PwithQuests runQuestShotsClient -Ponly=01-act-1,page-aw_start-wide` (without `-Ponly` all of them); `-wide` is GUI scale 2 in the large window, `-small` GUI scale 2 at 854 by 480.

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

## The Boss Killing Guide comes with the quest book (owner, 2026-12-27: "add the boss manual along with the other spawn books")
Since 2.85.0 the guide is inside the mod (`src/main/resources/data/boss_guide`), so every server that runs the mod gives it. Before, it was a loose data pack in the owner's own profile, which a server did not have.
- **Once per hunter, on joining**, in old worlds too: the advancement `boss_guide:spawn_loot`. The ids are the loose data pack's, so a hunter who has the book from it gets no second one, and the two can be there together (the loose one then wins, with the same book).
- Another one: a book and an iron sword, or `/function boss_guide:give` (operators).
- The book's text is made on branch `claude/boss-guide-spawn` (`boss-guide/MakeBook.java`). After a change there, copy its `boss-guide-datapack/data/boss_guide` here.
- **The server needs the new jar for this**; a player's own jar does not matter for the book.
