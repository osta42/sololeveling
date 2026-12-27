# Wasteland: three beacons, the Steam Terraces, the Caravanserai (27 December 2026)

Branch `claude/wasteland-beacons-rest`, commit e50215b8, on top of `claude/wasteland` f98beea9. On eddiespc. Not installed. No spoilers in here.

| What | Result |
|---|---|
| Place check | all five places: every chest and guard can be reached, nothing loose |
| Land, roads, Mourners' Ring | joined to the land at 0.24 at most (limit 0.6); roads and ring walked whole |
| Every company of the wasteland in a real server | 33 of 33 whole, stood free, died once and stayed gone |
| Caravanserai in a real server | its four guests come at night, turn on nobody, all fight once one is struck, and go with the light |
| Steam Terraces in a real server | the water heals about 2 percent a second; a creature does not turn on a hunter in the water, and does outside it |
| Real game client | about 30 pictures looked at |

**Two bugs found in the pictures and fixed:** beds (and pots) in every place built on the frame could not be seen, the Waiting Town's too (`WastePiece`); the ash's grey water looked like empty basins, so the terraces have a biome of their own, `greywaste_spring`.

Shared files changed: `WastePiece`, `Land` and `HollowCrown` (one more biome), `WasteCheck`. Solo Leveling was not touched, so its self-test was not run.

**Not tested:** lighting the three new watch lamps by hand (same code as the first beacon's), the steam seen from far, the pack's own creatures as guests (stand-ins here), the whole pack and its shader, two players. The new biome shows only in newly made land.
