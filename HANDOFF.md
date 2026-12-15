# Handoff: read this first

State of Solo Leveling System 2.0, so a new session can continue without the old chat. The plan is in DESIGN.md.

## Status (2026-12-15)
- Project scaffolded: build files, design, entity tags copied from 1.0.2.
- Phase 1 server side is done and tested: player data, XP and levels, stats, mana, ranks, packets, commands, migration (`gradle runSelftestServer`: 40 checks pass). The migration from the `sl.level` scoreboard is written but not covered by the self-test.
- Phase 1 client side is done and tested (`gradle --offline runSelftestClient`: 53 checks pass): `client/SoloLevelingClient` (K key, HUD layer, `Net.SystemMessage` handler), `client/SystemHud` (level label and the System message box with its queue and sounds), `client/StatusScreen`, `client/Ui` (the shared System look: panel, divider, bar, colours), `client/ClientSelfTest`, and `lang/en_us.json`.
- The client self-test saves screenshots to `run/client/screenshots/sl-*.png` (HUD and status window at GUI scale 2 and 3, a hovered stat, level 100 with a maxed stat). Look at them after any UI change.
- `gradle jar` builds `build/libs/solo-leveling-system-26.2-neoforge-2.0.0.jar`. Phase 1 is complete.
- Installed on 2026-12-15 with the owner's yes (2.0.0, commit 3d5ff32). The instance is at `C:\Users\kitsc\OneDrive\Desktop\modrinth\profiles\New instance (1)` (not under AppData; NeoForge 26.2.0.95). `solo-leveling-system-1.0.2.jar` is renamed to `.jar.disabled` and a copy is in the instance's `backups/sololeveling-2026-12-15/`. Not yet launched there: the owner needs to start the game once to confirm it loads with the other 240-odd mods.

## Phase 2 (done 2026-12-15, not installed)
- `Mastery`: eight weapon kinds recognised by tag, class or item id (so Silent Gear weapons count without a dependency). Damage dealt trains the kind; 10 levels, +2% damage each. Melee hits within 3 s build a combo (+3% a step, cap 3 + level/2). A weapon in each hand trains Dual Wield (+1.5% attack speed a level). Offhand swings themselves come from Better Combat in the pack.
- New data goes in `PlayerData.extra` (a CompoundTag behind `num`/`add`/`time`), so old saves keep loading.
- The window has tabs (`StatusScreen.Page`); pages register click areas with `hit(...)` while drawing.

## Phase 3 (done 2026-12-15, not installed)
- `Skills`: Quickstep (5), Grasp (10), Rending Leap (15), Dread (20), Veil (25) unlock by level, sit in four slots (keys Z X C V), cost mana, have cooldowns. Use trains a skill to level 5; levels 6 to 10 each take a Skill Rune (`ModItems.SKILL_RUNE`, one from every boss a player kills; use the item to store it).
- `Passives`: Antivenom, Fleet, Tenacity, Emberskin, three levels each, earned from damage survived and distance sprinted.
- `Net.Action` + `Actions` carry every client request (cast, assign, upgrade, ...).
- `client/SkillBar` (bottom-right, with the mana bar), `client/Icons` (12x12 pixel-row icons), Skills page in the window.
- `tools/GenArt.java` draws item textures from pixel maps: `java tools/GenArt.java <preview folder>`.
- The server self-test now runs on the third tick in a force-loaded chunk, so entity searches work. `FakePlayer` cannot be hurt; test damage rules by building the event.

## Phase 4 (done 2026-12-15, not installed)
- `Quests`: one daily quest per real day (slay, sprint, endure; goals grow with level). Claiming on the Quests page pays 3 stat points, a fifth of a level in XP, a full recovery and a Reward Box (`ModItems.REWARD_BOX`, use it to open). Claims on days in a row count a streak. There is no penalty for skipping.
- `Jobs`: at level 40 the Job page offers Blade Dancer, Berserker, Mage, Ranger, Guardian, Summoner. Picking one starts a trial (25 kills, 2 of them elites or bosses); passing it grants the job for good. `/system job <player> <0-6>` sets it outright (0 = none).
- `Shades` (Summoner): a kill leaves a remnant for 30 s; B tries to bind it (3 attempts, chance by kind and Intelligence). Roster lives in `extra.shades`; capacity 2 + INT/12. N calls or dismisses. Called shades are real mobs with their targeting stripped: they attack only what `Shades.command` hands them (what the owner fights), never players. A fallen shade rests 5 minutes. Withers, Ender Dragons and creepers can't be bound. Shade kills pay the owner half XP.
- Called shades are not saved: logout, death or a restart sends them home (the roster is kept).
- Not tested in real play: how brain-driven mobs (warden, piglins) and modded bosses behave as shades.

## Next steps
1. Ask the owner how the first launch went (does K open the window, did the migration message show). If it fails to load, read the instance's `logs/latest.log`.
2. In game, check the items under "Not verified" in DESIGN.md and that the migration message shows on first login.
3. Then follow the order in DESIGN.md: Material Reactions in `sgexpansion`, then phase 2.

## Known gaps
- The System message box sits at the top centre, where boss bars are drawn. It can overlap them during a boss fight; move it down when bars are showing.
- Sounds are vanilla ones (beacon and toast). Custom System sounds would fit better.
- The migration from `sl.level` is still not covered by a self-test.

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
