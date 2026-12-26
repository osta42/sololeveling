# Gate e3: The Tollbridge
Rank E. Lord: The Toll. 88 x 60 x 106 blocks, of which hunters use a bridge 41 long and 11 wide and a square 21 x 20. Planned 2026-12-26. Drawing: `e3-tollbridge.svg` / `.png`. Look: `docs/shots/gates/worlds/e3-tollbridge.png`. The idea, the twist of the fight and the ending come from `README.md`. Everything else is Claude's choice, for the owner to change (section 13).

**How to read the numbers.** Places are (x, y, z) from the middle: x grows east, z grows south, y 0 is where hunters' feet are on the bridge. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level. "Share" is what a blow is given as `power(share)`.

![The Tollbridge](../shots/gates/worlds/e3-tollbridge.png)

![Drawing](e3-tollbridge.png)

## 1. In one paragraph
A gorge full of pale green mist, and one stone bridge over it, straight ahead of you. It has rained; the paving shines. Stone beasts sit on the posts of the parapet. At the far end is a square, and behind it a gate tower with an open stone hand over its door. Somebody very large leans on the toll bar, chin on arms, and has done so for so long that the bridge has grown over him to the ribs. He has two coins where his eyes should be. The paving gets up and rolls at you. The beasts leave their posts. They are not very strong. But it is a bridge, and they push. When it is quiet the bar goes up, and the keeper wants what is owed. When he falls, nobody has to hold the bridge up any more. It lets go, arch by arch, from the side you came from up to the stones just behind you. The mist goes down after it. There was a green valley there all along, and the sun is on the river.

## 2. The one rule
**The parapet holds you once.**

- Everything here pushes. Damage is low; the edge is what matters.
- The parapet runs in pieces four blocks long between stone posts. Whoever is pushed against a piece is held by it. Then it cracks, and half a second later it leans out and is gone. The next one pushed there goes over.
- Posts and the walls of the four refuges (the bays over the piers) never break. A hunter with a post or a refuge behind them cannot be pushed off.
- **Crouch, and you hold your footing:** a push moves you less than a third as far. This is said once, when the first push is on its way: "Crouch to hold your footing." When a piece first saves somebody: "The parapet holds you once."
- Who goes over falls into the mist and is set back on the bridge for a tenth of their health. A fall never kills.
- The floor of the bridge never breaks while anybody fights on it.

So a first gate teaches one thing: look at what is behind you.

## 3. Layout
| Area | Place | Size | Ground | For |
|---|---|---|---|---|
| A The south bank | (0, 0, 34) | 12 across | 0 | Way in. A signpost, pines behind |
| B The bridge | z 27 to -13 | 41 x 11 | 0 | The first fight. Three arches, two piers |
| Refuges | on both sides over both piers, z 13 and -1 | 3 x 3 each | 0 | Safe behind you |
| C The toll square | z -14 to -34 | 20 x 21 | 0 | The Toll's ground, on one great pier |
| D The gate tower | z -35 to -41 | 13 x 7, 33 high | 0 | The one great thing. Its grating opens only in the ending |
| E The keeper's room | inside the second pier | 8 x 3 | -5 | Hidden |
| Below | river, meadow, pines | 88 x 60 | -47 | Seen only in the ending |

- **The way:** straight over the bridge. No jump is needed.
- **From the way in** one sees, near: wet paving and two rows of beasts on posts; then the bar and who leans on it; far: the tower, and cliffs in the mist, one behind the other, as if painted with ink. Up and down the gorge stand pieces of other bridges that have let go already.

### Two arrangements
| | 0, The Whole Bridge | 1, The Broken Arch |
|---|---|---|
| Middle arch | whole | a hole in it: a way four wide in the east, planks two wide in the west |
| Parapet | whole | four pieces are gone already |
| Upset cart | on the first arch, west | on the third arch, east |
| Booth on the square | in the east | in the west |
| Stair to the keeper's room | second pier, west refuge | second pier, east refuge |
| Creatures | beasts in pairs, facing each other | beasts by the broken arch |

## 4. Materials and light
Nearly everything is Minecraft blocks.
- **Bridge:** stone bricks, mossy and cracked ones, andesite; two worn tracks of polished andesite where wheels went. Posts of chiseled stone bricks. Parapet of stone brick wall.
- **Tower:** stone bricks with bands of polished andesite, a steep roof of deepslate tiles, oak and iron at the door.
- **Cliffs:** stone, andesite and tuff, with moss, ferns and hanging roots of vine; deepslate low down. Spruces on top.
- **Light:** grey-green and even, never dark. Lanterns on some posts.
- **Accent:** vermilion, `0xE2492F`: the bar, the banners, the band on his arm. **Warnings: coin gold, `0xFFC83C`.** Where gold lies on the paving, something is due there.

## 5. Carved shapes
| Shape | Boxes | Moves |
|---|---|---|
| `hall` | 679 | The stone hand and banners on the tower, vines, the cart, the shelf in the keeper's room, broken bridges far off, birds |
| `toll` | 356 | The Lord; also as a thing, leaning on the bar before he fights |
| `sett` | 115 | |
| `gutterling` | 105 | |
| `bar` | 33 | The toll bar: goes up |
| `wall` | 24 | A piece of parapet that leans out and falls |
| `arch` | 426 | An arch as it falls, in fifteen lumps |
| `horse` | 27 | The thing to find |
| `coins` | 28 | What is left of him |
| `spot` | 14 | A coin on the paving, in the middle of a ring that is due |

Mist, river, far cliffs and warnings are drawn by this gate's own art, as in e1 and d7. No shared file is changed for it.

## 6. Creatures: eight for one hunter
Five Setts and three Gutterlings. At first two come; when two are down three may be awake at once, and at the end four (two more for each hunter more). Nothing wakes before a hunter has walked onto the bridge.

### The Sett: rolls along the bridge
**Look:** a badger as long as a man's leg, made of paving stones, with a white stripe of quartz over its nose and moss on its back. Asleep it is a low heap of setts, as if someone had begun to mend the road. **Numbers:** health 0.9, damage 0.9, speed 0.26.
**Moves:** trots about its hunter at 5 blocks, comes in to snap, backs off again. Two press at a time.

| Attack | Warning | What | Share | Answer |
|---|---|---|---|---|
| Bowl | 22 ticks: it curls up and spins on the spot; a strip on the ground | Rolls 12 blocks, pushes whoever it meets 5 blocks along | 0.7 | Step out of the strip, or parry: it lies on its back for 50 ticks |
| Snap | 13 ticks, head drawn back, an arc | A bite, reach 2.2; leaves Bleed | 0.6 | Parry or step back |

**Its opening** always comes: after a roll it is giddy for 30 ticks. If it rolls into the parapet it is giddy for 50, and that piece of parapet is gone.

### The Gutterling: sits on posts and pushes across
**Look:** a rain spout: a thin stone beast with bat's wings, a long neck and a round mouth. 1.5 blocks. Wet, dark, with a green streak under the chin. **Numbers:** health 0.6, damage 0.8.
**Moves:** from post to post. It is out of nobody's reach there: posts are two blocks high.

| Attack | Warning | What | Share | Answer |
|---|---|---|---|---|
| Buffet | 20 ticks, wings spread wide and drawn back; a cone on the ground, 8 blocks | One beat of its wings pushes everyone in it 6 blocks away from it: across the bridge | 0.3 | Leave the cone, crouch, or have a post behind you |
| Pounce | 20 ticks, crouched; a ring 1.6 wide where the hunter stood | It comes down there and is stuck with its nose between two stones for 46 ticks | 0.9 | Leave the ring, then hit it |

It pounces every second time at least, so it always comes down. **Together:** one pushes along the bridge and the other across it.

## 7. The Toll
**Look:** a troll of masonry, 3.8 blocks from the paving to the lamp on his back, and nobody knows how much more below. He stands in the bridge to the ribs and wades in it as in water: the setts part before him and close behind. Arms as long as he is, with hands like doors. His back has become a piece of bridge, with a bit of parapet, a crooked lamp and a small pine. Two gold coins for eyes. A mouth like the slot of a money box. On a chain round his neck the toll box; round his right arm the vermilion and white of a broken bar. From 40 blocks: the arch of his back, the lamp, the two gold points.
**Numbers:** health of a rank E Lord (10), damage 1.5, speed 0.2, thrown distance 5.

**Before:** he leans on the bar. When the eighth creature is down he lifts his arms, the bar goes up, and he sinks into the paving. When a hunter steps onto the square he comes up in the middle of it. Nobody passes the bar while it is down.

| Attack | Warning | What | Share | Parry | Answer |
|---|---|---|---|---|---|
| Move Along | 24 ticks: one arm goes far back, palm open; a strip 3.6 wide and 8 long | The hand ploughs along the strip and pushes everyone in it 8 blocks before it | 0.8 | yes: he reels for 40 ticks | Step aside, crouch, parry, or stand so that the strip runs along the square and not over its edge |
| What Is Owed | 28 ticks, both fists up; a ring 2.8 wide where the hunter stood | Both fists come down. Leaves Dent. Parapet within 4 blocks breaks | 1.3 | no | Leave the ring. His fists are stuck for 56 ticks: the first opening, he is hurt a quarter more |
| Under the Arch | 20 ticks: he sinks; then a heap of moving setts, never faster than a hunter walks quickly | He goes to the hunter who is farthest off, stops, and comes up there after 26 ticks in a ring 2.6 wide | 1.1 | no | Run from the heap; when the ring lies still, leave it. He is stuck in his own hole for 60 ticks: the great opening |

- **For a party:** Under the Arch goes to whoever is farthest off. That one leads him away from the broken edge, and the others stand ready. One hunter alone simply walks him to a good place.
- **He has a turn at half health** though rank E asks for none: he knocks twice on the paving, and from then on Move Along may come twice: the second from the other hand, aimed anew, after 20 ticks.
- **Dying:** he stops. He looks at his hands. Then he comes apart into setts from the lamp down, quite gently, and his two coins roll in a ring and lie still.

**Red gate (a second phase):** he strikes the square, and every piece of parapet still standing there falls at once. (A rank E gate never rolls red today; the phase is there if the owner changes that, and for the test run.)

## 8. The fight
Rank E can roll only the purge, and no twist.

| Time | What |
|---|---|
| 0:00 | The bank. Wind, water far below. Nothing until somebody walks onto the bridge |
| 0:10 | A heap of setts gets up. On a post something opens its eyes |
| 0:20 | The first push: "Crouch to hold your footing." |
| 2:15 | The eighth is down. He lifts his arms, the bar goes up, he sinks into the road |
| 2:30 | He comes up in the middle of the square |
| 4:50 | He comes apart |

Hunters who dig: the floor of the bridge, posts, parapet and tower cannot be dug.

## 9. The ending, second by second (15 seconds)
| Second | Seen and heard |
|---|---|
| 0 | He is setts and dust. His coins roll and fall flat. The grating of the tower goes up |
| 2 | A long groan under the first arch. Dust runs from its joints |
| 3 | The first arch goes: lumps of masonry, slowly turning, into the mist |
| 5.5 | The second |
| 8 | The third, up to the line where the square begins |
| 9 to 13 | The mist goes down after the stones. Trees come out of it, then a meadow, then the river |
| 10 | The clouds open. Blue, and the sun into the gorge |
| 12 | Birds, from below |
| 15 | The chest rises before the tower |

**Nobody is left behind.** The square stands on its own pier and does not fall. Whoever is still on the bridge, on the south bank or in the keeper's room when an arch groans is taken up by the wind and set down on the square, unhurt, before a stone moves. The same happens for as long as the gate stays open: one who falls, flies over, or comes back into the game on the south bank is set on the square too. Nothing hurts from second 0 on.

## 10. The thing to find
In the floor of one refuge some stones are missing, and there are steps. They lead into the second pier, to a room a child could stand in. The Toll cannot have fitted there for a very long time. On a shelf is everything he was ever given by those who had no coin: a boot, a kettle, a crown, a pair of spectacles, dusted, in a row. In the best place, beside a candle, a small wooden horse. Touch it: it rocks, and there is one piece from the gate's chest table behind it.

## 11. Sound, air and stone
- **Sound** (the game's own, tuned): water far down; wind; stone on stone for all that is his; a coin's ring when a warning of his lies down; for Setts, gravel and a growl; for Gutterlings, dripping and stone wings.
- **Air:** mist drifts under the arches in layers and never comes above the paving. Drops fall from the parapet.
- **The gate stone:** a ring of stone brick, 5 blocks tall, with a red and white bar leaning against it. Mist runs out along the ground.

## 12. Building notes
- Blocks: 52,778 and 52,566 (limit 60,000). Boxes: 1,807 (limit 24,000). No falling blocks, no fluids: the river is drawn.
- Order: sums and place; walk check; shapes; creatures; the Toll; mist and warnings; ending.
- Hard parts: which piece of parapet holds whom; the leap from post to post; nobody left behind in the ending.

## 13. Choices made, for the owner to change
1. The rule is about the parapet, and it is seen: a piece that has saved someone is gone.
2. Crouching is how one holds one's footing. The game says so once.
3. Low damage, strong pushes. The edge costs a tenth of health, never more.
4. The Toll has no legs. He wades.
5. Coins for eyes; warnings in the same gold.
6. The bridge falls only in the ending, never in the fight.
7. The square stays. Who is behind is carried over.
8. The light is a grey-green morning after rain, so that e1's night, e2's evening and d7's bright beach are not repeated.
9. No line is spoken.

## 14. What was built, and where it differs from the first plan
Built 2026-12-26 in `GateE3*.java` and `client/GateE3Art.java`, `client/GateE3Glow.java`. No shared file was changed.
- **He sinks and comes up again** instead of straightening at the bar: so the fight begins in the middle of the square, not at its edge.
- **A Sett can go over the edge.** Rolled or thrown through a gap in the parapet, it is gone and counts as down.
- **Ledges.** The gorge's walls lean in lower down. Whoever lands on a ledge there, or on a pier's foot, is handed on to the mist and set back like anyone who fell.
- **Red gates and waves** cannot be rolled at rank E. Both are written all the same, for the test run.
- **In the ending** the cart, the shelf, the horse and the bar go with the arch they stood on, and the stumps of the piers are full of rubble.

**Checked without the game:** it compiles; heart, chest and every creature can be walked to in both arrangements, for one to four hunters; every picture of `tools/gate-preview` was looked at, and the valley once more with the arches gone.

**Only a game can show:**
1. Whether a push is felt as strong but fair, and whether crouching is found in time.
2. Whether a piece of parapet always holds the first one pushed against it (it is a matter of a few hundredths of a block at speed).
3. The Gutterlings' flight from post to post, and the Toll wading round the hole in the second arrangement.
4. Being carried to the square in the ending, with several hunters, and after leaving the game and coming back.
5. The mist and the warnings with shaders on.
6. How long it takes: 4 to 5 minutes is a guess.
