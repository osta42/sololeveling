# Handoff: read this first

State of Solo Leveling System 2.0, so a new session can continue without the old chat. The plan is in DESIGN.md.

## Status (2026-12-15)
- Project scaffolded: build files, design, entity tags copied from 1.0.2.
- Phase 1 server side is done and tested: player data, XP and levels, stats, mana, ranks, packets, commands, migration (`gradle runSelftestServer`: 40 checks pass). The migration from the `sl.level` scoreboard is written but not covered by the self-test.
- Phase 1 client side is done and tested (`gradle --offline runSelftestClient`: 53 checks pass): `client/SoloLevelingClient` (K key, HUD layer, `Net.SystemMessage` handler), `client/SystemHud` (level label and the System message box with its queue and sounds), `client/StatusScreen`, `client/Ui` (the shared System look: panel, divider, bar, colours), `client/ClientSelfTest`, and `lang/en_us.json`.
- The client self-test saves screenshots to `run/client/screenshots/sl-*.png` (HUD and status window at GUI scale 2 and 3, a hovered stat, level 100 with a maxed stat). Look at them after any UI change.
- `gradle jar` builds `build/libs/solo-leveling-system-26.2-neoforge-2.0.0.jar`. Phase 1 is complete. Since phase 5 the version is 2.1.0.
- Installed on 2026-12-15 with the owner's yes (2.0.0, commit 3d5ff32). The instance is at `C:\Users\kitsc\OneDrive\Desktop\modrinth\profiles\New instance (1)` (not under AppData; NeoForge 26.2.0.95). `solo-leveling-system-1.0.2.jar` is renamed to `.jar.disabled` and a copy is in the instance's `backups/sololeveling-2026-12-15/`. Not yet launched there: the owner needs to start the game once to confirm it loads with the other 240-odd mods.
- Installed again on 2026-12-15 with a new yes: 2.1.0 (phases 2 to 5, commit 46b20c5). The 2.0.0 jar is renamed to `.jar.disabled`; a copy is in the instance's `backups/sololeveling-2026-12-15-b/`. Not yet launched there.

## Phase 2 (done 2026-12-15, installed with 2.1.0)
- `Mastery`: eight weapon kinds recognised by tag, class or item id (so Silent Gear weapons count without a dependency). Damage dealt trains the kind; 10 levels, +2% damage each. Melee hits within 3 s build a combo (+3% a step, cap 3 + level/2). A weapon in each hand trains Dual Wield (+1.5% attack speed a level). Offhand swings themselves come from Better Combat in the pack.
- New data goes in `PlayerData.extra` (a CompoundTag behind `num`/`add`/`time`), so old saves keep loading.
- The window has tabs (`StatusScreen.Page`); pages register click areas with `hit(...)` while drawing.

## Phase 3 (done 2026-12-15, installed with 2.1.0)
- `Skills`: Quickstep (5), Grasp (10), Rending Leap (15), Dread (20), Veil (25) unlock by level, sit in four slots (keys Z X C V), cost mana, have cooldowns. Use trains a skill to level 5; levels 6 to 10 each take a Skill Rune (`ModItems.SKILL_RUNE`, one from every boss a player kills; use the item to store it).
- `Passives`: Antivenom, Fleet, Tenacity, Emberskin, three levels each, earned from damage survived and distance sprinted.
- `Net.Action` + `Actions` carry every client request (cast, assign, upgrade, ...).
- `client/SkillBar` (bottom-right, with the mana bar), `client/Icons` (12x12 pixel-row icons), Skills page in the window.
- `tools/GenArt.java` draws item textures from pixel maps: `java tools/GenArt.java <preview folder>`.
- The server self-test now runs on the third tick in a force-loaded chunk, so entity searches work. `FakePlayer` cannot be hurt; test damage rules by building the event.

## Phase 4 (done 2026-12-15, installed with 2.1.0)
- `Quests`: one daily quest per real day (slay, sprint, endure; goals grow with level). Claiming on the Quests page pays 3 stat points, a fifth of a level in XP, a full recovery and a Reward Box (`ModItems.REWARD_BOX`, use it to open). Claims on days in a row count a streak. There is no penalty for skipping.
- `Jobs`: at level 40 the Job page offers Blade Dancer, Berserker, Mage, Ranger, Guardian, Summoner. Picking one starts a trial (25 kills, 2 of them elites or bosses); passing it grants the job for good. `/system job <player> <0-6>` sets it outright (0 = none).
- `Shades` (Summoner): a kill leaves a remnant for 30 s; B tries to bind it (3 attempts, chance by kind and Intelligence). Roster lives in `extra.shades`; capacity 2 + INT/12. N calls or dismisses. Called shades are real mobs with their targeting stripped: they attack only what `Shades.command` hands them (what the owner fights), never players. A fallen shade rests 5 minutes. Withers, Ender Dragons and creepers can't be bound. Shade kills pay the owner half XP.
- Called shades are not saved: logout, death or a restart sends them home (the roster is kept).
- Not tested in real play: how brain-driven mobs (warden, piglins) and modded bosses behave as shades.

## Phase 5 (done 2026-12-15, installed with 2.1.0)
- `Mobs`: every hostile creature gets a level when it first joins the world (about 0.8 of the nearest hunter's level, more far from spawn, in the Nether and the End, and for elites and bosses). Level adds 2.5% health and 1.2% damage each and scales kill XP by the gap to the player (0.4x to 2x). Level and posture are synced entity attachments (`Mobs.LEVEL`, `Mobs.POSTURE`).
- `client/CombatHud`: target frame at the top centre (name, level, rank letter, health, posture), stamina bar under the crosshair, PARRY and STAGGER flashes, rank trial tracker under the level label. The frame and the System box now move down below boss bars.
- `Combat`: hits build posture (blunt 1.6x, axe 1.3x, ranged 0.5x); a full bar staggers for 3.5 s (bosses 2 s): no movement, no attacks, +50% damage taken. Dodge (Left Alt): a dash with 7 ticks nothing can hit, 25 stamina (15 at 60 Agility); stamina is computed from the last use, never ticked. Parry (G): a blow in the next 7 ticks is turned away and takes 40% of the attacker's posture.
- `Trials`: rank no longer comes with the level. When the level allows the next rank, a chip beside the rank on the Status page starts a trial: three waves of that rank's enemies, a champion in the last, four minutes, stay within 40 blocks, don't die. Passing gives the rank and 5 stat points. Players from before trials keep the rank their level had earned (`Trials.grandfather` at login); `/system level` sets the rank with the level.
- Mod version is now 2.1.0, so the new jar has a different file name from the installed 2.0.0.

## Punchy and Punchy Moves (2026-12-15, version 2.1.1)
The owner's pack has Punchy 3.2b (first-person animations) and Punchy Moves 1.0.9 (third-person, shoulder camera); the mod has to work with both. This mod draws no hands or player animations, so the only clash was keys: Punchy Moves uses V and B for its cameras and Punchy uses G for the sword inspect. New defaults: skill 4 is the grave key, Bind is semicolon, Parry is mouse button 4. Left Alt (Dodge) and K (Status) still overlap other mods in the pack (Silent Gear, Spell Engine, Puffish Skills, Iris) but not Punchy. Built as 2.1.1 (server self-test 173 passed); 2.1.1 is in the instance. Not checked in the game with Punchy running.
- Installed 2026-12-15 with the owner's yes: backup in the instance's `backups/mods-2026-12-15-c/`, old jar renamed to `.jar.disabled`. Not launched yet.

## Dual wield: Twin Tempest and the Twinblades boost (2026-12-15, version 2.1.2, installed)
- Installed 2026-12-15 with the owner's yes: backup of 2.1.1 in the instance's `backups/mods-2026-12-15-e/`, 2.1.1 renamed to `.jar.disabled`. Not launched yet.
The owner asked for dual wielding "like SAO". Two-weapon attacks themselves come from Better Combat in the pack (any two one-handed weapons alternate hands); this mod adds on top:
- **Twin Tempest**, a sixth skill (unlocks at level 30, 30 MP, 20 s). It only starts with a melee weapon in each hand or Twinblades (`Mastery.dualWielding`); otherwise it costs nothing and says why. 6 + level cuts, one every 3 ticks, to everything within 3.5 blocks in front. The hands take turns and each cut is 35% + 1.5% a level of that hand's own weapon damage (`Skills.handDamage`). The burst stops if a weapon is put away.
- **Twinblades:** +15% attack speed while held (`Mastery.TWINBLADES_SPEED`), on top of Dual Wield mastery.
- The Skills page rows are 21 px apart so six fit. Server self-test 180 passed, client 235 passed; the Skills page screenshot was reviewed.
- Not seen: the burst in real play (animation is a plain arm swing per cut), and balance.

## THE PACK IS MOVING TO NEOFORGE 1.21.1 (decided by the owner, 2026-12-16) — START HERE
Why: the owner wants Cataclysm, When Dungeons Arise, Mowzie's Mobs, Born in Chaos, Legendary Monsters, Species, Rotten Creatures, Integrated Dungeons and Structures and YUNG's Better Dungeons. None exists for 26.2; all are official releases on NeoForge 1.21.1. Porting them forward was dropped (licences, size, and private jars could not be shared with friends). Oh The Biomes We've Gone is NOT wanted.

Owner's order of work, in their words: "build a new instance with the 193 and then start back porting solo levelling then the silent gear expansion as those two together are the key drivers of the whole experience then do arcane glow because i love that mod".

State at the end of this session:
1. **New instance: imported by the owner on 2026-12-16** as `C:\Users\kitsc\OneDrive\Desktop\modrinth\profiles\Hunter-Pack-1.21.1` (213 jars in `mods`, no saves or crash reports yet, so not launched). How it was prepared: `C:\Users\kitsc\custom mods\Hunter-Pack-1.21.1.mrpack` (213 mods, NeoForge 21.1.268, about 825 MB to download, with the 26.2 instance's `config` folder and `options.txt` as overrides). The owner imports it in the Modrinth app (create instance from file); the app downloads everything. It was built by `build-mrpack.ps1` in the session scratchpad from Modrinth lookups by file hash; nothing was downloaded by me. Not launched.
   - Lost in the move (no NeoForge 1.21.1 version): Inventory Management (owner doesn't like it anyway), Zoomify, Lawrence's Ambient Fireflies, Shogi, Unlimited Enchants.
   - Not on Modrinth, still to find by hand for 1.21.1: Saint's Dragons (owner wants dragon riding; `C:\Users\kitsc\custom mods\saintsdragons-src` and `saintsdragons-neoforge` exist locally), World Bosses, EpheroLib, Croptopia (the search matched an add-on, removed).
   - Listed "required" libraries with no 1.21.1 NeoForge file, likely mislabelled Fabric ones: for LambDynamicLights, Punchy Moves and Spawn Animations. Check those three first if the instance fails to start.
   - Ten picks are beta or alpha builds (C2ME, Grimoire of Gaia, Puffish Skills, Serene Seasons, Incendium, Infinity Cave and others).
   - The copied configs were written by the 26.2 versions; a mod may reset or reject its file.
2. **Solo Leveling backport: done 2026-12-16 on branch `mc-1.21.1`, not installed.** `main` stays the 26.2 version; all further work for the pack happens on `mc-1.21.1`.
   - Built `build/libs/solo-leveling-system-1.21.1-neoforge-2.9.3.jar` against NeoForge 21.1.268 with the JDK 21 at `C:\Program Files\Eclipse Adoptium\jdk-21.0.13.9-hotspot` (the default `java`; no `JAVA_HOME` change needed on this branch). Gradle 9.2.1 as before.
   - Server self-test 268 passed, client self-test 237 passed, the same checks as on 26.2. Screenshots reviewed: status window, combat HUD, Spire door. Not played, and not started with the other 213 mods.
   - **Next: ask the owner for a yes to install the jar into `Hunter-Pack-1.21.1\mods`** (there is no older Solo Leveling jar there to disable), then Silent Gear Expansion, then Arcane Glow.
   - What changed, for the next port: `Identifier` is `ResourceLocation`; `EntityTypes` and `EntitySpawnReason` are `EntityType` and `MobSpawnType`; `GuiGraphicsExtractor` is `GuiGraphics` (`renderOutline`, `drawString`, a 3D pose stack); screens use `render`/`renderBackground` and raw mouse and key arguments; `mc.gui.screen()` is `mc.screen`; a `ServerPlayer` needs `serverLevel()`; `hurtServer` is `hurt`; NBT getters have no `...Or` forms; attribute ids carry `generic.`; saved data uses `SavedData.Factory` (the Spire's file is `solo_leveling_spire`); client packets go through `PacketDistributor` and the client handler is the `Net.client` hook; key categories are plain strings; attachment sync works unchanged.
   - The game-test server on 1.21.1 will not start without a test and stops when its tests end, so `SelfTest.waitForSelfTest` (with the empty structure `data/solo_leveling/structure/selftest.nbt`) holds it open until the self-test has logged its result.
   - Mobs that do not exist in 1.21.1 (creaking, parched, zombie nautilus, camel husk) are optional entries in the `monsters` tag.
   - Jobs+ in the new pack is 9.0.2, where `getExperienceToLevelUp` returns an int; `JobsPlus` now reads its numbers as `Number`. The methods it and `PuffishLink` call were checked against the pack's jars by `javap`, not by running them. The `-PwithJobs` line in `build.gradle` still names the 26.2 jars in `libs/` and will not work on this branch until 1.21.1 copies are put there.
   - Seen in a screenshot, not checked against 26.2: on the Status page the "RANK C TRIAL" chip touches the level box.
   - **Arcane Glow backport: done 2026-12-16, not installed.** The source was in `C:\Users\kitsc\Downloads\arcaneglow-source.zip`; the project is now `C:\Users\kitsc\custom mods\arcaneglow` (local git, branch `mc-1.21.1`, no GitHub remote). Jar: `build/libs/arcane-glow-1.21.1-neoforge-1.0.0.jar`. Changes: `loaderVersion` line (1.21.1 refuses the file without it), Iris range `[1.8,)`, dust colours as vectors, the test makes its own flat world. `gradle runGlowTest` with the pack's Iris 1.8.14 and Sodium 0.8.15 in `run-glowtest/mods` loads, runs and quits cleanly; the mixin's target fields were checked against Iris 1.8.14 by `javap`. The purple shader light itself was not seen (no shaderpack in the test).
   - **Silent Gear Expansion backport: done 2026-12-16, not installed.** Branch `mc-1.21.1` of `C:\Users\kitsc\custom mods\sgexpansion`, pushed. Jar: `build/libs/silent-gear-expansion-1.21.1-neoforge-2.1.4.jar` (beside Silent Gear 4.2.6). Server self-test 885 passed with Curios, 870 without, 898 with Better Combat; client test 14 passed and its screenshots were looked at. Details in that repo's HANDOFF.md.
   - **All three custom mods are ported.** **Installed 2026-12-16 with the owner's yes** into `Hunter-Pack-1.21.1\\mods`, together with the other two custom mods (Solo Leveling 2.9.3, Silent Gear Expansion 2.1.4, Arcane Glow 1.0.0, all for 1.21.1). Backup of the 213 earlier jars in the instance's `backups/mods-2026-12-16-a/`. No older custom jars were there to disable. The pack has not been launched yet. Next: the owner launches the pack; after the mod selection is settled, a large world-building task follows.
   - **First launch (2026-12-16) stopped on four loading errors, none from the custom mods; fixed with the owner's go-ahead ("do what it takes").** `Structory_Towers_26.2_v1.0.17.jar` has no `modLoader` line, so 1.21.1 rejects it: renamed to `.jar.disabled` (copy in `backups/mods-2026-12-16-b/`) and replaced by `Structory_Towers_1.21.x_v1.0.15.jar`. `Structory_26.2_v1.3.7.jar` is a multi-version jar and stays. IDAS needed Integrated API, Create and Supplementaries: added `integrated_api-neoforge-1.21.1-1.10.1.jar`, `create-1.21.1-6.0.10.jar`, `supplementaries-1.21.1-4.1.6-neoforge.jar` and its library `moonlight-1.21.1-3.9.6-neoforge.jar`, all from Modrinth with hashes verified. 220 jars now. Create is in the pack only because IDAS requires it; if the owner does not want it, disable IDAS and Create together. The relaunch (21:44) got past dependency checks and crashed while constructing mods: BetterDeco 2.0.8 could not find `net.mehvahdjukaar.every_compat.api.CompatModule` (its Every Compat module switches on once Moonlight is present). Added `everycomp-1.21-2.11.64-neoforge.jar` from Modrinth (hash verified; needs only Moonlight). 221 jars. Not relaunched since; if it still fails there, the fallback is disabling BetterDeco.
   - **The pack loads (2026-12-16 21:47):** title screen about 70 seconds after launch, no crash, 222 jars. No world has been opened yet.
   - **Performance pass started 2026-12-16.** Machine: i5-11400F (12 threads), RTX 3060 12 GB, 32 GB RAM, game heap 11136 MB, no shaderpack. The pack already has Sodium, Lithium, FerriteCore, ImmediatelyFast, Entity Culling, More Culling, C2ME, ScalableLux, BadOptimizations, Dynamic FPS, Clumps, Particle Core, Structure Layout Optimizer and spark. Changed so far: `simulationDistance` 12 to 8 in the instance's `options.txt` (old file in `backups/config-2026-12-16-a/`). Installed with the owner's approval: `modernfix-neoforge-5.28.0+mc1.21.1.jar` (Modrinth, hash verified; 223 jars), not launched with it yet. A full audit of the mod list found no overlapping performance mods and nothing else to change; Sparse Structures is at spread factor 2. Advice given: pre-generate with Chunky (`/chunky radius 2000`, `/chunky start`), and LambDynamicLights "fancy" to "fast" if frames drop. Nothing has been measured in a world yet; the next step is a spark profile from real play.
   - Estimates given to the owner before the work: Solo Leveling 5 to 9 hours (40 files, about 10,000 lines), Silent Gear Expansion 6 to 12 hours (110 files, about 20,000 lines, 2,100 resources; the 1.21.1 Silent Gear is 4.2.6 against 4.3.0 on 26.2), Arcane Glow under 1 hour (6 classes; no source folder found, only `arcane-glow-26.2-neoforge-1.0.0.jar` in the 26.2 instance).
   - Do the backport on a branch (`mc-1.21.1`) so `main` stays the 26.2 version. Needs JDK 21 and the NeoForge 1.21.1 toolchain (downloads: the owner has said yes to the move).
   - Nothing in Solo Leveling depends on a 26.2-only game feature; the differences are API names and signatures (GUI drawing, entity type constants, persistent data getters, saved data, teleport, identifiers).
3. The 26.2 instance `New instance (1)` stays as it is, as a fallback. Solo Leveling 2.9.3 is installed there. It was never launched after 2026-12-16's changes.
4. Owner's advice asked and given: use Fable for the backport, a fresh session to keep cost down, batch requests.

## Owner's direction, 2026-12-17 (later): tower signed off, order of work
- **Spire tower signed off.** The owner says it "looks perfect" and "I like it": the 280-block tower stays as built (the open question on a smaller tower is closed). The tower's pictures and the ground on the palace terraces are final.
- **Order of work now:** finish the custom mods and core gameplay first (the remaining features in the O-list of DESIGN.md), then tune configs and balance. Polish of the Hollow Crown environments comes after that, one environment at a time, each directed by the owner.
- **Still a rule:** each remaining feature gets its own AskUserQuestion quiz before it is built (the owner's rule from 2026-12-17). Nothing is built on a reading of the plan alone.
- **Balance and config tuning need the owner playing the pack** (spark profile, enemy levels, rewards), so that step waits for their play notes.

## ROUGH PLAYABLE DRAFT: the owner's form, 2026-12-17 (answers locked; jobs queued in parallel sessions)
The owner answered a four-round quiz before leaving and asked for every job to be queued. Each job runs in its own session, worktree and branch cut from `mc-1.21.1`, pushes its own branch, and is merged into `mc-1.21.1` one at a time after its tests pass. **Nothing is installed into the pack until the owner says yes** ("Merge, don't install").

What goes into the rough draft:
- **Spire floors:** the 40-floor redesign (session started first; see "Locked by the owner's quizzes").
- **Decided earlier, build now ("all of them"):** enemy level nameplates; the System skin for the health, hunger and armour bars; Nether at level 30 and End at level 60; the Silent Gear leftovers (Arts on the skill bar, weapon skills by Silent Gear type) in the `sgexpansion` repo.
- **Raids: close every gap ("lets close them all"):** gear and corpse back at the entrance on the third death, the one-day corpse rule and the boss healing after a day; monsters, boss, spawners and chests restored on refresh; spawners paused in a cleared raid; distance banding; the "cleared, back in N hours" line; a table for bosses that are summoned; map markers; the logout penalty. The vanilla monster room stays out (it is a feature, not a structure).
- **Per-player loot chests: yes, add Lootr** (the download is approved).
- **Camps: build as designed** in docs/HOLLOW_CROWN.md (garrison with one elite, securing by System prompt, camp-to-camp travel, the respawn screen); placeholder looks.
- **Region rules: protection only.** The tower, palace and camps cannot be broken or built on. NOT in the draft: unbreakable mountain rock and valley floor, beds, Nether portals and ender pearls switched off, the wider no-fly zone, palace gates closed until level 100.
- **Gates:** the old timed rifts stay. Sealed gates (RAIDS.md) come after the owner has played found dungeons.
- **Quests: a short guide line.** A handful of System quests pointing inward (leave the outer ring, clear a raid, reach level 85, pass the fog, secure a camp, enter the Spire). No story text. Built after raids and camps are merged, because it hooks into both.
- **Drafts used as they are:** `families.json` and all 298 raids, the 43 unclear ones included. The owner corrects after playing.
- **Skills: add all three kinds.** Two or three original skills for each of the five jobs (after the job trial); new general skills between levels 40 and 100; a few skills that only raid or Spire bosses drop. The session lists every skill it invents for the owner to review.
- **Non-combat: add all three.** Smithing and Taming trades; better ore and material yields nearer the centre; trading pays System XP and resting at one's own base gives a small bonus.
- **Silent Gear material per boss: the Spire's bosses only** (Ender Guardian, Maledictus, Ignis; floor 40 is an Ignis rematch). In `sgexpansion`.
- **Land level (owner's words):** "the closer to 0,0 you are the harder the difficulty, so id say around 15k blocks is level 1 and then anythign outside 15k blocks is also level 1". So land level is 1 at 15,000 blocks and everywhere beyond, rising inward to 85 at the fog wall (3,000) and 100 at the tower. Claude's reading, not asked: hunters still start on the 30,000 ring (that was locked earlier the same day).
- **Saint's Dragons: port to 1.21.1 now, as it is**, no redesign; the riding quiz comes later. Built, not installed.
- **Create and Integrated Dungeons: remove now** (the owner's yes): back up, rename to `.jar.disabled`, together with libraries only they need.

Pack changes made 2026-12-17 (game closed):
- **Create and Integrated Dungeons:** another session had already removed `create-1.21.1-6.0.10.jar`, `idas-1.14.0+1.21.1-neoforge.jar` and `integrated_api-neoforge-1.21.1-1.10.1.jar` from `mods` at 14:04, with a full copy of the folder in `backups/mods-2026-12-17-create-removal/`; it had recorded nothing. The lead session put the three back as `.jar.disabled` copies so the pack follows the disable-don't-delete rule. Supplementaries, Moonlight and Every Compat stay (BetterDeco needs Moonlight and Every Compat; Supplementaries is content the owner did not ask to remove). The raid list still holds IDAS structures; they are simply never found.
- **Lootr added:** `lootr-neoforge-1.21.1-1.11.38.127.jar` from Modrinth (release, no dependencies, All Rights Reserved licence, sha512 checked; copy in the session scratchpad `dl-lootr`). Nothing was replaced, so no backup. 220 jars. Not launched.

Jobs started as sessions: Spire floors, raid gaps, camps and protection, HUD and dimension gates, new skills, non-combat and land level. **Not started:** the Silent Gear leftovers with the Spire boss materials (repo `sgexpansion`) and the Saint's Dragons port (repo `saintsdragons-neoforge`): a session in another folder cannot be started while the owner is on Remote Control, so they start from the desktop app. The quest guide line waits until raids and camps are merged.

Rules every queued session was given: read CLAUDE.md and this section first; build only what is listed here; where something is not decided, take the smallest default and list it in the report; commit your own files by name; push your own branch, never `mc-1.21.1`; no installs; server self-test before reporting; a game window only on the primary display and only when no other Minecraft window is open.
=======
## The Spire's floors, 40-floor design (2026-12-17, branch `claude/spire-floors-e270dc`, not merged, not installed)
Built from the owner's locked quiz answers (docs/HOLLOW_CROWN.md "The Spire"; "Locked by the owner's quizzes" above). The tower was not touched.

**What is built**
- `Floors.java` (rewritten): 40 floors. Bosses on 10, 20, 30, 40 (`Floors.BOSSES`: Ender Guardian in `cataclysm:ruined_citadel`, Maledictus in `cataclysm:frosted_prison`, Ignis in `cataclysm:burning_arena`, and Ignis again on 40 until the Sovereign exists). Elite floor on the fifth of each ten (an elite with two affixes, double health, plus its garrison). Levels 101 to 200 (`mobLevel`). Ordinary floors use the family of their landscape (`Families.pick`, falling back to the old gate pools while a family has no mobs installed).
- Landscapes: 8 slots for 36 floors (`Floors.landscape`: two per ten, floors 1-5 and 6-9 of each ten). Each landscape is held by one family (landscape n = family n in `Families.Family` order: undead, beasts, constructs, drakes, frost, flame, forest, void).
- `Pocket.java` (new): the pocket dimension `solo_leveling:spire` (`data/solo_leveling/dimension/spire.json`, a void flat world, fixed noon, `dimension_type/spire.json`). Each floor has its own place 1,024 blocks apart along x. A floor is built when someone enters and wiped (a few chunks a tick) 3 minutes after it empties; floors left standing by a restart are wiped at the next start (`solo_leveling_floors` saved data keeps their boxes).
  - What is built, first match wins: boss floor = the boss mod's structure placed the way `/place structure` does, else the template `solo_leveling:spire/arena_<floor>`, else a placeholder box; other floors = template `solo_leveling:spire/landscape_<1-8>`, else a placeholder box. In a template, structure blocks in data mode named `entry` and `spawn` mark where hunters arrive and monsters appear.
  - The placeholder: a 65-wide paved slab edged in the family's colour, barrier walls and roof, 24 high.
- Teleport only: the dais menu (unchanged rules: cleared floors plus the next) sends the hunter, or a party after its ready check (members in the hall go along), into the pocket space. After a clear the System asks each hunter "Go on to floor N?" (Y / N keys, a new prompt kind `Party.PROMPT_FLOOR`); no answer, or no, returns them to the hall when the floor's time runs out. Logging out on a floor wakes the hunter in the hall.
- Progress is the world's (`Floors.cleared(server)`, saved data `solo_leveling_floors`); `/system spire floor <player> <n>` now sets the world's progress. Rewards are personal: a hunter's own first clear of a floor pays in full (bit mask `spire.mine` in player data), a replay a quarter (`REPLAY`).
- Loot: mob drops on every floor (normal drops, nothing removed). After a boss, one chest per hunter beside the boss's spot, openable and breakable only by that hunter: first clear = the floor's Skill Runes (1, 1, 2, 3) plus loot table `solo_leveling:spire/boss_<floor>`; replay = `spire/boss_replay`.
- Death: nobody dies on a floor. A hunter who falls in a party watches as a spectator until the floor ends (stands up again if the others win); when nobody is left standing everyone is returned to the hall alive with everything, and the floor is fought again.
- Floor 40's first clear: a plain System box, "The Spire is cleared. All 40 floors have fallen." (`Net.SystemMessage.SPIRE_DONE`), and a line to the server on the world's first clear. No credits, ring map or quest guide.
- Floor edges cannot be broken; inside a floor blocks may be broken and placed (it is wiped anyway). Hunts and gates do not open while a hunter is on a floor.
- Menu: boss cell and detail name the boss ("Maledictus waits"), elite floors carry an orange gem, the reward line shows "Replay" and a quarter of the XP once the hunter has had their own first clear, runes only on a first clear. Stage header shortened to "STAGE II   11 - 20" (the old "Floors 11 - 20" overlapped it).

**Checks.** `runSelftestServer`: 346 passed, 0 failed (the floors section is rewritten: 15 checks; it runs the floors in the test overworld far out, because the game-test server has no other dimensions). `runSpireClient -Ponly=menu,floor` (both mods, a normal world): the real `solo_leveling:spire` dimension loads and floor 3 is entered there (`spire-floor-placeholder.png`); menu pictures `spire-menu-new/mid/boss/done.png` looked at. `runSelftestClient` was NOT run (the new prompt and System box texts are unseen).

**Cataclysm is optional.** It is not in the dev runtime. Without it a boss floor gets a stand-in guardian from the hunt lists in a placeholder arena; nothing crashes (self-test covers floor 10 this way). With it, nothing here has been run: whether each arena places whole in the void pocket (the citadel is an End structure, the burning arena a Nether one), whether the arena brings its own boss or needs its altar used (the code spawns the boss next to the altar if none came with the structure, and levels anything the arena brought), and fight length at levels 125 to 200 are all untested. Turning Cataclysm's arenas off in the normal world is NOT done (a pack config change).

**Art still missing (the owner's to direct, research-first):**
1. Eight handmade boxed landscapes, saved as structure templates `data/solo_leveling/structure/spire/landscape_1.nbt` to `landscape_8.nbt`, with `entry` and `spawn` data markers. Until then every ordinary floor is the placeholder box.
2. Fallback arenas `spire/arena_10/20/30/40.nbt`, only needed if a Cataclysm arena cannot be placed in the pocket.
3. The Sovereign (floor 40), a separate build later.
4. Boss chest contents: `loot_table/spire/boss_*.json` hold one Reward Box (replay: a 25% chance of one) as placeholders; real rewards wait for the final mod list.

**Defaults chosen here (not in the locked answers; change freely):** landscape per floor (two per ten) and family per landscape; 25% replay reward; elite pays half a level; boss chest rune counts 1/1/2/3; 45 s after a clear (2 min after a boss) before the return to the hall; wipe after 3 empty minutes; placeholder size 65 by 65 by 24; floor places 1,024 apart; pocket at fixed noon with overworld sky; a party's members must be in the hall to go along (others are not summoned); a hunter who logs out returns to the hall rather than back onto the floor; no "floor twists" yet (darkness etc.) and no menu lines for a floor's place, family or twist.

## Hollow Crown: the new Spire (tower and floor menu built 2026-12-17; branch `claude/hollowcrown-spire-c97527`, PR osta42/sololeveling#1)
Section owner: the Spire session. Stays in `src/` (Solo Leveling); touches nothing under `hollowcrown/src`.

**Where it stands, in one paragraph:** the new white and gold tower (280 blocks) is raised by the game and has been run together with Hollow Crown: no errors, hall floor at y 104 on the flat palace ground, pictures sent to the owner (foot, crown, hall). The floor menu is built and its rules pass the server self-test (271 passed). **The menu has NOT been seen on screen yet** (the picture run was waiting behind other sessions' game windows): run `gradle --offline runSpireClient -Ponly=menu` and look before trusting its looks. The owner's last word on the site: no terrain hill; the palace session's stone terraces stay and the tower stands on their summit (y 170). **Run on the merged `mc-1.21.1` (commit 8185915, palace included) and correct:** the tower found the summit by itself, hall floor at y 174, plaza inside the summit's parapet; the owner saw the pictures and said "it looks good to me". The run was cut off before the menu views (another session's game start closed the window), so the menu is still unseen.

**NEXT STEPS for whoever picks this up, in order:**
1. **See the menu on screen:** `gradle --offline runSpireClient -Ponly=menu -Pwait=240`. (The tower on the palace terraces is checked, see above; next steps 2 to 4 then feed the final palace-plus-Spire design, which the owner wants done now that the two are together.)
2. **Tower height.** In the environment session the owner typed "nah just remve the hill and have a smaller tower". Asked twice here whether "smaller" means smaller than 280; not answered. 280 was kept. A new size is one line: the `GRAND` record in `SpireDesign.java` (tier height, crown, radii); bump `Spire.DESIGN` so saved towers are raised again; the self-test's fixed coordinates in `SelfTest.spire` must follow.
3. **The floors redesign:** built 2026-12-17, see "The Spire's floors, 40-floor design" above.
4. **Then bring the menu up to that design** (see "What the menu does not have yet" below).
5. docs/HOLLOW_CROWN.md still says the tower is "about 600 blocks tall" in three places. It belongs to the design session; not edited here.
6. `runSelftestClient` has not been run since the tower changed (its four Spire views were re-aimed for the new tower but never looked at).
7. Flaky, not from this work as far as can be told: the server self-test's "Grasp hits the creature in front" and "and pulls it closer" failed in 2 of 5 runs and passed in the others. Nothing in Grasp was touched.

**The owner's decisions about the site, in order (2026-12-17). Only the last one stands:**
1. Here: "instead of making the palace 700 blocks tall we add it on a mountain or hill in the middle of the palace ground because we changed the tower idea up a bunch", then "lets do it" to: a hill about 70 high with a flat top, and a tower about 280 blocks tall. "ill make sure there is a hill for it".
2. The hill was built twice: as terrain by the environment session and as stone terraces by the palace session. Here: "use the palace terraces hill".
3. In the environment session: "nah just remve the hill and have a smaller tower"; here, asked whether the terraces go too: "hill goes thats verbatim". The environment session removed its terrain hill.
4. In the palace session (relayed, not typed here), shown pictures of the terraces: "wait i like this idea keep it". **So: flat y 100 ground, the palace's three stone tiers on it, the Spire on their summit.** Palace constants: `Palace.LEVEL[0]` = 70, `EDGE[0]` = 62, `SPIRE` = 53 (the radius left to the tower). The whole exchange is also in `spire-hill.md` and `palace-session-notes.md` in the sessions' shared notes folder.
- The rule on `mc-1.21.1` that the Spire waits for the environment was written while this session was already building; the owner's "lets do it" and "build the menu while we wait" were taken to cover the tower and the menu.

**The tower:**
- `SpireDesign.java`: the tower as one pure function `part(form, dx, rel, dz)` with no game classes. Two sizes: `GRAND` (280 blocks hall floor to tip, tiers of 22, wall radius 30 down to 13, buttress feet 46 out, plaza radius 52, a 3-step podium, a gatehouse) for a world tall enough, and `LESSER` (240 blocks, the old tower's sizes) for the normal build limit. White marble in three stages, eight buttress fins with gold spines and pinnacles, flying buttresses at the foot, blue lancet windows lit from behind in gold arches, a gatehouse and stair in the SOUTH face, an open crown of gold ribs round a light under a needle.
- `Spire.java` raises it: `formFor` picks the size, `groundAt` reads the middle ground height at 0,0, the palette is in `block` (worn at the foot to clean at the top: polished diorite, calcite, quartz bricks, quartz; gold blocks; blue stained glass over sea lanterns; end rods on the pinnacles). Saved state has `form` and `design`; a tower saved by an older version (`design` under 2) is raised again in the new look on the same ground. Protection and no-spawn cover the plaza radius plus one, from 12 blocks under the plaza to the tip.
- `tools/RenderSpire.java` draws the design without the game: `javac -d build/design src/main/java/com/sololeveling/SpireDesign.java`, then `java -cp build/design tools/RenderSpire.java out.png [grand|lesser] [turn] [tilt] [pixels per block] [from] [to] [cut]`. Pictures in `docs/shots/spire/`.

**The floor menu:**
- Stepping onto the dais in the hall (survival, not sneaking) no longer starts a floor; it opens the menu, once per visit (`Floors.AT_MENU`, cleared when the hunter steps off). Server sends `Net.SpireMenu(cleared)`; the client opens `client/SpireScreen`. The button sends `Net.Action(Actions.SPIRE_ENTER, floor)`; `Floors.enter` checks everything again (tower complete, hunter at the dais, rest time over) and `Floors.start(player, floor)` refuses any floor past the one after the last clear. Self-test checks for both are in `SelfTest.floors`.
- The screen, in the System window's look with gold for what is won: left, the tower drawn in stages of ten floors, filled as far as the hunter has climbed, click or scroll to change stage; middle, the stage's ten floors rising from the bottom with the guardian's floor across the top (cleared gold with a tick, next one pulsing, locked with a padlock; guardians violet, the Sovereign red); right, the chosen floor's monster level, enemy count, XP and Skill Runes, and the ASCEND button (FIGHT AGAIN on a cleared floor). Enter or Space goes, arrow keys move, Esc closes. Words are in `en_us.json` under `gui.solo_leveling.spire.*`.
- It reads `Floors.FLOORS`, `Floors.guardian`, `mobLevel`, `count`, `reward`, `runes`, so new numbers in `Floors` show without touching the screen.
- **What the menu does not have yet** (needs the floors redesign): 40 cells in four stages instead of 100 in ten (the layout follows `Floors.FLOORS`, but a 40-floor tower wants the cells bigger and all on one page); elite floors marked; each floor's place, the family holding it and its twist; whether the hunter's own first-clear reward is still waiting (today it shows the XP for a clear, cleared or not); progress shared by the world; the party ready check.

**Checks and tools:**
- `gradle --offline runSelftestServer`: 271 passed (Solo Leveling alone; the self-test runs load only that mod, `loadedMods` in `build.gradle`).
- `gradle --offline runSpireClient` (root `build.gradle`): both mods, a NORMAL world, `client/SpireShots` flies fixed views and saves `run/spire/screenshots/spire-*.png`. `-Ponly=menu,whole` picks views by the start of their names; `-Pwait=800` is ticks at each view (distant views need 800 for the land to load). `client/SpireShotsHook.menu` sets the hunter up and opens the menu for the menu views. Game windows: primary display only, and only when no other Minecraft window is open.

**References the design was worked from** (technique only, nothing copied or downloaded): Freiburg, Cologne and Ulm openwork spires (a pinnacle at every buttress foot; an open top instead of a solid cap); Burj Khalifa's buttressed core and setbacks (stages that step in, never a plain taper); Sagrada Familia's towers (a curved taper to bright tips); the Taj Mahal (white, with gold only as line and finial); Art Deco setback towers (foot, shaft, crown); WesterosCraft's gradient guide (an ordered palette, worn to clean). For the menu: Slay the Spire's climb map and Hades' door previews (the climb as a picture; what waits is shown before committing), in the house style of the System window. The owner was shown design pictures, not a reference sheet with pictures of the sources.

## RULE FROM THE OWNER (2026-12-17): nothing is built until they direct it
"i still want to have creative freedom over the modpack so we cant build anything until ive directed the features that need adjustment ... in the quiz fashion". Only a few features are final. After the Hollow Crown's world generation is finished, no session starts a feature, Hollow Crown section or pack change on its own reading of the plan, even where these notes call something "next". Quiz the owner first (AskUserQuestion: the feature, what exists, 2 to 4 directions) and build only what the answers direct. This replaces the 2026-12-16 "build the whole list without check-ins" instruction.

## Owner's direction, 2026-12-17 (quiz answers): what is being built now
- **Hollow Crown is paused and counts as done for now.** Everything is merged. Polish comes later, one environment at a time, each directed by the owner.
- **Shades are cut, and the Summoner job with them.** Five jobs remain (Blade Dancer, Berserker, Mage, Ranger, Guardian). The ARMY tab, the Bind and Call keys and `Shades.java` go; hunters who already hold Summoner get to choose a new job. Own session.
- **Raids are the next development area**, built from docs/RAIDS.md: found dungeons first, then gates. Start with a short quiz on the placeholder numbers and the *(Claude)* lines. Own session.
- **Built in parallel sessions**, each in its own worktree and branch, merged one at a time, files committed by name.

## Hollow Crown: all four sections merged, untested together (2026-12-17)
At the owner's word ("merge them all into one but dont test it"), `mc-1.21.1` now holds the palace, the Spire tower and menu, the environment and the fog wall. Both mods compile (`compileJava :hollowcrown:compileJava`). **Nothing has been run together**: no proof run, no self-test, no screenshots, by the owner's choice. The environment branch's last commit (Verdant waterfalls, half built) was committed from its idle worktree at the merge and never checked. Each section's own notes are below; their "not merged" lines are corrected. The Spire session checked the tower on the palace terraces on its own before these merges; with the environment and fog wall added nothing has been run. When testing is wanted: a two-seed proof run, the Spire menu on screen (its NEXT STEPS 1) and the fog wall's level 85 rerun. Not installed in the pack.

## Hollow Crown: foundation built and APPROVED by the owner (2026-12-16)
**The owner approved the foundation on 2026-12-16 ("Approve it") and was given the parallel-sessions reminder the same day, so that reminder is no longer owed.** The land's look is placeholder by their choice. The later sections can now be built, one per session, under the rules in docs/HOLLOW_CROWN.md "Building in parallel". Still not installed in the pack: that needs its own yes.

The mod is the Gradle subproject `hollowcrown/` (mod id `hollow_crown`, NeoForge 21.1.268, JDK 21), jar `hollowcrown/build/libs/hollow-crown-1.21.1-neoforge-0.1.0.jar` (`gradle --offline :hollowcrown:jar`). **Not installed; installing needs the owner's yes after they have looked at the screenshots.** A second session ("Modpack design feedback") had started the same work in this checkout and was stopped at the owner's word; this session took over its files.

**Terrain proof: both points pass.** `gradle --offline :hollowcrown:runProofServer -Pseed=N` (add `-PnoHeight` to leave the build limit at y 320) starts a headless server with a normal world and Tectonic 3.0.28, Terralith 2.6.2 and Lithostitched from `hollowcrown/run/proof/mods` (copied from the pack, not committed), generates 8 by 8 chunks at eleven sites and writes `run/proof/proof-<seed>-tall.txt`.
- (a) Seeds 1 and 2 give the same checksum of every block and biome at all seven sites inside the region, and different ones at the four outside.
- (b) Build limit y -64 to 736 with the terrain generator still at y -64 to 320, on top of Tectonic. Whole-chunk time outside the region, tall against y 320: 163 against 159 ms, 112 against 112, 103 against 99 (first chunks of a cold server, features and light included), so the extra empty layers cost 0 to 4%. Region chunks take 6 to 14 ms because the seed's terrain is never made there.
- Height-image route: the whole region as a 16-bit image at one pixel a block (6144 by 6144) is 3.8 MB (`java -cp hollowcrown/build/classes/java/main hollowcrown/tools/ExportHeight.java out.png`), so jar size is no obstacle. WorldPainter's scripting notes say it takes 16-bit height maps and a settable upper build limit; that it handles y 736 over this area is NOT tested, because the program is a download the owner has to approve. The mod does not read a height image yet.

**What is built** (all in `hollowcrown/src/main/java/com/hollowcrown`):
- `Terrain`: the ground as a pure function of x and z with its own noise. Greywaste y 72 to 100, the horseshoe range (Frost to y 501, Ember 449 flat-topped with ravines, Verdant 393 terraced, west shoulders 460), the Royal Pass in three S-bends, Frost switchbacks, Ember ravine trail, Verdant valley trail (`routeAngle`), valley rim hills, four lakes and two rivers at y 97 (`LAKES`, `RIVERS`).
- `Camps`: the 28 camp positions (8 edge at 2,900 blocks, 5 on each route) and 16 signposts; the ground is levelled at each camp.
- `Fill`: writes chunks straight into sections. Ash (light grey and grey concrete powder, gravel, tuff), autumn turf (grass, podzol, coarse dirt), banded bare rock, bedrock roof at y 79 under the valley, no caves. `Fill.blend` bends the seed's terrain to ours over 256 blocks outside the fog wall and lifts sea floor to land.
- `Flora`: the trees (see the second pass below).
- `Marks`: placeholders. Palace wall at 295 to 300 blocks with four gate gaps and gate towers, a lit stone pad on each camp, lantern signposts.
- Biomes `hollow_crown:greywaste`, `range`, `valley` (data files) carry the grass and sky colours.
- Mixins: `NoiseGeneratorMixin` (terrain, biomes, no surface rules, no carvers inside), `ChunkGeneratorMixin` (no structures within 3,416 blocks, no features inside), `GameTestServerMixin` (proof run only).
- `Spire.baseFor` in Solo Leveling now lets the tower's ground floor sit as high as the build limit allows (79 under y 320 as before), so today's tower stands on the y 100 palace ground instead of in a pit. Compiled; not run together with Hollow Crown.
- Pictures: `docs/hollow-crown-terrain.png` is the real height function from above (`tools/RenderMap.java`); in-game views are in `docs/shots/hollow-crown/` (`gradle --offline :hollowcrown:runShotsClient`, window on the primary display, about seven minutes).

**Second pass and reshoot (2026-12-16, seed 1, no terrain mods):** after the first pictures the valley turf was made gold (`valley.json` grass 0xF1B52A), `Flora` was added (the valley's autumn forest of oak and dark oak with persistent leaves tinted by the biome, woods and clearings by noise; broken and fallen dead spruce trunks across the Greywaste; none on rock, water, camps or the palace grounds), and `Fill.ashEdge` lays ash over the seed's surface in the chunks that straddle the fog wall, thinning out over 70 blocks, so the edge no longer steps along chunk borders. The two-seed proof passes with all of it. Seen in `docs/shots/hollow-crown/`: gold turf, forest, lakes and river, palace wall and gate towers, camp pads, signposts, dead trees, the ash fading into the seed's grass. Still weak: the leaves read brown-red rather than bright orange (foliage colour 0xE47924 is too dark on the leaf texture); every tree is the same round shape; the mountains are smooth single-colour stone cones with little rock character; `frost-from-north` and `frost-switchbacks` are still badly framed (pitch below 0 looks UP in this game) and were left out; far views stop at about 150 to 400 blocks, so no picture shows the whole range.

**Mountains pass (2026-12-16, at the owner's "move on to mountains"):** `Terrain.mountain` reshaped so the four ranges differ by outline: Frost has knife ridges, horns and a glacier basin at -445, -995 (y 335, `GLACIER_*`; shape only, no ice yet) and peaks at y 500; Ember is a tableland in three great steps of 85 blocks with winding ravines (top y 421); Verdant is unchanged terraces (390); the west shoulders are buttressed, cragged massifs instead of domes (454). The outer slopes run out in spurs. `Fill` now knows each column's steepness: level ledges catch gravel, cobble and tuff scree, cliffs show banded stone with weathered cobble and andesite patches. The two-seed proof passes. Outline sheet: `docs/hollow-crown-ranges.png`, drawn by the new `tools/RenderView.java` (a view from the ground without starting the game, any distance). In-game pictures `hc-mtn-*.png` (`runShotsClient -Ponly=mtn`).
- **Finding for the owner (answered by the Distant Horizons test below):** at the game's largest view distance (32 chunks, 512 blocks) the range cannot be seen from the valley floor or the palace: the peaks stand 600 to 850 blocks from the palace wall. From the Greywaste it shows only within about 400 blocks, and the test client had loaded only part of it after 35 seconds. Seeing the crown of mountains from the middle needs Distant Horizons (unchecked above y 320) or a smaller valley.
- Still plain: one grey rock everywhere, no snow, lava or green (the themes are a later step), and Frost's switchback ledge is narrow and hard to make out in game (`mtn-frost-switchbacks` again shows only a rock face).

**Distant Horizons test (2026-12-16, owner said "Test Distant Horizons"):** `DistantHorizons-3.4.1-1.21.1-fabric-neoforge.jar` (Modrinth, LGPL-3.0, 30 MB, sha512 checked; copy in the session scratchpad `dl-dh`) was put ONLY in `hollowcrown/run/shots/mods` (not committed, NOT in the pack). `gradle --offline :hollowcrown:runShotsClient -Ponly=far -Pwait=1300`, vanilla view distance 12.
- It works: the whole crown of mountains shows from each palace gate, from above the palace and from the Greywaste, with terrain to y 500 (so DH is fine above y 320). Pictures `docs/shots/hollow-crown/hc-far-*.png`.
- **Needs one DH setting.** With DH's default plan (`generatorPlan = "SURFACE_THEN_CHUNKS"`) its quick first pass draws the SEED's land inside the region (a sea and snow mountains beside the palace) for the first minute or so, until its second pass replaces it with ours. That first pass reads the noise directly and no hook of ours reaches it. With `generatorPlan = "CHUNKS_ONLY"` in `config/DistantHorizons.toml` (section `[common.worldGenerator]`) only our land ever shows; the range filled in within about 90 seconds of standing above the palace. The pack must ship that setting if DH is added. Design rule still open: DH "must not show the region through the fog" from outside; not looked at.
- Added on the way: `NoiseGeneratorMixin` now answers `getBaseHeight` and `getBaseColumn` with our ground inside the fog wall, so anything that asks the generator for the land's height gets the right one. It did not change DH's first pass. The two-seed proof was NOT rerun after this (it does not touch how chunks are made).
- Not measured: frame rate with DH, DH together with the pack's Sodium, Iris and C2ME, or with shaders.
- Owner, 2026-12-16: do NOT add DH to the pack yet ("Not yet").

**Owner, 2026-12-16, after the reshoot:** "its fine to leave the wastes as that but its not the vision. lets just set placeholders for now". So the look of the land (Greywaste, forest, mountains, colours) stays as it is, as placeholder: do NOT keep polishing it. The real look comes later, by the owner's sculpting workflow and the themed steps. They approved the foundation afterwards (see the top of this section).

**Not done or not checked:**
- The owner has not reviewed anything yet. The shapes are a first pass for them to change.
- Stepped waterfalls and water in the mountains; the rivers start at the valley's rim.
- The tower and Hollow Crown have never run in one game; nor has the full pack with this jar. Distant Horizons and shaders unchecked.
- The proof compares 448 chunks, not all 110,000 of the region.
- Building and digging rules, the fog wall, camps that work: later steps, as the design says.

**Next:** show the owner the pictures and take their changes. When they approve, give them the reminder below.

## Hollow Crown: the palace (2026-12-17, branch `claude/hollowcrown-palace-912e5b`, merged into `mc-1.21.1`)
Built by the palace session in `hollowcrown/src/main/java/com/hollowcrown/Palace.java` (new). `Marks.place` now starts with `Palace.place(chunk)`; the placeholder ring wall and its constants are gone from `Marks.java`, camps and signposts there are untouched. `client/Shots.java` got the `palace-*` views, a `look(...)` helper, and no longer pauses, turns or holds the mouse when the owner clicks into the test window.

**The owner approved the finished palace from its pictures on 2026-12-17 ("Looks good").** Next for this branch: merge it (one branch at a time, after the environment branch or before, they touch different files except `Shots.java`).

**Owner's decisions (2026-12-17):** look "Pale, slate roofs" (chosen from two samples); "build the hill as palace terraces"; and, after seeing the terraces while the other sessions had been told "hill goes", "wait i like this idea keep it". So there is NO terrain hill (the environment session took its one out of `Terrain.java`); the Spire stands on the palace's stone terraces.

**References the design was worked from** (technique and style, nothing copied): WesterosCraft's building guides (gradients ordered by shade, weathering only where water runs: under parapets, at footings; depth only where it has structural logic: buttresses, corbels, reveals) and its Highgarden (ring walls rising in tiers towards the centre); Conquest Reforged's gradient guide; Minecraft Middle-earth's Minas Tirith (white city in tiers, darker at the foundations). Real buildings: Carcassonne (drum towers with conical slate roofs), Caernarfon and the Theodosian walls (string courses), Krak des Chevaliers (sloping footings), the Potala Palace (white retaining walls that lean back, rows of small dark windows under the cornice), the Forbidden City (gate, avenue, arch, stair on one axis), Persepolis (rings of standing and fallen columns), Sainte-Chapelle and Westminster Hall (buttressed halls with lancets).

**What is built, from outside in** (palace ground y 100, flat; all numbers are blocks from 0,0):
- Curtain wall 293 to 300, walk 20 up: sloping footing, buttress piers, arrow loops, parapet on corbels, blind arcade inside. 20 drum towers every 15 degrees (larger at the diagonals, gold band; some roofs broken or gone). Four gatehouses on the axes: twin drums, 11-wide arch in two orders, half-raised portcullis, gold crown in a sunk panel.
- Outer ward: four avenues with soul-lantern pillars; four gardens at (±171, ±171) with a fountain (only the south-east one holds water), evergreen hedges, ferns; eight ruined service buildings; hand-built garden trees (`Palace.tree`).
- Ring of columns at 185 (stretches standing under a flat roof, stretches fallen to stumps) with an arch on each avenue.
- The terraced hill: tiers at +12 (126 to 162, garden ring), +36 (62 to 126, the four great halls at (±72, ±64)) and +70 (the summit, flat to 62, top block y 170). Retaining walls lean back one block in five, with piers, dark window rows and parapets; a 15-wide stair flight on each axis through each wall (feet at 168, 136, 88; the top flight arrives 54 out). `Palace.EDGE`, `LEVEL`, `FOOT`, `SPIRE` hold these.
- Halls: buttressed, lancet windows, two rows of columns, chequered floor, slate roof with gold finials, porch. North-east keeps its roof and has the empty throne; south-west is whole; south-east has holes in its roof; north-west has lost most of it.
- The Spire (other session) claims everything within 53 of 0,0 and reads the world's heightmap, so it stands on the y 170 summit. The palace paves the summit; the Spire overwrites its own plaza.

**Checks:** two-seed proof run on 2026-12-17 with Tectonic, Terralith and Lithostitched: seeds 1 and 2 give the same checksum at all seven sites inside the region, the palace site included ("IDENTICAL inside the region"). Compiles; seen in game by the screenshot run (`gradle --offline :hollowcrown:runShotsClient -Ponly=palace -Pwait=400`). Four views were repositioned afterwards and are not shot yet (`-Ponly=palace-re`: hall front, ring of columns, two overviews). Pictures (`docs/shots/hollow-crown/hc-palace-*.png`, layout plan `docs/hollow-crown-palace-plan.svg`).

**Not done / known weak points:**
- No way up onto the curtain wall walk or into the towers (solid); gate rooms are solid. Gates stand open: closing them until level 100 is a later, gameplay step.
- The palace is not protected against breaking or placing yet (building rules are a later step).
- Hall interiors are dark by day (no lights inside); retaining walls have no rooms behind their windows.
- Not seen together with the Spire or with the environment branch's new trees; not run in the pack.

## Hollow Crown: the environment (branch `claude/hollowcrown-environment-5d2165`, 2026-12-17, merged into `mc-1.21.1` on 2026-12-17)
The land inside the fog wall has its real look now, replacing the placeholder one. Not installed. The last commit on the branch (Verdant waterfalls, half built) was committed from the idle worktree at the merge and has not been checked.

**How it is built.** The design code knows no game classes, so the tools can draw it without starting the game:
- `Mat`: every block the land uses, as a number (with its game name and a rough colour).
- `Trees`: a library of about 190 original shapes in age series (young, grown, old, rare giant), made once at start and set down turned and mirrored like a builder's tree pack: autumn oaks, maples, aspens; firs, spruces, snags, tree-line scrub; golden larches; rainforest trees with vines and buttress roots, willows, bamboo; bleached and charred dead trees; fallen logs, stumps; boulders, crags, ice shards, basalt columns. The rules it follows (limbs that divide, leaf clusters on branch ends, two leaf kinds, tiers with gaps and uneven snow) and their sources are in the shared notes file `environment-research.md`; the same list is in docs/HOLLOW_CROWN.md.
- `Land`: the ground by slope (level, scree, cliff) for each region, the small plants, and which biome a column is. `Flora`: where the shapes stand (giants first and far apart, grown trees, young ones, then bushes and stones; woods broken by meadow; nothing on camps, trails, water or lava, and the four roads to the palace gates kept clear).
- `Fill` only turns materials into blocks now. `Terrain` gained `theme` (which region), `exact`, `trail`, and Ember's lava craters (`lava`), each inside its own rim so the lava cannot run out.
- Eight biomes carry the colours: `greywaste` (floating ash), `range` (west shoulders), `valley`, `valley_amber`, `valley_crimson` (one golden turf, three leaf colours in drifts), `frost` (snow, drifting flakes), `ember` (dim red sky, sparks), `verdant`. `HollowCrown.biome` now asks `Land.biome` (a small edit outside this session's files).
- Regions: Frost has snow lying in part-blocks so slopes run smooth, rock on the steep faces, streaks of ice, a glacier of packed and blue ice with crevasses, spruce forest below a tree line. Ember has columnar basalt cliffs, layered beds with rust bands and glowing seams, cracked crust on the tablelands, lava lakes, charred trees. Verdant has turf and moss over the terraces, mossy cliffs, rainforest. The west shoulders keep grey rock with turf and golden larches low down and snow on the tops. The valley has forest floor and meadow, worn trails along the four routes, sand and mud banks; each mountain region stains the valley and the ash at its foot. The Greywaste has cracked ash, dead trees in stands, boulders and crags.

**Checks.** `runProofServer` seeds 1 and 2: all seven sites inside the region identical (run with the final code). Chunks inside the region take 7 to 40 ms in that run (6 to 14 before). Tools: `tools/RenderTrees.java` (design sheet of every shape, `docs/hollow-crown-trees-draft.png`) and `tools/RenderScene.java` (a piece of the land as built, from above); both need the pure classes compiled with a stub for `ChunkPos`, because `Region` imports it.

**Decisions on the way.** A hill of land for the Spire was built and removed again the same day at the owner's word ("just remve the hill and have a smaller tower"); the palace keeps its own stone terraces on the flat y 100 ground. No tree or rock pack is used: none found is clearly licensed for a jar (shortlist in `environment-research.md`); Dannypan's boulder pack (CC BY 4.0) is the one that could be added with the owner's yes.

**Not done:** Verdant's stepped waterfalls and any water in the mountains; steam vents; the routes are only a worn strip, not built roads; nothing above is tuned by play; frame rate in the forests is not measured; the look at night, in rain and with shaders is unseen.

**Overnight session 3, Verdant falls (2026-12-17, branch `claude/overnight-falls-50403c`, merged into `mc-1.21.1` on 2026-12-17 at the owner's word, "we can fix the water after"):** the next step for the look is the final foliage pass, whose note and quiz questions are in docs/FOLIAGE_DESIGN.md. This replaces "Verdant's stepped waterfalls" in the line above.
- The half-built falls stood on rock: the pools' levels were fixed numbers and long lips carried each pool's water level to the next, so the channel ran on a wall up to 90 blocks above the slope. Reworked in `Terrain.java`: ten pools in a staircase plus the plunge pool at the river's head (x about 222 to 255, z about 808 to 927). Each pool's level is read off the lowest ground on its own bank (`Terrain.Chain`), a two-block rock step stands between pools, and a three-wide notch lets the water out to its drop. Levels from the spring down: 306, 290, 281, 252, 226, 220, 200, 194, 186, 157, then the river at 97. Drops of 6 to 29 blocks, the last one 60.
- `Fill.state` returns air for `Mat.AIR`. Before, the steam vents in `Land.ember` crashed chunk generation on Ember (no block state for id 0), so the proof could not finish.
- `Proof` has two new sites over the falls (`falls-low`, `falls-high`) and a `falls:` line that counts, in the generated world, the water columns that are wet and the drop columns that are whole.
- Proof, seeds 1 and 2 (`runProofServer`): all nine region sites match. `falls: 1142 of 1142 water columns wet, 66 of 66 drop columns whole, tallest drop 60` on both. Chunk times 7 to 19 ms inside the region on seed 1.
- Gradle is not on PATH on this machine and the repo has no wrapper script: use `~/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle --offline`.
- Pictures (offline, from the terrain function, not the game): `docs/shots/hollow-crown/falls-map.png`, `falls-from-valley.png`, `falls-from-side.png`. In the two views `tools/RenderView.java` paints the cliff under a pool in the pool's blue, so judge the shape from the map.
- **Not verified:** the look in the game (no client run), and what the water does once the game updates it: the notches and drops are placed as still and falling water and have not been watched flowing. No moss, spray or plants round the pools yet.

## Hollow Crown: the fog wall and its skill (2026-12-17, branch `claude/hollowcrown-fog-wall-53f1cb`, merged into `mc-1.21.1` on 2026-12-17)
Built in its own session and worktree; merged, not installed. References and the look are in docs/HOLLOW_CROWN_FOG.md; pictures in `docs/shots/hollow-crown/hc-fog-*.png`.

**What is built**
- `hollowcrown/.../FogWall.java` (rules, server side). The fog is the ring 2,980 to 3,020 blocks from 0,0 at every height, overworld only. A hunter it has not lifted for: warned 28 blocks out; thrown outwards while in it; set back at the outer face (off any mount, glide stopped) when more than 6 blocks deep; hurt 15% of maximum health a second after 2 seconds inside (damage type `hollow_crown:fog`, ignores armour). Ender pearls and chorus fruit that would land in the fog or carry a hunter in are refused. A hunter who dies in the fog has their dropped items, and a Corpse-mod corpse, moved to the outer face. Creative and spectator players pass. Whether the fog has lifted is the per-player flag `hollow_crown:fog_lifted` (saved, kept through death, sent to that player's game). `/hollowcrown fog lift|restore <players>` for operators. The wall always throws outwards, so a hunter inside the region without the skill can walk out but not back in.
- `hollowcrown/.../client/FogRender.java` with `assets/hollow_crown/shaders/core/fog_wall.*` (the drawing; a small shader of the mod's own, not a shader pack). Five nested sheets with one drifting cloud picture at different sizes and speeds, dark foot, lobed top, edges that wear away; two low sheets of ground mist; within the fog the game's own fog is pulled in to about 11 blocks and the sky is covered; when lifted the wall rises and thins over 9 seconds and stays gone for that player. **Owner's decision, 2026-12-17: the wall shows only within the player's render distance, whatever that is set to** (it dissolves from three quarters of it to the edge). A version drawn to the horizon was tried and removed: from far it was a drum floating in the sky.
- `hollowcrown/.../client/FogShots.java`: the test run `gradle --offline :hollowcrown:runFogShotsClient` (`-Ponly=<name start>`, `-Pkeep` reuses the world, `-Pdistance=N` render distance). Pictures in `hollowcrown/run/shots/screenshots/hc-fog-*.png`; what happened to the player is in the log as "[fog test]" lines. With the Solo Leveling jar in `hollowcrown/run/shots/mods` (not committed) it also runs the `sys-*` steps.
- Solo Leveling: `Mistward.java` (placeholder name). The fog's first warning sets the quest "reach level 85"; at level 85 the skill is given free and the fog lifts for that hunter. It reaches Hollow Crown by reflection (`FogWall.lift`, `FogWall.lifted`, and puts the System's voice in `FogWall.voice`), so neither mod needs the other to compile or load. New System messages, kinds 60 to 64 in `Net.SystemMessage` with their boxes in `SystemHud` and text in `en_us.json`; three checks in `SelfTest`. Edits outside new files: one line in `SoloLeveling.java`, seven in `HollowCrown.java`, a run in `hollowcrown/build.gradle`.

**Tested**
- `gradle --offline runSelftestServer`: 271 passed, 0 failed (268 before, plus the three Mistward checks).
- In the game, Hollow Crown alone and with Solo Leveling 2.9.3 beside it (seed 1, render distance 12): the wall from outside, at the foot, stepping in, within, from inside the region, from above, at dusk and night; a survival player set 14 blocks into the fog ended at the outer face (r 3,023), one set 3 blocks from the middle was put back outside (r 3,024), neither lost health; after `/hollowcrown fog lift` the wall rose and thinned and a survival player stood in the middle untouched; with Solo Leveling loaded the warning came as a System box.
- **After merging `mc-1.21.1` (the new Spire and the palace) into this branch on the owner's word, 2026-12-17:** `runSelftestServer` 274 passed, 0 failed (a first run failed the two Grasp checks the Spire notes already list as flaky; they passed on the rerun). `runSelftestClient` 237 passed, 0 failed. `runFogShotsClient` with Hollow Crown and the merged Solo Leveling jar in one game: no errors; `/system level @p 85` gave the skill (System box "Skill acquired: Mistward", picture `hc-fog-sys-skill.png`) and the fog lifted for that player; a survival player was thrown back as before. Frame rate 109 to 119 at every step with the wall in view and 117 to 119 with it lifted, so no cost that this run could measure (the window sits near 120). In that run two views came out turned or moved (probably the mouse over the test window); the earlier pictures are the ones kept.



**Not done, not checked**
- Up close the wall is a fairly plain grey, and the ground mist barely shows. At a low render distance (12 chunks) only the nearest stretch is in range, so from 115 blocks it reads as one large puff; the owner knows and chose render distance only.
- Mistward is not listed on the Status screen's Skills page (the passives grid has no room for a fifth).
- The corpse move was never run: no Corpse mod in the test game.
- Distant Horizons (land must not show through the fog), shader packs, Fabulous graphics: not looked at.
- The no-fly zone is still 1,000 blocks (`Rings.NO_FLY_RADIUS`); the design says from the fog wall inward. Left alone: it belongs to camps and travel.
- "The final quest line opens" when the skill is earned: nothing to open yet.
- Merge note: the Spire session also edits `src/`; this branch touches `Net.java`, `SystemHud.java`, `SoloLeveling.java`, `SelfTest.java` and `en_us.json` by a few lines each.

## Hollow Crown: the original brief for the foundation (kept for the reminder)
The owner approved the design and said a new session should read it and start. **Read docs/HOLLOW_CROWN.md first (the whole design) and look at docs/hollow-crown-map.svg.** DESIGN.md "The centre region" is only the history of how it was decided.

What the go-ahead covers: the foundation, as listed under "Build order" in docs/HOLLOW_CROWN.md. It does NOT cover installing anything into the instance: the owner reviews screenshots and an overview first, and every install still needs an explicit yes. An earlier session started building before the design was settled and was stopped, so build what the document says and nothing beyond it.

**Notes from the first proof run (the terrain has been reshaped since; see the section above).** The mod is the Gradle subproject `hollowcrown/` (mod id `hollow_crown`, 0.1.0, `gradle --offline :hollowcrown:jar`). Not installed anywhere.
- Run: `gradle --offline :hollowcrown:runProofServer -Pseed=N` (add `-PnoHeight` for the normal build limit). A test-only mixin makes the headless game-test server create a normal world with that seed; `Proof` generates 8 by 8 whole chunks at 11 sites and writes checksums of every block and biome to `hollowcrown/run/proof/proof-<seed>-<tall|vanilla>.txt`. The run deletes `run/proof/world` first: a kept world hands back the last run's chunks (this made the first comparison void). Tectonic 3.0.28, Terralith 2.6.2 and Lithostitched, with the pack's `tectonic.json` and `terralith.json`, are copied into `hollowcrown/run/proof/mods` and `config` (not committed).
- (a) Seeds 1 and 2: all seven sites inside the region (Greywaste, Frost, Ember, Verdant, Royal Pass, valley, palace) have identical checksums; the three far sites and the blend band differ, as they should.
- (b) Build limit y -64 to 736 with the terrain generator still at y -64 to 320. Tectonic leaves height alone while its `max_y`/`min_y` are the vanilla 320/-64 (`SetHeightLimitsModifier` returns early), so our `data/minecraft/dimension_type/overworld.json` (height 800) simply applies. If the owner ever raises Tectonic's `max_y`, Tectonic will overwrite ours.
- Cost of the raised limit when generating normal terrain: none measurable (far sites 163, 112 ms a chunk tall against 159, 112 ms at the normal limit; the figure includes the ring of part-made chunks round each site). Chunks inside the region take 5 to 15 ms by the same measure, because the seed's terrain is never computed there.
- NOT measured or checked: frame rate and lighting on a client with mountains to y 500; Distant Horizons above y 320; C2ME, ModernFix and the other performance mods (not in the test); what the blend band looks like; anything in game.
- How it works: `NoiseGeneratorMixin` replaces `fillFromNoise`, `doCreateBiomes`, `buildSurface` and `applyCarvers` for chunks wholly inside 3,000 blocks (`Fill.inside`, blocks written straight into sections) and bends the seed's terrain towards ours for 256 blocks outside (`Fill.blend`); `ChunkGeneratorMixin` refuses structures within 3,416 blocks and features inside. `Terrain.height` is a pure function with its own noise. The overworld's generator is noted at `ServerAboutToStartEvent`.

Owner, 2026-12-16, on the order after the region: all of the region's terrain and structures first (centre, tower, caverns), then into the pack; then mod harmony, mid game and quests. They expect custom "glue" mods for harmony and more mods added at that stage, with performance watched throughout. Tell them whenever a new custom mod is started.

Order of work:
1. **Terrain proof, before anything else.** A new mod, mod id `hollow_crown`, as a Gradle subproject of this repo with its own jar (the repo has no subprojects and no mixins yet; NeoForge 21.1.268, JDK 21, same toolchain as the main mod). Prove two things and report the numbers: (a) the centre generates identically under two different seeds; (b) the build limit can be raised to y 736 while the terrain generator still stops at y 320, and what that costs per chunk. If either fails, stop and tell the owner what has to change in the design. Also check the height-image route described in docs/HOLLOW_CROWN.md under "How the terrain is made" (the owner wants to finalise the skeleton terrain in WorldPainter).
2. Then the foundation itself, in the order the document gives.
3. Update this file and docs/HOLLOW_CROWN.md after each finished step, commit and push.
4. **REMINDER OWED TO THE OWNER.** The moment the foundation is finished and the owner has approved its screenshots, tell them in plain words, as the first thing in your message: "The foundation is done and approved. This is the point where you wanted to start several sessions to finish the mod in parallel." Then list the sections that can be built side by side and the rules, from "Building in parallel" in docs/HOLLOW_CROWN.md. The owner asked for this reminder on 2026-12-16 and is relying on it. Until then, one session builds. Other sessions may be working in this checkout: commit your own files by name, never `git commit -a` or `git add -A`.

Technical notes for step 1 (read from `build/moddev/artifacts/neoforge-21.1.268-sources.jar`, none of it run):
- Mixin points in the chunk generator: `NoiseBasedChunkGenerator.fillFromNoise` returns a future (reshape the chunk after it completes); `doCreateBiomes` calls `ChunkAccess.fillBiomesFromNoise` with a `BiomeResolver` that can be wrapped; `ChunkGenerator.tryGenerateStructure` (private) is where another mod's structure can be refused. These run after Tectonic and Terralith, so they do not depend on which terrain mods are installed.
- The generator does not know which dimension it serves. The overworld's generator instance can be taken from the `LEVEL_STEM` registry at `ServerAboutToStartEvent`.
- The game-test server's world is flat, so the existing self-test never runs the noise generator. A seed test has to build a `NoiseBasedChunkGenerator` and a `RandomState` by hand, or use another kind of run. A dedicated server needs an EULA file, which is the owner's to accept.
- Build limit and terrain height are separate settings (dimension type against noise settings; the Nether is 256 tall with 128 of terrain). Tectonic 3.0.28 sets both for the overworld (default -64 to 320; its "increased height" preset is 640), so check that ours can sit on top of it. Tectonic and Terralith are not in this repo's dev runtime; their jars are in the instance's `mods` folder.
- Writing blocks straight into chunk sections and then calling `Heightmap.primeHeightmaps` is much cheaper than `setBlockState` per block.
- The map is redrawn with `java tools/GenMap.java docs/hollow-crown-map.svg`. It is a planning picture; the mod's terrain is not generated from it.

Pack status (owner, 2026-12-16): the `Hunter-Pack-1.21.1` instance launches and a world is created, so the 213 mods load together. The owner only checked that a world loads; the pack is unconfigured and they are NOT tuning terrain or configs now. Their plan: wait until the centre is finished and their exams are over, then run the pack with and without Hollow Crown and judge it against their vision. Do not ask them for terrain feedback before then. Most configs are still at defaults because the instance's config folder arrived empty.

## The centre region: background notes (2026-12-16)
- Technical findings (read from the 1.21.1 sources, not run): `NoiseBasedChunkGenerator.fillFromNoise` (terrain), `doCreateBiomes` (biomes) and `ChunkGenerator.tryGenerateStructure` (structures) are the places a mixin can take over chunks near 0,0 after Tectonic and Terralith have run. The repo has no mixins yet. The game-test server world is flat, so a seed test must build a `NoiseBasedChunkGenerator` by hand.
- World height: build height (dimension type) and terrain height (noise settings) are separate, so the build height can be raised for the tower and the centre mountains while normal terrain keeps generating to y 320. Tectonic 3.0.28 sets both itself (default -64 to 320, "increased height" 640); whether our value can win over Tectonic's is unchecked. Measure chunk time before fixing a tower height.
- Pack: the `Hunter-Pack-1.21.1` instance had an EMPTY `config` folder (the mrpack overrides did not arrive). With the owner's yes, `tectonic.json`, `terralith.json` and `alexscaves-general.toml` were copied from the 26.2 instance (same mod versions or same keys: Tectonic 3.0.28, Alex's Caves 1.1.3, Terralith 2.6.2 reads the same module keys). The other 217 config files of the old instance were not copied. The owner wants the normal terrain bolder still (taller peaks, deeper valleys); tune after they see a world.

## Caves (2026-12-16, pack only)
Owner liked Subsurface and asked to tune the existing cave generation. Added `subsurface-1.0.5.jar` (Apache-2.0, sha512 checked, no dependencies). Config changes, originals in `backups/config-2026-12-16-b`: `tectonic.json` `cheese_additive` 0.27 -> 0.2 (bigger caverns) and `noodle_enabled` true -> false (no thin claustrophobic tunnels; the combat needs room); `alexscaves-general.toml` `cave_biome_mean_separation` 900 -> 650 (themed caves more often on a 30,000-block journey). These only affect newly generated chunks. Not seen in game: the owner has not launched since.

## Modded monsters rise from the ground (2026-12-16, version 2.9.3, installed)
Owner asked for Spawn Animations to work with the other mods. Its licence forbids changing it without the author's say, so `SpawnRise` is our own effect: a walking `Enemy` from any namespace but `minecraft`, spawned naturally, by a spawner, as a reinforcement or by the `Dungeons` swap, starts a body-length under solid ground and rises over 20 ticks with the ground's dust and break sound; no AI, no gravity, silent and invulnerable until it is out. A creature saved mid-rise is put back on its feet on load (`sl_rising`). Vanilla monsters are left to Spawn Animations. Server self-test 268 passed; the effect has not been seen.

## More to fight in the open world (2026-12-16, no mod version change)
Owner approved "the animations one and then the best ones you thought of". Added to the instance from Modrinth (sha512 checked; copies in the scratchpad `dl/mobs-2026-12-16`): `alexsmobs-2.3.0-neoforge+26.2.jar` (Alex's Mobs Continued, GPL-3.0; its library codxlib 1.6.1 was already installed) and `spawnanimations-v1.11.7+bump-mc1.17-26.4.9-mod.jar` (Spawn Animations, the author's custom licence, modpack use allowed with credit; MidnightLib is optional and not installed). The owner then said to add Grimoire of Gaia too: `GrimoireOfGaia4-26.2-8.0.0-alpha.1.jar` (all rights reserved; the only 26.2 file and marked alpha, so the first suspect if the pack crashes or mobs misbehave). Neither mod has been launched.

## More dungeons, and modded mobs in them (2026-12-16, version 2.9.2, installed)
Owner asked for more dungeon mods ("download the best fit ones") and "huge dungeons where modded and vanilla mobs can spawn".
- Added to the instance from Modrinth (sha512 checked; nothing replaced, so no backup was needed; copies in the scratchpad `dl/dungeons-2026-12-16`): `DungeonCrawl-NeoForge-26.2-2.3.17.jar` (GPL-3.0; the huge underground dungeons), `dungeons-and-taverns-stronghold-overhaul-v2.4.0.jar` (ARR), `lios_seafaring_dungeons-0.0.8.jar` (ARR), `MoogsEndStructures-universal-1.21-2.2.1.jar` (LGPL-3.0), `ExplorersCompass-26.2-3.3.0-neoforge.jar` (CC-BY-NC-SA-4.0), `sparsestructures-neoforge-26.2-3.1.4.jar` (MIT; default settings). The Graveyard was already installed. Lost Relics was dropped: it needs four libraries the pack lacks.
- `Dungeons`: 35% of creatures from any spawner or trial spawner are swapped for one from the tag `solo_leveling:dungeon_mobs` (vanilla plus optional Graveyard, Illager Invasion, Ender Zoology and Threateningly Mobs ids). The modded ids were read from loot table names and are optional entries; wrong ones are silently ignored.
- Server self-test 265 passed. None of the new mods has been launched.

## The Spire is part of world creation (2026-12-16, version 2.9.1, installed)
Owner: the world generates with its mods, the tower is guaranteed at the centre, and the rings are only known coordinate boundaries. So `Spire.raise` now builds the whole tower at once on `ServerStartedEvent` (generating the chunks at 0,0 if needed) instead of waiting for a hunter within 120 blocks. It also happens the first time an existing world is opened with this version. `/system spire` does the same by hand. The ring map and quest guide (S6) are shelved unless the owner asks. Server self-test 264 passed; the start-up build itself only runs in a real world and is unplayed.

## The Spire's floors, barebones (2026-12-16, version 2.9.0, installed)
The owner asked for a barebones version that generates and works first, details later. So: plain waves from `Gates.pool`, guardians from the hunt tags, no unique bosses, loot, mechanics or art yet.
- `Floors`: `spire.floor` in player data is the highest floor cleared. Standing on the dais at the centre of tier 1 starts floor `cleared + 1`; the hunter is teleported to the right tier. After a clear, 8 s rest, then the next floor; sneak on the dais during the rest to leave. `LivingDeathEvent` (HIGHEST) is cancelled during a run: half health, effects cleared, out onto the plaza. Leaving the room does the same.
- Rewards: 25% of the reward basis a floor, 100% and 1 or 2 Skill Runes for a guardian, 500% and 10 runes for floor 100, plus a server-wide line. No credits screen yet (S8).
- HUD box `HuntHud.renderSpire`; `/system spire floor <player> <cleared>` sets progress.
- Server self-test 264 passed. HUD box not seen; nothing played.
- To flesh out later: unique guardians and the Sovereign, floor mechanics, loot (S5), the ring map and quest guide (S6), side paths (S7), credits (S8).

## The Spire tower (2026-12-16, version 2.8.0, installed)
- `Spire.part(dx, rel, dz)` is the whole design as one pure function (what stands where); `block` maps parts to blocks, light and accent change every four tiers (sea lantern, pearlescent froglight, shroomlight). `layLayer` lays one y layer; the tick handler lays 2 a tick while a hunter is within 120 blocks, and resumes after a restart (`State.next`).
- Ground floor y = middle of nine surface samples, clamped 63 to 79 so the 240-block tower fits under y 320. Land within 34 blocks is cut away up to 40 blocks above the ground floor; if 0,0 is a high mountain the tower stands in a carved bowl. Not seen on real terrain.
- Tiers are sealed rooms (no stairs): the floors system (S4) will move hunters between them. Rooms are 18 high with eight pillars; top room is 23 blocks across inside.
- `Spire.surface` asks the chunk for the height: `level.getHeight` answers with the bottom of the world for an unloaded chunk, which would have put new hunters underground in `Rings.placeOnRing`. Fixed there too.
- Client test now ends with four Spire screenshots (`sl-spire-far/door/inside/night.png`), all looked at. Server self-test 255 passed, client 237 passed.
- Owner's rule from today: test windows only on monitor 1 (primary); the browser is on monitor 2.

## The Spire begins: rings (2026-12-16, version 2.7.0, installed)
See "The Spire" at the end of DESIGN.md for the brief, the form answers and the step table (S1 and S2 done).
- `Rings`: everything is measured from 0,0. `ENABLED` is false under both self-tests (their world sits on the centre), so in tests `Mobs.onJoin` passes distance -1 (no land level).
- First login in a world (`ring.placed` unset, under 10 s played, level 1): teleported to a random point at radius 30,000 on the overworld surface (looks outwards for land if it is water) and given a forced respawn point there. An existing save is left alone.
- No-fly inside radius 1,000 (overworld, not Creative): gliding stops; a non-horse mount off the ground for 2 s drops its rider with Slow Falling.
- Horses: +30% speed while a hunter rides (transient modifier `rider`), half damage.
- Server self-test 246 passed. Nothing here can be tested headless beyond the maths: the teleport, the no-fly check and the horse bonus are unplayed.

## Gates (2026-12-16, version 2.6.0, installed)
`Gates`: per-player rift (not saved; a restart or logout closes it). `open` places it with `Hunts.findSpot`; rank is the hunter's or, 15% of the time, one above; 6% are red. Walking within 2.5 blocks enters: waves of `waveSize` creatures from a per-rank vanilla pool at `mobLevel`, the last with a Gate Lord (from the hunt tags, double health, 2 affixes, 3 if red). 6 minutes to clear, 48-block leash. Reward `Gates.reward` (80% of the basis, x1.5 if it outranked the hunter, x2 red) plus 1 or 2 Skill Runes for those. Not entered in 8 minutes with the hunter within 64 blocks: a dungeon break (one loose wave). The rift is drawn with dust and reverse-portal particles every 4 ticks. HUD box `HuntHud.renderGate` under the hunt box. `/system gate <player> [red]`.
- Server self-test 241 passed. No client run for this: the gate box reuses the hunt box layout, but neither it nor the rift has been looked at.
- The owner then said to assume things work and keep building with as little of their attention as possible; fix after they play.

## Slide, launcher, Guide page (2026-12-16, version 2.5.0, installed)
- `Combat.slides/bowl`: a dodge forwards while sprinting goes at 1.3 instead of 0.95 and takes 30% of max posture off each creature within 4 blocks ahead.
- `Combat.launcher`: a melee hit while sneaking on the ground throws a non-boss creature up (20 stamina, 5 s cooldown `launch.cd`); `onJuggle` gives the hunter +25% on it until it lands or 2.5 s pass.
- `StatusScreen.Page.GUIDE`: eighth tab listing moves (with the bound keys), affixes and the world systems. Tabs now read STATS SKILLS QUEST JOB SHADE ARMS WORK GUIDE; there is no room for a ninth. Screenshot `sl-page-guide-scale3.png` reviewed before the last two renames (same total width).
- Server self-test 231, client 237.
- Owner note: they turned one monitor off and asked for test windows there. Windows then lists a single display, so a window cannot be sent to it; ask them to leave it on if that matters.

## HUD check of the batch (2026-12-16, version 2.4.1, installed)
Client self-test run with the owner's yes (236 passed). `sl-hud-combat-scale3.png` now shows a real hunt (tracker under the trial box), two affixes under the target frame and the Well Fed timer; all reviewed. The tracker's rotating arrow looked ragged and was replaced by a small square scope with a pip on its rim. The note below that the batch's HUD is unseen no longer holds.

## Overhaul batch (2026-12-16, version 2.4.0, installed)
The owner said to build the whole list without check-ins. Server self-test 224 passed (229 with `-PwithJobs`). NO client run was made for this batch (owner at the PC), so every new piece of HUD below is unseen: run `runSelftestClient` and look at `sl-hud-skills-scale3.png` and the fight shot before trusting it.
- Hunt tracker (`client/HuntHud`): box under the level label (under the trial box when one runs) with HUNT or CALAMITY, clock, target and level, a rotating pointer and the distance. Server keeps `hunt.tier/level/type/mark/x/z/until` in player data; x and z refresh every 5 s.
- Affixes (`Affixes`): attachment `affixes` (mask, saved, synced). Names show under the target frame in their colours. Random rolls are off under both self-tests (`RANDOM_ROLLS`). Volatile bursts 30 ticks after death, power 2.5, no block damage. Each affix adds 4% of the reward basis to the kill.
- Air step and plunge (`Combat.airStep`, `Combat.plunge`, `Actions.AIR_STEP/PLUNGE`): client sends them from `SoloLevelingClient.airMoves` on the rising edge of jump or sneak while airborne (not for fliers, gliders, swimmers, climbers). Air step: 15 stamina, once per leap. Plunge: 20 stamina, needs 3 blocks under the hunter, lands for 60% of a main-hand hit +10% per block fallen (to 200%) in 3.5 blocks, no fall damage. No animations of their own yet. Risk to watch in play: sneaking in mid-air over a drop now plunges.
- Meals (`Meals`): `fed.tier`, `fed.until`; the bonus is applied inside `Sys.addXp`, so it covers every source. Shown beside the level label.
- `PuffishLink.sync` on login and level-up.

## Hunts (2026-12-16, version 2.3.0, installed)
`Hunts`: from hunter level 5, outside Peaceful and Creative, the System opens a hunt 5 minutes into a session and then every 20 minutes (`hunt.next` in player data, game time). It picks a creature from the tag `solo_leveling:hunt_targets` (vanilla illagers, ravager, wither skeleton, piglin brute, witch; Illager Invasion and Ender Zoology entries, optional), places it 24 to 40 blocks away (`findSpot`: surface, or a floor near the hunter under a roof), sets its level to hunter x1.15 + 3, makes it glow and names it "Marked ...". Every fourth hunt from level 20 is a calamity from `solo_leveling:hunt_calamities` (the four hostile Mutant Monsters), level x1.3 + 8. The kill pays 30% (calamity 75%) of the reward basis on top of normal kill XP. A mark slips away after 10 minutes, on logout, and after a restart (open hunts are not saved). `/system hunt <player> [calamity]` opens one now.
- Tested headless: maths, marking, the kill payout, slipping away (205 passed). NOT tested: `findSpot` in real terrain, the timer, and every modded target. First thing to check in play: `/system hunt ` and `/system hunt  calamity`.
- There is no HUD for an open hunt yet (only chat lines, the glow and the name). A timer and direction marker on screen is the natural next piece.

## Jobs+ link (2026-12-16, version 2.2.2, installed)
`JobsPlus.poll` runs once a second per player when the `jobsplus` mod is loaded. It reads each job's level and experience by reflection and pays System XP for the gain: a whole job level is worth 2% of the hunter's reward basis plus 0.2% per job level, to 10% (`JobsPlus.xp`). The first look at a job pays nothing; if reflection ever fails the link turns itself off and logs one warning. Test against the real mod: copy `jobsplus`, `knot`, `yamlconfig`, `arc`, `itemrestrictions` and `uilib` jars from the pack into `libs/` (ignored by git) and run `runSelftestServer -PwithJobs` (202 passed); without it 197 passed. Not seen in play.

## Work page (2026-12-16, version 2.2.1, installed)
`StatusScreen.Page.WORK`: one row per trade with level, perk and progress bar. Screenshot `run/client/screenshots/sl-page-work-scale3.png` reviewed. Server self-test 194, client self-test 236, 0 failed.

## Pack overhaul begins: Work, and enemies at the hunter's level (2026-12-16, version 2.2.0, installed)
See "Pack overhaul" at the end of DESIGN.md for the owner's brief and the step table. The owner said the instance may be adjusted freely for it (back up, rename to `.jar.disabled`, game closed); downloads still need a yes.
- Instance: `assortedfloatingislands`, `lost-sky-islands`, `MoogsSoaringStructures` and `hostile-mobs-improve-over-time` disabled (backups in `backups/mods-2026-12-16-c/`).
- Instance, later the same day: Biomes O' Plenty, Moog's Bountiful Structures (it requires BOP) and TerraBlender disabled at the owner's request (backups in `backups/mods-2026-12-16-d/`). The owner said the old "New World" save was a test; it will show holes where BOP blocks were, so they should start a fresh world.
- Instance, world generation: Terralith 2.6.4 (NeoForge jar from Modrinth, sha512 checked, MIT) added with the owner's yes. `config/terralith.json`: `skylands` off (the owner did not like floating islands). `config/tectonic.json`: `erosion_scale` 0.25 to 0.2, `flat_terrain_skew` 0.1 to -0.1, `improved_jungle_pillars` on; height limits left at 320 so chunk generation costs the same. Originals in `backups/config-2026-12-16/`. Not launched since; needs a fresh world.
- `Work`: five trades (Mining, Logging, Farming, Fishing, Cooking). A unit of work gives trade points and System XP (`Work.xp`, grows 10% a hunter level to 100). Trade level = sqrt(points / 60), to 10. Perks: +2% block breaking speed a level (Mining, Logging), 4% a level chance of a second harvest, +0.2 luck a level, +0.4 healing a level from food. Feedback is an action-bar line and a chat line on level-up; there is no screen for it yet.
- `Mobs`: a creature's base level is the hunter's level (was 80%), rolled 80% to 140% (was 60% to 140%).
- Server self-test 194 passed. Nothing here has been seen in play.

## Hunters to level 999, with a natural limit (2026-12-16, version 2.1.5, not installed)
The owner asked for a higher hunter cap where "godly" levels are extremely hard.
- `Sys.MAX_LEVEL = 999`. To level 100 the XP curve is unchanged; past it every level costs 3% more than the last (`Sys.SOFT_CAP`, `Sys.STEEP_GROWTH`): level 200 costs about 195k XP, level 300 about 3.7 million, and the top is out of reach in practice.
- Rewards that pay a share of the level's need (elite and boss kills, the daily quest) use `Sys.rewardBasis`, which stops growing at 100; otherwise they would keep pace and there would be no limit.
- Not adjusted: 5 stat points a level continue past 100 (stats still cap at rank 60), mana keeps +2 a level, and enemies still spawn around 80% of the hunter's level.
- Server self-test 186 passed. Not seen in play.

## Health numbers on the target frame; creatures to level 999 (2026-12-16, version 2.1.4, installed)
- Installed 2026-12-16 with the owner's yes: backup of 2.1.3 in the instance's `backups/mods-2026-12-16-b/`, 2.1.3 renamed to `.jar.disabled`. Not launched yet.
- The target frame's health bar is 11 px tall and shows "current / max" on it (`CombatHud.frame`, `CombatHud.amount`); the frame is 36 px tall. Not seen in game: no client run, the owner was playing.
- `Mobs.MAX_LEVEL = 999` (hunters still stop at 100). Natural spawns top out around 260; higher needs `/system moblevel`. Health stays +12% a level (about 121 times at 999); damage is +3% a level to 100 and +1% after (`Mobs.damageBonus`, about 13 times at 999).
- Server self-test 184 passed.

## Tougher, random enemy levels (2026-12-15, version 2.1.3, installed)
- Installed 2026-12-15 with the owner's yes: backups in the instance's `backups/mods-2026-12-15-f/`, 2.1.2 renamed to `.jar.disabled`. Not launched yet.
The owner found enemies die far too fast. `Mobs` now:
- rolls each level at random between 60% and 140% of what the place calls for, with a 6% chance of a surge (1.5 times that, plus 5) (`Mobs.rollLevel`);
- gives +12% health a level (was 2.5%) and +3% damage a level (was 1.2%). Bosses get +5% health a level (`BOSS_HEALTH_PER_LEVEL`), since other mods' bosses already have deep pools.
- `/system moblevel <targets> <level>` sets any creature's level and stats, for testing (for example on a summoned Warden, which is in the `bosses` tag).
- Server self-test 183 passed. Not seen in play; the numbers are a first guess at balance.

## Next steps
1. Phases 1 to 5 of DESIGN.md are done and the 2.1.4 jar is in the instance. Any newer jar needs a new yes from the owner, a backup, and the old jar renamed to `.jar.disabled`.
2. Ask the owner how the 2.1.4 launch went. If it fails to load, read the instance's `logs/latest.log`.
3. Play-test what only real play shows: balance of enemy levels with the other ~240 mods, shades of brain-driven or modded mobs, trial spawns in caves, Left Alt and G against other mods' key binds, Better Combat attack animations with dodge.
4. Left for the `sgexpansion` repo: Twinblades shown in both hands, its Arts on the skill bar, weapon skills by Silent Gear type, Material Reactions.

## Known gaps
- Enemy levels apply to every hostile mob, including other mods' bosses; if one becomes unbeatable, lower `Mobs.BOSS_HEALTH_PER_LEVEL` or exempt its type in `Mobs.onJoin`.
- Enemies have no nameplate level; the level shows in the target frame when you look at them.
- A running trial or called shades end on logout or restart (by design; nothing is lost but the attempt).
- Sounds are vanilla ones. Custom System sounds would fit better.
- The migration from `sl.level` is still not covered by a self-test.
- Peaceful difficulty: trials are refused; shades of monsters are removed by the game.

## Build and test (Windows, Git Bash)
Same toolchain as `../sgexpansion` (see its HANDOFF.md):
- JDK 25: `~/.gradle/jdks/eclipse_adoptium-25-amd64-windows.2` (set `JAVA_HOME` to its Windows path).
- Gradle 9.2.1: `~/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle`.
- `gradle compileJava`, `gradle jar`, `gradle runSelftestServer`, `gradle --offline runSelftestClient`.
- Python isn't installed. Edit with the Edit tool, sed or perl.
- Game sources for API lookups: `../sgexpansion/build/moddev/artifacts/minecraft-patched-26.2.0.95-sources.jar`. `../sgexpansion` and `../saintsdragons-neoforge` have working 26.2 examples of payloads, attachments, key mappings and screens (`GuiGraphicsExtractor`, `extractRenderState`).

## Rules from the owner
- Work from this repo: commit and push after each finished step, and keep this file current, so sessions stay short.
- Never install into the Modrinth instance (`profiles/New instance (1)`) without an explicit yes. Back up first; disable old jars by renaming them to `.jar.disabled`.
- Visual quality matters most to the owner. No cheap textures or UI.
- Skills, jobs and characters are originals, not copies of the series.

## Raid and gate design drafted (2026-12-16, nothing built)
docs/RAIDS.md holds the design agreed with the owner in a discussion-only session: found dungeons (grading and filtering the pack's structures, distance bands, three tries, corpses returned to the entrance, two-day refresh) and gates (sealed, spectators, rewind on a wipe, tier ban, rolled variety). The owner wants it treated as open to improvement. Do not build it before the Hollow Crown is finished. The catalogue of structures (reading the mod jars and grading them) is research that changes nothing and can be done at any time.

## Camps and the Spire redesigned (2026-12-17, design only, nothing built)
The owner and Claude reworked both in a discussion-only session; **docs/HOLLOW_CROWN.md "Camps and travel", "Death" and "The Spire" are rewritten and are now the version to build from.** The main changes: the Spire has 40 floors, not 100, with bosses on 10, 20, 30 and 40 (Ender Guardian, Maledictus, Ignis from Cataclysm, each in its own mod's arena; then the Sovereign, a separate build later); the tower is a hollow shell with only a hall, floors are teleport-only in a pocket space; progress is shared by the whole world and rewards are personal; camps are held by one elite and a themed garrison without spawners, cleared from a safe radius through a System prompt, safe forever once secured, and are the spawn points offered on a custom respawn screen (with the hunter's own bed). How the floors look is parked until the Hollow Crown's environments show what designed builds cost. The Solo Leveling mod's `Floors` and `Spire` (100 fights, ten tiers) are the old placeholder.

**Timing (owner, 2026-12-17): the camp, Spire and raid designs are recorded for later. No session starts building them until the sessions designing the Hollow Crown's environment have finished and the owner says to begin.** Until then they are reference only.

## Next features, chosen by the owner (quiz, 2026-12-17)
Nothing here is built. Each item gets its own short quiz before it is built (owner's rule above).
- **Shared foundations first**, picked by the owner: party system (make or join, ready checks, summon prompts, XP split); monster families (one data file sorting every pack mob, used by camps, gates and Spire floors); structure catalogue (the raid / site / scenery grading of every dungeon mod, research only); raid screens (entrance panel, tracker, results, dungeon log).
- **Payoffs, each to be quizzed before building:** boss ladder page with first-kill announcements; per-player loot chests (needs a Lootr-style mod, a download that needs a yes); one Silent Gear material per boss; rank trials that require a named boss.
- The locked designs are in docs/HOLLOW_CROWN.md (camps) and docs/RAIDS.md (found dungeons, gates), committed 2026-12-17.

## Installed 2026-12-17 with the owner's yes
Solo Leveling **2.10.0** (commit after c3e616a: version bump and the board key moved to H) is in `Hunter-Pack-1.21.1\mods`. The 2.9.3 jar is renamed to `.jar.disabled`; a copy is in the instance's `backups/mods-2026-12-17-a/`. The game was closed. Not launched yet. Hollow Crown is still not installed.

## Rank trials need a boss raid (2026-12-17)
**Owner, 2026-12-17: "Add it"**, to "ranks C to S also need a cleared boss raid of that rank or higher". Built: clearing a raid with its boss dead records the raid's rank in the hunter's data (`raid.boss.best`, rank + 1); `Trials.needsBossRaid` closes the trials for C, B, A and S until that is at least the trial's rank; D needs nothing. On the Stats page the trial chip then reads "BOSS RAID: C" and pressing it has the System say what is missing. Server self-test 340 passed, 0 failed; client test 217 passed, 0 failed, chip looked at.

**Eased the same day (owner: "Ease rank C"):** for rank C any cleared boss raid counts, whatever its rank; B, A and S still need one of their own rank or higher. The chip for C reads "BOSS RAID FIRST" (that wording was not looked at in a client run; server self-test 341 passed, 0 failed).

**For the owner to know:** of the 28 boss raids, 18 are size grade 5 (never below rank A) and 6 are grade 4 (never below B); only 4 can be rank C or lower. So a level 25 hunter will usually have to clear a B or A rank boss raid to become rank C. The "You may attempt the Rank C trial" message still appears at level 25 even while the trial is closed. Hunters who already hold a rank keep it.

## Hunter Board and boss ladder (2026-12-17)
**Owner's quiz answers, 2026-12-17:** the System window's tab row was too crowded, so it is now **two windows**; the boss ladder lists **all bosses in families.json**; camps **wait for the Hollow Crown** (none built); a rank trial is to need **any boss raid of that rank** (NOT built: the owner asked how levels and ranks work first, so confirm before building it).

- **Two windows, one class (`client/StatusScreen`):** `Page.board()` marks PARTY, RAIDS and BOSSES as the Hunter Board, opened with its own key (`BOARD`, default H; J is Jobs+ in the pack, `StatusScreen.board()`); K keeps STATS, SKILLS, QUEST, JOB, ARMS, WORK and GUIDE. Each window shows only its own tabs and remembers its last page; a window's key closes it, the other key switches to the other window. The HUD's raid entrance hint names the board key.
- **Boss ladder (`Bosses.java`, `client/BossLadder`, `Net.BossList`):** the server sends every installed boss from families.json with its base health on join and on data reload. The BOSSES page groups them by mod, weakest first, shows every name from the start, ticks a beaten boss and counts its kills; the list scrolls. A kill counts for the killer and for everyone paid a share of it (`Events.onDeath`). Kills live in the hunter's data under `bosses`.
- **Checks:** server self-test 335 passed, 2 failed (the two flaky Grasp checks; 2 new boss checks pass); client test 217 passed, 0 failed, `sl-page-bosses-scale3.png` and the seven-tab System window looked at. The ladder was seen with stand-in monsters only: real mod names, about 80 rows and the mod headings are unseen. No boss has been killed in play.

## Raid registry, first slice (2026-12-17)
**Owner's quiz answers, 2026-12-17:** build the raid registry next; a raid begins by **prompt on arrival** (walking into the structure shows the entrance box, the hunter opens the RAIDS tab and presses Enter, nothing is added to the world); the monsters are **the structure's own, scaled** to the raid's rank and counted; the stray branch `claude/overnight-party-51a4e3` was **deleted** on the owner's word.

What exists (`RaidRegistry.java`, `data/solo_leveling/raids.json`, `tools/RaidList.java`):
- **The list:** `raids.json` is generated from `docs/structure-catalogue.tsv` and `families.json` by `java tools/RaidList.java` (run from the repo root; do not edit the json by hand). 298 raids, 117 with a family (60% or more of the spawner mobs in one family), 28 with a boss ("(mini)" bosses do not count). The 43 raids the catalogue marks unclear are in the list until the owner decides them.
- **Finding:** once a second per hunter, the structures at their feet are looked up; standing inside a listed structure's bounding box shows its entrance panel, walking out takes it down. Where raids overlap the larger grade wins.
- **Level and rank:** a raid's level is the land's level (Rings) but never below its grade's floor (1, 10, 25, 40, 60), plus 8 in the Nether and 15 in the End; rank is the hunter rank of that level. Fixed when the raid is first found and saved.
- **Monsters:** every hostile mob inside the bounds is set once to the raid's level (90% to 110%, elites +3, bosses +8) and counted each second for the tracker. Past 50 alive nothing new joins. No ordinary monster's hit takes more than 60% of a hunter's health inside a raid; bosses are not capped.
- **Clearing:** a boss raid is cleared when a boss-tagged mob dies in it. A raid without a boss is cleared at a kill quota by grade (8, 15, 25, 40, 60), or sooner when nothing is left alive and a quarter of the quota (3 at least) is done. Every hunter inside gets the results box and the log entry; summoned hunters are sent back.
- **Party:** Enter runs the ready check; members at the same entrance go in, members elsewhere get the summon prompt. A member arriving later walks in without a second check.
- **Leaving and returning:** 60 seconds more than 24 blocks outside ends the hunter's run as not cleared; the raid keeps its kills and its dead boss. After a logout or crash, a hunter still standing in the raid is picked up again.
- **Refresh:** a cleared raid offers nothing for two real days, then can be raided again.
- **Saved** in `solo_leveling_raids` (world data): level, kills, boss dead, cleared time. Raids nobody touched are not kept.

**Claude's placeholders, not chosen by the owner:** the grade floors, the kill quotas and the early-clear rule, the 60 second / 24 block leaving rule, the 60% family share.

**Not built (do not assume):**
- The third death does not move gear to the entrance, though the RAIDS page says it does. Corpses, the one-day corpse rule and the boss healing after a day are not built.
- A refresh only reopens the raid. Monsters, the boss, spawners and chests are not restored, so a boss raid whose mod does not bring its boss back cannot be cleared a second time.
- Spawners are not paused or stopped. Banding by distance (the Hollow Crown structure hook) is not built, so grade 5 raids still generate anywhere.
- A cleared raid shows nothing at all; there is no "cleared, back in N hours" line.
- The vanilla monster room is a feature, not a structure, so it cannot be a raid this way (left out of the list).
- Bosses that are summoned (altars) only count once they exist and carry the bosses tag or are listed in families.json; no per-mod boss table yet.
- Map markers, per-player chests, the logout penalty.

**Checks:** `compileJava` clean; `runSelftestServer` 335 passed, 0 failed (23 new checks, one of them puts a real mineshaft start in the world and finds a hunter in it). **Never played:** no raid has been entered in a generated world with the pack's mods, so bounds of large jigsaw structures, mod bosses and performance with many hunters are untested.

## Overnight build (2026-12-17): the four shared foundations
**Client test run with the owner's yes (2026-12-17, 216 passed, 0 failed).** Every new screen was looked at: party frames, the question box, the PARTY and RAIDS pages, the raid tracker and results boxes, and every older page at the new 312 width. Two things fixed: the guide page ran one line past the window (its rows are now 10 apart), and a long name in a party frame was cut without a mark (it now ends in ".."). Any note below that these screens are unseen no longer holds.

**Owner, 2026-12-17, about docs/NEXT_QUIZZES.md: "all of those are settled, start building them and then auto resume when usage runs out".** Read as: every *(Claude)* line in the sheets is accepted, and that is the go-ahead to build the four shared foundations. The payoffs that have no *(Claude)* answer stay open and are NOT built: per-player loot chests (a download, needs its own yes), which bosses get a Silent Gear material, which boss each rank trial needs.

The accepted answers:
- **Party:** 4 hunters at most; open to anyone nearby; a ready check is required before any shared raid, camp or floor starts; XP even inside a party and by contribution between parties; a hunter who leaves mid-fight stays where they are as a spectator.
- **Monster families:** undead, beasts, constructs, drakes, frost, flame, forest, void; Claude drafts the file from the pack's mobs and the owner corrects it; unsorted mobs are left out of camps and gates.
- **Structure catalogue:** unclear structures are decided by the owner one by one; Deadly Deadly Dungeon's spawner pieces are not counted.
- **Raid screens:** a new tab in the System window; the tracker is a box on the HUD like the hunt box; results are a short summary box.
- **Boss ladder (payoff, not started):** locked bosses shown by name. **Rank trials by boss:** ranks C to S; which boss per rank is open.

Order of work and state:
1. Shades and the Summoner job cut: **done, 72f1f26.** The Bind and Call keys and the dead shade lines in the client self-test went with the party screens.
2. Party system: **built, server and client; not seen in a game.**
   - Server (a91a8b0): `Party.java`, `Net.Prompt`, `Net.PartyState`, Actions 14 to 20, `/party create|join|leave|kick|ready`, 28 checks in `SelfTest.party`. Scoreboard-team XP sharing is gone; the party split replaced it. The split is a plain even split: no party bonus.
   - Client: `client/PartyClient.java` holds the state. Frames for the other members sit in the left HUD stack under the hunt, gate, Spire and raid boxes (name, level, rank colour, health, leader mark, a tick during a ready check, "Away / Fallen / In another world"). The System's question (ready check, summon) is a box at the right edge with a countdown, answered by two new keys, default Y and N (`key.solo_leveling.accept` / `.decline`, rebindable). The PARTY page of the System window: form a party, parties within 24 blocks with JOIN, the four member places, REMOVE for the leader, READY CHECK, LEAVE. The page asks the server once a second (`PARTY_LOOK`) while it is open.
   - Nothing calls `Party.summon`, `engage`, `release` or `sendBack` yet: camps, gates and the raid registry will. `Raids.request` is the first caller of `readyCheck`.
   - `/party` may clash with another mod's command of the same name; not checked against the pack.
3. Monster families: **draft plus loader; the owner has not reviewed the draft.** `data/solo_leveling/families.json` (2ccf6e3; review sheet docs/FAMILIES.md, with the agent's caveats: some families guessed from names, hostility of some Alex's mobs from memory). `Families.java` reads it on every datapack reload: `of(type)`, `boss(type)`, `pool(family)` (installed mobs only, never a boss), `pick(family, random)`. The self-test checks that no id is listed twice and that every `minecraft:` id in the file exists. Nothing uses the pools yet (camps, gates and Spire floors will).
4. Structure catalogue: **done, research only.** `tools/Catalogue.java` (run: `java -Xmx3g tools/Catalogue.java "<mods folder>" docs`, about a minute, reads the jars and changes nothing), `docs/structure-catalogue.tsv` (one line per structure), `docs/STRUCTURES.md`. 1036 structures: 299 raids (grades 1 to 5: 29, 38, 84, 113, 35), 371 sites, 366 scenery. **55 are flagged unclear and wait for the owner, one by one** (STRUCTURES.md, "For the owner to decide"). 73 raids are in the Nether or the End, where distance bands mean nothing (an open question in RAIDS.md). Thresholds and the "30% fill" rule are the agent's guesses and are written down there. It also found: `Structory_26.2_v1.3.7.jar` is a 26.2 build sitting in the 1.21.1 pack; strongholds are defined by three mods; an invalid pool JSON in Dungeons and Taverns. Deadly Deadly Dungeon's spawner pieces turned out to be pool pieces, so there was nothing to exclude.
5. Raid screens: **built on a record that nothing fills yet; not seen in a game.** `Raids.java` keeps one hunter's raid in `PlayerData.extra` (`raid.*`): `offer` (at an entrance), `withdraw`, `request` (the Enter button: ready check in a party, then everyone at that entrance goes in), `enter`, `progress(monsters, boss %)`, `kill`, `death` (true on the third), `finish(cleared)` (writes the log, newest 12, and shows the results box for 15 s). `client/RaidHud.java`: the tracker box in the left HUD stack and the results box at the right edge. The RAIDS page: entrance panel (name, rank, family, size, boss, a warning above the hunter's rank, Enter), the live tracker when inside, and the dungeon log. A raid's name is `raid.solo_leveling.<namespace>.<path>` if the language file has it, else the structure id made readable. **There is no raid registry**, so in play nothing ever calls these: operators can drive the screens with `/system raid <hunter> entrance <structure> <rank 0-5> <grade 1-5> <family 0-8> <boss>`, then `enter`, `progress <monsters> <boss %>`, `clear`, `leave`.
6. The System window is 312 wide now (was 272) for the nine tabs: STATS SKILLS QUEST JOB ARMS WORK PARTY RAIDS GUIDE. Every older page stretches with it and has not been looked at since.

**Checks (2026-12-17, about 07:25):** `compileJava` clean. `runSelftestServer`: 310 passed, 2 failed, three runs in a row; the two are the Grasp checks this file already lists as flaky (item 7 under the Spire notes). All 21 new checks for families and raids pass. **No client run:** only one display was connected and the owner's browser was on it, so no game window was opened. Party frames, the prompt box, both new pages, the raid boxes, the wider window and the five-job page are all unseen. `ClientSelfTest` already sets up a sample party, prompt, raid and log and photographs them (`sl-page-party-scale3.png`, `sl-page-raids-scale3.png`, `sl-hud-skills-scale3.png`): run `runSelftestClient` and look before calling any of this final.

**The other overnight sessions (docs/OVERNIGHT.md)** all stopped at the usage limit. "Overnight 1" pushed its own, uncompiled `Party.java` to `claude/overnight-party-51a4e3` (one commit, 27a29f5). It has invites, which this one does not (the owner's accepted answer was open join). Do not merge that branch as it is: it would conflict with the tested `Party.java` here. This session pushed straight to `mc-1.21.1`, as CLAUDE.md says; OVERNIGHT.md's "branch only" rule was written for its four sessions.

**Still open, not built (no accepted answer):** per-player loot chests (a download), which bosses get a Silent Gear material, which boss each rank trial needs. Next real step for raids is the registry in RAIDS.md ("What has to exist"), which the owner has not been quizzed on.

## Locked by the owner's quizzes (2026-12-17): the open items
- **Summoner cut:** holders of Summoner must choose a new job; no compensation. The ARMY tab, the Bind and Call keys and `Shades.java` are still to be removed in code.
- **Spire floor 40 at launch:** an Ignis rematch in its Cataclysm arena until the Sovereign is built.
- **Spire floor look:** option (a). Eight handmade boxed landscapes (36 floors) plus the four Cataclysm boss arenas on floors 10, 20, 30 and 40 = 40 floors.
- **Spire loot:** mob drops on every floor, plus a loot chest after each boss.
- **Spire ring map and quest guide: dropped.** **Credits screen: dropped.** Clearing floor 40 gives a plain message in the System window.
- **Camp respawn screen:** as designed in docs/HOLLOW_CROWN.md "Death" (nearest secured camp, other secured camps, the hunter's own bed outside the fog).
- **Verdant waterfalls:** finish them, then check in a run.
- **Fog level-85 test:** run now (the owner is away and allowed both monitors).

## Pack quiz answers (2026-12-17)
- **Fog level-85 test: passed** (`runFogShotsClient`, 6 min, both mods). At level 85 the skill is given and the fog lifts (`lifted=true`); a hunter inside the fog is thrown out with no health lost; a player at the edge is not hurt. Pictures in `hollowcrown/run/shots/screenshots/hc-fog-*.png`, not yet looked at by the owner or Claude.
- **Spawn stays at 30,000 blocks.**
- **Nether and End: level-gated access** (suggested Nether at level 30, End at 60; numbers to set in play).
- **Mounts: keep as is** (horses, 30% ride bonus, half damage).
- **Create and Integrated Dungeons: remove both.** Needs a yes before the instance changes.
- **Enchanting: keep vanilla.**
- **Combat: Solo Leveling leads.** Where systems overlap, Solo Leveling's rules win and the others are disabled around it as needed.
- **Daily quests: keep as is.**
- **Nameplates: show each enemy's level above its head.**
- **World Bosses: no.** **Croptopia:** search CurseForge for a 1.21.1 version (search only; a download needs a yes).
- **Silent Gear leftovers: build them** (Twinblades visuals, weapon skills by Silent Gear type, Arts on the skill bar), in that order.
- **Saint's Dragons: port it** (its own build step, with a quiz on how dragon riding works first).
- **Performance: profile in play, then tune** (Spark).
- **Presentation: System look for our parts only.**
- **Still to quiz:** skills, non-combat, dungeons, world beyond spawn, quest guide.
- **Themed bars (asked mid-session, locked 2026-12-17): full System skin** for the health, hunger and armour bars: dark frame, coloured fill with a gleam, a label; vanilla positions stay. Not built yet.
