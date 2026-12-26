# Gate d7: The Low-Tide Court
Rank D. Lord: The Barnacle King. 120 x 124 x 52 blocks, of which hunters use a bar of sand about 72 across. Planned 2026-12-26. Drawing: `d7-low-tide-court.svg` / `.png`. Look: `docs/shots/gates/worlds/d7-low-tide-court.png`. The idea, the twist of the fight and the ending come from `README.md`. Everything else is Claude's choice, for the owner to change (section 13).

**How to read the numbers.** Places are (x, y, z) from the middle: x grows east, z grows south, y 0 is where hunters' feet are. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level. "Share" is what a blow is given as `power(share)`.

## 1. In one paragraph
A wide, bright morning. The sea has gone out and has not been let back in: wet sand lies shining to the horizon, with ships aground on it that nobody will float again. On the highest bar somebody has set up a court. Nine seats stand in a half ring, made of what the sea left: a scallop as tall as a house door, the bow of a boat on its end, a great spiral shell, ships' wheels. Behind them, higher than all, leans the stern of a galleon with its gilded windows, and in its doorway sits a king who came for one low tide and has grown to his throne. He wears a robe of barnacles, goose barnacles where others wear ermine, and a scallop's fan on his back. He is shut, like every barnacle when the sea is out. While he will not rise the tide may not come in. Then he falls, and it comes.

## 2. The one rule
**His shell opens only when he strikes.** Shut, he takes an eighth of a blow. Open, he takes all of it.

- **It can be read from anywhere on the bar.** Shut: a tall closed beak of eight pale plates, no face. Open: the plates fall back like the petals of a flower, a fan of russet feathers springs out over them, twice as wide as his head, and a soft rosy face with two gold eyes looks out. There is no state between the two that lasts.
- **It is long.** He opens at the beginning of a blow's warning and stays open for at least 46 ticks after it lands: time for two swings of a slow weapon. Three things keep him open much longer: his anchor sticking in the sand (75 ticks), a parry (90) and the wave he calls (about 110).
- **It is heard.** Opening is a wet crack and a sigh, shutting a clap. A blow on the shut shell rings like a pot and strikes sparks. The first three times a line says: "His shell is shut."
- **He never sulks.** Shut and with a hunter in sight he begins something within four seconds, near or far. So nobody waits long, and nobody can win by staying away.
- **One sum decides.** `GateD7King.open(act, t)` gives 0 to 1. The server asks it whether the blow counts, the art turns his plates by it.
- The two creatures say the same thing more simply: a Bellback in its bell is hardly hurt, a Razor under the sand not at all.

## 3. The tide
It is the clock of this gate, and it is only seen: until the end it slows and hurts nobody, except where he calls it.

| When | What is seen |
|---|---|
| At first | Pools and a wet shine in the low places. The sea is a white line far out |
| Half of the creatures down | The runnels round the bar begin to move. A foam line creeps over the outer flats |
| He rises | The shine is a third of the way to the court |
| Below half | It is between the thrones, and low waves run over the bar when he calls them |
| He falls | It comes in |

## 4. Layout
| Area | Place | Size | Ground | For |
|---|---|---|---|---|
| A The landing | (0, 0, 28) | 8 across | 0 | Way in, at the end of a jetty that is broken off behind you |
| B The anchorage | (0, 0, 9) | 60 x 26 | 0, pools to -1 | The first fight. A wreck's ribs, pools, bells lying about |
| C The court | (0, 0, -14) | 28 across | 0 | The King's ground. Hard, level sand |
| D The seats | half ring, 17.5 from C | nine | plinths 1 high | Cover from the wave |
| E The high seat | (0, 2, -28) | dais 18 x 9 | 1, then 2 | The stern of a galleon. The chest rises on the dais, which stays dry |
| F The smallest seat | behind a rock, see below | 1 | 0 | Hidden |
| Round it | the gully, 36 to 42 out | 6 wide | -5 | Deep, moving water. Who falls in is set back |
| Beyond | flats, dunes, wrecks | to the horizon | -1 | Only seen |

- **The way:** straight north, through or past the wreck. No jump is needed; every pool has a side with half steps.
- **Falling:** into the gully, and one is set back on the bar at -3 for a tenth of their health. Who gets over it is brought back by the undertow, for nothing.
- **From the way in** one sees, near: posts, a pool, a bell in the sand; then the ribs of the wreck; then over them the stern with the pale shape in its door; far: ships aground, and light.

### Two arrangements
| | 0, Through the Ribs | 1, Along the Groyne |
|---|---|---|
| The wreck in B | lies across the way, east to west; one walks through its broken middle | lies in the west, bow to the north, open at both ends |
| Beside it | pools at both ends | a groyne of old posts in the east, a chain of pools between |
| Bellbacks | two before the wreck, two behind | one in the wreck, three along the pools |
| Razors | in the open sand on both sides | most between the pools |
| Seats | scallop, bow, spiral and wheels in one order | in another |
| Smallest seat | north-east, behind the last seat | north-west |

## 5. Materials and light
Ground, wrecks, dunes and plinths are Minecraft blocks.
- **Sand:** still sand (it cannot fall) and smooth sandstone, half steps of still sand for ribs and humps. In the runnels packed mud and sandstone, in the pools prismarine, dead coral, sea pickles that do not shine much, and tube coral fans.
- **Wrecks:** spruce, dark oak and stripped logs, mossy where the water stood, with trapdoors and fences for what is left of the rails; the stern has windows of blue and grey glass and weathered copper where it was gilded.
- **Stones:** andesite, mossy cobble, calcite and bone for what the barnacles have covered.
- **Dunes** in the south: sand with dead bushes and grass, a fence blown half under.
- **Wet:** the shine on the sand, the pools, the gully and all the flats to the horizon are drawn by this gate's own art over the blocks: they take the colour of the sky, more the flatter one looks, and glitter towards the sun.
- **Light:** a clear morning, `(1.0, 0.97, 0.9)`; sky from white at the horizon to blue, long thin cloud, gulls.
- **Accent:** shell coral, `0xFF9C7E`. **Warnings: violet, `0x6A28E8`**: the one colour that bright sand and coral never have.

## 6. Carved shapes
| Shape | Boxes, about | Moves |
|---|---|---|
| `hall` | 1,900 | Ships aground (at the end they right themselves and float), gulls, the stern's carving, weed, shells |
| `king` | 1,500 | Eight plates, twelve feathers, fan, mantle, arms, anchor |
| `seat0` to `seat3` | 60 to 150 | |
| `bell`, `herald` | 170 | Crab and bell |
| `razor` | 70 | Two blades and what is between them |
| `cone` | 30 | A barnacle that grows where his spat falls |
| `anchor` | 70 | The anchor, while it is thrown |
| `castle` | 60 | The smallest seat |
| `crown` | 40 | What is left of him |

## 7. Creatures: eleven for one hunter
Four Bellbacks and seven Razors. Three wake at first; from the second one down four may be awake, from the fifth on five (two more for each hunter more). Whoever is nearest to a hunter wakes next. They work together: the spurt drives you out of the open and into the ring of the bell.

**Bellback** (guard and burst; health 1.1, damage 1.0). A crab as big as a calf that lives in a ship's bronze bell. Asleep it is only a bell lying in the sand.
- Goes sideways, always, round the hunter at three to four blocks, with its face to them.
- **Claw:** 14 ticks of the great claw drawn back, then a snap of 100 degrees, 3 blocks, share 0.9. A parry tips it over: 50 ticks on its back, a quarter more damage.
- **Toll:** pulls everything in. 28 ticks, the ring on the sand 4.2 blocks round it, the clapper heard three times; then it tolls, share 0.8, thrown 4 blocks. In the bell it takes a quarter. Afterwards it is dizzy for 26 ticks.
- Double elites: two of them are **Heralds**, a third larger, health 2.2, whose toll goes out in two rings, near and then far.

**Razor** (burrow and shoot; health 0.6, damage 0.9). A razor shell taller than a man, standing on end.
- Under the sand it cannot be hurt. It runs there: a wrinkle in the sand with bubbles in it.
- **Up:** under the hunter's feet 20 ticks of a ring 1.5 wide that bubbles and sinks, then it springs up, share 0.9, and throws them. It stands there for 46 ticks and can be hurt.
- **Spurt:** from 5 to 12 blocks. It comes up, leans back for 18 ticks with the lane drawn on the sand, and spurts: 11 blocks long, 1.2 wide, share 0.5, thrown 4.5 blocks. Then it stands for 34 ticks.
- Down again in 14 ticks, still to be hurt. A stagger stops that.

## 8. The Barnacle King
6.4 blocks to the tip of his crown, 7 with his fan; body 2.2 wide. Rank D: health 14, damage 1.6, speed 0.2, held to 12,600 for one hunter. He goes heavily, dragging weed, the anchor on his shoulder.

| Attack | Range | Warning | What | Open |
|---|---|---|---|---|
| **The Sceptre** | near | 22 | The anchor swung flat, 160 degrees, 5.4 blocks, share 1.0. Can be parried: 90 ticks of gaping | from 6 to 68 |
| **The Anchorage** | 4 to 15 | 30 | Whirls the anchor on its chain; it falls where the hunter stood, 2.8 wide, share 1.4, a dent in the armour. It sticks, he hauls at it | from 8 to 105 |
| **The Feast** | to 11 | 24 | His feathers rake a cone of 76 degrees three times, 20 ticks apart: share 0.4 and four blocks towards him. Then he claps shut: 3.2 blocks, share 1.1, bleeding. Whoever steps aside out of the cone has a minute's rest beside him, and a wide-open shell | from 2 to 84 |
| **Spat** | any | 24 | Five young barnacles, one for each hunter and the rest round them, share 0.5. Where they fall cones grow, 12 seconds: sharp to walk on, bleeding. A blow breaks one | from 6 to 70 |
| **The Wave** (below half) | all | 40 | Beats the sand, plants the anchor and holds on. The water draws back from the bar, then a wave a block high runs over it from the north, 10 blocks a second, share 0.9, thrown 6 blocks | from 4 to 130 |

- **The wave passes over you** if you stand in the lee of a seat, of the stern, of a rock or of the King himself; on a plinth, the dais or the wreck; or if you jump as it comes. Lee is 4 blocks deep and is drawn on the sand as a quiet strip while the wave is on its way.
- **His turn at half:** he beats the sand three times (50 ticks), the horn of the stern sounds, the shine comes between the seats and the first wave follows at once.
- **Red gate, second phase:** begins there. A second wave comes from the west, 50 ticks after the first; spat is eight; his feathers are blood red. Mood turns the sky to a storm light in the north.
- **For a party:** the Feast holds only those before him, so one can bait it while the others work at his side.
- **For one hunter:** nothing holds or stops a hunter longer than the throw.

## 9. The fight
- **Purge:** the creatures of B; the court is open and empty, and the King sits shut in his doorway. Struck, he rings and does not move. When the last is down the horn sounds, and when a hunter comes within 17 of (0, 0, -14) he rises, walks down the dais and opens for the first time, harming nobody: that shows the rule before it is needed.
- **Hunt:** he is on the bar from the start, at the north of B. Creatures wake two at a time. He does not come out of nowhere: far from everybody he walks half as fast again. Half of the creatures' groups wait until he is below half.
- **Hold:** not rolled at D. A trial puts four waves of both kinds round (0, 0, 9).
- **Twists.** Darkness: the base's; the shine keeps the ground readable. Double elites: two Heralds.
- **Red gate:** as in section 8.

## 10. The ending, second by second (14 seconds)
| Second | What |
|---|---|
| 0 | He stands quite still. The plates fall open, all of them, and stay so |
| 1 to 3 | He comes apart into sand and shells; the crown lies on the sand like a flower |
| 1.5 | On the horizon in the north the white line grows thick. A long, low sound |
| 3 to 7 | It runs in over the flats, a hand high, with a fringe of foam, round the seats, over the court |
| 4 to 10 | The water rises to the knee. The bells of the wrecks ring under it. The crown floats |
| 5.5 to 12 | The ships far out lift, right themselves and swing to the wind, one after another |
| 8 | Gulls. A ship's bell answers, close by |
| 10 to 14 | It lies still and bright, the sky in it; only the seats, the stern and the dais look out. The chest rises on the dais |

It is never deep and pushes nobody.

## 11. The thing to find
Behind the last seat somebody small once held a court of their own: a castle of sand with a shell for a door, a bucket turned over for a throne and a gull's feather for a flag. Use it: the flag dips, a crab as big as a thumb comes out and goes back in, and the finder has a piece of the gate's spoils.

## 12. Sound, air and stone
- Wind and far surf, a gull now and then; near him the click of shells. The stern's horn is a goat horn, very low.
- **Stone in the world:** smooth sandstone, stripped spruce and calcite; a shell on each side; water drips out of the ring and foam runs along its foot, farther out and back with a tide of eight seconds.

## 13. Choices made, for the owner to change
1. A court, because the row says thrones; empty, because everyone else went home when the tide was due.
2. The King is a barnacle through and through (plates, feathers, soft face), with an anchor for a sceptre. No drowned man, no crab knight: s3 has the sea bed and its diver, and this is a dry, bright place.
3. An eighth when shut, not nothing: a fast weapon still feels it does something, and nobody can get stuck.
4. The tide does not hurt while it creeps. It is there to be seen.
5. The wave comes only below half and can be stood out in five ways, so that no weapon and no class needs a dash.
6. Water is drawn, not poured: nothing can flow over the place when hunters dig.
7. Violet for warnings.
8. Nine seats, a tenth in the stern and an eleventh of sand.

## 14. What was built, and where it differs
Built 2026-12-26: `GateD7.java` (the gate, who wakes when, the ending), `GateD7Place` (blocks), `GateD7Shapes` (carving), `GateD7Tide` (the sums server and client share), `GateD7King`, `GateD7Bell`, `GateD7Razor`, `GateD7Fight` (waves and cones), `client/GateD7Art` (poses, sky), `client/GateD7Glow` (water and warnings), `assets/gated7/`. Both arrangements, Purge and Hunt, all three twists, the red gate, the ending and the hidden castle are in.

| Planned | Built |
|---|---|
| A shape `seated` of its own | He in the doorway is the same shape `king`, put up as a thing. A blow on it rings |
| The tide follows his health tenth by tenth | It comes on in steps, each over eight seconds: at the start, half of the creatures down, he rises, he is below half, the end |
| The Razor's spurt: 18 ticks of warning | 30 from the moment the sand breaks: 10 to come up, 20 with the lane drawn |
| He may be staggered whenever he is open | Not while his anchor is out of his hand, nor while he calls a wave: the anchor would have been in two places |
| In a red gate a second wave from the west | So built; its lee is drawn as well, on the east side of everything |
| Below half he may call a wave whenever | Every 25 seconds, in a red gate every 21 |

- **Who has jumped the gully** is set back on the edge of the bar with a splash, unhurt.
- **In a Hunt** he starts in the court itself, wakes nobody at first beyond two, and goes faster when he is far from everybody; he does not appear beside hunters out of nothing, because he is as slow as a rock and hunters should see him come.
- **To change by hand:** ticks and distances of every blow stand as constants at the top of each creature; how long he is open in `GateD7King.open`; the wave in `GateD7Tide` (`RUN`, `TALL`, `LEE`).
