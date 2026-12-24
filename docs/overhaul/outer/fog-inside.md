# Within the fog wall: what a hunter sees and hears

Looks and sound only. `FogWall.java` is untouched; `FogRender.java` is untouched (it belongs to `fog-wall`).

## What was built
| Part | What it is |
|---|---|
| Air | A far backdrop 46 blocks off and seven ragged sheets of mist round the camera (34 to 3 blocks). Each cuts through one solid noise that is fixed to the world and driven by a wind that runs along the wall and slowly upwards, so walking moves the hunter through it. Darker below, paler above, thicker along the ground |
| Far shapes | Eight original shapes, 15 to 60 tall: a broken gate, ribs, needles, a bowed watcher with arms too long, a broken ring, a slipping stack, a hand, things that hang. They stand at fixed places round the whole wall, the same in every world, and keep them as the hunter moves. They show from about 45 blocks, are clearest at about 27, and are gone before one is reached |
| Shafts of light | Thin and upright, fixed in the world, each waking and dying over 9 to 17 seconds |
| Blue disturbances | Soft lights with a slow branching line in some; and a light that swells deep in the storm every 8 to 15 seconds and shows the shapes black against it. Over a second to rise and three to fall: nothing flashes |
| Passing forms | One at a time or two, 11 to 17 blocks off, every 4 to 10 seconds: a long swimmer with trailing limbs, a tall thin walker, rarely a drift of shreds |
| Ash and torn mist | Streaks and scraps driven past. Follows the game's particle setting |
| The first two seconds | On stepping in: a gust, the deep light behind the shapes, a form crossing ahead, and a sound of the storm closing over |
| Sway | The view rolls by at most about 1.5 degrees, very slowly. Follows the game's "Distortion Effects" slider, down to none. The far shapes also bend a little. No extra pass |

**Sound** (`FogSound`, `FogSoundSynth`): made by the mod as it plays, no files, no loop, nothing downloaded. From 60 blocks: low wind, far rumble, faint resonance. Within: the same, near and strong, with ash hissing past. One gust on entering. Silent once lifted. On the Ambient/Environment slider.

## How it is drawn, and why it works with shader packs
- `FogRender` calls `FogInside.draw`, which only notes how deep the hunter is. The storm is painted at `AFTER_LEVEL`, over the finished picture. With a pack on, Iris blocks a mod's own shader while the world is drawn (`allowUnknownShaders=false`), but has finished by then.
- Eight sheets of plain blended geometry, sorted by us, tested against the depth that is already there; no extra pass, no depth texture read.
- Most packs ignore the game's fog distance, so with a pack on the sheets are thicker and hide the land themselves (`THICK`).
- Fallback: if `fog_inside` does not load, the same storm is painted with the game's own two simplest shaders (`plain`).

## Choices made for the owner, and where to change them
| Choice | Where |
|---|---|
| Darker, blue-grey storm instead of the pale grey | `FogInsideStorm`: `DARK_DAY`, `LIGHT_DAY`, `DARK_NIGHT`, `LIGHT_NIGHT` |
| Land is gone at 17 blocks, dim from about 8 | `SIGHT`; sheets: `SHEETS`, `SOLID`, `FLOOR` |
| How many shapes, how big, how near they fade | `shapes()`: 0.72, `size`, `NEAR_SHAPE` |
| How often forms pass and lights swell | `step()`: `nextForm`, `nextFlare` |
| Loudness | `FogSound`: `LOUD_OUTSIDE`, `LOUD_INSIDE`, `LOUD_ENTER`; where it begins: `HEARD` |

## Tools
- `tools/fog-inside-preview.sh`: pictures of the storm in seconds without the game (the real storm code and shader over bare ground).
- `tools/fog-inside-shots.sh <steps>`: the game run, with shader packs switched during it.
- `tools/FogSoundCheck.java`: writes the three sounds to wave files.

## State (2026-12-23)
- Done: it compiles. The storm was drawn in the preview tool by day, by night, as under a pack that ignores fog, and in the plain fallback; the shapes and lighting were tuned once more after that and not drawn again. The sounds were measured (level, clipping, bands), not listened to.
- **Untested: everything in the game.** The first run was cut off when the owner began to play and tests were held. Do not run what follows until the owner allows tests again. Frame rates are not needed (owner, passed on by the lead session).

## The test, for any session on any PC
1. Check out `claude/fog-inside-cacfbd` (or the merged branch). JDK 21, Gradle 9.2.1.
2. Copy from the owner's pack into `hollowcrown/run/shots/`: to `mods/` the jars `iris-neoforge-1.8.14-beta.1+mc1.21.1` and `sodium-neoforge-0.8.15+mc1.21.1`; to `shaderpacks/` `ComplementaryReimagined_r5.10.1.zip` and `ComplementaryUnbound_r5.10.1.zip`. No downloads. Without them, delete parts 4 and 5 of the steps.
3. In the background: `bash hollowcrown/tools/fog-inside-shots.sh hollowcrown/tools/fog-inside-steps.txt`. It opens a world, takes every picture and quits by itself.
4. Pictures: `hollowcrown/run/shots/screenshots/hc-fogin-<name>.png`. Log: lines with `[fog inside]` in `hollowcrown/run/shots/logs/latest.log`. The run is new and has never been completed itself, so a fault may lie in the test and not in the storm.

Look in this order; stop and fix at the first one that fails:
| # | Pictures | What must be true | If not |
|---|---|---|---|
| 1 | log | No "falls back to plain sheets", no shader or OpenGL error | `fog_inside.json`, `.fsh` |
| 2 | `d-in02` | 1.4 seconds after stepping in: moving mist, ash, a blue light with black shapes against it, a form crossing | `step()` in `FogInsideStorm` |
| 3 | `cr-d-in15` against `cr-d-off` | With Complementary Reimagined the storm shows at all, and near ground still hides it. **The biggest doubt:** it needs the depth picture to survive Iris at `AFTER_LEVEL`. No storm at all: depth or stage. Storm over the ground at your feet: depth is empty | `onStage` in `FogInside` |
| 4 | `d-in06`, `d-in15`, `d-in30`, `d-side`, `d-up` | Ground clear to about 11 blocks, shapes to about 40, no blank grey, no hard rings on the ground, no sharp-cut forms | `SHEETS`, `SOLID`, `FLOOR`, `SIGHT` |
| 5 | `d-place1`, `d-place2` | Four blocks apart: the big shapes stand in the same places, a little nearer | `shapes()` |
| 6 | `n-in02` to `n-in30` | Dark and blue, but the ground and shapes can be made out | `DARK_NIGHT`, `LIGHT_NIGHT` |
| 7 | the other `cr-` and both `cu-` | As without shaders; land beyond about 25 blocks hidden | `THICK` |
| 8 | `lift-0` to `lift-3` | The storm tears, thins and is gone; `lift-3` is open land with no tint left | `strength` in the log |
| 9 | `d-plain` | The fallback still reads as a storm | `dome()`, `haze()` |
| 10 | log, `sound=outside inside` | `snd-far` about 0 or `-`; `snd-50` low; `snd-20` higher; `d-in15` both loud; `lift-3` near 0. A `-` within the fog means the stream did not start | `FogSound` |

Not covered by pictures, needs a person: how it moves, whether anything flickers, the slow sway of the view (0 on the "Distortion Effects" slider must stop it), and how the sounds sound, also beside Sound Physics and AmbientSounds (whole pack). Test clients are mute; to hear the three sounds without the game, compile `FogSoundSynth.java` with `tools/FogSoundCheck.java` and run `com.hollowcrown.client.FogSoundCheck <folder>`: it writes wave files.

## For the lead
- `HollowCrown.java` has one new line beside `FogRender.init`.
- `FogRender` must go on calling `FogInside.sight` and `FogInside.draw` every frame the wall is up; `within` and `strength` come from there.
