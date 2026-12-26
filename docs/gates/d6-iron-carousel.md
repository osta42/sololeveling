# Gate d6: The Iron Carousel
Rank D. Lord: the Ringmaster. 80 x 80 x 40 blocks. Planned 2026-12-26. Drawing: `d6-iron-carousel.svg` / `.png`. The look is that of `docs/shots/gates/worlds/d6-iron-carousel.png` (drawn by `tools/GateConceptD6.java`). Idea, twist and ending come from `README.md`. Everything else is Claude's default, for the owner to change (section 14).

**How to read the numbers.** Places are (x, y, z) from the middle: x grows east, z grows south, y 0 is where hunters' feet are at the entrance. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level. "Share" is what a blow is given as `power(share)`. Reach is in blocks from the creature's middle. "Deg" is degrees the floor turns in a tick.

## 0. What was built, and where it differs (2026-12-26)
**Built whole**, and compiled: both arrangements, the turning floor, the three creatures, the Ringmaster with his five attacks, purge and hunt, darkness and double elites, the red gate, the ending, the brass ring, the stone, the waltz, 23 views. **It has not run in a game yet.** Checked without one: the base's own `FloorCheck` over both arrangements (no fault; 18,070 and 18,306 blocks; 13,383 boxes), the ground under every creature for parties of one to four, every shape in its poses, and the views, drawn with the gate's own art, light and sky. The red gate and darkness were drawn too. A second reading of the code found eight faults, most about which rider a lit rail belongs to; all are mended.

Where it differs from the plan below:
- **18,000 blocks, not 45,000.** The room is mostly air and the carousel is hollow.
- **Stalls:** three in arrangement 0, one in 1. Strings of bulbs hang at z 36, 30, 25, 19 and 13; the third and fourth only in arrangement 0.
- **The fallen Slip** runs from x -10 to 14, into the tent's wall, with its slide still wound round it. Boards close the gaps beside it, so the tent is the only way.
- **Group 1 in arrangement 1** stands at (1, 0, 28.8) and (-5, 0, 29.5); group 3's Hoopla Man at (-3.5, 0, 15.6), clear of the slide. Creatures that come with a second, third or fourth hunter have places of their own; beyond four, places are used twice.
- **Digging:** nothing in this gate can be dug, not only what bears.
- **The curtain of drips** off the roof's edge is left out. So is the paint falling off a dying Galloper: it goes stiff and tips over.
- **He cracks no whip on his way** down the avenue in a hunt: he is heard by his iron steps. He whistles once he has come near a hunter.
- **Strips and rings of a creature's own attacks** are bones of its own shape, as are the long poles of sleepers and the Ringmaster's mount.
- **In a red gate** the strings, the carousel and the big wheel burn red; the lamps on the horses, the high striker, the Queue Gate and the lever stay gold.
- **The switchback's bulbs** go out all at once, not one by one.

**Strength and loot** (owner, 2026-12-26: never above the Citadel). Everything here is put down by the base, which holds it to the ceiling of rank D: 12,600 health for one hunter. Nothing raises health or attack afterwards; his turn at half is a floor under his health, not more of it. The brass ring and the chest give what `GateSpoils` gives and nothing else.

Only a game can show: whether the ride is smooth on a slow or distant server (the arithmetic says it is); how `Floor03Belts.shift` and a dash or a throw go together on a deck; whether creatures find their way on a floor that carries them; how loud the waltz is beside the rain; whether 1.2 of a rail charge is fair at rank D.

## 1. In one paragraph
A fairground at night in the rain. Every bulb is lit, the big wheel goes round, prizes stand in rows, and there is nobody. In the middle of it an iron carousel as wide as a town square is still turning, because the last ride was never called in. The hunter comes up a wet avenue of duckboards, learns on a children's roundabout how it is to fight on a floor that moves, and then steps onto the great one. The Ringmaster comes down from the roof on a brass pole. He has a looking glass for a face and a key in his back. The floor turns; his horses ride the brass rails laid in it; at half his strength he throws the lever, the floor goes faster and its inner ring runs the other way. When he falls he has only run down. The music slows with him, the horses sink on their poles and stand, the bulbs go out ring by ring, and it stops raining.

## 2. The place
One line of sight, north, up the avenue to the carousel. Its roof edge is 42 blocks across and stands 13 blocks high over a fence of 4, so it is seen from the first step.

| Mark | Area | Where | Feet at y | Purpose |
|---|---|---|---|---|
| A | The Turnstiles | (0, 0, 34), arch at z 38 | 0 | Way in. Safe: nothing wakes south of z 31 |
| B | The Avenue | x -8..8, z 12..38 | 0 | Duckboards, stalls, strings of bulbs |
| C | The Little Roundabout | radius 6.4 round (0, 22), or round (25, 23) in the tent | 0 | A turning floor to learn on, flush with the ground |
| D | The Dodgem Hall | x -37..-20, z 14..34 | 0 | Open hall on iron posts, seven cars as cover |
| E | The Big Top | radius 11.5 round (25, 23), 15 high | 0 | A tent of wool. Shut in arrangement 0, the way through in 1 |
| F | The Slip | (-14, 0, 22), radius 4, 21 high | 0 | A helter-skelter. Stands in 0, lies across the avenue in 1 |
| G | The Queue Gate | fence at z 11, gate x -3..3 | 0 | Shut until the groups are down (purge) |
| H | **The Iron Carousel** | round (0, -14): drum to 5, inner deck 5.2..12, outer deck 12..20, still rim to 23, steps to 24.6 | 1 | The Lord's ground |
| J | The Engine Yard | west of the carousel, (-32, 0, -14) | 0 | The steam engine that drives it |
| K | The Winter Lot | east, x 27..38, z -34..4 | 0 | Wagons, crates, a broken horse |

`room()` x -40..40, y -4..36, z -40..40. `entry()` (0, 0, 34). `heart()` (0, 1, -1), on the outer deck's south side. `chest()` (0, 1, 7), on the still rim, so nothing carries it. `lordReach()` 16: just inside the Queue Gate. No holes: `fallBelow()` -6 is never reached.

- **From the entrance** (eyes at y 1.6). *Near:* a stall on each side, striped awnings, wet boards that shine. *The fight:* the little roundabout turning in a ring of bulbs. *Far, 48 blocks:* the carousel's scalloped edge, its looking glasses going by one after another, horses rising and falling. *Beyond:* the big wheel, 64 across, over the north-west hoarding, and a switchback on the hills.
- **Edges.** A hoarding of painted boards, 5 high, all round. Behind it only drawn things: the wheel, tent tops, the switchback, dark hills.
- **Backs to rest against:** the stalls, the cars, the carousel's drum, eight short rails on its rim.

### The two arrangements
| | 0: The Fair Way | 1: The Big Top |
|---|---|---|
| Avenue | Open. The little roundabout turns in the middle of it | The Slip has fallen right across it at z 18..26 |
| Main way | Straight: 35 blocks to the heart | Into the tent by its south-west door, across the roundabout inside, out by the north-west door: 62 blocks |
| Dodgem Hall | Open, group 2 is in it | Boarded up |
| Tent | Flaps shut | Open; dark inside, one light from the top |
| Group 1 | On the little roundabout | At the stalls |
| Group 2 | Among the cars | In the tent, on the roundabout |

## 3. The turning floor
Blocks cannot turn. So:
1. **What bears is real and still.** Under every turning deck lies a floor of real blocks (`polished_deepslate`, `deepslate_tiles`), its top exactly at the hunters' feet. Nobody ever stands on something that moves by itself, so nobody falls through, sticks or shakes.
2. **What turns is drawn.** 4 hundredths of a block over it lies a thin deck of carved boards with brass rails, bones `deck0` (little), `deck1` (inner), `deck2` (outer) of the `hall` shape. The roof and the upper horses turn with `deck2`. Between the boards one sees the still iron go by underneath, which makes the speed readable.
3. **One clock for all.** Each deck has a gear wheel, a prop, whose state holds: the angle when the speed last changed (hundredths of a degree), the speed before, the speed after. From that and the time since, server and every client reckon the same angle by the same formula (`GateD6Deck.angle`). Nothing is sent while it turns. A change of speed is eased over 40 ticks (to a stop: 220).
4. **Hunters are carried by their own game**, before their own step (`PlayerTickEvent.Pre`), as on floor 3's belts: turned about the deck's middle by just the angle the deck turned in that tick, and stopped by walls. Their shown place and the drawn deck are blended between ticks in the same way, so **the boards do not slide under their feet and nothing pulls them back.** The server sends a hunter nothing.
5. **Creatures are carried by the server** by the same angle, and turned with it.
6. **No edges in the pull.** Over the last half block before a deck's edge the pull fades from one deck's speed to the next. After a jump or a throw it comes back over 4 ticks. In the air a hunter keeps what the deck gave them.
7. **The hunter's view is not turned.** Only their place is. A view that turns by itself makes people ill and spoils aim.
8. **Warnings ride along.** What lands on the deck is marked by a drawn ring that turns with it, so a place stays the same place for one who stands still. What a creature does is marked by a strip on its own shape.

| Floor | Little | Inner (at its edge, 12) | Outer (at its edge, 20) |
|---|---|---|---|
| Before he comes | 0.55 deg | 0.14: 0.6 blocks a second | 0.14: 1.0 |
| First half | 0.55 | 0.24: 1.0 | 0.24: 1.7 |
| Second half | 0.55 | **0.50 the other way**: 2.1 | 0.38: 2.7 |
| Red, second phase | 0.55 | 0.60 the other way: 2.5 | 0.45: 3.1 |

A hunter walks 4.3 and runs 5.6 blocks a second, so **walking against it always wins.** Near the drum it is slowest: that is the place to rest, and where the whip reaches everything.

**The rails.** Five brass rails, at 7.6 and 10.4 (inner), 13.8, 16.2 and 18.6 (outer). Horses run on them and nowhere else. A rail that is about to be ridden lights up pink, all the way round. Being carried never takes a hunter off a rail or onto one: only their own feet do. One step in or out is the answer.

## 4. Drawing
[d6-iron-carousel.svg](d6-iron-carousel.svg): both arrangements on a 10-block grid, a section through the carousel, the turning floor in layers, the creatures, the attacks.

## 5. Materials, light and sky
| Part | Blocks |
|---|---|
| Ground | `packed_mud`, `coarse_dirt`, `rooted_dirt`, one patch in five `moss_block`; puddles `FloorBlocks.BLACK_ICE`, flush |
| Avenue | `spruce_planks`, every sixth row `stripped_spruce_log` |
| Stalls | posts `stripped_dark_oak_log`, counters `spruce_planks` and slabs, back `dark_oak_planks`, awnings `white_wool` with `cyan_wool` or `red_wool` |
| Dodgem Hall | posts `waxed_weathered_copper`, floor `polished_andesite` with `smooth_stone`, roof `waxed_oxidized_cut_copper`, grid under it `waxed_copper_grate` |
| Big Top | `white_wool` and `cyan_terracotta` in 16 stripes, king pole `stripped_spruce_log`, inside `packed_mud` with `hay_block` seats |
| The Slip | `white_terracotta` and `red_terracotta` in a spiral, slide `smooth_quartz_slab` |
| Carousel, still | bearing floor `polished_deepslate`; rim `waxed_weathered_cut_copper` and `polished_deepslate`, steps `deepslate_tile_slab`; drum `polished_blackstone_bricks`, `dark_prismarine`, `gold_block` bands |
| Hoarding | `spruce_planks`, `dark_oak_planks`, `stripped_dark_oak_log`, `red_terracotta` top rail |
| Engine | `iron_block`, `waxed_copper_block`, `cauldron`, `bricks`; its fly-wheel drawn |

- **Accent: bulb gold, `#ffd282`.** In strings, along every edge, on every rib. Drawn, with unseen lights near them.
- **Warnings: fairground pink, `#ff3c9c`.** Nothing else here is pink.
- **Colours of the fair:** cream, petrol green-blue, plum red, gilt. Iron under all the paint.
- **Sky:** `dome(0x0A1418, 0x132A32, 0x2C4A4E, 0x12262E, 0x070F15)`, two banks of low cloud that drift, hills. `fog()` `0x1C3338`, near 40, far 170. `light()`: dark is petrol 0.42, 0.50, 0.56; lit is warm.
- **Rain** everywhere except under the carousel's roof, the hall and the tent. Drawn streaks that go with the camera, and the game's own splashes on the ground near it. It drips off the roof's edge in a curtain.

## 6. Carved models
| Shape | Size | Count | Moves | Boxes, about |
|---|---|---|---|---|
| `hall`: decks, roof, 16 upper horses, wheel, strings, stall goods, engine, arch | whole place | 1 | decks and roof turn; horses rise and fall; wheel; bulbs run | 9,500 |
| `gear`: the clock of a deck | 2 | 3 | turns with its deck | 40 |
| `rails`: the five, lit | 38 | 1 | light and dark | 360 |
| `ride`: three horses on one rail | - | at most 2 | down their poles, round, and up | 900 |
| `mark`, `hoop`, `roller` | 1 | at most 8 | ride with the deck | 60 |
| `lever`, `ringarm`, `striker`, `queue`, `car` | 1 to 7 | 11 | see below | 500 |
| `galloper`, `drumhorse`, `hoopla`, `ringmaster` | | at most 6 | | 330, 400, 390, 1,100 |

## 7. Creatures
Two kinds, 10 for one hunter, and the Lord.
### Galloper (1.2; six). Job: charge
- **Look.** A cast-iron carousel horse, 2.6 long and 2.9 to the ears, in chipped cream, petrol or bare iron. Bulbs for eyes, a plum plume, a saddle, **the stump of a twisted brass pole through its back.** From 30 blocks: a horse with a pole. Hitbox 1.3 x 2.2. Damage 1.1, speed 0.29.
- **Behaviour.** Asleep it stands in mid leap, stiff, on a full pole. Woken, the pole snaps off and flies up. On a deck it looks for the rail nearest to its prey and walks onto it. Off the deck it runs straight. At most one charge is under way for one hunter, two for three or more. After a charge it canters away and circles at 8.

| Attack | Warning | Reach | Share | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| **Charge, on a rail** | Scrapes, tosses its head, the rail lights pink, 26 ticks | the whole rail, 2.4 wide, until 8 blocks past its prey, 0.75 a tick | 1.2 | 90 | One step off the rail. **Parry: it goes down on its side for 60 ticks**, half again as much damage | Yes | - |
| **Charge, straight** | The same, a strip 14 long before it, 24 ticks | the strip, 1.8 wide | 1.2 | 90 | Out of the strip. Into a wall it stuns itself, 50 ticks | Yes | - |
| Stamp | Rears, 16 ticks, a ring before it | 1.7 | 1.0 | 50 | Out of the ring | No, from above | - |
| Hind kick | Looks back, ears flat, 13 ticks | 2.6 behind it | 0.8 | 60 | Do not stand behind it, or parry | Yes | Dent |

- **Sounds.** Hooves of iron (`block.anvil.step` at 1.6), a steam breath. **Death.** It goes stiff in a leap, tips over, and the paint falls off. 30 ticks.

### Hoopla Man (0.9; four). Job: shoot
- **Look.** 3.4 with his hat. A round striped body on thin iron legs, **a bare wooden post for a neck with four iron hoops round it,** a ball for a head, a prize number where a face should be, a straw boater, a crooked cane. From 30 blocks: a ring stand in a hat. Hitbox 0.9 x 3.0. Damage 0.9, speed 0.25.
- **Behaviour.** Keeps 7 to 12 blocks off. Each throw takes a hoop from his neck. With none left he spins himself for 50 ticks until four new ones slide down his hat; a blow in that time spoils it for 5 seconds.

| Attack | Warning | Reach | Share | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| **Hoopla** | Takes a hoop off over his head, twirls it, a ring on the floor where it will fall, which rides with the deck, 22 ticks | 5 to 15; ring 1.3 | 0.6 and **the feet are held for 26 ticks** | 60 | Leave the ring | No, from above | - |
| Roller | Bowls, a strip 13 long, 14 ticks | the strip, 1.2 wide, 0.5 a tick | 0.7 | 55 | Step aside. **Parry: it rolls back and knocks him down for 50 ticks** | Yes | - |
| Crook | Cane drawn back, 12 ticks | 3.4, 70 degrees | 0.5, pulls 2 blocks | 45 | Parry, or stay out | Yes | - |

- **Death.** The hoops drop down round him one, two, three, four, and he is only a post in a hat. 34 ticks.

### How they work together
1. **The hoop, then the horse.** A Galloper on a rail waits with its charge until a hunter's feet are held on it, up to 3 seconds. He is always heard first: the hoop rings.
2. **They stand on different ground.** Hoopla Men like the still rim and the stalls, Gallopers the deck.
3. **The bell.** At (-8, 0, 14) stands a high striker. Hit the pad: the weight flies up and rings the bell, and **every Galloper within 24 shies, for 50 ticks.** Then it takes 25 seconds to come down again.

### Drum Horse (elite, 5.0): only with the twist of double elites, two of them
A Galloper a third bigger in petrol and gilt with a kettle drum on each side. Bar white. Its own attack, **Tattoo:** rears for 24 ticks, comes down on both drums: a ring of 4 round it, share 1.3, not to be parried, and every other Galloper that is free begins its charge.

## 8. The fight, clear by clear
At most 6 awake at once for one hunter; the plan wakes groups itself. `senses()` is 0; a blow on a sleeper wakes its group.

| Group | Who | Arrangement 0 | Arrangement 1 | Wakes within |
|---|---|---|---|---|
| **1** | 2 Gallopers, 1 Hoopla Man; in arrangement 1: 1 and 1 | on the roundabout, he at a stall (9, 0, 26) | (0, 0, 27), (-5, 0, 29) | 9 |
| **2** | 1 Galloper, 2 Hoopla Men; in 1: 2 and 2 | among the cars | on and beside the roundabout in the tent | 10 |
| **3** | 3 Gallopers, 1 Hoopla Man | before the Queue Gate | the same | 9, once group 1 and 2 leave room |

Ten creatures, 10.8 ordinary monsters of health. More hunters: `stage.count(n)`. `areas()` is 3.
- **Purge** (7 minutes): 0:00 way in. 0:15 group 1, the lesson: the floor carries you, the horse keeps to its rail. 1:30 group 2. 2:50 group 3 and the bell. 3:50 the gate opens. 4:00 the Ringmaster.
- **Hunt.** The gate is open, all groups sleep where they are, and he is awake. `ambushes()` is false: he has no need of the dark. He walks out of the carousel and down the avenue, cracking his whip, so he is heard coming. Off the deck he has no horses of his own, so **he whistles** (30 ticks, may be broken by any 3 blows): the nearest sleeping group wakes, if no more than 6 are then up. At half he is back on his carousel in a burst of bulbs, throws the lever, and does not leave it again.
- **Twists.** *Darkness:* two bulbs in three are dead and the rest flicker; rails and warnings stay bright. *Double elites:* two Drum Horses, one in group 2, one in group 3.

## 9. The Lord: the Ringmaster
`GateLord.lord(Rank.D, 1.5, 0.26)`: 14 ordinary monsters of health. One phase and a turn at half (two phases in a red gate). Hitbox 1.4 x 4.2. Bar yellow. Four attacks, a fifth in red.
- **Look.** 4.4 to the brim, 5.2 to the top. Iron, in a petrol tail coat with gilt braid. **The outline from 40 blocks: thin legs, a hat that is a small carousel with six horses going round, and a whip of lit bulbs.** The waistcoat is the punched paper roll of his own music. The face is a looking glass in a gilt frame with a moustache and two slits of light painted on. In his back turns **the key he was wound with.** It shows how he is: it turns while he acts, and stands still when he has run down.
- **He runs down.** After each heavy attack his arms drop, his head falls forward and the key stops: **an opening**, and every blow counts 30% more. Then the key jerks round three times and he stands up.
- **Phase 1.** The floor at its first speed, one rail at a time.
- **The turn, at half** (70 ticks, nothing hurts him). He is thrown back upright. The whip flies out to the lever on the drum, wraps round it and pulls. Sparks from under the deck. The music stumbles and picks up a third faster. **The inner ring stops and turns the other way.** Those near him are pushed 5 blocks, unharmed. From then on two rails are ridden at a time, in opposite directions.

| Attack | Warning | Reach and shape | Share | Answer | Parry | Wound | Opening after it |
|---|---|---|---|---|---|---|---|
| **Crack** | Whip back over the shoulder, a pink strip, 14 ticks | 8 long, 1.8 wide; 14 ticks later backhand 4.4, 200 degrees | 1.0, then 0.7 | Aside, then in or out. Parry the first and the second does not come | Yes | Bleed, first | 20; 45 if parried |
| **The Big Wheel** | Whirls the whip overhead, bulbs blur, a pink ring band, 26 ticks | everything from 2.6 to 7.5 round him, once round in 10 ticks | 1.4 | **Step in under it**, or out. Or parry | Yes | - | Runs down, 55 |
| **All Aboard** | Points at a rail, it lights; three horses sink from the roof on their poles, 40 ticks | the rail, 2.4 wide, five sixths of the way round, 0.8 a tick | 1.1 | Off the rail. **If he stands on it himself they ride him down** | No | - | Ridden down: 70, and 2% of his health |
| **Take a Seat** | Lets the whip trail, a strip 7 long, 1.2 wide, 20 ticks | the strip | 0.4, then held 34 ticks and swung round, thrown 9 for 0.8 | Aside or parry. **A friend's blow frees** | Yes | Unmoored | Missed or parried: 40 |
| **The Last Lap** (red, phase 2) | A horse comes down to him; he mounts; a rail lights, 34 ticks | rides one lap; every 22 ticks a ring of 1.6 on each hunter | rail 1.2, ring 0.9 | Off the rail, out of the rings. Parry the horse: he is thrown | The horse, yes | - | Dismounts and runs down, 65; thrown 80 |

- **Choice.** Crack under 8. The Big Wheel when somebody has stood 3 to 7 off for a while, or two are near. All Aboard every 13 to 17 seconds when his prey is on the deck, at the rail nearest to them. Take a Seat for the farthest within 7, every 18 to 24 seconds. Never the same twice running. When a rail under him is lit and he is free he steps off it: only one who has kept him busy sees him ridden down.
- **For a party and for one.** Take a Seat is a small matter with a friend and costs one blow alone.
- **Where he goes.** In a purge anywhere north of the Queue Gate. If nobody is within 30 for 10 seconds he goes back to (0, 1, -4).
- **The entrance** (50 ticks). The music stops in the middle of a bar. A brass pole comes down out of the roof at (0, 1, -1), and he comes down it with one arm out, hat turning. He lands, lets go, and the pole is drawn up. He bows. The key turns three times. The music begins again, faster, and with it the floor.

## 10. How the place joins in
- **The brake lever** on the drum's south side, (0, 1, -9): a hunter can pull it too, in the fight, once every 40 seconds: **both decks slow to a stop for 8 seconds.** Horses on the rails stand still for that time and hurt nobody. He does not like it: his next attack is Take a Seat at whoever pulled it.
- **The bell** (section 7) does not frighten his own three.
- **The music is the clock.** A waltz of our own, played on the game's organ-like notes from the drum: slow before he comes, then with each speed of the floor. When a rail lights, a cymbal.

## 11. The red gate
Bulbs red instead of gold, the clouds lit from below. Two phases: the turn at half brings the red speeds and **The Last Lap.** Rank D has no guest.

## 12. The ending, second by second
`endingTicks()` 340.

| Second | Seen | Heard |
|---|---|---|
| 0 | He takes one step, and a slower one. The key goes round once more and stops. He stands with one arm out, a figure on a carousel. He stays | A last tick of clockwork |
| 0 to 11 | The floor slows, a long, long time, and stands | The waltz goes slower and lower |
| 2 to 7 | One after another the upper horses sink on their poles to the deck, and each stands still in mid leap. One can walk among them | Brass sliding |
| 5 | The rain thins, and stops | Drips |
| 8 to 14 | The bulbs go out: the big wheel, spoke by spoke; the switchback; the carousel from the top down; the stalls; the strings, one after another toward the way out | A click for each |
| 10 | The clouds open. A moon, and stars; the wet boards shine | - |
| 13 | The waltz is played once more by one flute, half as fast, to its last note | - |
| 16 | The last string, over the arch, goes out | One click |
| 17 | The chest rises on the rim | the base's |

## 13. The thing to find: the brass ring
On the east side of the rim an iron arm reaches out over the deck at the height of a raised hand, and holds out a brass ring, as old carousels did: who caught it had the next ride free. Nothing marks it. It only gives the ring to **one who is riding**: at least 4 seconds on the outer deck without leaving it. To anyone else it lifts itself out of reach for 3 seconds. `stage.find`.

The stone in the world: `stone()` `WAXED_WEATHERED_CUT_COPPER`, `POLISHED_DEEPSLATE`, `SHROOMLIGHT`; `leak()` falling water; colour `0xFFD282`. Out of its ring drips rain, and now and then two bars of the waltz.

**Sound.** Rain, softer under a roof. The waltz. The engine, every 24 ticks a puff. **Words** (`gated6`): name "The Iron Carousel", lord "The Ringmaster", `brake`, `gd6_galloper`, `gd6_drumhorse`, `gd6_hoopla`, `gd6_ringmaster`. Nobody speaks.

## 14. Choices made
- Net floor speeds, and that the floor never outruns a walk. That the view is not turned with it.
- That the inner ring turns the other way after half.
- Horses keep to rails; pink for all warnings; pink used for nothing else.
- He is not killed but runs down, and stays standing.
- The brake can be pulled by hunters; the bell frightens horses; the ring is only for those who ride.
- A waltz on the game's own notes, no recorded music.

## 15. Building notes
About 18,000 blocks of 90,000. Files: `GateD6` (clears, groups, ending), `GateD6Deck` (the turning floor, both sides), `GateD6Fair` (blocks), `GateD6Shapes`, `GateD6Bodies`, `GateD6Crowd` (Galloper, Drum Horse, Hoopla Man), `GateD6Ringmaster`, `client/GateD6Art`, `client/GateD6Moves`. Order: deck, blocks, shapes, creatures, Lord, ending, art.
