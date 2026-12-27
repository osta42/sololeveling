# Story, piece 1: the reading machine

**PC:** eddiespc, light test client and server (not the whole pack). **Branch:** `claude/story`, commit 8759f94c. **Versions:** Solo Leveling 2.81.0, Hollow Crown 0.19.4. Nothing installed, nothing merged. No spoilers in here.

**PASSED**, after two faults were mended.

| Test | Result |
|---|---|
| Server self-test (`-Pgates=none`: the 48 gates left out, nothing in them changed) | 1074 passed, 0 failed |
| Client self-test | 425 passed, 0 failed |
| Reading pictures (`runLoreShotsClient`) | 8 passed, 0 failed |
| All 121 texts fit their pages in three letter sizes, at 1600x900 and 854x480 | yes, at most 7 and 10 pages |

Looked at: pages in three sizes and on plain paper, a sign, a thing, Records empty, half and full, questions, envelope and notes, each in a big and a small window.

**Mended after looking:** names of sets were cut off in the Records index; in the smallest window the last line of Records lay below the screen. The first run's one failure was in the test itself (a floor won earlier in the same test had already given its page).

**Not tested:** two real players on one server (the two hunters of the self-test are made by the test), the whole pack with its shaders and fonts.

Pictures (a test text, not one of the story): `2026-12-27-story-1-reading-machine/`.
