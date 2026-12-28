# The fantasy look (Complementary Unbound + Euphoria Patches)

Owner, 2026-12-27: "make me a custom complementary unbound config tha give that fantasy look im going for? it has eurphoria pathves but its gotta be preformance frieldny too"; then "do not test".

**File:** `pack/shaderpacks/ComplementaryUnbound_r5.10.1 + EuphoriaPatches_1.11.8.txt`, settings only (the shader itself is not in this repository). It goes beside the shader folder of the same name in `shaderpacks/`. Every name and value was checked against that version's own option lists. **Never started in a game: neither looks nor frames are seen or measured.**

**Look (picked for the owner, free to change):** golden pink mornings, violet blue nights with a nebula, more and twinkling stars, shooting stars; violet aurora on full moons and in snowy places; softly glowing flowers (0.40); stronger sun shafts at sunset; clearer teal water; warm torches; a little more bloom and colour.

**Frames:** shadows to 112 blocks instead of 192 (they send the land a second time, and the render thread is the limit, `PERFORMANCE.md`); coloured torchlight in screen space (`MCBL_MAIN_DEFINE=1`) instead of the costly traced one; block reflections 1 instead of 3; no puddles, no world-space reflections. If more is needed: `ENTITY_SHADOW=-1`, `shadowDistance=96.0`, `LIGHTSHAFT_QUALI_DEFINE=1`.

## Two named presets (owner, 2026-12-27)

"create another custom complementary setting that is more vibrant and still fantasicatal", "use the euphoria patches features", "dont test just write", "have the two presets renamed to be easily distinguishable".

- `pack/shaderpacks/Fantasy Soft.txt`: the first look above, plus motion blur, which was on in the owner's game.
- `pack/shaderpacks/Fantasy Vivid.txt`: stronger colours; aurora every night but new moon, its colour drifting through the night and tinting clouds and land (`AURORA_CONDITION=-1`, `AURORA_COLOR_PRESET=-1`, `AURORA_INFLUENCE`); brighter nebula, coloured stars, more shooting stars; rainbows without rain; brighter flowers, amethyst, lichen, armour trims; soul sand valley overhaul; stronger End nebula. Sun shafts one step cheaper (`LIGHTSHAFT_QUALI_DEFINE=1`) against the aurora's cost. If frames drop: `AURORA_CONDITION=1` first, then `MOTION_BLUR_EFFECT=-1`.

Loaded in game with Iris's "Import settings from file" while the Unbound + EuphoriaPatches shader is chosen. The file with the shader's own name stays: Iris loads that one by itself, so new players start on Soft (without motion blur). Names and values checked against the shader's lists; never started in a game.
