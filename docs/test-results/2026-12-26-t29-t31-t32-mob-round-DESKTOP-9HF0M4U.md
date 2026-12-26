# T29, T31, T32 on 2.76.0: NOT PASSED, floor 14 crashes the game

Testing PC, finished 01:32. Commit e4720df, Solo Leveling 2.76.0, Hollow Crown 0.19.3. The whole pack copy has Silent Gear Expansion **2.6.1**, not 2.7.0 (no yes from the owner for that download yet). This is **not** the merged version, so T32 there is still to do.

## Must be mended: floor 14, the server crashes, 2 runs of 2
`ArrayIndexOutOfBoundsException: Index -1 out of bounds for length 6` at `Floor14Fight.until(Floor14Fight.java:263)`, from `Pall.fire` (`Floor14Mobs.java:1041`), by two ways:

1. `Pall.strike` (1117): it holds a hunter. In the fight, about 19 s in. `floor14-crash.txt`
2. `Pall.quiet` (1045), from `Pall.fight` (1007), `FloorMob.idle`: it only chooses its next move. In the picture run. `floor14-crash-2.txt`

`fire` passes `laneAt(z)` straight to `until`. `laneAt` gives -1 for ground that is no lane, and `until` reads `this.at[-1]`. An awake Pall and a hunter between the lanes are enough, so a real player will likely meet it. `alive(int)` has the check that `until` lacks. After the mend floor 14 needs its fight and its pictures again.

## Results
| Test | Result |
|---|---|
| T29 server | **819 passed, 0 failed** |
| T29 client | **338 passed, 0 failed** |
| T32 lift, deep, the Citadel's six | PASSED, 0 failures, all three |
| T32 floor 10, floor 20 | 149,262 health in 49 s; 159,924 in 94 s |
| "The move of ... failed" | 0 in every run |

T32: what each blow costs a hunter was **not** measured; the trial's hunter cannot be hurt. "Can't keep up" came once in lift (2.1 s) and once in deep (2.5 s).

## T31: each floor fought twice
The hunter is healed every tick and is moved to its foe, so this shows the fights end, not how hard they are.

| Floor | Fight run | Picture run |
|---|---|---|
| 11 | WON 106 s, 70 taken, heaviest 310 | WON 107 s, 42 taken, heaviest 285 |
| 12 | WON 205 s, 31 taken, heaviest 299 | WON 205 s, 19 taken, heaviest 325 |
| 13 | WON 97 s, 35 taken, heaviest 330 | WON 90 s, 25 taken, heaviest 341 |
| 14 | **crashed** | **crashed** |
| 15 | WON 77 s, 14 taken, heaviest 286 | WON 77 s, 7 taken, heaviest 286 |
| 16 | WON 111 s, 19 taken, heaviest 419 | WON 118 s, 9 taken, heaviest 419 |
| 17 | WON 91 s, 29 taken, heaviest 198 | WON 92 s, 29 taken, heaviest 198 |
| 18 | WON 152 s, 8 taken, heaviest 456 | WON 152 s, 9 taken, heaviest 456 |
| 19 | WON 116 s, 22 taken, heaviest 286 | WON 119 s, 16 taken, heaviest 337 |

## To look at: long waits with nobody awake
In the fight runs creatures were left and none could be fought for:

| Floor | Wait | Then came |
|---|---|---|
| 12 | 45 s and 48 s | the Pendant, the Tender |
| 16 | 35 s | the Refused |
| 18 | **79 s** | the Night Watch |
| 19 | 38 s | the Shade |

The pages of 16 and 18 say the nearest group comes after 25 s. Part of each wait may be the floor's moment, or the trial's hunter not going where the next group wakes. Is 79 s on floor 18 meant?

## Pictures
All looked at, as contact sheets (400 px a picture), not each at full size. No missing texture, no broken body seen. Not to be judged from these:

- Another creature stands in the shot: 11 (fanwing), 13 (Hewer, Hauler and Gnawer together), 15 (tapped, beater), 16 (dross, mould), 18 (vane, and the Night Watch behind a Gable). ca1f76c came after this build and is meant for that, so these need new pictures.
- No creature to be seen: 12 `drop`, `eight`, `hangs`, `swims`; 17 `cadet_descend`.
- 14: the camera stands close to a wall; the set is cut short by the crash.
- Near black or grey fight pictures (13, 15, 19): the trial's hunter was put inside a wall.

The sheets are in the folder of the same name.