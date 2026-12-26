# Floor 7: The Drowned Stables

Beasts, level 132, 120 x 140 x 35 blocks. Planned 2026-12-24. Drawing: `07-drowned-stables.svg` / `.png`. All picks here are Claude's, for the owner to change (section 11).

Places are written (x, z): x grows east, z grows south, (0, 0) is the middle of the floor. y 0 is where hunters' feet are on dry stone. In the water their feet are at y -0.5.

## 1. In one paragraph
The gate opens on black water, quite still, with lamps burning under it. Far off, over a heap of smashed coaches, stand the roof and the two lit lamps of a carriage as big as a house. The hunter steps in. It is only knee-deep. Then a line of pale light slides out from between the stalls and begins to draw a circle round them. When the circle closes, a horse comes up out of water that would not hide a dog. It is long and black and still wears its blinkers, and its mane drifts as if it had never surfaced. From then on the hunter watches the water. They learn that a ring is a clock, that the crest of it can be struck, and that on dry stone these beasts are only horses. In the last hall six lines come at once and circle in silence. Then the chains of the king's carriage rise from the water, link by link, and pull tight. His team was never unharnessed. They have been waiting to take him home.

## 2. Layout
All water is one level, all dry ground is one level. No jump is needed anywhere.

| Mark | Area | Where | Size | Purpose |
|---|---|---|---|---|
| A | Mounting Yard | x -14..14, z 50..68 | 29 x 19, 12 high | Dry, safe. The lift at (0, 62). An arch 15 wide opens north |
| B | South Water | x -57..57, z 42..49 | 115 x 8 | First step into the water. Joins all ways |
| C | The Drive | x -10..10, z -8..41 | 21 x 50, 25 high | The great avenue, with the view |
| D | West and East Aisles | \|x\| 19..25, z -8..41 | 7 x 50, 13 high | Between two rows of stalls |
| E | Stalls | rows at \|x\| 11..18 and 26..33 | 24 stalls, each 6 wide, 7 deep inside | Shelter, cover, things to see |
| F | Cross Passage | x -57..57, z 14..19 | 115 x 6 | Joins everything in the middle |
| G | The Pile | x -10..10, z -6..4 | 21 x 11, 4.5 high | Smashed coaches. Hunters cannot pass, beasts swim under it |
| H | Coach House | x -57..-36, z -8..41 | 22 x 50, 15 high | Wrecks standing in water, as islands |
| I | Wash Yard | x 36..57, z -8..41 | 22 x 50, 15 high | Rows of horse slings over the water; a dry walk along the outer wall |
| J | North Water | x -57..57, z -14..-9 | 115 x 6 | Joins the ways again |
| K | Turning Circle | centre (0, -38), radius 24 | 48 across, dome to 32 | The last fight |
| L | Harness Room | x -57..-29, z -56..-20 | 29 x 37, 10 high | Dry. Six pegs are empty |
| M | Farrier's Shop | x 29..57, z -56..-20 | the same | Dry. The cold forge |
| N | Walled Gate | x -7..7, z -68..-62 | 15 wide, 18 high | The road he came by, bricked up |

**Dry islands**, all at y 0, their edges marked by a brass strip that catches the light:

| Island | Place | Size |
|---|---|---|
| Mounting block | (0, 34) | 9 x 7 |
| Mail coach on its side | (0, 17) | 10 x 4, a cabin wall 2 high along its middle third |
| Fallen loft | (-23.5, 4), against the west side of the West Aisle | 4 x 7; 3 of water stay open |
| The same, east | (23.5, 4) | 4 x 7 |
| Wrecks in the Coach House | (-47, 32), (-44, 5) | 12 x 6, 10 x 6 |
| Wash walk | x 50..57, z -14..49 | 8 wide, the second way |
| Eight dry stalls | second and fifth stall of every row, counted from the south | 6 x 7, open on one side |
| Four mounting stones | (±14, -26), (±17, -46) in the Circle | 5 across |
| The dais | top x -6..6, z -54..-38; foot x -9..9, z -57..-35 | y 1.5 on top, three half steps all round |

- **Main way** (gold, about 140 blocks): lift, mounting block, mail coach, west through the Cross Passage, up the West Aisle, North Water, the arch at z -14, dais. It leaves the lift view on purpose: the Pile shuts the Drive, so the carriage is seen first and reached last.
- **Second way** (grey, about 190): South Water, the dry Wash walk, North Water, Farrier's Shop, and into the Circle by its east door. Nearly all dry. It is the calm way, but a beast that comes out there comes out beside you. The Harness Room has the same doors on the west.
- **Places to rest one's back:** the Yard, the eight dry stalls, the side rooms, the mounting block. **Dry is not safe, it is fair:** nothing can strike up through stone, so whatever comes must walk (section 6).
- **No dead ends:** Coach House and Wash Yard open on three waters each. Both side rooms have two doors, 6 wide.
- **From the lift door.** Near: the arch, a pair of stone horse troughs, the first black water with lamps under it. Middle: the avenue between two storeys of arches, and the Pile. Far, over it: roof, gilt crown and two amber lamps of the carriage in a shaft of pale light. From an eye at y 1.6 the Pile hides it up to about y 6.5; roof, crown and lamps reach from 6.5 to 10.
- **Ceilings:** the Drive has a pointed vault of oak ribs, one each 7 blocks, with hayloft galleries at y 8 (scenery, no stair). Aisles have barrel vaults of tuff at 13. Coach House and Wash Yard have open oak trusses. The Circle has a ribbed dome with an eight-sided lantern at y 32.

### How the water is laid
This is what makes the floor work, and it needs nothing special.
- **Real water, still, one deep, at y -1.** Every cell is a source, laid at the same moment as the rest, so nothing ever flows.
- **Its bed is a bottom half slab in the same block, waterlogged.** Feet stand at -0.5, the surface is at -0.11: **0.39 deep, a hunter's knee.** Three things follow. The game counts less than 0.4 as shallow, so jumping and dodging work as on land. The step from water to stone is half a block, so one simply walks out. And nobody can swim, sink or drown.
- **Under it, y -2:** a full black block. The water is black because its floor is.
- **Every cell on the edge** touches stone or more water, never air. Where a carved thing stands in it, its barrier is waterlogged too, so there are no dry holes.
- **Buckets:** the floor's own class refuses filling and emptying on this floor.

## 3. Drawing
`07-drowned-stables.svg`: plan from above, a long section through the middle at x 0, the five steps of a ripple, and the beasts beside a hunter.

## 4. Materials and light
**The floor's own three: black water, tarred oak, tarnished silver gilt.** Floor 4 is mud and iron, floor 6 copper and tile.

| Part | Blocks |
|---|---|
| Water bed | `polished_blackstone_slab`, `blackstone_slab`, `polished_deepslate_slab` 1 in 6, all waterlogged; `black_concrete` under them |
| Dry ground | `polished_tuff` with `tuff_bricks`; edge row `waxed_weathered_cut_copper`, so an edge is always readable |
| Yard | `polished_deepslate`, a red runner 5 wide that goes down into the water and is lost after 6 blocks |
| Stalls | posts `stripped_dark_oak_log`, partitions `dark_oak_planks` and `spruce_planks`, foot row `polished_blackstone_bricks`; a tide line of `mossy_cobblestone` 1 in 4 at y 0 |
| Walls | `deepslate_bricks`, `cracked_deepslate_bricks`, piers `polished_basalt` |
| Vaults | `tuff_bricks`, ribs `dark_oak_planks` |
| Circle | walls `deepslate_tiles` with 16 niches, dome `tuff_bricks`, ribs `waxed_weathered_cut_copper` |
| Dais | `polished_blackstone`, steps `polished_blackstone_slab`, the runner again on top |
| Walled Gate | arch `polished_basalt`, filled with `calcite` and `diorite`: the hospital's pale kind of stone, newer than all round it |
| Dry straw | `hay_block` on its side, set into the floor of dry stalls |

**Light, each from a thing that would give it**
- **Drowned lamps, the floor's sign.** 46 stall lamps still burn under the water: one every 7 in Drive, aisles and waters, 12 in the Circle. In the bed: `verdant_froglight` at y -2 under a cell of plain water with no slab (feet at -1, half a step down, half a step up). A carved lamp cage lies round it. A beast that swims over one **blots it out**: a second warning.
- **The carriage's two lamps:** amber, 0.9 across, with `light` blocks of 13 beside them. The only warm light in the north half until the win.
- **The lantern in the dome:** `sea_lantern` behind `light_gray_stained_glass`, a pale shaft on the carriage.
- **Stall lamps above water:** 18 `lantern`s on brackets at y 4: Yard, dry stalls, side rooms, four on the wash walk.
- **Unseen `light` blocks** of 9, one each 6 blocks at y 3 over all water, 11 in the Circle, for shaders. Nowhere to walk is under 8.
- **Accent: drowned silver-green, `#bfe6cf`.** Only drowned lamps and ripples have it. Orange (`#ff9a3c`) is only ever danger. No violet but one dry tube.

## 5. Carved models

| Model | Size (blocks) | Count | Moves |
|---|---|---|---|
| **The king's carriage** (below) | 13 long, 5.5 wide, 8.5 high | 1 | Sways, rolls 1.2, door, lamp flames |
| Trace chains, carriage to water | 9 long | 6 lines, 1 model | Hang; lift and tighten; snap |
| The Pile: four coaches crushed into one heap | 21 x 11 x 4.5 | 1 | No |
| Mail coach on its side | 7 x 3 x 3 | 1 | One wheel turns slowly for ever |
| Wrecks: a landau with a split body, a hearse without glass | 10 x 5 x 3.5 | 2 | No |
| Loose wheels, axles, shafts, leaning | 1 to 2.5 | in the hall model | No |
| Horse slings: wide leather belly bands on brass rails, to hold up a horse too ill to stand | 2.4 x 1.5, rail 14 long | 4 rails of 3 | Sway, drip |
| Stall fronts: arch, iron hay rack, half door, brass number | 6 x 5 | in the hall model | No |
| Drowned lamp cages | 0.8 | in the hall model | No |
| Six empty pegs among 24 full ones, in the Harness Room | 8 wide | 1 | No |
| Farrier's anvil, rack of shoes; the shoes at the end of the row are long and split | 6 wide | 1 | No |
| Whip poles with small lamps, in stands (the Stilt hides among them) | 4.2 high | 6 | No |
| Hoof prints on the bed, shown at the win | 60 x 40 | 1 | Fade in |
| The lift's car | as built | 1 | Gate |

About 16 things of their own and at most 9 beasts: under 30 in view, at most 16 moving.

**The king's carriage.** Boat-shaped body hung on four leather straps, black lacquer with silver gilt gone green at the edges. Rear wheels 4.2 high, front 3.2. Four carved herons hold up the roof; on it lies the built crown of `FirstPatient`, one fifth larger, gilt wood. Curtains of `ROYAL`. It faces south, away from the walled gate, as it came in. **Inside there are no seats. There is a bed,** with straps, a drip stand and one violet tube, dry and cut off (size S, the "empty" look of floor 6's section 5a). He was already ill when they brought him. The door is shut until the moment.

## 6. Monsters
Four kinds, 14 in all: six Coachers, four Halters, two Stilts, two Wheelers.

**How they differ from the kennel beasts of floor 4.** Those are shaved, stitched, starved, quick, and run in packs on dry straw. These were cared for: sleek, whole, groomed and harnessed in silver. Nobody hurt them. They were only forgotten. They are long where the others are lean, move without haste, and never make an animal's noise. The sign of all but the Halter is the same: **hair and straps float upward, slowly, as if still under water,** also on dry land. No bars, no charging, no hunting by sound.

**Numbers.** 1.0 at level 132 is about **1,410 health and 17.7 damage** before armour. The heaviest blow here is 2.4 (42), under half of the Surgeon's 95.

### What the water does to a fight
- **To hunters: nothing that feels like mud.** While on this floor they get `water_movement_efficiency` 1, so they move, dodge and jump in it as on land. The game allows no sprint in shallow water. To make up for it, wading is a fifth faster than walking (5.2 blocks a second; a sprint is 5.6).
- **To beasts: it is home.** In water they move a sixth faster, and only there can they go under. On stone they are a sixth slower, cannot dive, and take a tenth more damage. This is the family's twist, *Hunting Ground*, reshaped. Line: **"In the water they are quick. On stone, only horses."**
- **So the hunter chooses the ground.** Open water: room to dodge, but rings. Stone: no rings, but little room, and a Halter can pull you off it.
- **Sound:** steps splash. Under each ring all other noise sinks by half.
- **Nobody asks how.** Hunters wade to the knee where a horse goes under. Their swords find stone. It is never explained.

### The ripple: one language for the whole floor
Every beast that is under the water shows it, always. **A ripple never lies.** The water's own rings, from drips, are small (1.2 across), grey, stand still and never circle.

| Step | What is seen | What is heard | How long |
|---|---|---|---|
| 1. Wake | A pale V with a rounded crest, coming | A finger drawn over wet glass, low, from its place | From where it was, 7 blocks a second |
| 2. Ring | 4.5 from the hunter (2.8 where the water is under 9 wide) it turns and circles them, **leaving its line behind it. The line does not fade: it is the clock** | The same note, rising, going round the head | One lap: 80 ticks the first time on the floor, then 56, for the last group 44 |
| 3. Closed | Head meets tail. The ring flashes once. Inside it the water goes flat | **Everything stops** | 6 ticks |
| 4. Falling in | The ring lets go of the hunter, turns **orange and twice as thick**, and shrinks to 2.2 round where they stood | One deep pull of breath, under water | 20 ticks |
| 5. Up | The beast, in a crown of water | A roar of water, no voice | - |

**Fair**
- The ring follows the hunter in step 2, never in step 4. From its middle to outside is 11 ticks of wading, or one dodge.
- At most two rings round one hunter, on opposite sides, the second 6 out. Two never fall in within 30 ticks of each other. None falls in on a hunter who is tied by a Halter.
- **The crest can be struck.** Any blow of 2% of its health or more, near or far, throws the beast up on its side: **30 ticks open**, the ring gone. The brave answer beats the safe one.
- **On stone** the line is drawn only where there is water. If less than half of the lap would be water, the beast gives up the ring and **comes ashore**: its wake runs to the nearest edge, that stretch of edge glows orange for 20 ticks, and it climbs out and walks.
- A beast that has come up stays up for at least 9 seconds. It dives when its hunter is over 12 away, or once at half health: folding its legs takes 14 ticks, and it can be struck meanwhile. At most three dives each, so no fight drags.

**Readable, also with shaders.** The ripple is not water and not particles. It is a carved band that gives its own light: 0.25 wide, lying 0.09 above the surface, so waves drawn by a shader pack do not swallow it. The crest is 1.2 long and 0.35 high. Drawn solid. Colour, thickness and movement all change at step 4, so it does not rest on colour alone. A ring of dust (`mark`) is drawn with it, as every blow from the floor has. Its sounds are at its real place, so it can be followed by ear, and seen by who hears nothing.

### Coacher (soldier, 1.0; six)
**Look.** A coach horse drawn out long: 2.6 high at the head, 4.6 from nose to tail, body thin as a boat's keel. Black and smooth as a seal. The neck alone is 2 long. Legs end in long split hooves, spread like oars. **Square brass blinkers** cover both sides of its head, gone green; under them pale slits of gills. A silver collar with a small bell without a clapper. Mane and tail rise and drift. From 30 blocks: a long low black line with smoke standing up from it.

**Behaviour.** Comes under water, rings, comes up. Then it fights on its feet, turning to keep its hunter before it, because **with blinkers on it sees only 50 degrees to each side.** At its shoulder it has lost you: it stops, swings its head, and needs 12 ticks to find you again. Blows from there do a quarter more. Right behind it is no place to be.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Surfacing | The ring; orange for 20 ticks | 2.2 round | 1.3 (23), throws up | - | Leave the ring, or strike the crest before | No (from below) |
| Forelegs | Rears, water streams off, collar creaks, 14 ticks; the second hoof 12 after the first | 3.2, 80 degrees | 0.7, then 0.9 | 2.5 s | Parry both, or step to its shoulder | Yes, both |
| Kick | Head drops, weight goes forward, 16 ticks | 3 behind, 70 degrees | 1.2 (21), throws 4 | 5 s | Do not stand there; parry | Yes |

**Numbers.** Health 1.0. Body 1.2 wide, 2.2 high; under water 1.4 wide, 0.5 high. 5 blocks a second on its feet.
**Sounds.** No neigh. Wood under strain, wet leather, breath through water.
**Death.** It kneels as horses do and goes down through the knee-deep water as if there were no floor. The blinkers stay behind, float for 2 seconds, and sink. On stone it turns to black water, which runs to the nearest edge.

### Halter (weak, 0.5; four)
**Look.** **An empty halter, swimming.** Straps and silver buckles stand open in the shape of a horse's head that is not there. Behind it trails a body like a rope of clear glass, 3 long and 0.35 thick, with a thread of silver-green light down its middle. Where the muzzle would be is a ring of pale feelers. Out of the water it stands up to the height of a horse's head, 1.7, and looks. From 30 blocks: a bridle hanging in the air.

**Behaviour.** Makes a thin ripple, never a ring. Looks for a hunter who is busy or on an island. It does little harm. It holds you for the others, so it should die first.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Loop | Draws back, straps open wide, buckles ring, 14 ticks | 5, straight, 1 wide | 0.4 (7), and **ties** | 6 s | Sidestep or parry | Yes |
| Nip | Feelers spread, 12 ticks | 2 | 0.5 (9) | 2 s | Any | Yes |

**Tied:** for up to 3 seconds the hunter cannot go farther than 3 from it, and is drawn half a block a second toward water. They walk, turn, dodge and strike freely inside that. It lets go when it takes 8% of its health, is parried, or a friend strikes it. One Halter at a time may tie a hunter.
**Numbers.** Health 0.5. Body 0.8 by 1.8. 6 blocks a second in water, 3 on stone.
**Sounds.** Small buckles; a wet rope drawn over wood.
**Death.** The light runs out of the body, and the halter drops flat, really empty.

### Stilt (soldier, 0.8; two)
**Look.** A wading beast like a heron that never stopped growing: 4.2 high, of which 3 are two black legs as thin as poles. A narrow body wrapped in a coachman's oilcloth cape that grew on. No head to speak of: a long straight beak like a folded whip, and **hung from it a small coach lamp, lit.** From 30 blocks it is one more whip pole with a lamp, and there are six real ones near.

**Behaviour.** The one thing here that **makes no ripple,** because it never goes under and hardly ever moves a foot. It stays 7 to 11 away, steps over partitions no higher than 2.5, and keeps off stone. How to know it: its lamp has a reflection that does not tremble, and a real pole's lamp does not turn to follow you.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Spill | Lifts the lamp high, it flares, a rising hiss; an orange ring, 22 ticks | 11; 2.5 round, burns 5 s **on the water** | 0.28 each 12 ticks | 7 s | Walk out. No beast swims under burning oil: use it | No |
| Stab | Folds its neck back, the lamp goes dim, 16 ticks | 4.5, straight, 1 wide | 1.2 (21) | 3 s | Sidestep, or parry: the beak stays in the bed for 1.5 s | Yes |

**Numbers.** Health 0.8. Body 1.1 wide, 4.2 high, so its legs can be struck. A stagger breaks its stand: it falls full length and lies for 3 seconds.
**Sounds.** The lamp's glass; a wooden clack.
**Death.** It folds joint by joint, lamp last. The lamp goes on burning under water.

### Wheeler (heavy, 2.5; two)
**Look.** The two horses nearest the coach are called wheelers, and are the strongest. These two were harnessed side by side so long that **they are one beast:** 3 high, 3.4 wide, 5 long, two necks, two blinkered heads, eight legs, under one wide silver collar. Between them, grown in, the snapped pole of a coach, standing 3 forward like a ram. From 30 blocks: two heads that never look the same way.

**Behaviour.** Slow and wide. It likes open water and drives hunters out of it. **The heads do not agree:** after a clean parry, or a Surfacing that hits nobody, each pulls its own way and it stands stuck for 2.5 seconds.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Surfacing | A **double** ring, two crests; orange for 28 ticks | 3.5 round | 2.4 (42), throws up | - | Leave early | No |
| Bow wave | Both heads sink to the water. The water before it is drawn back and hisses, a pale front stands up, 26 ticks | A front 9 wide runs 14 forward at 10 a second, in water only | 1.2 (21), pushes 3 | 9 s | Get on stone, jump it, or stand behind a stall wall | No |
| Pole | The pole swings back to one side, wood groans, 22 ticks | 5, 200 degrees, from the side it went | 1.8 (32) | 5 s | Parry, or go in under the necks | Yes |
| Both heads | One head, then the other, each 14 ticks | 3, 60 degrees | 0.7, then 0.9 | 3 s | Parry both | Yes, both |

**Numbers.** Health 2.5. Body 2.6 wide, 2.8 high. 3.4 blocks a second. Keeps to places at least 5 wide: Drive, Waters, Circle. It rings only in the Drive and the Circle, where its larger ring has room; elsewhere it comes up 8 or more away, with the same orange 28 ticks, and begins with the wave.
**Sounds.** Two breaths, out of step.
**Death.** One head goes down first. The other looks at it, and lays itself over it. Then both sink.

## 7. The fight, minute by minute
14 beasts, worth 14.6 ordinary ones. One hunter: about 5 minutes. At most 6 awake for one hunter, 1 more for each other, up to 9.

**The beasts come to the hunter.** All water is joined, so a group does not hold a place: it sleeps under the water near its number on the drawing and comes when woken, whichever way was taken. The next group wakes only when the one before it is down to one.

| Time | Group | Sleeps at | What wakes it | How the room joins in |
|---|---|---|---|---|
| 0:10 | 1: 1 Coacher | (0, 25) | A hunter in the water, z under 49 | The lesson. One lap of 80 ticks, nothing else awake. The mounting block is near |
| 0:45 | 2: 3 Halters | (-14, 17) | Group 1 down, a hunter north of z 24 | Round the mail coach, where it looks safe |
| 1:20 | 3: 1 Stilt, 1 Coacher | (-22, 0), the Stilt among whip poles at (-22, -5) | A hunter north of z 12 | A narrow aisle, burning oil, small rings. Dry stalls on both sides |
| 2:05 | 4: 1 Wheeler, 1 Halter | (0, -11) | A hunter north of z -8 | The wave runs the length of the North Water. Stone at both doors and at the arch |
| 3:00 | 5: the Team, 4 Coachers and 1 Wheeler; 1 Stilt | (0, -28); the Stilt at (17, -46) | Section 8 | The whole Circle: four stones, the dais, burning water |
| 5:00 | - | - | The last one down | The end, below |

- **By the second way** the groups are the same. The Stilt of group 3 walks over by the North Water and stands at (43, -11).
- **The Team wakes in pairs,** as they are harnessed: two leaders at once; the next two Coachers when a leader is down or after 25 s; the Wheeler when two are down or after 50 s, and the Stilt with it. Until then they stand by the dais with their heads turning after the hunter. A blow wakes the pair it hits.
- **Dais and stones** in the Circle are dry, so rings break there. The dais is no hiding place: its three steps are open all round, and the Team walks up them.
- **Hunters who run ahead** find the Circle still, with the carriage dark in its corner of light, until what follows them is down. Then the moment comes.
- **For a party:** each ring belongs to one hunter, and the others may strike its crest: calling "yours, behind you" is the game here. With three or more, groups 1 to 4 come up on two sides.
- **No stragglers:** a beast awake 40 s without a hunter within 16 goes to the nearest under water. One that has not moved for 3 s although it wants to goes under where it stands and is set on the nearest swim cell.

**The end.** The last beast sinks. Six rings run outward from the dais, slowly, and do not come back. The drowned lamps grow half as bright again, and on the black bed pale **hoof prints** appear: thousands, round and round the hall, all of them starting and ending at the carriage. Its door closes by itself. Its lamps burn on. Lanterns wake along the West Aisle to light the way home.

## 8. The moment: six ripples
**Trigger:** groups 1 to 4 down, and a hunter in the Circle's water or on a stone, north of z -16. Once a visit. The first to come is its middle. Nothing does harm before second 17.

| Second | Seen | Heard |
|---|---|---|
| 0 | Every drip stops. The last small rings run out. The water is a black mirror with the carriage in it | All sound of the hall is gone. One's own steps, very clear |
| 1.5 | From behind the dais a line of light, round its west side, toward the hunter | One thin glass note |
| 2.5 to 6.5 | A second from the east, a third from under the arch **behind** them, then three more. They fall in 7 from the hunter, all the same way round, evenly spaced | Each adds its note. Together almost a chord |
| 7 to 11 | They circle, each drawing a sixth of one ring. Drowned lamps go dark and light again as they pass. If the hunter walks, they walk with them | The chord turns round the head |
| 11 | The six lines meet | **Silence** |
| 11 to 13 | The ring lies there. It does not turn orange. It fades. Nothing comes | Nothing |
| 13 | At the carriage, six chains rise out of the water, link by link, dripping, and pull tight | Iron, ticking faster, then one hard clank |
| 14 | It rocks and rolls forward by 1.2. The lamps flare. **The door swings open: a bed inside** | Wood and leather groan, long |
| 15 | At the ends of the chains the water lifts and runs off five backs. The Team stands in its order, two, two and the pair, manes rising, all heads toward the hunter | Water falling. No voice |
| 17 | The leaders lean in. Their chains snap | Two cracks, and the fight |

If all hunters leave the Circle during it, it waits at second 13 and goes on when one is back.

The violet star on the drawing is at (0, -28), where the six meet.

## 9. Sound and air
- **Under everything:** a large still hall. `ambient.underwater.loop` very low at pitch 0.5, single drips with an echo (`block.pointed_dripstone.drip_water`), a rope creaking. Each 10 to 25 s one sound from far: a chain, a slow wheel, a wet breath. Never a neigh.
- **The ripple:** `block.amethyst_block.resonate` at 0.5, rising to 0.9 round the lap, each 5 ticks at the crest, over `entity.boat.paddle_water` at 0.6. Falling in: `block.conduit.deactivate` at 0.5. Up: `entity.generic.splash` with `entity.dolphin.splash` at 0.5.
- **Coacher and Wheeler:** `entity.horse.step_wood` at 0.6, `item.armor.equip_leather`, `block.wood.hit`; the wave `entity.player.splash.high_speed` at 0.5. **Halter:** `block.chain.step` at 1.6. **Stilt:** `block.lantern.place`, `item.firecharge.use` at 0.8. **Chains:** `block.chain.place` speeding up, `block.anvil.land` at 0.7.
- **No bell:** it belongs to 1 and 19. The collar bells have no clappers.
- **Particles:** at most 70: drips under slings and arches with their small rings, mist a hand high over far water, straw dust in the dome's light.
- **Fog:** `0x070B0B`, from 45 to 210 blocks. The carriage must be read from the lift, 100 blocks off.

## 10. Building notes
**Blocks, about 115,000** of 250,000: bed, water and dry floors 38,000; walls, stalls and piers 41,000; vaults and trusses 26,000; dome 10,000. Room: x -60..60, y -3..32, z -70..70.

**From the base:** `FloorCanvas` for all blocks, `FloorMob`, `mark` for step 4 of the ring, `patch` for burning oil, `swing` for parried blows, `stage.prop` for carriage and chains, `stage.owe` is not needed (all 14 stand from the start). `SculptBodies` for the king's crown, `SculptProps.car`.

**Files:** `Floor07` (room, blocks, fight), `Floor07Water` (cells, swim map, hunters' modifiers, buckets), `Floor07Beast` (going under, ring, coming up: the parent of all but the Stilt), one class for each beast, `Floor07Shapes`, `client/Floor07Art`.

**How swimming creatures find their way.** Not with the game's path search: one-deep water is neither ground nor sea to it.
1. **One rule, `water(x, z)`,** says which cells are water. The canvas lays the floor by it, and the same rule makes the **swim map:** a flat grid of 121 x 141. Under the Pile and wrecks a cell is "under only": pass, never come up. About 7,500 cells.
2. **For each hunter a field of distances** over that grid, spread out from the nearest water cell. Worked out again only when they have moved 2 blocks, at most every 10 ticks. That is one short loop, shared by all beasts.
3. **Under water a beast is moved by hand** from cell to cell down that field, at y -0.5, without gravity and collision, smoothed over 4 ticks. It cannot be stuck, since it only ever stands on a water cell. Two keep 2 apart.
4. **Coming up** needs a cell with free water 1 round it (2 for the Wheeler) and nothing overhead; else the nearest one that has it.
5. **On its feet** it uses the ordinary search with water and shallow edges at no cost, and the same `water_movement_efficiency` as hunters.

**Drawing the ring.** The band is part of the beast's own shape: 36 pieces and a crest, all other bones hidden while it is under. The beast sends its hunter's number, the angle and the step. The client sets the 36 pieces round that hunter, turns off each one that has no water under it, and shows as many as the lap has come. At step 4 the middle stands still. One entity a beast, no extra ones.

**Hard parts**
1. **Hunters' speed in water.** `water_movement_efficiency` 1 and the wading bonus are passing modifiers, set while on the floor and taken off on leaving, dying or quitting. Try with a hunter of high Agility and with Depth Strider: they must not add up.
2. **The first ring must teach.** If two of three people do not step out of it, make the lap longer, not the blow weaker.
3. **Beasts hidden in water 0.39 deep.** Never draw the body while it is under. A thin mane at the crest is enough.
4. **Black water.** With the game's water colour a black bed gives a dark blue. If the pictures look blue, ask the lead for a water colour by floor. The floor does not depend on it.
5. **Ice and fire skills** of hunters: ice must not stay (waterlogged slabs do not freeze; the 46 lamp cells could), fire skills work as anywhere.
6. **Skills that pick their own target** should find a beast under water only within 6 blocks, or the ripple loses its fear.

**Order.** 1 `water(x, z)`, floors, wading: walk it. 2 walls, vaults, light, with and without shaders. 3 swim map and ring with a plain body. 4 Coacher, group 1. 5 Halter, Stilt. 6 Wheeler and wave. 7 carriage, chains, the moment. 8 wrecks, slings, side rooms. 9 the end, sounds.

**Pictures (`views()`):** lift door; first ring at half a lap; ring orange; Coacher rearing; blinkers from the side; Halter tying; Stilt among poles; burning water; bow wave; the six lines; the Team; carriage with door open; from the dome.

**To check in the test batch:** no water flows after an hour; no jump is needed from the lift to each area; a beast sent under water from every tenth cell to every other arrives; every orange step is 20 ticks (28 for the Wheeler); a hunter who stays on one island all the time still wins; 100 frames a second at the arch of the Circle.

## 11. Choices made
1. **The water is knee-deep, for hunters only.** Horses go under in it and nobody says why. The other way: deep channels, which explain it and scare less.
2. **Wading does not slow anyone.** No sprinting in it, but wading is nearly as fast. The water is dangerous for what is in it.
3. **The ring is a clock:** it closes in one lap, then turns orange for a second. Its speed is the easiest dial for difficulty (56 ticks, 44 at the end).
4. **Striking the crest** throws the beast up, open. Skill is paid better than running.
5. **Dry stone is fair, not safe:** beasts walk out onto it, slower and softer. This replaces the plain "Hunting Ground".
6. **Four beasts:** Coacher, Halter, Stilt, Wheeler. Names are placeholders.
7. **Nobody hurt these animals.** They were groomed, harnessed and forgotten. No wounds or blood on this floor.
8. **The king's carriage** has a bed inside, faces in, and its gate is walled up behind it: he was ill when he came, and was not meant to leave.
9. **The straight way is shut by the Pile** and stays shut; the carriage is seen over it from the start.
10. **The Stilt breaks the rule of ripples** on purpose: once the hunter trusts the water, one thing stands above it.
11. **At the moment nothing strikes.** Six lines circle and vanish. The harm comes only after the chains.
12. **Colour:** drowned silver-green, for lamps under water and ripples only.

## 12. Changed after the owner played it (2026-12-25)
The owner: "floor 7 the mobs get stuck undergorund and dont sghow". Found by reading the code, not seen in a game:
- **Stuck in the Pile.** 13 water cells under the middle of the coach wreck had no place to come up within 6 blocks, so a beast there came up inside the wreck. It now looks up to 20 blocks away; all 6,970 water cells have a way up (checked on the map).
- **Under too long.** With no survival hunter near, or none it could reach, a beast stayed under for ever. It now shows itself after 8 seconds of coming (2 seconds with nobody to come for).
- **Diving again.** One dive each, not three.
- **Sleeping unseen.** Groups 2 to 4 also wake by themselves 8 seconds after the group before is beaten.
- **Ripples that vanished.** Ripple and ring were cut off when the small body under water was out of sight; the drawing box is now 7 blocks wider.
- Buckets work here (building everywhere, same day).

## Mob overhaul (2026-12-25)
Built on the shared base of 2.76.0. Compiled only: no test, no picture and no fight has been run. All choices are Claude's, for the owner to change.

- **Coacher.** *Kick* throws 6 blocks (was 4). **Plunge** (new): it sits back, leaps and goes into the water nose first; its crest runs round the hunter, seen and heard all the way, and an orange ring falls in 2.5 blocks behind their back (20 ticks of warning). It may be struck out of it like any ripple. About every 12 to 17 seconds, only with the hunter in water, with room behind them, and while fewer than two other beasts are ringing or going round them. *Movement:* between blows it gives ground and passes sideways round its hunter; with two others already striking it waits its turn.
- **Halter.** **Two loops** (new): when two hunters stand within 8 blocks of each other, a ring lights up under both for 22 ticks. Who steps out, or parries, is not caught. If both are caught they hang on one strap for 4.5 seconds and cannot be more than 3.6 blocks apart; if one, the usual tie. It ends after 8% of its health, or when they are torn 12 apart. No beast rings a tied hunter. Nobody is tied again for 6 seconds. Alone, a hunter never sees this attack. *Movement:* it swims rings round its hunter between attacks, and round both while it holds two.
- **Stilt.** **Rake** (new): it wades to the edge of its own burning oil and draws a leg through it; three gouts fly on toward the hunter (22 ticks of warning) and burn for 3 seconds. Once for each spill. **Stride** (new): with a hunter close by it steps right over them to the far side; the first foot comes down where they stood (18 ticks). *Movement:* it drifts sideways while it waits. No Burn wound: water puts that out, and here everyone stands in water.
- **Wheeler.** **Catch** (new, a grab): the pole sinks into the water for 22 ticks, both horses step in, and who is hit hangs on it for 1.5 seconds and is flung at another hunter, else onto the nearest stone. A parry leaves it standing stuck; a friend's blow frees the hunter. **Run** (new): after 24 ticks of pawing, with both edges of its wave marked, it runs up to 16 blocks through the water, along a wall where there is one, and throws water aside 4.6 to each side; stone is safe from the wave. *Movement:* swings wide between blows.
- **Areas.** The falling ring, the ring at an edge and the burning oil are a third wider, drawn as wide as they hit, with the splash outside. The Wheeler now draws its ring 6 out (was 4.5), because the wider ring would not have fitted inside the old one; the ring in narrow water is 3.3 (was 2.8). A splash alone does not count as a hit, so stepping out of the Wheeler's ring still leaves it stuck.
- **Numbers.** Since the new blows are three times as heavy, the Wheeler's surfacing went from 2.4 to 1.6 and its pole from 1.8 to 1.5.
- **Never in the ground.** Coming up, a beast now takes only a cell where its whole body is free of blocks, also of blocks hunters have placed, and stands on the highest stone under it. Any creature of this floor whose middle is in a wall, a wreck or below the bed for a second is set back in the nearest open cell. Going round behind ends by itself after 3.5 seconds.
- **A mistake put right.** A beast under water counted as a heavy one, and could have kicked at whoever stood behind its ripple without being seen.
