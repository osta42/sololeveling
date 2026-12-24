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

## Checked, and still to check
- Checked: it compiles. The storm code and shader were drawn in the preview tool by day, by night, as under a pack that ignores fog, and in the plain fallback (the last tuning after that is not drawn yet). The sounds were measured (level, clipping, bands), not listened to.
- **Not checked: anything in the game.** The first run was cut off on 2026-12-23 when the owner began to play and tests were held. To run: `bash hollowcrown/tools/fog-inside-shots.sh <steps>` with day and night at 2, 6, 15 and 30 blocks, shaders off, Complementary Reimagined and Unbound, frame rate with the storm and with `off`, and the streams' state while mute.
- To prove in that run: Iris leaves a usable depth picture at `AFTER_LEVEL` (read from its code, not seen).

## For the lead
- `HollowCrown.java` has one new line beside `FogRender.init`.
- `FogRender` must go on calling `FogInside.sight` and `FogInside.draw` every frame the wall is up; `within` and `strength` come from there.
