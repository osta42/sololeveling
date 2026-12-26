# Floor 1: The Admitting Hall

Undead, level 101, 90 x 120 x 35 with its walls. Plan only, 2026-12-24; nothing is built. The owner accepted the name, the idea and the size. Everything else is Claude's default, for the owner to change (part 11). Drawing: `01-admitting-hall.svg`, picture `01-admitting-hall.png`.

Places are given as (x, z) from the middle of the hall. North is -z, the lift is at the south end. Heights are above the hall's floor, which is 0; the lift stands on a landing at +3.

## 1. In one paragraph
The gate slides open on a landing three blocks above an enormous waiting room. Eight rows of benches run away from the hunter, every one facing the same far desk, under tall windows full of daylight that cannot be real this deep. Heads show above the bench backs. Beside the lift a brass machine clacks and puts out a ticket with a number on it. Nothing moves. The hunter goes down the red runner, close to a figure sitting very straight, with a brass tag shining on its bare foot; it stands up. After that the hunter looks at every bench. Three groups later, before the empty desk, the slow ticking that has filled the hall stops, the bell on the desk presses itself, and the great board above it turns to the number on the ticket. The front row stands. When the last one is down the board turns once more, to 00001, and stays there: somebody has been first in this queue all along.

## 2. Layout

| | Area | From, to | Size | Floor | Clear height | Purpose |
|---|---|---|---|---|---|---|
| A | Lift porch | x -9 to 9, z 48 to 58 | 18 x 10 | +3 | 10 | The car, middle at (0, 53). Safe: nothing wakes while everyone is here |
| B | Landing | x -41 to 41, z 36 to 48 | 82 x 12 | +3 | 30 | The first view. Ticket machine at (6, 44) |
| C | The benches | x -26 to 26, z 33 to -18 | 52 x 51 | 0 | 33 at the crown | Groups 1, 2 and 5 sit here |
| D | Cross aisle | x -41 to 41, z 11 to 3 | 82 x 8 | 0 | 33, 13 at the ends | Groups 3 and 4; the porter's lane |
| E | Side aisles | x 30 to 41 each side, z 33 to -38 | 11 x 71 | 0 | 13 | The second way, under the galleries |
| F | Forecourt | x -41 to 41, z -18 to -38 | 82 x 20 | 0 | 33 | Open floor for the last fight |
| G | Desk and records wall | x -41 to 41, z -38 to -57 | 82 x 19 | 0 | 33 | The far view: bell, board, a wall of drawers |

- **Shell.** Walls 2 to 4 thick, to the full 90 x 120. Inside, the hall runs x -41 to 41 and z -57 to 58.
- **Stairs.** The landing comes down to the hall in three flights, each 3 blocks down over z 36 to 33 in stair blocks: the great one x -8 to 8, and one at each side, x 32 to 40 and x -40 to -32. Between them a low wall with a brass rail. A drop over the rail is 3 blocks and does no harm.
- **Benches.** Eight rows at z 29, 24, 19, 14, then the cross aisle, then 0, -5, -10, -15. Four benches in a row, each 8 long: x 5 to 13 and 16 to 24 on both sides. That leaves a middle aisle 10 wide, gaps 3 wide between benches, and 4 clear blocks between rows. A bench stops a walker with a wall one block high, so a hunter can hop it and the dead can climb it. Nobody has to.
- **Pillars.** Six pairs, 3 x 3, at x 28 and -28, z 25, 13, 1, -11, -23 and -35. The cross aisle passes clear between the pairs at 13 and 1.
- **Galleries.** Over the side aisles, floor at +14, front rail at x 30 and -30. Nobody can get up there. More of the dead sit along them, facing the desk.
- **The desk.** At z -41 to -45, 37 wide (x -18 to 18). Two dark towers of panelling 7 high, and between them a counter 9 wide and 1.4 high, with nobody behind it. The bell stands in the middle of the counter, at (0, -42), under its own lamp. Hunters can walk round either end; behind it is a clerk's walk 6 deep, open at both ends.
- **The records wall.** Behind the desk, z -51 to -55, 60 wide and 30 high: thousands of small drawers, some open, paper hanging out. In its middle the number board, 18 wide and 6 high, from +15 to +21.
- **Ward doors.** Either side of the records wall the north wall comes forward to z -50. In it, tall double doors at (34, -50) and (-34, -50), shut. The east pair opens once, for group 6. Behind it is a lit stub of corridor 7 deep with one curtained bed and its amber night light, both floor 2's own pieces: the way to floor 2. The west pair never opens and has no handle, so nobody tries it.
- **Corners with a reason.** West end of the cross aisle: a clerk's window. East end: a bay of parked trolleys. South-west: left luggage. South-east: three benches of half size, all empty, with one small hat.

**The main way** runs from the lift down the middle: great stair, runner, cross aisle, forecourt, desk. About 95 blocks.
**The second way** goes down a side stair and along a side aisle to the forecourt. It passes group 2 or 3 at a distance and gives a pillar to stand behind.
**Places to rest one's back:** the landing's wall by the porch, any pillar, the front of the desk towers.

**From the lift door.** Near: the brass rail, the ticket machine, the backs of the first two rows. Middle: the benches and the runner, with the hanging globes in two lines that draw the eye inward. Far: the lit board with its five brass figures on the dark wall of drawers, and one small bright point below it, the bell. The globes hang at x 14 and -14, so nothing crosses this line.

**Looking back.** Over the lift porch is a clock 9 across with no hands. Its tick is the hall's background sound. Hunters see it when they first turn round.

## 3. Drawing
`01-admitting-hall.svg`: plan from above on a 10-block grid, a long section down the middle aisle, the key, the bell, and the two kinds of sitter seen from behind.

## 4. Materials and light

| Where | Blocks |
|---|---|
| Hall floor | Checker of `polished_tuff` and `deepslate_tiles`, tiles 2 x 2, about 8% `cracked_deepslate_tiles` |
| Under each bench | `dark_oak_planks` strip, 2 wide, worn to `spruce_planks` where feet have been |
| Runner | `red_wool`, 5 wide, edged with `waxed_cut_copper`, z 48 to -38. From z -10 northward its middle is worn: `red_terracotta` patches |
| Lower walls to +7 | Panelling: `dark_oak_planks`, `stripped_dark_oak_log` posts, `dark_oak_trapdoor` panels |
| Upper walls | `deepslate_bricks`, 10% cracked, with a string course of `chiseled_tuff_bricks` at +8 and +14 |
| Pillars | `polished_blackstone_bricks` foot, `tuff_bricks` shaft, `waxed_oxidized_cut_copper` collar at +13 and +24 |
| Vault | Ribs of `polished_deepslate` every 12 blocks, over the pillars; between them `deepslate_tiles`, with two lines of `waxed_oxidized_copper_grate` where air is let in |
| Galleries | `dark_oak_slab` floor, `polished_blackstone_brick_wall` front, `waxed_copper_grate` rail |
| Desk and records wall | `dark_oak_planks`, `chiseled_bookshelf` (empty and part full, for the drawers' depth), `barrel` fronts sparingly, `waxed_exposed_cut_copper` bands |
| Dust and age | `cobweb` only up in the galleries and between the settled dead |

**Its own materials:** dark oak panelling, cream glass, paper.
**Its accent colour: stale daylight**, a cream yellow, `#e9dcae`. No other floor has windows full of day.

| Light | Number | How | Colour |
|---|---|---|---|
| False windows | 10, five a side, 5 wide, +16 to +28, above the galleries at z 31, 19, 7, -5 and -17 | `white_stained_glass` with `iron_bars` before it, then an air gap, then `ochre_froglight` in a lit box 1 deep | Cream |
| Hanging globes | 10, in two lines at x 14 and -14, z 27, 15, 7, -3 and -15, hung at +11 | Carved globe of milk glass with a brass cap, `light` block 13 inside | Warm cream |
| Board lamps | 5 along the top of the board | Carved brass hoods, `light` 14 | Warm |
| Bell lamp | 1, 5 above the bell | Carved green-shaded desk lamp on a long arm, `light` 15; a soft drawn cone falls on the bell | Warm white |
| Clerk's window and trolley bay | 1 lantern each | `lantern` | Amber |
| Lift porch | As on the other floors | Car's own light | Amber |
| Unseen light | `light` 9 at +4, every 8 blocks along the middle aisle, side aisles, cross aisle and forecourt | So the ground and every warning can be read with shaders | none |

The windows also throw long pale shapes on the floor: a lighter checker (`polished_diorite` for `polished_tuff`) in ten slanted patches. It costs nothing and sells the daylight.

Lightmap for `DeepMood`: red 0.30 + 0.95 lit, green 0.29 + 0.88 lit, blue 0.27 + 0.70 lit.

## 5. Carved models
All drawn like the built halls' props, from boxes and shards with the `Sculpt` materials. The benches, their sitters and what lies on them are baked together, one part per row.

| Model | Size (blocks) | Count | What moves |
|---|---|---|---|
| Row: 4 benches, the settled dead, belongings | 48 x 1.6 x 1.2 | 8 | The dead's tags swing on their strings, all of a row together |
| Bench alone (small corner, side aisles) | 8 or 4 long | 5 | Nothing |
| Globe lamp on its rod | 1.6 across, rod 14 to 20 | 10 | Nothing; the light flickers by itself |
| Number board | 18 x 6 x 1.5 | 1 | 5 number wheels, 4 tall, 3 wide |
| Desk with both towers | 37 x 7 x 4 | 1 | Nothing |
| **The bell** | 1.25 x 1.0 | 1 | The plunger |
| Ticket machine | 1.2 x 2.6 x 1.2 | 1 | Crank and ticket |
| Clock with no hands | 9 across | 1 | A pendulum behind the glass |
| Records ladders on their rail | 1.2 x 16 | 2 | Nothing |
| Paper hanging and lying, in heaps | 3 to 6 wide | 4 | Nothing |
| Parked trolleys | 1.2 x 2.8 x 1.2 | 3 | Nothing |
| Clerk's window: brass grille and shelf | 6 x 4 | 1 | Nothing |
| Rope posts, pushed aside, in two groups | 1.1 high | 2 | Nothing |
| Ward doors | 5 x 9 a pair | 2 | The east pair, once |
| Gallery sitters, four to a group, simple | 1.4 high | 6 | Nothing |
| The lift's car | as built | 1 | As built |

49 in all. Moving: 8 rows, 5 wheels, plunger, crank, pendulum, one pair of doors and the car, 18 parts. The monsters are extra.

### The bell (thread to floor 19)
**This is the fixed look and sound. Floor 19 uses the same model and the same sound event.**
- **Shape, in sixteenths of a block.** Plinth 20 x 3 x 20 of dark oak with a brass lip 1 high. On it a dome of five stacked eight-sided rings, 16, 16, 14, 11 and 7 across and 2, 2, 2, 2 and 1 high. On top a stem 2 across and 2 high, and a round button 4 across and 1 high. Total height 16, one block.
- **Metal.** `BRASS` dome, `GOLD` on the second ring as an engraved band. The button is `GOLD`, worn bright.
- **The mark that proves it is the same bell:** one notch, 2 wide and 2 high, out of the bottom ring at the front left. Nothing explains it.
- **Pressed:** the button goes down 1.5 sixteenths in 2 ticks, stays 3, comes back in 4. The dome trembles by a quarter of a sixteenth for 20 ticks.
- **Note: D6, 1,175 Hz, one stroke, never two.** Sound event `solo_leveling:descent.desk_bell`, made in `sounds.json` from the game's own `minecraft:note/bell` at pitch 0.794 (that sample is F sharp 6 at pitch 1, so this is four half steps down). A second event, `descent.desk_bell_tail`, plays `minecraft:note/icechime` at pitch 0.794 and a quarter of the volume 3 ticks later, so the note rings on. No new sound file. Heard across the hall: fixed range 160.
- **Kept apart from the lift's bell**, which is the deep church bell at pitch 0.6. No other thing on floors 1 or 19 may use the `note/bell` sample.
- **Light:** at the stroke a thin cream ring runs out from it over the counter, 3 blocks wide, 10 ticks.

### Who is only furniture, and who will stand
Hunters come from behind, so every sign has to show from behind. All of the dead wear a toe tag, in the shape floor 5 fixes: upright, two top corners cut, a round hole, a waxed loop. Here it is drawn 1.5 times as large, 0.45 by 0.7, so it reads from afar. The rule is never broken: **bright brass stands up, green brass never does.**

| | The settled (furniture) | The Waiting (monster) |
|---|---|---|
| Outline over the bench back | Sunk: head below or level with the back, tipped to one side, or lying down | Bolt upright, head and shoulders clear above the back |
| Hand | In the lap or hanging | Right hand holds a pale ticket up beside the ear; it shows at 30 blocks |
| Feet, seen under the seat | Stretched forward or drawn up, out of sight | Bare heels together under the seat, a bright tag hanging from one toe |
| Tag | Green, still, dull | Polished brass; catches the light with a small glint every 4 to 7 seconds |
| Dust | Grey all over, cobweb from shoulder to bench | Clean shoulders, no cobweb |
| Turned towards | The desk | The desk |

- Coats, hats, crutches and cases lie on empty seats, but never in the shape of a person. No coat over a bench back with a hat on top.
- 22 settled dead on the 32 benches. At least 2 blocks lie between a settled one and a Waiting one, so they are never confused.
- A settled one cannot be hit or moved. Striking it gives a puff of dust and a dry sound, once a second at most.
- A Waiting one can be struck while it sits. The blow counts in full, and its whole group wakes. Looking closely pays.
- The scare is *when*, not *what*: hunters can pick out who will stand, but not the moment.

## 6. Monsters
Three kinds. 1.0 is an ordinary monster of level 101, whose blow is about 12 before armour. The limit here is half of the Surgeon's heaviest blow, 47. The hardest thing on this floor is about 36.

All three show their attacks in the bosses' language, since this is where it is learnt: a red mark on the ground for what comes from above, an orange lane for a run, a gold flash on the hand or weapon for a blow that can be parried.

### The Waiting (12 of them): "watch, then answer"
**Look.** 2.1 tall, thin, a little too long in the arm. A cream hospital gown to the knee under a good dark coat, for they came in from outside. Skin grey (`SKIN`), a linen band tied under the jaw and over the head as the dead were once tied. Under it the face is calm, the eyes shut. Bare feet, the bright tag on one toe, clicking on the tiles as they walk. From 30 blocks: a pale upright shape with a paper slip held up like a question. Four variants by coat colour, hair and hat, so that a row is not one man repeated.

**Behaviour.** Sits until woken (part 7). Rises in 30 ticks and cannot attack before tick 45. Walks a little slower than a hunter, 0.8 of the walking speed, in a straight line; climbs benches in 12 ticks and can be struck freely while it does. At most two strike in the same second; the others circle at 4 blocks.

| Attack | Warning | Reach | Damage | Cooldown | Answer | Parry |
|---|---|---|---|---|---|---|
| Reaching hands | Both arms go back over 16 ticks, gold flash at tick 10, a drawn breath | 2.8, 80 degrees in front | 1.0 | 50 ticks | Parry, or one step back | Yes |
| Fall upon | From 4 to 7 blocks: leans forward on its toes 20 ticks, tag rattles, then drops its whole length forward | 5 long, 1.6 wide | 1.3 | 140 ticks | Side step; it lies 30 ticks before it is up | Yes |

**Numbers.** Health 0.8, damage 1.0, size 0.7 x 2.1. Step height 1.6.
**Sounds.** Rising: a small metal tick, a bench's creak, paper tearing. Walking: bare feet, tag. Struck: cloth and a dull knock. No groans; they are polite.
**Death.** Sits down where it stood, as if back on a bench, folds forward and goes to dust from the head down in 25 ticks. The tag drops, rings on the tiles, and has turned green.

### The Clerk (2): "do not stand still, and come and get me"
**Look.** 2.6 tall and stooped, narrow as a coat stand. Black waistcoat, sleeve bands, sleeves inked to the elbow. In place of a face a small brass window grille, like the one it served behind, with a warm light behind the bars. A ledger hangs open from its neck by two chains and serves as its desk. The right hand ends in a heavy brass date stamp the size of a loaf. From 30 blocks: a black stoop with a lit square where the face should be.

**Behaviour.** Keeps 8 to 14 blocks off and backs away slowly, at half a hunter's walking speed. It never leaves its part of the hall (28 blocks from its window or desk), so it can always be cornered. If a hunter is within 4 blocks for 2 seconds it stops backing and uses the hand stamp. The light in its grille brightens before each attack.

| Attack | Warning | Reach | Damage | Cooldown | Answer | Parry |
|---|---|---|---|---|---|---|
| Rubber-stamp | Stamps its ledger with a thump; a red square 3 x 3 with a brass rim shows under the hunter for 24 ticks, shadow growing; a stamp head 3 wide drops from the dark | 22 blocks | 1.6 | 90 ticks | Leave the square | No, from above |
| Slips | Tears three slips, 16 ticks, a long rip; they fly in a flat fan | 18 blocks | 0.5 each | 110 ticks | Stand between two, or put a bench or pillar between | No, they are paper on the wind |
| Hand stamp | Lifts the stamp to the ear, 14 ticks, gold flash | 2.6 | 0.8 | 40 ticks | Parry: it staggers for twice the usual time | Yes |

The stamp leaves a square of wet ink for 4 seconds that slows (Slowness I) and does no damage. At most two squares at once.
**Numbers.** Health 0.7, damage as above, size 0.7 x 2.6.
**Sounds.** Dry cough on waking, pen scratch while it thinks, stamp thump, page flutter.
**Death.** The light behind the grille goes out, the ledger's chains break, and the body falls apart into loose sheets that drift down for 2 seconds.

### The Porter (2): "use the room"
**Look.** 3.2 tall, 1.6 wide, all shoulder. Brown leather apron to the shins over a canvas jacket, four restraint belts across the chest, boots. His cloth cap is pulled right down and buttoned under his chin, so there is no face at all. He pushes an iron trolley 2.8 long with a sheet strapped over something flat, and a swinging lantern on its front. From 30 blocks: the lantern low down, and a wall of a man behind it.

**Behaviour.** Slow on his feet. He lines the trolley up and runs. With the trolley he runs only along clear lines of at least 10 blocks. Below half health he lets go of it with one last push and fights with the belts.

| Attack | Warning | Reach | Damage | Cooldown | Answer | Parry |
|---|---|---|---|---|---|---|
| Trolley run | Turns to the hunter, wheels squeal, lantern flares; an orange lane 3 wide lies on the floor for 28 ticks; then he goes at 0.7 blocks a tick and does not turn | Up to 40 long | 3.0 (about 36) | 160 ticks | Step out of the lane so that he meets a pillar, bench or wall: he is stunned 60 ticks and takes half as much again | No, the trolley is no limb |
| Shoulder | Draws one shoulder back, 20 ticks, gold flash | 3, 90 degrees | 1.5, throws 4 blocks | 60 ticks | Parry, or step behind | Yes |
| Belt crack (below half) | Swings a belt over his head for 22 ticks, a whistle that climbs | 6 long, 1.2 wide | 2.0 | 70 ticks | Parry, or step aside; close in after it | Yes |
| Last push (once, at half) | As the run, 30 ticks, but he stands still and the empty trolley goes | Up to 40 | 2.0 | once | Step out of the lane | No |

**Numbers.** Health 2.5, size 1.6 x 3.2, not pushed back by blows. A run that meets nothing ends by itself with a skid of 20 ticks. The trolley lies where it stops and is gone in 10 seconds, so the lanes stay clear.
**Sounds.** Iron wheels on tile, heard from anywhere in the hall. Leather. He does not speak.
**Death.** Goes to one knee, unbuckles one belt from his own chest, straps it over the trolley or the ground before him, and stays bowed. Then dust, 40 ticks.

**The family's twist** stays: Grave Hush, hunters heal half as much. It fits a room where nobody may make a noise. Nothing is changed in it; it ends when the floor is won.

## 7. The fight, minute by minute
16 monsters: 12 Waiting, 2 Clerks, 2 Porters. That is 16.0 ordinary monsters' worth of health in all.

| Group | Who | Where | Wakes when |
|---|---|---|---|
| 1 | 1 Waiting | Row z 29, x -6, beside the runner | A hunter is within 7 blocks |
| 2 | 3 Waiting | Row z 19, x 6, 11 and -6 | A hunter is within 9 blocks and group 1 is down |
| 3 | 2 Waiting, 1 Clerk | Row z 14, x -18 and -22; the window at (-37, 7) | A hunter is within 11 blocks of either, and group 2 is down |
| 4 | 1 Porter, 1 Waiting | Trolley bay (37, 7); row z 0, x 18 | Group 3 is down to one, or a hunter comes within 10 blocks of the bay |
| 5 | 4 Waiting, 1 Clerk | Front row z -15, x -11, -6, 6 and 11; behind the desk | **The bell** |
| 6 | 1 Porter, 1 Waiting | The east ward doors (34, -50) | Group 5 is down to two |

**Rules**
- Striking any sleeper wakes its group at once, whatever the table says.
- Never more than 6 awake. If a group would go over, those left over sit with their tags swinging and stand one at a time as others fall.
- Nobody has to be hunted for. If nothing has been awake for 25 seconds and hunters are off the landing, the nearest sleeping group stands and comes. For group 5 that means the bell rings.
- Everything has a place it goes back to if it gets nowhere for 6 seconds, so nothing stays stuck.
- **Three or four hunters:** one more Waiting in group 2 (x -11) and one in group 5 (x -20): 18 in all, up to 8 awake. Two hunters: no more monsters, but two groups may overlap up to 8.

| Time | What happens | What it teaches |
|---|---|---|
| 0:00 | Gate opens. The machine clacks out a ticket. All quiet but the clock | The view, the way, one number to remember |
| 0:20 | Group 1. One figure, alone, at the best-lit seat, bright tag at eye height from the stair | What a sleeper looks like; that they stand; a slow blow to parry |
| 0:45 | Group 2, seen from the runner before it moves | To pick them out from the settled dead; to fight several and use the benches |
| 1:30 | Group 3. A thump from the left, a red square underfoot | Red on the ground means move; some must be gone after |
| 2:20 | Group 4. Wheels in the dark on the right, a lane down the cross aisle | The room is a weapon: pillars stop him |
| 3:00 | A breath. The front row sits in plain sight, tags bright, and does not stand | Dread. Hunters may strike first, and the bell answers |
| 3:15 | **The moment.** Group 5 | See part 8 |
| 4:00 | East doors burst open, group 6. The forecourt gives him long lanes; the desk towers and pillars stop him | Everything so far, together |
| 4:40 | Won | |

Aim: 4 to 5 minutes alone. The fight itself is about 65 good blows at 3 to 5 for an ordinary monster.

**The room joins in:** benches slow the Waiting and stop slips; pillars stop the Porter; the cross aisle and forecourt are his lanes; the Clerk's squares push hunters off the safe spots.

**When it is won:** two seconds of quiet. The board turns all five wheels to 00001. The windows grow a little brighter, the clock starts again, the ticket machine clacks. The lift's lamp lights over the porch. The settled dead sit on.

## 8. The moment: the bell rings by itself
**Trigger.** Groups 1 to 4 are down and a hunter is north of z -20. Or: one of the front row is struck. Or: nothing has been awake for 25 seconds. Once a fight, for everyone at the same time.

| Second | Seen | Heard |
|---|---|---|
| 0.0 | Dust in the window light stops falling and hangs | The clock's tick stops in the middle. Background gone within half a second |
| 1.5 | On the empty counter the bell's button goes down. No hand. A cream ring of light runs over the wood | **The note**, once, D6, through the whole hall |
| 2.0 to 3.6 | A shiver goes through the benches from the desk to the lift: every tag, bright and green, swings on its string, row after row, 4 ticks apart | Tags chiming very softly, going away behind the hunter |
| 3.6 to 5.4 | The number board turns, each wheel once right round, one after another, 7 ticks each, and stops at 48113, the number on the ticket | Five heavy clacks |
| 5.4 to 6.4 | Nothing | Nothing. The longest second on the floor |
| 6.4 | The front row lifts its heads together. The four tickets fall | Paper |
| 6.8 to 8.3 | They stand, turn round and look at the hunter. Behind the counter a lit grille comes up slowly | Benches creak; a dry cough |
| 9.0 | First steps | The background comes back, lower, with a pulse in it |

- Hunters keep full control throughout. If someone strikes at any point after the note, the group goes on from 6.4 at once.
- **The number.** Floor 5 gives the whole hospital one count, five digits, in order of death. Its last drawer is 48112, and hunters come after. So the ticket always says **48113**: next. The party shares it. It shows on the machine and its ticket; nobody needs to pick anything up. Until the bell the board says 48112. At the end it says 00001, the number floor 5 keeps for the king.
- The dead in this hall wear 47900 to 47999, with the plain line punched below, as on floor 5. Floor 5's drawers with those numbers should stand empty: their owners are still up here, waiting.
- The System says nothing here. The board says it.

## 9. Sound and air
- **Background.** A slow clock, one tick every 2 seconds (`block.note_block.hat`, pitch 0.5, very soft, from the clock). Under it a low room tone: `ambient.soul_sand_valley.loop` at 0.25 volume, pitch 0.7. Now and then, 20 to 40 seconds apart and always from somewhere without a sleeper: a page turned, a bench settling, one cough.
- **Never** a false version of the rising sound. The metal tick followed by a creak always means that something is standing up.
- **Particles.** Dust falling through the window light, thin, only near the windows and within 24 blocks of a hunter (`white_ash`, 2 a tick at most). A few loose slips drift along the vault. Nothing on the ground that could hide a mark.
- **Fog.** Cream grey `#4a4740`, from 70 to 150 blocks, so the board stays clear from the lift and the vault's corners go soft.
- After the bell the fog comes in to 55 and 120 for the rest of the fight and goes out again on the win.

## 10. Building notes
**Blocks,** all hollow behind what is seen:

| Part | About |
|---|---|
| Floor, 2 layers, and the landing's skin | 22,000 |
| Outer walls, 2 layers, with window boxes | 30,000 |
| Vault, ribs and gallery roofs | 17,000 |
| Galleries, pillars, panelling | 12,000 |
| Records wall, desk's blocks, doors, porch | 9,000 |
| **All** | **90,000** |

Well under the limit of 250,000, and in the range the built halls were drafted at (60,000 to 100,000), which are laid in slices during the ride.

**Can be used as it is:** `Sculpt` materials and boxes, `SculptHalls` as the pattern for shapes, `Halls` for turning materials into blocks and laying them in slices, `HallProp` for the hall's carved parts with one state for the whole hall, `Ride.stand` for the car, `DeepMood` for light, `DeepBoss.mark` for red marks and `swing` for blows that can be parried, `Floors.hold`, `Fx`. All of these wait for the shared base; names may change there.

**New in code:** three monsters; a sitting and rising pose; the number wheels and the ticket; the wake rules.

**Hard parts**
1. *The hall's state is one number.* It has to hold which step of the moment is running (4 bits), whether the doors are open and whether the floor is won. The board's three numbers follow from that. The client works out the rest from the ticks since the state changed.
2. *Sitters and seats must agree.* Seats are one table (row, x, settled or group). The builder, the carved rows and the monsters all read it. A test checks that no settled one is within 2 blocks of a Waiting one.
3. *Finding a way round benches.* Give the benches a real wall one block high and the monsters a step of 1.6; do not rely on path finding between the rows.
4. *The Porter's run.* Check the lane against pillars, benches and walls before it is shown, so the lane drawn is the lane run, and it ends where he will hit.
5. *The windows with shaders.* Cream light can go white. Look at one window with Complementary Reimagined before building all ten.
6. *The Hush.* The bell must be the only sound at its second. The base has to let a floor stop its background at once.
7. *Tags at 30 blocks* are smaller than a pixel. The glint is a small drawn star that keeps a least size on the screen.

**Order:** shell, floor and lift view, picture. Benches, settled dead, belongings, picture from the lift. Desk, wall, board and bell, picture. The Waiting with groups 1 and 2. The Clerk, the Porter, groups 3 and 4. The moment, groups 5 and 6, the win. Sound, dust, fog. Pictures with and without shaders.

**To check when built:** one hunter with keyboard only can win without a jump; a hunter who runs straight to the desk meets no more than 6; no lane ends in the lift porch; nothing can be stuck behind the desk; frame rate from the lift door, the widest view.

## 11. Choices made
For the owner to change; each stands alone.
1. **Bright tag stands, green tag never does.** The signs are easy to see on purpose. Make them fainter for a harder scare.
2. **The ticket and the board.** The ticket is always 48113, one after the last of the dead. The bell calls it; at the end the board shows 00001, for the First Patient.
3. **The bell:** an oversized brass desk bell with one notch in its rim, and the note D6, struck once. Floor 19 repeats both.
4. **Stale daylight** from false windows as this floor's own light.
5. **Three kinds, no elite:** the Waiting, the Clerk, the Porter. Names are placeholders.
6. **The landing is 3 blocks up,** so hunters look down over the benches before they walk among them.
7. **16 monsters, 4 to 5 minutes, heaviest blow about 36.** Gentle for level 101 because it is the first.
8. **Sleepers may be struck first,** and that blow counts in full.
9. **Grave Hush stays** as it is.
10. **The east doors open on one curtained bed,** a glimpse of floor 2.
11. **The small benches** in the south-east corner. Nothing happens there. Leave them out if they are too sad.
12. **The dead are quiet and polite.** No groans on this floor.

## 12. As built (2026-12-24)
Code: `Floor01.java` (room, fight), `Floor01Mobs.java`, `Floor01Shapes.java`, `client/Floor01Art.java`, `assets/floor01/`. 45,245 blocks, 8,913 boxes in 16 shapes.

**For floor 19.** `Floor01.bell(SculptProps)` carves the bell at the shape's origin, `Floor01.strike(stage, prop, x, y, z)` rings it, `Floor01Art.bell(pose, since)` moves it. Sounds: `Floor01.BELL` (`floor01:desk_bell`) and `Floor01.BELL_TAIL` (`floor01:desk_bell_tail`), not `solo_leveling:descent.desk_bell`.

**Where it left the plan**
- The counter is 1.05 high, not 1.4, so the bell is seen from the benches. The clerk behind it still folds away below it.
- The middle aisle is 9 wide. The vault is a wide barrel cut by one across each bay. The room is 92 wide, walls and window lights included.
- No trapdoor panels on the lower walls: carved stone courses instead. The windows have no air gap.
- The Porter runs only down a clear lane of more than 10 blocks; below half health he lets his trolley go once and fights with a belt.
- A struck sleeper wakes its whole group.
- The clerk by the window sleeps in front of it, not behind the grille.
- When nothing has moved for 25 seconds, the next group comes by itself.

**Not seen in the game yet:** the fight itself (timing, path finding, damage, the last wave through the east doors), the sound, the light and fog, the glint under the seats at a distance, shaders, frame rate.

## 13. Mob overhaul (2026-12-25)
Built after `docs/MOB-OVERHAUL.md`, section 4. Compiled only: nobody has seen it in the game. Every number below is a choice the owner can change.

**The Waiting**
- *New attack, three together.* One spreads its arms (gold flash on both hands at tick 12) and shuts them at tick 19. A parry or a step back ends it. If it catches, a second one takes the other arm and a third walks up beside the hunter, raises one hand (flash at tick 26) and brings it down 34 ticks after the catch: 1.5 of a usual blow, thrown three blocks, one stack of Rot.
- It needs three Waiting awake close together. A friend's hit on the first, or staggering or felling either of the two who hold, frees the hunter. Alone, a hunter can still parry the catch and the last blow. After a try, landed or not, those near by leave it for about 11 seconds.
- *New movement.* Those after the same hunter share the sides out, a third of a circle apart, and come in from there facing the hunter. Two strike at once, the rest go slowly round at 4.7 blocks. After its blow each steps back into the ring for nearly two seconds. If a bench or wall is in the way it finds a path.
- Falling upon someone now throws them back too.

**The Clerk**
- *New attack, the page.* It stamps its ledger, rips the page out and sends it across the floor: a form with a red ring, 2.7 blocks to the edge. After 24 ticks, and every 16 ticks after that for five times, paper stands up all over it and cuts whoever moved less than about a block since the last time: 0.35 of a blow and one stack of Bleed. Keep walking and it does nothing. One page a clerk, gone when the clerk falls.
- *New movement.* When someone comes within 8 blocks it goes to the nearest place behind a pillar or the desk where they cannot see it, never past them, and stamps from there. With no such place it steps backwards, still facing them. It can be cornered as before, and still never leaves its part of the hall.
- The great stamp's square is a third wider, 4 blocks, drawn so, with the shared splash 1.5 blocks beyond; so is its ink. It throws people out from its middle. Half of the stamps go to whoever stands furthest off.
- The slips push a block back.

**The Porter**
- *New attack, picked up and thrown.* He shoves the trolley aside with his hip and spreads his arms (flash at tick 14, catch at tick 21, can be parried). He lifts the hunter over his head for 36 ticks and turns: to another hunter within 15 blocks if one is in the open, else to the longest clear lane. He throws them ten blocks, then runs the trolley after them if the way is clear, with the usual orange lane and its full 28 ticks of warning. A friend's hit frees the hunter. At most once in 14 seconds. He does it without the trolley as well, then with no run after it.
- *New movement.* Once in each run, if the hunter has stepped out of the lane, he locks the wheels, swings round and shows a second lane for 22 ticks, then goes again. Meeting a pillar on the second leg still stuns him. If there is no room to turn, he runs on as before.
- **Lowered:** the shares of his heaviest blows were set for the old, small attack number and would now have killed outright. Trolley run 3.0 to 1.8, belt 2.0 to 1.5, last push 2.0 to 1.6.
- Lanes keep their width, 3 blocks: they are not circles, and the drawing already shows what is hit.

All old pushes go through `Fight.throwBack`. The trolley throws people on along its lane and out to the side they stood on.

**Not checked:** all of it in the game, above all whether three Waiting find their places between the benches, how the clerk's hiding places work out, how a carried hunter looks above the trolley, and the poses.
