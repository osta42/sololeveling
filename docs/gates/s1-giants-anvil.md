# Gate s1: The Giant's Anvil
Rank S. About 200 x 200 blocks between the pillars, 160 high. Lord: **Brazhal, the Unfinished Smith**. Planned 2026-12-26; nothing built. Drawing: [s1-giants-anvil.svg](s1-giants-anvil.svg) ([picture](s1-giants-anvil.png)). The look is that of `docs/shots/gates/worlds/2-giants-anvil.png`. Everything here is Claude's default, for the owner to change (section 14).

**How to read the numbers.** Places are (x, z) from the middle, or (x, y, z): x grows east, z south, y 0 is where feet stand on the anvil. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level. Power is the share given to `power(...)`: 1.0 is the creature's usual blow.
## 1. In one paragraph
Hunters come in through the gap under a door as high as a tower, and stand on its doorstep, as mice do. Before them is a workshop for giants. Its benches hang in the dark over a lake of fire, its pillars burn from inside, and at the far end is a furnace with a face. In the middle an anvil the size of a square hangs on four chains. Over the anvil a hammer as large as a house is raised to strike, and nobody holds it. It has been about to fall for an age. On the anvil lies the work: a smith of iron, with three fingers on one hand and a gap where his chest should close. The giants went home before the last blow. So he got up, and has worked at himself ever since. Hunters cross the giants' tools to reach him. He fights with a hammer of his own, and then he does what smiths do: he **taps three times to show the striker where to hit**. Overhead, the great hammer moves. In the end it comes down once more, on him, and rings clean. He is finished. Water falls, the fire goes black, and grey daylight comes in.

- **The story, told by things only.** Eight pegs beside the door, seven bare, and under the eighth a pair of clogs as long as boats, never worn: they were made for him. Everything in the hall is unfinished: a sword without an edge, a rule without its last numbers, a file with half its teeth. What moves here is what a forge throws away or lays aside, still busy. **Brazhal is the work, not the maker.** He does not hate the hunters. They stand on the anvil.
- **Not floor 16, the Crown Foundry.** There: a wide floor, ankle-deep rivers of gold, red sand, one hammer that beats every eight seconds and freezes the gold. Here: height and black iron, separate islands over a deep, **a hammer that hangs still and silent until it is called**, and strikes where it is told. No crowns, no gold, no moulds, no casting, no steady beat. Floor 16's monsters are weaker when they go cold; here **iron is soft while it glows**.
## 2. The gate's one rule: strike while it is hot
**Iron that glows is soft.** Any creature here that glows white-orange takes **30% more** from every blow (`flag(0)`, HOT; `hurt` multiplies by 1.3). The colour is the same on all of them, the Lord too, so it is learnt once.
- **When they glow:** for the rest after each heavy attack, and for 8 seconds when a Wheeze has blown on them. A creature heated by a Wheeze also rests a third less between attacks, and its blows leave **Burn**. Its power does not rise.
- **Quenched.** A glowing creature that touches water goes black with a crack: it cannot act for 40 ticks and loses 10% of its health (elites 5%). Once in 10 seconds each. The Trough is full of water, and a hunter's bucket works too. The Lord is not quenched, except as section 8 says.
- **Over the edge.** Nothing has a rail, for them either. A small creature or soldier that falls below y -12 loses 40% of its health and is set back on its place. Elites, 10%. So throwing them off is worth it, and never the whole answer.
## 3. The place
Six pieces of a giant's workshop, joined by a giant's tools. **All six pieces are the same in both arrangements. The bridges, the groups and the side way differ.**

| Mark | Piece | Where | y | What it is |
|---|---|---|---|---|
| A | **The Doorstep** | x -16..16, z 78..100 | 16 | Worn stone. Entry (0, 16, 90). Behind it the door (z 101..103, x -40..40, up to y 92), black gap under it 8 high. Pegs on the door at y 40, clogs at (-11, 95) and (11, 95), 9 long. Safe |
| B | **The Bench** | x -88..-52, z 40..80 | 12 | Oak planks 3 thick on two iron legs. A vice 9 high at (-84, 60), five nails 7 long stuck in the wood, a mug 8 high at (-80, 74), shavings curled as high as a hunter |
| C | **The Scuttle** | x 52..88, z 40..80 | 12 | An iron tray of coals, hung by one chain from a hook at (70, 78). Coals 2 to 5 high round the edge, with gaps 9 wide where bridges land ((52, 54), (52, 72), (70, 40)); clear ground 24 x 26 in the middle |
| D | **The Swage** | x -20..20, z 26..58 | 4 | An iron block with holes to shape things in, on a tree stump. Four holes go through: square 6 x 6 at (-11, 51), round 7 at (11, 50), slot 10 x 3 at (-10, 32), six-sided 6 at (12, 33). Fire is seen below |
| E | **The Bellows** | x -94..-62, z -30..14 | 4 | The top board of a bellows, brass studs, leather folds below. Its handle, an oak beam 26 long, rises at (-90, -8). Its nozzle points at the furnace |
| F | **The Trough** | x 62..94, z -36..16 | 4 | Stone, on piers. A rim 6 wide round black water (x 68..88, z -30..10, surface at y 3, 6 deep). Two iron grates cross it at z -16 and z 0, 5 wide. **The only cold thing in the hall** |
| G | **The Anvil** | x -33..33, z -51..-9 | 0 | The Lord's ground, 67 x 43, brass edge, chequered iron. Horn to the east, x 34..52, from 34 wide to 6. Waist down to y -50 |
| - | Furnace | x -70..70, z -104..-96 | -32..86 | The mouth 62 wide, up to y 36, seven bars; two slanted eyes at y 62..76, brow above. As in the picture |
| - | Pillars | five a side, faces at x ±96, z 76, 40, 4, -32, -68 | -32..76 | 20 wide, brass and iron hoops, a slot of fire 3 wide in each |
| - | Lake | the whole floor | -52 | Drawn. Slow plates of crust on fire |

- **The hammer that never came down.** Head 20 x 20 x 34, black iron with brass ends, one face glowing. It hangs tilted with its middle at (8, 56, -38). The haft, 6 thick, goes 80 blocks up to the north-east and is lost in the smoke. Nothing holds it.
- **The four chains** of the anvil run from brass shackles at (±29, -47) and (±29, -13) to y 106, links 9 long. The shackles are solid, 4 wide and 7 high: **the only cover on the anvil**. **The giant's sword**, one end still white, lies along the north edge, x -31..-10, z -49..-46, 1 high (steps of slabs on both sides).
- **From the doorstep** (eyes at y 17.6). *Near:* the ragged light under the door, a clog, the first marks of a wooden rule. *The fight:* the Swage with fire in its holes; behind it the whole face of the anvil, seen from above, and a dark figure lying on it. *Far, 190 blocks:* the furnace, looking back. *Over all of it:* the hammer. The Swage is kept at y 4 so that the anvil is never hidden.
### Bridges
All 7 wide, laid in blocks, no jump, no rail. Slopes are slabs, never steeper than 1 in 3 (the Ladle: stairs, 2 in 3).

| Name | From, to | Blocks long | In |
|---|---|---|---|
| **Rule** (a wooden rule, burnt marks every 4, no number after 30) | (∓16, 16, 88) to (∓52, 12, 72) | 40 | 1: west; 2: east |
| **File** (steel, teeth of stairs) | Bench (-52, 12, 54) to Swage (-20, 4, 46) | 33 | 1 |
| **Haft** (round oak, flat on top) | Swage (20, 4, 46) to Scuttle (52, 12, 54) | 33 | 1 |
| **East chain** (plates laid on two chains) | Scuttle (70, 12, 40) to Trough (74, 4, 16) | 24 | 1, 2 |
| **West chain** | Bench (-70, 12, 40) to Bellows (-74, 4, 14) | 26 | 1, 2: the side way |
| **Two blades** (swords without an edge) | Trough (62, 4, 8) to Swage (20, 4, 38); Swage (-20, 4, 38) to Bellows (-62, 4, 6) | 52 each | 2 |
| **Plank, east** | Trough (62, 4, -30) to horn (46, 0, -30) | 16 | 1 |
| **Plank, west** | Bellows (-62, 4, -26) to anvil (-33, 0, -26) | 29 | 2 |
| **Ladle** (hold only) | Doorstep (0, 16, 78) to Swage (0, 4, 58) | 20 | hold |
| **Great Blade** (hold only, when the Lord comes) | Swage (0, 4, 26) to anvil (0, 0, -9) | 35 | hold |
### The two arrangements
| | 1, "By the bench" | 2, "By the coals" |
|---|---|---|
| Way | Doorstep, Bench, Swage, Scuttle, Trough, then **along the horn** | Doorstep, Scuttle, Trough, Swage, Bellows, then over the anvil's west edge |
| Areas 1 to 4 | Bench, Swage, Scuttle, Trough | Scuttle, Trough, Swage, Bellows |
| Side way | **the Bellows**, by the west chain from the Bench | **the Bench**, by the west chain from the Bellows |
| Feels like | a long S, the anvil comes nearer from the front | a spiral, past the horn early, round the front, in from the furnace's left |

**The way to the Lord** is the Plank. The canvas builds it. In a purge, `begin` takes its blocks away and the shape `plank` stands on end at the near side, held by a chain. `opened`: the chain slips, the plank falls over in 24 ticks with a clang, and the blocks are laid at tick 24. In a hunt or a hold it lies there from the start. A hunter who builds or leaps across early finds only the still figure: the Lord cannot be hurt or woken before the way is open.
## 4. Materials, light, sky
| Part | Blocks |
|---|---|
| Anvil face; horn | 3 x 3 squares of `polished_basalt` (on end) and `polished_blackstone`; edge `waxed_exposed_cut_copper`; sides `smooth_basalt`, one course of `magma_block` 4 down; waist `polished_blackstone_bricks`, bands `waxed_cut_copper`. **Horn** `polished_blackstone`, every fourth course `waxed_exposed_cut_copper` |
| Pillars; furnace | `smooth_basalt`, `polished_basalt`; hoops `waxed_cut_copper` and `polished_blackstone_bricks` in turn; slot `shroomlight` set 1 deep. **Furnace** `smooth_basalt`, `polished_blackstone_bricks`; rim and every twelfth course `waxed_exposed_cut_copper`; bars `polished_basalt`; the fire is drawn |
| Bench, haft, handle; bellows | `stripped_dark_oak_log`, `dark_oak_planks`, `spruce_planks` for the rule. **Bellows** board `dark_oak_planks`, studs `waxed_copper_block`, folds `brown_terracotta` and `brown_wool` |
| Scuttle; swage | tray `polished_blackstone_bricks`; coals `coal_block`, `blackstone`, a few `magma_block` out of the way. **Swage** `iron_block` only at the holes' rims; else `polished_deepslate`, `deepslate_tiles`; stump `stripped_dark_oak_log` |
| Trough | `tuff_bricks`, `polished_tuff`, `mossy_stone_bricks` at the water line, water in `water` over `deepslate_tiles`; grates `iron_trapdoor` (closed). **Door, step** `dark_oak_planks`, `polished_blackstone`; step `polished_andesite`, hollowed by feet |

**Accent: ember orange, `#ff8a2a`.** Floor 16's gold is yellow and lies on its ground; this comes from below and from the walls. The Trough alone is blue-grey, `#7f9fb4`. **Warnings are pale blue-white, `#d8f0ff`,** rings and lanes: the colour of quenching. Orange would be lost. (The base's own ring for a kick stays orange.) **Light of blocks:** slots 15, magma 3. Unseen light 11 at y+4 every 7 blocks over all walkable ground, 13 round the Trough. It never changes, so nothing is relit, except at the end (section 11).
**`light()`:** red 0.34 + 0.90 lit, green 0.24 + 0.72 lit, blue 0.22 + 0.52 lit. **`fog()`** `#2a0f07`, near 70, far 260: the pillars' feet and tops melt into it, the furnace does not. **Sky:** `dome(0xff6a1c, 0x8a2c0c, 0x2a0f07, 0x140806, 0x060304)`; no sun, no stars; two `bank`s of smoke, -4 to 16 degrees `#401508` at 60% drifting 0.4 a second, and 20 to 42 degrees `#120706` at 80% drifting the other way. **Red gate:** fog `#30080a`, the lake starts at y -30, slots of fire are drawn over in red.
## 5. Carved models
| Shape | Size, blocks | In view | Moves | Boxes |
|---|---|---|---|---|
| `hall`: furnace fire, bars' glow, far pillars, pillar feet and tops, vice, nails, mug, clogs, pegs, coals' faces, brass studs, the unfinished sword, glowing cracks | whole place | 1 | Fire, cracks | 5,200 |
| `lake`: 26 x 26 plates of 8 blocks, each with a black twin on its back | 208 across | 1 | Drifts, rises, turns black | 1,400 |
| `hammer`: head, haft, face, brass | 20 x 34, haft 80 | 1 | All | 420 |
| `chain`, four of the anvil, 12 links each | 110 long | 4 | Sway; two part | 4 x 150 |
| `shadow`: a square of dark, edge of light | 20 x 20 | 1 | Follows, sharpens | 24 |
| `plank`, `blade` | 16 or 29; 35 | 1 | Falls over | 60, 90 |
| `horn`: the horn once more, for its fall | 18 x 34 x 9 | 1 | Breaks off, sinks | 160 |
| `lump` in his hand, `coldnail` (hold), `little` (hidden thing) | 1.2; 6; 0.8 | 1 each | - | 30, 60, 40 |
| `work` (him lying), `whole` (him finished) | 12 | 1 | See 8 and 11 | 330, 380 |
| `water`: a sheet of falling water | 60 x 90 | 1 | Falls | 120 |
| Creatures: Clinker 90, Nipper 110, Riveter 150, Wheeze 160, Chainhand 320, Striker 380, Brazhal 520 | - | up to 9 | All | 1,730 |

About 14 things and 9 creatures at once, 13 moving; about 11,500 boxes (limit 24,000). `reach`: hammer 140, lake 200, chain 120, water 120, horn 40, plank 40, blade 50. Shapes that Brazhal is made of are drawn at scale 2.1.
## 6. Creatures
Four kinds and two elites: what a forge throws away or lays aside. None has a face. **30 for one hunter.** All extend one parent, `GateS1Thing extends FloorMob`: HOT, quenching, the fall, and the limit on who is awake (section 12). They circle, take turns, and never step back over an edge: a step that has no floor 2 ahead is not taken.
### Clinker, weak: health 0.5, speed 0.30; ten. Job: burst
**Look.** A louse of coal: black glass facets in seven plates, 1.1 long, 0.8 high, fourteen wire legs, a coal light between the plates. Rolled up, a ball. From 30 blocks: black pebbles that roll by themselves. Hitbox 1.0 x 0.8. Asleep they are coals among coals. **Does.** Runs round to where the hunter is not looking, by twos at most. Rolled up it follows slopes.

| Attack | Warning, ticks | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Nip | Rears up, ticking, 12 | 2.0, 80° | 0.5 | 40 | Step back or parry: it rolls onto its back, 40 ticks | Yes | - |
| **Flare** | Rolls up beside you, plates open, the light goes from red to white, hiss, 24; ring | ring 2.4 | 1.0, throws 5 | it is dead | Leave, or **strike it off**: any blow sends it 6 away, and it bursts there. It hurts its own (15% of their health) and heats nobody | No | Burn |

Flare only below half its health, or when a Wheeze has heated it. **Dies** without bursting if killed before: the light goes out, it falls into seven plates. 20 ticks. **Sounds** `block.coral_block.step` high, `entity.creeper.primed` 1.4.
### Nipper, soldier: health 1.0, speed 0.27; seven. Job: grab
**Look.** A pair of giant's tongs that walks on its two handles, jaws up, 2.7 high, red scale on black. The rivet of the joint is its only "eye". From 30 blocks: a crooked letter A that strides. Hitbox 1.1 x 2.6. Asleep it lies closed on the ground, a tool. **Does.** Circles at 5, shuts its jaws twice (click, click) before it comes.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Snap | Jaws open wide, 14 | 3.0, 70° | 0.7 | 35 | Parry: jaws ring, 40 ticks open and glowing | Yes | - |
| **Carry** | Bends low, jaws flat, two lines on the floor, 18; does not turn for the last 4 | lunge of 6 | 0.5; holds 30 ticks; thrown 6 for 0.6 | 160 | Sidestep or parry. While held it **runs to the nearest Clinker or Striker** and lets go there. A friend's blow opens it | Yes | - |
| Vault | Sinks on its handles, ring, 20 | leap to 9, ring 1.8 | 0.9 | 140 | Leave the ring | No | Dent |

It never throws a hunter off an edge: the aim of `Holds.toss` is kept to ground with 3 blocks of floor behind it. **Dies** by its rivet falling out: two halves clatter apart. 24 ticks. **Sounds** `block.iron_trapdoor.close` 1.6, `item.shears.snip` 0.5.
### Riveter, soldier: health 1.0, speed 0.24; six. Job: shoot
**Look.** A squat pot of glowing rivets on three legs, 2.0 high, with one long iron arm bent over it that ends in a thumb and a spring. From 30 blocks: a kettle that flicks. Hitbox 1.2 x 1.9. **Does.** Keeps 10 to 16 away with a clear line, on the far side of a hole or the water if it can. Changes its place after every volley. Closer than 5 it backs off 4 once, then stands: catch it there.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Rivet | Thumb draws back, spring creaks, thin line, 16 | 20, straight, 1.1 a tick | 0.7 | 45 | Step aside, or parry: it flies back and heats the Riveter (it glows, 60 ticks) | Yes | - |
| **Seam** | Stamps three times; three lanes, 8° apart, 24 | 18 | 0.5 each | 150 | Stand between two lanes | Yes | - |

A rivet that hits the floor **sticks there for 5 seconds, glowing** (a prop, 12 at most). A Clinker that runs over one eats it and is heated. A hunter who strikes one flicks it at whatever is ahead, 12 blocks, 40% of a Clinker's health. **Dies:** the pot tips over, rivets roll out and go dark. 24 ticks.
### Wheeze, soldier: health 1.5, speed 0.20; four. Job: cast, for the others
**Look.** A hand bellows of cracked leather as high as a hunter, walking on its two boards like a clam on its lips; a brass nozzle for a snout. It swells and sinks. From 30 blocks: a leather lung. Hitbox 1.5 x 2.2. **Does.** Stays 5 behind the others, 9 to 14 from the hunter. **Kill it first.** Any blow makes it lose its breath: what it was doing ends.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| **Stoke** | Swells to 1.4 of its size, thread of sparks to an ally, 30 | an ally within 14 | heats it for 8 s | 180 | Hit the Wheeze before it is full; or use it: the ally is soft now | - | - |
| Gust | Turns its nozzle, sucks in air, lane 3 wide, 22 | 12 | 0.4, throws 7 along the lane | 140 | Leave the lane, or stand with something at your back. It aims **along** an edge or toward the middle, not over an edge, unless the hunter stands within 3 of one | No | - |

**Dies** with one long breath out: small creatures within 5 are thrown 4 back. 40 ticks.
### The Striker, elite: health 6, speed 0.22, bar grey; two. Jobs: guard, charge
**Look.** The second man at the anvil, begun and given up. A thick iron figure 4.4 high with **no head**, only a flat neck where the hammer hit. One arm ends in a sledge as long as he is, the other in a square iron plate, never cut to a shield, 2.2 x 2.6. Hot seams at every joint. From 30 blocks: a headless man behind a door. Hitbox 1.8 x 4.2. **Does.** Walks between hunters and his Wheeze or Riveters. From the front he takes 30% of a blow (80° to each side) while the plate is up; from behind or while he glows, all of it. The plate drops after it has stopped 15% of his health, and comes up again 10 seconds later.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Plate | Leans into it, 14 | 3.6, 90° | 0.6, throws 5 | 40 | Parry, or go round him | Yes | - |
| **Sledge** | Lifts it over his missing head, ring, 26 | ring 3.0, 4 ahead | 1.5 | 60, **glows**; the sledge is stuck for 45 | Leave the ring, strike | No | Dent |
| **Run-up** | Scrapes plate on iron, lane 4 wide, 24 | 22 | 1.3, throws on 7 | 200 | Step aside. He stops 2 before an edge; into a shackle, vice or coal: stunned 50, glows | Yes | - |
| Answer | Somebody parried him: he turns the sledge's butt, 16 | 3.4, 200° | 0.7 | 50 | Second parry: plate down at once | Yes | - |

**Dies** on his knees, plate held out, and goes cold like that. The figure stands until the gate ends. 50 ticks. **Sounds** `block.anvil.land` 0.5, `entity.iron_golem.step` 0.6.
### The Chainhand, elite: health 7, speed 0.30, bar orange; one. Jobs: leap, flank, grab
**Look.** Nothing but the chain that lifts things, knotted into a long-armed shape 3.6 high: links for limbs, a pulley wheel for shoulders, a great hook for one hand and three small ones for the other. It hangs more than it stands. From 30 blocks: an ape made of chain. Hitbox 1.6 x 3.4. **Does.** Hangs asleep from the big chain of the piece it is on, 10 up, and looks like slack chain. It climbs what hangs there (a fixed post on each piece), goes 8 to 12 up, and comes down on somebody. At most every 14 seconds, up for 4 seconds at most. A shot brings it down glowing.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Lash | The arm goes back, links rattle out, 16 | 6.0, 120° | 0.8 | 40 | Parry, or step inside 2.5 | Yes | Bleed |
| **Hook** | Swings the hook three turns, lane 1.6 wide, 24 | 14 | 0.5; pulls to 2, holds 24, thrown 7 for 0.7 | 180 | Leave the lane; parry, and **it** is pulled to you, on its face, 50, glows | Yes | - |
| **Let go** | From above: chain runs out, ring, 28 | ring 3.0 | 1.4 | 50, **glows** | Leave the ring | No | Dent |

**Dies** link by link from the hands inward; the pulley rolls away and over the edge. 60 ticks. **Sounds** `block.chain.break` 0.6, `block.chain.place` 1.4, eight in quick run.
### How they work together
**Wheeze and all:** heated creatures are quicker and softer. Hunters choose: stop the breath, or let it come and strike hard. **Riveter and Clinker:** rivets left lying become hot Clinkers. Clear the floor, or lead them away from it. **Nipper and Clinker:** Carry brings the hunter to the Clinkers. A Clinker about to Flare is worth being near for nobody, so the Nipper drops its prey and runs too: 12 ticks for the hunter to follow. **Striker and Riveter:** he covers them, they make you stand still for him. Get him to run into something. **At most half go for one hunter** (`Threat`); at most two of a kind in an attack at once.
## 7. The fight
### Groups
Counts for one hunter. In a party Clinkers, Nippers and Riveters go through `stage.count(n)`; Wheezes do not. Strikers and Chainhands through `stage.elites(1)`. At most `stage.most()` are awake together; the rest of a group sleep on and come one by one as places fall free.

| Area | Arrangement 1 | Places | Arrangement 2 | Places |
|---|---|---|---|---|
| 1 | Bench: 3 Clinkers, 2 Nippers | shavings (-60, 66), (-64, 60), (-70, 72); flat by the vice (-78, 56), (-74, 50) | Scuttle: 5 Clinkers, 1 Riveter | among coals (62, 66), (66, 74), (78, 72), (80, 56), (60, 50); (82, 48) |
| 2 | Swage: 2 Riveters, 2 Nippers, 2 Clinkers, 1 Wheeze | (12, 42), (4, 32); (-4, 50), (0, 38); (-16, 40), (14, 56); (16, 28) | Trough: 1 Chainhand, 2 Nippers, 1 Wheeze, 1 Riveter, 1 Clinker | over (78, 13); (65, 4), (91, 2); (91, -20); (78, -33); (65, -8) |
| 3 | Scuttle: 1 Chainhand, 5 Clinkers, 1 Riveter | on the tray's chain (70, 78); coals as at right; (82, 48) | Swage: 1 Striker, 2 Riveters, 1 Wheeze, 2 Clinkers, 1 Nipper | (0, 42); (-15, 27), (15, 40); (-16, 42); (3, 55), (16, 56); (2, 29) |
| 4 | Trough: 1 Striker, 2 Riveters, 2 Nippers, 2 Wheezes | grate (78, -16); (91, -10), (91, -30); (65, 4), (65, -10); (78, -33), (91, 12) | Bellows: 3 Nippers, 2 Riveters, 2 Wheezes | (-70, 2), (-80, 4), (-76, -10); (-88, -24), (-68, -26); (-90, 6), (-82, -26) |
| Side, group 9 | Bellows: 1 Striker, 1 Wheeze, 1 Nipper, 1 Riveter | (-78, -10); (-88, -20); (-70, 0); (-68, -24) | Bench: 1 Striker, 3 Clinkers | (-76, 60); (-62, 66), (-66, 50), (-82, 70) |

**In both: 10 Clinkers, 7 Nippers, 6 Riveters, 4 Wheezes, 2 Strikers, 1 Chainhand.** A group wakes when a hunter is within 14 of one of them on the same piece, or strikes one. If nothing is awake for 25 seconds and a hunter is past the Doorstep, the nearest group of the way wakes and comes. Group 9 never does.

**The side way takes something from him.** It is not needed: `areas()` is 4, and group 9 does not count for the way. When group 9 is down, the thing there can be used (right click or a blow):
- **Bellows (1): the valve.** The board drops with a sigh; the furnace burns lower. All fight long his Breath is 11 long, not 16, and the cracks (Struck Iron) burn once, not twice.
- **Bench (2): the vice.** Its jaw opens and lets go a chain that runs up to the hammer. All fight long the great hammer falls 14 ticks later than usual, and the chain rings while it does.
### Purge, about 20 minutes for one hunter
**0:00** Doorstep: nothing moves but the fire; one tap, far off, is his, then none. **0:30** area 1: open ground, one new thing at a time; tongs get up from among the tools (2: coals unroll). **2:15** area 2: holes in the floor and rivets (2: water; burning goes out, hot ones crack). **4:45** area 3: the Chainhand comes down its chain (2: the Striker with his Wheeze, the whole lesson of heat). **7:30** area 4: the Striker by the water (2: a crowd of tongs in the gale of two Wheezes). The side way takes 2 to 3 minutes, at any time.
**10:30** the last one falls and the far hammer **creaks**, the first sound it has made; the Plank comes down. **11:00 to 19:00** the Lord. **19:00** the ending.
### Hunt
He is loose from the start; `ambushes()` is false, since he finds hunters himself. The Plank lies. 14 creatures: from the table above areas 1 to 4 keep their first three each, elites included, and group 9 its Striker and one more. They need not be killed.
- **The Long Stride** brings him from piece to piece: he looks at a hunter from the anvil's edge for 60 ticks (his eyes flare, a tap), crouches 24, leaps 40 high, lands after 30 on a marked ring of 3.6 for 1.4. He lands only on his own places: Bench (-62, 50), (-66, 68); Swage (0, 42); Scuttle (68, 54), (74, 66); Bellows (-76, -2), (-74, -20); Trough (78, -8); the nearest to the hunter, 6 away at least if there is one. On the Doorstep he never lands; whoever stays there past 20 seconds gets Slag, in phase 1 too.
- **In the Trough he stands in the water** and is quenched: he cannot walk out for 6 seconds, glows for none of his attacks, and cannot use Breath for 30. Lure him there.
- **Phase 1** he hunts so, 50 seconds on a piece at most, then rests 8 on the anvil's edge. **From phase 2** he goes back to the anvil and stays: he wants the hammer. Hunters come to him. Whoever stays away gets Slag every 5 seconds, 90 blocks far.
### Hold
**What is held: the Cold Nail,** at `anchor` (0, 4, 42) in both arrangements: a horseshoe nail 6 high, straight, silver, cool to look at. It is the one thing in the hall that was ever finished, and they want it back in the fire. The Ladle is laid in `begin`, so hunters are there in 8 seconds. **Six waves (seven in a red gate).** They come over the bridges of the arrangement, so 1 is attacked from its two flanks (Bench end of the File, Scuttle end of the Haft) and 2 from the two northern corners (far ends of the blades): start places are 6 beyond the bridge's far end.

| Wave | One hunter | Asks |
|---|---|---|
| 1 | 4 Clinkers, 1 Nipper | Which bridges |
| 2 | 2 Nippers, 2 Riveters | Go out to the Riveters or let them come |
| 3 | 5 Clinkers, 1 Wheeze | Hot Clinkers run for the nail: knock them off |
| 4 | 1 Chainhand, 2 Nippers | It lets go over the nail |
| 5 | 3 Riveters, 2 Wheezes, 2 Clinkers | Both bridges at once |
| 6 | 1 Striker, 2 Nippers, 1 Wheeze, 1 Riveter | A Striker crosses in 14 seconds: meet him on the bridge |

A red gate's seventh wave is the guest (section 10) and 3 Clinkers. **Then the Lord comes for it.** `lord(stage)`: he lands beside the nail (ring of 4, 40 ticks), pulls it out of the block, and leaps back to the anvil with it in his fist. The Great Blade, which has hung over the gap all the time on two chains, comes down with its point on the anvil: that is the way after him. He sets the nail in the anvil's north-east corner, and the fight is the usual one. The System's anchor cannot be drained after that, as nothing goes there any more.
## 8. The Lord: Brazhal, the Unfinished Smith
- **Look, as in the picture.** 10 high to the crown, 12 with the horns, 8 across the shoulders. Legs like pillars, iron boots, brass knees. A leather apron in five strips under a brass belt. Chest a box of black iron with a **furnace behind seven bars** set in brass; its fire is the brightest thing in the hall. Two pipes on his back that smoke. Shoulder plates with three iron thorns each. Head small and low: hot eyes, a brass plate for a beard with fire behind it, long bone horns that go out and up. On his forearms three gaps each, still molten, where they should have been closed. **The left hand has three fingers.** In the right a hammer as long as he is, its face white. From 40 blocks: horns, a burning box, a white square on a stick. **Known by sound:** iron steps far apart, breath like a bellows. He never speaks.
- **Numbers.** `GateLord.lord(Rank.S, 1.6, 0.27)`: 60 ordinary monsters' health; phases end at two thirds and one third. Hitbox 3.8 x 10. Weight: throws 7. Turns 5° a tick, 2° during a warning, not at all in its last 5 ticks.
- **He rises** (purge). Until then the shape `work` lies on its back at (0, 0, -32), dark, the hammer in his hand. With the way open and a hunter within 24 of the heart: the fire in the box lights, bar by bar (30 ticks); the left hand comes up, opens and shuts its three fingers (30); he sits up, looks at the hammer overhead, gets up (40). `waking()` 100.
### Phases
| | Phase 1: hand work | Phase 2: he calls the striker | Phase 3: the last heat |
|---|---|---|---|
| Health | 100 to 67% | 67 to 34% | below 34% |
| Attacks | 1 to 5 | and 6, 7, 8 | and 9, 10; 3 and 5 rarer |
| The place | Still. The hammer hangs | Hammer hangs 14 lower, turns to look where he taps. Cracks burn. Dents stay | Lake rises, horn breaks, chains part |
| New question | Where is his opening | **Can you make him stand under it** | Read two things at once on less ground |

- **Turn to phase 2,** 50 ticks: he looks up, strikes the anvil once. For the first time the hammer stirs: dust of ages falls from it, a groan of iron, it drops from y 56 to 42 and stops dead. All hunters within 8 are thrown out, no damage.
- **Turn to phase 3,** 100 ticks: he tears the brass off his chest and throws it into the fire. From now on **he glows always** (30% more from every blow) and rests a quarter less. The two northern chains part, one at tick 40, one at 60; at 60 the horn's joint lights up pale; at 120 its blocks go and the shape `horn` sinks. The lake comes up from -52 to -8 in 30 seconds and covers all legs, stumps and piers: what is left of the hall are islands in fire. Whoever fell on the horn is set back on the face for the usual tenth.
### Attacks
Reach from his middle. "Glows" is his opening.

| No. | Attack | Warning | Reach | Power | Opening | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|---|
| 1 | **Fuller** (level sweep) | Hammer far back to his right, hips turn, 22 | 8.5, 200° | 1.0 | 24; parried: 45, glows | Parry, or be beside his left leg, inside 3 | Yes | - |
| 2 | **Upset** (over the head) | Both hands, up on his toes, ring, 28 | ring 4.0, 7 ahead | 1.5 | **50, glows:** the hammer's face sticks to the anvil, he pulls | Leave the ring, strike his arms and chest | No | Dent |
| 3 | **Three Fingers** (grab) | Left hand opens, lane 3 wide, 20 | 7.5, 50° | 0.6; holds 36 before the open furnace, two of 0.15; thrown 8 for 0.8 | **chest open and glowing all the while;** missed: 30 | Sidestep, or parry: hand flies open, 40. A friend's blow frees the one held | Yes | Burn |
| 4 | **Drawing Out** (three blows walking) | Three small nods, 24; the blows fall at 24, 50 and 63 | 7, 70°, 2 steps forward each | 0.6, 0.6, 0.8 | 30; third parried: 50, glows | Parry in time, or go round. **Its time, long, long, short, is that of the taps** | Yes | - |
| 5 | **Breath** | Chest bars open, all fire in the hall leans to him, 26 | 16 long, 50° wide, for 30 ticks, turning 25° toward the hunter | 0.35 each 10 ticks | **55, glows,** chest open and empty | Run round him against his turn, or stand behind a shackle | No | Burn |
| 6 | **The Call** | Section below | square 20 | 1.6; ring 0.5 | 60 or **110** | Below | taps, yes | Dent |
| 7 | **Slag** (three lumps) | Tears lumps from his own arm, 26; then rings | to 90; rings 2.6 | 0.8 each | 24 | To whoever stands farthest or highest. Leave the ring; a direct hit can be parried | Direct hit | Burn |
| 8 | **Struck Iron** (the cracks) | Hammer flat on the face, all nine cracks go from orange to white, 28 | 1.2 to each side of a crack | 0.8; again after 20 ticks | 40 | Stand on a dark square. The cracks never move: learn them | No | Burn |
| 9 | **The Striker's Row** | He points along the anvil. Three shadows, 34, then every 24 ticks a blow, from his side to the other | squares of 20 at x -22, 0, 22, z -30 | 1.4 each | 50, glows | Strips of 11 along the north and south edges are free; or go into the first square once it has been struck | No | Dent |
| 10 | **Heave** | He drives his hammer into the anvil and takes a chain in both hands, 32; arrows of dust on the floor | whole face | none: all slide 9 toward that chain's side in 40 ticks | 50, glows: he holds the chain, back turned | Stand on the far side first; run against it (a sprint wins). Then he is the nearest thing | No | - |

**The nine cracks** (fixed, drawn in `hall`, their glow by its state) begin at (x, z): (-27, -38), (-21, -20), (-14, -33), (-8, -14), (-1, -45), (6, -24), (12, -38), (14, -13), (22, -31). Each runs 10 east in five zigzags of up to 2 to a side, as in the picture. No two come within 3 of each other. The shackles, with 3 round them, are free of them.
### The Call: three taps
In a smithy the smith taps where he wants it, and the striker hits there. **Where he taps, the great hammer falls.**

| Tick | He | Overhead |
|---|---|---|
| 0 | Chooses a hunter, walks up to within 6 | The hammer turns on its haft and hangs over **that hunter**; the shadow lies on them, wide and soft, and follows |
| 30 | **Tap one**, at their feet: 5 ahead of him, ring 1.6, power 0.6, can be parried | A groan. Down 6. Shadow smaller, harder |
| 58 | **Tap two**, the same | Down 6 |
| 72 | **Tap three** (long, long, short) | **It stops following. Here it will fall.** Shadow sharp, edge pale blue, exactly 20 x 20 |
| 72 to 112 | Walks out of the square, 13 away, and turns to look | 40 ticks (54 with the vice, section 7). Hangs, then comes |
| 112 | - | **The blow.** 1.6 in the square, full everywhere in it. Then a ring over the iron, 0.6 blocks a tick, 18 out from the square's edge, 0.8 high, 0.5: jump it, or be behind a shackle, or farther off |
| 112 to 172 | Goes to it, sets his shoulder under it and lifts, **back turned, glowing** | Goes up again. Where it lay is a dent, orange for 8 seconds, then black: 20 x 20, 60 at most kept on the face |

The square's middle is kept to x -22..22, z -40..-20, so there is always a way out, 10 blocks or fewer; his taps bring him there too.

**Make him be there.** The hammer does not know him from other iron. **Parry the third tap.** His hammer jumps out of his hand; he bends for it, 50 ticks. The great one comes down on him. **Stagger him** (posture) between tap three and the blow: the same. **In a party:** the hunter he taps for walks back round him, so that his third tap is struck where the others hold him. A tap never roots anybody: whoever is struck can still walk out.
**Under it he loses 5% of his full health** (`stage.hurt`; at most three times in a phase, so six in a fight; never past the phase's end), is driven to his knees, **glows for 110 ticks and does nothing**. The sound is wrong: a crack, not a ring. He is struck cold, in the wrong place. Each time a dent stays on him (`flag` 3 to 5).
### Which attack when
First of phase 1: 1, 4, 2, so that each is seen once. First of phase 2: The Call, at once. First of phase 3: The Striker's Row, then Heave. Hunter within 9: 1 (3 parts), 4 (3), 2 (3), 3 (2), 8 (2). Within 9 to 18: 5 (2), 2 with a step (2), 8 (2), 6. Beyond, or more than 5 above him: 7, always. 6: every 26 seconds in phase 2, every 34 in phase 3. 9: every 30, never within 12 of a Call. 10: every 28; he follows it with 2 toward the low side. 5: every 16. 3: every 18, only if `Holds.can`.
Two in a row of 1, 4 or 8 at most. Rest between attacks 26 ticks, 22, 18 by phase. Between them he walks round the middle, not at the hunter, and never nearer than 5 to an edge. **Party:** three hunters or more: Slag has a lump for each, up to 5. Three Fingers aims to throw at a friend. **Alone it always works:** no attack needs a second hunter, and the hold ends by itself.
### His end
At 0 he does not fall. The hammer slips from him. `dying()` 100: he goes to the nearest place within x -22..22, z -41..-27, on his knees at tick 60, bows his head, lays his left hand flat on the anvil. His fire burns low. Place and turn are kept in `stage.memory` for the ending.
## 9. Twists
- **Darkness:** the base's. Warnings, the shadow's edge and glowing iron are drawn full bright. **No natural healing:** nothing more; the Trough's water puts out Burn, as always.
- **Double elites:** `elites(1)` is 2: the second Striker stands 6 east of the first; the second Chainhand hangs at the piece's other end and comes only when the first is at half health.
- **Time limit** (21 minutes): the lake shows it, rising from -52 to -14 as they run out (only the drawing). **Burst on death:** the base's blast; creatures of ours within 3 are heated by it for 8 seconds.
## 10. The red gate
A rank S Lord has his three phases already, so a red gate changes how they begin. **The striker is awake:** The Call comes already in phase 1, every 40 seconds. The lake starts at y -30. Eyes and slots are red.
**Guest in the side way** (last wave of a hold): Ferrous Wroughtnaut, `mowziesmobs:ferrous_wroughtnaut`, in place of group 9's Striker, at (-78, 4, -10) or (-76, 12, 60). He stands among the giants' things as one more piece of ironwork. **If the mod is missing, or the check below fails:** a Striker of ours with health 12 and scale 1.3, named by `gates1.guest`, "The First Striker", whose Run-up comes twice.
**In a hunt** the guest stays asleep in the side way. In all clears he is outside what must be done, but for wave 7.
## 11. The ending: finished, and quenched
`endingTicks()` 400. Nobody can be hurt. All sound of fire stops at 0.

| Tick | Seen | Heard |
|---|---|---|
| 0 | `work` in its second pose stands where he knelt: head down, left hand flat. All warnings and dents' glow go out. If hunters stand within 11, they are moved gently out (0.2 a tick) | Nothing. For the first time the fire is silent |
| 30 | With one knuckle **he taps the anvil himself. Once** | A small, clear tap |
| 50 to 90 | Overhead the hammer comes round. For the first time it hangs **straight** | A long groan, going up instead of down |
| 104 | **It comes down on him** | One great clean note, `block.bell.use` 0.5 and `block.anvil.land` 0.8 and `block.amethyst_block.resonate` 0.5 together. It rings for eight seconds. Every blow before was cracked: this is what it should have been |
| 104 to 130 | White light from under it, a ring of sparks to the edge of the anvil and over it | The note |
| 150 to 190 | It lifts and swings slowly aside. `whole` is there: the forearms closed, the chest one smooth plate, brass on his shoulders like a badge, a face, and **the left hand has five fingers**. He turns it over, twice, and shuts it | Iron cooling, small ticks |
| 200 | He reaches up and pulls a chain that has hung there all the time | One link |
| 215 to 330 | Far above, a cistern tips: `water` falls behind the anvil from y 110 past the furnace, 60 wide. The lake goes black from north to south, plate by plate (each turns over). The slots in the pillars go out, two by two. The furnace's eyes close, its mouth to a line. Steam to y 20, white (never within 4 of a hunter's eyes) | A hiss as wide as the hall, from north to south, sinking |
| 330 to 380 | The steam thins. **Grey daylight** comes in under the great door and down the smoke hole; a fine rain in it. Fog to `#8fa0a8`, light even and cool. He stands still, wet, dark grey, one hand open. The hammer lies on the anvil beside him, on its side, **put down at last** | Rain. A last tick of iron |
| 400 | The chest rises at (0, 0, -14) | |

He stays there until all have left. He is finished: he does not move again. If the hidden thing was found, he holds **the little hammer** between two of his new fingers. The hammer is laid at (-20, 0, -40) or (20, 0, -40), on the side away from him. Neither covers the chest. Slots go out by drawing (dark plates over the blocks); only 30 unseen lights above the anvil are changed to 15, so that the last picture is bright.
## 12. The hidden thing, the stone, sound
- **The little hammer.** On the bottom of the Trough at (80, -3, -24), under black water, lies a hammer of silver iron with an ash handle, 0.8 long: the one tool here that fits a hunter's hand, and finished. The giants made their pattern first, and small. What gives it away: a glint on the water above it every 6 seconds, and no fire is mirrored there. Dive, use it: `stage.find`. No marker, no word. Prop `little`, touchable 1.2 x 1.0.
- **The gate stone.** `stone()`: `polished_basalt`, `polished_blackstone_bricks`, `waxed_exposed_cut_copper`. `leak()`: `SMALL_FLAME`. Colour `0xFF8A2A`. Every 100 ticks or so one hears, faintly, a tap; that needs the base (section 13).
- **Sounds.** Under all: `block.lava.ambient` 0.5 from below, every 4 to 7 seconds, and `entity.breeze.idle_air` 0.5, very soft: the furnace breathes, 5 in, 5 out. **No hammering anywhere until he fights**: one sound at 0:00, then silence, is what makes the hammer felt. **His steps** `entity.iron_golem.step` 0.5 with `block.anvil.place` 0.5 soft. **Tap** `block.anvil.land` 1.6, three times, always the same pitch. **Great hammer:** moving `block.chain.fall` 0.5 and `entity.warden.heartbeat` 0.5; fall `item.mace.smash_ground_heavy` 0.5 with `block.anvil.land` 0.5; on him also `item.shield.break` 0.5. **Upset** `entity.generic.explode` 0.7, soft. **Breath** in `entity.breeze.inhale` 0.6, out `item.firecharge.use` 0.5. **Quench** `block.lava.extinguish` 0.6. No music; from phase 3 a low drum, `block.note_block.basedrum` 0.5, in the time of the taps.
- **Particles,** 70 at most: sparks that rise past the edges (`LAVA`, 1 in 6 ticks), `WHITE_ASH` in the light under the door, `DRIPPING_WATER` at the Trough, dust from the hammer when it stirs.
- **Words** (`assets/gates1/lang/en_us.json`): `gates1.name` The Giant's Anvil; `gates1.lord` Brazhal, the Unfinished Smith; `gates1.guest` The First Striker; `gates1.valve` The furnace burns lower.; `gates1.vice` The hammer hangs heavier.; `entity.solo_leveling.gs1_clinker`, `_nipper`, `_riveter`, `_wheeze`, `_striker`, `_chainhand`, `_brazhal`.
## 13. For the builder
- **Blocks, about 151,000 of 250,000.** Ten pillars, three faces, y -32..76: 45,000. Furnace wall 22,000, door and doorstep 11,000. Anvil (face two thick, hollow sides, waist, horn, shackles) 16,000. Bench 8,000, Scuttle 10,000, Swage 8,000, Bellows 8,000, Trough with its water 14,000. Bridges, lights, unseen walls 9,000.
- **Plan numbers.** `super("s1", 0xFF8A2A)`. `room()` x -118..118, y -56..112, z -106..108. `entry()` (0, 16, 90), `heart()` (0, 0, -30), `chest()` (0, 0, -14), `anchor()` (0, 4, 42), `areas()` 4, `lordReach()` 24, `enemies()` 31, `fallBelow()` -14, `fallCost()` 0.10, `sight()` 16. `safe()` is **false** on the horn (x > 33 on the anvil), on all bridges, and within 1.5 of an edge.
- **Files.** `GateS1` (numbers, clears, waves, ending), `GateS1Place` (blocks, both arrangements), `GateS1Shapes`, `GateS1Thing` and six creatures, `GateS1Brazhal`, `GateS1Hammer` (server side of the great hammer: place, shadow, fall, dent), `client/GateS1Art`.

**How**
- **The great hammer** is one prop that never leaves (0, 0, -30). Its art needs where to hang: a second prop, `shadow`, is moved by the server each tick; the hammer's art draws itself over the `shadow` nearest to it and leans by its `state` (hang, follow, held, fall, lie, lift, straight, put down). The square is tested by hand: |dx| and |dz| up to 10, `burnt(player, 1.6F)`, then `Fight.throwBack` from its middle.
- **It clears its square.** Blocks hunters have put on the anvil are broken by it (`destroyBlock(pos, true)`) from y 0 to 24. At each fall and each turn the face's holes are filled from the canvas's list. So neither towers nor pits spoil his ground. A pit through the face ends at y -14 in the hollow waist: set back.
- **Awake at most** `most()`: the parent's `rouse()` does nothing but `called = true` when `awake()` is full; `tick` rouses one that was called when there is room. A blow always wakes the one it hits.
- **Falls of creatures:** test y < -12 in `tick` before the base's own (below -18), pay with `stage.hurt`, set back on their first place, and never kill: at least 1 health is left.
- **Plank, horn, Ladle, Great Blade, Cold Nail** are changed with `stage.level.setBlock`. `begin` must put all of them back to how the clear needs them.
- **His walking** is by hand on the anvil (straight steps, kept 5 from the edge, round the shackles), not by path search: he is too wide for it. The same on the other pieces in a hunt, within the clear ground round his landing places.
- **Heave** adds 0.22 a tick toward the side to hunters on the ground, as a push, not a set speed, so that running against it works. Small creatures slide too.
- **The lake** is art: its height goes by `state` and `since`. Hunters are set back at -14, before they see it is only drawn; in phase 3 it stops at y -16 under the anvil's own edges and at -8 farther than 60 out.

**Must be checked** (in the order of danger)
- (1) The hammer on him: do 5% go through `roomHurt` past the cap on what a boss can lose in a second (`GEAR.md`), and not past the phase's end? (2) Can a hunter of the level walk out of the square in 40 ticks from its very middle, also when Dented and Burning? If not, 50.
- (3) Shape `hammer` 80 long and `lake` 208 across: drawn at all from the doorstep, 140 away, with and without shaders? If the lake flickers, 4 plates of 52 under it. (4) The Lord in both arrangements, all three clears, alone: does he ever leave the anvil in phases 2 and 3, get stuck on a shackle, or stand on the horn when it goes?
- (5) The walking check: entry to heart in both arrangements with all slopes of slabs; every creature's place clear of coals, holes and the vice, and reachable; the chest's floor. (6) The hunt: his landing places have 5 clear round them and 14 up (the Chainhand's chain, the vice).
- (7) A hunter thrown from any piece is set back on that piece, never on a bridge or the horn, and falls no second time. (8) Water: the Trough does not run over; quenching works on a glowing creature; a bucket on the anvil does nothing to the Lord.
- (9) Clinkers hit away do not end inside a wall; rivet props never pass 12. (10) The guest: spawned by code, stays on his piece, breaks no block, one bar only, drops nothing.
- (11) Warnings on the dark chequered face with shaders: pale blue rings, shadow's edge, white cracks. (12) The hold: two creatures at the nail drain it in 25 seconds; is that too fast at wave 5? (13) 100 frames a second from the doorstep, and in phase 3.

- **What the base lacks for this gate.** Nothing that stops it. Wished for: (a) a stone in the world with a shape and a sound of its own (chains on the ring, the tap); (b) `mark` for a square and for a lane, since four sessions will draw their own; (c) the limit `most()` kept by the base; (d) a shake of the camera a plan may call for; (e) a plan's own say over which blocks hunters cannot dig (`mayBreak`), to make the refilling needless.
- **Order.** 1 anvil, furnace, pillars, doorstep; look at it from the entry. 2 hammer, lake, chains. 3 pieces and bridges, both arrangements; walk them. 4 Brazhal with 1, 2, 4. 5 The Call and the square. 6 Clinker, Nipper, Riveter, Wheeze, heat and quench. 7 other attacks and the turns. 8 Striker, Chainhand. 9 the ending. 10 hold, hunt, side ways, red, hidden thing. **If time is short** leave out first: rivets that stick, Heave, the vice and valve. Never The Call or the ending: they are the gate.
- **Views for pictures:** doorstep; the Swage from (0, 16, 78); anvil from the horn's tip; straight up at the hammer from (0, 0, -30); the Trough, looking down at the glint; the Bench among the nails; each creature in each attack; Brazhal at 40 and at 12 blocks, and in each attack; the shadow at ticks 40, 80, 111; him under the hammer; phase 3 from (0, 6, 30); ending at 90, 110, 190, 260 and 390.
## 14. Choices made
- (1) **Brazhal is the work, not a maker.** The rulebook has "the hammer comes down at last, on his call": the call is a smith's taps. (2) **The great hammer moves with nobody holding it.** Not explained. The other way: a shadow of an arm in the smoke.
- (3) **"Hot is soft"** as the one rule for everything here, with water as its other half. (4) **The size** is 1.25 times the picture's, with the pillars farther apart, to make room for five islands. The look from the anvil stays.
- (5) **Entry under the door,** so that the size of everything is understood at once. (6) **Six pieces, two sets of bridges.** Each hunter can always see the piece they do not visit.
- (7) **Side ways weaken him** and are never needed. **A fall costs a tenth;** creatures pay too. (8) **Names** (Brazhal, Clinker, Nipper, Riveter, Wheeze, Striker, Chainhand) are placeholders. (9) **The hammer takes 5% of him** each time it hits him, six times at most. The skilled fight is about a quarter shorter. (10) **He ends well:** finished, not killed. The darker way: the last blow flattens him. (11) **No music** until phase 3.
## 15. As built (2026-12-26): where the gate differs from the plan
Compiled only. No game, self-test or picture has seen it: every number and every look below is still to be judged. Ground, pieces, ways, pillars and furnace are game blocks; carved shapes are only what blocks cannot show (what moves, glows or is round).
- **The hammer's 5% and the cap on a second's loss** (settled from the code). `CitadelSpoils.onBossHurt` puts `Pace` (3,500 a second) on every `DeepBoss`, `roomHurt` too. A blow lands whole while little is owed, and shrinks to nothing under heavy fire. So `GateS1Brazhal.underIt` hurts him, looks at what was lost and makes up the rest with `setHealth`, which stops at the phase's end by itself and always leaves 1.
- **The great hammer** is moved over the anvil by the server, height and lean are the art's. `GateS1Hammer` also has cracks, lake and rivets. The nail and the lord's thrown lumps apart, nothing carved is a block's stand-in. A second hit in the Row does not hurt him: only The Call can put him under it, and he steps out of the Row to an edge.
- **Nothing on the anvil can be dug** (`digs`), so its holes need no refilling. What hunters build in the square is still broken by the blow.
- **The lake** in the last heat stops at -12, not -8, and hunters are set back at -11, on the anvil only. Whoever is still on another piece then is slagged, and gets to the anvil by falling.
- **Heave** pushes each hunter in their own game (as the belts of floor 3), so that a run against it wins. Creatures do not slide. It ends in an Upset.
- **Three Fingers** holds the hunter 4 ahead and 2.6 up: the base lets go of anyone farther than 5 from the hand.
- **The Chainhand sleeps as a heap on the floor,** not on its chain: every creature's place has to be reachable. The second (double elites) gets up when the first is at half health.
- **Side ways:** the valve and the vice are worked by a great rivet on them that begins to glow when group 9 is down. The guest of a red hold's seventh wave is always the First Striker of ours: a creature of another mod might not walk to the nail. In the side way of a red purge or hunt it is the Ferrous Wroughtnaut, if the pack has it.
- **A hold's Lord** gets up on the anvil first, then leaps to the nail, pulls it, leaps back; the Great Blade comes down then.
- **Ending:** he sinks to his knees while he dies (80 ticks), and the plan's 0 begins after that: 480 ticks in all. He goes at least 4 to one side, and the hammer is laid at 17 on the other, on its side, with unseen walls round it. The fallen who only watch are moved out of its way too.
- **Sound:** `entity.sheep.shear` for the Nipper's jaws (`item.shears.snip` is not in 1.21.1). The stone in the world has a small hammer on its crown, a chain and lantern at either side and two anvils (`dress`); the far tap is in `drift`.
- **Left out:** the Nipper letting its prey go does not run away from a Clinker about to burst, it only stands off; the Clinker does not roll down slopes.
