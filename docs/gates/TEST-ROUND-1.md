# Gate test round 1: 25 gates, on eddiespc

Owner, 2026-12-26, 12:46: "nah keep tests reunning here", so this round runs on **eddiespc**, not on the testing PC (which was the word an hour before). Several gates in each game start ("let's run more tests in one instance to optimize the process in those batches"). The gates' lead session runs it from the worktree `gate-worlds`; logs in `run/round1/`. The rules of `docs/TEST-PC.md` hold (muted, monitor 2, never the owner's own pack or running game, no downloads without the owner's yes).

**What is tested:** the version installed in the owner's pack (2.76.0, 054be6b) with the gates added; Solo Leveling alone, no whole pack. Branch `claude/gates-40`: e1 e2 e5 e6, d1 d5 d6 d7, c1 c2 c5 c7, b1 b2 b3, a1 a2 a3 a4 a7, s1 s2 s3 s5 s6. Nothing here has ever run in a game. The code compiles.

## Start
1. `git status` first: if there is uncommitted work, stop and tell the owner. Then `git fetch` and `git switch claude/gates-40` (or `git switch -c claude/gates-40 origin/claude/gates-40`), and `git merge --ff-only origin/claude/gates-40`. Write down the commit; stay on it for a whole step.
2. This PC needs its own Java setting for certificates only if something is downloaded (notes on `test-results`). Nothing should be.

Two games at most at a time: `test-game.sh` sees to that. Start each line in the background; start both of a pair together. Each game is quiet, closes by itself, and leaves pictures in `run/gateworlds-<first part of its list>/screenshots/`.

## Step 1. Self-tests (both together)
```
bash hollowcrown/tools/test-game.sh runSelftestServer
bash hollowcrown/tools/test-game.sh runSelftestClient -PwithTooltips -PwithJei -PwithPuffish
```
Name every FAIL line. Go on to step 2 even if something fails, unless the game does not start at all.

## Step 2. Quick pass: every place seen, every gate fought once (six games, two at a time)
```
LIMIT=2h bash hollowcrown/tools/test-game.sh runGateWorldsClient -Ponly=b1-views,b1-purge,b2-views,b2-purge,a1-views,a1-purge,a2-views,a2-purge
LIMIT=2h bash hollowcrown/tools/test-game.sh runGateWorldsClient -Ponly=a3-views,a3-purge,s1-views,s1-purge,s2-views,s2-purge,s3-views,s3-purge
LIMIT=2h bash hollowcrown/tools/test-game.sh runGateWorldsClient -Ponly=e1-views,e1-purge,e5-views,e5-purge,d1-views,d1-purge,d6-views,d6-purge
LIMIT=2h bash hollowcrown/tools/test-game.sh runGateWorldsClient -Ponly=c1-views,c1-purge,c2-views,c2-purge,c7-views,c7-purge,a4-views,a4-purge,s6-views,s6-purge
LIMIT=2h bash hollowcrown/tools/test-game.sh runGateWorldsClient -Ponly=e2-views,e2-purge,e6-views,e6-purge,d5-views,d5-purge,d7-views,d7-purge
LIMIT=2h bash hollowcrown/tools/test-game.sh runGateWorldsClient -Ponly=c5-views,c5-purge,b3-views,b3-purge,a7-views,a7-purge,s5-views,s5-purge
```
**Push the results of each game as soon as it ends**, so eddiespc mends while the next one runs.

## Step 3. The rest (after step 2; leave out a gate whose purge failed until it is mended)
```
LIMIT=5h bash hollowcrown/tools/test-game.sh runGateWorldsClient -Ponly=b1-hunt,b1-hold,b1-red,b1-strong,b1-limit,b2-hunt,b2-hold,b2-red,b2-strong,b2-limit,a1-hunt,a1-hold,a1-red,a1-strong,a1-limit,a2-hunt,a2-hold,a2-red,a2-strong,a2-limit
LIMIT=5h bash hollowcrown/tools/test-game.sh runGateWorldsClient -Ponly=a3-hunt,a3-hold,a3-red,a3-strong,a3-limit,s1-hunt,s1-hold,s1-red,s1-strong,s1-limit,s2-hunt,s2-hold,s2-red,s2-strong,s2-limit,s3-hunt,s3-hold,s3-red,s3-strong,s3-limit
LIMIT=5h bash hollowcrown/tools/test-game.sh runGateWorldsClient -Ponly=e1-red,e1-strong,e1-limit,e5-red,e5-strong,e5-limit,d1-hunt,d1-red,d1-strong,d1-limit,d6-hunt,d6-red,d6-strong,d6-limit
LIMIT=5h bash hollowcrown/tools/test-game.sh runGateWorldsClient -Ponly=c1-hunt,c1-hold,c1-red,c1-strong,c1-limit,c2-hunt,c2-hold,c2-red,c2-strong,c2-limit,c7-hunt,c7-hold,c7-red,c7-strong,c7-limit,a4-hunt,a4-hold,a4-red,a4-strong,a4-limit,s6-hunt,s6-hold,s6-red,s6-strong,s6-limit
LIMIT=5h bash hollowcrown/tools/test-game.sh runGateWorldsClient -Ponly=e2-red,e2-strong,e2-limit,e6-red,e6-strong,e6-limit,d5-hunt,d5-red,d5-strong,d5-limit,d7-hunt,d7-red,d7-strong,d7-limit
LIMIT=5h bash hollowcrown/tools/test-game.sh runGateWorldsClient -Ponly=c5-hunt,c5-hold,c5-red,c5-strong,c5-limit,b3-hunt,b3-hold,b3-red,b3-strong,b3-limit,a7-hunt,a7-hold,a7-red,a7-strong,a7-limit,s5-hunt,s5-hold,s5-red,s5-strong,s5-limit
```
`LIMIT` closes a game that stands still ("FAIL the game was still running"); without it the script closes any game after an hour. A game that crashes, hangs or is closed costs only itself: note the gate and part it was in, and start its list again from the next part. A fight is given up after 15 minutes.

## What passing means
- Each fight writes `RESULT WON`; the OUT line shows the hunter home and the chest's loot; no creature is `left for now`; no error in the log from Solo Leveling.
- **If every gate fails at the same step, suspect the test before the gates**: `GateTrial` and its parts for the chest, the way out, `strong` and `limit` have never run either. Push that at once and wait for the mend.
- **Somebody has looked at every picture**, beside the gate's concept picture (`docs/shots/gates/worlds/<id>-*.png`): anything missing, black, floating, buried, flickering or out of place; does it look as good as its concept?
- Write down for each gate: lowest fps, seconds the Lord lasted (LORD lines of `strong` and `limit`), the loot, and errors.

The seconds a Lord lasts are only measured: the owner decides about numbers. Not covered here: the question at the entrance, since the test opens each gate directly.

## Look at these on purpose (found by the offline preview, not seen in a game)
- **b1**, arrangement 0: large creatures from the west rooms (cupbearer, chandler, sealer) stop near (-40, 5, -7) and don't reach the heart?
- **a3**, purge: does the pendulum stop at (0, 2, -48) and never leave its area?
- **s1**: does something fill most of the `horn` view?
- **d6**: is the hunter carried round on the turning floor without jitter? **a4**: do the moving pieces and the sky draw at all? **e1**: is the light one sees the area where things can be hurt?
- **s5**: does riding a moving world feel smooth, and are the worlds drawn? **e2**: frame rate in the wheat. **b3**: the water's look, and frames while the lake bed is laid. **c5**: do creatures cross the bridges without sticking? **a7**: frame rate with whales in view.

## Results
`docs/test-results/<date>-gates-<step><which>.md` on the branch `test-results`, as always, with for each gate two or three of its best pictures and every picture that shows a fault (JPG, small). The owner wants to see them. First line: the commit tested and what failed.

## Where round 1 stands (2026-12-26, 13:05)
Stopped at 12:57 for the Mage's whole-pack run (owner: "also push teh mage change asap"); it goes on when that session says it is done.
- **b1 purge WON** (39 fps at the lowest, 34 blows taken, chest with loot, hunter home). Its views and the views of b2 look right in both arrangements. The Lord's 33 seconds say little: outside the pack no creature can have more than 1,024 health.
- **Mended in the shared code, not yet run:** the hunter arrived with their face to the wall; a creature whose spot is taken now begins in the nearest free air (b2, two revellers; a2, a koi); the line on the screen after the Lord's fall; the check no longer asks for a footpath to what flies, swims or hides (a2, e1, b3).
- **To do:** the self-test from the start (it had reached a2), then the first game again from `b2-purge` on, then the other five of step 2.
- **Wanted next (owner):** a first version to play "when credits are used and tests are not running". It is built once step 2 is through. The owner said to that: "Yes, install it then" (once all 25 pass the quick test; one install, with a backup, while their game is closed).

## Before the first install (agreed with the coordinating session, 2026-12-26)
The owner's yes covers one install, once all 25 pass the quick test. A gate that cannot be mended is not left out silently: ask the owner first.
1. **Base:** 2.77.0 (07660fc) with Silent Gear Expansion 2.8.1, installed 2026-12-26 13:58. `claude/support-mage` is merged here; **the gates are 2.78.0**. If something else is installed before them, merge that first.
2. **Both self-tests pass on the very commit that is installed.** Step 2 (views and fights) counts from before the Support Mage's merge: compared on 2026-12-26, no game file is changed on both sides, and the helpers the gates use (`Wounds`, `Fx`) only gain new parts. Compare again if that branch still changes. After the merge, one gate fight again. Also seen in a game: a Lord's change of phase, and the question at the entrance.
3. **A short run in the whole pack copy:** a new gate appears, opens, is won and left; an old world loads and its old gates still work.
4. `tools/install-update.sh` (first without GO) for the backup and the file check; free disk at least the worlds' size and 5 GB more. The owner's game closed; no other install at the same time. Tell local_d389910e-4882-4e08-b102-bd8cdbbfd5f7 before and after.

## The limit a second, and a Mage (read from the code, 2026-12-26; numbers unchanged)
Every gate Lord and every new gate creature has the limit of 3,500 a second, because they stand on the descent's `DeepBoss` (`GateLord` > `FloorMob` > `DeepBoss`; `CitadelSpoils.onBossHurt`). So the owner's "remove the damage boss cap for mage damage" holds for them too, without a change. An S Lord has at most 37,800 health for one hunter. **Worked out, not measured:** everybody else needs about 10 seconds at the very least; an Attack Mage of level 100 with a plain staff also about 10 to 15 if every spell lands (frost blizzard 19,273, nova 9,498, spikes 8,199, lance 7,766, then bolts of about 3,000 a second: `docs/balance/spells.md`), less with runes, robes, critical hits or Overchannel, and several Mages add up without a limit. The `limit` parts of step 3 measure a Lord at the limit, not a Mage. The owner decides.

## Going on, 14:20
The self-test ran through all 25 gates: 1,182 passed, 3 failed. a2's koi in a tree (mended), and s3's Lord "in a wall" twice: he waits inside the rock on purpose, so the check now leaves out what has no body yet. Afterwards the server ran out of memory while saving: all gates of one run stand in one tick and no chunk is let go. So the self-test runs in parts: `-Pgates=b1,b2` or `-Pgates=none`; before an install, all parts together must cover every gate. The quick pass runs through `tools/gate-round.sh`, one game after another; results in `run/round1/summary.log`.

## Game 1 (14:19 to 14:32, 55fe2f8): b2, a1, a2 fought and WON; with b1 that is 4 of 25
| Gate | Lord | Lowest fps | Loot | Seen |
|---|---|---|---|---|
| b2 | 34 s | 27 | rune, scroll, 5 diamonds, 2 scrap | morning comes over the market at the end; right |
| a1 | 44 s | 18 (one moment; views 34 and up) | 2 runes, 6 diamonds, ingot, totem | right |
| a2 | 44 s | 33 | 2 runes, 8 diamonds, ingot, totem | the tree turns green at the end; right |

Other programs ran beside it, so the frame rates are low estimates. Mended after it: a world hunt could open inside a gate (`Hunts`; the floors were already left out), the chest's title was too long for its window, the trial left its question on the screen. **Open:** the game ended with exit code -1073740791 after everything was saved ("All dimensions are saved"): watch whether it comes again.

## Game 2 (14:33 to 14:45, 7928e83): a3 and s1 fought and WON, s2 crashed; 6 of 25
| Gate | Lord | Lowest fps | Loot | Seen |
|---|---|---|---|---|
| a3 | 55 s | 42 | 2 runes, 8 diamonds, ingot, totem | evening comes at the end; right. Once no blow counted on Meridian for a while (change of phase), then the fight went on |
| s1 | 40 s | 57 | 2 runes, scroll, 2 ingots, enchanted apple, totem | right, but dark; the picture `horn` looks into the furnace leg (only the camera) |
| s2 | not fought | | | the pictures are right; crash in the view of Ysveld's throw: no target set. In a fight one always is |

Mended: Ysveld always has a target; and for all gates and floors, a mistake in a creature's attack now ends that attack and is logged as FAULT instead of stopping the server (`FloorMob.playing`). The self-test wants none. s2 and s3 are fought after game 6. The odd exit code of game 1 did not come again here (this one ended by the crash).

## Game 3 (14:46 to 15:02, eecfa93): e1, e5, d1, d6 fought and WON; 10 of 25, no error, closed cleanly
| Gate | Lord | Lowest fps | Loot | Seen |
|---|---|---|---|---|
| e1 | 67 s | 25 (one moment) | rune, 6 iron, 4 emeralds | the beam, the red glass and the dawn at the end; right. A deckhand in the dark cannot be hurt, as meant |
| e5 | 30 s | 74 | rune, lapis, bottles | right; the whale comes down and the curtain closes |
| d1 | 52 s | 40 | rune, diamond, bottles | right; "At last it rains." |
| d6 | 31 s | 52 | rune, gold, bottles | right; whether the turning floor jitters only a person can tell |

Mended: one of the old world gates could open inside a sealed gate (seen in d6), as the hunts could.

## Game 4 (15:02 to 15:27, eecfa93): c1, c2, c7, a4, s6 fought and WON; 15 of 25, closed cleanly
| Gate | Lord | Lowest fps | Loot | Seen |
|---|---|---|---|---|
| c1 | 52 s | 76 | rune, 3 diamonds, golden apple | right |
| c2 | 32 s | 77 | rune, 3 diamonds, golden apple | right; water runs down the stone at the end |
| c7 | 33 s | 70 | rune, 4 diamonds, golden apple | right; the hall does not look off by half a block |
| a4 | 45 s | 58 | 2 runes, 5 diamonds, ingot, totem | moving pieces and sky draw; heaviest blow taken 59 |
| s6 | 40 s | 31 | 2 runes, ingot, enchanted apple, totem | right; night and stars at the end |

One FAULT, caught by the new safety net, only in a4's pictures: the Architect's strike with no part of the floor chosen. Mended. A world gate inside a4 was seen once more: this game was started before that mend.

## Game 5 (15:28 to 15:44, 19ffa64): e2, e6, d5, d7 fought and WON; 19 of 25, no error, closed cleanly
| Gate | Lord | Lowest fps | Loot | Seen |
|---|---|---|---|---|
| e2 | 40 s | 48 | rune, 4 emeralds, 12 lapis | right; night falls over the field. The wheat costs little here |
| e6 | 25 s | 39 | rune, 6 lapis, 3 bottles | right; the kites come down |
| d5 | 33 s | 28 | rune, 7 emeralds, 2 diamonds | right; the crows leave |
| d7 | 38 s | 43 | rune, 7 emeralds, 2 diamonds | won, but slowly: see below |

No world gate opened inside a sealed one any more.

Mended: in d7 a Razor walked into the gully round the bar, where a hunter is set back at once. A gate with creatures left there could not be won. The net for creatures that fall out only reached 4 blocks below the line for hunters; now, in every gate, one that stands anywhere below that line is brought back to where it began. The self-test checks it for each gate (`GateStage.strayed`). To be played again in d7.

## Game 6 (15:45 to 16:05, 2cef348): c5, b3, a7, s5 fought and WON; 23 of 25, closed cleanly
| Gate | Lord | Lowest fps | Loot | Seen |
|---|---|---|---|---|
| c5 | 30 s | 90 | rune, 2 diamonds, 2 golden apples | right; the bridges draw |
| b3 | 31 s | 72 | rune, 5 diamonds, scrap, 3 golden apples | right; the reflection in the water is there |
| a7 | 64 s | 81 | 2 runes, 5 diamonds, ingot, 2 scrap, totem | right; the whale costs little and swims off at the end. A Thole that hid could not be hurt for a while, as meant |
| s5 | 42 s | 72 | 2 runes, scroll, ingot, 4 echo shards, enchanted apple, totem | right; the worlds ride round; heaviest blow taken 69 |

One FAULT, caught by the safety net, only in c5's pictures: the Ropewalker climbing with no rope chosen. Mended. "The Heron Twins has fallen" is now "Defeated: The Heron Twins", for every Lord.
The picture tool: grass and leaves have their colour again, and one that runs out of memory ends instead of keeping the turn from the others.

## Game 7 (16:05 to 16:18, 3e4181f): s2 and s3 fought and WON; ALL 25 of 25, no error, closed cleanly
| Gate | Lord | Lowest fps | Loot | Seen |
|---|---|---|---|---|
| s2 | 41 s | 48 | 2 runes, scroll, ingot, 2 echo shards, enchanted apple, totem | right; the storm moves again and the ship sails out at the end. `s2-0-hulk` and `s2-1-hulk` look into a post and a bulkhead, camera only |
| s3 | 46 s | 41 | 2 runes, scroll, ingot, 2 echo shards, enchanted apple, totem | the fight is right. **The ending is not seen as planned:** from second 11 the hunter should stand on the beach in the morning, the pictures show dark water until the chest is there. Being measured |

## Games 8 and 9 (16:20 to 16:31, d0f147e): d7 and s3 again, both WON
- **d7:** no creature was in the gully any more; one Razor stayed under the sand for ten seconds, as meant. Lowest 40 fps.
- **s3, the ending:** a real fault. The water lifts the hunter as planned, but the last terrace that Old Fathom shuts carries whoever is off the floor back down, 370 ticks after it is called. Won before that, the hunter stood on the sea's floor in the closed water (-1 0 -58) instead of on the beach. Mended: neither timer does anything once the gate is won. All delayed steps of all 25 gates were looked through: no other moves a hunter after the win.

## Game 10 (s3 again with the mend) and what the pictures showed
- **s3:** WON. The hunter rises with the water and stands on the beach (0 66 112) in the morning, by the chest.
- **s1, too dark:** its light, fog and sky lifted (drawn pictures only so far, not seen in a game).
- **c1, black patches in the dome that looked like holes:** now two blues (drawn pictures only so far).
- **a1, 18 fps once:** the lowest single reading; at the picture moments it ran at 36 to 79 fps. Cause not found; watch it in the next a1 game.

## Self-test over all 25 gates (16:37 to 17:12, five parts, code 0f9a332)
- Parts 2 to 6: 991, 1,025, 1,037, 1,036 and 1,035 checks passed. One check failed, in parts 5 and 6: the camp's fire. The camp test stood on what earlier checks had left there; it now clears its own ground. Part 5 again on ca5b82a: 1,037 passed, 0 failed. Part 6 (s1 s2 s3 s5 s6) has not been run again.
- "Kept in memory", "faults" and "a creature below the line is brought back" passed for all 25.
- Still to do on the final code (after the melee classes are in): all five parts again, the client self-test, one gate fight, the whole pack.

## The melee classes are in (90ffd44, 18:09, on the owner's word)
- claude/classes-buff-8b5fa2 at 8a8792a (2.77.1) merged; it compiles. Shared code it changes: a dodge may be free for a Blade Dancer, a parry counts for the class gauge, marks for six new skills, twice the health for the descent's two bosses. Nothing the gates' creatures or Lords use, so the 25 fights stand.
- To run on this version before the install: the five self-test parts, the client self-test, one gate fight, tools/gate-pack.sh.
