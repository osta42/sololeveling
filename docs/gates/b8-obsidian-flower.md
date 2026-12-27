# Gate b8: The Obsidian Flower

Rank B. Lord: **the Basalt Wyvern** of the pack (`threateningly_mobs:basalt_wyvern`), here **Sarvane, the Last Visitor**. Where its mod is missing, an original Lord of ours under the same name, a bee six blocks high, fights in its place. Every choice here is Claude's default, for the owner to change.

![The place](../shots/gates/worlds/b8-obsidian-flower.png)

An eruption stopped at the moment it opened. Eight petals of black glass, twenty-five blocks high, stand round a heart that is still hot, on a hill under a black crust. People have made a garden of it.

## Story
- The hill opened one night, and the garden on it, with everyone in it, was glazed over between two breaths.
- The gardeners woke as glass and went back to work. There was one flower left, so they tended that one. They water it with what it seems to like.
- One visitor still comes to it.
- What the place wants: to be the hill again.

## The rule of the place
**Petals are cover, and they shatter.** Six inner petals stand round the heart.
- **The flare:** every 21 seconds (16 in the second phase) the heart draws in for 56 ticks, then burns outward for 26. All of the floor is ringed in pale blue; the shelter behind each petal is drawn in leaf green.
- **A petal pays for it:** one that sheltered somebody cracks. A cracked one that shelters again flies to pieces. It grows back in about 23 seconds, and before every flare at least three stand.
- **It can be turned:** strike a whole petal and it cracks; strike a cracked one and it shatters at once. Within 6.5 blocks the splinters take 4.5 of 100 from the Lord, slow it and shake its guard. They never touch hunters. So one can spend one's own cover to hurt it.

## Layout
120 blocks across, 128 with the path at the south. x east, z south. Heights: -20 at the foot, 0 in the flower. Arrangement 0 goes up by the east, arrangement 1 by the west.

| Place | Where | Height |
|---|---|---|
| Way in: the old garden path, still green, under a gate of flowering azalea; from there the flower stands over one | 0, 65 | -20 |
| First area: the kitchen garden, beds of glass flowers, a shed half under the flow | 70 degrees round, 36 to 54 out | -14 |
| The road round the hill | 94 to 150 degrees | -14 to -4 |
| Second area: the terrace before the glasshouse, where it is still summer inside | north, z -34 to -54 | -4 |
| The bud, shut until both areas are quiet, then the last steps | 0, -31 | -4 to 0 |
| The heart, the Lord's ground | the middle, 26 round | 0 |
| **Side way:** the root cellar under the heart, from the garden to the terrace | | -14 to -4 |

A fall off the edge costs a tenth and sets the hunter back.

## Creatures (one hunter: 19 with the Lord and two bulbs it calls)
The place is black and ember orange. **Warnings are pale blue `#5fe0ff`.**

| Who | Job | Attacks |
|---|---|---|
| **Pruner** (1.0) | cuts | shears as long as itself. *Snip* 16, long and thin, bleeds, can be parried. *Lop* 20, two steps and a cut from below |
| **Waterer** (1.1) | throws | *Pour* 28, ring, the ground burns 3 seconds. *Spray* 18, short and wide, throws back |
| **Bulb** (1.1) | guards | shut it takes a third. *Roll*: 22 ticks of warning, then along a lane of 9; it rolls itself open and lies open 2.3 seconds. *Spit* 20, three thin lanes |
| **The Head Gardener** (elite, 6.5) | | carries a cold frame with the one green shoot. *Rake* 22, half round. *Dibble* 20 to 40, five rings in a row. *Harrow*, a charge, 24 to 42 |

Garden: 3 pruners, 2 bulbs, 2 waterers. Terrace: 3 pruners, 2 waterers, 3 bulbs, the Head Gardener.

## The Lord
**The pack's wyvern** brings its own body and moves. Read from its code, not tried in a game: its bite counts from 1 to 11 in its saved data (`ActionTick`). The gate draws a ring before it from the first tick and holds the count for 8 more, so that the bite can be seen coming.

**Sarvane of ours** (2 phases, 6 attacks): *Sting* 20 (bends double, lane 6.4). *Swipe* 18 and 30, one arm and then the other. *Drop* 34 (rises, ring 4.2, lies there after). *Fan* 26 to 52 (a cone of ember wind; walk out of it sideways). *Pollen*, five rings that burn. *Charge*, second phase, 27 to 44, lane 15. Parries and splinters open it.

## Clears
- **Purge:** both areas, then the bud opens. **Hunt:** few gardeners, the bud stands open.
- **Hold:** a young apple tree in blossom that came up through the floor of the heart. Twenty sprays; it loses them as it is hurt. Six waves come in past the bud.

## The ending: it was only a hill (13.5 s)
| Seconds | What |
|---|---|
| 0.5 | The heart goes out |
| 2.5 to 8 | The great petals lean outward one after another, from the way in round to both sides, and go to pieces on the slope. It gets light behind them |
| 4 to 12 | Grass runs out from the middle and down the hill, with daisies in it. The road, the garden and the glasshouse stay |
| 8 | The glass flowers in the garden open, white. A bee, an ordinary one, can be heard |

## The hidden thing
In the cellar, behind the great root, stands one real daisy in a clay pot under a bell of copper wire.

## As built (testing PC, 2026-12-26)
The picture above is the built place from the preview tool, not a concept drawn before it.

- **Files:** `GateB8` (what happens when), `GateB8Place` (ground), `GateB8Bloom` (heart, flare, petals, the state of one fight), `GateB8Folk` (pruner, waterer, bulb, Head Gardener), `GateB8Bee` (stand-in Lord), `GateB8Shapes`, `GateB8Bodies`, `client/GateB8Art`.
- **Checked without a game:** it compiles; walk check without a fault for both arrangements and all three clears: heart, chest, tree and every creature can be walked to; 62,653 and 62,670 of 160,000 blocks, 3,503 of 24,000 boxes. 16 creatures, the Lord and two bulbs it calls for one hunter; the check itself counts 17 without the Lord because it places the elite twice, as the twist does. No more than six are woken at once for one hunter. Every kind of view, creature and prop was drawn and looked at. Some views of arrangement 1 use the camera points of arrangement 0 and look at bare hill there; its garden, terrace, glasshouse, bud and heart were seen.
- **Changed after the first pictures:** the way in was at the foot of the slope and looked into a wall of rock, so the garden path was added; the light at night is a little higher, since the black glass was lost in it.
- **Not seen:** the hill turning green and the great petals going down together. The preview shows the morning sky, and a petal falling by itself, but not the blocks that change in the ending.

**What only a game can show:** how the wyvern (3 x 3, rises to 8) flies inside the ring of petals and whether it stays there; its warning ring; whether splinters are worth the cover they cost; the cost of turning about 15,000 blocks green in 160 ticks; the ending as a whole; the frame rate with eight great petals in view; sounds.
