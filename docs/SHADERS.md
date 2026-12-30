# The fantasy look (Complementary Unbound + Euphoria Patches)

Owner, 2026-12-27: "make me a custom complementary unbound config tha give that fantasy look im going for? it has eurphoria pathves but its gotta be preformance frieldny too"; then "do not test".

**File:** `pack/shaderpacks/ComplementaryUnbound_r5.10.1 + EuphoriaPatches_1.11.8.txt`, settings only (the shader itself is not in this repository). It goes beside the shader folder of the same name in `shaderpacks/`. Every name and value was checked against that version's own option lists. **Never started in a game: neither looks nor frames are seen or measured.**

**Look (picked for the owner, free to change):** golden pink mornings, violet blue nights with a nebula, more and twinkling stars, shooting stars; violet aurora on full moons and in snowy places; softly glowing flowers (0.40); stronger sun shafts at sunset; clearer teal water; warm torches; a little more bloom and colour.

**Frames:** shadows to 112 blocks instead of 192 (they send the land a second time, and the render thread is the limit, `PERFORMANCE.md`); coloured torchlight in screen space (`MCBL_MAIN_DEFINE=1`) instead of the costly traced one; block reflections 1 instead of 3; no puddles, no world-space reflections. If more is needed: `ENTITY_SHADOW=-1`, `shadowDistance=96.0`, `LIGHTSHAFT_QUALI_DEFINE=1`.

## Two named presets (owner, 2026-12-27)

"create another custom complementary setting that is more vibrant and still fantasicatal", "use the euphoria patches features", "dont test just write", "have the two presets renamed to be easily distinguishable".

- `pack/shaderpacks/Fantasy Soft.txt`: the first look above, plus motion blur, which was on in the owner's game.
- `pack/shaderpacks/Fantasy Vivid.txt`: stronger colours; aurora every night but new moon, its colour drifting through the night and tinting clouds and land (`AURORA_CONDITION=-1`, `AURORA_COLOR_PRESET=-1`, `AURORA_INFLUENCE`); brighter nebula, coloured stars, more shooting stars; rainbows without rain; brighter flowers, amethyst, lichen, armour trims; soul sand valley overhaul; stronger End nebula. Sun shafts one step cheaper (`LIGHTSHAFT_QUALI_DEFINE=1`) against the aurora's cost. If frames drop: `AURORA_CONDITION=1` first, then `MOTION_BLUR_EFFECT=-1`.

Loaded in game with Iris's "Import settings from file" while the Unbound + EuphoriaPatches shader is chosen. The file with the shader's own name stays: Iris loads that one by itself, so new players start on Soft (without motion blur). Names and values checked against the shader's lists. Vivid was first started and photographed on 2026-12-29 (below); Soft still never.

The copy of `Fantasy Vivid.txt` here was brought level with the installed one on 2026-12-29: shadow quality 1 instead of 2, and no FXAA.

## Fantasy Ultimate: the best picture, frames set aside (2026-12-29)

Owner: "wanna create a new fntasy shader preset bui doff vibrant but its not worried about performance as striclty for the BEST visuals possible". ("Vibrant" is Fantasy Vivid, which their game runs.)

**File:** `pack/shaderpacks/Fantasy Ultimate.txt`. It starts from Vivid and keeps the owner's own calmer plant sway (`WAVING_I=0.25`, `WAVING_I_RAIN_MULT=25`, `WAVING_SPEED=0.25`, set in their game, not in the Vivid file).

**Installed** 2026-12-29 19:53. The owner's live settings from before are in `world-backups/shader-settings-2026-12-29-1953`.

**To switch:** Video Settings, Shader Packs, choose ComplementaryUnbound + EuphoriaPatches, open its settings, "Import settings from file", choose `Fantasy Ultimate.txt`, Apply. Back again: the same with `Fantasy Vivid.txt`. That file does not hold the calmer plant sway, so set the three lines above again or import a copy of the live settings instead.

### Choices (all free to change)

- **Raised to the best-looking value:** shadow quality 5 to 192 blocks, with shadows of all creatures and objects; light shafts 4; ambient shade 3; detail 4; high quality clouds 3; block reflections 3 at full resolution; puddles in rain; texture filtering 16; smoother edges (FXAA besides the shader's TAA); light through leaves, snow and ice; End nebula at full quality.
- **Lamp light is traced in the world** (`COLORED_LIGHTING=256`), not guessed from the screen: a torch out of view still lights the wall, stained glass colours the light.
- **Day:** warmer, stronger sun against a deeper blue sky; clear teal water, more light patterns on its bed; a little more contrast and colour; slightly fewer clouds.
- **Sunset:** deeper violet above, stronger shafts.
- **Night:** brighter moonlight, an extra layer of stars, a stronger nebula, the aurora as in Vivid.
- **Nether:** walls and ledges lit so they can be read, the red haze darker and thinner. **End:** a clear nebula, light beams from the crystals, blue light instead of pink fog while the dragon lives, violet flames, black hole.

Pictures, Vivid on the left: `docs/pictures/shaders/fantasy-ultimate-1.jpg` and `-2.jpg`. Seen: water, day, sunset, night, village, a lit hall, Nether, End, an enchanted sword and armour (same glint as under Vivid, plain Minecraft gear with the Ice Blue glint pack). Not seen: rain, a dark cave, the whole pack, the pack's own dimensions, frames at full speed.

### Left out, and why

- World-space reflections (`WORLD_SPACE_REFLECTIONS`): no difference seen in water or village, twice the loading, and the shader's own note warns about modded blocks.
- Second cloud layer and cloud shadows: hid the aurora, greyed the land. Night beams (`OVERWORLD_BEAMS`): a pale haze on the horizon.
- Coloured light beyond 256 blocks: render distance 8 is already covered.
- Wave Everything, World Curvature, Mirror Dimension: they move the land's shape, and the enchantment glint is drawn only where depths match exactly.
- Depth of field, distance blur, lens flare, pixel looks: they hide the picture in a fight. Relief textures (POM): need a resource pack made for them.

### How it was looked at

`tools/shadershots`: a small client that goes to fixed spots, loads a preset the way Iris's own import does and takes pictures. Muted, own run folder, never the owner's game. `sh plan.sh <prefix> <preset> > plan.tmp; mv plan.tmp run/plan.txt` (move it in whole: the client reads it at once), `check-preset.sh` checks every name and value against the shader's lists, `Sheet.java` lays pictures side by side.

### Loading: read before switching

Iris rebuilds the shader on every change of dimension (its log: "Destroying pipeline", "Creating pipeline"). Measured on eddiespc with the owner's game open beside it:

| | not yet stored | stored by the graphics driver |
|---|---|---|
| Fantasy Vivid | 28 s | 3 s |
| drafts of Fantasy Ultimate | 85 to 160 s | 4.5 s |

The game stands still for that time. The driver's store (`%LOCALAPPDATA%\NVIDIA\GLCache`) was **full at 1 GB** on 2026-12-29 and stopped taking new entries, so the late drafts took about two minutes every time, not only the first. About 720 MB of it is in two folders last written in August and November. So make room first: with all games closed, clear those two old folders, or raise Shader Cache Size in the NVIDIA Control Panel (Manage 3D settings; not tried whether that lifts the 1 GB for OpenGL). **Cleared 2026-12-29 22:44** on the owner's yes: 318 MB in use after. Whether Fantasy Ultimate is now stored has not been measured. Traced lamp light alone costs 78 s of building when not stored, shadow quality 5 alone 46 s.
