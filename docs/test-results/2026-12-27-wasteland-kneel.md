# One quiet place for the ending
Branch `claude/wasteland-kneel`, 69d79eae, cut from `claude/wasteland-quarry` 5034c0fc. Finished, not merged, nothing installed. New worlds only. Tested on eddiespc.

Site `pale-kneel`, 1200, -2150, reach 46, ground 80. Minecraft's own blocks only. No Lord, no guards, no chest. The design is the last section of `docs/story/LORE.md`.

## For the story
| What | Where |
|---|---|
| The lectern, only after the change | site -6, 11: world 1194 81 -2139, facing south. If a player has built there, the nearest free spot within 5 blocks |
| The public question | `com.hollowcrown.Explored.kneelDesk(ServerLevel)`: a `BlockPos`, or null while the lectern does not stand. Kept over restarts; may be asked while the chunk is not loaded. Always use this spot, not the offset |

The lectern is placed empty. If somebody breaks it later, the place does not put it back; the question still gives its spot.

## How the change happens
- After `Clears.rest`, settled at a moment when none of its chunks is loaded, or no player is within 200 blocks (or the server's view distance and 48 more, if farther). While anybody stays in sight it waits.
- Each chunk is changed when it is loaded, in the same tick, and noted. Only blocks still as built are taken, only free cells are filled.
- Whoever logs in high above the place after it gets slow falling for 15 seconds.

## Tests, on this commit
- Server, `KneelCheck`: 14 passed. Before; waits at 20 and at 190 blocks; changes at 260; a player's glass, gold, stone and dug hole are left alone; the lectern steps aside; nothing dropped; once only; the other way too, with nothing loaded and the notes read again in between; strays removed.
- A real restart (second run on the same world, `-Pkeep`): 2 passed.
- Paper: 7,371 blocks, 0 loose, joined to the land 0.11 (limit 0.6), Ring ALL GOOD, Roads ALL WELL. The later lectern was not walked to by a check; it stands on the open level field.
- Real client, two rounds of pictures of both states by day, dusk and night.
- The whole wasteland check, run after the report was first written: 56 passed, "failed: 3" (45 of 46 companies), the same as on the Quarry before it, for `kings-barrow` alone.

## Not tested
With the pack's own mods or a shader, with Distant Horizons (its far picture may show the old state until it is redrawn), with two real players, by hand.
