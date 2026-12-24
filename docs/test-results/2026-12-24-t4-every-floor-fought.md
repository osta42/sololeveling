# T4. Every floor fought to its end (2026-12-24)

**All 18 floors WON** (01 to 19 without 10). Commit b342e9b, so **Solo Leveling 2.42.1, not 2.44.0**: the run began before the newer commits were pulled. The floor reward chests of 2.44.0 are not covered here.

Command: `bash hollowcrown/tools/test-game.sh runDeepClient -Ponly=fNN-fight`, two at a time, 15:04 to 15:27, on DESKTOP-9HF0M4U. "WON" is the log's own `RESULT WON` line, not just the game's exit code.

What a win proves: every monster comes, can be struck and dies, and the floor counts as cleared. It says nothing about difficulty: `DeepTrial` fills the hunter's health every tick and strikes for 8% of the monster's health.

| Floor | Fight, in ticks | Blows struck | Blows taken | Heaviest | Longest wait with nothing to fight |
|---|---|---|---|---|---|
| 01 | 1739 | 240 | 13 | 29.7 | |
| 02 | 1834 | 232 | 4 | 22.7 | |
| 03 | 1640 | 226 | 17 | 23.2 | |
| 04 | 1702 | 235 | 35 | 28.5 | |
| 05 | 1507 | 157 | 20 | 43.9 | |
| 06 | 2112 | 293 | 22 | 29.5 | |
| 07 | 1961 | 223 | 22 | 31.8 | |
| 08 | 3312 | 309 | 17 | 43.2 | **55 s** (t1702 to t2799) |
| 09 | 2219 | 246 | 29 | 33.2 | |
| 11 | 2075 | 287 | 35 | 24.1 | |
| 12 | 3991 | 214 | 17 | 36.8 | **46 s and 48 s** (t806 to t1716, t1968 to t2920) |
| 13 | 2001 | 277 | 15 | 65.1 | |
| 14 | 4676 | 368 | 40 | 80.0 | **102 s** (t2500 to t4547) |
| 15 | 1532 | 197 | 8 | 95.4 | |
| 16 | 2361 | 231 | 12 | 62.7 | **35 s** (t1538 to t2234) |
| 17 | 1828 | 229 | 21 | 116.7 | |
| 18 | 3097 | 209 | 6 | 114.3 | **79 s** (t1163 to t2749) |
| 19 | 2409 | 228 | 7 | 77.5 | **38 s** (t1527 to t2284) |

## The long waits
Between groups, floors 8, 12, 14, 16, 18 and 19 stood empty for 35 to 102 seconds, with the tracker still saying "1 left", "3 left" and so on.

**Probably the test, not the floors.** `DeepTrial` never walks: with no monster to go to, it stands where it is. The floor plans start the next group or the moment when a hunter comes near, or after a time of quiet. So these runs show that the fallback works on all six floors.

**Worth a look: floor 14.** 102 seconds is by far the longest. The plan starts the moment when a hunter is north of z -34, and the hunter stood at z -22. A real hunter who stops there sees a dark, empty court and "1 left" for over a minute and a half, with nothing saying where to go (`fight-16` to `-27`, twelve almost equal pictures). Floor 18 does better: "Something stands under a cloth in Lantern Square."

![floor 14, waiting](2026-12-24-t4-every-floor-fought/deep-f14-fight-20.jpg)

## Pictures
All 271 were looked at, on sheets at reduced size, so small faults could be missed. No missing textures and no holes in the scenery seen.

- **The System box covers the tracker.** In the first fight picture of every floor, the wide "SKILL ACQUIRED" box lies over the right end of THE DESCENT's box and hides part of "/ 20". The narrower "DAILY QUEST" box does not reach it.
- **Little to see:** `f02-9`, `f03-3` and `f04-10` show mostly a wall or darkness; `f12-6` to `-10` look out from inside or behind an object close by; `f19-1` and `-2` show mostly the back of a wooden screen while a Visitor is being struck.
- Every `-1-before` picture shows only the flat test world, so there is no picture of a floor before its fight.
- Monsters are red in most pictures because they have just been struck. Their real colours can only be judged in a few.

![the System box over the tracker](2026-12-24-t4-every-floor-fought/deep-f08-fight-1.jpg)
![floor 14, the wall of names](2026-12-24-t4-every-floor-fought/deep-f14-fight-28.jpg)
![floor 12, behind an object](2026-12-24-t4-every-floor-fought/deep-f12-fight-8.jpg)
![floor 19, behind a screen](2026-12-24-t4-every-floor-fought/deep-f19-fight-2.jpg)

## In the logs
No error lines and no stack traces naming our mods on any floor. One "Can't keep up", on floor 18.
