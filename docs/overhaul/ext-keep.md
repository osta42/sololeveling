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
