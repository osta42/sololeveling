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
With no pack and with Complementary Reimagined: looks, the opening at 1 to 9 seconds, thrown back without harm, the opening held while far off or looking away, walking in and through, still open after death, shut again when restored, seen from 400 blocks. The ground mist's hard steps outside are gone (its height is averaged, and it fades where seen edge-on). Known look: with a pack on, big clouds cut in front of the wall's top. Seen with Complementary Unbound, 50 blocks off by day: trees behind the wall show through it faintly; without a pack they do not. The owner on 2026-12-24: "Hide them"; see the next section.

## Trees behind the wall under shader packs (owner, 2026-12-24: "Hide them")
**Built and compiled as Hollow Crown 0.17.1; not yet seen in the game** (test T8 in `docs/TEST-QUEUE.md`).
- **Cause, read from the code of the packs and of the wall:** not a thin wall. The painted dark heart is already fully solid at that distance. Complementary adds its light shafts after everything is drawn, by the depth picture, and the wall never wrote itself into that picture. So the shafts were cut off at the trees behind and drew their outlines on top of the wall. Unbound and Reimagined share this code and differ only in their settings. Bliss also works its fog out by depth.
- **The fix (`FogRender.heart`, end of `FogRender.wear`):** the dark heart is drawn once more, into the depth alone, where it is at least half solid; under its torn top its small holes count as closed. Its colours are untouched. Without a pack nothing changes: that way always wrote the depth.
- **Opening:** the limit rises from half to nine tenths solid in the first 1.2 seconds, so whatever turns see-through no longer counts and the land behind comes into view as before.
- **Within 12 blocks of the wall** the land's own depth is kept for the storm inside, as without a pack. Where that copy fails, the wall stays out of the depth there.
- `-Dhollowcrown.fog.nodepth=true` gives the old way, for pictures and frame times before and after.
- Can change with it, to look for in the test: rain, clouds and far fog now stop at the wall, no longer behind it.

## Straight sides and holes under Bliss (T8, 2026-12-24)
**Built as Hollow Crown 0.19.1; seen in the preview, not yet in the game** (test T19).
- **Cause, read from the code of Iris and Bliss 2.1.2:** Iris drops every point of a particle under 1 tenth thick. Bliss makes every point between 2 and 7 tenths fainter with distance ("distance fade targeting the world border"), and nothing is left of it beyond 100 blocks. So each soft edge became a straight cut. And Bliss lays its clouds over all that is not in the depth, where the wall was either wholly in or wholly out: hence the jump while it opened.
- **Fix, under Bliss alone (`FogRender.share`, `wearShares`, `shaders/core/fog_share.fsh`):** each painted sheet is shared out over up to five pictures of 1 to 2 tenths that add up to it, and a sixth for the solid heart while the wall is shut. In the depth the heart's edge has a fine grain, new in each frame (`Grain` in `fog_wall.fsh`), which Bliss's own smoothing blends; so clouds fade in as the wall fades out.
- Every other pack is drawn as before. Bliss is known by its name, asked of Iris; `-Dhollowcrown.fog.nodepth=true` turns this off too.
- **Preview by Bliss's own rules:** `WAY=bliss bash hollowcrown/tools/fog-preview.sh ...`; `WAY=blissold` is the way before and shows the faults of T8's pictures.
- To watch: what it costs (each sheet up to six times), and whether the grain shimmers.
- **Seen in the game (T19, 2026-12-24, eddiespc):** straight sides, holes and the cut-out top are gone. **Still open:** while the wall opens, the gap's lips break into speckled dots (60 to 100 pixels wide at 1600x900 in `open-5` and `open-7`; a thin dotted white line in `open-3`), and `out-150` may be dotted at its far ends. The grain in the depth is the likely cause, not proven. Card time about 2.6 ms a frame against 0.55 ms with `nodepth`. The owner's pack is set to Bliss, so they will see it. Any change needs pictures from the game before it goes in.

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
