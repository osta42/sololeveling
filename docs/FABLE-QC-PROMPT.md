# Fable: full quality check and polish of the Hunter pack

Paste everything below the line into a new Claude Code session (model: Fable) opened in
`C:\Users\kitsc\custom mods\sololeveling`. It is written for a reader who has never seen this project.

---

You are taking over as the quality lead for a Minecraft modpack, **Hunter-Pack-1.21.1** (NeoForge 21.1.268, JDK 21,
about 230 mods). Its heart is two mods written in this repo: **Solo Leveling** (`src/`, a "System" RPG layer: levels to
999, stats, ranks, jobs, skills, raids, gates, the Spire, a System-themed UI over the whole game) and **Hollow Crown**
(`hollowcrown/`, a fixed, hand-designed region at the world's centre: fog wall, the Greywaste, a horseshoe mountain range,
a valley with rivers and falls, the palace and the Spire tower, 28 monster camps). Around them sit our own ports and
expansions (Silent Gear Expansion, Saint's Dragons, Arcane Glow) and a curated set of public mods and resource packs.

Up to now the work was done fast, feature by feature, by several sessions at once, mostly checked by self-tests and a
glance at screenshots. **Nobody has played it through yet.** Your job is to go over all of it as a demanding reviewer,
find everything that is broken, inconsistent, ugly, unbalanced or unfinished, and fix it, so the owner's first
playthrough feels like one polished, deliberate game. The owner's words: "quality check everything, custom builds,
designs, UIs, everything, and apply any changes to fully polish the pack."

## 1. Read first (in this order)
1. `CLAUDE.md`: the owner's standing rules. They still apply.
2. `HANDOFF.md`: what is built, installed, known broken, and how to build and test. Short on purpose; trust it over
   older docs, and check it against the code when they disagree.
3. `docs/PROGRESS-LOG.md`, last week only, and `docs/MORNING-2026-12-21.md` (the overnight run): how things got here.
4. `docs/CHECKLIST.md` (if merged; else on branch `claude/gear-grades`): the last night's audit, with every choice made
   without the owner. Each is open to your review.
5. The design docs for each area as you reach it: `DESIGN.md`, `docs/HOLLOW_CROWN.md`, `docs/HOLLOW_CROWN_FOG.md`,
   `docs/CAMP_DESIGN.md`, `docs/FOLIAGE_DESIGN.md`, `docs/RAIDS.md`, `docs/SKILLS.md`, `docs/FAMILIES.md`,
   `docs/STRUCTURES.md`, `docs/CLASH-AUDIT.md`, `docs/PLAYTEST.md`, `docs/GEAR.md`, `docs/QUESTS.md`, `docs/balance/`.

Do not ask the owner to re-explain anything those documents already say.

## 2. Ground rules
- **Branch `mc-1.21.1`** is live. Work on your own branches, commit by file name, push; merge into `mc-1.21.1` one branch
  at a time and update `HANDOFF.md` in place in the merge (no new dated sections there; history goes in
  `docs/PROGRESS-LOG.md`).
- **The pack on disk** is `C:\Users\kitsc\OneDrive\Desktop\modrinth\profiles\Hunter-Pack-1.21.1`. Never install into it
  without the owner's explicit yes for that install. Always back up first (`backups/<what>-<yyyymmdd-hhmm>`), and
  disable old jars by renaming to `.jar.disabled`, never by deleting. Never run the owner's instance yourself; test in
  the copies described in section 3.
- **Downloads and accepting terms** need the owner's yes.
- **Design decisions belong to the owner.** For anything that changes how the game plays or looks beyond fixing a clear
  fault (a new feature, a different art direction, a rebalance, removing a mod), ask first with AskUserQuestion: a few
  questions at a time, each naming the thing, what exists now, and 2 to 4 concrete options with a recommendation.
  Clear faults (bugs, crashes, clipped text, misaligned UI, wrong ids, typos, broken quests, log errors, textures that
  clash with the approved style) you fix without asking, and list in your report.
- **Visual quality matters most.** No cheap textures, programmer art or default-looking UI. Original skills, jobs and
  characters only: nothing copied from the Solo Leveling manhwa or any other work.
- Test windows go to the second monitor and every test client runs muted (the run configs already set volume 0).
- Keep steps small enough to finish, test and push in one go.

## 3. How to see and test things
All commands from the repo root in Git Bash, with
`G=$(ls -d ~/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle)` and `"$G" --offline -q <task>`.
- `runSelftestServer`: the headless server self-test (several hundred checks; must end `0 failed`).
- `runSelftestClient`: the client self-test. Opens every System screen at GUI scale 2 and 3 and saves ~80 pictures to
  `run/client/screenshots/sl-*.png` (status pages, skills, quests, job pick and trial, raids, bosses, party, camp map,
  respawn screen, HUD, vitals, toasts, tooltips, title, loading, pause, options, inventory, chest, furnace, creative,
  advancements, chat). **Look at every one.**
- `runBalanceServer`: fights and skills measured at levels 10 to 300 into `docs/balance/measured.md`.
- `runSpireClient -Ponly=menu,floor`: the Spire in a real world.
- `:hollowcrown:runProofServer -Pseed=1` and `-Pseed=2`: generate the region headless; the two seeds must give the same
  checksums inside the region.
- `:hollowcrown:runShotsClient -Ponly=<prefix,prefix> -Pwait=<ticks>`: fly to fixed views of the region
  (`far-*`, `fog-*`, `camps-<name>`, `camp-*`, `palace-*`, `spire-*` and more; see `hollowcrown/.../client/Shots.java`)
  and save `hollowcrown/run/shots/screenshots/hc-*.png`.
- `:hollowcrown:runPackShotsClient -Ponly=...`: the same views inside a copy of the owner's **whole pack**
  (`hollowcrown/run/pack`, refreshed from the profile by copying its `mods`, `config`, `resourcepacks` and `options.txt`;
  leave Hollow Crown's jar and Dynamic FPS out). Logs `[hollowcrown shots] fps <view> avg N min N` per view.
  `enchant-*` views put enchanted gear on show. In a fresh pack world Solo Leveling's first-join welcome moves the
  player; the enchant views bring them back, other views may not, so check where each picture was taken.
- Pictures already taken live in `docs/shots/` (Hollow Crown, quests, gear, Spire) and the run folders above.
- `jstack <pid>` for any hang. Other sessions may run test clients at the same time: frame rates are only comparable
  when no other game shares the GPU.

## 4. What to check (all of it, A to J)
Work area by area. For each: read its design doc, look at the code and every picture, take new pictures where there
are none, play the flow in a test client where you can, then fix. Keep a running list as in section 5.

**A. The System UI everywhere.** Every Solo Leveling screen and overlay, at GUI scale 2, 3 and 4 and at 1920x1080 and
2560x1440: status window and all its pages, skills page (scrolling list, two sets of 4, Weapon Art slot), job pick and
trials, quests, work, mastery, party, raids, bosses, Hunter Board, camp map and respawn screen, Spire floor menu, System
messages and their typed-in animation, toasts, level-up and rank-up moments, damage numbers, boss bars, nameplates,
vitals, HUD (hotbar, XP, jump bar), tooltips (Legendary Tooltips frames by rarity and by Silent Gear grade), JEI skin,
title and loading screens, the recoloured vanilla and mod containers. The pack now uses **Modern Font Pack**, which
draws thinner, narrower letters than the vanilla font the screens were laid out for: check every panel for text that
looks lost, misaligned, too small or badly spaced, and any text that overflows its box in other languages' widths.
Check that no mod screen was missed by the System recolour (grey vanilla panels showing through), and that screens
which keep their own art (books, backpacks, the Spell Engine table, Alex's Caves) still look intended.

**B. Hollow Crown, built world.** Terrain from the fog wall to the palace: the Greywaste (given swells, ridges and
dark hollows on 2026-12-21; judge whether it now reads as a haunted ash plain or still as a table), the blend into the
seed's land outside the fog wall in several seeds and biomes (ocean, mountains, desert, snow), the horseshoe range and
its four ways in, the valley with rivers, lakes and Verdant's falls, trees and foliage (`docs/FOLIAGE_DESIGN.md`), the
palace and its terraces, the Spire (owner signed it off; check it in the whole pack, with shaders off and on), the fog
wall (inside, outside, from above, at night, lifting), and **all 28 camps** (`docs/CAMP_DESIGN.md`; pictures in
`docs/shots/hollow-crown/hc-camps-*.jpg`): floating or buried blocks, tents through walls, paths into cliffs, camps on
slopes, gaps in palisades, lighting, loot, garrison spawns. Look for floating terrain or hollow ground (a known past
fault from other terrain mods, HANDOFF section 6).

**C. The Spire and raids.** 40 floors, eight landscapes, the twists, the floor menu, boss chests, Cataclysm bosses on
floors, sealed gates (Barrow, Forge deep, Frozen reach, Hive) and their Lords, timed rifts, found dungeons (298 raids),
camps clearing and travel. Does each look finished, read clearly, and reward well?

**D. Combat, skills and feel.** Skill cast visuals and sounds for all 26 skills, parry, dodge, posture and stagger,
Better Combat swings beside ours, boss-mod bosses (Cataclysm, Legendary Monsters, Mowzie's, BOMD) with posture, the
balance targets in `docs/balance/` (same-level monster in 3 to 5 hits, same-level boss in 1 to 3 minutes). Graded
Silent Gear bonuses are not in the balance sim: measure them.

**E. Our other mods.** Silent Gear Expansion (grades, the System Refinery, Spire boss materials, redrawn textures, the
Weapon Art slot, which no one has seen in a client yet), Saint's Dragons on 1.21.1 (models, animations, riding, its
interaction with the Crown's no-fly rule), Arcane Glow.

**F. The quest book.** FTB Quests "Hunter's Handbook": the main road (7 chapters) and the side books (smithing, cooking,
exploring, dragonkind), about 135 quests. Every item, entity, biome and structure id must exist in the pack; every
quest reachable in order; rewards sensible for the System's pace; icons and text tidy; no quest that a player cannot
finish. Check how it sits beside Solo Leveling's own six System quests.

**G. The pack as a whole.** Read a full client log and a full server log from a whole-pack world: every error and
warning that comes from a real fault (missing textures, broken recipes, failed mixins, missing loot tables, invalid
tags). Recipe conflicts in JEI. Two mods doing the same job. Resource pack order (`options.txt` `resourcePacks`, last
is on top) and what each pack overrides. Frame rate at busy places (camps, the valley, the Spire, Better Leaves forests,
Jacaranda's enchanted-gear effects at night) and memory. The one-off "Saving worlds" hang (HANDOFF section 6). Configs
that still hold defaults where the design says otherwise.

**H. Words.** Every player-facing line (lang files, System messages, quest text, tooltips, book text): one consistent
voice for the System, no typos, no developer notes, no placeholder numbers, units and names consistent with the docs.

**I. The docs.** `HANDOFF.md` and the design docs must match what is built when you finish.

**J. Performance push (the owner asked for this on 2026-12-21: get the pack as smooth as it can go).** Treat this as
its own job, not a line in G. Work in this order and keep every number in `docs/PERFORMANCE.md` (create it):
1. **Baseline.** Find the owner's PC (`Get-CimInstance Win32_VideoController, Win32_Processor`, RAM) and the
   profile's memory setting (Modrinth profile, `-Xmx`). Run `runPackShotsClient` over the busy views (camps mid,
   mouth and gate, the valley, enchanted gear at day and dusk, the Spire if a view exists; add views if not) with
   **no other test game running** (`Get-CimInstance Win32_Process` for other `devlaunch` games first). Check each
   picture shows its place (sky pixel at 800,300) before trusting its number. Run each case at least twice.
2. **Profile.** spark is in the pack: `/spark profiler start --timeout 120` in a busy place for the client and the
   integrated server; `/spark health` for memory and GC. Name the top costs by mod.
3. **One-at-a-time costs.** Measure each heavy add-on switched off, one per run: Jacaranda (and its light setting),
   Better Leaves, Fresh Animations and its add-ons, Entity Model Features/Entity Texture Features, Sound Physics
   Remastered, Subtle Effects, Presence Footsteps, Iris (no shader), Xaero's map, and our own fog, particles and
   camp effects. A table: case, avg fps, 1% low, memory.
4. **Tune, don't remove.** Config levers first: Sodium and Sodium Extra (render and simulation distance, chunk
   builder threads, animations), EntityCulling, More Culling, ModernFix, ImmediatelyFast, Dynamic FPS (already in the
   real pack), Jacaranda's quality, Better Leaves' variant, Subtle Effects' density, our own particle counts. The pack
   has Lithium, FerriteCore, ModernFix, BadOptimizations, Ksyxis, ScalableLux; C2ME is disabled on purpose (`docs/CLASH-AUDIT.md` row 5;
   leave it off unless the owner says otherwise). Do not change `options.txt` resource pack order.
5. **Server side.** Tick time (`/spark tps`, `/spark profiler` on the server thread) while a camp fight, a raid and a
   gate run; chunk generation speed in Hollow Crown (`Chunky` pre-gen timing); the "Saving worlds" hang.
6. **Target.** Suggest one to the owner by quiz before tuning hard (a sensible start: 1% lows at or above 60 fps in the
   busiest camp at render distance 12 on their PC, and no server tick over 50 ms in a fight).
7. **Rules.** Anything that changes how the game looks or sounds (removing or dimming a visual or sound mod, lowering
   render distance, effect density the owner would notice) is a quiz with before/after pictures and fps numbers, never
   done silently. Pure speed-ups with no visible change (culling, threads, memory flags, our own code) can be done
   directly. A new performance mod is a download: ask first. Install only on the owner's yes, with a backup.

## 5. How to work and report
- Start with a short plan: the areas in the order you will take them, worst risk first.
- Keep `docs/QC-REPORT.md` as you go: one line per finding with area, severity (**crash**, **broken**, **ugly**,
  **inconsistent**, **balance**, **nit**), where (file and line, or picture and place), what you did (fixed in which
  commit, or waiting on the owner with the question you asked), and a before and after picture for anything visual.
- Fix clear faults straight away, in small commits with tests passing. Batch design questions for the owner into
  quizzes as section 2 says.
- After each batch of fixes: rerun the self-tests, take fresh pictures of what changed, and look at them before calling
  it done. Never report something fixed that you have not seen working.
- Finish with a summary for the owner: what you changed, what is ready to install (versions, and the install steps with
  the backup), what still waits on them, and what to look at first in the playthrough.

## 6. Already known (start from these)
- Nothing has been played by a person. `docs/PLAYTEST.md` lists the in-game checks never done.
- Weapon Art slot never seen in a client. Croptopia never launched before 2026-12-21. Monster families draft never
  reviewed by the owner.
- Jacaranda (enchant visuals) with its default look ran the enchanted-gear scene at 14 to 50 fps against 60 to 600 elsewhere; Better Leaves never measured cleanly (other test games shared the
  GPU). With glow `quality` 3 to 1 and `light.enabled` false in `config/jacaranda/jacaranda.json` the same scene ran 155 to 175 fps (Jacaranda removed: 164 to 209), so those two settings are the first
  levers.
- The "Saving worlds" hang on quit was seen twice in long whole-pack tests; thread dump and suspects (ScalableLux, Streams Reflowing) in `docs/diagnostics/hang-saving-worlds-2026-12-21.md` and HANDOFF section 6. Find the cause before the first playthrough if you can.
- Levitation on spawn (HANDOFF section 6) unresolved; `SpawnWatch` logs it.
- Choices made overnight on 2026-12-21 without a quiz (owner's one-night "use the recommended picks") are marked in
  `docs/CHECKLIST.md`, `docs/GEAR.md`, `docs/QUESTS.md` and `docs/HOLLOW_CROWN.md`. Review each; the owner may strike any.
