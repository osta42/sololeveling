# Floor 12: The Frozen Reservoir

Frost, level 158, 160 x 160 x 70 blocks. Planned 2026-12-24; nothing built. Drawing: `12-frozen-reservoir.svg` / `.png`. The name, idea and size were accepted by the owner. Everything else is Claude's, for the owner to change (section 11).

Places are written (x, z): x grows east, z grows south, (0, 0) is the middle of the floor. y 0 is where feet stand on the ice. 20 ticks are one second. A "pane" is one breakable piece of ice, about 6.5 blocks across.

## 1. In one paragraph
The gate opens and there is no sound at all. A lake lies there, 130 blocks wide and quite black, under a roof hung with icicles. At its far end a great gate stands half open, and what poured out of it is still pouring, thirty blocks high, frozen. The hunter steps onto the ice and looks down. It is as clear as a window. Far below their boots there is a hospital ward: two rows of beds, a red runner, lamps. The lamps are lit. Someone has made the beds. From then on every step is over that room. White ice holds, black ice breaks, and what lives here knows it. When the last of the ice's own creatures is down, the lake goes silent again, and something very long comes up the aisle below, turning up the lamps one by one. It stops under the hunter. It turns down the sheet of the bed beneath them. Then it lays a hand against the ice, a hand as wide as the hunter is tall, and knocks.

**The story, told by things only.** There was sickness in this ward. The sluice was opened on it, with everyone inside. The door at the top of its stair is bolted, and the bolt is on this side. The key still hangs on its hook. Later the lake froze, and men with saws came for the ice: clear blocks, in neat rows, hoisted up to the store on floor 11. They sawed beside a ward with its lamps lit, and went on sawing. The beds are empty; where the patients went is not told. Only the nurse is left. She keeps the lamps lit and the beds made, for when they come back.

## 2. Layout
The ice is one level. The shore is one block higher, with a row of half slabs along its whole inner edge, so nobody has to jump anywhere.

| Mark | Area | Where | Size | Feet at y | For |
|---|---|---|---|---|---|
| A | Landing | x -12..12, z 57..78 | 24 x 22, roof at 12 | 1 | The lift at (0, 70). Safe. Low on purpose: the hall opens beyond it |
| B | The Quay | ring round the lake, outer edge 74 x 66 from (0, -2) | 8 wide | 1 | Second way. Stone; never breaks |
| C | The Lake | oval round (0, -2), half axes 66 and 58 | 132 x 116 | 0 | The fight |
| D | Stair Head | (-34, 16) | 9 x 9, 11 high | - | The only thing that stands up out of the ice. Four walls to rest one's back |
| E | Ice barge | (38, 21), frozen in | 18 x 6, deck at 1 | 1 | Saws, tongs, sledges. Half steps at both ends. Cover |
| F | Old cuts, and the hoist | x 30..52, z -35..-19; hoist on the quay (68, -25) | 22 x 16 | 0 | Twenty blocks of ice sawn out, long ago, and healed milky. Holds |
| G | Sunken Ward | x -16..16, z -42..42 | 32 x 84, walls to y -11 | -16 | Seen, never entered |
| H | The Window | round (3, -12), between the ridges | 30 across | 0 | The largest clear ice. The moment and the last fight |
| I | The Sluice | north wall, x -17..17, z -78..-54 | 34 wide, 46 high | 0 | The great thing seen from the lift |

**White and black: the one rule of the floor.**
- **White ridges** run across the lake like roads, 5 wide and flush with the surface: old cracks that healed, with snow on them. They never break. All crossings and all fighting can be done from them.
- **Black ice** lies between them. It is clear, and it breaks, but only in a fight and only where the hunter is warned. Walking on it does nothing.
- Low heaps of broken ice (1 to 2 high, 3 long) lie along the ridges every 15 blocks or so, always on one side, leaving at least 3 free. They stop a glide or a shove.

**Ways**
- **Main way** (gold, about 230 blocks, all on white but the last steps): quay (-4, 56), Stair Head, west to east across the middle by (-2, 2), round the Window by (24, -8) and (0, -32), the knot at (-28, -24), and back into the Window.
- **Second way** (grey, about 180): the quay to the foot of the fall, then the ridge at x 0 south to the Window from behind. No panes under it at any point before the Window. It passes the hoist.
- **The straight way,** over black ice down the ward's aisle, is open too: 45 blocks to the Window, and all glass. Bold hunters will take it, and it is the best view on the floor.
- **To rest one's back:** Landing, quay wall and its 16 piers, the Stair Head, the barge's side.

**From the lift door.** Near: the Landing's dark arch, 15 wide, 12 high, two sledges, coils of rope stiff with rime. Middle: a black mirror with the fall standing upside down in it, and gold points deep under the surface. Far, 135 blocks off: the fall, glowing pale blue from inside, under the lifted gate and its winding wheel.

**A mirror far off, a window underfoot.** Looked at flat, the ice shows the hall. Looked at from above, it shows the ward. So the floor's secret only opens when the hunter is standing on it. Shader packs do this by themselves; without one, the fog and the angle give a part of it.

**Roof and edge.** An oval vault of frosted brick, 26 high at the wall and 50 in the middle, on 16 ribs that rise from the piers. Icicles hang from it in drifts, thickest over the Window. The lake's rim is a brass strip in the slab row.

### How the ice is laid
- **One block thick, at y -1: `black_stained_glass`.** Not the game's ice. That melts near lamps, slides under the feet, and is milky blue. Black glass is clear, dark, never melts, does not slide, and rings under a boot.
- **Under it nothing but air,** 15 blocks of it, then the lake's bed at y -17. No water is laid. Real water of that depth would be 180,000 blocks, and with shaders it turns into a wall. The water is *drawn*: by fog, by floating things, by cloth that streams upward (section 4).
- **White ridges: `snow_block`,** one thick, with `calcite` one in nine. Neither slides or melts. No `ice`, `frosted_ice` or layered `snow` anywhere: all three melt in light.
- **Count:** about 12,000 cells of surface. 2,900 white, 9,100 black. The bed below is another 12,000, the basin's wall 5,900.
- **Panes.** The black cells are shared out among about 260 panes by nearest point: points on a grid 6 apart, each moved up to 1.8 by `Sculpt.hash`. So every pane has its own crooked shape, 25 to 45 cells, and both sides of the code know them from one small function, `pane(x, z)`. Panes touching the Stair Head or barge do not break, nor do pieces under 12 cells.

### How it cracks, breaks and heals

| Step | What is seen | What is heard | How long |
|---|---|---|---|
| 1. Sound | Clear and black | A boot on glass | - |
| 2. Cracked | A white star, 5.5 across, seven crooked arms standing in the depth of the ice. Faint glow of its own | One long falling note, like a wire struck far off | 12 s, then it closes |
| 3. Going | The star spreads to the edge of the pane. The edge lights up **orange**, plates tilt, dust jumps | Quick ticking, rising | **30 ticks, always** |
| 4. Open | The pane's blocks go. Eight white plates stand along its edge, pale and bright. Between them a flat black sheet with rings on it | A deep clap, then rain of glass | 15 s, longer while somebody is in it |
| 5. Scar | It skins over from the edge in: `white_stained_glass`, milky, the lamps only a glow in it | A creak, going up | Till the end of the fight (one exception: the Tender, section 6). **It holds** |

- **What cracks a pane** is always one of the creatures (section 6). A cracked pane that is hit again goes. No hunter's own blow or step ever does it.
- **Thirty ticks to leave:** from the middle of a pane to its edge is 3.3 blocks, 15 ticks at a walk.
- **At most 6 open and 8 cracked** at one time. Two panes that touch are never open together, so nobody is left on an island. What would break the rule stays cracked and waits.
- **A pane breaks once.** It heals white, and white holds. So the longer the fight, the firmer the ground, and the less can be seen of the ward. The hunter pays for safety with the view.
- **Whole again:** at the win the scars clear from the middle outward, over 6 seconds, back to black glass. Also `begin` looks at one cell of each pane (260 looks) and lays anew every pane that is not black. So it is whole even after a restart or a lost fight.
- **Cost:** a pane is about 35 `setBlock` calls, without neighbour updates. Glass and air pass light alike, so no light is worked out again.

### Falling in
Falling never kills, and here it is worth seeing once.
1. The hunter drops through the black sheet. Sound goes dull at once. A blue-green edge closes round the screen.
2. They **sink slowly for about 25 ticks,** 7 blocks, with the whole ward clear and bright below them, nearer than it ever was. **The bed under them has its sheet turned back.** No other bed has.
3. At y -7 they are set back on the last white ice or stone they stood on. It costs **10% of full health.**
4. **Chilled for 5 seconds:** Slowness I and rime at the edge of the screen. They cannot be hurt for the first 30 ticks.

**The family's twist, *Bitter Cold*, is reshaped to this.** Today it slows every hunter all the time. In a hall this wide that is only dull. Line: **"The cold is under the ice. Stay above it."**

A creature that goes in loses 15% of its health and is set on the nearest white cell after 2 seconds, down on its knees for 2 more. So opening the ice is a weapon for both sides, and nothing can be stuck below.

## 3. Drawing
`12-frozen-reservoir.svg`: plan from above with the ward below shown through the ice; the long section at x 0; how the ice is laid; the five steps of a pane; the creatures beside a hunter.

## 4. Materials and light
**The floor's own three: black clear ice, snow, frosted pale brick.** Floor 7 is water and tarred oak under low vaults; this is glass and white in the widest room so far.

| Part | Blocks |
|---|---|
| Lake | `black_stained_glass`, `snow_block`, `calcite`; scars `white_stained_glass` |
| Old cuts | `white_stained_glass`, lines between of `snow_block` |
| Quay, Landing | `polished_deepslate`, `polished_tuff` joints each 6; edge row `polished_blackstone_slab` with a brass strip (`waxed_cut_copper_slab` one in four). A red runner 5 wide on the Landing, stiff and white at its end |
| Walls | `tuff_bricks` and `calcite` in courses; piers `polished_basalt`; foot row `packed_ice` one in three, rising to y 3 |
| Vault | `deepslate_tiles`, ribs `tuff_bricks`, `packed_ice` and `snow_block` in the ribs' corners |
| The fall | `blue_ice` in its folds, `packed_ice` on its backs, `light_blue_stained_glass` skin over the three lamps, foot `snow_block` with half steps to the quay |
| Sluice gate | `waxed_oxidized_cut_copper` and `waxed_oxidized_copper`, frame `polished_blackstone_bricks` |
| Basin and bed | `blackstone`, `black_concrete`, silt of `gray_concrete_powder` on solid ground |
| Sunken Ward | walls `tuff_bricks`, broken off at 3 to 5 high; floor `calcite` and `polished_tuff` in tiles; `red_wool` runner 5 wide with a brass border |

`packed_ice` and `blue_ice` never melt, but they slide: they are used only where nobody walks.

**The ward is floor 2's module,** measure for measure: bays of 12, beds at |x| 11.5, curtain rails, runner, ward lamp with its globe 7.6 above the floor. Seven bays, 28 beds. Its roof is gone but for the bare iron ribs, one each bay, with the lamp hanging from its middle.

**Seen through the ice, also with shaders**
1. **Everything down there is solid and gives its own light, or stands before something that does.** Solid things are drawn before glass by the game and by shader packs alike, so they always show through one pane. Nothing see-through is laid below the ice.
2. **One layer only.** Two panes of dark glass over each other would be black. That is also why no water is used.
3. **Ward lamps:** the glowing globe (`LAMP`) with `light` 15 beside it, 7 of them, and `light` 12 at each second bed. Floor and sheets are pale, so they throw it back. The ward is the brightest place on the floor, brighter than the hall. That is what makes a window of the ice.
4. **Eight lamp posts** stand on the lake's bed outside the ward, so the depth goes on under all of the lake.
5. **Close under the ice,** y -1.4 to -2.5, float 24 small things: a slipper, a cup, a crutch, a sheet spread flat, a chessboard's pieces, a hairbrush. They tell the eye where the ice ends and how deep it goes on. Curtains below stream upward, slowly.
6. **If a pack's reflections hide the ward** even from above, raise the lamps' `light` cells and put a second row at y -6. The rules of the fight never depend on seeing the ward: cracks, edges and rings lie on top of the ice and glow by themselves.

**Light above:** three great lamps behind the fall (`light` 15 behind the glass skin, pale blue-white); 16 rimed lanterns on the quay's piers (`lantern`, with `light` 12); iron poles with a small lamp where ridges meet, 9 of them. Unseen `light` of 11 at y 5 along each ridge every 7 blocks, 9 over black ice every 10. The black glass takes no light, but whoever stands on it does. No white ice under 9.

**Accent: drowned gold, `#ffd98a`, only ever below the ice.** Above it all is blue-white (`#bfe0ff`). Orange (`#ff9a3c`) is only danger. No violet on this floor.

## 5. Carved models

| Model | Size (blocks) | Count | Moves |
|---|---|---|---|
| Hall fittings: icicles (about 120, 1 to 9 long), pier lanterns, pole lamps, ice heaps, rope, sledges | whole hall | 1 | No; far lanterns sway |
| Sluice: gate leaf's rivets and teeth, two chains, winding wheel 7 across, folds and frozen spray of the fall | 34 x 46 | 1 | No |
| Ward: 28 beds, rails, lockers, iron ribs, 8 lamp posts | 32 x 84 x 11 | 1 | No |
| Ward's curtains, streaming upward | 4 x 3 | 28 in 1 model | Sway; only the nearest 10 |
| Ward lamps | 2.6 across | 7 | Turned up and down |
| Turned-down sheet | 1 x 1.3 | 1 | Folds back; is put on the bed that is wanted |
| Things afloat under the ice | 0.2 to 2 | 24 in 1 model | Bob by a hand's breadth |
| Stair Head: broken lintel, door, **bolt as thick as an arm on the outside,** key on its hook, windows lit from within | 9 x 9 x 11 | 1 | No |
| Ice barge with saws and tongs; hoist with an empty sling | 18 x 6 x 5; 6 high | 2 | Sling turns |
| Crack, four shapes | 5.5 across | up to 8 | Grows |
| Open pane: rim plates and black sheet | 8 across | up to 6 | Plates tilt, rings run |
| Line cut by a Skimmer | 10 long | up to 8 | Drawn, fades |
| Hanging Pendants | 3.4 long | 3 | Turn a little |
| The lift's car | as built | 1 | Gate |

At most 40 in view with creatures, about 20 moving: the caps on cracks, holes and lines are there for that.

The Stair Head's shaft goes down to the lake's bed. Its windows are lit all the way, a string of gold squares going down into the dark. No toe tag appears on this floor: the beds are empty.

**Ends of floor 11's threads.** Its drain comes out in the vault over (40, -27): the longest icicle hangs there, and it drips all the time, one clear drop into the old cuts. Its violet main at (40, -62) passes down inside the rock behind the wall and is not seen here.

## 6. Creatures
**Newer than the tables below: section 12, the mob overhaul (new attacks, movement and damage shares).**

Four kinds, 12 in all: six Skimmers, three Pendants, two Burdens, the Tender. None of them is a frozen patient or a person in ice: those belong to floor 11.

**Numbers.** 1.0 at level 158 is 20 health and 3 damage before levels: about **2,100 health and a blow of 20.4** before armour. Level 150 is a step in `Mobs`, so this is a third more health than on floor 9. The limit for a blow is 60, half of the First Patient's 121. The heaviest here is 2.4 (49). The numbers in brackets are before armour.

### Skimmer (weak, 0.5; six): "mind the lines"
**Look.** A pond skater of clear ice. A body like a splinter, 2 long and thin as a wrist, with one white thread in it. Four legs, 4.5 across, each ending in a long skate. 1.2 high. From 30 blocks: a white star sliding without a sound.

**Behaviour.** Never walks. It glides 10 blocks dead straight in 20 ticks, stands still for 14, turns, glides. Its skates **cut a white line** that stays for 12 seconds. **Where a line crosses another on black ice, that pane goes** (step 3 at once). On white ice lines do nothing. It tries to lay its second line under a hunter who stands still.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Glide | Hind legs draw back, a thin pale line runs out ahead of it over the ice, 14 ticks | 10 long, 1.6 wide | 0.6 (12) | 2.5 s | Step aside, or parry: it spins off and lies on its back for 2.5 s | Yes |
| Nick | Lifts one skate, 12 ticks | 2.4 | 0.4 (8) | 2 s | Any | Yes |

**Numbers.** Body 1.4 wide, 1.1 high. At most 3 awake at once. **Sounds.** A skate on ice; a glass bead rolling. **Death.** The thread goes out, and it slides on, in the way it was going, and falls apart as it slides.

### Pendant (soldier, 1.0; three): "it was an icicle"
**Look.** One of the icicles. Hanging it is a cone 3.4 long with small ones round its shoulder like the drops of a chandelier. Down on the ice it stands on its point; three thin legs unfold from its shoulders and lift it. From 30 blocks: a chandelier walking. **How to know it above:** all icicles drip. It does not, and it turns to follow you.

**Behaviour.** Falls once, on a hunter who stops below it or when its group wakes. Then it stalks on foot at 3.5 blocks a second, best at a sword's length and a half.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Fall | A crack from above, ice dust drifts down, an orange ring, 26 ticks | 1.8 round | 1.6 (33) | once | Leave the ring. On black ice the pane goes 30 ticks later. It is **stuck by its point for 2 s**: a quarter more damage | No (from above) |
| Lance | Leans back on two legs, the point comes up and brightens, 16 ticks | 4.5 straight, 1 wide | 1.1 (22) | 3 s | Sidestep or parry | Yes |
| Shed | Shakes, a rising chime, five small orange rings, 24 ticks | 5 rings of 1 round, within 6 of it | 0.7 (14) each | 7 s | Stand between the rings. They crack black ice | No |

**Numbers.** Body 1.3 wide, 3.2 high. **Sounds.** A finger on the rim of a glass. **Death.** The legs fold, it stands on its point for a moment, quite straight, and splits from top to bottom.

### Burden (heavy, 2.5; two): "choose its ground"
**Look.** A block of black lake ice, 3 x 3 x 2, uncut and clear, and **in it a ward lamp, still lit.** Under it, bent flat by the weight, something broad and low in stiff grey canvas and rope, with four short legs. Two long arms end in iron ice tongs. The head is never seen. 4.2 high. From 30 blocks: a lit lamp that walks.

**Behaviour.** Slow, 2.8 blocks a second. **It knows that black ice does not bear it** and keeps to the white, cutting off the roads. It steps onto black only after a hunter who is within 7 of it. Then each pane it treads cracks, and if it stands on a cracked one that pane goes in 30 ticks, under it too. **In the water it hangs by its tongs to the edge for 5 seconds,** has lost 15% of its health and takes 30% more. So the hunter's best move is to stand where it is dangerous, and leave in time.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Set down | Straightens for the first time, block held high, the lamp flares, orange ring, 26 ticks | 3.4 round, 3 before it | 2.4 (49) | 7 s | Leave the ring. Black panes in it crack, or go if cracked | No (from above) |
| Tongs | Both arms drawn wide, iron opens with a clack, 18 ticks | 4, 140 degrees | 1.4 (29) | 3 s | Parry, or step in under the block | Yes |
| Shove | Lets the block down on the ice before it and leans, a long scrape, a pale lane, 22 ticks | 10 straight, 3 wide | 1.6 (33), pushes 4 | 8 s | Out of the lane. An ice heap or the barge stops it: stunned for 3 s | Yes |

At half health the block splits. The light leaks out, and it is a fifth quicker. **Numbers.** Body 2.6 wide, 3.8 high; keeps to cells with 3 free. **Sounds.** Rope under strain; the ice groaning at each step, heard from far. **Death.** It sets the block down, with care, and lies down beside it. The lamp burns on till the end of the fight.

### The Tender (heavy, 3.0; one): "listen for the hand"
**Look.** 26 long. A pale, slow, deep-water body, thin as a ribbon toward its end, clear enough at the edge to show gold when a lamp is behind it. A stiff white frill stands round its head in pleats, like a starched cap. The face is smooth and kind, and the eyes are shut. Four arms on each side, jointed twice, thin, with **broad soft hands 1.9 across.** Out of the ice it stands 5 high in the hole it has made, two arms on the surface like someone leaning on a table. No blood, no teeth. From 30 blocks: a nurse at a window, and the window is the floor.

**Behaviour.** Until the last fight she is only seen: a long shape crossing a far lamp, twice, at the wake of groups 2 and 4. She cannot be reached there. In the fight she keeps three steps.

1. **Below.** She swims under the ice, her whole length before the lit ward, 9 blocks a second. She cannot be struck. 3 to 5 seconds.
2. **Knock.** An open hand is laid against the underside of a black pane, big and pale, seen through it. **Three knocks, 12 ticks apart.** With the first the pane is cracked, with the last it goes orange: 54 ticks from first knock to break. She picks the pane under a hunter; if they stand on white or stone, the nearest black one within 9. If none is left there, the nearest scar goes clear again first (3 seconds, a wet hiss), and then she knocks on it. White itself never breaks.
3. **Up** for 13 seconds, or until she has lost 20% of her health. Then she folds down again, 16 ticks, and can still be struck. The first time a clean parry is made on her she is held where she is, open for 3 seconds, 25% more damage.

From one third of her health she **knocks with two hands at two panes** at once. Only one of them is orange at the third knock. The other hand just waves.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Breaking through | The three knocks; orange for the last 30 ticks | the pane | A fall; 0.8 (16) to who is still on it | - | Leave | No (from below) |
| Hand | One arm rises over her, the palm opens, orange ring, 20 ticks | 10; ring of 2 round | 1.6 (33) | 2.5 s | Leave the ring, then strike the hand: it lies there 20 ticks and counts as her | No (from above) |
| Smooth the sheet | One arm laid far out to the side, a low hush, a pale fan on the ice, 22 ticks | 3 to 9, 200 degrees | 1.8 (37), pushes 3 | 5 s | Parry, or go in: within 3 of her it passes over | Yes |
| Take by the hand | A hand slides out along the ice, palm up, waiting, 18 ticks, then closes | 9 straight, 1.6 wide | 0.5 (10), then draws to the hole at 1.2 blocks a second | 9 s | Parry, or strike the wrist for 3% of her health: it lets go. Who is drawn in has a fall, no more. Never two hunters at once | Yes |

**Numbers.** Health 3.0, about 6,300. Body when up 2.6 wide, 4.8 high. Not pushed, never leaves her hole. **Sounds.** No voice. Wet cloth, breath, and a slow hum of three notes, once, under water. **Death:** the end of section 7.

## 7. The fight, minute by minute
12 creatures, worth 14 ordinary ones. One hunter: about 5 minutes. At most 6 awake for one hunter, one more for each further hunter, up to 9; here never more than 4 for one.

| Time | Group | Where | What wakes it | How the room joins in |
|---|---|---|---|---|
| 0:00 | - | Landing | - | Silence. One's own steps change from stone to glass |
| 0:20 | 1: 2 Skimmers | (4, 35) | A hunter on the lake, z under 50 | The lesson. Their first two lines cross 9 before the hunter, on black ice, and the first pane goes with nobody on it |
| 1:00 | 2: 2 Pendants | over (-15, 7) and (-22, 12) | Group 1 down and a hunter within 16 of (-18, 10) | Ridge and black ice side by side. Far off a long shape crosses a lamp |
| 1:45 | 3: 1 Burden, 1 Skimmer | (26, -15) | A hunter within 24, or north of z -4 on the east half | The Burden holds the road at (24, -8). The black pane beside it is the answer; the Skimmer cracks it for you |
| 2:35 | 4: 1 Burden, 1 Skimmer | (-36, -26) | Group 3 down, a hunter within 26 | A knot of four white roads, no wall near. The old cuts lie behind for a breath |
| 3:25 | 5: the Tender | the Window | Section 8 | The whole Window, pane after pane |
| 4:00 | 5: 2 Skimmers | from the north ridge, (-2, -50) | She has lost a third | Their lines open panes she has not touched |
| 4:30 | 5: 1 Pendant | over the hunter | She has lost two thirds | Up and down at the same time |
| 5:10 | - | - | The last one down | The end |

- **By the second way** groups 1 to 4 are the same but come in the hunter's order: each wakes by nearness alone if a hunter comes within 14. The Tender waits until all four groups are down.
- **Hunters who stay on white** are safe from breaking ice and from nothing else. Everything here can walk on white, or reach it.
- **Hunters on the quay:** the lake touches it all round, and her arms reach 10. There is no place on the quay out of reach but the Landing, and she waits below while everyone is in there.
- **For a party:** the panes of all share the caps, so four hunters do not mean four times the holes. She knocks for one at a time, and the others have her back. Spread out, and call out where the hand is.
- **No stragglers:** a creature that has not moved for 4 seconds though it wants to is set on the nearest white cell. One without a hunter within 30 for 30 seconds comes along the ridges.

**The end.** At her last blow she does not cry out. The arms let go of the ice, one hand after the other. The black sheet in the hole clears like glass. She sinks, on her back, slowly, and through it the hunter sees her settle along the red runner, all her length, between the beds. The lamps turn down by themselves, one after another, from white to a low gold. **None goes out.** The scars clear and the whole lake is black and whole again. For as long as the hunters stay, there is a ward below them with the night lights on, and at last somebody sleeping in it.

## 8. The moment: she knocks
**Trigger:** groups 1 to 4 down, and a hunter on the lake within 15 of (0, -12). Once a visit. The first to come is its middle; "their pane" is the black one nearest to them at second 9. Nothing does harm before second 14.

| Second | Seen | Heard |
|---|---|---|
| 0 | The seven lamps below sink to a spark. All cracks close | The lake's groans stop. Nothing is left |
| 2 | At the south end of the ward the first lamp turns up, bright. Something very long has just passed under it | A tap turned: a small brass squeak, far down |
| 3 to 7 | The second, third, fourth, each brighter than it ever was. Between two lamps one sees arms on both sides, touching the foot of each bed as they pass | The same squeak each time, nearer. Under it three hummed notes |
| 8 | The lamp nearest to the hunter turns up. The shape stops there, and curls so that its head is under them | The humming stops |
| 9 | One hand takes the corner of a sheet and **folds it back.** The bed is ready | Cloth |
| 10.5 | She rises toward the ice. The face comes up under their feet until it fills the pane. The eyes are shut | Nothing at all |
| 12 | An open hand is laid flat against the ice from below. It is as wide as the hunter is tall | A soft slap, close, under the boots |
| 12.8, 13.4, 14 | **She knocks.** Three times. White cracks run out from her knuckles at each | Three blows on a door |
| 14 | The pane's edge goes orange: 30 ticks | Ticking, rising |
| 15.5 | It breaks, plates stand up, and she comes through and leans on the ice | The clap, a rain of glass, and all sound back at once |

If the hunters leave the lake during it, she waits with her hand on the ice and goes on when one is back.

The violet star on the drawing is at (0, -12), over the ward's aisle.

## 9. Sound and air
- **Under everything: silence.** No background loop at all, the only floor without one. Steps are heard clearly (glass, snow, stone) with a long echo, one's own a second time from the far wall after 12 ticks, very faint.
- **The ice speaks,** every 20 to 50 seconds, from a far random place: `block.beacon.deactivate` at 0.5, or `entity.elder_guardian.ambient_land` at 0.5, with a run of `block.glass.hit` from low to high. So the first real crack is believed.
- **Panes:** cracked `block.glass.hit` at 0.5 with `block.chain.hit` at 0.5; going, `block.glass.step` each 3 ticks, pitch rising 0.8 to 1.6; open `block.glass.break` at 0.5 and 0.8 with `entity.generic.splash` at 0.6; scar `block.powder_snow.place` at 0.6.
- **Skimmer:** `block.glass.step` at 1.8, `entity.breeze.slide` at 1.6. **Pendant:** `block.amethyst_block.chime` at 0.7, landing `block.anvil.land` at 1.4 with glass. **Burden:** `block.wool.step`, `block.chain.place` at 0.6, set down `block.heavy_core.place` at 0.5. **Tender:** knock `entity.zombie.attack_wooden_door` at 0.5 with `block.glass.hit` at 0.5; hand `block.wet_sponge.place` at 0.6; hum `block.note_block.flute`, three notes, muffled. No bell: it belongs to 1 and 19.
- **Under water:** `ambient.underwater.enter`, `ambient.underwater.loop` for the 25 ticks, `ambient.underwater.exit`.
- **Particles,** at most 70: single snow grains falling straight down from the vault; drips from icicles that end in a ring on the ice; breath before the hunter's face; pale motes in the ward's lamplight.
- **Fog.** Above: `0x0A1018`, from 60 to 240 blocks: the fall must be read from the lift. With the camera under the ice: `0x0C2A33`, from 6 to 45.

## 10. Building notes
**Blocks, about 105,000** of 250,000.

| Part | Blocks |
|---|---|
| Ice surface | 12,000 |
| Lake bed, basin wall | 18,000 |
| Quay and Landing, two thick | 9,000 |
| Hall walls and piers | 18,000 |
| Vault and ribs | 26,000 |
| Sluice and fall, hollow | 14,000 |
| Ward, Stair Head's shaft, barge | 7,000 |
| Unseen barriers and lights | 1,000 |

Room: x -78..78, y -18..52, z -79..79. `entry()` is (0, 1, 70), `heart()` is (0, 0, -12).

**From the base:** `FloorCanvas`; `FloorPlan.fallBelow()` = -7, `fallCost()` = 0.10, `safe()` = false on every cell that is black in `pane(x, z)`; `mark` for all rings; `swing`; `stage.after`; `SculptProps.bed` and floor 2's ward pieces, copied in until there is a shared one.

**Counting creatures.** `FloorCheck` wants every creature of `begin` within walking reach. So only Skimmers and Burdens of groups 1, 3 and 4 are put there (6 in all). The three Pendants hang as props, and she is one too until second 14. `stage.owe(6)` in `begin`; each one calls `stage.paid()` as it is added: 3 Pendants, the Tender, 2 Skimmers. `enemies()` is 12.

**Files:** `Floor12` (room, blocks, fight), `Floor12Ice` (`pane`, steps, caps, healing, falls), `Floor12Skimmer`, `Floor12Pendant`, `Floor12Burden`, `Floor12Tender`, `Floor12Shapes`, `client/Floor12Art`.

**Hard parts**
1. **The look through the glass.** Try this first of all, before anything is carved: 40 x 40 of glass over seven lamps and a pale floor, plain and with Complementary Reimagined, from standing height and from the quay. If the glass texture's frame shows as a grid, ask the lead for a plain clear block of the mod's own; everything else stays as it is.
2. **Sinking slowly.** On passing y -1.2 set the fall to 0.16 a tick once (`hurtMarked`), and give Slow Falling for 2 seconds. That makes 7 blocks in about 25 ticks, and the hunter's own game does it smoothly. Take the effect off when they are set back. A hunter who flies or dashes out again is simply out.
3. **Set back only once.** Remember who is sinking. The base lifts them at y -7; the floor sees that they are up again and gives the 30 ticks and the chill.
4. **Straight glides.** A Skimmer does not use path search. It picks one of 16 directions whose next 10 blocks are free ice and moves by hand. No free one: it hops 2 and picks again.
5. **Paths for the others:** open panes must count as walls. Override what a fall costs so that no creature ever chooses to drop in, and let a new path be made when a pane opens or heals. The Burden adds a high cost to black cells.
6. **The Tender's body** is one creature with two looks. Below: 26 long, drawn along the way she has swum in the last 3 seconds, body moved by hand without gravity at y -5, thin enough to pass between the ribs' tops (y -6) and the ice. Up: only the front part. Her box while below must not be struck: `untouched` returns true.
7. **Holes with shaders.** Black on black would be a trap. The rim plates must glow (style `GLOW` at 0.6, colour `#dcecf6`) and stand 0.4 high. Look at this in the first pictures.
8. **Skills that throw hunters far:** set back is always to white or stone, so a dash into a hole costs the same as a step.

**Order.** 1 the test of the glass. 2 lake, bed, ward, lamps: walk it. 3 hall, vault, Sluice, Landing. 4 `Floor12Ice` with a test key: break every pane once, fall into each. 5 Skimmer and lines. 6 Burden. 7 Pendant. 8 Tender, first up, then below. 9 the moment and the end. 10 sounds, small things, Stair Head, barge.

**Pictures (`views()`):** lift door; straight down from the ice at (0, 24); flat over the ice from the quay; Stair Head with bolt and key; a pane in each step; a Skimmer's lines crossing; Pendant above and landing; Burden with its lamp, and hanging in the hole; Tender below at full length; the hand under the ice; the Tender up, each attack; sinking, looking down; the end.

**To check in the test batch:** all 260 panes break, heal and are black again at the next `begin`; no ice melts in an hour; no hunter or creature is left below; the first pane in the lesson never breaks under anybody; every orange edge lasts 30 ticks; the fight can be won from white ice alone, and with sound off (cracks and orange edges are enough); 100 frames a second looking down in the Window with 6 open panes.

## 11. Choices made
1. **White holds, black breaks.** One rule, two colours. A pane breaks once, then heals white and holds.
2. **The ice is black glass, one block thick, over empty air.** No water is laid. It does not slide.
3. **A fall is slow and shows the ward,** costs 10% of health, and chills for 5 seconds. It could cost more; it should stay slow.
4. **"Bitter Cold" no longer slows everyone all the time,** only who fell in.
5. **The ward was drowned on purpose:** a bolt outside, a key on a hook. The other way: an accident, with the door merely frozen shut.
6. **It is built to the measures of floor 2's ward,** so a hunter knows the room before they know why.
7. **The ice of floor 11 was sawn here,** right beside the lit ward. The ward's own patients are missing and nothing says where they went. Floor 11 says its frozen are the theatre's audience, so they are not these.
8. **The one under the ice is a nurse who still tends the empty beds.** Kind, silent, eyes shut. She kills nobody in the story; she wants to put them to bed. Harder choice: open her eyes at one third of her health.
9. **She is a heavy at 3.0,** a little over the guide's 2.5, as the Governor on floor 6 was. She has no bar, since this is not an elite floor.
10. **Four creatures:** Skimmer, Pendant, Burden, Tender. Names are placeholders.
11. **The lamps never go out,** also after the win. She is seen lying in the aisle as long as hunters stay.
12. **No background sound at all.** If it feels like a fault and not like silence, add one very low note.
13. **The turned-down bed** under whoever falls is a small thing, never pointed out.

## 12. Mob overhaul (2026-12-25)
Built, compiled, **not tested**: no game was run. Shares are of the creature's usual blow; no single blow is above 1.6. Pushes go through `Fight.throwBack`.

| Creature | New attack | New movement | Shares now |
|---|---|---|---|
| Skimmer | **Spray:** where a glide ends within 4.4 of a hunter it sets its skates across (14 ticks, a pale fan on the ice) and shaves ice over 110 degrees. Frost, cannot be parried | **Figure of eight:** a ring marks the middle, where the hunter stands. It goes twice through it, 76 ticks in all, and cuts both strokes. Where they cross on black ice, the pane goes. Parry it and it spins off | Glide and eight 0.6, nick 0.5, spray 0.5 |
| Pendant | **Shatter:** legs drawn in, a rising chime, a ring 4 wide, 24 ticks; then shards fly all round. Frost, cracks the pane. For the next 2 s only a thin core stands there (a quarter more damage) until the shards creep home | **Climb:** up a thread of ice to 8.5 over the lake, one swing across to over a hunter, and the old fall again with its own ring and 26 ticks. Every 17 to 23 s. Between its blows it circles at 5.6 blocks | Fall 1.5, lance 1.1, shed 0.7 each, shatter 1.2 |
| Burden | **Tongs take hold:** both open low before it, ring, 20 ticks. Parry stops it. It lifts the hunter, turns and walks to the nearest thin ice, whose edge goes orange for its 30 ticks, and lets go over the hole after 40. A friend's blow frees them. With no thin ice near, they are dropped hard on the ice | **Load as a shield:** the block goes down before it and it comes on behind, slow to turn, up to 6 s. From the front (55 degrees to each side) it takes a quarter of the damage. Near enough, it goes straight over into the shove | Set down 1.6, tongs 1.2, shove 1.5, hold 0.5, then 0.5 into the hole or 1.0 on the ice |
| The Tender | **Slab:** at whoever stands more than 9.8 away (up to 32). She breaks it from the rim, lifts it over her cap with both hands, throws at 28 ticks; the ring lies there from tick 14 until it lands. Frost on a direct hit, cracks the pane | **Under the sheet to the far hunter:** each dive picks the farthest within 50 blocks, not the same one twice if there is another. She lays her arms back and shoots along; a pale ring on the ice over her shows where she is | Hand 1.4, smooth 1.4, take 0.5, breaking through 0.8, slab 1.3 |

**Choices (Claude's, for the owner to change)**
1. The eight cuts only the two strokes through its middle, not its loops, so the pane under the hunter is the one that goes.
2. The Pendant may now fall again and again; before it fell once. It cannot be staggered on its thread, but it can be shot there. It climbs only where nothing taller than the ice stands in the way.
3. The Burden's drop keeps the floor's rule that orange always burns for 30 ticks. The fall costs its usual tenth of health on top.
4. Shed's five rings are wider now, so they lie farther apart (3.7) and there is still room between them.
5. The Tender's leading by the hand stays as it was: a slow pull, ended by hurting her.

**Never stuck or unseen**
- Any act that breaks off the Pendant's climb or fall gives it back its weight and its body, death too. If the ice under its new place has gone, it comes down on the nearest that holds.
- The Burden never stands on the pane it opens. Stagger, water, death or a friend's blow open the tongs.
- The shared kick is off while a creature hangs in the water or kneels, while the Burden grabs or carries, and while the Tender is below, rising or folding.
- The Tender turns tighter the faster she swims, and after 12 s turns at once, so she cannot circle a hole for ever.

**To look at in play:** which way the Skimmer leans in its loops; whether the thread of the Pendant looks right under the high vault; whether the Burden's tongs close round the hunter; whether the thrown slab leaves from the Tender's hands. New pictures for `views()`: spray, eight, shatter, climb, grab, shield, slab.
