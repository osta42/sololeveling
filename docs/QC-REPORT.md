# Quality check report (Fable, started 2026-12-21)

The full check asked for in `docs/FABLE-QC-PROMPT.md`. One line per finding. Severity: **crash**, **broken**, **ugly**,
**inconsistent**, **balance**, **nit**. "Fixed" means seen working after the fix; "changed, not yet seen" means the
change is in but its picture or test is still owed. Work is on branch `fable-qc`.

## Order of work (worst risk first)
1. Baseline: both self-tests, so later failures are mine.
2. **G** the owner's real play log, **F** quest book ids, **H** words: read-only audits, cheap and likely to hold real faults.
3. **A** every System screen (client self-test pictures at scale 2 and 3, then scale 4 and 2560x1440).
4. **B / C** Hollow Crown, the 28 camps, the Spire and gates: fresh pictures, since many in `docs/shots` are old.
5. **D / E** combat feel, graded gear in the balance run, Silent Gear Expansion, Saint's Dragons, Arcane Glow.
6. **J** performance: baseline, profile, one-at-a-time costs, then a target by quiz.
7. **I** docs brought in line; summary for the owner.

## What changed since the prompt was written
- The owner has now played (first play 2026-12-21, about 12:20 to 12:40). Jacaranda and Spatial GUI were removed at
  12:44 on the owner's word, so the Jacaranda items in the prompt (section 6, J3) no longer apply.
- Solo Leveling 2.34.0 and Silent Gear Expansion 2.5.2 were installed at 14:30.

## Baseline
| Check | Result |
|---|---|
| `runSelftestServer` on `mc-1.21.1` at 3a958fd (2.34.0) | 633 passed, 0 failed |
| `runSelftestClient -PwithTooltips -PwithJei -PwithPuffish` | (running) |
| PC | RTX 3060, i5-11400F (6 cores, 12 threads), 32 GB, 1920x1080 |

## Findings

### A. System UI
| # | Severity | Where | What | State |
|---|---|---|---|---|
| A1 | broken | `resourcepacks/names/assets/legendarytooltips/frame_definitions.json` | Grade-coloured tooltip frames never show (CHECKLIST A4). Cause found: the `[S] ` tag is written into tooltip line 0 by Silent Gear Expansion's tooltip event. Iceberg's `%` selector reads the item's real name (no tag) and its `^` selector skips line 0, so neither can ever see the tag. The grade line that follows (`Grade S` on materials, `System tier S` on gear) is in the text `^` does read. | Selectors changed to `^Grade X` and `^System tier X`. **Changed, not yet seen**: needs the whole-pack run. |

### B. Hollow Crown, built world
| # | Severity | Where | What | State |
|---|---|---|---|---|
| B1 | nit | `docs/shots/hollow-crown/hc-camps-pass-mouth.jpg` | The view sits inside a tree's leaves; the camp can't be judged from it. | Retake from a clear spot. |
| B2 | nit | `docs/shots/hollow-crown/hc-far-*`, `hc-mtn-*`, `hc-valley-*`, `hc-great-lake`, `hc-river`, `falls-*` | These pictures are from before the foliage and environment work (bare grey ranges, one tree kind). `hc-valley-from-south.png` is taken above the clouds. They no longer show what is built. | Retake all in the current build. |
| B3 | ugly | Greywaste, every waste and edge camp picture | The rolling added on 2026-12-21 is built from one-block steps, each traced by a line of darker blocks, so from any height the plain reads as a contour map; the camp rises are stacked plates. It is no longer a table, but it does not yet read as ash dunes. | Owner's call (art direction): quiz with pictures once fresh ones are taken. |
| B4 | ugly | Range seen from the Greywaste (`hc-camps-ember-edge`, `-ember-waste`, `-frost-waste`) | From the waste the range's outer face is a sheer flat-topped wall with vertical streaks. May be partly the render distance cutting the peaks. | Check in fresh pictures at a longer view distance before judging. |
| B5 | nit | Palace-gate camps (`hc-camps-*-gate`) | Path patches around the gate camps are scattered specks that don't form a road. | Look closer in a fresh picture. |

### C to J
(to come)

## Waiting on the owner
(none yet)
