# Performance: what was measured and what was done

Started in the Fable quality check, 2026-12-21. Edit in place; history goes to `PROGRESS-LOG.md`.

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

Not yet done, in order:
1. Steady-state fps: the same views after the terrain has finished generating (longer wait, second visit).
2. The same with the shader off, to put a number on what Complementary Unbound costs. Any change to the shader or its
   settings is the owner's choice and needs before and after pictures.
3. One-at-a-time costs of the heavy client mods; Stellarity switches off ImmediatelyFast's HUD batching and font atlas
   resizing (QC report G12).
4. A frame rate target, chosen by the owner.

## "Saving worlds" on exit
One second in all four test runs. Those worlds are small and sit in a plain folder. The owner's Modrinth profile, with
its 1.2 GB of saves, is inside OneDrive (`OneDrive\Desktop\modrinth`). OneDrive uploads and locks files as they
change, and region files change constantly while playing: that is a likely cause of the long wait on exit and of
stutter. Moving the Modrinth folder out of OneDrive, or pausing sync for it, is the owner's call. Not yet reproduced
with a copy of a large world.
