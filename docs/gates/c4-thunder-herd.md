# Gate c4: The Thunder Herd

Rank C. Lord: **The Drover** (new, ours). Picture: `docs/shots/gates/worlds/c4-thunder-herd.png`. Drawing: `c4-thunder-herd.svg` / `.png`. Every choice here is Claude's default, for the owner to change.

A gold steppe under a black sky. All round it, where the land should go on, stands a wall of storm, and in the wall something runs: humps, horns of lightning, hooves. In the north one of them stands in the sky, sixty blocks high, with the rain for legs. The ground is crossed by brown roads as straight as ropes. Then a row of prints begins to burn in one of them, and nothing has made them yet.

## Story
- Thunder is a herd. It comes over the land once, drinks, and goes on over the horizon. That is what a storm is.
- A drover was to bring this one over the last hill. When he stood on it he saw that there was no way back with an empty road, and that he would be nobody. He turned the herd round.
- He has driven it in a ring about one valley ever since. The evening behind it cannot end, because the storm never gets past.
- Under his cloak there is nobody any more, only a piece of weather with ribs. The bells round his neck are of those that got away.
- One calf did not keep up. It lies under a tipped wagon and waits.

## The rule of the place: read the road
**The herd only ever runs on its roads, and the road says so first.** Six roads cross the steppe, each 6 blocks wide, flat, brown, from storm to storm. Before the herd comes along one:

| When | What is seen and heard |
|---|---|
| 2.5 to 3.2 seconds before | **prints burn in the road, one after another, the way the herd will run**, in violet and white; a violet edge on both sides; a low drumming from the end they will come from |
| then | the herd bursts out of the storm wall at that end, 14 beasts, three abreast, and is across in 3.5 seconds |
| after | dust; the prints go out behind the last of them |

- Off the road nobody is touched, not even one step beside it. No place on a road is more than 3 blocks from grass.
- Whoever stands in the road is thrown aside and loses about a sixth of their health, once for each run.
- **It does not ask whose side you are on.** Heelers and Rodbearers lose half their health. The Drover is trampled.
- **Bells.** Beside every road stands a post with rags and a bell. Strike it, and the herd comes along that road. The bell is then silent for 24 seconds. This is the hunters' weapon.
- Until the Lord comes, the herd also runs by itself, about every 20 seconds, on a road near the hunters. So everybody has read a road before it matters.

Violet is used for nothing else here but warnings: there is no other violet on the steppe. Lightning is white and blue, lamps are amber.

## Layout
100 blocks across, round, under an open sky. x east, z south, ground at 0. Hunters arrive in the south (0, 42) and look north over the whole steppe.

| Place | Middle | Size | What stands there |
|---|---|---|---|
| The Camp | -26, 12 (arrangement 1: -27, 6) | 22 across | three felt tents, wagons, a pen, hay, a fire |
| The Stones | 27, 8 (arrangement 1: 27, 22) | 22 across | nine standing stones split by lightning, iron rods, cairns |
| The Drover's ground | 0, -20 | 44 across | three roads from west to east and two from north to south; between them islands of grass |
| The tipped wagon | -36, -26 (arrangement 1: 36, -26) | | the hidden thing, beside a split tree |

| | Arrangement 0: The Road before the Camp | Arrangement 1: The Road through the Camp |
|---|---|---|
| Way | camp (west), stones (east), north | stones (east), camp (west), north |
| Roads | rows at z -32, -20, -8 and **29**: the first thing hunters cross | rows at z -32, -20, -8 and **6**: it runs between the tents |
| Both | columns at x -12 and 12, along the inner side of both areas | |

Nothing is closed in a purge: the steppe is open and the Drover's ground is empty until both areas are quiet. The land rises to low hills at its rim, where an unseen wall stands; the storm is right behind.

## Blocks and light
Real blocks: ground, grass, roads, hills, tents, wagons' loads, pens, stones, tree, cairns.
- Steppe: grass block with short and tall grass and dead bushes, coarse dirt. It is **gold because the gate has its own biome** (`gate_c4`), as b3 has for its water. After the storm it is painted green, tile by tile.
- Roads: dirt path, packed mud, coarse and rooted dirt, gravel-coloured tuff where hooves have gone deepest. No block on them, so the way is always free.
- Tents: white and light grey wool, orange bands, stripped spruce, brown carpet. Pens: spruce fences and gates, hay. Stones: andesite, tuff, stone, cobbled deepslate, with lightning rods and weathered copper.
- Carved on top: the storm wall with the running herd in it, the first of the herd, the herd on the roads, prints, bells with rags, wagon wheels, everything alive.
- Light: a last yellow strip under the storm, violet-grey above. Lightning far off, now and then, behind the cloud. The ground stays bright.
- Accent: amber, the lamps in the tents and the bells.

About 34,000 blocks of 120,000.

**Most of the herd is drawn.** All that runs in the storm wall is one thing with many bones; the herd on a road is two things of seven beasts each. They have no minds, no paths and no health. Never more than two roads run at once in the first two phases, so at most ten carved things move besides the creatures.

## Creatures
15 for one hunter. Never more than six awake.

| | Heeler | Rodbearer | Thunderhead |
|---|---|---|---|
| What | a herding dog of wet wool, its tail is weather | a drover's hand in a stiff cape, a bundle of iron rods on its back | one of the herd that came off the road |
| Job | flank and drive | cast, keep away | charge |
| Health, damage | 0.5, 0.8 | 1.1, 1.0 | 2.6, 1.3 |
| Size | 1.1 | 2.3 | 2.8 |
| First area, second area | 4, 3 | 2, 3 | 1, 2 |

- **Heeler.** It does not go for you: it goes round you, until you stand between it and the nearest road. *Drive:* it crouches, then barks a gust that pushes 5 blocks and hardly hurts (warned by a cone, 14 ticks). *Nip:* a quick bite, 13 ticks, can be parried, bleeds one time in three.
- **Rodbearer.** *Plant:* throws an iron rod to where you are going; it sticks, hums, and 26 ticks later lightning falls on it (ring, 2.4 blocks), and once more after three seconds. **Strike the rod and it falls over: no lightning.** The lightning hurts its own side too. *Goad:* a long thrust, 16 ticks, can be parried.
- **Thunderhead.** *Charge:* scrapes the ground, a lane is drawn, 24 ticks, then 13 blocks straight. If it runs into a stone, a tent or a wagon it stands dazed for two and a half seconds. *Rear:* up on its hind legs, then down: a ring before it, 22 ticks. The herd on the road does not hurt it much; it is one of them.

They work together: rods fill the grass, dogs push off the grass, and the road does the rest. Twist of double elites: twice as many Thunderheads, fewer dogs.

## The Lord: the Drover
Five and a half blocks tall. **Outline:** a black felt cloak hung from a yoke wider than any man, so he is a square with a hat; a hat of wet wool like a hill; a pole twice his height with a loop of rope at its end. Two amber eyes, a beard of rain. In his left hand a whip that is a length of lightning. In the second phase the cloak stands open, and inside there are ribs and a storm.

He walks slowly and never runs. Whoever strikes a bell has his attention at once.

| Attack | Warning | What | Answer |
|---|---|---|---|
| **Lash** | 16 ticks, a cone; then 18, a line | the whip across 7 blocks, then down along 10 | parry either; stand close behind him |
| **Noose** | 20 ticks, a line of 9 blocks | the loop falls over the first in it and he hauls them to his feet; then he throws them out onto the nearest road, and that road begins to burn | step aside. **Parried, the rope pulls him:** he stumbles five blocks towards you and stands open for 50 ticks. If there is a road between you, good. In a party, five blows on the taut rope or on him free the one who hangs in it |
| **Call** | the whip over his head, 20 ticks | the herd comes along the road nearest to a hunter; from the second phase along two | read the prints |
| **Three Strikes** | he stamps with the pole; three rings, 22 ticks each | lightning where hunters are going | keep walking and turn |
| **The Ride** (second phase) | the road nearest him burns; he turns to it | he jumps on the first of the herd and is gone into the storm. Then a road through a hunter burns, and he comes back along it on a bull, the loop swinging wide on both sides | leave the road by six blocks, or stand beside it and parry the loop: **he is pulled out of the saddle**, 80 ticks. A bell for a road that crosses his does the same |

**Trampled:** when the herd goes over him he loses a twenty-fifth of his health, lies for 70 ticks and takes a quarter more. This is the great opening, and it is the hunters who make it: ring a bell while he stands in its road, and keep him there. In the first phase he does not look at the prints at all. From the second he does, and steps aside if he is free to: catch him in the middle of a blow.

**Turn, at half his health.** He throws the cloak open and the storm comes out. It rains, it grows darker, lightning walks along the wall.

**Red gate:** a third phase: *The Whole Herd.* All three roads of his ground run one after another, from north to south, 16 ticks apart; the whole pattern burns before the first one comes. The sky is red.

Strength: the ceiling of rank C, 16,800 health for one hunter, held by the base. The herd's own share of his health is small on purpose.

## The three clears
- **Purge.** Camp and stones, in either order, then his ground.
- **Hunt.** He walks the steppe from the start, between the two areas, with a third of the creatures. At half his health he is off with the herd and waits on his own ground.
- **Hold.** At the first area stands **the bell wagon**, the one bell the herd obeys. The drovers want it. Six waves; in the middle of each the herd runs on a road beside it, and the two bells there are the hunters'. The wagon's bell hangs lower the worse it stands. The Drover comes last, beside it, and goes for the hunters.

Twists work as the base has them. Darkness: only strip, lamps and prints are bright. Time limit: with three minutes left the strip in the west grows thin.

## The ending: the herd runs on (14.5 seconds)
| Second | What |
|---|---|
| 0 | He kneels. The cloak sinks: there is nothing in it. A small storm goes up out of the hat |
| 2.8 | On the two roads from south to north prints begin to burn, gold this time |
| 4 | The ring in the storm breaks open in the north, one beast after another runs out through the gap, the wall sinks |
| 4.6 to 10 | The herd comes from the south, past the hunters on both sides, four times seven on each road, and touches nobody. It does not turn at the storm wall. It runs up over the hills and into the sky. The first of the herd turns away, and goes, and grows small |
| 8 | The calf gets up from its wagon and follows, as fast as it can. On the last hill it stops and looks back. Then it goes too |
| 9 to 14 | Behind the storm there was an evening: the first stars, a clear sky, and the grass turns green, tile by tile, from the north |

The chest rises on the grass in the middle of his ground (in a hold, beside the wagon).

## To find
**The calf.** It lies under a tipped wagon off the way. It breathes; there is a small light there, and now and then a small thunder. Touch it and it gets up, shakes itself, and stands by the wagon and watches you for the rest of the fight. It gives one piece from the gate's own table.

## Words and sounds
Few words: names, "The herd hears you." when the first bell is struck, "It was only waiting." for the calf. Sounds are the game's own: hooves (ravager and horse) deep, thunder far off, bells, wind in cloth, dogs as low wolves.

## Choices worth knowing
1. The herd is drawn, not alive, and cannot be fought. Thunderheads are the ones to fight.
2. The herd hurts both sides alike. It is the gate's whole idea.
3. Violet for warnings, because everything here is gold, brown or blue-white.
4. Roads are fixed and flat. A hunter learns six places, not a new one each time.
5. The bells come back after 24 seconds, so the herd is used often but not without end.
6. The Drover is on foot and rides only for a moment: a1 has the horseman.

## As built
Files: `GateC4` (the gate, its waves, the ending), `GateC4Place` (blocks, both arrangements), `GateC4Fight` (the herd's runs, bells, warnings), `GateC4Creature`, `GateC4Folk`, `GateC4Drover`, `GateC4Bodies` and `GateC4Shapes` (carvings), `client/GateC4Art`, the biomes `gate_c4` and `gate_c4_rain`, the words in `assets/gatec4`.

| | Built | Allowed |
|---|---|---|
| Blocks | 34,000 | 120,000 |
| Boxes in all carvings | 7,400 (3,700 of them the storm, its herd and the first of them: one thing) | 24,000 |
| Creatures | 15 for one hunter, never more than `most()` awake | 15 |
| Carved things standing | 14 in a purge, and at most 9 more while three roads run in a red gate | |

**How a run is made.** `GateC4Fight.run(road, way, warn, his)` puts down one `prints` (its state is the length of the warning) and, when that is over, two `herd`. Nothing of it moves on the server: the art shifts the beasts by the time since they were put down, and the server asks the same sum (`over`) who stands under them. So what is seen and what hurts are one thing, for 1 creature's worth of work.

**Changed from the plan while building**
- The middle bell of his ground stands at (-7, -16), not in the middle: he and the chest need the grass there. The chest rises at (4, -14).
- A bell's warning is 14 ticks before they leave the storm, about 2.5 seconds before they reach the middle. The Drover's own calls give 46, a road by itself 58.
- He knows the roads he has called himself and steps aside from those in every phase. Only the bells he does not look at until the second.
- Leaping into the saddle he takes the place just before the herd's first beast. Out in the storm nobody can hurt him; he is gone for about three seconds.
- When both areas are quiet the herd runs once over the middle of his ground, and he stands there when the dust is down.
- The hold's wagon has no body: hunters can walk through it.
- The gold prints of the ending burn only on the two roads that lead north.

**Numbers for play to settle:** 17% health for a hunter under the herd, 50% for dogs and hands, 15% for a Thunderhead, 4% for the Drover; bells silent for 480 ticks; 400 to 480 ticks between runs by itself.
