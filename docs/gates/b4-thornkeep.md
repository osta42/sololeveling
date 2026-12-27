# Gate b4: Thornkeep

Rank B. Lord: the pack's **Overgrown Colossus** (`legendary_monsters:overgrown_colossus`), under the name *What Holds the Keep*. Where that mod is missing, an original one of ours: **the Seneschal**. Picture: `docs/shots/gates/worlds/b4-thornkeep.png` (drawn before the building; what differs is under "As built"). Every choice here is Claude's default, for the owner to change.

A castle under a sunset that will not end. Briars as thick as carts have grown over its towers and through its roof. The drive leads to an open gatehouse, behind it is a court, behind that a hall with all its windows lit. The knights are still at table.

## Story
- Somebody slept, up in the keep, and it was decided that the feast should go on until she woke. It was the Seneschal who decided it. The food went, the guests did not, and the thorns came in to see what the light was.
- The knights are not dead. They have been told to stay seated. What moves in the armour now is mostly briar.
- The candles learned to walk, since nobody came to change them.
- One window in the keep is lit. Nobody in this gate ever goes up there, and nothing says so.
- The place wants what the Seneschal would not allow: that everyone may get up from table and lie down.

## The rule of the place
**The briars close behind: keep moving, burn a way.**
- **Stand still and they grow.** In a fight, a hunter who stays within 3 blocks for 5.5 seconds (4 in the Lord's second phase) sees a crimson ring with 1.4 seconds of warning, and then a thicket comes up there: 7 percent of a hunter's health to whoever is still in it. It stays for 38 seconds, slows, and costs 1.2 percent twice a second. 14 at most for one hunter; the oldest goes first.
- **Fire clears them.** Eight tall candelabra stand about. Struck or used, one falls over along the way it faces: an orange ring, 0.65 seconds, then fire 3.4 round for 2.4 seconds. It burns every briar it touches, takes half the health of creatures caught in it, and stops the Lord: 3 percent of his health, slowed, and his posture nearly half gone. It stands up and is lit again after 19 seconds. It never hurts a hunter.
- **Prickets burn too.** A Pricket cut down sets fire to 2.6 blocks round it: thickets, and a third of the health of the others.

## Layout
122 by 126 blocks, 50 high. x east, z south, y 0 everywhere underfoot: no drops, no falls. The wood of thorns round it all has no way through.

| Place | Middle | Size |
|---|---|---|
| The drive (way in) | 0, 51 | lawn, yews, three great briars |
| Curtain wall and gatehouse | 0, 26 | arch 7 wide, 7 high |
| First area: the court | 0, 12 | 100 by 24 |
| Second area: the hall | 0, -14 | 53 by 26, 13 to the eaves, 28 to the ridge |
| Side way: the kitchen | 40, -15 (arrangement 1: -40, -15) | 18 by 19, one door to the court, one to the hall |
| The rose garden | -40, -15 (arrangement 1: 40, -15) | rows of roses, and a turret |
| The rose court (the Lord) | 0, -45 | paving 19 round, lawn beyond |
| The keep's front | 0, -60 | 31 high, towers 48; its door does not open |

In a purge a hedge stands in the hall's north door; it burns when both groups are down. In a hunt and a hold it is not there. The two arrangements swap kitchen and garden, and with them the first group's half of the court.

## Creatures (19 for one hunter)
| Who | What | Acts |
|---|---|---|
| **Trencherman** | a knight with a sword and his platter for a shield, which halves blows from the front while he is not striking. He sleeps seated; his stool goes over as he gets up | hack (parry it), two cuts, platter |
| **Pricket** | a three-legged candlestick with a face of run wax. Keeps away | spill (wax at your feet, burns for a while), flare all round |
| **Rambler** | a knot of cane on five stems | whip along a lane, pounce |
| **The Marshal of the Feast** (elite) | 3.3 blocks tall; his chair has grown to his back and takes six tenths of what comes from behind. His weapon is the spit with the roast still on it | thrust along a lane, round, and he sits down on you |

Purge: court 3 Ramblers, 2 Prickets, 2 Trenchermen; hall 4 Trenchermen at table, the Marshal, 2 Prickets, a Rambler; kitchen 1 Trencherman, 2 Prickets, a Rambler (not needed to open the way). Hunt: 3 and 6, kitchen empty. Hold: five waves and then the Lord; knights out of the hall, the rest from both sides of the court. Red: in the kitchen stands `cataclysm:coralssus`, or a second Marshal without that mod.

## The Lord
**The Colossus** fights with its own attacks. The gate fights beside it, and beside the Seneschal too:
- every 15 seconds (10.5 in phase 2) a row of five thickets (seven) grows across a hunter's way back from the Lord, each with its ring;
- phase 2: eight thickets round the Lord, and every 17 seconds two Ramblers out of the thorns (at most two at a time for one hunter; they pay nothing).

**The Seneschal** (stand-in, 5.6 tall): a rose gown to the ground, a face of wax, seven candles for a hat, a carving knife as long as a man, the lid of the great dish. Two phases, six attacks: **carve** (lane, parry it), **slice** (twice in phase 2), **the cover** (comes down where you stand), **plates** (three lanes, five in phase 2), **wax** (rings running outward), **the toast** (whatever the briars had coming comes now). Fire opens him for 3 seconds.

## Clears
Purge: both groups, then the Lord rises when a hunter nears the rose court. Hunt: he is there from the start. Hold: a candle as thick as a tree in the middle of the court; it burns down with what is left of it, and the Lord comes out of the hall. Chest: the rose court, or beside the candle.

## The ending (13.5 seconds)
The briars groan. Then the roses open, from the keep outward, one great briar after another, white and pink, and petals fall. The bell strikes once. The knights at table put their heads down one by one and a rose opens on each; the candles go out; the spinning wheel stops. The sun has set. It is night, for the first time, with a moon, and a nightingale tries three notes.

## The thing to find
A turret in the rose garden that is on no plan. In it a spinning wheel turns by itself. Touch it: *The spindle is still sharp.* One piece of the gate's own spoils.

## Light and sound
Dusk in rose and violet, sun low in the south-west; inside it is warm. Warnings are crimson with a white line, fire that helps is orange. Bell for a group, a wave, a phase. The gate's own colour is the green of the canes.

## As built
Files: `GateB4*.java`, `client/GateB4Art.java`, `assets/gateb4/`. Nothing else was touched.

**Checked with the preview only (26 December 2026); no game has run it yet.**
- Blocks: at most 99,016 of 160,000. Boxes: 5,578 of 24,000. 19 creatures in a purge, 9 in a hunt, 23 in the waves of a hold.
- Walk check, both arrangements, purge, hunt and hold: no fault. Every creature can be walked to; heart, chest and anchor are reached on foot. In a purge the heart is reached only once the hedge is gone, as planned. The Marshal and the Seneschal fit everywhere they have to go.
- All 56 views, the five creatures in every act and all things were drawn and looked at.

**Different from the concept picture:** from the drive the gatehouse hides the keep (the picture is seen from higher up); it shows from the court onwards and from above. The road is broken paving in grass, not one clean strip. Yews stand on both sides of the lawn.

**Changed after the first pictures:** the roses look sideways and a little down, so they are seen from the ground; the Seneschal holds the lid aside when he raises the knife to carve, and in the toast the knife stands upright.

**Only a game can show:**
- how often thickets come up, and whether 5.5 seconds is fair for one who shoots or heals;
- whether candelabra are easy to aim, and how fire looks (particles are not in the preview);
- the Colossus of the pack in the rose court: its size against the arch if it gives chase, and its own attacks beside the thickets;
- the ending as it runs: the preview draws the evening and the opened roses, but not both in one picture;
- sound, frame rate, and the balance of health and damage.
