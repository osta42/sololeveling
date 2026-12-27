# The next round, after today's build

**`claude/next-round` 063e5605, pushed.** From 306f384c, plus the Cistern Deep (801fd4df). Not for today: today's build stays 306f384c. The start of the whole pack is still to come. Nothing installed, nothing merged into `mc-1.21.1`. Needs a new world. No spoilers in here.

## The gates, for today's build
**All 48 passed, 0 failures,** in ten groups, each with the whole server self-test (1219 to 1293 checks). They ran on 890be05b: 306f384c plus the Cistern and the fourth question; no gate's code differs. One run of all 48 on 306f384c itself ran out of memory after 35 minutes, without a failure until then. Take groups of five: `bash tools/gate-round.sh selftestA:e1,e2,e3,e4,e5 ...`

## Tests of the next round
| Test | Result |
|---|---|
| Place check (`runHouseServer`), v24 at -724, 69, 2005 facing south | 112 passed, 0 failed |
| Fourth question, two connected games (`tools/party-trial.sh fourth`, with the quest book) | 8 passed, 0 failed: who had finished it keeps page and envelope, who had not needs v24 |
| The three levers, a real server | each lowers the water by one block, only the third opens the gate |
| Great baskets, a real server | all passed |
| Companies of the wasteland, a real server | 42 of 43; see below |
| Client self-test; quest book pictures | 457 passed, 0 failed; all passed, looked at |
| Generators | 97 of 124 things to read, 27 chapters, 271 pages, 0 faults |

**42 of 43 is not a fault of the game.** The missing one is the Old Kings' Barrow: its guards rise only when the chest is opened, on purpose, and `BarrowCheck` passed with them. `WasteCheck` expects every company to stand up when somebody comes near. For the valley's or the wasteland's session: leave that place out there. Three lines say FAIL until then.

## Changed on the way
- A question once solved stays solved (`lore.solved`, from the milestone the hunter already has). An operator who takes a piece away takes the milestone too.
- `va_cistern` and its milestone `place_cistern_deep`.

## Not tested
The whole pack with the Cistern in it; a real restart while the water sinks; a hunter who comes after the levers were pulled; the pack's own creatures there; frame rate.

## Next
The mend `claude/valley-places-quiet`, first into today's build, once the story session gives the word; the Choir Steps once reported as passed.
