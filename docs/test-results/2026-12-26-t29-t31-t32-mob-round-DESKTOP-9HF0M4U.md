# T29, T31, T32 on 2.76.0: floor 14 crashes the game (interim, still running)

**The testing PC is on and is running T29, T31 and T32 now; no need to do them again on eddiespc.** They began at 00:42, before the queue moved them. Commit e4720df, Solo Leveling 2.76.0, Hollow Crown 0.19.3. The whole pack copy has Silent Gear Expansion **2.6.1**, not 2.7.0 (its download has no yes from the owner yet). This is not the merged version.

## Must be mended: floor 14, the server crashes
19 seconds into the fight. `ArrayIndexOutOfBoundsException: Index -1 out of bounds for length 6` at `Floor14Fight.until(Floor14Fight.java:263)`, from `Pall.fire` (`Floor14Mobs.java:1041`), from `Pall.strike` (1117).

`Pall.fire` passes `laneAt(z)` straight to `until`. `laneAt` gives -1 for ground that is no lane, and `until` reads `this.at[-1]`. So a Pall that holds a hunter between the lanes takes the world down. `alive(int)` just above has the check that `until` lacks. The report's top is in `floor14-crash.txt`.

## So far
| Test | Result |
|---|---|
| T29 server | **819 passed, 0 failed** |
| T29 client | **338 passed, 0 failed** |
| T32 lift | PASSED, 0 failures |
| T32 deep | PASSED, 0 failures. Floor 10 (149,262 health) took 49 s, floor 20 (159,924) 94 s |
| T32 the Citadel's six | PASSED, 0 failures |
| "The move of ... failed" | 0 in all three |
| T31 won | 11, 12, 13, 15, 16, 17 |
| T31 crashed | **14** |
| T31 still running | 18, 19, then the pictures of the moves of 11 to 19 |

The pictures are not all looked at yet; this page will be completed.