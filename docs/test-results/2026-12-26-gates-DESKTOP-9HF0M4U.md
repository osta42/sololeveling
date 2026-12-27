# The gates' last tests, G1 to G4, on the testing PC

DESKTOP-9HF0M4U. Branch `claude/gates-40`, commit **c4a82e8f**, Solo Leveling 2.78.0. The instructions are in `docs/gates/TESTS-OTHER-PC.md`. Each part is added as soon as it is done.

## G1. The five self-test parts: PASSED
`bash tools/gate-round.sh selftest2:... selftest6:...` as written there, 18:32 to 18:40, one after another.

| Part | Gates | Result | Out of memory |
|---|---|---|---|
| selftest2 | e1, e2, e5, e6, d1 | **1,038 passed, 0 failed** | 0 |
| selftest3 | d5, d6, d7, c1, c2 | **1,072 passed, 0 failed** | 0 |
| selftest4 | c5, c7, b1, b2, b3 | **1,084 passed, 0 failed** | 0 |
| selftest5 | a1, a2, a3, a4, a7 | **1,084 passed, 0 failed** | 0 |
| selftest6 | s1, s2, s3, s5, s6 | **1,083 passed, 0 failed** | 0 |

No FAIL line and no error line in any log. "Can't keep up" once in each part.

## G2. The client self-test: PASSED
`bash hollowcrown/tools/test-game.sh runSelftestClient -PwithTooltips -PwithJei -PwithPuffish`, 18:40 to 18:42: **425 passed, 0 failed**. No FAIL line and no error line. (423 were expected from 2.77.1.) Its 89 pictures were looked at as contact sheets: nothing cut off or on top of another. On the skill tree page (`sl-ui-skills-scale3`) two tab icons are black and purple (no picture found).

## G3. Three gates again: PASSED
s1 and c1 with `bash tools/gate-round.sh q11:s1-purge,c1-views` (beside G2 at first, then beside another session's builds), then a1 alone with `bash tools/gate-round.sh q12:a1-purge`. No errors.

| Gate | Result | Lord, rising to falling | Heaviest blow taken | Lowest fps |
|---|---|---|---|---|
| s1 | **WON** after 4,388 ticks, chest, way out "home" | 39.75 s | 14.0 | 114 (not alone) |
| a1 | **WON** after 3,824 ticks, chest, way out "home" | 43.75 s | 12.0 | **103** (alone) |

The game is held at 120 fps, so most pictures say 117 to 119.

- **s1, the light:** yes, light enough to read, and still a forge: orange from the furnace and the walls, dark above. The darkest ground is between the coal heaps (`960`): creatures there are found by their name tags first.
- **c1, the dome:** no black patch looks like a hole any more. Enlarged, a few very small dark specks are left high up in the corners between the ribs (`c1-0-slit`).
- **a1, the lowest frame rate:** the fall to 18 did not come here. The moment of the 103 is **not known**: the test keeps only the lowest number, and all 28 pictures are at 117 to 119. This PC is not eddiespc, so it does not show that the cause is gone there.

Small things seen:
- s1: after Brazhal falls his bar stays at 2% for some seconds, while the panel already says "Defeated" (`ending-3810` to `3870`).
- a1: the Lord's name does not fit in his bar: "Oskarn, the Unrelieved Marsha".

Pictures: `s1.jpg`, `c1.jpg`, `a1.jpg`, and six larger ones in `s1-c1-large.jpg`, in the folder of the same name.

## G4. The whole pack: a new gate WON in run 3, 16 bosses stood in run 2; why run 2 had no new gate is still open
`tools/gate-pack.sh` of c4a82e8f, alone on this PC, with copies of three older worlds of its own pack.

**`gate-pack.sh` can say PASSED when it is not.** Its last line looks for `RESULT .*WON`, and "NOT WON" matches that too. Run 2 ended with "PASSED: gates in the whole pack" although its only RESULT line is NOT WON.

| Run | World | Old gate | New gate from the world's dice | Bosses | End |
|---|---|---|---|---|---|
| 1, 18:51 | New World (4) | not entered | at 8696 6856: never opened | none stood | closed by itself, code 0; FAIL |
| 2, 19:03 | New World (3) | **entered**, 0 creatures | at 9544 6840: **never opened** | **16 of 16 stood** | closed by itself, code 0; "PASSED" is wrong |
| 3, 19:17 | New World (1) | **entered**, 0 creatures | at 6984 6904, rank A: **WON** | 12 of 16 finished | quit by hand from the pause menu; no crash |

- **Run 1 was the wrong world, not a gate fault:** its hunter was saved dead (health 0, "You Died!"). `SealedGates.open` answers true for a dead hunter, `enter` then finds nobody alive and ends the gate without a word. The test could revive the hunter first, or say so.
- **The new gate (run 2, living hunter):** the log has `the dice put a gate at 9544 6840`, then 120 seconds later `new-stones did not open`, then `opened false` and `NOT WON after 1 ticks`. No error between, and no "A SEALED GATE" message, which comes within 40 blocks of any open gate; the hunter hung about 18 blocks away. So no gate opened there. Not known yet: whether it was skipped (`build` gives up when all seven spots it tries are water) or never recorded. Run 3 below opened its new gate, so it seems to be this spot.
- **Creatures in the old gate:** none in `gate-old-in.png` either, about 8 seconds after entering: an empty ice corridor. Whether they come further in was not seen.
- `gate-old-stones-in.png` is nearly black: the camera seems to stand inside the ground, so the old stones were not seen.

The three bosses still open, all stood, fell and went, no blocks changed:

| Boss | Health | Gone after its fall | Hardest blow | Drops of its own |
|---|---|---|---|---|
| kobolediator | 7,923 | 60 ticks | 78.0 | none (experience only) |
| the_regalhart | 11,004 | 20 ticks | 78.0 | azalea, mushroom, moss, more |
| solscarab_maximus | 12,104 | 20 ticks | 78.0 | quartz, red sand, meat, more |

The other thirteen are as on eddiespc: `ferrous_wroughtnaut` never woke and no blow counted, `frostmaw` slept through. Blocks broken here: `posessed_paladin` 5 slabs, `ancient_remnant` 5 walls. Frame rates 111 to 119 at the picture moments, once 52 (`dracoscorpius-200`).

Seen in the pictures (`g4-paladin-regalhart.jpg`):
- **`posessed_paladin` takes the hunter's greatest health away:** 104, then 26, then **1 of 1**. It was back at 130 in the next boss's pictures.
- **`the_regalhart`:** the hunter sits on something ("Press Left Shift to Dismount", MOUNT 563, later 1,224), so this hunter may not have been able to walk.
- `entity.legendary_monsters.soul_pillar` shows as a raw name (that mod has no name for it).

All three worlds were compared before and after: unchanged.

### Run 3: the new gate, WON
World 36 "The Long Fall", rank A, HOLD, DOUBLE_ELITES. Stones after 166 ticks, entered, five waves, then Ostrand, the Architect.

- **WON after 4,668 ticks**, Lord down in 52.25 s, chest opened (scroll, netherite, tyrian steel, runes and more), "Leave the gate together?" shown.
- **Lowest 92 fps**; 103 to 119 at the picture moments of the fight.
- 65 blows taken, the heaviest 128.0; this hunter has 20 health and cannot fall in the test.
- `t3940 no blow counts on ga4_ostrand at -7 0 3, left for now`: once, while he changed to his third form; he took blows again from t3999.
- Old gate (FORGE_DEEP, rank E): 0 creatures again, and an empty corridor in the picture. Its stones are seen well this time; `gate-new-stones-in.png` is the nearly black one.
- **The end is not a crash:** at 19:30:20 the pause menu opened (it is in `guest-coralssus-360`), and at 19:30:27 the world was left and the game closed. The test does not do that, so somebody or something at this PC did. `coralssus` has no result here, and `kobolediator`, `the_regalhart` and `solscarab_maximus` did not get their turn; all four finished in run 2. The script said PASSED all the same: it does not check that all bosses were done.
- `posessed_paladin`: fell, but was still lying there when the test stopped waiting. Broke no blocks here. `ancient_remnant` broke 18 slabs and walls.

Pictures: `g4-run3-fight.jpg`, `g4-run3-end.jpg`. The run's world, log and all 76 pictures are kept on this PC in `run/logs-testpc/`.
