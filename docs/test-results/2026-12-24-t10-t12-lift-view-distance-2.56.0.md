# T10 and T12, how far one sees on the lift's floors (2026-12-24)

Commit 479b3fe, Solo Leveling 2.56.0, Hollow Crown 0.17.1, whole pack. Run on DESKTOP-9HF0M4U: T10 18:04:49 to 18:14:02, T12 18:14:04 to 18:18:36, both exit 0. Every RESULT line says 1920x1080. All 77 pictures looked at; the far ends enlarged and brightened.

## In short
- **T10: 8 chunks is too little for floors 2, 12, 13 and 19. Floors 12 and 13 are whole from 10; floors 2 and 19 only at 12.** Floors 1, 3, 4, 5, 6, 7 and 9 look the same at 8, 10 and 12.
- **T12: works.** Floors 11 and 15 go to 10 by themselves and back to 8 on leaving; floor 14 stays at 8; a setting of 12 stays 12.
- More distance cost no measurable fps on T10's floors: 115 to 118 at 8, 10 and 12 alike. The cap is 120, so a cost hidden below the cap would not show.

## T10, floor by floor
Seen from the lift, looking down the floor.

| Floor | 8 chunks | 10 chunks | 12 chunks |
|---|---|---|---|
| 1, 3, 4, 5, 6, 7, 9 | same as at 12 | same as at 12 | nothing missing seen |
| **2** | **end wall missing, a large patch of sky and clouds in its place** | **still missing, a smaller round patch of sky** | whole: the wall of small lights is there |
| **12** | **patches of cloudy sky on both sides of the frozen fall and farther left; the fall's lower part thin** | whole | whole |
| **13** | **through the skull: the left rib and the back missing, sky instead** | whole | whole |
| **19** | the lit sign left of the carpet missing | sign there; two faint spires beside the middle lamp still missing | sign and spires there |

On floor 19 two gold lines across the carpet are also only in the picture at 12. Whether they belong to the building or to something moving is not known.

Floors 2, 12, 13 and 19 are therefore candidates for the same treatment as 11 and 15: 10 is enough for 12 and 13, but not for 2 and 19.

![What is missing, enlarged and brightened](2026-12-24-t10-t12-lift-view-distance-2.56.0/missing.jpg)

### Void: `f10-nave` and `f20-nave`
Both pictures show the inside of stone in the overworld, at 12334, 101, -8571, so **their fps (102 and 116) say nothing about the naves**. The step is `cmd:tp @s ~ ~ ~-24 180 -8`. `QcTrial.java:246` runs commands from the server's own position with the hunter only set as the entity, so `~ ~ ~` counts from the overworld's spawn, not from the hunter. `f10-in` and `f20-in`, taken from the lift, are good (118 fps each).

## T12, floors 11 and 15
| Time | What | View distance in the log |
|---|---|---|
| | floor 14, in and out | no change |
| 18:16:26 | into floor 11 | 10, from 8 |
| 18:17:01 | out | 8, from 10 |
| 18:17:12 | into floor 15 | 10, from 8 |
| 18:17:47 | out | 8, from 10 |
| 18:17:57 | into floor 11 again | 10, from 8 |
| 18:18:08 | setting put to 12 | 12, from 10 |
| 18:18:22 | setting put back to 8 while leaving | 10, then 8 |

- **Pictures:** floor 11 looks the same at its own 10 as at 12. From the lift the ceiling hides the top of its dome, so that was judged in `f11-far`, taken near the dome: whole, no sky. Floor 15's far end is whole, no sky; there is no picture at 12 to compare it with.
- **fps:** `f11-own` **118** (1% low 68, worst frame 28 ms), `f15-own` **81** (1% low 44, worst 33 ms). Floor 15 is slower in all three of its pictures (79 to 83). This run has no picture of it at 8 chunks, so whether the 10 chunks cause that is not known.
- **Hitch on arrival:** none measured, but the measuring starts 10 s after arrival (worst frame then 12 ms on floor 11, 15 ms on floor 15). **The moment of arrival itself is not covered** and needs someone playing. The only frame over 50 ms on a floor was one of 61 ms in `f11-far`.
- **The setting:** the RESULT lines say "rd 8" throughout, and "rd 12" for `f11-rd12`, where the test sets 12.
- **`renderDistance` in the copy's `options.txt` is 24, not 8.** It was 24 before the run too: the test sets 8 inside the game. The mod did not write its 10 into the file, but the wanted "8 afterwards" could not be shown this way.

![Floors 11 and 15](2026-12-24-t10-t12-lift-view-distance-2.56.0/farsight.jpg)

## T10's floors as the player sees them
Columns: 8, 10, 12 chunks.

![Floors 1 to 4](2026-12-24-t10-t12-lift-view-distance-2.56.0/floors-1.jpg)
![Floors 5, 6, 7, 9](2026-12-24-t10-t12-lift-view-distance-2.56.0/floors-2.jpg)
![Floors 12, 13, 19](2026-12-24-t10-t12-lift-view-distance-2.56.0/floors-3.jpg)

## Numbers
| Step | fps | 1% low | Worst frame, ms | Frames over 50 ms | Real view distance |
|---|---|---|---|---|---|
| f01-rd8 / 10 / 12 | 115 / 117 / 118 | 73 / 65 / 74 | 14 / 20 / 14 | 0 | 8 / 10 / 12 |
| f02-rd8 / 10 / 12 | 118 / 116 / 117 | 72 / 79 / 81 | 16 / 13 / 13 | 0 | 8 / 10 / 12 |
| f03-rd8 / 10 / 12 | 115 / 116 / 115 | 60 / 81 / 62 | 25 / 12 / 22 | 0 | 8 / 10 / 12 |
| f04-rd8 / 10 / 12 | 118 / 117 / 118 | 58 / 68 / 80 | 26 / 16 / 13 | 0 | 8 / 10 / 12 |
| f05-rd8 / 10 / 12 | 118 / 118 / 118 | 80 / 74 / 61 | 13 / 15 / 24 | 0 | 8 / 10 / 12 |
| f06-rd8 / 10 / 12 | 118 / 118 / 118 | 63 / 80 / 84 | 23 / 13 / 12 | 0 | 8 / 10 / 12 |
| f07-rd8 / 10 / 12 | 118 / 118 / 118 | 77 / 79 / 63 | 13 / 13 / 21 | 0 | 8 / 10 / 12 |
| f09-rd8 / 10 / 12 | 118 / 118 / 118 | 81 / 67 / 83 | 13 / 19 / 12 | 0 | 8 / 10 / 12 |
| f12-rd8 / 10 / 12 | 118 / 118 / 118 | 78 / 80 / 83 | 13 / 13 / 12 | 0 | 8 / 10 / 12 |
| f13-rd8 / 10 / 12 | 118 / 118 / 118 | 87 / 60 / 82 | 12 / 24 / 12 | 0 | 8 / 10 / 12 |
| f19-rd8 / 10 / 12 | 118 / 117 / 117 | 85 / 77 / 84 | 12 / 16 / 12 | 0 | 8 / 10 / 12 |
| f14-own | 111 | 52 | 27 | 0 of 884 | 8 |
| f11-in | 119 | 81 | 12 | 0 of 117 | 10 |
| f11-own | 118 | 68 | 28 | 0 of 943 | 10 |
| f11-far | 117 | 51 | 61 | 1 of 934 | 10 |
| f11-rd12 | 118 | 63 | 30 | 0 of 939 | 12 |
| f15-in | 83 | 65 | 15 | 0 of 82 | 10 |
| f15-own | 81 | 44 | 33 | 0 of 650 | 10 |
| f15-far | 79 | 56 | 21 | 0 of 628 | 10 |
