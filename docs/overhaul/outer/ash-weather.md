# The Greywaste's air (ash-weather)

Status, 2026-12-24: **run in the game.** With shaders off, haze, ash fall, storm and clear all show at three places. The game's clouds are now hidden in a storm (Sodium draws them without the storm's fog); seen in the game with shaders off. Under a shader pack, which ignores the game's fog, the ash is laid over the finished picture by distance (`WasteAir.far`, shader `ash_far`): seen 2026-12-24 at three places with Complementary Unbound and Reimagined r5.10.1; clouds and far ruins are hidden, close to the look without a pack. Other packs have not been tried.

## What was built
Looks and sound only, on the client. `client/WasteAirClock` works out the air from the world's age, so all players in a world see the same.

| State | Share of time | Sight on ordinary land | What it is |
|---|---|---|---|
| Haze | 36% | about 340 blocks, drifting | far haze, light ash fall |
| Ash fall | 16% | about 215 | thick, slow, nearly windless fall |
| Clear | 33% | the full render distance | almost no ash, a slightly brighter picture |
| Storm's wind, before and after | 5% | in between | wind rises first, falls last |
| Storm | 9% | 68 at the worst | ash driven sideways, amber-grey dim light, sun as a pale disc |

Counted over 300 hours (`tools/WasteAirShare.java`): the middle sight is 442 blocks; 200 or more for 85% of the time; under 90 for 7%, never longer than 131 seconds at once. Spells last five minutes and melt into each other over about one. Each half hour has one storm, always followed by a clear spell.

- **By land** (`Waste.lands`): sight is 1.35 times as far on flats and 0.88 on dunes (so 60 blocks at a storm's worst there); ash falls half as thick on flats, 1.3 times on dunes.
- **Edges:** comes in from r 1,560 to 1,760. The haze gives way from r 2,700 to 2,950, before the fog wall's own fog starts (about 2,968); falling ash goes on to 2,975. FogRender's cancelled fog event never reaches this code.
- **Particles:** by design about 80 flakes in haze, 230 in ash fall, 350 flakes and streaks in a storm, plus up to 34 wide soft swathes. Half at "Decreased", 15% at "Minimal". A fleck exists only above its column's highest block, so none is under a roof or in a wall.
- **Sound** (Weather volume): a low wind bed, a storm voice, single gusts and hisses; quieter indoors. They are the game's own recordings, retuned through `sounds.json`; nothing was downloaded.
- The biome's fixed white ash (`effects.particle`) is gone; this replaces it. The cave mood sound stays.

## Choices made for the owner, and where to change them
| Choice | Where |
|---|---|
| Length and order of spells, storm timing | top of `WasteAirClock`, `kind` |
| Sight, ash and wind of each state | `WasteAirClock.KIND`, `STORM_SIGHT` |
| Each land's share | `WasteAir.LAND_SIGHT`, `LAND_FALL` |
| Number of particles | `WasteAir.FLAKES`, `STREAKS`; `WasteAirVeil.MOST` |
| Storm colour and dimming | `WasteAir.amber`, `light` |
| Loudness | `WasteAirSound.tick` |
| Wind blows from the west, as the drifts lie | `WasteAirClock.made` |

Hold a state: `/wasteair haze|fall|clear|storm|auto` (needs operator rights) or `-Dhollowcrown.air=storm`.

## The pack's other mods (read from their files, not watched running)
- **Particle Rain 4.0.5:** its sand dust and tumbling shrubs need the `#c:is_overworld` biome tag, which our files do not give the Greywaste. Its wind moves only its own particles.
- **Effectual 1.4.2:** no ash or biome weather. It adds dust when running on gravel, which suits the place.
- **AmbientSounds 6.3.12:** no region lists our biome by name. Its desert region (light wind, cicadas by day) can still switch on where it counts enough sand blocks; whether our ground counts is not known.
- **Particle Core 0.3.3:** ticks particles on other threads. Ours change only themselves and read the level and wind.
- **Iris 1.8.14:** many packs ignore the game's fog. The swathes use the game's own shader, and the dimming is drawn on the finished picture after the pack is done. With a pack on, the storm's sky cover is left out.

## Not tested, to run when the owner allows it
1. `bash hollowcrown/tools/wasteair-shots.sh`: all states and "air off" from four places (dunes, flats, twice before the fog wall), with frame rates as `[air]` lines and pictures `hc-air-<place>-<state>.png`. Compare storm with clear.
2. The same with `pack` at the end, with Complementary Reimagined, Unbound and one pack that ignores fog. Look for hard rims on the swathes and for the dimming.
3. Look and tune: storm colour, flake size, swathes cutting into the ground, night storms, the join at the fog wall and at the forest's foot.
4. Listen: test games are muted, so loudness, loops and pitch need the owner's ears.
5. Two players at once; a roof and a doorway in a storm; each particle setting.
6. Put the pictures in `docs/shots/hollow-crown/outer-lands/ash-weather/`.

## For the lead
- At the wall (pictures 2026-12-24 at r 2,889 and 2,949, no pack and Unbound): the storm has all but died down there, as designed, and the wall stands in full with no hard line between them. In between, near r 2,750, `FogRender.view` shortens the wall's sight with the storm's; not pictured.
- `sounds.json` is a new file. If fog-wall adds one too, join the two lists.
- The task asked for pictures and frame rates; both are still owed.
