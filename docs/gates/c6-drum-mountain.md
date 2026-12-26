# Gate c6: Drum Mountain

Rank C. Lord: **The Drummer** (new, ours). Picture: `docs/shots/gates/worlds/c6-drum-mountain.png`. Drawing: `c6-drum-mountain.svg` / `.png`. Every choice here is Claude's default, for the owner to change.

A green mountain in steps, out of a sea of mist, an hour before sunrise. On the steps stand drums as big as houses, each under its own roof, red as lacquer. And the summit is no summit: somebody has stretched a skin over it, forty blocks across. The whole mountain is a drum. It is being beaten. Far off in the north stands another mountain with another drum, and a light beside it.

## Story
- Two mountains, two drums. One beats, the other answers. So it was done every year for the dead, so that they would know which way to go: they walk between a call and its answer.
- One year the Drummer beat and heard no answer. He beat again, louder, in case it had been missed. He has not stopped since.
- His ears are bound: the drum took his hearing long ago. **The answer came, that first night. It has come every night.** He beats over it.
- When he is quiet at last, everybody can hear it.

## The rule of the place: the beat
**Everything on this mountain keeps one time.** One beat is 1.8 seconds. It is heard everywhere, and seen: every skin jumps, every lamp swings, whatever is alive nods. It has two halves:

| | What happens then |
|---|---|
| **The beat** (deep) | everything strikes. Every blow of every creature here lands on the beat |
| **The off beat** (a dry click, half a beat later) | everything lifts its stick again. Skins glow **gold** for half a second. **A blow that lands now is an answer**: half as much again, and it rings |

So a hunter who listens knows when to step aside and when to strike.

**Rings.** What strikes the ground sends a ring over it, as a wave runs over a drum's skin: cyan with white marks, half a block high. **Jump it.** Whoever stands on the ground when it passes is hurt and thrown back a little.
- A ring stays on its own step of the mountain. It does not climb and does not fall.
- Cyan is used for nothing else here but warnings and rings. Gold is always good for the hunters.

**The great drums** sound by themselves on every fourth beat while hunters are near, until the Lord comes: a cyan ring over their step. **Strike a great drum on the off beat and you have answered it:** its next ring is gold, runs over the same ground, touches no hunter, and takes a third of the health of every creature it passes. Then that drum is silent for twelve seconds. Struck at the wrong time it only grunts.

## Layout
100 blocks across. x east, z south, the valley at 0. Steps are parts of circles round the summit (0, -28). Hunters arrive in the south (0, 42) and look north up the whole mountain.

| Step | Height | From the summit's middle |
|---|---|---|
| The valley: water fields, stone path, the first lamps | 0 | 50 blocks and more |
| First terrace | 4 | 34 to 50 |
| Second terrace | 9 | 20 to 34 |
| **The skin**, the Drummer's ground | 14 | 20, flat and round |

| | Arrangement 0: Up the West | Arrangement 1: Through the Fields |
|---|---|---|
| First group | first terrace, west (-30, 5) | the valley's fields, east (31, 28) |
| Second group | second terrace, east (23, -15) | first terrace, west (-30, 5) |
| Stairs | (14, valley), (-28, first terrace), (0, second) | (20, valley), (-28, first terrace), (0, second) |
| Great drums | two on the first terrace, two on the second | one more in the valley beside the fields |

Rock closes both ends of every terrace. North of the skin the mountain falls into the mist; an unseen wall stands on its rim there. Falling down a step costs nothing but the way back.

## Blocks and light
Real blocks: ground, terrace walls, stairs, water fields, trees, the great drums' bodies, frames and roofs, the summit's staves and its skin.
- Terraces: grass, moss, stone brick walls old and mossy, creepers. The gate has its own biome (`gate_c6`): **grass like jade, and every oak leaf and creeper red**, as in the last week of autumn.
- Path: flat stones of andesite, tuff and cobble, from the entry to the summit.
- Great drums: barrels of mangrove wood and iron-dark hoops, posts of dark oak, roofs of deepslate tiles, lamps. Skins are carved, so they can jump.
- The skin: pale smooth blocks with the sign in black and red: a ring that does not close.
- Carved on top: mist, far mountains, the far drum, ropes with folded paper, skins, rings, everything alive.
- Light: before dawn. Peach low down, jade above, blue at the top. Amber lamps.

## Creatures
15 for one hunter, never more than six awake. All of them move and strike in time. No more than two begin a blow on one beat.

| | Clapper | Cymbalist | Thudder |
|---|---|---|---|
| What | two lacquered boards on bird's legs | a coat of paper and straw, a wide hat, two bronze plates | a drum that got up: four legs, a carved face, and its tail is the stick |
| Job | quick, many | far | heavy |
| Health, damage | 0.5, 0.8 | 1.1, 1.0 | 2.6, 1.3 |
| Size | 1.2 | 2.4 | 2.4 |
| First group, second group | 4, 3 | 2, 3 | 1, 2 |

- **Clapper.** It moves only on the beat, in jumps of three blocks. *Snap:* springs and shuts on the beat, can be parried. *Double:* one on the beat, a second on the off beat after it.
- **Cymbalist.** *Plate:* it throws one along a line drawn on the ground; it flies out on the beat, hangs there, and **comes back on the next**. Both can be parried; parried, the plate falls and he stands open. *Clash:* both plates before him, a cone, throws back.
- **Thudder.** *Stamp:* its tail comes down on its own skin on the beat: a ring, 9 blocks. *Roll:* it lies down and rolls along a line; against a wall, a drum or a post it lies dazed for two and a half seconds.

## The Lord: the Drummer
Five blocks tall. **Outline:** a round drum with arms. His chest is one, skin to the front. A small head sunk behind a rope as thick as a leg, white cloth over both ears, hair tied up and as long as his back. Arms to the ground, and in each hand a beater as large as a barrel. Behind him a hoop with **four bronze plates**.

| Attack | Warning (half a beat, 18 ticks, or more) | What | Answer |
|---|---|---|---|
| **Downbeat** | one beater over his head, a circle before him | falls on the beat; a ring runs from there over the whole skin | step aside, then jump |
| **Left and Right** | arms wide, a cone | a sweep on the beat, a second on the next, from the other side | parry either |
| **The Leap** | crouches; a circle where he will land, a whole beat long | he comes down on the beat; a ring | out, and jump |
| **Sticks** | squats and drums on the ground | the skin bulges under every hunter, five times, every half beat, and throws up what stands there | keep walking |
| **The Long Roll** (second phase) | both beaters on his own chest | on four beats a **wall** as high as a man runs out from him: too high to jump, but it has a gap, and the gap moves on each time | run through the gap |

**Answering him.** Each off beat on which he is struck lights one of the four plates, and each rings higher than the last. A parry lights one too. Two beats without an answer and one goes out. **At four he has lost the beat:** he stands with his arms down for four and a half seconds and takes a quarter more.
**The four rim drums** stand round his ground. Struck on the off beat they send a gold ring; if it reaches him it lights two plates. During the Long Roll it ends the roll and he loses the beat at once. Each is then silent for 20 seconds.

**Turn, at half his health.** The skin of his chest tears. He beats on it all the same, faster: a beat is now 1.6 seconds. And **every ring comes back**: it runs out, turns at the rim and closes on the place it came from. Jump twice.

**Red gate:** a third phase, 1.4 seconds to a beat, and the Leap sends two rings half a beat apart.

Strength: the ceiling of rank C, 16,800 health for one hunter, held by the base.

## The three clears
- **Purge.** First group, second group, then the skin. Nothing is closed; the skin is empty until both are quiet.
- **Hunt.** The Drummer walks the first terrace from the start, with a third of the creatures. At half his health he leaps to the summit.
- **Hold.** At the first group's place stands **the small drum**, the oldest one, the only one that still answers by itself. They want it quiet. Six waves; its great drums are the hunters' weapon. Its skin tears further the worse it stands. The Drummer comes last.

Twists work as the base has them. Darkness: lamps, gold and cyan stay bright. Time limit: with three minutes left the mist climbs.

## The ending: the answer (14.5 seconds)
| Second | What |
|---|---|
| 0 | He goes down on one knee and lays a hand flat on the skin. The beat stops. For the first time it is quiet |
| 3.4 | He lifts his head. Far off in the north the light beside the other drum grows, and **it answers**: one stroke, and a wide gold ring comes over the sea of mist, over the summit, over everybody, and on |
| 5.2, 7, 8.8 | again, each softer than the last. The mist goes down with each ring |
| 10.6 | the last, hardly to be heard. He is gone by then; his two beaters lie on the skin. It stops |
| 11 to 14.5 | The sun comes up between the two mountains. Birds |

## To find
**A child's rattle drum**, two beads on strings, lies under a red tree at the far end of a step (arrangement 0: the valley's west end; 1: the first terrace's east end). Pick it up: it rattles twice, and far off in the north something answers, once, softly. That is the whole story, for whoever listens. It gives one piece from the gate's own table.

## Words and sounds
Few words: names, "The mountain answers." when the first great drum is answered, "Far off, something answers." for the rattle. Sounds are the game's own: deep drum notes, thunder far down, dry clicks, bells for the plates.

## Choices worth knowing
1. One beat for the whole gate, never faster in a phase than hunters can follow.
2. Nothing punishes a hunter who ignores the beat. It only pays those who listen.
3. Rings are jumped and never as high as the walls of the Long Roll, so the two cannot be mixed up.
4. Cyan warns, gold helps, because everything here is red, green or ivory.
5. The drums, dress and signs are made up; nothing is taken from a real shrine or people.

## As built
What differs from the plan above, or was settled while building:
- **The west stair** stands at x -28, not -20. Beside the great drum there was no room for a Thudder or the Drummer; now every large creature can walk between the entry and the skin in both arrangements (walk check).
- **Two blows to a beat** is for one hunter; each further hunter allows one more.
- **The answer window** is five ticks to either side of the off beat. An answer strikes one and a half times as hard and lights a plate.
- **Four plates:** he loses the beat for four and a half seconds and takes a quarter more.
- **Long Roll:** the gap in each wall is 80 degrees wide and moves 50 degrees from one wall to the next, so it is walked, not run.
- **The mist** is made of flat boards of pale stuff. They are made for the view from the steps; from straight above they look like slabs, and no hunter stands there.
- **Plates that are not lit are dull**, lit ones bright gold with a pale middle, so four can be counted from twenty blocks.
- **Size:** about 41,000 of 120,000 blocks and 7,000 of 24,000 boxes.
