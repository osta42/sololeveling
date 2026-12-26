# Floor 16: The Crown Foundry

Flame, level 179, 130 x 130 x 70 blocks. Planned 2026-12-24, nothing built. Drawing: [16-crown-foundry.svg](16-crown-foundry.svg) ([picture](16-crown-foundry.png)). The owner accepted the name, idea and size. Everything else is Claude's default, for the owner to change (section 11).

**How to read the numbers.** Places are (x, z) from the middle: x grows east, z grows south. y 0 is where feet stand. 20 ticks are one second. "1.0" is an ordinary monster of level 179: about **2,810 health and a blow of 23** before armour (20 health and 3 damage before levels, from `Mobs`). The limit for a blow is 60, half of the king's 121. The heaviest here is 1.6 since the mob overhaul (section 6).

## 1. In one paragraph
The gate opens on a small dark room with nine plaster heads on its shelves. Each has a gold line drawn round the brow. Beyond the steps a straight river of molten gold leads the eye to an anvil, and over the anvil hangs a hammer as big as a house. It falls. The blow rings, and the light goes out of the gold: a dull skin runs outward from the anvil along every river, and for three seconds the gold is a road. Then it cracks, glows and flows again. Under that hammer lies one crown. A crane picks it up, sets it on a plaster cast of a king's head, where it fits, and throws it away. It flies across the hall onto a hill of crowns. Every eight seconds, another. Things made of the same gold get up and fight, and the hammer stops them too, in the middle of a stride. Then, at the foot of the great heap, the hammer does not fall. In the silence one crown rolls down and lies still. A second rolls down and settles exactly on the first. Then a third, a tenth, a thirtieth: a pillar as straight as a rule. They are all the same size. The pillar bends, and turns its empty crown to look at you.

**The story, told by things only.** The king wanted an heir. For each one a crown was cast, and none was ever right. They changed the points, the metal and the shape, hundreds of times. Nobody dared to change the size, for every crown is cast round the king's own head. So the crowns were never wrong. The heads were. On the shelves by the lift the first heads are plain, and too small for their gold line. The later ones are built up with wax until they reach it. Floor 17 shows the heirs who were made to fit.

**Not floor 3.** That is a factory: belts, eight presses, lanes. Here nothing is carried and nothing stamps a hunter in passing. There is one hammer, one thing made at a time, and the beat changes the ground. **Not floor 14** either: no ash, no furnace rows, no dead, nothing burned black. This fire is clean, slow and rich.

## 2. Layout
The hall is a square with its corners cut by 14. One river comes in, goes round the island and leaves by two ways. That parts the floor into three banks.

| Area | Where | Size | y | Purpose |
|---|---|---|---|---|
| Measuring room | x -18..18, z 46..62 | 36 x 16, open to the hall | 4 | Lift at (0, 57). Nine heads on shelves. Safe |
| Steps | x -7..7, z 38..46 | 14 x 8 | 4 to 0 | Stairs and slabs, no jump |
| Mould floor, west bank | west of the lane, south of the inflow | 60 x 80 | 0 | Groups 1 and 2. Six beds of red sand with moulds in them |
| Wheel yard, north bank | between the inflow and the outflow | 100 x 50 | 0 | Groups 3 and 5, the wheel, the great heap |
| East bank | between the lane and the outflow | 58 x 50 | 0 | Group 4. The way home |
| Island | round (0, 0), radius 13 | 26 across | 0 | Anvil, crane, cast head, chute |
| Great heap | round (44, -31), radius 17 | 34 across | up to 17 | The far slope of every view. Cannot be climbed |
| Two small heaps | (-52, 8) radius 9; (48, 40) radius 12 | - | up to 9 and 11 | The same, nearer |

**The gold.** All rivers are 6 wide.
- **Inflow:** falls from the tower's tap at (-45, -54), y 34; then by (-43, -40), (-35, -28), (-22, -20) to the ring.
- **Ring:** round the island, radius 13 to 19.
- **The lane:** from the ring straight south to a grate at (0, 33). It points at the lift door.
- **Outflow:** from the ring by (28, 9) and (44, 9) to a grate in the east wall at (63, 13).

**Bridges,** all 6 wide and always safe: inflow at (-39, -34); outflow at (38, 9); ring at (-16, 0) and (11, -11). With them the whole floor can be walked and won without ever touching gold.

- **Main way,** about 165 blocks: steps, round the lane's south end, north-west over the mould floor and the west bank, the inflow's bridge, east through the yard under the hammer's beam (15 high there), to the foot of the great heap at (21, -27).
- **Second way,** about 85 blocks: the ring's west bridge, over the island past the anvil, the ring's north-east bridge, the great heap. Quick, close to the hammer and its danger circle. It meets group 5's ground first, but that group sleeps until its time (section 7).
- **The third way is the gold itself.** Every eight seconds any river is a road for three. A hunter who knows the beat goes straight; monsters do too. **Way home:** from the heap over the outflow's bridge and down the east bank to the steps.
- **Backs to rest against:** the measuring room, the hammer's stone legs at (7, -36) and (-7, -36), the piers along the walls.
- **No pits and no falls.** The gold is ankle-deep, with a solid bed under it (section 10).

**From the lift door** (eyes at y 5.6, looking north). *Near:* the last two heads on their shelves, lit from below by the lane. *The fight:* the lane, a bar of light 16 long, running at the anvil. *Far:* **the hammer**, its head hung 39 up against the dark smoke hood. Left behind it, the thread of the gold fall; right, the great heap, glinting. Each blow darkens the whole picture for a breath and lets it flare up again.

**Ceiling.** A dark vault from y 30 at the walls to 52, on black iron ribs, closing on a smoke hood 24 across that goes up to 57 and out of sight. Glow from the gold moves on its underside. **Walls:** piers every 13 blocks, and between them tall niches with stacked, unused moulds.

## 3. Drawing
[16-crown-foundry.svg](16-crown-foundry.svg): plan, long section, the four monsters beside a hunter, the crown with its six shapes, the hammer's beat, key.

## 4. Materials and light

| Part | Blocks |
|---|---|
| Floor of the banks | `red_sandstone`, `smooth_red_sandstone`, `terracotta`, by patches; tracks of `polished_blackstone` 3 wide on the ways |
| Mould beds | `red_sand` under a crust of `red_sandstone` slabs, kerb of `cut_red_sandstone` |
| River bed | `cut_red_sandstone_slab` (bottom half) at y -1, never seen under the drawn gold; kerb of `polished_blackstone_bricks` |
| Island | `polished_deepslate` and `deepslate_tiles` in rings; anvil block `polished_basalt` with `chiseled_polished_blackstone` corners |
| Bridges | `polished_blackstone` on ribs of `waxed_oxidized_cut_copper` |
| Walls and vault | walls `cut_red_sandstone`, `red_sandstone`, `terracotta` in tall courses on a foot of `deepslate_bricks` 4 high; ribs and piers `polished_blackstone_bricks`; vault `polished_blackstone` and `waxed_oxidized_cut_copper`. No brick: floor 14 is the brick hall |
| Tower | `terracotta` and `brown_terracotta` with hoops of `waxed_exposed_cut_copper` |
| Heaps | shell of `gold_block`, `raw_gold_block`, `waxed_cut_copper` under drawn crowns, hollow |
| Measuring room | `dark_oak_planks`, shelves `stripped_dark_oak_log`, runner `red_wool` 5 wide down the steps |

**This floor's own three:** red casting sand, blackstone polished like iron, gold. **Accent: gold light, `#ffc24a`.** Floor 14 burns red from its walls; here the light is yellow and lies on the ground.

**Light**

| Source | Where | Light |
|---|---|---|
| Molten gold | unseen light at y 1 along all rivers, every 3 blocks | 12 |
| Gold fall and tap | from y 34 to 0 | 15 beside it |
| Moulds just filled, five glowing rings in the beds | mould floor | 9 |
| Iron fire baskets on the piers; candles on the shelves | 14, at y 7; 6 | 13; 11 |
| One white lamp over the cast head | (0, 9), y 6 | 15 |
| Unseen light over all walkable ground | every 7 blocks, y 4 | 9, for shaders |

- **The blocks' light never changes** with the hammer. Only the drawn gold dims. So nothing is relit, and the ground can be read at every moment.
- **Warnings here are pale blue, `#cfe6ff`,** rings and lanes, and a white flash on limbs and weapons. Orange or gold would drown on this floor. The hammer's danger circle is the only other blue thing.
- `light()` for the art: red 0.29 + 0.92 lit, green 0.24 + 0.76 lit, blue 0.24 + 0.50 lit.

## 5. Carved models

| Model | Size (blocks) | Count | Moves | Boxes |
|---|---|---|---|---|
| `hall`: molten skins, set skins, kerb drips, tower tap and fall, ribs, fire baskets, moulds in beds and niches, shelves | whole hall | 1 | 34 river pieces (below), the fall | 5,200 |
| Hammer: oak beam 49 long with iron hoops, head 8 x 10 of black iron with two gold bands, axle, chain | 49 x 10 x 8 | 1 | Beam, chain | 260 |
| Wheel with six cams and a trough | 17 across | 1 | Turns | 300 |
| Crane, on a post by the anvil: two joints and a three-finger tong | reaches 11 | 1 | All | 90 |
| King's cast head, plaster, eyes shut, on a brass post, lamp above | 0.9, post 3 | 1 | - | 80 |
| Anvil's peg with the crown of the moment, white-hot cooling to gold | 0.95 | 1 | Colour, by two shapes | 60 |
| Flying crown | 0.95 | 1 | Spins | 40 |
| Heap skin, 40 crowns turned every way and half sunk, three cuts | 8 x 5 | 11 | - | 3 x 560 |
| Nine heads | 0.6 to 0.95 | baked in `hall` | - | 400 |
| Pillar, for the moment | 0.95 x 9 | 1 | 30 crowns | 480 |
| The lift's car | built | 1 | Gate | built |

About 21 things and 8 or fewer monsters in view, 12 moving; about 10,500 boxes with the monsters (limit 24,000).

**The nine heads.** Plaster, eyes shut, no hair, bald as moulds. All nine have a gold line of **the same length** round the brow. Heads 1 to 3 are a man's, 0.6 wide: the line hangs round them on a wire, touching nothing. 4 to 6 are padded with yellow wax to reach it. 7 to 9 are wax to the jaw, stretched, the face pushed down and small. The tenth place on the shelf is bare. If floor 17 has another number of heirs, use that number.

### 5a. The crown: fixed here for floors 16, 17 and 20
It is the **built crown of `FirstPatient`** (`SculptBodies.crown`), and floor 20 needs no change.
- **Shape.** An eight-sided band; eight points, tall and short in turn, one on the middle of each side, leaning outward by an eighth. In the king's units (his radius 4): band 1.8 high and 0.8 thick, points 4.6 and 3 high from the middle of the band.
- **Size.** One, always: the king's in his bed, where he is drawn at 1.9. That is **0.95 blocks across, from middle to middle of the band, and 0.65 high**. A hunter's head is 0.5 wide: it would fall round their neck.
- **Metal.** `GOLD`, inside `OLDBRASS`. The king's has long amethysts behind the four tall points. Here those places are empty claws: stones are set later, for him alone.
- **Refused:** one notch, filed in the front of the band, 0.1 wide. A crown that was passed has none, so **floor 17's have none**.

| No. | Name | What was changed | For floor 17 |
|---|---|---|---|
| 1 | Plain | nothing | the first heirs, who are almost people |
| 2 | Thorned | every point is split in two | |
| 3 | Closed | the points bend in and meet above | |
| 4 | Slumped | one side has run down like wax | the middle of the row |
| 5 | Blind | no points: a wall 4.6 high with eight slits | |
| 6 | Rooted | points grow downward too, over the brow | the last, least human ones | 

Code: one method, `Floor16Crown.draw(SculptProps s, double[] foot, double radius, int kind, boolean notch)`, about 40 boxes, and `drawFar` with 14 for heaps. Floor 17 calls it at the size above, whatever the size of the heir who wears it.

## 6. Monsters
Four kinds, all of them things from a foundry: the scum, the waste metal, the mould and the rejects. None is a person or a smith. Each wears or is made of the crown in its one true size, so hunters see that size all along before they are told.

**The twist, Burning Ground, reshaped.** The old one bursts patches under hunters every 6 seconds. Here the burning ground is the rivers, and it has a clock. `ownTwist()` is true. Name: **Burning Ground**. Line: "The gold burns until the hammer falls."

**The beat, 160 ticks**

| Tick | Hammer | Gold |
|---|---|---|
| 0 | **The blow** | Sets, from the anvil outward, two blocks a tick. The far ends follow 33 ticks later |
| 0 to 60 | Lies on the anvil | At each place, set for 60 ticks. For the last 20 it cracks, glows orange and hisses: get off |
| 60 to 120 | Rises, the wheel groans | Molten |
| 120 to 152 | Hangs; **from 124 its chain rattles** and a blue ring lies round the anvil | Molten |
| 152 to 160 | Falls | Molten |

- **Molten gold and hunters.** Ankle-deep. After 10 ticks in it, 5% of full health every 10 ticks. A straight run across costs 5 to 10%. **It stops at 15% health and can never kill.** No fire stays on the hunter. Jumping over a corner is free.
- **Under the hammer:** the ring of radius 5 round the anvil. 0.25 of full health and a push outward, but it too leaves a hunter at 5% at least. 36 ticks of warning, no parry.
- **Dross and Sprues set** when the ring passes them, for 40 ticks, wherever they stand. An attack going on is lost. They take half as much again. Those in a river stay stuck until it melts, 60 ticks.
- The Mould is fireclay and the Refused is cold: neither sets. The beat never changes speed.

### Dross (weak, health 0.5), 5 of them
**Look.** The dark skin that floats on molten metal, got up. A flat body 2.4 long and 1.0 high, plates of black crust sliding on bright gold, two long thin arms that drag it, no head. A refused crown is stuck aslant in its back. In a river only the crown shows, gliding. From 30 blocks: a crown moving along the ground by itself. Hitbox 1.4 x 1.0.
**Asks:** mind the bank. **Does.** 0.27 on land, 0.42 in gold. Swims along beside a hunter, comes out at them, goes back after two attacks. Never stays in for more than 6 seconds.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Slop | Rears up, 16 ticks, a wet gulp; a blue ring | ring 1.4, 4 to 12 away | 0.6; the spot burns 3 seconds | 80 ticks | Leave the ring | No, from above |
| Drag | Arms go back, 14 ticks, white flash | 2.8, 70 degrees | 0.6, pulls 2.5 blocks toward it | 60 ticks | Parry, or stand with the river not behind it | Yes |

**Dies.** Goes flat, the crust closes over it, the glow sinks. The crown stays standing for 5 seconds. 24 ticks.

### Sprue (soldier, 1.0), 6 of them, 2 of these cast during the fight
**Look.** A sprue is the metal that stays in the pouring channel and is broken off a casting. A thin man of bright gold, 2.5 high, with a seam down his middle and **five or six rods still sticking out** of shoulders, elbows and back. No face: a blank oval. The crown was meant for his head, but has fallen round his neck, for it is too big. In his hand a rod torn from his own side. From 30 blocks: a bright figure full of spikes. Hitbox 0.8 x 2.5.
**Asks:** parry, and use the blow. **Does.** Walks at 0.25, stiffly, in half steps. Crosses set gold gladly.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Thrust | Rod drawn back level, 16 ticks, white flash at 9 | 4.2 long, 1.2 wide | 1.1 | 40 ticks | Parry, or a step aside | Yes |
| Broad side | Turns its back half round, 18 ticks | 3, 200 degrees | 0.9, the spikes push 2 blocks | 60 ticks | Step back, or parry | Yes |
| Break off | Snaps a rod from its own shoulder, 22 ticks, a crack; a blue lane | 16 long, 1 wide | 0.9 | 120 ticks | Leave the lane, or parry | Yes |

It has three rods to throw. Each one leaves a stump, and after the third it can throw no more.
**When it sets:** dull, still, mid-step, one foot in the air. It is the best picture on the floor. **Dies.** Set: it breaks in three clean pieces. Molten: it folds at the knees and runs out into a flat puddle with the crown in the middle. 30 ticks.

### The Mould (heavy, 2.5), 2 of them
**Look.** Two thick halves of a fireclay mould, 3.8 high and bound with iron, hinged at the back like a cupboard. Shut, it is a rough upright block with one line of light down the front. Open, it shows the hollow shape of a crowned man, glowing. It walks by swinging one lower corner forward, then the other, as one walks a heavy chest over a floor. From 30 blocks: a standing stone with a crack of light. Hitbox 2.0 x 3.8.
**Asks:** strike in time. **Does.** Slow (0.17). Gold does not hurt it. Shut, it takes 25% less from the front.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Clap | Both halves swing wide, 26 ticks, hinges scream, white flash at 16 | 3.4, 130 degrees | 1.5 | 70 ticks | Parry: it jams open for 40 ticks and takes half as much again. Or step behind it | Yes |
| Pour | Leans forward, 26 ticks; three blue rings in a row | 9 long, each ring 1.5 | 1.2 once; the spots burn 3 seconds | 130 ticks | Leave the line | No |

- **It casts, once.** At the first blow of the hammer after it has been awake for 10 seconds, or is below 70%, it stands still, shut, and the line of light climbs from its foot to its top until the next blow. Then it opens and **a Sprue steps out**.
- **Spoil the casting:** 0.35 of an ordinary monster's health in damage during those 8 seconds. The gold runs out at its foot, it reels for 2 seconds, and no Sprue comes. The bar of light is the clock, and the clock is the hammer's.
- **Dies.** The hinge breaks. The halves fall outward, one after the other, and lie on their backs: inside one, the clean print of a face. 50 ticks.

### The Refused (heavy, 3.0), 1
**Look.** A giant 5.0 high made of nothing but refused crowns, stacked one in the other like cups: legs, arms, three columns for a trunk, one thin column for a neck. On top one crown, upright, with nothing in it but shaking hot air. Every limb bends like a spine and chinks. From 30 blocks: a tall figure of gold rings with an empty crown for a head. Hitbox 1.5 x 4.8.
**Asks:** use everything you learnt here. **Does.** Walks at 0.23. **It fears the gold.** Standing in molten gold it loses 3% of its health a second, up to 30% in all, takes a quarter more from blows, and its feet sag. By itself it goes round by a bridge. But if a hunter stands across a river while the gold is set, it takes the short way. On the skin it feels for every step, at 0.10, so **the thaw catches it.**

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Long arm | The arm draws together, short and thick, 20 ticks, white flash at 12 | 7.5 long, 1.8 wide: the stack flies apart along a chain of air and back | 1.4 | 45 ticks | Parry, or side step | Yes |
| Hoops | Takes three crowns off its hip, 24 ticks; three blue lanes, a fan | 16 long, each 1.1 wide, rolling | 0.8 each | 110 ticks | Stand between two lanes; a parried hoop falls flat | Yes |
| Downfall | Both arms straight up, 32 ticks, a rising chinking; blue ring | 3.6 all round (now 4.8) | 1.6 | 140 ticks | Out of the ring. Its arms lie in loose rings for 36 ticks: strike | No |

**At 60% and at 30%** the arm last used falls apart for good: rings roll off, that arm is short from then on, and Long arm and Downfall reach 1.5 less. No new attack comes.
**Dies.** See section 8, the end. No bar: it is a heavy at 3.0, like the Graft on 9 and the Glut on 13.

### Mob overhaul (2026-12-25)
Built from `docs/MOB-OVERHAUL.md`, compiled, not tried in the game. Where this and the tables above differ, this counts. Numbers are shares of the creature's usual blow.

| Creature | New attacks | New movement |
|---|---|---|
| Dross | **Smear:** digs its hands in for 19 ticks (a blue lane shows the way), then slides flat past the hunter, up to 9 blocks. What it slides over burns 3 seconds. Being run over: 0.6 and one Burn. A parry stops it dead | Two streams: each second one goes round the other way. Backs off after a blow. Slop goes to whoever stands furthest off |
| Sprue | **Own arm:** levers its left arm off with its spear and throws it, end over end, at whoever stands furthest off (5.5 to 16). Blue ring for 20 ticks, 1.0, one Dent. The arm grows again after 6.5 seconds; until then it breaks off no rods | Keeps 5 blocks off between blows and circles. If another is attacking the same hunter it waits its turn, going round behind them, for 2 seconds at most |
| | **Guard and riposte:** spear across for 44 ticks. A blow from the front does a quarter, and it steps in under it: 14 ticks, 4 long, 1.0 | |
| The Mould | **Snatch:** opens wide for 25 ticks, hops forward and shuts on a hunter (0.5). They are held 1.5 seconds while its line of light climbs, then thrown at a friend (0.8, one Burn). **A Sprue in the hunter's shape** steps out after them. A parry, or a friend's blow, jams it open for 40 ticks | **Topple:** rocks back, falls on its face over 5 blocks (28 ticks, blue lane, 1.5), lies there open to blows (a quarter more), then draws its foot up to its head: 3.4 blocks nearer |
| The Refused | **Anvils:** draws an anvil out of its own trunk and throws it, 20 ticks of blue ring at least, 1.3 and one Dent. One for each arm it still has, and one if both are gone; the second goes to another hunter | **Scatter:** its stack comes apart, the crowns roll over the floor to a dry place beside whoever stands furthest off (7 to 20), and come down together there: ring 2.2, 25 ticks, 1.2. It cannot be struck for the second they are rolling, nor staggered while it scatters |

**Choices made**
1. Clap went from 1.9 to 1.5 and gives a Dent; Downfall from 2.4 to 1.6. The base numbers rose, and more would kill outright.
2. The Sprue in a hunter's shape is a square, blind, smaller one without a crown, at half health. Each Mould makes one at most, besides its one casting by the hammer. It is not on the count of 14.
3. Rings are a third wider everywhere, so the puddles and the burning spots of Slop and Pour are too. Lanes are as wide as they are drawn.
4. The rolled hoop and the thrown rod push along their way. The hammer throws 7 blocks out from the anvil. Drag still pulls.
5. The anvil that flies is the game's own anvil, one and a half times its size; the one in its hands is carved.
6. The Refused is narrower than the rule for turning blows asks, but gives them all the same.
7. No creature leaps, circles or gathers where it could not stand: walls, heaps, steps and the machines are left out by the floor's own map of squares.

## 7. The fight, minute by minute
14 monsters: 16.5 ordinary monsters' worth of health. One hunter of the floor's level: about 5 minutes. At most 6 awake at once; one more for each further hunter, to 9.

| Time | Group | Where | What wakes it | How the room joins in |
|---|---|---|---|---|
| 0:00 | - | measuring room | - | Two blows are heard and seen before anything else |
| 0:20 | **1:** 2 Sprues | (-17, 29) and (-13, 29), upright in open mould halves | A hunter within 11 | Open ground, no gold near. They set in front of you: the rule is learnt here |
| 1:05 | **2:** 3 Dross | in the inflow and ring, landing at (-31, -9) | A hunter north of z 6 on the west bank | Three crowns come swimming. The river is theirs until the blow |
| 1:50 | **3:** 1 Mould, 1 Sprue (and 1 cast) | (-18, -43) | A hunter over the bridge, or in the wheel yard | First casting: beat it against the hammer |
| 2:50 | **4:** 1 Mould, 2 Dross (and 1 cast) | (22, 24), standing in sight on the east bank | Group 3 down | **They come over the ring and the island,** Dross swimming, the Mould wading. Meet them at a bank, or go to them at the blow |
| 3:50 | **5:** the Refused, 1 Sprue | (21, -27); the Sprue behind the heap at (20, -44) | **The moment** | The ring river is 12 blocks away: lead it there |
| 5:00 | - | - | The last one down | Section 8, the end |

- Whoever takes the second way, or turns east at the steps, may wake group 4 first (within 11). Nothing breaks: groups 1 to 4 can be met in any order.
- **Nobody is left over.** If nothing has been awake for 25 seconds and a hunter is off the steps, the nearest group wakes and comes. A creature that gets nowhere for 6 seconds goes home and starts again.
- **For a party** of three or four: one more Dross in group 2 and one more Sprue in group 5, 16 in all.

## 8. The moment: every crown is the same size
**Trigger.** Groups 1 to 4 are down, castings included, and a hunter is within 16 of (21, -27). Or 25 seconds of nothing awake after group 4. Once a fight. Nothing can hurt a hunter from second 0 to 11: the gold is held set.

| Second | Seen | Heard |
|---|---|---|
| 0.0 | The hammer is up, and stays up. The rivers darken and lie still. The crane stops with its arm out | The next blow does not come |
| 1.5 | One crown slides from the top of the heap, jumps, rolls down on its rim across the floor and spins to rest like a coin at (21, -27) | A long roll, then a ringing that gets faster and stops |
| 3.5 | A second rolls down another way, climbs the first, tips, and drops onto it. It fits as a lid fits | One clean *click* |
| 4.3 | A third. A fourth. Then from all sides of the heap, in lines | Click. Click. Then as quick as a ratchet, each a little higher |
| 6.0 to 8.0 | **A pillar of thirty, 9 high.** Thorned, plain, blind, closed: the points are all different and lie outside like the scales of a cone, the bands make one straight wall. The fire baskets draw one unbroken line of light down it | The last click. Silence |
| 8.8 | The pillar **bends**, in the middle, like a neck that has been still too long | Thirty small chinks, from the bottom up |
| 9.4 | It sinks into itself; more crowns run in and thread themselves into legs and arms. The Refused stands up | A rush of rings |
| 10.4 | The top crown turns until its notch faces the nearest hunter. There is nobody in it | Nothing |
| 11.0 | The hammer falls. The gold sets, and melts, as always. Group 5 is awake | The blow, the loudest of the fight |

The closed and rooted crowns sit only at the top and the foot, so that nothing has to pass through anything. If a hunter stands on the spot, the pillar grows 3 blocks to the east.

### The end
**Trigger.** The last monster falls. The win counts at second 0. If that was the Refused, as it nearly always is, it comes apart from the feet up and its crowns run off over the floor in all directions, ringing. If not, the first crown rolls out of the heap.

| Second | Seen | Heard |
|---|---|---|
| 0.0 | The hammer comes down once more, slowly, and stays down. The gold sets for good, from the island to the walls, dull and cool. Machines and gold can hurt nobody now | One soft blow, then the wheel running out |
| 3.0 | One crown is still rolling. It crosses the ring over the set gold and lies down before the crane | A thin ringing |
| 5.0 | The crane picks it up, turns it, sets it on the king's cast head. It fits. The crane waits, as if it had time | A tick of plaster |
| 8.0 | It does not throw this one away. It swings round and lets it down the black chute, on a chain | Chain, link by link |
| 11.0 | Everything rests. The white lamp over the cast head goes out | Far below, very small: a click, as when a lid fits |

What it was set on is for floor 17 to show, or not. Its last plinth is empty.

## 9. Sound and air
- **The blow:** `block.anvil.land` at 0.5, `item.mace.smash_ground_heavy` at 0.5 and `block.bell.resonate` at 0.6 under it, heard everywhere, softer behind the wheel. It is a great dull stroke, not the clear bell of floors 1 and 19.
- **The setting:** `block.amethyst_cluster.step` low, running away from the anvil; `block.lava.extinguish` at 0.5 where it passes a hunter. **The thaw:** `block.basalt.break` ticks, then a hiss. **The chain,** from tick 124: `block.chain.step`, quickening. With the sound off, the blue ring and the hanging hammer say the same.
- **A crown landing on the heap,** once a beat: `block.copper_bulb.place` at 1.6 and three small bounces. Under it a low roar of the fall (`block.lava.ambient` at 0.5). **No music** until the Refused stands. Then one low string, which ends with it.

| Who | Sounds |
|---|---|
| Dross | `entity.magma_cube.squish` at 0.6; Drag `block.basalt.hit` |
| Sprue | steps `block.copper.step` at 1.3; rod `item.trident.throw` at 1.3; breaking off `item.shield.break` at 1.4 |
| Mould | steps `block.decorated_pot.place` at 0.5; hinge `block.iron_door.open` at 0.4; Clap `block.heavy_core.place` |
| Refused | `block.chain.place` at 1.5 in quick runs; Downfall `block.anvil.land` at 1.3 over many small rings |

- **In the air.** Few, slow sparks rising from the rivers, 1 every 6 ticks near a hunter; at each blow a sheet of dust from the vault over the island. Heat shimmer only as thin rising streaks. No smoke at foot height, **no ash**.
- **Fog:** warm dark red-brown, `#170d0b`, from 45 to 150 blocks. The heap and the fall go soft at the edge; the hammer stays sharp.

## 10. Building notes

| Blocks | About |
|---|---|
| Floor, river beds, kerbs, bridges, two thick | 33,000 |
| Walls, piers, niches | 30,000 |
| Vault, ribs, hood | 36,000 |
| Tower, heaps (hollow), island, legs | 15,000 |
| Measuring room, steps, light, barriers | 9,000 |
| **All** | **123,000**, half of the limit |

**There is no lava on this floor.** Not one block. That settles killing, spreading, fire and flowing at once.
- **The gold is a drawing over a solid bed.** Bed: a bottom slab at y -1, so its top is half a block below the banks. The gold is a glowing sheet 0.2 above it. Hunters and monsters step in and out without a jump, anywhere, and nobody can sink or be trapped.
- **34 river pieces,** 5 to 6 blocks long, each one bone with a molten sheet (a bright middle, darker edges, no two of one width) and beside it a bone with the set sheet (dull `GOLD`, wrinkled plates, cracks of glow). When the ring reaches a piece, the set sheet rises 0.06 through the molten one in 4 ticks. For the thaw the cracks widen and it sinks. Dark flakes slide along the molten sheet, their way repeating every 4 blocks, so the gold flows for nothing. Overlap the pieces at bends, at heights 0.01 apart: never two faces in one plane.
- **One clock.** `FloorStage.age` since the last blow, on the server. At each blow the state of `hall` and `hammer` goes to the other of two values, and the art reads `since`. One plain function, `Floor16.set(x, z, ticksSinceBlow)`, says for a place whether it is set: the server burns by it and the art draws by it. **Distance is the straight one from the anvil,** not along the river.
- **Burning** in `tick`, every 10 ticks: hunter with feet below y -0.2, inside a river's outline, on the ground, place not set, not on a bridge: `stage.hurt(player, 0.05F)`, but only if health is over 0.15 + 0.05 of full. The hammer: `Math.min(0.25, share left - 0.05)`.
- **Setting a creature:** in the creatures' `always`, if awake and not in `WAKE` or `REEL`, call `act(SET)`; `attack` ends it with `done(6)`. Extra damage: override `hurt`. Dross in a river wait for the thaw.
- **Castings:** `stage.owe(3)` in `begin`: two castings and the Refused, who is added awake at second 9.4 of the moment (then `paid()`). A casting done: `stage.add(0, sprue, ...)` and `paid()`. A casting spoiled, or a Mould killed before it: `paid()` alone.
- **The Refused in gold:** `stage.hurt(mob, 0.03F)` each second, counted to ten. Its going round: `stalk` to the nearest bridge when the straight line crosses molten gold; no change to the pathfinder.
- **Blows** as in `BUILDING.md`: thrust, clap, drag, long arm are `swing`; slop, pour, downfall are `mark`; the burning spots are `patch` of 60 ticks. A thrown rod and a hoop are a `prop` that stays where it was put, turned along its lane: **its art slides a bone by `since`,** and `tick` works out the same place and strikes once, as a `mobAttack` of the thrower, so it can be parried. Do not move props by the server: they are only sent every 20 ticks.
- **The flying crown** is one prop at the crane, its bone sent in an arc of 30 ticks to the great heap, 25 up, by the art.

**Files.** `Floor16.java` (room, blocks, rivers, beat, fight), `Floor16Crown.java`, `Floor16Mobs.java`, `client/Floor16Art.java`. Room x -65..65, y -13..57, z -65..65. `entry()` (0, 4, 57), `heart()` (21, 0, -27). `reach`: hammer 60, flying crown 60, wheel 30. Fall line -5; nobody can get there.

**New materials,** made with `Sculpt.mat` in `Floor16`: molten middle (GLOW 3.2, `#ffdc86`), molten edge (GLOW 1.6, `#f0a030`), crust, fireclay, plaster, wax. Keep the glow this low: with shaders a wide sheet at 5 turns white and hides feet.

**Hard parts**
1. **The gold must look like metal, not like a yellow carpet.** Build one river piece first, molten, setting and thawing, and look at it plain and with Complementary Reimagined before anything else.
2. **Feet in the gold.** The sheet is 0.2 above the soles. Look at a hunter and a Sprue standing in it.
3. **The hammer's reach.** 36 from axle to head: at 27 degrees up its head hangs at 39 and stays under the vault; at 17 down it meets the anvil, y 2. The beam must clear the yard by 10.
4. **The pillar.** Pitch 0.3 a crown. Nested bands touch: shrink each inside by 0.01. The Refused is a new creature that appears as the pillar goes, in one tick, in the same pose.
5. **The Refused's boxes.** Not whole crowns: a band is a `disc` of 4 boxes, every second one with two points. About 90 bands and 460 boxes, on 14 bones.

**Order.** 1 river piece and the beat. 2 hall in blocks, light, fog, picture from the lift. 3 hammer, wheel, crane, flying crown. 4 `Floor16Crown`, heaps, heads. 5 Sprue and Dross, setting. 6 Mould and its casting. 7 the Refused. 8 groups, the moment, the end. 9 sound, sparks, pictures with shaders. If the night is short, leave out the wheel's cams, the crane's joints (let it turn as one) and the wall niches, in that order.

**Views for the test:** lift door just before a blow and 30 ticks after it; the lane from (0, 36); cast head and crane; great heap from (10, -20); seconds 6, 8 and 10 of the moment; second 6 of the end; each creature in each attack; a Sprue set in mid-step; from high in the south-east.

**To check in the batch:** no hunter goes under 15% by standing in gold for a minute; every group reaches the measuring room; the floor is won with both castings spoiled and with neither; a Mould killed while casting does not leave the count open; the ring of setting and the burning agree at (63, 13); 100 frames a second from the lift door.

## 11. Choices made
1. **The hammer rules the ground:** its blow sets the gold for 3 seconds. In place of a hammer that only strikes people.
2. **Every crown is cast round the king's own head.** The heads were wrong, not the crowns. This is the reason floor 17's heirs grow less human.
3. **The crown's size is the king's in his bed, 0.95 blocks,** and never changes. Six shapes; a filed notch means refused.
4. **Nine heads on the shelf, a tenth place bare.** The number follows floor 17.
5. **The Refused** is the moment made into a monster: the pillar stands up. The other way: the pillar stays a pillar, and an ordinary group wakes.
6. **The gold never kills.** 5% each half second, stopping at 15% health. Harder: 8%. It is drawn, not lava.
7. **Burning Ground is reshaped** into the rivers and their clock.
8. **Four kinds, 14 monsters:** Dross, Sprue, Mould, Refused. All names from the foundry, all placeholders. No smiths are seen, dead or alive.
9. **Warnings are pale blue here,** because everything else is gold.
10. **The last crown goes down the chute.** Who gets it is left open. If floor 17 does not want it, end at second 5.
11. **The heaps cannot be climbed or taken from.** No loot in them, whatever they look like.
