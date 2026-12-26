# Gate a3: The Unspent Hour

Rank A. Lord: Meridian, the Hourkeeper. 160 blocks across. Planned and built 2026-12-26: compiled, never run in a game. **Where the build differs from this plan: section 18.** Drawing: `a3-unspent-hour.svg` / `.png`. Look: scene `7-unspent-hour` in `tools/GateConcept.java`, picture `docs/shots/gates/worlds/7-unspent-hour.png`. Everything here is Claude's default, for the owner to change (section 17).

**How to read the numbers.** Places are (x, z) from the middle of the glass: x grows east, z grows south, r is the distance from the middle. y 0 is where feet stand. 20 ticks are one second. Health and power are multiples of an ordinary monster of the gate's level (power 1.0 is that creature's usual blow). "Ring 2.4" is the size seen on the ground, splash not counted: use `markExactly`.
## 1. In one paragraph
Hunters step out on the bronze foot of an hourglass as big as a hill, standing in a desert at one bright hour of the afternoon. Through a crack in the glass they see a white thread of sand falling ninety blocks out of the neck above, onto a hill. It never stops, and the hill never grows. While they look, the sand runs over a paved court below them and buries it. The way goes round the hill as a hand goes round a dial. Everything made of bronze here moves once a second, all at the same moment. Everything made of sand moves in between. When the last of them is down, the court drains, and a gold mask lies in the middle of it, looking up. It gets to its feet on a stream of sand. Meridian has kept this hour from being spent, and he does it the only way one can: when the sand below is too much, he turns the glass over. The thread stops. The desert rolls up over the hunters' heads. Sand closes round them, and when it opens they stand in the other bulb, on a bowl of sand that is running out through a hole in the middle. The ruins they walked through hang from the ceiling, and under the glass there is only sky. He turns it back. The hill is gone. What was under it is a clock face eighty-eight blocks wide, and now the whole weight of sand is above. When he falls, nobody turns the glass. The last grain comes down alone. The sun, which has stood still all this time, sets.

**Told by things only.** No books, no lines. The place says it three times: the hill that does not grow, the sun that does not move, and one small egg-timer that nobody set going (section 13).
## 2. The rule: bronze keeps time, sand does not
- **The tick.** Once a second (`stage.age % 20 == 0`) the whole gate ticks: a wooden click from the great clock, its hand jumps, all gears jump, all bronze creatures take their step. It never quickens and never stops, except in the turning and at the end.
- **Every blow of bronze lands on the tick.** Minute, Gnomon, Old Pendulum, the Unwinder and the hands of Meridian start their warnings so that the blow falls on a tick: begin an attack with warning `w` only when `(stage.age + w) % 20 == 0`. The longest wait is 19 ticks. So hunters can parry by ear.
- **Sand strikes between ticks.** Drifts, chutes, the crater and what falls from above never land within 4 ticks of a tick. If a place's blow would, it is put 6 ticks later. That makes any mixture of enemies readable: two things never land together, and one always knows when the bronze comes.
## 3. The place: the glass
One hourglass, built whole and standing upright. **Both bulbs are real and stand one above the other.** Radius of the glass at height y: `5 + 67 * cos(max(0, t - .22) / .78 * 90 deg) ^ .72` with `t = y / 92` below the neck and `(184 - y) / 92` above it. That is the drawn scene's own curve, made wider.

- **Outside:** the desert, drawn only, at y -10, to 330 away. The bronze foot of the glass, r 76 to 80, y -2 to 3.
- **Lower bulb:** 144 across inside, y 0 to 92. **The neck:** a double bronze ring r 5 to 9, y 88 to 96, hole 10 across. **Upper bulb:** the same as the lower, y 92 to 184.
- **The Bowl,** the sand in the upper bulb: r 6 to 46, ground at y 120, its crater down to 114.
- **The ceiling:** the lower floor mirrored, r up to 60, y 184 to 187.

`room()` x -82..82, y -20..190, z -82..90. `entry()` (0, 6, 78). `heart()` and `chest()` (0, 0, 34). `fallBelow()` -18, `fallCost()` 0.10. `sight()` 12.
### The lower bulb, the same in both arrangements
| Mark | Area | Where | Size | y | Purpose |
|---|---|---|---|---|---|
| A | **The Sill** | x -12..12, z 66..88 | 24 x 22 | 6 | Arrival, outside the glass on its foot. The crack is 14 wide and 14 high, at z 72. A broken parapet north, 6 above the court. Safe |
| - | **Noon Court** | round (0, 40), r 22 | 44 across | 0 | The Lord's ground. Paved as a dial, twelve gold studs, a ring wall 2 to 6 high, open 10 wide at west (-21, 45) and east (21, 45) |
| - | The Steps | x -13..13, z 10..22 | 26 x 12 | 0 to 12 | Twelve broad stairs from the court up the cut face of the hill, as in the picture. At the top a landing 6 deep and a stair of 11 up its west side to the crown |
| - | **Hill of Minutes** | r 32 | 64 across | 23 at the top | Slope as drawn: `23 - r * .72`. The thread falls on its flat top, r 3 |
| - | **The great clock** | (34, 12, 2) | dial r 17, 3 thick | -5 to 29 | Half sunk, leaning back, facing south-west to the court: normal (-.62, .3, .8). Its hands show what the rest does not: ten to four, always |
| - | **The Great Dial** | under the hill, r 44 | 88 across | 0 | Laid from the start and covered by hill and drifts. Seen in phase 3 |
| - | **The Movement** | r 17 under the middle | 34 across, 9 high | -14 to -5 | A gear room. Its ceiling is a copper grate, r 8, in the middle of the Great Dial |

**The ring way** runs between hill and glass at r 50 to 54, 15 wide, y 0 to 1. Its walls are drifts, 4 to 9 high, leaning on the glass. Backs to rest against: pillars, the court wall, the clock's foot, the terraces' faces.
### Two arrangements
| | 0: with the clock | 1: against the clock |
|---|---|---|
| Stair from the Sill | to the west, (-12, 72) to (-22, 62) | to the east, mirrored |
| Main way (346 blocks) | west, north, east, then the court by its east opening | east, north, west, then the court by its west opening |
| First area (B, 34 x 48) | **The Colonnade** (-52, 8). Eleven leaning pillars, bronze caps, sunk to the waist: 6 to 9 stand out. Wind has laid the drifts west | **Behind the Clock** (54, 8). The back of the dial with its bronze struts and a hand's axle; drifts laid east bury it to the middle |
| Second area (C, 68 x 26) | **The Slipping Terraces** (0, -54). Three terraces at y 0, 3, 6, joined by stairs at x 0 and x +-30. Two sand chutes 6 wide at x -17 and x 17 | The same, but both chutes run at once and not by turns |
| Third area (D, 34 x 48) | **Behind the Clock**, (54, 8), its foot clear. One walks out under the rim | **The Colonnade, dug bare**: ground 3 lower, pillars 14 high, between them the roofs of three small sundial shrines, 3 high |
| Side way | **The Movement, under the hill** (98 blocks): a door in the hill's foot at (-34, 2), stairs down to y -14, across the gear room, stairs up to (36, -14) | **The Fallen Hand, over the hill** (107 blocks): a bronze clock hand 58 long and 4 wide, lying from (48, -32) up on the crown at y 23 as a ramp of slabs; then steps down the west slope to (-46, -8) |
| The side way skips the second area. The Movement's doors | open | choked with sand; the room is seen only through the grate |
| Groups | 1, 2 west; 3, 4 north; 5, 6 east | mirrored |
| Hidden thing | behind the great clock | on the crown of the hill |
### From the entrance
Eyes at y 7.6, looking north. *Near:* the ragged edge of the glass, thick as an arm, and the broken parapet. *The fight:* the court, its gold studs going under. *The great thing, 78 blocks off:* hill, thread and neck, the neck 87 above the eyes; to its right the clock. *Far:* the far side of the glass as thin bright lines, and through it dunes and five stepped pyramids. High up, round the neck, the underside of the Bowl: a pale mass of sand. Nobody sees what is above it. **That keeps the surprise of phase 2.**
## 4. Turning the glass over
- **The idea.** The glass never moves. The hunters move 120 blocks straight up, into the other bulb, inside a wall of sand, while the *world outside* is seen to roll over. From inside a turning glass it looks just like that.
- **Why one above the other.** x and z hardly change, so the hunter stays in the same chunks: no loading, no black frame, no lost sight of the party. It is also simply how an hourglass is.
- **Why nobody loses their bearings.** The upper bulb is a mirror, not a rotation: y goes to 184 - y, x and z stay. So the hunter keeps their heading, the Lord stays on the same side of them, and the pillar that stood on their left now hangs on their left.
### The states of the glass
The one shape `hall` carries the state for all clients (`prop.state`): **0** upright, **1** turning over, **2** over, **3** turning back, **4** the bare dial, **5** the ending. Its art keeps state and `since` in fields of `GateA3Art`; fog, sky and light read them there. In state 0 hunters are in the lower bulb, with hill, court and areas. In state 2 they are in the upper one, where the Bowl runs out; **the lower is swept while nobody is there.** In state 4 they are below on the bare dial; the upper bulb is full of sand again (drawn) and empties with his health.
### The turning, tick by tick
`GateLord.turning`, with `turns()` 160. The same for both turns.

| Tick | What happens | Who does it |
|---|---|---|
| 0 | Meridian stops in mid-move. His marks and patches are cleared, holds let go (`Holds.drop`), the place's own blows cancelled. **The thread stops: grains hang in the air.** No tick, no sound at all. The state goes to 1 or 3. Every creature still awake sinks into the sand in 12 ticks, is set back asleep on its first place, and stays there until state 4 | server |
| 10 to 40 | He lifts both hands, minute hand to twelve, hour hand to six, takes hold of the air as of a key, and turns his wrists over. One long groan of glass and bronze | act `TURN`, art |
| 20 to 110 | **The world rolls.** The bone `desert` (dunes, pyramids) turns 180 degrees about the east-west axis through (0, 92, 0). Sun and sky colours go with it (section 5) | art |
| 40 to 72 | Sand leaves the ground, upward. Every hunter is lifted 5 blocks in 30 ticks: upward speed 0.17 a tick, sideways speed halved each tick, `hurtMarked` | server; particles |
| 52 to 64 | **The shroud closes.** A bone of `hall` that follows the client's *own* player: two turning walls of sand, r 2.6 and 3.4, 9 high, with lid and floor, solid by tick 64. No entity and no fog is needed, so it holds under any shader pack | art |
| 72 | **The crossing.** One `teleportTo` for each hunter, for whatever belongs to them within 24 blocks (`OwnableEntity`), and for Meridian. Speed and fall distance 0, Slow Falling for 80 ticks, in case | server |
| 72 to 112 | They sink from 8 above the new ground, 0.2 a tick, given by the server, still wrapped until 100. This also covers a slow line: the wall opens 28 ticks after the move, 1.4 seconds of margin | server |
| 100 to 112 | The shroud tears open from the top down. *First seen, going up:* the pillars hanging overhead, the great clock upside down, desert for a sky. *Going back:* the hill is gone | art |
| 112 | Feet on the ground. The thread falls again; the first tick | server |
| 112 to 150 | Meridian comes down out of the thread and shapes himself, 14 from the nearest hunter at least | act `TURN`, art |
| 160 | `done(20)`. He can be hurt again | base |

- **Where each hunter lands.** Going up: same bearing, r held to 24..42, y 120. Going down: same bearing, r held to 14..38, y 0. A hunter at r under 1 gets a bearing by their number. Then a free place 2 high is looked for there, and by steps of 10 degrees round the ring at the same r; if all 36 are built up by hunters, the blocks at the first place are taken away. Two hunters land 2 apart at least.
- **Nobody is left behind.** Every 20 ticks in states 2 and 4, any living hunter in the wrong bulb (under y 100 in state 2, over y 60 in state 4) gets a small shroud and is brought to the party's ground, free of cost. That covers a hunter who comes back after a crash. The crossing takes everyone wherever they stand: in the Movement, on the hill, on the Sill, in a tunnel of their own.
- **Sweeping the lower bulb, unseen.** From tick 72 of the first turn everything above the Great Dial inside r 44 becomes air, up to y 40: hill, Steps, landing, the Fallen Hand's inner part, drifts, the north half of the court wall, the inner row of pillars, the great clock's foot and `WALL`, and whatever hunters built (in a hold, all but the anchor). About 20,000 blocks, from the top down, **150 a tick, 134 ticks**. The clock itself is drawn: from state 2 on its bone leans against the glass at (60, 14, 2), as if it had slid off with the hill, and still ticks. The Great Dial lies ready beneath. Nobody can look down there: the neck is filled by the thread, the Bowl hides the rest. The second turn cannot begin its crossing before a flag `swept` is set: `turns()` answers 160 plus what is missing. Phase 2 lasts longer than that in any real fight.
- **No large change in one tick, ever.** Laying is the base's. All later changes go through one queue in `GateA3Sand`: a list of (place, block), at most 150 a tick, blocks set with the flags `GateLaying` uses.
## 5. Materials, light and sky
**No loose sand block anywhere.** The game's sand falls, and 40,000 of them would each ask for a tick. The ground is `smooth_sandstone`, which shows the same plain face on all sides, until the base has a sand that stays put (section 16).

| Part | Blocks |
|---|---|
| Dunes, hill, Bowl | `smooth_sandstone`, one in six `sandstone`; slopes in `smooth_sandstone_slab` and stairs; ripples of `birch_planks` slabs no more than 1 in 40 |
| Paving, court, Steps | `cut_sandstone`, `sandstone`, worn edges `sandstone_slab`; studs `raw_gold_block` |
| Great Dial | rings of `cut_sandstone` and `polished_granite`, joints `waxed_exposed_cut_copper`; numerals drawn, 5 high, lying in the floor |
| Pillars, court wall | `cut_sandstone`, `chiseled_sandstone` bands, caps `waxed_cut_copper` with stairs |
| Foot, neck, grate, hand | `waxed_cut_copper`, `waxed_exposed_cut_copper`, `waxed_copper_grate`; an inlaid line of `gold_block` on the neck. The Movement: walls `waxed_weathered_cut_copper` and `smooth_basalt`, floor `polished_granite` |
| The glass | **drawn, no blocks:** 20 ribs, every fifth bronze and 1.7 thick, the rest bright lines 0.22 thick; rings every 18 blocks. `WALL` stands in it from y 0 to 24 below and y 118 to 140 above |

- **Accent: hourglass gold, `#ffdc98`,** only in the thread, his heart, and what is warned by sand.
- **Warnings:** bronze strikes are marked `#ff7a1e`, sand strikes `#fff0c0` with a dark edge ring `#6a4a20`, since pale on pale is not readable. The Gnomon's lane is a real shadow, dark blue `#26304a`.
- **Light.** `light()`: red 0.86 + 0.24 lit, green 0.78 + 0.22 lit, blue 0.66 + 0.18 lit: afternoon. Unseen lights 14 every 8 blocks over all walked ground, in the Movement every 6, under the Bowl every 10.
- **Sky, state 0:** `dome` from straight down up: `0xB8955F, 0xC9A873, 0xFFE6B8, 0x8FB8CC, 0x5A94C8`. Sun: `disc(147, 38, 4, ...)`, glow 16, to the north-west as in the picture. Two thin banks of cloud. `fog()` `0xCCA875`, from 140 to 420.
- **State 2:** the same five colours in the opposite order, the sun at height -38, seen under the glass. Between them the art mixes the two lists over the 90 ticks of the roll and takes the sun's height along from 38 over the top (90) and down the other side to -38. State 4 is state 0, with the sun in the same place: it has still not moved.
- **Red gate:** the glass lines are red, the sky is copper: `0x5A2418, 0x8A3A20, 0xFF9A50, 0x9A4A38, 0x4A2430`, thread `#ff9a60`. **Darkness twist:** all of `light()` times 0.55, thread and heart glow 1.5 times as strong.
## 6. Carved models
| Shape | Size (blocks) | Count | What moves | Boxes |
|---|---|---|---|---|
| `hall`: glass, foot, neck, clock and pillar fittings, bone `desert`, bone `over` (the same fittings mirrored for the ceiling, hidden in states 0 and 1 before tick 60), thread, upper sand (12 rings), shroud, gears of the Movement | whole gate | 1 | roll, thread, gears, clock hand, shroud, rings of sand | 5,600 |
| Small things: `cover`, the last half block of sand over Noon Court (r 22, 120 boxes), `chute` (2, 6 x 26, 90 boxes), `heap` (up to 5, r 4, 70), `fall`, a stream of sand (up to 4, 0.8 x 90, 30), `timer`, the hidden thing (0.5, 60), `anchor`, the Minute Glass of a hold (2 x 3.4, 160: its sand sinks with the anchor's points), `minutehand`, thrown (5.4 long, 40) | - | - | all | 1,000 |
| Minute, Drift, Gnomon | section 7 | 6 awake | all | 90, 170, 150 |
| Old Pendulum, the Unwinder | section 7 | 2 | all | 380, 420 |
| `meridian` | 9.0 high | 1 | all | 520 |

About 8,000 boxes, 20 things in view, 12 moving at most. `reach`: `fall` 100, `cover` 40.
## 7. Creatures
24 in all for one hunter: 10 Minutes, 6 Drifts, 6 Gnomons, 2 elites. Shared parent `GateA3Creature extends FloorMob`: the tick (section 2), sinking into the sand, no steps over an edge of more than 3. At most `stage.most()` awake.
### Minute (weak, 0.5; speed 0.28; job: flank)
**Look.** A pair of bronze dividers walking on its two points, 1.8 high, a gold ring for a head and nothing in the ring. One point is steel and shines. From 30 blocks: a letter A that walks. Hitbox 0.7 x 1.8.
**Moves only on the tick:** 2.2 blocks in 5 ticks, then it stands as if set down. All of them together. They place themselves round a hunter like numerals: with three, 120 degrees apart, at 5 blocks. Only one at a time comes in; the next takes its turn on the next tick but one. After its blow it steps back out.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Prick | One leg lifts, the steel point turns to the hunter and glints, 14 ticks | 2.8, 40 deg | 0.6 | 60 | Step aside; it does not turn in the last 5 ticks | Yes: it topples and lies for 40 ticks | - |
| Describe | Plants one leg, opens wide, 20 ticks, orange circle | ring from 1.5 to 4.0 round its foot | 0.7 | 140 | Go in to the foot, or out | Yes | Bleed 1 |

**Death.** The hinge gives. The legs fall apart, one to each side; the ring rolls away and lies down. 24 ticks.
### Drift (soldier, 1.0; speed 0.30; jobs: burrow, grab)
**Look.** A torn blue-grey sail worn by nobody, filled out by sand that keeps running from its hem, 2.4 high, two sleeves without hands. In the hood it is dark. As it loses health it gets thinner. From 30 blocks: washing in the wind, coming nearer. Hitbox 1.0 x 2.3.
**Never on the tick.** It goes as a low mound under the sand, 0.5 a tick, 4 seconds at most, and picks the hunter whom nothing has hurt for longest. It cannot dive on paving, on the Great Dial or on copper: there it walks. Safety against staying below as in `docs/jobs/burrow.md`.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Come up | Mound stops, pale ring 2.2, hissing louder, 20 ticks | ring | 1.1 | 120 | Out of the ring; then it needs 16 ticks to fill | No | - |
| Wrap | Opens both sleeves wide, two pale lines, 16 ticks | lane 5 x 2 | 0.5, then holds 30 ticks and throws 6 blocks, 0.6 | 160 | Step out of the lane | Yes, the first blow: no hold | Bleed 1 (sand under cloth) |
| Sleeve | Draws one back, 13 ticks | 3.0, 90 deg | 0.7 | 45 | Parry or step back | Yes: knocks it flat, 30 ticks | - |

It wraps a hunter where a Gnomon's shadow already lies, if there is one, and throws towards the nearest chute or shadow. **Death.** The sand runs out all at once and the sail settles over the heap. 24 ticks.
### Gnomon (soldier, 1.0; speed 0.16; job: shoot)
**Look.** A sundial that gets up: stone foot, thin stem, a round bronze-rimmed plate, and on it a tall gold fin. 3.4 high. It hops on its one foot, on the tick. **It has a shadow and nothing else here has.** Hitbox 1.0 x 3.0.
Keeps 10 to 16 away, never closer than 6 by its own will; after each second blow it goes to another place. Two Gnomons never lay their shadows from the same side.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Point the hour | The plate turns, its shadow swings over the ground after the hunter for 20 ticks, stops dead, lies still for 14 more; then light bursts along it | lane 18 x 1.6 | 1.0 | 70 | Walk out of the shadow once it stops | No, it is light | Burn 1 |
| Three o'clock | Shadow splits in three, 25 degrees apart, 24 ticks | 12 x 1.4 each | 0.8 | 130 | Stand between two | No | - |
| Fin | Someone within 3: tips over forward, 14 ticks | 3.2, 60 deg | 0.8 | 80 | Parry | Yes: it lies on its plate for 50 ticks | - |

**Death.** The fin drops, the shadow stays a second longer than the thing itself, then shrinks to noon and is gone. 30 ticks.
### Old Pendulum (elite, 6.0; damage 1.3; speed 0.20; bar yellow; jobs: charge, guard)
**Look.** Four long bronze legs meeting in a stone box with one round window, 6.2 high. Under it, on a steel rod, hangs a gold bob as big as a barrel, swinging always, one way each tick. It walks astride: people can run through beneath. Hitbox 2.2 x 6.0; the bob is a place, not a hitbox. `kicks()` false, since hunters are meant to be under it.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Swing out | The bob is held back at the top for one tick and a half, 30 ticks, orange lane | lane 9 x 3 ahead | 1.4, throws 7 | 80 | Leave the lane, or parry | **Yes: the bob stands still.** Old Pendulum shakes and can do nothing for 60 ticks, 25% more damage | Dent 1 |
| There and back | Two lanes ahead, crossed like an X, 24 ticks; one on this tick, one on the next | 8 x 2.6 | 0.9 each | 120 | Change sides between two ticks | Yes, each | - |
| Walk over | Legs spread, 20 ticks; then it goes straight through 16 blocks in 4 strides, a foot lands on each tick | rings 1.6 at each foot | 1.0 | 160 | Stay under its middle and go along | No, from above | - |

**Death.** The bob swings less, and less, and hangs straight down. 60 ticks. Only then the legs fold.
### The Unwinder (elite, 5.0; damage 1.0; speed 0.22; bar yellow; job: cast)
**Look.** A long blue-grey skirt, and from the waist up nothing but a gold mainspring, coiled, with a narrow stone head on it; one thin arm, and in the back a key as wide as shoulders, turning. 4.4 high. Hitbox 1.2 x 4.2.
**Wound up** it is quick; every tick the key turns a little back. It stands 5 behind its Minutes.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Wind them | Arm on a Minute's ring, a gold thread to it, ratchet, 34 ticks | allies in 14 | 0 | 260 | Any hit stops it. Else that Minute moves on the half tick too, for 8 s | - | - |
| Again | Key turns backwards, a fallen Minute's legs shake, 60 ticks | the last Minute that fell, within 16 | 0 | 400, twice at most | **A blow on the key from behind stops it for good** and opens the spring: 60 ticks, 30% more damage. Any 3 hits also stop it | - | - |
| Let go | Coils down flat, 22 ticks, orange ring | ring 5.0 | 1.3, throws 6 | 140 | Get out; then it wobbles for 40 ticks | No | Unmoored 1 |
| Whip | A loose end of spring, 14 ticks | 5.0, 60 deg | 0.7 | 60 | Parry | Yes | - |

A Minute that rose again is put in group 0, gives no XP and holds nothing up. **Death.** The spring runs down, whirring, and the skirt sits.

**How they work together.** Minutes hold a hunter in the middle of a dial. A Gnomon lays a shadow across it. A Drift comes up where the hunter steps to. Bronze on the tick, sand between: a hunter alone always has one thing to answer at a time. Old Pendulum makes lanes that Gnomons keep one from leaving. The Unwinder makes killing order matter.
## 8. The way there: purge
`areas()` is 6: two groups for each place, so that no more than 6 are awake. Group 7 on the side way is not needed to win.

| Time | Group | Where (arrangement 0; mirror x for 1) | What wakes it | How the place joins in |
|---|---|---|---|---|
| 0:00 | - | the Sill | the seal | **Sand runs over the court:** 3 deep, 4,500 blocks at 90 a tick, from the wall inward. The dial, studs last, is gone in 3 seconds |
| 0:30 | **1:** 3 Minutes, 1 Gnomon | (-47, 25), standing among the pillars like fittings | a hunter within 12 | Pillars break a shadow lane: the first lesson |
| 1:10 | **2:** 2 Drifts | (-55, -3) | two of group 1 down, or within 8 | Pillar feet are paving: no Drift comes up there |
| 2:20 | **3:** 2 Gnomons, 2 Drifts | Gnomons on the top terrace at (-6, -63), Drifts at (-19, -49) | a hunter past x -32 on the terraces | **The chutes** run by turns, 6 s each, 1.5 s of hissing before. In one, everyone slides south at 0.12 a tick. No harm: it brings one to the Drifts |
| 3:40 | **4:** Old Pendulum, 1 Minute | (10, -54) | group 3 down, or a hunter within 9 | Terrace faces stop the bob: stand behind a corner |
| 5:10 | **5:** 3 Minutes, 1 Gnomon, 1 Drift | (50, -9) | within 12 | The clock's struts are cover; its shadow side hides nothing |
| 6:20 | **6:** the Unwinder, 2 Minutes | (54, 17), its back to the clock, as if winding it | group 5 down to one, or within 10 | Its back is to the way of whoever comes by the side way |
| +1:30 | **7:** 2 Gnomons, 1 Minute, 1 Drift | the Movement, or the crown of the hill | within 10 | **The Movement:** three great gears lie in the floor, turning 15 degrees each tick; one stands on them and is carried. **The hand:** one can only fall off onto sand |
| 7:40 | - | the way to the court | all six down | **`opened`:** grilles in the court ring; its sand drains in a spiral, 90 blocks a tick, 3 seconds, then `cover` sinks. A gold mask lies in the middle, face up |
| 7:55 | **Meridian** | (0, 48) | a hunter within 18 of the heart | The mask rises on a stream of sand; 50 ticks of waking |
| 14:30 | - | - | he falls | section 12 |

- About 16 minutes with the walking. **For a party:** `count` on groups 1, 3 and 5 only; the elites stay one each.
- **Nobody is left over.** If nothing has been awake for 25 seconds and a hunter is off the Sill, the nearest group that counts wakes and comes. **The groups may be met in any order,** and a hunter who jumps off the Sill into the buried court just stands on sand, 3 lower, between both ways.
## 9. Hunt and hold
**Hunt** (16 creatures: groups 1, 3, 5 and 6; court open). Meridian rises in the empty court while the hunters are still on the Sill, looks up at them, and goes under the sand. `ambushes()` is false; he comes by himself. More than 20 from every hunter, he pours into the ground, and 3 to 6 seconds later a `fall` of sand starts 7 blocks beside a hunter. After 30 ticks he steps out of it. Every 18 seconds at most, never within 6 of a hunter who is fighting an elite. He leaves again after 25 seconds, or when he has lost a tenth of his health in one visit. In phases 2 and 3 he stays.
**The first turn takes everybody, wherever they are.** Groups that were asleep sleep on; their places all lie outside r 44, so nothing changes under them. The hunt is won when he falls.

**Hold** (5 waves, 6 in a red gate). `anchor()` (0, 0, 44): the Minute Glass, twice a hunter's height, in the open court. It is what he wants back. Creatures come out of eight `fall`s round the court at r 26, 30 ticks of warning, first from two sides, later from four.

| Wave | Creatures | Wave | Creatures |
|---|---|---|---|
| 1 | 4 Minutes | 4 | 1 Gnomon on the Steps, 3 Minutes, 2 Drifts |
| 2 | 2 Drifts, 2 Minutes | 5 | Old Pendulum, 2 Minutes, 1 Drift |
| 3 | 2 Gnomons, 1 Drift, 1 Minute | 6, red | the Unwinder, 3 Minutes |

Each `Describe` or `Walk over` near it counts through the base's own rule (3 blocks). Then Meridian rises at (0, 20), before the Steps. **In phase 2 the anchor stays below, alone and safe.** In phase 3 it stands at the edge of the Great Dial, outside r 34, and his ground is the middle: he goes for it only if nobody has been within 12 of him for 8 seconds.
## 10. Twists
Always one. **Darkness:** section 5; shadows of Gnomons get a thin pale rim. **Double elites:** a second Old Pendulum at (-10, -46), out of step by one tick, and a second Unwinder at (46, 24); each waits until the first is down. **No natural healing:** as it is. **Time limit** (19 minutes, not in a hold): the shadow of the neck, drawn on the ring way, goes once round and closes at the Sill when time is up. **Burst on death:** the base's blast; Minutes then fall over 10 ticks before it goes.
## 11. Meridian, the Hourkeeper
**Look: exactly the drawn figure** (`hourkeeper()` in `GateConcept`), at 1.3 of its size: mask 6.7 up, top of the dial 9.0. No legs, but fifteen strands of falling sand and a flat heap under them. A narrow body of pale stone, bronze belt, a gold V on the breast, and in it **a small hourglass where a heart would be, its sand always running up**. Four plates of bronze and stone on each shoulder, five torn strips of sailcloth behind each. A square gold mask with two slits and a chin like a wedge, under a bronze headcloth. Behind it stands a golden dial with twelve rays, four of them longer. In his hands the two hands of a clock: the long slim **minute hand**, right, held up; the short broad **hour hand**, left, held low. From 40 blocks: a cross of rays with a gold square in it, and two blades that never point the same way. Hitbox 2.4 x 6.6.

**Manner.** He glides, without steps, at 0.24; his cloth hangs still while everything else ticks. Not angry. He looks at the thread more often than at the hunters. `GateLord.lord(Rank.A, 1.6, 0.24)`, health 45. Bar: "Meridian, the Hourkeeper". He keeps 5 to 7 away from the one he fights, moves a quarter round them after each attack, and never uses the same attack three times.
### Attacks
Eight. "On" = phases it is used in. All blows of his hands land on the tick.

| # | Attack | On | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|---|---|
| 1 | **Quarter Past.** Minute hand across, hour hand back | 1 2 3 | Minute hand goes back level, its edge shines, 14 ticks; the second comes on the next tick | 7.0, 110 deg | 0.6, then 0.7 | 40 | Parry both, or back off 8 | Yes, each. Both parried: his guard falls, 40 ticks | Bleed 1, second blow |
| 2 | **Strike the Hour.** Hour hand down from twelve | 1 3 | Raised straight up, a bell note swells, 24 ticks, orange lane | lane 8 x 2.6 | 1.5 | 60 | Out of the lane, or parry | Yes. **Missed or parried, the hand sticks in the floor: 50 ticks open** | - |
| 3 | **A Minute Lost.** Throws the minute hand; it stands in the ground for 2 ticks of the clock, then comes back the same way | 1 2 | Arm drawn back, orange lane, 18 ticks; the lane lights again 18 ticks before the return | 26 x 1.8, both ways | 0.8 each way | 90 | Step out, and stay out | Yes, **on its way back: it goes past him.** He has to turn and fetch it: 45 ticks open | - |
| 4 | **Sandstep.** Pours into the ground and comes up under the hunter farthest away | 1 3 | He runs down like sand, 20 ticks; pale ring 3.6 with a grain dancing in it, 24 ticks | ring | 1.2, throws 7 | 100 | Leave the ring. **He needs 36 ticks to shape himself: open** | No | - |
| 5 | **Crown of Hours.** The dial leaves his back, lies down round him, r 10, and a light runs round its twelve rays | 2 3 | Dial tips forward and sinks, 26 ticks; all twelve places marked faintly, each brightly 10 ticks before | twelve rings 2.2 at r 8, one each 5 ticks, a quarter of the dial to every tick | 0.9 | 140 | Go in to him (under 5.5) or out (over 10.5). Inside, he has no dial: **60 ticks, heart 25% more** | No | Burn 1 |
| 6 | **Draw Down.** Calls the sand; the Bowl slides to the neck | 2 | Both hands point at the neck, a deep hiss, all sand in the Bowl creeps, 26 ticks | everyone within r 40 of the neck, for 60 ticks | 0; pulls 0.14 a tick | 220 | Run outward (it is slower than a run), stand behind a pillar, or **hit his heart: 3 hits break it and he stands open for 50 ticks** | No | - |
| 7 | **Stopped Minute.** Catches one hunter in the crook of the hour hand and holds them up; an hourglass closes round them | 3 | Hour hand drawn back low, two orange lines, 22 ticks | lane 7 x 2.4 | 0.5; held 36 ticks; thrown 8, 0.8 | 200 | Step aside, or parry the first. **A friend's blow breaks it: 60 ticks open** | Yes, the first: no hold, 40 ticks open | Unmoored 1 |
| 8 | **The Last Hour.** Both hands up at twelve. Twelve strokes, one numeral after the other | 3 | He goes to the middle; the thread swells; 40 ticks | wedges of 30 degrees, r 4 to 34, from XII with the clock, one every 10 ticks, each marked 20 ticks before | 1.3 | 500 | Stand on a **heaped** numeral, or step into the wedge that has just been struck: none is struck twice. **After the twelfth he kneels, both hands stuck: 80 ticks, 30% more** | No | - |

**For a party more than for one:** 6 (one holds on, the others strike the heart), 7 (a friend's blow), 3 (the one it did not aim at stands ready to parry the return). **For one alone** each has its own answer: 6 is slower than a run, 7 can be parried, 8 strikes each wedge once: stand near a line, and when the wedge beside you has been struck, take two steps into it. One is safe there until the end.
### Phase 1: "He keeps it" (lower bulb; health 100 to 67%)
Attacks 1, 2, 3, 4. The hill joins in: every 25 seconds, never during attack 2, **the hill slips.** The thread thickens; a tongue of sand 6 wide comes down the Steps or one of the flanks and 14 blocks out into the court: pale lane, 30 ticks, 0.5 power and 5 blocks along with it. It also **buries a stuck hour hand: 25 ticks more** to pull it free. So he can be led to stand before the Steps.
### Phase 2: "He turns it" (the Bowl; 67 to 33%)
Attacks 1, 3, 5, 6. No Sandstep: the sand here goes only one way. The place:
- **Less ground.** When a quarter, half and three quarters of this phase are gone, the crater's edge goes from 18 to 24, 30, 36. Each time a pale ring runs along the new edge for 40 ticks. Then the ground sinks from the middle outward, whole rings of columns at once, no hunter by more than 3 blocks, without harm. Slope 1 in 2, in slabs, always walkable. About 41,000 changes in all, 150 a tick: 52, 88 and 133 ticks a step. The next step waits for the last.
- **The slope creeps** inward at 0.05 a tick, on slabs only. Level sand and pillar feet do not. **The neck** (r 6): whoever is under y 101 has been swallowed: set back 3 outside the edge, on their bearing, for a tenth of their health. Never the last tenth.
- **The ceiling lets go.** Every 14 seconds one of the pillars overhead comes loose: ring 3.0 under it, 30 ticks and 24 of fall, 1.0 power, no parry. It breaks to sand. If the ring lies on Meridian, he takes 2% of his health and drops his guard for 30 ticks.
- He keeps to r 24 to 40 himself and cannot fall. Under y 105 he is set back on the edge. For a party of three or four: 2 Minutes climb down the thread at half of the phase.
### Phase 3: "He cannot keep it" (the Great Dial; 33 to 0%)
Attacks 1, 2, 4, 5, 7, 8. All the sand is overhead; the drawn sand in the upper bulb gets less with his health, ring by ring, and through the empty glass sky shows. **That is his real bar.** The place:
- **Falls.** Every 9 seconds a stream strikes one numeral (ring 3.0 at r 26, 30 ticks, 0.9, no parry) and leaves a **heap,** r 4, 2 high, stepped so that one walks up. Five at most; the oldest runs off. 170 blocks each, over 20 ticks.
- **Heaps are the safe places in the Last Hour.** It never begins with fewer than two. Strike the Hour splits a heap: it is lost, but five small rings (1.2, 0.6 power) fly from it, and his hand is stuck 25 ticks longer.
- Sandstep comes up only on heaps and outside r 44, since the dial is paved. When a heap trembles, everyone knows where he will be. The Movement turns under the grate. One can stand on it.
- **The Last Hour comes** first at 25% of his full health, then again 25 seconds after it ended at the earliest.

Hunters may dig and build. His ground works then too: strikes test distance and not blocks, he steps 1.6 high, a fall uses the highest block of its column, and the Great Dial inside r 44 is made whole again, 40 blocks a tick, whenever nobody stands within 3 of the hole.
### The red gate
Rank A already has three phases, so nothing is added there; a red gate makes the place worse instead:
1. **He turns it a third time:** in phase 3, at 15%, without a crossing. The world rolls over and back in 60 ticks, everyone is lifted 3 blocks and set down where they were, and all heaps are gone. No harm in it. It costs them their safe places.
2. The crater starts at 24. Draw Down pulls 0.17. Crown of Hours runs round twice, the second time against the clock.
3. **The guest** stands in the side way: arrangement 0, Ferrous Wroughtnaut in the Movement; arrangement 1, Kobolediator on the crown of the hill. If its mod is missing, or it cannot stay in its place: a second Old Pendulum in the Movement, a second Unwinder on the hill, each with 1.5 times the health. The guest never counts for the way. If it still stands at the first turn it goes under with the rest and does not come back.
## 12. The ending
260 ticks (`endingTicks`), in the lower bulb. If he fell in the upper one (a command), the crossing is played first, seconds 0 to 6, and everything below comes 6 seconds later (`endingTicks` then 380).

| Second | Seen | Heard |
|---|---|---|
| 0.0 | He stops with his hands half raised, as if to turn it once more. The sand in his heart, which always ran up, runs down | The tick goes on |
| 1.5 | He lets go of both hands. They stand in the floor, and for the first time they point the same way. A second later he is only sand. The mask sinks with it and lies face up, looking at the thread | Two notes of one bell, then sand |
| 3.0 | The thread gets thin as a finger, a hair | The rush of sand, there since the Sill, dies away. One notices it only now |
| 4.0 | **The last grain,** large as a fist, gold, drops out of the neck. Above it the glass is empty, and there is the sky | Nothing but the tick |
| 6.5 | It lands on the grate in the middle, bounces once, and lies | One small clear note. **No tick comes after it** |
| 7.5 | All gears stand. The great clock's hand, jumping on the spot for ever, moves on to five to four | One soft click |
| 8.0 | **The sun moves.** It slides down the north-west and sets behind the pyramids, all in 3 seconds. The colours of an evening run over the sky: gold, rose, plum, blue. Shadows of the ribs, drawn, go round the floor | Wind, for the first time |
| 11.0 | The lines of the glass go out from the neck down: it is a ruin in a desert, with nothing over it. The first stars. Round the Great Dial the numerals light, softly, I to XII | Twelve low chimes, quick and quiet; crickets, far off |
| 13.0 | The chest rises before VI | the base's |

It stays evening until the hunters leave. The wind is cool. Fog `0x3A3654`.
## 13. The thing to find
A small kitchen egg-timer, wood and glass, half a block high, lying **on its side,** so its sand has never run. Arrangement 0: behind the great clock at (43, 1, -8), in a gap 2 wide between two struts; in phase 3 it lies there in the open. Arrangement 1: on the crown, behind the thread, at (0, 23, -3); if nobody found it in phase 1, it lies on the grate in phase 3. Its only sign: it does not tick, and grains hang still over it. Used, it is stood up; its sand runs out in 8 seconds, and it gives one wooden ping. It is the only hour in this place that was ever spent. `stage.find(hunter)` at the ping. It also works after the ending.
## 14. The gate stone, and sound
**Stone.** `stone()`: `CUT_SANDSTONE`, `SMOOTH_SANDSTONE`, `WAXED_CUT_COPPER`. Colour `0xFFDC98`. `leak()`: `BlockParticleOption(FALLING_DUST, SAND)`. Wanted beyond the base: twice a minute the leaking sand falls **up** for a second.

**Sounds,** all the game's own (volume, pitch):
- **The tick:** `block.wooden_button.click_on` 0.5, 0.7 from the clock and `block.note_block.hat` 0.25, 0.5 at the hunter. Never louder than a blow. **The thread:** `block.sand.fall` 0.35, 0.6 every 7 ticks from (0, 23, 0).
- **Creatures** (pitch): Minute `block.copper.step` 1.6; Gnomon `block.grindstone.use` 0.6; Drift `block.wool.step` 0.6 with `block.sand.break` 0.7; Old Pendulum `block.bell.use` 0.4 at each end of the swing; the Unwinder `block.chain.place` in quick run, rising from 1.2.
- **Meridian:** 1 and 3 `item.trident.throw` 0.7, `item.trident.return` 0.8; 2 and 8 `block.bell.resonate` swelling, then `block.bell.use` 0.5, the twelve strokes falling by half tones; 4 `block.sand.break` 0.5 in layers; 5 `block.amethyst_block.chime` 1.4, a note higher each quarter; 6 `entity.breeze.inhale` 0.5; 7 `block.beacon.deactivate` 0.8.
- **The turning:** tick 0 **everything off**; 12 `block.beacon.deactivate` 0.5; 30 `entity.warden.dig` 0.5 with `block.glass.break` 0.5, very soft; 112 `item.mace.smash_ground_heavy` 0.6.

No music in phase 1. From the first turn on, one low note under the tick, a half tone higher in phase 3. **Particles,** 60 at most: dust in the light, thin sand off the drifts' crests, single grains from the ceiling in phase 2.
## 15. For the builder
- **Blocks, about:** lower floor two thick, ring way and drifts 48,000; hill as a shell two to three thick, Steps, Fallen Hand 15,000; court, Colonnade, terraces, clock's foot, shrines 14,000; the Movement and its stairs 10,000; Sill, foot, neck 9,000; the Bowl two thick with five pillars 15,000; the ceiling, one thick, with nine hanging pillars 20,000; `WALL` in the glass and unseen lights 21,000. **All: 152,000** of 200,000.
- **Changes in a fight:** court 9,000, sweep 20,000, Bowl 41,000, heaps 5,000. Never over 150 a tick.
- **Files.** `GateA3` (places, groups, waves, clears, ending), `GateA3Glass` (canvas: curve, bulbs, both arrangements), `GateA3Sand` (queue, state, crossing, crater, heaps, tick), `GateA3Shapes`, `GateA3Creatures`, `GateA3Meridian`, `client/GateA3Art`, `assets/gatea3/`.
- **Order.** 1 curve, floor, hill, court; look at it from the Sill beside the concept picture and stop until it is as good. 2 `hall`: glass, thread, desert, clock. 3 **the crossing, with an empty bulb and no Lord:** it decides everything. 4 the Bowl, ceiling, roll of the sky. 5 Meridian's shape, attacks 1 to 4. 6 crater, 5, 6. 7 sweep, heaps, 7, 8. 8 the ending. 9 creatures. 10 areas, side ways, second arrangement. 11 hold, hunt, twists, red, timer, sounds. **If time is short,** leave out the falling pillars, then the shrines, then the red gate's third turn. Never the last grain.
- **Hard parts.** (a) The roll and the shroud must hide the move on every shader pack: the shroud is geometry, not fog. (b) From below the Bowl must look like sand in a glass, not like a lid: its underside follows the crater, and light stands under it. (c) The hill's shell and the queue must leave no floating block: sweep from the top down, whole layers. (d) `TURN` can come in the middle of any attack: he drops whom he holds, the thrown minute hand flies home, the dial goes back on his back.
- **Views.** Sill; court looking north (compare with the concept picture); each area in both arrangements; the Movement; the Fallen Hand; the crossing at ticks 40, 64, 80, 106, 112; the Bowl up, down through the glass, and at edge 36; the Great Dial from the Sill; two heaps in the Last Hour; each creature in each attack; the ending at seconds 4, 6.5, 9 and 12.
## 16. To check, and what the base lacks
**The builder must check:**
1. **The crossing.** A hunter who jumps, rides, glides, is held, is staggered, or is in a skill at tick 72 arrives whole and unhurt; so do four who stand on one block. A slow client (300 ms) never sees the move. Nobody is on the wrong side for more than a second, also after leaving and coming back in phase 2.
2. After a stagger on tick 0 of the turn the Lord still turns, once. After 10 turns by command the floor is whole. Tick and warnings agree for every bronze attack: log `stage.age % 20` at each blow.
3. The crater never takes ground from under a pillar or leaves a step over 1; a hunter who stops at r 40 is never pulled in by the creep.
4. The Last Hour can be outlived by one hunter without dodge or leap, with a slowing wound.
5. A hole dug in the Dial, a tower built to y 40, a wall across the Bowl: the fight still ends.
6. Purge, hunt and hold in both arrangements; the way to the heart is walkable as built (court open, both openings free). In a hold no creature stands idle in phase 2, and the anchor loses nothing there.
7. The guests: spawned by code, stay in place, break nothing, hide their own bar (`README.md`). Their ids were not looked up here.
8. 100 frames a second from the Sill and in the crossing; no tick over 50 ms while the Bowl sinks.

**The base lacks, or it is not certain** (none stops the build; each has a way round in `GateA3*`):
- **A height of falling for each phase.** `fallBelow()` is one number for the gate. The neck of the Bowl is at y 101. Way round: the gate sets back who falls there itself, and pays the tenth itself.
- **A sand that does not fall,** full block and slab, in `FloorBlocks`, like its ice. Way round: `smooth_sandstone`. The picture would gain much.
- **A hold's pull can be wrong while the anchor is in the other bulb:** `GateStage.draws` sends every creature with no hunter within 10 to it. Wanted: a switch `stage.draws(false)`. Way round: no wave creature is alive in phase 2, and the two Minutes of a large party are left out in a hold.
- **`GateSky` cannot roll.** Mixing two lists of colours and moving the sun is enough. A `roll(degrees)` would be better. The art is not told the arrangement either; it can read `sgate.roll`.
- **Fallen hunters** are not in `everyone()`, so they stay in the old bulb and must fly after the others. **A creature cannot be put back to sleep** from outside. Ours can, through their shared parent; the guest cannot, so it is taken away.
- **A pattern in the stone's leak** (sand falling up) needs a hook.
## 17. Choices made
1. **Two bulbs, one above the other, both built.** The hunters move, the glass does not, the desert is seen to roll. The other way, rebuilding one bulb, costs far more and could be seen. **A mirror and not a true turn,** so that nobody loses their bearings.
2. **Control is taken from the hunter for about 4 seconds, twice.** If that annoys, the lift can go down to 2; the shroud needs 1.5.
3. **Bronze on the tick, sand between.** The one rule of the whole gate. If it makes the bronze too easy, let blows fall on the half tick in phase 3.
4. **The Bowl hides the ceiling** from below, and with it some of the blue sky of the picture straight overhead. The bulbs are wider than in the picture (72, not 58), so that the gate is 160 across.
5. **The court is buried until the way is won,** in place of a door.
6. **He has no helpers** for one or two hunters. The place is his helper.
7. **Phase 3 is the first place with its hill gone.** The clock face under it was there all the time. **Heaps make the Last Hour kind.** Without them it is two steps at the right moment.
8. **No new phase in a red gate,** as three is the limit: he turns it a third time instead.
9. **He is not cruel.** He holds on to one good hour. At the end the sun is allowed to set.
10. Names (Minute, Drift, Gnomon, Old Pendulum, the Unwinder, Meridian's attacks) are placeholders.
## 18. As built
All of the plan is built, in `GateA3*.java`, `client/GateA3Art.java` and `assets/gatea3/`. About 121,000 blocks in either arrangement. Where the two differ, this section is right.

**The base has grown since the plan,** so these ways round were not needed: `fallBelow(stage)`, `safe`, `back` and `fallCost()` do the neck; `GateSky.roll` turns the sky for real, so sun and colours are not mixed by hand; `watchers()` takes fallen hunters across too; `drift` lets the leak fall up; the sand is `STILL_SAND` and its slab, which look like the game's own.

**Place**
- Colonnade, clock and terraces stand in the same places in both arrangements. What changes: the stair from the Sill, the groups, the side way, how far the drifts bury things, and the hidden thing.
- The hill is r 35 at its foot. The Bowl's standing pillars are at r 40, clear of the widest crater.
- The hall's prop carries the state, the sand left above (100 to 112) and the game tick on which bronze moves, so that all clients tick together.
- Numerals of the Great Dial lie flat, drawn; everything else walked on is blocks. Where the clock leans in phase 3 there are barriers.
- Sweep, crater, heaps and mending share one allowance: 150 changed blocks a tick together.

**Fight**
- "Rest" in the tables of attacks is the wait before *that* attack comes again. Between any two attacks there is a short pause of 14 to 60 ticks besides.
- In a hold our creatures go to the anchor by their own rule, on the tick; the base's pull is switched off. Waves come out of the ground 16 from the middle of the court, not 26, so that all stand on paving inside the ring wall.
- Meridian rises at (0, 40) in purge and hunt, where the mask lies, and at (0, 27) in a hold.
- When the glass turns, what a creature was about to do is called off. Raised Minutes and the two climbers are gone for good, and so is group 7 on the crown, since the crown goes too.
- If the lower bulb is not swept when phase 3 begins, he holds the turn, unhurt, until it is (30 seconds at most).
- A crash or a fall in phase 2 costs the usual tenth.
- The time limit's shadow is a disc, `noon`, that goes once round the ring way.

**Left out, or not possible from here**
- The guest of a red gate keeps its own boss bar. A Minute that rose again may still give what a Minute gives.
- If he is killed by a command in the Bowl, the glass goes back first and the ending is 116 ticks late; the chest rises before the last grain has fallen, because `endingTicks()` cannot depend on the fight.
- Shadows of the ribs do not go round the floor in the ending. In a hold, the two climbing Minutes come only if the party is three or more, as elsewhere, and count for nothing.

**Seen without a game** (pictures drawn by a small program from the real shapes, poses and blocks): Sill, court, all areas, the roll of the desert, the Bowl, the bare dial, the ending; every creature in most of its attacks. **Not seen by anyone yet:** the crossing itself, the shroud from inside, all numbers, sounds, frame rate, and every point of section 16.
