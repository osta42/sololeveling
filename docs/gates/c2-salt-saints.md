# Gate c2: The Salt Saints

Rank C. Lord: **The Carver** (new, ours). Picture: `docs/shots/gates/worlds/c2-salt-saints.png`. Drawing: `c2-salt-saints.svg` / `.png`. Every choice here is Claude's default, for the owner to change.

A salt mine as large as a village, because it is one. The miners cut away the rose-coloured salt and left pillars, ways and little houses. In the streets people wash, eat, mend and play, and all of them are salt. In the end wall sleeps a woman's face, thirty blocks high, and half of it is still rock.

## Story
- There was a village over this mine. One spring the salt was taken from under one house too many, and it all went down in a night: the well, the street, the table set for a wedding. One man was below at his work and lived.
- He began to carve them, so that nobody should forget them. Not as saints: as they were on the last evening, a tub, a hoop, a game of dice. People who found the mine later called them the Salt Saints. He never did.
- When he finishes a face, the figure gets up. But it is not them. It does the one thing he remembered, over and over, and strikes at whoever comes near. So he makes the next one better.
- Each face took a little of his own. He has none left. The last one, hers, he cannot finish: he no longer knows it.
- The place wants what he will not give it: to be let go. Salt has only one way to forget, and that is water.

## The rule of the place
**What has a face gets up.** A figure without a face is a figure. A figure with one is asleep.

Every unfinished figure shows how far it is by **how much of it is out of the rock**, from the top down. The free part is pale and has light in it, the rest is dark raw salt:

| Stage | What is seen | Blows to break it |
|---|---|---|
| 0 | a dark raw block as high as a man | 5 |
| 1 | head and shoulders are out, pale; the head is smooth | 5 |
| 2 | out to the hips, and the hands hold their tool | 4 |
| 3 | out to the feet, light beats in the chest; only the face is missing | 3 |
| 4 | the face is there: it steps down | it is a creature now |

Strike it to break it. Any blow counts one, whoever strikes. Each crack shows and sounds.

**Hands** (creatures, below) bring figures on by a stage every 5 seconds, so hunters learn it in the first area, before they meet him.

## Layout
100 by 98 blocks, 50 high, all under one roof of rock. x east, z south. Everything goes down. Hunters arrive high in the south and look north over the roofs of the village: at the far end, over a wall of salt, the sleeping face with light on it.

| Place | Middle | Size | Floor |
|---|---|---|---|
| The Gallery (way in) | 0, 42 | 6 round | 10 |
| First area | -26, 14 (arrangement 1: 26, 14) | 30 by 28 | 2 |
| Second area | 26, 6 (arrangement 1: -26, 6) | 30 by 28 | 0 |
| The Workshop | 0, -26 | 54 by 32, roof at 30 | -2 |
| His room (side way) | 0, 19 | 8 by 8 | 1 |

| | Arrangement 0: Washing Day | Arrangement 1: The Wedding |
|---|---|---|
| First area | The Washing: tubs, lines of sheets, a well | The Long Table: a table for twelve, half of them seated, dice, a cradle |
| Second area | The Long Table | The Washing |
| Way | west, then east under the arch, north | east, then west under the arch, north |

Ways are 6 wide, falling by half steps. The mass between them is left standing 5 to 9 high, with house fronts cut in it: doors, sills, windows with light behind.

**The Workshop in the fight:** an oblong hall, flat, nothing on the floor but **eight places for figures** in a ring 9 to 18 blocks from the middle. The face fills the end wall behind him. Two narrow bands of rose glass run along the floor: gutters, dry until the ending. Heart and chest: 0, -2, -22.

## Blocks and light
Ground, walls, roof, pillars, houses and the great face are real blocks.
- Salt in bands: white terracotta, stripped cherry wood, pink terracotta, calcite, a little granite. Raw salt: red terracotta and granite. Paving: polished granite, smooth quartz, cherry planks. The face: smooth quartz and white terracotta; brows, lids and lips pink and red terracotta.
- **Lit from within:** veins of pearlescent froglight behind pink stained glass, in walls, pillars and windows. No torches. One miner's lantern in the Gallery and one in his room, the only yellow light besides his brow.
- Colours: rose, white, dark red. He is the only dark green and blue thing. **Warnings are turquoise with a white line**, since red would be lost here.

## Carved pieces
| Shape | What |
|---|---|
| `wash`, `lines`, `table`, `dice`, `hoop`, `cradle`, `mender` | people at ordinary things, faceless |
| `raw_baker`, `raw_washer`, `raw_porter` | an unfinished figure of each trade, with its rock in four pieces |
| `crystals` | what closes the way to him (purge) |
| `spring` | a stone basin with sweet water: what a hold defends |
| `portrait` | the hidden thing |
| `baker`, `washer`, `porter`, `chipling`, `hand`, `likeness`, `carver` | creatures |

## Creatures
Levels, twists and numbers come from the base. All warnings 12 ticks or more; blows with a thing held can be parried.

**Neighbour** (1.1 health, 2.1 high), of three trades with their own look and blow. Asleep they stand at their work among the faceless.
| Trade | Attack | Warning | Blow | Way back |
|---|---|---|---|---|
| Baker | Peel | 14 | a thrust with the long shovel, 4 long, 0.8 | 22 |
| | Flour | 22 | cone 5 long, 70 wide, 0.6, feet slowed 1.5 s | 30 |
| Washer | Wet sheet | 16 | round her, 200 degrees, 3.2, 0.8 | 24 |
| | Wring | 20 | ring of 1.8 at a hunter's feet up to 6 off, 0.8 | 26 |
| Porter | Sack | 26 | lifts it over his head, ring 2.2 before him, 1.4 | 40, bent over |
| | Shoulder | 18, red lane 6 long | runs down it, 1.0, thrown 3 back | 26 |

**Chipling** (0.4 health, 0.9 high): what falls from his chisel and gets up too: a thing of splinters on four legs. Leap 13, 0.5; a parry breaks it.

**Hand** (1.6 health, 1.7 high): he needed help and carved himself hands. It walks on its fingers and holds a chisel between two. It leaves hunters alone while there is a figure to work on: one stage every 5 seconds, and it stands with its back to you. Struck, or with nothing left to do, it fights: **Stab** 14, 0.8; **Flick** 20, cone 3.5, 0.6, thrown 5.

**The Likeness** (elite, 6 health, 3 high): a woman he has carved a hundred times and never right. Three faces turn about her head, one is cracked. **Shawl** 16, 200 degrees, 3.8 long, 1.0. **Faces** 26: the three masks fly up and fall on three places 5 ticks apart, ring 1.7, 0.9. **Embrace** 30: arms open, she walks to you; 2.6 before her, 1.5; a parry opens her for 2 s.

For one hunter: first area 2 Neighbours, 3 Chiplings, 1 Hand, 2 unfinished. Second area 2 Neighbours, 2 Chiplings, 1 Hand, the Likeness, 2 unfinished. Nobody awake beyond `most()`; whoever gets up from the rock pays nothing.

## The Carver
5 blocks high, bent. A miner's coat, blue-black, a green leather apron white with dust, salt grown over his shoulders like snow on a roof. Under the miner's lamp there is no face, only a smooth place, and a beard of hanging salt. A mallet like a barrel in the right hand, in the left a chisel as long as a spear. On his back a frame with **two more hands** of salt, folded until the second phase.

**He carves.** In the Workshop stand eight blocks, some begun. Every 13 seconds or so he leaves you, walks to the figure that is farthest along and works on it: a stroke of the mallet every 24 ticks, one stage each, two strokes, three in phase 2. His back is turned. So, each time, one of these:

| You | What comes of it |
|---|---|
| strike **him** | he does not turn round, and takes a quarter more; but the figure goes on two stages, and one that is done fights you |
| break **the figure he works on**, stage 0 or 1 | it is gone. He turns on whoever did it: **Grief** |
| break it at stage **2 or 3** | he falls on his knees among the pieces, open for 3 seconds and a quarter more. The later, the better, and a stroke too late it gets up |
| break **another** while he works | one less to come. He hears it: Grief |

No more than three stand up against one hunter (one more for each other): then he fights instead. A figure that is broken leaves chips. When nothing is left to carve he stands before the empty places for 5 seconds with hanging arms, open, once a phase.

| Attack | Warning | Blow | Answer | Way back |
|---|---|---|---|---|
| Chisel and mallet | 15, then 20 | sweep of the chisel, 5 long, 150 wide, 1.0; the mallet, ring 2.3 before him, 1.5 | parry the first, step off the second | 28 |
| Drive | 28: he sets the chisel on the floor, a turquoise line runs out | a crack 14 long, 2 wide opens, 1.1; phase 2 three of them like a fan | step aside, between them | 30 |
| Shavings | 24, he draws the plane back | cone 8 long, 70 wide, 0.8, two bleeding | behind him | 28 |
| Setting | 24 each, three one after another | rings of 2 where a hunter stands; 0.7, and salt holds the feet for 2 s | keep walking | 24 |
| Grief (only when a figure was broken) | 24, both hands to his head, then a lane 12 long | he runs it, 1.3, thrown 4 | step aside; he runs past and is slow to turn | 34 |

Phase 2 (half health): the two hands on his back unfold. **He carves two figures at once**, three strokes, and four new blocks push up from the floor where places are empty.
Phase 3 (red gate only): the hands work on by themselves while he fights: one stage every 6 seconds on the figure nearest to him.

A party: one keeps him, one breaks. One hunter: choose. He walks slower than a hunter does.

## Clears and twists
- **Purge:** both areas, then the crystals over the way to the Workshop burst. He stands with his back to you, before her.
- **Hunt:** he is loose in the village from the start, few others are about (3 and 4). He uses the unfinished figures of the areas. At a new phase he draws back to the Workshop. The base's ambushes apply.
- **Hold:** the Sweet Spring in the first area, the only water that is not salt. Neighbours want it stopped up. Four unfinished figures stand round it, and Hands come with the waves to finish them. He comes last.
- **Darkness, healing, burst on death, time limit:** as the base does them; with a time limit, the last three minutes drip. **Double elites:** two Likenesses.

## Red gate
The light in the salt is deep red, the white is the colour of old teeth, and all blocks in the Workshop begin one stage farther. Third phase as above.

## The ending: the salt weeps (13 s)
| Seconds | What |
|---|---|
| 0 to 3 | He lets go of the mallet. He puts his hand over the nearest face and wipes it smooth. A drop falls, then another |
| 3 to 6 | Water runs down all walls. The gutters fill, from the end wall to the door |
| 4 to 9 | **The great face smooths away**: chin, lips, lids, brow, row by row, until there is only a pale wall, wet and shining. The figures in the streets sink into soft posts |
| 9 to 13 | The red goes out of the light. It is only a cave, pale as morning, and quiet. The chest rises |

After a hold it is the same, seen from the village.

## The hidden thing: a portrait
Off the way under the arch is one room with a wooden door frame, a wooden bed, a wooden chair: his own. On the table stands a little figure, and it is of **wood**, carved by somebody else, badly, with much love: a man with a broad nose who laughs. It is the only face in the place that was finished and stays still. Take it: one piece of the gate's spoils. And when he dies, the smooth place under the lamp has that face.

## Stone and sounds
Stone: calcite, pink terracotta, stripped cherry wood. Rose dust drifts out of it. Sounds are the game's: calcite and stone for the chisel, wood on metal for the mallet, amethyst when a figure is done, drips. When he is not near you hear the mallet.

## What must not look like
The descent has a hall of statues. Here nobody stands on a foot in a row: they are in the street, sitting, bending, holding. And nothing here turns, shines a beam or lies under the sky, as in c1.

## Checks without a game
Both arrangements: count, walk to heart, anchor, all groups and his room; large creatures fit; all shapes at every stage and in each attack; all views; the wall before and after the ending.

## As built
Files: `GateC2.java`, `GateC2Place` (blocks), `GateC2Shapes` and `GateC2Bodies` (carved pieces), `GateC2Fight` (figures, stages, manners), `GateC2Creature`, `GateC2Folk`, `GateC2Carver`, `client/GateC2Art`, `assets/gatec2/`. About 31,000 blocks and 3,400 boxes.

What differs from the plan above:
- No `icicles` piece: the teeth in the Workshop's roof are blocks.
- The end of the way under the gallery's rail is one fence high, so that the face is seen from the first step.
- In a purge, and in a hunt from his second phase on, the Carver works only on the figures of the Workshop; in a hold only on those about the spring. He does not walk off through the village in the middle of the fight.
- If fewer than three blocks stand near him, a new raw one pushes up about every 25 seconds, so there is always work for him and always a choice for hunters.
- In a hold, each wave may bring up to two new blocks about the spring; from the fourth wave on they begin one stage farther.
- While he dies the mallet falls and stays lying; the wiping hand is his bare right one, over his own smooth face, and not over a neighbour's.
- The unfinished figures sink with the street people when the salt weeps.
- Nobody digs in the walls, the floor or the Workshop: the salt is a thin shell. What stands in the streets may be taken apart.

Checked without a game: both arrangements in all three clears (blocks, limits, way to heart, anchor, chest and every creature, large bodies), every shape and stage, every creature's attacks, all views, the red light (by a switch, for the picture only), and the end wall before and after the weeping.

Only a game can show: whether four strokes are the right time to choose in; whether five blows are too many while he turns; how the warnings read on rose floors; the pace of the three clears; how the face washes away row by row; sounds and their loudness.
