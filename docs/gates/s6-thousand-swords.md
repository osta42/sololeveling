# Gate s6: The Thousand Swords
Rank S. Lord: Aurec Thole, the Last Duelist (new, ours). 194 x 194 x 130 blocks. Planned 2026-12-26. Drawing: `s6-thousand-swords.svg` / `.png`. The look comes from `docs/shots/gates/worlds/s6-thousand-swords.png`. The rulebook gives the hill, the swords, "one man, no helpers, every blow can be parried and hurts" and "he bows". Everything else is Claude's default, for the owner to change (section 17). All names are placeholders.

**How to read the numbers.** Places are (x, z) from the middle: x grows east, z grows south, y is where feet stand. 20 ticks are one second. Health and damage "1.0" are an ordinary monster of the gate's level. In attack tables **at** is the tick a blow lands, counted from the start of the attack, and **power** is a share of that creature's own usual blow. "Reach" is in blocks, "arc" in degrees.
## 1. In one paragraph
A bare hill at evening. The sun stands on its rim, very large, and does not go down. The wind stopped here once in the middle of a gust: the dry grass leans to the east and stays so, and so do the ribbons on the swords. There are 999 swords, on every slope, one for everyone he beat. Those he beat are still here. They have no faces, only clothes of many lands, and each has one bright cut across the body. They practise, all day, the stroke that lost them their duel. The hunters go up through them: the yard, the still water or the white trees, the school he left, the shoulder of the hill. At the top is a round floor and in it a stone with a slot. No sword stands in it. A man kneels there with his back to the stair. He has kept that place for the thousandth, for whoever beats him. He gets up, turns, and bows a little. Then he takes a sword from the hill. **Not told, only shown:** he wants to lose. He has waited so long that the evening waits with him. When he loses he bows properly, all those he beat bow too, and the sun goes down.
## 2. Layout
One hill under the open sky. The way in is at the south foot. The Round lies two thirds of the way up, and north of it the hill rises 22 blocks more, thick with swords, with the sun behind them.

| Mark | Area | Where | Size | y | Purpose |
|---|---|---|---|---|---|
| A | The Foot | round (0, 86), radius 7.5 | 15 across | -27 | Entry (0, -27, 86). A broken round wall, open to the north. Safe |
| B | The Yard | x -19..19, z 51..73 | 38 x 22 | -24 | Area 1. Nine worn stones in three rows, cut practice posts, a gallery along the bank |
| C | The Mere | round (-50, 46), radius 14.5 | 29 across | -18 | Area 2 by the west. Still black water, a finger deep: one walks on it. A broken bridge, two bare white trees |
| D | The Grove of Sheaths | round (50, 46), radius 14.5 | 29 across | -18 | Area 2 by the east. Five white trees without leaves; scabbards hang in them, the ones their owners never needed again |
| E | The Old School | x -70..-44, z -4..14 | 26 x 18, 9 high | -11 | Area 3 by the west. A hall cut from corner to corner with one stroke. The upper half has slid two blocks and stands so |
| F | The Split Rocks | round (57, 5), radius 15.5 | 31 across | -11 | Area 3 by the east. Five rocks as big as houses, each cut in two, the faces smooth |
| G | The Shoulder | x -17..17, z 29..43 | 34 x 14 | -4 | Area 4. Paved, a row of stone lamps. Both ways meet here. The stair goes up behind it |
| H | The Round | circle of radius 20 at (0, 0) | 40 across | 0 | The Lord's ground. The empty place at (0, -9), two rings trodden bare, a low wall to the south |
| I | The Rise | north of the Round to z -88 | | 3 to 22 | Seen, never walked. More than half of all swords, and five as tall as towers |

**Room:** x -97..97, y -57..72, z -97..97. `entry()` (0, -27, 86), `heart()` (0, 0, 0), `chest()` (0, 0, -4), `lordReach()` 19, `fallBelow()` -50.

| Arrangement | 0: "by the west" | 1: "by the east" |
|---|---|---|
| Way through (gold) | Foot, Yard, Mere, Old School, Shoulder, stair, Round: about 205 blocks | Foot, Yard, Grove, Split Rocks, Shoulder, stair, Round: about 205 blocks |
| Side way | Grove and Split Rocks | Mere and Old School |
| Anchor of a hold | (0, -24, 60), in the Yard | (50, -18, 46), in the Grove |
| Hidden thing | above the Split Rocks, (79, -9) | above the Old School, (-79, -9) |

- **The side way joins the Shoulder too:** nobody has to turn back.
- **Ways** are 6 wide and climb half a block a step: nobody has to jump. The hill beside them can be climbed with jumps nearly everywhere. That is meant: hunters may leave the way, walk among the swords and find things.
- **The stair to the Round is closed in a purge** by a hedge of crossed swords (`WALL` in it), and opened in `opened`.
- **Edge.** The hill falls away at a radius of 88. `WALL`, 13 high, stands at 91. The Round has `WALL` round its north half and over its low wall, so nobody is thrown down the hill; the stair is its only door.

**From the Foot** (eyes at y -25.4, looking north). *Near:* the broken wall, two swords beside the path, grass that leans and does not move. *The fight:* the Yard's gallery and the row of novices, all cutting at the same moment. *Far:* the great wall of the Shoulder, two swords as tall as towers on both sides of it, the glow of a sun that is still hidden. **From the Shoulder** the sun is suddenly there, over the stair, with the swords black in front of it. **From the Round** it stands on the hill's rim between two giant swords, and he kneels before it.
## 3. Drawing
[s6-thousand-swords.svg](s6-thousand-swords.svg): both arrangements from above, the long section, the Lord with his swords and all creatures beside a hunter, the rhythm of every chain.
## 4. Materials, light and sky
| Part | Blocks |
|---|---|
| The hill | drifts of `still_sand` (ours: it does not fall) and `smooth_sandstone`, going over through `dripstone_block` and `packed_mud` into `coarse_dirt`; under it `packed_mud`, `coarse_dirt`, `rooted_dirt`, `dripstone_block` |
| Grass | ripe `wheat` in drifts, some `dead_bush`; carved tufts that lean east beside the ways |
| Ways | `mud_bricks`, `packed_mud`, `mud_brick_slab`; stair of `andesite`, `polished_andesite`, `stone_bricks` and their slabs |
| Round | `still_sand`, `smooth_sandstone`, spots of `dripstone_block`; the two trodden rings `packed_mud`; rim `andesite`, `tuff`; wall `stone_brick_wall`; the empty place `smooth_quartz_slab` and `polished_andesite_slab` |
| Yard | stones `smooth_stone` with a `polished_andesite` heart, posts `stripped_spruce_log` and `hay_block`, gallery `dark_oak_log`, `stripped_dark_oak_log`, roof `dark_oak_slab` |
| Mere | `black_ice` (ours: still water one can walk on), shore `tuff`, `mossy_cobblestone`, `andesite`, bridge `spruce_planks` |
| Grove | trunks `birch_wood`, their branches carved |
| School | posts `dark_oak_log`, panels `white_terracotta`, sill `stone_bricks`, floor in squares of `spruce_planks` and `stripped_spruce_wood` |
| Rocks | `andesite`, `stone`, `tuff`; the cut faces `polished_andesite` and `polished_diorite` |

**Colours.** The gate's own: old ivory `#e9e2cf`. **Accent: pale gold `#ffe9b0`**, the light in every old wound. **Warnings: crimson `#ff2a3c`**, seen only on edges and lines, never as rings on the ground: this gate has no ring at all. **The six knots** (one cloth for each land): vermilion, indigo, ochre, teal, plum, bone.

**Light.** Evening from the north. `light()`: red 0.44 + 0.62 lit, green 0.38 + 0.55 lit, blue 0.40 + 0.44 lit. Fog `#d6a86c`, near 60, far 260. `sight()` 14 chunks. Unseen lights over walked ground, level 9; Round 11.

**Sky** (yaw 180 is north), kept by the gate's mood:

| Mood | When | What |
|---|---|---|
| 0 | until his third phase | Dome from warm gold at the rim to slate blue above. The sun at 180, 15 degrees up, 7 wide, with two soft rings; three banks of cloud that do not move |
| 1 | red gate, from the start | The same with a blood-red sun and a wine-dark dome |
| 2 | third phase | The sun begins to sink: 9 degrees in four minutes. The clouds move. The wind is back: grass, ribbons and coats stir |
| 3 | ending | The sun goes under in five seconds, the dome turns to deep blue, one star for every sword |
## 5. Carved models
| Model | Size (blocks) | Count | Moves | Boxes |
|---|---|---|---|---|
| `hall`: 867 swords (seven kinds, six knots), grass, branches with scabbards, the slot | whole place | 1 | Nothing. That is the point of the place | 9,500 |
| `near`: the 132 swords round the Round, a bone each | 60 across | 1 | Fall in rings (phase 3), sink (ending) | 1,300 |
| `giants`: eleven swords as tall as towers | 9 to 26 high | 1 | Sink (ending) | 400 |
| `thole`: he, with mantle, own sword, and in his hands long sword, twin blades, great sword, needle, scabbard: only what he holds is shown | 2.6 high | 1 | All | 520 |
| `vigil`: he, kneeling, before the fight | 1.6 high | 1 | Breathes once in 12 seconds | as above |
| `novice`, `magpie`, `lender`, `answerer`, `sunderer`, `quick` | 1.9 to 2.9 | | | 150 to 230 each |
| `stand_long`, `stand_twin`, `stand_great`, `stand_needle`: swords he may take | 1.6 to 2.6 | 9 | Stand; are taken; are knocked over | 20 to 40 |
| `flung`: a thrown sword, turning | 1.6 | many | Flies | 14 |
| `pale`: the echo's blade (red gate) | 3 | many | Appears, cuts, goes | 12 |
| `hedge`: crossed swords across the stair | 7 x 3 | 1 | Bursts open: every sword falls outwards | 160 |
| `company`: seventy of the beaten, standing by their swords | | 1 | Come up, bow, sink | 826 |
| `own`: his sword, black with a white edge | 1.7 | 1 | Stands in the empty place | 14 |
| `candles`: a hold's anchor, a stone with a slot and forty candles | 3 across | 1 | Candles go out as its strength goes | 190 |
| `first`: a child's wooden sword, a small cairn, two cups | 1 | 1 | Nothing | 30 |

About 12,000 of 24,000 boxes as built (hall 8,174, near 1,208, company 826, thole 304). `reach`: `giants` and `near` 200, `company` 60, the rest 40 or less.
## 6. Creatures: the Beaten
30 for one hunter. All extend `Beaten extends FloorMob` (`GateS6Beaten.java`). They are clothes with nobody in them: a hood or hat with dark inside, hands of wrapped linen, and across the body **one cut that glows pale gold: the blow that beat them.** Each kind comes from another land and has the knot of that land on its sword.

**What they share**
- **Asleep they practise.** Novices stand in rows and cut at the same moment, every 60 ticks. The others kneel before their sword, or do their one stroke slowly, again and again. A hunter who watches has seen the attack before it is used on them.
- **Waking** they stop in the middle of the stroke. For 10 ticks nothing. Then the head turns, and they salute.
- **The old wound.** Each has one stroke that lost them their duel. After it they stay in its last pose, 16 to 30 ticks, and the cut on their body flares. Hits on it in that time do **1.5 times** the damage. This is how the hill teaches: wait for the last blow, then strike.
- **Manners.** At most two attack one hunter at the same moment; the others walk round them, blade up. At most `most()` are awake.
- **Every blow can be parried**, thrown swords too: a parried sword flies back to its thrower.

### Novice (weak, 0.7; damage 0.8; speed 0.27): "count to three". Job: guard
Straw-coloured practice coat, hood, plain arming sword. 1.95 high.
| Attack | At | Reach, arc | Power | Then |
|---|---|---|---|---|
| Lesson one: straight cut from above | 16 | 3.0, 60 | 1.0 | 14 ticks |
| Lesson two: cut, then a lunge | 14, 30 | 3.0, 90; 4.2, 40 | 0.7, 1.1 | **Old wound, 24 ticks** |

Novices awake at the same time cut on one beat, 24 ticks apart: they never learned another.
### Magpie (light, 0.8; damage 0.7; speed 0.34): "the last one is late". Job: flank, leap
Black and white patched cloak with many stolen buttons, two short blades. 1.85 high.
| Attack | At | Reach, arc | Power | Then |
|---|---|---|---|---|
| Flurry: left, right, and a late cross | 12, 17, 32 | 2.8, 90; last 3.2, 120 | 0.5, 0.5, 1.0 | **Old wound, 22 ticks** |
| Vault: over the hunter's head, cuts on landing behind | 22 | 3.0, 110 | 1.0 | 14 ticks |
### Lender (soldier, 0.9; damage 0.9; speed 0.24): "send it back". Job: shoot
A long grey coat full of loops, all empty. Pulls swords out of the hill. 2.0 high.
| Attack | At | Reach, arc | Power | Then |
|---|---|---|---|---|
| Loan: pulls a sword and throws it, straight, 0.9 blocks a tick | leaves at 20 | 20 | 1.0 | 24 ticks. A parry sends it back: 25% of his health and he reels |
| Three loans: a fan of three, 14 degrees apart | leave at 26 | 16 | 0.7 | **Old wound, 30 ticks**: his hands are empty |
| Pull-cut: the sword comes out of the ground upwards | 13 | 2.8, 80 | 0.9 | 12 ticks |
### Answerer (soldier, 1.3; damage 1.0; speed 0.25): "do not strike first". Job: guard
Teal gambeson, a small round shield, a side-sword. 2.05 high.
| Attack | At | Reach, arc | Power | Then |
|---|---|---|---|---|
| Guard: walks at the hunter behind the shield, 40 ticks. Blows from the front do a quarter | | | | If struck: the answer. If not: the step cut |
| Answer: two quick cuts | 9, 18 | 3.2, 100 | 0.8, 0.8 | 12 ticks |
| Step cut: long step, cut from below | 14 | 4.4, 70 | 1.1 | **Old wound, 24 ticks**, shield hanging |
| Bash: shield, throws back 1 block | 11 | 2.4, 70 | 0.4 | 10 ticks |
### Sunderer (elite, 4.0; damage 1.4; speed 0.23): "let it stick". Job: charge
A bull of a man in a plum cloak and a bucket helm, with a sword longer than a hunter. 2.9 high.
| Attack | At | Reach, arc | Power | Then |
|---|---|---|---|---|
| Hew: overhead, the blade goes into the ground | 28 | 5.0, 34 | 1.7 | **Old wound, 30 ticks**: he pulls at it |
| Both ways: wide sweep and back | 22, 44 | 4.6, 200 | 1.0, 1.0 | 20 ticks |
| Drag: runs with the blade behind him, cut from below at the end | 34 | 4.6, 90; run of 9 | 1.3 | 18 ticks |
### The Quick (elite, 3.4; damage 1.2; speed 0.30): "watch the hand". Job: leap, flank
A very wide straw hat, a long bone-white coat, one curved sword that is always in its sheath. 2.4 high.
| Attack | At | Reach, arc | Power | Then |
|---|---|---|---|---|
| Draw: stands quite still, then crosses 7 blocks and cuts in passing. A thin crimson line shows it for 10 ticks | 26 | 7, line 1.4 | 1.4 | 12 ticks, back turned |
| Draw twice: the same, turns, and back | 26, 44 | the same | 1.1, 1.3 | **Old wound, 26 ticks**: sheathes slowly |
| Rain: five thrusts, a finger apart | 14, 18, 22, 26, 34 | 3.6, 34 | 0.4 each, last 0.9 | 16 ticks |

**Together:** Lenders stand behind; what they throw comes between two blows of the others. Answerers take the front, Magpies the back.
## 7. The purge, minute by minute
| Minute | Group | Where | Who (one hunter) |
|---|---|---|---|
| 0:30 | 1 | Yard | 7 Novices in rows, 1 Lender on the gallery. Three rows wake one after another |
| 2 | 2 | Mere or Grove | 4 Magpies (on the bridge, or in the trees), 2 Lenders, 2 Novices |
| 4 | 3 | Old School or Split Rocks | 1 Sunderer, 3 Answerers, 2 Lenders, 2 Magpies. The Sunderer sits in the middle, back to back with nobody |
| 6 | 4 | Shoulder | 1 Quick, alone before the stair, sheathed; 3 Answerers, 2 Magpies on both sides. He waits until the others are down, or until he is struck |
| 7:30 | | Stair | The hedge bursts. From above, one bell-like note of steel |
| 8 | Lord | Round | 5 to 7 minutes |

`areas()` is 4. With more hunters each group grows by `count`, elites by `elites`. Fallen Beaten leave their cloth, and their sword stays standing where they fell, for ten seconds.

**The rise.** He kneels at the empty place, back to the stair, his hand on the stone. When a hunter comes within 19 blocks of the middle he takes the hand away, stands up, turns, looks from one hunter to the next, and salutes: 60 ticks. Then he walks to the nearest sword.
## 8. Hunt and hold
**Hunt.** He does not hide: `ambushes()` is false. He comes down the way to meet the hunters, at a walk, and takes a sword from the hill wherever he stands (the stands are not needed: 999 are enough). If nobody is within 26 blocks for 40 seconds he appears at the next place of the way, before them, kneeling, and gets up. Phase 2 begins on the high flank, phase 3 in the Round: he leaps back, and the hunters follow him up a hill that lets them. Groups 1 and 4 stand asleep in the Yard and on the Shoulder, group 3 on the high flank; they do not count and do not wake while he fights (his duel is his own): only a blow wakes them.

**Hold.** The anchor is a stone with an empty slot, and forty candles round it. The Beaten want to put their swords in it, one after another, and be done. Six waves, then he; a red gate seven. Swords fall from the sky into the slope, and those who come stand beside them.

| Wave | Who (one hunter) |
|---|---|
| 1 | 5 Novices, in one row |
| 2 | 3 Magpies, 1 Lender |
| 3 | 3 Answerers, 1 Lender |
| 4 | 1 Sunderer, 3 Novices |
| 5 | 3 Magpies, 2 Lenders, 1 Answerer |
| 6 | 1 Quick, 2 Answerers, 1 Magpie |
| 7 (red) | 1 Sunderer, 1 Quick |

Then he walks in from the north, looks at the candles, and stops. He never comes nearer than 4 blocks to the stone. The fight for it is over; the duel is not. The chest rises beside it.
## 9. The Lord: Aurec Thole, the Last Duelist
**Look.** A head taller than a hunter: 2.6 blocks. He must be known by outline alone. A narrow black coat, split to the hip in two long tails that stand out to the east like everything here; ivory lining; a wide vermilion sash; a high collar; white hair tied back in one long tail; a lean, tired, polite face. The right arm is bound in linen to the elbow. Over the left shoulder lies a **mantle of sword-knots**, hundreds, one from everyone he beat, in all six colours: from the front he is lopsided, and that is his outline. Across the small of his back lies his own sword in a white sheath. He does not touch it until the third phase. He stands sideways, never square; he never runs, except in a cut.

Health and blow as the base gives a Lord of rank S (`GateLord.lord(Rank.S, 1.5, 0.29)`, held to the owner's ceiling). Three phases, red or not. No helpers, ever.

**The rules of the duel** (what makes this fight itself)
1. **Every blow can be parried, and there is no other way he hurts.** No rings, no ground fire, no touch. Being near him is safe while his sword is still.
2. **He fights with borrowed swords.** Nine stand in the Round, four kinds. The sword in his hand says how he will fight. He walks to the one he wants, and pulls it out with a cut. After two or three attacks he throws it at somebody and takes another.
3. **The hunters may take that from him.** Any stand can be knocked over by touching it: the sword falls, and he will not use it again for 40 seconds. He nods to whoever did it. If all of a kind are down he has to do without; if all nine are down he fights with an empty scabbard until one stands again.
4. **Chains have a rhythm, and the last blow changes.** Each style has one opening rhythm and two ends, A and B. The end is shown before it comes: by where the blade is held in the pause.
5. **After every chain there is a real opening.** He is never faster in it than written. Hits in an opening do 1.25 times the damage; he says nothing and takes them.
6. **Three parries stagger him** (the base's rule, 40 of 100 each, and it fades). A chain of three parried perfectly is over at once.

| Phase | Health | What changes |
|---|---|---|
| 1: with your swords | 100 to 66 | Long, twin and great sword. He is courteous: he waits one second after a stagger, and never strikes a hunter who is down on the ground |
| 2: with all of theirs | 66 to 33 | He takes off the mantle and hangs it on the wall of swords. His outline is now even and thin. The needle joins; pauses between attacks are a third shorter; the last blow of a chain may turn to another hunter |
| 3: with his own | 33 to 0 | For the first time he draws his own sword: black, with a white edge. The wind starts, the sun begins to sink, and the 132 swords round the Round fall over in rings, away from him. No more stands. New chains, the quiet cut, the hill, and once the last lesson |

Between phases he stands still for 50 ticks and cannot be hurt (the base's rule): first the mantle, then the sword.
## 10. All attacks of the Lord
**Borrowed swords (phases 1 and 2).** All are chains of cuts he makes himself; he steps with each, up to the number given.

| Attack | At | Reach, arc | Power | How the end is shown | Opening |
|---|---|---|---|---|---|
| **Take**: pulls the sword out with a rising cut | 16 | 4.0, 100 | 0.6 | Hand on the hilt | 10 |
| **Long A**: cut, cut, and a late one from above | 14, 26, 48 | 3.8, 120; last 4.4, 50 | 0.8, 0.8, 1.4 | Blade straight up, he stands still | 30 |
| **Long B**: cut, cut, and a quick stepping thrust | 14, 26, 35 | last 6.0, 30, step 3 | 0.8, 0.8, 1.0 | Blade back at the hip, point forward | 24 |
| **Twin A**: pair, pair, cross | 12, 17, 28, 33, 47 | 3.2, 100; last 3.6, 140 | 0.45 x4, 1.2 | Arms wide open | 28 |
| **Twin B**: pair, pair, turning twice | 12, 17, 28, 33, 45, 53 | last two 3.6, 360 | 0.45 x4, 0.7, 0.7 | Arms crossed before the chest | 26 |
| **Great A**: sweep, sweep, and the blade goes into the ground | 22, 44, 72 | 5.0, 200; last 5.6, 40 | 1.1, 1.1, 2.0 | Blade behind his back, over the head | **50**: he cannot get it out |
| **Great B**: sweep, sweep, pommel, short cut | 22, 44, 55, 65 | 2.6, 70; 3.6, 110 | 1.1, 1.1, 0.4, 1.2 | Blade drawn in to his chest | 28 |
| **Needle A** (phase 2): three pricks, a long lunge | 13, 20, 27, 48 | 4.6, 24; last 8.0, 24, step 5 | 0.5 x3, 1.5 | Sinks low, free hand behind him | 34 |
| **Needle B** (phase 2): four pricks, a cut from below | 13, 20, 27, 34, 45 | 4.6, 24; last 3.6, 90 | 0.5 x4, 1.0 | Stays upright, wrist turned | 24 |
| **Lend**: throws the sword at whoever is farthest, 1.1 blocks a tick | leaves at 18 | 30 | 1.1 | Turns the blade in his hand, point first | 16. **Parried, it comes back: 3% of his health and an opening of 44** |
| **Guard**: walks in, blade across; blows from the front do a fifth | up to 44 | | | Blade level at the brow | If struck: the answer. If not: long B's thrust |
| **Answer**: two short cuts | 8, 19 | 3.6, 110 | 0.8, 0.9 | | 18 |
| **Wheel**: one full turn, only when two or more stand at him or he is struck from behind | 16 | 4.2, 360 | 0.9 | Drops the shoulder | 22 |
| **Scabbard**: when he has no sword | 13, 22, 34 | 3.0, 100 | 0.4, 0.4, 0.6 | | 30 |

**His own sword (phase 3).**

| Attack | At | Reach, arc | Power | How the end is shown | Opening |
|---|---|---|---|---|---|
| **Own A**: three even cuts, a long nothing, one from above | 12, 21, 30, 54 | 4.0, 120; last 4.8, 50 | 0.8 x3, 1.7 | Blade up; the wind stops | 34 |
| **Own B**: two, a breath, two from below | 12, 21, 37, 43 | 4.0, 120 | 0.8, 0.8, 0.9, 1.1 | Blade low behind him | 26 |
| **Own C**: thrust, turn, cut as he passes | 15, 29, 40 | 5.6, 30, step 3; 3.8, 360; 4.0, 140 | 0.9, 0.8, 1.2 | Point at the eyes | 28 |
| **The quiet cut**: sheathes the sword, kneels low; all sound goes. A thin crimson line grows from him through one hunter; then he is at its other end. For a party, once at each of up to three, 26 ticks apart | 44 (70, 96) | line of 13, 1.6 wide | 1.6 | The line, 14 ticks before | 40: he sheathes slowly, his back to them |
| **The thousand**: walks to the middle, lifts his sword. Swords rise from the hill, hang for 20 ticks with the point at a hunter, and come: one after the other, each at the next hunter, the time between them from 24 down to 9 ticks | from 40 on | 12 swords, 3 more a hunter | 0.5 each | The sword that comes next glows crimson | He stands open the whole time. Each parry sends one back at him: 1%. Five parried: he goes to one knee, 60 |
| **The last lesson**: once, below 12% health. Nine blows, one or two from each style on the way up: Novice's cut, long cut, twin pair, sweep, two pricks, cross, and very late, from above | 16, 28, 38, 43, 62, 74, 81, 95, 124 | as in their style | 0.6 each, last 2.0 | He salutes first | **80**: he stays bent over the blade. Most will win here |

**The first minute for one hunter:** Take (long), Long A, Long A, Long B, Lend; Take (twin), Twin A, Guard, Twin B, Lend; Take (great), Great A. Ends A and B are not mixed until each was seen once.

**Longest warning** 44 ticks, shortest 8 (Answer, after the hunter's own blow). Between two blows of a chain never less than 5 ticks, and pairs that close always come as one parry (the base counts 7).
## 11. A party of four, and one hunter
He has no helpers, so he needs an honest answer to four. It is this:
- **He chooses.** Each chain has one hunter it is for: whoever hurt him most in the last ten seconds, but not three times in a row. He looks at that hunter first, head before body, half a second. The others see it and may strike.
- **His last blow travels.** From phase 2 the last blow of a chain goes to **another** hunter within 7 blocks, one time in two. The head turns first, 10 ticks before.
- **Behind him is no safe place.** Three hits from behind within two seconds bring the Wheel, at most once in 8 seconds.
- **Far away is no safe place either:** Lend goes to the farthest. So bows are answered with a sword that can be sent back.
- **The quiet cut and the thousand go round** all of them.
- **Alone** the chain always ends on the same hunter, the Wheel comes only for blows from behind, the quiet cut comes once, the thousand has twelve swords.

**Red gate: the echo.** Rank S has three phases already, so red adds no phase. The sun is red, and the last blow of every chain is struck a second time, 14 ticks later, in the same place, by a pale blade that nobody holds: whoever he beat last. It can be parried like the first, at 0.6 of its power. It never follows the last lesson. And the guest: `cataclysm:kobolediator`, who still fights in the side way (Old School or Split Rocks); without that mod a Sunderer and a Quick.
## 12. How the place joins the fight
- **Stands** (rule 3). Nine at radius 16.5: three long, two twin, two great, two needle. They stand in a ring just inside the wall, so whoever goes for one leaves the middle and turns their back for a moment.
- **The two trodden rings** are true: he circles at 6 blocks when he looks for an opening, and at 12 when he goes for a sword.
- **The swords fall.** In phase 3 the 132 round the Round fall outwards, ring by ring, 40 ticks long. For the first time one sees over them.
- **The wind.** Nothing moves for a quarter of an hour. Then everything does. Before Own A's last blow it stops again for 20 ticks: that is the warning.
- **The sun** sinks through phase 3. It does nothing. But everyone looks at it.
## 13. The ending, second by second
| Second | What happens |
|---|---|
| 0 | The last blow. He does not fall. He stands with his arms at his sides and looks at the cut across his coat: it is pale gold, like theirs. The wind stops |
| 1 | He puts his heels together, lays his left hand on his heart, and **bows**, deep and slow, to whoever struck last |
| 2.5 | Behind the wall of swords, by their own, stand those he beat, seventy of them, and bow too, row after row up the hill |
| 4.5 | He goes to pieces of light from the feet up. When it is over his own sword stands in the slot of the empty place. The thousandth |
| 6 | The sun goes under. The gold on the slope climbs up the hill and leaves it |
| 7 | From the first sword nearest to him a point of light rises, then from those beside it. The rings go outwards. Each light goes up and becomes a star. Each sword sinks into the hill when its light has left |
| 10 | The giants sink last, very slowly |
| 12 | Night. A thousand stars. The hill is bare, and the grass lies down as grass does. One sword still stands: his. Its light goes up last and is the brightest |
| 13.5 | The chest rises in front of it |

In a hold it is the same, seen from the slope below, and his sword stands in the slot between the candles.
## 14. The hidden thing: the first sword
Off every way, above the place the hunters did not go through, behind a hump of the hill: a small cairn, two cups, and a **child's wooden sword** stuck in the earth, with no knot. The first one he beat: a brother or sister, in play. Nothing says so. Touch it and it gives one piece of the gate's own spoils (`stage.find`), and in the fight Thole looks at that hunter after his salute, lets his blade sink, and stands open for three seconds.
## 15. Gate stone and sound
**Stone:** `smooth_sandstone`, `cut_sandstone`, `polished_andesite`; round it five old swords stick in the ground, their ribbons all to one side. It leaks pale straw dust that hangs and does not fall.

**Sound.** The place is silent: no wind, no birds; only in the Yard the one beat of the novices. Every sword has a voice of its own from the game's sounds: long `player.attack.sweep`, twin `trident.throw` high, great `mace.smash_air` low, needle `arrow.shoot` very high, his own `amethyst_block.chime` under a low sweep. Parry is the base's. Phase 3 begins with `elytra.flying` very quiet, as wind. The ending: `bell.resonate`, then a chime for every ring of stars, rising. No music.
## 16. Building notes
| File | What is in it |
|---|---|
| `GateS6Hill` | The ground, both ways, where every sword stands |
| `GateS6Shapes`, `GateS6Bodies` | What is carved: swords, grass, trees; the figures |
| `GateS6Forms` | **Every attack as a table**: when each blow lands, how far, how wide, how strong, and the poses between. Server and art read the same table, so a blow lands when it is seen to |
| `GateS6Spots` | Where every creature stands, as a table |
| `GateS6Beaten` | The six creatures and what they share |
| `GateS6Thole` | The Lord |
| `GateS6Run` | What is kept for one fight: stands, thrown swords, echoes, hedge |
| `GateS6` | The plan |
| `client/GateS6Art` | Poses, sky, wind, the ending's stars |

- **Thrown swords** are props that stand still for the server; the art draws the flight from `since()` with the same speed, so nothing jerks. Who is touched is reckoned by the server on the same line.
- **A parry** of a thrown sword goes through the base's parry (`DeepBoss.swing`'s way of asking), so scrolls and ranks that lengthen it count here too.
- **Leaving out rings** is a choice, not a gap: see section 10, rule 1.
## 17. Choices made
| Choice | Instead of | Why |
|---|---|---|
| The wind and the sun stand still until he draws his own sword | Moving grass | Nothing else in the 48 is *still*. It makes his third phase the moment the world goes on |
| He was not wronged and does no wrong. He waits to lose | A villain | It gives "he bows" its meaning |
| The Beaten teach his styles | Unrelated monsters | "Best sword fight in the pack": the way up is the lesson |
| No rings and no ground effects from him at all | One big area attack | "Every blow can be parried" is then true without exception |
| Hunters can knock over his swords | Swords only as scenery | They give a party something to do besides striking him |
| Red: the echo | A fourth phase | Rank S has three already |
| Crimson for warnings, pale gold for openings | One colour | One says "now he", the other "now you" |
| 999 real carved swords | Fewer and a painted slope | It is the name of the place |
| Mantle on the left shoulder | A cape | Outline: lopsided at first, thin afterwards |
| He may be struck at any time, also in a chain | Guarding all the time | Hunters of this pack play fast; only Guard stops blows |

## 18. As built, 2026-12-26
Built whole; it compiles. Not yet seen in a game. What differs from the sections above:

| Section | Built | Why |
|---|---|---|
| 8, hunt | Group 3 is not there; only groups 1 and 4 stand asleep | His second phase is fought on the high flank: eight sleepers there would be woken by every wide blow |
| 8, hunt | He comes from the Mere or the Grove (the fifth point of the way) | Near enough to be met within a minute |
| 8, purge | Until the way opens an unseen wall stands in the ring of swords round the Round, and the ground between 18 and 34 blocks from its middle cannot be dug | The bare hill can be climbed from any side: the stair alone would have shut nothing |
| 10, all openings | Hits do 1.25 times also while he stands open in the thousand, on his knee, and for the finder of the first sword | One rule |
| 10, the thousand | Swords appear 8 to 10 blocks off, in front of the hunter they are for | A blow that can be parried must be seen |
| 10, quiet cut | In the Round the line stops 18 blocks from the middle | He would end inside the wall of swords |
| 11, red | The guest is there only in a purge | In a hunt and a hold nobody goes to the side way |
| 12, stands | A taken stand has a sword again after 25 seconds | He must not run out by himself |
| 12, circles | He circles at about 6 blocks; there is no circle at 12 | He walks straight to a sword |
| 9, courtesy | He waits a second after a stagger; there is no special case for hunters on the ground | Gates have no such state |
| 13, ending | He is played by the shape `vigil` from the last blow on; the lights are particles, the stars belong to the sky | |

**Checked without a game:** every place where a creature stands, in both arrangements, for up to four hunters (reached on foot, nobody in a wall); the way up; that the Round cannot be reached while it is shut; every stance and form drawn and looked at; the art class itself run on stand-ins: coats blow east whichever way he looks, thrown swords, the echo, falling swords, the rise, the turns, the ending.

**Only a game can show:** whether the timing is fair to parry, his health against real gear, how the sky and the light look, whether the flight of a thrown sword is smooth, sounds, how he finds his way over the hill in a hunt, frame rate with 999 swords, and the sums in a party.

**The ceiling** (owner, 2026-12-26: no gate is stronger or richer than the Citadel). Everyone here is held to `GateLords.limit` when put down, Thole to 37,800 health for one hunter, and nothing in this gate raises health or attack afterwards. Powers in the tables are shares of that held attack. Hits in an opening do more to *him*, never the other way round. The swords on the hill, the stands and those left standing are scenery: none can be picked up. The only find is the first sword's one piece, from `GateSpoils` (`stage.find`).
