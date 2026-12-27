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
`bash hollowcrown/tools/test-game.sh runSelftestClient -PwithTooltips -PwithJei -PwithPuffish`, 18:40 to 18:42: **425 passed, 0 failed**. No FAIL line and no error line. (423 were expected from 2.77.1.) Its 89 pictures: see the end of this part once looked at.

## G3, G4
Not done yet.
