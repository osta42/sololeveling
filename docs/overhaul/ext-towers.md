# ext-towers: towers, turrets, spires and the chapel's end

Files: `CitadelTowers.java`, `Chapel.java`, and a small late hook in `Citadel.column` (ext-keep's file).

## How it is drawn
- `CitadelTowers.tower()` lays a tower's own wall. Its outer layer comes from `skin` (big towers) or `slim` (small ones), but only where it stands in the open. Where a tower stands inside a neighbour, `within` keeps the old blocks, because the rooms there see them.
- `CitadelTowers.against()` and `Chapel.against()` run last for each column and lay what stands out, 1 or 2 blocks from the face: from the ground up in the open, from the roof up over a neighbour. So ribs and courses now run on over the roofs beside a tower.
- `stands(x, z)` says how high a neighbour is, roof included. Use it to keep detail out of rooms and attics.

## What was built, and the choices made (all changeable)
| Part | Manner |
|---|---|
| All big towers | Black sloped foot, a rib up every edge that steps back about half way, a pale course at whole storeys, a window strip between the ribs with a shadowed panel each side, a gallery of dark arches on corbels |
| Keep turrets | Grey frames, a course every 24, one small amethyst stone on each straight side of the gallery |
| Great round towers (-58, 108 and 64, 80) | Heavy: wide window strips, carved stones between storeys, thick ribs |
| Beside the chapel (-46, -44 and 44, -38) | Church-like: two tall shafts to each field with no break between courses, pale tuff frames |
| Gatehouse | Dark, high battered foot, grey courses, iron bars in the loops on the straight sides |
| Small turrets | Plinth, slim corner ribs, a sunk niche on each straight side per storey, a course every second storey, a cornice |
| Spires | Same outlines. Coursed tiles, a raised rib on each edge with crockets, belts of lozenges, framed gabled windows |
| Chapel's end | Tall windows with a mullion and pale frames between dark blind lancets, a heavy course at the chapel's floor (64), a cornice on small arches, three-stage buttresses with pinnacles, pale ribs on the roof |

- **Purple:** the amethyst bands on all towers and on the chapel are gone. Left: tips of the important spires, their small gables, the chapel's upper pinnacles, the keep turrets' small stones.
- **Glass:** keep turrets and the two towers beside the chapel keep the coloured glass. The two wing towers and the gatehouse towers now have plain dark grey, like the wings.
- **A fault mended:** on the slanting sides of the keep turrets, the gatehouse towers, 44, -38, -46, -44 and 64, 80 the windows' glass was there, but the wall's outer blocks hid it. Those blocks are cut away; no window moved.
- **A hidden leftover removed:** part of the old gallery of 64, 80 hung inside the east wing's attic.
- The small gabled window is shared with the keep's great spire, so its side stones changed there too (29 blocks, stone for stone).

## Tools
- `bash hollowcrown/tools/look-towers.sh <sheet> <columns> <view,...>`: as `look.sh`, with the views of `citadel-tower-views.txt`.
- `bash hollowcrown/tools/check-towers.sh <old castle>`: compares with a castle saved by `render-citadel.sh save`: rooms, shared walls, attics, heights, reach, glass, and a walk on foot from the gate road through both castles.
- A new worktree needs one `compileJava` before the drawing tools work.
