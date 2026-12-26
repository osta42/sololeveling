# Gate preview: a gate in pictures and checked, without the game

    bash tools/gate-preview/run.sh <id> [what] [textfile]

`what`: `all` (default), `check`, `views`, `creatures`, `props`, or names of single views, creatures or shapes; commas between several (`check,views`, `queen,court`). It compiles this checkout itself when something changed: no gradle, no game, no download. A first run takes about two minutes, later ones about one, `check` alone or one creature much less. Only one drawing runs at a time on this PC (`tools/preview-turn.sh`), so it may wait for another session. It gets 1500 MB; for more, put `PREVIEW_MEM=3g` before the command. It needs a checkout on this PC where `tools/floor-compile.sh` has run once.

Everything goes to `build/gate-preview/<id>/` (git-ignored):
- `views-sheet*.png`, and each view large as `view-<arrangement>-<name>.png`. Creature views are drawn in arrangement 0 only.
- `creature-<name>*.png`: rest from all sides, walking, asleep and waking, reeling, the Lord's changes of phase, every act at some ticks, dying. "(art stopped)" in red means the art threw an error there.
- `props*.png`: every thing in states 0, 1, 2 and those the gate starts with, soon and long after the change.
- `report.txt`: for both arrangements and every way to clear the gate, block and box counts, the project's own `FloorCheck`, whether heart, anchor, chest and each group can be walked to from the entry without a jump, and how far each large creature gets ("as near as" is where its way ends). A closed way to the Lord is walked again as if all groups were down.

It also prints bones the art turns that the shape does not have, cameras inside blocks or right behind a thing, and what of the gate's code could not run here ("could not be run here").

## Telling it more: `gates/<id>.txt`
Optional; `#` starts a comment. Without it acts are found by their names (whole-number constants from 10 up) and shown at ticks 4, 10, 16, 24, 36, 56 and those of your views.

    act queen REAP 6 12 18 22 30 flag=1 form=2   # once a creature has one such line, only those are drawn
    prop cover 0 1 at 2 20 60                    # states, then ticks since the change
    view low 0 4 20 180 -10 mood=1 hall=2        # one more view: x y z yaw pitch

## What it is not
The gate's real `build()`, `begin()`, shapes, art and sky run on a pretend level, drawn by a small renderer of its own. Not there: particles, sounds, shaders, blocks drawn by their own code (chests, banners: only an outline), other mods, and any fight: creatures stand still and nobody is playing. Colours are close to the game's, not the same. The walk check knows floors, not lava, ladders or swimming. The picture run in the game stays the last word.
