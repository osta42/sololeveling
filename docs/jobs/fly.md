# Flyers (`JobFly`, `JobFlyTools`)

Built 2026-12-25 for the mob overhaul. Compiled, not tested in the game. Creatures: the `fly` list in `mob_jobs.json` (32).

## What it does
1. **Goes round** to a place above and to one side, well away from the side it dived from last. It needs a clear way there and down; in a place too narrow for that it keeps to its own fight.
2. **Hangs and warns**: it calls, beats its wings and draws back while the line of the dive is drawn. After the first 4 ticks the line no longer moves.
3. **Dives.** Small ones rake through whoever is on the line and on past them. Great ones come down on the marked ring and throw everybody out.
4. **Climbs away** up and to one side. A small one that hit nobody, or is below half health, dives once more from another side.

Between moves: one that has hung within reach for 1.5 s throws itself up and back.

## Choices
| What | Small | Great (wider than 1.3 or taller than 2.6 blocks: ghast, wyvern, gryphon) |
|---|---|---|
| Begins within | 20 blocks | 30 blocks |
| Warning | 17 ticks | 26 ticks |
| Top speed | 1.05 blocks a tick | 0.8 |
| Blow | 0.9, can be parried | 1.3 in an area, cannot be parried; ring 1.6 + 0.45 of its width, with the splash ring |
| Afterwards | away at once | sits for half a second: the moment to hit it |
| Rest | 4.5 to 7.5 s | 7.5 to 11 s |

- A hit leaves the creature's wound (`Wounds.of`). For great ones only the hunter it dived at gets it.
- Vexes and ghasts show their own charging face from the warning on.
- It does not dive at hunters under water.
- Size decides, not the name, so a phantom grown large becomes a great one.
- The move carries the creature step by step, so gravity and its own way of flying are never switched off. One that cannot really fly gets 3 s of slow falling if the move ends in the air.
- Its own goals rest during the move. Goals of other mods that hold no body flag (a ghast's fireball) still run.

## Not checked
- No creature of another mod was looked at in the game or in its code; the job uses only what every creature has. Look first at the cliff hanger, the endermaptera and Mowzie's naga, which have unusual movement of their own.
