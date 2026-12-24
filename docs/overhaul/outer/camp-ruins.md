# camp-ruins: the four edge camps in old ruins

Built 2026-12-23. Code: `EdgeRuins.java` (shared: masonry, canvas, drifts) and one file per camp. Nothing else was changed.
Pictures: `docs/shots/hollow-crown/outer-lands/camp-ruins/`, drawn without the game.

| Camp | The ruin | What the hunters added | Ways in |
|---|---|---|---|
| `pass-edge`, `EdgeGatehouse` | Two drum towers and a gate arch over the road. The right drum stands 19 high, torn down one side; the left is a stump in its rubble; the arch keeps its outer ring, its vault has fallen in | Canvas inside the passage, a plank floor and ladder in the drum, two tents behind | through the arch, round the left stump, open back and right |
| `frost-edge`, `EdgeWall` | A corner of a curtain wall five thick: buttresses outside, a walk 8 up, blind arches inside. Broken where the road crosses and again on the long side | Lean-tos from the arches, a ladder to the walk, a board-roofed lookout on the corner, one tent | the road's breach at the back, the whole open front and right |
| `ember-edge`, `EdgeWatch` | The stump of a square tower, its front corner torn away; the fallen corner lies at its foot | A timber stage and hipped roof 16 up, propped on posts, with a hoist; a breastwork of the tower's stones and stakes; two tents | the road at front and back, the breastwork's gap, open right |
| `verdant-edge`, `EdgeCourt` | Three sides of a cloister: left walk with holed slates, a gable with an empty window behind the waygate, stumps on the right | Beds and stores in the walk, canvas hung in two arches, one tent | front, the back right corner, between the stumps |

## Choices made for the owner
| Choice | Where to change it |
|---|---|
| Each ruin has its own stone: tuff brick (gatehouse), dark deepslate (wall), stone brick (tower), stone brick with pale dressings (court) | `OLD` at the top of each file |
| New canvas: steep ridge tents with log ridge poles, brown hem, grey sewn panels. The old tent was not used | `ridge`, `sheet`, `CLOTH`, `WORN`, `HEM` in `EdgeRuins` |
| Masonry breaks in blocks of courses along a drawn line; cracks only near the break, rubble core inside, footings three under the land | `mass`, `line`, `face` in `EdgeRuins` |
| Ash drifts against west faces and on broken tops only | `drifts` |
| The old road runs on through each camp and round the waygate | `worn` |
| Lanterns burn in the empty camps, two to four in each | `lamp`, `HANGING` |
| Nine guards each, the elite between waygate and fire. None stand under a roof, because Solo Leveling puts a monster on top of whatever covers its place | `post` lines at the end of each camp |
