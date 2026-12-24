# ext-keep: the masonry kit and the keep

## The kit (`Masonry.java`)
A wall is drawn block by block. Make a `Spot` (u along, h up, `out` blocks out from the face: 0 the face, 1 to 3 standing out), ask the pieces in order of importance with `Masonry.first(...)`, and fall back on `Masonry.body(...)`. A piece returns a block, AIR where it cuts the face, or null.

**The three rules**
1. Only the face (`out` 0) may be cut. Leave the layer behind alone: it is the room's own wall and holds the glass.
2. Where the old code leaves an opening, keep it: use the kit's answer only if it is a window's own tracery, otherwise AIR. Never let `body` or a frame fill it.
3. What stands out is laid in the open column beside the wall, or above a neighbour's roof, never inside one.

| Need | Use |
|---|---|
| Where am I | `straight(u, h, out, in)`, `eight(dx, dz, h, r)`, `round(dx, dz, h, r, sides)`; `s.from(middle)` moves u's zero |
| Manner | `Style`: `KEEP`, `TOWER`, `CHAPEL`, `FORT` (gatehouse), `WING`, `PLAIN` (rear, south range, small turrets); `.quiet()` gives dark frames |
| Plain wall by zones | `body`: black foot, deepslate with a tiled course every 6th, lighter stone near the top, cracks in patches |
| Windows | `window(s, new Bay(from, width, sill, head), style, rich)`: pointed head, jambs, sill, hood, mullion at 3 wide; `rich` 1 adds shafts and finial. Pairs and triples: one `Bay` each, a pier between |
| Blind work | `panel`, `arcade` (cut in); `span` (a great arch between two ribs, standing out: for towers) |
| Courses | `course`, `cornice` (reach 1 or 2), `parapet`, `battlement`, `plinth`, `corner` |
| Supports | `buttress`, `pilaster`, `pinnacle` |
| Roofs | `tiles`, `spire`, `rib`, `ridge` |
| Wing glass | `smoke(row, tall)`: grey with one paler row. `Citadel.stained` stays for keep, chapel and entrance hall |

**What the samples taught**
- Grey frames only round real windows. Blind panels, quoins and piers in the same grey turn the wall into a zebra: use `.quiet()` or `SMOOTH`.
- On round and slanting walls pitched hoods, shafts and slabs in a slanted row look like loose studs. The kit already gives such walls a plain sill and drip stone; carry them with ribs, bands and `span`.
- One pale course every storey is enough. Leave the field between plain.

**Samples:** `docs/overhaul/ext-keep-sample.patch` holds a great round tower (`CitadelTowers`) and a wing front with smoky glass (`CitadelWings`), not committed to those files. Try it: `git apply --ignore-whitespace docs/overhaul/ext-keep-sample.patch`. A start, not a finished part: the diagonal slits of a round tower have their glass in the face itself, so guard them (`!slit`).

## Tools (no game needed)
- `bash hollowcrown/tools/look.sh <name> <columns> <view,view>` builds the castle from source, draws it with the game's textures, sun and shade, and lays the views on `hollowcrown/run/draw/<name>.png`. Views: `hollowcrown/tools/citadel-views.txt`; add your own.
- `bash hollowcrown/tools/render-citadel.sh save|diff <file>`: the block comparison. Get a baseline of an older commit with `SRC=<folder of its hollowcrown/src/main/java>`.
- `render-citadel.sh time`: the best of twelve builds of the whole castle, to compare the speed of two versions.
- The game draws the dark stones darker than this tool does. Check contrast in the game before settling a palette.

## The keep: what was built, and the choices made (all changeable)
- **Lowest tier:** courses at the floors, framed windows in threes above the entrance hall's roof, corner stones, a cornice. Most of this tier stands behind the arms and turrets.
- **Middle tier, north, east and west:** a three-wide window with a mullion and pointed head between two lancets, stepped piers, dark blind panels under the sills, corner piers, a corbelled cornice.
- **South side:** the clock keeps its place, size and time. Its hands now stand one block clear of the dial, four hours are marked, and a stone ring stands round the amethyst one. A grey blind arcade under it.
- **Lantern (top tier):** a stepped pier at each corner, bell openings under pitched hoods, mullioned windows whose hoods break into the cornice.
- **Roofs over the steps:** coursed tiles with a raised rib down each corner.
- **Great spire:** same outline; unbroken ribs with crockets, belts of lozenges, one blind light of black stone on each straight side.
- **Purple:** two amethyst bands on the keep are gone (under the lowest cornice and at the lantern windows' heads). Left: the spire's foot, the clock's ring, pinnacle tips, the finial.
- **Glass:** the keep's window glass is as it was. Smoky grey for the wings is `Masonry.smoke`.
- The keep's four stair turrets belong to `CitadelTowers`, so they still have the old walls. They stand right beside the new faces and should be done first by ext-towers.

- **A fault mended:** the throne room was open to the sky over the four stair turrets (they end at 108 to 116, its wall runs to 120). `overTurret` carries the wall, cornice and roof on over them.
- `Citadel.covers` reaches 13 past the rim, not 10, for ext-rock's new cliff foot.

## Checked
- Real game without shaders: ten views at first pass (outline as before; the dark arcade under the clock was lost, so it became grey and the upper walls lighter).
- Whole pack with shaders: clock, east face, medium distance, lantern, great spire, and up from the courtyard, all looked at (`docs/shots/hollow-crown/citadel-ext-keep/`). The spire picture is from before its blind lights became solid stone. White blobs are the shader's clouds.
- Block comparison with the castle before this work (afcc1a8): 0 blocks changed in the keep's rooms, 0 under the arms' roofs, no window glass moved, added or recoloured. No new block stands more than 3 from an old one. 260 built columns end at another height: the cornices, piers, hoods, crockets, and the wall and roof over the stair turrets.
- Speed: whole castle 244 ms, before 276 ms (within the noise: no slowdown).
- Two seeds, block checksums from the game: all five castle sites match (nw 8d802bb9b8514ab1, ne ceeab63990cdfdbb, sw f442eb31f6f7caf8, se 8fdb3de09d59aae0, south cef4581ff7e14f37), at the code of 713421e.

## Not tested
- Nobody walked the keep: bosses, doors, stairs and the lift were not tried. None of their code or blocks was changed.
- Frame rate: the shader run shared the PC with other games, so its numbers say nothing.
- The keep from far off (230 blocks) with shaders: the game drew the towers in front but not the keep, which lay past the view distance. Far off it was seen only in the drawing tool.
- North and west faces with shaders; they use the east face's code and were seen in the plain game.
