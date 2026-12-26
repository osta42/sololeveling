# Gate c5: Rope City
Rank C. Lord: the Ropewalker. 100 x 100 x 87 blocks. Planned 2026-12-26. Drawing: `c5-rope-city.svg` / `.png`. The look is that of `docs/shots/gates/worlds/c5-rope-city.png`, drawn by `tools/GateConceptC5.java`. Every choice here is Claude's default, for the owner to change.

**How to read the numbers.** Places are (x, y, z) from the middle: x grows east, z grows south, y 0 is where hunters' feet are at the entrance. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level. "Share" is what a blow is given as in the code (`power(share)`).

## 0. What was built, and where it differs (2026-12-26)
**Built whole**, and compiled: both arrangements, the square and its eight leaves, the three creatures and the Foreman, the Ropewalker with all his attacks, purge, hunt and hold, darkness and double elites, the red gate, the ending, the two tins, the stone, the tune, 22 views. **It has not run in a game yet.** Checked without one: the base's own `FloorCheck` over both arrangements (no fault; 42,025 and 41,949 blocks; 8,568 boxes), the ground under every creature for parties of one to four, every shape in its poses, and the views, drawn with the gate's own art, light and sky. A second reading of the code found eleven faults; all are mended.

Where it differs from the plan below:
- **The leaf the bridge comes to is never cut** (the western one in arrangement 0, the southern one in 1): whoever is set back or comes late always has a way on to the square. So he has seven leaves to choose from.
- **Heart and chest** stand at (2, 0, -15), clear of the pins; the anchor of a hold at (0, 0, -17), beside the Windlass.
- **A leaf takes with it what somebody has built on it.** Blocks placed on a leaf break and drop when it falls, so building is no way round him.
- **Pulled down with a leaf,** he is out of the fight for 76 ticks and then stands open for 80, not 90.
- **Coming down on a rope** has 34 ticks of warning, not 24, and leaves him open for 34. He does it in every clear, not only in a hunt, when nobody has stood on the square for three seconds: nobody can shoot him from the street unanswered.
- **In a hunt, after half his strength,** he keeps to the square. He only goes after those who stay away from it for twelve seconds, and comes back after one attack.
- **The noose** draws in whoever is caught far out, then swings them round. He throws them where there is ground: across the middle of the square, or along the street.
- **Being struck off his rope.** An archer does it with a thirtieth of his whole health: he falls flat for 60 ticks. The pin gives 80.
- **A fall ends at the first ledge.** Under the streets are roofs and ledges a hunter could land on and never leave; whoever does is set back at once, for the same tenth.
- **Washing on both streets** hangs on lines of its own, seven of them, for the sleepers to hide in.
- **Creatures** that come only with a second, third or fourth hunter have places of their own; beyond four, places are used twice.
- **In the ending** the drawn bridges between the houses are taken in before the houses go down.

**Strength and loot** (owner, 2026-12-26: never above the Citadel). Everything here is put down by the base, which holds it to the ceiling of rank C: 16,800 health for one hunter. Nothing raises health or attack afterwards. The tins and the chest give what `GateSpoils` gives and nothing else.

Only a game can show: whether creatures walk the hung bridges and the streets without sticking; how it feels when a leaf goes (blocks change in one tick, the drawn leaf takes over); whether the skipping rope is fair on a slow line, since the server judges the jump; whether the tune carries over the wind; whether 70 ticks of sawing is long enough to reach a pin across the square; the colour of the valley's grass, which the game tints and the pictures here do not.

## 1. In one paragraph
A deep red canyon on a bright afternoon. Homes with blue doors sit in its cliffs, and more homes hang between them on ropes: porches, flower pots, washing on every line, swifts everywhere. Nobody is there. They were all to be let down to the river one day, and went; the man who kept the ropes would not let go. The hunter crosses a hung yard full of washing that fights, walks along a street in the cliff, and comes to a round square that hangs from one great knot. There the Ropewalker cuts the square away under them, leaf by leaf. When he falls, the ropes run out at last, and the houses go down, slowly, to the grass.

## 2. The place
The canyon runs north and south. Its walls stand 34 to 42 from the middle and go from y -46 to y 40.

| Mark | Area | Where | Feet at y | Purpose |
|---|---|---|---|---|
| A | The Landing | ledge, x -9..9, z 37..46 | 0 | Way in, `entry()` (0, 0, 41). Safe |
| B | The Washing Court | hung deck, x -13..13, z 9..26 | 0 | Washing lines, two huts, tubs. Group 1, or 2 and 3 |
| C | The West Row | ledge, x -41..-31, z -23..23 | 0 | Four homes in the cliff. Groups 2 and 3 in arrangement 0 |
| D | The East Row | ledge, x 31..41, z 3..43, with a cliff path from A | 0 | Three homes. Group 1 in arrangement 1, a quiet corner in 0 |
| E | **The Square** | round (0, -19): middle to 6.6, eight leaves to 16.4 | 0 | The Lord's ground |
| F | The hung houses | sixteen, from y -18 to y 26 | - | Drawn, out of reach; they go down in the ending |

`heart()` (2, 0, -15), `chest()` the same: on the middle, which never falls, between two pins. `anchor()` (0, 0, -17), before the Windlass, a great drum in the middle of the square. `lordReach()` 13. `fallBelow()` -14.

- **From the entrance.** *Near:* the winch house, jars, a bridge of planks going out over nothing. *The fight:* the court with its lines of washing, and behind it the square under the Great Knot, 60 blocks off. *Far:* house after house on ropes, one over another, down the canyon into gold haze. *Below:* fields, a river, trees as small as moss.
- **Edges.** Rock on both sides and behind; to the north the canyon goes on as drawn rock into the haze.

### The two arrangements
| | 0: The West Row | 1: The East Row |
|---|---|---|
| Bridge from the Landing to the Court | Stands | Down |
| Way | A, B, C, E: 98 blocks. Onto the square from the west | A, cliff path, D, B, E: 104 blocks. Onto the square from the south |
| Group 1 | In the Court | On the East Row |
| Groups 2 and 3 | On the West Row, south and north half | In the Court, east and north side |
| East Row | A dead end with a view, and one of the tins | The way |

## 3. The square that is cut
1. **The middle never falls.** 13 across, 137 blocks, boards in rings round the Windlass. It has its own four ropes, straight up into the knot, and he never touches them.
2. **Eight leaves** round it, each 10 long. One leaf is one eighth of the ring. They are real blocks: boards and a fence at the rim.
3. **Each leaf hangs from one stay:** two ropes from its outer corners meet in an iron ring at y 9, and one rope goes from there over the knot and down to a **pin** at the edge of the middle.
4. **The cut.** He runs up the stay (20 ticks) and saws at the ring (70 ticks). In that time the leaf's edge glows violet, splinters fall, its rope sings higher and higher, and its pin rattles and glows.
5. **It falls.** In one tick the leaf's blocks are taken away and a drawn leaf of the same boards hangs in their place, hinged at the middle's edge, and swings down in 24 ticks. Whoever stands on it falls.
6. **It comes back.** After 360 ticks a counterweight hauls it up in 60 ticks, and the blocks are put back.
7. **Never too much.** At most 2 leaves are down or condemned in the first half, 3 in the second, 4 in the last phase of a red gate. That leaves 83%, 74% and 66% of the square, and always the whole middle: enough for four hunters to stand 6 apart.
8. **The pin.** Strike it while he stands on its stay: the rope jumps, the cut fails, he falls flat on the middle's edge for 80 ticks. This is the answer for those who fight hand to hand; an archer may shoot him instead.
9. **Pull him down with him.** In the second half he does not wait for the leaf to go. He leaves it frayed, comes down and fights on, and it falls 110 ticks later. He follows his prey onto it if they lead him. Then he goes down with it: 6% of his health, and he climbs back out of breath, 90 ticks.
10. **A fall never kills.** Below y -14 the base sets the hunter back for a tenth of their health, on the last ground that is neither down nor condemned; if there is none, on the middle.

## 4. Drawing
[c5-rope-city.svg](c5-rope-city.svg): both arrangements on a 10-block grid, a section, a leaf from cut to whole, the attacks.

## 5. Materials, light and sky
| Part | Blocks |
|---|---|
| Rock | bands by height: `terracotta`, `orange_terracotta`, `red_terracotta`, `white_terracotta`, `brown_terracotta`, `smooth_sandstone`, `smooth_red_sandstone`; on its steps `moss_block`, `azalea_leaves`, `flowering_azalea_leaves` |
| Homes | `packed_mud`, `mud_bricks`, `white_terracotta`, `calcite`; `warped_door`, `warped_trapdoor` for shutters; roofs `brick_slab`, `mangrove_planks` |
| Decks and bridges | `oak_planks`, `spruce_planks`, `bamboo_planks`, `bamboo_mosaic`; beams `stripped_spruce_log`; rails `spruce_fence` |
| Things | `barrel`, `composter`, `cauldron`, `decorated_pot`, `potted_*`, `lantern`, `hay_block`, `beehive`, carpets |
| Valley | `grass_block`, `farmland` made of `coarse_dirt` and `hay_block`, `oak_leaves`, `water` in a closed bed |

- **Accent: marigold, `#eba22c`.** His sash, awnings, flags. **Warnings: violet, `#c83cff`.** Nothing else here is violet.
- **Daylight.** The gates' dimension has none. So shade is bright (0.60, 0.64, 0.72), and **sunlight is laid with unseen lights**: on the east wall, over the decks and in the valley. What they reach turns warm and gold. The west wall stays in blue shade, as on a real afternoon.
- **Sky:** pale gold at the horizon, clean blue above, thin cloud, the sun in the south-west. Fog the colour of dust in sunlight, 60 to 250. In the ending everything goes to evening.
- **Red gate:** a copper sky and a red sun. **Darkness:** a dust storm has put the sun out; lanterns are what there is.

## 6. Carved models
| Shape | What |
|---|---|
| `hall` | the Great Knot, all ropes, the hung houses and their bridges, washing on lines, awnings, swifts, the far canyon |
| `leaf` | eight, each with its pin, its stay and the drawn boards; `span0`, `span1` the last bridge; `windlass` with the turning rope; `tin`; `hat` what is left of him |
| `wash0` to `wash2`, `rigger`, `ballast`, `foreman`, `ropewalker` | who is here |

## 7. Creatures
Three kinds, 15 for one hunter. **All are made of what the city left behind.** Never more than 6 awake for one hunter.

### Washing (0.8; seven). Job: fly and seize
- **Look.** A shirt and trousers on a bit of their line, pegs still in the shoulders, nobody in them. White, marigold or coral. Hitbox 0.9 x 2.0. It flies, so no gap stops it.
- **Behaviour.** Asleep it hangs on a line among real washing and only sways a little against the wind. Awake it circles at 5 to 8, two up, and takes turns.

| Attack | Warning | Reach | Share | Answer | Parry | Wound |
|---|---|---|---|---|---|---|
| Wet sleeve | Sleeve wound up behind it, dripping, 13 ticks | 3.0, 90 degrees | 0.7 | Parry, step back | Yes | - |
| Wrap | Spreads both arms wide, snaps like a sail, 18 ticks, then flies 9 straight | its path, 1.4 wide | 0.4, holds 30 ticks | Step aside; **parry: it lies in the dirt, 50 ticks** | Yes | - |

### Rigger (0.9; five). Job: shoot and pull
- **Look.** 2.6 tall. A wooden pulley for a head, arms of rope to its knees, steel hooks for hands, a drum of rope on its back. Hitbox 0.8 x 2.6.
- **Behaviour.** Keeps 6 to 11 off.

| Attack | Warning | Reach | Share | Answer | Parry | Wound |
|---|---|---|---|---|---|---|
| Grapnel | Whirls the hook over its head, a violet strip, 18 ticks | 12 long, 1.2 wide | 0.6, pulls 6 blocks | Leave the strip. **Parry: it is pulled to you, and down, 50 ticks** | Yes | - |
| Hook | 12 ticks | 2.8, 100 degrees | 0.8 | Parry | Yes | Bleed |
| Swing over | Throws a line up, 16 ticks, swings to its prey's place | ring 1.6 | 0.8 | Leave the ring | No, from above | - |

### Ballast (2.6; three). Job: guard and break
- **Look.** The stones that held a house level, still in their net, on two bollards, an iron weight for each fist. 2.9 tall. Hitbox 1.5 x 2.6.
- **Behaviour.** Slow, walks before the others.

| Attack | Warning | Reach | Share | Answer | Parry | Wound |
|---|---|---|---|---|---|---|
| Weight | Fist drawn far back, 16 ticks | 3.4, 120 degrees | 1.1 | Parry, or behind it | Yes | Dent |
| Drop | Squats, 20 ticks, jumps on its prey's place | ring 2.4, up to 7 off | 1.3 | Leave the ring | No | - |

**How they work together.** A Rigger holds its grapnel until a Ballast is drawing back, up to 2 seconds, and pulls its prey under the weight. Washing wraps whoever stands behind.

### Foreman (elite, 4.5): only with the twist of double elites, two of them
A Ballast a third larger with a bell for a hat, bar white. Rings it (24 ticks): every other creature awake within 16 begins an attack. A parried weight silences the bell.

## 8. The Ropewalker
- **Look.** 5.1 tall, thin, all of him laid rope: he has mended himself with the city's own for longer than anyone remembers. **For a head a sailor's knot, no face,** a frayed beard, a wide straw hat. Indigo short trousers and waistcoat, marigold sash, a coil over one shoulder. **A pole 8 blocks long** with a steel hook at each end and a plumb stone under each. From 40 blocks: a hat on a long flat line. Hitbox 1.2 x 4.9.
- **Numbers.** `GateLord.lord(Rank.C, 1.5, 0.27)`, two phases (three in a red gate), held by the base to rank C's ceiling: 16,800 health for one hunter. Nothing raises it later. The fight is long because he leaves the ground.
- **Entrance.** He walks in along a rope from the north, sets one foot on the square, and the whole of it creaks. 50 ticks.

| Attack | Warning | Reach | Share | Answer | Parry | Opening |
|---|---|---|---|---|---|---|
| **Sweep** | Pole drawn round behind him, 16 ticks; then turned end over end, 14 more | 5.6 round his front, 200 degrees; then a strip 6.8 | 1.0, 0.8 | Parry either | Yes | 34 |
| **Vault** | Plants the pole; ring where he will land, 22 ticks | ring 2.6, up to 16 off | 1.3 | Leave the ring | No | The pole sticks, **40** |
| **Noose** | Whirls a loop, violet strip, 22 ticks | 14 long, 1.3 wide | 0.5, then 0.7 for the throw | Leave the strip, parry; **a friend's blow on him frees the one held** | Yes | 36 |
| **Cut** | Section 3 | one leaf | - | Leave the leaf; **strike the pin** | - | **80** by the pin |
| **Skip** (from the second half) | Climbs the Windlass, lays a rope out over the square, violet, 34 ticks | turns twice, 60 ticks each | 0.8 | **Jump it**, twice | No | Dizzy, **56** |
| **Three Cuts** (red, last phase) | He runs from stay to stay, 45 ticks each | three leaves, never two side by side | - | Pins, or the middle | - | 60 |

- **The turn at half (or at each phase).** He stands on the Windlass, cuts the rope off his own shoulder and throws it away: all the lines of washing round the square come down. 60 ticks, nothing hurts him.
- **For a party.** The noose is broken by a friend; one can wait at the pins; the vault goes for one hunter while the others are free.
- **Death.** He comes undone. The knot goes slack, the hat sinks, he runs down into a heap. The hat stays.

## 9. The fight, clear by clear
- **Purge.** Three groups, then the last bridge, which hangs from the square's edge, is hauled up plank by plank. He comes when a hunter is within 13 of the heart.
- **Hunt.** He is loose from the start and walks the whole city, coming down on a rope beside whoever is alone (a ring, 34 ticks). Away from the square he only sweeps, vaults and throws the noose. At half he goes back to the square and stays there. All bridges stand.
- **Hold.** On the square, round the Windlass, which holds the whole city up. Waves come over the edges: Washing from the air, Riggers down the stays, Ballasts let down on ropes, each to a leaf. The leaves are not cut before he comes.

| Wave | 1 | 2 | 3 | 4 | 5 | 6 and on |
|---|---|---|---|---|---|---|
| Who | WWW | RRW | BWW | RRWW | BRRW | BBRWW |

- **Twists.** Darkness: section 5. Double elites: two Foremen in groups 2 and 3. No healing, time limit: the base's.

## 10. Music
Plucked, like someone on a porch: `note_block.guitar` over `note_block.xylophone`, 3/4, a tune of our own of 16 bars. Between the houses it is far off. When he rises it goes on alone, faster, with a drum on the first beat. In the ending it is slow, and stops on the last house.

## 11. The ending, 320 ticks
| Tick | What |
|---|---|
| 0 | He comes undone. The tune stops. Wind |
| 40 | The first rope runs out, somewhere north: a long, soft whirr. A house starts down |
| 40 to 260 | One after another all sixteen go down, turning a little, and settle in the grass. The light goes from afternoon to evening |
| 150 | The tune again, slow |
| 200 on | One window after another lights up in the valley |
| 280 | The swifts fly low over the roofs. The square still hangs: it is let down when the hunters have left it |
| 320 | The chest |

## 12. The thing to find
Two tins on one long string, a children's telephone. One is on a post in the Washing Court. The other end is on the East Row (arrangement 0) or behind the winch house (1); the string shows the way. Whoever has listened at one and then listens at the other hears it answer: `stage.find(hunter)`.

## 13. Its stone in the world
`orange_terracotta`, `stripped_spruce_log`, `bamboo_mosaic`, with a washing line across it. Swifts call. Leaks marigold petals of dust (`WAX_ON`).

## 14. Limits
- Blocks: 42,000 of 120,000. Boxes: 8,600 of 24,000. No jump is needed except the skipping rope, which is his attack.
- Nothing may be dug: all of it hangs on something.
- The way is 5 wide everywhere, for the Ballast and for four hunters.
