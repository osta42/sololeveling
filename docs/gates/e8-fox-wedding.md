# Gate e8: The Fox Wedding
Rank E. Lord: The Groom. 63 x 74 x 57 blocks. Planned 2026-12-26. Look: `docs/shots/gates/worlds/e8-fox-wedding.png` (drawn by `tools/GateConceptE8.java`). Drawing: `e8-fox-wedding.svg` / `.png`. Place, Lord, his trick and the ending come from `README.md`. Everything else is Claude's default, for the owner to change (section 12).

**How to read the numbers.** Places are (x, y, z) from the middle: x grows east, z grows south, y 0 is where hunters' feet are at the entrance. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level. "Share" is what a blow is given as `power(share)`.

## 1. In one breath
It rains while the sun shines, and in a forest of old cedars the foxes are getting married. They walk on their hind feet, in wedding clothes, with lanterns of blue fire, and nobody is meant to see it. At the end of the road waits the Groom. Everyone here throws the long shadow of a fox. He throws the shadow of a man.

**One rule, seen on the ground: look at the shadows.** The sun stands low in the west-north-west, so every shadow lies long and dark beside whoever throws it, where a hunter can read it from the front.

## 2. The place
- **The edge of the wood** (0, 0, 25). Hunters come in on a road of pale trodden earth between cedars two and three blocks thick. In front of them, over the road, hangs a rope of twisted straw as thick as a man, with folded paper on it. Under it, their backs to the hunters, stands the tail of the procession.
- **The brook** (z about 7) with an arched bridge of dark wood. It is knee deep and can be waded.
- **The rise** (y 0 to 2), steps in the road, ledges of moss beside it.
- **The dancing floor** (middle 0, 2, -14, radius 10). Pale worn stone with a rim of mossy cobbles: a light floor, so that shadows can be read on it. Heart, Lord and chest. Tall paper umbrellas and lanterns stand round it.
- **The litter** (-3.6, 2, -25): the small lacquered house the bride is carried in, its blind down.
- **The wedding tree** (3, 2, -28), broad and old, in pink flower. The only thing in flower here.
- **The open side.** East of the floor the wood stops and the land falls away, to rows of hills in the haze.

**Real blocks:** ground, brook, bridge, road, floor, every tree with trunk, roots and needles, the wedding tree, undergrowth. **Carved:** rope and paper, lanterns, umbrellas, rails, litter, stone foxes, far trees and hills, rain, shadows, all figures.

**Light.** Late gold. Ground in the sun is bright grass; where a cedar's shadow falls it is laid in dark moss, all in one direction. **The one light colour is fox-fire blue (0x6FD8FF).** Warnings are vermilion (0xFF4A2A) and nothing else here is.

**Not like Lantern Night (b2):** no town, no night, no red, no masks. Day, a wood, rain, and animals that are really animals.

**Sound.** Soft rain on leaves, a slow small drum far off, wood blocks. A fox now and then.

## 3. The two arrangements
| | 0: The Straight Road | 1: The Road Round |
|---|---|---|
| Road | Nearly straight, bridge at x 0 | Swings east, bridge at x 11, back to the middle |
| Procession | Under the rope, on the rise, before the floor | On the bend, past the bridge, before the floor |
| Cedars near the road | Seven | Seven others |
| Stone foxes | Mostly west | Mostly east |

Room, entry, heart, chest, litter and wedding tree are the same in both.

## 4. The creatures (8 for one hunter: three groups)
Until they are disturbed they stand in file with their heads bowed, facing the wedding. Then they turn round. Each throws a fox's shadow.

| | Linkboy | Rainkeeper | Dowry |
|---|---|---|---|
| How many | 4 | 3 | 1 |
| Look | A small fox in an indigo coat, a cloth round its brow, a paper lantern on a long bent pole | A fox in a long ochre robe, three flowers in a comb, under a plum and ivory umbrella wider than she is tall | Two foxes in black coats and straw hats with a lacquered chest on a beam between them |
| Job | Keeps his distance and throws fire | A shield | Heavy |
| Health, damage, speed | 0.8, 0.8, 0.30 | 1.0, 0.9, 0.25 | 1.7, 1.1, 0.22 |

**Linkboy.** *Swing*: 12 ticks, the lantern comes round on its pole; reach 3, 0.7, can be parried. *Skipping fire*: 16 ticks, then a blue flame skips over the ground in three hops towards the hunter, each on its own ring; 0.6, cannot be parried. Step aside.

**Rainkeeper.** Holds her umbrella open before her: **from the front nothing gets through.** Go round her, or parry her, or strike it three times and it folds: then she stands open for three seconds. *Shove*: 14 ticks, 0.6, can be parried. *Spin*: 20 ticks, the umbrella goes up over her head and whirls; a ring of water, radius 3.2, 0.8, cannot be parried. After it she has to shake it out: open for two seconds.

**Dowry.** *The chest swings*: 18 ticks back, then forward; reach 3.6, 1.2, can be parried. *Set down*: 22 ticks, both heave it up, a red ring, radius 3.0, 1.3, cannot be parried. The lid springs open and three blue flames hop out towards hunters. **While it stands open (3 s) every blow counts half again as much.**

Never more than six awake for one hunter, never more than two attacking together.

## 5. The Groom
Three and a half blocks to the crown of his hat: a black robe with an ivory front, stiff shoulders like wings, a wide flat lacquer hat with a gold rim, under it a white fox's face with its eyes shut. A white tail longer than he is tall trails behind him like a train. In his hand a folding fan as large as a door. Known from any distance by hat, shoulders and fan.

One phase (a red gate: two).

| Move | Warning | What it does |
|---|---|---|
| **Two Turns** | 16 ticks, the open fan drawn back | Two broad sweeps, one from each side, 14 ticks apart. Reach 4.2, 140 degrees, 0.8 each. Can be parried |
| **The Closed Fan** | 15 ticks: it snaps shut and points | A straight thrust with six blocks of run. 1.1, can be parried. He stands stretched out for 1.2 s after it |
| **The Gust** | 24 ticks, fan high in both hands, a red wedge on the floor | A wall of rain driven forward nine blocks. 1.2, throws far, cannot be parried: step out of the wedge. The fan drags for 2 s after it |
| **Blue Fire** | 16 ticks, one hand up | Five flames fall out of the trees one after another on red rings where hunters stand. 0.6. Keep moving |
| **Three Grooms** | 20 ticks, he whirls behind his fan; wet leaves | See below |

**Three Grooms.** Three of him stand round the floor, all alike, fan wide open, and do not move for four seconds. Two throw the shadow of a fox. One throws a man's.
- **Strike the right one:** the other two fall apart into leaves, his hat slips, and he stands caught for 4 seconds. Every blow counts half again as much.
- **Strike a wrong one:** it bursts into leaves, and a blue flame springs up where it stood (a red ring, 16 ticks, 0.6). The choice goes on.
- **Strike none:** all three come at the hunter with the closed fan, one after another. Each can be parried. Then the two are gone.

It comes first after about 15 seconds, then every 25.

**Red gate, second phase: The Second Cup.** The rain grows heavy and the light deep amber. While there are three of him they walk round in a ring, and the shadows with them. The Gust comes twice.

He comes in like this: he kneels on the floor with his head down, so that only the hat can be seen, like something left lying in the rain. He stands up. The tail unrolls. The fan opens with a crack.

## 6. Clears and twists
- **Purge** (all that rank E rolls): the three groups, then the Groom rises.
- **Hunt** and **hold** are not rolled at rank E, but work when a trial asks for them. In a hold guests come out between the trees.
- **Red gate:** two phases, as above. No other twist is rolled at rank E.

## 7. The ending (13 seconds)
| Second | What is seen | What is heard |
|---|---|---|
| Before | The hat slides off. The robe sinks in on itself, empty. **The shadow is still standing.** | |
| 0 to 4 | A man's shadow, with nobody to throw it, walks over the pale floor to the litter | Rain, one drum |
| 4 | The blind goes up. There is nobody in the litter either | A wood block |
| 4 to 6 | **The rain slows down and hangs in the air,** every drop of it gold | The rain stops in the middle of a sound |
| 5 to 11 | A second shadow, with ears and a brush, steps out beside his. They go side by side over the floor to the open side, and are gone | Nothing |
| 7 to 9 | The drops go out. The lanterns too. The sky is washed clean, and over the hills in the south-east stands a rainbow | Birds |
| 8 to 13 | Foxes, on four feet, small and red, run out of the bushes, all the same way, under the rainbow | A fox |

Then the chest rises in the middle. Nothing is explained.

## 8. The thing to find
Stone foxes sit by the road, each with its long shadow. **One of them throws the shadow of a man.** Touch it: a blue flame lights between its paws, and there is something for you. Whoever has seen it knows what to look for later. Nobody mentions it.
- Arrangement 0: (-17, 0, 13), west of the brook. Arrangement 1: (-13, 0, 14.6).

## 9. The gate stone
Five blocks tall: dark spruce and mossy cobbles, with straw. Rain drips from its ring.

## 10. Numbers
- Blocks: under the limit of 60,000. Carved boxes: under 24,000. Exact numbers in section 13.
- Five minutes for one hunter of the level.
- Never past the Citadel (owner, 2026-12-26): the base holds the Lord and the creatures to rank E's ceiling (8,400 health for one hunter). Nothing here heals or grows stronger later. The chest and the hidden thing come from `GateSpoils` only.

## 11. How it is told without words
Every shadow in the wood is a fox's but two: a stone one by the road and the Groom's. A man has married into the foxes, and put on their face to do it.

## 12. Choices made by Claude, for the owner to change
1. The shadow is the only sign. The three are alike in everything else.
2. The sun stands to the side, so that shadows lie beside their owners and not behind them.
3. Blue fire in the lanterns, vermilion only for warnings.
4. A fan as a weapon: open it sweeps, shut it thrusts, raised it drives the rain.
5. The Groom's eyes are shut, and he has one great tail, not nine.
6. A wrong guess costs little (0.6) and is announced; a right one wins four seconds.
7. The Rainkeeper's umbrella folds after three blows, so that nobody is ever stuck before it.
8. The Dowry is one creature of two foxes and a chest.
9. The bride is never seen, only her shadow.
10. The rain stops by hanging in the air.
11. Creatures: Linkboy, Rainkeeper, Dowry, and their names.
12. No new sound files: the game's own, at other pitches.

## 13. What was built, and where it differs
Built 2026-12-26 on `claude/gate-e8`: `GateE8` (the gate, groups, ending), `GateE8Place` (blocks), `GateE8Shapes` (carved), `GateE8Guest` (Linkboy, Rainkeeper, Dowry), `GateE8Groom` (the Lord), `GateE8Double` (the two who are not him), `client/GateE8Art`, `client/GateE8Moves`, `assets/gatee8`.

**As planned:** both arrangements, 8 creatures, all moves, the umbrella that folds, the chest that stands open, Three Grooms, the red gate's Second Cup, hunt and hold, the ending with the two shadows and the rain that hangs, the stone fox with a man's shadow, the gate stone.

**Different from the plan:**
- The wedding tree is half in cherry blossom: azalea flowers alone looked green from the floor.
- The dancing floor is laid like a board, pale stone and pale sand, so that shadows and steps can be read on it.
- The three Grooms hold the fan wide open beside the hat, not before the face: from in front it looked better, and nobody needs the face to choose.
- The Skipping Fire measures its three hops by how far the hunter is (4.5 to 8 blocks in all).
- The Dowry's three flames fall where hunters stand; they do not hop.
- For the first three times a line says that there are three of him and to look at the ground, and that he is caught.
- In the ending the blind goes up at 4 s, the rain hangs at 5 s, the two leave at 5 s, the sky clears from 7 s, the foxes run from 8 s. At the end drops go out a twelfth at a time.
- The far trees in front of the sun are low, so that it looks in on the floor.
- There is no edge to fall from: an unseen wall runs round the place.

**Numbers:** 31,684 and 31,624 blocks of 60,000. 7,838 carved boxes of 24,000. The Groom: damage 1.5, speed 0.25, health at the Lord's measure for rank E (the base holds its ceiling). The Gust runs 9 blocks at 0.6 a tick. The ending lasts 260 ticks.

**Checked without a game:** it compiles; both arrangements walked from the entry to the heart, the chest and every creature, also by a body of the size of the Dowry and of the Groom; stances, things and views of both arrangements, the Second Cup, the hanging rain and the clear sky with its rainbow were drawn and looked at (`docs/shots/gates/e8/`). The preview tool cannot colour grass and spruce; for the pictures their green was put in by hand. Not checked: creatures laid for two to four hunters.

**Only a game can show:** whether three Grooms can be told apart in time by their shadows, also where rain and fire are in the way (they have never been seen together in one picture); whether four seconds is right; whether the Rainkeeper's shield is a nuisance or a pleasure; whether the Gust leaves time to step aside; whether the rain costs frames; the shadows' walk in the ending; the sounds; the pace of five minutes.
