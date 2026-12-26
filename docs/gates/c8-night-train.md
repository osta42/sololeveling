# Gate c8: The Night Train
Rank C. A night express of six vehicles, 190 blocks long, 15 wide. Lord: **The Conductor**. Planned 2026-12-26. Drawing: [c8-night-train.svg](c8-night-train.svg) ([picture](c8-night-train.png)). Look: `docs/shots/gates/worlds/c8-night-train.png`, the Conductor alone in `c8-conductor.png`. Everything here is Claude's default, for the owner to change (section 14).

**How to read the numbers.** Places are (x, z) or (x, y, z) from the middle of the saloon car: x east, z south, y 0 is the floor inside the carriages, y 9 is on the roofs. The engine is in the north. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level. Power is the share given to `power(...)`.

## 1. In one paragraph
A steam train at full speed through a winter night. Every window is lit. Inside, people sleep in their seats with their hats over their faces, as they have for longer than anyone has counted, because the train has never arrived. The Conductor sees to that. He is very tall, his coat has two rows of brass buttons, and where a face would be he has the enamel plate of a station with its name scratched out. He walks through the carriages and punches what he finds, and whenever the train grows heavy he hooks a carriage off and leaves it on the line, with everyone in it. Hunters come in at the very end. They go forward, and behind them the train gets shorter. When he falls the brakes go on by themselves. It grows light, and the Night Train pulls into a station.

## 2. The idea to play: the train obeys, and so must you
| | |
|---|---|
| **Fight forward** | What is behind you is cut off. **Only when nobody is in it any more** (section 7) |
| **The red cord** | A brake cord hangs in the dining car or goods wagon and two hang in the saloon. Pull one: the whole train brakes. Creatures fall on their faces. **If the Conductor is running at that moment he falls full length and lies open for 5 seconds.** At any other moment he hooks his pole into the frame and keeps his feet |
| **Red lamp, green lamp** | When a Signalman shows red, everything on the train stands still, creatures too, and whoever moves is hurt. Blows struck standing still are allowed. After it comes green, and everything moves faster |
| **Low bridge** | On the roofs, and later in the saloon when it has no roof any more: a beam comes from the front. **Crouch.** It strikes the Conductor too, if he lies or stands open |

## 3. The train
| | Vehicle | Where (z) | What |
|---|---|---|---|
| A | **The van** | 80 to 106 | Hunters arrive **on its roof** at (0, 9, 97) and look north over the whole train to the engine's smoke. Stairs go down at its front end. Under the deck is the guard's room |
| B | **Third class** (arr. 0) or **the mail car** (arr. 1) | 52 to 77 | Benches with sleepers, an aisle 5 wide. The mail car is shut: the way goes over its roof |
| C | **The dining car** (0) or **the goods wagon** (1) | 24 to 49 | Tables laid, lamps; or an open wagon with a hill of lost luggage, steps of crates down into it |
| D | **The saloon** | -14 to 21 | **The Lord's ground**, 13 x 34 inside and 8 high. Middle clear for 9 blocks, bays with armchairs along both sides. **Heart and chest (0, 0, 4)** |
| E | **The tender** | -36 to -17 | Coal on both sides, a way through the middle |
| F | **The engine** | -82 to -37 | Cab with its fire door open and nobody there; boiler, funnel, driving wheels 7 blocks high with rods that turn |

Between two vehicles lie 2 blocks: a gangway 5 wide with bellows, 6 high, so that nothing is too large for it. Rails are at -5. **Lower than -7 is a fall:** the hunter is set back in the last vehicle they stood in, for a tenth of their health.

**Room in narrow carriages.** The train is of a gauge that never was: 13 blocks of room inside, 8 high. The aisle (5) takes a Porter (1.6) and two hunters beside it. The Lord (5.1 tall, 1.9 wide) fits through all doors. In the saloon a party of four has 34 x 9 blocks and four bays on each side to step out of his way.

- **First look.** *Near:* the deck rail, a tail lamp. *The fight:* a line of roofs, and light from every window on the snow. *Far:* the smoke with sparks in it over the whole train, the moon, mountains going by. **The great thing is the train itself.**

### The two arrangements
| | 0, "Through the carriages" | 1, "Over the roofs" |
|---|---|---|
| Way | Down the van's stairs, third class, dining car, saloon | Along the east ledge, over the mail car's roof, down the crates into the goods wagon, saloon |
| Group 1 | Between the benches | Under the open sky, with **low bridges** every 13 seconds |
| Group 2 | Between laid tables | Between piles of luggage |
| Closed | The way over the roofs | The mail car's doors |

## 4. How it moves without moving anybody
**The train stands still; the night goes past it.** All blocks and all creatures are at rest, so nothing can jitter and nobody can slide. What moves is carved: sleepers and ballast, telegraph poles, woods, a viaduct, mountains. It goes by at 1.6 blocks a tick (115 km an hour), worked out on each hunter's own screen from one distance that only ever grows. Pull the brake and that one number slows; the wheels, the poles and the smoke obey it together. A new landscape does not switch on: it comes in from the front with the next stretch of line.

| Mood | Landscape | When |
|---|---|---|
| 0 Woods | Snowy pines close to the line | From the start |
| 1 Viaduct | Stone arches, a frozen lake deep below | From group 2 on |
| 2 Pass | Rock walls and snow | The Lord |
| 3 Tunnel | Black; lamps fly past | His turn, 2 seconds |
| 4 Heights | Open snowfields over the clouds, stars | His second phase |
| 5 Morning | Fields, first light, slower and slower | The ending |
| 6 Arrived | The station | |

## 5. Materials, light, sky
| Part | Blocks |
|---|---|
| Bodies | `warped_planks` (night teal) under the windows, `waxed_cut_copper` for waist and eaves, `stripped_dark_oak_log` and `dark_oak_planks` between, `yellow_stained_glass_pane` |
| Roofs | `deepslate_tiles`, vents of `polished_blackstone` with copper lids |
| Under the floor | `polished_blackstone`, `blackstone`, `iron_block` |
| Third class | `spruce_planks`, benches of `spruce_stairs` |
| Dining car | `red_carpet`, `dark_oak_stairs`, tables of `dark_oak_slab` and `white_carpet` |
| Mail and goods | `barrel`, stacks of `stripped_spruce_wood`, `brown_wool`, `composter`, `hay_block` |
| Saloon | `dark_oak_planks`, `mangrove_planks`, `red_carpet`, `bookshelf`, armchairs of `mangrove_stairs` |
| Tender, engine | `polished_blackstone_bricks`, `coal_block`, `black_concrete`, bands of `waxed_cut_copper`, `iron_block` |

Carved: everything that moves, sleepers and their hats, luggage nets, lamps, bogies and wheels, the station.
**Accent: lamplight, `#ffbe5c`,** in the windows. Outside, everything is moonlit blue. **Warnings are signal red, `#ff3428`:** on this train red means stop, and it means nothing else. The Signalman's red is the same warning. **Fog** deep blue, near 60, far 190. **Red gate:** the moon is red and so is the steam.

## 6. Creatures
Rank C has three kinds, fifteen in all.

### The Clipper (8)
A ticket punch that has got up: the handles are its hind legs, the jaws are its face. 0.8 x 1.0. Health 0.6, damage 0.8, speed 0.33. **Its job: leap.** It never stands still in the aisle; it goes from bench to bench and comes from the side.

| Attack | Warning | Blow | Power | Parry | Way back |
|---|---|---|---|---|---|
| **Clip.** A leap of up to 6 blocks | 12: folds its legs, jaws wide, a ratchet | Along its line, 0.9 wide | 0.6 + Bleed | Yes: on its back, open 40 | 18 |
| **Snap.** Twice, close | 12, then 7 | Reach 2.2 | 0.4 each | Yes, open 24 | 14 |

### The Porter (4)
Bent double under other people's luggage. 1.6 x 2.6. Health 2.1, damage 1.25, speed 0.22. **Its job: charge and guard.** In an aisle he is a door. The load on his back takes 60% of every blow from behind until it is down.

| Attack | Warning | Blow | Power | Parry | Way back |
|---|---|---|---|---|---|
| **Mind your backs.** Runs 13 blocks along the aisle | 22: paws the floor; the lane is shown | 1.8 wide | 1.2 | Yes, open 50 | If he runs into something the load comes down: open 60 |
| **Heave.** Throws a case | 20 | Ring of 1.7, 5 to 16 blocks away | 0.9 | No | 20. The case lies there and bursts |
| **Set down.** The whole load, over his head | 24 | Ring of 2.6 before him | 1.4 | No | Stands bent over it 34: open |

### The Signalman (3)
Half man, half signal: a post for a spine, a lamp with a red and a green eye for a head. 0.9 x 3.1. Health 1.2, damage 1.0, speed 0.24. **Its job: command.** Keeps 8 to 12 blocks off, behind the others.

| Attack | Warning | Blow | Power | Answer | Then |
|---|---|---|---|---|---|
| **Stop.** The blade goes up, the red eye opens | 28, with a bell | For 44 ticks whoever **moves** within 14 blocks and in its sight is struck, at most every 14 ticks | 0.5 | Stand still. A stagger puts the lamp out | **Clear:** green for 5 seconds; all creatures near are a third faster |
| **Fog signals.** Three caps, thrown | 22 | Three rings of 1.4 round a hunter | 0.7 | Move on | 16 |
| **Blade.** The arm drops | 14 | Reach 3.2 | 0.9 | Parry, open 36 | 16 |

**Awake together:** at most six for one hunter. Two attack at the same time, and one more for each further hunter.

## 7. How a carriage is left behind
1. The group in it is down, **and every hunter who is here stands in the next vehicle or further on**: then a whistle and a clank in the same moment, and it drifts away south with its windows lit.
2. If one is far ahead and somebody stays behind for 20 seconds, a bell rings and everybody reads "The carriage is being uncoupled". Six seconds later **whoever is still in it is set down in the next vehicle**, unhurt. Then it goes. The same holds for the fallen who only watch.
3. It is asked and done in the same tick, so nobody can step back into it. **Nobody is ever in a carriage that goes.** Nor is a creature: group 1 must be down first.
4. The Lord's turn cuts off all that is still there, by the same rule.

The gone vehicle's blocks are taken away in four ticks while a carved one of the same shape stands in their place and rolls off.

## 8. Purge, hunt, hold
**Purge.** Fifteen: group 1 has 4 Clippers, 2 Porters, 1 Signalman; group 2 has 4 Clippers, 2 Porters, 2 Signalmen. The saloon's door is shut till then. **The moment.** Hunters come into the saloon, warm and empty. One lamp after another goes out, from behind them to the front. The far door opens. He has to stoop to come in, stands up, up, takes out his watch, and looks at them, not at it.
**Hunt.** Nine: group 1 has 3 Clippers and a Signalman, group 2 has 3 Clippers, 1 Porter, 1 Signalman. All doors are open and he walks the whole train. At his turn he goes to the saloon, and the hunters are set there with him.
**Hold.** The **tail lamp** stands in the saloon at (0, 0, 11). As long as it burns the train is whole and has to stop somewhere, so he wants it out. Five waves, from the south door, the north door, then both. The empty van and third class go while it lasts.
**Twists:** the base's own.

## 9. The Conductor
**Look.** 5.1 blocks tall and hardly wider than a hunter. Long midnight blue coat with two tails, two rows of buttons, brass on his shoulders, a dark red scarf that always blows towards the end of the train. A cap. **For a face, a white enamel plate, its name scratched out.** In his right hand a shunter's pole 5 blocks long with an iron hook and a small lamp; in his left a watch. **From 40 blocks:** a thin dark line with a white dot on top and a lamp beside it.
**Carries himself** upright, in no hurry, always at the same pace. Never runs but once: see 4. 1.9 x 5.1. Damage 1.5, speed 0.25. Health is the base's for rank C, under its ceiling. Throws 5 blocks.

| | Attack | Warning | Blow | Power | Answer | Then |
|---|---|---|---|---|---|---|
| 1 | **Shunt.** The pole, straight down the car | 20: draws it back along his hip | Lane 9 long, 1.6 wide | 1.2 | Parry: the hook goes into the floor, open 44. Or step aside | 22 |
| 2 | **Tickets, please.** One low sweep, then back | 18, then 13 | Reach 6.4, arc 150 | 0.8, 0.7 | Parry either; or be close to him: the pole does not reach within 1.6 | 20 |
| 3 | **Punched.** Steps in with the great punch | 20 | Reach 4, holds 34, throws 7 | 0.5 + 0.8, Bleed | Parry. Others strike him free. Alone: he is slow, step back | 26 |
| 4 | **Right away.** He whistles and runs the length of the car | 30; the lane is shown | 4.4 wide, to the end wall | 1.5 | Into a bay. **Or the red cord: he falls, open 100** | Turns round. In his second phase he comes back |
| 5 | **Low bridge** (second phase). Raises the pole, shouts, and ducks | 60: a bell, and two red lamps come nearer | A beam over the whole car at 1.6 | 1.0 | Crouch. | He stays down after it: open 28 |

**Openings:** after a parry, after the bridge, and 100 ticks from the cord. In those he takes a quarter more. A cord is dull for 30 seconds.

**The turn at half health: "All change."** 110 ticks, untouchable. He goes to the south door, and hooks off whatever is still behind. The whistle; the tunnel. In the dark there is a crash, and when it grows light the saloon has no roof and no windows any more, only its lower walls, and the night is all round.

**Red gate** (a third phase): **Curve**, 24 ticks: the whistle, the lamps lean, and everybody is pushed 4 blocks to one side, him too. The side walls are gone in two places by then.
**Better with a party:** 3. **None that one hunter cannot handle:** each has its own step.

## 10. The ending: it pulls into a station (440 ticks)
| Seconds | What is seen | Heard |
|---|---|---|
| 0.0 | He stands, looks at his watch, and goes down on his knees. What is still coupled behind is let go, and everybody rides the last stretch in the saloon | The tick of a watch |
| 2.0 | **The brakes go on by themselves.** The poles go by slower. The sky turns grey, then rose | Brakes, long and falling |
| 3.0 | He sits in the armchair nearest to where he fell, like any passenger; the cap comes down over the plate | |
| 6.0 | Fields under thin snow | A church bell, far |
| 9.0 to 14.5 | A glass hall comes over the train; the platform slides in alongside, slower, slower | Wheels, single |
| 14.5 | **It stands.** Steam rolls over the platform, and under the steam it becomes real ground. Two doors open in the saloon's side | One long breath |
| 15.3 | Out of the morning come the carriages he left behind, one after another, and touch, gently. If the dog was found it is on the platform before anybody | Clank. Clank |
| 17.2 | The sleepers get out, look about them, and go off to the doors of the station | Steps |
| 20.0 | | Birds |
| 22.0 | The chest is up in the saloon. The way out is open | |

The board of the station shows a sun and no letters.

## 11. Stone and leak
Ring of `polished_blackstone_bricks`, `waxed_cut_copper` and `warped_planks`. A rail runs out of it and stops after three blocks. Two lanterns, one red. Steam (`CLOUD`) and now and then a spark drift out; every half minute a whistle, far away.

## 12. The thing to find
**Under the deck where hunters arrive, the guard's room.** Everybody goes forward; nobody looks behind the stairs. A stove, still warm, a kettle, a lantern, and in a basket **the guard's dog**, asleep. Touch it: it looks up, thumps its tail, and pushes something out of the basket (`find(hunter)`). Later it goes off with the van. But it is on the platform before anybody.

## 13. Sounds
All from the game, with pitch: rails from `NETHERITE_BLOCK_STEP` and `CHAIN_STEP` in twos; whistle from `GOAT_HORN` and `NOTE_BLOCK_FLUTE`; steam `FIRE_EXTINGUISH`; brakes `GRINDSTONE_USE` far down; couplings `ANVIL_LAND` and `CHAIN_PLACE`; the punch `SHEEP_SHEAR`. No sound files of our own.

## 14. Choices the owner may want to change
1. **The train stands still** and the night moves. The other way, blocks that travel, cannot be done without everybody shaking.
2. **Nobody is punished for staying behind:** they are only set forward. A harder way: a tenth of their health.
3. **The fight is in the saloon,** which loses its roof, and not on the roofs themselves: falling off in every second throw is no fun. The roofs are the way there in arrangement 1.
4. **He does not die:** he sits down as a passenger.
5. **Red and green** bind the creatures as well. An easier way: they bind only hunters' feet for half as long.
6. **The sleepers** have no faces and cannot be hurt or woken.
7. **Night teal, copper and lamplight.** The other way: black and gold.

## 15. As built
Code: `GateC8` (the gate, and `Journey`: what is kept about one fight), `GateC8Place` (blocks), `GateC8Shapes` and `GateC8Bodies` (carved things), `GateC8Folk` (staff), `GateC8Conductor`, `client/GateC8Art` and `client/GateC8Moves`. Pictures without a game: `bash tools/gate-preview/run.sh c8 all`.

**Numbers.** About 12,700 of 120,000 blocks. 11,344 of 24,000 boxes. 15 things at the start. 15 creatures in a purge, 9 in a hunt, 17 over the waves of a hold, for one hunter. (The walk check counts 19 and 10: it tries the twist of double elites.)

Chosen while building:
1. **Rows of amber lamps under copper lids** run along the roofs to the engine. From the deck, the first view, the lit windows cannot be seen; these can. The moon stands ahead on the left for the same reason.
2. **Windows are orange glass.** Yellow glass looked green against the blue night.
3. **The second carriage goes only at his turn.** The van and the first go as soon as the rule of section 7 allows it.
4. **What falls off comes back to the vehicle where it was last,** never to one that has gone. This holds for hunters, creatures and the Conductor.
5. **An open end gets a rail across it** after a carriage has gone.
6. **The red cord wakes nobody.** It throws down only what is awake.
7. **The platform is real blocks** once the train stands, with walls that nobody sees round it, so a hunter can walk on it.

Not to be seen in the offline pictures: anything that moves, the tunnel's crash, a red gate, and the station with the train in it.
