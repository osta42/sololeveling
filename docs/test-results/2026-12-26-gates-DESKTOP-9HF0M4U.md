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

## G4
Running.
