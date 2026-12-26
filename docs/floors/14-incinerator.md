# Floor 14: The Incinerator

Flame, level 169, 110 x 130 x 65 blocks. Planned 2026-12-24; nothing built. Drawing: `14-incinerator.svg` / `.png`. The owner accepted the name, idea, size and moment. Everything else is Claude's default, for the owner to change (section 11).

Places are written (x, z): x grows east, z grows south, (0, 0) is the middle. y 0 is where hunters' feet are.

## 1. In one paragraph
The gate opens on a roar. Twelve furnace mouths face each other across a brick hall, six on each side, and a fire runs through it from one pair to the next, away from the hunter, lane after lane, to the far end. There it stops, before a wall as high as a house front that shows nothing at all. It is only black. The hunter learns one thing quickly: the roar is safe. When it stops, the ash on the floor begins to run toward the furnaces, because they are breathing in. Then the lane burns. Things ride in on that fire, or reach through it, or rise out of a hill of ash and keep the shape of a sheet with nobody under it. What the fire has touched glows, and what glows breaks. With each group that falls a pair of furnaces goes out, and it gets darker and colder behind the hunter. Then only the wall is left. A last hearth opens along its foot, the fire climbs the black, and it is full of writing. Names, thousands, from the floor to the roof, glowing for as long as the heat lasts. Before them stands something that wears the numbers. When it falls, ash comes down over the hall like snow. It settles on the floor, and on the letters. And it settles on shoulders, where nobody stood.

**The story, told by things only.** These are the first of the dead: 00003 to 19999, with the flame on their tags. When the drawers of floor 5 were full, they came down the chute. The hospital kept their numbers. Somebody here wrote down their names, on the tiles, before each fire. The last line stops in the middle of a name, and the ladder still stands below it. The fire kept the numbers: brass does not burn here, and in time the fire has put it on.

## 2. Layout

| Area | Where | Size | Feet at y | For |
|---|---|---|---|---|
| Charging bay | x -14..14, z 46..62 | 28 x 16, 12 high | 0 | The lift at (0, 57). Safe. Six empty tray carts in a row. Its opening is 20 wide and frames the hall |
| Apron | x -46..46, z 36..46 | 92 x 10 | 0 | Safe from fire. The first look, and the steps down to the tunnel |
| Lanes 1 to 6 | middles at z 32, 18, 4, -10, -24, -38 | 92 x 8 each | 0 | Where it burns. Dark grate and ash. A furnace mouth at both ends |
| Breaks 1 to 5 | middles at z 25, 11, -3, -17, -31 | 92 x 6 each | 0 | Never burn. Pale firebrick. Four piers on each |
| The Heap | (0, -3) | 16 across | up to 5 | Ash under the great chute. The one high place in the middle: its top never burns |
| Small heaps | (30, 11), (30, -17) | 6 across | up to 2 | Under the small chutes |
| Court | x -32..32, z -60..-42 | 64 x 18 | 0 | Group 6, with break 5 and lane 6, which is out by then: 64 x 32 in all |
| Hearth | x -32..32, z -60..-56 | 64 x 4 | 0 | A grate along the foot of the wall. Shut until the moment |
| Wall of names | x -32..32, face at z -60 | 64 wide, 46 high | 0 to 46 | What the floor is about |
| Ash tunnel | x -37..-29, z -46..46 | 8 x 92, 5 high | -7 | The second way, under the grates |

- **Main way.** Bay, apron, over lane 1 to (-8, 25), over lane 2 to (10, 11), east of the Heap, (7, -17), (0, -31), court. About 115 blocks. It bends because of the fire walls and the Heap.
- **Fire walls.** 3 high, 1 thick, along the middle of a break. Break 1: x -18..-13, -3..18, 22..34. Break 2: -34..-22, -18..5, 15..18. Break 4: -34..-22, -18..2, 12..18. Openings are 7 to 12 wide, and both ends beside the outer piers are open. A fire wall is cover against thrown and blown things, and a place to put one's back.
- **Second way.** Steps go down west from (-14, 44), 4 wide, half blocks, 7 down over 14 long. The tunnel runs under all six lanes. Its roof is the lanes' own grate: here one watches the fire pass overhead. Warm ash trickles in behind it. Same steps up at the north end, into the court at (-14, -44). No monsters stand here. Reasons to go: a rest, all six fires passed by, and the trays (section 5).
- **Rests.** Bay, tunnel, the lee of any fire wall, the top of the Heap.
- **No falls.** The stairwells are the only holes, and they are stairs. No jump anywhere.

**From the lift door.** Near: the empty tray carts and the edge of the bay's low roof. Middle: six fires, one behind the other, and the great chute hanging over its hill of ash like a bell without a tongue. Far: the wall, 117 blocks away, the only thing that gives back no light. The first run of fire starts as the gate opens, and it draws the eye down the hall to it. It is not explained.

**The hall.** A vault of sooty brick, 53 at the crown, six bays of ribs that stand on the piers. A riveted flue hangs along each side (x 8..16 and -16..-8, y 39..47). Every furnace climbs into its flue by a pipe up the wall. Both flues turn up through the roof at z -42. Under the crown lies smoke, so the vault is never seen whole. No flat lid anywhere.

## 3. Drawing
`14-incinerator.svg`: plan, long section, the four beside a hunter, one firing as a line of time, the wall in its three states, the tag, the end.

## 4. Materials and light

| Part | Blocks |
|---|---|
| Lanes | rows of `waxed_exposed_copper_grate` 2 wide between `polished_blackstone_bricks`; over the tunnel grate only. Drifts of `gray_concrete_powder` at the edges |
| Breaks, apron | `mud_bricks` and `packed_mud`, worn paths of `smooth_sandstone`; a kerb of `polished_granite` along every lane |
| Piers, ribs | `bricks`, `granite`, `polished_granite`; sooted upward: `nether_bricks` from y 14, `polished_blackstone_bricks` from y 28 |
| Fire walls | `bricks` with a cap of `mud_brick_slab`, side toward the lane `nether_bricks` |
| Vault | `blackstone`, `polished_blackstone_bricks`, `cracked_polished_blackstone_bricks`, `coal_block` in patches |
| Furnace mouths | arch of `polished_granite`, throat `nether_bricks`, back wall `magma_block` and `shroomlight` behind carved bars, out of reach |
| Heap, drifts, tunnel floor | `light_gray_concrete_powder`, `white_concrete_powder`, `gray_concrete_powder`, steps of `andesite_slab` and `diorite_slab`. Powder always lies on a solid block |
| Wall of names | `black_concrete` behind, black glazed tiles drawn in front |
| Hearth | `waxed_oxidized_cut_copper` sill, `waxed_exposed_copper_grate` |
| Bay | `deepslate_tiles`, `red_wool` runner 5 wide. It is scorched away at the apron's edge |

**This floor's own three:** sooted brick, pale ash, blackened tile. **Accent: cherry red**, `#c8321a`, the dull heat of a furnace that is resting.

**Heat has five colours, and they always mean the same:** black is cold, cherry is resting, orange is hot, yellow-white is about to burn, ash grey is over. **Red light is home; yellow is danger.** So warnings are yellow (`#ffc24a`) with a dark rim, and never drown in the light of the room. Nothing on this floor is liquid: no lava, no molten metal, no gold light. That is floor 16's.

| Source | Where | Light |
|---|---|---|
| Furnace mouths | 12, while their group stands | `light` 13 at the mouth, 10 and 7 further in; out: none |
| Hearth | the wall's foot, from the moment on | 12 for each firing, else 5 |
| Brick lamps | iron cages on the piers at y 5, every pier | `light` 11, dull red |
| Unseen light | every 7 blocks over walkable ground at y +4 | 9, so the ground reads with shaders and when the fires are out |
| Tunnel | caged lamps every 9 | 8 |

No fire block of the game is laid: it is small, and everybody knows it.

## 5. Carved models

| Model | Size (blocks) | Count | Moves | Boxes |
|---|---|---|---|---|
| Hall's fittings: flues, pipes, bars, lamps, carts, ladder, chutes, chains | - | 1 | - | 4,200 |
| Furnace doors, iron, on chains | 8 x 9 | 12 | Down, once | 90 each, one shape |
| **Fire**, one half of a lane | 46 x 8 x 3.5 | 12, hidden when not burning | Yes | 260, one shape |
| Hearth fire | 64 x 4 x 12 | 1 | Yes | 300 |
| **Names**, in 72 rows | 64 x 46 | 1 | Rows light and go out | 3,900 |
| Names in ash, the same boxes in another material | 64 x 46 | 1, after the win | Rows appear | 3,900 |
| Tray cart | 1.4 x 3 x 1 | 6 in the bay, 4 on breaks | - | 60 |
| Trays with ash sleepers | 1.2 x 2.6 x 0.5 | 11 | Fall in | 110, three shapes |
| Readers of ash | 0.9 x 1.9 | 26 | Appear, fall in | 70, three shapes |
| The lift's car | as built | 1 | Gate | as built |

At most 45 in view, 18 moving (only two lanes are ever alight at once). About 17,000 boxes with the four monsters, of 24,000.

**The fire.** It must not look like a carpet of orange cubes. Eight ranks across the lane's half, each a bone of its own. In each rank: a low bright core that hugs the floor (yellow, 0.4 high), then torn, tapered sheets leaning the way the fire runs (orange, 1 to 2 high, thin as cloth), then a few loose dark red tongues above. No two the same height, all leaning, none upright. The ranks start one after another, 1 tick apart, stretch forward and shrink from behind. Over it smoke (`campfire_cosy_smoke`, few) and sparks. **Most of its size is light, wind and noise.** Try this first, and look at it from the side at eye height.

**The names.** Each name is a row of two to four flat strokes 0.25 high, like handwriting seen from too far off: 72 rows, about 18 names in a row. The strokes are a shining material with its **lights out** (`mode` 1) until heat reaches the row. Twelve names at eye height, x -6..6, y 1.2..3.4, are carved as true letters, with their numbers:

Oda Marrin 08164, Pell Ansgar 08165, Wyn Tarrow 08166, Ilse Corvane 08167, Bram Hollis 08168, Nessa Quill 08169, Joss Arden 08170, Mira Tolland 08171, Edda Fenn 08172, Corin Vale 08173, Tilda Roe 08174, Hob Lister 08175.

- **One line is wiped.** At (-20, 2) one tile is clean, white, and worn hollow, as a step is by feet. Someone put a hand there every day. Its number, 00003, can be read. Its name cannot.
- **The last line** is at the lower east end (26, 5): "Anselm Ho" and then a stroke that runs downward. The ladder stands under it. A pot and a brush lie on the floor. The name is the writer's own business and nobody explains it.

**Ash keeps the shape.** On eleven iron trays in the tunnel, against its west side, lie sleepers of ash. Nothing has moved the air here, so they are whole: folded hands, the fold of a sleeve. Two lie on one tray, holding hands. One has a small dog at its feet. On each hangs a brass tag, quite clean, the shape and flame mark of floor 5 (numbers 00412, 00871, 01360, 02945, 04077, 05518, 05519, 07203, 09626, 11840, 12291, 13002). The aisle beside them is 4 wide. Whoever keeps to it wakes nothing. Whoever comes within 1.3 blocks brings a breath of air, and that sleeper falls in without a sound, in 30 ticks. The tag stays. It gives nothing and costs nothing.

**Threads.** The great chute ends in the round brass-rimmed lid of floor 5's down-hatch, 6 across, hanging open. The violet main passes behind the brick and is not seen: nobody would lead it through this heat.

## 6. Monsters
Four kinds. **What all four share:** none is a creature of flame. They are what a fire leaves: slag, char, ash and brass.

**Numbers.** 1.0 at level 169 is about **2,740 health and 21.2 damage** before armour (from `Mobs`, as floor 13 counts it). The heaviest blow here is 2.6 (55). The limit is 60, half of the king's 121. All damage in the tables is in the same multiples.

### The room's fire, and the twist, Burning Ground, reshaped
The old one lit patches near each hunter every 6 seconds. Here the ground burns only in the lanes, and it is the same for everybody.

**One lane's firing**

| Ticks | Seen | Heard |
|---|---|---|
| 0 to 40, **the hush** | Ash on the lane streams to both mouths, thin at first, then in ribbons. The mouths go from cherry to yellow. A yellow line runs along both kerbs | That lane's roar sinks and stops. A long breath in. **Silence is the warning** |
| 40 to 48 | Fire runs in from both ends and meets in the middle | It returns, twice as loud, and claps |
| 48 to 70 | The lane burns, 3 high | Roar |
| 70 to 80 | It lies down and goes out from the middle | A sigh, ticking bricks |

- **The run.** Lanes fire from south to north. The next begins its hush at tick 64, then 120 ticks of rest after the last. That is 14 blocks in 64 ticks, just as fast as a hunter walks. **So the rule is: walk behind the fire.** Lanes that are out are skipped, and the run becomes shorter.
- **It costs a hunter** 0.2 of full health, once for each firing, and 2 seconds of small flames on the clothes that do nothing. No parry. Not above y 3.5: the Heap's top is dry land.
- **What it does to monsters: they glow for 6 seconds** (orange cracks, sparks). It takes no health. **What glows takes half as much again.** That is the whole twist. Its name on the screen stays; its line becomes "When the roar stops, leave the lane. What glows, breaks."
- **When a group is down its lanes go out:** the iron doors fall, one bang left, one right. The red light there is gone and the ash on that ground turns from warm to grey. Group 1: lane 1. Group 2: lane 2. Group 3: lanes 3 and 4. Group 4: lane 5. Group 5: lane 6. Group 6: the hearth.

### Clinker (weak, 0.5), 6 of them: "it comes with the fire"
- **Look.** 1.1 high, 1.5 wide. What is left on a grate when the fire is out: a lump of black fused slag, glassy, with sharp corners. Toe tags and a buckle are baked into it. No face, no legs. It moves by falling over. When hot, orange shows in the cracks. From 30 blocks: a coal that has rolled out, and comes back.
- **Does.** Sleeps in the furnace mouth. It wakes inside the fire and rides in on its front, so it arrives glowing. Quick (0.3), in short tumbles. Rests on the breaks. When a Raker pulls somebody, it rolls there.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Roll | Rocks back, grinds like a millstone, 16 ticks, a gold lane on the ground | runs 8 straight, 1.6 wide | 0.7, pushes 2 | 50 ticks | Side step; or parry: it is thrown 6 blocks back the way it came, and lies 30 ticks | Yes |
| Crack | Stops dead, all its cracks go yellow, a rising tick, 22 ticks, a yellow ring | 2.2 round | 0.9 | 120 ticks | Out. Then it is cold and quite still for 30 ticks | No |

**Sounds.** Glass and gravel. **Dies:** breaks into four pieces that cool from orange to black. The tags lie among them.

### Raker (soldier, 1.0), 5 of them: "never have the lane between you"
- **Look.** 3.1 high. A man-shaped thing of charred timber: black, split into small squares as burnt beams are, cherry light deep in the splits that swells as it breathes. A leather apron baked hard as a board. In place of a head it has **the turning cowl of a chimney**, dented iron, open on one side. It swings round to whoever is upwind of it, with a squeak, and in the opening is one yellow slit. In both hands an ash rake, 4 long. From 30 blocks: a weathervane with shoulders.
- **Does.** Walks (0.22). It places itself so that a lane lies between it and the hunter, 5 to 7 blocks off, and waits for the hush. If no lane burns near it, it simply comes on.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Haul | Throws the rake out past the hunter, iron rings on the brick, then a lane shown in gold, 18 ticks | 7 long, 1.4 wide | 0.8, and drags 4 blocks toward it | 90 ticks | Side step. Or parry: the rake sticks in the grate and it stands open 40 ticks | Yes |
| Backhand | Cowl snaps round first, then the pole, 14 ticks | 3.2, 110 degrees | 1.0 | 45 ticks | Parry | Yes |
| Stoke | Digs the rake in, leans back, embers climb the pole, 24 ticks, a yellow fan | 8 long, 40 degrees | 1.3 | 130 ticks | Go to its side, or behind a fire wall: hot ash does not pass bricks | No |

- **The fire touches it too.** One that is hauling when its lane fires is glowing afterwards. A clever hunter stands just past a lane and lets it reach.
- **Sounds.** The squeak of the cowl, always, before it is seen. Dry wood under weight. **Dies:** the light goes out from the feet up, the cowl turns once more, slowly, and it stands there as a burnt post. After 24 ticks it falls to charcoal.

### Pall (support, 0.8), 3 of them: "bring it to the fire"
- **Look.** 2.6 high. A sheet of ash, hanging as if over somebody's head, and nobody is under it. The front is open. One looks into it, and sees on the **inside** the print of a face with closed eyes, pressed in from the other side. Because the face is hollow, it seems to turn after the hunter wherever they go. Its hem never touches the ground; ash trickles from it and is drawn up again. From 30 blocks: a pale upright fold of cloth in a dark room.
- **Does.** Drifts (0.2), silent. **It is ash: blows take a third.** A blow knocks a hole in it, and the hole closes in 20 ticks. **Fire bakes it:** glowing, it is stiff, brick red and cracked, moves half as fast and takes half as much again, like all the others. So the hunter has to lead it into a lane.
- **It is never a wall.** After Fold it glows by its own heat for 50 ticks, whatever the lanes do.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Hem | The sheet draws to one side, a dry rustle, 13 ticks | 2.8, 120 degrees | 0.6 | 40 ticks | Parry: it is blown open and hangs loose 30 ticks, and blows count in full | Yes |
| Sift | Swells, 20 ticks, a yellow fan | 7 long, 50 degrees | 0.5, slowed 2 seconds | 110 ticks | Aside, or behind a fire wall | No |
| Fold | Opens wide like a coat held out, light starts at the hem, 26 ticks, a yellow ring | 2.4 round | 1.4 | 100 ticks | Out, then in again at once: now it is hot | No |

**Sounds.** Almost none. Sand on paper. While one is near, the roar of the fires is muffled. **Dies:** the ash loses hold and runs straight down, like sand in a glass. For 10 ticks the face is left hanging by itself.

### The Tally (heavy, 3.0), 1: "it stops to read"
- **Look.** 5.2 high, 2.6 wide. **A coat of brass toe tags with a fire inside it.** Thousands of tags, scale over scale, hang in the air in the shape of a stooped giant with long arms. There is no body: between the tags one sees straight into white heat. It has no face, only a hood of tags, deep and bright. Each has a number and the flame mark. They ring at every step, and lift in the hot air like the feathers of a bird. From 30 blocks: a lantern the shape of a person.
- **Who.** The fire itself. It has had nineteen thousand people and it has kept what would not burn. It is not cruel. It is still counting.
- **Does.** Slow (0.2). Its breath follows the rule of the room: **when it falls silent, it is breathing in.** All it does with fire the hunter has seen the walls do. It keeps to the court, break 5 and lane 6. It is a heavy at 3.0, no elite, and has no bar.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Sleeve | One arm drawn back, tags run up it ringing, 18 ticks, gold flash | 4.6, 140 degrees | 1.4 | 45 ticks | Parry: the arm's tags scatter and it staggers | Yes |
| Count | Shakes itself; five tags fly up and hang, turning, 16 ticks | 5 rings of 1.5, one each 9 ticks, each where the hunter is then, each warned 18 | 0.6 each | 140 ticks | Keep walking. Do not turn back | No |
| Breath | **All tags fall silent.** Ash on the floor runs to its feet, the light climbs to the hood, 28 ticks, a yellow fan | 12 long, 50 degrees | 1.8 | 150 ticks | Behind it: the coat gapes at the back, and it glows for 40 ticks | No |
| Total | Below half only: arms out, every tag stands flat, a yellow ring, 32 ticks | 5 round | 2.6 | 220 ticks | Out | No |

- **It stops to read.** Every 260 ticks the hearth fires: hush, then flame up the wall, 12 high, and the names light up. Danger: z -60..-55, the usual 0.2. **Then the Tally breaks off, turns to the wall, and stands for 60 ticks, glowing.** The tags hang still. This is the best time to strike it, and the names give it to the hunter. A blow does not wake it out of it.
- **Below half** it steps quicker (0.24), and Count throws seven.
- **Sounds.** Thousands of small brass plates, like rain on a roof; a low roar inside. **Dies** (60 ticks): the fire goes out in it. The coat stands a moment longer, dark, still the shape of someone. Then it comes down, ringing, for three seconds, and the tags spread over the court. The last one rolls to the wall and falls over.

## 7. The fight, minute by minute
15 monsters, about 13 ordinary ones' worth of health, a third of it slowed by the Palls. At most 6 awake for one hunter, one more for each further hunter, to 9; a group that would break the limit waits.

| Time | Group | Where | What wakes it | How the room joins in |
|---|---|---|---|---|
| 0:00 | - | Bay | - | The whole run of six fires, seen from safety |
| 0:20 | 1: 3 Clinkers | mouths of lane 1, two west, one east | A hunter past z 46. The run starts again at lane 1 | They come out of the first fire. This teaches the hush and the glow |
| 1:00 | 2: 2 Rakers | (-8, 8), (14, 8) | A hunter past z 27 | Lane 2 lies between. They haul across it |
| 1:50 | 3: 2 Palls, 1 Clinker | the Heap; Clinker in lane 3, east | A hunter past z 11, or on the Heap | The Palls rise out of the ash. Lanes 3 and 4 burn on both sides of the Heap |
| 2:50 | 4: 2 Rakers, 1 Clinker | (22, -17), (-6, -20); lane 5, west | A hunter past z -9 | Fire walls against Stoke, lane 5 behind |
| 3:35 | 5: 1 Raker, 1 Pall, 1 Clinker | (8, -31), (-10, -31); lane 6, west | A hunter past z -22 | One lane left, so it fires every 9 seconds |
| 4:15 | - | Court | **The moment** | - |
| 4:25 | 6: the Tally | (0, -53) | End of the moment | The hearth and the names |
| 5:20 | - | - | The last one down | Section 8, the end |

**So nothing is left over.** If nothing has been awake for 25 seconds and a hunter is past z 40 or in the tunnel, the next group comes to them. All but the Tally can use the steps and the tunnel. Who comes up at the north end meets groups 4 and 5 from behind. What gets nowhere for 6 seconds goes back to its place.

**For a party** of three or four: one more Raker in group 3, one more Pall in group 4, 17 in all.

## 8. The moment: a wall of names, burned black
**Trigger.** Groups 1 to 5 are down and a hunter is north of z -34. Once a fight. By then all six pairs of furnaces are out. For the first time it is quiet and nearly dark, and the wall is 26 blocks away.

| Second | Seen | Heard |
|---|---|---|
| 0.0 | The doors of lane 6 are down. The wall stands there, black | Bricks ticking as they cool. Nothing else |
| 1.5 | The ash of the whole court begins to run: not to the sides but forward, past the hunter's feet, to the foot of the wall | A breath in, the longest yet |
| 3.5 | The hearth catches along its full width and climbs the wall | A low roar, rising |
| 4.5 | In the lowest row there are marks. They are red. They are letters | The roar begins to thin out |
| 5.0 to 8.0 | **It climbs, row upon row, 64 wide, to the roof:** cherry, orange, yellow. Names. The light of them falls on the hunter's hands and on the floor far behind | The roar is gone. One soft high note of hot glass, more and more of them, as many as a choir |
| 8.0 to 10.0 | All of it stands and burns. Nothing moves | Hold |
| 10.0 | It goes out from the top downward. The twelve at eye height are last | The notes go one by one |
| 12.0 | Dark. In the hearth, in the middle, a light has stayed behind. It stands up. It is taller than the hearth | Brass, first one tag, then thousands |

Nobody can be hurt until second 12. The hearth strip costs nothing this first time. No camera is taken over, and no words appear on the screen: the wall has enough. A hunter who runs up to it reads the names from near. One who stands sees how many there are.

### The end: the snow
The win counts when the Tally falls. The hearth goes out for good. The car's dial is lit at once, so nobody has to wait.

| Second | Seen | Heard |
|---|---|---|
| 0 | The last tag falls over at the foot of the wall | One small ring |
| 3 | The three chutes open their lids. **Ash falls through the whole hall, slowly, in large flakes, like snow** | Nothing. The hall takes the sound away, as snow does |
| 6 | It settles in the letters. The names come up again, pale grey on black, row by row, and they stay | - |
| 9 | **In the court the flakes stop in the air.** They lie on something: a line of a shoulder, the round of a head, a sleeve. One, then six, then twenty-six people, only their upper side, as snow lies on statues. All stand with their backs to the hunter, facing the wall. Some are small and stand beside someone. One is on the ladder, one arm raised to the last line | - |
| 9 on | They do nothing. They are reading | - |
| any | A hunter who comes within 1.6 blocks of one brings air: that one falls softly in. The others stay, for as long as hunters do | A handful of sand |

The way through the court is 4 wide and free of them, so nobody must walk through them. They never turn round. Nothing here is a threat, and nothing says so.

## 9. Sound and air
- **Background.** The roar: six voices, one for each lane, so that a lane that falls silent is *missed* on the right side. `block.fire.ambient` at 0.5 and `block.blastfurnace.fire_crackle` low, with `entity.breeze.idle_ground` at 0.3 for the draw. As groups fall there are five, four, three. At the moment there are none.
- **Music.** None. After the win none either.

| Who | Sounds to start from |
|---|---|
| Hush, fire | `entity.breeze.inhale` at 0.4; `item.firecharge.use` at 0.4 with `entity.generic.explode` at 0.5, quiet |
| Doors | `block.iron_door.close` at 0.4, `block.anvil.land` at 0.5 |
| Clinker | `block.basalt.break` at 0.7, `block.glass.hit` at 0.6, `block.stone.step` |
| Raker | `block.iron_trapdoor.open` at 1.7 for the cowl, `block.chain.hit`, `block.wood.break` at 0.5 |
| Pall | `block.sand.fall`, `item.brush.brushing.sand` at 0.6 |
| Tally | `block.chain.step` at 1.8 many times over, `block.amethyst_block.hit` at 1.4, faint; `entity.blaze.burn` at 0.4 |
| Names | `block.amethyst_block.resonate` at 1.2 to 1.9, 24 of them |

- **In the air.** Ash (`white_ash`, `ash`), slow, rising near the mouths, falling in the middle. About 60 in view. Embers only from what is hot. In a hush it all bends toward the mouths: 25 particles every 2 ticks for a lane, no more.
- **Fog.** Warm black-red, 0.075, 0.045, 0.04, from 50 to 190 blocks. With each group that falls it turns a sixth of the way to grey, 0.06, 0.06, 0.065. The wall is dim from the lift, and never hidden.
- **With the game's distortion effects at 0%** nothing shimmers or shakes. No heat haze is needed for any warning.

## 10. Building notes

| Blocks | About |
|---|---|
| Floors, two thick, tunnel, steps | 34,000 |
| Side walls and furnaces, one to two thick, hollow behind | 46,000 |
| Vault and ribs | 38,000 |
| Piers, fire walls, heaps, bay | 14,000 |
| Wall of names, court sides | 11,000 |
| `light` and barriers | 6,000 |
| **All** | **149,000** of 250,000 |

**On the shared base** (`BUILDING.md`). Nothing in it has to be changed.
- `Floor14.java` (room, blocks, firing, fight), `Floor14Mobs.java`, `client/Floor14Art.java`. Room: x -55..54, y -10..54, z -65..64. `entry()` (0, 0, 57). `heart()` (0, 0, -31). `enemies()` 15. `ownTwist()` true.
- **`fallBelow()` must return -9.** It is -5 by default, and the tunnel at -7 would count as a fall.
- **The firing** is one clock in `tick`: slot, lane, tick. It sets the fire props' `state`, sends the ash with `sendParticles` and a direction, and at tick 44 hurts who is in the lane below y 3.5 with `stage.hurt(player, 0.2F)`. Monsters in the lane get `flag(GLOW, true)` and a time.
- **Glow and ash** are done in each creature's own `hurt`: times 1.5 when glowing, times a third for a Pall that is not. `roomHurt` is not used.
- **Lights** of the mouths: `stage.level.setBlock`, three a tick, when a pair goes out. `begin` lights them again and puts the fire props out.
- `swing`: Backhand, Hem, Sleeve. `mark`: Crack, Fold, Total, each ring of Count. `lunge`: Roll. Haul moves the hunter by their own speed, 4 blocks in 10 ticks, as the hook of floor 10 does. The fans (Stoke, Sift, Breath): yellow dust along both edges as the warning, then a check of angle and reach with `burnt`, and of the fire walls with a `clip`.
- **`reach()`**: fire 28, hearth fire 36, names 44. The others are under 24.
- A name is only a row of strokes. The builder makes them with `Sculpt.hash`, one bone a row, so that `pose` needs 72 `mode` calls. Letters: a small table of strokes for the ones in use.

**Hard parts**
1. **Fire that does not look cheap** (section 5). Shapes are solid, never see-through, so it lives by its outline: thin, torn, leaning, gone after a second. Do this before any monster. If it still looks like cloth, make it lower and give more of the work to light, sparks and smoke.
2. **The hush must be noticed by one who does not know it.** Lane 1's first hush is 60 ticks instead of 40. Look at it with shaders.
3. **The names in one picture.** 3,900 boxes in one shape. It is dark until it is needed: hide it (`mode` 3) when nobody is north of z 0 and the moment has not come. From the lift one sees plain black tile.
4. **Haul over a lane** must never leave a hunter with no answer: a Raker does not begin a Haul in the last 24 ticks of a hush.
5. **Hollow face.** The mask is built inward: nose deepest. Light from inside, faint. Look at it from three sides.
6. **Paths.** Monsters may cross lanes at any time; the fire does them no harm. Test each kind through each opening, over the Heap, and down the steps.

**Reuse:** `Sculpt` mats `BRASS`, `OLDBRASS`, `IRON`, `LEATHER`, `CANDLE`, `AMBER`; the tag from floor 5; the car. New mats: char, char split (glow), slag, ash in three tones, baked ash, flame in three tones, black tile, ink that glows.

**Order.** 1 hall in blocks, light, look from the lift. 2 one lane's fire, hush, run. 3 Clinker, Raker, glow. 4 Pall. 5 doors, lanes going out. 6 names, the moment. 7 Tally. 8 tunnel and trays. 9 snow and readers. 10 fittings, sound. **If the night gets short,** leave out, in this order: the trays' falling in, the small chutes, the ladder figure. Never the names or the snow.

**Views for the test:** lift door while lane 4 burns; lane 1 in the hush from (0, 25), and burning from the side; under the grate with fire overhead; the Heap; the wall from (0, -34) at seconds 0, 6 and 9; the names from (0, -52); every monster in every attack, Pall and Raker also glowing; the readers from (0, -40); from high over the apron.

**To check in the batch:** nobody is burnt on a break, on the Heap's top or in the tunnel; no lane fires without its hush; the floor can be won by the tunnel alone; a Pall can be beaten with every lane out; the lanes, doors and lights are whole again in a second fight; 100 frames a second from the bay.

## 11. Choices made
1. **Silence is the warning.** The furnaces breathe in before they burn. This is the floor's one rule, and the last monster follows it as well.
2. **The fire runs north at walking pace.** Faster is harder; 80 ticks a lane is gentle.
3. **A lane costs a fifth of full health,** and never more than once for each firing.
4. **Each group's fires go out with it.** The hall gets darker as one wins. The other way: it burns to the end, brighter and less sad.
5. **"Burning Ground" is reshaped:** lanes in place of patches, and what glows takes half as much again.
6. **Names against numbers.** The hospital counted; one unknown person wrote names. Who that was is not told.
7. **Twelve names can be read,** all made up. The owner may put in their own, or friends' names, with their yes.
8. **Four kinds, 15 monsters:** Clinker, Raker, Pall, Tally. Names are placeholders. The Tally is a heavy at 3.0, a little over the guide, as on floors 6, 9 and 13.
9. **The dead are seen only as ash:** no bodies, no bones, no wounds. The sleepers in the tunnel are the hardest picture here. The dog and the two on one tray can be left out.
10. **The end is people of ash, reading.** They never turn round and do nothing. Leave them out for a plain snowfall; the pale names alone still carry it.
11. **Yellow warnings instead of orange,** since the room itself is red. Only on this floor.
12. **No lava, no molten metal, no gold.** Kept for floor 16.
13. **The tunnel has no monsters.** It is a way round the fires for who wants one, and the floor's quietest place.

## 12. Mob overhaul (2026-12-25)
Compiled only: not tried in the game, no pictures taken. Every choice is Claude's default, for the owner to change. Numbers are ticks (20 a second) and shares of the creature's usual blow. Where this differs from section 6, this counts.

**All four.** Old pushes use the shared throw-back; fans (Stoke, Sift, Breath) throw too. Between attacks Clinkers, Rakers and Palls go sideways round their hunter with their face to them, back off if too near, and turn about before a wall or a stair.

| Creature | New | Warning | What it does | Answer |
|---|---|---|---|---|
| Clinker | **Bursts when it dies**, if a hunter is within 5 | 16, swells, flickers yellow, a rising tick, yellow ring | 0.8 in 2.7 blocks, and Burn | Step away from what you have killed |
| Clinker | **Bounces off walls** | the Roll's own 16; the lane is drawn round the corners too | The Roll springs off up to two walls, seven blocks more each time, 0.5 after the first. It can hit again after each wall. With bricks between, it looks for a way round off a wall | Leave the whole drawn way; or parry, as before |
| Raker | **Embers** | 22 and the flight (6 to 11); yellow rings from tick 10 | Rakes them together at its feet and flings five over 108 degrees, up to 12 away: 0.55 in 1.5 blocks each, and Burn | Stand between two rings, or behind bricks |
| Raker | **Vault** | 10, crouches | When you are on its side of a living lane and close, it goes over the lane on its own rake: the fire lies between you again. No damage | Follow behind the fire. If the lane burns under it, it lands glowing |
| Pall | **Wrap** | 18, opens like a cloak, a yellow lane | 0.5 and Rot, 3.8 far; holds you 36 ticks (0.15 every 12, Rot again), then lets you out 4 blocks off | Parry before it closes; a friend's hit cuts you out |
| Pall | **Drifts to whoever is alone** | - | After every attack it picks the hunter farthest from their friends | Stay together |
| The Tally | **Names you** | 30, holds a tag up to its light; a ring closes round you | 0.5, up to 28 away; for 6 s every creature's blow costs you a fifth more. A small ring hangs over your head | Parry: the tag goes back, its arm scatters and it glows for 3 s. Or put bricks between |
| The Tally | **Smoke** | 24, a yellow ring where it will stand | Folds into smoke and comes up 3.4 blocks behind you: 0.6 in 2.3 blocks | Leave the ring, then strike |

**Choices**
1. **Heavy blows lowered,** since the base numbers rose: Sleeve 1.4 to 1.3, Breath 1.8 to 1.5, Total 2.6 to 1.6. Nothing here is above 1.6.
2. **The Wrap keeps the fire's rule.** It never begins on ground that is about to burn, and lets go when the hush there has 16 ticks left. A Pall that glows is baked stiff and cannot wrap; one that is heated while holding lets go.
3. **A Pall that loses its hunter hangs in rags for 30 ticks,** and blows count in full, as after a parried Hem.
4. **Count is shared out:** in a party every second tag falls where somebody else stands.
5. **The Tally does not kick backward** while it reads or during Breath: its back is the right place then.
6. **The Tally keeps to its court** when it steps through smoke, never onto the stairs or the hearth. Below half it does so more often (160 instead of 260 ticks).
7. **The number ends with the Tally.** One hunter is not named again while they still carry it.
8. **A Raker vaults only where there is room** on the far kerb, and not over the Heap.
9. A Clinker that dies with nobody near falls apart as before.

**To look at first when playing:** whether the Clinker follows its drawn way round corners; whether the Raker lands on the far kerb and its rake looks right in the air; whether the held hunter sits inside the Pall's cloth; whether the Tally's folding into smoke is hidden enough.
