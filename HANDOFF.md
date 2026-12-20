# Handoff: read this first

**Rewritten from scratch on 2026-12-18** from the repository itself, because the old file had drifted out of step with the code. The old one is `docs/archive/HANDOFF-2026-12-17.md`: go there for the long per-feature notes (every default, constant and test count). The audit behind this rewrite is in `docs/PROGRESS-LOG.md`.

**Keep this file short.** Update the sections below in place. Do not add a new dated section per session; put history in `docs/PROGRESS-LOG.md`.

---

## 1. Rules (owner's, all still in force)
1. **Nothing gets built until the owner directs it.** Before any feature, Hollow Crown section or pack change, quiz the owner with AskUserQuestion: name the feature, say what exists, give 2 to 4 concrete directions. Build only what the answers say. A "next" in these notes is not permission to build.
2. **No installs into the Modrinth instance without an explicit yes.** Back up first. Disable old jars by renaming them to `.jar.disabled`, never by deleting.
3. **Downloads and accepting terms need the owner's yes.**
4. Visual quality matters most: no cheap textures or UI. Original skills, jobs and characters only.
5. **One session per branch, merged one at a time.** Commit files by name (no `git add -A`). Only the lead session merges into `mc-1.21.1`. Whoever merges updates this file in the same commit.
6. Game windows: primary display only, and only when no other Minecraft window is open.

## 2. Where things are
| What | Where |
|---|---|
| Live branch | **`mc-1.21.1`** (NeoForge 21.1.268, JDK 21). `main` is the dead 26.2 version |
| Solo Leveling mod | `src/` → `build/libs/solo-leveling-system-1.21.1-neoforge-<version>.jar` |
| Hollow Crown mod (fixed centre region) | `hollowcrown/` (mod id `hollow_crown`) → `hollowcrown/build/libs/hollow-crown-1.21.1-neoforge-0.1.0.jar` |
| Silent Gear Expansion | repo `osta42/sgexpansion`, branch `mc-1.21.1` (own HANDOFF.md) |
| Saint's Dragons | repo `osta42/saintsdragons-neoforge` (not yet ported to 1.21.1) |
| Arcane Glow | local only: `C:\Users\kitsc\custom mods\arcaneglow`, branch `mc-1.21.1`, no remote |
| The pack | `C:\Users\kitsc\OneDrive\Desktop\modrinth\profiles\Hunter-Pack-1.21.1` (about 220 jars, NeoForge 21.1.268) |
| Design | `DESIGN.md` (core systems, phases 1 to 5), `docs/HOLLOW_CROWN.md` (region, camps, Spire, death), `docs/RAIDS.md` (found dungeons, gates), `docs/SKILLS.md` (all 26 skills and their numbers), `docs/FAMILIES.md`, `docs/STRUCTURES.md` |

## 3. What is in the pack right now
Checked on disk 2026-12-19 21:25:
- **Solo Leveling 2.12.2 and Hollow Crown 0.3.0** installed on the owner's yes (backup `backups/mods-before-sl-2.12.2-hc-0.3.0-20261219-2125`; 2.12.1 and 0.2.0 renamed to `.jar.disabled`). 2.12.2: the start move no longer skips hunters who are above level 1 at login (join advancements pay XP first). 0.3.0: **terrain patch**, Tectonic + Terralith own the overworld (see section 6). Server self-test 586/0, Hollow Crown proof passed. Not launched yet.
- **Solo Leveling 2.12.1** (start band 15,000–15,200 and sealed gates, from `mc-1.21.1` at 12386d4), installed on the owner's yes; 2.11.1 renamed to `.jar.disabled`; backup `backups/mods-before-sl-2.12.1-20261219-0008` (all jars and `options.txt`). Hollow Crown 0.2.0 and Silent Gear Expansion 2.3.0 unchanged. Keybinds in `options.txt` remapped (backup `options-before-keyfix-20261218.txt`). Not launched with 2.12.1 yet.
- **Solo Leveling 2.11.1** (adds the Spire landscapes and twists, from `mc-1.21.1` at 56fc14f; backup `backups/mods-before-sl-2.11.1-*`). Before it: **Solo Leveling 2.11.0, Hollow Crown 0.2.0, Silent Gear Expansion 2.3.0**, installed by the lead on the owner's yes, built from `mc-1.21.1` at 9577fba and `sgexpansion` 6eed948 (backup `backups/mods-before-sl-2.11.0-*`; 2.10.1, 0.1.0 and 2.2.0 renamed to `.jar.disabled`). Holds everything in the table below marked installed, the tower fix included. **Not launched yet; client self-test of the merged code not run yet** (a sealed-gates test window was open). The version is hard-coded in each `neoforge.mods.toml` as well as `mod_version`: bump both.
- The Spire in a world made before the tower fix stays under the palace hill: use a new world.
- **Arcane Glow 1.0.0.**
- **Cataclysm:** ruined citadel, frosted prison and burning arena switched off in `config/cristellib/cataclysm/structure_toggle_config.json5` (owner's choice: Spire bosses only in the Spire; backup `backups/config-cataclysm-toggle-20261217`). Untested: whether the Spire can still place those arenas with the toggle off. If a boss floor shows the placeholder arena, that is why.
- Pack changes: **Nullscape and c2me disabled, Jade blocks only, Punchy Better Combat compat on, Solo Leveling 2.13.1** (2026-12-19 23:08, backup `backups/before-clash-fixes-20261219-2308`). **Infinity Cave removed** (2026-12-19, owner: "just remove it"; `.jar.disabled`). Streams Reflowing was disabled and **re-enabled** on 2026-12-19 (it was not the cause of the floating land); Lootr added; Create, Integrated Dungeons and Integrated API disabled (`.jar.disabled`); ModernFix added; Structory Towers swapped for its 1.21.x build; Every Compat, Supplementaries and Moonlight added (BetterDeco needs them); `simulationDistance` 8.
- The pack reaches the title screen (2026-12-16). **No world has been played with the 1.21.1 pack yet.**
- Only the lead session installs into the pack from now on, so two sessions never write to `mods` at once.

## 4. Feature status
"Tested" means the self-tests pass. "Seen" means someone looked at a screenshot. **Nothing below has been played by a person.**

| Feature | State |
|---|---|
| Core System: levels to 999, stats, mana, ranks, status window, System messages | Done, installed |
| Weapon mastery, combos, dual wield, Twin Tempest | Done, installed |
| Enemy levels, target frame, posture/stagger, dodge, parry | Done, installed |
| Combat harmony (2.13.0): Better Combat categories and combo finishers (1.5x posture), per-boss tuning sheet `data/solo_leveling/boss_combat.json` (19 bosses, built numbers, untested), Intelligence and Mage multiply all 14 spell schools | Installed 2026-12-19 22:51 (backup `backups/mods-before-sl-2.13.0-20261219-2251`), tests 593/0 and client 305/0 |
| Rank trials (C needs any cleared boss raid; B, A, S one of their rank) | Done, installed |
| Daily quests, five jobs with a trial at 40 (Summoner and shades cut) | Done, installed |
| Work page, Jobs+ and Puffish links (Puffish: one progression, 2.16.0), hunts, timed gates, rings | Done, installed |
| Party (open join, 4 max, ready check, summon, XP split) | Done, installed. Invites exist only on the stray branch (see 6) |
| Monster families (`families.json`) | Draft; **owner has not reviewed it** |
| Hunter Board (H): PARTY, RAIDS, BOSSES pages; boss ladder | Done, installed. Seen with stand-in mobs only |
| Raid registry: 298 raids from the structure catalogue, entrance prompt, levels, clearing | Done, installed |
| Raid gaps: third-death corpse return, one-day rule, real refresh, paused spawners, distance banding, "cleared, back in N h", summoned-boss table, logout penalty | Merged, tested, installed (2.11.0) |
| Spire tower (280 blocks, white and gold, on the palace terraces) | Signed off by the owner ("looks perfect") |
| Spire: 40 floors in a pocket dimension, menu, shared progress, personal rewards | Installed (2.11.0). New one-page menu with detail panel; boss chests filled (pack items, scrolls, the boss's Silent Gear material). Eight code-built landscapes and one twist per family (2.11.1) |
| Camps (28), camp travel map, camp respawn screen, region protection | Merged, tested, seen, installed (2.11.0) |
| Land level (1 at 15,000 blocks and beyond, 85 at the fog, 100 at the tower), Smithing, Taming, ores by ring, trading XP, base and Rested | Merged, tested, installed (2.11.0). **Start band (2026-12-19, owner): new hunters and the world spawn 15,000–15,200 blocks out**, installed (2.12.1). Pack 2.11.1 started the owner at the Spire: the old 30,000 move never ran |
| Enemy level nameplates, System skin for HP/food/armour/mount bars | Merged, tested, seen, installed (2.11.0) |
| Nether locked below level 30, End below 60 | Merged, tested, installed (2.11.0) |
| 20 new skills (6 general from 40 to 100, 2 per job, 4 boss skills from Skill Scrolls) | Merged, tested, seen, installed (2.11.0). Numbers are first guesses |
| Hollow Crown: terrain, palace, environment, Verdant falls, fog wall and Mistward | Installed (0.2.0). Foundation and palace approved by the owner. The overworld is 800 high through an always-on top pack (the tower fix) |
| Sealed gates (RAIDS.md): Barrow, Forge deep, Frozen reach, Hive, each with a Lord, beside the timed rifts | Merged into `mc-1.21.1` as 2.12.0, server test 586/0. Forge deep, Frozen reach and Hive pictures look right. The first run's Barrow, stone and prompt pictures were void because the shot script did not wait for the server; fixed, plus gates can no longer stand at the world bottom when read from an unloaded chunk. Installed (2.12.1). `runGateShotsClient` and `runSelftestClient` not rerun (owner was in the pack) |
| Quest guide line (six System quests pointing inward) and raid chat waypoints for Xaero's | Installed (2.11.0). Rewards first guesses |
| Silent Gear: material per Spire boss (Voidwarden Plate, Maledict Soulsteel, Hellforge Shell, Ascendant Ember; Spirebane trait) | Installed (sgexpansion 2.3.0), in the Spire boss chests |
| Two skill sets of 4 (swap: mouse button 5), scrolling Skills page with Mistward, Weapon Art slot | Installed (2.11.0). Art slot not seen in a client yet |
| Saint's Dragons port to 1.21.1 | Decided (port it as it is), not started |

## 5. Waiting on the owner
**Locked as final by the owner (finalize quiz, 2026-12-18, raid-gaps session; tune only from play notes):** every built number and rule for found-dungeon raids, camps (the campfire stays as the camp light), the Spire, land level and trades (side-XP cap half a level a day), nameplates and vitals; `families.json` and the 43 unclear raids and 55 unclear structures as drafted; Saint's Dragons riding as the mod has it, no System rules. Skill numbers stay first guesses until play.
- **Sealed gates: build now, beside the timed rifts** (rifts stay). Start from `build-gates` without its removal of the rifts. All four in full as RAIDS.md describes (Barrow, Forge deep, Frozen reach, Hive), each a code-built environment with its own Lord, rank-limited rolls and twists. Being built.
- Branches: keep `build-gates`; `claude/overnight-party-51a4e3` (party invites) deleted from GitHub on the owner's yes (last commit e5f10d3; a local copy still sits in a worktree). The other six unmerged branches and all merged `claude/*` branches are safe to delete.
- Croptopia: **added** on the owner's yes (raid-gaps session, 2026-12-17 20:14): `croptopia-neoforge-1.21.1-4.2.4.jar` (CurseForge file 7958876) and `EpheroLib-1.21.1-NEO-FORGE-1.2.0.jar` (Modrinth, sha512 checked). Not launched yet.

**Decided 2026-12-18 (owner's "finish the draft" form; being built, then installed):**
- Spire landscapes: **code-built** by a builder, 8 family landscapes saved as `spire/landscape_1..8.nbt` (undead crypt, beast jungle, construct forge, drake roost, frost cave, flame hall, overgrown forest ruin, void rift).
- Spire twists: **one per family**, shown in the floor menu.
- Spire floor menu: **one page, 4 rows of 10 big cells**, elite and boss marked, a detail panel (family, twist, own first-clear reward, party ready state).
- Sovereign: **Ignis rematch for the draft.**
- Boss chests: **a mix by tier** (curated pack items, runes, Skill Scrolls, the boss's Silent Gear material).
- Cataclysm arenas **off in the normal world** (pack config, done at install).
- Skill bar: **two bars of 4**, one key swaps.
- Raid markers: **clickable chat waypoint** for Xaero's.
- Skills page: **scrolling list** grouped Job / General / Boss (Mistward included); move the RANK C TRIAL chip.
- Job skills: **keep 2**, no third. Guessed numbers: **keep, tune in balance.**
- **Install yes** once built and tested: Solo Leveling + Hollow Crown, Silent Gear Expansion, Saint's Dragons port (dragons ported as they are; the riding quiz still comes later).

**Pack checklist, section "Combat harmony" (owner's quiz, 2026-12-19; built in 2.13.0 except the play-testing):**
- **Better Combat: keep it and make it mesh** with ours. It does swings and combos; we do posture, dodge, parry, slide and plunge. Test them together and fix clashes (combo hits building posture, attack keys vs parry and dodge).
- **Boss-mod bosses** (Cataclysm, Legendary Monsters, Mowzie's, BOMD): **keep levels and posture as built**, then play-test each mod's bosses and tune where a stagger breaks a scripted attack or trivialises the fight.
- **Spell Engine, Spell Power, Skill Tree, Armory: keep, tie to System stats** (e.g. Intelligence raises spell power), so the System stays the one progression.
- **Fight feel: middle ground.** Same-level fights fair and quick when played well; the danger is higher-level monsters (surges) and bosses. Tune the level numbers toward this in balance.
- Next checklist sections, one quiz each: Nether/End, enchanting, skills, dungeons, non-combat, mounts, world, performance, presentation.

**Polish pass (owner's quiz, 2026-12-19):** four kinds, done **hardest first**: (1) pack-wide fit, (2) look and feel, (3) balance and numbers, (4) bugs and loose ends. Way of working: **a short list, the owner approves or strikes, then build** in small installs. All 8 pack-wide fit items approved, in the order they will be built (hardest first):
1. **Clash audit: done 2026-12-19** (`docs/CLASH-AUDIT.md`): Nullscape and c2me disabled, Jade blocks only, Punchy's Better Combat compat on, level box top right, "Ashen Lich" (Solo Leveling 2.13.1, installed).
2. **Boss bars in System style: built and installed 2026-12-19 23:45 (2.13.2, backup `backups/mods-before-sl-2.13.2-20261219-2345`)**: every boss bar (all boss mods and vanilla) is claimed first and drawn as a System panel: name, level and rank badge, health with numbers, gold posture strip (pulses while staggered). The creature is found by the bar's name (nearest boss, else nearest creature, 160 blocks); with none found the bar shows a percentage. The target frame hides for a creature that has a bar. Threateningly Mobs' Saint boss draws one extra bar of its own outside the boss bar event; not covered.
3. **Title and loading screens: built and installed 2026-12-20 00:05 (2.14.0, backup `backups/mods-before-sl-2.14.0-20261220-0005`).** Owner's quiz: System void background (gradient, slow grid, drifting motes), the Minecraft logo kept, a System window on the left with "Welcome back, Hunter <name>" and the menu as rows (Singleplayer, Multiplayer, Mods, Options, Language, Accessibility, Quit; Realms left out), window title unchanged. Loading: System bar with percent and 12 rotating tips, replacing both Minecraft's reload overlay and NeoForge's startup overlay (it keeps their reload, finish and fade logic, closes the early window and completes the progress meter). NeoForge's very first small window can't be restyled. Text waits for the font to load at startup.
4. **System loot in chests: built and installed 2026-12-20 (2.15.0, backup `backups/mods-before-sl-2.15.0-20261220-0015`).** Owner's quiz: every structure chest (any mod, Lootr included); chance 20% at the coast rising to 50% at land level 85. A find holds a Reward Box always, a Mana Vial half the time (new items: Minor 30% / Greater 60% / Supreme 100% of mana, by land level), a Skill Rune 4% to 12%, and from land level 60 a Skill Scroll 3% (one the opener doesn't know yet). `SystemLoot.java`, a global loot modifier; any table with "chest" in its path counts, outside entities/blocks/gameplay and similar. Vial art is in `tools/GenArt.java`.
5. **One progression: built and installed 2026-12-20 (2.16.0, backup `backups/mods-before-sl-2.16.0-20261220-0030`).** Owner's quiz: fill both trees by about level 90, a System message for each point, no migration (no real worlds yet). `PuffishLink`: Class Skills one point every 7 System levels (13, its limit, by 91), Weapon Skills every 15 (6 by 90), other trees every 7. The built-in data pack `datapacks/one_progression` hides Skill Tree's `experience.json` files with a pack filter, so its trees have no kill experience or XP bar. A level that brings a point shows a "SYSTEM - SKILL POINT" box. `-PwithPuffish` runs the tests with Puffish Skills (copied into `libs/`) and the stand-in trees in `datapacks/selftest_trees` (left out of the jar).
6. **Pop-ups: built and installed 2026-12-20 (2.17.0; Advancement Plaques disabled; backup `backups/mods-before-sl-2.17.0-20261220-0042`).** Owner's quiz: advancements become System boxes (ACHIEVEMENT, GOAL REACHED, CHALLENGE COMPLETE), so Advancement Plaques is disabled at install; recipe and tutorial pop-ups hidden; every other pop-up (game notices, other mods') keeps its content on a solid System panel, its own background left out and dark text lit. Join items: owner keeps them all. `client/SystemToasts.java` and the mod's first mixin, `mixin/ToastInstanceMixin` (client only), which wraps the one call that draws each pop-up, so the queue and vanilla's updating of a pop-up stay as they were.
7. **Tooltips: built and installed 2026-12-20 (2.18.0, backup `backups/mods-before-sl-2.18.0-20261220-0053`).** Owner's quiz: restyle Legendary Tooltips (kept, with its item preview), frame colour by rarity, nothing extra. Pure resources in the always-on client pack `resourcepacks/names`: `assets/legendarytooltips/frame_definitions.json` (priority 1000, beats the pack config's gold frames without touching it) and `assets/solo_leveling/textures/gui/tooltip_frames.png`, drawn by `tools/GenTooltipFrames.java`: System corner brackets and a top tab on the System's dark blue panel. Colours follow the name colours: common grey-blue, uncommon gold, rare cyan, epic violet. `-PwithTooltips` runs the client test with Legendary, Iceberg and Prism from `libs/`.
8. **JEI: built and installed 2026-12-20 (2.19.0, backup `backups/mods-before-sl-2.19.0-20261220-0105`).** Owner's quiz: keep every item listed (JEI's default), give JEI the System skin, in Solo Leveling. `tools/GenJeiSkin.java` redraws 24 of JEI's GUI sprites (window, recipe cards, buttons, tabs, slots, search bar, scrollbar) at their original sizes, so JEI's nine-slice settings still fit; they ship in the always-on client pack `resourcepacks/names/assets/jei`. Icons kept. `-PwithJei` runs the client test with JEI and mezz_config from `libs/` and shoots two recipe windows. **The 8 pack-wide fit items are all done.**

**System theme everywhere (owner's quiz, 2026-12-20):** all four parts, in this order: (a) menus and buttons, (b) inventory and containers, (c) HUD (hotbar, XP bar, frames; vanilla hearts, hunger and armour icons kept), (d) mod screens with their own art, one by one. Way: hand-drawn System art for widgets and menus (nothing copied from Minecraft); grey container art recoloured into System colours as resources load, so modded containers follow.
- **(a) Menus and buttons: built and installed 2026-12-20 (2.20.0, backup `backups/mods-before-sl-2.20.0-20261220-0116`).** `tools/GenSystemWidgets.java` draws all 27 vanilla widget sprites (buttons, sliders, text boxes, check boxes, lock and cross buttons, tabs, scroll bars) at vanilla sizes, plus menu and list backgrounds (see-through navy, faint 16-pixel grid) and header/footer lines, into the always-on client pack `assets/minecraft/textures/gui`. Book page arrows and `slot_frame` left as they are. Client test shoots pause, options, video, world list and create-world screens (`sl-ui-*.png`).
- **(b) Containers: built and installed 2026-12-20 (2.21.0, backup `backups/mods-before-sl-2.21.0-20261220-0125`).** `client/SystemRecolour.java` plus mixins `TextureImageMixin` (whole GUI textures, any mod, not ours, titles or books) and `SpriteContentsMixin` (GUI-atlas sprites under `container/`, e.g. creative tabs): vanilla's exact panel greys (C6, FF, 55, 8B, 37, 00, within 2) become navy, blue bevels and dark slot wells, only in a texture where they are 30%+ of its solid pixels. `GuiGraphicsMixin` prints dark-grey titles (0x404040, 0x3F3F3F, 0x373737) light while a container screen draws; `SlotHighlightMixin` turns vanilla's white hover square cyan. Measured on the pack: most container art of Silent Gear, Better Deco, Spell Engine, both backpack mods, Jobs+, Waystones uses vanilla's greys and follows; Quark (C3/E4 greys), Supplementaries (C2/E4) and Alex's Caves (beige) only partly, so they go to (d). Shots: chest, furnace, creative (`sl-ui-*.png`).
- **(c) HUD: built and installed 2026-12-20 (2.22.0, backup `backups/mods-before-sl-2.22.0-20261220-0133`).** `tools/GenSystemWidgets.java` also draws the hotbar (navy, see-through wells on vanilla's 20-pixel pitch), the selection frame (cyan, lit corners), the offhand box, XP bar (cyan, notched), jump bar (gold) and its cooldown, and the effect boxes (beacon effects with a cyan edge) into `sprites/hud`. Hearts, hunger, armour, air and attack indicators left vanilla (the pack shows Solo Leveling's own HP/FOOD/DEF bars anyway). The green XP number, and the enchanting table and anvil costs in the same green, print System cyan (`SystemRecolour.labelColour`). Shot: `sl-ui-hud-scale3.png` (the test switches to survival for it and back).
- **(d) Mod screens: built and installed 2026-12-20 (2.23.0, backup `backups/mods-before-sl-2.23.0-20261220-1331`).** Owner's quiz: grey panels that missed, skill tree screen, small mod buttons, advancements screen; themed art (backpack leather, Spell Engine table, Alex's Caves table) and books keep their own look. `SystemRecolour` names two kinds of mod art: FLAT (Quark crate and feeding trough, Supplementaries pulley at panel grey E4; Inventory Profiles Next buttons and all of Curios' `gui/curios/` at their commonest grey; IPN's lavender hover into brighter blues) and TINT (Sophisticated Storage limited barrels and decoration table, Alex's Caves spelunkery tablet: a grey-to-blue ramp keeping the texture). Vanilla window inner edges 919191/212121 added to the grey map. Advancement frames (task, goal, challenge; challenges gold when earned), title boxes and 24 tabs hand-drawn into `sprites/advancements`, which Puffish's skill trees also use. Skill trees: `skill_tree_rpgs:textures/gui/background_6_b.png` replaced by a System void (gradient, glow, faint grid, motes); connection colours set in copies of Skill Tree RPGs' two `category.json` files in `datapacks/one_progression` (only the colours changed: **recheck if Skill Tree RPGs updates**). Titles print light on the advancements and Puffish screens too. The client test now loads the stand-in trees and shoots `sl-ui-advancements` and (with `-PwithPuffish`) `sl-ui-skills`. **The System theme is complete.**

**Look and feel (owner's quiz, 2026-12-20):** all seven approved, built hardest first, each quizzed before building: (1) skill cast visuals, (2) combat feedback (System damage numbers, parry/stagger flash, posture-break shimmer), (3) level and rank-up moment, (4) System sounds, made by layering and pitching vanilla sounds (no encoder here; synthesized originals would need a download), (5) window open animation (Status, Hunter Board, Spire menu, camp map), (6) typed System messages, (7) small layout fixes (System box over the meal label; RANK C TRIAL chip touching the level box).
- (1) Skill cast visuals: next.

## 6. Known problems
- **Client test flakes (2026-12-20):** one-off failures, each gone on the rerun: a pause screen over the status window step (once), and "the hunter rides" (twice: the horse ride not reaching the client in time, `HudShots` step 125). Rerun before hunting a cause; if the ride one keeps coming, wait for the vehicle before the check.
- **Floating land, trees and dirt (2026-12-19, -12640, 8171):** the land itself hovered: thin slabs with grass over air and a 75-block hollow under the surface. Cause: Terralith, Better Snowy Biome, Infinity Cave and Tectonic each replace the overworld noise settings and the `minecraft:overworld/noise_router/*` density functions, and the mix won. **Owner chose Tectonic + Terralith (2026-12-19).** Hollow Crown 0.3.0 ships Tectonic's merged set (base, jungle pillars, terratonic; MIT, see `NOTICE.txt`) in an overlay of its top pack, `resourcepacks/height/terrain_tectonic_terralith`, active only when Tectonic and Terralith are loaded. Infinity Cave's surface-breaking caves and Better Snowy Biome's own surface rules are overridden. Re-copy the files if Tectonic is updated. **Not enough on its own:** a fresh world (New World (7), 1411, -15071) still had stacked grass surfaces at y 53, 39 and 13 with trees in caves. Infinity Cave then removed: **fixed.** New World (8) has 1 stacked column in 25 sampled (a normal cave), against 7 in 25 before. The start move also worked there (world spawn 2744, -14900; hunter placed at -11360, -9867).
- **Levitation on spawn (unresolved):** purple particles, floating, no landing. Stellarity's void-totem save matches the look but only fires in the End with a totem in hand. Mods whose code uses Levitation: BOMD, Graveyard, Legendary Monsters, Alex's Caves, Cataclysm, Threateningly Mobs, Born in Chaos, Grimoire of Gaia, Ender Zoology, Silent Gear, Relics, Mowzie's, Alex's Mobs. The server also ran 10–20 s behind at spawn, which by itself leaves a player hanging.
- **First play (2026-12-18, `New World (2)`), resolved 2026-12-19:** the Spire's top was not drawn and a dirt ring seemed to float round its base. **Owner: the Spire loads properly in New World (8)** (Infinity Cave removed, Tectonic + Terralith terrain). The save holds the whole tower (end rod at y 453, read from the region files) and no floating dirt was found in the columns read, so the cause was the stacked terrain, not the tower. Also seen: purple particles and floating on spawn, likely from logging in on the tower at y 328.
- **Stat bonuses that barely count (found 2026-12-19, not changed, owner to decide):** Strength adds 0.8% of the *base* attack damage per rank, and a player's base is 1.0, so rank 60 gives +0.48 damage. Perception's ranged damage and Agility's attack speed work the same way. Intelligence had the same problem and now multiplies the total (2.13.0).
- **Legendary Monsters tags only 3 of its bosses** as bosses (Obliterator, Cloud Golem, Possessed Paladin); its other big monsters count as ordinary monsters for posture, XP and the boss ladder.
- **Flaky test:** the two Grasp checks in the server self-test fail in about 2 of 5 runs. Likely leftover Spire blocks at the origin.
- A System box at the top centre can cover the meal bonus label.
- The "RANK C TRIAL" chip touches the level box on the Status page.
- The fog wall pictures (`hollowcrown/run/shots/screenshots/hc-fog-*.png`) have not been looked at.
- `docs/HOLLOW_CROWN.md` says the tower is about 600 blocks; it is 280.
- Never seen in a game: Cataclysm bosses on Spire floors, the Corpse mod hand-off, Lootr on refreshed raids, banding in a real world, any new skill being cast. **All in-game checks are listed in `docs/PLAYTEST.md`.**
- Distance banding may leave `/locate` and explorer maps pointing at structures that no longer generate.

## 7. Next steps (each needs the owner's direction first)
1. Settle the stray branches (section 5, item 1).
2. Bump the version, build both jars, get a yes, install with a backup, and have the owner play. Collect play notes plus a spark profile.
3. From the play notes: balance and config tuning, the review items in section 5, then sealed gates.
4. Quest guide line (quiz first).
5. Other repos: Spire boss materials in `sgexpansion`; the Saint's Dragons port.
6. Hollow Crown polish, one environment at a time, directed by the owner.

## 8. Build and test (Windows, Git Bash)
- JDK 21 is the default `java` (`C:\Program Files\Eclipse Adoptium\jdk-21.0.13.9-hotspot`). Gradle 9.2.1: `~/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle`. Python is not installed.
- Build: `gradle jar`, `gradle --offline :hollowcrown:jar`.
- Server self-test (headless): `gradle --offline runSelftestServer`.
- Client self-test: `gradle --offline runSelftestClient`. Screenshots go to `run/client/screenshots/sl-*.png`; look at them after any UI change. A fresh `run/client` needs `onboardAccessibility:false` in `options.txt`.
- Spire, both mods, real world: `gradle --offline runSpireClient -Ponly=menu,floor -Pwait=240` → `run/spire/screenshots/`.
- Hollow Crown: `gradle --offline :hollowcrown:runProofServer -Pseed=N` (two seeds must match inside the region), `gradle --offline :hollowcrown:runShotsClient -Ponly=<view> -Pwait=<ticks>`, `gradle --offline :hollowcrown:runFogShotsClient`.
- The 1.21.1 game-test server needs a test to start: `SelfTest.waitForSelfTest` with the empty `data/solo_leveling/structure/selftest.nbt` holds it open.
- `-PwithJobs` in `build.gradle` still names 26.2 jars in `libs/` and does not work on this branch.
- `data/solo_leveling/raids.json` is generated: `java tools/RaidList.java` from the repo root. Never edit it by hand.
