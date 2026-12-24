# ash-finds: the three rifts and the small finds

## Rifts
`WasteRifts.TEARS` holds each tear's line, width and colours. The ground (blocks) and the glow (`client/RiftGlow`) both read it, so they always fit.

| Rift | Shape | Hue | Ground |
|---|---|---|---|
| `rift-west` | the slash: one tall leaning cut, 20 high, two splinters | violet | split open in line with the tear |
| `rift-east` | the eye: a wide almond, 13 high and 7 wide, a splinter on each side | steel blue | a bowl, nine cracks, plates all round like petals |
| `rift-south` | the sickle: a hook, 14 high, closing on two splinters | indigo | seven cracks, high plates, one large piece of land hanging |

- **Ground:** burnt dark rock, cracks 1 to 5 deep with obsidian and a little crying obsidian, plates of the old crust leaning up to the tear, pieces of land hanging in a spiral, single stones nearest. One `rift` chest on whole ground at the lip.
- **Glow:** ribbons that turn to the eye along a bent line in space, so the tear has a shape from every side (narrower from its side, never gone). A dark bruise by day, more light at night. The picture inside shifts against the edge, so it seems to lie far within. Seen whole to 200 blocks, gone at 240 or at the render distance, and it fades with the game's fog, so storms hide it.
- **Shader packs:** only the game's own position-texture-colour shader, plain and additive blending, six draws for a tear in view. No own shader, no extra pass, no depth read.
- **Near it:** a few ash motes and coloured sparks within 64 blocks, a low hum within 30 (the beacon's sound at half pitch).
- **Light:** four invisible light blocks (level 10) on the tear's line light the ground at night. The tear is their source.

## Finds
Seventeen kinds in `WasteFinds`, each cell of 110 by 110 blocks deciding by its own number. `SHARE` sets how many cells of each land hold one (channels and craters most), `KINDS` how often each kind comes in each land and how uneven its ground may be.

Lost pack (3 variants), cold camp, wagon (nose down or on its side), graves (2 to 5, sometimes one left open), giant bones (rib cage, skull, hand), ore outcrop, cellar under a hatch, fallen standard (leaning or down), dry well, strongbox, shrine niche, hollow trunk, stone head (hooded or crowned), last stand, sky iron, stranded boat, prospector's shaft.

Every find drifts over on the world's west side, the windward one. None within 20 blocks of a road's middle, or near places and camps. The cellar, the well and the shaft have ladders all the way.

Places to look (`x z`): fallen standard -2916 -360, hollow trunk -2892 -316, wagon -2886 -165, graves -2885 15, shrine niche -2861 299, giant bones -2798 -920, last stand -2853 -245, lost pack -2833 -58, ore outcrop -2844 313, cold camp -2823 673, sky iron -2725 22, stone head -2561 -736, dry well -2553 160, prospector's shaft -2630 773, strongbox -2174 -579, cellar -2122 1482, stranded boat -1807 -158. Rift chests: -2188 83 -1376 (west), 1955 83 -1308 (east), 958 83 2298 (south).

## What was checked
- Compiles without any edit to another session's file.
- All 1,230 finds were built outside the game: no errors, 521 chests with none blocked, no loose block over a hole. By land: dunes 238, ridges 239, channels 241, craters 249, flats 118, buried 145.
- Each rift: one chest, 8,000 to 9,100 blocks, built in under 40 ms.
- **The pictures are drawings, not the game.** The ground comes from the project's drawing tool, and the glow is the same geometry as `RiftGlow` painted over it. The tool draws ash layers coarsely, pots and skulls with stand-in textures, and does not light the ground from the light blocks. See `docs/shots/hollow-crown/outer-lands/ash-finds/` (`*-drawn.jpg`).

**Not checked, because the glow and the finds have never been seen in the running game:** pictures of the rifts and finds from the game, frame rate near a rift, hum, motes, Iris. The one game run (2026-12-23, 23:24) was closed on the owner's order while still loading, because the owner is playing; it did not fail by itself. No tests until the owner says so.

## For the lead
1. `Flora` should also skip `Waste.near(x, z, 4)` and `WasteFinds.near(x, z, 14)` where it skips `Camps.near`, or a dead tree can grow through a find or a rift. The drawings were made with this in place.
2. `client/Shots` has no night: it sets time 5000 for every view that is not a dusk one. Views named "night" need 18000.
3. The light blocks also stop monsters spawning in the dark right beside a rift.
4. Game check, once the hold is lifted and 2 is in:
   `JAVA_TOOL_OPTIONS="-Dhollowcrown.shots.fps=true" bash hollowcrown/tools/test-game.sh :hollowcrown:runShotsClient -Pviews=<views file> -Pwait=300`
   Views (`x +up z yaw pitch`): west -2210 +6 -1364 -118 -5; west far -2312 +10 -1310 -118 -1; east 1943 +6 -1327 -32 -3; south 952 +6 2323 -166 -4. Name each once with "day" and once with "night".

## To change
Tear shapes and colours: `WasteRifts.TEARS`. How strong the glow is by day and night, and how far it is seen: `client/RiftGlow`. How many finds: `CELL` and `SHARE` in `WasteFinds`; which kinds and how often: `KINDS`.
