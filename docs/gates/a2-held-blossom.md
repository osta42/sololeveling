# Gate a2: The Held Blossom

Rank A. Lord: Orrin, the Last Gardener. 160 x 160 blocks of isles in the sky, 110 high. Planned and built 2026-12-26; compiled, never yet run in a game. Where the build differs from the plan: section 17. Drawing: `a2-held-blossom.svg` / `.png`. The place, the Lord, "he prunes the isle" and "the petals land" come from `README.md`; the look and his outline from scene 5 of `tools/GateConcept.java`. Everything else is Claude's default, for the owner to change (section 16).

**How to read the numbers.** Places are (x, z) from the middle: x east, z south. y is where feet stand. 20 ticks are one second. Health and power are multiples: 1.0 is an ordinary monster of the level, and an attack's **share** is what goes into `power(share)`. "Ring 2.0" means `mark` with 2.0, so it is 2.7 wide in the game (`WIDER`), and that is what is drawn.

## 1. In one paragraph
The rift opens on a small lawn in the air. The sky is pink from edge to edge, with a sun that sits on the horizon and does not go down. Ahead, over a gulf, hangs an isle as big as a village square, and on it one cherry tree, sixty blocks high, in full flower. The air is full of petals and not one of them moves. They hang. No petal lies on the grass, anywhere. The waterfalls hang too, like curtains. Roads of broken steps lead from isle to isle, and where a step is missing, petals have packed together and carry you. From far off, every four seconds, comes one clean sound: *snip*. Gardeners made of two trees look up. Fish swim through the blossom. One isle beside the way is already bare, cut through like a cake: somebody has pruned it. Then a hunter's blade catches a drift of petals, and it starts to sink, and the gardener who was about to strike throws himself on his knees to catch it. That is the whole gate: **nothing may land.** Under the great tree stands the one who gave the order, nine blocks high, a deer's skull under flowering antlers, leaning on his shears. He keeps the tree alive by cutting away everything else, and now he cuts away the ground. When he falls, the first petal touches the grass. Then all of them do.
**The story, told by things only.** The spring was so fine that he would not let it end. A petal on the ground would mean it was over. So no fruit, no seed, no summer, and no water that arrives. What tires of holding on, he prunes. The beds are tidy, the tools are clean, the seedlings have been ready for planting for a hundred years.

## 2. The one rule: nothing may land
- **Drifts.** Clouds of petals 4 wide and 2.5 high hang at y +2.2 (drawn `drift`, can be struck, 3.4 x 3.0). Strike one, by hand or by shot, and it **sinks for 60 ticks**, rocking, with a rising chime. Orange dust shows where it will come down.
- **Who made the petals hang cannot let them land.** Every Grafter within 9 drops what it does (not a blow already past its warning), runs under it and holds up its hands for 50 ticks. It cannot strike, and takes a quarter more damage. The Espalier leans over with one arm for 30 ticks. Koi, Ewers and the Topiary do not care.
- **Orrin** finishes the attack he is in, strides to it, kneels and cups his hands: **60 ticks, skull at chest height, a quarter more damage.** It is his best opening and the hunter makes it. Not again for 20 seconds.
- **Caught**, the drift is lifted back and hangs again after 25 seconds. **If nobody catches it**, it bursts one hand above the grass and is gone for 40 seconds. Even then nothing lands.
- Two drifts on each isle with creatures, three on the lawn at (-10, -22), (10, -26), (0, -42): all on ground that is never cut.
- **For the builder:** act `CATCH` of its own for the three kinds. Orrin's is queued (`flag`) and begun in `fight`. No petal block, no falling petal particle and no ordinary `cherry_leaves` over open air before the ending: section 5 says how.

## 3. The place
| Mark | Isle | Middle | Radius | y | What is on it |
|---|---|---|---|---|---|
| A | Gate Lawn | (0, 64) | 14 | 0 | Entry at (0, 0, 68). A stone ring standing in the grass, a rake, a barrow filled with nothing. Safe |
| B | The Orchard | (-42, 40) | 22 | 2 | Nine cherry trees in three rows, 7 apart, ladders against them, props under the boughs |
| C | The Nursery | (44, 34) | 20 | 2 | Six raised beds 8 x 3 of seedlings, all one hand high; a potting table; cold frames, open |
| G | Sundial Lawn | (0, 24) | 14 | 4 | A sundial 3 high. Its shadow has worn a groove, for it never moved. Low hedges in four quarters |
| D | The Still Falls | (-58, -6) | 17 | 9 | A rock wall 12 high at x -70, a fall hanging from it at z -14 to -8, a pool like glass, two clipped hedges |
| E | The Grafting Walk | (60, -12) | 17 | 9 | An L of garden wall 6 high, along x 70 (z -24 to -10) and along z -24 (x 54 to 70), fruit trees tied flat to it, a stone bench at (70, -6) |
| F | The Held Isle | (0, -34) | 34 | 12 | The lawn (20 round (0, -30)), a broken ring of arches, two flower beds, **the great tree** at (-5, -56) |

**The great tree.** 62 high from y 12, trunk 9 thick at the foot, bent as in the picture, eight roots, 15 boughs. The crown is about 90 across and hangs over the lawn from y 32 up: whoever fights there has flowers for a ceiling. **Room:** x -80..82, y -32..80, z -108..82. The walk is 160 across; only the crown goes farther north.
**Roads.** 5 wide, broken steps that float. Each row is a real slab or block and rises at most half a block, so nobody has to jump. A row may be missing only where the road stands at a whole block: there lies `WALL`, unseen, under a drawn carpet of petals. Roads start 3 blocks inside each isle.

| Road | Gap | Rise | | Road | Gap | Rise |
|---|---|---|---|---|---|---|
| A to B | 12 | 2 | | B to D | 10 | 7 (runs 16) |
| A to C | 19 | 2 | | C to E | 12 | 7 (runs 18) |
| B to G | 9 | 2 | | G to D | 34 | 5 |
| C to G | 11 | 2 | | G to E | 39 | 5 |
| D to F | 13 | 3, lands at (-31, -20) | | E to F | 13 | 3, lands at (32, -23) |

### The two arrangements
| | 0: by the orchard | 1: by the nursery |
|---|---|---|
| Main way | A, **B**, **G**, **E**, F: 228 blocks | A, **C**, **G**, **D**, F: 229 blocks |
| Side way | **D**, from B and on to F: 162 blocks in all | **E**, from C and on to F: 167 blocks |
| Already pruned | C: no road leads there | B: no road leads there |
| The road to the third area | Swings out east, with the great tree on the left hand | Swings out west, past the back of the falls |
| Espalier | On the garden wall of E | On the rock wall of D, beside the fall |
| Topiary | Third hedge at the falls | A hedge in the bend of the garden wall |

- **The pruned isle** is the same isle after him: cut clean through in two halves 6 apart, one 3 lower; the cut face shows layers (moss, `rooted_dirt`, `tuff`) as smooth as cheese. Stumps, no petal, no colour: `moss_block` becomes `coarse_dirt` and `gravel`. It tells what will happen on F, and nobody says so. `entry`, `heart` (0, 12, -30), `chest` (0, 12, -30) and `room` are the same in both. `anchor`: (-9, 12, -28) in 0, (9, 12, -28) in 1.
- **From the entry** (eyes at y 1.6, looking north). *Near:* the stone ring, the barrow, hanging petals at arm's length. *The fight:* Sundial Lawn, and the first road leaving to one side. *Far:* the underside of the Held Isle with its roots in the air, on top of it the tree, 31 degrees up, filling a third of the sky; the sun low on its right. Behind it ten far isles, each with its tree and its hanging water.

## 4. Drawing
[a2-held-blossom.svg](a2-held-blossom.svg): both arrangements to scale, a long section, the Held Isle in its three phases, Orrin and his creatures beside a hunter.

## 5. Materials, light and sky
| Part | Blocks |
|---|---|
| Turf | `grass_block` and `moss_block`, half and half |
| Under it | `rooted_dirt`, `dirt`; below 3, `stone` and `tuff` in veins. The third layer down is `WALL`: **nobody digs through an isle's floor** |
| Paving | `polished_diorite`, `light_gray_terracotta`, `moss_block` in the joints; ring and spokes `quartz_bricks` |
| Arches, walls, steps | `quartz_bricks`, one in four `calcite`, one in eight `polished_diorite`; `smooth_quartz_slab`, `quartz_stairs`, `diorite_wall` |
| Trunk and boughs | `dark_oak_wood`, one in five `cherry_wood` |
| Crown | `cherry_leaves`, `persistent=true`; every leaf with air under it is **`pink_wool`, one in three `white_wool`** instead |
| Hedges | `azalea_leaves` over `oak_wood`, `persistent=true` |

**Why wool.** The game lets petals fall from `cherry_leaves` with air below. Here none may fall, and nobody must see wool either: 2,600 carved blossom clusters hang before it, as in the picture. In the ending the wool becomes `cherry_leaves`, and the game's own petals begin to fall for the first time.
**Accent:** the low sun's peach, `#FFC8A0`, on everything that faces it. **Warnings:** strong orange `#FF7A1E` on the ground, never pink. Every warning by Orrin is also shown by the petals: they line up along the cut 8 ticks after it starts.
**Sky** (`GateA2Art.sky`): `dome(0xB98FC0, 0xDCA8B8, 0xFFCBB0, 0xE8A4C4, 0x6C7CC4)`; the sun `disc(205, 5, 3.4, 0xFFFFF4D8, 14, 0x90FFC890)`, right of the tree; two banks of cloud below the horizon, `bank(-14, -5, 5, 0x90FFE0D8, 0, 3)` and `bank(-24, -12, 6, 0x70D8A8C8, 0, 8)`. **Drift 0:** the clouds stand still as well. `fog()` `#F2C4B8`, near 90, far 330. `sight()` 12. `light`: red 0.88 + 0.30 lit, green 0.76 + 0.28 lit, blue 0.78 + 0.22 lit. Unseen lights of 12 every 8 blocks on every isle, for shaders, which do not use `light`.

## 6. Carved models
| Model | Count | Moves | Boxes |
|---|---|---|---|
| `hall`: ten far isles with trees, five hanging falls, blossom clusters and strings under the crown, arch tops, tools | 1 | Falls and strings only in the ending | 6,400 |
| `petals`: 3,000 hanging petals in 12 height bands, thicker round the lawn | 1 | Each band breathes 0.05 in 9 s; in the ending each falls by its own height | 3,000 |
| `roads0`, `roads1`: carpets of petals in the missing rows, a bone for each road | 1 | Gather and part | 600 each |
| `west`, `east`, `south`: the three pieces of the Held Isle, with their arches | 0 to 3 | Drift off, tilted | 480 each |
| `drift` | 2 an isle, 3 on F | Sinks, is lifted, comes back | 90 |
| `sapling` (hold), `landed` (section 13), `youngtree` (ending) | 1 each | A little | 260 |
| `orrin` | 1 | All of him | 640 |
| `grafter` 150, `shoot` 20, `koi` 110, `ewer` 170, `topiary` 420, `frame` 90, `espalier` 460 | up to 6 awake | All | 1,420 |

About 14,600 boxes (limit 24,000); at most 32 things in view (limit 60), 14 moving (limit 20). `reach`: petals and roads 120, pieces 60. `hall` holds the gate's state for the art: 0 held, 1 to 5 the ending, +10 red.

## 7. Creatures
Three kinds and two elites. **They work as a garden does:** Koi drive you together, Grafters cut from two sides, the Ewer makes what you cut grow again, the Espalier holds you, the Topiary opens the row. All on `FloorMob`.

| | Job | Health | Damage | Speed | Body | In all (one hunter) |
|---|---|---|---|---|---|---|
| Grafter | flank, pick | 1.0 | 1.0 | 0.27 | 0.8 x 2.2 | 11 |
| Drift Koi | fly | 0.6 | 0.8 | flies 0.55 | 1.3 x 1.0 | 8 |
| Ewer | cast | 1.2 | 0.9 | 0.22 | 0.9 x 2.4 | 3 |
| Topiary (elite, green bar) | charge, guard | 7.0 | 1.4 | 0.24 | 2.6 x 3.0 | 1 |
| Espalier (elite, pink bar) | grab, guard | 6.0 | 1.3 | 0.20 | 1.8 x 4.8 | 1 |

### Grafter: "two trees, one pair of hands"
**Look.** A thin man-high figure made of two different trees joined at the waist: below, pale birch; above, dark cherry, set on a hand's breadth crooked and bound with a white bandage at the graft. One arm ends in a billhook. No face, only a sawn round with rings. A single twig in flower at the shoulder. From 30 blocks: a white belt on a thin black figure.
**Behaviour.** Asleep it stands with its hook in a tree. Awake, a pair takes places on opposite sides of the hunter, 5 out, and circles; only one pair strikes at a time. After a blow it backs off to 6. Never within 2 of an edge.

| Attack | Warning | Reach | Share | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Hook | Arm drawn back over the shoulder, blade glints, 14 ticks | 2.8, 100 degrees | 0.8 | 40 | Parry: **the graft slips**, its upper half turns back to front, 45 ticks open | Yes | - |
| Two Cuts (a pair) | Both click their blades, 16 ticks; the second goes 12 ticks after the first | 3.0, 80 degrees | 0.5, 0.6 | 90 | Turn to the second. A drift struck now stops both | Yes | Second: Bleed |
| Stake | Breaks a stake off itself, ring on the ground, 22 ticks | 7 to 18, `Fight.hurl`, `stripped_cherry_log` 0.5, radius 1.2 | 0.7 | 120 | Leave the ring | Direct hit | - |

**Sounds.** `block.cherry_wood.step`, `entity.sheep.shear` at 1.3. **Death.** It parts at the graft and falls as two different logs, 24 ticks. A green shoot stays where it stood for 8 seconds: see Ewer.

### Drift Koi: "the only thing that moves"
**Look.** A carp 2.6 long, white with red and gold marks, fins like wet silk trailing 1.5 behind. It swims in the air, and petals turn after it. From 30 blocks: a red and white ribbon. **Behaviour.** 3.5 to 5 above the ground, round the hunter, a pair always on opposite sides. After a miss it rests 30 ticks at 1.3. It swims up a hanging fall if one is within 10 and comes out of the top, hidden from sight for 40 ticks. Moved by hand, no gravity, always in line of sight.

| Attack | Warning | Reach | Share | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Rake | Stops, bends like a bow, orange lane, 17 ticks | 13 straight, 1.4 wide | 0.7 | 60 | Leave the lane. Parry: it **flops on the grass**, 45 ticks | Yes | - |
| School (two or more) | They circle the hunter nose to tail; a ring closes, 24 ticks | ring 2.6 | 0.6 | 140 | Out of the ring. It throws hunters **to its middle**, where Grafters like them | No | Unmoored |

**Sounds.** `entity.cod.flop` low, `block.bubble_column.upwards_ambient` very soft. **Death.** It turns belly up, sinks to one hand above the grass and hangs there, 30 ticks, then fades.

### Ewer: "kill it first"
**Look.** A stooped old figure in a moss cape; for a head a tall copper watering can, green with age, spout forward. Water stands in the air before the spout as beads. 2.4 high. From 30 blocks: a spout looking left and right. **Behaviour.** 9 to 14 from the hunter, behind others; steps back 4 if one comes within 5, once in 5 s.

| Attack | Warning | Reach | Share | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Pour | Bows, beads run forward along a lane, 20 ticks | lane 12 x 2 | 0.6 | 90 | Step out. Whoever is hit takes root for 15 ticks (`Wounds.root`) | No | - |
| Knock | Swings its head back, 14 ticks | 2.6, 120 degrees | 0.6 | 50 | Parry: it spills, 40 ticks open | Yes | - |
| **Watering** | A thread of beads to a shoot or an ally under 70%, 34 ticks | 16 | - | 200 | **Any hit on it stops it.** Or strike the shoot | - | - |

Watering a **shoot** brings that Grafter back at half health, once each (`add` with the same group, `rouse`). An ally gets 12% of its health; Orrin gets nothing. **Sounds.** `item.bottle.fill` slow. **Death.** The can falls and rings (`block.copper.hit` at 0.6), and for once water runs out, and stops one hand above the grass. 28 ticks.

### Topiary (elite): "one of these three hedges"
**Look.** A boar clipped from a hedge, 4 long, 3.0 at the shoulder, with every leaf in line and tusks of bare wood. Inside, seen in the gaps, the wire frame it grew on. It stands among two real hedges (a ball, a cone). **It has a shadow; the others stand in the shade.** From 30 blocks: a green boar with flat sides.

| Attack | Warning | Reach | Share | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Charge | Backs up 12, scrapes 22, turf flies, orange lane | lane up to 20 x 3.2; ends 3 before an edge | 1.4 | 150 | Aside, with a wall, trunk or rock behind you: **it sticks, 60 ticks, frame open, 25% more** | Yes | Dent |
| Toss | Lowers its tusks, 14 ticks | 3.6, 110 degrees | 1.0 | 50 | Parry | Yes | - |
| Clippings | Shakes, 24 ticks, five rings within 8 of the hunter | ring 1.3 | 0.6 each | 120 | Between the rings | No | - |
| Hedge Up | Stands broadside before an Ewer or Grafter, 16 ticks to thicken | 5 wide, 80 ticks | - | 200 | From ahead 30% of a blow lands. Round it, or strike it from behind and it breaks | - | - |

Below half health it is bare on one side: blows from there always count in full. **Death.** The leaves drop off it as one, hang, and the wire boar takes three more steps. 40 ticks.

### Espalier (elite): "the tree that was tied to a wall"
**Look.** A pear tree trained flat: a trunk 4.8 high, four pairs of arms straight out like a candlestick, 4.4 wide, 0.7 thick, still tied to its laths with rag. Asleep it is one of five on the wall, and **the only one in flower.** From 30 blocks: a black candlestick walking sideways. It turns slowly (4 degrees a tick), and from the side it can hardly strike.

| Attack | Warning | Reach | Share | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Rails | Arms go up pair by pair, creaking, 20 ticks | 4.6, 170 degrees | 1.2 | 60 | Parry, or go to its side | Yes | - |
| Tie In | All arms open wide, two orange lines, 22 ticks, last 4 without turning | strip 6 x 2.2 | 0.5, then thrown 0.8 | 220 | Parry the blow. Held 36 ticks (`Holds`), tied to its front and shown to the others, then tossed 6 | Yes | Venom when it takes hold |
| Lattice | Drives its lowest arms into the ground, 26 ticks, orange line 11 long between the hunters | line 11 x 1.2 | 0.7 | 260 | Off the line. A fence 2 high stands there for 120 ticks; each piece breaks at one blow | No | - |

A miss or a parry of Tie In leaves it on its face for 45 ticks. **Lattice** sets `cherry_fence` only in air, never within 3 of an edge or on a road, and takes it away again; also if it dies. **Death.** The rags come undone, one after the other, and the arms, free for the first time, go up. 50 ticks.

## 8. The fight in a purge
24 creatures for one hunter, `stage.count(n)` for more. Groups 1 to 3 open the way. **Group 4, in the side way, need not be fought.** About 16 minutes.

| Time | Group | Arrangement 0 | Arrangement 1 | What wakes it | The place |
|---|---|---|---|---|---|
| 0:00 | - | A | A | - | Nothing moves; *snip*, far off |
| 0:50 | **1:** 4 Grafters, 2 Koi | B: (-38, 46), (-48, 42), (-44, 32), (-34, 34), Koi over the middle | C: (48, 40), (38, 38), (44, 28), (52, 32) | A hunter within 14 of the isle's middle | **The lesson:** a drift hangs over the road's end, the first Grafter stands behind it. Whoever swings at the Grafter cuts the drift |
| 3:00 | **2:** 3 Grafters, 2 Koi, 1 Ewer | G: (-6, 22), (6, 20), (2, 30), Ewer (0, 14) | The same | Within 12 | Low hedges stop Pour and Rake |
| 5:20 | **3:** Espalier, 2 Grafters, 2 Koi, 1 Ewer | E: Espalier (68, -14) on the wall, Grafters (56, -8), (62, -4), Ewer (64, -20) | D: Espalier (-68, 0) on the rock, Grafters (-54, -4), (-56, 4), Ewer (-62, -16) | Within 13 | One on the wall is in flower |
| side | **4:** Topiary, 2 Grafters, 2 Koi, 1 Ewer | D: Topiary (-62, -10), Grafters (-54, -2), (-52, -12), Ewer (-60, -16) | E: Topiary (62, -16), Grafters (54, -14), (58, -4), Ewer (66, -12) | Within 13 | Rock and wall to run it into |
| 8:30 | **The way opens** | Roads E to F and D to F | The same two | Groups 1 to 3 down | `opened`: petals stream in from all sides and lie down as a road, 60 ticks, a run of notes upwards |
| 9:00 | **Orrin** | F | F | A hunter within `lordReach()` 20 of the heart | Section 10 |

- **Closed until then:** `begin` takes the last 9 rows of both roads to F away and `opened` puts them back. `build` leaves them there, for the walking check. Whoever builds across meets a gardener who does not look up: Orrin rises only when the groups are down.
- **He is there from the start:** the same shape as a prop at (6, 12, -46), size 1.7, his back half turned. Every 80 ticks he takes one twig off the great tree. That is the *snip*, heard at every isle, softer the farther. `lord` removes it and puts him in its place.
- **Six awake at most.** A group does not wake by nearness while `awake()` plus its number is over `most()`. Struck, it always wakes.
- **If the Topiary still lives when his second phase begins, he whistles, and it comes** over a road of petals. The side way is not needed, but it is not free either.
- Creatures keep to their isle; a hunter who leaves it is followed over the road by Koi and Grafters. Nobody fights on a road for long: Grafters there strike once and go on.
- **A fall:** `fallBelow()` -14, `fallCost()` 0.10. The petals bring you back up. `safe()` is false on roads, so nobody is set back on a step.

## 9. Hunt and hold
**Hunt.** Half the creatures (13): group 1: 2 Grafters, 1 Koi; 2: 1, 1, 1 Ewer; 3: Espalier, 1, 1, 1 Ewer; 4: Topiary, 1, 1. All roads are open. `ambushes()` is false, for he has a way of his own: **he walks over the sky.** Petals gather before each of his feet and part behind him, and he comes at 0.30 a tick, straight, from any side, seen from far off against the sun. He sets out 20 seconds after the seal.
- *Phase 1* on whatever isle he meets them, with the attacks of phase 1. He never cuts these isles and never strikes on a road: he waits at its end.
- *The turn to 2:* he turns his back and walks home to the lawn; nothing can hurt him (`turns()` lasts as long as the walk, 600 ticks at most, then he is set there). Sleeping groups stay asleep. He stands and prunes until a hunter is within 20, then he cuts the first two pieces. *Phases 2 and 3* as in a purge.

**Hold.** What is defended is **the one thing here that is growing up: a sapling,** 2 high, green, no flower, in a ring of stones on the lawn. The gardeners come to clip it. Orrin is not at the tree yet; no *snip*.
- The creatures of wave 1 are put down asleep and wake when a hunter stands within 20 of the sapling, or after 90 seconds: the walk there is long.
- They come over the roads from D and E, in arrangement 0 mostly from D, in 1 mostly from E. Koi come from the crown.
- **Waves:** 1: 4 Grafters. 2: 2 Grafters, 2 Koi, 1 Ewer. 3: Espalier, 2 Koi, 1 Ewer. 4: 3 Grafters, 1 Koi, 1 Ewer. 5: Topiary, 2 Grafters, 2 Koi, 1 Ewer. 6, only in a red gate: 2 Grafters, 1 Ewer and the guest (section 12). 24 in the first five.
- A Grafter within 3 of the sapling only clips: it does not defend itself. A struck drift draws it off. Leaves fall from the sapling as the anchor's number goes down, and hang.
- **Then he comes for it himself,** out of the sun, over the sky, and steps onto the lawn from the south. He goes for the sapling when no hunter is within 10. All three pieces are cut as usual; the sapling stands on ground that stays. When a hold is won, the sapling is the first thing that grows in the ending.

## 10. Orrin, the Last Gardener
**Look.** As in the picture. A coat of bark, moss and earth in sixteen strips that spreads into roots at the ground; a chest bound with roots, one flower behind them; shoulders of moss leaves; a long neck and **a deer's skull**, small lights deep in it; **antlers in flower,** wider than his shoulders; and before him, held in both hands with the points on the ground, **shears as long as he is**, brass at the pivot. Skull at 8.5, antler tips at 13.2 (`scale()` 1.7 of the drawn shape). Hitbox 2.6 x 8.4. From 40 blocks: antlers in flower over a bell of a coat, and an open pair of blades. Bones: coat in four, hip, chest, neck, skull, jaw, two antlers in three pieces each with their own blossom, two arms in three, two blades, pivot.

**Bearing.** He is never angry. He walks slowly, looks at a hunter as at a weed, puts turf back with his foot. Between attacks he cuts a petal loose from the air and sets it better. He speaks no word.
**Numbers.** `GateLord.lord(Rank.A, 1.6, 0.26)`, 45 ordinary monsters' health, pink bar. Three phases of a third each. **His blows throw 4 blocks, not 7:** the lawn gets small. So do not use `swing` and `mark` with power as they are: a private helper with `Fight.hurt` and `Fight.throwBack(…, 4, …)`, and marks of power 0 whose `then` calls `Fight.burst(…, 4)` with `radius * WIDER`.
- **Phase 1, the Gardener.** Shears in both hands. He keeps to the lawn, turns to whoever stands in a bed.
- **Phase 2, the Pruner.** He has unscrewed the brass pivot: a blade in each hand, or the whole shears thrown. The side beds are gone. Two Grafters come at the turn (four hunters: four), or the Topiary if it lives.
- **Phase 3, He Holds It.** The south lawn is gone. Half his antler blossom has come loose and hangs round him. He no longer walks where he could stride; pauses fall from 30 ticks to 18. He never strikes from outside the lawn now: he will not leave the tree.

| # | Attack | From phase | Warning | Reach | Share | Answer | Parry | Wound | Opening after it |
|---|---|---|---|---|---|---|---|---|---|
| 1 | **Snip.** The blades close once, quick, at chest height | 1 | Blades open a hand's breadth, a high ring, 14 ticks | 5.5, 60 degrees | 0.7 | Back, or parry | Yes | - | 12 ticks. Up to two in a row; never a third |
| 2 | **Long Cut.** Shears open to a wide V, a turn from the hip | 1 | Coat strips wind up, petals line up along the arc, 24 ticks | 7.5, 200 degrees | 1.3 | Parry, or stand within 2.2 of his coat | Yes | Bleed | Parried: 45 ticks bent over the shears |
| 3 | **Dibber.** Shears closed, driven into the lawn; roots burst out in a line | 1 | Lifts them over his skull, orange lane, 22 ticks | lane 15 x 2.4 | 1.2 | Aside | No | - | **50 ticks: they stick,** he pulls twice |
| 4 | **The Throw.** The open shears fly flat, turning, and come back | 2 | Leans back, lane, 24 ticks | lane 18 x 3, at 1.0 a tick, returns after 16 | 1.1, back 0.7 | Aside twice, or parry: they drop | Yes | - | Unarmed till they return. Parried: 70 ticks, he walks to fetch them |
| 5 | **Graft.** A root hand takes one hunter and ties them to a stake in the lawn | 2 | The left hand opens, strip on the ground, 20 ticks | strip 7 x 2 | 0.5, then 0.9 | Parry the blow. **Tied for 40 ticks: a friend's blow on him or on the stake frees you.** Alone: held 24 ticks, then set down, 0.5 | Yes | Venom | A miss: 40 ticks on one knee |
| 6 | **Over the Sky.** Steps off the edge, walks round the isle on petals, comes in with a chop | 2 only | 50 to 90 ticks, seen all the while; for the last 26 a ring stands still | ring 3.0 | 1.5 | Out of the ring. Drifts struck now bring him down early, on his knees | No | - | 45 ticks |
| 7 | **Windfall.** He shakes the bough over the lawn | 3 | Antlers back, the crown groans, five rings, one more for each further hunter, 26 ticks | ring 1.8 | 0.9 | Between the rings. **The boughs stay lying for 200 ticks and are cover** | No | - | 20 ticks |
| 8 | **The Great Prune.** Shears open over the whole lawn, points on two sides, and close | 3 | Kneels at (0, -46), **two lines of petals run from him to (-11, -14) and (11, -14),** 44 ticks | all between the lines, 32 long, 11 wide in the middle and 22 at the south edge; closes in 10 ticks | 1.6 | **Get out of the V to either side,** or behind a bough: that side is safe for this one blow and the bough is cut | No | Bleed | **80 ticks: jammed in the paving.** The longest there is |

- **Choice:** within 6: 1, 1, 2 by turns, 5 if ready. 6 to 12: 3, 2. Farther: 4, or he strides. 8 is the first thing in phase 3 and then every 25 to 35 seconds; 7 comes 60 to 100 ticks before every second 8, so that cover lies there. 6 every 35 seconds. Never the same heavy one twice.
- **Better with a party:** 5 (friends free you), 7 (more rings, more cover), and drifts: one strikes the petals, three strike him. **Alone** everything can be walked out of, and 5 lets go by itself. **Behind him:** the base's kick, drawn as a root stamp.
- **Seven openings,** in seconds: 8 (4.0), catching a drift (3.0), 4 parried (3.5), 3 (2.5), 2 parried (2.2), 6 (2.2), 5 missed (2.0). **Hunters on a tower:** marks and lanes lie at the hunter's own feet, and Snip and the chop count up to 5 high.

**The turns** (90 ticks; nothing hurts him; no new blow lands on a hunter)

| Tick | Seen | Heard |
|---|---|---|
| 0 | He stands up straight, looks up at the crown, then at the ground, as at a sick branch | Everything stops |
| 15 | Orange lines on the ground, x -17 and 17 (turn to 2) or z -14 (turn to 3); all petals above them line up. "Get off" in one look | A low note, held |
| 60 | The shears close on empty air, and **the isle is cut**, straight, 30 deep | *Snip*, as loud as a door |
| 62 | The piece tilts by 8 degrees and floats off in 110 ticks, arches, beds and all: 18 down, 8 out (west, east) and 10 north, or 10 south. It hangs there, below the roads and clear of D, E and G | Roots tearing, then wind |
| 90 | He sweeps the crumbs from the edge with his foot | - |

## 11. How the place joins the fight
- **Less ground.** Phase 1: the whole isle, about 3,600 blocks of floor. Phase 2: the strip x -17..17. Phase 3: x -17..17, z -50..-14, 34 x 36, with the roots to the north. **Paving and lawn tell the line in advance:** joints of `quartz_bricks` run exactly along both cuts from the start.
- **How a piece goes:** the drawn piece appears in place, then its blocks are taken away from the cut outward, 1,000 a tick, 6 ticks, in a burst of petals. Remember each block taken (a map for each stage, not in the plan): the ending puts them back. Whatever hunters have built on it goes too, from y 12 to 24.
- **Who is on it** is thrown nowhere: they fall, and the petals bring them back to the lawn for 10%. `fell` must look: if the place they were set back to has no floor any more, move them to (0, 12, -24).
- **Roads follow.** After a cut the roads from D and E grow to the new edge within 20 ticks (`WALL` rows and their carpet). Latecomers and fallen hunters always have a way.
- **Digging.** Every 10 seconds he puts back what is missing of the lawn, paving and turf, at most 40 blocks: he is a gardener. What hunters build on the lawn stays, but Long Cut, the Throw and the Great Prune take away blocks laid by hunters above 2 high.
- **Boughs** of Windfall: 3 blocks long, 1 high (`stripped_cherry_wood` and leaves), laid only in air on the lawn, gone after 200 ticks.

## 12. Red gate, twists, party
**Red.** Rank A has three phases already, so the base adds none. Instead: the petals are **crimson** (hall state +10), the sun is a dull red; **Windfall comes from phase 2 on;** the Great Prune closes twice, the second time 30 ticks later and half as wide (the 80 ticks come after the second). **The guest** stands in the side way in the Topiary's place: `threateningly_mobs` **Regalhart**, a hart among the hedges; it is put there (`stage.pack`) when a hunter comes within 22 of the side isle, for a creature of the pack is awake at once. If it cannot be had: two Topiaries. It does not answer his whistle.

| Twist | Here |
|---|---|
| Darkness | Drifts, roads and petals over warnings glow faintly (their own material, glow 0.6). The sun stays |
| Double elites | Two Espaliers on one wall, back to back in the fight; two of the three hedges are boars |
| No natural healing | Nothing of its own. A shoot struck down gives the hunter who did it 3% health |
| Time limit | **The sun goes down:** from 5 degrees to -3 in 19 minutes. At the last two minutes the light turns violet |
| Burst on death | A Grafter's shoot bursts 30 ticks after it is watered, too; Koi burst in the air, out of reach |

**Party.** `count` for groups 1 to 4 and waves; elites do not grow in number. Grafter pairs share out among the hunters. A drift counts for all.

## 13. The hidden thing: one has landed
Somewhere lies **one petal on the ground.** The only one. He has missed it for a hundred years. Arrangement 0: at the Still Falls, behind the hanging water, in a niche of the rock at (-71, 9, -11); one walks through the fall as through a curtain. Arrangement 1: on the Grafting Walk, under the stone bench at (70, 9, -6). Drawn, 0.5 long, faintly lit from below, no particles, no mark; it can be touched (1.2 x 0.8). Touched: it turns to gold dust and goes out; **every petal in the sky sinks by a hand, and stops;** far off the *snip* misses a beat and does not come for 6 seconds. Then `stage.find(hunter)`. In a hold it is found the same way, without the *snip*.

## 14. The ending: the petals land
`endingTicks()` 320. He falls where he stands (`dying()` 70). Remember that place, moved to 7 blocks from the chest if nearer.

| Second | Seen | Heard |
|---|---|---|
| 0.0 | He goes down on both knees and lets go of the shears. They stay upright a moment, and lie down | The last ring of steel, long |
| 1.2 | One petal has come loose from his antlers. He holds out his hand, too late to close it. It lands on his palm | Nothing at all. The wind has stopped |
| 2.6 | He looks at it. Then he turns his hand over | - |
| 3.4 | The petal touches the grass. His coat falls open and is turf; antlers and all sink into it | One low, soft note, the first of the gate that is not metal |
| 4.5 | The wool of the crown becomes `cherry_leaves`, 250 a tick for 40 ticks. **All twelve bands of petals begin to fall,** the lowest first | A sound like very light rain, from everywhere |
| 5.5 | Petals lie on the ground: `pink_petals` on turf (up to three quarters of it), a drawn sheet on the paving. The far isles turn pink on top | It grows |
| 7.0 | The falls let go: from the top the water comes down, and arrives. Spray under every isle | Water, near and far, after a hundred years |
| 8.5 | **The sun goes down.** 5 degrees to -8 in five seconds; the sky goes over gold and rose to blue; fog and light follow; first stars | The rain of petals thins |
| 9.0 | The three pieces come home and close without a seam; their blocks are put back, 500 a tick | Roots, a deep sigh of earth |
| 11.0 | Behind the last petals the crown is **green**: the same leaves, half gone, half `azalea_leaves`, 125 a tick for 80 ticks, from below upwards | A blackbird, once |
| 12.5 | Where he knelt stands a young tree, 4 high, two boughs like antlers, in leaf. The shears lie by it, and grass grows through the handles | - |
| 14.0 | Last petals. Fireflies over the beds (40 warm motes, `Fx.motes`) | Crickets, water |
| 16.0 | The chest rises on the lawn at (0, 12, -30) | - |

After it the gate stays as it is, a blue summer evening, until the party leaves. All roads bear, and the carpets lie still on them. Nothing in the ending may hurt or push anyone; blocks are put back only where no hunter stands.

## 15. Building notes
**The gate stone.** `stone()`: `quartz_bricks`, `calcite`, `cherry_wood`. `leak()`: `CHERRY_LEAVES`. Out in the world they fall and land. Colour of the gate `0xF4A8C4`.
**Sound.** Under everything: nothing but one high, still tone (`block.amethyst_block.resonate` at 1.6, volume 0.15, every 90 ticks). No birds, no water, no wind before the ending. **Snip** `entity.sheep.shear` at 0.7 with `block.anvil.land` at 1.9, volume 0.2; in the turn at 0.5 with `item.trident.thunder` at 1.6. **Drift** `block.amethyst_block.chime` rising from 0.8 to 1.6. **Road** `block.note_block.harp`, seven notes. **Orrin** steps `block.rooted_dirt.step` at 0.5, breath `entity.breeze.idle_air` at 0.5, whistle `block.note_block.flute` at 0.7. **Particles,** 60 at most: motes in the low sun. Never `CHERRY_LEAVES`.
**Blocks, about:** seven isles, hollow, with crust and `WALL`, 65,000; crown, a shell of 15 clusters, 34,000; trunk, boughs and roots 12,000; 14 small trees and hedges 13,000; arches, walls, sundial, beds, roads 8,000; unseen lights 1,000. **Together 133,000** (limit 200,000): room for thicker boughs, if the picture wants them.
`isle` and `tree` of `GateConcept` are the pattern for shape and noise; use `Sculpt.hash`. `areas()` 3. `enemies()` 25. `lordReach()` 20. **Files:** `GateA2` (blocks, stage), `GateA2Garden` (isles, trees, roads, cuts), `GateA2Shapes`, `GateA2Mobs`, `GateA2Orrin`, `client/GateA2Art`, `assets/gatea2`. **Words:** `gatea2.name` The Held Blossom, `gatea2.lord` Orrin, the Last Gardener, `ga2_grafter` Grafter, `ga2_koi` Drift Koi, `ga2_ewer` Ewer, `ga2_topiary` Topiary, `ga2_espalier` Espalier, `ga2_orrin` Orrin. **Order.** 1 isles, tree, sky; stand at the entry and compare with the picture. 2 roads; walk both arrangements. 3 petals and drifts. 4 Grafter with catching. 5 Koi, Ewer, shoots. 6 Orrin, phase 1. 7 the cuts and roads that follow. 8 phases 2 and 3. 9 the ending. 10 the elites, hunt, hold, red. **If time is short,** leave out Hedge Up, Lattice, and the green crown. Never the landing.

**A builder must check**
1. No petal falls or lies anywhere before the ending: no `cherry_leaves` over air, no `pink_petals`, no particle. Except the one. No wool can be seen from the lawn or from the entry.
2. The way: no jump on any road, in both arrangements, also for a body 2.6 wide.
3. A hunter on a piece as it goes: one fall, one cost, never two. A creature on it is set on the lawn, no damage.
4. The Great Prune can be left in 44 ticks: from the middle 5.5 blocks (walking covers 9), from the south edge 10.5 (a run covers 12).
5. Nobody is thrown off the last lawn by one blow from its middle.
6. Catching never leaves anyone stuck: drift gone, catcher staggered, no way to it (over the edge: he lets it burst).
7. Orrin without gravity over the sky gets it back in every case: stagger, phase turn, death, no target. A phase that ends out there begins on the lawn.
8. Watering a shoot does not keep a group from being down, and a group is not down while a Grafter is about to come back.
9. Leaves laid in the fight are `persistent=true`; `pink_petals` are set without neighbour updates, or they drop. The ending's 10,000 leaf changes twice, and 18,000 blocks put back: frame rate; halve the speed if it stutters.
10. The art learns the ending and the red from `hall`'s state one frame late; it must not flicker, and must be reset when the hunter leaves.
11. Regalhart: its true id, that it can be spawned by code, stays on the isle, breaks no blocks, hides its own bar.

**What the base lacks,** none of it in the way:
- `safe(x, y, z)` does not know the stage, so ground that is cut away later stays "last safe ground". Handled in `fell`; a `safe(stage, x, y, z)` would be cleaner.
- `sky`, `fog` and `light` are not told about the ending, the twist or the red gate. Handled through `hall`'s state; a value from the stage to the art would serve every gate. The time limit's end is not known to the stage. The plan counts 19 minutes itself.
- A hold calls its first wave 8 seconds after the seal, however far the anchor is. Handled by letting that wave sleep.
- A Lord's blows throw 7 blocks always; small Lord's grounds need a number to set. The gate stone takes blocks only: no blossom can be hung on the ring.

## 16. Choices made
1. **"Nothing may land" is the rule of the fight,** not only the picture: strike a drift, and its keepers must catch it. The gate's own idea, and the Lord's best opening.
2. **The already pruned isle** in each arrangement shows what is coming. **He cuts three pieces** (west and east, then south). The last ground is 34 x 36. If that is too small, move the south cut to z -8.
3. **The pieces come home in the ending.** The other way: they drift off for good.
4. **He walks over the sky,** and in a hunt that is how he comes. No ambush out of the dark. **The side way is a choice:** leave the Topiary, and meet it again beside him.
5. **A hold defends a green sapling:** summer against spring.
6. **Creatures:** gardeners of grafted wood, koi in the air, a watering can that brings the dead back, a clipped boar, a tree off a wall. No bees, no moths, no glasshouse: they belong to other gates and to floor 8.
7. **He falls without a word,** and a tree in leaf stands there. **The sun sets and the crown turns green.** The gate ends not in loss but in summer. The darker way: leave the tree bare.
8. **Red** is crimson petals and Regalhart, and no fourth phase. All names are placeholders.

## 17. As built (2026-12-26)
Everything in sections 2 to 15 is there but for what is listed here. Measured without a game: 117,495 and 116,869 blocks; 20,128 carved boxes over all shapes. Both arrangements can be walked without a jump, and there is one connected way for a body 3 wide and 9 high (Orrin), 3 high (Topiary) and 5 high (Espalier).

**Left out.** Koi do not swim up the falls. A shoot does not burst under Burst on Death. No crickets in the ending: the game has no such sound (the bird is `entity.parrot.ambient`).

**Different.**
- **Place.** Pavement and lawn mix in patches, not in lines. Sixteen pillars, with arches between whole ones. The nursery has six beds of 9 x 5; its seedlings are carved. The still pool is `clear_ice`. The crown has two low boughs more and a middle. Two trees moved, D (-46, 0) and E (55, 2), and some creatures: Grafters B (-34, 37), C (44, 40), (44, 30), (54, 30), D (-53, 1), G (6, 19); second Topiary D (-61, -5), E (58, -10); second Espalier E (60, -21), D (-68, 5).
- **Drifts** hang at y +1.3, low enough for a sword. A drift waits up to 60 ticks longer for Orrin when he is on his way.
- **Red** has shapes of its own (`petalsred`, `driftred`), not a hall state. **Darkness** makes only the drifts glow, not roads or warnings.
- **The art** learns the ending and the time limit from the stage's `mood`, the red from the roll, the cuts from the hall's state.
- **Pieces** come back from the grid, not from a map of blocks taken: what hunters dug out of them is whole again.
- **Orrin** hunts them on whichever isle they are, but not on the entry lawn: then he waits on G. When Hold begins he waits on no isle and comes at once from the south. Phases that end while he is in the air turn when he has landed. His kick (the base's) still throws 7 blocks.
- **The Topiary** can be parried in its charge for the same 60 ticks as against a wall.

**Only a game can tell:** how it looks with real light, whether drifts are easy to strike, whether creatures find their way over the roads (their floor is barrier blocks), whether 34 x 36 is ground enough in phase 3, the frame rate when a piece goes and when the crown turns green, whether the Regalhart stays on its isle and hides its bar, and all numbers.
