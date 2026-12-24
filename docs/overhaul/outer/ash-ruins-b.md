# ash-ruins-b: mining works, crater hold, singing stones, roofless hall, wanderer's ring

Pictures: `docs/shots/hollow-crown/outer-lands/ash-ruins-b/` (drawn without the game, on `ash-land`'s first relief).
Code: `WasteMediumB` (picks the place, keeps the guards' places), one file per place, `WasteKit` (shared drawing kit).

## What was built
| Place | What it is | Loot |
|---|---|---|
| `mining-works` (`WasteMine`) | A timber headframe about 25 high with its great wheel, over an open shaft with a cage on its chain. The rope on the far side has parted. A winding house with the drum in it and half a roof, a rail trestle to a big spoil heap, a second heap, a stone loading bank with a wagon under its chute, a tool shed. North-west, a cutting 6 deep with beds of rock and coal, iron, copper, a little gold and very few diamonds in its walls. A ladder leads 17 down the shaft to a short propped gallery | `ruin` in the gallery, `cache` in the shed |
| `crater-hold` (`WasteHold`) | A round keep 19 across, whole in the north-west, split open in the south-east with its stones spilled into the bowl. A slim capped turret with a cold blue lamp shows over the rim. Causeway from the south rim to the upper door (a bite out of one side, always passable), old steps down the north rim to the lower door. Winding steps inside; stubs of an outer wall | `vault` in the cellar (ladder in the hall's floor, east side), `ruin` on the upper floor |
| `singing-stones` (`WasteStones`) | Eight dark banded monoliths in a broken ring, 14 to 26 long, some leaning in, two afloat above their own stumps, a ninth fallen in two. Violet seams run up them and out across the ground from a sunk floor, where a tall crystal hangs in the air | `cache` on the sunk floor |
| `roofless-hall` (`WasteHall`) | A nave 47 long between two rows of bone-pale columns: whole ones still carry their beam, others are stubs or lie in drums. A gable with one huge open arch at the raised west end, an empty seat with a broken king's shins, his crowned head sunk in the nave | `ruin` on the raised end, `cache` in the north aisle |
| `wanderers-ring` (`WasteRing`) | A dark level floor 45 across, 4 deep, inside six pairs of giant ribs up to 20 high. The way in from the north goes through a horned skull. Broken ledges all round, so it can be left anywhere; six ramps (north, east, south, west, south-east, north-west) | `ruin` behind the skull, `cache` under an east rib |

## Choices made for the owner, and where to change them
- The hold's upper door is always one storey (6) over the bowl; the causeway takes the rim's height from the ground: `WasteHold.STOREY`, `way`.
- Ore in the cutting is worth a stop, not a farm: `WasteMine.bed`.
- The stones glow only from crying obsidian and amethyst: `WasteStones.grain`, `RING` for each stone's place, lean and size.
- The hall belonged to a king; nothing says who: `WasteHall.king`. Which columns stand: `HIGH`.
- The ring is the rib cage of a dead giant, so the boss's ground reads from far: ribs in `WasteRing.draw`, floor radius `FLOOR`.
- Ash lies against the west side of whatever stands: `WasteKit.drifts`.

## Guards, for ash-hostiles
Ask `WasteMediumB.guards("<place>")`: x, y, z in the world, the strongest first. It follows the ground, so **use it, not these numbers**, which hold for `ash-land` 3de1aa9:

| Place | x y z |
|---|---|
| `mining-works` | 1692 96 726; 1670 90 705; 1703 95 710; 1710 95 726; 1682 79 718 |
| `crater-hold` | -1680 78 -1010; -1680 85 -1013; -1680 91 -1006; -1680 92 -986; -1668 85 -1006 |
| `singing-stones` | 1210 83 -1756; 1202 86 -1755; 1219 86 -1764; 1228 86 -1755 |
| `roofless-hall` | -1628 97 1130; -1613 94 1130; -1595 94 1131; -1596 94 1123; -1590 94 1130 |
| `wanderers-ring` | 2230 75 1200; 2206 76 1200; 2258 78 1200; 2230 78 1229 |

## Checked
- `hollowcrown/tools/PlaceCheck.java` (new, works for these five): all nine chests can be walked to from outside and opened, every guard stands free, no loose block hangs over air, and only the stones that are meant to float do. Run on `ash-land` 3de1aa9.
- Looked at from outside and at eye level in four rounds of drawings.


## Not tested yet (the owner paused all testing on 2026-12-24)
- In the running game: none of the five places. Look at night glow, real ash layers, chest loot, ladders and rails, time per chunk.
- On the final ground: `PlaceCheck` and the pictures used `ash-land` 3de1aa9. Run `PlaceCheck` again after the merge.
- The last edit (claw marks taken off the ring's floor) compiles and was seen in one drawing; its `PlaceCheck` results were not read.

## For the lead
- `crater-hold` is built from the ground's height everywhere and was looked at both with and without `ash-land`'s crater.
- Trees and boulders must keep out of the places (`Waste.near(x, z, 6)`): on `outer-lands` they still grow through them. For my pictures I kept them out in my own copy only; that belongs to `ash-flora`.
- The singing stones have no sound yet. A quiet hum near 1210, -1760 would suit `ash-weather`.
