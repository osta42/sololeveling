# Floor 19: The Last Corridor

Void, level 195, 70 x 220 x 60 blocks. Planned 2026-12-24, nothing built. Drawing: [19-last-corridor.svg](19-last-corridor.svg) ([picture](19-last-corridor.png)). The owner accepted the name, idea and size. Everything else is Claude's default, for the owner to change (section 11).

**How to read the numbers.** Places are (x, z) from the middle: x grows east, z grows south. y 0 is where feet stand. 20 ticks are one second. "1.0" is an ordinary monster of level 195: about **3,130 health and a blow of 24** before armour (worked out from `Mobs`). The limit for a blow is 60, half of the king's 121. The heaviest here is 2.2, or 53.

## 1. In one paragraph
The gate opens on the ward door of floor 2, and for a moment nothing is wrong: the lamps, the red runner, the lit curtains. But every bed has the number 1. On every curtain lies the shadow of the same man, and they all breathe together. After two bays the ward stops. The roof is torn off, there are stars under the floor, and only the runner goes on, a red ribbon from one floating piece to the next, to a pair of doors as tall as a church front. Everything leans toward them: lamps hang aslant, curtains blow without wind, beds turn like needles. Things from every floor drift along on both sides, all going the same way. Near the end stands the desk of floor 1, and from its bell a wire runs north, under the doors. The wire trembles. The bell rings. It was never ringing by itself: he was ringing for somebody. Every shadow sits up, leaves its bed and runs up the runner to the doors, where they stand up as one. Beaten, he lies down, a shadow again, and slips away under the door. Then the lamps go out from the lift northward until one light is left. Behind the red curtain is a small lit room, and in it the lift, and there is one floor left.

**The story, told by things only.** The king has lain in one bed for so long that it has become every bed. Beside the first ones stand riding boots and a sword: he meant to get up tomorrow. Further on, a stick. Then a carrying chair. Then only tubes. The chairs for visitors get fewer, and the flowers go from fresh to dry to paper. The hospital was not built round its patients. It was built round one bell-pull.

**Not floor 18.** That is a dream one wanders in, with ups and downs exchanged. This is awake. It has one direction, one ribbon, and the ground stays down.

## 2. Layout

| | Piece | z | Size | Floor | What is left of the ward | Beds turn north by |
|---|---|---|---|---|---|---|
| A | Ward door | 110 to 94 | 21 x 16, 11 high | 0 | Floor 2's lobby, whole. Lift at (0, 102). Safe | |
| B | The whole ward | 94 to 70 | 29 x 24, vault 27 | 0 | Two bays as they were, 8 cubicles, both lamps lit. The north edge of roof and walls is torn | 0 degrees |
| | First ribbon | 70 to 62 | 5 wide | 0 | Runner alone | |
| C | The split ward | 62 to 38 | aisle x -7 to 16 | 0, west strip +1 | East wall stands to 22. The west cubicles have come away: a strip x -21 to -12, 4 blocks off. No roof | 20 |
| | Second ribbon | 38 to 30 | 5 wide | 0 to -2 | Four half steps down, each 2 long | |
| D | The crossing | 30 to 2 | 45 x 28, cut corners | -2 | The nurses' station of floor 2, broken in two halves that slid apart to x -10 and 10. The runner passes between them | |
| | Third ribbon | 2 to -8 | 5 wide | -2 to 0 | Four half steps up | |
| E | The turned ward | -8 to -32 | 27 x 24, ragged | 0 | Six cubicles, a few pier stumps, no walls | 60 |
| | Fourth ribbon | -32 to -40 | 5 wide | 0 | | |
| F | The desk | -40 to -56 | 42 x 16 | 0 | Floor 1's counter, 9 wide, at (0, -50), and its west tower. The number board at (-16, -54) | |
| G | The last floor | -56 to -91 | 36 x 35 | 0 | Nothing but tile, runner and two lamps | 90 (the adrift ones) |
| H | The great doors | -91 to -94 | 30 wide, 34 high | 0 | A front of dark stone, a red curtain 18 wide and 22 high, and light under it | |
| I | The ward door again | -94 to -110 | as A | 0 | A copy of A, turned half round | |

- **Main way:** the runner, straight north, 190 blocks. It is never broken and nothing on it needs a jump. At the desk one goes round either end of the counter (the east side is open, the west is behind the tower).
- **Second way:** loose pieces of floor in the west, by jumps, for who wants them: from C's west strip over (-24, 33) and (-27, 26) to the crossing; from its north-west corner over (-20, -3), (-23, -10.5), (-22, -19), (-21, -27.5) and (-20, -35.5) to the desk. Pieces 5 x 5, gaps of 4 at most; away from lamps a hunter jumps twice that. A little amber night light on each. It comes past group 4 from the side.
- **To rest one's back:** B's piers, C's east wall, the outer side of each station half, the desk's tower.
- **Pieces.** Floor 2 thick, then ragged stone 2 to 8 deep below, thickest in the middle. Broken edges follow a noise of 1 to 2 blocks; tiles near the edge are missing in ones and twos, never within 4 of the runner.
- **Room for blocks:** x -35 to 35, y -20 to 39, z -110 to 110. Drawn things may drift outside it.

**From the lift door.** Near: the dark door frame of the lobby. The fight: two whole bays, warm and safe. Far: the torn end like the mouth of a tunnel, violet and stars, the red line going out through it, and at its end, 195 blocks away and 8 degrees high, the doors with their red curtain and a line of light at the foot. That is the one great thing. The line of sight is free: the board stands west of it, the lamps hang small in front of it.

**Looking back** from the last floor: the ward as a row of small lit rooms on a string.

### The one rule of its look: everything is pulled north
One number, `lean(z)`, 0 at z 80 and 1 at z -90, drives all of it, so nothing has to be placed by hand:

| Thing | South | North |
|---|---|---|
| Beds and cubicles | Straight across | Turned until the head points north |
| Ward lamps | Hang straight | Lamp pulled north, chain slanting back up to the south, to 65 degrees |
| Curtains | Hang still | Blow north, up to 50 degrees |
| His shadow on the cloth | A man, 1.9 long | 3.8 long, thinner, feet pushing the cloth out |
| Tubes along the runner's border | One | Six |
| Chairs at a bed; flowers | Three; fresh white | None; one paper flower |

## 3. Drawing
`19-last-corridor.svg`: plan, long section looking west, the four creatures beside a hunter, the rule of weight, the last door, what drifts, how it ends.

## 4. Materials and light

| Where | Blocks |
|---|---|
| Ward floors | As floor 2: `deepslate_tiles`, 1 in 12 `cracked_deepslate_tiles`, `polished_tuff` on rib lines |
| Runner and ribbons | `red_wool`, 5 wide; on land a border of `waxed_cut_copper`, 1 each side. Over the gaps the border is a drawn brass cord. Steps: `mangrove_slab` under a drawn red cloth |
| B's walls and vault, C's wall | As floor 2: `dark_oak_planks` panels to 5, `tuff_bricks`, `polished_tuff` ribs, `deepslate_bricks` |
| Crossing | Checker of `polished_tuff` and `deepslate_tiles`; station `dark_oak_planks` with `waxed_cut_copper` |
| Desk piece | Floor 1's checker, 2 x 2 tiles. Tower `dark_oak_planks`, `chiseled_bookshelf` |
| Last floor | `polished_deepslate`, plain, a line of `waxed_cut_copper` round it |
| Doors' front | `polished_blackstone_bricks`, `chiseled_tuff_bricks`, `gold_block` in one thin line round the arch |
| Undersides | `deepslate`, `tuff`, `cobbled_deepslate`, with `Sculpt.hash` |
| Under drawn beds, desk, station | `WALL`, as on floor 2: 1 high under a bed |

**Its own look: one red line through a violet sky, with small amber rooms on it.** Floor 20's Void has the same sky, on purpose: one sees the king's sky first here. No amethyst or crystal stands on this floor; that is his.

| Light | Where | Lit |
|---|---|---|
| Ward lamps (floor 2's model) | z 88, 76, 56, 44, -14, -26, -64, -80 at (0, 7.6); two at (-10, 16) and (10, 16) | All but z 44 and z -14, dead from the start |
| Bell lamp (floor 1's green shade) | (0, -50), 5 up | Yes |
| Night lights under beds; floor lights in the border every 3 blocks, on the ribbons too | everywhere walkable | Always, also after the end |
| Violet tubes | along the border, flowing north | Always |
| Under the red curtain | z -91 | Always |

- `light` 15 at each lit lamp and 11 at each floor light. No walkable block falls under block light 7, dead lamps or not; the builder checks every floor block. With shaders the red ribbon must read against the sky from the lift: that is the first picture to take.
- Lightmap: red 0.30 + 0.95 lit, green 0.26 + 0.76 lit, blue 0.38 + 0.50 lit.
- **Warnings** are amber `#ffd080` for blows and white for what cannot be parried, full-bright. Never violet, red or grey: they are lost on this floor.

## 5. Carved models

| Model | Size | Count | What moves |
|---|---|---|---|
| Cubicle, as floor 2's module: bed, rail, curtain, locker, plate "1" | 6 x 4 x 5 | 22 on the pieces | Curtain sways and blows; opens at the bell |
| His shadow on the cloth | flat | 22 | Breathes, all in one beat; sits; stands; is gone |
| Beds adrift, no curtain left | 2 x 1 | 10 | Drift 2 blocks north and back in 40 s |
| Ward lamp with chain | 2.6 | 10 | Trembles; goes out |
| **The bell**, exactly as floor 1 section 5: same measures, same notch at the front left | 1.25 x 1 | 1 | Button, tremble |
| Desk counter and tower, bell lamp | 14 x 7 | 1 | Nothing |
| Number board, five wheels | 12 x 4 | 1 | Wheels |
| The wire: brass, 0.12 thick, 2.4 up, on small rings, from the bell's plinth to a hole beside the doors | 41 long | 1 | A bright point runs along it; goes slack |
| Tubes, violet in brass bands | 0.4 thick | 6 | Bands of light run north |
| Red curtain and door leaves | 18 x 22 | 1 | Parts in the middle, 50 ticks |
| Shadows running on the floor | 0.02 thick | 22 in one model | The moment and the end |
| The lift's car, copied | as built | 1 | Nothing |
| Things of the other floors, adrift | 1 to 5 | 17 in one model | Each turns slowly, all go north and back a little |
| Far stones | 1 to 4 | 90 in one model | Nothing |

**The things adrift.** 25 to 40 boxes each, seen from 15 to 30 blocks, one bone each. Simple on purpose, but each with the one mark its floor is known by. They come in order, so the hunter passes the whole descent again:

| Floor | Thing | Mark | Place (x, y, z) |
|---|---|---|---|
| 1 | A bench with one settled dead | Green tag | 22, 3, 66 |
| 3 | An arm on its cradle | No tool | 32, 6, 49 |
| 4 | A bar of the great cage | The leaf-shaped bend | 24, 2, 32 |
| 5 | A drawer, pulled out, empty | Brass handle | -31, 5, 40 |
| 6 | A glass piston | Violet, still | -32, 1, 18 |
| 7 | A carriage wheel | Turning slowly | 27, 7, 0 |
| 8 | A long bed of earth | One white flower, facing the doors | 32, 3, 9 |
| 9 | A pew with a root through it | Copper-red leaves | 28, 5, -9 |
| 10 | The operating lamp | White, lit | -30, 12, -5 |
| 11 | An ice block | The hollow of a person, empty | 31, 4, -25 |
| 12 | The nurse's lamp | Still lit | 29, 1, -43 |
| 13 | A piece of rib | A saw cut | -30, 6, -23 |
| 14 | A few black tiles | One pale name, broken off | 28, 8, -52 |
| 15 | A shackle and three links | Broken open | -27, 4, -47 |
| 16 | A crown | One notch: refused | 25, 6, -73 |
| 17 | A plinth | Empty | -24, 3, -76 |
| 18 | A glass dome on its foot | Empty: the city has gone | 24, 8, -92 |

## 6. Monsters
Four kinds, 12 in all: 16.4 ordinary monsters' worth of health. What they share: **they are coming apart.** Where a neck, a wrist or a waist should be there is a gap 0.2 wide, and in it is the violet of the sky with a few stars. When one falls, its pieces do not drop. They drift away north.

### The twist, reshaped: Unmoored
Menu line: *Under a lit lamp you keep your weight. Away from it you fall slowly and jump far. So do they.*
- **Hunters.** Within 8 blocks of a lit lamp (7 on the crossing) all is as usual. Outside, Slow Falling and Jump Boost II. The edge of a lamp's ground is a thin amber line on the floor. Under y -3 one is always light.
- **Monsters** away from lamps hang 0.6 above the floor and glide a fifth faster. When one comes into a lamp's ground it stops at the line for 10 ticks (it knows), then **drops**: 30 ticks on its knees, and blows count half as much again. Each can drop once in 12 seconds. So one fights with one's back to a lamp and lets them come, until something makes one leave it. The Feeder does that, and the king.
- **A monster over an edge** falls slowly to y -8, then it is back where it last stood on a piece, with 15% of its health gone.
- The room never pushes anyone. On a ribbon no monster begins an attack that throws.

### The Visitor (6): "parry, and give ground wisely"
**Look.** 2.2 tall. Long black travelling coat, gloves, wide hat with a veil down to the chest. Behind the veil: sky. In front of the chest a bunch of white flowers in paper, in the other hand a cane. From 30 blocks: a black upright line with one white spot. Health 1.0, speed 0.25, 0.7 x 2.2.
**Behaviour.** Sits on the chair by a bed, back to the hunter, head bent to the curtain. The chair creaks, it lays a hand on the blanket for a moment, stands up and turns round (30 ticks). They have sat here so long that they take the hunter for one who wants their place.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Cane | Cane drawn back beside the hat, amber flash at the knob, coat rustles. 14 ticks | 2.8, 90 degrees | 1.0 | 45 | Parry or a step back | Yes |
| Step across | Only outside lamps, from 4 to 7: leans back, coat opens, amber line 6 long. 20 ticks, then glides through it | 6 x 1.4 | 1.3 | 130 | Step aside, or parry at the end of the line | Yes |
| Flowers | Holds the bunch out, white ring 2 across at the hunter's feet, petals fall into it. 24 ticks | up to 8 | 0.8, slowed 40 ticks | 160 | Leave the ring | No |

**Sounds.** Cane tip on tile, cloth, one sniff on waking. **Death.** It sets the flowers down on the floor, straightens them, and comes apart, hat last. The flowers stay.

### The Feeder (3): "leave the lamp and go and get it"
**Look.** 3.0 tall, no body: the king's drip stand. A thin brass pole on five wheels, a crossbar, four glass bottles head down with violet in them, and four long tubes with needles that move like arms. A nightshirt sleeve is still pinned to the bar. From 30 blocks: four violet lights in a row on a brass cross. Health 0.8, speed 0.2, 0.8 x 3.0.
**Behaviour.** Belongs to one bed and never goes farther than 12 from it, so it can always be reached. Keeps 8 to 12 from hunters, rolls back when they come. **Each parry breaks a bottle,** and each bottle gone is one drop fewer.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Drops | Bottles brighten one after another, clink, clink; a drop rises from each and hangs; white rings 1.6 wide, the first under the hunter, the others beside. 26 ticks, 6 apart | 20 | 1.2 each, at most two can hit | 110 | Keep walking in one direction | No |
| Needle | One tube draws back in a coil, amber line. 16 ticks | 5, 0.8 wide | 0.9 | 50 | Parry, or close in: within 1.5 it cannot | Yes |

The wet spot of a drop slows for 3 seconds and does no damage. **Sounds.** Glass, small wheels. **Death.** The bottles run empty from left to right, the pole stands for a second with nothing to hold, and tips over northward.

### The Bearer (2): "get behind him"
**Look.** 3.4 tall, 1.6 wide, bent forward. He carried the king from room to room: on his back, facing backwards, an empty chair of brass and red velvet is strapped, its top at 4.6. Leather straps cross his chest. His head is a small dark hood, and in it sky. From 30 blocks: an empty chair riding high over a broad back. Health 2.5, speed 0.2, not pushed back.
**Behaviour.** He turns slowly (5 degrees a tick), to keep the chair away from hunters. **From behind, blows count half as much again** and he sets his feet at once to turn.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Set down | Lifts both fists, straps creak, white ring. 24 ticks | ring of 3 round him | 2.0 | 90 | Dodge back; out of a lamp's ground a jump clears it | No, it is the floor |
| Strap | A strap swung over the head, a whistle that climbs, amber half ring. 20 ticks | 5, half circle | 1.6 | 60 | Parry, or step in | Yes |
| Take up | Both hands low and open, amber ring 2.5 before him. 22 ticks | 2.5 | 1.2, and thrown 8 blocks **north** along the runner | 180 | Parry, or a step aside. If caught: one lands softly, behind him | Yes |

The throw always goes north and toward x 0, never over an edge: he is taking the hunter where everybody is taken. **Sounds.** Leather, slow breath, chair springs. **Death.** He turns his back to the doors, kneels, and holds the chair still as if somebody were to get in. Nobody does. After 40 ticks he comes apart; the chair goes last, and north.

### The Shade (1): "the king before the king"
**Look.** The king's own shadow, standing. Flat: 0.06 thick, pure black, a rim of pale violet round the edge, ragged crown, long arms, a blade that is part of the hand. **From the side he is only a line.** Under a lamp 3.2 tall; away from it 5.6. He grows and shrinks in 15 ticks. Health 3.0 (over the guide's 2.5, as on floors 6, 9, 13 and 14), no bar, no elite. Speed 0.26, box 1.2 x 3.2.
**Behaviour.** His cleave, sweep and lunge are those of the crystal knight on floor 20, one third slower to warn. What is learnt here is worth something there. **In a lamp's ground he is small, reaches less, and blows count 1.4;** he does not drop as the others do. After 5 seconds in the light he lies down and leaves it.

| Attack | Warning | Reach: light / dark | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Cleave | Blade up behind the crown, amber line on the floor. 26 ticks | 4 / 6, 1.6 wide | 2.2 | 70 | Side step or parry | Yes |
| Sweep | He turns until he is a line, then opens like a door; amber half ring. 22 ticks | 3.4 / 5 | 1.6 | 60 | Parry or dodge back | Yes |
| Lunge | Draws himself narrow, amber line. 22 ticks | 7 / 9 | 1.8 | 110 | Side step, parry | Yes |
| Laid down | Falls flat without a sound, slides over the floor at 0.5 a tick, white rim; under the hunter a white ring of 2.4 for 20 ticks, then he stands up in it | 14 | 1.4 | 160 | Leave the ring; strike the shadow as it slides, it counts double | No |
| Lamp out | Once, at half health: lifts a hand to the lamp at z -64, 40 ticks, and it goes out | | none | once | None: the fight moves to the last lamp, z -80 | |

**Sounds.** None from his feet. Cloth tearing when he turns. **Death.** Part 8, "the end".

## 7. The fight, minute by minute

| Group | Who | Where | Wakes when |
|---|---|---|---|
| 1 | 2 Visitors | Chairs at (6.5, 79) and (-6.5, 73), both in lamplight | z 86, or 8 blocks near |
| 2 | 2 Visitors, 1 Feeder | (5.5, 52), (-5.5, 48); (6, 41) by the dead lamp | z 64 |
| 3 | 1 Bearer, 2 Feeders | (0, 7), chair toward the hunter; (-17, 20), (17, 12) | z 34 |
| 4 | 1 Bearer, 2 Visitors | (0, -20); (-5.5, -13), (5.5, -16) in the dark | z -4 |
| 5 | The Shade | Stands up at (0, -85) | The bell |

- **0:00** Car, view, one lit ward. Nothing moves but the breathing. **0:25** Group 1, under lamps: canes to parry, as on any floor. **1:00** First ribbon, stars below. Group 2: the south half lit, the north half dark. They drop at the amber line, and that is the lesson. **1:50** The crossing: a dark lane down the middle, a lamp at each side, Feeders who drive one out of both, the Bearer who throws one through. **2:50** Group 4 comes out of the dark; the lit lamp is behind them, so one has to pass. **3:40** The desk. Quiet. The bell. **4:00** The Shade, two lamps, then one. **5:00** Won.
- **Aim:** 4 to 6 minutes for one hunter of level 195.
- **Awake at most 5** for one hunter: a group whose line is crossed waits until 2 or fewer are awake. Struck sleepers wake with their whole group at once.
- **Nobody is left waiting.** Nothing awake for 25 seconds and somebody out of the lobby, or for 60 seconds in any case: the nearest sleeping group wakes and comes. With groups 1 to 4 down, the bell rings.
- **Three or four hunters:** one more Visitor in groups 2 and 4 (14 in all), up to 8 awake, and the Shade's rests a third shorter.
- A monster that gets nowhere for 5 seconds comes apart and is whole again at its own place.

## 8. The moment: the bell rings
**Trigger.** Groups 1 to 4 are down and a hunter is north of z -41; or the 25 seconds above. Once, for all. Nobody is held, and nothing can hurt until 14.0.

| Second | Seen | Heard |
|---|---|---|
| 0.0 | Curtains stop blowing and hang straight. The board shows 00001 | The breathing stops in the middle of a breath |
| 1.5 | Far off under the doors the wire trembles. A bright point runs along it, toward the desk, 14 ticks | A thin hum that comes nearer |
| 2.2 | The point reaches the bell. The button goes down. A cream ring of light runs over the counter | **The note**, D6, once: floor 1's two sounds, unchanged |
| 3.0 | On all 22 curtains, back to the lift, the same shadow sits up, in the same tick | Twenty-two beds' springs, as one |
| 4.0 to 5.8 | The board turns, wheel after wheel: 00001 to **48113**, the number on the ticket of floor 1 | Five heavy clacks |
| 5.8 to 7.0 | Nothing | Nothing |
| 7.0 | The shadows get up and step down off the cloth. The curtains are empty and very bright | A soft sweep of cloth |
| 7.5 to 11 | Patches of black with a pale rim run up the runner from the lift, along the ribbons, under the hunters' feet, round both ends of the counter | A rush like wind through a corridor, from behind to before |
| 11 to 12.5 | They meet before the doors and become one. It stands up, flat, crown last, 5.6 tall | The rush stops |
| 13.0 | He turns: for half a second he is a line. Then he faces the hunter | One breath in, his |
| 14.0 | The fight | |

On floor 1 the board went from the hunter's number to his. Here it goes from his to the hunter's. He is calling: next.

**The end.** From the tick the Shade is down:

| Second | Seen | Heard |
|---|---|---|
| 0.0 | He puts the blade down, folds, and lies on the floor: a shadow of a man, 1.9 long | |
| 1.0 to 2.8 | It slides up the runner and under the doors | A blanket drawn up |
| 3.0 | The wire goes slack and swings. The bell's button is down and stays down | |
| 5.0 to 8.0 | The lamps go out from the lift northward, 8 ticks apart, until only the light under the curtain is left. The curtains on all beds are open; the beds are empty and made | Eight switches, coming nearer |
| 9.0 | The red curtain parts. A small lit room, dark oak, a runner, and **the lift**, its gate open | From below the floor, slow and deep, the breathing again: one man's |

**The last door is the first door.** Room I is room A turned half round, block for block. Who walks through the curtain at z -95 is set, in that step, to the same spot at z 95, turned round, and stands before the real car. No walk back, no loading, nothing shown. Who looks behind sees the dark ward from its beginning. Who prefers to walk back on the runner can; the floor lights stay on.

## 9. Sound and air
- **Background:** one slow breath of a sleeper every 6 seconds (`entity.warden.ambient` is too much of a monster; use `item.elytra.flying` at volume 0.08, pitch 0.5, swelling and fading), from the nearest curtain, everywhere the same. A low tone under it, `ambient.soul_sand_valley.loop` at 0.12. No music, also not for the Shade.
- **The bell's note** is heard once. Nothing else may use `note/bell`.
- **Particles:** dust in lamplight that drifts north, `end_rod` sparks far out, at most 2 a tick. Nothing on the ground near marks.
- **Fog:** violet-black `#120d20`, from 90 to 260, so the doors are clear from the lift. After the end 60 and 200.

## 10. Building notes

| Blocks | About |
|---|---|
| Two ward doors | 7,000 |
| The whole ward, two bays | 14,000 |
| Split ward, crossing, turned ward | 17,000 |
| Desk and last floor | 9,000 |
| Doors' front | 4,000 |
| Undersides, stones, ribs, lights | 14,000 |
| **All** | **65,000**, a quarter of the limit |

**Files.** `Floor19.java` (room, blocks, fight), `Floor19Shapes.java`, `Floor19Mobs.java`, `client/Floor19Art.java`, words. Room x -35..35, y -20..39, z -110..110. `entry()` (0, 0, 102), `heart()` (0, 0, -70), `openVoid()` true, `ownTwist()` true, `fallBelow()` -12, `fallCost()` 0.1, `enemies()` 12.

**Reuse.** `SculptHalls.bed`; the measures of floor 2's ward module and floor 1's bell. If those floors are built, copy their methods into this floor's files; if not, draw from their plans. No call into another floor's class, so nothing breaks when one changes.

- **Falling.** A slow fall from 0 to -12 takes about 2.5 seconds: time to see the ward from below. `safe()` is false on the ribbons, the loose stones and north of z -91, so one is set back on the last whole piece.
- **Weight.** `Floor19.lit(x, z)`, one function over the table of lamps, for hunters (every 5 ticks: give the two effects for 30, or take them away), monsters and the amber line. The lift of 0.6 is only drawn; the body stays on the ground, so paths and blows need nothing new.
- **Drop** is an act of its own, begun in `always` when `lit` changes and the creature is free. More damage: override `hurt`.
- **State.** The step of the moment goes into the state of `hall`; the art works out the rest from `since`. Each lamp is a prop with states lit, out, dead.
- **The running shadows** are one prop, 22 flat bones moved by the art along one table of points. The Shade is added at second 12.5 where they meet. `stage.owe(1)` in `begin`, `paid()` then. The end's shadow is a prop too, so his death can be counted at once.
- **The door.** The opening behind the curtain is 9 x 10, closed with `WALL`; taken out at second 9 of the end, put back in `begin`. In `tick`, once won: a hunter with z under -95 is teleported to (-x, y, -z), yaw + 180, pitch kept. The curtain covers the one tick. The south door has the same curtain, tied open.
- **The copied car.** `SculptProps.car()` is private: copy its 60 lines into `Floor19Shapes`.

**Hard parts**
1. *The ribbon and the sky with shaders,* seen from the lift. Build runner, pieces and doors first and look, before any model.
2. *Fighting on edges.* `swing` knocks back by 0.6. Look whether hunters are pushed off the turned ward too often; if so, widen it by 2 each side.
3. *A flat king.* Rim and amber lines must show him at every angle. He turns to hunters at 8 degrees a tick, so nobody meets the line for longer than a second.
4. *The door step.* Test at a run, with a mount, with two hunters close together.

**Order.** 1 pieces, runner, doors, sky, light: picture. 2 cubicle, lamp, `lean`: picture. 3 weight. 4 Visitor, Feeder. 5 Bearer. 6 desk, bell, board, wire, the moment. 7 Shade. 8 the end and the door. 9 things adrift, sounds. If the night is short, leave out: the far stones, the things of floors 5, 6, 13 and 14, the second way.

**Views:** lift; torn edge from (0, 74); the doors from (0, -57); seconds 3, 9 and 12.5 of the moment; each creature in each attack; the Shade in light, in the dark and from the side; the open curtain; from high in the south-east.

**To check in the batch:** won with a hunter who never leaves the lobby; a fall from each ribbon and stone; a monster knocked over an edge; the door with four hunters; 100 frames a second from the lift.

## 11. Choices made
1. **He rings the bell.** A wire runs from it to him. This explains the bell of floor 1. The other way: no wire, and nobody ever knows.
2. **The board calls 48113,** the hunter's number from floor 1.
3. **Every bed is number 1,** and one shadow lies on all of them.
4. **The runner is never broken.** All the rest may be; no jump is needed.
5. **"Down" is turning north:** one number leans everything toward the doors.
6. **Weight only under lit lamps,** for hunters and monsters, in place of weightlessness everywhere.
7. **Four kinds, 12 monsters, no elite:** Visitor, Feeder, Bearer, Shade. Names are placeholders. Few on purpose: it should be quiet.
8. **The last enemy is the king's shadow,** with three gestures of the knight on floor 20. Floor 11 does the like for the Surgeon, and floor 16 also gathers many into one. If that is too much alike, let the shadows run under the doors and end the fight with group 4 and a third Bearer.
9. **He is not killed;** he goes back to bed.
10. **The lamps go out behind the hunter,** the reverse of floor 2's win.
11. **The last door leads into the lift's own room.** The other way: a walk back of 190 blocks through the dark ward.
12. **Something from every floor drifts past.** 17 and 18 are only "an empty plinth" and "an empty dome", since their plans were not finished.
13. **Floor 20's sky is shown here already.** The other way: keep it black until the king tears the cathedral.
14. **No music and no words** from the System, not even at the bell.

## 12. Mob overhaul (2026-12-25)
Built for 2.76.0 on the shared base. **Compiled, never run**: nothing here has been seen in the game. Where a number below differs from section 6, this one counts. Damage is a share of the creature's usual blow.

**Shared by all four.** Throws go through `Fight.throwBack`, at the usual distance for their size, but no farther than there is ground, and at a third of it on a ribbon. White areas are a third wider, with 60% at the edge and a splash of 25%. Nobody walks straight on all the time: between blows they circle, facing the hunter, over whole ground only and never on a ribbon.

| Creature | New attack | New movement |
|---|---|---|
| Visitor | **Delayed thrust**: the cane is drawn back, starts, stops, and comes 14 ticks after the lie. Amber line of 4.4, 22 ticks. 1.1 and Bleed. Can be parried | After a cane blow that was not parried, or when struck close by, it gives ground 4 blocks and then steps across, also under a lamp. Only one at a time presses the same hunter; the others circle at 4 to 6 and throw flowers |
| Feeder | **Drip**: a tube shot out flat, amber line up to 10, 22 ticks, 0.5. In whoever it stays, for 3 seconds: slowed, 0.15 every 12 ticks, and the Feeder heals 2% each time. A full drip mends one broken bottle. Ends by a parry (a bottle breaks), any hunter's blow on it, or more than 12 blocks between | Kicks off and rolls back 6 blocks when somebody is nearer than 4.5, and leaves a wet spot. Otherwise circles at 8 to 12. Still never more than 12 from its bed |
| Bearer | **Picks up and carries off**: the old Take up now holds (0.8). He turns away from the rest of the party, runs up to 11 blocks, and throws at 2 seconds (0.5, and 0.6 for whoever is hit). Alone, he runs north, as in the story | **Charge** from 5.5 to 12 blocks: shoulder down, amber beam, 24 ticks, 0.9; whoever he hits is picked up. He runs over others with somebody in his arms (1.0). A parry stops either run and leaves him open for 2 seconds |
| The Shade | **From two sides**: his second half stands up across from him, and both cut in the same tick, 0.8 each. Amber half ring in front, white behind. Parry him and the other half tears before it strikes; or step out sideways | **Behind whoever stands back** (more than 8 blocks): falls flat, closes like water, and grows out of the floor 2.8 behind them. Heard at once, amber beam, 22 ticks, 1.2 and Unmoored. Circles between blows |

**Blows brought down,** since the base rose: Set down 2.0 to 1.5, Strap 1.6 to 1.2, Cleave 2.2 to 1.6, Sweep 1.6 to 1.1, Lunge 1.8 to 1.3, Laid down 1.4 to 1.3, Drops 1.2 to 0.8, Step across 1.3 to 1.2.

**Choices.**
1. The Visitor's arm lies; the line on the floor does not. Whoever watches the floor is never cheated.
2. The Drip is no grab: one can walk and fight on it. Any blow of anyone tears it out.
3. Drops lie 2.3 apart instead of 1.75, because each is wider now.
4. The run with somebody never crosses a ribbon or an edge, so it can be short on the turned ward.
5. The throw ends where there is ground; toward a friend it may cross a gap, and lands at the friend's feet.
6. The Shade comes up behind people on the last floor only. At the desk one is out of his reach.
7. The second half cannot be struck: it is there for two seconds.
8. The Shade also does this to a lone hunter who keeps more than 8 blocks off.

**To look at first when playing:** whether hunters in the dark (slow fall) are thrown too far; the tube between Feeder and hunter; whether the held hunter sits in the Bearer's arms while he runs; the Shade's second half.
New pictures for the batch: `visitor-thrust`, `feeder-drip`, `bearer-lowers`, `shade-two-sides`, `shade-behind`.
