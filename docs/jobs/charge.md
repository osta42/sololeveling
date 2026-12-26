# Chargers (`JobCharge`)

Built 2026-12-25 for the mob overhaul. Compiled, not tested in the game. Creatures: the `charge` list in `mob_jobs.json` (25).

## What it does
1. **Backs up** for 12 ticks, facing its hunter; stays put if a wall or a ledge is behind it.
2. **Scrapes the ground**: dirt flies out behind it, left and right in turn, and it roars 8 ticks before it goes. The lane is drawn on the ground in orange, both edges to the end. From here the direction is fixed.
3. **Runs** through everybody in the lane. Each is hit once and thrown on and out to the side they stood on, a quarter farther than its usual blow, and gets the creature's wound.
4. **Into a wall**: stunned for 2 seconds with gold stars above it, and it cannot strike anybody meanwhile. Otherwise it skids to a stop.
5. Below half health, if it hit nobody, it turns and charges **once more**, with a shorter scrape.

## Choices
| What | Value |
|---|---|
| Begins at | 4 to 20 blocks, hunter in sight, ground passable all the way to them |
| Scrape | 18 ticks; 22 for those wider than 1.3 blocks. Second time 14 and 20 |
| Speed | 0.65 to 0.95 blocks a tick, faster the wider |
| Lane | 8 blocks past the hunter, 26 at most; its width and a third of a block on each side |
| Blow | 1.2, large ones 1.4; can be parried |
| Rest between charges | 6.5 to 10.5 s |

- The lane ends before a drop of 3.5 blocks or more, and before lava unless fire does not hurt it.
- It steps up one block while running, two if it is taller than 3 blocks. That is a transient modifier: taken off at the end and never saved.
- The stun is this job's own, not the posture stagger, so it does not use up or give a stagger hit.
