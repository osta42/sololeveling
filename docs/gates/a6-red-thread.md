# Gate a6: The Red Thread

Rank A. Lord: the Threadbound Bull. 164 blocks across. Planned 2026-12-26. **Where the build differs from this plan: section 18.** Drawing: `a6-red-thread.svg` / `.png`, drawn by `tools/GatePlanA6.java` from the maze the game itself uses. Look: `tools/GateConceptA6.java`, picture `docs/shots/gates/worlds/a6-red-thread.png`. Everything here is Claude's default, for the owner to change (section 17).

**How to read the numbers.** Places are (x, z) from the great needle: x grows east, z south. y 0 is where feet stand in the maze. 20 ticks are one second. Health and power are multiples of an ordinary monster of the gate's level (power 1.0 is that creature's usual blow).
## 1. In one paragraph
A white sky without weather, and a sun like a coin behind paper. The hunters stand on a terrace, and below them a maze of hedges goes on until the mist takes it. Everything is green and grey. One thing is not: a red thread. It hangs from needle to needle, each needle as tall as a tower, and it lies on the ground down there, and it knows the way. Somewhere in the hedges something heavy is walking. Long ago somebody small went for a walk here with a toy bull on a string. The bull was told to follow the thread. Then the other end was let go of. He has followed it ever since, round and round, and he has grown on the way, patch by patch, and the maze has grown round him so that there would always be more way to go. He still does the only thing he knows: where the thread lies, there he runs. So lay it where you want him.

**Told by things only.** Wooden wheels stand on his hoofs' axles, and there are no wheels. The needles, buttons and quilts are a child's. In the blind corner lies one small wooden wheel (section 13).
## 2. The heart: lay the thread, and he runs along it
**The ball.** A ball of red yarn as big as a head, glowing, always in the same place in each clearing. Whoever walks over it (or uses it, or strikes it) has the loose end. From then on the thread lies wherever they go.

1. **It lies exactly where they walked,** in steps of two blocks: at most 24 steps, 48 blocks. A red spark at the holder's feet shows that they still have it. It ends when it is used up, after 10 seconds, or when the holder is struck down.
2. **He comes.** The whole thread lights up, the ground shakes, yellow edges show how wide he is (3.4). Then he runs along it from its beginning to its end, faster than anyone, round every corner of it, and through everything on it.
3. **What stands on it is run down:** in a clearing, every creature he meets loses 45% of its full health (a great one 15%) and lies flat for 60 ticks, open, taking a quarter more. A hunter in the way pays too (power 1.0). Hunters who laid it only have to step off.
4. **What stands beside it stops him.** Two standing stones in each clearing, four in the heart. Lay the thread close round one (within 2.3 blocks) and he takes the corner too tight: his horns are in the stone.

Before the Lord has risen it is still him, seen for the length of one run: he bursts out of the maze where the thread begins and is gone where it ends. He cannot be hurt then and hunts nobody: he only follows. In the heart, and in a hunt, he is there himself, and a stone means an opening.

One act, taught in the first clearing with three small creatures, and the key to the last fight. Nobody has to use it. Without it the gate can be won; it is longer.
## 3. The place
`room()` x -82..82, y -8..62, z -82..82. `entry()` (0, 12, 73). `heart()`, `chest()` (0, 0, 8). `fallBelow()` -6. `sight()` 14. Blocks may not be dug.

| Mark | Area | Where (arrangement 0; 1) | Free ground | Purpose |
|---|---|---|---|---|
| T | **The Terrace** | (0, 73) | 27 x 12, y 12 | Arrival. Pale stone, a maze laid into the floor, a balustrade, urns, a shut iron garden gate behind. Eye 13.6 up, hedges 7: one looks over all of it to the great needle. Stairs 7 wide down to the maze |
| A | **The Button Court** | (-40, 35); (40, 35) | 27 x 17 | Round flower beds shaped like buttons with four holes, a dry basin |
| B | **The Toy Lawn** | (-45, -20); (45, -30) | 17 x 27 | Wooden blocks as large as sheds, skittles: cover |
| C | **The Patchwork** | (0, -45); (-45, -30) | 27 x 17; 17 x 27 | The ground is a quilt of moss, wool and leaves in dull colours, sewn at the edges |
| D | **The Blind Corner** | (45, -10); (-45, 20) | 17 x 27 | Side way. Overgrown, dark, needles broken off. Room for the guest |
| E | **The Needle's Eye** | (0, 0) | 47 across, eight-sided | The Lord's ground. Short grass, a round path, four standing stones 14 from the middle, the great needle in it, 34 tall |

**Real blocks:** hedges of spruce and azalea leaves over a core of moss, 7 high and 3 thick; grass; paths of smooth sandstone and calcite; stone, urns, balustrades, toy blocks of planks. Carved: needles, thread, buttons, skittles, the maze beyond the maze, all creatures.
**Light.** Green and grey, soft, without shadows. The thread is the only red thing in the gate, and the brightest. **Warnings are yellow** (`0xFFD040`), because orange is too near the thread.
**Seen from afar:** the thread hangs from needle to needle (one at the terrace, one in each clearing, the great one) at 17 to 30 blocks, thick as an arm, glowing: from anywhere one looks up and sees which way it goes. On the ground it is as thick as a wrist and shows the way to walk.
## 4. The maze, and how it moves
13 by 12 cells of 10 blocks: 7 to walk in, 3 of hedge. It is one drawing (`GateA6Maze`) which the place, the thread, the creatures, the Bull and the plan's picture all read. So nobody can ever be shown, or take, a way that is not there.

**What may move:** only hedges with plain maze on both sides. Rim, clearings, corners and the heart never do. A hedge that can move stands on bare earth and not on grass: one can learn to see it.
**A shift** every 36 seconds while hunters are in the maze and nothing larger is going on:
1. All hedges rustle; four or five **sink** (21 ticks), at least one of them where a hunter can see it.
2. 60 ticks later as many others show a yellow line on the ground, rustle for 40 ticks, and **rise**, a layer every 3 ticks.

**The rules that make it safe,** each checked in code every time:
- **Never the only way.** A hedge is chosen to rise only if, with it shut, every cell can still be reached from every other. What sinks sinks first, so there is never a moment without a way.
- **Never on anybody.** If a hunter or a creature is within 1.5 blocks of where it would stand, it waits. If one steps in while it rises, it sinks again at once and is given up.
- **Never round anybody.** No hedge rises that would leave a hunter's cell with a single way out.
- **The thread is always right.** It is laid anew the moment anything moves: from the terrace through the clearings still to be cleared to the heart. Whoever follows it comes to the end.

On top of the hedges nobody stays: after a second the twigs give way and set a hunter down in the lane beside, unhurt.
### The Bull always finds his way
He never uses the game's way-finding. He asks the drawing for the next cell, twenty times a second if need be, and walks from middle to middle. After any shift the next question has the new answer. Lanes are 7 wide, he is 3.4. The other creatures use the game's way-finding inside a clearing and the drawing between cells.
### Two arrangements
Two different mazes with different clearings, side way and gate, not a mirror: see the drawing. In 0 the heart opens to the north, in 1 to the west.
## 5. Air, light, sound
Dome: milk white at the horizon, grey-green above. Low sun in the north-west. Mist from 60 blocks, 210 at most. **Twist darkness:** late dusk, blue-green, sight 26; the thread is the lamp. **Time limit:** the sun goes down as the time does. **Red gate:** the sky the brown-violet of an old bruise, the sun dark; the thread stays what it is.
Sound: hardly any. Leaves, a creak of wood, and hoofs, far off, from where he is.
## 6. Creatures: what else was lost here
Nothing here is wild. They are things somebody dropped in the maze and never came back for. They follow the thread too, but they do not know what for.

**24 in all** in a purge for one hunter, 5 on the side way besides; at most 6 awake.

| Kind | Job | Health | Damage | Speed | Body |
|---|---|---|---|---|---|
| **Moppet** | flank, pounce | 1.0 | 1.0 | .29 | 0.8 x 1.8 |
| **Snips** | charge, cut | .9 | 1.0 | .27 | 0.9 x 2.3 |
| **Pincushion** | shoot | 1.1 | .9 | .20 | 1.2 x 1.3 |
| **The Pleacher**, great | guard, ground | 6.0 | 1.3 | .21 | 2.2 x 4.7 |
| **The Distaff**, great | whirl, pull | 5.0 | 1.1 | .28 | 1.4 x 4.3 |
## 7. Each of them
**Moppet.** A rag doll as large as a child, undyed linen, wool hair, one arm longer. Asleep it sits against the hedge with its head on its chest. It runs on all fours, never straight: always round to the back. *Pounce* (warning 15, crouches, line 6 long): power .8, parry: 45 open on its back. *Flail* (12): both arms round, 2.8 all round, .6, twice.
**Snips.** Garden shears that walk like a heron: two blades for a beak, the handles are its legs. *Snap* (13): 3.4 before it, .9, parry: blades jammed, 45 open. *Cut* (20, lane 9 x 1.8): runs through with open blades and shuts them at the end: .8, Bleed; parry: it falls over its own legs, 50 open.
**Pincushion.** A round velvet cushion on four stub feet, grey-green, full of pins with glass heads. Keeps 8 to 12 off, hops back. *Volley* (18, five lines in a fan, 12 long): .5 each, Bleed on the first. *Bristle* (16, ring 2.6) when somebody is near: .7 and thrown 3; after it 40 open, its pins are out and it is bald.
**The Pleacher.** Whoever lays hedges lives long and grows like them: a tall bent figure woven of living withies, a billhook as long as a man. It walks along the hedge, one hand in the leaves. *Bill* (22, lane 6 x 2.4, down): 1.3, parry: 60 open. *Stakes* (24): five stakes come up one after another towards a hunter, 1.6 each, 5 ticks apart, .9. *Lay* (26, once below half): a low hedge of withies rises round it in a ring of 4: 1.0 to whoever stands in the ring; it heals nothing. After Stakes 40 open.
**The Distaff.** A spindle as tall as a lamp post, a coif of raw wool, no face, one iron point to stand on; long thin arms draw a thread out of its own head, pale, never red. *Whirl* (20; the way is shown): spins 60 ticks along a curve round its hunter, 2.3 wide, .7 no oftener than every 20 ticks; parry: it topples, 60 open. *Yarn* (18, line 14): pulls a hunter 8 blocks to it, .4; parry: it is pulled over itself, 45 open. *Bobbins* (28): three rings 1.8 under and beside hunters, .9.
## 8. The way there: purge
`areas()` is 6: two groups in each clearing, 13 blocks apart.

| Group | Who | Where | Wakes |
|---|---|---|---|
| 1 | 3 Moppets, 1 Snips | A, near half | a hunter within 11 |
| 2 | 2 Pincushions, 2 Snips | A, far half | group 1 down to one, or within 9 |
| 3 | 3 Moppets, 2 Pincushions | B, first half | within 11 |
| 4 | **the Pleacher** | B, second half | group 3 down to one, or within 9 |
| 5 | 2 Snips, 2 Moppets, 1 Pincushion | C, first half | within 11 |
| 6 | **the Distaff**, 2 Moppets, 2 Pincushions | C, second half | group 5 down to one, or within 9 |
| 7 | 2 Moppets, 2 Snips, 1 Pincushion | D | within 11 |

Clearings can be cleared in any order; the thread leads to the next that is not clear. The ball lies in each clearing and comes back 30 seconds after it was used, as long as anything stands there. When the six are down the heart's gate sinks and the thread goes on through it. The Lord rises when a hunter is within 26 of the heart: he has stood behind the needle the whole time with his nose on the thread. If nothing has been awake for 25 seconds and somebody has left the terrace, the nearest group wakes.
## 9. Hunt and hold
**Hunt** (groups 1, 3, 5, 6; the gate open from the start). The Bull sets out from the heart at once and walks through the maze to the hunters, by himself, the whole way. He is heard before he is seen. He fights where he finds them: lanes make his Charge deadly and short, for it ends in a hedge (40 open). In the clearings the ball lies ready and two stones stand: **that is the trap.** After 25 seconds, or a tenth of his health, he turns and walks off to the farthest clearing, at a trot, and comes again; he can be followed and struck. At phase 2 he runs home to the heart, the thread leads there, and he stays.
**Hold** (5 waves, 6 in a red gate). `anchor()` (0, 0, 0): **the foot of the great needle.** The crowd wants to cut the thread there. From the terrace a straight lane stands open to the heart. The hedges stand still. They come out of the hedge at the heart's rim, 30 ticks of warning, from two sides, then four. The ball lies there from the second wave on: 45% to all that stand on it, once a wave. After the last wave the Bull comes out of the north.

| Wave | Creatures | Wave | Creatures |
|---|---|---|---|
| 1 | 3 Moppets, 1 Snips | 4 | 2 Moppets, 2 Snips, 2 Pincushions |
| 2 | 2 Snips, 2 Pincushions | 5 | the Pleacher, 2 Moppets, 1 Pincushion |
| 3 | 3 Moppets, 2 Pincushions | 6, red | the Distaff, 2 Snips |
## 10. Twists
**Darkness** and **time limit:** section 5. **Double elites:** a second Pleacher and a second Distaff, each waiting for the first to go down. **No natural healing:** as it is. **Burst on death:** the base's blast, with wool.
## 11. The Threadbound Bull
**Look: the drawn figure** (`bull()` in the concept). Four-legged, 7.6 blocks to the hump, 11 long. Patches of old cloth, brown, black and moss green, sewn with red. Where a seam has given way, wool looks out. One brass button for an eye, with a dull light behind it; where the other was, a cross of red stitches. Horns as wide as a gate, wound with thread. A ring in the nose, and through it the thread. Four wooden blocks for hoofs, with the stubs of axles. A cord for a tail. From 40 blocks: two horns and a hump with a line running to them. Hitbox 3.4 x 6.4.
**Manner.** Not angry. He goes where the thread goes, and hunters are in the way. When he stands still he noses along the ground for it. `GateLord.lord(Rank.A, 1.6, .27)`: health is rank A's ceiling, so the fight is long by what happens in it. Bar red. `throwing()` 6. In the heart he stays within 20 of the needle, 6 to 9 from his hunter, never the same attack three times.
### Attacks
| # | Attack | On | Warning | Reach | Power | Rest | Answer | Parry |
|---|---|---|---|---|---|---|---|---|
| 1 | **Hook.** One horn, then the other | 1 2 3 | 16 ticks; second 15 later | 7, 130 deg | .7, .8 | 45 | Parry both, or back off, or stand at his flank | Each. Both: 45 open |
| 2 | **Charge.** Straight ahead | 1 2 3 | Paws the ground three times, yellow lane, 34 ticks | up to 36 x 3.4 | 1.3, thrown 6 | 130 | Out of the lane. **A stone in the lane: 90 open.** Hedge or needle: 45 open | Yes: he runs past |
| 3 | **Stamp.** Up on his hind legs, and down | 1 2 3 | Rears, ring 4.6 before him, 26 ticks; then a second ring band 4.6 to 8, 12 ticks later | rings | 1.2; .7, Dent | 160 | Back off twice, or out and then in | No |
| 4 | **Follow.** Along the laid thread | 1 2 3 | The thread lights up, 30 ticks | the thread, 3.4 wide | 1.2, thrown 6 | when laid | Section 2. **A stone close by: 90 open** | No |
| 5 | **Hedges.** He bellows, and two hedges rise across the heart, or change places | 2 3 | Yellow lines, 40 ticks | 3 x 11 each | - | 420 | Cover, for a while: he runs through them, and what he runs through sinks | - |
| 6 | **Toss.** Head low, scoop, and a hunter hangs on his horns | 2 3 | Head to the ground, 22 ticks | 5.6, 80 deg | .5; held 40 ticks; then .8, thrown 9 | 240 | Back off, or aside. Held: another's blow frees them, and he is 60 open; alone, two blows | Yes: 50 open |
| 7 | **Pulled Tight.** Every thread that lies about is drawn tight at knee height | 2 3 | The lines glow yellow and hum, 34 ticks | 1 to each side of a line | .9, thrown 3, Unmoored | 260 | See where they lie, and stand between | No |
| 8 | **Winding.** He swings the thread round himself, near, far, near | 3 | Rings of yellow, 32 ticks; then every 24 | bands 3.4 to 9, 9 to 15, 3.4 to 9 | 1.0 | 400 | Out, in, out. After it: **80 open, 25% more** | No |

**The ball in this fight.** It hangs from his nose ring, falls off after his Hook, Stamp and Charge if none lies there, and rolls 8 blocks. 20 seconds after it was used he drops the next. He follows a laid thread as soon as he is free, even while the holder still has the end: he runs after them, along every bend.
**Stones** break when he is stopped by them and stand again after 40 seconds. So the same corner does not work twice in a row.
**Lines** for number 7: where he charged in phase 2 and 3 a thread stays, four at most, 25 seconds each.
### Phases
- **1. He follows.** 1 to 4.
- **2. The hedges come in** (turn, 60 ticks). He throws up his head and pulls, and all over the maze the hedges bow to him. Two of four rise across the heart, from 8 to 19 from the needle. New: 5, 6, 7.
- **3. He comes apart** (turn, 80 ticks). The seams go, wool drifts over the grass like snow, he is thinner and quicker and does not notice. New: 8. **And he can be bound:** the great needle's foot glows red. Lay the thread once round it (300 degrees, within 9) and he winds himself up on it: **140 ticks open, 25% more.** Once every 50 seconds.
- **If hunters leave the heart:** he stamps, and the ground under them answers (rings of 1.9, .9). Nobody shoots him from the lanes for nothing.
- **Red gate:** Winding has a fourth band, three hedges instead of two, a sixth wave, the guest in the Blind Corner (0 `mowziesmobs:ferrous_wroughtnaut`, 1 `cataclysm:kobolediator`; without the mod a second Pleacher or Distaff).
- A party can share out: one lays, the others wait at the stone.
## 12. The end: the hedges sink
420 ticks. Nobody can be hurt.

| Seconds | What is seen | What is heard |
|---|---|---|
| 0 | The thread goes slack, everywhere at once. He stands, noses for it, does not find it. He lies down like a calf | Wood creaks, then nothing |
| 3 | From the needle outward the hedges sink into the ground, ring after ring, quietly. Grass and small white and blue flowers where they stood. The needles go down with them | Leaves, like rain going away |
| 5 | Where he lay stands a toy bull as high as a knee, patched, a brass button for an eye. It has three wheels (four, if somebody brought the other) | One small knock |
| 8 | The mist lifts. There is no maze beyond the maze either. It was a meadow, and not even a large one; low hills behind it | Wind in grass, the first bird |
| 14 | The thread lies there in one straight line, from the toy to the terrace. It is not far. It never was | - |
| 16 | The garden gate behind the terrace opens by itself. Evening sun, warm and low | The gate |
| 21 | It stays evening until the hunters go | birds; the chest |
## 13. The thing to find
**A small wooden wheel** with a red rim, in the Blind Corner, half in the grass behind the broken needle. Used, it rolls a little way by itself and lies down, and `stage.find(hunter)`. If it has been found, the toy at the end stands straight.
## 14. The gate stone, and sound
`stone()`: `MOSS_BLOCK`, `SMOOTH_SANDSTONE`, `SPRUCE_LEAVES`. Colour `0xE0182C`. `drift`: one red thread that hangs through the ring and is drawn in, a hand's breadth at a time. `dress`: leaves round its foot.
Sounds are the game's own: hedges `block.azalea_leaves.place`, `block.grass.break` 0.6, `block.rooted_dirt.break` 0.5; hoofs `entity.camel.step`, `block.wood.step` 0.5; the thread `block.note_block.harp` very low, a single tone when it lights up; Hook `item.trident.throw` 0.5; Charge `entity.ravager.step`, `entity.horse.gallop_wood` 0.5; Stamp `item.mace.smash_ground_heavy`; stone `block.stone.break` 0.5; bellow `entity.cow.ambient` 0.45 with `item.goat_horn.sound.6` 0.5; Pulled Tight `item.crossbow.loading_middle` 0.6; Moppet `block.wool.*`; Snips `entity.sheep.shear` 0.7; Pincushion `entity.arrow.shoot` 1.6; Pleacher `block.mangrove_roots.*` 0.6; Distaff `entity.fishing_bobber.retrieve` 0.7.
## 15. For the builder
- **Blocks, about 100,000** of 200,000. A shift sets at most 1,500, over two seconds.
- **Files.** `GateA6Maze` (the drawing, plain Java), `GateA6Place` (blocks; one hedge as blocks), `GateA6Hedges` (server: shifts, the heart's hedges, the ending's sinking, the thread on the ground), `GateA6Trail` (the laid thread), `GateA6` (plan, groups, waves, ending), `GateA6Creature`, `GateA6Creatures`, `GateA6Elites`, `GateA6Bull`, `GateA6Round` (his run before he has risen), `GateA6Shapes`, `GateA6Bodies`, `client/GateA6Art`, `client/GateA6Poses`, `assets/gatea6/`.
- **The thread as things.** A prop's state is one number. The way: 12 steps of one cell in 2 bits each, so four or five props show it all. The laid thread: six steps of two blocks, 5 bits each for the direction, so four props show 48 blocks. The server keeps the same rounded steps, so he runs exactly on what is seen.
- **If time is short,** leave out Lay, then Pulled Tight, never the ending.
## 16. To check, and what the base lacks
1. Is it understood that walking over the ball picks up the thread? If not: a line of text at the first.
2. Frame rate over so many leaves, from the terrace.
3. Does a hedge that sinks under fire of particles read as sinking? Blocks can only go layer by layer.
4. Does he feel heavy at this speed along tight corners?
**The base lacks:** a block that moves smoothly up and down; a thing whose colour or length can be given besides one number.
## 17. Choices made
1. **He is a toy.** It explains the thread, the patches and why he follows, and nobody has to say it.
2. **Hunters hold the thread, not he.** The trap is a path one walks oneself: skill, not a lever.
3. **The same act in all clearings and in the last fight.**
4. **The thread is always right.** A maze that lies is only tiresome; this one moves, but shows the way. The danger is on the way.
5. Lanes 7 wide: he must fit, and a fight must.
6. No topiary beasts: gate a2 has them.
7. Red belongs to the thread alone; warnings are yellow; no blood, no red cloth on anybody.
## 18. As built
2026-12-26, branch `claude/gate-a6`. Everything in sections 2 to 14 is there unless it is named here. No game has run it yet.

**In numbers:** about 87,000 blocks; 8,200 boxes in 17 shapes (11 things, 6 creatures); 31 creatures in a purge, 25 in a hunt, 24 in five waves of a hold; the Lord's eight attacks and three phases; purge, hunt and hold in both arrangements. The strength is the base's: health and attack are held to rank A's ceiling when a creature is put down, and nothing here raises them later. Loot is `GateSpoils` only.

**Checked without a game** (`tools/gate-preview/run.sh a6`, its own lines in `tools/gate-preview/gates/a6.txt`, and small programs that are not kept):
- **The shifts:** both arrangements, 40 mazes each, 20 minutes each, 2,640 shifts with 13,200 hedges risen, while a hunter walks about and the Bull goes from place to place. After every single one each cell could still be reached; nobody was shut in; a body as wide as his went 4,668 ways without once standing in a hedge or being stuck. (The rules of `mayRise` and `towards` were written out again for this, on the game's own `GateA6Maze`.)
- That check found one fault, now mended: the corner cells of the eight-sided heart have their middles inside a hedge. No way leads through them any more, and one who stands there is met further in (`GateA6Hedges.mid`).
- Every group can be walked to in every clear and arrangement, and the heart as soon as its gate has sunk.
- Tick by tick in all 72 rolls (3 clears, 6 twists, red or not, 2 arrangements), with nobody in the gate: six shifts, after each the drawing and the blocks agree; a thread laid in the first clearing, his coming, run and going (purge and hold); his eleven other acts one after another; the whole ending. No error, no hedge or unseen block left standing, the garden gate open. It found one fault, now mended: with the way out of the heart open, a charge could carry him out through it; he now stops there. His hits, and the creatures' thinking, need a hunter, so they have not been run.
- All poses, things and views looked at; red gate and darkness too, by setting them by hand for one drawing.

**Different from the plan:**
1. **The terrace is four blocks higher** (feet 12, stairs of twelve), because from 8 one saw only the first hedge. Into its floor a maze is laid as a child would draw it.
2. The thread overhead is a lighter red than the one on the ground, and thicker (0.6): seen from below it was nearly brown.
3. In darkness one sees to 130 blocks, not 26: the thread has to be seen from the needle before.
4. There is no `GateA6Trail`; way, ball, laid thread and stones are all in `GateA6Thread`.
5. The four stones of the heart, the wooden blocks of the Toy Lawn and the stones of the clearings stay standing in the meadow at the end. Needles, buttons, skittles and washing go down with the hedges.
6. The Bull hunts by the drawing of the maze, and so do the small ones as soon as they cannot see a hunter.
7. In the last fight a charge ends where the heart ends, also in its open gate.
8. The hall's state also tells the art which arrangement it is (2000) and how much time is left (1000 to 1255).

**Only a game can show:** whether it is understood that walking over the ball takes the thread, and whether warnings are long enough; how a hedge looks that sinks layer by layer; the frame rate over so many leaves, from the terrace above all; whether he feels heavy round the corners; the ending from inside; the sky under a shader pack; the guests, which need their mods.

**What the base lacks:** as in section 16. And the preview draws hedges, grass and ferns grey: `BlockMesh.tint` puts an empty `BlockColors` in place of the game's when `createDefault` fails, which it does here every time. With spruce `0x619961` and grass `0x8EB971` registered by hand (tried, not committed: the tool is shared) the pictures are right.
