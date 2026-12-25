# T19, the fog wall under Bliss (2026-12-24)

Commit 7e4657f, Hollow Crown 0.19.2 (0.19.1's fog, only the flowers changed since), Solo Leveling 2.68.1, whole pack (Silent Gear Expansion still 2.5.3). Run on DESKTOP-9HF0M4U, 21:19:34 to 21:27:36, exit 0. 34 pictures, 1600x900, all looked at beside T8's.

## In short
**Bliss is far better, but two things are left: speckled edges while the wall opens, and a ragged top by day.** Unbound looks as in T8. No line with `fog_share` or `fog_wall` in the log, and no shader error found.

## Bliss
| Wanted | Result |
|---|---|
| No straight side | **Yes**, gone everywhere, also in `out-150`, `dusk` and `ash-150` |
| No holes with hard edges | **Yes** |
| No jump between `open-1`, `-3` and `-5` | **Yes**: closed, a thin slit, a wide gap, nearly gone |
| About as wide as under Unbound | **Yes** or a little wider; T8's narrow tower in `out-150` is gone |
| Tree and clouds hidden behind it | **Yes** where the wall is solid |
| No jagged cut-out top | **Partly.** Against bright clouds the top still has a clear, ragged outline (`out-150`, `out-along`, `open-1` to `open-5`). At dusk it is soft |
| No grain | **No.** See below |

**Grain, enlarged:**
- `open-3`: the slit is a white line with an edge of single dots.
- `open-5` and `open-7`: both lips of the gap break up into speckles.
- `out-150`: a fine dot pattern at the wall's far ends.

This agrees with what eddiespc wrote in `fog-wall.md`. Whether it shimmers in motion cannot be told from still pictures.

![Enlarged](2026-12-24-t19-fog-wall-bliss-0.19.2/enlarged.jpg)

T8 left, now right:

![Opening](2026-12-24-t19-fog-wall-bliss-0.19.2/bliss-3.jpg)
![From outside](2026-12-24-t19-fog-wall-bliss-0.19.2/bliss-1.jpg)
![Dusk, night, ash side](2026-12-24-t19-fog-wall-bliss-0.19.2/bliss-2.jpg)

## Cost
Average of the 16 steps outside the wall (`within` left out):

| | Processor ms, T8 → now | Card ms, T8 → now | fps, T8 → now |
|---|---|---|---|
| **Bliss** | 2.92 → 3.09 | **0.44 → 2.03** | 115 → 110 |
| Unbound | 2.94 → 2.87 | 0.77 → 0.76 | 110 → 109 |

The card's work for the wall is 4 to 5 times as much under Bliss, at most 2.66 ms (`above`). The fps fell by about 5.

## Also
- The blocky white puffs from T8 are still there in some pictures, with both packs.
- "Can't keep up" came once, 3.4 s behind, at 21:21:08.
