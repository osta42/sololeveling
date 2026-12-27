# Gate d2: The Chained Falls
Rank D. Lord: Marl, the Lockkeeper (original; the pack's Tide Specter is the size of a hunter). About 54 x 72 blocks on foot in three tiers, cliffs 50 high. Planned 2026-12-26. Look: `docs/shots/gates/worlds/d2-chained-falls.png`. "The river held up by chains", "each broken chain floods a tier: climb" and the ending come from `README.md`. Everything else is Claude's choice, for the owner to change (section 11).

**Numbers.** Places are (x, y, z): x east, z south, y 0 where hunters come in. 20 ticks are a second. Health 1.0 is an ordinary monster of the level; "share" is `power(share)`.

## 1. In one paragraph
A gorge on a clear morning, and no sound of water. The river should come over the cliff at the far end, fifty blocks high. It does not: somebody has caught it on the way down. Three rusted chains as thick as a man hang from wall to wall, and the river lies over them like a curtain tied back, in three great bellies of green glass with the sun in them and fish going round and round. Underneath lies its bed, dry, in three steps, with a barge on its side. At the top of the first step a lockkeeper turns a winch. It was told to hold the water for a little while. Nobody came to say that was enough. Then Marl falls, lets go of the last chain, and the river falls again.

## 2. The one rule
**What Marl throws, catches. Make it catch what holds up the river.** On each tier stand two iron bollards; the chain overhead is made fast to them.
- Marl throws an anchor on a chain, 17 blocks along a lit lane. If a bollard stands in the lane, the anchor wraps round it and Marl pulls. **The river's chain breaks:** the belly over this tier comes down, Marl is caught for 6 seconds and takes a quarter more, and the tier fills with water.
- **Then climb.** The water stands to the knee after 5 seconds and over the head after 7. Whoever is still down there is washed out: a tenth of their health, set down on the next tier.
- Nobody has to do it. At 67% and 34% health Marl breaks the chain in a rage: the same flood, but no opening. So the rule is a gift for those who see it, never a wall.
- On the last tier the chain holds. The anchor still catches (4 seconds, twice for each bollard).
- `stage.say` tells it once: "The chain held the river."

## 3. The place
| | Where | Size | y |
|---|---|---|---|
| The lock gates, shut, at the hunters' back | z 40 | 19 wide, 13 high | 0 |
| Tier 1, the bed | z 39 to 7 | up to 54 x 32 | 0 |
| Tier 2, the weir | z 6 to -11 | 50 x 18 | 6 |
| Tier 3, under the lip | z -12 to -31 | 42 x 19 | 12 |
| The plunge pool, dry | z -32 to -38 | 36 x 6 | 10 to 12 |
| The cliff | z -38 | | up to 52 |

- **Way in:** (0, 0, 34), looking north. The Lord's ground is all three tiers; the heart is (0, 0, 14); the chest rises on tier 3 at (0, 12, -21).
- **Stairs:** a broad one (7) and a narrow one (3) from each tier to the next, on opposite sides.
- **Arrangement 0, The Barge:** the broad stair east, a river barge aground in the east. **Arrangement 1, The Wheel:** mirrored, a mill wheel nine high on the west wall; it turns again in the end.
- **The river overhead** is drawn, never blocks: bellies between the lip (y 52) and the chains at z -17 (y 36), z 0 (y 30), z 19 (y 26).
- **To find:** a paper boat, stranded in a culvert in the wall of tier 1. In the end it sails.
- Nothing here may be dug: the bed is what holds the hunters up.

## 4. The two kinds (11 for one hunter, in two groups on tier 1)
**Fetter** (7; health 0.6): a pair of open cuffs on a short chain that loops along like a caterpillar. *Jumper and grabber.*
- *Leap:* 14 ticks coiled, then 7 blocks through the air (share 0.6). If it lands on you it shuts round your legs for 26 ticks; a friend's blow opens it. A parry throws it on its back.
- *Snap:* one cuff whipped round itself, 2.4 blocks, 12 ticks' warning (0.6).

**Gatehand** (4; health 1.4): a mooring post with a carved face, that has torn a plank door off a lock and holds it before it. *Guard and puller.*
- From the front, while it guards, it takes a quarter of a blow: go round it, or strike when its door is down.
- *Shove:* 18 ticks, then 6 blocks behind the door (0.9), throws 5 blocks. A parry sits it down for 2 seconds.
- *Boathook:* 16 ticks, a lane 7 long (0.6); it pulls you to it, and to the Fetters.

They work together: the door keeps you where the Fetters jump.

## 5. Marl, the Lockkeeper
4.4 blocks tall, 2.4 wide. A barrel of an ironbound body with a chain drum in the chest that rattles before every throw. The head is a sluice gate: two green eyes look out over the paddle, and when the paddle goes up the river comes out. Racks and pinions stand on the shoulders, an oilskin hangs behind, a moss hat on top, and a kingfisher lives on the hat.

| Attack | From | Warning | What | Share |
|---|---|---|---|---|
| Crank | tier 1 | 20 | The windlass key, a half ring 5.2 before it. Parry: dazed 46 ticks | 1.2 |
| Anchor | tier 1 | 24 | Lane 17 long; comes back through it and pulls (0.5) | 1.1 |
| Sluice | tier 1 | 22 | A jet 12 long, turning slowly after you; pushes | 0.22 each 8 ticks |
| Haul | tier 2 | 26 or more | A pull at the river: water falls on five places, one under each hunter | 0.8 |
| Whirl | tier 3 | 20 | The anchor round and round, from 2.6 to 8.8 blocks, twice: stand close, or jump it. A bollard stops it | 0.9 |

- On tier 3 half of the throws are followed at once by a second.
- Marl goes up by anchor and chain, 40 ticks, with a ring where it lands (share 1.0). It also comes after whoever changes tier.
- **Red gate:** the turn at half health throws everyone back, and Haul begins at once.

## 6. The light
Clear morning, blue-green shade in the gorge, warm rust and moss. Warnings are pale gold.

## 7. The ending (390 ticks)
| Tick | |
|---|---|
| 0 | Marl sits down. The kingfisher flies |
| 40 | The last chain runs out; the last belly falls |
| 60 to 96 | The head of the river comes over the lip and lands. Spray to the top of the walls |
| 96 to 156 | The gorge fills to just under tier 3, where everyone stands |
| 190 | The lock gates open. The river goes on |
| 204 to 340 | It runs off: a river below, and white water from step to step. A rainbow in the spray |

## 8. Files
`GateD2`, `GateD2Falls` (shared numbers), `GateD2Place`, `GateD2Fight`, `GateD2Marl`, `GateD2Fetter`, `GateD2Gatehand`, `GateD2Shapes`, `GateD2Bodies`; `client/GateD2Art`; `assets/gated2`; `tools/gate-preview/gates/d2.txt`.

## 9. As built (2026-12-26)
Checked with the gate preview, never in a game: it compiles; the walk check is clean for both arrangements, purge and hunt; 31,999 and 32,338 blocks of 90,000; 9,537 carved boxes of 24,000; every picture looked at. The world picture `docs/shots/gates/worlds/d2-chained-falls.png` is a render of the preview (the way in, arrangement 0), not a painting.

- **All water is carved** (bellies, flood, falls, what Marl spits), no fluid and no see-through layer: it looks the same with and without shaders. The flood is set to follow the same sums on the server and the client (`GateD2Falls.water`).
- **Marl** sits at the winch on tier 2 while the creatures live. When they are dead the winch stops, and it jumps down to the bed at (0, 0, 13). The walk check says Marl cannot walk down from the winch: that is so, and it never has to; between the tiers it goes by its chain.
- **Who wakes:** nobody until a hunter has moved, then the nearest, one every three seconds. The second group comes when half of the first is down.
- **Washed out:** whoever is over the head in water is set down on the next tier for a tenth of their health.
- **The ending** lifts whoever is still below to tier 3 before the river lands.
- Warnings are carved flat in pale gold, so they show with shaders too.

## 10. What only a game can show
How the bellies fall and the flood rises in motion; whether 7 seconds are enough to climb; Marl's jump and its way up by the chain; whether the anchor catches a bollard as easily as it should; the pull of the hook and the grip of the Fetters; balance; sounds; the frame rate with the whole river in view.

## 11. Choices made, for the owner to change
1. Marl is no villain: someone who was told to wait and was forgotten. "It" and "Marl", no he or she.
2. The rule is a gift: who never uses a bollard gets the same floods at 67% and 34% health.
3. Three tiers and three chains; the last one only breaks in the end.
4. Drowning does not kill: a tenth of the health and up you go.
5. Two kinds only, a grabber and a guard, because the floods are the third thing to watch.
6. A kingfisher on the hat, a paper boat to find, a rainbow at the end.
7. The river is a stylised green glass, not see-through.
