# Test round: the outer lands (Hollow Crown 0.15.0, Solo Leveling 2.38.0)
Branch `outer-lands`. All 21 build branches and the dark forest range are merged and compile together. **Nothing here has run as a whole.** The owner paused all testing on 2026-12-23: start only when they say so. Function only; frame rates are not needed (owner), but report crashes, freezes and land that does not load.

## What the test PC needs
1. JDK 21, Git (with Git Bash), this repository on `outer-lands`.
2. Gradle 9.2.1. The repository has no wrapper; the scripts look in `~/.gradle/wrapper/dists/gradle-9.2.1-bin/`. Copy that folder from the coding PC to the same place.
3. The whole pack for tests: `hollowcrown/run/pack` copied from the coding PC. Then `export PACK_DIR="$HOME/sololeveling/hollowcrown/run/pack"` and pass `"-PpackDir=$PACK_DIR"` to pack runs. The jars in its `mods` folder are old ones: put the two new builds in and take the old two out (in this test copy only).
4. The first build must run without `--offline`, once, for both mods. After that the scripts work as they are.
5. `bash hollowcrown/tools/make-cp.sh` once, for the checks without the game.

Never touch the owner's own Modrinth pack. Test games are muted.

## 1. Without the game (minutes; run several at once)
| Check | Start | Pass |
|---|---|---|
| Both mods compile | `bash hollowcrown/tools/slot.sh compile` | no error |
| Roads | `slot.sh bash hollowcrown/tools/road-check.sh` | all four walkable, every sign has its words |
| Camps: guards | `slot.sh bash hollowcrown/tools/stand-check.sh` | all 20 clean. A place listed "(n up)" is under a roof: its guard would go to the rings |
| Camps: ruins, roadside, foot | `EdgeCampCheck.java`, and the camp checks named in `camp-ruins.md`, `camp-foot-b.md` | ways in, clear guards' places, nothing floats |
| Ways down | `slot.sh bash hollowcrown/tools/under-view.sh ...` (`ash-under.md`) | every chest reached, a way back from every spot. **`rock-crack` failed its last walk; its fix is unchecked** |
| Ruins A, B, giants, bastion | `ReachCheck`, `PlaceCheck`, `GiantsCheck`, the bastion's walk (each page says how) | every chest reached. `ReachCheck` and `GiantsCheck` have never run |
| Plants | `FloraCheck.java` | nothing on roads, camps, places. Known: two pieces of driftwood near 1686, 1489 hang a block up |

## 2. The world, light game
1. `test-game.sh :hollowcrown:runProofServer -Pseed=1`, then `-Pseed=2`: sites marked `*` identical, no errors.
2. `runSelftestServer` and `runSelftestClient` (Solo Leveling): no failures. The server one holds the new camp checks and has never got as far as them.
3. `JAVA_TOOL_OPTIONS=-Dhollowcrown.wastecheck=true bash hollowcrown/tools/test-game.sh :hollowcrown:runProofServer -Psites=none`: creatures stand at every place. New since the merge: named places for the sunken tower, mining works, crater hold, singing stones and roofless hall. The wanderer walks its round.
4. `TRIAL_CAMPS=all bash hollowcrown/tools/camp-trial.sh <Solo Leveling jar>`: all 20 camps dressed, fought, secured.
5. A new world, by hand or by views: each of the 22 places and 12 outer camps once by day, the landmarks and rifts by night. Every chest kind opens and holds loot (`cache`, `ruin`, `vault`, `rift`).
6. The ash blocks: place, break, pile, drops, icons.

## 3. Fog and air
1. Inside the storm: the table in `fog-inside.md`, in its order.
2. The wall and its opening at 1, 3, 5, 7 and 9 seconds: `fog-wall.md`, "Still to do, in the game". Also: opens once only, survives death and rejoining, throwing back and the level 85 unlock as before.
3. `bash hollowcrown/tools/wasteair-shots.sh`: haze, ash fall, clear, storm. New since the merge: in a storm the wall should vanish with the land, not stand out of it.

## 4. The whole pack
The same few views with shaders off, Complementary Reimagined and Complementary Unbound: a storm, a rift by night, the wall, one camp, one landmark, the forest's edge, a dune (faint lines from the ash layers?). Then the real monsters of the pack at the places, the wanderer, and one walk from the wall to the forest.

## 5. Needs a person
How the wind, rifts and fog sound (test games are mute), how storms move, how hard the fights are, how it all looks.

## How to report
One line per check: **what**, **pass / fail / not run**, and for a fail: how to repeat it (command, place, coordinates), the error lines from the log, a screenshot. Separate "the test tool broke" from "the mod broke". Do not change mod code on the test PC. Write it to `docs/overhaul/outer/REPORT.md` on a branch of its own and push.
