# Gate e5: The Puppet Cart
Rank E. Lord: Mother Strings. 62 x 64 x 44 blocks. Planned 2026-12-26. Look: `docs/shots/gates/worlds/e5-puppet-cart.png` (drawn by `tools/GateConceptE5.java`). Drawing: `e5-puppet-cart.svg` / `.png`. Place, Lord, twist of the fight and ending come from `README.md`. Everything else is Claude's default, for the owner to change (section 12).

**How to read the numbers.** Places are (x, y, z) from the middle: x grows east, z grows south, y 0 is where hunters' feet are at the entrance. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level. "Share" is what a blow is given as `power(share)`.

## 1. In one breath
A hollow in a night meadow. A teal and cream wagon has been let down into a stage. Everything here hangs from one great wooden cross in the sky: the moon, the stars, the trees, the audience, and the old woman who works them all. The show was over long ago. She would not let go of the strings.

**One rule, learned on the first bench and used to the end: cut a string, and what hangs from it drops.**

## 2. The place
- **The rim** (z 19 to 30, y 0). Hunters arrive on the lip of the hollow and see all of it at once: benches below, the shut curtain, the cross and the paper moon over it.
- **The way down** (z 11 to 18). Duckboards of spruce slabs, half a block at a time to y -2. No jump.
- **The benches** (z 3 to 12, y -2). Where the players sit. The one area before the Lord.
- **The ring** (middle 0, -2, -7, radius 11). Trodden earth, open and flat. Three chalk circles on the ground, each under something heavy.
- **The cart** (z -18 to -29). Stage, arch, curtain, round striped roof, two painted wings. Built of blocks. A path leads round behind it.
- **The wood.** Real spruces close the hollow. Before them stand four trees of painted board, each on its own string. An unseen wall runs through the wood.

**Real blocks:** meadow, path, boards, benches, wood, the whole cart with its roof, stage, steps, chimney and lamps. **Carved:** curtain, pelmet, wheels, arch, painted cloth, signs, cross, strings, moon, stars, clouds, board trees, the three weights, all figures.

**Light.** One accent: the warm gold of the strings and the footlights (0xFFC860). The night is blue and the ground stays readable. **Warnings are coral (0xFF3D5E)**, which nothing else in the gate is.

**Sound.** A small music box in the cart plays a slow waltz, eight bars, over and over. It stops when the Lord falls, one note short of the end.

## 3. The two arrangements
| | 0: The Full House | 1: The Washing Line |
|---|---|---|
| Way down | Straight, x 0 | Bends west, x -9, and comes in from the side |
| The players | Sit on four benches, backs to the hunter. One after another, heads turn right round | Hang in a row from two lines between poles, like washing. They drop to their feet |
| Weights over the ring | Sandbag (-6, -3), whale (6, -7), lamp (-4, -13) | Whale (-6, -5), lamp (6, -3), sandbag (4, -13) |
| Beside the way | A supper table for nobody, east | A small covered prop wagon, east |

Room, entry, heart and chest are the same in both.

## 4. Strings: the whole game
There are four sorts. All are gold, glowing and at least a tenth of a block thick; all can be cut by a sword or by a shot.

| String | How to cut it | What drops |
|---|---|---|
| **A player's** (two) | Strike above its head: look up at the string, or shoot it. Never blocked by a shield | First: it falls to one knee for 1.5 s and loses its best trick for good. Second: it collapses, dead |
| **A weight's** (three in the ring) | Strike the line at its peg on the edge of the ring | A sandbag, a lamp or a painted wooden whale, 8 blocks up, falls in 0.6 s on its chalk circle. A player under it dies. The Lord under it is pinned for 4 s, loses 8% of her health and takes 35% more. It is drawn up again after 16 s |
| **A taut cord** (her Cradle) | Strike the bright bead in its middle | The cord whips back and she stumbles for 2.5 s |
| **Her own** (four) | Strike above her head. Easiest in an opening: she sinks almost a block | One arm drops, she gets slower and her Cradle has a cord fewer. All four: she falls in a heap for 5 s and takes half again as much. Then she threads herself anew |

- **How the game tells a string from a body.** The creature's box is as tall as its strings. For a shot, the height of the hit counts. For a blow, the line of sight counts: where it passes the creature's middle. Over the head is string, below is body.
- A cut string is counted once in half a second, so one swing is one string.
- Nothing needs a string to be cut. A hunter who only hits bodies wins too, more slowly.
- When the Lord stands on a chalk circle, the line that belongs to it glows brighter and hums. That is the hint.

## 5. The creatures (8 for one hunter)
| | The Caper | The Drum Major |
|---|---|---|
| How many | 5 | 3 |
| Look | Motley of plum and ochre, long nose, two-horned cap with bells | Toy soldier in teal, tall red shako, a drum on his arm for a shield, a sabre |
| Job | Leap (`docs/jobs/leap.md`) | Guard (`docs/jobs/guard.md`) |
| Health, damage, speed | 0.8, 0.8, 0.29 | 1.5, 1.0, 0.23 |
| Size | 2.2 tall, strings to 3.9 | 3.0 tall, strings to 4.7 |

**The Caper** circles at 5 blocks and comes in from the side, never two at a time.
- *Swing*: warned 20 ticks. His strings haul him up, a coral ring marks where he will land, he comes down on it. 1.2, cannot be parried. Lost with the first string.
- *Slapstick*: warned 12 ticks. Two quick slaps, 0.5 each, can be parried. Then he skips back.

**The Drum Major** walks straight at the hunter behind his drum. From ahead only a quarter of a blow on his body counts. His strings stand free above it: this is the lesson of the gate.
- *Sabre*: warned 16 ticks. A broad cut from the right, 1.0, can be parried.
- *Drum roll*: three beats, 26 ticks. A ring of 3 blocks round him, 0.8, cannot be parried. Capers who hear it swing at once.
- With his first string the drum arm falls and he guards no more.

They wake as the hunter comes down the way: four first, then one more whenever fewer than three are up. Never more than six for one hunter.

## 6. Mother Strings
Four blocks tall. Three skirts of patches with lace hems, small boots that do not reach the ground, a shawl, reels of thread at her belt. A birchwood face with a jaw on a hinge, round spectacles, a great bun of grey yarn with two pins. **Four arms**: the upper two work crosses of their own, the lower two hold a darning needle as long as a man and an open hand. Four thick strings run from her into the sky. Known from afar by the two crosses held wide.

One phase (a red gate: two). Health 10. When the benches are empty the curtain opens on a painted hill. When a hunter steps into the ring she is let down into it from the sky, over 50 ticks.

She floats and drifts round the hunter at 4 to 8 blocks and never leaves the ring.

| Attack | Warning | What it does | Parry | Opening after |
|---|---|---|---|---|
| **Needle** (near) | 20 ticks: draws it back over her shoulder, a rising scrape | One wide sweep, 4.2 blocks, 130 degrees, 1.1. BLEED | Yes. A parry leaves the needle in the ground: opening twice as long | She sinks and strains for 30 ticks |
| **Cat's Cradle** (any) | 24 ticks: both crosses go up, coral threads lie across the ring | Four cords snap taut at knee height, 0.9 on whoever stands on one. They stay for 7 s and sting when touched | No | 20 ticks |
| **Up You Go** (far) | 22 ticks: a coral noose is let down on one hunter and follows for the first 10 | Whoever is still in it (1.4 blocks) becomes a puppet: held high before her for 40 ticks, then thrown, 0.9 | No. **Strike the string over the caught hunter and they are free**: a friend can, and so can the caught one, by looking up. | 24 ticks |

- **Better with a party:** Up You Go, since friends cut the caught one down at once.
- Every attack takes a cord away when one of her strings is cut: four strings, four cords; none, no Cradle.
- Room to breathe: 26 ticks between attacks, 16 in a red gate's second phase.

**Red gate, phase 2: The Encore.** The lamps turn low, the moon's smile turns over.
- *Encore*: once in 20 s, two Capers are let down from the sky (they pay no XP, two at most).
- *Pendulum*: warned 24 ticks by a coral lane. She lets herself be swung right across the ring, 1.3, cannot be parried. She ends hanging low: 40 ticks of opening.

**Other sounds and signs.** Every attack has its own wooden clatter and its own stance. The kick at a hunter behind her is the base's.

## 7. Clears and twists
Rank E rolls only the purge, and no twist. So: benches, curtain, Lord. The code also answers a hunt and a hold (waves come down on strings), only so that the trial client can run all its parts.

## 8. The ending (13 seconds)
| Second | What is seen | What is heard |
|---|---|---|
| 0 | Every cord goes slack. She sinks to her knees, folds four hands and lets her head fall | The music box stops, one note short |
| 1 to 4 | The weights are let down gently. The great cross tilts, sinks and is gone behind the wood. Moon, stars and clouds follow it down | Rope through a pulley |
| 4 to 7 | **The curtain closes**, from both sides. Behind the paper sky there is a real one, full of stars | Cloth |
| 7 to 9 | From the empty benches: a few wooden hands, clapping | Wood on wood, then fewer |
| 8 to 12 | The lamps go out, one after another, the arch last. A grey light comes up in the east | A small click for each |
| 12.5 | The last note | One note of the music box |

Then the chest rises in the middle of the ring.

## 9. The thing to find
Behind the cart, on the back step, a small puppet sits alone. It has no strings. A pair of scissors lies in its lap. Touch it: it looks up, waves, and there is something for you beside it. Nobody mentions it.

## 10. The gate stone
Five blocks tall: teal and birch planks, stripped spruce. Golden sparks drift out of it.

## 11. Numbers
- Blocks: about 35,000 (limit 60,000). Carved boxes: 3,191 (limit 24,000). Things standing about: 9; players: 8.
- Awake at once: 6 for one hunter.
- Five minutes for one hunter of the level.
- Never past the Citadel (owner, 2026-12-26): the base holds the Lord, the players and the Encore's Capers to rank E's ceiling (8,400 health for one hunter). Nothing here heals or grows stronger later. The chest and the hidden thing come from `GateSpoils` only.
- `fallBelow` -8: there is nowhere to fall.

## 12. Choices made by Claude, for the owner to change
1. Everything hangs from one great cross, the moon and stars too. The sky before the end is scenery.
2. The curtain starts shut, opens for the Lord and closes at the end.
3. Teal, cream, plum and gold. Coral is only for warnings.
4. A string is a place on a creature, above its head, and not a creature of its own.
5. Two strings kill a player; the first takes its best trick.
6. Three weights over chalk circles, drawn up again after 16 s, so the fight never runs out of them.
7. The Lord's strings can all be cut, and she threads herself again.
8. A caught hunter can cut themself free.
9. The names Caper and Drum Major.
10. The puppet that cut its own strings, as the hidden thing.
11. No new sound files: the game's own, at other pitches.

## 13. What was built (2026-12-26), and where it differs
All of sections 2 to 10 is built: `GateE5*.java`, `client/GateE5Art.java`, `client/GateE5Moves.java`, `assets/gatee5/`. Not played by anyone yet.

**Pictures from the preview tool, not the game:** `docs/shots/gates/e5/`.

Differences from the plan above:
- The paper moon hangs four blocks higher, so the cart's roof does not hide it from the ring.
- At the end the stars are drawn back over the wood before they sink. Otherwise they came down in front of the closing curtain.
- Branches are cut away over the entrance, where the lift comes down.
- The caught hunter frees themself by striking a leash that hangs over them. It is a thing of its own, since a held hunter cannot strike the Lord's string over their own head.
- Which of the Lord's strings goes first depends on the side she is struck from: her hands first, then her back.
- The strings glow gold, as planned. How bright that is in the dark only the game shows: the preview draws glow as plain colour.

**Checked without a game:** both arrangements pass the project's `FloorCheck`. Entry to heart, chest and all 8 players can be walked without a jump. The Lord and her players fit wherever they must go. The small puppet behind the cart can be reached round both sides. Every pose, state and view was drawn and looked at. In the picture of the ending the players and weights still stand there: the preview changes only the hall.

**For the first game to show:** how easily a string is hit with a sword and with a bow; whether 16 s is right for the weights; whether the noose moves smoothly; how loud the music box is; the length of the fight.
