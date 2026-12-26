# Swimmers (`JobSwim`, with `JobFlyTools`)

Built 2026-12-25 for the mob overhaul. Compiled, not tested in the game. Creatures: the `swim` list in `mob_jobs.json` (13).

## In the water
1. **Circles** its hunter, closing in, with spray where its back breaks the surface.
2. **Warns**: turns in, draws back, and the lane is drawn in blue, with a ring on the surface above the hunter.
3. **Rams** through everybody in the lane.
4. **Drags down** whoever it hits, if there are at least 1.5 blocks of water below: 2 seconds, 3 blocks down at most. A red ring on the surface shows friends where to strike; their hit breaks it. Then it lets go and pushes them up.
5. Otherwise the hunter is thrown on. It glides off before it comes round again.

Between moves it swims rings round a hunter who is in the water.

## On land
A lunge from 2 to 8 blocks: it leans back, the line and landing ring are drawn in orange, it leaps, and needs 14 ticks to find its feet.

## Choices
| What | Small | Great (as for flyers) |
|---|---|---|
| Circling | 32 ticks | 44 ticks |
| Warning, ram | 16 ticks | 24 ticks |
| Ram | 0.9 of a blow | 1.2 |
| Warning, lunge | 15 ticks | 22 ticks |
| Lunge | 1.0 | 1.0 |
| Rest | 5.5 to 8.5 s | 7 to 10.5 s |

- Ram and lunge can be parried; a parried ram takes no hold.
- **Nobody drowns:** while held a hunter keeps at least 3 s of air, and the pull (0.15 of a blow each half second) stops at 1 health.
- A hunter in a boat can be rammed too: it knocks them out of the boat, with no drag.
- It never leaves the water during a ram, so it cannot strand itself.
- A swimmer in the water does nothing special against a hunter standing on the shore.

## Not checked
- Whether each creature on the list can stand on land; one that flops about lunges from where it lies.
