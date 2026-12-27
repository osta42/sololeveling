# Gate e7: The Blank Page
Rank E. Lord: The Blot. 63 x 73 x 53 blocks. Planned and built 2026-12-26 (section 13). Look: `docs/shots/gates/worlds/e7-blank-page.png` (drawn by `tools/GateConceptE7.java`). Drawing: `e7-blank-page.svg` / `.png`. Place, Lord, twist of the fight and ending come from `README.md`. Everything else is Claude's default, for the owner to change (section 12).

**How to read the numbers.** Places are (x, y, z) from the middle: x grows east, z grows south, y 0 is where hunters' feet are at the entrance. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level. "Share" is what a blow is given as `power(share)`.

## 1. In one breath
A picture somebody began and never finished. Hunters stand on white paper, in a meadow drawn with a pen: a cottage with a curl of smoke, trees like scribbles, a river of three wavy lines, a castle of which only the left half is done. The bottle has fallen over. What ran out of it stood up, took the pen, and has gone over the picture ever since, so that nobody can finish it.

**One rule, seen at a glance: wet ink is black and shines; dry ink is a finished drawing, white with thin lines.** What is wet can be cut. What is dry cannot. Ink dries in seconds, on walls and on beasts, and it is made wet again in a pool.

## 2. The place
- **The empty corner** (0, 0, 25). Hunters come in where the page is still blank. From here the drawing grows denser with every step north, up to the castle.
- **The meadow** (y 0). A path of two lines, tufts, pebbles, a cottage with a fence, a well, scribbled trees.
- **The river.** It is only drawn, and hunters may walk over it. There is a bridge all the same.
- **The rise** (y 0 to 2, by half steps). Every edge of the ground has its own ink line, so that white on white can be read.
- **The Blot's ground** (middle 0, 2, -15, radius 11.5). Flat and open, with a black pool in its middle. Heart, Lord and chest.
- **The bottle** (18, 2, -20), on its side, as thick as a house is high. A black tongue runs from its neck to the pool.
- **The castle** (north of z -32). Tower, turret, gate: finished, with bricks, slates and shading. Then the wall goes down in steps, and the right half is only thin guide lines in the air.
- **Round about:** three rows of drawn hills, clouds in three strokes, birds, a sun as a child draws it.

**Real blocks:** ground, steps, bridge, cottage, trees, well, fence posts, bottle, castle, pools, in smooth quartz, quartz bricks, bone, snow, calcite and black concrete. **Carved:** every pen line on them (edges, bricks, slates, hatching, tufts, scribble, guide lines), the bottle's round shell over its blocks, hills, sky drawings, all figures.

**Hand-drawn, not unfinished:** no line is ruled. Each wavers, swells and runs a little past its corner. Shaded sides are hatched. Nothing is left as a bare white cube.

**Light.** Even and bright, like paper by a window. No other colour, with one exception: **warnings are red (0xE02424), like a teacher's pencil.** Red is nowhere else.

**Sound.** Scratching nibs, paper, drops, wet slaps. No music, no wind.

## 3. The two arrangements
| | 0: The Straight Path | 1: The Long Way Round |
|---|---|---|
| Path | Straight on, bridge at x 0 | Bends west, bridge at x -11, back to the middle |
| River | Near the rise (z 6) | Further south (z 9) |
| Cottage and fence | West | East |
| Well | East of the path | West of the path |
| Trees | Five, most of them east | Five, most of them west |
| Pools (besides the great one) | (8, 14), (-13, -7), (13, -9) | (3, 18), (-13, -9), (12, -7) |

Room, entry, heart, chest, bottle and castle are the same in both.

## 4. Wet and dry: the whole fight
| | Wet | Dry |
|---|---|---|
| Looks like | Solid black, thick, white shine, drops running down | White, with thin dark outlines and hatching: a finished drawing |
| Sounds when struck | A wet slap, black splash | A hard tick, a scratch of white dust |
| A blow | Counts in full | Does nothing |
| Lasts | Beasts 14 s, walls 5 s | Beasts until they drink, walls 22 s |

**How a dry beast is made wet again**
1. **It drinks.** After six seconds dry it breaks off and goes to the nearest pool. It stands in it for over a second with its head down, and comes out black.
2. **Lead it through a pool.** Its own charge or leap across one is enough.
3. **Parry it.** A parried blow smudges a dry beast: wet for four seconds.

So nothing is ever out of reach for long, and a hunter who stands by the pool always has work. Pools do nothing to hunters.

## 5. The creatures (8 for one hunter: three groups)
Asleep, each is a flat drawing on the ground. Woken, it peels itself off the page.

| | Scrawl | Crosshatch | Nib |
|---|---|---|---|
| How many | 4 | 2 | 2 |
| Look | A lean hound made of one hurried line | A broad boar, drawn slowly, with hatching for hide and two pen strokes for tusks | A wading bird on stilts whose beak is the nib of a pen |
| Job | Flanks and leaps | Charges | Keeps away and shoots |
| Health, damage, speed | 0.8, 0.8, 0.31 | 1.6, 1.1, 0.23 | 0.7, 0.8, 0.29 |
| Begins | Wet | **Dry** | Wet |

**Scrawl.** *Pounce*: crouches 13 ticks, leaps 5 to 6 blocks; 0.9. *Snap*: 10 ticks, two bites, 0.5 each. Both can be parried.

**Crosshatch.** *Charge*: paws the page 20 ticks behind a red line on the ground, then runs 11 blocks straight on; 1.3, can be parried. Across a pool it comes out wet. *Hook*: 14 ticks, close, 0.9, can be parried.

**Nib.** *Flick*: draws back its neck 16 ticks, three drops of ink one after another on red rings; 0.6, cannot be parried. **Each flick is ink spent: after three it is dry**, and must drink. *Jab*: 11 ticks, close, 0.7, can be parried.

Never more than six awake for one hunter, never more than two attacking together.

## 6. The Blot
Four blocks tall with its bent tip: a single drop of ink that stood up. No legs, only the splash it stands in. Two thin arms of runs and drips. Its face is two holes and a crooked line where the paper shows through. On its skin, scratched white, are the things it has gone over: a house, a fish, a flower. It holds a dip pen longer than itself. Black on white: known from any distance.

It is always wet. One phase (a red gate: two). Health 10.

| Move | Warning | What it does |
|---|---|---|
| **Long Stroke** | 18 ticks, pen drawn back, a drop falls from the nib | A broad cut that leaves its line in the air for a moment. Reach 4.6, 150 degrees, 1.0. Can be parried |
| **Full Stop** | 20 ticks, pen lifted high, a red ring | Stabs the nib into the page ahead of it. Radius 1.9, 1.3, cannot be parried |
| **Spatter** | 18 ticks, shakes itself | Five drops on red rings, two of them on hunters. 0.7 |
| **It draws a line** | 26 ticks, pen on the ground | A wall of five to seven pieces rises between it and the hunter, or behind the hunter. **Wet for 5 s, then dry for 22 s.** Two blows on a wet line and it all falls. While the Blot wipes its pen behind it (3 s) it does nothing: cut through and strike |
| **It draws a beast** | 40 ticks | One Scrawl, wet, at most one at a time (two in a red gate). No XP |
| **The Spill** | 34 ticks: it swells, a red ring at the edge of its ground | It tips itself out. A black wave runs outward over the floor to the edge of its ground. 1.2, cannot be parried. **Behind a dry wall you are safe. A wet wall is washed away.** Or jump it |

**After the Spill it is empty:** only its outline is left standing, white, with its face in it. For 4 seconds every blow counts half again as much. Then the ink creeps back into it.

So each line it draws is a question: cut it now and get at it, or let it dry and have something to stand behind? It spills only while a dry wall stands, or after half a minute without one.

At most three lines stand; the oldest flakes away. If one is in the Blot's own way it drinks it back up.

**Red gate, second phase: Overleaf.** The black climbs into the sky, and the stars in it are scratched white. Lines dry in 3 seconds, it draws two at once, and there may be two beasts.

## 7. Clears and twists
- **Purge** (all that rank E rolls): the three groups, then the Lord comes up out of the pool.
- **Hunt** and **hold** are not rolled at rank E, but work when a trial asks for them.
- **Red gate:** two phases, as above. No other twist is rolled at rank E.

## 8. The ending (15 seconds)
| Second | What is seen | What is heard |
|---|---|---|
| 0 to 4 | It runs together, smaller and smaller, down to one full stop. The pen falls beside it. All its lines flake away | Drops, then none |
| 1 to 9 | **Colour runs in from the edges.** First the sky at the horizon, then hills, then ring by ring over the ground: grass, flowers, a red roof, green trees, blue water in the river, which now flows under its bridge. The pen lines stay: it is a painted drawing | A wet brush, the whole time. Then water |
| 5 to 7 | It reaches the castle, and **the missing half is there** | One page turned |
| 4 to 6 | The sun turns yellow and moves over, to stand between the two towers: the second is going up where it was drawn | |
| 9 | It reaches the middle. Where the full stop was, there are flowers | A bird |
| 9 to 15 | A summer day | |

Then the chest rises in the middle. No block changes where a hunter stands so that it could hold them fast.

## 9. The thing to find
In the empty corner, south-east (21, 0, 24.5), somebody has drawn a child in five lines: a stick figure with its arm up and nothing in its hand. Touch it: it is given a balloon, **light blue, the only colour in this world before the end**. There is something for you at its feet. At the end it waves. Nobody mentions it.

## 10. The gate stone
Five blocks tall: smooth quartz and white concrete with black concrete. Ink drips from it.

## 11. Numbers
- Blocks: under the limit of 60,000. Carved boxes: under 24,000. Exact numbers in section 13.
- Five minutes for one hunter of the level.
- Never past the Citadel (owner, 2026-12-26): the base holds the Lord and the creatures to rank E's ceiling (8,400 health for one hunter). Nothing here heals or grows stronger later. The chest and the hidden thing come from `GateSpoils` only.

## 12. Choices made by Claude, for the owner to change
1. Wet is solid black, dry is white with lines. The two could not be further apart.
2. Beasts drink from pools, so that "cannot be cut" never means "wait".
3. A parry makes a dry beast wet for a moment.
4. Dry walls are cover from the Spill, so a wall is not only a nuisance.
5. Red only for warnings.
6. The river is a drawing until the end, and water after it.
7. The castle is finished by the ending, not by the hunters.
8. The Blot shrinks to a full stop. It is not evil, it is a mistake nobody wiped up.
9. Creatures: Scrawl, Crosshatch, Nib, and their names.
10. The child with the balloon as the hidden thing.
11. No new sound files: the game's own, at other pitches.

## 13. What was built, and where it differs
Built 2026-12-26 on `claude/gate-e7`: `GateE7` (the gate, groups, ending), `GateE7Place` (blocks, on paper and in colour), `GateE7Shapes` (carved), `GateE7Ink` (lines, wet and dry, pools, the colour running in), `GateE7Beast` (three creatures), `GateE7Blot` (the Lord), `client/GateE7Art`, `client/GateE7Moves`, `assets/gatee7`.

**As planned:** both arrangements, 8 creatures, all moves, walls that dry and flake, drinking at the pools, the red gate's Overleaf, hunt and hold, the ending with the castle's missing half, the child with the balloon, the gate stone.

**Different from the plan:**
- The hills lean back like real slopes, and the painted sun is made of slats turned upward. The game shades whatever stands upright, and upright white came out grey.
- The bottle is round: a carved white shell over the blocks. When colour comes the shell goes, and blue glass is left inside the pen lines.
- The Blot says its line about drawing only for its first two lines.
- When the Blot dies, the black of it shrinks to the full stop, not its empty outline.
- Sides of white blocks are still a shade darker than their tops. That is the game's own shading; the pen lines carry the edges.

**Numbers:** 21,355 and 21,373 blocks of 60,000. 17,383 carved boxes of 24,000. The Blot: damage 1.5, speed 0.24, health at the Lord's measure for rank E (the base holds its ceiling). The Spill runs 11 blocks at half a block a tick and leaves it empty for 4 seconds. The ending lasts 300 ticks.

**Checked without a game:** it compiles; both arrangements walked from the entry to the heart, the chest and every creature, also by a body of the size of the Crosshatch and of the Blot; stances, things and views of both arrangements, night and the coloured ending were drawn and looked at (`docs/shots/gates/e7/`). The preview tool cannot colour grass and leaves; for the pictures of the ending their green was put in by hand. Those pictures are from just before the hills were made a little higher, and catch the sun half way on its move. Not checked: creatures laid for two to four hunters.

**Only a game can show:** colour running in while one stands in it, and whether changing so many blocks stutters; whether the Spill leaves time to get behind a dry wall; whether five seconds is the right time for a wet line; how often the beasts really go and drink; whether drawn walls ever shut a hunter in; the sounds; the pace of five minutes.
