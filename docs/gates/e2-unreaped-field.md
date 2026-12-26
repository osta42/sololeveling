# Gate e2: The Unreaped Field
Rank E. Lord: Old Straw. 67 x 74 blocks with the land round it, of which hunters walk on 50 x 51. Planned 2026-12-26. Drawing: `e2-unreaped-field.svg` / `.png`. Look: `docs/shots/gates/worlds/e2-unreaped-field.png`. The idea, the twist of the fight and the ending come from `README.md`. Everything else is Claude's choice, for the owner to change (section 14).

**How to read the numbers.** Places are (x, y, z): x grows east, z grows south, y 0 is where hunters' feet are. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level. "Share" is what a blow is given as `power(share)`.

## 1. In one paragraph
A gold evening, and wheat higher than your head. There is no wind. Nothing moves, not an ear. Over the wheat stands a post, and on the post hangs a scarecrow, taller than any you have seen, with a scythe. Smaller ones stand along the lanes with their arms out. On some of them a crow is sitting. You pass one. Behind you a rope creaks. You turn round: it stands on the lane now, where you just walked, one arm raised, quite still. They were told to keep watch until the harvest was in, and nobody came. So the evening has not ended. While you look at them they are only straw. When the field is quiet, Old Straw comes down from his post. And when he falls, the wheat falls, all at once, all of it; the mill begins to turn, the sun goes down at last, and it is an ordinary night at harvest.

## 2. The one rule: they move only while nobody looks
**Decided on the server** (`GateE2Sight`), once for every scarecrow each tick. A scarecrow is **looked at** if any hunter of the party sees it. A hunter sees it if all of this is true:
1. **Alive, on their feet, and no chaff in their eyes** (section 7).
2. **In view:** it lies within 54 degrees to the left or right of where they look, and 42 up or down. That is a little more than a usual screen shows, so what is on the screen is always still. Turning the head is enough; the crosshair need not be on it.
3. **Near enough:** 40 blocks.
4. **A clear line** from the eyes to its head, its chest or its knees; one of the three is enough. A wall ends the line. So does **more than two blocks of standing wheat**. Stubble does not.

**What follows**
- Looked at: it stops within the same tick, in the pose it has. It can be struck and hurt just as at any other time. **To look at it is never a way to lose: it is the best way to fight it.**
- Not looked at for 6 ticks: it moves. In a red gate for 3.
- **It walks in jerks**, from one pose to the next, as in a film with pictures missing. A hunter only ever sees the poses.
- **It is always heard.** A rope and a wooden creak when it sets out, a dry rustle at every pace, from its own place, so that one hears from where. In wheat the ears nod above it, and nothing else in this field moves an ear.
- **It must announce a blow from behind.** A loud creak close by, and a ring of cold blue light round the hunter's own feet, 16 ticks before it lands. Step out of the ring, or turn round.
- **Caught in the act:** whoever turns and looks at it while its arm comes down stops the blow in the air. It is then stiff for 30 ticks whether looked at or not, and takes half as much again. This is the parry of this gate, and it costs no weapon skill.

**Fair for one hunter, who must turn their back on something**
- One blow at a time for one hunter, one more for each hunter more. Two blows at the same hunter are at least 30 ticks apart.
- They hold off at 2 blocks: they never push or block the way.
- Backs to a wall, the hunter sees everything that can come. That is allowed: then the stooks come (section 7).

**Never impossible to beat**
- None is out of reach: all stand on level ground, and wheat stops no blow, arrow or spell.
- If all are looked at, all can be struck. If none is, they come by themselves. Whatever is awake goes to the nearest hunter; it does not wait or hide. If it finds no way for ten seconds, it stands somewhere unseen 7 to 11 blocks from them instead.
- When two or fewer are left, chaff rises over each every three seconds, higher than the wheat, and a crow calls there.
- Old Straw keeps the rule only with his foot (section 8): his arms work whoever looks.

## 3. Layout
| Area | Place | Size | For |
|---|---|---|---|
| A The way in | (0, 0, 25) | 8 x 6 | A gap in the wall, grown shut with briar behind you. Straight ahead over the wheat: the post and he on it |
| B The field | all inside the wall | 50 x 51 | The first fight. Lanes 4 wide, four round glades, wheat between |
| C The threshing floor | (0, 0, -13) | 23 across | Old Straw's ground. A low wall, one gap in the south, 5 wide |
| D The last sheaf | in a corner of the south | 4 across | Hidden. No lane goes there |
| S The great post | (0, 0, -21) | 14 high | Where he hangs, 9 up, dark against the sky. Seen from everywhere |
| M The mill | (-15, 4, -33) | 17 high, sails 28 across | Outside. The one great thing. It stands still |

- **Finding the way:** post and mill stand in the north and are higher than all wheat. Lanes are paler than the ground beside them. Where lanes part stands a post with a lantern. And one can simply walk through the wheat: it holds nobody up.
- **No falls.** All is level. The field's wall is 3 high with briar on it. Who gets over it stands on the terraces outside, and beyond those is set back.
- **Three depths:** ears in front of your face; post and floor; mill, hills and sun.

### Two arrangements
| | 0, The Lanes | 1, The Round |
|---|---|---|
| Lanes | A crooked loop, west or east, meeting before the gap | A ring round an island of wheat |
| In the middle | Wheat | Wheat with a rick in it, 5 high |
| Dead ends | Both sides of the threshing floor | The same, lanes start at the ring |
| The last sheaf | South-east | South-west |
| Lantern posts, straw figures, creatures | their own places | their own places |

## 4. The wheat
- **A block of the gate's own**, `e2_wheat`, 3 or 4 high, built like the game's plants from flat pieces with its own pictures (`assets/gatee2`). The game's wheat is one block high and will not stand on itself. It is no wall: feet, blows, aims and arrows go through.
- **How much:** about 1,300 plants inside, 1,700 on the land outside: some 9,500 blocks. Each piece is 4 to 8 faces. They are part of the ground, drawn as grass is, so they cost no creature or carved shape.
- **It can be cut.** Any swing of a weapon cuts what stands within 2.6 blocks before the hunter. One can cut a view, and that is a good idea. After 15 seconds it stands up again: young, half high, whole. *What is cut here does not stay cut.* Until the end.
- **It is still.** Only what walks in it moves it: the ears nod for 14 ticks.
- **Old Straw's rows:** wheat he calls up on the threshing floor. It hides like other wheat, can be cut, and withers after 14 seconds.

## 5. Materials, light, colour
Nearly everything is Minecraft blocks.
- **Ground:** dirt, coarse and rooted dirt in furrows; lanes of packed mud, coarse and rooted dirt; stubble, poppies and cornflowers on their edges.
- **Walls:** cobble, mossy cobble, andesite; oak and flowering azalea leaves as briar.
- **Threshing floor:** mud brick with twelve spokes of sandstone, a worn ring where the ox went round, stone brick in the middle.
- **Mill:** cobble and stone brick, white clay, calcite; cap of dark oak. The sails are carved.
- **Things:** ricks of hay, a cart, lantern posts of spruce.
- **Light:** a sun a hand over the hills in the north, behind the post, so everything on it is dark. Gold haze from 30 blocks. Shadows violet, never black.
- **Accent:** gold, `0xE8B040`. **Warnings: cold blue, `0x66C8FF`**: the only blue in the gate but for the cornflowers.
- **Red gate:** the sun is red and half set, the wheat copper.

## 6. Carved shapes
| Shape | Boxes, about | Moves |
|---|---|---|
| `hall` | 1,400 | Sails (still; they turn at the end), far fields and trees, five straw figures with a crow each for both arrangements, crows circling over the last sheaf |
| `fall0`, `fall1` | 5,000 each | The wheat of the ending, in patches: each tips over from where he fell |
| `mawkin` | 210 | Six poses, caught, falls to straw |
| `stook` | 120 | Hops, throws, leaps, lies on its back |
| `straw` | 480 | Old Straw |
| `hurdle` | 40 | Shuts the gap to the floor; falls flat when the field is quiet |
| `doll` | 60 | The last sheaf |
| `coat` | 60 | What is left of him, on the post |

## 7. Creatures: two kinds
**The mawkin** (scarecrow, 0.8 x 2.1; health 1.0, damage 1.0, speed 0.30). *Its work: to be behind you.* Five for one hunter. A coat stuffed with straw, a sack for a head, a bucket or a hat. It keeps the rule of section 2.
- *Rake-down:* 16 ticks of warning, then a blow on everyone in the blue ring (1.6 blocks), share 1.0. After it 50 ticks of nothing.
- **Straw figures that never move have a crow on them.** The crow knows. A mawkin has none. This is told nowhere and can be learned at the way in, where one of each stands.

**The stook** (a sheaf that got up, 0.7 x 1.4; health 0.7, damage 0.8, speed 0.27). *Its work: to blind you and to make you turn.* Three for one hunter. The rule does not hold for it: nobody set it up to keep watch.
- *Chaff:* from 4 to 9 blocks, 14 ticks of warning, a ring 1.6 wide where the hunter stands; share 0.35, and **chaff in the eyes for 40 ticks**: this hunter's looks count for nothing until it is gone. The screen says so, and golden dust hangs round their head. Not twice within 8 seconds.
- *Leap:* from up to 4 blocks, 13 ticks of warning, share 0.7. Can be parried. After it, it lies on its back for 26 ticks and kicks.

They wake one by one as a hunter comes within 11 blocks, never more than six awake for one hunter.

## 8. The Lord: Old Straw
4 blocks to the hat, 1.7 wide; health and armour as every E Lord. One post for a leg, the beam of a hay cart through his sleeves, a sheaf for a head under a winnowing basket, and in the dark of the sheaf two lights. In one hand the scythe.

**How he moves:** in hops on his one foot, 3 blocks each, with a knock on the stones. **Only while nobody looks at him.** Whoever keeps their eyes on him keeps him where he is. But his arms do not stop.

| Attack | Warning | What it does | How to answer | After it |
|---|---|---|---|---|
| **Reap** | 22 ticks: the scythe goes back, a blue bow on the ground | Everything from 2 to 5.6 blocks round his front, 230 degrees. Share 1.3. Mows all wheat there | Go in close to the post, or out. Can be parried | 34 open; 60 if parried |
| **Row** | 18 ticks: he knocks once, a blue line runs out | A line 14 long and 1.4 wide towards a hunter; wheat shoots up along it. Share 0.9. One line for each hunter, at most three | Step aside. Cut the row, or use it to hide | 24 |
| **Stand!** | 26 ticks: he lifts his hat, two lights open, one low bell, blue edges show how far he sees | For 40 ticks **he** looks: 110 degrees, 24 blocks. Whoever walks or strikes in his sight is struck once, share 1.1, by crows. Whoever stands still is only another scarecrow | Stand still, or be out of his sight, or behind wheat. One may turn one's head | **50 open**: his head sinks |

The third is the rule turned round, and it is what a party does better: those beside and behind him go on fighting. One hunter has the 50 ticks after it.

- **Mawkins set out:** when he comes down, and again 25 seconds after both are gone, two are planted by the wall of the floor (a third more for each hunter more). So one hunter cannot simply stare at him. They give nothing and fall when he does.
- **Below half his health** he takes the scythe in both hands: 16 ticks after a Reap, warned again, it comes back low and close (0 to 3.4 blocks). First in, then out.
- **Red gate, second phase:** at half he tears the beam from his sleeve. Three rows at once; Stand! comes twice, the second from the other side; Reap always comes back.
- He cannot be stuck: if no hunter is within 14 blocks he comes looked at or not.

## 9. The clear
Rank E has the purge only, and no twists. All of the field, then the hurdle in the gap falls, he lets go of the post, and the Lord's fight begins. For one hunter: about two and a half minutes for the field, half a minute between, two for him.

## 10. The hidden thing
In a corner no lane leads to, crows circle over one spot of the wheat. There is a cloth with a jug and a basket, and a doll plaited from the last sheaf. *When the last sheaf is plaited the harvest is over.* Someone made it and never brought it in. Use it: it is carried to the post, and hangs there in the ending. One piece of the gate's spoils for the finder.

## 11. The ending
| Tick | What happens |
|---|---|
| 0 | He stands straight. The scythe drops from his hand |
| 24 | **The wheat falls. All of it, at once**, outward from him, in the field and on the hills. Wind, the first |
| 24 on | One can see everything: walls, lanes, the land. The sails of the mill begin to turn |
| 40 | Every mawkin and every straw figure lets its arms sink |
| 60 | His coat hangs on the post, his hat on it |
| 60 to 200 | The sun goes down. Blue dusk, first stars. Lanterns go on burning |
| 130 | The crows fly home, to the mill |
| 170 | "It is in." |

The chest stands on the threshing floor, before the middle.

## 12. Sounds and words
Only the game's own sounds, with other pitch. Setting out: fence gate and ladder, low. Pace: crop. Warning: rope and a wooden snap. Caught: a dry crack. Old Straw: wood on stone, wood block low. Stand!: one bell, low. Crows: a parrot, low.

Words: name of gate, Lord and creatures; "Something moved."; "You looked in time."; "Chaff in your eyes."; "The hurdle is down."; "Old Straw lets go."; "Stand!"; "The last sheaf. Somebody plaited it, and never brought it in."; "It is in."

## 13. Numbers against the limits of rank E
| | Limit | Here |
|---|---|---|
| Blocks | 60,000 | about 27,000 |
| Kinds of creature, creatures for one hunter | 2, 8 | 2, 8 (with the Lord: at most 2) |
| Areas before the Lord | 1 | 1 |
| Lord's phases, attacks | 1 (red 2), 3 | 1 (red 2), 3 |
| Boxes carved | 24,000 | about 13,000 |
| Carved things in view, moving | 20, 8 | the hall and at most 12; 8 |
| Stone ring | 5 high | hay, stripped spruce, mossy cobble; straw drifts from it |

## 14. Claude's choices, for the owner to change
1. Wheat hides scarecrows from view (two blocks of it). It could count as clear, which is easier.
2. The view is 54 degrees to each side, wider than most screens.
3. Turning round stops a blow and leaves the mawkin open.
4. A blade cuts wheat, and the wheat stands up again after 15 seconds.
5. A block of the gate's own for the wheat.
6. Crows mark the straw figures that are only straw. It is not explained.
7. Stooks do not keep the rule.
8. Old Straw's own look: whoever moves is struck.
9. No wind until the end.
10. The names mawkin and stook: old country words for a scarecrow and for sheaves stood together.
11. The mill turns and the sun sets when he falls.
12. The hidden thing is the last sheaf.

## 15. For whoever builds it
`GateE2` (the gate), `GateE2Place` (ground and lanes), `GateE2Wheat` (the block, cutting and standing up), `GateE2Sight` (the rule), `GateE2Folk` (mawkin, stook), `GateE2Straw` (Lord), `GateE2Fight` (one fight: wheat, eyes, whose turn, ending), `GateE2Shapes` (carving), `client/GateE2Art`. The block's own file has to lie in `assets/solo_leveling/blockstates`; its models and pictures are in `assets/gatee2`, made by `tools/GateE2Pictures.java`.

## 16. As built, 2026-12-26
All of sections 2 to 12 is in, for both arrangements. What differs from the first plan:
- The post has no cross-beam of its own; Old Straw's arms are wide enough. He hangs higher, so he is seen from the way in.
- Nothing is said when cut wheat stands up again. It is seen.
- Sound cannot be stopped from the server, so "Stand!" has one low bell and no silence.
- The falling wheat is about 4,000 boxes for each arrangement, not 5,000. All carving together is about 13,100 of 24,000.
- Shapes, poses, views and walking were checked without a game. How it plays was not.

**To look at first in a game:** the frame rate in the wheat; whether 54 degrees feels right on a wide screen; whether rope, creak and blue ring are enough warning from behind; whether a lone hunter manages five mawkins and three stooks in about two and a half minutes; Old Straw's hops round the hay bales and through the gap; the moment the wheat falls (blocks change to carving in one tick).
