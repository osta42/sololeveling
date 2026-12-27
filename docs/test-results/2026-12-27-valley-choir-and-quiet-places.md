# The valley: quiet places, and the Choir Steps (eddiespc, 27 December, 11:45)
Nothing installed, nothing merged into `mc-1.21.1`. New worlds only. No spoilers in here.

## 1. `claude/valley-places-quiet` d8749d53: a mend for today's build, passed
Cut from 306f384c, three files. The valley's everyday monsters did not know the places: they stood up in them and could begin a captain's fight before a hunter came. Now none comes out in a place or within 14 blocks of it, and one that strays in turns back or is gone.

| Test | Result |
|---|---|
| Asked for inside the Westgate, Stone Yard, barrow; strays put there | none of 40 stands up in each; strays leave |
| Road fights and roads (`valecheck`) | all passed; at most 51 s with nothing |
| Westgate's captain | 3 of 3 runs passed |
| Server self-test (`-Pgates=none`), client, places, barrow | 1181/0, 457/0, 106/0, all passed |

## 2. `claude/valley-next` f05998c1: the Choir Steps, for the next round, passed
306f384c, the Choir Steps and the mend (code as tested: 9131d99d; since then only notes).

| Test | Result |
|---|---|
| The captain, unmended | failed in 4 of 6 runs, for the cause above |
| The captain, mended | 5 of 5 runs passed, and after a restart |
| Server self-test (`-Pgates=none`), client, places | 1181/0, 457/0, 106/0 |
| Westgate, barrow, a Lord's ground, `valecheck` | all passed |
| Land, roads, all places on foot (before the mend, which changes no block) | good |

A trial merge with `claude/next-round` was done on paper only: compile and test it there.

**Not tested:** anybody playing; the whole pack with the Choir Steps; frame rate; shader packs; Lootr; the gates' self-tests on these two branches.
