# The next 13 gates (2.79.0), on the testing PC

`NEXT-FOR-THE-TESTING-PC.md` was read. Under test: `claude/gates-next` **bc155497**. Nothing was installed and nothing was merged into `mc-1.21.1`.

| Part | Result |
|---|---|
| N0a, data kept for each fight | **done**, 5958f689: the ten maps named in the list are `StageMap`s now. Maps keyed by a player stayed |
| N0b, the trap of s3 | **done**, f2d3ef97: every delayed step and every tick of the 13 was read. Two mended: c8 shut the saloon door 116 ticks after the Lord came, even when he had fallen by then; e8's doubles could begin a blow after the Groom had fallen. By reading only: neither was seen to happen |
| N0c, boss bars | **merged**, 38c56599, compiles; check for `nameScale` added to `ClientSelfTest` (bc155497). A fallen Lord's bar is empty in the pictures (e4, c4, b7, s7: "0%") |
| N1, self-tests | **passed**: 1,036 + 1,114 + 1,092 passed, 0 failed, out of memory 0 three times |
| N2, client self-test | **passed**: 426 passed, 0 failed |
| N3, all 13 played (`-purge`) and seen (`-views`) | **passed**: 13 of 13 WON, chest with things in it, way out "home" |
| N4, hunt, hold, red | running |
| N5, the whole pack | not yet |

## N3
Three or four games ran beside each other, so the frame rates only say that nothing collapses.

| Gate | Won after (ticks) | Lord, seconds | Heaviest blow taken | Lowest fps |
|---|---|---|---|---|
| e3 | 1,818 | 36 | 12 | 115 |
| e4 | 2,398 | 34 | 26 | 117 |
| e7 | 2,047 | 28 | 12 | 117 |
| e8 | 1,807 | 28 | 12 | 117 |
| c4 | 2,178 | 35 | 12 | 113 |
| c6 | 2,097 | 27 | 11 | 117 |
| c8 | 2,608 | 35 | 12 | 115 |
| b6 | 2,647 | 31 | 25 | 116 |
| b7 | 2,978 | 42 | 47 | 116 |
| a6 | 4,278 | 41 | 12 | 117 |
| s4 | 4,557 | 42 | 29 | 113 |
| s7 | 4,377 | 48 | 13 | 117 |
| s8 | 7,207 | 43 | 20 | 117 |

Pictures: looked at as one sheet for each gate beside its concept (all of arrangement 0, a third of arrangement 1, the fight, a quarter of the ending), so small things can have been missed. Every place looks like its concept; nothing floating or cut off was seen.
- Cameras, not places: `c4-high`, `c6-high` and `s4-above` stand on the ground in the game and show only grass or paving.
- Nearly black: `s4-purge-2160` and `s8-purge-240` (the test hunter's head is inside a block) and `s4-purge-4080` (inside the Lord). `s8-purge-1920`: the hunter is below the islands. The test puts its hunter beside its target by itself, which probably explains it; whether a player can get into those spots was not tried.
- "No blow counts, left for now" twice, for a moment: `ge7_crosshatch` (e7, t531) and `gb7_croupier` at 0 13 -36 (b7, t2484). Both gates were won after it.
