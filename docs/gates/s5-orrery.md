# Gate s5: The Orrery
Rank S. Lord: the Mainspring (new, ours). About 220 x 220 x 100 blocks. Planned 2026-12-26. Drawing: `s5-orrery.svg` / `.png`. Look: `docs/shots/gates/worlds/s5-orrery.png` (the table and its Lord), `s5-quay.png` (what hunters see first), `s5-mainspring.png`; drawn by `tools/GateConceptS5.java`. The rulebook gives the machine of brass worlds, "the planets are the ground", "orbits bring ground, cover and blows; time them" and "the worlds stop in line". Everything else is Claude's default, for the owner to change (section 16).

**How to read the numbers.** Places are (x, z) from the middle of the sun's table: x grows east, z grows south. y 0 is where feet stand. 20 ticks are one second. Angles go from the east towards the south: 90 is south. Power 1.0 is that creature's own usual blow.
## 1. In one paragraph
Hunters step out on a green copper quay at the rim of a machine with no walls. Below, brass wheels as wide as a town turn in green mist. Before them hangs a sun, and round it go four small worlds, each a real piece of land a few steps across: a reef without water, an orchard with a cottage, a mountain on fire, a ring of white stones in snow. Someone built this to show one single thing, the hour when all worlds stand in line. When it has shown it, it is done and stops. The spring that drives it knows that, so each time the worlds nearly meet it pulls them past each other. The hunters go from world to world inwards. Each world they win falls in with the next, until there is a road of four worlds to the sun's table. Then the Mainspring gets up and tears the line apart. When he has run down, the worlds come round once more, slowly, and this time they stop.

**Told by things only.** A road that is there until he wakes, and there again when he is gone.
## 2. How the worlds move
Blocks cannot travel. This is how these do.
- **A world slides and never turns.** Its arm carries it round the sun, but it keeps facing the same way, as in real brass orreries. So its blocks always stay square to the grid. A world is a list of real blocks (`GateS5Worlds`), and only its place changes, by parts of a block.
- **One formula.** Each world has a gear, a thing standing still in the middle. Its state holds an angle, a speed, the speed before, and the tick of the last change. Server and every client work out from these where the world is. Nothing is sent while it moves. A change of speed takes 40 ticks, so nothing jerks.
- **The ground is one unseen block, `gs5_path`.** It lies wherever a world can ever pass. It has no picture. Its body is worked out when something touches it: at this moment, which part of this block is filled by which block of which world? So a hill is a hill and a wall a wall at every tenth of a block. Arrows and camera stop at it too.
- **Nobody jitters.** A hunter's own game carries them, before their own step, by exactly the way the drawn world goes in that tick. The server never collides hunters with worlds: their own game alone judges that, so a slow line cannot pull them back. The server carries only creatures. (The idea is from gate d6's deck; here it holds for whole landscapes.)
- **The drawing uses the game's own block models**, moved with the same number. Each side of a block is lit by where the sun is *from that world, now*: every world has a day side and a night side that go round as it does.
- **Leaving.** In the air a hunter keeps the way of the world they jumped from, until they land.

| | World | Way radius | Its own radius | Speed, degrees a tick | Blocks a second |
|---|---|---|---|---|---|
| 1 | outermost | 88 | 10 | 0.060 | 1.8 |
| 2 | | 65 | 12 | -0.085 | 1.9 |
| 3 | | 42 | 10 | 0.130 | 1.9 |
| 4 | innermost | 23 | 8 | -0.220 | 1.8 |
| C | the comet | ellipse 36 by 93, at y 8 | 4 | 0.28, 0.05 at its ends | 1 to 7 |

Neighbours turn **against** each other, like wheels in gear, so they meet often. Edges stand a step apart when two worlds are in line: one walks or hops across. World 4 always touches the table somewhere.
## 3. The way in: making the line
**A world that is won falls in with the next one.** When its creatures are down its gear is let go: it runs round, up to 17 blocks a second faster than a walk, and locks on beside the next world inward. From then on it goes with it. So nobody waits for a meeting, and the ride is the rest between two fights. World 1 stands at the quay until hunters are on it. Whoever is bold can cross early, at a meeting.

| Arrangement | 0 | 1 |
|---|---|---|
| Worlds 1 to 4 | Reef, Orchard, Ember, Rime | Ember, Orchard, Reef, Rime |
| All go | as in the table | the other way round |
| Side way | the comet, first north by the west | first north by the east |

**The side way** is the comet. It lingers at the upper quay in the south, and at the north quay on the far side. It flies over all worlds, so one can drop from it on any of them. On the north quay is the hidden thing: a small orrery somebody made as a child, with the worlds already in line.
## 4. The places
| Place | What it is |
|---|---|
| **South quay** (0, 102) | Entry (0, 8, 104). A bow of green copper on the still outer ring, a stair of 16 half steps down to y 0, where world 1 lies |
| **Reef** (r 10) | A sea floor without its sea. A hill of blue and pink coral 4 high to run up, a red coral arch, yellow horns with lamps in them |
| **Orchard** (r 12) | Grass, a cottage with two doors, an apple tree, a corn field, hay, a drystone wall |
| **Ember** (r 10) | Black stone, cracks that glow, a mountain 5 high with fire in its mouth, stairs of basalt columns |
| **Rime** (r 8) | Snow, a frozen pool, five white stones of a ring that had seven |
| **Sun's table** (r 14) | Green copper laid with gold. Four horns stand on its edge and hold the sun, 27 up. Heart and chest (0, 0) |
| **North quay** (0, -102) | A small broken bow of the ring, y 8 |
| Below | Brass arms, a great wheel 150 across and four more in the mist |

Hills, walls and stones up to 4 high have bodies; roofs and tree tops above that are only seen. Falling: below y -14, a tenth of health; one is set down on the world one was on.
## 5. Materials, light and sky
- **Real blocks:** all worlds (coral, copper, calcite, basalt and so on: 5 worlds, about 11,000 blocks, drawn moving); quays and table in `waxed_oxidized_cut_copper`, `waxed_weathered_cut_copper`, `dark_prismarine`, inlay `gold_block`; the sun `ochre_froglight`, `shroomlight`, `pearlescent_froglight`.
- **Carved:** arms, cups and wheels of brass, the creatures, the Lord.
- **The gate's own colour:** verdigris `#5fd8a4`. **The Lord's:** blued steel `#3f74e6`. **Warnings:** rose red `#ff3b5c`, which nothing else here has.
- **Sky:** bottle green, light at the rim, nearly black above. No stars: there is nothing outside the machine.

| Mood | When | What |
|---|---|---|
| 0 | the way in | as above |
| 1 | the Lord is up | darker, the sun deeper |
| 2 | red gate | green goes to rust |
| 3 | his last phase | the light beats, slower and slower |
| 4 | the ending | the mist sinks, the sky clears to pale blue |

**Clear of its neighbours.** a3 is a desert noon with bronze that moves once a second and a Lord with a gold mask; here nothing ticks and nothing is told of time. c1 is a night dome with a moon, silk and stars; here is no dome, no star and no telescope.
## 6. Creatures: what keeps it going
30 for one hunter. They tend the machine. Asleep they look like parts of it lying about. At most `most()` awake; the rest wait. At most two attack one hunter at a time. They stay on their world. On worlds they find their way by the world's own blocks, not by the game's paths. **Open** means hits do 1.5 times.

| Creature | Health, damage, speed | Job | Attacks (tick of the blow, power) |
|---|---|---|---|
| **Rowel**: a cogwheel that opens into a lean hound | 0.8, 0.8, 0.30 | charge | **Roll**: folds up, runs 9 straight (from 18, 1.0). At a wall or parried it falls over: open 30. **Snap** (12, 0.6) |
| **Oiler**: stooped, a long-spouted can for a head | 1.0, 0.9, 0.22 | picks the ground | **Spill**: a pool of 1.8 (24, 0.6) that stays 8 seconds and slows. **Spark**: strikes its flint; every pool near it burns 26 ticks later (1.0). **Jab** (12, 0.7) |
| **Detent**: tall and thin, two anchor-shaped arms | 1.2, 1.0, 0.24 | guard | Holds its arms crossed: blows from the front do a quarter. **To and fro**: right, left (14, 28; 0.7, 0.9), then open 22. **Catch**: hooks and pulls (18, 0.6) |
| **Stray**: a stone with a burning tail | 0.6, 0.8 | fly | Circles its hunter like a moon. **Fall**: dives through where they stood (20, 1.0), then lies in the ground, open 26 |
| **Governor** (elite): two iron balls on arms | 6, 1.2, 0.21 | whirl | **Whirl**: the faster it turns the higher and wider the balls go: 2 to 4.6 blocks in 60 ticks (from 26, five times 0.6), then its arms fall, open 40. **Drop**: both balls down (22, 1.3, ring 2.2) |
| **Occulter** (elite): a giant behind a black disc | 7, 1.3, 0.19 | shield | From the front nothing hurts it. **Eclipse**: throws the disc out 12 and back (20 out, 20 back, 0.9 each): bare until it has it again. **Edge**: the disc down like an axe, a lane of 6 (26, 1.4) |

| Group | World | Who |
|---|---|---|
| 1 | 1 | 4 Rowels, 2 Oilers, 1 Stray |
| 2 | 2 | 3 Rowels, 2 Detents, 2 Oilers, 2 Strays, 1 Governor |
| 3 | 3 | 3 Strays, 3 Detents, 1 Rowel |
| 4 | 4 | 2 Detents, 2 Strays, 1 Rowel, 1 Occulter |
## 7. The Lord: the Mainspring
A ribbon of blued steel, wound in a brass barrel that is his chest. In its middle a white-hot square: where the key would go, if the key were not in his back. 9 blocks high to the shoulders' key, on legs of laid spring steel. His right arm is the ribbon let out, with the hook at its end. His left is still coiled, a whip. The key is long, slanted, and turns by itself.

**Count the clicks.** Before every chain the key turns, and it clicks, one to four times. That is how many blows come. The last one always comes late and hits hardest. After four he is **run down**: he sags, the barrel opens, 50 ticks, 1.5 times. So hunters want the long chains, if they can stand them.

| Attack | From phase | Warning, blow | Power | Answer |
|---|---|---|---|---|
| **Chain** of 1 to 4 | 1 | 8 for each click, then 12, a blow every 13, the last after 20 | 0.7, last 1.3 | parry; count |
| **Lash**: the left coil straight out, 15 long | 1 | 20 | 1.0 | step aside, parry |
| **Great turn**: the ribbon, knee high, once all round, reach 16 | 1 | 34, 40 ticks for the round | 1.1 | jump it, or have a hill, wall or stone between |
| **Spring**: up, and down on a ring of 3 | 1 | 24 + 22 | 1.4 | move |
| **Stamp**, ring 3.6 round him | 1 | 18 | 0.8 | do not live between his legs |
| **Hook**: 16 long, pulls to him, then one cut | 1 | 22, cut 20 later | 0.6, 1.0 | aside; or parry the cut |
| **Barrel**: folds into the barrel and rolls 14 | 2 | 24 | 1.2 | aside; at a horn or stone he sticks, open 40 |
| **Moons**: three small moons, one after another | 2 | 26 each | 0.9 | keep moving; they ride with the world |
| **Overwind**: kneels and winds himself, 110 ticks | 2 | | | **strike the key, from behind:** a tenth of what he has left in this phase, or eight blows, breaks it and he is run down 70. If not, his next chain has six blows. Easier for two |
| **Unwound**: he lets go; rings run out at 4, 7, 10, 13 | 3 | 36, every 11 | 0.8 | jump each |
| **World-fall**: drags world 4 against the table's edge | 3 | 50 | 1.5, a third of the table | leave that side |

Parries as for every creature. Thrown back: 4.5 on the table, 2.8 on worlds.
### Phase 1: the table (100% to 67%)
He gets up and jerks the line apart: all worlds go their own ways again. Fight on the table, the horns are cover.
### Phase 2: the worlds (67% to 33%)
The table's outer plates shake for 5 seconds and fall; a hub of 7 stays, and a spoke out to each horn. World 4 passes all round it. He leaps to where hunters are, also to other worlds. **When worlds 3 and 4 come in line** (every 48 seconds) the one he stands on begins to shake. After 5 seconds it falls out of the machine for 20 seconds. Cross over, or fall.
### Phase 3: the line (33% to 0)
The plates come back up. The worlds are going into line, one at each quarter of what health is left to him: 1, 2, 3, 4. The light beats slower. Pieces of the machine come down on the table (rings of 2, 26 ticks, 0.7).
### Party of four
Chain, Lash and Hook are for one hunter, the last blow of a chain may turn to the one behind him. Overwind wants one before and one behind. In phase 2 a party split over two worlds makes him leap, and each leap ends in a landing they can punish.
## 8. Red gate
**Every Great turn comes back:** 14 ticks after the round it goes once more the other way. The comet is red and drops ice on the table each time it passes (rings of 2.2, 26, 0.8). In a purge a guest from the pack stands on the north quay (`cataclysm:kobolediator`; without the mod an Occulter).
## 9. The clears
- **Purge:** as above. The Lord gets up when all four groups are down and hunters are on the table.
- **Hunt:** groups 1 and 4 sleep on their worlds. He comes to where hunters are: climbs down over an edge, is gone 2 seconds, and comes up over the edge of theirs. The worlds go their ways. All three phases as above, the third on the table: he goes there.
- **Hold:** the line is there at the start and hunters walk to the table. What is defended is the arbor, a brass spindle with a flame, in its middle. When the first wave begins the line breaks. Waves come in on world 4 and leap over.

Twists: the base does them. Double elites: two Governors, two Occulters.
## 10. The ending: the worlds stop in line (300 ticks)
| Tick | |
|---|---|
| 0 | The key stops. No sound at all |
| 20 | He sits down, slowly. The ribbon slides out of the barrel and lies still |
| 40 | The worlds come round, softly, all to the south |
| 220 to 262 | They touch, one after another: four low notes, from the outermost in. A road from the table to the quay |
| 60 to 280 | The wheels below come to rest. The mist sinks, the sky goes pale blue, and the sun shines down the line |
| 300 | The chest, on the table |
## 11. What is drawn and what it costs
About 95,000 blocks, most of them the unseen path. Worlds: about 9,000 faces altogether, sent each frame. Carved: about 6,000 boxes. `sight()` 14.
## 12. Sounds
The game's own, lowered: `beacon`, `chain`, `copper`, `bell`, `smithing_table`, `anvil`. Clicks: `lever` with `spyglass`, higher at each click.
## 13. Files
| File | What |
|---|---|
| `GateS5` | the plan of the gate, clears, ending |
| `GateS5Worlds` | the worlds, block by block. Knows nothing of the game |
| `GateS5Orbit` | the formula, the hunter's own carrying, where a world is |
| `GateS5Path` | the unseen block |
| `GateS5Gears` | the server's side: speeds, locking on, carrying creatures, marks that ride |
| `GateS5Place` | quays, table, sun |
| `GateS5Ways` | how creatures walk on a world |
| `GateS5Folk`, `GateS5Spring` | creatures, Lord |
| `GateS5Shapes` | carved shapes |
| `client/GateS5Sail`, `client/GateS5Art` | drawing the worlds; how all moves, sky, light |
## 14. Risks
Nothing here has been in a game. The new thing is the path block. If it fails, hunters fall through worlds: that will be seen in the first minute. Next: whether 9,000 faces a frame are cheap enough beside a shader pack.
## 15. What the base lacks
No way for ground to move (d6 found the same); `FloorStage` keeps the last safe ground as a fixed place; marks are drawn at fixed places.
## 16. Every choice made here, for the owner
The story, all names; worlds never turn; four worlds and what they are; the order and speeds; won worlds lock on; the comet as the side way; green with no stars; blued steel for the Lord; clicks tell the length of a chain; six creatures; the table falls in phase 2; worlds fall when they meet; the red gate's second turn; the ending goes south, back to the quay.
## 17. As built, and what differs from the plan
- **The ending** takes 300 ticks, not 240: the worlds need longer to come round softly enough that nobody is flung.
- **The table in phase 2** keeps a spoke to each horn beside its hub, so the horns never stand on nothing.
- **Falling in**: a won world never goes faster than one block a tick, measured 0.98 at most.
- **The worlds lock on in his last phase** at three quarters of what health is left; the fourth is his end.
- **The Governor's balls** run out on steel rods when they go past the length of its arms.
- **The sun** is shroomlight and ochre froglight only: with pale froglight it looked like the moon.
- **The comet** passes low: its underside is drawn at height 4 and the highest peak is 7. It can brush a hilltop. Its body begins at 7.

Checked without a game, with the real code (`tools/gate-preview`, `gates/s5.txt`): 139,421 blocks at most of 250,000; about 6,600 boxes of 24,000; both arrangements and every clear can be walked, all groups reached; every pose and thing looked at. The machine was run for 9,000 ticks in both arrangements: every world locks on with its ground touching the next, all four end at 90 degrees exactly, and in some 9,800 tries of standing somewhere on a moving world nobody stood on air and one was caught at an edge. The worlds in those pictures are drawn by the preview, not by `GateS5Sail`: that class has only been compiled.
