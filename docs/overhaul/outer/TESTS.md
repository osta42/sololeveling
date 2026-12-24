# Test round: the outer lands (Hollow Crown 0.15.0, Solo Leveling 2.38.0)
Branch `outer-lands`. All 21 build branches and the dark forest range are merged and compile together. The owner lifted the hold on testing on 2026-12-24 ("yes test them all"). **Section 1 is done and clean; sections 2 to 5 are open.** Function only; frame rates are not needed (owner), but report crashes, freezes and land that does not load.

## What the test PC needs
1. JDK 21, Git (with Git Bash), this repository on `outer-lands`.
2. Gradle 9.2.1. The repository has no wrapper; the scripts look in `~/.gradle/wrapper/dists/gradle-9.2.1-bin/`. Copy that folder from the coding PC to the same place.
3. The whole pack for tests: `hollowcrown/run/pack` copied from the coding PC. Then `export PACK_DIR="$HOME/sololeveling/hollowcrown/run/pack"` and pass `"-PpackDir=$PACK_DIR"` to pack runs. The jars in its `mods` folder are old ones: put the two new builds in and take the old two out (in this test copy only).
4. The first build must run without `--offline`, once, for both mods. After that the scripts work as they are.
5. `bash hollowcrown/tools/make-cp.sh` once, for the checks without the game.

Never touch the owner's own Modrinth pack. Test games are muted.

## 1. Without the game (minutes; run several at once)
`bash hollowcrown/tools/check-all.sh` compiles once and runs all of it in about two minutes, three at a time; add names to run only some. Results: `hollowcrown/build/checks/<name>.txt`. "ran" only means the check came to its end: read what it found.

| Name | What it looks at | Good | 2026-12-24 |
|---|---|---|---|
| `under` | the five ways down | every chest reached, no spot without a way back | clean, after a fix to `rock-crack` |
| `ruins-a`, `ruins-b` | nine smaller places and the wanderer's ring | every chest reached, nothing loose | clean, after fixes to the west watchtower, the crossroads and the mine |
| `landmarks` | broken arch, sunken tower | every chest reached | clean |
| `giants` | the petrified giants | 0 floating, trunk walked through, chests rest | clean, after a fix (201 floating blocks) |
| `bastion` | the fallen bastion | every name `yes`, 0 floating | clean. Two of the plan's guard spots (-5 -6 -2 and 35 1 26) have no room; no creature uses them |
| `roads` | the four roads | ALL WELL | clean, after a fix to one step on two roads |
| `guards` | guards at all 20 camps | 0 touch a block, 0 stand higher | clean. Very wide creatures do not fit 5 named places and stand elsewhere |
| `edge`, `ruins`, `foot`, `foot-a` | the 12 outer camps | ALL GOOD; bad 0; nothing floating | clean. `pass-foot` guard 8 stands by a corner of wool, a body fits |
| `plants` | dead trees, rocks, debris | 0 over road, camp, place | clean but for one driftwood log near 1686, 1489 that hangs a block up |
| `land` | slopes and levels | ALL GOOD | clean |

Not in it: `AshTry.java` (ash blocks, needs a game; 19 `ok` lines are good, see `ash-ground.md`). Pictures of the camps from `ruin-check.sh` are named by the camp's first word, so `pass-edge` and `pass-foot` overwrite each other.

## 2. The world, light game
1. `test-game.sh :hollowcrown:runProofServer -Pseed=1`, then `-Pseed=2`: sites marked `*` identical, no errors.
2. `runSelftestServer` and `runSelftestClient` (Solo Leveling): no failures. The server one holds the new camp checks and has never got as far as them.
3. `JAVA_TOOL_OPTIONS=-Dhollowcrown.wastecheck=true bash hollowcrown/tools/test-game.sh :hollowcrown:runProofServer -Psites=none`: creatures stand at every place. It also runs in an ordinary world and closes the game by itself, so with the pack's own monsters: `JAVA_TOOL_OPTIONS=-Dhollowcrown.wastecheck=true bash hollowcrown/tools/test-game.sh :hollowcrown:runPackShotsClient -Pviews=hollowcrown/tools/waste-check-view.txt -Pwait=9999999 -Prd=12 "-PpackDir=..."` (light: `runShotsClient`; passed 2026-12-24 with stand-ins). A light game with just the monsters' own mods needs no whole pack: `bash hollowcrown/tools/test-game.sh :hollowcrown:runMonsterCheckClient`, with their jars and libraries copied into `hollowcrown/run/monsters/mods`. Picture runs are Peaceful: they never show guards. New since the merge: named places for the sunken tower, mining works, crater hold, singing stones and roofless hall. The wanderer walks its round. **Passed 2026-12-24, all 21 places and six lands (light game; not with the pack's own monsters).** It waits for the land to come awake, so a busy PC does not fail it.
4. `TRIAL_CAMPS=all bash hollowcrown/tools/camp-trial.sh <Solo Leveling jar>`: all 20 camps dressed, fought, secured.
5. A new world, by hand or by views: each of the 22 places and 12 outer camps once by day, the landmarks and rifts by night. Every chest kind opens and holds loot (`cache`, `ruin`, `vault`, `rift`).
6. The ash blocks: place, break, pile, drops, icons.

## 3. Fog and air
1. Inside the storm: the table in `fog-inside.md`, in its order.
2. The wall and its opening at 1, 3, 5, 7 and 9 seconds: `fog-wall.md`, "Still to do, in the game". Also: opens once only, survives death and rejoining, throwing back and the level 85 unlock as before.
3. `bash hollowcrown/tools/wasteair-shots.sh`: haze, ash fall, clear, storm. New since the merge: in a storm the wall should vanish with the land, not stand out of it (from about r 2,750; nearer, the storm dies down and the wall shows). The two wall views stand 115 and 55 blocks before it since 2026-12-24; the old one was too far off to see it.

## 4. The whole pack
The same few views with shaders off, Complementary Reimagined and Complementary Unbound: a storm, a rift by night, the wall, one camp, one landmark, the forest's edge, a dune (faint lines from the ash layers?). Then the real monsters of the pack at the places, the wanderer, and one walk from the wall to the forest.

Run 2026-12-24 on the merged version (94557e3), with the monsters' own mods in a light game: 21 of 21 groups whole, died once and stayed gone; 39 of 39 kinds stand the noon sun; all elites and the wanderer pass. One line failed: a chorusling at rift-east (1957 84 -1309) touched a block for the one check, at full health; cause not proven, judged a brush with the slope. Look at it again in the next whole-pack run.

## 5. Needs a person
How the wind, rifts and fog sound (test games are mute), how storms move, how hard the fights are, how it all looks.

## How to report
One line per check: **what**, **pass / fail / not run**, and for a fail: how to repeat it (command, place, coordinates), the error lines from the log, a screenshot. Separate "the test tool broke" from "the mod broke". Do not change mod code on the test PC. Write it to `docs/overhaul/outer/REPORT.md` on a branch of its own and push.
