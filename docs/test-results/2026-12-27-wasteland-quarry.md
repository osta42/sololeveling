# The Headstone Quarry
Branch `claude/wasteland-quarry`, 5034c0fc, cut from `claude/next-round` 063e5605. Finished, not merged, nothing installed. New worlds only. Tested on eddiespc.

`headstone-quarry` 2380, -640 (as planned). A pit 26 deep from west to east: one stair from the western rim over four terraces of headstones to the lowest floor, where the great black stone stands under a pale face. Foreman's hut, a gallery in the rock, three derricks, a pool. Minecraft's own blocks only (and the ash that drifts everywhere).

## For the story's pieces (offsets from the site, y is the world's)
| What | Where |
|---|---|
| v21, empty lectern in the hut | `headstone-quarry -17 70 13 north` |
| v22, free cell before the stone | 22, 61, 0 (world 2402 61 -640), facing west; behind it 23, 61, 0 is plain polished blackstone. 22, y, 0 is free from 60 up |
| The great stone | x 23 (front) and 24, z -3 to 3, y 60 to 73 with a stepped head: z -3 and 3 end at 71, -2 and 2 at 72, -1 to 1 at 73 |
| Smooth middle of its face | x 23, z -2 to 2, y 61 to 67; the cut crown is y 68 to 70 |
| Plinth | x 22 to 26, z -5 to 5, y 59 (steps on its edge) |
| Earth at its foot | `rooted_dirt` at y 58, x 19 to 21, z -3 to -1 and 1 to 3: 18 blocks, air above all of them, nothing planted |
| Where one stands | the paved strip z 0, x 19 to 21, y 59 |

## Tests, on this commit
- Paper: 17,044 blocks, 3 chests, 0 loose; lectern, guards and chests reached on foot, and so are the strip before the stone, its plinth and the earth beds. Joined to the land 0.39 (limit 0.6). Roads ALL WELL, Ring ALL GOOD, signposts name it.
- Server: its three companies stood, stayed and died once. The waste check still ends "failed: 3", only for `kings-barrow` (the count that `claude/barrow-count` mends).
- Real client, two rounds of pictures by day, dusk and night (15 and 19 views). After the first round: lights on the face behind the stone, tidier derricks, hut's back wall closed.

## Choices
No guards on the two lowest floors; three on the second terrace, three in the gallery, the foreman (`dune_sentinel`) and one more on the third. Vault chest in the gallery, ruin chests in the hut and the shed.

## Not tested
The pack's own creatures, a shader, two players, somebody walking it by hand, the pieces themselves (story-build's).
