# Burrowers (`JobBurrow`)

Built 2026-12-25 for the mob overhaul. Compiled, not tested in the game. Creatures: the `burrow` list in `mob_jobs.json` (7).

## What it does
1. **Digs in**: 8 ticks of flying dirt and rumbling, then sinks for 10.
2. **Runs under the floor** as a moving mound of dust and noise, 0.55 blocks a tick, for at most 4.5 seconds. It follows the floor, cannot pass under walls, and stops at the nearest place it can reach.
3. **Marks** where it will come up: red ring, splash ring, growing dust and rumbling, 20 ticks.
4. **Bursts out**: an area with splash that throws a fifth farther than its usual blow.

**Who**: the hunter of the party in its sight (28 blocks) whom no creature has hurt for the longest time; each one it picks goes to the back of the queue. If equal, the farthest.

## Never lost below
The owner once met creatures stuck underground, so there are several ways up:
- It is **never invulnerable**, and its gravity and its mind are never switched off for good. A stagger brings it up at once.
- About 6 seconds is the usual longest time; a watch on the server brings it up after **8 seconds**, or as soon as its move is no longer ticked (error, creature out of range).
- If it is killed below, it comes up first, so its drops lie on the floor.
- While it is under, a note with the place it went in is saved with it (`sl_burrow`). If the chunk unloads, the world is saved or the game crashes, it is put back there when it is loaded. If that place is not loaded within 2 seconds, it comes up where it is.
- It comes up only where its body fits, else where it went in, else at the nearest free place above.
- It is made invisible only while fully below (so that nobody sees it from a cave or a lower storey). The game does not save that.

## Choices
| What | Value |
|---|---|
| Radius | 1.3 + three quarters of its width, 1.6 to 5 |
| Blow | 1.4 |
| Rest between dives | 8 to 13 s |

- In the Citadel and the descent it comes up only in sight of the place it went in, so it stays in its room. In the open it may follow a hunter round a corner.
- Lava and water count as ground, for the bone serpent.
- Some of these dig by themselves. While one is in its own move (passing through blocks), this one does not begin.
