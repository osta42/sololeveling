# s7: The Burning Minute (rank S)
A city on a hill, in the one minute in which it burned. It got as far as the fifty-seventh second and stopped. The flames stand on the roofs as if they were blown of glass, the smoke has not climbed on, a bucket of water hangs a hand's width from the wall it was meant for. High over the fire watch's tower stands the greatest flame of all, and it has the shape of a bird. It is a bird. He dies three times, and each time the fire moves on by one second.

![plan](s7-burning-minute.png)

Concept, drawn from the gate's own city and its own shapes: `docs/shots/gates/worlds/s7-burning-minute.png` (the first view), `s7-street.png`, `s7-cinderane.png`, `s7-kin.png`.

## 1. The idea
**Fire that stands still, and moves when he dies.** Until he comes nothing burns: no crackle, no heat, flames one can lean on. In the whole fight the fire lives for three seconds, one for each of his deaths. In that second everything lurches: flames lean and leap, the fire on the square is suddenly somewhere else, the top of the Watch falls a third of its way. Then it is glass again.

**What it teaches: violet sparks hang where fire will be a second from now.** They hang there from the start of each of his lives. All his fire warns in the same way, so whoever has understood the square has understood him.

How it differs from its neighbours in stopped time: in a3 a second passes by the clock, in s2 the storm lurches after each group. Here nothing goes on by itself: only his death moves it, three times, and the hunters decide when.

## 2. The ground
Streets of dark cobble that climb a hill northward in half steps, timbered houses with steep gables on both sides, at the top a round paved square before the Watch, the pale tower of the fire guard. x to the east, z to the south.

| Part | Where (x, z) | Height | What |
|---|---|---|---|
| Lower square | -22 to 22, 62 to 104 | 0 | The way in at (0, 98). The well with its still water, the bucket line to the burning house in the east |
| Street, below | -8 to 8, 35 to 62 | 0 to 2 | Fire has leapt it from roof to roof and hangs over it as an arch |
| Fallen house | street, 23 to 34 | 2 to 7 | Closes the street; one goes round |
| Market (west) | -52 to -16, 16 to 44 | 2 | A great hall burnt down to its beams, four stalls |
| Dyers' yard (east) | 16 to 52, 16 to 44 | 2 | Four vats of colour, long cloths blown out and gone no further |
| Four lanes | 7 to 16 to each side, 36 to 41 and 16 to 21 | 2 | From the street to the market and the yard |
| Street, above | -8 to 8, -12 to 22 | 2 to 6 | A second arch |
| The square before the Watch | round (0, -36), 26 wide to each side | 6 | He comes here. Fire on it, at other places in each of his lives |
| The Watch | (0, -79), 19 wide, 62 high | 6 to 74 | Broken. Its top hangs over the break in the act of falling, its stones between |

No jump anywhere, nowhere to fall.
### Two arrangements
| | 0 | 1 |
|---|---|---|
| The way goes round by | the market, west | the dyers' yard, east |
| Side way | the dyers' yard | the market |
| A second fallen house | upper lane, east | upper lane, west |

### Flames across the way (a purge)
Four walls of coloured glass with fire carved over them: at the mouth of the street, in both lanes of the way, at the mouth of the upper square. Each breaks like glass when all groups up to it are down. In a hunt and a hold they are not there.
## 3. Materials, light, sky
- Ground: cobbled deepslate and stone bricks, slabs for half steps, polished andesite at the edges; the upper square of polished andesite with rings of smooth stone.
- Houses: dark oak frames, plaster in white, ochre and rose, roofs of deepslate tiles. The nearer to the Watch, the more of them burn: blackstone and coal, roofs full of holes, orange glass with light behind it.
- The Watch: calcite and polished diorite, so that it stands out pale from everything.
- **The one colour is the orange of the flames. Warnings are violet**, a colour nothing in this city has. Water blue is the third and only the Pailman carries it.
- Sky: plum black above, burnt orange at the edge, smoke in great heaps lit from below. No sun, no stars.

| Mood | When | What |
|---|---|---|
| 0 | the way, his first life | second 57 |
| 1 | his second life | 58: brighter, redder, flames longer and leaning |
| 2 | his third life | 59: the sky itself glows, flames white in the middle |
| 3 | his last death | 60: the last second runs, everything burns at once |
| 4 | after | ash comes down like snow, then a pale morning |

## 4. The creatures
What the fire made while it had the time, of what was in the houses. Never more than two attack one hunter at once.

| Creature | Health, damage, speed | Job | Attacks (tick of the blow, power) |
|---|---|---|---|
| **Firedog**: the iron hound a log lies on in the hearth, its log burning on its back | 0.8, 0.8, 0.32 | leap, flank | **Leap** along a lane of 7 (14 to 21, 1.0, burns); lands on its nose, open 24. **Snap** (12, 0.6) |
| **Flueswift**: a bird of soot, the rim of a chimney pot round its neck | 0.7, 0.8 | fly | **Trail**: flies a line over its hunter and leaves sparks along it, which all catch fire at once (lane 12 long, 38, 0.8). **Peck** (22, 0.9, ring 1.4), then sticks, open 24 |
| **Pailman**: what is left of the bucket line; leather, a yoke, a cap and no face | 1.2, 0.9, 0.25 | shoot, guard | **Throw**: a pailful of water like glass (18, 0.6, ring 1.5, cold). **Yoke**: turns round with both pails out (20, 1.0, ring 3), then dizzy, open 26 |
| **Firehook**: roof beams that got up, with the long hook that pulls burning houses down | 1.6, 1.0, 0.24 | pull, burst | **Hook**: 7 long, pulls (18, 0.6). **Pull down**: hooks something out of the air above; it lands on a ring of 2.6 (32, 1.3); the hook is stuck, open 28 |
| **Inglenook** (elite): a tiled hearth, whole, that has had enough of its house | 6.5, 1.2, 0.20 | breath, charge | Closed, blows from the front do half. **Draught**: both doors open, fire over 100 degrees, 9 long (26 to 50, 0.35 every 6 ticks, burns), then the fire is bare, open 40. **Poker** (15, 0.9). **Moving out**: a lane of 12 (24, 1.3), stops with a crash, open 34 |
| **Weathercock** (elite): copper, off some roof, still on its spindle | 6, 1.2, 0.27 | spin, call the wind | **Points**: its arrow swings round and stands: that is the way the fire goes. A lane of 16 burns (32, 1.3); it hangs over, open 36. **Whirl**: spins three times across the ground (22, 30, 38, 0.7 each, ring 3.6). **Peck** twice (13, 22, 0.7) |

| Group | Who |
|---|---|
| 1 lower square | 5 Firedogs, 2 Flueswifts |
| 2 street | 3 Pailmen, 3 Firedogs, 2 Flueswifts |
| 3 market or yard | 1 Inglenook, 2 Firehooks, 3 Pailmen, 2 Firedogs |
| 4 upper street | 1 Weathercock, 2 Firehooks, 2 Firedogs, 2 Flueswifts |

Waves of a hold: up the street, and out of burning doors in the west and the east of the square.
## 5. The Lord: Cinderane
The Phoenix. Thirteen high with his crest, twenty-two across. In his first life he wears copper and gold, every feather ending in fire. In his second every other feather is gone and fire stands in its place. In his third there is hardly a bird left: a black frame, ribs, and in them the white coal he lights again from. **The coal is bare whenever he is spent** (open, 1.5 times).

| Attack | Life | Warning, blow | Power | Answer |
|---|---|---|---|---|
| **Beak**: head back, then down and out 8 | all | 20 | 1.0 | parry, or in under him |
| **Talon**: hops onto a ring of 3.6 | all | 24 | 1.3, bleeds | out of the ring; one foot is stuck, open 34 |
| **Wings**: the right, then the left, 160 degrees, reach 8.5 | all | 18, 34 | 0.8, 1.0 | parry; stand on the side of the wing that has just gone |
| **Held breath**: breathes over 110 degrees, and it hangs there as sparks. A second later it is fire, all of it | all | 60 | 1.3, burns | get out, or stand behind a flame of glass; open 30 |
| **Quills**: three feathers go up for each hunter and come down standing; then they fly back to him, through whoever is between | all | rings 1.5 at 26; lanes at 60 | 0.6; 0.8 | step, then look where the feathers stand |
| **Drag**: runs across the square with his wings on the ground, a lane of 24 by 6 | all | 30 | 1.4 | aside. If fire of glass is in his way he breaks it and himself on it: open 60 instead of 36 |
| **Stoop**: up out of sight, a ring follows one hunter, then stands | 2, 3 | 56 | 1.5, ring 5 | out of the ring; his wings are stuck, open 50 |
| **A second**: he cries, and three strips across the square are full of sparks. Then the fire has it | 2, 3 | 44 | 1.4 | between the strips |
| **Brand**: a spark over one hunter, a ring of 5 round them | 3 | 70 | 2.4, shared by all who stand in it, never more than 1.2 each | alone: stand it or be far from the others. A party stands together |
| **Backdraught**: draws everything in to him, then bursts from 4 out to 13 | 3 | 48 | 1.5 | go with it, right up to him. Then he is burnt out, open 60 |

He throws a hunter 6 blocks.
### His deaths
At two thirds and at one third he falls together into a heap of ash (tick 0 to 30). At 34 the second goes by: roar, twenty ticks of real fire, everything where violet sparks hung burns (1.2). The fire on the square now stands elsewhere, the top of the Watch hangs lower, new sparks show the next. At 70 he gets up out of the ash.
### Life 1, second 57
The bird of fire over the Watch folds its wings and comes down. Four flames on the square.
### Life 2, second 58
Five flames, the top of the Watch has tipped right over the square and stands in the air.
### Life 3, second 59: the place ends round them
The top of the Watch lies broken across the north of the square. Houses round it are in full fire, the sky glows.
### Party
Beak, Wings and Talon are for one. Quills and Stoop make a party spread, Brand brings it together.
## 6. Red gate
The sky is blood red and **A second** takes four strips. In a purge a guest from the pack waits in the side way (`threateningly_mobs:solscarab_maximus`; without the mod a second Inglenook).
## 7. The clears
- **Purge:** as above; he comes when hunters step onto the square.
- **Hunt:** all flames across the way are gone, groups 1 and 4 sleep. He is on the square and finds hunters wherever they are with Stoop.
- **Hold:** what is defended is the lime tree on the square, the last green thing in the city; round it hang sparks that have not caught yet. The base's waves, then he.

Twists: the base does them. Double elites: two of each.
## 8. The ending: the minute passes (320 ticks)
| Tick | |
|---|---|
| 0 | He falls together for the third time, and no coal is left |
| 24 | The sixtieth second. Everything in the city burns at once |
| 44 | It is over. White, then grey: ash comes down and one sees ten steps |
| 50 to 180 | Behind it the houses go: roofs, walls, the Watch |
| 190 | The ash settles. A wide grey field under a pale morning, some black posts, the stump of the Watch |
| 220 to 300 | Green comes out of it, from the middle of the square outward: moss, fern, a young lime tree |
| 320 | The chest |

## 9. The thing to find
In the farthest corner of the side way, on a sill: a lime seedling in a pot, and one spark that hangs a finger over it. Touch it and the spark goes out. Once, from the gate's own spoils. In the ending a second young tree stands where it was.
## 10. Sound
On the way almost none: now and then glass rings. No fire is heard, for it does not burn. When a second goes by the whole fire is heard for exactly that second. Then it is quiet again.
## 11. Limits kept
About 59,000 blocks of 250,000: houses are front and roof. City and houses may not be dug through. The flames, smoke, cloth, buckets and sparks are one thing (`hall`).
## 12. Self-made risks
Whether it is clear without a word that the second moves with his death; how the ending runs while thousands of blocks go; whether violet is seen well in the brightest fire.
## 13. Chosen here, for the owner
1. His name: Cinderane. "The Phoenix" was only a placeholder.
2. Three lives in one bar: his deaths are its thirds.
3. Flames on the way are solid. They do not burn anyone.
4. No people are seen, dead or alive. Only what they were doing: the bucket line, the cloths, the horn on the Watch.
5. Warnings are violet instead of red, since red is lost in a fire.
6. The city is not saved. It gets to the end of its minute and what comes after it.

## 14. As built, and what differs from the plan
- **Stoop** also comes in his first life, but only at hunters who are off the square or more than 26 blocks away: that is how he finds them in a hunt.
- **Where he dies:** he slides to the nearest place where neither the next flame nor the top of the Watch comes to stand in him. Hunters who stand there are set down beside it, towards the middle.
- **Flames of glass on the square give cover** against Held breath, Backdraught and the Inglenook's Draught. A drag that breaks one takes that cover away for the rest of this life.
- **Backdraught** has two rings: the outer one fills, the inner one stands still and is where it does not burn. Crouching holds against the pull.
- **The Firehook's beam** is a thing of its own (`beam`), seen as it falls.
- **The lanes** begin right at the street, four blocks from its middle, for the street leans to the west.
- **The stump of the Watch** has a black door in the ash field: no fire is left in it.
- **The second lime tree** in the ending is there only if somebody found the seedling.

Built, from the game's own code: `docs/shots/gates/worlds/s7-burning-minute-built.png` (the first view), `s7-square-built.png`, `s7-cinderane-built.png`, `s7-tower-down-built.png` (his third life), `s7-ending-built.png` (drawn just before the door of the stump was made black).

Checked without a game (`tools/gate-preview`, `gates/s7.txt`): 59,361 blocks of 250,000; 7,238 boxes of 24,000; both arrangements and every clear can be walked, and every group and wave is reached once the ways are open; no creature stands in a wall. The fallen Watch and the whole ending were drawn in a test build as well.
