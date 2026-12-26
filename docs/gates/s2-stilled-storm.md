# Gate s2: The Stilled Storm
Rank S. 200 blocks across. Lord: **Ysveld, the Drowned Helmsman**. Planned 2026-12-26; nothing built. Drawing: `s2-stilled-storm.svg` / `.png`. Look to keep: `docs/shots/gates/worlds/3-stilled-storm.png`. All of it is Claude's default, for the owner to change (section 16).

**How to read the numbers.** Places are (x, z) or (x, y, z) from the middle: x east, z south, y 0 at hunters' feet. 20 ticks are one second. Health is in ordinary monsters of the level. A blow is a share of that creature's own usual blow, `power(share)`. "Wide" for a `mark` is the number given to it; `mark` makes it a third wider by itself.
## 1. In one paragraph
A sea in the worst second of a storm, and that second has not passed. Rain hangs in the air and rings when a shoulder touches it. A lightning bolt stands in the sky, and stops short of the water. Across the whole north rises one wave, fifty-eight blocks high, its lip already curled over. In its face hangs a ship with her stern lamp still lit. Her helmsman would not let her go down, so nothing went down. Hunters walk through the troughs, over the crests, through a hulk, into a whirlpool one can climb about in. Each time a group falls **the storm gets one heartbeat of its time back**: everything lurches on and stops again, and the lip is lower. At the foot of the wave he turns round, with his ship's wheel on his back and her anchor in his hand. As he weakens the ice thaws, the floor begins to roll, the wave leans. When he falls, the thunder comes that was due a hundred years ago, and the wave comes down.
## 2. The idea, and the storm clock
**He holds the wheel, so the second holds.** Everything that moves in this gate hangs on one number, the **storm clock**, 0 to 8. A prop called `storm` (no body, at the heart) carries it as its `state`; every art pose reads it. A step is a **lurch**: 6 ticks when all sound is sucked away, 20 ticks of movement, then a crack like a gunshot, and stillness. The clock never goes back. A lurch hurts nobody by itself.

| Clock | Purge | Hunt | Hold |
|---|---|---|---|
| 0 | arrival | arrival | arrival |
| 1 to 4 | one for each of groups 1 to 4 down, in any order | one each time he goes under or a group falls, never past 4 | waves 1 to 4 down |
| 5 | he rises | he has lost a sixth of his health | he rises, after wave 6 |
| 6 | second phase | his first turn, wherever he is | second phase |
| 7 | third phase | third phase | third phase |
| 7 to 8 | runs by itself, very slowly, over 160 s of the third phase, then stands still | the same | the same |

Nothing happens if 8 is reached: there is no hidden time limit. The slow run is one act of the art, by `since`, with no server work.

**What each lurch shows:** the wave leans (section 6). His ship slides half a block down its face and rolls 2 degrees. The bolt grows by one segment and does not arrive. Hanging drops fall 1.5. The spout turns a sixteenth. Masts creak over by 1 degree. Drifting snow jumps on by a block.
## 3. The place
Room: x -100..100, y -24..64, z -114..100. `entry()` (0, 6, 88), `heart()` (0, 0, -34), `chest()` (0, 0, -34), `anchor()` (0, 0, -14) for both, `lordReach()` 24, `fallBelow()` -20, `fallCost()` 0.10, `sight()` 14, `areas()` 4. No height hurts: `tick` clears `fallDistance` for all hunters.

| | Area | Middle | Size | Ground | Purpose |
|---|---|---|---|---|---|
| A | Slack Water | (0, 88) | 22 across | 6 | The way in, the flat back of a swell. High on purpose: from a hollow the next swell would hide the wave |
| B | The Trough | (-20, 65) | 57 long, 14 wide | 6 to 0 to 1 | Arrangement 0. A valley, its sides 7 and more above the ground |
| C | Crest Road | (18, 58) | 106 long, 10 wide | 6 to 7 to 0 | Arrangement 1. The back of one long swell; the whole gate lies open from it |
| D | The Patience | (-52, 38) | 40 long, 13 wide, 9 high inside | 1 | A hulk, broken at both ends. Arrangement 0 goes through her hold |
| E | The Saddle | (0, 12) | 26 across | 3 | A shoulder between two seas; one looks down into the Lee from it |
| F | The Whirl | (50, 38) | 52 across | 1 down to -14 | A whirlpool, stopped: two spiral arms of ice, each a step of 1 to 2 |
| G | Field of Masts | (56, -12) | 38 across | 0 | A fleet lies under this ice. Only seven masts stand out |
| H | Hanging Rain | (-56, -12) | 38 across | 1 | Rain in the air, and a waterspout 44 high with a stair of ice round it |
| I | The Lee | (0, -34) | 60 across | 0 | His ground, flat, clear blue ice and snow |
| J | The wave | z -112 to -69 | 200 wide, 58 high | - | Drawn. Never reached |

**Ways.** Corners as (x, z, y), straight between them.
- **Arrangement 0, through the hold:** (0, 88, 6), (-5, 79, 6), (-20, 65, 0), (-36, 60, 1), (-44, 56, 1); through the Patience to (-59, 20, 1); (-46, 13, 2), (-22, 11, 3), the Saddle, (16, 20, 2), (26, 28, 1); down into the Whirl and out north at (54, 14, 1); (56, 4, 0), Field of Masts, (42, -20, 0), **east mouth** (26, -25, 0). About 290 blocks. Side way: (-48, 13, 2), (-53, 6, 1), Hanging Rain. Half widths 7, 5 in the hulk, 6, 6, 5, side 5.
- **Arrangement 1, over the crests:** (0, 88, 6), (5, 77, 6), (12, 67, 7), (18, 58, 7), (20, 52, 7), (19, 36, 6), (24, 20, 4), (38, 7, 1), Field of Masts; back by (44, -2, 0), (22, 6, 2), the Saddle, (-22, 8, 2), (-42, -2, 1), Hanging Rain, (-42, -20, 1), **west mouth** (-26, -25, 0). About 260 blocks. Side way: (25, 19, 4), (36, 16, 2), (44, 14, 1), down the Whirl. The Patience is seen, not used. Half widths 5, 6, 5, side 4.

**Ground.** One method `h(x, z, arrangement)` gives every height, rounded:
1. The swell of `GateConcept`: `w = 5 sin(.07x + .05z + 2n) + 3.4 sin(.13z - .03x) + 3n`, height `1 + w (1 + .012 max(0, -z - 54))`, `n` the smooth noise there at sizes 30 and 11. Around the Lee it is at least 7. Highest 15.
2. A way or round area takes its own height within its width. Beside a trough or area the ground rises within 4 blocks to 7 above it (where the way itself lies high: to y 7, but 3 above it at least). Beside the Crest Road and Slack Water it falls away gently over 7 blocks.
3. The Whirl: `1 - .62 (26 - r) - 1.4 f min(1, (26 - r) / 6)`, `f` the fraction of `angle / pi + r / 9`; within 5 of the middle, -14.
4. The Lee: 0 everywhere within 30 of (0, -34).

A trial of these formulas (2026-12-26, outside the game) gave 41,100 columns and 126,000 blocks, both arrangements alike, and every area, the heart and the Lamp could be reached with steps of 1.
- **Off the ways.** In places (Slack Water, the Whirl's rim, the Crest Road's sides) one can wander out on the open sea. It is safe and leads nowhere. If a hunter is over 14 from any way or area for 8 s, spray whips up and they are set back on the nearest way, free of charge.
- **Both mouths of the Lee** are open in `build`. In a purge `begin` closes the mouth in use with a wall 11 wide, 7 high, 2 thick of `PALE_ICE`, a drawn breaker over it, and the other with the same. `opened` lets the one on the way melt from the top, one row in 6 ticks. Whoever gets into the Lee earlier (dug or built) is washed out to that mouth by spray, unhurt. In hunts and holds both stay open.
- **From the way in** (looking north, eyes at y 7.6): *near*, hanging drops as big as fists, and a swell on each side; *the fight*, the trough or the crest leading off; *far*, over everything, the lip of the wave, the lit ship in it, the bolt. Worked out with the same formulas: the ground hides the wave only below y 15 in its middle, so lip, crest, ship and face are all seen.
- **Backs to rest against:** the hulk's sides, the seven masts, the foot of the spout, four **ice teeth** in the Lee (blocks, 2 x 2 x 4 high, at (-16, -22), (16, -22), (-19, -44), (19, -44)).
## 4. Blocks
No slippery ice where anyone walks: `packed_ice` and `blue_ice` only from the second layer down.

| Part | Blocks |
|---|---|
| Top layer | `FloorBlocks.CLEAR_ICE`; `PALE_ICE` in long streaks along the swell; `snow_block` where noise is over .7 and on every crest over 5 |
| Under it | `blue_ice` and `packed_ice`, half and half by `hash`; two deep, more where a neighbour is lower |
| The Whirl | the same, arms edged with `snow_block`, middle `BLACK_ICE` over `blue_concrete` |
| The Lee | top `CLEAR_ICE`, 1 in 4 `snow_block` in drifts; the lead cells `CLEAR_ICE` always; under all of it `BLACK_ICE` at y -2 and `blue_concrete` at -3, never removed |
| The Patience | deck and hold floor `dark_oak_planks`, `spruce_planks`; hull of real `dark_oak_planks`, `spruce_planks` and dark oak logs, fences for rails; carved only: rigging, guns, hammocks, splinters, icicles (owner's rule on real blocks) |
| Waterspout | its column real snow, pale, packed and blue ice in winding streaks, y 1 to 26, radius 3.4 to 4.6; three carved rings turn above it |
| Spout stair | `PALE_ICE`, 3 wide, radius 5 to 8, y 1 to 22 in two and a half turns, a ledge 5 x 5 on top |
| Masts | real dark oak logs 9 to 11 high; carved: tops, yards, shrouds, sails, and the trunk only while a mast falls |
| Behind the wave | `WALL`, one thick, 7 south of the wave's foot, from the ice up to y 24 |
| The wave's foot | real ice and snow up to about 32 high on the side one sees, where it does not move; the carved part grows out of it |
## 5. Light, sky, air
- **Accent: aurora green `#5fe3c0`** (also the gate's colour). The only warm light is the ship's lamp, `#ffd98a`, and his buttons. Warnings are orange `#ff7a1e`; nothing else on the ground is orange.
- Unseen light 12 at y 5 over every way and area, every 7 blocks; 15 round the rim of the Lee, 9 above the ground. No lamp is ever put out during the fight.
- `sky`: `dome(0x060d1c, 0x0b2036, 0x2c5870, 0x122a44, 0x060d1c)`; `stars(700, 0xFFDDF6FF, .35)`; aurora: until the base has curtains, eight `bank`s one above another from 6 to 48 degrees, green `#30d8a0` below, violet `#7a5ad0` above, alpha 50 down to 6, drifting 0.15 degrees a second. **It is the only thing in the sky that moves**, so the stillness is noticed.
- `fog` `#1c4256`, near 70, far 300. `light`: red .42 + .55 lit, green .52 + .50 lit, blue .62 + .42 lit.
- Particles, at most 80 near a hunter: `snowflake`, spawned with no speed, so they hang.
## 6. The wave: exactly how it moves
- **Its foot is real ice and snow blocks, and what moves is one carved shape, `wave`.** All of it in blocks would cost about 40,000 and could not lean. The renderer draws shapes solid, without see-through, so light in it is made with paint: every fifth column a pale stripe with a weak glow (.25), and the part round the ship brighter.

**Making.** 20 upright **staves** side by side, each 10 wide, from x -100 to 100, overlapping by .4. In each stave 5 columns of 26 flat bars, 2 deep, plus 15 `shard`s of foam on the lip: 145 boxes, 2,900 in all. A column follows this line, `t = x / 100`, `k` 0 to 26, `a = 1.3 pi k / 26`, `c = max(0, k - 9) / 17`, `H = 62 (1 - .42 t²)`:
- `y = -4 + H sin(min(pi/2, .62 a))` up to k 15, then `-4 + H (1 - .34 ((k - 16) / 10)^1.7)`
- `z = -96 + 26 t² - 16 cos(.55 a)(1 - c) + 27 c^1.25`
- **Joints.** Four bones to a stave, each hanging on the one below: `foot` (k 0 to 8, turns about k 0), `belly` (9 to 15), `crest` (16 to 20), `lip` (21 to 26). 80 moving bones. Turning about x tips a bone forward, to the south. Over each joint lies a row of foam shards that belongs to the lower bone and hides the gap (12 degrees at most in the fight).
- **During the fight** it only leans. Degrees added at each joint, and where the lip then is in the middle:

| Clock | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 |
|---|---|---|---|---|---|---|---|---|---|
| foot | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7.5 | 11 |
| belly | 0 | 0 | .5 | 1 | 1.5 | 2 | 2.5 | 3 | 4 |
| crest | 0 | 0 | 0 | 0 | 0 | 0 | 1 | 1.5 | 2 |
| lip | 0 | 0 | 0 | 0 | 0 | 1 | 2 | 3 | 4 |
| Lip: z, y | -69, 37 | -68, 36 | -68, 35 | -67, 34 | -67, 33 | -66, 32 | -66, 30 | -66, 28 | -65, 25 |

A step goes from the middle outwards: stave at x begins `|x| / 16` ticks late. It overshoots by a fifth and settles in 8 ticks. The Lee's rim is at z -64, so **the wave never hangs over anybody who stands in the Lee**; only what falls from it does.

**Coming down** (the ending; ticks since he fell). Also a move of the whole stave, and its height squeezed towards the foot:

| Tick | foot | belly | crest | lip | move z, y | height | Lip: z, y |
|---|---|---|---|---|---|---|---|
| 0 | 11 | 4 | 2 | 4 | 0, 0 | 1 | -65, 25 |
| 50 | 13 | 6 | 4 | 4 | -2, -2 | 1 | -68, 20 |
| 80 | 17 | 12 | 8 | 4 | -8, -5 | 1 | -76, 10 |
| 110 | 22 | 20 | 12 | 4 | -17, -8 | .95 | -90, 0 |
| 140 | 26 | 26 | 16 | 4 | -26, -8 | .7 | -103, -5 |
| 180 | 28 | 28 | 18 | 4 | -30, -8 | .25 | gone |

Between rows ease in, never out: water falls faster and faster. It sinks back as it falls, so it never cuts through the Lee or a hunter's view. From tick 110 its place is taken by the surge.
- **The surge** is the shape `surge`: 20 pieces, each 10 wide, three layers of tumbled foam, 7 high, 14 deep, 500 boxes. Its front is at z -66 at tick 110 and runs south at 1.0 a tick to z 100 at tick 276. **It parts round the Lee as round a bow:** pieces with |x| under 34 slide outward along the circle of radius 34 round (0, -34) while the front is between z -68 and 0, and are 1.5 high there; then they close again.
- **Behind the front the frozen sea goes.** `begin` has sorted all swell blocks at y -1 and above, outside radius 31 of the Lee, into lists by chunk section, north to south: about 70,000 blocks in some 150 lists. Each list is set to air in one tick, once the front is 4 past it, at most two lists a tick, and only where the block is still ours. Each section is thus drawn anew once, and always behind foam.
- **The calm sea** is the shape `calm`: 22 strips across, 10 deep, 240 wide, with a hole of radius 29.5 for the Lee, top at y -.9. Each is hidden (mode 3) until the front has passed it; then it rolls, .25 up and down, a wave running south in 6 s.
- What is left is one round floe, 60 across, on an open sea. The chest stands on it.
- **The floor that rolls** (his Running Sea). A swell is the shape `roll`: 12 pieces in a line 60 long, 4 deep, 1.7 high, in the look of the floor with white cracks, two pieces left out as **gaps 6 wide**. It crosses the Lee from z -62 to -6 at .35 a tick (160 ticks), each piece sinking at the rim. The server works out the same line. Whoever is on it with feet under 1.2 above the floor is struck once a swell. No block changes.
- **The floor that thaws.** In the Lee six **leads**, 3 wide, run outward from 12 to 28 from the heart, at 30 degrees south of east and every 60 on; a **ring** lead lies 10 to 12 out. Thawing sets their top blocks (y -1) from `CLEAR_ICE` to `water`, 20 a tick, with the black ice one below as a bottom; cracks and steam show 30 ticks before. Real water moves by itself, with shaders too: that is the point. Phase 2: the leads to the north, south-east and south-west. Phase 3: all six and the ring, about 430 blocks; 85 in 100 of the ground is still ice. Water is one deep: it slows, gives one **Frost** each 40 ticks, and one steps out of it anywhere. `begin` freezes all of it again.
## 7. The creatures
Four kinds and two elites. **All of them live in stopped time:** between two moves they stand still as a picture, in the middle of a gesture, for 8 to 16 ticks, then do the next thing a third faster than one expects. Warnings are never shortened by it. Asleep they are simply part of the scene.

| | Job | Health | Damage | Speed | Body | Wounds |
|---|---|---|---|---|---|---|
| Stillhand | flank | 1.0 | 1.0 | .29 | .8 x 2.2 | Bleed |
| Spindrift | fly | .5 | .8 | by hand | 1.4 x .9 | Frost |
| Leadsman | shoot | 1.0 | 1.0 | .24 | .9 x 3.1 | Dent |
| Bulkhead | guard | 2.5 | 1.2 | .20 | 2.0 x 3.6 | Dent |
| The Prow | charge, elite | 7 | 1.4 | .30 | 2.8 x 4.4 | Bleed |
| The Trawl | burrow and grab, elite | 6 | 1.2 | .28 | 3.0 x 2.4 | Frost |

- **Stillhand.** A sailor in yellow oilskin, stiff with ice, leaning as if against a wind that stopped long ago. Under the sou'wester only a beard of icicles. A boathook. From 30 blocks: a yellow slant. Asleep: hauling on a rope that is not there. **Moves.** Circles 5 out, spread evenly; one presses, the rest stand like posts. **Dies** by finishing the step it was taking, and falls into water: a splash, the oilskin flat on the ice. 24 ticks.
- **Spindrift.** A bird folded out of blown spray: long wings of white needles, no legs, an eye like a hailstone. From 30 blocks: a white tick against the sky. Asleep: hangs in the air, one of the drops. **Moves.** 4 to 6 up, round the hunter; after every second attack it rests at 1.5 for 40 ticks. **Dies** as needles that ring on the ice. 20 ticks.
- **Leadsman.** Tall and thin, sea-green coat, a brass diving bell for a head with one round glass, dark. In his hand a line with a lead as big as a bucket. From 30 blocks: a swinging weight. **Moves.** Keeps 9 to 14 off, falls back 5 if one comes within 6. **Dies** kneeling: the bell fills and the glass goes blue. 28 ticks.
- **Bulkhead.** A hulk of ship's timber on two bent ribs, and before it a watertight door, 2 x 3, with iron bands. Behind the door is no body, only green water held upright. From 30 blocks: a door that walks. **Moves.** Stands between hunters and the Leadsmen, door first, and turns slowly (4° a tick). From ahead, 80° to each side, 30 in 100 of a blow lands. **Dies** when the door falls open and the sea in it runs out. 36 ticks.
- **The Prow (elite).** The bow of a ship, torn off, that walks on her broken ribs. Before it her figurehead, a ram of dark oak as big as a horse, horns gilded, one eye left. Ribs for a chest, a shred of sail for a mane. 4.6 high. From 30 blocks: gold horns, low, coming. Asleep: a wreck among the masts. **Moves.** Never circles close: it wants 8 to 20 blocks. **Dies** by driving itself into the ice, bow up, like a ship going down. 50 ticks.
Under half health it rams twice, 14 ticks between.
- **The Trawl (elite).** A fishing net that is still fishing. Green, 6 across, five glass floats with a cold light in them, and in its meshes boots, spoons, a bell without a tongue. On the ice it walks on its leads like a bat on its elbows. Under the ice it is a shadow with five green lights. **Moves.** Down for at most 6 s, at .5 a tick; the shadow is a flat drawing on the surface, always seen. It never sleeps below. It can be struck there for half. A watch brings it up after 8 s. **Dies** when all knots let go at once and everything in it clatters down. 44 ticks.
### Their attacks
| Creature | Attack | Warning | Reach | Share | Parry | Wound | Rest | Answer |
|---|---|---|---|---|---|---|---|---|
| Stillhand | Gaff | hook drawn back over the shoulder, a creak, 14 | 3.2, 90° | .6 | yes | Bleed, 1 | 36 | parry, or step in past the hook |
| Stillhand | Long gaff | whirls the hook once overhead, orange line, 16 | 9 x 1 | .5, pulls 4 towards it | yes | - | 90 | sidestep |
| Stillhand | **The line** (two within 14 of each other, neither hurt in the last second) | both kneel, a rope rises between them, orange all along it, 20 | the rope, 6 to 14 long, walked 8 over the hunter | .5, thrown off the feet | no | - | 160 for both | leap it, or strike either hand: the rope falls |
| Spindrift | Stoop | wings shut, a rising whistle, orange lane, 16 | 12 x 1.2 | .5 | yes: it shatters into a heap for 40 | Frost, 1 | 60 | leave the lane |
| Spindrift | Scatter | spreads flat and rattles, 18 | five needles, 14° apart, 10 long | .35 each, one hits at most | no | - | 110 | between two needles. It lies as a heap for 40 while it gathers itself: **strike then** |
| Leadsman | Cast the lead | swings it round, slower and slower, orange ring, 20 | up to 16, 1.6 wide | .9 | no, from above | - | 50 | leave the ring. The star it cracks in the ice stays |
| Leadsman | By the mark (every third cast) | three stars join by orange lines round the hunter, 30 | the middle, 2.6 wide | 1.1 | no | - | 120 | out between two stars |
| Leadsman | Swing | takes the line short, 16 | 4, all round | .7 | yes | Dent, 1 | 70 | parry, or step back |
| Bulkhead | Door | leans back until its hinges scream, 22 | 3.8, 120° | 1.3 | yes: the door hangs open for 50, all lands and a quarter more | Dent, 1 | 70 | round it to the back |
| Bulkhead | Bear down | lowers the door, orange strip, 18 | 7 x 2.6, pushes along | .7 | yes | - | 100 | sideways |
| Bulkhead | Spill (its guard is broken) | the door bulges, 14 | cone of 5, 70° ahead | .4, throws 6 | no | - | - | stand beside it. Then open for 50 |
| The Prow | Ram | backs 3, ice flies up behind, orange lane, 22 | 26 x 3.4 | 1.4 | yes: it slews past and falls on its side, 50 | - | 90 | leave the lane beside a mast or a wall: **horns stuck for 60**, a quarter more |
| The Prow | Heel over | rolls its flank up, planks scream, 20 | 5 to that side, 160° | 1.0 | yes | Bleed, 2 | 70 | stay before its chest |
| The Prow | Founder | rears on the back ribs, 26 | 4.2 wide, before it | 1.5 | no | - | 140 | out of the ring; bow stuck in the ice for 40 |
| The Trawl | **Catch** | the five lights close to a ring under the hunter's feet, 24 | 2.6 wide | .5, then **holds** for 30, .15 each 10, then thrown 7 at another hunter, .7 | yes, at the last moment: no hold | - | 180 | leave the ring. A miss leaves it limp on the ice for 50. A friend's blow frees at once |
| The Trawl | Floats | throws three lights in an arc, orange rings, 20 | 1.5 wide each, up to 14 | .7 | no | Frost, 1 | 90 | between them |
| The Trawl | Drag | lies flat and pulls itself through, 20 | 8 x 3 | .9 | yes | - | 80 | leap or sidestep |
## 8. How they work together
- **Line and lead.** A Leadsman casts at the place the hunter must step to when a rope comes: across it.
- **Door and lead.** A Bulkhead always covers the nearest Leadsman. Take the Leadsman first by going round, or parry the door.
- **Birds keep feet on the ground.** A Spindrift stoops only at someone who has just leapt or stands in Frost.
- **Catch and Gaff.** While the Trawl holds somebody, Stillhands stand off, facing outward: they guard the net. A party has to break in. For one hunter they only wait.
- The Prow's lane goes through everybody. Its own friends in it lose 25% of their health and are thrown.
- Never more than two warnings on one hunter at a time: `GateS2` keeps the count. The third waits.
## 9. The three clears
**Purge** (about 20 minutes for one hunter of the level: 11 for the groups, 7 for the Lord, 2 for walking). Counts are for one hunter; `stage.count` makes the rest. At most 6 awake.

| Group | Arrangement 0 | Arrangement 1 | Wakes when |
|---|---|---|---|
| 1 | Trough: 3 Stillhand, 2 Spindrift | Crest Road: 2 Stillhand, 3 Spindrift | within 12 |
| 2 | The Patience: 3 Stillhand, 1 Leadsman, 1 Bulkhead | Masts: **Prow**, 2 Stillhand, 2 Leadsman | within 11; within 16 |
| 3 | Whirl: **Trawl**, 2 Leadsman, 2 Spindrift | Saddle: 2 Bulkhead, 2 Leadsman, 1 Stillhand | someone below y -4; within 13 |
| 4 | Masts: **Prow**, 2 Stillhand, 1 Bulkhead, 2 Spindrift | Rain: **Trawl**, 3 Spindrift, 1 Leadsman, 1 Stillhand | within 16 |
| 5, side way, not needed | Rain: 1 Bulkhead, 2 Leadsman, 2 Spindrift | Whirl: 1 Bulkhead, 2 Stillhand, 2 Spindrift | within 12 |

With the four Stillhands the Lord calls: 30. If nothing is awake for 40 s and a group of 1 to 4 is left, the nearest comes for the hunters.
- **How the place joins in, by area.** *Trough:* its Stillhands stand along the sides as if on a deck. *Patience:* at the first blow she settles, 3 degrees, and her loose cannonballs roll down the hold: a lane, 16 ticks, share .4, twice a fight. *Whirl:* the low arms hide one from the Leadsmen above; the Trawl keeps to the middle. *Masts:* the Prow sticks in them; a mast it hits falls after 30 ticks, orange strip 12 x 2, share 1.0 to anybody. *Rain:* **with the lurch after this group or any other the rain here falls**: rings of 1.2 wide over half the ground, 30 ticks, share .3. *Crest Road:* throws go down the slope; one walks up again. *Saddle:* open ground, nothing to hide behind; the Lee and he lie in view.
- **Hunt.** He is loose from the start; the groups sleep, and wake only when stumbled on. `ambushes()` is false: **he goes by water.** With nobody within 20 for 25 s he sinks through the ice (40 ticks, hat last) and comes up near a random hunter at the nearest of his places: (0, 84), (-20, 65), (18, 58), (0, 12), (-56, -4), (56, -4), (50, 20), (0, -34). First a dark ring 6 wide, cracks and his chain below the ice, 40 ticks; it throws, share .8. Away from the Lee he uses only Broadside, Stock, Let Go, Cast the Chain and Cold Order. At his first turn he goes under for 15 s. At his second he goes to the Lee and waits, unhurt and unhurtable, until a hunter is within 24: a row of wet, steaming footprints leads there from wherever he went down. The last phase is always fought in the Lee.
- **Hold.** The thing defended is **the Lamp**: the Constancy's binnacle lantern on a broken stand, at (0, 0, -14). Since the way there is long, `begin` puts the hunters down beside it, at (0, 0, -8), out of a flurry of snow. Six waves, seven in a red gate. They come over the rim from the mouths (28, -20) and (-28, -20) and from the north shore (0, -60), in turn.

The waves, for one hunter. **1:** 3 Stillhand, 1 Spindrift. **2:** 2 Leadsman, 2 Stillhand, 1 Spindrift. **3:** 2 Bulkhead, 2 Stillhand, 1 Spindrift. **4:** Prow, 2 Stillhand, 2 Spindrift. **5:** 2 Bulkhead, 2 Leadsman, 2 Stillhand. **6:** Trawl, 2 Leadsman, 3 Spindrift. **7 (red):** Prow, Trawl, 2 Stillhand.

Then he comes for it. Twice in each phase he walks to the Lamp and reaches for it for 30 ticks, one hand out, not angry: 15 of its 100. 4% of his health in blows stops him. In a hold he does not use Running Sea within 6 of the Lamp: it is a gap in every swell.
## 10. The twists
| Twist | Here |
|---|---|
| Darkness | The aurora goes out. What is left is the bolt, the ship's lamp and the creatures' own lights; every warning is drawn half as bright again |
| Double elites | `elites(1)` gives two Prows, two Trawls; each second one takes the place of two common ones, so that never more than 6 wake |
| No natural healing | Nothing of ours. One thing helps: whoever stands within 4 of the Lamp or below the ship's light in the Lee takes no Frost |
| Time limit, 21 minutes | A grain of time leaks: the bolt grows with the minutes too, so one can read the time in the sky |
| Burst on death | The base's burst, and the dead leave a star of cracks where it will be |

**Red gate.** Rank S has three phases already, so he gets no fourth. Instead: the clock starts at 2; the first three leads are open from his first phase; swells come in threes; the lightning of phase 3 begins in phase 2; the sky is red-violet instead of green. **Guest:** Coralssus (`cataclysm:coralssus`), else Frostmaw (`mowziesmobs:frostmaw`), else a second Trawl of ours, stands in the side way in place of group 5 and guards the thing to find.
## 11. The Lord: Ysveld, the Drowned Helmsman
**Look.** As drawn in `GateConcept.helmsman()`, twice as large: 9.2 to his hat, 10.8 to the top spoke. A captain's coat, ink blue, frozen in the shape the wind gave it, ragged and hung with ice. Boots. A beard of icicles to his belt. Two white eyes. A cocked hat with one gold clasp. **On his back, like a halo, the ship's wheel,** eight spokes; in his left hand the anchor, taller than a hunter by four times; its chain runs across his chest to the right hand. From 40 blocks: a wheel with a man in it, and an anchor. Hitbox 2.8 x 9.2.
- **Manner.** He is not cruel. He is at work. Between blows he looks at the ship, not at the hunters. He never runs.
- **Numbers.** `GateLord.lord(Rank.S, 1.6, .25)`: 60 ordinary monsters of health. Phases at two thirds and one third.
- **He rises** when a hunter is within 24 of the heart. He has stood there all along, back turned, snow on his shoulders, a statue (the shape is a prop until then). The wheel turns one spoke. Clock 5. He turns his head, then the anchor, 50 ticks.

**The phases**
1. **At anchor.** All is ice. He plants himself, strikes wide and slow. The wheel stands still.
2. **Under way.** 50 ticks: he reaches back, takes hold of the wheel over his shoulder and turns it. Clock 6. The three leads thaw, the hem of his coat drips, and he walks a fifth faster. The floor begins to roll. Two Stillhands climb over the rim and salute.
3. **Going down.** 80 ticks: he looks up at the wave, and it moves. Clock 7. All leads thaw. His beard has melted: a young face, tired. Water runs from his coat without end. Two more Stillhands. Rests are a third shorter, warnings are not. The clock creeps, the lip sinks, and every 12 s the **bolt** tries to finish: three rings, one under each of up to three hunters, 24 ticks, 1.8 wide, share .9, never within 6 of an ice tooth.

**Attacks.** Rest is the least time before the next of any kind. Never the same twice running; Let Go and Bring It Down never within 200 ticks of each other.

| Act | Attack | Phase | Warning (ticks) | Reach | Share | Parry | Wound | Answer | Opening after |
|---|---|---|---|---|---|---|---|---|---|
| 10 | **Broadside.** The anchor swept right to left; from phase 2 back again 22 later | 1 to 3 | drags it behind him, sparks, orange arc, 24 | 7.5, 170° | 1.3; back .9 | yes | - | step inside 3, or parry | parried: 40 |
| 11 | **Stock.** Jabs with the shaft's end at whoever stands close | 1 to 3 | turns the anchor upside down, 14 | 4, 80° | .6 | yes | - | parry, or go round | 12 |
| 12 | **Let Go.** Throws the anchor up and lets it drop | 1 to 3 | arm up, the chain runs out rattling, orange ring, 28 | 3.2 wide, up to 12 away | 1.6 | no | Dent, 1 | leave the ring | **anchor fast in the ice, 60:** he pulls at it with both hands, a quarter more |
| 13 | **Cast the Chain.** The anchor flies flat and hooks the first in the lane | 1 to 3 | whirls it twice at his side, orange lane, 24 | 18 x 2.4 | .6, **holds** 30, then thrown 9 at another hunter, .8 | yes | - | sidestep. A friend's blow on him or the chain frees | hauling in: 30 |
| 14 | **Cold Order.** He shouts, and it freezes | 1 to 3 | beard and chest whiten, breath drawn in, orange cone, 28 | 11, 60° | .5 | no | Frost, 2 | get out of it sideways. **It freezes the leads it touches for 12 s: let him make you ground** | 25 |
| 15 | **Hard Over.** Turns the wheel; everything slides | 1 to 3 | hand to the wheel, two loud clacks, arrows of blown snow, 30 | all of the Lee for 60 ticks: a steady push of about 2 blocks a second east or west. Three spars roll down the slope, lanes 3 wide, each warned 20 | .7 a spar | no | - | walk against it; stand between lanes or behind a tooth. He slides too | 40, one hand on the wheel |
| 16 | **Running Sea.** Two swells from the wave, 50 ticks apart (three in phase 3) | 2, 3 | lifts the anchor and stamps it, the rim in the north rears up, 30 | section 6, "The floor that rolls" | .7, up and 5 south | no | - | a gap, a leap, or behind a tooth. Creatures are thrown too | while the first runs: 50 |
| 17 | **The Wheel.** Rolls it over the ice in a curve; it comes back to him | 2, 3 | lifts it off his back, spins it up, orange curve, 26 | a bow 14 out, 2 wide, there and back | .8 each way | yes: **it runs back into him, reeling for 60** | Bleed, 1 | step inside the bow; mind its way back | - |
| 18 | **All Hands.** Two Stillhands take his chain and haul: he comes flying | 2, 3 | throws them the chain, they run out 12, orange ring where he lands, 36 | 4 wide | 1.5 | no | - | strike down one of the two before the end: **he falls on his face, 80.** Alone: leave the ring | on landing: 40 |
| 19 | **Bring It Down.** Hooks the anchor into the lip and pulls | 3 | throws it up into the wave, the chain goes tight, ice groans, orange over the whole north strip and nine rings of 2.4, 44 | the strip z -64..-52, and the rings within 14 of him | 1.6 | no | - | south, between the rings, or **right at his feet** (within 3: nothing falls there) | **70,** the chain round his arms, a third more |

- All Hands needs two Stillhands standing. If none is left he pulls himself by the chain with a ring of 3.4 and the same warning.
- The pieces of Bring It Down are `Fight.hurl` of `blue_ice`, from (x, 26, -66), landing in the rings; the strip is a drawn breaker, 1 high, that washes out over it.
- **For one hunter:** Cast the Chain cannot be broken by a friend, so its hold is 20 and its throw .5.
- **For a party:** All Hands and Cast the Chain are the ones a party handles better. Bolt and Let Go go to whoever stands farthest off.
- **He falls** at the moment his health ends; `dying()` 100: section 12.
## 12. The ending, second by second
`endingTicks()` 440. Nothing can hurt anyone. At second 5 every hunter more than 27 from the heart, or north of z -50, is set down at (0, 0, -16) in a flurry of snow, so all see it and nobody is in the way.

| Second | Seen | Heard |
|---|---|---|
| 0.0 | He sets the anchor down on its flukes. It stands by itself. He takes off his hat | Everything stops, even the aurora |
| 1.2 | He looks at his right hand, and opens it. The wheel slides from his back, rolls away over the ice, over the north rim, gone | Wood on ice, fading |
| 2.0 | He nods, once, to the ship. He is water, and falls as water. The coat lies there; the hat floats | A bucket emptied |
| 2.4 | **The bolt arrives.** Six hidden pieces appear in 3 ticks, down to the standing anchor. White, everywhere, for 5 ticks | Nothing at all |
| 3.0 | The wave moves | **The thunder,** a hundred years late: three claps, long, rolling round the whole sky |
| 3.0 to 5.5 | All hanging drops fall together. The lip comes over (section 6). Foam flies ahead of it | A roar that grows out of the ground |
| 5.5 | The lip lands behind the north rim. A wall of spray goes up 40 high; fog closes from 300 to 45 and turns white-grey | The blow. The screen shakes for 12 ticks |
| 6.0 to 9.0 | The surge comes at the floe and parts to both sides, over head height, and nobody is touched. Fine rain on everyone | Water left and right, no longer in front |
| 9.0 to 13.8 | It runs on over the way in. Masts, hulk, spout and swells go under in it, one after the other | Farther and farther off |
| 10.0 | In the spray in the north, a light. The Constancy comes up bow first, shakes herself level, and floats | Timber, a ship's bell, once |
| 14.0 | The fog opens to 350. Sky: `dome` goes over 80 ticks from night to morning: `#0d2c3c, #3d7f8f, #ffd9b0, #9cc7dc, #4f86b8`. The sun, `disc(150, 3, 2.4)`, low in the north-east. It is snowing no more | Gulls, far. Water lapping |
| 15.0 to 20.0 | Her sails fill. She goes past the floe in the north from west to east, (-31, -82) to (60, -150), growing small in the haze. **At her helm the wheel turns by itself, and a hat hangs on it** | Rope, canvas |
| 20.0 | Her stern lamp goes out: it is day. The anchor sinks through the floe, and where it stood the chest comes up | A last drip |

After that the sea rolls until the hunters leave. The floe does not move; the horizon does, by half a degree.
## 13. The thing to find
**A paper boat,** as long as a hand, folded from a chart. Arrangement 0: on the ledge at the top of the spout's stair, (-50, 22, -14). Arrangement 1: at the bottom of the Whirl, (50, -14, 41). It sits on the crest of one tiny frozen wave, about to go over. Touched: that wave, and only that one, moves. The boat goes over it and down the other side, turns once and lies still in a hand's breadth of real water. `stage.find`. **If it was found, it is there at the end:** at second 17 it sails after the ship, very small, 6 off the floe. Nobody says whose it was.
## 14. The gate stone, and sounds
- **Stone:** `FloorBlocks.CLEAR_ICE`, `SNOW_BLOCK`, `DARK_OAK_PLANKS`: a ring 16 high through which the aurora colour shines. `CLEAR_ICE` and not packed ice, since the pavement must not slip. `leak()`: `SNOWFLAKE`. `GatePlan` colour `0x5FE3C0`.
- **Sounds** (volume, pitch). Underneath, always: `block.beacon.ambient` (.4, .5): one held note. **No wind.** Its absence is the sound of this gate. Brushing a hanging drop: `block.amethyst_block.chime` (.5, 1.4 to 2.0). A lurch: `block.beacon.deactivate` (1, .6), `entity.generic.splash` (2, .5), then `block.glass.break` (2, .5). Leads thawing: `block.lava.extinguish` (.6, .7), `block.pointed_dripstone.drip_water`. Stillhand / the line: `entity.fishing_bobber.throw` (1, .6) / `block.wool.break` (1, .5). Spindrift: `entity.phantom.swoop` (.7, 1.8). Leadsman: `block.chain.place` (1, .7), landing `block.anvil.land` (.6, 1.4). Bulkhead: `block.iron_door.close` (1.2, .5). Prow: `entity.goat.prepare_ram` (1.6, .5), `block.wood.break` (1.5, .5). Trawl: `block.chain.step` (1, .5), `block.amethyst_cluster.step` (.8, .6). Ysveld: anchor `block.anvil.land` (2, .5), chain `block.chain.break` (2, .5), wheel `block.wooden_trapdoor.close` (1.6, .6), Cold Order `entity.breeze.inhale` then `entity.player.hurt_freeze` (2, .5). Thunder, once, at the end: `entity.lightning_bolt.thunder` (6, .5), (6, .7) after 30, (4, .4) after 70.

No thunder and no wind anywhere before the end: a builder must resist it.
## 15. Building it
- **Blocks.** Sea, Whirl and Lee 126,000; behind the wave 3,600; hulk 3,400; spout stair and masts 1,600; teeth, mouths, unseen lights 2,200. **About 137,000 of 250,000.** Changed in play: 430 in the Lee, 300 at the mouths, 70,000 taken away in the ending.
- **Shapes** (24,000 boxes allowed)

| Shape | Boxes | Moves |
|---|---|---|
| `hall`: masts and yards, 420 hanging drops in 8 bones, spout in 6 rings, breakers' lips, wreckage | 4,600 | lurch only |
| `wave` | 2,900 | 80 bones |
| `constancy`, 43 long, as `GateConcept.ship`, at (-31, 8, -82), in the hollow under the crest, 2 clear of the lip, turn 62, roll 24, pitch -9 | 950 | whole; sails |
| `patience`, the same hull opened, no masts | 900 | settles |
| `bolt`: 9 pieces seen, one more a lurch at the top, 6 for the end | 70 | by `mode` |
| `surge`, `calm`, `roll`, `breaker` | 500, 260, 130, 90 | yes |
| Lamp, paper boat, wall, spars, rope, the footprints, `storm` | 260 | some |
| Stillhand 170, Spindrift 90, Leadsman 180, Bulkhead 240, Prow 480, Trawl 420, its shadow 40 | 1,620 | yes |
| Ysveld 720, anchor 90, wheel 70, he as a statue uses his own shape | 880 | yes |
| **In all** | **about 13,200** | |

At most 14 things and 7 creatures in view, 12 moving. `reach`: wave, surge, calm 170; constancy, bolt 90; roll 40. Put `wave`, `surge` and `calm` at (0, 0, -60), so that they are within 200 of the way in.
- **Files.** `GateS2` (plan, fight, clock), `GateS2Sea` (heights, blocks, lists for the ending), `GateS2Shapes`, `GateS2Crew` (four kinds), `GateS2Elites`, `GateS2Ysveld`, `client/GateS2Art`, `assets/gates2/`. Codes: `gs2_stillhand`, `gs2_spindrift`, `gs2_leadsman`, `gs2_bulkhead`, `gs2_prow`, `gs2_trawl`, `gs2_ysveld`.
- **Order.** 1 `GateS2Sea` and a walk through it. 2 the wave, standing; look at it from the way in until it is as good as the concept picture. 3 clock and lurch. 4 the fall, surge, calm sea, by itself, with a test command. 5 Ysveld with phase 1. 6 leads, rolls, phases 2 and 3. 7 the crew. 8 elites. 9 hunt, hold, red. 10 ship, bolt, boat, sound.
- **If time is short** leave out, in this order: footprints, the falling masts, By the Mark, the cannonballs. Never the lurch, the leads or the ending.

**Hard parts**
1. **The wave's look.** Solid paint must read as ice with light in it. Stripes, glow and foam do it, not the box count.
2. **80 bones moving at once.** They move only in a lurch and in the ending; between them the pose is the same each frame. Watch frames per second in both, with shaders.
3. **The sea going away.** If two lists a tick stutter, let the surge run at .7 and the ending take 60 ticks more. Never leave swells standing.
4. **Water beside ice.** Set the leads without neighbour updates, ring last. If a hunter has dug beside one, water may run a few blocks; `begin` cleans the Lee.
5. **Ground pushes.** Hard Over adds to the hunter's own speed each tick (about .05) and tells the client; try it with real lag.

**What a builder must check**
- [ ] Both arrangements: walked from the way in to the heart; steps of 1; every creature reached; the hulk's hold wide enough for a Bulkhead and its door. The wave seen whole from (0, 6, 88) with the gate's `sight()`, on a view distance of 8; not cut off behind the camera.
- [ ] No gap between staves at clock 8; no bar cuts through the Constancy at any clock. A lurch during a warning: the warning stays readable.
- [ ] Every swell of Running Sea has a gap one can reach in time from any place in the Lee, also with the leads open. Frost from water, birds and Cold Order together: no hunter rooted twice within 6 s (keep our own count).
- [ ] Bring It Down: his feet are safe for four hunters at once. The Trawl and the hunting Lord always come up again: on a stagger, on death, with nobody near, after a reload.
- [ ] Hunters' own blocks in the Lee: a swell passes over them, a lead leaves them, the chest still rises. Nobody inside water, foam or the wave during the ending; a hunter who died before is shown it too.
- [ ] After the ending: whoever steps off the floe is set back free of charge. The Lamp in a hold: how far 15 of 100, four to six times, leaves room for error.
- [ ] Coralssus and Frostmaw: stay in the side way, break no blocks, show no second bar. Orange warnings on clear ice, on snow and on water, with shaders and in the Darkness twist.

**What the base lacks for this gate**
1. **Aurora curtains in `GateSky`**: a band that fades upward (`curtain(yaw, width, foot, top, colour below, colour above, drift)`). Banks have one colour from foot to top, so eight of them stand in.
2. **A white flash** over the whole screen for the bolt: none found. Without it, fog and `light` alone go white. (`client.CombatFx.shake` is there for the shake.)
3. **See-through shapes:** the renderer is solid only. Planned round it.
4. **An art class does not know its stage.** Sky, fog and light read the clock from the `storm` prop's last pose, one frame late. That will do; a `stage state` for all gates' art would be cleaner.
5. **The hold's first wave** comes 8 s after arrival. Planned round it by setting the hunters down at the Lamp; other gates with a long way will meet the same.
## 16. Choices made
1. **One second, held.** The storm did not freeze from cold; he stopped it. Everything follows from the storm clock.
2. **The wave is a carved, jointed shape and never blocks;** the frozen sea is blocks, and is taken away behind the surge.
3. **The wave never reaches the hunters** and never ends the fight. No hidden time limit. Harder choice: at clock 8 it begins to drop ice everywhere.
4. **It parts round the floe at the end.** He kept that one place in the lee, and it holds after him.
5. **He is tired, not evil.** He looks at his ship. In the last phase he has a young face.
6. **The thunder is saved for the end,** and there is no wind at all before it.
7. **His cold helps the hunters:** Cold Order freezes the leads.
8. **Names** (Stillhand, Spindrift, Leadsman, Bulkhead, the Prow, the Trawl, the Patience, the Constancy) are placeholders.
9. **The side way is not needed to win.** It holds the paper boat, and in a red gate the guest.
10. **In a hold hunters begin in the Lee.** The long way is skipped.
11. **In a hunt he travels under the ice,** and the last phase is always at the foot of the wave.
12. **The ship sails off without him,** with his hat on the wheel. Darker choice: she goes down at last, with him, as she should have.

## 17. As built (2026-12-26): where the gate differs from the plan above
Where this section and an earlier one disagree, this one is right. Nothing here has been seen in the game yet: the place, shapes and poses were looked at with a small painter outside it.

**From the owner's rule on real blocks**
- **The Patience** is planks, logs and fences; carving is only for icicles, shrouds, guns, hammocks and splinters. As she is made of blocks she does not tilt when she settles: her hammocks swing and snow falls instead. In arrangement 1 only what stands out of the ice is laid.
- **The wave's foot** is ice and snow, about 32 high, on its near side only. Its back is never seen and lies outside the room, so nothing is built there.
- **The masts** are real logs. When one falls its logs go at tick 10 and the carved trunk takes their place; the blow is at tick 30.
- **The spout** is real ice to y 26 and turns only above that.
- Blocks: 142,305 in arrangement 0 and 141,600 in arrangement 1 (limit 250,000).

**Place**
- The Constancy is .9 of her size, at (-31, 16, -88), turned 82, rolled 24, pitch -9. Worked out for every hour of the clock: the lip never comes nearer than 2.6 blocks.
- The ice teeth in the Lee stand at (14, -19), (-14, -19), (14, -50), (-14, -50).
- One mouth for each arrangement: east in 0, west in 1.
- The wave runs on to x 150 on both sides, and a far frozen sea is drawn round the room to 230.
- `digs` keeps the floor of the Lee whole: his leads and the ending depend on it.
- Footprints are left as steam, not as blocks. The hanging drops are turned cubes.

**Fight**
- No `storm` prop: the clock is `stage.mood`, 0 to 8, and 20 in the ending. Sky, fog and light read it.
- Spindrifts begin 3.5 above the ground.
- Hold: creatures come from (-24, -22), (24, -22) and (0, -60).
- Whoever comes into the Lee early is washed out to the mouth, unhurt.
- A swell's gap always lies free at the Lamp.
- Under the twist without healing, frost shows near the Lamp instead of its warmth.
- Hard Over pushes hunters with the push of an explosion, the only one the client obeys while walking.

**Ending**
- The white flash is fog, sky and light together, from tick 48 for about 25 ticks: the base has no flash for the whole screen.
- The frozen sea is taken away two sections a tick, three once the front is past z 100.
- He falls in this order: anchor set down, hat off, a hand over his eyes towards the ship, a nod, and he is water. His coat, hat and buttons stay on a pool that dries before the end.

**Red gate and darkness:** the aurora is red and violet and the fog takes some of that colour; under the Darkness twist there is no aurora.

**Sizes made:** about 20,000 boxes of the 24,000, wave 5,770, hall 4,376, calm 2,336, surge 936, Constancy 920, Ysveld 713. The highest picture is the wave's, 5,911 of 16,384.
