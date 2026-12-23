# Overhaul: rules for every session (2026-12-23)

The owner said go: "divide the work amoung as many sessions using opus 5.6 as needed and complete everything in a smooth manner. nothing needs my confirmation." So every "stop, pictures to the owner" gate in the briefs is lifted. You judge the pictures yourself, hard, and redo what looks poor. **Never install into the owner's Modrinth pack**; that still needs their yes, and the lead asks for it.

Read `HANDOFF.md`, this file, your brief, then your code. Where this file and a brief differ, this file wins.

## Working together
1. Own worktree, own branch, cut from `citadel-interiors`. Commit files by name, push your own branch often. Only the lead merges. Do not touch `mc-1.21.1`, `HANDOFF.md`, `docs/CHECKLIST.md` or `docs/PROGRESS-LOG.md`.
2. **Edit only the files you own** (table below). New files with your own prefix are fine. Need a change in another's file? Message that session (or the lead), say exactly what, and carry on with something else.
3. Write your choices and results in your own page, `docs/overhaul/<branch>.md`: what was built, choices made, what was tested, what was not. The lead reads it for the merge. Keep it short.
4. Finish means: built, compiled, pictures looked at, branch pushed, page written. Then end your turn with a short report. Don't wait for approval in between. Ask the lead only when truly blocked.
5. Quality first (owner: "Visual quality matters most"). Original work only. No downloads. Nothing about the owner goes to outside services.

## Who owns what (`hollowcrown/src/main/java/com/hollowcrown/`)
| Session | Files | Brief |
|---|---|---|
| int-keep | `RoomKit`, `KeepRooms`, `KeepVault` | interior, session 0 |
| int-west | `HealingRooms` | interior, session 1 |
| int-east | `ResearchRooms` | interior, session 2 |
| int-grounds | `GateRooms`, `RearRooms`, `TowerRooms`, `GardenRooms`, `Courtyard` | interior, session 3; exterior section 12 |
| ext-keep | `Masonry` (new, the shared exterior kit), `CitadelKeep`, `Citadel` | exterior, lead |
| ext-rock | `Crag` | exterior sections 10 and 11 |
| ext-towers (second wave) | `CitadelTowers`, `Chapel` | exterior, towers and chapel |
| ext-wings (second wave) | `CitadelWings`, `GlassHouse` | exterior, gate and wings, garden shell |
| valley-land | `CastleMeadow`, `CitadelFlora`, `Terrain`, `Mat`, `Trees`, the other land and plant files | valley, lead |
| valley-paths (second wave) | paths and camps, as named when it starts | valley, steps 6 and 7 |
| enemies (second wave) | `CitadelHostiles`, `CitadelLoot`, `loot_table/citadel/` | interior, session 4 |
| lead | `CitadelRooms`, `Marks`, `Proof`, `client/Shots`, `build.gradle`, merges | |

`CitadelFights`, `Lift`, `Palace` and all of Solo Leveling (`src/`) are changed by nobody. Bosses and the lift stay as they are.

## How the castle code hangs together
`Citadel` holds the plan (`BLOCKS`, `TOWERS`, `F` = the ground floor's y, `set`, `stone`) and hands each column to its part. Shell files ask `CitadelRooms` what stands at one spot inside a room, and that passes it to the room files. A room method returns a block, or null for air. A room file cannot change a shell wall. Coordinates: x grows east, z grows south; the west wing (healing) is at negative x.
- Everything is a pure function of position, one column at a time. Stairs, walls, fences, panes and bars need their shape set by hand.
- Place `Blocks.CHEST` for a loot chest: it gets its loot table by place. Loot chests in all: about 40 (keep 8, west 9, east 9, grounds 12, vault 2 plus the boss chests). Barrels are scenery.
- Cleared rooms are saved by id in one 64-bit number, 33 used. Interior sessions do not touch it; they list each room as **guarded** or **quiet**, with its bounds and floor, in their page. At most 64 guarded groups in the whole castle: keep 10, west 13, east 13, grounds 12, spare the rest.
- Vanilla blocks. Interior sessions may use a pack block only through a lookup with a vanilla fallback.

## Test games on this PC (shared by all sessions, and by the owner)
- **Always** start Gradle game runs through `bash hollowcrown/tools/test-game.sh <task> <options>`, in the background. It waits for a free place (two at once at most, one of them the whole pack), puts the window on the second monitor and frees its place at the end. Never run a `run...` task any other way. Never touch the owner's own game, and stop only what you started.
- `F` is y 120, so standing in a ground-floor room is y 121 and the eye about y 122. A three-view run takes about a minute and a half, most of it start-up, so put many views in one run.
- Plain compile: `"$(ls -d ~/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle | head -1)" --offline -q :hollowcrown:compileJava`.
- Your own camera list: a text file, one view a line, `name x y z yaw pitch` (y is the height itself, `+12` is blocks above the ground; yaw 0 south, 90 west, 180 north, -90 east; pitch above 0 looks down). Then `:hollowcrown:runShotsClient -Pviews=<file from the repo root> -Pwait=300`. Pictures land in `hollowcrown/run/shots/screenshots`. This is the light run: use it for nearly everything, and take many views in one run.
- The whole pack with shaders: `:hollowcrown:runPackShotsClient -Pviews=... -Pwait=700 "-PpackDir=C:/Users/kitsc/custom mods/sololeveling/hollowcrown/run/pack"`. Slow and shared by everyone: once or twice near the end. That folder is shared, so copy your pictures out at once and change nothing else in it.
- Block checksums: `:hollowcrown:runProofServer -Pseed=1 -Psites=citadel` (leave `-Psites` out for all sites). Same position, same result, on two seeds.
- Look at every picture yourself before you call anything finished.
