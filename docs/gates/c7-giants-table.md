# Gate c7: The Giant's Table
Rank C. Two tables pushed together, 97 x 118 blocks, a candle 50 high. Lord: **Crumb, the Rat King**. Planned and built 2026-12-26; section 15 says where the building differs from the plan. Drawing: [c7-giants-table.svg](c7-giants-table.svg) ([picture](c7-giants-table.png)). Look: `docs/shots/gates/worlds/c7-giants-table.png`. Everything here is Claude's default, for the owner to change (section 14).

**How to read the numbers.** Places are (x, z) from the middle, or (x, y, z): x east, z south, y 0 is where feet stand on the cloth. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level. Power is the share given to `power(...)`.

## 1. In one paragraph
Hunters stand inside a teacup that has been knocked over, and look out of its mouth as if out of a cave. Outside is a white plain with red flowers as long as a horse: a tablecloth, and its stitches. A cake stands there like a hill. A loaf stands there like a cliff, and something has bitten doors in its slices. Beyond a deep crack, where two tables were pushed together because so many guests were asked, stands a candle as high as a tower, and behind it a chair for somebody very large. The chair is empty. All chairs are. The feast was laid and nobody came, the candle was never blown out, and so it is still that evening. The mice moved in, and the greediest of them found a ring and called himself a king. The flame leans over from time to time, slowly, as if somebody were breathing close by. When it does, the table is dark for a few seconds, and what lives on it grows brave. At the end the breath comes nearer, and somebody blows out the candle.

- **The story, told by things only.** Nobody says who laid the table, and nobody is seen. There are hints for those who look. The cloth is stitched with **mice**: somebody liked them. One slice of cake was cut and set aside on a small plate, and it is the only thing here nobody has gnawed. In the hollow of the cheese is a second table, laid with great care, **the right size for a hunter** (section 12). Crumb's crown is a ring. It was laid beside a plate, and he took it. In the dark at the end the ring is taken back.
- **Not s1, the Giant's Anvil.** There: black iron, fire from below, islands on chains, tools that fall when called, a maker who left his work. Here: white linen, candle and blue evening, one wide plain with things on it, soft and sweet things, and somebody who has **not** left. The way is not opened by a falling bridge: the bridges lie open from the start, and it is the Lord who is covered, by a dish cover.

## 2. The gate's one rule: the flame breathes
The whole place lives in the rhythm of the candle. It is the same for all creatures and for the Lord, so it is learnt in the first fight.

| Part | Ticks | What is seen and heard | What it does |
|---|---|---|---|
| **Steady** | 360 | Warm light, long shadows | Creatures are mice: they keep a distance, come one or two at a time, go home after a bite |
| **Breath** | 24 | The flame leans to the north, toward the chair. A long breath in | The warning |
| **Low** | 70 | A breath out. The flame lies down, small and blue. Only eyes shine | **Bold:** eyes red, all awake ones come at once, rests between attacks are halved. No creature begins its heaviest attack in the first 20 ticks |
| **Flare** | 46 | The flame leaps up, twice as high, white | **Dazzled:** whoever is not in an attack covers its eyes for 40 ticks (`COWER`). All creatures take a quarter more from every blow |

One round is 500 ticks (25 seconds). It begins with the seal; the first breath comes after 15 seconds. The fight asks: live through the dark, strike in the flare. Under the Lord's second phase the candle has been gnawed and the rounds are shorter (section 8). Told by `stage.mood`: `STEADY`, `BREATH`, `LOW`, `FLARE`. The ground stays readable in the low part: the light never falls under 45% of the usual.

**The second thing to learn is where one stands.** Cloth, icing and cake are **soft**: something moves under them. China, silver, wood, biscuit and bread are **hard**: nothing comes up through them.

## 3. The place
| Mark | Piece | Where | y | What it is |
|---|---|---|---|---|
| A | **The cup** | axis along z at (0, 47), radius 9, mouth at z 41 | 0 | Knocked over, white with a blue rim and a blue band. Entry (0, 0, 47). Its handle stands out to the east; tea has dried in a brown ring where it lay. Safe |
| B | **The near table** | x -48..48, z 4..56 | 0 | Linen. The open middle, x -13..15, is the way |
| C | **The cake** | middle (-28, 22), radius 13 | 10 | Two layers of cream, one of jam, icing on top, strawberries round the rim, five striped candles. **Arrangement 0:** a slice is gone, and its cut is a stair 7 wide from (-15, 22) up to (-25, 22). **1:** whole, no way up |
| D | **The board** | x 18..44, z 10..38 | 2 | Oak, with a stair for an edge. A loaf 14 long at the north-east. **1:** four slices stand across the board like walls, each with a bitten door 4 wide. **0:** they lie in a fallen row at its east side |
| E | **The last slice** | (0, 24), plate radius 6 | 0 | A small china plate let into the cloth, a slice of cake on it, 3 high. The only thing untouched. **It is what a hold is about** |
| F | **The crack** | z -8..3, all of x | - | 12 wide, both cloths hang into it. Below: a floor, very far down |
| G | **The spoon** (arrangement 0) | x -30..-26, z 10 to -14, then its bowl | 10 to 0 | From the cake's north rim down over the crack. Handle 5 wide, half steps only |
| H | **The knife** (arrangement 1) | x 20..24, z 14 to -16 | 2 to 0 | From the board over the crack, blade 5 wide, half steps only |
| I | **The far table** | x -48..48, z -62..-9 | 0 | The Lord's |
| J | **The dish** | middle (0, -30), radius 16 | 0 | Silver, let into the cloth. **Heart** and chest (0, 0, -30). Hard: nothing comes up here |
| K | **The candle** | middle (0, -53), radius 5, dish radius 8 | 3 to 43 | A tower of tallow, lit from inside at the top. Its flame is 13 high, so the whole is 56 |
| L | **Two jellies** | lime: (30, -24), radius 8; honey: (-29, -42), radius 6. Arrangement 1 mirrors both | 1 to 8 | Turned out of moulds: `slime_block` and `honey_block`. They bounce, and they stop a rat |
| M | **The tilting spoon** | (-18, -34) in 0, (18, -34) in 1 | 0 | A teaspoon over a walnut, 12 long: a seesaw |
| - | Wine glass; bottle | (39, -53); (-38, -55) | to 34; to 48 | Red wine half way up; dark green, with an empty label |
| - | Salt, pepper; cheese; grapes; sugar, peas, biscuits | (-20, 46), (-30, 48); (34, 47); (-40, 44); about | to 14; 9 | Towers with silver caps; section 12; heaps; steps and cover |
| - | Chairs | faces at x ±60, z 28 and -32; the great chair at z -78 | -26 to 46; to 72 | Dark oak. The great one has red cloth and brass studs, and is empty |
| - | Room | window in the west at x -112, dresser in the east at x 112, boards at y -57 | - | Drawn. Blue dusk in the window: the only other light |

- **From the cup** (eyes at y 1.6). *Near:* the white rim with its blue band all round the picture. *The fight:* the plate with the slice, cake to the left, loaf to the right. *Far:* beyond the crack the silver cover shining, the candle over it, the great chair. **The great thing is the candle.**
- **Bridges** have no rail and need no jump; slopes are half steps. A fall below y -12 costs a tenth and sets the hunter back.

### The two arrangements
| | 0, "Up the cake" | 1, "Through the bread" |
|---|---|---|
| Way | Cup, middle, the cut in the cake, over the icing, down the spoon | Cup, middle, up the board, through four bitten doors, over the knife |
| Area 1 | The middle, round the plate: open, with sugar for cover | At the cake's foot and among biscuits, west of the plate |
| Area 2 | The icing, 26 across: open sky, soft ground, five candles | Four rooms between slices: narrow, hard ground, straws at the far end |
| Lies there but cannot be used | The knife, flat on the board | The spoon, flat beside the cake |
| Lord's ground | Lime jelly east, honey west, seesaw west | Mirrored |
| Feels like | A climb, then a slide down into the feast | A burrow, then a plank over a drop |

## 4. Materials, light, sky
| Part | Blocks |
|---|---|
| Cloth | `white_wool`, damask of `snow_block`; stitches `red_wool`; hem and folds down to y -26, two courses of `red_wool` near the foot |
| Cup, plates | `white_concrete`, `smooth_quartz`, rim and band `blue_concrete`, `light_blue_concrete`; tea `brown_terracotta` |
| Cake | `smooth_sandstone` and its stairs, cream `smooth_quartz`, jam `red_concrete`, icing `snow_block` and `white_concrete`, strawberries `red_concrete` with `lime_concrete`, candles `pink_concrete` and `white_concrete` with a real lit `candle` |
| Bread, board | crust `brown_mushroom_block`, inside `end_stone`; `stripped_oak_wood`, `oak_planks`, `oak_stairs` |
| Silver | `light_gray_concrete`, rings of `iron_block`, slopes `smooth_stone_slab`. Knife's handle `dark_oak_planks` with `gold_block` |
| Candle | `mushroom_stem`, runs of `bone_block`, the lit top `ochre_froglight` behind `mushroom_stem`; dish `waxed_cut_copper` and `gold_block` |
| Jellies | `slime_block`; `honey_block`; plates `smooth_quartz` |
| Cheese, grapes, wine, bottle | `sponge` in a rind of `red_concrete`; `purple_concrete`; `FloorBlocks.CLEAR_ICE` round `red_concrete`; `green_concrete`, label `smooth_sandstone` |
| Chairs | `dark_oak_planks`, `stripped_dark_oak_log`; `red_wool`, `gold_block` |

**Accent: candle yellow, `#ffd58a`.** b1's gold covers walls and floor; here it falls on white. **Warnings are plum, `#b030ff`**: it stands out from linen, silver and candle light alike. **Light:** unseen lights 12 at y 4 over all ground, 15 round the candle. They never change; the breath is in `light()`. **`light()`:** steady: red 0.44 + 0.78 lit, green 0.40 + 0.62 lit, blue 0.42 + 0.42 lit. Low: 48% of that, bluer. Flare: 125%, whiter. After the end: blue, 0.30 / 0.38 / 0.58. **`fog()`** `#15110f`, near 60, far 240. **Sky:** no sky, a room at night: `dome` from near black below to warm brown at the height of the flame and black above. **Red gate:** the wine has been spilt: fog `#1c0a0c`, the flame burns red.

## 5. Carved models
| Shape | Size, blocks | In view | Moves | Boxes |
|---|---|---|---|---|
| `hall`: window with curtains, dresser with plates, floorboards, finials and studs of the chairs, beads round the dish, runs of tallow, cup's handle, cherry stalks, crumbs | whole room | 1 | Curtains | 1,100 |
| `flame` with wick and smoke | 14 high | 1 | All: leans, lies down, leaps, goes out | 90 |
| `cloche`: the dish cover | radius 8, 11 high | 1 | Lifts off, up into the dark | 260 |
| `slice`: four parts, one goes with each quarter of the anchor | 3 | 1 | Bites | 60 |
| `seesaw`: teaspoon and walnut | 12 | 1 | Tips | 50 |
| `ring`: the crown, off his head | 1.6 | 1 | Rolls, settles, is gone | 30 |
| `kingfork`: his fork, stuck in the dish | 7 | 1 | Shivers | 16 |
| `gob`: hot tallow falling | 1 | up to 7 | Falls, flattens | 14 |
| `setting`: the little table in the cheese | 3 | 1 | - | 60 |
| Nibbler, Thimble, Straw, Underling, Corkscrew, Crumb | - | up to 8 | All | 60, 130, 110, 120, 260, 420 |

About 9 things and 8 creatures at once, 5 and 8 moving. All together about 2,800 boxes.

## 6. Creatures
**15 for one hunter**: 6 Nibblers, 3 Thimbles, 3 Straws, 2 Underlings, 1 Corkscrew. All mice and rats, each dressed in something from the table, each known by its outline: **small dots, an egg cup with a pike, a long pipe, a moving lump, a screw.** All follow the flame (section 2). At most 6 awake for one hunter.

### Nibbler, weak: health 0.5, speed 0.31; six. Job: flank
**Look.** A mouse, 0.8 high, round ears, a crumb always in its cheek. They run nose to tail. Asleep it is a curled ball. **Does.** Circles at 6 and goes round to the back of whoever it hunts. In the light at most two bite at a time.

| Attack | Warning, ticks | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Nip | Sits up, whiskers forward, squeak, 12 | 2.0, 80° | 0.5 | 45, runs off | Step back or parry: it rolls over, 40 | Yes | - |
| **Jump** | Flattens, tail up, 16 | leap of 5 | 0.6 | 70 | Sidestep: it slides on its belly, 25 | Yes | - |

### Thimble, soldier: health 1.2, speed 0.24; three. Job: guard
**Look.** A stout rat, 2.0 high, a dented silver thimble for a helm down to the eyes, a coat button as big as its chest for a shield, a pin for a pike. **Does.** Stands between hunters and its Straws. From the front the button stops 70% of a blow. From behind, while it is up from a parry, or dazzled: nothing.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| **Pin** | Draws the pike back along the button's rim, 14 | 3.8, 40° | 0.8 | 40 | Step to the side, parry | Yes | Bleed |
| Button | Ducks behind it, two stamps, 16 | 2.8, 110°, throws 4 | 0.6 | 60 | Parry: the button swings wide, **open 50** | Yes | - |

### Straw, soldier: health 0.9, speed 0.25; three. Job: shoot
**Look.** A thin vole, 1.7 high, carrying a drinking straw with a red stripe, twice its length, and a peapod on its back. **Does.** Keeps 9 to 15 away with a clear line, changes its place after every volley. Closer than 5 it hops back 5, once in 8 seconds.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Pea | Fills its cheeks, straw goes up, 14 | 18, splash 1.2 | 0.7 | 50 | Step aside or parry | Yes | - |
| **Podful** | Stands on its toes, cheeks twice as wide, three rings, 24 | three peas, 3 apart | 0.5 each | 140 | Between two rings, or hide behind sugar | Yes | - |

### The Underling, heavy: health 1.6, speed 0.30; two. Job: burrow
**Look.** While it hunts, only **a lump under the cloth** with a crease running behind it. Then the cloth stands up, and in it is a long weasel-thin rat with pale eyes, wearing the linen like a hood. 1.8 high when up. **Does.** Runs under soft ground; a blow at the lump does a third. It cannot come up through anything hard: it circles the edge of the plate and waits. After 8 seconds of that it comes out and walks, open.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| **Up** | The lump stops under you and swells, ring, 22 | ring 1.8, throws up and 3 | 1.0 | **50, sits out of its hole** | Leave the ring, or stand on something hard | No | - |
| Bite | Out of the hole, head back, 13 | 2.6, 100° | 0.7 | 30 | Parry: stays up 40 longer | Yes | Venom |
| Down | Pulls the cloth over its head, 16 | - | - | 40 | Strike now | - | - |

### The Corkscrew, elite: health 6, speed 0.27, bar red; one. Jobs: charge, leap
**Look.** A lean black rat 3.2 high in half an eggshell for a cuirass and the other half, with its jagged edge up, for a helm; a corkscrew as long as itself held like a lance, wooden grip under the arm. From 30 blocks: a knight with a drill. **Does.** Stays at the back, at 8 to 12, comes in along a line, goes out again.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Jab | Quarter turn of the screw, 14; twice | 4.2, 50° | 0.6, 0.6 | 45 | Parry either | Yes | Bleed |
| **Drill** | Sets its feet, the screw begins to turn, lane 14 long, 24 | charge of 14 | 1.3, throws 5 | **50, the screw is stuck** | Sidestep, or parry: it is spun round, 60 | Yes | - |
| **Bottle** | Plants the screw, vaults, comes down screwing, ring, 28 | ring 2.6 | 1.4 | **45, stuck** | Leave the ring | No | Dent |

**How they work together.** Thimbles hold the front while Straws shoot over them: go round, and the Nibblers are there. An Underling makes hunters go to hard ground, which is where the Corkscrew's lanes lie. In the dark all of this happens at once; in the flare none of it does.
**Sounds:** the game's own, pitched: rabbit, fox, silverfish and bat voices; `block.wool.*` under the cloth; `block.chain.step`, `item.trident.*` for metal. **Deaths:** each lies down and leaves what it wore: the thimble rolls, the button spins and settles, the eggshell cracks, the cloth sinks flat.

## 7. The fight
### Groups
| Area | Arrangement 0 | Arrangement 1 |
|---|---|---|
| 1 | Round the plate: 4 Nibblers (-5, 18), (6, 17), (-7, 28), (8, 30); 1 Thimble (0, 15); 1 Straw (3, 9); 1 Underling (-9, 12) | At the cake's foot: 4 Nibblers (-9, 14), (-6, 30), (6, 28), (9, 15); 2 Thimbles (-3, 14), (4, 13); 1 Straw (0, 8); 1 Underling (10, 22) |
| 2 | On the icing: 2 Nibblers (-24, 16), (-24, 28); 2 Thimbles (-28, 18), (-28, 25); 2 Straws (-34, 15), (-34, 28); 1 Underling (-36, 22); 1 Corkscrew (-30, 13) | Between the slices: 2 Nibblers (26, 30), (34, 30); 1 Thimble (27, 25); 2 Straws (24, 16), (28, 14); 1 Underling at the board's foot (15, 20); 1 Corkscrew (22, 20) |

A group wakes when a hunter is within 13 of one of them on about its height, or strikes one. No more than `stage.most()` are awake: the rest wait and come as places fall free. If nothing is awake for 20 seconds and a hunter has left the cup, the next group wakes and comes.

### Purge, about 10 minutes for one hunter
**0:00** the cup: nothing but the flame and small feet. **0:20** area 1; the first breath comes in the middle of it. **2:30** the climb, or the bread. **3:00** area 2 with the Corkscrew. **5:30** the last one falls: far over the crack the silver cover **rattles**, once, and a line of light runs round its foot. The bridge has been open all the time; whoever crossed early found a closed cover. **6:00** a hunter comes within 18 of the dish: the cover lifts straight up into the dark, and nobody is seen lifting it. Under it, where the roast should be, sits Crumb. He has been eating. **6:10 to 10:00** the Lord. Then the ending.

### Hunt
No cover: it leans against the wine glass. Crumb is loose on both tables from the start; the base brings him out beside hunters who have lost him. With him: area 1's Nibblers and Straw, area 2's Corkscrew and one Thimble; nobody has to kill them. When he turns to his second phase he draws back to the dish (`stage.move`), and the hunters go after him.

### Hold
**The last slice**, `anchor` (0, 0, 24) in both arrangements. Rats have eaten everything else on two tables. As the anchor falls, bites are missing: a quarter of the slice goes with every quarter of the anchor. Four waves, five in a red gate. The first shows one side, later ones come from two: 0: from the cake's foot (-14, 34) and up over the west edge (-12, 6); 1: from the board (15, 34) and (12, 6).

| Wave | One hunter | Asks |
|---|---|---|
| 1 | 4 Nibblers, 1 Straw | They run for the cake, not for you |
| 2 | 2 Thimbles, 2 Straws, 1 Nibbler | Break the front, or go round |
| 3 | 1 Underling, 4 Nibblers | Stand on the plate: it is hard |
| 4 | 1 Corkscrew, 1 Thimble, 2 Straws | Its lane must not end in the slice |
| 5, red | 1 Corkscrew, 2 Underlings, 2 Nibblers | All of it |

Then Crumb comes for it: a hand over the edge of the table at the crack, then a crown, then all of him, at (0, 0, 7). He fights round the plate. The seesaw and jellies are far off; here sugar lumps and the plate's rim stop his run (stuck 45). The chest rises at (0, 0, 14).

### Twists
The base does them all. **Darkness:** the low part lasts as long as usual, the light is the base's. **Double elites:** a second Corkscrew, 5 to the side. **No natural healing, time limit:** nothing of ours. A hold never has a time limit.

## 8. The Lord: Crumb, the Rat King
- **Look, as in the picture.** 5.2 high to the crown, 3.4 across. A fat brown rat on his hind legs, bent over his belly. A checked napkin for a mantle, knotted at the throat. A blue button for an order. On his head a gold ring with a white stone, which he has to wear between the ears. In his right hand a silver fork, longer than he is. His tail runs out into **a knot**, and in the knot are the tails of five small rats, his court, who go where he goes. Hitbox 2.4 x 4.8; in phase 2, on four feet, 2.8 x 2.9.
- **Who he is.** A mouse that ate for an age and was never sent to bed. He is vain, greedy, a coward in the light. He keeps the candle burning, since the feast is his as long as it burns.
- **Entrance.** The cover lifts, he goes on chewing for a second, sees the hunters, wipes his mouth on the mantle, picks up the fork. 60 ticks.
- **Phases.** Two (three in a red gate). Numbers: `lord(Rank.C, 1.6, 0.27)`.

### Phase 1, the King
| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| **1 Fork** | Fork back at the hip, prongs ring, 18; second thrust 14 later | 6.2, 36° | 0.8, 0.9 | 40 | Stand beside him. **Parry the second:** the fork rings in his hands, open 50 | Yes | Bleed |
| **2 The knot** | Drags his court round him, they squeak, 26; low sweep, then a second the other way 16 later | 5.6, all round | 0.9, 0.9, throws 7 | 45 | Get out after the first, or parry. The court is dizzy: he sits down to sort them, open 45 | Yes | - |
| **3 Scurry** | Fork across his back, down on four feet, scrapes; lane 3 wide, 24 | run of 24 | 1.3, throws 8 | 30 | Sidestep. **Into jelly: stuck, open 80.** Into the candle's dish: open 50 and tallow falls | Yes | - |
| **4 Sugar** | Goes to the tilting spoon, sits in its bowl, three lumps, a ring for each, 26 apart | anyone, 60 away; ring 2.2 | 1.0 each | 20 | Leave the ring. **Strike the raised end:** the spoon throws him instead, and he lands on his back, **open 90** | Yes | Dent |
| **5 Tallow** | Beats the dish with his fork, the candle shakes; 5 rings, 30 | rings 1.9; hot for 3 s | 1.0; 0.12 | 40 | Leave the rings; the gobs lie there as cover afterwards | No | Burn |

One hunter reaches the raised end of the spoon in time if they go when he sits down. A party does it with one while the others draw the sugar. That is the attack a party handles better.

### The turn (50 ticks)
At half health he throws the fork (it sticks in the dish and stays there, shivering), bites through the knot, and his court runs off in five directions. He drops on four feet. The crown slips over one ear. He runs once round the candle and gnaws its foot, and from now on **the flame breathes faster: 230 steady, 24, 90 low, 46.**

### Phase 2, the Rat
| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| **6 Three bites** | Belly down, teeth, 16; then 10 and 10; a dash of 4 with each, aimed anew | 3.4, 80° | 0.6, 0.6, 0.9 | 45 | Parry the third: he bites the silver, open 50 | Yes | Bleed |
| **7 Scruff** | Rears, jaws wide, two lines on the ground, 20 | lunge of 6 | 0.5; holds 34, shakes; thrown 8 for 0.7, at another hunter if there is one | 60 | Sidestep or parry. A friend's blow frees | Yes | - |
| **3 Scurry**, twice | 22, then turns and 16 | two runs of 20 | 1.1 | 45 | Jelly still stops him | Yes | - |
| **8 In the dark** | Only in the low part: he is gone, two eyes behind the hunter who stands alone, ring, 26 | leap, ring 2.8 | 1.4 | 45 | Leave the ring: he lands on his chin, open 45 | No | - |
| **5 Tallow** | He throws himself at the dish | as above | as above | 40 | as above | No | Burn |

**At the flare** he hides his eyes like any mouse, 40 ticks, if he is not in an attack. In both phases this is a gift to whoever counted. **His court:** at the turn, and once more at a quarter of his health, two of them (`stage.count(2)`) come back as Nibblers, without XP (`worthless`).
**Red gate, phase 3:** he takes the fork back. All of 1, 3, 6, 7, 8 and 5 with 7 gobs. The flame: 160 steady, 24, 90, 46.
**Small ground.** `throwing()` is 6. The dish is 32 across, the table 97 x 54: nobody is thrown off unless he scurries at the edge, and he aims his runs so that they end 5 inside it.

## 9. The ending, 17 seconds
| Second | What |
|---|---|
| 0 to 3.5 | He sits down, small all at once. The crown falls off. He lies down on his side, like something asleep |
| 1 to 5 | **The ring rolls** round the dish in a narrowing spiral and settles, ringing faster and faster, until it lies still at (0, 0, -22). (Hold: by the plate) |
| 5 to 6.5 | Silence. All along the edge of the light small eyes look out. Then a chair creaks, behind the candle |
| 6.5 to 8.5 | A breath in, long. The flame leans to the north, all of it, toward the chair |
| 8.5 to 9 | It stands up straight, quite still. The eyes go out, two by two |
| 9 | **Somebody very large blows out the candle.** The flame lies flat toward the hunters and is gone. The cloth ripples. Dark, and a red wick |
| 9 to 13 | Nothing but the wick and its thread of smoke. A chair is pushed back. In the dark a small clink of gold on silver |
| 11 to 15 | The window grows brighter, as eyes learn the dark: blue evening light over linen, silver and snow-white icing |
| 13 to 16.5 | Steps go away, slow and heavy, each softer; the wine trembles in the glass. A door |
| 17 | The chest rises. **The ring is not there any more** |

Nobody says a word, and there is no text. Nothing hurts anyone.

## 10. Red gate
The red gate of a C has a third phase (above) and a fifth wave. Wine has been spilt from the glass across the far table (a stain of `red_wool` and `pink_wool` is always there; the light makes it look fresh). No guest: those begin at rank B.

## 11. Sound and air
Background: small feet, now here, now there (every 5 to 9 seconds, at the edge of the light); the candle spits; every breath of section 2. Particles: a few motes of dust in the light (`white_ash`), smoke over the wick, `falling_honey` below the candle's rim. The breath in is `entity.breeze.inhale` at half pitch and `entity.player.breath` very low; the breath out `entity.breeze.shoot`, low and soft.

## 12. The thing to find
**A place for a guest.** The cheese stands in the south-east corner of the near table, behind the way in, its cut side turned away. On that side, low down, is a hole big enough for a hunter. Inside, somebody has set a table: a button for a plate, two pins for cutlery, a thimble of cider still warm, two walnut shells to sit on, and a birthday candle's stub for light. It is all the right size, and it was not done by rats. Whoever drinks from the thimble has found it (`stage.find`).

## 13. Building notes
- **Files:** `GateC7` (gate, clears, ending), `GateC7Place` (blocks, soft and hard, jellies, edges), `GateC7Shapes` (things), `GateC7Bodies` (creatures), `GateC7Rat` (the flame's rule), `GateC7Folk` (five creatures), `GateC7Crumb`, `client/GateC7Art`, `client/GateC7Moves`.
- **Blocks:** about 60,000 of 120,000. Table tops two thick, so that a hole dug by a hunter does not show the void at once. The cake, the loaf and the cheese are hollow.
- **May not be dug:** plates, dish, candle, both bridges.
- **Safe ground** for being set back: any top of either table, not a bridge.
- **The cover** is a carved shape with a ring of barriers in it, laid in `begin` and taken away as it lifts.
- **Order:** place, walk check, shapes, creatures, Lord, art, words.

## 14. Choices made, for the owner to change
1. Two tables and a crack between them, so that spoon and knife are truly bridges.
2. One rule for the whole gate: the flame breathes. It is also the hint of who is there.
3. Nobody is ever seen or named. The hints are kind ones: stitched mice, the slice set aside, the little table. The ring goes back to whoever it belongs to.
4. All creatures are mice and rats, told apart by what they wear.
5. The Lord sits under a dish cover, not behind a door.
6. Limes and honey for jelly, since the game's own blocks bounce and stick. A red jelly would need a new block.
7. The seesaw may be used by hunters against him.
8. Warnings are plum, not yellow or orange: those would be lost in the candle light.
9. What is defended in a hold is a slice of cake.
10. No guest and no side way, as the rank has none; the board or the cake that is not on the way can be visited, but nobody waits there.

## 15. As built: what differs from the plan above
Where this section and an earlier one disagree, this one is right.

- **Places.** The candle stands at z -54 and the far table goes to z -63. The board is z 9 to 39, the slices stand at z 36, 29, 22 and 15 and are 2 thick, their doors begin at x 19, 26, 19 and 26. The cheese is at (35, 48), the little table in it at (32, 47); salt and pepper at z 47 and 49; the tilting spoon at z -36. About 77,000 blocks of 120,000.
- **Groups.** Everybody stands on open ground: a few places moved by some blocks, and in arrangement 1 those of the bread stand in the rooms at x 21 to 28.
- **Every creature opens after a parry** of its own attack, for 30 to 60 ticks. The Straw's peas can be parried as anything thrown, but do not open it.
- **The Corkscrew's Bottle** can be stopped by nothing; it lands where the hunter stood when it leapt (tick 6), not where they are.
- **The Lord's turn** takes 70 ticks, not 50, since he has to reach the candle. In a hold he stays by the plate. His court runs off as two Nibblers for one hunter, not five.
- **Fork:** the second thrust comes 14 after the first, as planned, but only the second opens him.
- **Three bites** is also used now and then in phase 3.
- **Sugar lumps cannot be parried.** They land on rings, and a ring in the base cannot be parried. Dodge them, or strike the spoon.
- **Cold tallow is no cover.** The gobs lie flat and vanish; a carved thing in the base has no body.
- **Tallow** is only used on the dish or, by the run, at the candle; not in a hold.
- **The tilting spoon** has a red bow on its raised end, so that one sees where to strike. The bow is its own shape (`grip`), as is a lump of sugar (`lump`), and the red gate's flame (`redflame`).
- **Hunt:** if nobody crosses, the Lord comes over by the base's own rule. At the turn he goes home to the dish.
- **At the seal** the first breath comes after 300 ticks, later ones after 360.
- **The rattle** repeats every 13 seconds until somebody comes to the cover.
- **Sleeping creatures cannot be struck** (the base): a group wakes when a hunter is within 13, not by an arrow.
- **The bread** in arrangement 0: the fallen slices lie shingled on the board. Sugar is snow and smooth quartz, bread is the inside of a mushroom block.
- **In the dark**: his two eyes are a bone of their own (`stare`).
- **The ending:** the small eyes at the edge of the light are drawn by the hall; the window's light comes from second 11.8. All that still lives is gone as the ending begins.
