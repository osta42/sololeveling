# Gate e6: Kite Hill
Rank E. Lord: The Kitemaker. 63 x 65 x 53 blocks. Planned 2026-12-26. Look: `docs/shots/gates/worlds/e6-kite-hill.png` (drawn by `tools/GateConceptE6.java`). Drawing: `e6-kite-hill.svg` / `.png`. Place, Lord, twist of the fight and ending come from `README.md`. Everything else is Claude's default, for the owner to change (section 12).

**How to read the numbers.** Places are (x, y, z) from the middle: x grows east, z grows south, y 0 is where hunters' feet are at the entrance. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level. "Share" is what a blow is given as `power(share)`.

## 1. In one breath
A round green hill in full daylight, under the biggest sky in any gate. Hundreds of kites stand on the gale over it. On the top are standing stones and a windmill whose sails are sewn from old kites. The one who made them all wears the largest on his back. He will not let the wind drop, because then they would all come down.

**One rule, seen in the first minute and used to the end: be upwind.** A gust carries off whoever stands with nothing between them and it. Every fighter here is strong with the wind behind them and helpless with it in their face. So are you.

## 2. The place
- **The foot** (0, 0, 24). Hunters arrive at the south foot and look up the whole hill. The wind does not reach this corner.
- **The slope** (y 0 to 6, half a block at a time). Turf, flowers, long silver grass and a beaten path. No jump anywhere.
- **The top** (middle 0, 6, -6, radius 12). Flat and open. The heart, the Lord and the chest.
- **The standing stones**, six. Two wide, three to four tall, tied with ribbons. Each breaks the wind: behind it is a still place, about 3 wide and 7 long, where the grass stands up.
- **The mill** (0, 6, -21). Fieldstone foot, white walls, timber gallery, round shingled cap. **Its cap turns until the sails face the coming gust.** It is the largest weather vane there is. Behind it: racks of half-made kites, a workbench, barrels, hay.
- **The bent tree.** One old thorn, grown crooked by the wind.
- **Round about:** the hill goes on down into a wide country of fields, hedges and far blue hills. An unseen wall runs where the slope steepens, so nobody can go over.

**Real blocks:** hill, path, flowers, stones, mill, gallery, tree, yard. **Carved:** kites and their lines, long grass, ribbons, mill cap and sails, racks, the country below, streaks of wind, all figures.

**Light.** Noon. Blue sky, white clouds that race with the wind. Red, yellow, blue, white, turquoise and orange. **Warnings are violet (0x9A2BFF)**, which nothing else in the gate is.

**Sound.** Wind, always, louder in a gust. Cloth. Mill timbers. A lark at the very end.

## 3. The two arrangements
| | 0: The Straight Way | 1: The Winding Way |
|---|---|---|
| Path | Straight up the south side | Climbs round the west side and comes in from the left |
| Stones on the top | Four in a square | Three: before the mill, west, south-east |
| Stones on the slope | Two, one on each side of the path | Three, beside the winding path and east |
| The bent tree | East slope | South-west slope |

Room, entry, heart, chest and mill are the same in both.

## 4. The wind: the whole fight
There is always a breeze. Every 8 to 11 seconds (6 to 8 against the Lord) a **gust** runs over the hill, from one of eight sides.

| Time | What everyone sees and hears |
|---|---|
| 0 s | A deep breath in. The mill cap swings round into the coming wind and the sails speed up. Every kite in the sky swings over to point the way it will blow. Clouds run |
| 1.3 s | **The front.** A line of flattened silver grass starts at the windward edge and runs over the hill, 1.5 blocks a tick. White streaks run in it |
| 2.5 s | The front reaches the middle. From where it has passed, the wind pushes |
| 2.2 s longer | It blows. Then the grass gets up again, windward side first |

- **The push.** It begins exactly where the grass lies down, comes up over 8 ticks and dies away over 14. In the open it carries one who stands still about 6 blocks; one who runs against it still gains ground. Crouched it is less than half. Behind a stone or the mill it is nothing. In the air it carries further: a jump with the wind is a long one.
- **It is smooth** because each hunter's own game moves them: the server only says "a gust, from there, since then", and both sides work out the same sum (`GateE6Wind`). No jerks, no lag.
- **It can kill nobody.** It fades out towards the unseen wall and never blows at the entrance. There is nothing to fall from: the hill is all slope. A fall below the ground costs no health and sets the hunter back on the hill.
- **Creatures are pushed by the same sum**, each as its weight says.
- **Wind at your back:** while it blows, a blow struck from upwind of its target counts 1.35. A white slash shows it.
- The very first gust comes before the first fight, with a line of words, so that it can be learned in peace.

## 5. The creatures (9 for one hunter, three groups of 3)
| | Tatter | Sailhare | Thistleback |
|---|---|---|---|
| How many | 5 | 2 | 2 |
| Look | A kite that came down in the grass and got up again: a patched diamond with a stitched face, two flapping arms, ribbons for legs | A hare as tall as a man's chest, with ears like two sails | A badger-broad beast with a coat of purple thistles and dandelion clocks |
| Health, damage, speed | 0.7, 0.8, 0.31 | 0.9, 0.9, 0.30 | 1.6, 1.0, 0.20 |
| The wind moves it | 1.5 times as far as a hunter | As far | A quarter as far |

**Tatter.** Asleep it is a kite lying in the grass.
- *Swoop*: rears up 14 ticks, then darts 6 blocks straight ahead. 0.8, can be parried.
- *Flap*: 10 ticks, close, 0.5, can be parried.
- **In a gust:** upwind of its hunter it swoops at once, and twice as far. Downwind it can do nothing but hang on. **Blown against a stone it crumples**: 3 s on the ground and 1.5 times the damage.

**Sailhare.** Asleep it lies flat, ears along its back.
- *Bound*: spreads its ears 22 ticks, a violet ring shows where it lands (radius 1.6). 1.1, cannot be parried. With the wind it bounds twice as far.
- *Kick*: turns its back, 12 ticks, 0.8 and throws a hunter 4 blocks. Can be parried.

**Thistleback.** Asleep it is a thistle bush. The wind hardly moves it: it is what to hide behind, if it were not so cross.
- *Butt*: 16 ticks, 1.0, can be parried.
- *Shake*: 26 ticks. Down flies off it and comes to ground as three violet rings: round it in still air, **in a row downwind of it in a gust**. 0.8, cannot be parried.

Each group wakes when a hunter comes near its place on the way up. Never more than six awake for one hunter.

## 6. The Kitemaker
Three and three quarter blocks tall to the hat, thin as a heron. Striped wrappings on his shins, a blue coat whose long tails are sewn from kites, red lapels, brass buttons, reels and scissors at his belt. A brown face, round goggles, a white moustache that streams downwind. A flat straw hat. In his hand a bamboo spar with a knife for a tip. **On his back the great kite**: red and gold with a sun on it, five blocks across. All his cloth streams the way the wind really blows.

One phase (a red gate: two). Health 10. When the hill is quiet he steps off the top of the mill and comes down on his kite.

| Move | Warning | What it does |
|---|---|---|
| **Long Cut** | 18 ticks, spar drawn far back | A broad cut, reach 4.6, 160 degrees. 1.0. Can be parried |
| **Prick** | 16 ticks, spar levelled | One step and a thrust, reach 5.6, narrow. 1.1. Can be parried |
| **Paper Flight** | 20 ticks, he throws a sheaf up | Five folded darts come down one after another on violet rings (radius 1.3): two where hunters stand, three between. 0.7 |
| **He opens the kite** | Every gust: from its first sign until the front reaches him | He plants his feet, spreads the great kite and turns slowly to the nearest hunter. Then the wind comes, and **where you stand decides** |

**When the front reaches him:**
- *You are upwind, he faces into it:* the great kite fills from the front, turns inside out and carries him off his feet, 7 blocks, on to his back. He lies there **4.5 seconds** and every blow counts half again as much.
- *You are downwind, he has it behind him:* it lifts him. He sails over the hill and comes down on a violet ring (radius 2.4) at the nearest hunter downwind. 1.3, cannot be parried.
- *He is behind a stone:* the kite hangs slack and he loses his turn.

So each gust is a question asked two and a half seconds ahead: which way are the kites pointing, and can you get round him in time?

**Red gate, second phase: The Gale.** The sky goes gold and stormy. Every gust is followed by a second from another side one second later, and he opens the kite for each. Two Tatters cut loose from the sky join him, at most two at a time.

## 7. Clears and twists
- **Purge** (all that rank E rolls): the three groups, then the Lord.
- **Hunt** and **hold** are not rolled at rank E, but work when a trial asks for them: a hunt starts with him; in a hold Tatters and others come down out of the sky round the top.
- **Red gate:** two phases, as above.
- No other twist is rolled at rank E.

## 8. The ending (13 seconds)
| Second | What is seen | What is heard |
|---|---|---|
| 0 | He sits down on the grass and lets go of his spar. **The wind drops.** Every blade of grass stands up | The wind stops, in the middle of a breath |
| 1 to 2 | The mill sails turn slower and stop. The clouds stand still | Timber creaks, then does not |
| 1.5 to 10 | **Every kite comes down.** All of them, hundreds, rocking like leaves, on the hill and on the fields. The slope is covered in colour | Cloth on grass, everywhere, softly |
| 10 | Nothing moves | Silence |
| 11 | | One lark |
| 12.5 | If a hunter freed the plain white kite, it comes down last, at the heart | |

Then the chest rises in the middle of the top.

## 9. The thing to find
In the bent tree hangs a small plain white kite, with a face drawn on it by a child. It has never flown. Touch it: it shakes itself free, climbs over the hill, and flies there until the end. There is something for you where it hung. Nobody mentions it.

## 10. The gate stone
Five blocks tall: white wall, spruce and red, yellow and blue wool. Now and then a small puff of wind comes out of it.

## 11. Numbers
- Blocks: under the limit of 60,000. Carved boxes: under 24,000. Exact numbers in section 13.
- Kites: 34 on lines, and 16 flocks of 12 behind them: 226.
- Five minutes for one hunter of the level.
- Never past the Citadel (owner, 2026-12-26): the base holds the Lord and the creatures to rank E's ceiling (8,400 health for one hunter). Nothing here heals or grows stronger later. The chest and the hidden thing come from `GateSpoils` only.

## 12. Choices made by Claude, for the owner to change
1. One rule, "be upwind", for hunters, creatures and the Lord alike.
2. Eight wind directions; 2.5 seconds from the first sign to the middle of the hill.
3. The wind pushes and never hurts.
4. Standing stones as shelter, a windmill as the weather vane.
5. Kite lines are thin and harmless. They cannot be cut and hold nothing up but kites.
6. The Lord's great opening depends on where the hunter stands, not on striking a certain spot.
7. Violet only for warnings, so no kite is violet or pink.
8. Creatures: Tatter, Sailhare, Thistleback, and their names.
9. The Kitemaker is an old man, worn and bright, not a monster. He sits down at the end; he does not burst.
10. The child's kite as the hidden thing.
11. No new sound files: the game's own, at other pitches.

## 13. What was built, and where it differs
Built 2026-12-26 on `claude/gate-e6`: `GateE6` (the gate and the wind's schedule), `GateE6Wind` (the one sum), `GateE6Place` (blocks), `GateE6Shapes` (carved), `GateE6Beast` (three creatures), `GateE6Maker` (the Lord), `client/GateE6Art`, `client/GateE6Moves`, `client/GateE6Gale` (moves the hunter), `assets/gatee6`.

**As planned:** both arrangements, 9 creatures, all moves, eight winds, stones as shelter, red gate's Gale, hunt and hold, the ending, the child's kite, the gate stone.

**Different from the plan:**
- He begins no new cut in the last second before a gust, so that he is nearly always free to open his kite for it.
- Being blown over also costs him 4% of his health, besides the 4.5 seconds on his back.
- Thistle heads are rose, not purple: warnings stay the only violet.
- The Thistleback asleep still shows its face low in the bush. Whoever looks closely is warned.
- Half steps of the slope are mossy cobble slabs under thin carved turf: the game has no slab of grass.

- At the end most of the 34 large kites and three of the flocks come down on the hill; the other flocks lie on the fields round it.

**Numbers:** 22,798 and 22,789 blocks of 60,000. 17,259 carved boxes of 24,000. 226 kites. A gust carries one who stands still in the open about 7 blocks.

**Checked without a game:** both arrangements walked from the entry to the heart, the chest and every creature, also by a body of the size of the Lord and of the Thistleback; the base's own floor check finds no fault; every stance and the views were drawn and looked at (`docs/shots/gates/e6/`). Not checked: creatures laid for two to four hunters (18 for four). They are put down by the same rule as the nine.

**Only a game can show:** how the push feels at different frame rates and with a slow connection; how loud the wind is; how often one hunter really gets round him in time; whether two gusts in a row are too much in a red gate; the pace of five minutes; particles in the front.
