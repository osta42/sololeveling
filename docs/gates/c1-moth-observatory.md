# Gate c1: The Moth Observatory

Rank C. Lord: **The Pale Astronomer** (new, ours). Picture: `docs/shots/gates/worlds/c1-moth-observatory.png`. Drawing: `c1-moth-observatory.svg` / `.png`. Every choice here is Claude's default, for the owner to change.

A great dome stands open on a crag above the clouds. Its slit is wedged wide, and the moon is caught in it like a coin in a lip. Inside, a brass telescope as long as a ship pours moonlight on the floor. Everything pale has come to that light and stayed: moths, silk, and the one who would not close the shutter.

## Story
- It was his work to count the nights of an old moon and, on the last of them, to close the shutter. He wedged it open instead and fixed the glass on her, so that she could not set. She has not. It has been one night here ever since.
- The glass has looked at one moon so long that it is full of her. The light runs out of it wherever it is turned.
- Moths go to a light that does not go out. First they came to the lamps, then to his pages and his clerk, then to him. He wears them now. He looks at nothing but her, and thinks of hunters as clouds.
- The place wants what he would not give it: a shutter closed, and a dark night.

## The rule of the place
**What is pale goes to the light.** There is a glass (a telescope) in each area and the great one in the dome. Strike its wheel, or use it, and the glass swings so that its light falls **on the far side from you: where you are facing**. It flares for 6 seconds. What stands in the lane of light while it flares:
- **moths** leave off fighting, fly into it and dance; they take a quarter more damage;
- **pages, the clerk, swaddlers** turn their faces up to it and stand still for up to 3 seconds (once in a flare);
- **the Astronomer** loses his veil (below);
- **hunters** nothing. It is only light.

Then the glass must fill again: 8 seconds, shown by eight small lamps round its foot lighting one by one. It can still be turned while it fills, but the light is dull and does nothing. Dull: two thin dark lines on the floor. Flaring: the whole lane shines.

The lane is a strip from the pier outward: great glass 5 wide, from 3.5 to 21.5 out; small glass 3 wide, from 1.5 to 10 out. Server and picture work the angle out from the same numbers (from, by how much, since when), so the area is what is seen, also while it swings (6 degrees a tick, by the shorter way).

## Layout
100 by 100 blocks, 70 high. x east, z south, y 0 the way in. Hunters arrive in the south and look north: the dome, its slit from sill to crown, the moon in it, and the light pouring out of the door towards them, over 30 blocks of nothing.

| Place | Middle | Size | Floor |
|---|---|---|---|
| The Landing (way in) | 0, 42 | 7 round | 0 |
| First area | -33, 24 (arrangement 1: 33, 24) | 12.5 round | 1 |
| Second area | -38, -10 (arrangement 1: 38, -10) | 12.5 round | 3 |
| The Dome | 0, -22 | 23 round inside, crown at 35 | 4 |
| The Bench (side way) | 21, 38 (arrangement 1: -21, 38) | 4 round | 0 |

| | Arrangement 0: The West Stair | Arrangement 1: The East Stair |
|---|---|---|
| First area | The Orrery Court: open paving, broken colonnade, a brass orrery turning over it | The Silk House: a glasshouse of iron ribs, mulberry trees, cocoons |
| Second area | The Silk House | The Orrery Court |
| Door of the dome | west | east |
| Bench | east of the Landing | west of the Landing |

Ways are 5 wide with low walls, and rise by half steps. The moon stands north, 19 degrees up, wider than the slit, so its edges are always cut.

**The dome in the fight:** a round floor 44 across, the pier in the middle (3 round), the wheel at breast height round it. Slit doors south and north have a parapet. Nothing else stands on the floor. Heart and chest: 0, 4, -10, before the pier.

## Blocks and light
Ground, walls, dome, paving, trees and crag are real blocks.
- Crag: stone, andesite, tuff, snow on top. Walls: calcite, stone bricks, polished diorite bands. Dome: waxed oxidised and weathered copper outside, blue concrete and blue terracotta inside, cut copper ribs. Floor: deepslate tiles and polished deepslate, rings of waxed cut copper. Inside wall: bookshelves in dark oak.
- Silk House: iron bars, glass, dark oak trees with white wool silk, moss. Court: calcite and smooth stone, quartz columns.
- Lamps: lanterns, few and warm. All else is moonlight: blue-white from the north.
- Colours: night blue, ivory, brass. Warnings are coral red with a white line; nothing else here is red.

## Carved pieces
| Shape | What |
|---|---|
| `glass` | the great telescope: fork and tube turn, wheel, eight lamps on the pier |
| `finder` | the small one on three legs |
| `lane`, `lanelet` | the light on the floor; bright, dull and burning parts |
| `flock` | thirty small moths that dance in a flaring lane, or drift |
| `shutter` | the two leaves of the slit, parked open on the outside |
| `stars` | the stars and lines painted in the dome; dull gold until the ending |
| `orrery` | rings and seven bodies over the court |
| `cocoons` | silk hung in the Silk House |
| `curtain` | silk over the dome's door (purge) |
| `lamp` | the Keeper's Lamp, what a hold defends |
| `spyglass` | the hidden thing |
| `page`, `clerk`, `moth`, `swaddler`, `astronomer` | creatures |

## Creatures
Levels, twists and numbers come from the base. All warnings 12 ticks or more; blows with a weapon can be parried.

**Lampmoth** (0.45 health, flies, 1.1 wide). In flight it can be shot or struck; between attacks it hangs at head height.
| Attack | Warning | Blow | Way back |
|---|---|---|---|
| Dive | 14, hangs still, red line on the ground | a straight dive 7 long, 0.6 | climbs again, 30 |
| Dust | 22, over a hunter, ring 1.5 | falls as cold dust, 0.5, one frost | 40 |

**Page** (1.0 health, 2.2 high): a robed boy's shape with a moth's head and a lantern on a pole.
| Attack | Warning | Blow | Way back |
|---|---|---|---|
| Poke | 13 | thrust, 3.2 long, 0.8. Parry opens it | 22 |
| Sweep | 16 | half round, 3.0, 0.8. Parry opens it | 24 |
| Lantern | 22, opens the lantern's door | cone 6 long, 60 wide, 0.9 | 34, lantern dark |

**Swaddler** (2.0 health, 2.5 high): a cocoon that walks on six thin legs. Its silk takes half of what strikes it from the front.
| Attack | Warning | Blow | Way back |
|---|---|---|---|
| Thread | 24, red lane 10 long | silk down the lane, 0.7, feet slowed 2 s | 26 |
| Fall | 26, ring 2.4 | falls on its face, 1.3 | 45, lies open, no guard |
| Hatch | when it dies | one Lampmoth comes out, pays nothing | |

**The Clerk** (elite, 6 health, 3.1 high): a Page grown tall, with a crown of candles. Poke, Sweep and Lantern in his own measure, and **Roll-call**: 26 ticks with the lantern raised, then every moth awake near him dives at once. In a flare he forgets it.

For one hunter: first area 4 moths, 2 pages. Second area 3 moths, 1 page, 2 swaddlers, the Clerk. With the 2 moths of the Lord's second phase, 15. Never more than `most()` are woken by us.

## The Pale Astronomer
5 blocks to the crown of his head. A long robe, a moth's ruff, one great lens for a face, feathered horns, rings of the sky turning behind him, four pale wings, and a pair of brass dividers as tall as he is.

**His veil.** Moths sit on him like a cloak: he takes only 60 of 100. When he stands in a flaring lane for half a second they leave him for the light: he is **blinded for 3.5 seconds**, open, and takes a quarter more; for 12 seconds after that he takes all. Then they come back. So: get the pier between you and him, strike the wheel, strike him.

| Attack | Warning | Blow | Answer | Way back |
|---|---|---|---|---|
| Measure | 16, 13, 18 | two sweeps 5 long and a thrust 7 long, 1.0 1.0 1.3 | parry any; the thrust parried opens him 2 s | 26 |
| Circle | 36: one leg planted, the other draws a red ring | all between 3 and 8 from him, 1.4 | go in to him, or out | 34 |
| Star chart | 28: six stars joined by lines | they fall in the order drawn, 5 ticks apart, 1.9 round, 0.9 | walk back along the line | 24 |
| Wing beat | 26, wings open | cone 9 long, 80 wide, 0.8, thrown 4 back, two frost | behind him | 30 |
| Burning glass (phase 2) | 34: the great lane turns red where it lies | it sweeps 135 degrees in 4.5 s; 0.5 and a burn for each touch | walk before it, stand close to the pier, **or strike the wheel**: the glass is yours, and he is blinded | 30 |

Phase 2 (half health): the wings come free, the moths pour down through the slit, two moths of his own come. The stars are eight. Away from the great glass (hold, hunt in an area) he uses the small one the same way.
Phase 3 (red gate only): the moon is eclipsed. Circle strikes twice (the ring, then all within 3.5 with 22 ticks between), the veil returns after 8 seconds.

A party: one holds him across the pier, one strikes the wheel. One hunter: he follows, so walk round the pier until it is between you. He is never faster than a walking hunter.

## Clears and twists
- **Purge:** both areas, then the silk over the dome's door tears open. He stands at the pier with his back to you, looking up, and turns.
- **Hunt:** he is loose from the start; few others are about (3 and 4). The base's ambushes apply. At each phase he draws back to the dome.
- **Hold:** the Keeper's Lamp in the first area. Moths want it. Waves come up over the edge and down the way; the small glass stands 6 blocks from the lamp. He comes last, down out of the sky.
- **Darkness, healing, burst on death:** as the base does them. **Double elites:** two Clerks. **Time limit:** in the last three minutes the moon turns gold and sinks towards the sill.

## Red gate
The moon is copper, the light in the glass is copper with it, mist is dark wine, and all lamps are out. Third phase as above. More creatures as the base counts them.

## The ending: the shutter closes (13 s)
| Seconds | What |
|---|---|
| 0 to 3 | He looks up. The moths go off him, up and out of the slit. The dividers fall |
| 3 to 5 | The great glass swings back to the north by itself and its light goes out, lamp by lamp |
| 5 to 9.5 | Iron on iron: the two leaves of the shutter come together over the crown. The moon is a slice, a thread, nothing |
| 9.5 to 13 | Dark, for the first time. Then the painted stars in the dome begin to shine, line by line. The chest rises under them |

After a hold the hunters see it from outside: the slit of the great dome closes over the moon, and the sky fills with stars.

## The hidden thing: the little glass
On the Bench, a ledge off the Landing that leads nowhere, stands a child's spyglass on three sticks. It is not pointed at the moon. It is pointed at the dome's door. Somebody watched him, every night, and he never knew. Look through it: one piece of the gate's spoils, and in the ending a small window lights far off under the stars.

## Stone and sounds
Stone: calcite, waxed oxidised cut copper, blue stained glass. White ash drifts out of it, and now and then a moth-white mote. Sounds are the game's: amethyst for the glass, copper and iron for the wheel and shutter, wool and phantom wings for moths, a low beacon hum under the dome. No music.

## What the base lacks (worked round)
- A light shaft in the air cannot be clear, so the beam is light on the floor, motes and moths in it.
- Things are sent to clients only every 20 ticks unless their state changes, so the lane's angle is packed into its state.

## Checks without a game
Two arrangements built twice and compared; count; walk to heart, anchor, both areas, the Bench; creatures not in walls; all shapes drawn at rest and in each attack; views drawn.

## As built (2026-12-26)
Built whole: both arrangements, five creatures, the Lord with three phases, purge, hunt and hold, every twist of rank C, red gate, ending, hidden thing, stone, words, views. About 63,600 blocks of 120,000; 5,075 boxes of 24,000. For one hunter: 13 creatures in a purge, 7 in a hunt, 15 in the waves of a hold.

Files: `GateC1` (the gate and its ending), `GateC1Place` (blocks), `GateC1Shapes` and `GateC1Bodies` (carving), `GateC1Glass` (the light that turns), `GateC1Fight` (one gate's state), `GateC1Creature`, `GateC1Flight` (moth, page, clerk, swaddler), `GateC1Astronomer`, `client/GateC1Art`.

Strength (owner, 2026-12-26: never beyond the Citadel): the base holds every creature here to 16,800 health for one hunter as it is put down; nothing in c1 raises health or attack afterwards, and all loot, the hidden find too, comes from the base. What makes the Astronomer last is his veil, which the glass takes off.

What differs from the plan above:
- The light and its moths are part of `glass` and `finder`; there is no `lane`, `lanelet` or `flock`. The great wheel is felt by ten unseen grips (`grip`) round the pier, so that a hunter by the pier can strike past it.
- The **Circle** is drawn round the foot of the standing leg, 1.7 blocks before him to his right, not round his own middle: ring, blow and picture agree there. The dividers grow while they draw.
- The **Burning glass** goes round towards the side on which the hunter he fights stands.
- The dome inside is blue and black concrete, darker towards the crown: blue terracotta and wool were too loud under this light. Lines and stars are unlit until the ending.
- In a **red gate** the lanterns stay lit: a place is built before it knows that it is red. In its third phase the moon goes black.
- The Silk House has panes of light blue glass between copper posts instead of iron bars, and azalea leaves.

Checked without a game: walked on foot in both arrangements and all three clears (entry, heart, chest, anchor, every creature); the door of a purge holds until both areas are quiet; the Astronomer and the Clerk fit where they stand; all creatures drawn at rest, walking, waking, in each attack and dying; all things in their states; all views, the shut dome and the red gate (not its black moon).

Only a game can show: how hard it is and how fast the glass fills; whether moths fly well round posts and trees; whether the grips take blows meant for him when he stands at the pier; parries; sounds; how it runs with a party.
