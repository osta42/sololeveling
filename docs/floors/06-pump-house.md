# Floor 6: The Pump House

Constructs, level 127, 130 x 90 x 55 blocks. Planned 2026-12-24. Drawing: `06-pump-house.svg` / `.png`. All picks here are Claude's, for the owner to change (section 11).

Places are written (x, z): x grows east, z grows south, (0, 0) is the middle of the hall. y 0 is where hunters' feet are on the main floor. "Beat" always means one beat of the pumps.

## 1. In one paragraph
The gate opens and the floor is shaking, slowly, like the chest of something asleep. A stone causeway runs north under an iron tower. Overhead a beam as long as a street tips like a scale. On each side a glass piston as wide as a house sinks into a lake of violet light: left, *lub*; right, *dub*. At the far end the fluid falls through one great glass pipe into the dark. Machines hop, strike and breathe in time with it, and so do the vents in the floor. Learn the beat and the fight opens up. But each machine you break takes a load off the engine, and it runs faster. By the end it is racing, and so are you. Then the last one falls, the engine runs wild, and it stops. Silence. From far below, something else beats once. The pumps pick up its time. They were never the heart. They were only keeping up with it.

## 2. Layout

| Area | Where | Size | Feet at y | For |
|---|---|---|---|---|
| Gate Deck | x -14..14, z 28..44 | 28 x 16 | 0 | The lift at (0, 38). Safe: no vents. The first look |
| Causeway | x -8..8 at its narrowest, z -16..28 | 16 x 44 | 0 | Group 1. Stone; the only wide straight |
| Beam Tower | (0, -6), four legs | 14 x 14, opening 9 wide, 14 high | 0 | Stands over the causeway. Group 4. The figure of eight crosses here |
| West Tank | centre (-32, -6) | 48 across, fluid at y -6, bed at y -12 | - | Danger: the fall |
| West Ring | round the west piston, 8 to 14 from its centre | 6 wide | 0 | Group 2 |
| East Tank | centre (32, -6) | as the west | - | The fall is deeper here |
| East Ring | round the east piston | 6 wide | 5 | Group 5, fought from above |
| Bridges | west: E, W, N. East: W, E, N | 5 wide, 10 long | 0 to 5 | Copper grates; the light of the tank comes up through them |
| Quays | x -63..-56 and x 56..63, and the stone corners outside the tanks | 7 wide at the narrowest | 0 | The second way. No vents. Valve wheels at (-60, 10) and (60, 10) |
| North Deck | z -43..-30, whole width; middle bay x -14..14 south to z -22 | 126 x 13, middle 28 x 15 | 3 | Groups 3 and 6. The last fight |
| The Main | in an apse of the north wall, (0, -42) | glass pipe 8 across, brass collar 10 | - | The great thing seen from the lift |
| Header | on the north wall, x -36..36, z -44..-38 | glass trough 72 x 6 x 6 | 24 to 30 | Takes what the pistons lift; feeds the Main |
| Gallery | round the walls | 4 wide | 14 | Scenery only. Its ladder is broken off, and no monster uses it |

- **Main way: a figure of eight**, the road blood takes through a heart. Lift, causeway, under the tower, west ring by its south side, north bridge, North Deck, back down the middle steps to the tower, up to the east ring, round its south side, north bridge, the middle bay before the Main. About 300 blocks.
- **Second way:** from the Gate Deck along either quay to the North Deck. Flat, no vents, no fight unless a group is near. It leads to the valve wheels.
- **Steps, never jumps:** middle steps x -10..10, z -22..-16, three blocks up. Quay steps at (±60, -28), three up. East ring bridges: stairs from y 0 to 5 at the west and east, from 5 down to 3 at the north. West ring's north bridge climbs 0 to 3.
- **Places to rest one's back:** the Gate Deck; the two valve alcoves (5 x 5, set into the side walls at z 10); the feet of the four tower legs, each 3 x 3 and solid. A leg also blocks a Bellows' blast.
- **Rails:** bridges have rails of iron bars on both sides, so a bridge is safe unless a Bellows blows along it. The rings have a rail on their outer edge with eight gaps, 4 wide. The North Deck has gaps 6 wide where it meets the tanks.
- **From the lift:** near, the brass gate arch and a flywheel 9 across on each side, turning. In the middle, the causeway, the tower's legs and the lit grates. Far, framed exactly between the legs, the Main: a shaft of violet light 27 high, falling. Above it all the beam. The tower's opening shows the Main up to about y 23 from the lift door.
- **Ceiling:** an iron-ribbed barrel vault along the hall, springing at y 32 and 43 at the crown. A rib every 10 blocks, tuff between. Over the tower an eight-sided lantern of dark glass where vapour gathers and drips.

## 3. Drawing
`06-pump-house.svg`: the plan from above, and a section along x through both pistons at z -6, looking north.

## 4. Materials and light

**Structure**

| Part | Blocks |
|---|---|
| Walls to y 6 | `polished_blackstone_bricks` foot, then a dado of `calcite` with a band of `waxed_oxidized_cut_copper` at y 6 |
| Walls above | `deepslate_bricks`, `deepslate_tiles`, `tuff_bricks` panels between piers 3 wide |
| Causeway, decks | `polished_tuff` field, `polished_deepslate` joints every 5; a red runner 5 wide only on the Gate Deck, worn through (one block in five is bare) |
| Tower, vault ribs, columns | `waxed_oxidized_cut_copper` and `waxed_oxidized_copper`; joints of `waxed_exposed_cut_copper` |
| Catwalks | `waxed_oxidized_copper_grate`, edge beams `waxed_oxidized_cut_copper`, posts `polished_basalt` |
| Rails | `iron_bars`, capped at the gaps by a `waxed_copper_bulb` post, lit, so an edge without a rail is always marked |
| Tank walls | `polished_blackstone_bricks`, rim 2 wide of `waxed_cut_copper` |
| Tank fluid | y -7 `purple_stained_glass` (four in five) and `magenta_stained_glass`; under it `pearlescent_froglight` one in six, the rest `crying_obsidian` and `amethyst_block`. A carved skin moves on top |
| Ceiling | `tuff_bricks`, `deepslate_tiles` |

**This floor's own three:** oxidised copper as painted ironwork, pale calcite tile, and floors one can see through. Floor 3 is steel and belts; floor 10 is dark oak. Neither has a lit floor.

**Light, each from a thing that would give it**
- The tanks: light 15 a few blocks under the grates. With `light` blocks of 10 hidden in the edge beams, this lights every catwalk from below.
- The Main, the Header and the pistons: violet, `light` blocks of 10 to 12 behind the glass.
- `waxed_copper_bulb`, lit, warm: gap posts, tower legs at y 5, one every 9 blocks on the quays, the alcoves.
- `lantern` on chains from the vault, 12, over the causeway and North Deck at y 10. With shaders these keep stone floors readable: no walkable stone below light 9.
- **Accent: violet** (`#8a48e0`, highlight `#c9a2ff`). Warm light is only for edges, and orange only for danger.

**Light follows the beat.** The colour of all block light rises by 12% on *lub* and 6% on *dub* and fades over half a beat (in `DeepMood`, as the theatre's lamp does; no block changes). It never falls under the resting level, so the ground is always readable, and at the fastest beat it is one pulse a second, well below a flicker.

## 5. Carved models

| Model | Size (blocks) | Count | Moves |
|---|---|---|---|
| Great piston: glass cylinder, brass bands, leather-ringed plunger | 14 across, y -12 to 20 | 2 | Plunger drops 7 on its beat, rises between |
| Walking beam with its bosses and oxidised scrollwork | 72 x 3 x 5, pivot y 30 | 1 | Tips 6 degrees each way |
| Connecting rods | 1.2 x 9 | 2 | With the beam |
| The Main, collar and well | 8 across, y -12 to 30 | 1 | Bright slugs falling |
| Header trough | 72 x 6 x 6 | 1 | Its level rocks |
| Risers, piston to header | pipe size L | 2 | Slugs climbing |
| Flywheels on the Gate Deck | 9 across | 2 | Turn with the beat |
| Pulse gauge, hung on the Header's face above the Main | 7 across, y 27 | 1 | Hand jumps each beat; a red mark at the resting beat |
| Small gauges, tower legs and quays | 1.2 across | 3 | Hands |
| Tank skins | 48 across | 2 | Heave half a block, foam rings at the piston |
| Valve wheels | 2.2 across | 2 | Turn when used |
| The lift's car | as built | 1 | Gate |
| **Moving in all** | | **20** | |
| Vent plates: brass flap grille, scorched rim | 3 x 3 x 0.2 | 14 | Drawn still; steam does the rest |
| Drop pipes along the walls | pipe size M | 6 | - |
| Hanging lamps with chains | 1.5 x 6 | 8 | - |
| Gate arch, tower crown, watcher's chair, broken ladder | - | 4 | - |
| **Still in all** | | **32** | Total 52 |

**The watcher's chair** stands on the North Deck at (12, -40), facing the gauge: a plain worn chair, a lamp, a cup. The wall behind it is covered in tally strokes up to the height a seated arm can reach, thousands of them. Nobody sits there. That is the whole story of this floor.

### 5a. The violet fluid thread: how every tube looks
**Floors 9, 13, 15 and 20 follow this.** The built `Sculpt.tube` with `TUBE` is one dull purple rope. The new shape is `pipe(a, b, sag, size, flow)`, and it replaces `tube` wherever the mat is `TUBE`. The First Patient's and the Surgeon's own tubes should change with it; that is for the lead session.

| Size | Glass across | Bands every | Used for |
|---|---|---|---|
| S, line | 0.3 | 1.5 | Drips, bedside stands, a monster's hoses |
| M, pipe | 0.8 | 3 | The usual one: along walls, across a room, to a bed |
| L, main | 2.0 | 4 | Between rooms and great machines |
| XL | 8 and over | 6 | Only here: the Main and the pistons |

- **Section:** two boxes crossed at 45 degrees, so it reads as round. S is one box.
- **Glass:** drawn solid, painted as if seen through. The outer eighth on each side is dark edge `#2a2040`. The middle is fluid `#8a48e0`, with a darker foot `#5f2fa8`. One hard highlight, a sixteenth wide, `#e6d6ff`, runs along the upper left. No real see-through except XL.
- **Bands:** brass `#a87a34`, a quarter of the glass's width long, standing out by an eighth of it, with two bolts in old brass `#6e5228`. Every third band is double, with a small brass cap on top. Both ends are always a brass collar one and a half bands long. A tube never just stops in a wall.
- **Glow:** faint. The fluid is `FLUIDP` (glow 0.6) and the bands do not glow. Where a tube should light a room, a `light` block of 6 sits under every second band; 10 for L.
- **Flow:** a brighter slug (`#c9a2ff`, three widths long, soft ends) runs along the tube at 6 blocks a second, one per beat. Everywhere but on floor 6 a beat is 40 ticks. **It always moves toward the king: down, or toward the next way down.** Only the risers on this floor climb.
- **Hanging:** sag is a twelfth of the span, never more than 4 blocks. Over 12 blocks it hangs from a brass ring on a chain.
- **Cut or empty:** glass `#1c1828`, a dried violet line along the foot, no slug. A cut end drips one drop a second. A shattered one leaves jagged glass in its collar.
- **Slug as code:** one or two small bones moved along the line by the pose, not a changing texture.

## 6. Monsters
Four kinds, all driven by pressure and valves. No blades, saws, arms or belts: those are floor 3's. Every one has a **glass part with violet light in it**, green copper plates, and a leather joint. Floor 3's makers are bright steel.

**Numbers.** 1.0 is an ordinary monster at level 127: 20 health and 3 damage before levels, so about **1,344 health and 17.3 damage** before armour. The heaviest blow here is 2.6 (45), under half of the Surgeon's 95. Defence and posture are as for every monster.

**The beat** is one clock for the whole floor.

| Step | Machines down | One beat | Dub after lub | Light wind-up | Heavy wind-up |
|---|---|---|---|---|---|
| I | 0 to 2 | 40 ticks | 10 | 20 | 40 |
| II | 3 to 5 | 34 | 9 | 17 | 34 |
| III | 6 to 10 | 28 | 9 | 14 | 28 |
| IV | 11 to 13 | 24 | 8 | 12 | 24 |
| V | 14 and more | 20 | 8 | 12 | 20 |

- **All blows land on a beat.** A machine that wants to strike waits for the last moment it can begin a full wind-up, so a warning is never shorter than the table.
- A step comes in over four beats, with a clank of the tower's gear. It never changes the beat of a blow already begun.
- *Dub* is never nearer than 8 ticks: the game allows a second parry 5 ticks after a clean one.

**The twist, Iron Hide, reshaped: "Valves".** Constructs still shrug off a fifth of every blow. But for 10 ticks after each *lub* their valves lift: seams glow, steam puffs, and they take full damage. So the best time to hit is just after they do. The faster the heart, the more of the time they are open: a quarter at step I, half at step V. This keeps the last fight from dragging.

### Spigot (weak, 0.5), 7 of them
- **Look:** 1.4 high, 1 wide. A round glass jar of violet fluid on three bent brass legs, a tap for a nose, and a red-painted valve wheel for a hat. From 30 blocks: a hopping lamp with a wheel on top.
- **Does:** moves only on the beat, one hop of 2.5 blocks on each *lub*; between beats it stands quite still. Keeps 5 to 9 away, then comes in when a hunter is busy with something else. Any blow sends it twice as far as usual.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Spurt | Tap lifts, jar brightens, a rising squeak (light) | 10, one bolt | 0.6 | 3 beats | Step aside, or stand behind a leg | No (fluid) |
| Burst | Squats within 2.5 blocks, wheel spins, whistle, orange ring on the floor (heavy) | 2.5 round | 1.4 | once: it dies | Leave the ring, or knock it away: the ring goes with it | No |

- **Dies:** the jar empties through the tap, the legs fold, the wheel rolls off and falls flat.

### Turncock (soldier, 1.0), 6 of them
- **Look:** 2.7 high, thin and stooped. A long oilskin coat of green copper scales, a heavy round helmet with one glass port full of violet light, a hose from helmet to back. Carries a T-shaped valve key 3 blocks long. From 30 blocks: a lit porthole over a great T. The name is the old word for the one who opened a town's water.
- **Does:** walks slowly and steadily, always comes to face its hunter. Two never strike at the same hunter on the same beat.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Lub-dub | Key drawn back to the shoulder, port flares, a ratchet's clicks (light) | 4, arc 110 degrees; second blow on *dub* | 0.7, then 0.9 | 3 beats | Parry both, or dodge through and hit its back | Yes, both |
| Prod | Key levelled like a spear, one long hiss (heavy) | 6 straight, 1.5 wide | 1.2, pushes 3 | 5 beats | Sidestep, or parry | Yes |
| Force a vent | Kneels and sets its key in a vent plate within 4 (heavy); the vent glows at once | the vent, 2 round | the vent's | 8 beats | Hit it: 4% of its health in damage and the key slips, it is open for 2 seconds | No |

- **Dies:** the port cracks, light runs out down the coat, it leans on its key and stays leaning, empty, until it crumbles 3 seconds later.

### Bellows (heavy, 2.5), 2 of them
- **Look:** 3.6 high, 4 wide. Two great brass-bound plates with folded leather between them, walking on four short iron legs. In front an iron-lipped throat with a violet glow deep inside; two jars on its back. It is always breathing: wide on *dub*, thin on *lub*. From 30 blocks: a chest without a body.
- **Does:** slow, turns 4 degrees a tick, and never leaves the ground it guards by more than 14 blocks. It wants the hunter between itself and an edge.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Draw and blast | Breathes in for a whole beat (at least 24 ticks): leather swells, streaks of air run into the throat, hunters in front are drawn gently in. Blast on the next *lub* | 9 long, 60 degrees wide | 1.3, pushes 5 | 5 beats | Get beside it or behind a leg. Or strike the throat while it draws: 5% of its health and it chokes, down for 3 seconds | No (air) |
| Clap | Plates spread wide, leather creaks (heavy) | 4 in front, 120 degrees | 1.7 | 4 beats | Step back, or parry: one clean parry is half its posture | Yes |

- While it draws, its hide counts as open.
- **Dies:** the leather splits, it sinks with one long falling breath, and the plates clap shut on nothing.

### The Governor (heavy, 3.0), 1
- **Look:** 4.6 high. An iron spindle on a three-footed stand. From its crown hang three jointed arms, each with a brass ball nearly a block wide. At the crown a glass heart the size of a head. It is a steam engine's governor: the faster it turns, the wider the balls fly. From 30 blocks: a black mast with three moons.
- **Does:** it stands before the Main from the start, turning slowly, and hunters pass 8 blocks from it on the way across. It is what holds the engine back. Its arms show the step: 3 blocks out at I, 5.2 at V. It wakes when 14 machines are down, or if struck. It glides, never more than 12 blocks from the Main.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Round | **Arms rise**, a rising whirr, a gold ring on the floor at the balls' path (heavy) | from 1.8 out to the step's width plus 1 | 1.6, pushes 3 | 3 beats | **Go in**: against the spindle is safe. Or stand clear, or parry | Yes |
| Drop | **Arms fold**, the whirr sinks, an orange disc at its foot (heavy) | 3.2 round | 2.6 | 4 beats | **Go out.** Then hit it: its balls stick for one beat | No (from above) |
| Open the Main | Once, at half health: stops, one arm on the wheel of the Main's collar, two beats | the eight vents of the North Deck: four, then the other four on the next beat | the vent's | once | Stand on the ones that just blew | No |

- Round and Drop never follow the same one three times. The trick is one glance: arms up, go in; arms down, go out.
- **Dies:** the glass heart breaks, the arms fly level, the balls tear off one by one and roll away over the deck. Nothing holds the engine now (section 8).

## 7. The fight, minute by minute
16 machines, 17.5 ordinary monsters' worth of health. One hunter: about 4 to 5 minutes. At most 6 awake for one hunter, and one more for each further hunter, to 9. A group that would break the limit waits until there is room.

| Time | Group | Where | What wakes it | How the room joins in |
|---|---|---|---|---|
| 0:00 | - | Gate Deck | - | Nothing moves but the pumps. The hunter hears ten beats at least |
| 0:15 | 1: 3 Spigots | (0, 20) causeway | A hunter leaving the Gate Deck, past z 28 | They hop in time and teach the beat. No vents yet. Step II when all three are down |
| 0:45 | 2: 2 Turncocks, 1 Spigot | west ring, (-43, -6) and (-32, 5) | A hunter on the ring or a bridge to it | First gaps in the rail; the vents begin. Step III |
| 1:35 | 3: 1 Bellows, 1 Turncock | North Deck, (-44, -33) | A hunter past z -20 on the north bridge, or on the deck west of x -20 | The Bellows blows toward the tank. A vent stands behind it: lure it on |
| 2:20 | 4: 1 Turncock, 2 Spigots | the tower, (0, -6) | Group 3 down and a hunter within 14 | They come down from the tower: the Turncock by the ladder, the Spigots out of the lamps. Step IV |
| 2:55 | 5: 1 Bellows, 1 Turncock, 1 Spigot | east ring, (43, -6) | A hunter on a stair to it | The highest place, the shortest breath. Step V when it is won |
| 3:40 | 6: the Governor, 1 Turncock | middle bay, (0, -30) | 14 down, or struck | All eight deck vents, and the Main itself |
| 4:40 | - | - | The last machine down | Section 8 |

**The vents.** Fourteen, seven a side, 3 x 3, never on a bridge, never on the Gate Deck or a quay.
- West: (-5, 16), (-40, 2), (-24, -14), (-50, -36), (-38, -36), (-20, -34), (-8, -27). East: (5, 9), (40, 2), (24, -14), (50, -36), (38, -36), (20, -34), (8, -27).
- They count in fours. The west side blows on the *lub* of beat 4, the east on the *dub* of beat 2. At most two a side, those nearest to hunters, never the same twice running.
- **Warning, always one whole beat, at least 20 ticks:** the plate rattles, its slots go from violet to orange, a ring of orange light marks 2 blocks round it. Then a column of steam 7 high.
- **Damage 0.9, and up 3 blocks, straight up**, never sideways into a tank. No parry.
- **Machines are caught too:** 15% of their health, and they stagger. This is the room's best weapon. Every machine but the Turncock walks over vents without care.
- They begin when group 2 wakes and stop at the win.
- **Valve wheels:** crouch and hold one second on the quay's wheel and that side's vents are shut for 12 beats; then the wheel must cool for 24. This is the reason to walk the second way, and good work for one of a party.

**The tanks.** Falling in never kills.
1. Splash. The screen's edge fills with violet; one beat is heard very loud and close.
2. At once: 12% of full health, never taking a hunter below 10%.
3. After 12 ticks the hunter stands at the nearest railed edge of the deck they fell from, facing in, untouchable for 30 ticks.
4. **Thinned** for 8 seconds: they deal a fifth less damage, and violet veins stay at the screen's edge. The king's medicine is not for them.
5. Machines within 20 blocks turn toward the splash.

A machine that falls in loses a quarter of its health and climbs out by the nearest ladder on the second beat after, so nothing is ever stuck down there. The Governor cannot be pushed.

**For a party** of four the two rings can be fought at once: the clock is shared, so they hear each other's progress as a faster heart. Health by hunter count stays as the floors do it today.

## 8. The moment
**Through the floor:** the beat itself, faster at each step, in every hunter's ears, underfoot and in the light. **At the win:** the engine runs away. It is triggered by the last machine falling, whichever it is, once each time the floor is won.

| Second | Seen | Heard |
|---|---|---|
| 0.0 | The hand of the pulse gauge swings past its last mark. The beam rocks at twice the speed. Slugs in the risers run together into one line of light | Beats at 10 ticks, louder; the tower groans |
| 2.0 | Bolts drop from the beam. All fourteen vents breathe steam, harmless. Lamps swing | A whine climbing |
| 3.0 | Both plungers stick at the bottom. The beam stops level | One huge clank |
| 3.2 | The violet drains out of the Header, the risers and at last the Main, top to bottom. The tanks dim to a third. Warm lamps stay on, so the way is still seen | **Nothing.** All background is cut |
| 7.5 | Dust falls from the vault. Rings spread over both tanks | One beat, very deep, **from below**. Not the pumps: slower, softer, alive |
| 9.5 | The gauge's hand, lying dead, twitches to the red mark | A second beat from below |
| 11.5 | The plungers move. Light comes back down the Main | The third; the pumps fall in with it at 40 ticks |
| 12.5 | The hall works again, calm. The win is announced and the car's dial lights | The resting beat, from now on with the deep one under it |

The win must count at second 0, so nobody can lose it by leaving; only the words wait. If a hunter rides away early, nothing breaks. Vents and blows do no harm from second 0.

The violet star on the drawing stands at the Main's foot, (0, -42), where the answering beat comes from.

## 9. Sound and air
**The beat**, played by each hunter's own game from the shared clock, so it never stutters:
- *Lub*, from the west piston: `entity.warden.heartbeat` at pitch 0.6 with `block.piston.contract` at 0.5. *Dub*, from the east: the same heartbeat at 0.8, softer, with `block.heavy_core.place` at 0.6.
- Volume carries to the whole hall and rises a tenth each step. A quiet copy is played at the hunter, so the time is never lost under a fight.
- For who cannot hear it: the light, the beam, the tank skins and the gauge all show it. With distortion effects at 0% the light's pulse goes down to a third and there is no shake. Otherwise each *lub* shakes the view by a hair on the rings only.

**Behind it:** `block.conduit.ambient` low by the Main, `block.bubble_column.whirlpool_ambient` by the tanks, chains and drips now and then. No music until step V; then only a low held note.

| Who | Sounds |
|---|---|
| Spigot | `block.copper_bulb.turn_on` hop, `entity.breeze.shoot` spurt at 1.6, a kettle whistle before the burst, `block.glass.break` |
| Turncock | `block.copper.step` slowed, `block.grindstone.use` ratchet, `block.chain.place`; `entity.iron_golem.attack` blow |
| Bellows | `entity.breeze.inhale` at 0.5, `entity.wind_charge.wind_burst` at 0.6, `block.wool.place` creak |
| Governor | `entity.breeze.slide` whirr, pitch by speed; `block.anvil.land` at 0.6 drop |
| Vents | `block.lava.extinguish` warning at 0.7, `entity.wind_charge.wind_burst` |

**In the air:** violet motes rising from the tanks (`dust`, slow, about 60 in view), steam at pipe joints on each beat, drips from the lantern over the tower. **Fog:** colour 0.05, 0.035, 0.09; from 34 to 230 blocks. Nothing in the hall is hidden by it.

## 10. Building notes
- **Blocks:** about 120,000: floors and tank beds 32,000, walls 42,000, vault 34,000, tower, catwalks, Header's bed and gallery 12,000. Under half of the limit.
- **Reuse:** `SculptHalls` for the block plan (tank circles from the theatre's channel), `Halls.Plan` for laying, `gear`, `ring`, `disc`, `limb` for models, `HallProp` for the still hall, `DeepBoss.mark` and `circle` for rings on the floor (move both to where a plain monster can use them), `Fx.ring`, `Fx.shards`, `DeepMood` for light and fog, `Combat` for parry and stagger.
- **The clock:** the server sends the step and the game time it began, once per step, as `HallProp` does with its state and since. Beat number and place in the beat are worked out from those two on both sides. Put this in one small class of the floor's own.

**Hard parts**
1. **See-through glass.** `DeepArt` draws everything solid. Only the pistons, Main and Header need a second pass with a see-through render type, drawn after the solid parts, back faces first. Must be looked at with Complementary Reimagined. Fallback: draw them as painted glass like the other tubes, with the plunger seen as a dark shape in the paint.
2. **Blows that land on a beat** when the hunter runs. A machine may give up a wind-up, never stretch one.
3. **Pushing hunters** with steam and air so that it feels fair: pushes are cut to a third within 1 block of a rail and never applied to someone already in the air.
4. **Machines on bridges 5 wide.** Bellows are 4 wide and must not enter bridges: keep them to their ground. Paths for the rest follow fixed points round the rings.
5. **Set back from the tank:** remember each hunter's last safe spot on a deck once a second and use the nearest railed one.

**Order:** 1 blocks and light. 2 the clock, sound and light pulse, with pistons and beam. 3 pipes (5a), Main, Header: tell the other floors when it is in. 4 the tanks' fall. 5 Turncock and Spigot. 6 vents and wheels. 7 Bellows, Governor. 8 groups and steps. 9 the moment. 10 pictures: from the lift, west ring, east ring looking down, before the Main, plain and with shaders.

**To check in the test batch:** nobody can leave the hall or be stuck in a tank; each machine reaches its hunter from every deck; every wind-up at step V is at least 12 and 20 ticks; 100 frames a second from the lift door; the floor can be won with sound off.

## 11. Choices made
1. **The heart is not the pump.** It stops at the win and is started again by a beat from below. The other way: it simply slows to rest.
2. **The beat goes from 30 to 60 a minute.** Any faster and warnings would be shorter than the rulebook allows. It feels faster than it reads, since each beat is double.
3. **All machines strike on the beat**, and are soft for half a second after it. This replaces the plain "Iron Hide" on this floor.
4. **A fall costs 12% health and a fifth of your damage for 8 seconds.** Easy to make harsher or milder.
5. **Four machines:** Spigot, Turncock, Bellows, Governor. The Governor is a heavy at 3.0, a little over the guide's 2.5; it is no elite.
6. **Steam hurts machines too**, so hunters can use the vents.
7. **The valve wheels** on the side quays: a small extra for who explores. The floor is won without them.
8. **Every violet tube in the descent changes** to the one in 5a, the built ones on floors 10 and 20 included.
9. **The tubes' glass is painted**, not truly see-through, except the great ones here.
10. **The gallery cannot be reached.** It keeps the fight on the catwalks and nobody stuck.
11. **The watcher's chair and the tally strokes** are the only trace of a person.

## As built (2026-12-24)
Code: `Floor06.java` (room, groups, tanks), `Floor06Pump.java` (the one clock, vents, the moment), `Floor06Machines.java` (the four), `Floor06Shapes.java`, `Floor06Pipe.java` (the violet tube, for every floor), `client/Floor06Art.java`.

**The tube for floors 9, 13 and 15:** `Floor06Pipe.pipe(shape, from, to, thick)`, or `pipe(shape, from, to, thick, sag, fed)`: it hangs `sag` lower at its middle; not `fed` means empty and dark. Glass across: 0.3, 0.8 or 2 blocks. For the running light, `Floor06Pipe.slug(shape, bone, "root", from, to, thick)` and, in the pose, `Floor06Art.flow(p, bone, t, dx, dy, dz)` with `t` from 0 to 1 and the tube's length in blocks.

**Where it left the plan**
- The great glass (pistons, Main, Header) and the skin of the tanks are the frameless clear ice of `FloorBlocks`, with carved, glowing fluid behind it, not a drawn see-through skin.
- "Valves" is the floor's own twist (`ownTwist`): a fifth off every blow while the valves are shut, nothing while they are up.
- The tanks' surface is drawn fluid under clear ice, its streaks turning slowly round the piston, with three drawn rings running out from each piston; the surface itself does not heave.
- Group 4 sleeps under the tower instead of climbing down from it.
- A faster step comes in at one lub, with the tower's clank, not over four beats.
- A valve wheel is turned with one click or blow, not held. Its side's vents stay shut for 12 beats; the wheel can be used again after 36.
- A vent costs a tenth of full health (the room's own blow), the same at every level.
- The gauge hangs on the Header; the Main's glass ends under it at y 23.
- One parry gives a Bellows the usual posture, not half of it.
- Hidden light is denser than planned: most ground is at 8 or more, the worst corners 3 to 6 (planned: never below 9), brightest at the lamps.
- The runaway after the last machine cannot be shown by a view: it needs a won fight.

## Mob overhaul (2026-12-25)
Compiled, not played. Every new blow still lands on a lub, and a machine that is staggered or jolted takes its marks off the floor with it. All choices are Claude's, for the owner to change.

- **Spigot.** New: the **jet**, its second shot from any place. It aims to one side of its hunter (20 ticks, the whole fan drawn in orange on the floor), then draws a jet of steam 8 long across 84 degrees in 24 ticks: 0.6 and Burn, once for each hunter. It is low, so a jump clears it; walls and tower legs stop it. After three shots it **scuttles** on all three legs, off the beat, to a new place 4 to 11 blocks away, beside a vent if one is near. Its burst is now a full area (3.3 wide as drawn, with the splash).
- **Turncock.** New: it **tears the red wheel off its own tank and throws it** flat at whoever stands furthest back, 6 to 18 blocks (at least 24 ticks, a red line shows the way): 1.1 and Dent; it can be parried, and bursts small on a wall. Its tank then leaks: its valves stand open for five beats, until it screws on another wheel. That is the price of the throw. It flies as its own carved shape, `disc`, not as a block. Movement: a stride on the lub, a shorter one on the dub, still between; two of them come round from different sides; it steps back after a blow and round its hunter while it waits.
- **Bellows.** New: the **gulp**, in turn with the old blast. It breathes in for a beat and draws hunters along the ground (running or dodging beats it), shuts on whoever is at its lip (violet ring; a parry stops it), holds them for a beat, then on the next lub blows them out 10 blocks, at a friend if one stands that way. Hit it for 5% of its health while it draws or holds, or strike it as a friend of whoever is held, and it chokes. New: the **leap**, for hunters 6 to 14 away. It blasts itself off the ground (orange ring at its foot, 0.7), is 20 ticks in the air, and lands on a marked place (1.4), then stands open for most of a second. It only leaps where there is floor under all of it, at most 13 from its post.
- **The Governor.** New: the **flying rods**, for hunters beyond its swing and up to 9.8 away. The balls draw in, then the rods shoot out to 9 blocks, turning, and come home: 1.3 going out, 0.9 coming back, both with Dent, both can be parried. The three curved ways are drawn on the floor, gold out and copper back. Safe between them, or at the spindle. It **speeds up as its health falls**: walks up to 90% faster, its arms fly wider and it shivers, and it rests three beats, then two under two thirds, then one under one third, with a clank and a gold ring at each change. It comes round its hunter, not straight at them.
- **All four:** old pushes are now the shared throw-back, 2, 3 or 5 blocks. The body turns at once with the aim, so what is drawn is what hits.
- **Left as they were:** the room's own vents (their ring is the size of the plate, and they throw straight up), and the Round's reach, which hits exactly its ring.
- **To look at when playing:** the Turncock's left arm reaching over its shoulder; the rods at full stretch; whether the pull of the gulp is fair at a slow connection; leaps on the narrow east ring.
