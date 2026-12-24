# ash-tower: the sunken tower (`sunken-tower`, `WasteTower.java`)

A great bell tower that sank to its third storey and leans east. Its crown is broken, its side turret lies beside it, and its bell went down through every floor into the hall at the foot, where it still lies in black water.

## What was built
Everything is described upright in the tower's own frame and read through the lean, so courses, string lines, windows, floors and stairs all tilt together.

| Part | Height in the tower's frame | What is there |
|---|---|---|
| Crown, belfry | +24 to about +40 | tall pointed openings, highest on the leaning side, torn open to the north-west |
| Upper floor | +20 | half gone, open to the sky, a lookout over the road |
| Torn floor | +10 | one cold lamp in the tear, meant to be seen from the road at night |
| Way in | 0 | the great north window, level with the ash, over a drift |
| Ringers' room | -10 | barrels, a table, ash through the packed windows |
| Tomb | -20 | a stone tomb, a chest (`cache`) |
| Hall | -31 | eight piers with pointed arches, a walk round them, the bell, water on the low side, an apse to the south with the `vault` chest |

One stair makes a turn between each two floors, in half-block steps. The floors have a hole one above the other where the bell fell; one can look down it, and fall down it.

Outside: a high drift on the windward west side, the ground scoured under the lean, the turret broken in two to the north-east with its slate cap, six pieces of the crown sunk in the ash.

## Choices made for the owner
All are constants or one line in `WasteTower.java`.
| Choice | Where |
|---|---|
| Leans 12 degrees, due east, so it is seen side on from the road | `LEAN` |
| The floors tilt too | the frame (`a`, `h`) |
| A bell tower; the fallen bell is the hall's centrepiece, dark bronze | `bell()` |
| Shallow water in the hall. It stands level, which shows how far the tower leans | `SHORE` |
| The entrance looks north and the stair also goes up two floors | `window()`, `FLOORS` |
| A second, small chest (`cache`) by the tomb | `furnish()` |
| Soul lanterns only | `furnish()` |
