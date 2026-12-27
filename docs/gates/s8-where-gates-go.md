# Gate s8: Where Gates Go
Rank S. Lord: the Ostiary, who keeps the doors (new, ours). 200 x 200 x 130 blocks. Planned 2026-12-26. Drawing: `s8-where-gates-go.svg` / `.png`. The look comes from `docs/shots/gates/worlds/s8-where-gates-go.png`. The rulebook gives "pieces of all the lost gates, adrift, joined by doors", "it fights with other gates' rules, one at a time" and "every door closes but yours". Everything else is Claude's default, for the owner to change (section 15). All names are placeholders.

**How to read the numbers.** Places are (x, y, z) from the middle: x grows east, z grows south, y is where feet stand. 20 ticks are one second. Health and damage "1.0" are an ordinary monster of the gate's level. **At** is the tick a blow lands, counted from the start of the attack; **power** is a share of that creature's own usual blow.
## 1. In one paragraph
When a gate closes, the place behind it has to go somewhere. It goes here. A violet dusk with no ground under it, and in it, adrift, pieces of every lost place, cut off cleanly where their gate shut: a strip of wheat with the head of a lighthouse stuck in it, half a lantern street with a giant's cup, a cherry tree and a quarter of a merry-go-round, a wave that never broke, half an hourglass. Door frames stand between them, and whoever goes through one is in the next place. The stars are gates as well, thousands of them, very far away, all shut. In the middle lies a round floor laid from eight of those places like a cake cut from eight cakes, and at its rim stand eight great doors. Somebody keeps them. He is very tall, he carries a lintel across his shoulders and doors for wings, and where a face should be he has an arch with light in it. He never shut out anybody. Nobody ever told him that he may stop. **Not told, only shown:** he is a gate himself, the first, and has never been closed.
## 2. Layout
| Mark | Area | Where | Size | y | Purpose |
|---|---|---|---|---|---|
| A | The Landing | round (0, 86), radius 8 | 16 across | -12 | Entry (0, -12, 86). Behind it stands **your door**, open, with daylight in it. Safe |
| B | The Field and the Lamp | oval (0, 60), 22 x 13 | 44 x 26 | -12 | Area 1. Ripe wheat, a trodden way, a stake with a hat; the head of a lighthouse, still lit |
| C | The Lantern Street and the Cup | round (-50, 42), radius 17 | 34 across | -8 | Area 2 by the west. Three house fronts with nothing behind them, lanterns, a giant's cup and candle |
| D | The Blossom and the Ride | round (50, 42), radius 17 | 34 across | -8 | Area 2 by the east. A great cherry tree, a quarter of a merry-go-round |
| E | The Wave | round (-58, 0), radius 17 | 34 across | -4 | Area 3 by the west. A standing wave fourteen blocks high, a ship's bow through it |
| F | The Hour and the Honey | round (58, 0), radius 17 | 34 across | -4 | Area 3 by the east. Half an hourglass with its sand, a wall of honeycomb |
| G | The Crossing | oval (0, 24), 17 x 11 | 34 x 22 | -4 | Area 4. Both ways meet. Empty door frames, planets on their arms, a sword as high as a house |
| H | The Eight Doors | circle of radius 28 at (0, -34) | 56 across | 0 | The Lord's ground |
| | Behind the doors | eight pieces round H | | | Seen, never walked: one for each door |

**Room:** x -100..100, y -50..80, z -104..100. `entry()` (0, -12, 86), `heart()` (0, 0, -34), `chest()` (0, 0, -38), `lordReach()` 24, `fallBelow()` -26, a fall costs a tenth.

| Arrangement | 0: "by the street" | 1: "by the blossom" |
|---|---|---|
| Way through | Landing, Field, Street, Wave, Crossing, bridge, Doors: about 200 blocks | Landing, Field, Blossom, Hour, Crossing, bridge, Doors: about 200 blocks |
| Side way | Blossom and Hour, joined to the Field and the Crossing too | Street and Wave |
| Anchor of a hold | your door, stood in the Field (0, -12, 58) | your door, stood on the Crossing (0, -4, 24) |
| Hidden thing | behind the hourglass (71, -4, -8) | behind the wave (-71, -4, -8) |

- **Ways** are five wide and climb half a block a step. In the middle of each stands a door frame, its inner edge alight. Nothing has to be jumped.
- **The bridge of doors.** From the Crossing to the Lord's ground there is nothing in a purge. When the last group is down, door leaves come up out of the depth one after another, turn, and lie down: the way is made of doors.
- **Edges are open.** One can be thrown off. It costs a tenth and sets back.

**From the Landing** (looking north). *Near:* the ragged edge, the first door frame. *The fight:* wheat, and in it small shapes; the lamp. *Far:* the eight doors in all their colours, a hammer as big as a house hanging over them, and behind everything a ring of stone a hundred and fifty blocks wide that has never been lit.
## 3. Drawing
[s8-where-gates-go.svg](s8-where-gates-go.svg): both arrangements from above, and the Lord's ground with its rules.
## 4. Materials, light and sky
| Part | Blocks |
|---|---|
| Under every piece | `deepslate`, `tuff`, `cobbled_deepslate`; its edge `deepslate_bricks`, with `amethyst_block` where it was cut |
| Field, lamp | `coarse_dirt`, `packed_mud`, `wheat`, `hay_block`; `white_terracotta`, `red_terracotta`, `ochre_froglight` |
| Street, cup | `polished_andesite`, `dark_oak_planks`, `red_nether_bricks`, lanterns; `smooth_quartz`, `calcite` |
| Blossom, ride | `moss_block`, `cherry_log`, `cherry_leaves`, `pink_petals`; `mangrove_planks`, `red_wool`, `white_wool` |
| Wave | `still_sand`, `prismarine`, `dark_prismarine`, `packed_ice`, `spruce_planks` |
| Hour, honey | `still_sand`, `smooth_sandstone`, `cut_copper`, `honeycomb_block`, `ochre_froglight` |
| Crossing | `deepslate_tiles`, `polished_deepslate`, `amethyst_block`, `oxidized_copper` |
| The eight wedges | `calcite` / `packed_mud` / `moss_block` / `cherry_planks` / `mangrove_planks` / `prismarine_bricks` / `blackstone` / `still_sand`; heart of `deepslate_tiles` and `amethyst_block` |

**Colour of the gate:** violet `#a888ff`. **Accent:** the same light, in every seam, every arch and his face. **Yours is gold:** `#ffd8a0`, daylight, only in your own door. **Warnings** take the colour of the rule that is in force; his own blows warn in violet.

**Sky by mood.** 0: violet dusk, paler at the rim, 900 small stars and forty gates one can make out. While a rule is in force the sky is the sky of that gate (eight moods). Third phase: darker, the stars fewer with every door that goes. Ending: they go out, one side to the other, until one is left; then day.
## 5. Creatures
30 for one hunter. **What belongs to doors and was never let in.** All are ours, made of locks, windows and draughts. Two attack one hunter at once, one more for each hunter more; at most `most()` are awake. A parry leaves the small ones open for two seconds.

| Creature | Health, damage, speed | Job | Look | Attacks |
|---|---|---|---|---|
| **Hasp** | 0.6, 0.7, 0.33 | swarm | A padlock as big as a dog on four old keys; its shackle is its jaw | **Clamp**: leaps 5, at 14, power 0.6, and holds the leg: slowed for 2 s. **Snap** at 12, 0.45 |
| **Draught** | 0.8, 0.85, 0.32 | flank | What comes in under the door: a long grey rag with cold light behind it | **Under the door**: goes flat, cannot be touched, slides behind a hunter, stands up; rakes 14 after, 0.9. **Rake** at 12 and 19, 0.45 each |
| **Doorbearer** | 1.9, 1.15, 0.22 | guard | A bent traveller with their own front door before them | Blows on the door do 0.15. **Shove** at 20, 1.0, throws 4. **Come in**: the door flies open and what is behind it reaches out 7 blocks, at 24, 1.2; it stands open for 44 |
| **Casement** | 1.1, 1.0, 0.24 | shoot | A tall window on thin legs, shutters for arms | **Look**: a shaft of light, 18 long, at 26, 1.0. **Elsewhere**: a second window opens beside the hunter, and the shaft comes out of that one, at 34, 0.9. **Shut** at 14, 0.6 |
| **Portcullis** (elite) | 4.0, 1.35, 0.23 | charge | A bull with a gatehouse for a chest | **Charge**: 30, up to 14 blocks, 1.4, never over an edge. **Drop**: rears, the grille comes down, at 26, 1.5, bleeding; stuck for 44. **Hook** at 16, 0.8 |
| **Knocker** (elite) | 3.6, 1.2, 0.20 | pound | A walking door with a bronze face as big as a wheel, a ring in its mouth | **Three knocks** at 18, 34, 58: round it 3, round it 4, then a wave over the ground 9 wide that can be jumped; 0.5, 0.6, 1.3; then open for 44. **Come in**: two Hasps out of its own door, at most every 25 s. **Clap** at 16, 0.8 |

**Guest of a red gate**, in the side way: `cataclysm:ender_golem`. Without that mod a Portcullis and a Knocker.
## 6. The purge, minute by minute
| Minute | Group | Where | Who (one hunter) |
|---|---|---|---|
| 0:30 | 1 | Field | 6 Hasps in the wheat, 1 Doorbearer on the way |
| 2:30 | 2 | Street or Blossom | 4 Draughts, 2 Casements, 2 Doorbearers |
| 5 | 3 | Wave or Hour | 1 Portcullis, 4 Hasps, 2 Casements, 1 Draught |
| 8 | 4 | Crossing | 1 Knocker, 3 Doorbearers, 2 Casements, 1 Draught |
| 11 | | | The bridge of doors comes up |
| 12 | Lord | the Eight Doors | 6 to 8 minutes |

**Hunt.** The bridge lies from the start. He comes to the Crossing to meet them and fights there with what is his own. When his first third is gone he steps through a door to his own ground, and there the rules begin. Groups 1 and 3 stand asleep. If nobody is near him for twenty seconds he comes out of the door frame nearest to them.

**Hold.** What they defend is **their own door**. It has been set up in the midst of the place, and everything here that was never let in wants through it. Six waves, seven in a red gate, out of the door frames round it. Then the bridge comes up and he waits on the other side. The door grows dim as its strength goes.
## 7. The Lord: the Ostiary
**Look.** 9.7 blocks tall. A long robe over two stone pillars; a stole; a lintel across his shoulders; for a head an arch of nine stones with light in it and a keyhole in the light. From the lintel hang ten door leaves, five a side, each from another gate, that spread like wings. In his right hand a key as long as he is tall, bit downwards; at his left a ring of eight keys. **By outline:** a man under a beam, with wings of planks.

`GateLord.lord(Rank.S, 1.5, 0.25)`, held to the ceiling. Three phases, red or not. He has no helpers.

**What makes this fight itself**
1. **One rule at a time.** He lifts the key and turns it in the air, and one of the eight doors opens. Its gate's rule holds on the whole floor for 22 seconds. The arch of his face takes its colour, and so does the sky.
2. **A door can be shut.** Whoever strikes or pushes an open door drives its leaves together: six pushes for one hunter, up to nine for four. Left alone it creeps open again. When it falls shut the key turns back in his hand: he is open for 70 ticks, and that door stays shut until his next phase. To do it one must leave him and turn one's back. That is what a party does better.
3. **An open door leads somewhere.** Go through, and one comes out of the door across the floor. So it is also a way out.
4. **The hammer and the wave do not know him.** What comes out of a door harms whoever is in its way, him too, where the table says so.

| Phase | Health | Doors | What changes |
|---|---|---|---|
| 1 | 100 to 66 | Lamp, Field, Wind | His wings are half shut |
| 2 | 66 to 33 | Blossom, Ride, Sea | The wings open. **Through** joins. Shut doors come back |
| 3 | 33 to 0 | Anvil, Swords, then whatever is left | **The place ends.** Each rule lasts 15 seconds. When it is over its door falls shut for good, and the outer half of its wedge breaks off and goes down. Eight doors, eight pieces. In the end there is only the heart |

## 8. His own attacks
| Attack | At | Reach | Power | Warning | Opening |
|---|---|---|---|---|---|
| **Sweep**: the key low from right to left, and back | 22, 42 | 8.5, 170 degrees | 1.1, 0.9 | Violet bow over the ground. Can be parried | 26; parried 40 |
| **Lock**: drives the key into the floor and turns it | 28; the turn 40 | 3.4 round a place up to 8 ahead; then 6 round it | 1.5; 0.7 | Rings | 46: it sits fast |
| **Between two leaves**: two door leaves rise beside a hunter and clap shut. For a party, on two | 28 | 2.2 round the place; out to the front or back | 1.2, bleeding | The leaves stand up first | 24 |
| **Through** (phase 2): he folds up into his own arch and is gone. A door across the floor lights up, he comes out and thrusts | 46 | lane 13 x 3 | 1.4 | The door, 22 ticks before; then the lane | 34 |
| **Turn the key** | 34 | | | The key goes up | He stands still for 50 |

## 9. The eight rules
| Door | Taken from | The rule | What comes out of the door | What to do |
|---|---|---|---|---|
| **Lamp** | e1 | A beam goes over the floor. In it he takes 1.4 times, outside it 0.35 | Every 7 s the beam stops on a hunter and burns, 26 warned, 0.9 | Fight him where the light is |
| **Field** | e2 | He stands still while anybody looks at him, and is hard as wood (0.35). When nobody looks, he comes, twice as fast, and **reaps**: at 24, round him 7.5, 1.4 | Nothing | Look away, step out of it, strike: open for 56 |
| **Wind** | e6 | Every 4.5 s a gust from the door throws everyone 5 blocks. In his lee nothing blows | Three kites dive, 26 warned, 0.7 | Stand behind him or near the door |
| **Blossom** | a2 | Three buds stand at the rim. While one stands he takes half | Shears: a line over the whole floor through a hunter, 3 wide, 30 warned, 1.2 | Strike the buds, one blow each |
| **Ride** | d6 | Two rings of wooden horses run round him, against each other, at 9 and 18 blocks | Being run over: 0.6 | Between the rings, or with him in the middle |
| **Sea** | s3, s2 | Every 6 s a wave goes over the whole floor; it has one gap, 7 wide | 1.0, throws 6 | Into the gap, or into his lee |
| **Anvil** | s1 | A hammer hangs over the hunters and falls: its shadow follows one, stands still for 24, 5 across, 1.7 | It hits him too: 3% of his health and open for 60 | Lead it over him |
| **Swords** | s6 | Swords fly out of the door, one every 26 ticks, each at the next hunter, 0.5. Each can be parried and flies back at him: 1% | | Stand and parry |

At least 12 ticks lie between two things from a door, and none lands in the first 30 ticks of a rule. What a hunter's parry or the hammer does to him never goes below the end of a phase.
## 10. How it plays
**Alone:** sweep, lock, key; the Lamp. Fight in the beam, or run for the lamp's door and shut it: 6 blows, about 4 seconds, with him walking up behind. **Four:** two at the door, two at him. In a hunt and in a hold the same.
## 11. Red gate
Doors leave one second less between their blows, the violet is wine-red, the guest stands in the side way. No phase more.
## 12. The ending, second by second
| Second | What happens |
|---|---|
| 0 | The last blow. The wings hang. He looks at the key, a long time |
| 1.5 | He turns it round and puts it into the keyhole in his own face |
| 3 | He turns it. The light in the arch goes out. The robe falls together. What is left standing is an arch of old stone with a key in it |
| 3.5 | The eight doors slam, one after the other, round the floor from the left: with each the piece behind it goes down out of sight, and an eighth of the stars go out |
| 9.5 | The great ring in the north breaks and sinks. It is nearly dark and quite still |
| 11 | Somebody knocks. Three times |
| 12 | **Your door** stands behind the arch. A line of gold under it. It opens: daylight over the whole floor |
| 16 | The chest rises in the light |
## 13. The hidden thing: the smallest door
In the side way, alone at its far edge at (62, -4, -13) or (-62, -4, -13), stands an ordinary little door of planks, just higher than a child, with a mat before it and a lantern beside it. It leads nowhere. Knock (touch it): after two seconds somebody knocks back, and it gives one piece of the gate's own spoils (`stage.find`). At the ending, when all is dark, that same knock comes first.
## 14. Gate stone and sound
**Stone:** `deepslate_bricks`, `cracked_deepslate_bricks`, `amethyst_block`; doors of four kinds of wood lean against it. It leaks violet dust. **Sound:** hinges, bolts and knocks from the game's own doors, low; each rule brings the sound of its place. No music.
## 15. Choices made
| Choice | Instead of | Why |
|---|---|---|
| "The Ostiary" (an old word for a doorkeeper) | "The Gatewarden" of the rulebook | The pack's Citadel already has a Gate Warden |
| Eight rules, each with its own door and wedge | A list of rules without a place | One sees which rule holds, from where, and how to end it |
| Hunters can shut a door | Waiting until a rule is over | It gives them a say, and four hunters something to share |
| Walked ways with door frames in them | Doors that move hunters over a gap | Creatures can follow, a party stays together, nobody needs to find out how it works. Doors that carry are kept for the last ground |
| Rules from e1, e2, e6, a2, d6, s3, s1, s6 | Others of the 25 | They read at once without a word, and none needs its own terrain |
| His ground breaks away in the third phase | A stronger third phase | "The place ends round them", and it is the ending begun early |
| No text at all | Names of rules on the screen | "Nobody explains it" |

## 16. As built
Files: `GateS8`, `GateS8Place` (blocks), `GateS8Bodies` and `GateS8Shapes` (carvings), `GateS8Folk` (six creatures), `GateS8Ostiary`, `GateS8Run` (the eight rules), and `client/GateS8Art` with `client/GateS8Moves`. What is kept per stage is in one `StageMap`.

**Size:** about 49,000 blocks of 250,000; 4,187 boxes of 24,000. The ways, all groups and all waves can be walked to in both arrangements and all three clears. The Lord's ground is reached once the bridge of doors is down.

Where it differs from the plan above:
| Thing | As built | Why |
|---|---|---|
| Blows from outside | While he stands on his own ground he takes 0.3 times what comes from more than 32 away from its middle | Nobody shoots him from the Crossing |
| A hunt | He goes between the pieces after 20 seconds without a hunter on his; from the second phase on he fights at home | He is never stuck across a gap |
| Through | The thrust lands 14 ticks after he comes out | A fair warning |
| The Lamp | One round of the beam takes about 8.6 seconds; 7.6 in a red gate | It finds, stands, then burns |
| Hands on a great door | A gold ring of light hangs in the open doorway: hit or use it | One sees where to push |
| Your door | Stands open behind the hunters when they come in, shuts for nobody, and is the thing to defend in a hold | It is the door the ending brings back |
| The ending | 16 seconds | The doors need time to slam one by one |
| Guest in a red gate | Ender Golem from Cataclysm; without that mod a Portcullis and a Knocker | They wait in the side way |

**Only a game can show:** how hard the eight rules are together with him, whether six blows on a door are the right number, the bridge coming down leaf by leaf, whether the third phase leaves enough floor, and how removing a far piece at once feels on a slow PC.
