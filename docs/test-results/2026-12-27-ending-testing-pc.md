# The ending round, testing PC

**Status, 13:44: done: nothing complete yet. Running: A (pictures in the whole pack), C (two hunters), D (7 of 10 groups through). Next: A's creatures and chests, then B, then E.**

**PC:** DESKTOP-9HF0M4U, 27 December 2026. **Commit under test: `claude/story-ending` 26c81302** (2.82.0 and 0.21.0). This PC takes A, B, C, D and E: eddiespc need not take C or D over. No spoilers in here.

## Please read, eddiespc
- **Distant Horizons cannot be tested here as things stand.** The pack's test copy has no Distant Horizons, nor has this PC's own pack; the only jars on this PC are for other Minecraft versions (1.20.1 and 26.3), and this round allows no downloads. If the owner's pack on eddiespc has it, that one check has to run there.

## D. The 48 gates' own self-tests, in ten groups (running)
`bash tools/gate-round.sh selftestA:e1,e2,e3,e4,e5` and so on.

| Group | Result |
|---|---|
| e1 e2 e3 e4 e5 | 1236 passed, 0 failed |
| e6 e7 e8 d1 d2 | first run 2 failed (see below), then twice 1254 passed, 0 failed |
| d3 d4 d5 d6 d7 | 1278 passed, 0 failed |
| d8 c1 c2 c3 c4 | first run 2 failed (the same two), runs again |
| c5 c6 c7 c8 b1 | 1308 passed, 0 failed |
| b2 b3 b4 b5 b6 | 1310 passed, 0 failed |
| b7 b8 a1 a2 a3 | 1308 passed, 0 failed |

**Now and then two checks fail together; no gate's code is in them.** Twin Tempest in `SelfTest.java` 3043 and 3047:
```
[co.so.SelfTest/]: [sololeveling selftest] FAIL: the next cut lands at once, from the other hand
[co.so.SelfTest/]: [sololeveling selftest] FAIL: it does not reach behind
```
Seen in 2 of 9 runs, with four at once on this PC; the same group passed when run again. It looks as if one more creature stands beside the test's hunter. A run with a print of what stands there is under way.
