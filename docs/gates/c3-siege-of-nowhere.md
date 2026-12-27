# Gate c3: The Siege of Nowhere

Rank C. Lord: **the Possessed Paladin** of the pack (`legendary_monsters:posessed_paladin`), here **The Castellan of Nowhere**. Where his mod is missing, an original Castellan of ours fights in his place. Every choice here is Claude's default, for the owner to change.

One castle wall stands on a heath at night, whole, manned and lit. There is no castle. Hunters come from the field, over the besiegers' own mound, along the wall and down the stair behind it, and there the ground ends. The wall has been guarding a yard, a drop and the sky.

## Story
- The town behind the wall is gone, so long that nobody up there would know its name. The order to hold was never taken back.
- No enemy is left either. So at dusk half of the garrison puts red rags over its blue coats and goes out to be one. In the morning they would all have to stop. It has not been morning here since.
- The Castellan gives both orders: to storm, and to hold.
- What the place wants: that nobody comes, and that the sun rises on it.

## The rule of the place
**His own siege can be turned on him.** Two pots of burning oil hang on gallows in the yard. Strike the wheel: 18 ticks later the pot tips and pours along a lane towards the middle, 9 long and 5 wide, which is drawn on the ground while it creaks. Whoever of theirs stands in it is scalded and cannot hold his guard. In his second phase the ram comes through the gate, along the paved lane up the middle: 44 ticks of warning, and it stops for nobody, the Castellan least of all.

## Layout
100 by 90 blocks. x east, z south, y 0 the field and the yard. Hunters arrive in the south and look north at the wall.

| Place | Middle | Size | Floor |
|---|---|---|---|
| The trench road (way in) | 0, 44 | | 0 |
| First area: the lines | -26, 27 (arrangement 1: 26, 27) | 11 round | 0 |
| The mound | -32, 18 to -7 | 7 wide | 0 to 12 |
| Second area: the gatehouse roof | 0, -11 | 23 by 13 | 12 |
| The stair | x 38 to 14, z -16 (mirrored in 1) | 4 wide | 12 to 0 |
| The yard, the Lord's ground | 0, -29 | half round, 84 by 30 | 0 |

The tents always stand in the west and the two great slings in the east. Arrangement 0 climbs from the tents and comes down in the east; arrangement 1 climbs from the slings and comes down in the west. In a purge the grille in the gate rises when both areas are down, and opens the short way.

Edges: the field and the yard end in the air. A fall costs a tenth and sets the hunter back.

## Creatures (one hunter)
Blue coat under a red rag, all three. Warnings are ice blue: everything warm here is a fire.

| Who | Job | Attacks |
|---|---|---|
| **Ladderman** (1.0) | leaps | *Fell*: the ladder comes down in a lane 5.5 long (16 ticks, can be parried, opens him). *Vault*: plants it and goes over the hunter's head, kicks as he lands behind (16 ticks, ring) |
| **Pavisier** (1.5) | guards and shoots | His door of a shield takes two thirds from the front while he stands behind it. *Bolt*: 22 ticks, thin lane 16 long, can be parried, one bleed. *Shove*: 13 ticks, short, throws back. He is open while he reloads |
| **Pitchman** (1.4) | bursts | *Pot*: 24 ticks, ring, the ground burns 3 seconds. *Fuse*: at a third of his health he lights the keg on his back and runs at someone, 40 ticks; it bursts 3.2 wide and hurts his own side too |

First area: 3 laddermen, 1 pavisier, 1 pitchman. Second: 3 laddermen, 2 pavisiers, 2 pitchmen. With what the Lord calls over the wall: 15.

## The Lord
**The pack's Paladin** brings his own body and blows. The gate gives him the rest (`GateC3Siege`):

| When | What the siege does | Answer |
|---|---|---|
| Entrance | Horn, the watch fires flare from both ends to the middle, he comes out of the dark of the gate | |
| Phase 1, every 15 s | *Over the wall*: two ladders strike the wall top, one Ladderman drops into the yard at a drawn ring (no more than two stand at once) | strike them as they land |
| Phase 2 (half) | *The ram*: the lane up the middle is drawn for 44 ticks, then it runs through the gate. 0.22 of a hunter's health; the Castellan loses 5 of 100 and is staggered | stand beyond the lane, with him in it |
| Phase 3 (red gate) | *The slings*: three stones over the wall, one after another, 30 ticks each, 0.16 | keep walking |
| Always | *The oil* (above): he loses 3 of 100, is slowed for 3 s; 20 s to fill again | lead him under it |

**The Castellan of ours** (5 blocks, armour, half a gate for a shield, a banner lance): *Bash* (14), *Thrust* (18, long), *Sweep* (22), *Plant* (28, the standard goes into the ground, ring 5), *Horn* (30, calls the siege at once). Parries open him 2 s. The same siege serves him.

## Clears
- **Purge:** as above. **Hunt:** he walks from the start, few others.
- **Hold:** the town's Standard, planted before the gate at 0, -1. Six waves come out of the lines and off the mound. The Castellan comes last, out of the open gate. The oil hangs in the yard, so in a hold two more pots stand in the field beside the Standard.

## The ending: nobody comes, and the sun rises (13 s)
| Seconds | What |
|---|---|
| 0 to 3 | A horn from the wall. It waits for an answer |
| 3 to 5 | None comes. The far fires of the great host go out: nobody was there |
| 5 to 9 | The sky pales in the north, behind the wall, where the town was. Banners come down, blue and red |
| 9 to 13 | The sun is up over nothing at all, and it is a fine morning. The chest rises |

## The hidden thing
At the end of the wall that leads nowhere (east in arrangement 0's far end, west in 1's) a table is laid for two on the wall walk, with one candle. Sit down to it: one piece of the gate's spoils.

## What only a game can show
How the Paladin moves in the yard and whether he is slow to be led under the oil; the ram's timing; how hard three pavisiers on a wall are; falls.

## As built (testing PC, 2026-12-26)
The picture `docs/shots/gates/worlds/c3-siege-of-nowhere.png` is the built place from the preview tool, not a concept drawn before it. Another plan and picture for this gate are on `claude/draft-c3` (a siege in which only the gear is left); this one was already under way and is kept.

- **Files:** `GateC3` (what happens when), `GateC3Place` (ground), `GateC3Siege` (oil, ram, slings, ladders, the state of one fight), `GateC3Men` (ladderman, pavisier, pitchman), `GateC3Castellan` (stand-in Lord), `GateC3Shapes`, `GateC3Bodies`, `client/GateC3Art`.
- **Checked without a game:** it compiles; walk check for both arrangements and all three clears: heart, chest, anchor and every creature can be walked to, 76,485 of 120,000 blocks, 2,099 of 24,000 boxes. Every view, creature and prop was drawn and looked at.
- **The Lord** comes through the arch into the yard and is fought there, on one level: his own mod seems to let nobody hurt him from more than 4 blocks above or below (read by eddiespc, not tried). In a hold he comes out on the field side.

**What only a game can show:** whether the Possessed Paladin stays in the yard and keeps his hands off the wall (he broke 46 blocks in the pack trial; `GateGuests` should stop it); whether the oil, the ram and the stones hurt him and whether his fall ends the gate about 14 seconds after his death without a wait that feels broken; whether laddermen landing on the wall find their way; the frame rate with the wall in view; sounds.

**His curse is held back.** In the pack trial the paladin left a hunter with a greatest health of 1: his `soul_fracture` takes a fifth for every blow and adds up. In this gate it stops at two fifths (`GateC3.mercy`). To be seen in the whole pack: that the hearts come back when it runs out.
