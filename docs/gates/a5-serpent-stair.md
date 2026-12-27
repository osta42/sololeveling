# Gate a5: The Serpent Stair

Rank A. Lord: **the Earthloong** of the pack (`threateningly_mobs:the_earthloong`). Where its mod is missing, an original Lord of ours, **Ormoro, Who Holds the Mountain**, fights in its place. Every choice here is Claude's default, for the owner to change.

![The place](../shots/gates/worlds/a5-serpent-stair.png)

A mountain that broke long ago stands because a stone serpent has wound itself round it and holds on. Its back is the only way up: steps cut between plates of green bronze, lanterns hung from the plates. The head lies on the summit, asleep, as large as a house.

## Story
- The mountain fell apart one night, with people on it. The serpent was passing. It has held on ever since.
- They cut the stair with its leave, swept it every morning and rang a bell so it would know the hour. The keepers still do. Nobody has told them that the last pilgrim went home.
- It is tired. What hunters fight on the summit is the part of it that will not let go.
- What the place wants: that somebody tells it that everyone is down.

## The rule of the place
**The place is alive, and it can be soothed.** Six bronze plates stand on the summit. Strike one and it sings: within 7 blocks the Lord loses 3 of 100, slows, and its guard breaks more easily. A plate that has sung is dumb for 22 seconds (its ring of light is out). From the second phase the great serpent wakes and moves:

| What it does | Warning | Answer |
|---|---|---|
| **Breath** (phase 2 on): the head turns to the summit, draws in and blows | 50 ticks; the floor is ringed in rose, the shelter behind each plate drawn in jade | stand behind a plate |
| **Tail** (phase 2 on): it comes over the north rim and falls across the summit | 44 ticks, a lane 34 long and 5 wide | step out; if the Lord lies under it, it loses 5 of 100 |
| **Scales** fall where hunters stand | 30 ticks, ring 2.4 | keep walking |

## Layout
Heights from -40 (forecourt) to 0 (summit). x east, z south. Arrangement 0 winds up to the east, arrangement 1 is its mirror to the west.

| Place | Where | Height |
|---|---|---|
| The forecourt, bronze posts and prayer cords | 0, 104 to 60 | -40 |
| The foot of the stair | 62 degrees back from the south | -40 |
| First landing: the bell court | south | -32 |
| Second landing | east (west) | -24 |
| Third landing | north | -16 |
| The last of the stair, the gate of ribs | west (east) | -9 to 0 |
| The summit, the Lord's ground | the middle, 23 round | 0 |

One of the upper landings has the keepers' rest house, the other the slough, a cast skin as long as a street; which is which changes with the arrangement. A side way leads through the hollow mountain between two landings. A fall costs a tenth and sets the hunter back.

## Creatures (one hunter: 24 with the Lord)
Jade is the colour of the place. **Warnings are rose `#ff4fd0`**, which nothing else here is.

| Who | Job | Attacks |
|---|---|---|
| **Broom** (1.0) | reaches | *Sweep*: half round, 16 ticks. *Jab* with the bronze end, 15 ticks, long and thin, can be parried |
| **Toller** (1.7) | guards | The bell before him takes the blow from the front. *Ram* 17. *Toll* 24, ring, dazes |
| **Scaleling** (0.8) | leaps | *Spring* 14. *Nip* 13 |
| **The Porter** (elite, 7) | | carries the gifts of everyone who never came back for them. *Staff* 22, *Heap*: three gifts over the shoulder at 18, 23, 28. *Down the stair*: a charge, 24 to 42 |
| **The Cast Skin** (elite, 6) | | nobody is in it. *Lash* 18, *Wrap* 22 (holds), *Rattle* 26 |

## The Lord
**The pack's Earthloong** brings its own body and moves. Read from its code and not tried in a game: it counts down to its blows in its own saved data (`havetarget`). The gate draws a ring for its storm roar, and holds its count back for 12 ticks with a ring before a bite, so that it can be seen coming.

**Ormoro** (7 blocks, stone and bronze, reared out of its own coil): *Bite* 18, *Sweep* 25 (the tail goes round), *Slam* 24 (the head then lies open to blows), *Coil* 30 (phase 2), *Shed* 22, *Roar* 30, *Rush* 26 to 42, *Seize* 23 (phase 3, holds). Parries open it.

## Clears
- **Purge:** the three landings; the bronze ribs before the summit fold open when all are down.
- **Hunt:** few keepers. The Lord waits on the first landing, draws back to the second in its second phase and to the summit in its third.
- **Hold:** a lamp with twenty flames on the summit, the light one leaves on for somebody asleep. Six waves up the last of the stair, two abreast.
- The gate has no ambush: the mountain cannot come out of the dark beside a hunter.

## The ending: it lets go, and nothing falls (14.5 s)
| Seconds | What |
|---|---|
| 1 | It breathes out. The storm, which was only its held breath, thins |
| 3.5 to 9 | The great head turns away from the mountain, to the open side |
| 9 to 11.5 | Its eyes shut. The evening is clear, with a low sun |
| 12.5 | The bell in the court rings once by itself: the last of them is up |

## The hidden thing
In the hollow of the mountain a small stone snake sleeps in a straw sandal under a knitted blanket. Touch it: one eye opens, and closes.

## As built (testing PC, 2026-12-26)
The picture above is the built place from the preview tool; it replaces the concept picture of the draft (still in the history of this branch, commit a73fb7ad).

- **Files:** `GateA5` (what happens when), `GateA5Place` (ground), `GateA5Path` (the way up), `GateA5Serpent` (the great serpent, the plates, the ribs, the state of one fight), `GateA5Keepers` (broom, toller, scaleling, porter, cast skin), `GateA5Ormoro` (stand-in Lord), `GateA5Shapes`, `GateA5Bodies`, `client/GateA5Art`.
- **Checked without a game:** it compiles; walk check without a fault for both arrangements and all three clears: heart, chest, lamp and every creature can be walked to; 107,690 and 106,975 of 200,000 blocks, 4,645 of 24,000 boxes. 23 creatures and the Lord in a purge for one hunter; the check itself counts 25 without the Lord because it places the elites twice, as the twist does. No more than six are woken at once for one hunter. Every kind of view, creature and prop was drawn and looked at. Most views of arrangement 1 use the same camera points as arrangement 0 and so look at bare rock there; its landings, stair, summit and head were seen.
- **Changed after the first pictures:** the asleep head lies flatter, so that it can be seen over the rim from the forecourt; the serpent's belly in the rock is andesite and tuff, not calcite, which glared.
- **Ormoro cannot walk from a landing to the summit** (too large for the ribs). In a hunt the gate moves him when he draws back; he never has to walk it.
- **Size:** 160 blocks wide. From north to south it is 192, over the 160 of rank A: the forecourt stands before the mountain, so that the whole of it can be seen on arriving. Kept so by Claude; to shorten it, the forecourt has to move in.
- **Not done:** the drawn plan. `tools/GatePlanA5.java` makes it, but it was not run here, since only the preview tool was to compile on this PC.

**What only a game can show:** whether the Earthloong (2.75 wide) fits the landings in a hunt and stays on the summit; whether holding `havetarget` back really shows its bite in time, and whether its charge (60) and roar (75) come when read; whether breath, tail and plates hurt it and hunters as meant; whether it lets the place stand; climbing the stair in a crowd; the frame rate with the head and the mountain in view; the ending's length; sounds.
