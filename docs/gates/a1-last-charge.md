# Gate a1: The Last Charge
Rank A. Lord: Oskarn, the Unrelieved Marshal (new, ours). 160 x 176 x 82 blocks. Planned 2026-12-26; nothing built. Drawing: `a1-last-charge.svg` / `.png`. The look comes from `docs/shots/gates/worlds/1-last-charge.png`. The idea, the Lord and the ending are in the rulebook; everything else is Claude's default, for the owner to change (section 16). All names are placeholders.

**How to read the numbers.** Places are (x, z) from the middle: x grows east, z grows south, y 0 is where feet stand. 20 ticks are one second. Health and damage "1.0" are an ordinary monster of the gate's level. In attack tables **power** is a share of that creature's own usual blow, `power(share)`. "Exact" rings use `markExactly`; other rings use `mark`, which draws and strikes a third wider than its number.
## 1. In one paragraph
The hunters stand on a broken road between two banks. Before them a valley of mud goes down and away, under a red sky with a black sun in it. Thousands of spears stand in the ground, and banners hang from them, blood red and slate blue. Below, by a cooking fire, two dead men are fencing. The same three blows, again and again, and no blow lands. They have done it for so long that their heels have worn holes. When a hunter comes near, both stop, and both heads turn. So it goes across the whole field: two armies that nobody ever told to stop. Behind the last bank a rider as tall as a house sits on a horse of bones with his back to everyone, and looks at the hill, where the relief should have come from. The ranks at the gate part and lower their shields. He turns the horse. He fights mounted, then on foot, and then he lifts his standard and the whole field charges with him. When he falls a horn sounds, once, from the road behind the hunters. The black sun lets go of the light, and from the hill down to the road, row by row, every banner drops. **Not told, only shown:** he is not a villain. He holds a post and was never relieved. The order to stand down was sent. The rider who carried it is still here (section 13).
## 2. Layout
One valley, open to the sky. North is a hill, south is the road. The two flanks hold two different places, and each arrangement leads through one and leaves the other as the side way.

| Mark | Area | Where | Size | y | Purpose |
|---|---|---|---|---|---|
| A | The Road | x -7..7, z 65..79; ramp x -5..5, z 57..65 | 14 x 14 | 5, ramp to 0 | Entry (0, 5, 72). Highest ground in the south: all is seen from here. Safe |
| B | The Camp | x -34..34, z 34..58 | 68 x 24 | 0 | Area 1. Tents along both long sides, the middle free. Gates: west (-34, 46), east (34, 46), north (0, 34), each 8 to 10 wide |
| C | The Long Ditch | floor 5 wide through (-40, 46) ramp, (-48, 46), (-68, 40), (-50, 32), (-69, 25), (-60, 18), ramp to (-60, 12) | 95 long | -4 | Zigzag trench with duckboards. A walk on the parapet at y 1, reached by four ladders of steps |
| D | The Redoubt | round (-60, 2), radius 11, bank 3 high | 22 across | 0 | Round earthwork at the ditch's end. Doors south (-60, 13) and east (-49, 2), 6 wide |
| E | The Fallen Engine | x 54..66, z 14..54 | 40 x 12, 9 high inside | 0 | A siege tower lying on its side. Its five storeys are now five rooms of 8, joined by hatches 4 wide that lie left, right, left, right |
| F | The Yard | round (60, 2), radius 11, bank 3 high | 22 across | 0 | Where the engine's head broke. Doors south (60, 13) and west (49, 2) |
| G | The Crossing | x -28..28, z 12..30 | 56 x 18 | 0 | Area 3. In its middle stands the Press (section 5). Doors west (-28, 20), east (28, 20), north camp gate, Fore Gate |
| H | The Killing Ground | circle of radius 30 round (0, -22), bank from 30 to 36, 4 high | 60 across | 0 | The Lord's ground. Fore Gate (0, 8), 10 wide; horse gaps (-30, -22) and (30, -22), 8 wide |
| I | The Hill | z -56 to -92, crest at (-6, -88) | | 4 to 24 | Seen, never walked. The ranks stand on it |
| J | Two war towers | red (-56, -66), slate (52, -58), 14 wide at the foot, 46 high on ground at y 6 | flag to y 66 | | Seen, never entered. Fire in their fourth storey |

**Room:** x -80..80, y -12..70, z -96..80. `entry()` (0, 5, 72), `heart()` (0, 0, -22), `chest()` (0, 0, -12), `lordReach()` 24, `fallBelow()` -12 (nothing here can be fallen off; it only catches faults). **Hunting road** (grey in the drawing), 8 wide and level, for the Lord in a hunt. Loop of points: (0, -22), (-30, -22), (-46, -12), (-44, 6), (-28, 20), (-14, 26), (0, 30), (0, 46), (0, 30), (14, 26), (28, 20), (44, 6), (46, -12), (30, -22), (0, -22). It passes north of the Press. 268 blocks, about 42 seconds at his canter.

| Arrangement | 0: "by the ditch" | 1: "by the engine" |
|---|---|---|
| Way through (gold) | Road, Camp, west gate, Long Ditch, Redoubt, Crossing from the west, Fore Gate: about 262 blocks to the heart | Road, Camp, east gate, Fallen Engine, Yard, Crossing from the east, Fore Gate: about 244 blocks to the heart |
| Side way | East gate, Fallen Engine, Yard | West gate, Long Ditch, Redoubt |
| Beacon of a hold | (-12, 0, 46) | (12, 0, 46) |
| Hidden courier | behind the engine's wheels, (70, 0, 50) | in a blind sap of the ditch, (-73, -4, 40) |

- **The side way joins the Crossing too:** nobody has to turn back. The Camp's wagons stand on the side of the way through, its large fires on the other. The ditch is low, wet and close; the engine dark, with light through broken planks.
- **Three gates in a purge are closed** in `begin` and opened in `opened`: the Fore Gate and both horse gaps by a wall of standing shields (`WALL` in it). The camp's north gate is closed the same way by two chained wagons. In a hunt and a hold all are open from the start. `build` leaves them open.
- **Backs to rest against:** the Road's banks, wagons, every bank, the engine, the Press. **The edge.** Along x -74 and 74 and z 62 the ground climbs to y 12 over eight blocks, thick with spears. On its foot stands `WALL`, 14 high. The same wall runs on top of the Killing Ground's bank from gap to gap round the north. No hedge of pikes is ever just an unseen wall: a carved one stands before it.

**From the Road** (eyes at y 6.6, looking north). *Near:* two broken cart wheels, a milestone, the banks' edge with spears against the sky. *The fight:* the Camp's fires, the fencers, smoke. *Far:* over the bank of the Killing Ground the rider from the stirrups up, 112 blocks away, black against the hill; the hill full of spears; the towers left and right; over it all the black sun, a little west of north.
## 3. Drawing
[a1-last-charge.svg](a1-last-charge.svg): both arrangements from above, the long section, the Lord and all creatures beside a hunter, the Last Charge with its gaps.
## 4. Materials, light and sky
| Part | Blocks |
|---|---|
| Ground | `packed_mud` half, `coarse_dirt`, `rooted_dirt`, `brown_terracotta`; by `Sculpt.hash` in patches of 4, never in rows. No `mud`: feet sink into it |
| Puddles | `FloorBlocks.BLACK_ICE`, one block deep, flush, in patches of 3 to 9; twice as many on the Killing Ground |
| Banks, redoubt, yard | `packed_mud`, `mud_bricks`, crown `coarse_dirt`; faced with `dark_oak_log` lying, each fourth missing |
| Ditch | walls `rooted_dirt` behind `spruce_planks` and `dark_oak_fence`; duckboards `spruce_slab`; ends `gravel` |
| Engine | frame `dark_oak_log`, skin `dark_oak_planks` and `spruce_planks` with holes, iron `iron_bars`, floor inside `spruce_planks` (once a wall) with `dark_oak_trapdoor` hatches fixed shut in it |
| War towers | frame `dark_oak_log`, braces `dark_oak_fence`, broken skin `spruce_planks`; fire pans `magma_block` behind `iron_bars` |
| Road; Camp | `cobbled_deepslate`, `gravel`, kerb `stone_bricks` and `cracked_stone_bricks`; tent poles `dark_oak_fence`, cloth and fires carved, no `campfire` block |

**Accent: ember orange, `#ff7030`:** fires, tower pans, eyes. **Warnings are pale straw yellow, `#fff3b8`,** in all rings and lanes of this gate. Orange would drown in this light. The base's kick warning stays orange; that is the one exception. **Light:** unseen lights at y 5, every 7 blocks over all walked ground, level 9 (Killing Ground 11); one of 8 at each bend of the ditch and in each room of the engine; fires (seven in the Camp, one in each round earthwork) carved, with an unseen 14 beside them. `light()`: red 0.46 + 0.62 lit, green 0.33 + 0.50 lit, blue 0.31 + 0.38 lit. `fog()` `#9e4428`, near 45, far 230. `sight()` 12 chunks.

**Sky**, in this order (yaw 180 is north):
1. `dome(0x1A0B0A, 0x5A221A, 0x9E4428, 0x5C211E, 0x1A0E17)`.
2. `disc(171, 24, 7.4, 0x00FF7040, 24, 0x58FF7A40)`: the glow.
3. `disc(171, 24, 6.7, 0xFF160505, 0.9, 0xFFFFB070)`: the black sun with its thin ring.
4. `bank(12, 21, 5, 0x503A0E12, 0.05, 5)` and `bank(28, 36, 7, 0x38200A12, 0.03, 9)`: torn cloud, slow. Then `bank(-6, 3, 1.8, 0xFF321411, 0, 3)`: far hills.

From the Road the sun stands well clear of the hill. From the Killing Ground it touches the crest, as in the picture. The sky has no knowledge of the fight, so the art keeps it: `pose` of the `hall` prop writes its `state` and `since` into two fields, and `sky`, `fog` and `light` read them. State 0: as above. State 1 (third phase): ring twice as wide and flickering, glow to 32. State 2: the ending (section 12).
## 5. Carved models
| Model | Size (blocks) | Count | Moves | Boxes |
|---|---|---|---|---|
| `hall`: 900 spears, 60 far banners, 110 fallen (shield, helm, cloth), tents, wheels, road cart, spear edge | whole place | 1 | Far banners stir | 7,000 |
| `colours`: the 48 near banners, one bone each, 5 to 7 high | whole place | 1 | Sway; drop one by one at the end | 700 |
| `press`: two shield lines of 7, leaning into each other, x -8..8 at z 21 | 16 x 3 x 2.4 | 1 | They push: one side gives a hand's breadth, then the other, 8 s | 840 |
| `ranks`: 48 dead on the hill and the bank's crown, in 8 bones | 2.2 each | 1 | Stand; look on; lift spears; lie down | 1,250 |
| `square`: 28 more of them with pikes, a bone for each side of 7 | 26 across | 1, only in phase 3 | Close in, open | 730 |
| `shieldwall`: 5 men with tall shields | 10 x 2.6 | 3 | Stand; part and lower shields | 350 |
| `wave`: 12 riders side by side, one bone each | 60 wide | 1, only in phase 3 | Gallop | 1,320 |
| `marshal` mounted / on foot / his fallen horse | section 9 | 1 | All | 620 / 420 / 240 |
| Standfast, Unhorser, Fletcher, each in red and slate | 2.3 | | | 6 x 140 |
| Lancer (red); Colour-Bearer (slate, red) | 3.4; 2.9 | | | 330; 2 x 240 |
| `standard_slate`, `standard_red`, planted; `hedge`, crossed stakes in chains | 6; 10; 6 x 2 x 2.2 | 5 hedges | Topple; bursts, lies broken | 60; 60; 80 |
| `beacon`: fire basket on three spears | 5 high | 1 in a hold | Flame as high as its strength | 90 |
| `courier` and his horse, both sitting | 3 x 2 | 1 | Harness bell | 160 |
| `towers`: cloth and fire of both; `engine`: four wheels, ladder, ram head, chains; `wagons` | | 1 each | Cloth, flame, chains | 260; 420; 130 |

Together about 16,400 (limit 24,000). In view at most 22 things, 11 of them moving, and 10 creatures. `reach`: `colours`, `ranks`, `wave`, `towers` 200, `marshal` 40. **The two armies** are told apart by cloth and by outline, not by colour alone. **Red:** square shoulders, flat-topped helms, banners cut straight. **Slate:** round shoulders, peaked helms, banners with two tails. Bone hands, no faces: behind each visor one ember.
## 6. Creatures
24 for one hunter, 27.6 ordinary monsters' worth of health. All extend `A1Soldier extends FloorMob` (`GateA1Soldier.java`), which holds what they share.

**Old orders (the gate's own rule).** The two armies are still at war.
- **Asleep they fight each other.** Every sleeping soldier stands with a partner of the other army and plays a loop of 72 ticks: high, low, thrust, each stopped by a finger's breadth. Those without a partner aim, load, or march on the spot. When their group wakes both stop dead in the blow. For 10 ticks nothing. Then the heads turn, then the bodies.
- **Awake they fight the hunters together, and take no care of each other.** A blow that passes through a soldier of the **other** army hurts him: 35% of full health for an ordinary one, 10% for an elite (`stage.hurt(mob, share)`, once a blow). Never one of their own. So a hunter who draws a red charge through a slate line has done half the work. Attacks that do this are marked **x** below.
### Standfast (soldier, 1.2; damage 1.0; speed 0.22): "do not come at him from the front". Job: guard
**Look.** Tall shield to the chin, pike of 5 blocks over its rim. Arrows stick in the shield. Hitbox 0.9 x 2.3. **Moves.** Two or more of one army close up until their shields touch and walk in step (one of them leads, the others hold places 1.1 beside him). Between hunter and Fletcher whenever there is one. Turns at most 4 degrees a tick.

| Attack | Warning | Reach | Power | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Thrust **x** | Pike drawn back over the rim, 12 ticks | 4.2, 30 degrees | 0.8 | 40 | Sidestep, parry | Yes |
| Shove | Shield dips, a grunt, 14 ticks | 2.4, 110 degrees | 0.5, throws 6 | 60 | Step back; do not stand before a hedge | Yes |
| Set pike **x** | Kneels, butt into the mud, 16 ticks; then holds 60 | whoever moves into the last 3.5 before him, at most once in 20 ticks | 0.9, **Bleed** | 90 | Go round. From behind he takes 30% more while he kneels | No: you ran into it |

While he walks or kneels, 30% of a blow from 40 degrees either side of his front lands; the rest goes into his posture in full. **Sound** `item.shield.block` at 0.8, `block.wood.step`. **Death.** Sinks to one knee, then sits against his own shield. 24 ticks.
### Unhorser (light, 0.8; damage 0.9; speed 0.31): "he wants you off your feet". Jobs: flank, leap, grab
**Look.** Lean, no shield, a hook of black iron on a pole of 4 blocks, a coil of rope. Hitbox 0.8 x 2.1. **Moves.** Circles 5.5 out, spreads evenly with others, comes in from behind or beside. Out again after each blow.

| Attack | Warning | Reach | Power | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Ankle hook **x** | Hook drops to the ground and scrapes, 14 ticks | lane 4.4 x 1.4 | 0.6, pulls 3 toward him | 50 | Leap over it, or parry | Yes |
| Vault | Plants the pole, bends it, 16 ticks, ring where he lands: behind you | ring 1.6 | 0.7 | 90 | Leave the ring; strike as he lands (12 ticks) | No, from above |
| Drag down | Whirls the hook on its rope, 18 ticks, lane | lane 6.5 x 1.6 | 0.4, then `Holds.seize` 20 ticks while he runs back 6, then `toss` 5 for 0.4 | 160 | Sidestep. A friend's hit frees. He drags toward the nearest Standfast | Yes |

At a wall within 6 he may run up it and vault from there (the ditch, the engine). **Bleed** on Drag down. **Sound** `block.chain.step`, `item.trident.throw` at 1.3. **Death.** His rope runs out and he falls the way it pulls. 20 ticks.
### Fletcher (weak, 0.6; damage 0.9; speed 0.25): "mind the arrows that missed". Job: shoot
**Look.** Long coat, longbow taller than he is, no quiver: his arrows stand about him in the mud. Hitbox 0.8 x 2.2. **Moves.** Keeps 10 to 18 away, likes a parapet or wagon. Falls back 5 when somebody is within 5, then not again for 80 ticks.

| Attack | Warning | Reach | Power | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Loose **x** | Draws, thin line to the hunter, 14 ticks; line fixed for the last 5 | 26 | 0.7 | 40 | Sidestep, parry | Yes |
| Rain **x** | Aims at the sky, 24 ticks, three rings in a row across the hunter's way | rings 1.3 | 0.6 each | 100 | Stand still, or go back | No, from above |
| Come back | Holds out an open hand; every arrow of his in the ground hums and shines, 20 ticks, a line from each to him | 24, each line 0.9 wide | 0.35, two at most, **Bleed** | 140 | Do not stand between him and his arrows | Yes |

Each arrow that hits nobody stays, 9 at most for one Fletcher. They go when he does. After Come back his hand is empty for 40 ticks: he only walks. **Sound** `entity.arrow.shoot` at 0.8, the hum `block.amethyst_block.resonate` at 0.7. **Death.** All his arrows fall over. 20 ticks.
### Lancer (elite, 4.0; damage 1.3; speed 0.32; red): "let him come, then be elsewhere". Job: charge
**Look.** The Marshal's own cavalry: horse of bone under torn red cloth, rider grown to the saddle, lance of 6. 3.4 high, hitbox 1.6 x 3.2. One creature, never two. **Moves.** Never stands long: rides a curve 9 to 13 out, always clockwise.

| Attack | Warning | Reach | Power | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Charge **x** | Three steps back, hoof scrapes, lance drops, 26 ticks; lane drawn, fixed for the last 10 | lane 3 wide, 8 past the hunter, 28 at most, 0.9 a tick | 1.4, **Dent** | 110 | Leave the lane. Into a wall or the Press: stands dazed 40 ticks | Yes: he is thrown from the saddle and lies 45 ticks, 30% more damage |
| Passing cut **x** | Sabre lifted on the hunter's side, 14 ticks | 3.4, 120 degrees to one side | 0.7 | 45 | Parry; or go to his other side | Yes |
| Stamp | Horse rears, 22 ticks, ring | ring 2.6 | 1.2 | 90 | Out of the ring; then 25 ticks with its hooves in the mud | No, from above |

He charges at slate soldiers' backs without a thought. **Sound** `entity.skeleton_horse.gallop_water` at 0.8, neigh `entity.skeleton_horse.ambient` at 0.6. **Death.** The horse folds its legs and lies down as horses do. He bows over its neck. 40 ticks.
### Colour-Bearer (elite, 4.0; damage 1.1; speed 0.22; slate, in a hold also red): "cut down the colours, not the men". Job: cast, guard
**Look.** Broad, both hands on a standard of 6 blocks with two long tails; on his back the poles of three broken ones. 2.9 high, hitbox 1.2 x 2.9.

| Attack | Warning | Reach | Power | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Stand to | Lifts the standard, a horn of bone answers, 24 ticks, then drives it in. It stands 200 ticks; ring of 8 on the ground | ring 8 | 0 | 320 | Strike the pole three times: it topples and he reels 50 ticks. Or draw the fight out of the ring | - |
| Pole sweep **x** | Pole back over the shoulder, 20 ticks | 4.0, 160 degrees | 1.0 | 60 | Inside 1.5 it passes over; parry | Yes |
| Ferrule | Lifts it straight up, 22 ticks, ring | ring 2.6, up to 5 away | 1.3, **Dent** | 80 | Out of the ring | No, from above |

**What Stand to does:** a soldier of his army who falls inside the ring gets up again once, 40 ticks later, with half health. At most 3 for one standard. If the standard or the bearer goes down first, the fallen stay down. While his standard stands he has only his fists: Pole sweep and Ferrule rest, and he shoves (as Standfast's Shove, 0.6). **Sound** `event.raid.horn` very soft at 0.6, cloth. **Death.** He will not let the pole touch the ground: he kneels and holds it upright. 40 ticks. It still stands there when one leaves.
### How they work together
- **Take turns:** at most two strike one hunter in the same 12 ticks; the others circle, load or close up (`A1Soldier.turn()`: a shared clock on the stage's `memory`).
- **Hook and pike:** an Unhorser drags or pulls toward a kneeling Standfast. A Standfast kneels when an Unhorser begins to whirl.
- **Shield and bow:** Fletchers stand 4 to 6 behind a shield. Their Rain falls on the way round it, not on the front. **Horse and line:** Standfasts hold a hunter in the lane; if they are slate, they pay for it.
- **Against a party:** Unhorsers and Fletchers go to whoever stands farthest back, Standfasts to the nearest, the Lancer to the line with the most hunters in it.
## 7. The purge, minute by minute
| Time | Group | Arr. 0 | Arr. 1 | Who | Wakes when | The place joins in |
|---|---|---|---|---|---|---|
| 0:00 | - | The Road | same | - | - | Wind, cloth, two far blades: tick, tick, tack |
| 0:15 | **1** | (0, 50) | (0, 50) | 2 Standfasts red, 2 Unhorsers slate, two pairs | A hunter within 12 | The first fencers. The rule "Old orders" is seen before it is needed |
| 1:10 | **2** | (-27, 46) | (27, 46) | 2 Fletchers slate on wagons, 2 Standfasts red who march at them on the spot | within 14, once 1 is down | Wagons are cover from arrows |
| 2:10 | **3** | ditch, (-52, 32), Fletcher on the parapet at (-59, 31) | engine, rooms at z 42, 34, 26, Fletcher at (60, 18) | 2 Unhorsers slate, 1 red, 1 Fletcher red | within 13 | Ditch: they vault over from edge to edge. Engine: they run up the walls |
| 3:30 | **4** | Redoubt (-60, 0) | Yard (60, 0) | Colour-Bearer, 2 Standfasts, 1 Fletcher, all slate | A hunter through the south door | One army, well led: nobody here hurts a friend |
| 5:10 | **5** | Crossing (18, 20) | Crossing (-18, 20) | Lancer red, 2 Standfasts slate, 1 Unhorser slate, 1 Fletcher red | A hunter within 16 of (0, 20) | The Press breaks a charge. Lanes run 56 long, east and west |
| any | **6**, side way | engine (60, 36), (60, 24) | ditch (-52, 32), (-67, 26) | 2 Unhorsers red, 1 Fletcher slate | within 12 | Not needed for the Lord. Behind it: the guest of a red gate, and the courier |
| 7:00 | - | Fore Gate | same | - | Groups 1 to 5 down | The ranks part (below) |
| 7:30 | **Lord** | Killing Ground | same | Oskarn | A hunter within 24 of the heart | Sections 9 to 11 |
| 15:30 | - | | | | He falls | Section 12 |

- `areas()` 5, `enemies()` 24. Group 6 is put down as group 6 and not counted for the way. **`senses()` is 0 for all.** The plan wakes groups itself, and only if `awake()` + the group's size is at most `most()`. A group that is struck wakes at once in any case; banks keep all others out of sight of a bow.
- **Party:** `count()` for each kind, `elites(1)` for the elites. Group 5 for four hunters: 8 + 1, with the twist 8 + 2 = `most()`.
- **The ranks part.** When group 5 falls: 20 ticks of silence. The Press stops pushing. At all three gates the shields come down with one clap, the men step back left and right and lower their heads (`shieldwall` state 1; `WALL` removed at tick 30). The chained wagons roll aside. They are never fought: they are his honour guard.

**Before he is raised** he is already there, as a prop: `marshal` in state "vigil" at (0, 0, -40), looking north, unmoving, only the banner stirs. `lord(stage)` removes it and puts the Lord on the same spot, so nobody sees a change.
## 8. Hunt and hold
**Hunt.** Groups 1, 3 and 5 only (13 creatures), and the Lord, loose from the start. `ambushes()` false: he has his own way.
- **He rides the round** (hunting road, section 2) from point to point, by plain steering, not by path search over the whole place. Five seconds before he reaches the area a hunter is in, his horn sounds from his side and the ground hums. Then he turns off the road, makes **three attacks**, and rides on. So the hunters choose where they stand when he comes: by a hedge, behind the Press, in a wagon's lee.
- In the ditch, the engine and the redoubts' doors his horse cannot follow. He stands at the edge and uses the Colour Sweep downward (reach 7, height difference to 5). In the engine he drives the standard through the skin: Dress the Line through the wall, lanes drawn on the floor. No place is safe for longer than 8 seconds.
- **On foot** he follows the nearest hunter over the road. **Third phase:** the Last Charge needs a field (section 10). If he is in none he draws back to the nearest, fighting whoever is within 8. Killing him ends the hunt; groups left standing go with him.

**Hold.** What is defended is **the beacon that was to call the relief**: a fire basket on three crossed spears, in the Camp. Nobody has kept it lit but the hunters. `begin` puts it, the hedges H4 and H5 and the open gates, no creatures. The Camp's middle is clear: a field of 64 x 24.

| Wave | From | Who (one hunter) |
|---|---|---|
| 1 | north gate | 3 Standfasts red, 1 Fletcher red |
| 2 | west and east gates | 2 Unhorsers slate, 2 red, 1 Fletcher slate |
| 3 | arr. 0 west gate, arr. 1 east gate | Lancer, 3 Standfasts slate, 1 Fletcher slate |
| 4 | north gate | Colour-Bearer slate, 2 Standfasts slate, 1 Unhorser red |
| 5 | all three | Lancer red, Colour-Bearer red, 2 Unhorsers slate, 1 Standfast red, 1 Fletcher slate |
| 6, red gate only | all three | 2 Lancers, 2 Standfasts slate, 1 Fletcher red |

- They are put down 18 blocks outside their gate (north: x -12..12, z 16, before the Press), so the hunters have 5 to 6 seconds. Whoever would be more than `most()` awake waits outside and is added as soon as one falls.
- **The beacon burns as high as it has strength,** 5 blocks down to a glow. Under a third it spits sparks and rings like a cracked bell once a second.
- **Then he comes for it:** raised at (0, 0, 28), through the north gate, mounted. He keeps 5 or more away from the beacon, except in every third Ride Down of the first phase, whose lane goes **through** it (that costs it 5 to 10). The two hedges stand so that they can stop just that. In the third phase the wave crosses the Camp from west to east. After the hold the chest still rises on the Killing Ground: the hunters walk there through the field at peace, in sunlight.

**Twists.** *Darkness:* the fog of the effect hides the far field; the ring of the sun, all warnings and embers stay visible. Lanes are drawn from both ends. *Double elites:* two standards or two Lancers, who ride opposite each other. *No natural healing:* nothing special. *Time limit* (19 minutes; not in a hold): the black disc creeps across its ring: at half time the ring is thin on the left, with two minutes left the horn sounds each 20 seconds. *Burst on death:* they burst 20 ticks after they fall, and that hurts the other army too, 35%.
## 9. The Lord: Oskarn, the Unrelieved Marshal
**Look.** As in the picture. A horse of bare ribs under black hide, one iron foreleg lifted, a steel spike on its brow, ember eyes. Over it a cloth in nine torn strips, red, each third one gold. The rider in old iron, square shoulders in three plates, the top one gold; a flat helm with a gold rim, one slit of ember light, a red plume that runs from brow to neck. In his right hand the standard, twice his height, leaning a little forward: five red widths and one gold one in the middle. A red cloak of nine strips behind. **Outline at 40 blocks: a rider under one huge torn flag with a bright stripe.** Copy the shapes from `marshal()` in `tools/GateConcept.java` at 1.7 instead of 2.1.

**Mounted:** 8.2 to the helm, 9.4 with the plume, 14.2 with the standard; hitbox 2.8 x 8.0; speed 0.34. **On foot:** 7.2 to the helm, 11 with the standard; hitbox 1.8 x 7.0; speed 0.29. The hitbox changes through `getDefaultDimensions` by `form()`.
`GateLord.lord(Rank.A, 1.6, 0.30)`, health 45, bar red. Three phases of equal health, also in a red gate. He looks at whoever he fights, never at the hill, once he has turned.

**Phase 1, "Mounted".** He rides a curve of 12 to 16 round his hunter, then comes in. **Of every 20 seconds he stands or walks within a sword's reach for at least 8**, the breaths below included. If nobody has reached him for 10 seconds he comes to them at a walk.
**Turn to phase 2 (90 ticks).** The horse stops. It lowers its head, folds its legs and lies down: it is allowed to end first. He stands over it, one hand on its neck, for 30 ticks. Then he takes the standard in both hands. The horse stays as a prop, and he never steps on it.
**Phase 2, "On foot".** Slow and heavy. Walks straight at his hunter, at 6 blocks he halts for 10 ticks, sets his feet, and begins.
**Turn to phase 3 (100 ticks).** He plants the standard, kneels and looks up at the sun. Its ring flares. All ranks on the hill and on the bank lift their spears at once. From everywhere, hooves. He stands up. The cloth now burns along its edge and does not burn away. At tick 100 the first Last Charge begins.
**Phase 3, "The whole field".** As phase 2 but quicker (all rests x 0.8), with the wave every 440 ticks and the Square between two waves.
## 10. All attacks of the Lord
| # | Attack | Phase | Warning | Reach | Power | Rest | Answer | Parry |
|---|---|---|---|---|---|---|---|---|
| 1 | **Ride Down x** | 1 | 34 ticks: three steps back, hoof scrapes, the standard drops level; lane drawn to its end, fixed for the last 10 | lane 4.4 wide, 10 past the hunter, 44 at most, 0.95 a tick | 1.4, **Dent**, throws 8 to the side | 70 | Leave the lane, best with a **hedge** between him and you | Yes: no throw, and the horse stumbles 30 ticks |
| 2 | **Colour Sweep x** | 1 | 22 ticks: the standard goes back, its cloth hisses along the ground | 7.5; 200 degrees, its middle turned 40 degrees to his right | 1.0, throws 7 | 45 | Stand on his **left**, the rein side, or parry | Yes |
| 3 | **Rear** | 1 | 26 ticks: the horse rises, screams, ring under its hooves | exact ring 4.0, middle 3.2 ahead | 1.5, up 0.6 | 60 | Out of the ring, then back in | No, from above |
| 4 | **Dress the Line x** | 2, 3 | 16 ticks, then three thrusts 14 ticks apart, each after a new half step; turns at most 25 degrees between them | lane 8 x 2 | 0.6 each, third **Bleed** | 50 | Parry the third, or circle to his back | Yes, each |
| 5 | **Plant the Colours** | 2, 3 | 30 ticks: standard lifted straight up in both hands, ring | exact ring 4.5 | 1.3 | 60 | Out of the ring. Then cut the standard down | No |
| 6 | **Taken in the Colours** | 2, 3 | 20 ticks: he lets the cloth fall over his arm, then throws it like a net | lane 9 x 2.4 | 0.5; `Holds.seize` 30 ticks, 2.6 ahead, 3 up, wrapped; then `toss` 8 for 0.8 | 160 | Sidestep or parry. **A friend's blow cuts the cloth** | Yes |
| 7 | **The Last Charge x** | 3 | 50 ticks: thunder from one side, front drawn as lanes on the ground, gaps left dark | the whole field, 0.8 a tick | 1.4, **Dent** | 440 between two | Stand in a gap or behind a standing hedge | No: the field does it |
| 8 | **The Square** | 3 | 40 ticks: ranks step off the bank and form a square of pikes round him and his hunter, 26 across; it closes to 18 in 100 ticks and stands 140 more | touching the pikes: 2 deep | 0.5, pushed in 3, at most once in 20 ticks | once between two waves | Fight him inside, keep off the edge. Friends outside: strike one side six times and it opens | No |

Also the base's kick (0.7, orange ring) for whoever stays behind him. More on three of them:
- **Plant the Colours.** After the blow the standard stays in the ground for 160 ticks and he fights with his sword: Dress the Line at reach 5, no Taken in the Colours. Every 60 ticks one fallen red soldier rises within 9 of it (a Standfast with 0.4 health, two alive at most, not counted, gone with the standard). Strike the pole four times: it topples, and he **reels 70 ticks**. If nobody does, he walks back and pulls: 40 ticks with both hands at the pole. One hunter does it between two thrusts; a party sends one to the pole.
- **The Last Charge.** Twelve riders, 5 blocks apart, each striking 4 wide. Two side by side are missing for each **gap**: 11 blocks free, drawn dark. One gap for one or two hunters, two for three or four (in the Camp and the Crossing five riders and always one gap); its middle is never more than 12 blocks to the side of a hunter, so it can be walked to. On the Killing Ground the wave comes from the hill, over the bank at z -56, and goes out over the south bank at z 12; in the Camp from west to east. **He runs at its head**, 6 blocks before it, opposite the gap, on his own drawn lane (3 wide, 1.3, parry). Behind an unbroken hedge a strip 6 wide and 8 long is safe too: the wave parts there. At the far end he leans on the standard and breathes: the longest opening of the fight.
- **The Square** is a prop of its own (`square`), standing on a square the server works out from `age`. It is centred 2 blocks before him when it forms and never crosses a bank. A hunter outside can always walk round it.

**His order.** Never the same attack twice running, except Ride Down in a hunt. 1: Ride Down, then one or two of Sweep and Rear, then again. 2: Dress the Line at under 8, Taken in the Colours at 5 to 9 on whoever stands farthest back, Plant the Colours every fourth. 3: wave, Dress the Line, Plant or Taken, the Square, Dress the Line, wave.

| Opening after | He | Ticks | |
|---|---|---|---|
| Ride Down, missed | wheels at the end of his lane | 40 | |
| Ride Down into a hedge | the horse is on its knees in the stakes | 90 | 30% more damage. The hedge is broken for good |
| Rear | hooves deep in the mud | 45 | |
| Dress the Line, third parried | drops the point | 35 | |
| Plant the Colours | standard cut down | 70 | 40 if nobody cuts it |
| Taken in the Colours, missed | hauls in the wet cloth, hand over hand | 45 | |
| The Last Charge | leans on the standard, breathing | 80 | 20% more damage |

**A party does better at** 5, 6 and 8. **One hunter manages all:** 5 ends by itself, 6 can be parried and lets go after 30 ticks, 8 is a duel. **Sound.** Horn: own file, or `item.goat_horn.sound.2` at 0.6. Hooves `entity.skeleton_horse.gallop_water` at 0.5. He never speaks. Out of his helm, when he breathes: wind.
## 11. How the place joins the fight
- **Hedges** of crossed stakes: H1 (-14, -10), H2 (14, -10), H3 (0, -29) on the Killing Ground, H4 (-22, 40) and H5 (22, 52) in the Camp (these two only in a hunt and a hold). 6 long, 2 deep, 2.2 high, `WALL` inside, lying across the usual line of charge. Ride Down ends at the first unbroken hedge its lane touches. Broken ones stay broken (blocks to air; `begin` lays them again), so **each one used in phase 1 is a shelter less in phase 3.** The gaps are always enough without them.
- **A field** is what his great moves are measured on (`record Field(cx, cz, halfX, halfZ, alongX)`): the Killing Ground (0, -22, 28, 28, north to south), the Camp (0, 46, 32, 11, west to east), the Crossing (0, 20, 27, 8, west to east). Attacks 1, 7 and 8 are cut to the field he stands in; the Square is 16 closing to 14 in the Crossing and the Camp.
- **Old orders** hold for him too: Ride Down and the wave take 60% from slate soldiers, whatever is left of them.
- **The ranks** on hill and bank turn their heads to whichever hunter was hit last, and flinch at each stagger of his. **Puddles** splash under every charge, 6 ticks before it arrives at them: a warning on the ground for those who look away.
- Built or dug ground does not stop him: he steps 1.6. A lane blocked by more ends there and he wheels early. The wave is not stopped by anything built.
## 12. The ending, second by second
`endingTicks()` 280. The Lord's own death takes 1 tick: `GateA1` keeps his last place and turning, and at tick 0 puts the prop `marshal` on foot there (moved 4 west if within 4 of the chest).

| Second | Seen | Heard |
|---|---|---|
| 0.0 | He stops in the middle of a blow, as his soldiers did when they were disturbed. Everything stops: wave, ranks, cloth | The wind stops. No blades |
| 1.0 | He lowers the point. He looks south, over the hunters' heads, to the road | Nothing. At 2.0 **a horn, once, far off, from the road.** Clear, not his |
| 3.0 | He sets the standard upright in the mud and lets go of it. He lifts his hand to his helm: a salute, to the hunters | Iron on iron, small |
| 4.5 | On the left edge of the black sun a bead of light, white | One long low note, falling |
| 5.0 to 9.0 | The black disc slides off to the right. **A line of light comes over the hill** and down across the field to the road, 44 blocks a second. Where it has passed, colours are colours: the mud is brown, the cloth is red and blue | Cloth, thousands of times, like rain |
| 5.5 to 9.5 | **With the line the banners drop,** row by row from the crest to the Camp: each cloth lets go of its pole, folds and lies down | |
| 6.0 to 9.0 | The ranks lower their spears and lie down, as one lies down after a long day. In the Press both lines let go, stand a moment brow to brow, and sit down back to back | A breath, from very many |
| 9.0 | His horse (if he lost it) lifts its head and lays it down again. The line of light reaches him. He takes off his helm. There is nobody in it, only light through the neck of the armour | Nothing |
| 10.0 | The armour settles on one knee and is empty. **His standard drops last** | Cloth, one |
| 11.0 | Smoke from the tower pans, their fires are out. The sky is pale gold low down and blue above, puddles shine | A lark |
| 14.0 | The chest rises at (0, 0, -12) | |

`hall` state 2: over 5.0 to 11.0 s the dome goes to `0x6E6A5E, 0xA8A08C, 0xE8D2A0, 0x9CC0DC, 0x5C93C8`; the black disc moves 14 degrees to the right and fades, a sun `0xFFFFF6DC` of 6.7 stays behind; fog `#d8c49a`, near 90, far 300; light 0.86, 0.80, 0.70 + 0.2 lit. The spears stay standing: that is what is left. In the bank's shade the honour guard sits.
## 13. The hidden thing: the order to stand down
A courier sits against his sitting horse, both long dead, both seeming asleep. In his lap a brass message tube with an unbroken seal. His lantern burns **white**, the only cold light in the gate, small and low. The bell on the harness rings once every 6 seconds and can be heard to 16 blocks (`block.note_block.chime`, 0.35, pitch 1.6). Places: section 2, "Hidden courier". From the main way neither the light nor the bell can be noticed; hoof prints, a line of `gravel` spots two apart, leave the road at the Camp's side gate and lead there.
Touch the tube (`stage.prop(..., 1.2, 1.2, ...)`): the seal cracks, his hand lets go, `stage.find(hunter)`. The lantern goes out. No word is shown.
**It is remembered** (`memory` "order"). At second 3.0 of the ending the Marshal holds the tube. He opens it, looks at the sheet for a second, folds it, puts it under his breastplate, and only then salutes. The fight is not changed by it.
## 14. Red gate, gate stone, sound
**Red gate.** Rank A has three phases already and the base allows no fourth. So, instead:
1. **The horse gets up.** In the turn to phase 3 the fallen horse rises as bones with fire between them and he mounts again. Phase 3 uses the mounted shape. Dress the Line and Taken in the Colours are done from the saddle (reach +1.5, he stands still for them), and each Last Charge is followed at once by one Ride Down back through the field. His breath after the wave comes after that and is 100 ticks.
2. **The guest:** the Ferrous Wroughtnaut (`mowziesmobs:ferrous_wroughtnaut`), standing in the Yard (arr. 0) or the Redoubt (arr. 1), among armour of both armies. It fits: it stands until disturbed. Not needed for the Lord. If its mod is missing: a Lancer with a slate Standfast at each side.
3. Sixth wave in a hold. Chest one tier up (base). The sun's ring is blood red, the first bank of cloud black.

**Gate stone.** `stone()`: `mud_bricks`, `packed_mud`, `dark_oak_log`. `leak()`: `falling_dust` of `red_wool`: threads of old banners. Colour `0xE0582A`. Wished for, if the base gets ornaments: six leaning spears round it and one torn banner.

**Sound and air**
- Under everything wind over wet ground, and from all sides, near and far, the fencers' three notes: `block.anvil.place` at 1.9, very soft, two high, one low. **The nearer the end, the fewer:** each fallen group takes a part of them away. Before the Lord only one pair is left, far off.
- Steps `block.mud.step`. The Press: wood creaking, 8 s. Engine: chains, planks. Ditch: dull, a drip. No music before him. Phase 1 drums in the time of a canter, phase 2 half as fast, phase 3 double and a horn. All from `block.note_block.basedrum` and `event.raid.horn`, until there is a file. Particles, 60 at most: ash falling slowly, one spark in twelve; red threads near banners; mud under hooves.
## 15. Building notes
**Blocks, about 116,000** (limit 200,000): ground, two thick, with hill and valley sides 77,000; banks, earthworks and ditch 16,000; engine 4,800; two war towers 6,800; Road and Camp 2,700; unseen barriers and lights 8,300.

**Files.** `GateA1` (room, groups, clears, ending), `GateA1Field` (blocks), `GateA1Shapes`, `GateA1Soldier` and the five creatures, `GateA1Lord`, `client/GateA1Art`. Words: `gatea1.name`, `gatea1.lord`, `entity.solo_leveling.ga1_standfast`, `_unhorser`, `_fletcher`, `_lancer`, `_bearer`, `_marshal`. **Ground.** The height function of the picture (`lastCharge()` in `GateConcept.java`), stretched: hill `22 * exp(-((x+6)^2/3000 + (z+88)^2/700))`, valley sides from |x| 74. All walked areas are set flat after it, with 3 blocks of blending. No single-block bumps where one fights.

**Hard parts**
1. **A field that looks full and runs well.** Spears in `hall`, by `hash`, thickest up the hill, none within 2 of a way. Look at it from the Road before any creature is made.
2. **The Marshal's outline**, mounted and on foot, against the red sky at 60 blocks. Compare with the picture.
3. **Mounted movement** by hand: steering toward a point on his curve, 6 degrees a tick at a canter, 14 at a walk; never path search; 3 blocks ahead must be free or he turns. Legs from `step`, so that hooves do not slide.
4. **Ride Down and the wave** move by hand each tick; the server tests lane against hunters, each hit once, and the art works out the same place from `acting`. The wave is one prop with 12 bones; its `state` holds the gaps as bits, so server and art agree.
5. **An attack broken off** (stagger, phase, death, unload) must put back: the standard in his hand, the Square gone, cloth and `Holds.drop`, risen soldiers gone, hedge blocks as they are.
6. **Banners that drop** use `size` and `move` on their bones; the light line is the art's, z as a function of `since`.

**Order.** 1 ground, banks, road, sky: the view. 2 Spears, banners, towers. 3 Standfast and Unhorser with the fencing loop. 4 Camp, Crossing, ditch. 5 Engine. 6 Fletcher, Lancer, Bearer. 7 Marshal, phase 1, hedges. 8 Phase 2. 9 Phase 3. 10 Ending. 11 Hunt, hold. 12 Courier, red gate, sound. **If time is short,** leave out the Square (then `The Last Charge` comes every 300 ticks), then the Press moving. Never the ending or the fencers. **Views for the test:** the Road; the fencers from 5 blocks; the ditch from (-48, -2, 46); the engine's inside from z 52; the Press; the parted ranks; the vigil from the Fore Gate; each creature in each attack; each attack of the Lord at tick 20; the wave from (0, 1, -10) looking north; seconds 4.5, 7, 10 and 13 of the ending; high from the south-east.

**The builder must check**
- [ ] Both arrangements: heart, beacon and every group can be walked to; nobody in a wall; under 200,000 blocks; two buildings are the same. Closed gates cannot be walked round; the hunting road is 8 wide everywhere for a body of 2.8.
- [ ] Never more than 6 awake for one hunter: sleeping group shot from afar, double elites, wave 5.
- [ ] Old orders: a blow hurts the other army once, never its own; a sleeping pair cannot kill each other.
- [ ] A soldier who may still get up keeps his group from being over, and the purge never hangs when the bearer dies in that moment.
- [ ] One hunter with a sword reaches the mounted Marshal for 8 of every 20 seconds. Each wave leaves a gap within 12 blocks of every hunter: beside a bank, in the Camp, with a hunter who runs.
- [ ] Hold: he never drains the beacon just by standing. Hunt: he is never stuck, and nobody is safe in the ditch or engine for long.
- [ ] Warnings read on brown ground and puddles, with shaders, and in Darkness. 100 frames a second from the Road and in a Last Charge.
- [ ] After a win, a wipe and a second fight: sky, hedges, gates, banners and prop states start fresh. The ending with the order and without; when he dies on the chest's place, mounted (red gate), in the Camp.
- [ ] The guest: spawns by code, stays in its place, breaks no blocks, shows one bar, drops nothing it should not.

**What the base lacks for this gate**
1. **The hold's strength** is not readable from `GateStage` (`run.anchor` is in `SealedGates`); the beacon wants `stage.anchor()`, 0 to 100. Until then it burns full. Nearness alone lets the Lord drain it (5 each half second within 3 blocks); this gate keeps him away by hand.
2. **`GateArt.sky` knows no state.** The way round is in section 4; `sky(GateSky, state, since)` would be cleaner.
3. **`chest()` is the same for every clear;** a hold here would like its chest in the Camp. **The gate stone** takes blocks only, no carved ornament.
4. **Time left** (time limit twist) cannot be read by a plan. Without it the sun does not show it. **Red gates of A and S gain no phase** (three at most), so this plan gives something else.
## 16. Choices made
1. **Two dead armies, not one,** red (his) and slate. They fence in their sleep and hurt each other when awake. The gate's own idea, and the one to try first.
2. **He is a man on duty, not a tyrant.** The horse is let go before he is. **The order that never arrived** is the hidden thing; finding it changes only the ending. No words.
3. **Mounted phase with hedges:** use them early, or keep them for the wave.
4. **The honour guard is never fought.** The arrangements swap ditch and engine as main way and side way, so both are always there.
5. **A hold is about a beacon in the Camp,** near the entry, because waves reach an unguarded anchor in seconds.
6. **Straw-yellow warnings** instead of orange, for this gate alone. 176 blocks long instead of 160, a tenth over, so the hill has room.
7. **No fourth phase in a red gate:** the horse gets up instead. Guest: Ferrous Wroughtnaut; Kobolediator would fit too.
8. **Health** of the creatures 27.6 in all and 45 for the Lord is meant for about 16 minutes. A guess until played.

## 17. As built: where it differs from the plan

Built 2026-12-26 in `GateA1*.java`, `client/GateA1Art.java` and `assets/gatea1/`. It compiles; **it has never been run in a game**. The figures were drawn outside the game with the build's own shapes and poses: `a1-last-charge-figures.png` (every frame of a pose is one of the build's).

| Planned | Built | Why |
|---|---|---|
| The Marshal strikes down into the ditch and through the engine's skin | He lifts his hand and the ranks loose three marked volleys at whoever hides there, at most every 150 ticks | One answer for every hiding place, and it can be read from inside |
| The Square's men step off the bank | They rise out of the mud round him; props do not stop them. Six blows from outside open one side | They come from the ground wherever he stands, also in the Camp and the Crossing |
| The ranks turn their heads to the hunter and lie down at the end | They lift their spears in groups, flinch when he reels, and sink into the ground at the end | 1,152 boxes in 8 bones; a bone for each head is too many |
| Unhorsers may run up a wall and vault from there | They vault, from the ground only | Left out: a move of its own for two places |
| A hold's waves are put down 18 blocks outside their gate | North at z 15 to 17; west and east ten blocks outside, behind the banks | What the ground there allows |
| After a hold the chest rises on the Killing Ground | It stands in the Camp (0, 0, 41) | The base can do that now, and the beacon is there |
| Risen soldiers have 0.4 health | 0.33 of a Standfast (1.2), which comes to 0.4 | The same number, said in the code's terms |
| Group 2 wakes by nearness | It also waits until group 1 is down, unless it is struck | Keeps to six awake for one hunter |
| Six leaning spears and a torn banner on the gate stone, if the base gets ornaments | Blocks only | Left out; the base now has `dress` and `drift` for it |
| Drums and horn from the game "until there is a file" | So it is, for every sound | No sound files were made or downloaded |

**The ending** is tied to one clock (`GateA1.DAWN`, `LIGHT_FROM`, `LIGHT_RUNS`): the gold line, the falling banners and the light all read it.

**Carved boxes, counted:** the standing scenery 11,745 (spears, tents, stakes, wheels), ranks 1,152, banners 1,068, the wave 600, the Press 490, the Marshal mounted 385 and on foot 187, a Lancer 341, the foot soldiers 137 to 212. Ground, banks, walls, wagon road and engine skin are blocks of the game. **Blocks were not counted.**

**To look at first in a game:** the hall's 11,745 boxes against the frame rate; the wave over the north bank; both arrangements walked; the purge's shut gates; that the red gate's guest stays in its fort.
