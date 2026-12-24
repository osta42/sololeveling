# ash-bastion: the fallen bastion

Site `fallen-bastion`, x -236, z 2176, yard at y 88 (`p.y0`). Code: `WasteBastion.java` only. Offsets below are x, h, z from the site's middle; h 0 is the paving, one stands at h 1. East is +x (the road), west is -x (the siege).

**State: round two is not tested.** The owner stopped all testing on 2026-12-23. Round one was drawn from nine places and walked by a checker. Round two (below) has only been compiled. The pictures `round1-*.jpg` show round one.

## What was built
- A five-pointed star about 92 across: walls 5 thick, 12 high, sloped foot, buttresses, a walk with parapet, arched niches with slits. A stair up the inside of the north wall and one up the south wall.
- The gate, east: two round towers 27 high with finned crowns to 33, a lookout with a dark spire to 43, a raised portcullis, a winch chamber over the way. The south tower holds a winding stair to the crown.
- The keep, middle: 19 by 21, 24 high, corner turrets 27. Its west side is gone, so three floors and their beams stand open. One stair runs from the cellar to the top floor.
- Under it, a pillared cellar, open where the hall floor fell in, and a strongroom to the west (floor at y 81).
- The siege came from the west: two breaches, the west bastion beaten down and half buried, two more slumped on their west shoulders, rubble fans, stone shot, a burnt siege tower, a ram, timber shields.
- In the yard: footings of barracks (south) and stables (north), a choked well, open ground for a fight between gate and keep.
- Ways in: gate, south-west breach, north-west breach over the rubble, a postern in the north wall.

## Chests
| Table | Where | Way |
|---|---|---|
| `ruin` | 30, 17, -11: north gate tower | south tower's stair, winch chamber |
| `ruin` | 32, 1, 24: room in the south-east bastion | from the yard |
| `vault` | -18, -6, -2: strongroom, y 82 | keep stair to the cellar, or down through the hole |

## Where guardians could stand (for `ash-hostiles`)
World x, z = site + offset. Take the height from the built floor; h is the bare floor and ash may lie on it.
| Place | x, h, z |
|---|---|
| Elite, open yard before the keep | 14, 1, 2 |
| Inside the gate | 21, 1, 0 |
| Keep hall | -2, 1, 2 |
| Keep first floor, looking out of the breach | -2, 8, 2 |
| Vault guard, cellar | -5, -6, -2 |
| Winch chamber | 28, 17, 0 |
| Crown of the south gate tower | 27, 28, 9 |
| South-east bastion's room | 35, 1, 26 |

These were chosen from the plan and not each tried with a body.

## Choices made for the owner, and where to change them
| Choice | In the code |
|---|---|
| Siege from the west, gate whole to the east | `BREACHES`, `FANS`, `limit` |
| Wall, gate and crown heights | `WALK`, `GATE_TOP`, `tower` |
| How far the keep is open | `keepLimit` |
| Stone: dark footings, tuff, grey brick; gate dark at foot and crown | `stone`, `gateStone` |
| Charred timber is basalt | `huts`, `siege`, `keep` |
| How deep the ash lies | `drift` |
| One soul lantern in the strongroom, the only light | `cellar` |

## Checked, round one
By `BastionCheck.java` (jump one block, drop four) from four starts outside, at x, z = 49, 0; -49, 20; -49, -20; 8, -49: all three chests, both gate towers, winch chamber, crown, hall, cellar, keep floors one and two and both bastion rooms were reached. No piece floating, no powder without support. Built in about 0.4 s, once per game. The keep's top floor (h 21) was not reached at the one spot tried.

## Changed since, not tested
- Darker stone, basalt for charred timber, corner stones and great windows on the keep.
- Drifts blend into the land's loose ash, lie lower in the yard and keep clear of the way from gate to keep.
- Ash no longer fills the gate towers' ground rooms or the postern (found by reading the code).

## To do when testing is allowed again
1. Draw the views again and replace the pictures; at least one more round of looking.
2. Run the walk check again on round two, with the guardians' places and the keep's top floor.
3. See it once in the game: portcullis, ladder, slabs of the winding stair, frame rate.

**How to start it**, from anywhere in the repository (Git Bash on Windows, JDK 21, Gradle's downloads already on the PC):
`bash hollowcrown/tools/bastion-check.sh` draws all views and walks the place; `bash hollowcrown/tools/bastion-check.sh none` only walks. Pictures and `walk.txt` go to `hollowcrown/build/bastion`.
- Camera views: `hollowcrown/tools/bastion-views.txt`. The walk: `hollowcrown/tools/BastionCheck.java`.
- Good is: every name `yes` from all four starts, `floating 0`, `unsupported falling blocks 0`. The `spot` lines are the guardians' places: a `feet` value near their h is good, about -89 means no room (spots under ash can show this too; look one block higher).
- The script itself has not been run. Its checker is round one's, with the class renamed and the spot for the keep's top floor moved to the head of the stair.

## For the lead
- Trees stood on the rubble in round one, because `Flora` on `outer-lands` does not keep clear of places. `ash-flora`'s branch does (`Waste.near`), so this should go with its merge. Check it.
- The build takes its level from the ground at the middle. If `ash-land` changes the relief here, look at the foot of the walls and the paving outside the gate.
