# Gate b3: The Mirror Lake

Rank B. Lord: **The Heron Twins** (new, ours). Picture: `docs/shots/gates/worlds/b3-mirror-lake.png`. Drawing: `b3-mirror-lake.svg` / `.png`. Every choice here is Claude's default, for the owner to change.

A lake at dawn, so still that it has another world in it. You walk out from the jetty and the water holds. Under your feet hang the hills, the pines, the houses on their stilts, and far below them a second sun. A bridge stands ahead like half a ring, and the lake makes it whole. Nothing makes a sound but your own steps, and each step makes a ring. Something under the water turns its head.

## Story
- Two herons fished here, and one of them was only the other's reflection. When the first one died, on a morning without wind, the second would not go with it.
- It can stay only as long as nothing stirs the water. So it has kept that morning ever since: no wind, no fish, no day. The sun stands one hand over the hills and waits.
- It took its twin back up out of the mirror. Now there are two again, one above and one below, with one life between them, and nobody can tell which was the real one. They cannot either.
- What looks into the lake for too long is kept in it. In the houses above nobody is at home. In the houses below there is a lamp in every window.

## How the mirror is made
No real reflection is drawn. **The lower world is there**, block for block, and the water lies between.

| Part | How |
|---|---|
| The water that holds | one layer of **waterlogged barrier** at y -1. The barrier is unseen and carries hunters and creatures; what is seen is the game's own water, moving, clear, with its own light, and with real reflections under a shader. A full block holds the water in: it can never flow. Feet stand two sixteenths over it |
| The world below | every block of the landscape is laid twice: at y, and at -2 - y, with slabs, stairs and lanterns turned over. Only what can be seen is laid (shells), so both together stay under the 160,000 blocks |
| The sky below | the dome is the same upwards and downwards, a little darker below; there are two suns and two rows of far hills |
| Carved things | reeds, boats and the lamp are carved with their own lower half |
| What moves | **what came up out of the lake has no reflection, and neither have you.** That is the lake's rule, and it saves the cost of drawing everything twice |

**The mirror is not quite true.** Above, the windows are dark; below, they are lit. One lantern hangs only in the lower world: see the hidden thing.

At the ending the lower world is not taken away block by block. As the first ripple goes out, a lake bed of sand, clay and moss is laid under a second layer of water: about 16,000 blocks in eight seconds. Then it is an ordinary lake, knee deep, and nobody can see the other one any more.

## The rule of the place
**The one below hears ripples.** Whoever walks, runs or lands on the water makes rings. Whoever stands still makes none, and is lost to it. Whoever stands on stone, wood or earth cannot be reached from below.

So: the one above punishes standing still, the one below punishes moving. The answer is never to wait, but to choose where the next blow from below will come.

## Layout
126 by 122 blocks, under an open sky. x east, z south. The lake is about 92 by 100 and lies at y 0. Hunters arrive in the south on the jetty and look north: the bridge, 20 high, with the sun in it and the other sun under it.

| Place | Middle | Size | What stands there |
|---|---|---|---|
| The jetty (way in) | 0, 50 | 7 wide | planks at 1, two lamps |
| First area | -27, 20 (arrangement 1: 27, 20) | 28 across | see below |
| Second area | 28, 0 (arrangement 1: -28, 0) | 28 across | see below |
| The Pine Islet (side way) | -33, -14 (arrangement 1: 33, -14) | 12 across | one old pine; the red guest; the hidden thing |
| The Twins' water | 0, -22 | 40 across | open water, **five flat rocks**, the bridge behind |

| | Arrangement 0: The Reeds First | Arrangement 1: The Stilts First |
|---|---|---|
| First area | **The Reeds:** beds of reed with lanes of water between them, two boats, a mud bank | **The Stilts** |
| Second area | **The Stilts:** four empty houses on posts with a walk of planks between them | **The Reeds** |
| Way | west, then across to the east, then north | east, then west, then north |

Everything is open: hunters may cross the lake where they like, and see each group from afar. Nothing is closed in a purge. **The Twins' water is simply empty until both areas are quiet.** North of the bridge the water runs on to the sky (an unseen wall stands there). East, west and south are steep hills with pines.

**The five rocks** are flat and 4 across, one block above the water. They are the only places near the Twins where the one below cannot reach. Each holds until the one above comes down on it: then it sinks.

## Blocks and light
Real blocks: ground, hills, trees, houses, jetty, bridge, rocks, water.
- Hills: moss, stone, andesite, tuff, pale and washed out by the light. Pines: spruce wood and leaves. Bridge: stone bricks, calcite and smooth stone. Houses and jetty: spruce and stripped pale oak's nearest kin here, birch, with roofs of deep slate tile and hay. Below: the same, with froglight and lanterns behind the panes.
- Colours: silver, pale green, a little warm white. **No strong colour anywhere**, so **warnings are vermilion with a white line** (0xFF4A2E): they cannot be missed on this water.
- Air: thin mist lying on the water, a mote now and then. No wind: reeds and leaves stand still until the ending.
- Sound: silence. No background at all. Steps on the water are heard as small splashes, and a drop falls now and then.

## Carved pieces
| Shape | What |
|---|---|
| `reeds` | a bed of reeds, 4 across, with its reflection |
| `boat` | a flat boat, with its reflection; the lamp on it burns only below |
| `lamp` | the ferry lamp on its raft: what a hold defends |
| `hook` | the hidden thing: an empty hook, later a lantern |
| `ripple` | the wave the Stoop sends out, and the first ripple of the ending |
| `splash` | a crown of water where a bill comes up |
| `slip`, `fisher`, `darter`, `double`, `heron` | creatures; the heron in two plumages |

## Creatures
Levels, twists and numbers come from the base. All warnings 12 ticks or more. Blows with a thing held can be parried.

**Slip** (0.6 health, long and low, silver-green, like an otter with a fish's back). *Its job: to dive.* It goes through the water as if it were air, runs along under the surface with its feet up, plain to see, and comes up behind you.
| Attack | Warning | Blow | Way back |
|---|---|---|---|
| Up from below | 16, ring of 1.3 | bite, 0.6 | 34, shaking off the water |
| Snap | 13 | 2.4 long, 0.5, may bleed | 20 |

It teaches the Twins' rule: a ring under you means something is coming, and it follows whoever moves.

**Reed Fisher** (1.2 health, 2.3 high). A cape of reed, a hat as wide as its shoulders, no face under it, standing on two short stilts. *Its job: to catch.*
| Attack | Warning | Blow | Way back |
|---|---|---|---|
| Cast | 20, a line 10 long | the hook: 0.5 and pulled 5 blocks to it; parry it and the fisher is pulled over | 30 |
| Pole | 15 | sweep 3.4 long, 160 wide, 0.8 | 24 |

**Glass Darter** (0.45 health, a dragonfly 1.6 across with panes for wings). *Its job: to fly.*
| Attack | Warning | Blow | Way back |
|---|---|---|---|
| Dart | 14, a line 9 long | goes straight through, 0.7; can be parried | 34, hanging low within reach |

**The Double** (the elite, 7 health, 3.2 high). A figure from a playing card: a crowned body down to the waist, and at the waist, instead of legs, the same body again, upside down, the lower half in the water. *Its job: to turn.* One half is pale, one is dark.
| Attack | Warning | Blow | Way back |
|---|---|---|---|
| Reap | 17 | the long blade, 3.9 long, 200 wide, 1.0, bleeds | 28 |
| Turn over | 26, a lane 6 long | it falls over forwards like a wheel and the other half stands up: 1.5 | 36 |
| Three below | 24, 29, 34; rings of 1.7 | its lower half strikes up through the water three times, 0.8 | 26 |

**Groups, for one hunter (19 in all):** first area 2 Fishers, 3 Slips, 2 Darters; second area 2 Fishers, 2 Slips, 3 Darters, the Double; the Pine Islet, off the way, 2 Fishers and 2 Slips. They wake as hunters come near, never more than the base allows.

## The Heron Twins
Two herons, 6 blocks tall, legs like poles, a neck like a bent bow, a bill as long as a man. One is white and silver, the other is the green-black of deep water. Each has half a ring of silver behind its neck, and when one stands over the other the ring is whole. **They have one life and one bar.** One is always above, on the water. The other stands under it, feet to feet with the world, head down.

### The one below, and how to answer it
It is always seen: dark through clear water, walking where you walk. It cannot be struck through the surface. There are **three answers**:

1. **Stand still.** It loses you after two seconds and searches where the last ring was. In a party, one can move and the others stay quiet.
2. **Strike the bill.** When it stabs up and misses, the bill sticks out of the water for 2.5 seconds, as high as a man. Every blow on it counts for the one life, a quarter more. **Five blows and it is pulled through:** it lies on the water for 4 seconds, all of it, and every blow counts a quarter more.
3. **Lead it.** It stabs where the ripple was, whoever stands there. Bring the one above over the ring, and **it strikes its own twin**: a part of their life is gone and the one above is down for 3 seconds.

### Attacks
| | Attack | Warning | What | Way back |
|---|---|---|---|---|
| above | **Stitch** | 14, then 12, 12 | three stabs of the bill, 5 long, narrow; 0.7 each, the third bleeds. Each can be parried; a parry leaves it open for 2 s | 26 |
| above | **Fan** | 22 | opens a wing and sweeps, 5.4 long, 220 wide, 1.1, throws | 26 |
| above | **Stoop** | 36, ring of 3 | leaps up out of sight and comes down on somebody: 1.5. A rock it hits sinks. **A wave runs out from it, 11 far: jump it**, 0.6 | 36 |
| below | **Spear** | 26, ring of 2 | the bill comes up through the water: 1.4 | 50, stuck: see above |
| below | **Wake** | 28, a lane 16 long | it runs along under the water and its back cuts the surface: 1.0 | 30, slow and near |
| both | **Crossing** (phase 2) | 32, two lanes that cross where you stand | the one below comes up too and they pass each other at a run: 1.2. **Then they have changed sides** | 40, both above, both can be struck |

The one above and the one below take turns: no blow from below lands within a second of one from above.

**Changing sides:** every 25 seconds or so in the first phase the one above folds up and sinks, the other comes up where it was. Two rings, a second and a half, no blow. The white one stitches more, the dark one stoops more.

| Phase | New |
|---|---|
| 1, to half | the one above, Spear and Wake from below; changing sides |
| 2 | the Crossing. Two Spears one after the other, the second where you are going. The rocks begin to sink by themselves, one every 25 seconds, with a warning |
| 3, red gate only | three Spears. After each Crossing both stay above for eight seconds |

A party has it easier with the bill, since one leads and the others strike; one hunter can do everything alone.

## Clears and twists
- **Purge:** both areas. Then two rings spread on the empty water before the bridge, one from above, one from below. The Twins come when somebody walks there.
- **Hunt:** they are on the lake from the start, by the second area, with few others about. The one below follows wherever there is water. At the new phase they draw back to the bridge. The base's ambushes apply.
- **Hold:** the Ferry Lamp in the first area, on a raft: the only light above the water, and the lake wants it down where the others are. Waves come up out of the mirror. The Twins come last.
- **Darkness, healing, burst on death, time limit:** as the base does them. **Double elites:** two Doubles.

## Red gate
The sun is red and so is the other. Third phase as above. **Guest:** on the Pine Islet waits a Coralssus (`cataclysm:coralssus`); if its mod is missing, a Double stands there.

## The ending: a first ripple (13 s)
| Seconds | What |
|---|---|
| 0 to 3 | The one above stands quite still. The other comes up to it from below until they touch, feet to feet, and the two half rings are one. Then both are gone, like breath |
| 3 | One drop. **A ring goes out over the whole lake** |
| 3 to 10 | Where it has passed there is no lower world any more: sand, clay, weed, and small fish. The reeds begin to move. Behind the ring the water is only water |
| 10 to 13 | The sun lets go of the hills and rises, the mist goes, and there is wind, and birds. The chest rises |

## The hidden thing: a lantern
On the Pine Islet a hook hangs from the pine's lowest branch, and nothing is on it. But look down: in the lower world a lantern burns there. Touch the empty hook, and the lantern is on it, and it is lit, and below the hook is empty. One piece of the gate's spoils.

## Stone and sounds
Stone: stone bricks, calcite, moss. Out of the ring drifts a little mist, and now and then a ring opens on nothing. Sounds are the game's: drops, small splashes, amethyst for the bill, feathers for the wings.

## What must not look like
No upside-down city (the descent keeps that), no ice, no moon, no night. b1 is honey and b2 a market at night; this one is pale, wide, empty and quiet.

## Building notes
Hard parts: the lake's surface must read as water from the jetty and from above; the one below must be plain to see and never in the way; creatures must find their way over water. Order: ground and mirror, sky, herons, the fight between the two, creatures, clears, ending.

Limits: 160,000 blocks (aim 100,000), 28,000 boxes in all shapes, 45 carved models in view.

## Choices made
The water is the game's own. Hunters have no reflection. Nothing is closed in a purge. The one below cannot be struck through the surface. A jump over the wave is the only jump in the gate, and it can also be outrun or stood out on a rock.

## As built
Files: `GateB3.java`, `GateB3Place` (blocks), `GateB3Shapes` and `GateB3Bodies` (carved pieces), `GateB3Fight` (rings, rocks, turns), `GateB3Creature`, `GateB3Folk`, `GateB3Heron` (the one above, and the life of both), `GateB3Below`, `client/GateB3Art`, `assets/gateb3/`, and the biome `gate_b3`. About 43,000 blocks.

What differs from the plan above:
- **The water has its own colour** (0xB2D6C8) from a biome of ours. The gates' dimension has the void's biome, whose water is plain blue. The gate paints its biome on the water's layer when it begins and paints the void back when it ends.
- Decks are birch, walls calcite and roofs deep slate tile. Falling blocks in the lake bed are smooth sandstone and tuff, since sand would drop.
- **Stealing along with bent knees makes no ring.** Whoever sneaks can move unheard: a fourth answer to the one below, and a slow one.
- The one below has no life of its own. Blows on it go to the one above, who carries the bar. When the two change sides, the creatures stay what they are and exchange plumage, and after a Crossing their places too, so that nobody can tell.
- When the bill strikes its own twin, 3.5% of their life goes and the other is down for 3 seconds. After that the one below takes care for 18 seconds before it stabs near its twin again.
- With more hunters it takes more blows on the bill: two more for each.
- The bill can be led only while the one above stands: not while it leaps, runs or changes sides.
- In a hunt the one below only circles under its sleeping twin until that one wakes.
- A wake stops at a rock, a post or a bank.
- In a hold the Twins come by the lamp, where there are no rocks, and they go for the hunters, no longer for the lamp.
- At the ending the lake bed is laid in five and a half seconds, and no small fish are put in.
- Nobody digs in the lake, the hills or anything near the bridge; what stands in the south of the lake may be taken apart.

Checked without a game: both arrangements in all three clears (blocks, limits, way to heart, anchor, chest and every creature), every shape and stage, every creature's attacks, all views in both arrangements, and by a switch for the picture only the red light and the lake after the first ripple. The game's own path rules take a barrier with water in it for solid ground, so creatures can walk on the lake.

Only a game can show: how the water moves and looks from close by, and under a shader; whether the biome's colour is there at once or only after the first moments; whether the rings are plain enough to teach the rule; whether five blows on the bill are right for one hunter; how two rows of warnings read together in a Crossing; the frame rate while the lake bed is laid; sounds and their loudness.
