# Gate d3: The Mushroom Parish
Rank D. Lord: the pack's **Warped Fungussus** (`legendary_monsters:warped_fungussus`), here **the Incumbent**; where its mod is missing, **the Churchwarden**. Planned and built 2026-12-26, the village and most of the carving by a session on eddiespc, the rest on the testing PC. The idea, the twist of the fight and the ending come from `README.md`; everything else is Claude's choice, for the owner to change.
Picture: `docs/shots/gates/worlds/d3-mushroom-parish.png`. It is the built place from the preview tool, not a concept drawn before it.

**How to read the numbers.** Places are (x, y, z) from the middle: x east, z south. The hollow's ground is y -4. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level; power is the share given to `power(...)`.

## Story
A village in a hollow, and over its roofs eight mushrooms as big as oaks, their gills shining like lamps. The light under a cap is evening light, whatever the hour. So it has been evening here for a long time, and evening is when there is service. The choir sings. The sexton digs. The hymn goes round to its first line. Nobody has been told that they may go home. When the one who keeps them there falls, the bell rings three times, the caps shut like umbrellas, and it is night at last.

## The one rule: everything that hurts goes with the wind
- **The wind can be read from anywhere:** ten long pennants on poles, the weathercock on the spire, and the motes in the air. It goes one of eight ways.
- **The bell turns it.** Every 22 seconds (15 in the second half) the bell rings, the pennants drop, and two seconds later the wind goes 90 or 135 degrees round. Nothing changes without the bell.
- **Green is harm.** Spore clouds hang 7.5 seconds and drift with the wind; whoever stands in one is slowed and loses 2% every half second. Stand upwind and they go away from you.
- **Gold helps.** Nine ripe caps stand about, six of them round the churchyard. Strike one: 7 ticks later it goes off **downwind**, 10.5 long and 3.8 wide. Hunters are not hurt by it. The parish cannot stand it: whoever is in it sneezes and stands open (choir and sexton lose 40% and stand open 46 ticks, the Lord loses 4% and stands open 60). It also clears the green out of the air. It is ripe again after 20 seconds.
- **Pink is a warning,** everywhere: on the ground it means that something will be there.

## Layout
| Area | Where | What |
|---|---|---|
| The way in | (0, 0, 37) | On the hill, before a roofed gate; from there the whole hollow lies below |
| The village | x -23 to 23, z 5 to 23 | Five cottages, a well, lanes, three ripe caps. The first fight |
| The churchyard | (0, -10), 16 round | Grass, a low wall, headstones, pennants, six ripe caps. The Lord's ground; heart and chest in its middle |
| The church | z -27 to -46 | Only seen. The greatest cap has grown up through its roof; the tower's spire goes up through the cap |
| Round it | to x ±37 | Slopes with young caps, and far ones in the dusk. An unseen wall keeps hunters in |

**Two arrangements:** the lane goes west or east of the middle, the cottages, the well, the ripe caps, the sleeper and the creatures stand differently.

## Creatures (11 for one hunter; a hunt has 7)
| | Size | Health, damage, speed | Attacks |
|---|---|---|---|
| **Chorister** x7 | 0.8 x 1.5 | 0.8, 0.9, 0.27 | **Song:** breathes in 24, a pink lane down the wind, then two clouds. It tries to stand upwind of its hunter. **Hymn book:** warning 13, reach 2.3, power 0.7, parry: open 32 |
| **Sexton** x4 | 1.1 x 1.9 | 1.6, 1.1, 0.22 | **Spade:** warning 19, reach 3.4, narrow, power 1.1, parry: open 40; then the blade sticks for 30 ticks. **Grave:** threads run to where the hunter stands, a ring of mushrooms comes up, 30 ticks later it bursts: radius 1.9, power 1.0 |

They sleep standing. One that is up wakes its neighbours, nearest first, never more than six awake for one hunter.

## The Lord
The church doors open, spores roll out, and it comes down into the yard.

**The Incumbent** has its own mod's moves. The gate gives it the wind: every 5.5 seconds it sheds a cloud, which drifts. **At half its health** (also where the rank gives it one phase): the bell rings, the wind goes round, two choristers come who pay nothing, and from then on **a bank of spores** comes over the yard every 12 seconds. It starts at the upwind side, 36 ticks after its pink lane, 5.6 wide, half a block a tick: step out of its way sideways. It takes 17% and throws 5.

**The Churchwarden** (stand-in, 1.5 x 3.7, `GateLord` of rank D, damage 1.6, speed 0.22), with the same turn and the same banks:

| Attack | Warning | Blow | Power | Answer |
|---|---|---|---|---|
| Crook | 21 | Round it, 200 degrees, reach 4.4 | 1.0 | Parry: open 44 |
| Breath | 36, turns into the wind | A bank 13 long, down the wind | 17% | Be upwind. Then it has no breath for 25 ticks |
| Fairy ring | 32 | A ring round every hunter, radius 2.9 | 1.2 | Leave it |
| Threads | 20, a lane | 12 long, 2.7 wide, throws up | 1.1 | Aside. The crook is stuck for 35 |

## Clears
**Purge:** village, then the Lord when hunters come within 13 of the yard's middle. **Hunt:** it is about from the start, fewer parishioners; at half it goes back to the church door. No hold at this rank. Red: the second phase is the turn at half.

## The ending: the caps close for the night (13 s)
| Ticks | |
|---|---|
| 10, 40, 70 | The bell, three times |
| 60 | The wind drops, the pennants hang, the motes fade |
| 74 to 224 | Cap after cap folds its leaves down, its light goes out, and the cottages under it go dark. The great one last, then the church windows |
| 200 | The church doors shut |
| to 230 | Dusk goes to blue night, stars, a moon |

## The hidden thing
Behind a cottage, in a crate, under a patched blanket, sleeps the only one who went home. Touch the bed: "The only one who went home."

## As built (testing PC, 2026-12-26)
- **Files:** `GateD3` (what happens when), `GateD3Place` (ground), `GateD3Service` (wind, clouds, banks, ripe caps, lamps), `GateD3Folk` (Chorister, Sexton), `GateD3Warden` (stand-in Lord), `GateD3Shapes`, `client/GateD3Art`. All loose moving things of the place are one shape, `hall`.
- The draft had a third creature, a beadle. Rank D has two kinds, so it is left out.
- Hunters use a place about 47 by 62. The slopes, the church and the great cap round it make the whole 75 by 95, more than the 80 of rank D, but nobody can go there.
- **Checked with the preview's walk check,** both arrangements, purge and hunt: heart, chest and every creature (11, and 7 in a hunt) can be reached on foot from the entry; a Lord of 1.5 x 3.7 gets from the churchyard to the heart and to the entry. 42,505 of 90,000 blocks at most, 4,841 of 24,000 boxes.
- **One fault found and mended by it:** a sexton stood in a wall.
- **Mended after looking at the pictures:** the crook hid the stand-in Lord's face, and a falling chorister's head came through its cap.

## What only a game can show
- How the pack's Warped Fungussus moves in the yard, whether gold spores and jets slow and hurt it, whether the turn at half comes, and whether its fall ends the gate. The unseen wall and the church door against it.
- Whether drifting clouds and the banks can be read in time and are fair.
- The lamps going out one after the other in the ending; the preview draws the folding caps and the night, but not the changes of blocks.
- The frame rate under the eight caps, whose moving parts are one large shape; the sounds.
