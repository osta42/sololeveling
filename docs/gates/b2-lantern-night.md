# Gate b2: The Lantern Night
Rank B. Lord: Madam Nine, the Mask Broker. 130 x 130 x 70 blocks. Planned 2026-12-26 and built the same day, not yet seen in a game. Where the build differs from this plan, section 0 is right and the rest is not. Drawing: `b2-lantern-night.svg` / `.png`. The look is that of `docs/shots/gates/worlds/8-lantern-night.png`. The idea and the ending come from `README.md`. Everything else is Claude's default, for the owner to change (section 15).

**How to read the numbers.** Places are (x, y, z) from the middle: x grows east, z grows south, y 0 is where hunters' feet are at the entrance. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level. "Share" is what a blow is given as `power(share)`; each creature's own damage number comes on top. Reach is in blocks from the creature's middle.
## 0. What was built, and where it differs
Files: `GateB2.java` (clears, twists, red gate, ending, hidden stall), `GateB2Street.java` (blocks), `GateB2Shapes.java` (lanterns, masks, props), `GateB2Bodies.java` (bodies), `GateB2Crowd.java` (the four creatures), `GateB2Nine.java` (the Lord), `client/GateB2Art.java` (sky, light, props, ending), `client/GateB2Moves.java` (every stance), `assets/gateb2/lang/en_us.json` (words). Ground, houses, roofs and stairs are Minecraft blocks; lanterns, masks, awnings and the Great Mask are carved.

All of these are Claude's choices, for the owner to change.

| Planned | Built | Why |
|---|---|---|
| About 100,000 blocks | 57,840 and 60,895 (limit 160,000); the hall has 11,045 carved boxes | Fewer middle houses, hollow behind the fronts |
| House fronts nearer the street | Fronts at x 14, street floor to x 13 | Room for the stalls |
| Tea houses as whole houses | Two small wings with a passage each | The terrace stays open |
| Stalls | At z 58, 43, 27 in the west and 59, 43, 27 in the east. In a hunt the big masks stand beside the stalls. Groups, cleats and lamps are where `GateB2Street.spots`, `GateB2Shapes.CLEATS` and `GateB2Street.lamp` put them | Clear ways between them |
| Lantern strings over the whole street | They leave the middle free | They hid the Great Mask from the entrance |
| Great Mask lit by lanterns | It shines a little by itself | It has to be read from the Foot Gate |
| Tumblers on lines only | Also on the loft beams at y 21 | Roads between the lines |
| Mist near 60, far 190 | Near 80, far 250 | The mask must be seen from below |
| Ending from her death | 380 ticks in all: the first 60 wait for her death to play, and the times in section 11 count from there | The base starts the ending while she still falls |
| Shop shutters come down in the ending, and open in a hold | Heard, with a puff of dust, not drawn. The shutter over the steps is drawn | Too many moving parts for what they show |
| Chest of a hold by the lamp | At (0, 0, 29), near both | The base does not tell `chest` which arrangement it is |
| Paper streamers as carved things | Particles of paper and dye | Cheaper, and they blow away |
| Darkness | The strings are dark and beat once in 4 seconds | As planned, drawn by the art |
| Time limit | One group of sky lanterns after another goes out over 17 minutes, counted from when the hunter first sees the gate | The art is not told the time that is left |
| Guest | A Wroughtnaut (Mowzie's Mobs). Without that mod, one more Doorkeeper | |

Looked at outside the game, in a small picture maker with stand-ins: both arrangements, most stances of all five, the Great Mask awake, blowing, cracked and open, and the morning. The place was walked by a check: way in free, heart reached, both arrangements the same twice.

Not checked, because it needs a game: how the fights feel, whether each blow lands when its picture does, all sounds, how the light mixes with shaders, speed with the whole hall in view, two hunters or more, and the change of the shutters' walls while somebody stands in them.

## 1. In one paragraph
A market street climbs a hill at night, under a thousand red lanterns. The rain has just stopped and the paving shines. Every shop is lit, every stall sells masks, and at the very top a white mask as high as a house looks down between two red posts. It was a festival for one night. People hired a face, and in the morning they were to give it back. Madam Nine liked the takings, so she has not let it be morning. The customers still stand at the stalls. They turn round, and it is only the mask that turns. The hunter fights uphill past fire-carrying sellers, acrobats on the washing lines and a doorkeeper behind a painted screen. A row of shutters rolls up. In the last court a robe stands on a stand, very tall, with a parasol over it and eight masks behind it, and then it breathes in. Each mask is a way of fighting. Whoever strikes at the right moment breaks the mask, and she can never fight that way again. When she falls the lanterns go out, one by one, from the top of the hill to the bottom. The great mask opens along its crack like a pair of doors. Behind it is an ordinary morning.
## 2. The place
One hill, three levels, one straight line of sight. The eye always goes up to the great mask.

| Mark | Area | Where | Feet at y | Purpose |
|---|---|---|---|---|
| A | The Foot Gate | (0, 0, 56), arch at z 63 | 0 | Way in. Safe: nothing wakes south of z 48 |
| B | The Foot Market | x -13..13, z 22..64 | 0 | Flat, 26 wide. Groups 1 and 2 |
| C | The Long Steps | x -13..13, z 6..22 | 0 to 8 | One block up every two |
| D | The Tea Terrace | x -22..22, z -12..6 | 8 | Wide, five low tables. The middle of the gate |
| E | The Red Steps | x -13..13, z -24..-12 | 8 to 14 | One up every two |
| F | The Shutters | x -13..13, z -28..-24 | 14 | Landing 4 deep, before a wall of shop shutters 4 high at z -28 (unseen `WALL` over them, to 10) |
| G | The Mask Court | x -20..20, z -62..-28 | 14 | The Lord's ground, 40 x 34, nothing in the middle |
| H | The Great Mask | (0, 33, -62) | 14 to 60 | The one great thing |
| J | Alley, back lane, yard | see below | 0 to 4 | West in one arrangement, east in the other |
| K | The Tea Loft | x -58..-38, z -14..8 | 15 | Only in the second arrangement |

`room()` x -65..65, y -6..66, z -65..65. `entry()` (0, 0, 56). `heart()` and `chest()` (0, 14, -45). `lordReach()` 17, which is just inside the shutters. No holes anywhere: `fallBelow()` -5 is never reached.
- **The Great Mask.** Two lacquer posts, 5 x 5, at x -17 and 17, y 14 to 52. A beam at y 48 to 51, 48 wide, and a roof with turned-up ends to y 60. Between them hangs a porcelain face, 23 wide and 27 high, y 20 to 47. Slanting eyes with red light in them, two red brows, two red cheeks, a small red mouth, a gold coin on the forehead. **A crack runs down it from the crown to the chin,** at x 0 to 1.5 with two bends. It is the same crack as on her own face. It is also the joint the mask opens along. Under the chin, y 14 to 20, shutters close the way.
- **From the entrance** (eyes at y 1.6, looking north). *Near:* two stalls with striped awnings, masks in rows, one shopper with his back to you and a red mask on the back of his head. *The fight:* wet paving, then steps, with strings of lanterns over them. *Far, 118 blocks off:* the white face over the shutters, all but the chin. The chin comes into sight when they roll up, which is why they are no higher than 4. *Above:* paper lanterns let go into the sky, hundreds, going up very slowly and never getting any smaller.
- **The back yard** is one method, `yard(side)`, laid on the west or the east. All x here are for the east; turn the sign for the west.

The alley is x 13..30, z 34..40, y 0. The back lane is x 30..38, z 10..40, with steps from z 26 to 18, y 0 to 4. The yard is x 30..58, z -18..10, y 4. The yard steps are x 22..30, z -7..-1, y 4 to 8, and end on the Tea Terrace.

As the **Mender's Yard** (west) it holds nine drying racks, 5 long and 3 high, at x -41, -48, -55 and z -14, -5, 4, with 180 blank masks on them, and a work bench at (-52, 4, -9) under a lamp. As the **Dyers' Yard** (east) it holds six round vats, 5 across and 1.5 high, at (41, -14), (49, -14), (55, -8), (55, 0), (51, 6), (44, 6), and 14 lengths of red and gold cloth hanging from poles at y 11. The cloths can be walked through. In both, x 30..38 stays free: it is the way.
### The two arrangements
| | 0: The Straight Street | 1: The Fallen Carp |
|---|---|---|
| Long Steps | Open | A parade float lies across them: a paper carp 18 long on a broken wagon, lanterns still lit inside. Unseen `WALL` over the whole width at z 14, to y 16 |
| Main way | Straight up. 101 blocks to the heart | Alley, back lane, Dyers' Yard on the east, then the terrace. 169 blocks |
| Side way | Alley and Mender's Yard on the west, back onto the terrace: 109 blocks round | The Tea Loft: door at (-22, 8, -3), stairs x -24..-38 up to y 15 |
| The closed stall (section 12) | (13, 0, 37), across from the alley | (38, 0, 32), east wall of the back lane |
| Hold: the Morning Lamp | (0, 8, -3) | (0, 0, 36) |

- **The loft** is one long room, 20 x 22 and 7 high, open to the north and south, with paper screens pushed aside and low tables. The bench is at (-55, 15, -3). A balcony hangs over the terrace, with an awning under it at y 11: a quick way down, two drops of 4.
- **What the side way is for.** Nobody has to go. On the bench lies the Lord's right-hand gold mask, being mended. When group 5 is down it can be broken there (strike it, three blows). Then she has only seven, and an empty hook on her back.
- **Backs to rest against:** every stall, the tables' screens, the four posts of the court.
### Houses
- **Near: 18 to 20** along the street and the court: 12 to 14 wide, 11 deep, two to four storeys of 7. Each storey stands 1 back from the one below and has its own eave and gallery. Hollow; shop fronts are 3 deep, with shelves. about 2,200 blocks each.
- **Middle: 22** behind and beside: Only what shows over the first row: one storey and a roof. About 850 each.
- **Far**: No blocks. In `hall`: 30 groups of roofs on dark hills all round, 90 to 200 out, with points of red light.

One method, `house(x, z, side, width, storeys, seed)`. Slots on each side of the street, by z: 52..64, 40..52, 34..40 (narrow, or the alley), 22..34, 6..22, then the terrace's tea house, -28..-12, -45..-28, -62..-45. The last two stand back at x 20 and face the court. No two neighbours have the same storeys, awning or trade. Fronts face the street at x 13 (22 on the terrace, 20 in the court).
## 3. Drawing
[b2-lantern-night.svg](b2-lantern-night.svg): both arrangements on a 10-block grid, the long section at x 0, the creatures beside a hunter, and her eight masks with what each does.
## 4. Materials, light and sky
| Part | Blocks |
|---|---|
| Paving | `polished_deepslate`, `polished_tuff`, one in six `deepslate_tiles`; down the middle a strip 4 wide of `polished_diorite` and `polished_andesite` |
| Puddles | `FloorBlocks.BLACK_ICE`, flush with the paving, 40 patches of 3 to 12 blocks, never on steps. They do not slip |
| Steps | `polished_deepslate_stairs`, the middle strip `polished_andesite_stairs`; sides `deepslate_bricks` |
| Posts, rails, beams | `stripped_mangrove_log`, `mangrove_planks`, `mangrove_fence` |
| House walls | `dark_oak_planks`, `stripped_dark_oak_log`; foot course `polished_blackstone_bricks` |
| Windows | `yellow_stained_glass_pane` with a drawn sheet of lit paper behind and a drawn dark lattice before it. One bay in three is dark |
| Roofs | `deepslate_tile_stairs` and slabs, turned-up corners drawn; ridges `waxed_cut_copper` |
| Shutters | `mangrove_trapdoor` in rows, drawn as rolling slats |
| Court | rings of `polished_blackstone` and `polished_andesite` round (0, -45), each fourth joint `waxed_cut_copper` |
| Loft floor | `bamboo_mosaic`; yard `packed_mud` with `tuff_bricks` paths |

- **Light.** The accent is **lantern red-orange, `#ff5a28`**, with one lantern in four yellow, `#ffb03a`.

- *Strings across the street:* 16, 13 to 16 above the ground, seven lanterns each (112). Under each an unseen light of 13, 5 above the ground.
- *Under the eaves:* 144, three to a storey; unseen 12 behind each pair, on the gallery. *Stalls:* 24 lamps of 13.
- *Ground:* unseen 10, every 6 blocks at y+3 over all ways, yard, loft and court, never less: shaders darken it. *Sky lanterns and far hills:* 750, drawn, one box each, no light.
- **Warnings are cold white-blue, `#bfe6ff`,** with the drawn edge 2 pixels wider than usual. Red and orange would drown here. No lantern, cloth or creature uses that colour.
- **Sky:** `dome(0x0A0A1A, 0x24142E, 0x6A2430, 0x1A1026, 0x08081A)`, `stars(500, 0x90FFE8D0, 0.35)`, one `bank` of far hills `0xE0140C18`. No moon: nobody here knows what time it is. In a red gate a large red moon, `disc(150, 34, 7, ...)`.
- `fog()` `0x4A1C28`, near 60, far 190. `sight()` 14. `light()`: red 0.56 + 0.72 lit, green 0.40 + 0.62 lit, blue 0.46 + 0.50 lit.
## 5. Carved models
| Shape | Size (blocks) | Count | Moves | Boxes |
|---|---|---|---|---|
| `hall`: the 256 near lanterns, wires, awnings, rows of masks, roof corners, lit paper, far hills, sky lanterns | whole place | 1 | Strings sway in 16 bones, house lights in 18, sky lanterns drift in 6 | 9,200 |
| `greatmask`, two leaves on hinges at the posts | 23 x 27 | 1 | Brows, mouth, light in the eyes; at the end both leaves open | 420 |
| `shutter`, 26 wide, slats | 26 x 4 | 1 | Rolls up | 120 |
| `string`: one falling string of lanterns with its cleat | 26 to 44 long | 8 | Hangs, sways, falls, burns out | 95 |
| `robe`: her robe on its stand, masks and parasol, before she wakes | 6 high | 1 | Breathes in | uses `nine` |
| `carp` (arrangement 1) | 18 x 7 x 6 | 1 | Tail stirs, glows | 260 |
| `bench` with the gold mask | 4 x 2 | 1 | Mask cracks | 70 |
| `closed`: the shut stall | 5 x 4 | 1 | Shutter, lid of the box | 130 |
| `lamp`: the Morning Lamp (hold) | 3.4 high | 1 | Burns lower | 80 |
| `plate`: a porcelain plate in flight | 1.1 across | at most 10 | Spins | 12 |
| Creatures (sections 6 and 8) | | at most 6 | | 1,900 for one of each |

At most 14 things and 6 creatures in view; about 13,000 boxes in all (limit 24,000). `reach`: `greatmask` 60, `string` 30, `carp` 30.
- **A lantern** is six-sided, 1.3 wide, with a dark cap and foot and a gold tassel, and is made of 10 boxes. It must not be a cube. It is lit by its material's glow, so `Pose.mode(bone, 2)` puts it out.
## 6. Creatures
Four kinds, 19 in all for one hunter. They are what a market has: customers, sellers, acrobats, a doorkeeper. **None of them has a face.** Behind the mask is a hood with nothing in it. They never speak.
### Reveller (weak, 0.6; eight). Job: flank
- **Look.** 2.1 high. A long festival robe in one of five quiet colours, wide sleeves, a paper fan. **Two masks: a calm white one in front, an angry red one on the back of the head.** From 30 blocks: a robe with a white dot, then a red dot. Hitbox 0.7 x 2.0. Damage 0.9, speed 0.27.
- **Behaviour.** Asleep it stands at a stall with its back to you, so the red mask looks at you all the time. It fights with the white side toward the hunter and circles at 5.5 blocks, the group spread evenly round. **It can only strike with the red face, and the head must turn right round first.** At most two of a group press at once. After its blows it backs off to 6.

| Attack | Warning | Reach | Share | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Fan cut | The head turns to red with a wooden click, fan drawn back, 13 ticks | 2.6, 90 degrees | 0.6 | 40 | Parry: the red mask splits. It stands and feels for its face for 40 ticks, 30% more damage | Yes | - |
| Behind you | Runs round the hunter to their back (90 ticks at most), then click and fan spread, 16 ticks | 2.8, 100 degrees, two blows 10 ticks apart | 0.5 and 0.7 | 110 | Keep turning with it: it gives up and comes from the front. Or parry either | Yes | Bleed, second blow |

- **Sounds.** Silk (`block.wool.step`), the click (`block.bamboo_wood_button.click_on`). **Death.** The robe sinks straight down, the two masks clap together and drop. 24 ticks.
### Yoke Seller (soldier, 0.9; five). Job: throw
- **Look.** 2.4 high, bent under a pole 3.4 long with **a great lit lantern at each end.** A flat straw hat, a brown mask with puffed cheeks. From 30 blocks: two lights at the same height, walking. Hitbox 0.9 x 2.2. Damage 1.0, speed 0.23.
- **Behaviour.** Keeps 8 to 13 blocks off, uphill if it can. If a hunter comes within 5 it falls back 5, then not again for 5 seconds. It has two lanterns. When both are thrown it squats and lights two new ones for 50 ticks. **Any blow meanwhile puts them out,** and it goes without for 8 seconds, with only its pole.

| Attack | Warning | Reach | Share | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Lantern | The yoke swings once round, a ring on the ground, 18 ticks, then flight | 6 to 16; ring 1.6 | 0.8 | 60 | Leave the ring. It leaves fire of radius 2 for 100 ticks (`patch`). Parry it in the air: it flies back and lands on the seller, who loses a quarter of its health | A direct hit, yes | Burn, direct hit only |
| Pole | Both hands on the pole, 14 ticks | 3.4, 200 degrees | 0.7 | 70 | Parry, or step back | Yes | - |

Every third lantern is aimed 10 ticks ahead of the hunter's walk. **Sounds.** `item.firecharge.use` at 1.3, creaking `block.bamboo.step`. **Death.** It lets go of the pole; the lanterns carry the empty clothes up over the roofs. 40 ticks. No fire is left behind.
### Sash Tumbler (soldier, 1.0; five). Job: leap
- **Look.** 1.9 high, slim, in chalk-white cloth, a half mask with a long nose, and **a crimson sash 5 long from each wrist** that never hangs still. From 30 blocks: two red ribbons writing in the air. Hitbox 0.7 x 1.9. Damage 1.0, speed 0.30.
- **Behaviour.** Its road is the washing lines, 8 above the ground: Foot Market z 26, 39 and 48; terrace z -3 and -9; three in the yard; the beams of the loft (6 up). On the ground it comes in and out quickly and never stands. It throws a sash up (10 ticks) and hangs head down, for 70 ticks at most. **Any hit on the line brings it down,** flat on its back for 40 ticks.

| Attack | Warning | Reach | Share | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Swing | From the line: draws back, a lane on the ground 14 long and 2.2 wide, 20 ticks | the lane, in 10 ticks | 1.2 | 90 | Leave the lane. Parry: it is tangled in its own sash and hangs at chest height for 60 ticks, 30% more damage | Yes | Unmoored |
| Drop | Crouches or lets go, ring, 14 ticks | lands 3 to 9 away, ring 1.5 | 1.0 | 70 | Leave the ring | No, from above | - |
| Snap | The sash goes stiff and shines, 12 ticks | 4.5, 50 degrees | 0.5 | 45 | Parry, or step aside | Yes | - |

- **Sounds.** `item.trident.riptide_1` very soft at 1.7, a small bell on its ankle. **Death.** It bows, folds up, and the sashes float down after it. 30 ticks.
### The Doorkeeper (elite, 6.0; one). Job: guard and grab
- **Look.** 4.4 high and very broad, an indigo coat, a round bald mask, hands like shovels. Before him he carries **a folding screen of four painted panels,** 4.8 wide and 3.6 high: a heron, a carp, a tiger, a moon. From 30 blocks: a wall with a round head over it. Hitbox 2.0 x 4.2. Damage 1.5, speed 0.21. Bar white, name "The Doorkeeper".
- **Behaviour.** He stands before the shutters and comes down onto the terrace. He keeps between the hunter and the nearest Yoke Seller. He turns slowly, 4 degrees a tick with the screen up: run round him.
- **The screen.** Up for 80 ticks at a time. From ahead, 80 degrees to each side, 30% of a blow lands; allies close behind him take 60%. For every 4% of his health it stops, one panel tears out: four in all. Without panels he has no guard, no Fold and no Flat, only his pole, and is 20% quicker.

| Attack | Warning | Reach | Share | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Pole sweep | Leans the screen on his shoulder, 22 ticks | 4.2, 160 degrees | 1.3 | 50 | Parry: he opens his guard for 50 ticks | Yes | - |
| Fold | The screen opens like a mouth, a strip 6 long and 2.4 wide, 24 ticks; does not turn for the last 5 | the strip | 0.5, then held 30 ticks inside the shut screen (`Holds`), thrown 8 blocks for 0.8 | 140 | Sidestep or parry: he shuts it on nothing, 45 ticks open. A friend's blow frees | Yes, the first blow | - |
| Flat | Lifts the screen overhead, a box 5 x 4 before him, 26 ticks | the box | 1.5 | 150 | Out of the box. He needs 45 ticks to pick it up: 25% more damage | No, from above | Dent |

- **Sounds.** Heavy clogs, `block.ladder.break` as a panel tears. **Death.** He sets the screen down, unfolds it with care and walks behind it. The screen falls over. Nobody is there. 60 ticks.
### How they work together
1. **Fire makes the floor small.** Sellers throw to the side the hunter can still step to. Revellers and Tumblers walk through fire unhurt.
2. **The look away.** A Tumbler only starts Swing while a Reveller is in front of that hunter. It is always heard: the bell on its ankle.
3. **The wall.** While a Doorkeeper guards a Seller, the Seller stands still and throws a third quicker. Get behind both.
4. **Turns.** At most one Swing and one Lantern under way at once for one hunter, two of each for a party of three or more.
5. **The market can be used.** At eight places a string of lanterns is tied to a brass cleat with a red tassel (table in section 9). Strike it and the string comes down across the whole width after 24 ticks, in a strip 3 wide. A creature under it loses 35% of its health (the Doorkeeper 10%), a hunter 10%. Once each. The fight's first Seller stands right under one.
## 7. The fight, clear by clear
At most 6 awake at once for one hunter. The plan wakes groups itself, in `tick`: a group wakes when a hunter is within its reach **and** those already awake leave room for it. `senses()` is 0. A blow on a sleeper wakes its group all the same.

| Group | Who | Arrangement 0 | Arrangement 1 | Wakes within |
|---|---|---|---|---|
| **1** | 3 Revellers, 1 Seller | (-9, 0, 40), (-9, 0, 36), (9, 0, 38); (2, 0, 33) | the same | 12 |
| **2** | 2 Tumblers, 2 Revellers | (-5, 0, 26), (5, 0, 25); (-10, 0, 27), (10, 0, 28) | back lane: (33, 0, 30), (36, 1, 24); (32, 3, 19), (35, 4, 15) | 12 |
| **3** | 2 Sellers, 2 Revellers | terrace: (-16, 8, -8), (16, 8, 2); (-6, 8, 0), (6, 8, -5) at a table | Dyers' Yard: (52, 4, -11), (47, 4, 1); (40, 4, -10), (41, 4, 2) | 14 |
| **4** | Doorkeeper, 1 Seller, 1 Tumbler | (0, 14, -26); (-9, 14, -26), (8, 8, -9) | the same | Group 3 down and a hunter on the terrace |
| **5**, side way | 2 Tumblers, 1 Seller, 1 Reveller | Mender's Yard: (-40, 4, -9), (-40, 4, 0); (-52, 4, 0); (-48, 4, -9) at the bench | loft: (-41, 15, -6), (-41, 15, 1); (-49, 15, 4); (-52, 15, -3) | 12 |

Revellers 8, Sellers 5, Tumblers 5, Doorkeeper 1: **19 creatures, 20.3 ordinary monsters' worth of health.** `areas()` is 4. Group 5 is not counted, so the way opens without it. More hunters: `stage.count(n)` for each kind, extras 1.8 blocks beside the last. The Doorkeeper is `stage.elites(1)`.
- **Purge** (13 minutes for one hunter)

| Time | What | How the place joins |
|---|---|---|
| 0:00 | Way in. A flute somewhere uphill | - |
| 0:20 | Group 1. The lesson: red face strikes, white face does not | The string over the Seller |
| 1:40 | Group 2. Look up | Lines at z 26 and 39 (or the back lane's poles) |
| 3:10 | Group 5, if they go | Racks fall over when a Swing goes through them; in the loft, the edge |
| 4:40 | Group 3 | Tables 1 high; two strings |
| 6:00 | Group 4 | He comes down the Red Steps: fight him from above or below |
| 7:30 | `opened`: the shutters roll up from the left to the right, 40 ticks | Behind them, the court and the robe |
| 7:50 | Madam Nine | Section 8 |

- **Hunt.** `begin` puts groups 1, 3 and 4 only: 11 creatures. She is awake from the start and **buys her way about**: `ambushes()` is false. Six stalls have a mask as big as a man over them: Foot Market (-12, 0, 45) and (12, 0, 27), terrace (-20, 8, -9) and (20, 8, 3), the yard (at its bench or by the first vat), the court (0, 14, -58).
  - After every third attack, or when no hunter was within 24 for 10 seconds, she folds up behind her parasol (30 ticks, can be struck) and is gone.
  - 4 seconds later she steps out of the stall nearest to her prey that is more than 8 away from everybody. **For 40 ticks before that all masks of that stall turn to look at the hunters,** with a rattle like dice. A blow on the great mask of the stall in that time throws her out early, on her knees: an opening of 60 ticks.
  - She never wakes a group. A group only wakes if it and she are no more than 6 together. At her turn she goes to the court and waits there. The Shutters are open from the start.
- **Hold.** What is defended is **the Morning Lamp**: a plain white lantern on a pole, unlit but for a grey glimmer, 3.4 high. It is for the first light of day, and the market wants it gone. The more points it has lost the lower the glimmer (`SealedGates.anchorOf`). Five waves (six in a red gate), 19 creatures:

| Wave | Who | From, arrangement 0 (lamp on the terrace) | From, arrangement 1 (lamp in the Foot Market) |
|---|---|---|---|
| 1 | 3 Revellers | Long Steps (0, 0, 24) | shop doors (-12, 0, 47), (12, 0, 27) |
| 2 | 2 Tumblers, 1 Seller | tea house doors (-21, 8, 1), (21, 8, -7) | alley (26, 0, 37) |
| 3 | 2 Revellers, 2 Sellers | Red Steps (0, 14, -26) | both doors |
| 4 | 2 Tumblers, 2 Revellers | both, at once | alley and doors |
| 5 | Doorkeeper, 2 Sellers, 1 Tumbler, 1 Reveller | Red Steps, the Doorkeeper first | alley, the Doorkeeper first |
| 6 (red) | 2 Tumblers, 2 Revellers, 1 Seller | all ways | all ways |

Shop doors are drawn shutters that roll up 20 ticks before. No creature stands before `begin`. After the last wave she comes: by the Red Steps to (0, 8, -10), or out of the carp's mouth at (0, 0, 24), which is worth seeing. The lamp is fought over by the Lord too, so a Landlord ring never aims at it.
- **Twists.** *Darkness:* the strings swing and every string's light pulses once in 4 seconds; the masks glow a little so that red and white can still be told apart. *Double elites:* the second Doorkeeper stands at (6, 14, -26) and wakes when the first has lost half his health. *No natural healing:* nothing changes. *Time limit* (17 minutes): the sky lanterns go out as time goes by. *Burst on death:* Sellers do not float away but swell for the 20 ticks, so that it is seen who bursts.
## 8. The Lord: Madam Nine, the Mask Broker
`GateLord.lord(Rank.B, 1.6, 0.26)`: 32 ordinary monsters of health. Two phases. Hitbox 1.8 x 5.8. Bar red. Six attacks. Creatures never help her: she does not share.
- **Look.** 6.0 high, 6.8 with the hair. **The outline from 40 blocks: a wide bell of a robe, a small white face, gold pins like rays, half a wheel of eight masks behind her shoulders, a striped parasol to one side.** The robe is crimson and black, 18 long panels with a gold hem, and brushes the ground. No feet are ever seen: she glides, and the hem ripples from front to back. A gold sash, a white collar crossing a black one, hanging sleeves 1.5 long, white hands with long fingers. The hair is black with two wings and eight gold pins, a red drop on each. The face is porcelain: brows, two red dots, a small mouth, **one crack from the hairline to the cheek.** The parasol is 3.4 across, red and cream. About 480 boxes.
- **The eight masks** hang on red cords from a gold frame, 0.75 wide and 1.1 high, in an arc from hip to hip over her head (radius 2.7 round her chest, seen from the front; its top is at 6.9). Four kinds, one of each on her left and on her right:

| Kind | Mask | How she fights in it |
|---|---|---|
| White, **the Hostess** | Calm, painted lips | Straight, polite, throws plates |
| Red, **the Drunkard** | Puffed cheeks, two horns | Reels and falls forward |
| Gold, **the Landlord** | Heavy jaw, square brow | Slow and heavy, everything belongs to him |
| Black, **the Thief** | Narrow red eyes, no mouth | Is not where she was |

- **She changes her face.** Before a mask's attack that mask flies from its cord to her face (10 ticks, `item.armor.equip_generic`, a wooden clack), and her stance changes with it. This is the first half of every warning.
- **Breaking a mask.** Each has **four cracks** in it before it breaks, and each crack is seen.
  - After a mask's attack it slips off her face and hangs before her chest for the length of the opening.
  - One crack for a parry of one of that mask's blows. One crack when she takes 1.5% of her health in blows during that opening. So at most two in one attack, and a mask lasts two to four uses.
  - When it breaks: porcelain flies, she is thrown back 3 and holds her face for 40 ticks (an opening), and **that way of fighting is gone.**
  - She never loses the last mask she has. It shatters when she dies.
- **Phase 1: "What are you looking for?"** Only the four on her left are awake; the right four have their eyes shut. She uses the Parasol and the four masks in their short form. The last of the left four cannot break before the turn.
- **The turn, at half** (70 ticks). She shuts the parasol. The lanterns in the court dip. The right four open their eyes, one, two, three, four, with four drum strokes. Everyone is pushed 6 blocks from her, without harm. The Great Mask at the gate opens its eyes.
- **Phase 2: "I shall find you something."** The right four are awake too. **If both masks of a kind are whole she plays that kind in full,** with its second part. If one is broken, only the short form. If both are broken, never again. So what was broken in the first phase makes the second milder. New: the Tenth Face, and the Great Mask joins in. Rests are a fifth shorter.
### All attacks
Never the same kind twice running. Nothing starts while a hunter is held.

| Attack | Warning | Reach and shape | Share | Answer | Parry | Wound | Opening after it |
|---|---|---|---|---|---|---|---|
| **Parasol** (her own) | Shuts it with a snap and draws it back, 20 ticks | 5.0, 200 degrees; 20 ticks later back the other way | 1.0, then 0.7 | Parry the first: the second does not come. Or stay beyond 5.4 | Yes | - | Leans on it, 30 ticks; 45 if parried |
| **White: Nine Courses** | Mask, then plates fan out in her hands, five lanes 1.2 wide, 11 degrees apart, 22 ticks | plates fly 22 blocks, 1.1 a tick | 0.5 each, one hits at most | Stand between lanes; close by there is no room, so step in under 2.5 or go wide. Parry a plate: it flies back and is a crack | Yes | - | Mask slips, 35 ticks |
| *in full* | | 16 ticks later four more, in the gaps | 0.5 | One step to the side, back into the first lanes | Yes | - | the same |
| **Red: One More** | Mask, sways, takes a pull from a gourd, 20 ticks; the next two 14 each | three reeling falls, each a lane 7 long, 2.6 wide, aimed anew | 0.9, 0.9, 1.3 | Sidestep each, late. A parry of any one: she trips at once | Yes | - | Lies on her parasol, 50 ticks |
| *in full* | | the lanes behind her burn for 80 ticks | patch | Lead her along the edge | - | Burn, third fall | the same |
| **Gold: The Rent** | Mask, rises 3, everything goes quiet, 28 ticks, a ring | ring 3.2 (drawn 4.3) on her prey; on landing eight rays of coins, 10 long and 1.4 wide | 1.6; rays 0.7, 12 ticks after | Out of the ring, then stand between two rays. No jump needed | No | Dent, inner half | Her parasol is stuck in the paving, 55 ticks |
| *in full* | | 20 ticks later eight more, between the first | 0.7 | One step aside | No | - | the same |
| **Black: Nobody There** | Mask, lanterns in the court dim, she folds to nothing, 20 ticks. Then a black mask hangs in the air behind her prey, 18 ticks | two stabs, 3.4, 80 degrees, 10 ticks apart | 0.7, 0.9 | Turn round. Parry either | Yes | Bleed, second | 30 ticks; 60 if parried |
| *in full* | | three masks round her prey at 4 blocks, evenly. **Only the true one has a gold tassel** | the same | Turn to the tassel. The false ones stab air and pop | Yes | the same | the same; whoever strikes the true mask in the 18 ticks drives her out: 60 |
| **The Tenth Face** (her own, phase 2) | Takes a blank white mask from her sleeve and holds it out. A strip 10 long, 3 wide, 30 ticks; does not turn for the last 6 | glides 9 in 9 ticks | 0.5; if it lands, held 36 ticks at arm's length (`Holds`), thrown 9 for 0.8 | Sidestep, or parry. **If the hold runs its full time, the blank mask takes a painted face and hangs up as her last broken one, with two cracks left in it** | Yes, the first blow | Unmoored | Missed or parried: the blank falls and shatters, 60 ticks. A friend frees the held one: 60 |

- **Choice of attack.** Parasol under 4.5. White beyond 7, and always for a hunter who stands back. Red from 5 to 10. Gold for whoever has stood longest in one place. Black for a hunter who has just hit her from far off, or for anyone in fire. The Tenth Face every 25 to 35 seconds, for the farthest within 12. Rest after an attack: its opening, then 24 ticks (20 in phase 2).
- **For a party and for one.** The Tenth Face is easier with a friend, who can cut it short. Alone, a sidestep is enough, and being caught costs about one small blow and one mask, never the fight. With three or more hunters Gold's ring falls on two of them at once.
- **Caught in the wire.** If she is under a falling string (section 9) she is caught in the wire: 60 ticks (an act of its own, `TANGLED`, after her others), the fourth kind of opening. She is also staggered as any Lord is.
- **Where she goes.** She stays in the court and follows as far as the terrace, z -8. If nobody is within 30 for 10 seconds she goes back to (0, 14, -52). Her health does not return. In a hunt or a hold she goes everywhere.
- **Sounds.** Silk on stone all the time she moves. A wooden clack for each change of mask, in four pitches: 1.4 White, 1.1 Red, 0.7 Gold, 0.5 Black. So the mask can be heard without seeing her. **Death.** Section 11.
### The entrance (purge)
Until then the `robe` stands on its stand at (0, 14, -52): empty sleeves, no head, the parasol leaning on it, the masks on their frame with shut eyes. A price tag hangs from one sleeve. `lord()` puts her in its place.
- **0:** The flute stops in the middle of its tune. All lanterns in the court hang still. **10:** The robe breathes in and stands out like a bell. **22:** White fingers come out of the sleeves. She takes off the price tag and drops it. **32:** She lifts her own face from the frame and puts it on. The crack shows. **42:** The parasol opens with a crack like a whip. The four on the left open their eyes. **50:** The fight begins. A slow drum, 76 beats a minute. `waking()` is 50, as the base has it.
## 9. How the place joins the fight
- **The strings.** Eight, each once a fight. Cleat, then the line it falls on. Foot Market: (-12, 0, 30) on z 33; (12, 0, 46) on z 44. Terrace: (-21, 8, 4) on z 0; (21, 8, -10) on z -9. Court: (-19, 14, -34) on z -34; (19, 14, -38) on z -41; (-19, 14, -52) on z -49; (19, 14, -56) on z -56.

Strike or use the cleat: the wire sings, the strip is drawn on the ground, 24 ticks, then it falls. She loses 1% of her health and is tangled for 60 ticks. In phase 2 she sees through it: if she is free she steps out of the strip, unless it falls while she is attacking. So: cut it as she begins Gold or Red.
- **The Great Mask breathes** (phase 2, in the court only, every 22 to 28 seconds, never during Gold or the Tenth Face). Its brows go down and all lanterns lean toward it for 30 ticks. Then its mouth opens and paper streamers blow down the court in a lane 10 wide, x -5 to 5, for 30 ticks. It does no harm. It pushes everyone in the lane 7 blocks south, **puts out all fire in the court**, and blows plates in flight off their course (they are gone). She is not moved. Stand to the side, or use it to get away.
- **The light tells the truth.** Black dims the court lanterns by half for as long as she is folded. When they come back up, she is there.
## 10. The red gate
- The sky has a red moon and the paper in all windows is red. Half of the shoppers' masks weep.
- **A guest for sale.** In the side way stands a **Ferrous Wroughtnaut** (`mowziesmobs:ferrous_wroughtnaut`), quite still, between two lamps with a price tag on its axe: Mender's Yard (-46, 4, 0), loft (-47, 15, -3). It is put there when group 5 is down (`stage.pack`), stands still until struck or until someone is within 4, and guards the bench: the gold mask can only be broken when it is down. If its mod is missing, a second Doorkeeper stands there.
- **Phase 3 (at a third of her health; the turn to phase 2 is then at two thirds): "This one is not for sale."** Her own face falls and breaks along the crack. Behind it are only the hood and a small flame. She throws the parasol away, and it hangs over the court, turning. She has no Parasol attack any more. Every kind she still has is played in full, even with one mask. Kinds that were broken come back as thin grey smoke masks in their short form at 0.7 of their share, and cannot be cracked. She plays two attacks together, one straight after the other with no rest, then stands open for 70 ticks. The Great Mask breathes every 16 seconds.
## 11. The ending, second by second
`endingTicks()` 320. Nothing can hurt anyone now. The court's lanterns, string 16, are at the top; string 1 is at the Foot Gate.

| Second | Seen | Heard |
|---|---|---|
| 0.0 | (Her `dying()` is 70 ticks, before the ending begins.) The masks she still has drop from their cords, one after another. She takes off her own face and holds it out, as one gives back something borrowed. The robe is empty and falls in a ring. The face lies on it, up, and the crack is gone. (Her creature is removed now: the `robe` shape in its fallen state takes its place) | Porcelain on cloth. Then nothing: for the first time no flute, no crowd |
| 0.0 | Ending begins. The lantern nearest to her robe goes out | One small breath, `block.candle.extinguish` |
| 1.0 to 9.0 | The lanterns go out one by one down the hill, string after string, each string from the west to the east, then the shop fronts beside it. It starts slowly, one every 10 ticks, and becomes a run like a hand along a keyboard. Smoke rises, straight up | A breath for each, softer the farther it is |
| 4.0 | Now one sees that the sky is not black any more. Dome goes from red-brown to deep blue, stars pale | One bird |
| 6.0 | The sky lanterns stop, and begin to come down, all of them, dark | - |
| 7.5 | The crack in the Great Mask fills with light, a thin gold line from crown to chin | A long creak of wood |
| 9.0 | **The mask opens.** Both halves swing outward to the north like the leaves of a gate, 60 ticks. The shutters below roll up. Behind it is a low sun over hills with ordinary fields, and mist. Light falls the whole length of the street | Two heavy hinges. Wind in grass |
| 11.0 | The light reaches the Foot Gate. Wet paving turns from red to gold. Shutters come down on all the stalls, one after another, tidy | Wooden shutters, 18 of them, down the hill |
| 13.0 | Dark lanterns settle on the roofs. One lands at each hunter's feet, folded | Paper |
| 14.0 | The robe and her face fade like dew. The street is only a street, a little shabby, in the morning | Birds, a broom somewhere |
| 16.0 | `endingTicks` is over: the base raises the chest at the heart, where the robe lay | The base's own |

Sky at the end: `dome(0x6A7A60, 0x9AA880, 0xFFD9A0, 0x9CC4E4, 0x5C96D0)`, `disc(180, 9, 3.5, 0xFFFFF4D8, 14, 0x90FFD090)`. `light()` goes to 0.95, 0.92, 0.86. Fog `0xE8D2B0`, far 230. In a red gate the moon sets first, second 2 to 5.
## 12. The thing to find: the stall that closed
In the whole market one stall is dark. Its shutter is down, its lantern is out and taken in, a broom leans at the side. Nothing marks it. **Knock three times** (use or strike it, at least 15 ticks apart). First knock: nothing. Second: a small light goes on behind the slats. Third: the shutter goes up by a hand's breadth, then all the way. Nobody is there. A swept floor, a folded apron, a cup of tea that still steams, and on the counter a little box with the lid turned toward you: `stage.find(hunter)`. This one closed on time and went home. In the ending its lantern is the only one that comes **on**, and is hung out for the new day.
## 13. The gate stone, sound and air
- **Stone:** `stone()` = `RED_NETHER_BRICKS`, `DEEPSLATE_TILES`, `SHROOMLIGHT`: a ring of red lacquer with dark tiles and here and there a light. `leak()` `SMALL_FLAME`, which drifts out like tiny lanterns. Colour `0xFF5A2A`. At night it is seen from far off and looks like a party.
- **Under everything:** a crowd behind walls, never a word: `block.wool.step` and `block.bamboo_wood.step` far off, one every 8 to 20 ticks. A flute (`block.note_block.flute`), nine notes, always the same nine, every 25 seconds, from the Great Mask. The last note is missing. After the ending it is played once, with the last note.
- **Water:** drips from the eaves. **Lanterns:** creak on their wires when the Mask breathes.
- **Particles,** at most 60: steam from three food stalls, one ember every 6 ticks near a string, drips. In the yard, a dyer's cloth drips red.
- **Words** (`gateb2`): name "The Lantern Night", lord "Madam Nine, the Mask Broker", `mask.1` to `mask.4` "She has lost the Hostess" (the Drunkard, the Landlord, the Thief), `bench` "One mask fewer", `gb2_reveller`, `gb2_seller`, `gb2_tumbler`, `gb2_doorkeeper`, `gb2_nine`. She herself never speaks. The phase titles in section 8 are for the builder.
## 14. Building notes
- **Blocks:** 20 near houses 44,000; 22 middle houses 19,000; street, terrace, court and both steps with their walls 14,000; the gate of the Great Mask 6,000; yard and lane 9,000, with the loft 14,000; outer walls, lights, barriers and stalls 8,000. **In all 100,000 to 105,000** of 160,000.
- **Files.** `GateB2` (room, clears, twists, ending), `GateB2Street` (houses, steps, yard, loft), `GateB2Shapes`, `GateB2Crowd` (the four creatures), `GateB2Nine`, `client/GateB2Art`.
### How to do the hard parts
1. **Houses.** Build one row of three in the Foot Market first and look at it from (0, 1, 50) with shaders. It must look like the concept picture, or nothing else matters. Depth comes from the galleries, the posts and the eaves.
2. **Masks as state.** Cracks need 8 masks x 5 states, too much for `flag` bits. Give her one `EntityDataAccessor<Long>` in `GateB2Nine`, 3 bits a mask, and 4 bits for which one is worn. The art reads it.
3. **Plates** are props the server moves along their lanes, one test each tick, `Fight.hurt` with `mobAttack` so that a parry works and `parried` tells which mask. They go by `passing(24)`.
4. **Vanishing.** While folded she stays where she is, unseen by art, `untouched` true, at most 20 ticks. Then `teleportTo` a place tested free, on the ground, in sight of her prey and inside the court. If there is none she comes back where she was. `REEL`, death and unload must bring her back into sight.
5. **The ending's light.** `light`, `sky` and `fog` get no state from the server. `GateB2Art` keeps the ending's time from the `hall` prop's `state` and `since` in `pose`, and sets it back to 0 when that state is 0.
6. **One by one.** 256 lanterns are 16 bones for strings and 18 for houses, so a bone would go out whole. Make each string seven bones (112), all others by house and storey (48): 160 small bones. Out is `mode(bone, 2)`.
7. **Swing** is moved by hand along the lane at a set height; give gravity back in every way out. The lines are a fixed list per arrangement.
8. **The shutters** are a prop with `WALL` blocks at z -28, 10 high, set in `begin` for a purge and taken away in `opened`. Never in `build`: the walking check would fail.
9. **The bench** is struck three times; then set `memory` "mended" to 1, and `lord()` leaves the right gold mask out.
- **Order.** 1 one row of houses, street and steps. 2 the Great Mask and the view from the way in. 3 both arrangements, walked. 4 Reveller, Seller. 5 Tumbler, Doorkeeper. 6 strings and cleats. 7 Madam Nine without masks, then each kind. 8 ending. 9 hunt, hold. 10 closed stall, sky lanterns, sound. **If time is short,** leave out the far hills' lights, then the shutters coming down in the ending, then the middle houses on the west. Never the lanterns going out one by one.
- **Views for the test:** way in; Foot Market from (0, 1, 50); up from under a string; terrace from the balcony; yard; loft; court from the shutters; the Mask from the heart; each creature in each attack; she with each mask on, and with three broken; seconds 3, 8, 10 and 15 of the ending; the closed stall open; high from the south-east.
### What a builder must check
1. Both arrangements pass the walking check to heart, anchor and chest; in arrangement 1 nobody gets over the carp, and creatures find the way through the yard.
2. White-blue warnings read on wet paving, in the red light, with and without shaders, and under the darkness twist; a red and a white mask can be told apart at 6 blocks.
3. A Tumbler never stays on a line for more than 70 ticks and a hunter without a bow is never kept waiting.
4. Every way out of folding, hanging, swinging and holding leaves her or it visible, with gravity, and vulnerable.
5. She cannot be left with no mask at all, and a mask broken at the very moment of a turn does not break twice. A Tenth Face mask fills one hook only, and none if nothing was broken.
6. The game never has more than 6 awake for one hunter, also when a sleeper is shot from afar.
7. The strings do not kill a hunter (10% each) and count for nothing once used.
8. Blocks built by hunters in the court: plates, falls and the glide go over or stop, and never get stuck.
9. Wroughtnaut: spawns by code, sleeps until struck, stays in the yard, can be hurt with the System's rules, hides its own bar, breaks nothing, leaves no loot of its own that should not be here. Its Citadel moves (`CitadelMoves`) should stay out of a gate.
10. In a hold or hunt she reaches every stall and the lamp; her parasol does not stand in the alley's walls (6 wide).
11. 160 lantern bones in one entity at 100 frames a second from the way in. The sun stands behind the open mask from the heart as well as from the Foot Market.
## 15. Choices made
1. **The market is a hire shop for faces,** and she kept the night to keep the takings. Nobody is dead here; they are only not at home.
2. **Four kinds of mask, two of each,** instead of eight different ways: six attacks are the rank's number, and a pair lets the first phase count in the second.
3. **Breaking masks is a choice, not a must.** One can win without breaking any. It is harder and about a minute shorter.
4. **The side way is not needed** and gives one mask fewer. It can be made to count by raising `areas()` to 5.
5. **She never speaks.** Clacks and stances tell the masks apart.
6. **Cold white-blue warnings,** only in this gate, because it is all red.
7. **Strings of lanterns as a weapon.** If they are too strong, take the ones on the terrace away first.
8. **The hold is about a lamp for the morning,** so that all three clears tell the same story.
9. **No numbers were tried.** Cracks, openings and rests are guesses until played.
