# Leapers and climbers (`JobLeap`)

Built 2026-12-25 for the mob overhaul. Compiled, not tested in the game. Creatures: the `leap` list in `mob_jobs.json` (33).
`JobLeapTools` holds what leapers, chargers and burrowers share.

## What it does
1. **Climb** (when a wall stands within 6 blocks): runs to the wall, goes up it, clings, and leaps from there.
   A hunter more than 2.5 blocks higher is always followed this way if a wall leads into their sight. On level ground it is a 45% chance, 4 to 6 blocks up, to drop on somebody.
2. **Leap** (hunter 2.5 to 9 or 13 blocks away, farther for wide ones): crouches, then flies in an arc. The ground between does not matter, so it crosses gaps.
3. **Landing**: an area with splash that throws hunters out from the middle; whoever stood in the inner half gets the creature's wound.

## Warning
Red ring at the landing place with a fainter ring for the splash, dust there and under the creature, its own voice and a drawing sound: 14 ticks, 20 for those wider than 1.3 blocks. The place is fixed when the ring appears.

## Choices
| What | Value |
|---|---|
| Landing radius | 1.2 + three quarters of its width, 1.4 to 4.5 |
| Blow | 0.7 under 0.8 wide, 1.0 ordinary, 1.3 over 1.3 wide |
| Rest between moves | 3.5 to 6.5 s |
| Leads the hunter by | 5 ticks of their walk, 2.5 blocks at most |

- If something stops it in the air more than 1.5 blocks from the ring, nobody is hurt: only what was marked is hit.
- It leaps only to places it can see and where its body fits along the whole arc, so it stays in its room.
- Climbing is upward speed given each tick; no gravity switch, nothing saved. Broken off, it falls from where it is.
