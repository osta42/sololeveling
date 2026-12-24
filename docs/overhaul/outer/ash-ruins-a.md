# ash-ruins-a: two watchtowers, shrine, crossroads, bridge

**State: code written and compiling, NOT finished testing.** The owner stopped all testing on 2026-12-23 while playing. One round of pictures was drawn; the fixes made after it have never been looked at, and no way up has been walked by a check. See "Still to test".

## Built
Code: `WasteMediumA` (shared sketch pad: patches of stone, drifts, dust, joining of stairs, walls and fences), `WasteWatch`, `WasteShrine`, `WasteCrossroads`, `WasteBridge`. All feet follow `ground(dx, dz)`.

| Place | What stands there | Find |
|---|---|---|
| `west-watchtower` | Dark square deepslate tower, 11 wide, up to 28 high, open at its south-west corner. Door north, a two-wide stair in seven flights to the broken top. Ruined yard wall, lean-to, cold hearth on the sheltered east | `ruin`, at the top by the east parapet |
| `east-watchtower` | Eight-sided cobble drum with a brown timber lookout. The north-west half stands with its gable; the south-east half lies beside it on its side | `cache`, inside the fallen half |
| `ash-shrine` | Free-standing pointed frame of bone-coloured stone, 17 high, on a round stepped floor. Soul flame in a bowl, soul lantern on a chain, a few pale blue candles. Half ring of grey wall to the west, broken columns to the east, open to the road | `ruin`, at the foot of the west wall behind the frame |
| `old-crossroads` | Lost road of dark stone across the living one, kerbs, drifts. Four plinths: the Waykeeper standing, one broken at the waist, one toppled across the lost road, one split and nearly buried | `cache`, in the split western plinth |
| `channel-bridge` | Three arches, two heavy piers with pointed noses and refuges, level deck 9 wide. The south side span has lost its east half; 5 blocks stay whole there. Pylons at both ends, one with a stone ring | `cache`, under the north side arch (in the north-west refuge if there is no channel) |

## Choices made for the owner
| Choice | Where to change it |
|---|---|
| The Waykeeper: hooded walker, ringed staff, arm pointing along the lost road. The same ring crowns a bridge pylon, as a shared sign of the old builders | `WasteCrossroads.figure`, `WasteBridge.ends` |
| Only the west tower climbs to its top; the east one's ladder has rotted off above the drum | `WasteWatch.stone`, `timber` |
| Towers break to the south-west and south-east, so their outlines differ | `WasteWatch.top`, the `keep` rule in `timber` |
| Shrine frame in bone block, wall behind in grey, so the frame stands out | `PALE`, `GREY` in `WasteShrine` |
| Bridge stays level, no hump | `WasteBridge.build` |

## Guard places for `ash-hostiles`
dx, dz from the site's middle. h is blocks over `y0` for the feet; "land" means `ground(dx, dz) + 1`. Read from the code, not walked.
| Place | Guards |
|---|---|
| `west-watchtower` | door (0, land, -12); yard (10, land, -3); top (2, h 22, 0) |
| `east-watchtower` | door (0, land, -10); before the wreck (4, land, 11); drum top (0, h 8, -2) |
| `ash-shrine` | way in (12, land, 0); beside the steps (0, land, 9) and (0, land, -9). Better one quiet guardian than a group |
| `old-crossroads` | lost road west (-9, land, 6); lost road east (8, land, -5); by the split plinth (-7, land, -2) |
| `channel-bridge` | deck middle (-2, deck + 1, 0); channel floor (-2, land, 0); south end (-6, land, 24). Deck is `max(ground(-6, -24), ground(-10, 24))` |

## Checked
- All of it compiles, against this branch's ground and against `ash-land`'s first version (3de1aa9).
- Round 1 pictures of every place (`docs/shots/hollow-crown/outer-lands/ash-ruins-a/round1-*.jpg`), on this branch's old ground; the bridge over a made-up channel. They show the state **before** the fixes below.
- `ash-land`'s heights at the bridge, read as numbers: floor 10 below the banks, banks level from about 20 out, so the deck's height rule fits.

## Changed after round 1, never seen
East tower: drum's stray corner blocks removed, pagoda-like roof replaced by a torn gable. Shrine: bone and grey instead of white, arch curves smoothed with stairs, whole stone under the frame's legs. Statue: broader robe and shoulders, one stone instead of patches. Lost road shows more, drifts on it smaller.

## Still to test
1. Pictures of all five over `ash-land`'s ground: views in `hollowcrown/tools/ruins-a-views.txt`, for `render-valley.sh`.
2. Ways up and chests: `hollowcrown/tools/ReachCheck.java` walks each place from its edge. It compiles but **has never run**, so its own rules need a look first. It needs the classes `render-valley.sh` leaves behind, and reads `west-watchtower,east-watchtower,...` as its first argument.
3. Bridge over the real channel: arches, rubble, chest under the north arch, deck meeting the road at both banks.
4. In the game: soul flame, candles and lantern stay lit; stairs, walls and fences join; ash layers do not drop off; the shrine's light seen from the road.

## For the lead
- Trees and boulders from the land's own planting stood inside these places in round 1 (a big boulder at the crossroads' north-east corner). `Flora` needs to keep out of `Waste.near(x, z, 2)`; that is `ash-flora`'s file.
- No change asked to any position.
