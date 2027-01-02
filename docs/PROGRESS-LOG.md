# Progress log

Newest entry first. One entry per clean-up or milestone: what was true on GitHub at that moment. The running state is in HANDOFF.md; this file is the history.

## 2027-01-01, evening: fair fights, late chapters finished, who is who (branch `claude/campaign`, nothing installed)
Learned: a robot that cannot die says nothing about a fight; a simulated hand that misses signs, reacts late and lands only some blows found two bosses nobody clumsy could pass, and a crash when a falling slate brought the hunter down. A check that is skipped quietly looks like a check that passed: count that it ran. Two people with places side by side still end up in each other, because each stops a little short.

## 2027-01-01, overnight: all eight chapters have a foundation (branch `claude/campaign`, nothing installed)
Built by one builder per chapter, joined by the lead, 12 tests in games of their own. Learned: random affixes can land on a story boss and heal it faster than it is hurt (now nobody of the campaign gets any); cloth and tents of stacked wool look cheap, thin hanging sheets do not; making new land is what freezes the game, not building, so the map is to be shipped finished; a fixed wait in a test becomes a random failure when the PC is busy, so wait for the event.

## 2027-01-01, day: second rounds, the finished map, the whole pack (branch `claude/campaign`, nothing installed)
Learned: the map's freezes of up to 82 s came from Better Snowy Biomes (512 `fillbiome` functions every 90 s), which the normal pack has too; `Calm` leaves them out during the campaign. Solo Leveling's wounds do fixed damage on top of blows measured in shares of health, so the story's creatures leave none. Each HUD layer lies 200 further to the front, so with many mods a fixed depth ends up behind the eye: title cards were invisible in the pack alone. `Ride` loaded the world's middle every five seconds with nobody near. A view is square: round strips of made land leave its corners empty. Never delete regions of a map whose saved data says something stands there: make it new. Two of four red checks in the first whole run were the test looking at the wrong moment, and one was a test game that runs faster than the land's people are read.

## 2027-01-01: the campaign begins to be built (branch `claude/campaign`, nothing installed)
A third mod, `hunter_campaign` in `campaign/`: Tess, talks with answers, goal line, journal, title cards, Ruddock. Seed 3220 chosen from 24,000. Learned: a FakePlayer neither dies nor teleports nor can be hurt unless told to (`RuddockTest.Hunter`); Solo Leveling builds round the centre of a flat test world, so a field at y 100 is not bare; NeoForge ignores the amount passed on by an overridden `actuallyHurt`.

## 2026-12-30: rank trials without the boss raid (2.93.3, branch `claude/trial-only`, installed 15:05)
Asked for by the owner after a B trial that needed a boss raid sent them round the map. `Trials.needsBossRaid`, the record `raid.boss.best`, the locked chip and its messages are gone. Boss raids keep their drops. Self-tests: server 2366/0, client 486/0. Learned: with all 48 gates laid, the test server can run out of heap while saving its world after the checks, and Gradle then says FAILED; read the PASSED line.

## 2026-12-29: the dragon damage fix joined with `/mount`, pets and calm rings (2.93.1, branch `claude/dragon-fix-joined`, installed 23:56)
Learned: three self-test checks failed at random, none of them the game's fault, all settled. The grown dragon was fed while its owner was still level 1 from the young one's turn (it shrank when its 40-tick look fell there); Lord Crake could have stepped out of sight of the hunter; a stray zombie in reach was counted by Twin Tempest's cuts.

## 2026-12-29: `/mount`, and mounts through waystones (2.93.0, branch `claude/mount-call`, installed 23:23 joined with 2.92.0)
Asked for by the owner. `docs/MOUNTS.md`. `runMountCheckServer` with the real Saint's Dragons and Waystones: 123 passed, 0 failed: all eight dragons from another dimension, four mounts out of unloaded land and that land looked at again, six ridden waystone trips. The full self-test with real dragons: 1599 passed, 2 failed on the joined version, and the same 2 fail on the installed 2.89.0 without this change: Atroxiia is not healed by the food the check gives it, and a fire burst does about 100 where the check expects about 75 (`SelfTestDragons`).
Learned: in a self-test the overworld counts as the Spire's space, so `Floors.strays` sends every survival player home once a second; and a test server's ticks run flat out, so waiting for land to load needs real time.

## 2026-12-29: the two failing dragon checks settled (branch `claude/dragon-selftest-fix`, not installed)
Fire burst: a fault in the mod. A tamed dragon's blows that name nobody passed over the defence of creatures from level 50 on; now they meet it (`Mobs.onLevelledDamage`). Atroxiia's food: a fault in the test. The dragon mod takes no food from the owner of an Atroxiia without a saddle; the test now saddles it. The server self-test with the real dragons, without the gates: 1508 passed, 0 failed.

## 2026-12-29: pets safe from their hunter, in the party list; the dragon's bar off the health bars (2.92.0, branch `claude/pets-in-party`, installed 23:18 with the calm rings)
Asked for by the owner. `docs/PETS.md`, tests and pictures there.

## 2026-12-29: tamed dragons grow with their owner (2.89.0, branch `claude/dragon-pets`, installed 16:23 untested)
Asked for by the owner ("Build it"). `docs/DRAGONS.md`. Compiled; tests with real dragons owed.

## 2026-12-29: every weapon skill has its own first-person motion (2.88.0, branch `claude/melee-moves`, installed 12:49)
Punchy draws the first-person arms and never heard of Spell Engine's skills. 2.87.1 (never installed) borrowed Punchy's clips; 2.88.0 has 37 clips of our own. `docs/CLASSES.md`, "Weapon moves".
Owed self-tests run: Solo Leveling 1339 and Vael 20, Silent Gear Expansion 2.9.0 all twelve parts, none failed. With `-PwithSpells` the Gradle task still ends as failed: Silent Gear's own game test `fastweaponsscaleenchantmentdamage` expects the flat vanilla Sharpness, and Rogues & Warriors makes it 8% attack damage a level. Not a fault of ours.

## 2026-12-29: rogue and warrior skills learned from scrolls, held by Silent Gear weapons (Silent Gear Expansion 2.9.0, branch `blade-skills`, installed 2026-12-29)
`docs/MAGIC.md`, section 2.

## 2026-12-28: Silent Gear katanas and four more get their moves; moves cost mana (2.87.0, branch `claude/melee-moves`, installed 2026-12-29)
`docs/CLASSES.md`, "Weapon moves". Compiled only.

## 2026-12-28: any two melee weapons as a pair, two-handers too (2.86.0, branch `claude/dual-wield-all`, installed untested on the owner's word)
`docs/CLASSES.md`, "Any two weapons". New: checks and pictures against the real Better Combat (`-PwithSpells`, `-Ppairs`).

## 2026-12-28: the last Reward Box of a stack keeps its loot (2.85.1, branch `claude/box-loot`, not installed)
Found from play on the server. `docs/GEAR.md`, "Reward Boxes".

## 2026-12-27, 22:55: the quest book in the System's look, the boss guide in the mod (2.85.0, branch `claude/quest-look`, installed 22:51)
First seen in a game this evening; three things fixed from the pictures (tag over the page's title, chapter names cut at GUI scale 3, room above a tall page). The Boss Killing Guide moved from a loose data pack into the jar, because the owner's server never had it. Server self-test without the gates 1268 passed, 0 failed; client 486, 0. `docs/QUESTS.md`.

## 2026-12-27, 21:30: the Mage's System skills up, scroll spells dearer (2.84.2, branch `claude/mage-minus-ten`, installed 21:12)
Skills x1.75 to x8 except Last Word, mana of cooldown spells grows with the pool. `docs/SKILLS.md`, "The Mage". Compiled only.

## 2026-12-27, 21:15: the Mage a tenth weaker (2.84.1, branch `claude/mage-minus-ten`, installed 21:09)
All of a Mage's damage times 0.9 (owner). `docs/SKILLS.md`, "The Mage". Compiled only, on the owner's word.

## 2026-12-27, 21:00: the descent harder and its levels faster, joined with what is installed (2.84.0, branch `claude/joined-2.84.0`, installed 21:06)
The harder descent (2.82.6: twice the health and 15% more damage; the First Patient three times and 1.5 times, and he fights differently) with the party's friendly fire and the health bars, and new levels on the owner's word: 200 on floor 10, 250 on floor 20, the bosses' health as it was (`docs/GEAR.md`, last section). Final code: server self-test without the gates 1265 passed, 0 failed; with the spell mods 1264, 0; client 486, 0. No floor fought at the new levels.

## 2026-12-27, 20:35: party members cannot hurt each other (2.83.1, installed 20:51)
Nothing had ever asked about the party when one player hit another. One check now, for every mod's blows, with small ones for what damage does not cover (`docs/PARTY-FRIENDLY-FIRE.md`). Joined with 2.82.5 the same evening; on the joined code the server self-test without the gates 1263 passed, 0 failed; with Spell Engine, Better Combat, Wizards and Paladins 1262, 0. Real blows between two hunters who can be hurt; no two real players yet.

## 2026-12-27, night: health bars over creatures (2.83.0; installed 20:53 as 2.83.2)
A whole bar over what is aimed at, a small one over what was just wounded, up to 128 blocks and never through walls; on the HUD, from the values the game sends anyway. Self-tests passed (server 1204, client 486). `docs/HEALTH-BARS.md`.

## 2026-12-27, evening: the river's guard, and a way back up from floor 20 (branch `claude/void-way-home`, not installed)
Hollow Crown 0.21.1: the Void Blossom bars the causeway from west, east and south, the Frostmaw from the north. Solo Leveling 2.82.2: after the last fight the lift comes down to the hunters. Choices: `docs/floors/20-first-patient.md`, last section.

## 2026-12-27, 20:16: 2.82.4 installed, enchantments end at level 10
Lower tops where further levels do nothing (Protection 5), and Protection stops at most 70% of a blow for a hunter instead of 80%. `docs/ENCHANTMENTS.md`. Compiled only, on the owner's word.

## 2026-12-27, 17:05: Fire Hydra toned down, no Guardbreaker on staffs (2.82.1, installed 17:37)
Hydra 61,265 to 41,004 a cast on the bench of `docs/balance/spells.md`; the owner asked for "a bit". `Mobs.guardbreaker` answers 0 for a staff, and the expansion's staff is off the enchantment's list.

## 2026-12-27, 12:01: 2.81.0 and Hollow Crown 0.20.0 installed
The night's joined work (306f384c): wasteland, valley, story and quest book, party ping. Passed on both PCs (`docs/test-results/2026-12-27-tonight.md`). Needs a new world. Backup `before-sl-2.81.0-hc-0.20.0-20261227-1200`.

## 2026-12-27, 06:30: everything of the night joined once, as a trial (branch `claude/tonight-trial`, not installed)
Six branches on `gates-next`, later the Westgate, the barrow, the second Lord, the great baskets and seven more places of the ash; 96 pieces lie in their places. Found on the way: the first Lord's helpers stayed behind when he left (mended by its own session).

## 2026-12-27, morning: the story's pieces 6 and 7, and two real players (branch `claude/story`, not installed)
Camps and today's ash have their pieces (87 of 124 in the world); gates are remembered by kind, with five pages and 48 lines in Records; pages of later acts and floors stay out of the book until their turn. Two connected games in one party and one team: 25 checks passed. Found on the way: FTB counts a page only once all pages before it are done, so a chapter that waits for another now waits for the deed, not the page. The whole pack started once in the test copy with a new world: places, Records and the book look right with its fonts and shader, no error lines from our code but FTB's missing creature icons.

## 2026-12-27, morning: the quest book's new layout (branch `claude/story`, not installed)
The Story stands first, as a line of acts (29 pages now, 41 when all is built); 23 chapters, 242 pages, every old key kept. `Milestones.award` for deeds that others see happen. `docs/story/BUILT.md`.

## 2026-12-27, night: the story's first five pieces built (branch `claude/story`, not installed)
Reading pages, Records and envelopes; the second edition of the quest book; the Citadel's 26 pieces, 15 loose leaves, ten pieces at camps and in the ash; eleven questions. Solo Leveling 2.81.0, Hollow Crown 0.19.4. `docs/story/BUILT.md`.

## 2026-12-27, 02:55: the story and the second quest book, written
In `docs/story/` on `claude/story-lore-82d3de`: 124 written pieces, 316 quest pages with a story section of seven acts, the plan for building them. Made for several players. Nothing built or tested. Spoilers: not for the owner.

## 2026-12-27, 03:46: 2.79.3 installed, stronger scroll spells
Cooldown spells of a Mage do twice as much; the bolts of Arcane Barrage and Fire Hydra and the fists of the Frost Elemental count as the summoning spell. Self-tests 1,046 and 426 passed (the client's on 01f57db1), measured in the whole pack. Backup `before-sl-2.79.3-20261227-0350`.

## 2026-12-27, 02:45: 2.79.2 installed, fuller gate chests
Passed in the light game and the whole pack. Holds measured there with an ordinary hunter of the rank: with the old rule C and B were lost, with 2.79.1 won with 33 to 60 of 100 left; two of rank S went from 14 and 20 to about 90. Backup `before-sl-2.79.2-20261227-0245`.

## 2026-12-27, night: the frame for the wasteland's new places and Lords (branch `claude/wasteland`, not installed)
Hollow Crown 0.20.0 and Solo Leveling 2.80.0. Places and Lords are found by class name, so sessions can build them side by side; the first beacon stands; how to add more is in `docs/overhaul/wasteland/HOW-TO-ADD.md`. The drawing tool `render-valley.sh`, and with it `check-all.sh`, had been broken since `RenderCitadel`'s height line changed; mended. Later the same night: two regions (ash and valley) with stores of their own, any creature as a ground's boss with settings and hooks for a rule, and `Explored`, which remembers for each hunter the places seen, lamps and Lords beaten.

## 2026-12-27, 00:48: 2.79.1 installed, the mended holds
All 32 holds won by one hunter in the light game; easy in the whole pack, being measured. Backup `before-sl-2.79.1-20261227-0048`.

## 2026-12-26, 22:44: 2.79.0 installed, all 48 gates
The 23 newer gates join the first 25, after two passed runs of the whole pack (N5 in `docs/gates/TESTS-NEXT.md`). Backup `before-sl-2.79.0-20261226-2244`.

## 2026-12-26, 22:18: Party Map 1.0.0 installed
The add-on that shows party members on Xaero's minimap and world map, beside 2.78.0. Two test clients: 44 of 44. Backup `before-party-map-1.0.0-20261226-2217`.

## 2026-12-26, 19:45: 2.78.0 installed, the first 25 gates
Tested on the testing PC: self-tests 5 of 5 without a failure, client 425/0, s1 and a1 won, a gate the world placed by itself found, entered, won, chest and way home, all 16 bosses of other mods tried. One whole-pack run found no gate because its spot was all water; the test was mended, not the mod. After the tests only the version label in `neoforge.mods.toml` changed (it still said 2.77.1). 236 active jars, 15 worlds backed up. Not checked: a person playing, two real PCs, shaders.

## 2026-12-26: 48 gates designed, their base compiled (branch `claude/gate-worlds`)
The owner asked for the gates to be overhauled as the floors were, then for more than eight of them, "maybe 8 gates per rank". Written: the rulebook, eight pictures, the shared base (`GatePlan`, `GateStage`, `GateLord`, `GateLaying`, `GateStone`, `client/GateSky`) and a sample gate. The save holds the place in unused bits, so gates already found stay as they are. Nothing run in a game.


## 2026-12-26, 13:58: 2.77.0 and the expansion 2.8.1 installed

The Support Mage, no boss limit for a Mage's magic, and the starter kit command, on the owner's yes. Both jars compared with the tested ones; 236 active jars; 15 worlds backed up. Not checked: shaders (owner's choice), two real PCs, a person playing.

## 2026-12-26: a Mage chooses attack or support (branch support-mage, installed 13:58)
Owner: "let's have an attack mage and support mage". Six new skills, healing by share of the target's health, shields, one hymn for the party. `docs/SKILLS.md`. Two real players found what stand-ins could not: close by, looking a friend in the face missed them.
## 2026-12-26: Guardian, Berserker and Blade Dancer get skills and gauges, no stat buffs (O25), not installed
Built first with blows x1.4 to x2.1 from paper sums; the owner: "variety change is good, buit the stat buffs need to be reverted". Taken out the same day. Measuring then showed that the new skills alone doubled the Blade Dancer, so they were cut to about a third more on one creature. `claude/support-mage` (2.77.0) merged in the same afternoon: server self-test 999/0, every skill's place pinned. The self-test's camp check now clears the spot of its fire: the test world is kept, and a gate stone could stand there. Pictures: `gradle --offline runClassShotsClient` (-Ponly=warpath,gauge for some). `docs/CLASSES.md`.

## 2026-12-26, 12:22: 2.76.0 and the expansion 2.8.0 installed
All of T35 passed: self-tests 930/0 and 381/0, two players 170/0, floors 10 and 20, the Citadel, 13 bosses, 406 creatures (the last 67 twice). Two lessons. A creature removed while it possesses a hunter leaves them unhurtable (Alex's Caves' Watcher), which made 67 creatures look harmless. Legendary Monsters' full bosses ignore a refill of their health between blows, so a long trial kills them.

## 2026-12-26: every creature hits 20% harder
Owner: "Upgrade the damage more it's still too low, 20 percent increase across all". One number, `Mobs.HARDER`, on top of the mob overhaul. Not installed, not played.

## 2026-12-26: the Mage is whole (O22), not installed
Owner: "we need to full flesh the mage system". Built, measured with real spells from a real staff and seen in a small test game. The measuring run found three faults that the self-tests could not: spells around the caster were free, a long beam let the posture it had taken drain away, and lightning bolts had a black box behind them. `docs/SKILLS.md`, `docs/MAGIC.md`, `docs/balance/spells.md`.

## 2026-12-26: the old class gear can be retired (branch old-gear, not installed, switch off)
One switch (`config/solo_leveling-old-gear.toml`, `retire`) takes 279 old pieces out of crafting, loot, trades and the item list; owned ones keep working and can be turned into runes in a crafting grid. The jobs chapter of the quest book asks for the new magic, ids unchanged. List, choices, check and open points: `docs/MAGIC.md`, "Old gear". Checked without a window: 23 of 23, self-test 823 of 823. Silent Gear beside the class mods: the red card failure was luck in its own test, and Sharpness V adds 40% to its weapons.

## 2026-12-26: first real-game check of 2.76.0 finds the Skyforged bow far too strong
Self-tests 819/0 and 338/0 (nine checks followed the doubled health). In the whole pack a Ranger's full draw with a Skyforged bow and Power 10 did 2,449 to 7,850, not the 980 to 1,430 worked out: Silent Gear's bows lack `ranged_weapon:damage`, so Ranged Weapon API raised the arrow's speed with Perception but never took that off its damage, and the skills that grow with the bow had nothing. `Archery.ranged` gives such bows the plain 6 (crossbows 9). Doubled health, Saint's Dragons, golems and the draw time (1.75 times) hold in the game. The same day the owner chose runes for the one magic system (docs/MAGIC.md).

## 2026-12-26: bosses may lose 3,500 a second, and the tests may run
Owner: "the boss damage limit per second needs to go to 3.5k", from 800 and more a swing in play. Rangers draw 30% faster. Then: "queue the tests": the hold on T29 to T33 is off, T34 is new.

## 2026-12-26: Ranger three times as strong, Power mended (into 2.76.0)
Owner: "1-2k per hit" with a Skyforged bow, Power 10 and 100 Perception. Worked out at 980 to 1,430 a full draw, up to 2,070 with mastery and combo. Power did nothing on full draws in this pack (Ranged Weapon API) and far too much on quick ones; both mended. `docs/SKILLS.md`. Compiled only.

## 2026-12-26: the mob overhaul is whole (Solo Leveling 2.76.0)
All 26 branches merged: floors 1 to 9 and 11 to 19, the Head Surgeon, the First Patient, the Citadel's creatures and the jobs for other mods' creatures. With it: twice the health for every hostile creature (owner: "double the health of EVERYTHING"; Saint's Dragons left out), golems and other guards with the land's level, and the last three blows above 1.6 brought down to it (floor 4 Hook, floor 6 Round, floor 9 Rail). Compiled only: no self-test, no game, not installed.

## 2026-12-25, 23:55: three waiting updates installed

Silent Gear Expansion 2.7.0, Solo Leveling 2.73.0 and then 2.74.0 with Hollow Crown 0.19.3, by themselves once the game was closed. Old jars are `.jar.disabled`, 236 active jars before and after. Not run in a game.

## 2026-12-25: the party lift (Solo Leveling 2.75.0), and why the mobs feel soft
Owner: "elevator not tping people in party", then "thre party leader will say yes and then the others ready up and everyone is taken to the elvator and then to the next floor". Built, compiled, not installed, not run. The cause: only the hunter who pressed yes rode, and whoever came by /tp counted for nothing. bete was left on floor 10 when it closed and fell into the void.
Owner, the same evening: mobs and bosses hit too softly, push too little, areas feel off, the boss follows one player. Causes and the plan: `docs/MOB-OVERHAUL.md`. Nothing of it is built.

## 2026-12-25: no fall damage after a double jump (Solo Leveling 2.73.0)
Owner: "remove the fall damage from double jumps too". The landing after an air step, or after the jump of the Air Jump enchantment, costs no fall damage from any height, until the hunter touches ground, water or a ladder. The Dragonlord set keeps its own rule (none up to 16 blocks). Built, not installed, not run in a game.

## 2026-12-25: the enchanting table without a limit (Solo Leveling 2.72.0, Iron Bookshelves)
Every shelf counts, and strong offers roll past the maximum, about one level per 10. Built and worked out against the pack's enchantments. Installed 14:03, not run in a game.

## 2026-12-25: no enchantment limit (Solo Leveling 2.71.0)
Equal levels combine past the maximum on an anvil, never "Too Expensive"; 65 that break higher up stay capped. Quark's tomes and puzzle table went off with it. Installed 13:57, not run in a game.

## 2026-12-25: Quark trimmed
17 features the pack has twice, never uses or does not need, and the food tooltips, are off. `docs/QUARK.md`. Not run in a game.

## 2026-12-25: fewer, better enchantments (Solo Leveling 2.70.0)
Owner: "no overlaps or stupid enchantments just cool ones", then "yes thats perfect" to the list. 75 of about 233 no longer turn up at the table, in trades, loot or smithing; gear that has one keeps it. Installed 13:49, not run in a game. `docs/ENCHANTMENTS.md`.

## 2026-12-25: rarer ores eased (Silent Gear Expansion 2.6.2)
Built and pushed (`osta42/sgexpansion`, branch `trim-content`), installed in the owner's pack 13:51, not run in a game. Voidstone and Ember Vein as rare as Stormite, ancient debris twice as common; end of `docs/GEAR.md`.

## 2026-12-25: six mods added to the pack
Better Block Entities 1.3.5, Flerovium 1.2.1 beta, Noisium Forked 2.7.0, ModernFix 5.29.1 (for 5.28.0), Dynamic FPS 3.11.4, Visual Workbench 21.1.2. Checksums right, requirements met, no declared conflict; not started in a game.

## 2026-12-25: only the System's boss bar (Solo Leveling 2.69.3)
Installed in the owner's pack 13:38, not run in a game before. The testing PC found the same cause by itself (T26 on 2.69.2); an Aptrgangr placed by hand has no bar because only the castle's own get one with their level.

Owner: "disable the mod boss bar and only use the system boss bar". The entry of 2026-12-19 was wrong: Legendary Monsters and Mowzie's Mobs listen at HIGHEST too, are registered earlier, and drew their own bar. So the Paladin showed his mod's bar and ours, and 2.69.1/2.69.2 would have taken ours away. `ClientHooksMixin` now draws the System's bar before the event goes out. Threateningly Mobs' two pictures are switched off (`SaintBarMixin`) and its two bosses get a real bar. Compiled only; tests ended by the owner.

## 2026-12-25: T25 not passed, mended (Solo Leveling 2.69.2)
Punchy makes ten keys only after the pack's list is read, so they never got its values (H opened no Hunter Board for a new player), and our early save dropped their saved lines. Late keys now get the default when they are made, the move is repeated and saved once loading is over, and the false red marks are gone. Compiled only; T28.

## 2026-12-25: one boss bar per boss (Solo Leveling 2.69.1), six mods to try
Owner: "i shouldnt need to see 2 boss bars". `CitadelSpoils.NO_BAR` wrongly held the Possessed Paladin, whose mod has a bar. `BossBars` now also leaves out a second bar for a creature that has one, keeps a bar's creature when the bar changes its name (the Paladin's does, which would bring up the target frame as well), and draws a nameless second gauge (Maledictus' rage) as a line under his bar. Compiled only; T26. T27 tries five performance mods and Visual Workbench (`docs/MOD-TRIALS.md`).

## 2026-12-25: the pack's default keys (Solo Leveling 2.69.0)
The owner asked for default keys for everyone with the pack. They are in `pack/config/hunter-pack-keys.txt`, read by Solo Leveling; details and picks in `docs/KEYS.md`. Found on the way: the dragon's Ctrl keys of 2026-12-24 take skill 2, the weapon art and Curios from a hunter who sprints with Ctrl. Compiled, and the old key files replayed through the rule without the game (5 keys move in the owner's file, 34 in the pack of 2026-12-16, none left over). Not run in a game: T25. Not installed.

## 2026-12-25: three Citadel bosses lost hardly any health (Solo Leveling 2.68.5)
The testing PC found that the Possessed Paladin, the Cloud Golem and the Obliterator lose 22 to 33 health a second, though the damage event says 1,290. Legendary Monsters counts a blow on them while it is still coming in, with its old limit, before gear, passives and our limit a second, and throws away what the game takes off at the end. `BossCapMixin` now lets the end count, as for every other creature. eddiespc's "passed" in T23 was wrong: it read the event. T24 passed on the testing PC the same day: 1,235 to 1,288 health a second. The version in `neoforge.mods.toml` had been left at 2.68.4 and was raised afterwards (label only). Lesson: a boss test compares health before and after.

## 2026-12-24, night: the ending's flowers thicker (Hollow Crown 0.19.2)
Owner: "Make them thicker". 74 in a hundred grass blocks in the open instead of 41, some drifts nearly solid white, under the trees as before. Queued as T21. T15, T16, T17 and T20 passed on eddiespc; three quest book texts mended (the End opens at 60).

## 2026-12-24, night: T5 read
All 158 Citadel chests pass in the whole pack (on 2.46.0). Hollow Crown called itself 0.16.1 in the game; its `neoforge.mods.toml` now says 0.17.1.

## 2026-12-24, night: one test round on the newest version (Solo Leveling 2.68.1, Hollow Crown 0.19.1)
The owner skipped the rest of the 2.56.0 tests. The fog wall is mended under Bliss (P19), the boss trial leaves by the boss's own road and notes who heals a boss. `claude/player-update` is in `claude/floor-plans`; T15 to T20 queued.

## 2026-12-24, night: hardly any told story (Solo Leveling 2.68.0, Hollow Crown 0.19.0)
The king's bell is heard, louder inwards and downwards, and stops for good at the end; the Stillvale flowers afterwards; a bell by each fallen boss of the Citadel calls it back. The story lines per land and floor are gone, the book has one short line at most. Floors 2, 12, 13 and 19 are seen to their far end. Checklist P17 and P18, docs/STORY.md. Compiled only, queued as T15 to T18.

## 2026-12-24, night: the king who would not die (Solo Leveling 2.67.0, Hollow Crown 0.18.0)
A new storyline, a new quest book in which nothing is mandatory, and new names: the Hollow Crown is shown as Kingswake. The world is an ordinary forever world after the ending. Bosses no longer roll Regenerating. Checklist P15 and P16, docs/STORY.md. Compiled only.

## 2026-12-24, night: the Job Change Rune (Solo Leveling 2.66.0)
A hunter can leave a job for another by a rune and the new job's trial. Checklist P14. Compiled only.

## 2026-12-24, night: fighting styles, stronger skills and magic (Solo Leveling 2.65.0)
Damage skills are worth 3 to 9 sword hits, spells do 2 to 3.5 times as much, the Mage is frail, the Ranger stronger, and a job deals 40% outside its style. Echo Edge and Severance no longer count twice. Checklist P13, docs/SKILLS.md. Compiled only.

## 2026-12-24, night: the Mage's skills count staff power (Solo Leveling 2.64.0, Silent Gear Expansion 2.6.1)
Arcane Lance and Rimebind grow with the staff in hand, a spell mod's or Silent Gear's. Checklist P12, docs/SKILLS.md. Compiled only.

## 2026-12-24, night: Silent Gear Expansion trimmed (2.6.0, with Solo Leveling 2.63.0)
Its five bosses and 39 filler materials are out, their drops come from Cataclysm's bosses, the five endgame quests are about those. Checklist P11, end of docs/GEAR.md. Compiled only.

## 2026-12-24, night: the End at level 50, enderman farms (Solo Leveling 2.62.0)
Checklist P10, end of DESIGN.md. Compiled only.

## 2026-12-24, night: dungeons and sealed gates 15% more common (Solo Leveling 2.61.0 and pack config)
Gates: new odds in `SealedGates`, checklist P9, compiled only. Dungeons: `pack/config/sparsestructures.json5` from `tools/DungeonRate.java`; checklist P8. Not tried in the game.

## 2026-12-24, night: monsters follow the map (Solo Leveling 2.60.0, branch claude/player-update)
Levels by region from 30,000 blocks in, hunters start there; no limit on a blow against bosses, 1,250 a second kept by our own mod. Compiled only.

## 2026-12-24, night: stats without a cap (Solo Leveling 2.59.0, branch claude/player-update)
Ranks past 100 give half; Agility stays at 100; a refund keeps quest and trial points. Compiled only.

## 2026-12-24, night: stat points from quests and trials (Solo Leveling 2.58.0, branch claude/player-update)
A daily quest gives a third of a level's points, a trial a whole level's. Compiled only.

## 2026-12-24, night: armour against the Citadel (Solo Leveling 2.57.0, branch claude/player-update)
Armour and Protection stop at most 70, 80 or 90% of a Citadel or descent blow by the armour's grade. Kept off `claude/floor-plans` until the test queue is done. Compiled only.

## 2026-12-24, night: work balanced, refining to S (Solo Leveling 2.56.0)
Smithing, taming, fishing and logging pay more; farming (two levels a day) and smelting (one) have limits of their own; the Refinery goes to A and S. Compiled only, not installed.

## 2026-12-24, night: 100 ores a level (Solo Leveling 2.55.0)
Work pays shares of a level at any level; mining without a limit, the rest up to a level a Minecraft day. Compiled only, not installed.

## 2026-12-24, night: T6 and T7 on 2.51.0 read (Solo Leveling 2.54.1)
Server 777 passed, 2 failed, client 335 of 335; both floor bosses won and their chests right. The two failures were checks with old numbers (mana per Intelligence, floor 1 at the hunter's level), both corrected. The floor menu writes XP from 10,000 on as 31.7k, so it no longer runs into "Reward".

## 2026-12-24, night: damage limits 1,250 (Solo Leveling 2.54.0)
Ignis, Maledictus and the descent's two bosses lose at most 1,250 a blow and a second; the Paladin and the Abomination 1,000 a blow, the most their mod allows. Compiled only, not installed.

## 2026-12-24, night: the descent's bosses above Maledictus (Solo Leveling 2.53.0)
Their health and heaviest blows are tied to his for any hunter. Compiled only, not installed.

## 2026-12-24, night: stats to 100, bosses scale like mobs (Solo Leveling 2.52.0)
All five stats fill by level 117; spent points come back once. Every boss climbs like the mobs. Fixed a self-test left wrong in 2.49.0 (mana for 5 Intelligence is 40). Compiled only, not installed.

## 2026-12-24, night: floor 1 a little stronger than the castle (Solo Leveling 2.51.0)
The descent's creatures get health and attack by rank, each just above its castle match on floor 1. Compiled only, not installed.

## 2026-12-24, night: 300% at 60 ranks, no swiftness (Solo Leveling 2.50.0)
The owner's numbers. Old hunters lose the saved walking speed at login. Compiled only, not installed.

## 2026-12-24, night: stronger stats (Solo Leveling 2.49.0)
Vitality 150 health when full (was 30) with healing out of a fight; the other four about +50% a rank. Points already spent count at the new values. Compiled only, not installed.

## 2026-12-24, night: the descent follows the hunter (Solo Leveling 2.48.0)
Floors and Citadel rise with a hunter above their level; descent bosses, elites and least blows raised by a worked-out table (end of GEAR.md). Compiled only, not installed.

## 2026-12-24, later still: Citadel bosses into the hundreds (Solo Leveling 2.47.1)
Three of the six never used the attack they were given (their mod writes fixed numbers). Now 21,000 to 25,000 health (owner's range; 30,000 to 50,000 for a moment before) and 150 to 180 attack; every castle and descent monster does at least 50 a blow. Compiled only, not installed.

## 2026-12-24, later: Reward Boxes grow with the hunter's level (Solo Leveling 2.46.0)
The owner: "reward boxes are terrible past the first day of playing so make them scale with teh player level". Seven steps, by the level at opening. Pushed on their word; compiled only, not installed.

## 2026-12-24, 15:31: Solo Leveling 2.42.1 installed
By the quality check's session, on the owner's yes there. Checked here afterwards: the jar, 226 active mods, the backup, view distance 8, limits 500. The owner also said "Yes, just those": floors 11 and 15 ask for 10 chunks by themselves (2.45.0, compiled only, test T12).

## 2026-12-24, evening: better loot in the Citadel and on the lift's floors (built, not installed)
The owner: "make the citadel loot stronger and add more chests, some with weaker loot some with stronger loot. exploring it isnt very rewrading" and "yes better floor rewards". Hollow Crown 0.17.0: 158 Citadel chests instead of 93, 14 of them hidden hoards. Solo Leveling 2.43.0: every kind of chest raised; 2.44.0: a chest on each of the 18 ordinary floors, both floor bosses above Maledictus, and the cut-off solo text in the floor menu given a third line. 2.43.0 passed the castle check and 725 server checks; 2.44.0 is compiled only, its tests are T5 to T7 in the queue. Hollow Crown 0.17.1: the fog wall hides the trees behind it under shader packs too (owner: "Hide them"); compiled only, test T8. All tests run on the testing PC from now on (owner).

## 2026-12-24, 15:10: boss damage limits raised from 130 to 500
The owner: "i dont like that increase the limit to 500, i think a 500 dmg hit isnt easy to achieve". Ignis and Maledictus (a hit and a second), Legendary Monsters' mini-bosses (a hit). In the owner's pack on eddiespc (backup `before-boss-limit-500-20261224`) and in `pack/config`. Measured plain sword hits at level 100: at most about 320 with the best S-grade set, about 530 at level 200.

## 2026-12-24, 12:16: the redrawn ingots installed (Silent Gear Expansion 2.5.3)
The owner: "Install them". Ten ingot pictures; nothing else differs from 2.5.2. Backup made, 226 active jars as before.

## 2026-12-24, after the install: boss damage limits raised to 130
In the owner's pack, by the "Citadel interior redesign" session with the game closed; it reports the owner's answer: "Raise the limit". Ignis was 20 a blow and 14 a second, Maledictus 20 and 13, Legendary Monsters' mini-bosses 21. Compared with the backup: only those five values differ. The lead session's tests of the Citadel's bosses ran before this change.
## 2026-12-24, midday: whole-pack quality check (branch `claude/pack-quality-check-d8aa01`, Solo Leveling 2.42.1, not installed)
`docs/QC-WHOLE-PACK.md` worked through; findings, numbers and the owner's decisions are in `docs/QC-REPORT.md`, last section. The descent's heavy floors went from
16 to 36 frames a second in most views to 39 to 88 (floor 8 from 27 to 33 at its worst) with the same look; a camp no longer freezes the game when one comes near; H on a dragon no longer
opens the Hunter Board. The lodge camp's missing ground was slow loading on a busy PC.
Afternoon: everything about view distance measured again (the first numbers were all at 5 chunks). At 5 the far ends of the heavy halls are missing, at 8 they are there, floors 11 and 15 need 10.
In the owner's pack, on their yes: view distance 8, dragon keys on Ctrl, three emotes without a key. Tests that are left go to the testing PC.

## 2026-12-24, night: the descent's 18 floors, merged and installed
Owner: "Design 20 floor plans", "Come up with concepts for the 18", "You can code them all and test in doable batches", "It needs to be playable by tomorrow". Eighteen floors planned, built one session or helper each, merged on `claude/floor-plans` (Solo Leveling 2.42.0). Each was photographed and fought to a win in the game. Found and mended on the way: floor 17's carvings were never put up (the self-test now asks every floor for its hall); four Pages stood in a wall; floor 16's heaps were block pyramids; floor 7's water too pale; floor 14's fire like planks; the mod list named the wrong version; the shader's noon fell through the roofs (the descent now stands at midnight). A blow of 114 on floor 18 was no fault: a monster 20 or more levels above hits twice as hard. Frame rates with other tests running: 45 to 115 on most views, dips to 25 on floor 15; measure again on a quiet PC. Known: floor 5's car after the win, the stair's foot in the cathedral is dark with shaders, floors 9 and 14 are dark with Complementary.

## 2026-12-24: everything finished merged into `mc-1.21.1` (Hollow Crown 0.16.1, Solo Leveling 2.41.0)
The owner: "Merge it all", "And then install once all is merged". `citadel-interiors` (with `boss-health` and `descent-bosses`), then `claude/outer-tests`. New in the last one: the Greywaste's guards no longer burn by day (Born in Chaos has a sun rule of its own), the Nightmare Stalker no longer vanishes by day, a place counts as cleared at the last death blow, a group that lost a guard while land was loading is made whole; no hard lines inside the fog wall; ash storms hide the distance under shader packs that ignore the game's fog. The guard check can run in any world and with only the monsters' mods (`runMonsterCheckClient`). The floors' new designs stay on their branches.
Tests of the merge: server self-test 664/0, client 333/0, seeds 1 and 2 alike at 19 places, the guard check passed but for one monster touching a block (`docs/overhaul/outer/TESTS.md`, section 4), ash storms seen with two shader packs. The Citadel session's last whole-pack run (fd359e4, before the merge): 17 of 17 castle checks. Not installed from here: the lift session makes the one install when the ride and the joined whole-pack run have passed.

## 2026-12-24: the descent, playable to the bottom (Solo Leveling 2.40.0, Hollow Crown 0.15.0)
Branch `claude/descent-bosses`. The lift's moving parts, the ride both ways, twenty floors, both bosses with their phases and their three halls. Tested: server self-test 656 passed; client self-test passed; the lift ridden down, on to floor 2 and back up in the whole pack with shaders; both bosses fought to their end. Found on the way: a boss 50 blocks from the hunters was unloaded and its floor counted as cleared (land is now held); and "Saving worlds" could hang for ever, a loop in the game's own `ChunkMap.processUnloads`, seen three times in test games on code without the fix (thread dumps), once in the whole pack ten minutes after a lift trip. With the fix every game so far has quit, though the hang could not be brought on at will.

## 2026-12-24: bosses, stats, ingots, the lift
From the owner's first play of Hollow Crown 0.13.0: bosses hold more than their guards and have boss bars, unspent stats mean the weapon's own damage, ten ingots redrawn, and step one of the descent (basement, car, dial, ride). Built while all tests were held on the owner's word, so nothing here has run in a game. The basement was looked at in the drawing tool.

## 2026-12-24: the outer lands merged into `mc-1.21.1` (Hollow Crown 0.15.0, Solo Leveling 2.38.1)
The owner: "start merging things that are complete". Tested on the merge: 14 checks without the game clean; seeds 1 and 2 identical at all 19 fixed places; server self-test 662/0 three times (the camp check had stood its guards where the test land had blocks); on-screen self-test 333/0 (before the last fixes, which touched only Hollow Crown and the server test); creature check 21 of 21 places (run on `outer-lands` 7c97834); whole pack: no crash, all castle checks pass, 21 pictures. Fixed on the way: no way out of `rock-crack`, a blocked stair, guards raised twice while land loads, creatures placed in fires. After the merge: all 20 camps entered, fought, secured and travelled between, ten valley chests opened (camp trial, light game); ash blocks 19 of 19 (`AshTry`, fixed to compile). Not run: the fog opening and storms, the pack's own monsters at the places. Known: one driftwood log near 1686, 1489 hangs a block up. The fog wall shows only within render distance, by design.

## 2026-12-24: outer lands, the checks without the game (branch `outer-lands`)
`check-all.sh` runs all 14. Found and fixed: no way out of `rock-crack`; the west watchtower's stair blocked by a fallen beam (chest out of reach; the beam now lies one block higher); 201 floating blocks on the giants; one step too high on the west and east roads; ash over air at the crossroads and the mine; a rock beside a signpost. Left: one driftwood log near 1686, 1489. Then the creature check in a light game: a place could raise its guards twice while its land was still loading, and a spider could stand in a campfire; both fixed, all passed.

## 2026-12-24: the outer lands joined (Hollow Crown 0.15.0, Solo Leveling 2.38.0, branch `outer-lands`)
Twenty-one sessions built the Greywaste, its places, creatures and air, the fog wall and twelve outer camps from one spec; all merged with the finished dark forest range. Joined by the lead: guards' places for the sunken tower and ruins B, finds kept clear of trees, storms hide the wall, camps and ruins ask the ground for its real ash depth. The first merged tree did not compile (`WasteGround.layers` had changed under three callers); fixed. Testing was paused by the owner, so the whole has not run. List: `docs/overhaul/outer/TESTS.md`.

## 2026-12-23: the dark forest range (Hollow Crown 0.14.0, branch `claude/dark-forest-range`)
One lower range under one dark forest, with twelve new custom plants, replaces Frost, Ember, Verdant and West. Self-test 644/0; land check clean; proof seed 1 complete on the final code. Not run yet: seed 2 on the final code, final in-game pictures, whole pack with shaders and frame rates (the test slots were held while the owner was playing). Not merged, not installed. Details: `docs/overhaul/dark-range.md`.

## 2026-12-22: Hunter Pack icon, sharing fixed
Sharing the pack from the Modrinth app failed with "cannot find the path/file" for `caches\icons\9866babc….png`: the Hunter Pack 1.21.1 instance's icon pointed at a cached image that was gone (the app's data folder is `OneDrive\Desktop\modrinth`). Putting an image at that path fixed the share. The owner then asked for an icon and approved it: a dark crown in front of a glowing blue gate inside the System's frame corners, 512x512, `pack/hunter-pack-icon.png` (drawn in code, original). It is the instance's icon now. A spare copy of the Modrinth folder at `C:\Users\kitsc\modrinth` is unused and can be deleted.

## 2026-12-21: first play fixes (Solo Leveling 2.34.0, Silent Gear Expansion 2.5.2)
From the owner's first play of the finished pack. A new hunter was level 5 within a minute: about 14 mods grant their root advancement on join and each paid 40 XP; roots and silent advancements now pay nothing. Half a stat was filled by level 9: stat ranks now cost 3/4/5/6 points (were 1/2/3/4), so level 9 fills a quarter, and old ranks are refunded once on login. One kill gave all five Silent Gear Expansion boss challenges (1,500 hunter XP): their kill predicate used a key 1.21.1 ignores; fixed in SGX 2.5.2. Balance sim rerun: monsters take 4.0 hits at level 10 (was 3.7), 4.7 at 30 (was 4.3), level 100 unchanged. Server self-test 633/0; SGX self-test all passed. Owner also asked to remove Jacaranda and Spatial GUI.

## 2026-12-21: Silent Gear quiz, dragons done
Saint's Dragons 0.9.88 confirmed working in game by the owner. Silent Gear Expansion polish quizzed: our own graded-materials loot system instead of Apotheosis, no rank gate, merge duplicate metals, texture redraw to be fixed before merging. Details in `docs/GEAR.md`.

## 2026-12-19: terrain patch, Hollow Crown 0.3.0
Floating land in the owner's worlds traced to four mods replacing the overworld's terrain recipe (noise settings and the vanilla noise-router density functions): Terralith, Better Snowy Biome, Infinity Cave and Tectonic. Streams Reflowing was disabled to test, ruled out, and re-enabled. The owner chose Tectonic + Terralith; Hollow Crown 0.3.0 ships Tectonic's merged set in a conditional overlay of its always-on top pack. Solo Leveling 2.12.2 drops the level test on the start move (join advancements made new hunters level 3). The raid-refresh self-test check fails on a reused test world: move `run/server/world` aside before running. Installed 21:25 with a backup.

## 2026-12-19: first play, start band
The owner played the 2.11.1 pack for the first time (world `New World (2)`). The outer-ring start never ran: the player logged in at the world spawn on the Spire (y 328) with the "placed" flag set and no home saved; the cause could not be read from the log. Owner's direction: hunters always start outside 15,000 blocks, give or take 200. Now `Rings` keeps the world spawn in a 15,000–15,200 band (moved at server start if outside it) and moves each new hunter to dry land in that band on the first tick after login, logging it. Server self-test 586 passed, 0 failed. Not installed. The keybinds in the pack's `options.txt` were remapped on the owner's request (backup `options-before-keyfix-20261218.txt`). The Spire's missing top and the dirt ring are open (HANDOFF section 6).

## 2026-12-18: Weapon Art slot on the skill bar
The last Silent Gear leftover, "Arts on the skill bar": the held weapon's Art from Silent Gear Expansion shows as a slot left of the skill sets (`client/ArtSlot.java`, details in docs/SKILLS.md). Branch `claude/art-slot-skill-bar`, stacked on `claude/skill-bar-page-f346f9`; needs `sgexpansion` 2.3.0 (branch `claude/spire-boss-materials-128ab4`, which adds `com.sgexpansion.api.SkillBarArt`). Not merged, not seen in a client: other sessions had game windows open.

## 2026-12-18: the camp look, first camp built
The owner chose the camps' look by quiz (docs/CAMP_DESIGN.md: overrun expedition camp with family touches, old stone waygate, size grows inward, region dressing on the land) and asked for one camp first. `verdant-mouth` is built on branch `camp-look` (not merged): proof seeds 1 and 2 identical at all ten region sites, self-test 488 passed, pictures `docs/shots/hollow-crown/hc-camp-*.png`. The other 27 wait for the owner's verdict on this one.

## 2026-12-18: the owner's "finish the draft" form
The owner answered a three-round quiz on every open point (answers in HANDOFF section 5) and asked to build it all and install it. Build sessions: Spire landscapes and twists; Spire floor menu and boss loot; skill bar and Skills page; quest guide line and raid chat waypoints; Spire boss materials in `sgexpansion`; the Saint's Dragons port. The lead session merges each one at a time, then installs with a backup.

## 2026-12-18: audit and reset of the notes

**Why:** too many sessions in parallel; HANDOFF.md had grown to 690 lines of per-session sections, several of them contradicting each other ("not merged" on merged work, a 26.2 build section on the 1.21.1 branch, a branch called deleted that still exists). The old file is kept as `docs/archive/HANDOFF-2026-12-17.md`; HANDOFF.md was rewritten from the repository as it stands.

**How this was checked:** a fresh clone of `osta42/sololeveling`, every remote branch compared against `mc-1.21.1` (`git merge-base --is-ancestor`, `git cherry`, and a look for each unmerged branch's files and features in `mc-1.21.1`). Nothing was built or run in this audit. The local checkouts and the Modrinth instance were not looked at (the audit ran on a machine without them), so install state below is as the old notes recorded it.

### `mc-1.21.1` at 9ffde60 (2026-12-17 23:43)
- 163 commits. `mod_version` 2.10.0. Two mods in one Gradle build: Solo Leveling (`src/`) and Hollow Crown (`hollowcrown/`).
- Last recorded tests (after the rough-draft merges): server self-test 488 passed, 0 failed; client self-test 274 passed, 0 failed.
- Merged on 2026-12-17: Hollow Crown palace, Spire tower and menu, environment, fog wall, Verdant falls; Shades/Summoner cut; party, families, structure catalogue, raid screens; Hunter Board and boss ladder; raid registry and its gaps; rank trials needing a boss raid; 40-floor Spire; camps, travel, respawn screen, protection; Smithing, Taming, ores by ring, trading, base, land level; nameplates, System vitals bars, Nether/End level gates; 20 new skills and Skill Scrolls.

### Branches found
| Branch | State | What it holds | Verdict |
|---|---|---|---|
| `mc-1.21.1` | live | everything above | the branch to work on |
| `main` | 1 commit not in `mc-1.21.1` | old 26.2 mod; its last commit only points CLAUDE.md at `mc-1.21.1` | keep as is |
| 14 `claude/*` branches | merged | the sessions' own branches | safe to delete |
| `build-gates` | **2 commits, unmerged** | "Gates: sealed party raids replace the timed rift" (`GateRecord`, `GateRoll`, 837 lines in `Gates.java`), and Jobs+/Puffish gains paused inside a gate | **Real work nowhere else.** Never written up in HANDOFF. Goes against the owner's decision that the timed rifts stay until found dungeons have been played. Hold; owner decides |
| `claude/overnight-party-51a4e3` | 5 commits, unmerged | party invites (`/party invite`, `/party accept`), passing the lead, `PartyMarkers` | Not in `mc-1.21.1` (it has open join only, as the owner chose). Old notes say the owner had it deleted, yet it is still on GitHub. Delete, unless invites are wanted |
| `build-camps` | 1 commit, unmerged | `hollowcrown/CampRules.java` + a check tool | Superseded by the merged `Camps.java` |
| `build-found-dungeons` | 1 commit, unmerged | `RaidBands.java`, `structure_classes.tsv` | Superseded by the merged raid gaps (banding is in `RaidRegistry`) |
| `build-nether-end-gates` | 1 commit, unmerged | `Dimensions.java` | Superseded by the merged `Realms.java` |
| `build-spire-floors` | 1 commit, unmerged | a different `Floors.java` rewrite, `boss_chest.json` | Superseded by the merged 40-floor Spire |
| `claude/dungeons-camps-spire-3c34fa` | 3 commits, unmerged | one session's take on found dungeons + camps + Spire floors together (37 files) | Superseded by the three separate merged branches |
| `claude/overnight-bars-756c16` | 3 commits, unmerged | `client/Bars.java` + an older `Nameplates.java` | Superseded by the merged `Vitals.java` and `Nameplates.java` |

The five `build-*` branches (12:38 to 13:36 on 2026-12-17) are a second, parallel set of attempts at the same rough-draft jobs, made before the `claude/*` versions were merged. No note mentions them.

### Other repositories
- `osta42/sgexpansion`: `mc-1.21.1` at 98cd319: Silent Gear weapon Arts for Silent Gear's own weapon types (2.2.0), merged and recorded as installed on 2026-12-17. Branch `ov-weapon-skills` is the merged work branch. The Spire-boss Silent Gear materials are not visible there.
- `osta42/saintsdragons-neoforge`: last push 2026-12-11, only `master`. The 1.21.1 port the owner asked for has not started.

### Contradictions fixed by the rewrite
- The "Build and test" section described the 26.2 toolchain (JDK 25, 26.2 sources); `mc-1.21.1` uses JDK 21 and NeoForge 21.1.268.
- "Next steps" asked about the 2.1.4 launch; the pack is on 1.21.1 with 2.10.0.
- Seven sections still said "not merged" for merged work.
- The Spire notes said the menu had never been seen; the floors session photographed it (`spire-menu-new/mid/boss/done.png`).
- The tower-height question was open in one place and closed ("looks perfect") in another. It is closed.
- `docs/HOLLOW_CROWN.md` still says the tower is about 600 blocks; it is 280. Not edited here (the design doc's text).
- The installed jar is 2.10.0 from commit 9f71ce2; everything merged after it carries the same version number. Bump the version before the next install.

## 2026-12-18: sealed gates merged (2.12.0)
Merged `claude/sealed-gates-f48349`. Its first picture run showed void for the stone, prompt and Barrow: world generation held the server ~20 s and the shot script kept counting, so pictures were taken before anything was built. GateShots now waits for each set-up; `placeAt` reloads the chunk if the ground read came back as the world bottom. Every build session was archived on the owner's word; the lead now does all work.

## 2026-12-19: world gen settled, pack checklist begun
Infinity Cave removed: fresh worlds no longer stack grass surfaces in caves, and the Spire draws whole. The owner says world gen and the core functions work. Client self-test 305/0 (run on the owner's second monitor). The owner's 10-section pack checklist started with "Combat harmony": answers are in HANDOFF section 5.

## 2026-12-19: combat harmony built (Solo Leveling 2.13.0)
From the owner's answers. `BetterCombatLink` reads Better Combat by reflection: its weapon category names weapons the System can't name by id, and the last hit of a combo (2+ hits) is 1.5x on posture. `BossCombat` loads `data/solo_leveling/boss_combat.json`: per-boss posture, stagger length and staggerable, with 19 lines for the Cataclysm, Legendary Monsters, Mowzie's and BOMD bosses at the built numbers (1.5x, 2 s), marked untested. Intelligence and the Mage job now multiply the total of all 14 Spell Power schools (ADD_MULTIPLIED_TOTAL): Spell Power's base is 1.0, so the old share-of-base bonus came to half a point at rank 60. Fight feel stays as built (middle ground), tuned from play. Server self-test 593/0.

## 2026-12-19: polish pass begun, clash audit done (Solo Leveling 2.13.1)
`docs/PLAYTEST.md` lists every in-game check. The owner ranked the polish kinds by difficulty and approved all 8 pack-wide fit items (HANDOFF section 5). The first, the clash audit, is done: see `docs/CLASH-AUDIT.md`. Server test 593/0, client 306/0.

## 2026-12-19: System boss bars (Solo Leveling 2.13.2)
Polish item 2. `client/BossBars.java` takes the boss bar event at HIGHEST priority and cancels it, so the vanilla bar and the boss mods' own bars (Cataclysm, Legendary Monsters, Mowzie's register plain listeners; BOMD patches `drawBar`, which then never runs; Threateningly Mobs subscribes normally) are not drawn. Each bar finds its creature by name. Seen in the client test shots (`sl-hud-combat-scale3.png`). Server 593/0, client 307/0.

## 2026-12-20: System title and loading screens (Solo Leveling 2.14.0)
Polish item 3, from the owner's quiz. `client/SystemTitleScreen.java` replaces the vanilla title screen on `ScreenEvent.Opening`; `client/SystemLoadingOverlay.java` swaps itself in for `LoadingOverlay` and `NeoForgeLoadingOverlay` on each frame (fields read by reflection; if that fails the original stays). Shots: `sl-title-scale2.png`, `sl-loading-scale2.png`. Server 593/0, client 309/0.

## 2026-12-20: System loot in chests (Solo Leveling 2.15.0)
Polish item 4, from the owner's quiz (all four kinds of loot, every structure chest, odds rising with the land). `SystemLoot.java` is a global loot modifier; three new Mana Vial items with art drawn in `tools/GenArt.java`. Server 603/0, client 312/0 (one earlier client run had 4 failures when a pause screen opened over the status window step; the rerun was clean).

## 2026-12-20: One progression (Solo Leveling 2.16.0)
Polish item 5, from the owner's quiz. Skill Tree's kill experience is hidden by a filter in the built-in `one_progression` data pack; `PuffishLink` sets each tree's points from the System level (Class every 7, Weapon every 15) and sends a SKILL POINT box. Tested against Puffish Skills itself with `-PwithPuffish` and stand-in trees: 609/0; without Puffish 606/0; client 312/0 (one ride-check flake on an earlier run). First test run showed the stand-in trees must sit below the filter pack, as Skill Tree's files do in `mod_data`.

## 2026-12-20: Pop-ups in the System's look (Solo Leveling 2.17.0)
Polish item 6, from the owner's quiz (join items kept). `ToastAddEvent` turns advancements into System boxes and drops recipe and tutorial pop-ups; the mod's first mixin draws every other pop-up on a System panel through a `GuiGraphics` that leaves out background blits and lights dark text. Wide notices draw their background in slices, so that overload is covered too; the panel is solid because pop-ups sit over the level box. Server 606/0, client 316/0, shot `sl-toasts-scale3.png`.

## 2026-12-20: Tooltips in the System's look (Solo Leveling 2.18.0)
Polish item 7, from the owner's quiz. Legendary Tooltips restyled through its `frame_definitions.json` (read from resource packs) and a new frame image; no code. The first colours (cyan uncommon, violet rare, gold epic) clashed with Minecraft's name colours, so the frames follow them instead. Client 317/0 with Legendary Tooltips loaded; the test client has the pack's own config, so the data frames are known to win over it.

## 2026-12-20: JEI in the System's skin (Solo Leveling 2.19.0)
Polish item 8, the last pack-wide fit item. Owner kept every item listed; JEI's 24 window sprites redrawn by `tools/GenJeiSkin.java` into the always-on client pack. Tested with JEI loaded (`-PwithJei`, which also needs mezz_config): 318/0, recipe windows for iron ingots and an iron pickaxe checked by eye; without JEI 317/0.

## 2026-12-20: System menus and buttons (Solo Leveling 2.20.0)
Owner asked for every UI in the System theme; quiz: all four parts (menus, containers, HUD, mod screens), hand-drawn widgets plus load-time recolour for containers, vanilla HUD icons kept, menus first. Step (a): 27 widget sprites, menu backgrounds and header lines drawn by `tools/GenSystemWidgets.java`. First grid was too strong (graph paper over the world); faded to a hint. Client 319/0 with JEI, 318/0 without.

## 2026-12-20: Containers in System colours (Solo Leveling 2.21.0)
Step (b) of the System theme: vanilla's panel greys recoloured as GUI textures and container sprites load, titles lit, slot hover cyan. A palette scan of the pack's mods decided the approach (most modded containers copy vanilla's exact greys). Client 320/0 with JEI.

## 2026-12-20: HUD in the System's look (Solo Leveling 2.22.0)
Step (c) of the System theme: hotbar, selection, offhand, XP and jump bars, effect boxes redrawn; XP number cyan. Vanilla heart, hunger and armour icons kept as the owner chose. Client 321/0 with JEI.

## 2026-12-20: Mod screens in the System theme (Solo Leveling 2.23.0)
Step (d), the last of the System theme. A scan of every mod's GUI art found what step (b) missed; the owner picked grey panels, skill trees, small buttons and advancements, and kept themed art and books. Named flat and tinted recolours, hand-drawn advancement frames and tabs (shared with Puffish), a System void skill tree background and System line colours. A preview of the light-grey panels was misleading at first (Java writes grey-only PNGs back as grey); the game always loads RGBA. Client 321/0 with Puffish.

## 2026-12-20: Skill cast visuals (Solo Leveling 2.24.0)
Look and feel item 1 (owner's list: all seven approved, hardest first). Seven System particle kinds drawn by `tools/GenParticles.java` as white distance-field art the game tints per skill; a rune circle under every cast; all 26 skills moved off vanilla particles except where vanilla fits. Client test casts Zenith, Sundering Line, Gravewell and Dread at night and checks the atlas.

## 2026-12-20: Combat feedback (Solo Leveling 2.25.0)
Look and feel item 2. A new `Hit` packet carries each landed hit to the hunter (and nearby party) for System damage numbers drawn in the world with an outline. Parry and stagger got bursts from the 2.24.0 particles, a gold glyph halo, an edge glow, a shattering posture bar and a small camera shake.

## 2026-12-20: Level and rank-up moment (Solo Leveling 2.26.0)
Look and feel item 3. A pillar-of-light particle and a server-side ascension (circle, pillar, climbing shards and glyphs, ring pulses) for level, job and rank; an on-screen ceremony for rank and job; the level-up box counts several levels up.

## 2026-12-20: System feel bundle (Solo Leveling 2.27.0)
Look and feel items 4 to 7 in one install at the owner's ask: layered System sound cues, typed System boxes, unfolding windows, and the Well Fed label moved out of the box's way. The look and feel list is done.

## 2026-12-20: Balance pass (Solo Leveling 2.28.0)
New measuring run `runBalanceServer` (BalanceSim) fights level-scaled monsters and casts every skill. It showed fights growing from 4 hits at level 10 to 42 at 300 because monster health grows and hunter damage stops. Owner chose: hunter level adds damage, bosses grow like monsters, rewards keep growing past 100, level gaps bite; skill fixes left to the builder. After: 4 hits at every level. Reports in docs/balance/.

## 2026-12-20: Bugs and loose ends (Solo Leveling 2.29.0, Hollow Crown 0.3.1)
Owner approved all seven. Stats checked and found working (the old note was wrong). SpawnWatch logs the unexplained levitation on spawn. 13 Legendary Monsters creatures are elites. /locate and maps skip refused structures. Flaky Grasp and ride checks fixed. Docs corrected, fog pictures noted. 24 stale branches deleted; build-camps and camp-look kept because they hold the owner's locked camp look, never merged.

## 2026-12-20: camp look merged and reworked (Solo Leveling 2.30.0, Hollow Crown 0.4.0)
The camp look on `camp-look` (never merged since 12-18) was shown to the owner, who asked for its weak spots fixed. Verdant Mouth now stands on a 5-block rise with a wet ditch, a grassed two-step bank, a palisade in runs of three woods with proud posts, timber gate towers with jutting platforms, roofs and a walkway, framed tents and a striped pavilion with an awning. Proof seeds 1 and 2 identical, server test 610/0. The other 27 camps keep the placeholder. Test clients now run muted (both build scripts).

## 2026-12-20: all 28 camps built (Hollow Crown 0.5.0)
Owner's quiz: build the other 27 at once, edge camps as small overrun outposts, the same plan per size with varied details, use the land. Edge camps: a stake ring, two tents. Waste and foot: a palisade, a plain gate, three tents and a small elite's tent. Mid and mouth: the Verdant Mouth plan. Palace gates: pale stone wall against the palace, never touching its own walls (`Palace.claims`). Seven region styles. Camps on flat land stand on a rise; Frost-mid and Ember-mid were moved along their routes to where the slot gorges open out (the first pictures showed them at the bottom of deep pits). Camps now face down their route. Proof seeds 1 and 2 identical with five more camp sites, server test 610/0, pictures of all 28. Installed with Solo Leveling 2.30.0 on the owner's yes (backup `backups/mods-before-sl-2.30.0-20261220-1909`).

## 2026-12-21: Silent Gear finish, step 2 and the texture redo
Owner's quiz round 2: boss drops give graded materials only, the rank is the ceiling, materials fit the rank, a new System Refinery (levels + Mana Vial per step, failing more at higher steps, capped at B), a System box for every boss drop, grade-coloured tooltip frames, chest finds like System loot. Built as Solo Leveling 2.32.0 (`claude/gear-grades`, self-test 624/0). Texture quiz: raw-ore metal blocks, crafter/blast furnace stations, vanilla-sword clarity for rapier, battleaxe and armour icons; built on sgexpansion `art-fixes`.

## 2026-12-21: FTB Quests installed, book quizzed
FTB Quests, Library and Teams installed on the owner's yes (from FTB's Maven, checksums checked). Quiz round 1: the hunter's path plus side books, plain guide look, System rewards on some quests. Answers in `docs/QUESTS.md`.

## 2026-12-21 night: the checklist run
The owner removed the quiz rule ("no quizzes needed") and asked for a checklist worked overnight, with installs allowed. `docs/CHECKLIST.md` holds every item and choice. Installed at 03:11: Solo Leveling 2.33.1 (side books' milestones, the Deeper Dark sealed below 60, the Spire tier-4 jewelry table fixed), Regions Unexplored, the 135-quest book. Oh The Biomes We've Gone left out: it crashes world generation with Terralith. The flaky "refresh places the structure again" test was the kept test world, fixed. Seen in the whole pack for the first time: grade tooltip frames, the Sovereign-Grade title, the Refinery.
## 2026-12-21: cozy ambience and animation mods
Owner's quiz picked Fresh Animations, Sound Physics Remastered, Presence Footsteps, Subtle Effects and Visuality (Eating Animation and Visuality have no NeoForge 1.21.1 build; Subtle Effects and Entity Texture Features were already in the pack). New whole-pack test run `runPackShotsClient` measured frame rates at seven camp views before and after: no cost beyond run-to-run spread. Installed on the owner's yes.

## 2026-12-21: Jacaranda enchantment visuals
The owner's TikTok enchant-outline mod was Jacaranda (Outline N' Stuff tried first, not it). Tested with new enchanted-gear shot views, installed on the owner's yes. Resource packs and a font picked in a quiz; downloaded, not yet tested.

## 2026-12-21 (overnight): resource packs, the rolling Greywaste, Fable QC prompt
Owner's overnight run ("100 percent the pack" while asleep; install tested work, recommended picks, no downloads). Lead: resource packs tested (client self-test with Modern Font, whole-pack pictures) and installed; Hollow Crown 0.5.1 (Greywaste swells, ridges and dark hollows; the "square slab" from above was only the test world's chunk edge); `docs/FABLE-QC-PROMPT.md`. The Silent Gear session did Silent Gear, the quest book and its `docs/CHECKLIST.md` audit on `claude/gear-grades`.
Later the same night: sealed gates rerun in a client (all four environments and a real gate's tracker look right), client self-test 330/0, Silent Gear closed out with nothing left to decide. Grade-coloured tooltip frames still don't show in the whole pack (known problem, cosmetic).

## 2026-12-21 afternoon: Fable quality check (branch `fable-qc`, Solo Leveling 2.34.1 then 2.34.2)
The owner asked for a full quality check and polish (`docs/FABLE-QC-PROMPT.md`). Findings and their state are in `docs/QC-REPORT.md`. The large ones: the server lag of the first play came from three data pack mods (Deeper Dark, Immersive Sounds, Spawn Animations) writing the whole player out every tick, fixed by three override data packs in the jar (81 to 120 ms a tick down to 15 to 27 in the whole-pack test; `docs/PERFORMANCE.md` started). The Levitation on every join was Quark's recipe unlock setting off Stellarity's spellbook triggers (cure: one Quark config line). Quest milestones `skill_learned` and `camps_N` could never tick. The HUD drew under every open window at GUI scale 3. The quest book lost its title and reward titles on FTB's first load (the repo now ships `lang/en_us.snbt`), and its wrong facts were corrected. Nothing was installed.
Same day, 16:02: the owner answered the first quiz. Installed on their yes: Solo Leveling 2.34.2, the Quark `Ignored Recipes` line, the corrected quest book (backup `backups/before-sl-2.34.2-quark-quests-20261221-1602`). Their picks: sort existing raids into the drakes and forest families (done as 2.34.3, built, not installed), "A Feast" pays 500 XP and the Box (in the installed book), the four manhwa terms stay.
Same day, evening: the list continued. Seen in the whole pack: the six grade tooltip frames. Measured: steady frame rate with the shader on and off and at 12 chunks (`docs/PERFORMANCE.md`); the game is graphics-card bound, Interactive Foliage's re-meshing is the one mod that stands out in forest. All 28 camps retaken and looked at; the Frost mouth camp's bare square in the snow fixed (Hollow Crown 0.5.2). Solo Leveling 2.34.3 also wraps long System boxes, draws the gate prompt's wipe rule, and fixes six headings and the loading tips' key names. The server self-test's camp check fails on a much-reused test world; a fresh world passes.
Same day, 17:56: installed on the owner's yes Solo Leveling 2.34.3 and Hollow Crown 0.5.2 (backup `backups/before-sl-2.34.3-hc-0.5.2-20261221-1756`). Second quiz: quest XP is flat (2.34.4, built, not installed), the Dragonlord set pays once (book changed, not installed), camps and raids get proper names from a list first (`docs/NAMES.md`, waits for the owner).
Same day, 18:31: installed on the owner's yes Solo Leveling 2.34.4 and the quest book (backup `backups/before-sl-2.34.4-quests-20261221-1831`). Then the Spire in the whole pack: Cataclysm's bosses stand on floors 10, 20 and 30 with scaled health; floor 20's arena was refused for starting one block too low and is fixed in 2.34.5 (built, not installed). The left trackers are drawn over Xaero's minimap (owner's call).
Same day, later: 2.34.6 built (not installed): a nameless boss bar is a slim gauge, the QUEST and STATS tabs read QUESTS and STATUS, the daily reward row fits its panel. Client self-test 333/0.
Same day, 19:21: installed 2.34.6 on the owner's yes (backup `backups/before-sl-2.34.6-20261221-1921`). 2.34.7 built (not installed): the left trackers start under Xaero's minimap. Found in the whole-pack copy: the game locks up when a hunter returns to the Spire hall while the land around it is still generating (Streams Reflowing's river carver and the server thread wait on each other); open, QC C7.

Same day, 20:43: installed 2.34.7 on the owner's yes (backup `backups/before-sl-2.34.7-20261221-2043`). Then the freeze on return to the Spire hall (QC C7) was run down and fixed in 2.34.8 (not installed): after a change of dimension the game looked up the block the hunter last stood on at the old coordinates in the new dimension, so leaving floor 10 generated overworld land at x 10,256 with the server waiting. `Arrivals` forgets that block on every change of dimension. Streams Reflowing was not the cause. Three attempts before it (holding the hall's chunks, helping the server's chunk wait, loading the destination first) changed nothing and were removed.

Same day, 22:30: installed 2.34.8 on the owner's yes (backup `backups/before-sl-2.34.8-20261221-2230`).

2026-12-22, night: the unchecked game functions (branch `fable-qc-9`, 2.34.9, not installed). Graded Silent Gear measured (`docs/balance/measured-gear.md`): full graded sets one-shot level-matched monsters, owner's call. Whole pack with a real client: a mineshaft raid from entrance to clear, camp travel, camp respawn, mounted travel, seven Saint's Dragons. Two faults found and fixed (QC C10 the camp choice map lost to the plain death screen, C11 a mount put against the camp pillar). Found that the whole-pack test world never had structures (`-Pstructures` now), and that new land's 40 to 125 s waits come from Streams Reflowing's river planning (E5).

2026-12-22, about 01:30: the owner's Modrinth folder was found emptied (every file gone at 22:54 on 2026-12-21, all eight profiles, cause not found). On the owner's yes the Hunter pack's mods, config, packs and options were rebuilt from `hollowcrown/run/pack` with Solo Leveling 2.34.9 and Hollow Crown 0.5.2 (226 jars, every file compared equal). Worlds and the old backups are lost.
## 2026-12-21 night: Hollow Crown mountains and meadow redesign (branch `claude/crown-mountains-meadow-6a6a63`, Hollow Crown 0.6.0)
The owner asked for the Crown's mountains and meadow to be redesigned, with no detail. A proposal went into `docs/HOLLOW_CROWN.md` first (what was weak, choices M1 to M10 and W1 to W8, also in `docs/CHECKLIST.md` section F), then it was built: the range is now great peaks joined by saddles with foothills, fall-line ridges, uneven terraces, Verdant's Pillars and the Cauldron volcano; the valley's open ground is a rolling meadow biome with ponds, flower drifts and stone rings. A new shot run (`runTerrainShotsClient`) took the same views before and after. Not merged, not installed; needs a new world.
2026-12-22: the owner answered quizzes and a form (smaller, more detailed alpine mountains; a lush, denser meadow with water and ruins; winding paths; varied camps; the palace as a dark castle) and picked size C. Recorded with research in `docs/HOLLOW_CROWN.md` "Redesign, round two"; built so far as 0.7.0: size C, winding routes with two surfaces and bridges, the green meadow with streams and reeds.
2026-12-22: Hollow Crown 0.8.0: the mountains' first alpine pass (all regions ridged, strata ledges, mountain streams, overhangs, boulder fields; Pillars dropped as a reversible default).

## 2026-12-22: the Citadel, first full pass (branch `castle-1`)
The owner's own castle design replaces the wall, the old palace and the square keep (all switched off, files kept). Built: crag, causeway, eight-sided stepped keep with spire and clock, two wings, gatehouse, towers, conservatory, courtyard, about 70 furnished rooms. Solo Leveling 2.36.0 lays only its dais in the grand hall. Seen in the plain test client; server self-test 637 passed, 0 failed. Not seen with shaders or in the whole pack; not merged, not installed.

2026-12-23: Hollow Crown 0.12.0, foliage pass (branch `claude/crown-mountains-meadow-996490`, from `castle-1`): the owner asked for a fuller, more varied meadow, the path up to the castle bridge lined, and tall custom trees round the castle. One shared meadow planting (`Land.meadowPlant`), flower borders and a cypress avenue, sentinel pines and other tall trees (`Trees.java`), the castle groves rebuilt (`CitadelFlora.java`). Choices H0 to H13 in the checklist.

## 2026-12-23: the three overhauls (branch `citadel-interiors` and eleven session branches; Hollow Crown 0.13.0, Solo Leveling 2.37.0, not installed)
The owner's three prompts, built side by side by eleven sessions and joined by the lead: the Citadel's rooms rebuilt inside the fixed floor plan, its outside and rock, and the valley all green with no water and no ring road. One page per part under `docs/overhaul/`.
- **Run in the whole pack with shaders** (`hollowcrown/tools/joint-views.txt`, 37 pictures, sheets in `docs/shots/hollow-crown/overhaul/`): all as meant. The white puffs in many pictures are most likely the hunter's own cold breath, drawn by the pack's effect mods. With shaders off, no clouds in the chapel, clouds outside.
- **Closing crash:** two of ten whole-pack runs that day ended with exit code -1073740791 after the world had saved. The same code is in `docs/QC-REPORT.md` E6 from 2026-12-22, before this work. Cause not found.
- **Evening, the owner:** "shouldnt there be way more loot chests and spawners", then "i want the SG expansion loot and endgame gear, not cheap loot. this whoel dungeon is supposed to be extremely diffucult to clear". Built: endgame loot and finished Silent Gear (`CitadelSpoils`), monster levels 86 to 100 in place of random ones, 54 more chests (93). No spawner blocks, because cleared rooms are to stay cleared.
- **Checks:** Solo Leveling server self-test 644/0; 2,000 rolls of every castle table in the whole pack; the walk reaches 91 chests and the lift the vault's two.
- **Not checked:** a person walking or fighting through it, how hard the fights are, several hunters, dying or closing the game in a boss fight, frame rate (left out on the owner's word).
- `origin/claude/crown-mountains-meadow-6a6a63` still has four commits (0.9.0 to 0.11.0) that were not merged on purpose: its castle shell, ruins and camps were replaced by the Citadel and the new valley.
- **Night, the owner: harder monsters (Solo Leveling 2.38.0).** A stagger pays for one hit (1.75x) and ends; everything but bosses climbs steeply past level 50 with a jump every 25; monsters have defence from level 50; the Guardbreaker enchantment ignores part of it and works at any level. Numbers, the owner's words and the whole-pack measurements: `docs/balance/README.md`, last section. Self-test 654/0. Not checked: a person fighting with it, and an enchantment limit mod (none is in the pack).

2026-12-25, 23:10: the owner played floors 1 to 7: "floor 7 the mobs get stuck underground", then "allow building globally and in dungeons and descent". Solo Leveling 2.74.0 and Hollow Crown 0.19.3 built, not installed: beasts always surface (13 water cells under the coach wreck had no way up), groups wake by themselves, and building and digging are open everywhere but a few key blocks. Compiled only; the map of floor 7 checked without the game.

2026-12-26, 13:50: Solo Leveling 2.77.0 (Support Mage; a Mage's magic free of the bosses' limit) passed in the whole pack with Silent Gear Expansion 2.8.1, without shaders. New: `tools/support-pack.sh`, a trial with a stand-in friend who is a real player to the server. Three faults were the trial's own (a locked player list, a friend without a network line, a Mage on the wrong path), one was the mod's (a card naming Overchannel twice).

2026-12-27, 11:25: branch `claude/next-round`, from the build of the day (306f384c): the Cistern Deep with its piece and page, the fourth question complete. All 48 gates passed their self-tests on the joined code, in ten groups; all in one run fill the 4 GB of the test game. Not installed.

2026-12-29, 12:45: branch `claude/pinned-done-quests` (Solo Leveling 2.88.1, installed 13:34): finished quests leave FTB Quests' pinned list at the side of the screen (`docs/QUESTS.md`, "Finished pins").

2026-12-29, 23:00: branch `claude/calm-rings` (Solo Leveling 2.91.0, installed 23:11): no hunts, calamities, rifts or big wild creatures in the Halemark, the Fallows held to the land's level (`docs/CALM-RINGS.md`).

2027-01-02, 12:30: branch `claude/campaign`: the flour sacks of chapter 1 (one lay behind the hedge, no count) and ten pieces of music of our own. Compiled; every track checked with the game's decoder. The tests town, scenes and the pack trial with music wait until the owner's game is closed.
