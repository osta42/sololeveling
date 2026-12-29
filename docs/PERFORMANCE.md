# Performance: what was measured and what was done

Started in the Fable quality check, 2026-12-21. Edit in place; history goes to `PROGRESS-LOG.md`.

## 2026-12-24: the descent, and the settings with Bliss
The owner plays at 8 chunks since that day (5 before) with Bliss v2.1.2, vsync off, cap 260. Numbers, pictures and the two settings sets are in
`QC-REPORT.md`, "Whole-pack quality check, 2026-12-24". What to know when building more floors:
- **The render thread is the limit, not the card** (14 to 39% busy on the floors). Rough estimates from the runs: a face sent anew
  costs about 80 ns, twice with a shader; a separate draw costs as much as about 100 faces.
- `client/DeepBake` keeps shapes on the card while a shader pack is on: a hall's still parts in groups of about 3,000 faces,
  moving parts of 100 faces or more one by one, and things and creatures one copy for each light they stand in (at most a
  million faces). Draw world things with `DeepArt.drawKept`.
- A moving bone with fewer than 100 faces is still sent every frame: a few large moving bones are cheaper than many small ones.
- Measure with `hollowcrown/tools/qc-trial.sh` (steps in `hollowcrown/tools/qc/`). It names what the render thread draws and what
  a stalled server waits for. The first floor of a run is always slower: the new world is still being made.
- Changing the view distance in code does nothing until the server is told (`options.broadcastOptions()`): check how much land arrived. And check the
  picture size in the log: a minimised window measures 1x1 and says nothing.

## The machine and the owner's settings
RTX 3060, i5-11400F (6 cores, 12 threads), 32 GB, 1920x1080.
Render distance 12, simulation distance 8, max fps 120, vsync on, graphics Fast, GUI scale 2, fullscreen.
Iris shader **Complementary Unbound r5.10.1 is on**. C2ME stays disabled (owner's rule).

## How it is measured
`gradle --offline :hollowcrown:runPackShotsClient -Ponly=<views> -Pwait=<ticks>` runs the copy of the pack in
`hollowcrown/run/pack` (the owner's mods, config, options and shader; Solo Leveling from the jar in that mods folder).
Each view logs `fps <view> avg A min M server-mspt S`: average and worst frame rate over the wait and the server's
smoothed time per tick. `-Pjfr=<file>` attaches Java Flight Recorder. A thread sampler (`jstack` on the Server thread
every 2 s) names what the server is doing without uploading anything; spark's profiler uploads its report, so it was
not used.

The world is new in every run, so terrain is still generating while the views are measured. The fps figures are
therefore a floor for a place just arrived at, not the figure for standing in a loaded area.

## Server tick time (the lag the owner felt)
A tick has 50 ms. The owner's session of 2026-12-21 12:19 ran at about 100 ms a tick (10 ticks a second) with stalls
up to 24 s.

| Run | State of the pack | ms a tick at three Hollow Crown views | "Can't keep up" lines |
|---|---|---|---|
| 1 | As the owner has it (Solo Leveling 2.34.1) | 120, 92, 81 | 6, up to 22 s |
| 2 | + Quark skips Stellarity's five event recipes | 86, 60, 73 | 8, up to 21 s |
| 3 | + Deeper Dark and Immersive Sounds overrides | 30, 27, 44 | 2, up to 9 s |
| 4 | + Spawn Animations override (Solo Leveling 2.34.2) | **22, 27, 15** | 2, both while joining |

### The cause
Three data pack mods read the player with NBT commands in functions that run every tick:
- Deeper Dark 3.1.0, `deeper_dark:main`: nine selectors `@p[nbt={SelectedItem:{id:"minecraft:echo_shard"...}}]`.
- Immersive Sounds 0.2, `diesse:ims/main`: `data get entity @s Pos[1]` for every player.
- Spawn Animations 1.11.7, `spawnanimations:internal/run_activation_batch`: `data modify ... from entity @s Pos`.

Any NBT read of a player makes Minecraft write the whole player out first: inventory, effects, and the recipe book.
Quark's Automatic Recipe Unlock gives every recipe in the pack to the player, so the recipe book is very large, and it
was being written about eleven times a tick. In the sampler this was about half of all server thread time
(`ServerRecipeBook.toNbt` under `EntitySelector.findPlayers` and `EntityDataAccessor.getData`).

### The fix (in Solo Leveling 2.34.2)
Three small data packs inside the mod jar (`datapacks/speed_deeper_dark`, `speed_immersive_sound`,
`speed_spawn_animations`), each overriding that one function with a copy that gets the same answer cheaply:
- Deeper Dark: the held echo shard is tested with a predicate (`equipment.mainhand`) in place of `nbt=`.
- Immersive Sounds: the height score is set from five `position.y` predicates. The sounds only compare the height with
  30, 56, 60 and 65, so the score holds the band the player is in and every comparison gives the same result.
- Spawn Animations: a marker summoned at the player hands over the position and removes itself.

Each pack is added only when that mod is present **in exactly that version** (`SoloLeveling.speedPack`); with any other
version the log says the pack was left out. So updating one of the three mods is safe, but brings the lag back until
its override is redone from the new file.

After the fix the sampler shows no player write-outs at all and the server thread waiting for the next tick most of
the time.

### Still slow
- **Joining a new world**: one stall of 9 to 17 s in the first half minute of every run (the first chunks of a new
  world generate, and Quark hands over every recipe at login). Once per world or per login, not during play. Open.
- **Starting a new world**: `Rings.landInBand` loads chunks on the server thread to find the start point (about 14 s,
  first start of a world only). Open: could be done off the main thread or with a smaller search.

## Frame rate
| View (shader on, new terrain still generating) | Run 1 | Run 4 |
|---|---|---|
| Valley forest | 30 avg, 14 worst | 28 avg, 17 worst |
| Ember gate camp | 42 avg, 16 worst | 60 avg, 26 worst |
| Verdant mouth camp | 24 avg, 11 worst | 67 avg, 18 worst |

### Steady frame rate (2026-12-21 evening, 2.34.3, terrain loaded, 45 s at each view, second half averaged)
The game runs with vsync and a 120 fps cap, so 105 to 115 means "at the cap".

| View | Shader on, 32 chunks | Shader off, 32 chunks | Shader on, 12 chunks (the owner's setting) |
|---|---|---|---|
| Valley forest, on the ground | 45 avg, 17 worst | 67 avg, 29 worst | 67 avg, 28 worst |
| Valley from above | 106 avg, 67 worst | 113 avg, 104 worst | not run |
| Ember crater | 110 avg, 90 worst | 114 avg, 108 worst | not run |
| Verdant forest, on the ground | not run | not run | 93 avg, 78 worst |
| Ember gate camp | not run | not run | 98 avg, 70 worst |

What this says:
- At the owner's own settings (shader on, 12 chunks) the built world runs at 67 to 98 fps once the terrain is loaded.
  The low figures of the earlier table were taken while new terrain was still generating.
- Complementary Unbound costs about a third of the frame rate in dense forest (67 to 45 at 32 chunks) and little in
  open country, where the game sits at the cap either way.
- The dense valley forest is the heaviest place with or without the shader, and it has the only bad dips (17 to 29).
- Where the render thread's time goes in the forest (90 samples over 3 views): most samples are inside the graphics
  driver or waiting for the next frame, so the game is limited by the graphics card, not by one slow mod. The one
  mod that stands out is **Interactive Foliage 2.3.1**: its `GpuFoliageRenderer.rebuild` re-meshes foliage on the
  render thread and is in about 15 of 90 samples; that is the likely source of the dips in forest. Its settings
  (`config/mc2_interactivefoliage.json`: `gpuDistance` "adaptive", waving foliage and leaves on) change how the
  world looks, so they are the owner's choice. Xaero's World Map and Serene Seasons colour lookups show up in 4 to
  5 samples each: small.

Still not done: one-at-a-time costs of other client mods (ImmediatelyFast's HUD batching, QC report G12), a frame
rate target chosen by the owner, and the "Saving worlds" wait on a large world.

## "Saving worlds" on exit
One second in all four test runs. Those worlds are small and sit in a plain folder. The owner's Modrinth profile, with
its 1.2 GB of saves, is inside OneDrive (`OneDrive\Desktop\modrinth`). OneDrive uploads and locks files as they
change, and region files change constantly while playing: that is a likely cause of the long wait on exit and of
stutter. Moving the Modrinth folder out of OneDrive, or pausing sync for it, is the owner's call. Not yet reproduced
with a copy of a large world.

## 2026-12-29: Fantasy Vivid made lighter, Interactive Foliage out
Owner: "is it possible for the fantasy vivid to be a bit more friendly on framrate without losing any or most of the key visual aspects", then "if the interactive foliage one is tanking remove it". Measured in a copy of the pack, valley forest, 4 chunks, 1080p, with `QcTrial` (it now times the graphics card itself: `CARD` lines; frame rates alone wandered by 20%).
- With Vivid the card needs about 11 ms a frame by day, 1.2 ms without a shader: the card is the limit there.
- Saved per frame: `SHADOW_QUALITY=1` about 0.7 to 1.2 ms; `SHADOW_QUALITY=0` 1.9 but it switches off the sun shafts; `DETAIL_QUALITY=0` 1.7 (loses TAA); torchlight 0.6; nebula 0.4; FXAA 0.1 to 0.5; bloom and SSAO next to nothing. `shadowDistance=64` saves nothing and adds haze.
- **In the pack:** `SHADOW_QUALITY=1`, `FXAA_DEFINE=-1` (TAA stays). Old files: `custom mods/old-mod-versions/shader-settings-2026-12-29`.
- **Interactive Foliage 2.3.1 disabled in the pack** (`.jar.disabled`): every 6 to 8 s it rebuilt its plants on the render thread for about 3 s (80% of it; 90 fps fell to 50), without a shader and on its "performance" distance too. SWAY stays. Not yet seen: how plants move without it.
- **Both together, checked after the install:** without Interactive Foliage the forest holds 84 to 99 fps every second (no more falls to 50). The lighter Vivid takes 7 to 8% off the card's time in all four scenes (forest 10.9 to 10.1 ms, lamps at night 13.8 to 12.9, sunset 8.2 to 7.5, night sky 8.9 to 8.3); pictures show the same look. `DETAIL_QUALITY=0` with `TAA_DEFINE=1` on top gives only 2% more: left out. At sunset and night the frame rate itself did not rise: the processor is the limit there.
