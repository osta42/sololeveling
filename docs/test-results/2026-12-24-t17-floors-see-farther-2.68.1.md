# T17, floors 2, 12, 13 and 19 see farther by themselves (2026-12-24)

Commit 7e4657f, Solo Leveling 2.68.1, Hollow Crown 0.19.2, whole pack (Silent Gear Expansion still 2.5.3). Run on DESKTOP-9HF0M4U, 21:15:05 to 21:19:33, exit 0: `qc-trial.sh hollowcrown/tools/qc/farsight2.txt "$P"`. Every RESULT line says 1920x1080. All 14 pictures looked at.

**Works. The gaps T10 found on all four floors are closed.**

| Floor | Entering | Leaving | Far end | fps | 1% low | Worst frame |
|---|---|---|---|---|---|---|
| 2 | 12, from 8 | 8, from 12 | whole, the wall of lights is there | 109 | 57 | 25 ms |
| 12 | 10, from 8 | 8, from 10 | whole, no sky beside the fall | 117 | 52 | 55 ms (1 of 933 over 50) |
| 13 | 10, from 8 | 8, from 10 | whole, both ribs and the back | 118 | 73 | 20 ms |
| 19 | 12, from 8 | see below | whole, sign and spires | 115 | 73 | 22 ms |

- **A setting of 16 stays 16:** `f19-rd16` ran at 16, with 114 fps. The setting then went back to 8 while still on the floor, so the log shows 12 and then 8 in the same second as leaving.
- **The setting is 8 afterwards:** every other RESULT line says "rd 8". The copy's `options.txt` says 24 before and after, because the test sets 8 inside the game only.
- **Speed against T10 at 8 chunks:** floor 2 has 109 instead of 118, floor 19 115 instead of 118, floors 12 and 13 the same within 1. One run each, on different versions, with a cap of 120.
- The moment of arrival itself is not measured (the first measuring starts 10 s later).

Left: T10 at 8 chunks. Middle: T10 at 12. Right: now, with the setting at 8.

![The four far ends](2026-12-24-t17-floors-see-farther-2.68.1/compare.jpg)
