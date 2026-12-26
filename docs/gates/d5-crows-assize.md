# Gate d5: The Crows' Assize
Rank D. A bare hill 84 blocks across with a tree 50 high on it. Lord: **The Crow Judge**. Planned 2026-12-26. Drawing: [d5-crows-assize.svg](d5-crows-assize.svg) ([picture](d5-crows-assize.png)). Look: `docs/shots/gates/worlds/d5-crows-assize.png`. Everything here is Claude's default, for the owner to change (section 14).

**How to read the numbers.** Places are (x, z) or (x, y, z) from the middle of the court: x east, z south, y 0 is where feet stand in the court. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level. Power is the share given to `power(...)`.

## 1. In one paragraph
Grey wind on a bare hill in winter. On top stands one enormous tree without a leaf, and it is black, because every twig has a crow on it. Thousands more go round it in slow wheels. Under the tree somebody has built a court out of what a hill has: drystone walls, sheep hurdles, fence posts. There is a bench, a dock, and twelve posts with twelve crows on them. White pages blow over the grass. It is the papers of a case that nobody has ever closed, and by now nobody knows whose it was. So the court takes whoever comes. The Judge sits on the bench in a wig of wool that sheep left on the walls. He lifts his maul, points at one hunter, and ten thousand heads turn. At the end the case is dropped. The crows leave, all of them, and the tree is only a tree.

**Not here, on purpose** (lead, 2026-12-26): no ropes, no bodies, no executions. The tree is the court's great tree. The word "guilty" is never written; a claw that points is enough.

## 2. The idea to play: who is named
**The Judge names one hunter. The Jury, twelve crows and their cloud, goes for that hunter and nobody else.**

| | |
|---|---|
| **The named one** | Shines, so all can see who it is. Their own blows hardly touch the Jury (15%): it is all round them |
| **The others** | Their blows count in full. About six good ones scatter the Jury. This is the party's answer |
| **Alone, first answer: the Judge himself** | The Jury flies straight at the one it wants. Stand so that he is between, and it goes into *him*. Crows mob what is in their way. His wig goes over his eyes and he stands open for 5 seconds. **The best opening in the fight, and a party can use it too** |
| **Alone, second answer: what shines** | Three things from the case stand in the court: a bell, a mirror, a key as long as an arm. Strike one: it rings and flashes, and the Jury goes to that and forgets the hunter. Each is dull for 40 seconds after |
| **No answer** | Run. It is a little slower than a hunter who sprints. It pecks for 12 seconds and then goes home |

The hill teaches it before the court does: Pleaders cannot leave a shining thing alone either (section 6), and one stands on the way.

## 3. The way in and the parts
Hunters arrive at (0, -10, 37), at the hill's south foot, looking north and up.

| | Part | Where | Ground | What is there |
|---|---|---|---|---|
| A | **The foot** | ring, radius 34 to 42 | -10 | Turf, a drystone fell wall round it with a gap where the hunters came. Behind the wall the land falls away into haze |
| B | **The crag** | x -14..14, z 19..27 | -10 to 0 | Bare rock under the court's south wall. No way up on foot |
| C | **The road** | from (0, 37) round the west or the east side, 4 wide | -10 to 0 | Old flags, half steps only |
| D | **The Fold** (west) | middle (-19, 24), radius 8 | -7 | A round sheepfold. The road goes in at one gate and out at the other. Low walls to stand on |
| E | **The Stones** (east) | middle (19, 24), radius 8 | -7 | Nine standing stones, 3 to 6 high, leaning with the wind |
| F | **The Gallery** (west) | middle (-25, 5), 12 x 10 | -2 | Three rows of benches where those who watch would sit. They look over the wall |
| G | **The Pens** (east) | middle (25, 5), 12 x 10 | -2 | Hurdles in a zigzag: a queue for people who are still waiting |
| H | **The court** | middle (0, 0), radius 18 | 0 | Trodden earth and flags. **Heart and chest (0, 0, 0).** Wall 3 high; gateways west and east, 4 wide |
| I | **The bench** | x -8..8, z -17..-12 | 4 | Fieldstones and one great slab. The Judge's place is (0, 4, -15) |
| J | **The jury** | x 15, z -6..6 | 0 | Twelve posts in two rows. In arrangement 1 it stands in the west |
| K | **The dock** | (0, 12), radius 3.5 | 0 | A half ring of hurdles, open to the bench |
| L | **What shines** | bell (-11, -8), mirror (9, 10), key (-12, 8). In arrangement 1 mirrored | 1.5 | Each on a small cairn |
| M | **The tree** | (0, -27), trunk 7 thick | 0 to 50 | Leans east, as all that lives here does. Its boughs hang over the bench |
| N | **Behind the tree** | (0, -33) | 0 | Round both ends of the bench. The hollow (section 12) |

- **From the entry.** *Near:* the gap in the wall, bent grass, pages. *The fight:* the hill, the road going off to one side, the wall on top. *Far:* the tree over everything, the wheels of crows, one low band of light in the west. **The great thing is the tree.**
- A fall below y -20 (over the fell wall) sets the hunter back at the foot. No cost: nobody is meant to fight there.

### The two arrangements
| | 0, "By the Fold" | 1, "By the Stones" |
|---|---|---|
| Way | West side: Fold, Gallery, west gateway | East side: Stones, Pens, east gateway |
| Closed | East road: a great bough lies across it. East gateway: walled up | West road and west gateway, the same |
| Area 1 | A round yard with one gate in and one out: they sit on its wall | Open ground with tall cover |
| Area 2 | Rows of benches, open to the sky | Narrow lanes between hurdles |
| Court | Jury east; bell and key west, mirror east | Mirrored |

## 4. Materials, light, sky
| Part | Blocks |
|---|---|
| Hill | `tuff`, `coarse_dirt`, `rooted_dirt`, outcrops of `stone` and `andesite`, `podzol` where heath grows; thin `snow` in the lee of walls; `dead_bush` |
| Road | `cobblestone`, `andesite`, `tuff` and their slabs |
| Walls | `cobblestone`, `mossy_cobblestone`, `andesite`, with `cobblestone_wall` and `andesite_wall` for a broken top |
| Court | `packed_mud`, `coarse_dirt`, flags of `tuff` and `andesite` |
| Bench | `stone_bricks`, `cobbled_deepslate`, a slab of `polished_deepslate` for the desk |
| Hurdles, posts, benches | `spruce_fence`, `spruce_trapdoor`, `stripped_spruce_log`, `spruce_slab` |
| Tree | `acacia_wood` (its bark is grey) with `dark_oak_wood` in the shade; down to the thickness of one block. The twigs are carved |
| Stones | `stone`, `andesite`, `tuff`, lichen of `calcite` |

**Accent: the low sun's brass, `#e6c27a`:** the band in the west and the few things that shine. Everything else is grey, brown, black and paper white. **Warnings are red, `#ff3b30`:** there is no red anywhere else but the seals. **Light:** unseen lights 13 at y 4 over all ground. **`light()`:** even and cool, about 0.85 of day. When a hunter is named it falls by a tenth, when the whole flock rises by a quarter, with the brass band the last thing left. After the end it turns warm. **`fog()`** `#8f979d`, near 40, far 190. **Sky:** `dome` pale grey over the horizon, slate above; three grey banks that move with the wind; the brass band in the west at 3 to 9 degrees; far fells. **Red gate:** the band is blood red, the sky darker, the wool of the wig is stained.

**The wind** blows from west to east, all the time, in slow gusts. Everything that is carved and light bends with it, all at the same moment, so that a gust can be seen crossing the hill: grass, pages, the Judge's robe, the wool. When he falls, it stops.

## 5. Carved models
| Shape | Size, blocks | In view | Moves | Boxes |
|---|---|---|---|---|
| `hall`: twigs of the tree, bent grass, heather, pages under stones, rails | whole room | 1 | Grass and pages with each gust | 3,200 |
| `roost`: the crows in the tree, in eight parts | tree | 1 | Heads turn; part after part leaves | 1,500 |
| `wheel`: 220 crows in a broken ring | radius 40 | 5, each its own size, height and pace | Round the tree; wings beat; away | 1,250 |
| `stream`: 150 crows in a line that winds to the light | 130 long | 1 | As above | 850 |
| `cordon`: a wall of crows round the court | radius 15 | 1, after the turn | Round and round | 1,100 |
| `papers`: twelve pages in the air | 60 | 1 | Blown over the hill | 40 |
| `jurybox`: twelve crows on their posts | 7 | 1 | Turn, leave, come back | 160 |
| `heap`: crows asleep on the bench, before he is there | 4 | 1 | Rise up together | 180 |
| `bell`, `mirror`, `key` | 2 | 3, and 1 on the way | Swing, flash | 40 each |
| `gate`: hurdle in the gateway, crows on it | 4 | 1 | Opens | 60 |
| `hoard`: the nest and who is in it | 2 | 1 | One eye | 90 |
| `last`: the last crow | 1 | 1, in the ending | Looks; goes | 30 |
| Tipstaff, Pleader, Jury, Judge | - | up to 8 | All | 170, 80, 420, 620 |

**Ten thousand crows, cheaply.** A crow in the air is five boxes: a body, two wings up, two wings down. Whole groups show one pair of wings or the other in turn, so hundreds beat their wings with a few bones. About 1,900 are drawn; the eye does the rest. None of them is a creature.

## 6. Creatures
Rank D has two kinds, eleven in all. Both live by what the court is: one brings people in, the other talks.

### The Tipstaff (3; hunt 2)
An old rook as tall as a man on long bare legs, coat of worn feathers down to the knee, collar of white paper, and a **shepherd's crook** with a brass tip. Walks slowly, never in a hurry. 1.0 x 2.6. Health 1.7, damage 1.0, speed 0.24. **Its job: fetch.** It pulls a hunter out of cover or out of the party to where the Pleaders are.

| Attack | Warning | Blow | Power | Parry | Way back |
|---|---|---|---|---|---|
| **Crook.** Reaches out and hooks | 16: the crook goes back over its shoulder, bell-like scrape | Reach 5.5, narrow. Pulls the hunter to 1.8 blocks before it | 0.4 | Yes: it is pulled itself, falls forward, open 45 | 20 |
| **Tip.** A jab with the brass end; always after a crook that caught | 12 | Reach 3.4 | 0.9 | Yes, open 30 | 16 |
| **Three knocks.** On the ground: every Pleader awake goes at the hunter it looks at, at once and together, for 5 seconds | 36, one knock each 12 | None | - | A stagger stops it | 20 |

### The Pleader (8; hunt 5)
A crow the size of a dog with white bands at its throat and spectacles of bent wire. It never stops talking. Sits on walls, posts and stones until woken. 1.0 x 1.1. Health 0.75, damage 0.8, speed 0.3. **Its job: from above, in turns.** Flies round its hunter 7 blocks out and 4 up, and comes down one at a time.

| Attack | Warning | Blow | Power | Parry | Way back |
|---|---|---|---|---|---|
| **Stoop.** Down in a straight line | 14: hangs still in the air, wings up, a long caw | Along its line, 0.9 wide | 0.7 | Yes: it tumbles, open 50 | **On the ground for 40 ticks after every stoop, hit or miss: then it can be struck** |
| **Peck.** On the ground, twice | 12 | Reach 2 | 0.4 each, the second leaves Bleed | Yes, open 30 | 14 |
| **Objection.** Stands before a hunter who raises a bow or stays far off, and shouts | 14: puffs up to twice its size | Cone 6, pushes back 4 | 0.2 | No | 24 |

**What shines.** A Pleader within 14 blocks of a thing that has just been struck flies to it, lands, and turns it over for 4 seconds, open. Then it is taken: dull for 40 seconds.

**Awake together:** at most six for one hunter. Knocked for, they still come in twos.

## 7. Purge and hunt
**Purge.** Areas 1 and 2, then the court.

| Group | 0 | 1 |
|---|---|---|
| 1, five | Fold: 4 Pleaders on the wall, 1 Tipstaff at the far gate | Stones: 4 Pleaders on the stones, 1 Tipstaff between |
| 2, six | Gallery: 4 Pleaders on the back rows, 2 Tipstaffs in the aisle | Pens: 4 Pleaders on the posts, 2 Tipstaffs in the lanes |

A mirror stands on the way at the second area. The hurdle in the gateway is shut and crows sit on it. **When the last is down** they fly up, it swings open, and a gavel is heard three times.
**The moment.** On the bench lies a black heap. Nearer, it is thirty crows asleep. When the first hunter stands in the court they go up together in one spout, turn once, and come down as a robe, and he is in it.

**Hunt.** Seven creatures: group 1 has 3 Pleaders and 1 Tipstaff, group 2 has 2 and 1. The gateway stands open and the bench is empty; the Judge goes over the hill and comes down on hunters from above (the base's ambush). **At half his health he goes back to the bench** and calls the rest of the fight there. Jury, bell, mirror and key are in the court, so before that he does not name anybody.

**Hold:** not rolled at rank D. **Twists:** the base's own; nothing here needs a change.

## 8. The Crow Judge
**Look.** Four blocks tall, bent forward. A robe that is nothing but wings, wide at the foot, ragged, with two lapels of old red cloth. A full wig of grey sheep's wool in rolls down to his chest, a small black square on top. From under it comes a long bone-grey beak. One eye is brass; wire spectacles. Round his neck a chain of office: keys, buttons, a coin, a seal. In his right claw a **maul** made of a gatepost with iron bands. In his left the charge: one page that never ends and trails over the ground behind him. **From 40 blocks:** a black bell with a white head and a hammer.
**Carries himself** like someone very old who has never been contradicted. Walks slowly, hops when angry. 2.0 x 4.2. Damage 1.45, speed 0.24. Health is the base's for rank D, under the ceiling of 12,600 for one hunter. Throws 5 blocks.

| | Attack | Warning | Blow | Power | Answer | Then |
|---|---|---|---|---|---|---|
| 1 | **Order.** The maul comes down | 22: up over his head, with a creak | Before him, reach 5, arc 60, and a ring 3 wide where it lands | 1.4 | Parry: it bounces, he staggers, open 40. Or step aside | Stands over the maul for 26: **open** |
| 2 | **Overruled.** One wing, then the other | 14, then 9 | Reach 4.6, arc 130 | 0.7, 0.6 + Bleed | Parry either. The second comes from the other side | 18 |
| 3 | **Adjourned.** The robe opens and he goes up, 9 blocks, and down on a hunter | 34 in the air: a ring on the ground that follows for 20 and then stays | Ring 2.6 | 1.5 | Get out of the ring | **His beak is in the ground: open 50.** After the turn he does it twice, and only then sticks |
| 4 | **The sentence** (section 2). Points, reads, strikes the ground | 40 | The Jury | pecks 0.3, every 14 ticks, each third leaves Bleed | Section 2 | Goes on himself, but only with 1 and 2, and with longer rests |

**Openings:** after Order, after Adjourned, after a parry, and 100 ticks when the Jury has gone into him. In that time he takes a quarter more.

**The turn at half health: "All rise."** 60 ticks, untouchable. He goes up on the bench and strikes it three times. With the first blow every head in the tree turns. With the second the tree empties, all at once, with a noise like a sea. With the third they stand round the court as a wall, 15 blocks out, and the light is what comes between them. From then on:
- Whoever touches the wall is pecked (0.4 at most once a second) and pushed in. It is always seen and never moves in fast.
- The Jury comes sooner: every 22 seconds instead of 32.
- Adjourned comes twice in a row.
- In a party of three or more two hunters are named, one after the other.

**Red gate** (one phase more): the turn is the phase. New after it: **Quills**, 24 ticks: he shakes the robe, and three rows of feathers strike the ground like pens, fanning out from him, 0.8 each; stand between the rows.

**Better with a party:** the sentence. **None that one hunter cannot handle:** section 2.

## 9. The flock's moods
`stage.mood(n)`, seen by the art of tree, wheels, sky and light.

| | Mood | Seen |
|---|---|---|
| 0 | Sitting | Heads turn a little, wheels go slowly |
| 1 | Named | All heads turn to the court. Wheels tilt and draw in |
| 2 | Risen | The tree is half empty, the cordon stands, wheels low and fast |
| 3 | Hush | The wind has stopped. Nothing moves |
| 4 | Leaving | Part after part, towards the light |
| 5 | Empty | Warm light; the tree |

## 10. The ending: the court rises (300 ticks)
| Seconds | What is seen | Heard |
|---|---|---|
| 0.0 | He lets go of the maul. The robe opens, and it was crows: they fly out of it, and there is nobody inside | Wings |
| 1.5 | The wig sinks to the ground and lies there | |
| 2.0 | **The wind stops.** Grass stands up straight. Pages come down where they are | Silence for the first time |
| 3.5 | Heads in the tree turn, one after another, to the empty bench | |
| 4.5 | One crow says something, once | One caw |
| 5.0 | The tree lets go: part after part, from the west side on. Wheels open and become one long line | Like a sea, going out |
| 5.0 to 11.0 | The line goes over the hunters and away into the band of light. Its shadow crosses the hill | Fainter |
| 11.0 | **The tree is empty.** It is large and quite ordinary | |
| 12.0 | The band has grown: evening sun comes over the wall and lies on the court. One is left: it stands on the bench, looks at the hunters, first with one eye, then the other | |
| 13.7 | It goes after the rest. **If the hidden thing was found, it is white** | Two wing beats |
| 15.0 | The chest is up; the way out is open | A lark, far up |

## 11. Stone and leak
Ring of `cobblestone`, `mossy_cobblestone`, `acacia_wood`, `spruce_fence` and one block of `gold_block`. Black feathers (`SQUID_INK`, thin) and pages (`WHITE_ASH`) drift out, always to the east. At its foot four posts, and a bell on the tallest. Now and then, a caw.

## 12. The thing to find
**Behind the tree, a hollow between two roots.** In it a nest of everything that ever shone: buttons, a watch, spoons, a little mirror. In the nest sits a **white crow**, asleep. She was the witness; nobody ever called her. Whoever touches the nest wakes her. She opens one eye, looks, and pushes something over the edge (`find(hunter)`). She stays where she is until the end, and then she is the last to go.

## 13. Sounds
All from the game, with pitch: caws from `PARROT_HURT` and `PARROT_IMITATE_VEX`, pitched far down; wings `PHANTOM_FLAP`, `ENDER_DRAGON_FLAP` far off; maul `WOOD_PLACE` and `ANVIL_LAND` at 0.5; pages `BOOK_PAGE_TURN`; wind `ELYTRA_FLYING` very low, `BREEZE_IDLE_AIR`; bell `BELL_BLOCK`. No sound files of our own.

## 14. Choices the owner may want to change
1. **He is made of crows,** and at the end there is nobody in the robe. The other way: a man under it, or one old crow.
2. **A lone hunter's answer** is to put the Judge in the flock's way, or to strike what shines. An easier way: the Jury can always be struck.
3. **Nobody is told what the case was.** Pages have lines but no words.
4. **The named one shines** (the game's own outline), so that the others see who needs them.
5. **No hold,** by the rank's rule. A hold would suit the dock.
6. **The white crow** changes only who leaves last.
7. **The colour:** winter grey with one band of brass. The other way: dusk, with lanterns on the posts.

## 15. As built
What the code does where it differs from, or adds to, the plan above.
- **Moods** have seven numbers: 0 sitting, 1 named, 2 risen, 3 risen with one named, 4 hush, 5 leaving, 6 empty.
- **A hunt** has seven creatures (three Pleaders and a Tipstaff below; two and one above), an open court and an empty bench. The Judge sentences only once he has risen; until then he hunts with Order, Overruled and Adjourned. When the base puts him near a hunter he comes from above.
- **"All rise"** happens at half health in every gate. In a red gate it is the change of phase, in others it is his own turn, during which he cannot be hurt.
- **Quills** are five rows, not three. Each feather is marked in red first and stays in the ground for two seconds.
- **The Jury** is one creature, drops nothing and counts for nothing. The named hunter's blows do 15 percent to it, everybody else's all. It is out for 12 seconds at most.
- **The wall of crows** starts to push at 14.3 blocks from the middle, 1.3 seconds after it is seen to rise. Only hunters on the level of the court are pushed.
- **What shines** flashes for 5 seconds and is dull for 40. There are four: bell, mirror and key in the court, one more mirror below on the cairn.
- **At most two officers attack at the same time,** and one more for each further hunter. Pleaders sent by three knocks do not wait for that.
- **If nobody comes to them for 35 seconds,** a group wakes and comes.
- Two of the finest twig pieces are drawn as one, to stay under the count of shapes: 20,166 of 24,000. 34,162 blocks of 90,000.
