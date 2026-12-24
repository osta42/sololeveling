# Fog wall, from outside, and its opening (session `fog-wall`)

**Status, 2026-12-23: built and compiled; NOT yet run in the game.** The test games were on hold (the owner was playing). Everything seen
so far is from the off-screen preview, which uses the real geometry and shader over a bare ground and sky.
`FogWall.java` (the rules) is untouched.

## What was built
- `client/FogSheets.java` (new): shape, colours and timing, with no game classes. `client/FogRender.java`: draws it. `fog_wall.fsh`: the look.
- Five layers, each with its own height, density, opacity, billow size, drift, upward stream, ash, lightning and three colours: low ash
  mist, buttressed face, dark heart, torn storm cloud, high violet veil. Dark foot, torn skyline, folds and hollows in the face.
- Ash haze in the air and sky on the wall's side, so its ends have something to dissolve into. A few ash particles near the face.
- Blue: a slow breath in the hollows, stronger at night; silent flashes deep inside.
- Opening, nine seconds: 0-3 a blue ripple runs out from the hunter; from 1.1 the layers part one after another, nearest first; the middle
  turns translucent (1.6-5) and draws back (from 2.8); the curtains leave the edge of sight at 7-8.5; the last shreds wear away.
- The opening waits until the hunter is under open sky, within 170 blocks (or 80% of the render distance) and facing the wall, or within
  48 blocks, or in the fog. It is noted as seen when it ends: in the world's folder (`hollow_crown_fog_seen.txt`), for servers in `config/`.
  Taking the fog back by command clears the note.

## Three ways of drawing
Read from Iris 1.8.14's code: with a shader pack on, Iris skips every core shader it does not know. **The old wall was therefore not drawn
at all under a pack.** Complementary also does not blend the colour of single points, so fades must lie in the picture.
| When | How |
|---|---|
| No pack | sheets with our shader |
| Pack on | our shader paints the sheets into a picture before the world is drawn; they are then drawn as particles wearing it |
| Our shader missing | the same sheets with a still picture; `-Dhollowcrown.fog.plain=true` forces this |

## Choices made for the owner
| Choice | Where to change it |
|---|---|
| The wall still shows only while its nearest point is within render distance. Its two **ends** now run on in perspective to 2.4 render distances before the haze has them (drawn no farther off than the land). Cut at the land's edge, the stretch read as a hill or a pillar | `FogSheets.BEYOND`; 1.0 is the strict reading |
| Dark slate storm instead of pale cloud | `FogSheets.LAYERS` |
| Hunters whose fog had lifted before this version see the opening once | `FogRender.onTick` |
| The air outside turns ashy from 420 blocks | `FogSheets.gloom`, `AIR` |

## Checked
- Compiles (plain `javac`, whole mod). Preview: all views and the opening, and all three ways of drawing agree.
- Pictures: `docs/shots/hollow-crown/outer-lands/fog-wall/preview-*.jpg`. More: `bash hollowcrown/tools/fog-preview.sh` (seconds, no game).

## Checked in the game (2026-12-24)
With no pack and with Complementary Reimagined: looks, the opening at 1 to 9 seconds, thrown back without harm, the opening held while far off or looking away, walking in and through, still open after death, shut again when restored, seen from 400 blocks. The ground mist's hard steps outside are gone (its height is averaged, and it fades where seen edge-on). Known look: with a pack on, big clouds cut in front of the wall's top. Seen with Complementary Unbound, 50 blocks off by day: trees behind the wall show through it faintly; without a pack they do not. Left as it is for now (owner to say); to close it, make the painted sheets denser in `FogRender.onFrame`.

## Still to do, in the game
1. `_JAVA_OPTIONS="-Dhollowcrown.fogshots.sets=looks,opening,rules,system,far" bash hollowcrown/tools/test-game.sh :hollowcrown:runFogShotsClient`:
   pictures, the rules, the held opening, dying and rejoining, milliseconds a frame. The same with `sets=looks` on commit f847e30 with this
   `FogShots` for the numbers before.
2. The pack, with `_JAVA_OPTIONS="-Dhollowcrown.shots=false -Dhollowcrown.fogshots=true -Dhollowcrown.fogshots.sets=looks,opening
   -Dhollowcrown.fogshots.packs=ComplementaryReimagined_r5.10.1.zip;ComplementaryUnbound_r5.10.1.zip"` and `:hollowcrown:runPackShotsClient`.
   It puts the pack's own shader setting back at the end.

## For the lead
- After the merge with `ash-weather`: in a storm the wall could be swallowed sooner by using `min(render distance, WasteAir.sight())` in `FogRender.view`.
- `FogInside.draw` and `sight` are still called as before, every frame the wall stands.
