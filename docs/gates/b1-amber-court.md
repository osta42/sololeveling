# Gate b1: The Amber Court

Rank B. 130 x 133 x 94 blocks. Lord: **Quessith, the Amber Queen**. Planned 2026-12-26; nothing built, nothing tried. Drawing: `b1-amber-court.svg` / `.png`. The look comes from `docs/shots/gates/worlds/4-amber-court.png` (`amberCourt()` and `queen()` in `tools/GateConcept.java`). All below is Claude's default, for the owner to change (section 17).  
**How to read the numbers.** Places are (x, z) from the middle: x east, z south, y 0 at hunters' feet in the Court. **C** is the middle of the Court, (0, -28). 20 ticks are a second. Health is in ordinary monsters of the level. Power is the share given to `swing` or `mark`: 1.0 is that creature's usual blow. Mark radii are the numbers given to `mark`, which lands a third wider.
## 1. In one paragraph
The hunters stand in the mouth of a hive as big as a town. It is warm, gold and very bright, and everything hums on one note. Straight ahead, through a six-sided arch, honey hangs in ropes as thick as trees. Far behind them, 113 blocks away, a crowned thing sleeps on a curtain of comb with eight glass wings folded round her. The way there goes through halls where stiff-collared courtiers pour, polish and seal. The floor has open cells of honey in it. Whoever steps in one can barely lift their feet, and that is just as true of the court. Off the main way lies a silent house where hundreds of royal cells were stamped shut **from the outside**. In the Court the Queen wakes and comes down with two glaives. She drinks from amber cells and heals; the hunters break the cells and the honey spreads over the floor. She dives, lands in it, and her wings stick. When she falls, all the honey in the hive comes down on her and sets. A last sealed cell opens, someone very small climbs out, and the roof opens for her. It is winter outside, and has been for a long time.  
**The story, told by things only.** A hive must let its old queen go when a new one hatches. This one would not. She had every heir sealed in, drank the jelly laid by for them, and shut the lid on the autumn. So it is still the last day of summer, and it cannot end. No book, no speech. Three things tell it: the seals are pressed from outside; frost stands on the outer side of the Lid; the seventh cell behind her throne is the only one she never drinks from.
## 2. The rule of the place: honey holds
One rule, for both sides. It is shown in the first hall by the first Cupbearer that bursts.
1. **Honey slows whoever stands in it.** Pools are real `honey_block` in the floor, so hunters and creatures are slowed and jump low by the game itself. No own effect is needed.
2. **What is stuck is struck harder.** A creature standing in a pool takes 25% more. The hunters get no such penalty; being slow is enough.
3. **The Queen flies over it.** It holds her only when a dive ends in a pool: section 9.
4. **Honey is made in the fight:** Cupbearers pour and burst, larders spill, half the Court's cells sink. It is always the players' choice where some of it lies.

Limits: never more than 35% of the Court's floor (23% with everything open). Poured honey keeps 3 blocks from the heart and the bridge heads, 2 from a full larder; a pour that would break this moves to the nearest free cell. The dry floor must stay in one piece.
## 3. Layout
All halls stand over one lake of honey, surface y -8. Every way is a floor or a slope of slabs; no jump is needed.

| Area | Middle | Size | y | Arr. | Purpose |
|---|---|---|---|---|---|
| **Doorstep** | (0, 56) | six-sided, 8 to a corner, 16 high | 0 | both | Way in at (0, 58). Safe. North side open: arch 18 wide, 16 high at z 48. A low wax rail |
| **Honey Canal** | x -11..11, z 8..48 | 22 wide, roof y 42 | -8 | 0 | No floor. Only the view |
| **Street of Wicks** | the same, floor z 14..49 | 22 x 35 | 0 | 1 | Area 1. Five candle stalls 4 x 4, 3 high, at (-9, 19), (-9, 30), (-9, 41), (9, 36), (9, 44) |
| **Pouring Hall** | 0: (-42, 36), 1: (42, 36) | six-sided, 16 to a corner, 20 high | 0 / 4 | both | Area 1 in 0, area 2 in 1. Three vats on its walls pour into three pools |
| **Nursery** | (-50, -4) | six-sided, 12 to a corner, 18 high | 5 | 0 | Area 2. Cradle cells in the walls, 40 small lights breathing |
| **Sealed House** | 0: (42, 36), 1: (-42, 36) | six-sided, 16 to a corner, 16 high | -3 | both | Side way. Royal cells in rows, all stamped. The elite, the Great Tap, the hidden thing |
| **The Court** | C | floor round, radius 27; wall 36 to 38 | 0 | both | The Lord's ground |
| **The Tongue** | x -5..5, z -3..5 | 10 x 8 | 0 | both | Balcony to the south, seen from the Doorstep |

**Lanes** are 7 wide and 8 high, arched, floor sloping no more than 1 in 3.
- **Arrangement 0, the West Way (153 blocks).** Doorstep west door, (-9, 54), (-27, 44), Pouring Hall; its north door, (-44, 20), up to the Nursery (-50, -4); down (-44, -18), (-43, -28); gate through the Court's wall at (-37, -28); **bridge 0**, 7 wide, x -38..-26 at z -28. Side way: Doorstep east door, (27, 44), down to the Sealed House (42 blocks).
- **Arrangement 1, the Street of Wicks (150 blocks).** Straight north onto the street; its east door at (11, 24), (26, 31), up to the Pouring Hall; its north door, (42, 18), down (35, 5); gate at (25.5, -2.5); **bridge 1**, 7 wide, from there to (19, -9). Side way: Doorstep west door to the Sealed House, the same hall turned to face east.
- **Lanes of the other arrangement are not built.** Where one would open, the wall is whole. The Doorstep, heart (0, 0, -28), chest (0, 0, -28) and entry (0, 0, 58) are the same in both.
- **The side way ends in the Sealed House.** Its reasons: the Great Tap (section 8) and the hidden thing. The purge does not ask for it.

**The Court's fittings**, all relative to the concept picture:
- Seven bulbs of amber on wax stalks, stalk 3.4 to 6 high, bulb 3.6 wide and 5 high. **Six are larders:** L1 (22.9, -20.9), L2 (22.7, -35.7), L3 (13.8, -47.6), L4 (-14.4, -47.2), L5 (-22.9, -35.1), L6 (-22.7, -20.3). They are lit. **The seventh, (0, -52), is dark brown,** capped with a gilt six-sided seal.
- **Four pools from the start,** six-sided, 3.7 to a corner: (12, -34.9), (-12, -21.1), (0, -41.9) which is the **throne pool**, (6, -10.7).
- **Six cells that sink at half health:** (18, -24.5), (-18, -31.5), (-6, -10.7), (-12, -41.9), (0, -21.1), (12, -41.9). Their rims are gilt from the start, so a careful hunter can see it coming.
- Rim: a kerb half a block high, so nobody walks off by accident. A throw can still carry one over it.
- Five hanging combs. The throne comb, (0, -58), 12 wide, y 10 to 52: she sleeps on it. The others, y 24 to 62, at (-24, -48), (22, -50), (-28, -34), (28, -36). None is over the line of sight.
- Honey ropes from roof to lake, 1 to 1.6 thick, all outside the rim: at 33 from C, bearing 20, 75, 140, 215 and 300 degrees from north; two more in the canyon at (-8, 10) and (8, 11).
- **The Lid**, a six-sided wax hatch 10 wide in the roof at y 67. Frost and a white-blue shine at its edges. The same hatch, 7 wide, sits in the roof of every hall: the **shafts**.

**From the Doorstep** (eyes at y 1.6, looking north). *Near:* the arch, a rail, dripping wax. *The fight:* the canal of honey with ropes falling into it, or the street with its candles. *Far, 113 blocks:* the Queen asleep on the hanging comb behind the throne, feet at (0, 14, -55), lit from below by seven lamps, exactly in the middle of the arch.  
**Falls.** `fallBelow()` -5, `fallCost()` 0.10: the hunter is taken back before touching the lake. `safe()` false for y under -4 and on anything over y 6.
## 4. Drawing
[b1-amber-court.svg](b1-amber-court.svg): both arrangements to scale, long section, the Court in the fight, creatures beside a hunter, the ending in six pictures.
## 5. Materials and light
| Part | Blocks |
|---|---|
| Court floor | Six-sided cells, 4 to a corner (grid: x = 6i, z = -28 + 6.93j, odd columns half a step on). Fill by cell: `honeycomb_block` 50%, `waxed_cut_copper` 25%, `orange_terracotta` 25%. Joints 1 wide: `brown_terracotta`. One cell in nine: `ochre_froglight` in its middle block |
| Pools | `honey_block` at y -1 on `shroomlight` at y -2, so they glow; rim `waxed_copper_block` |
| Walls, seen side | A shell 1 thick, cell by cell: `brown_terracotta` 35%, `stripped_spruce_wood` 25%, `honeycomb_block` 25%, `shroomlight` 8%, `black_terracotta` (open cells) 7%, 2 blocks deep. Neighbouring cells of a kind clump (value noise, as `n2` in the concept) |
| Lanes, Doorstep | `honeycomb_block`, `waxed_cut_copper` and slabs, a runner of `yellow_terracotta` 3 wide |
| Street stalls | `stripped_spruce_log` posts, `honeycomb_block` counters, `candle` in clusters, roof `waxed_cut_copper_stairs` |
| Nursery | walls lighter: `smooth_sandstone`, `honeycomb_block`; cradles `white_wool` behind drawn wax film |
| Sealed House | walls `dark_oak_planks` and `brown_terracotta`, caps drawn; floor `mud_bricks`. The only dim hall |
| Lake | `honey_block` at y -8 on `orange_terracotta`; one in 14 underneath is `shroomlight` |
| Underside of floors | cones of `honeycomb_block` and `brown_terracotta`, 12 deep, hollow |

- **Accent: honey gold `#ffa828`.** The seasons are the plot: everything warm is hers, everything blue-white is outside. **Light:** glowing cells; pools; larders (drawn, plus `UNSEEN` at 15 beside each); `UNSEEN` 11 at y 4 on a 7-block grid over every floor; candles 12.
- **Warnings must not be gold.** On the ground they are **white with a red edge, `#fff4e8` over `#ff3b1e`**: `mark` gets `0xFF3B1E` and draws the red edge, already a third wider than its number; add a white ring at half that radius, where the blow is full.
- **Air:** no open sky. `fog()` `#5a3208`, near 40, far 190. `sky`: `dome(0x3A1E04, 0x5A3208, 0x7A480E, 0x5A3208, 0x3A1E04)` only as backing. `light`: red 0.70 + 0.45 lit, green 0.52 + 0.42 lit, blue 0.32 + 0.34 lit.
- **After the ending:** fog `#aebdd0`, near 60, far 260; light 0.62 / 0.68 / 0.80 + 0.35 lit, over 60 ticks. The art reads the state of the prop `hall` (0 summer, 1 winter) and keeps it in a static field for `fog` and `light`; `begin` starts at 0.
## 6. Carved models
| Shape | Size (blocks) | Count | What moves | Boxes |
|---|---|---|---|---|
| `hall`: six-sided rims of all walls (each edge once, 3 bars a cell), arches, honey ropes, vats, stalls' fittings, kerb | all | 1 | Ropes creep down; 40 Nursery lights breathe | 9,000 |
| `comb`: hanging comb, 11 cells wide | 24 to 38 high | 5 + 2 in the canyon | Hardly sway; one can fall | 420 |
| `larder` | 3.6 x 9 | 6 | Level sinks, cracks (state = blows taken), empty | 90 |
| `seventh`: the last cell; its cap, and the young queen inside | 3.6 x 9 | 1 | Cap falls, she climbs out | 150 |
| `lid`: six wax leaves with frost | 10, 7 in halls | 1 to 4 | Trembles, opens like a flower | 60 |
| `sleeper`: Quessith asleep, seen far off | 7 x 6.5 | 1 | Breath, one antenna | as the Queen |
| `queen` | 7 high, wings 6.5 | 1 | All: section 9 | 480 |
| `kept`: the block of set amber with her in it | 8 wide, 9 high | 1 | Grows, sets | 560 |
| `usher`, `cupbearer`, `chandler` | section 7 | up to 6 | All | 130, 120, 190 |
| `sealer` | 3.6 high | 1 or 2 | All | 340 |
| `caps`: the stamped caps of the Sealed House | walls | 1 | None | 700 |
| `crooked`: the cell of the hidden thing | 2.2 | 1 | Taps, opens | 60 |
| `tap`: brass wheel on a honey pipe | 2.4 | 1 | Wheel turns, pipe goes pale | 80 |
| `opencell`: what a hold defends | 3 x 4 | 0 or 1 | Glow and size by what is left | 130 |
| `swarm`: 300 gold sparks with wings, in 12 bones | up to 60 high | 1, ending only | Streams up | 600 |

Together about 13,500 boxes (limit 24,000). In view in the Court: at most 23 models, 9 moving. `reach`: comb, kept, swarm, sleeper 130; larder, lid 90.
New materials (from the concept tool, in the gate's own class): `WAX`, `WAXD`, `HONEY`, `HONEYL`, `CHITIN`, `GILT`, `WING`, with the same colours.
## 7. Creatures
Three kinds and an elite, 19 in all for one hunter. All are courtiers: black chitin, gilt edges, wax collars. Not one is a plain bee.
### Usher (soldier; health 1.0, damage 1.0, speed 0.29). Job: flank
**Look.** 2.2 high, upright and very thin, waist like a wrist. A stiff cream collar wide as its shoulders. Two wings hang behind like coat tails. A needle-cane as long as its arm. From 30 blocks: a collar and a needle. Hitbox 0.7 x 2.1. **Asleep:** in pairs, bowed to each other.
**Behaviour.** Circles at 5 blocks, evenly spread with the other Ushers; one at a time goes in (a stage-wide turn, 25 ticks between them). It walks round pools. **If its hunter stands in honey, the turn is dropped: two come at once.**

| Attack | Act | Warning | Reach | Power | Rest | Answer | Parry |
|---|---|---|---|---|---|---|---|
| Needle | 10 | Cane drawn back level at the eye, tip flashes, a thin "ting", 13 ticks | lunge to 3.6, 50 degrees | 0.7 | 40 | Parry: it stumbles past, open for 25 ticks | Yes |
| Coat tails | 11 | Bows low, wings buzz, ring where it will land, 14 ticks | flits over the hunter's head, 6 blocks, lands behind; then sweep 2.6, 160 degrees, 8 ticks after landing | 0.6 | 90 | Turn round, or walk on | Yes |
| Last service | 12 | Below 30% health, once: straightens, throws the cane away, abdomen forward, long rising whine, 24 ticks | run 0.5 a tick for at most 30 ticks, touch 1.4 | 1.2, **Venom 2** | - | Strike it down first, or parry. **It dies of it either way,** 20 ticks later | Yes |

**Sounds.** `block.amethyst_block.hit` 1.9; wings `entity.bee.loop_aggressive` 1.6. **Death.** Folds at the waist in a bow and does not come up. 24 ticks.
### Cupbearer (weak; health 0.7, damage 0.9, speed 0.23). Job: shoot, burst
**Look.** 1.9 high, 1.5 wide. Nearly all of it is a clear belly full of honey, in which light swims; short black limbs; a small worried head; a long gilt ladle. From 30 blocks: a walking lamp. Hitbox 1.3 x 1.8.
**Behaviour.** Keeps 7 to 11 from the hunter, behind a Chandler if there is one. Its belly empties with each pour and shows how much is left (three pours, then it must stand 80 ticks at a vat, a larder or any pool to refill).

| Attack | Act | Warning | Reach | Power | Rest | Answer | Parry |
|---|---|---|---|---|---|---|---|
| Ladle | 10 | Swings the ladle back, honey stretches, 18 ticks, ring | throw 5 to 13, mark 1.7 | 0.6; leaves a pool of radius 1.8 for 200 ticks | 70 | Leave the ring | No, from above |
| Top up | 11 | Lifts the ladle to an ally within 8, gold thread, 30 ticks | - | ally +10% health, or a Chandler's plate made whole. Not on Lord or elite | 160 | Any hit on it stops it | - |
| Shove | 12 | Belly pulled in, 14 ticks | 2.4, 120 degrees | 0.5, throws 5 | 60 | Step back, or parry: it falls on its back for 40 ticks | Yes |

**Death: it bursts.** 16 ticks of swelling and a rising gurgle, then a pool of radius 3 for 300 ticks and a splash, 0.4 within 3, to hunters only. **Creatures in the splash are stuck: no walking for 40 ticks.** So it is a weapon: kill it among its friends. Sounds: `block.honey_block.slide` 0.7, burst `block.slime_block.break` 0.5.
### Chandler (heavy; health 2.2, damage 1.4, speed 0.20). Job: guard
**Look.** 2.5 high, broad and stooped, five candles burning along its hump. Before it a six-sided plate of pale wax as big as a door, seal pressed in the middle. From 30 blocks: a lit wall. Hitbox 1.6 x 2.4.
**Behaviour.** Stands between hunter and Cupbearer. Turns 4 degrees a tick, **2 in honey**. The plate stops 70% of a blow from 80 degrees to each side ahead. It breaks after it has stopped 15% of the Chandler's health, in three stages with cracks. Without it the Chandler is 30% faster and only sweeps.

| Attack | Act | Warning | Reach | Power | Rest | Answer | Parry |
|---|---|---|---|---|---|---|---|
| Door | 10 | Digs in, plate tilts, candles flare, 20 ticks, lane | shoves 5 forward, 2.4 wide | 1.1, throws 7, **Dent** | 80 | Out of the lane, or parry: the plate loses a stage | Yes |
| Wax wall | 11 | Beats the plate on the floor twice, 26 ticks, line of light | a wall of 5 x 2 blocks, 3 ahead, for 160 ticks | none | 240 | Walk round it; three blows break it | - |
| Hot wicks | 12 | Hump raised, flames turn white, 22 ticks, three rings round the hunter | marks 1.4, up to 10 away | 0.6 each, **Burn** on one | 150 | Stand between the rings | No |

Wax wall is a prop with `WALL` blocks set and taken away by the honey helper (section 14); it never closes a door or a bridge, nor stands within 3 of a hunter. **Death.** The candles go out one by one, then it sinks into its own wax. 34 ticks. Sounds: `block.candle.extinguish`; the plate `block.deepslate.hit` 0.6.
### The Sealer (elite; health 7, damage 1.7, speed 0.24; yellow bar). Jobs: grab, leap
**Look.** 3.6 high. A long body under a mantle of poured wax, drips for a hem. **No face: a smooth cream oval, and in it a red seal.** In one hand a stamp on a pole, red-hot, as big as a hunter's chest: a crowned hexagon, the same as on every cap here. From 30 blocks: a pale robe and one red square. Hitbox 1.4 x 3.5. **Asleep:** at work, pressing a cap that has long been shut.
**Behaviour.** Slow, tidy, never turns its head. Every third step it presses the pole on the floor and leaves a glowing print. Keeps within 24 of the tap.

| Attack | Act | Warning | Reach | Power | Rest | Answer | Parry |
|---|---|---|---|---|---|---|---|
| Stamp | 10 | Pole high overhead, seal turns white, 24 ticks, ring | up to 6 away, mark 2.2; the print burns 60 ticks | 1.5, **Burn** | 60 | Leave the ring; the stamp sticks for 30 ticks: strike | No, from above |
| Cross stroke | 11 | Pole drawn back at the hip, 18 ticks, then again 12 after | 4.6, 150 degrees, twice | 0.8 and 0.9 | 50 | Parry both: it staggers | Yes |
| **Sealed** | 12 | Left hand opens, wax runs from it, lane 5 long, 22 ticks | lunge to 5, 1.6 wide | 0.5, then the hunter is **sealed in a wax cell** for 40 ticks (`Holds.seize`, 1.6 ahead, 0.2 up); then the stamp on the lid, 0.9 | 200 | Parry or dodge: no hold. A friend's blow breaks it. Alone: it ends by itself, and the Sealer is open for 40 ticks after | Yes |
| Drip | 13 | Below half: shakes its mantle, 26 ticks, five rings within 8 | marks 1.3 | 0.6 each; small wax lumps stay 80 ticks and block its own way too | 180 | Between the rings | No |

**Death.** The mantle goes soft and runs down; under it there is a very old, thin courtier. It sets the stamp down, neatly, and lies beside it. 50 ticks.
### How they work together
- **Cupbearer and Usher:** the pool holds the hunter, the needles come. **Cupbearer and Chandler:** the wall stands, the cup mends it.
- **The players' answer is the same honey.** Throw or lure a Chandler into a pool: it turns at half speed, and everything there takes 25% more. Burst a Cupbearer beside two Ushers: both stand still for two seconds. At most 2 pools of each living Cupbearer, 5 in all. The oldest goes first.
## 8. The fight, for each clear
"Awake" never goes over `stage.most()` (6 for one hunter): a group that would break this wakes its last ones as others fall. Numbers are for one hunter; use `stage.count(n)`.
### Purge (13 minutes)
| Time | Group | Arrangement 0 | Arrangement 1 | Wakes when |
|---|---|---|---|---|
| 0:00 | - | Doorstep. The hum. Look north | the same | - |
| 0:40 | **1** (6) | Pouring Hall: 3 Ushers, 3 Cupbearers | Street of Wicks: 4 Ushers, 1 Cupbearer, 1 Chandler | hunter within 14 of the hall's middle, or on the street past z 44 |
| 2:30 | **2** (6) | Nursery: 3 Ushers, 1 Cupbearer, 2 Chandlers | Pouring Hall: 2 Ushers, 3 Cupbearers, 1 Chandler | hunter in the hall |
| 5:00 | **3** (4), side way | Sealed House: the Sealer, 3 Ushers | the Sealer, 2 Cupbearers, 1 Usher | hunter within 12 of it |
| 7:30 | Lord | the Court | the Court | groups 1 and 2 down, hunter within 18 of the heart |
| half her health | **4** (3), attendants | 2 Ushers, 1 Cupbearer | 1 Usher, 1 Cupbearer, 1 Chandler | phase two, on the Tongue |

- **First lesson.** In group 1 one Cupbearer stands apart by the door with its back turned, two Ushers bowing beside it.
- `areas()` is **2**. The gate to the bridge is closed in `begin`, in a purge only, by a wax film (7 x 8, prop and `WALL`); `opened` melts it in 40 ticks: it runs down like a candle. Group 3 is never required.
- **The Great Tap** (0: (52, 30), 1: (-52, 30)). Once group 3 is down it can be struck: 3 blows. The wheel spins, the pipe goes pale, and in the Court **larders L1 and L2 stand empty**, each over a pool. Whoever passes it by meets a Lord with two more meals. This is the side way's price and its reward.
### Hunt
- `begin` puts half: group 1 has 3, group 2 has 3, group 3 the Sealer and 1 Usher, 2 attendants at half health: 10. All ways and the Court are open.
- **`ambushes()` is false: she has her own way, the shafts.** She starts in the Court. If no hunter is there she drinks (Sup, section 9) as soon as she is below 90%; then, every 25 to 35 s, she picks the hall with most hunters in it.
- **Sign, 50 ticks:** the hum deepens, the hatch in that roof trembles, wax dust falls in a ring, a cold white line shows round the hatch. She drops through it with Royal Descent. She enters halls only: Doorstep and lanes are too low, and there she never strikes. In a hall she uses Reap, Sting, Descent. After losing 15% of her health there, or 40 s, she leaves by the shaft (18 ticks, can still be hit), goes to the Court and drinks.
- **So hunt her larder first.** The Court is open: every larder broken is a meal she will not have. With none left, or at half health, she stays in the Court, and phase two plays there. Server: leaving and coming are a `teleportTo` between the two hatch points while she is above the ceiling.
### Hold (5 waves; 6 in a red gate)
- **The Open Cell.** One royal cell was never sealed. In it something small is asleep and glowing. Arrangement 0: Pouring Hall, (-42, 0, 36). Arrangement 1: on the Street, (0, 0, 30). `anchor` returns these; the prop `opencell` shows how much is left by its glow. The waves come to seal it.

| Wave | Who (19 in all) | From |
|---|---|---|
| 1 | 3 Ushers | north |
| 2 | 2 Ushers, 2 Cupbearers | north and side |
| 3 | 2 Ushers, 1 Cupbearer, 1 Chandler | north, side |
| 4 | 2 Cupbearers, 2 Chandlers | all |
| 5 | the Sealer, 1 Usher, 1 Cupbearer, 1 Chandler | side; the Sealer from the north |
| 6, red | Frostmaw (section 11); without it 2 Ushers, 2 Chandlers | north |

They climb out of dark wall cells and drop on a wax thread (20 ticks, as `WAKE`). Points, arrangement 0: north (-44, 24), east (-31, 40), south (-42, 47). Arrangement 1: north (0, 16), east (9, 26), west (-8, 46).
- **Then the Queen comes through the shaft** (on the Street: down the canyon). There are no attendants in a hold. Three larders stand here instead of in the Court: 0: (-50, 26), (-34, 46), (-55, 36). 1: (-8, 24), (8, 29), (-8, 36). The prop is the same, 6 blows as ever.
- **She never lingers at the cell.** Her walking keeps 5 blocks from it. But **Sup** may choose the cell instead of a larder: she stands 2.5 from it for at most 60 ticks. The base takes 5 points each half second, so at most 30 of 100. What breaks Sup breaks this.
- The Street has pools at (0, 20) and (4, 40), only in a hold, laid in `begin`.
### Twists
| Twist | Here |
|---|---|
| Darkness | The wall cells go dark. Larders, pools, candles, bellies and the red seal still glow: the place can be read by them. The Chandlers become the best lamps |
| Double elites | A second Sealer: in group 2 in place of a Chandler; in a hold in wave 4 |
| No natural healing | Whoever breaks a larder is healed 8% once |
| Time limit (17 min) | **The lake rises** from y -8 to -5.5 as time goes (drawn sheet, `lake` in `hall`); at 3 minutes left the ropes thicken and the hum climbs a tone. No damage |
| Burst on death | Cupbearers burst twice: their own at once, the blast a second later at the same place. Honey marks where not to stand |
## 9. Quessith, the Amber Queen
**Look.** The picture's outline, scale 0.9 of its units: **6.1 from crown tips to the last ring, the sting 0.9 more, wings 6.5 across.** Thin black body with a gilt breastplate and three amber clasps. Eight glass wings in four pairs, longest above. A fan of a ruff behind the head, a crown of seven points, two bent antennae. A long abdomen of six rings, black, gilt and amber by turns, curling back under her. Two arms with **glaives longer than a hunter**; two more folded before her as if in patience. Amber eyes, no mouth to be seen. From 40 blocks: a crown, a cross of eight wings, a hook.
**Numbers.** `GateLord.lord(Rank.B, 1.6, 0.27)`: 32 ordinary monsters of health; 2 phases. Hitbox 2.0 x 5.6, from 0.6 above the floor: her body can always be reached with a sword. Bar yellow.
**How she moves.** She never walks. No gravity, moved by hand: she glides at 0.26 a tick, 0.6 above the floor, leaning into it, and circles her hunter at 5 to 7. Wings blur when she speeds up. Between attacks her second pair of hands turns the honey on a glaive's edge. **When hurt she does not flinch; the wax lights nearest to her do.** `kicks()` stays on: her answer is the sting, backwards.
### The moment: she comes down (purge)
| Second | Seen | Heard |
|---|---|---|
| 0 | A hunter is within 18 of the heart. All seven lamps dim | The hum stops on a half note |
| 1.0 | High on the comb behind the throne an eye opens, then the other | One dry click |
| 1.8 | The eight wings unfold, a pair at a time, and light passes through them on the whole floor | Glass sliding on glass |
| 3.0 | She lets go and sinks, sting first, to (0, 0, -44). The lamps come up again, one after the other, left to right | The hum, now hers, a fifth lower |
| 4.2 | The sting's tip touches the throne pool. One ring runs over the honey. She draws both glaives | Two long notes of metal |
| 5.0 | She may be hurt, and the fight begins | - |

`lord()` puts her at (0, 14, -55) and takes `sleeper` away; `waking()` 100. She is moved along the curve in `always` during `WAKE`.
### Phase one: The Audience (100% to 50%)
| Attack | Act | Warning | Reach | Power | Opening after | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|---|
| **1. Twin Reap** | 10 | Both glaives crossed at the shoulder, edges lit, 18 ticks; second cut 14 after, other way | 4.8, 140 degrees, moves in 2 | 0.9, 1.0 | 24 ticks; **both parried: 50, and she drops to the floor** | Parry, or step in behind the first cut | Yes | - |
| **2. Sting** | 11 | Abdomen swings forward under her, tip drips, thin lane 9 long, 22 ticks; stops turning for the last 6 | 9 straight, 1.6 wide | 1.3 | sting stuck in the floor 36 ticks | Out of the lane; or parry: sting stuck 50 | Yes | Venom |
| **3. Royal Descent** | 12 | Rises to y 9 in 16 ticks, wings folded; ring follows her hunter 24 ticks, 8 ticks behind them, then stands still **16 ticks (34 if they stand in honey)** | mark 2.9 | 1.6 | **On dry floor: 30 ticks. In a pool: mired, below** | Run past or across a pool: the ring lags and stops on it | No, from above | - |
| **4. Sup** | 13 | Turns her back, glides to the nearest full larder, 20 ticks of a gold thread | drinks up to 80 ticks | heals 1.25% each 20 ticks, 5% at most; empties that larder | **Stopped: 45 ticks** | Break the larder, or strike her for 4% of her health meanwhile | - | - |

- **Mired.** If the middle of the ring lies in a pool, her wings stick to it, spread out flat. **80 ticks** on the floor, 25% more damage, pulling free one pair at a time (this shows how long is left: four pairs, 20 ticks each). Not again for 12 seconds; until then she shakes the honey off in 20. The pool is dry for 15 s after.
- **Larders.** 6 blows of any strength each. State 0 to 6 shows cracks, then it bursts and leaves a pool of radius 3 at its foot for good. A drunk one is empty and dull, breaks at a touch and leaves none: **breaking early gives a trap, breaking late gives nothing.** She sups at most every 30 s, not before 40 s, only below 90% of what she had when the phase began, and never heals past that mark. With no larder left she cannot heal: she is never unkillable.
- **For a party:** Sup splits them well: some strike her, some break the cell. Alone both work too.
### The turn (at half; 60 ticks, nothing hurts anyone but the marked combs)
She shrieks and beats all wings; candles and lights go flat. The six gilt-rimmed cells glow white for 40 ticks, then sink: honey wells up in them. Three pieces of hanging comb fall at (-9, -34), (9, -20) and (0, -14), each in a ring of 2.2 with 40 ticks' warning (0.8), and stay, 3 wide, 1 thick, 4 high: **cover**. The attendants come over the Tongue. Any hunter standing in a sinking cell is only slowed.
### Phase two: The Decree (50% to 0)
All of phase one, 15% shorter rests, and two new ones:

| Attack | Act | Warning | Reach | Power | Opening after | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|---|
| **5. The Decree** | 14 | Points a glaive at one hunter; a small crown of amber light stands over their head, 30 ticks. Then a rope of honey falls on them every 18 ticks, **five times** | each: ring 14 ticks before, mark 1.8 | 0.7 each; each leaves a pool, radius 1.8, 240 ticks | she hangs still, glaive out, for the whole of it (about 5 s): **the others strike** | Keep walking, and choose where the honey lies. Alone: circle close round her and strike between ropes | No | - |
| **6. Gale of Wings** | 15 | Flies to the rim opposite most hunters in 30 ticks, wings spread wide, white streaks along the floor, 24 ticks more | a fan of 34, 70 degrees, 40 ticks | 0.15 each 10 ticks; pushes 0.35 a tick; who stands in a pool or behind a comb or a stalk is not pushed | wings hang, she sinks to the floor: 50 ticks | Behind a fallen comb; **or stand in honey: it holds you** | No | Unmoored at the end, if carried 8 blocks |

Never Gale and Decree together, never either within 6 s of a Descent. Gale skips if nobody is 6 or more away.
- **Below 20%:** the ruff hangs loose, one crown point has gone, she sups no more, and Descent comes twice in a row, the second with 24 ticks of warning.
- **Order of choice when `gap` is 0:** Sup if allowed; Gale (cooldown 28 s); Decree (24 s, at the hunter who hurt her most); Descent (14 s; if a pool lies within 5 of the hunter, 60% likely, else 35%); Sting if 4 to 9 away; Reap if nearer; else glide closer. Rests: 26 ticks after a light one, 40 after a heavy one.
- **Stagger** ends any move except the plunge itself; she then comes down gently to 0.6. After every move, however it ends, one method `settleDown()` gives her height, speed and flags back.
- **Death.** `dying()` 40: glaives fall, she hangs by her wings, light running out of the rings from the crown down. The ending begins at tick 0 of it (section 12).
## 10. How the place joins in
The pools (hers and yours), larders that become traps, cells that sink, combs that fall and shelter, wind across the rim, the lake that rises. Outside the Court: vats refill Cupbearers, stalls give cover, and a Chandler's door seals the Nursery's narrow entrance (7 wide) if one lets it.
## 11. The red gate
- **Third phase, "The Last Audience":** thirds instead of halves; the turn above comes at two thirds, the new one at one third. All lamps still full go out except the Seventh. She lands for the first time and stands on her sting, taller, wings raised like a gown. Rests 15% shorter once more.
- **7. Kept** (act 16; warning: all four arms open, 26 ticks, lane 7 long). Glides 7 forward, 2 wide, 0.6; if it lands `Holds.seize` for 36 ticks, 2.2 ahead, 1.4 up; honey closes round the hunter; then thrown 8 at the Seventh Cell, or at a friend, 0.8. Parry it or leave the lane; a friend's blow frees. Miss or parry: 50 ticks open. Every 20 s.
- **Guest: Frostmaw** (`mowziesmobs:frostmaw`) in the side way: **the winter she has kept out.** The Sealed House has a breach in its outer wall, 9 wide; drifts of `snow_block` and `snow` for 12 blocks round it; Frostmaw sleeps there in place of the Sealer, who stands in group 2 instead of a Chandler. It counts for nothing in a purge. In a red hold it must **not** be put down in `begin` (the waves wait until nothing is alive): it comes as the whole of wave 6. If the mod is missing, or Frostmaw breaks blocks or leaves its place: a second Sealer stands there (in a hold the wave named above). Everything is redder: fog `#6a2408`, honey a shade darker. Six waves in a hold. Spoils as the base does it.
## 12. The ending: she is kept
`endingTicks()` 240. Nothing here can hurt or trap: honey that falls near a hunter slows nobody (pools set first).

| Second | Seen | Heard |
|---|---|---|
| 0.0 | Creatures are gone. The Queen hangs in the air, wings slack, and is drawn backward, softly, to the **throne pool** (0, -41.9) | The hum stops. For the first time it is quiet |
| 1.5 | She looks up at the Seventh Cell. The folded pair of hands opens | One slow drop, falling |
| 2.0 | All ropes of honey swing toward her as if poured. A column comes down from the roof on her, 3 wide | A long pour, deep |
| 3.0 to 4.4 | It rises round her from the sting to the crown, a clear six-sided block 8 across and 9 high. Before it closes she draws her wings round herself, as she slept | Bubbles, slower and slower |
| **4.5** | **It sets.** In one tick a pale wave runs out from her: every pool, the lake, every rope turns from gold to milk-gold and stops. Larders cloud over | One clear crack, as of ice, and its echo from every hall |
| 6.0 | On the Seventh Cell the gilt seal slips, hangs by a thread, falls | A small coin on a floor |
| 6.6 | Someone climbs out, no longer than a hand, wet wings, a crown like a crumb. She flies to the amber and sits on it, before the great face, for one second | Tiny feet. A very high hum, one voice |
| 8.0 | She goes straight up. The Lid opens like a flower before she touches it. White daylight falls through in a column, and in every hall through its own shaft | The Lid's six leaves; then wind, outside, wide |
| 8.6 | From all the dark cells of all walls the court comes out, small now and only gold sparks, and streams up after her | Hundreds of voices on her note, going away |
| 10.0 | The wax lights go out, from the floor upward, ring by ring. The colour of the air turns from amber to blue-white | Soft, like candles pinched |
| 11.0 | It snows through the Lid. The first flake lands on the amber and does not melt | Nothing but wind |
| 12.0 | The chest has risen at the heart, a little snow on it | the base's own sound |

- The chest is 14 from the amber, so nobody meets one inside the other. She stays there while hunters are in the gate: one can walk round her and look.
- **If she falls elsewhere** (hunt, hold), the block closes where she fell, moved to at least 5 from chest, anchor or a door; the shaft over that hall does what the Lid does; the Seventh Cell's part (6.0 to 8.0) is played by the Open Cell in a hold, and left out in a hall in a hunt. In a hunt or hold the wax film is never put up, so the way to the chest is open; lights along it stay on until 12.
- Honey to set honey: `honey_block` of pools, shown lake sheet and spills to `smooth_sandstone` within 24 ticks, from her outward, 3 rings a tick.
## 13. The hidden thing: the crooked seal
- In the Sealed House about 90 caps bear the seal, all exactly upright. **One is turned by 20 degrees,** has a hair crack, and lies at knee height: in the wall, arrangement 0 at (48, 49), arrangement 1 at (-37, 23). Every 9 seconds, if nothing is awake within 20: **three taps from inside,** soft, `block.amethyst_cluster.step` at 1.8, volume 0.35, heard within 9.
- Touched or struck: it falls open. A second small queen, asleep on a folded leaf, wakes, looks, and settles on the finder's shoulder as a spark of gold with wings. `stage.find(hunter)`. She changes nothing in the fight. **At second 8.0 of the ending two go up, not one.** That is all, and nothing says so. No marker, no line, no quest.
## 14. The gate stone, sounds, building
**Gate stone.** Ring radius 5.4 (the base's). `stone()`: `honeycomb_block`, `waxed_cut_copper`, `ochre_froglight`. `leak()`: `FALLING_HONEY`. Colour `0xE8A83A`. Wish, not needed: warm light on the snow or grass round it, and no snow within 6 blocks.  
**Sounds,** all the game's own:
- **The hum** under everything: `block.beacon.ambient` at 0.6 every 70 ticks from C, volume 6, and `entity.bee.loop` 0.5 soft in the halls. It falls a tone per group cleared, stops at the moment, is hers in the fight, and ends at second 0. **Queen:** Reap `item.trident.throw` 0.7 and `block.amethyst_block.resonate`; Sting `entity.bee.sting` 0.5; Descent `entity.ender_dragon.flap` 1.5 rising, landing `entity.generic.explode` 1.4 or, in honey, `block.honey_block.fall` 0.5; Sup `item.honey_bottle.drink` 0.6; Decree `block.bell.resonate` 1.4; Gale `entity.breeze.wind_burst` 0.6; turn `entity.phantom.death` 0.6.
- **Place:** drips `block.pointed_dripstone.drip_water` 0.6; set honey `block.glass.break` 0.5 with `block.calcite.place` 0.6; Lid `block.beehive.shear` 0.5; winter `item.elytra.flying` 0.4, very soft. **Air:** at most 60 particles near a hunter: gold motes (`wax_on` rarely, dust `#ffcf70` often) drifting **toward the Queen**; `falling_honey` under ropes. After the end `snowflake`.

| Part | Blocks, about |
|---|---|
| Court wall and roof, 1 to 2 thick, y -14 to 67 | 38,000 |
| Court floor, kerb, underside, pools | 8,500 |
| Lake, two layers, Court and canyon | 10,500 |
| Canyon walls, roof, arch | 9,000 |
| Three halls (0) or two halls and the Street (1) | 27,000 / 24,000 |
| Lanes, bridge, gate | 6,000 |
| Doorstep, lights, fallen-comb places | 5,000 |
| **All** | **104,000 / 101,000** (limit 160,000) |

**Room** x -65..65, y -14..80, z -67..66. `sight()` 10 chunks. `lordReach()` 18. `enemies()` 19.  
**From the base:** all of `GatePlan`, `GateLord`, `mark`, `swing`, `Holds`, `Wounds`, `FloorProp` as they are.
- **One helper, `GateB1Honey`:** `pour(x, z, radius, ticks)`: sets `honey_block` at floor height only where the plan's own floor lies, remembers what was there, gives it back after `ticks` (0: never). `in(x, z)` asks its own table, not the world, so a hunter's digging or building cannot take away the rule. Every 10 s it mends pools that were dug out, never under a hunter's feet. `begin` clears all. Wax walls, films and fallen combs go through the same memory.
- **25% more in honey:** in the creatures' shared parent `GateB1Courtier.hurt`, and in the Queen's while mired. **One cell function** `cell(u, v, r)` gives a wall point its cell. `build` colours blocks with it and `hall` draws the rims with it, so both always agree. Doors, arch and hatches are cut out in both by the same test. **Files:** `GateB1` (plan, fight, ending), `GateB1Place` (blocks), `GateB1Shapes`, `GateB1Honey`, `GateB1Court` (three kinds, Sealer), `GateB1Queen`, `client/GateB1Art`.

**Hard parts.** **The walls.** Six-sided cells must read as comb and not as noise. Build 20 blocks of wall first and look at it with shaders. Cells 2.95 to a corner in the Court, 2.0 in halls. **Honey blocks have a frame inside and are see-through:** check that a wide pool does not look like a grid. If it does, draw a sheet over it and keep the blocks beneath. **Her flight.** All by hand: rise, plunge, glide round larders and combs, never beyond the rim but for Gale. Check every broken-off move. **The amber block:** clear enough to see her, solid enough to believe. Draw her inside first, then the block with a faint fill and bright edges. **Bright and gold everywhere:** warnings must win against it.  
**Order.** 1 cell function, 20 blocks of wall. 2 Court, canyon, Doorstep: the view. 3 halls, lanes, both arrangements. 4 honey helper. 5 Usher, Cupbearer, Chandler. 6 Queen phase one, larders. 7 turn, phase two. 8 Sealer, tap, hidden thing. 9 ending. 10 hunt, hold, red. **If time is short,** leave out the wax wall, then the Nursery's lights, then the time-limit lake. Never the amber or the snow.
## 15. What the base lacks for this gate
1. **A touched thing does not say how it was touched** (hand or weapon, how hard). Larders therefore count blows. Enough for this plan.
2. **A hold's first wave comes 8 seconds after the seal,** wherever hunters are, and creatures with no hunter within 10 go straight for the anchor. That is why both anchors are 28 to 50 blocks from the entry. A wait until a hunter is near would be better.
3. **`fog()` and `light()` are not told the gate's state.** Solved with a static field set by the art of `hall`; a proper way would serve every gate whose ending changes its light.
4. **The ending begins the moment her health is 0,** while her body still plays `dying()` for 40 ticks: the prop `kept` must wait until then and take her place without a jump. A hook "body gone" would be cleaner.
5. **`chest()` is the same for all clears.** After a hold hunters walk about 100 blocks to it.
6. **No withdrawal for our Lords in a hunt** in the base: this gate does its own in `tick`.
7. **`stage.pack` guests block the waves of a hold** if put down in `begin`. Worth a line in `BUILDING.md`.
## 16. What a builder must check
- [ ] `FloorCheck` for both arrangements: reach heart and anchor; chest floor; nobody in a wall; same blocks twice; 160,000.
- [ ] From (0, 1.6, 58) the sleeping Queen is seen whole in the arch, in both arrangements, with nothing before her. No lane of the other arrangement can be seen or entered. In arrangement 0 nobody can reach the Court by the canal.
- [ ] Dry floor of the Court is in one piece with all ten pools and all six spills; same for the Street and the Pouring Hall in a hold.
- [ ] Do creatures' path searches really avoid honey blocks (believed, not checked)? Do they still come if the hunter stands in one? Honey's slowness on hunters with speed runes; that a slowed hunter can still leave a Descent ring (2.9 x 1.33 blocks) from a pool in the 34 ticks given for it.
- [ ] Every one of her moves broken off by stagger, death, no hunter, end of phase: she is back at 0.6, can be hurt, is not stuck in a comb. She cannot be healed past the mark, nor at all without larders. The tap empties L1 and L2 also when used after she has risen.
- [ ] Sealed and Kept: one hunter alone always gets out; both respect the six seconds between holds. The Usher's Last service ends it in every case, also when nobody is left to run at. Hold: at most 30 points for one Sup; she never drains by hovering near. The five waves end with nothing left alive in a wall cell. Hunt: she comes only into halls with a hatch; never two shafts at once; a party that splits up is not left without her for more than 60 s. Burst twist: no blast throws a hunter from a bridge into the lake twice in a row. Digging out pools, building walls round a larder, bridging the canal: the fight still works.
- [ ] Ending seen from the Court, from the Pouring Hall and from the Street. The place is still bright enough afterwards. Frostmaw: can be spawned by code, stays, breaks no blocks, hides its own bar, drops. 100 frames a second from the Doorstep and in phase two.
- **Views:** Doorstep north (both); Court from the bridge; straight up at the Lid; each hall; Sealed House, crooked seal close; each creature in each attack; Queen asleep, in every attack, mired, supping; the turn at 40 ticks; ending at 1.5, 3.5, 4.6, 6.8, 8.8, 11.5.
## 17. Choices made
1. **She is a queen who will not let her heirs hatch.** The picture gave the hive and the crown; this gives the reason. **Winter outside** is the surprise and the ending's light. The other way: autumn, with falling leaves.
2. **The seven lamps of the picture became six larders and one last cell.** They do what "break the cells she feeds from" asks.
3. **Honey is one rule for both sides,** and hunters gain from it more than they lose. **She sticks only when a dive ends in honey,** so the players earn the great opening. **6 blocks tall, not the picture's 19.** The rulebook says 6 for rank B; the outline is kept. If she looks small in a court 54 wide: scale 1.2, nothing else changes but reach.
4. **The side way is not required,** but skipping it costs: two more meals for the Lord. **No hunter is healed by honey,** except under one twist.
5. **She is not killed in sight:** she falls asleep in amber. **The young queen is never hurt** and cannot be struck.
6. **Frostmaw as the red guest,** because winter is trying to get in. **Names are placeholders:** Usher, Cupbearer, Chandler, Sealer; Quessith from the rulebook.
7. **Warnings white and red, not orange,** because everything else here is orange.
## 18. As built (2026-12-26), where it differs from the plan. Compiled, never run
- **The Queen is drawn at 1.2,** hitbox 2.6 x 7.4; Reap 6.4, Sting 11.9, Descent mark 3.2, Kept 9 long. Circles at 6.4.
- **Blocks 58,000 / 55,000, 16,000 boxes.** One shape `hall` for both arrangements; its art hides the other's bones (`a0_`, `a1_`). Extra shapes: comblet, piece, film, waxwall, lake, pale, day, young.
- **The chest after a hold is on the Doorstep (0, 0, 54):** `chest(clear)` is not told the arrangement, and no other floor near both cells is in both.
- **Nothing is flown by the game:** she is put where she should be each tick (`travel` is empty), and `always` brings her back to her height after any broken-off move.
- **Whoever shoots at her from over the lake gets a Decree,** also in phase one. New; the plan had no answer.
- **The breach of the red gate is a bank of snow against the wall,** not a hole: rims are drawn there and would have hung in the air.
- **A hold has no sinking cells and no falling combs** at half health. In a hunt she starts awake in the Court.
- **Hatches and Lid are barriers** drawn over by the shape `lid`. A small wax lump of the Sealer's Drip does not stay.
- Moods: 0 amber, 1 winter, 2 hush, 3 last audience, 4 three minutes left.
- **The time-limit lake** climbs 1.5 blocks as drawn (to about y -5.5) and does no harm; hunters who fall are taken out at y -5.
- **Red gate:** if Mowzie's Frostmaw is not in the pack, the Sealer keeps its house and nobody takes the Frostmaw's place.
- **Poses were drawn outside the game** (Queen in every move but Sup, Decree and the shafts; courtiers, Sealer's death, the ending's pieces): wings, arms and blades go the right way. Timing, sky, fog, light and sound have not been seen or heard.
