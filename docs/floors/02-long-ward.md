# Floor 2: The Long Ward

Undead, level 106. 61 wide, 180 long, 30 high. Planned 2026-12-24. The name, idea and size were accepted by the owner; everything else here is Claude's default, for the owner to change.

**How places are given.** x runs west (-30) to east (+30) and block 0 is the runner's middle, z from the south wall (+90) to the north wall (-90). The hall's middle is 0, 0. Height 0 is where a hunter's feet stand on the ward's floor. "|x| 8" means the same on both sides. The floor is cut into 15 bays of 12 blocks, counted from the lift. The middle of bay n is at z = 84 - 12(n - 1).

## 1. In one paragraph
The gate opens on tall double doors, and through them the whole ward at once: thirteen lamps in a line, beds on both sides, and 170 blocks away a wall of small lit numbers. Two bays in, a curtain as wide as the ward runs shut in front of you, and that view is gone. From then on you walk between lit curtains with shapes behind them. Most lie still. Some sit up. You learn that the shadow tells the truth, and that you can strike it first. A porter comes down the runner behind a bed. In the middle of the ward the lamps go out, far end first, one by one, until yours is the only one left. After that you go by the small lights in the floor, and a woman's shadow, as tall as the curtain itself, passes over the cloth ahead. When she falls, the lamps come back one by one, and they run away from you, all the way home to the lift.

## 2. Layout

### The seven parts
| Part | Bays | z | Floor height | Purpose |
|---|---|---|---|---|
| Ward door | 1 | 90 to 78 | 0 | The lift's car at (0, 84). A low lobby, 21 wide and 11 high, so the ward opens up beyond it. Doors 9 wide, 10 high, always open. No monsters |
| First ward | 2 to 4 | 78 to 42 | 0 | The ward as it should be: 12 neat cubicles, all lamps lit. Teaches the shadows |
| The crossing | 5, 6 | 42 to 18 | 0, desk +1 | No beds. The full 61 blocks wide. A round nurses' station in the middle, 11 across, splits the runner and hides what is north of it |
| Second ward | 7 to 9 | 18 to -18 | 0 | Too many patients: 12 cubicles, and 6 loose cots stand out in the aisle by turns left and right. The moment happens here |
| The wash | 10, 11 | -18 to -42 | -2 | No beds, no cloth. White tile, 6 tubs, steam, four half steps down on each side. 43 wide: the back walks run into it. The brightest walls and the wettest floor |
| Last ward | 12 to 14 | -42 to -78 | 0 | 10 cubicles, all perfectly made. Eight are empty, two only look it. One place where a bed was taken out |
| Night board | 15 | -78 to -90 | +2 | A dais with four half steps, 5 deep, and the great board on the north wall |

### Across the ward (bays 2 to 4, 7 to 9, 12 to 14)
| From the middle | What |
|---|---|
| \|x\| 0 to 2 | Red runner, 5 wide |
| \|x\| 3 | Brass border, with the floor lights in it |
| \|x\| 4 to 7 | Open tile. The aisle is 15 blocks of clear floor between the curtains |
| \|x\| 8 to 13 | Cubicles |
| \|x\| 14, 15 | Arcade wall: panelling to 5, a gallery sill at 9, arches above, vault from 17 |
| \|x\| 16 to 21 | The back walks, 6 wide, 7 high |
| \|x\| 22 to 29 | Side rooms where named below, otherwise a finished wall at \|x\| 22 and nothing behind it |

- **The vault** is pointed, 29 wide, its crown at 27. A rib stands on every bay line. Between the ribs it is 3 deep and dark, so it never reads as a lid.
- **The upper tier:** above the back walks, at height 9, a second row of cubicles stands in the arches (9 wide, 6 high). Their curtains are lit and shut. No stair goes there. A shadow in one turns to follow the hunter, once in each ward. They never come down.

### The ward module (floor 19 tears apart exactly this)
All measures in blocks, taken from the runner's middle line, so block \|x\| 8 begins at 7.5. Everything here falls on whole blocks. Along z a bay reads: 1 pier, 4 cubicle, 2 door, 4 cubicle, 1 pier.

| Piece | Exact measures |
|---|---|
| **Bay** | 12 along z, between two rib lines. A pier 2 x 2 at \|x\| 14 to 15 on each rib line. In the middle of each bay a door through the arcade wall, 2 wide and 4 high, into the back walk |
| **Cubicle** | 4 wide (z), 6 deep (\|x\| 7.5 to 13.5). Its middle is 3 north or south of the bay's middle. That leaves 2 free in front of the door, and 2 at the pier between two bays |
| **Bed** | `SculptHalls.bed` as built for floor 20: 1.15 wide, 2.13 long, mattress top 0.75, head rail 1.08, foot rail 0.79. Its middle at \|x\| 11.5, head to the wall (`turnDeg` = -90 east, +90 west), as in the cathedral. Red blanket on every third bed, linen on the rest |
| **Curtain rail** | Brass tube 0.10 thick, its middle 3.00 above the floor. A U: front along \|x\| 7.5, sides back to the wall at 13.5, corners rounded at 0.5. Two hangers 0.06 thick go from the front corners up to a bracket on the arcade wall at 5.0 |
| **Rings** | Brass, 0.18 across, one every 0.5 |
| **Curtain** | Linen, from 2.92 down to 0.35, so feet and light show under it. Folds 0.5 wide and 0.12 deep. Front: two halves of 2 that meet in the middle. Open, each half gathers to 0.6 at its corner. A faded red hem 0.15 high |
| **Bedside** | Locker 0.7 x 0.7 x 0.9 on the south side of the head. A brass plate 0.4 x 0.25 with the bed's number on the wall at 2.0 |
| **Night light** | An amber glass in a brass cup, 0.25 across, on the floor beside the bed's foot at \|x\| 10. It never goes out |
| **Ward lamp** | One a bay, over the runner at the bay's middle. A brass shade 2.6 across and 0.7 high, fluted, green inside; an opal glass globe 1.1 across under it; lowest point at 7.6. A link chain 0.12 thick to the crown of the vault. A brass collar with four short arms at the top of the shade |
| **Runner** | 5 wide, red wool, brass border 1 wide each side |
| **Floor light** | An amber glass dome 0.5 across and 0.12 high, set flush in the brass border at \|x\| 3, at every rib line, every bay middle, and 3 from each: one every 3 blocks. It never goes out |

Colours for all pieces: brass `BRASS`, old brass `OLDBRASS`, iron `IRON`, linen `LINEN`, red `RED`, as in `Sculpt`. The globe is `LAMP`. The unlit globe is a dull grey-white, and stays visible.

### Ways and rests
- **Main way:** the runner, all the way, round either side of the station and down through the wash.
- **Second way:** the back walks. The west one ("linen walk") has sheets hung across it that part as you go through. The east one ("sluice walk") has pipes along the ceiling and a gutter. Both can be entered at every bay's door, run through all three wards, and open into the crossing and the wash. A hunter in a back walk sees the backs of the patients' beds through the doors, and can come at any group from the side. They cross the same wake lines, so nothing is skipped.
- **Side rooms,** 7 deep and 8 along z, one door 2 wide, each with a small lamp that never goes out:
  - Linen store (west, bay 3): shelves to the ceiling, one folded figure on a shelf with a toe tag.
  - Sluice (east, bay 3): sinks and jugs, all clean but one.
  - Night parlour (west, bay 8): two chairs, a table set for tea, a clock stopped at ten past three. This is the nearest rest to the moment.
  - Trolley bay (east, bay 8): where the first Turner's bed came from.
  - Locked cell (east, bay 13): a barred window in the door, one lit bed inside. Nothing ever moves in it. It cannot be opened.
- **To rest one's back:** the station's ring desk, the piers, every side room.

### What breaks the length
1. Two **great curtains** on rails across the ward, 29 wide and 9 high, at z 42 and z -18. They run shut in the hunter's face and hide everything past 40 blocks. Cloth never blocks: it parts for a hunter and a monster alike, and shots pass through.
2. The station hides the second ward from the first.
3. The wash changes the floor, the colour, the sound and the light.
4. No ward bay repeats: neat, overfull, and perfect but empty. Set pieces, one a bay: bay 2 a wheelchair facing the wall; bay 3 the two side rooms; bay 4 a cubicle with the curtain torn off; bay 7 the first cots; bay 8 a dropped tray and a trail of bandage; bay 9 a cot with its straps cut; bay 12 flowers on every locker, dry; bay 13 every sheet turned back, ready for someone; bay 14 the missing bed.
5. **The missing bed (bay 14, west, both places).** One rail twice as long, with a red curtain in place of linen. No bed. Four castor marks scored into the tile lead north and stop at the wall. Its plate says 1. On floor 20 the First Patient lies in it.

### From the lift
- Near: the car's brass gate and the dark double doors.
- The fight: the lit runner and curtains of the first ward.
- Far: thirteen lamps getting smaller, and the **night board**, 20 wide and 14 high (heights 5 to 19 above the ward's floor), glowing amber at the end. This is the one great thing. The doors are 10 high and 6 from the car, so it is seen whole. Both great curtains stand open on arrival.

## 3. Drawing
`02-long-ward.svg` (picture `02-long-ward.png`): plan, long section looking west, a cut across the ward, and one bay with its measures.

## 4. Materials and light

| Where | Blocks |
|---|---|
| Ward floor | `deepslate_tiles` with 1 in 12 `cracked_deepslate_tiles`; every rib line a row of `polished_tuff`, so distance can be read |
| Runner and border | `red_wool`; `waxed_cut_copper` |
| Panelling to 5 | `dark_oak_planks`, `stripped_dark_oak_log` posts, `dark_oak_trapdoor` as panels |
| Arcade, piers, ribs | `tuff_bricks`, `polished_tuff`, `chiseled_tuff_bricks` at the springings |
| Upper wall and vault | `deepslate_bricks`, some `cracked_deepslate_bricks`; ribs `polished_tuff` |
| Gallery sill and cornices | `waxed_exposed_cut_copper`, `waxed_exposed_cut_copper_stairs` |
| The crossing | checker of `polished_tuff` and `deepslate_tiles`; the station `dark_oak_planks` with a `waxed_cut_copper` top |
| The wash (this floor's own) | `calcite` and `diorite` tile to height 6, `white_glazed_terracotta` in a band at 4, floor `polished_diorite` with a gutter of `waxed_weathered_cut_copper_slab` |
| Upholstered doors, cell (own) | `brown_wool` between `waxed_exposed_copper_trapdoor` |
| Night board | frame `dark_oak_planks` and `gold_block`; the shutters are a model |
| Behind walls | nothing; one layer of `deepslate` where a gap could show |

**Accent colour: lamp amber (`#ffb24a`) behind linen.** What marks this floor out is that its light comes *through cloth*. No violet is used, except one point: the shutter numbered 1 on the board.

| Light source | How | Goes out? |
|---|---|---|
| Ward lamp | Model, with `light` 15 at (0, 7), and `light` 12 at (±6, 4) level with each cubicle: 5 light blocks a bay | Yes |
| Cubicle night light | Model, with `light` 11 at \|x\| 10, height 0, 4 from the bay's middle | Never |
| Door lamp over each door to the back walks | Small amber glass, with `light` 12 at \|x\| 13, height 3 | Never |
| Floor lights | Model, with `light` 11 at \|x\| 3, height 0, every 3 blocks. In the crossing and the wash also a grid of them, 6 apart, `light` 12 | Never |
| Back walks | `soul_lantern` in the east, `lantern` in the west, every 6 | Never |
| Side rooms | one `lantern` | Never |
| The wash | 6 opal wall globes at height 4 (`light` 14), besides its 2 ward lamps | Never |
| Night board | Model, with `light` 12 every 4 along its foot | Shutters one by one |
| Lobby | the car's own lamp, 2 wall lanterns | Never |

**The rule for the dark.** With every ward lamp out, no walkable block of the ward has block light under 6. The builder checks this by going over every floor block, not by eye. Lamps that go out take away colour, height and distance. They never take away the ground:
- What a hunter loses is the vault, the far end and the faces of things. What stays is the runner's edge, drawn as two dotted amber lines, and the glow of 34 curtains.
- All warnings are full-bright (they shine by themselves): amber `#ffd080` for blows, white `#ffffff` for grabs, orange `#ff7a2a` for the Turner's lane. None is violet, red or grey, which vanish on the runner.
- Monsters carry their own light: the patients' toe tags, the Snuffers' ember, the Turner's bed lamp, the Sister's lamp. A monster's outline is always seen against lit cloth or a lit floor.
- Shader packs ignore our own light colours, so the plan relies on block light and shining models only, as the lit jars of floor 10 do. Those read well with Complementary.

## 5. Carved models
Still things are drawn as one hall model, like the built halls. It is split into five by part, so that parts out of view cost nothing.

| Model | Size (blocks) | Count | Moves |
|---|---|---|---|
| Cubicle: bed, rail, rings, curtain, locker, plate, night light | 6 x 4 x 5 | 34 | The curtain sways in the 8 nearest; opens in 10 ticks; can fall |
| Shadows on cloth | flat, 0.02 off the cloth | up to 34 | 6 poses, blended: lying, breathing, sitting up, standing, head turned, hand |
| Ward lamp | 2.6 x 2.6 x 1.8, with chain | 13 | Swings a little; goes out; comes on |
| Great curtain | 29 x 9 | 2 | Runs shut or open in 40 ticks |
| Loose cot | the bed alone | 6 | Shoved aside by the Turner |
| Nurses' station: ring desk, glass box, rack of keys, call bells | 11 x 11 x 5 | 1 | One bell on a spring |
| Night board: 240 shutters in 12 rows of 20, 16 of them larger | 20 x 14 x 0.8 | 1 | Shutters drop |
| Tub with taps | 1.6 x 3 x 1.1 | 6 | Steam only |
| Upper tier cubicles | flat fronts with depth 1 | 36 | One shadow a ward |
| Set pieces: wheelchair, tray, trolley, tea table, clock, hanging sheets | 1 to 2 | 14 | Sheets part |
| Floor light | 0.5 | about 170 | Nothing; part of the hall model |

At one time at most about 45 are in view and 18 moving. The upper tier has the smallest detail of all.

**How a shadow is made.** The cloth is a softly shining linen material (glow 0.35). The shadow is a dark flat figure laid just outside the cloth, on the front and both sides. This is how the built jars on floor 10 show their skeletons, so it is known to work with shaders. It needs no real shadow.

## 6. Monsters
At level 106 an ordinary monster (1.0) has about 860 health and hits for about 15 before armour. The heaviest blow here is 2.6, about 39. The limit is 47 (half of the Head Surgeon's 95).

All wear a brass toe tag with a number, and that number is on the board. The staff have one too: in the end they needed beds as well.

| Kind | Count | Health | Worth | Asks of the hunter |
|---|---|---|---|---|
| Bedridden | 8 | 0.5 (430) | weak | Watch the curtains, strike first |
| Snuffer | 4 | 1.0 (860) | soldier | Time a parry against long reach, protect the light |
| Turner | 2 | 2.5 (2,150) | heavy | Read a lane, step out late |
| Night Sister | 1 | 2.5 (2,150) | heavy | Stay off the cloth, choose when to strike |

15 monsters, 15.5 ordinary monsters' worth of health in all.

### The Bedridden
- **Look.** A patient still wrapped in the bed sheet, tied at the wrists and round the head, where the cloth is sucked in at the mouth. It goes on hands and feet, belly low: 1.1 high, 2.2 long, and the sheet trails 1.5 behind it. Bony heels and long fingers show, in `SKIN` and `BANDAGE`. From 30 blocks: a low white shape dragging a white tail.
- **Behaviour.** Lies in its bed behind the curtain. When woken its shadow sits up over 30 ticks and turns its head to the nearest hunter. Then the curtain is pulled aside and it drops to the floor. It crawls in quick bursts of 4 blocks with stops between, comes from the side, and goes back under a bed after each grab.
- **Struck through the cloth** while its shadow sits up: the blow counts double, the curtain falls on it, and it lies tangled for 50 ticks.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Ankle grab | Stops, one arm draws back, white line on the floor; a sharp breath. 14 ticks | 3, straight | 0.7, then holds for 20 ticks | 60 | Step aside. If held: hit it once, or dodge, to break free | Yes |
| Drag | Only while holding: the sheet pulls tight. 20 ticks | 1 | 0.9, and pulled 4 toward its bed | after grab | Break free first | No |

- **Numbers.** Speed 0.30 in bursts. Posture breaks on one parry. At most 2 may hold hunters at one time, never two on one hunter.
- **Sounds.** Breathing through cloth, slow then quick; nails on tile; springs as it leaves the bed.
- **Death.** It curls up on its side, the sheet settles flat over it, then sinks until only the toe tag is left. The tag rings on the tile and fades after 5 seconds.

### The Snuffer
- **Look.** A very thin figure in a floor-length nightgown, 2.8 high. In place of a head it has a long brass candle snuffer: a cone 0.9 high, tipped a little forward, with one ember inside it. It carries a brass pole, 3.4 long, with a smaller cone on a hinge at the end. `OLDBRASS`, `LINEN`, `COAT`. From 30 blocks: a tall pale stroke with a pointed brass top.
- **Behaviour.** Walks slowly from lamp to lamp and puts them out. In a fight it keeps 4 blocks away, backs off through curtains and comes out of the next one. If nobody has struck it for 12 seconds it reaches up at the nearest lit ward lamp (30 ticks, brass scraping) and puts it out. Any blow stops that.
- **When it falls,** the two nearest lamps that are out come on again.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Pole thrust | Pole drawn level, the end cone clicks shut, amber line on the floor. 14 ticks | 5, 0.8 wide | 1.0 | 40 | Parry, or step inside its reach | Yes |
| Long hook | Pole held out sideways, amber half ring. 18 ticks | 4, half circle | 1.2, pushes 3 | 70 | Parry, dodge back, or close in: nothing within 1.5 is hit | Yes |
| Snuff | The pole goes straight up. A ring 2 across under the hunter, with a cone's shadow growing in it. 24 ticks | up to 9 | 1.5, and slowed for 40 ticks | 160 | Leave the ring | No |

- **Numbers.** Speed 0.23. Posture 1.0. Its back is weak: 25% more from behind, because the pole is slow to turn.
- **Sounds.** Brass on brass at each step, a thin whistle inside the cone, a hiss at each lamp.
- **Death.** The ember goes out, the gown falls empty, and the head-cone drops, rolls in a half circle and stands still.

### The Turner
- **Look.** The night porter who turned patients in their beds. 3.3 high, shoulders 2.0 wide, bent forward. Leather apron, a harness of bed straps with buckles, forearms too long, and hands as wide as a pillow. Where the face should be, a bandage wound flat from brow to chin. He pushes an iron bed with a lamp on its head rail and a covered shape strapped to it. `LEATHER`, `APRON`, `HOOD`, `IRON`. From 30 blocks: a bed with a light, and a wall of a man behind it.
- **Behaviour.** With the bed he keeps to the aisle and charges along it. After three charges, or when the bed has taken 0.6 of an ordinary monster's health, it breaks. He pulls off the iron head end and fights with it as club and shield. He goes round cots and the station, and shoves cots out of the lane.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Bed charge | Wheels squeal, bed lamp flares, an orange lane 3 wide and 24 long lies on the floor and does not turn any more. 26 ticks | 24 | 2.6, thrown aside | 120 | Step out of the lane. If he hits a pier, the station or a wall he reels for 60 ticks and takes 1.5 times as much | No |
| Iron sweep | Head end drawn far back, strap creaks, amber half ring. 20 ticks | 4, half circle | 1.8 | 60 | Parry or dodge back | Yes |
| Turn over | Both hands low, white ring 2.5 across in front of him. 22 ticks | 2.5 | 1.6, thrown 6 behind him | 140 | Dodge back or to a side | Yes |
| Bed drop | He lifts what is left of the bed overhead; orange ring 5 across. 28 ticks. Only once, below half health | up to 12 | 2.2 | once | Leave the ring | No |

- **Numbers.** Speed 0.20, charge 0.75. Posture 2.5. With the head end as a shield he takes a third less from the front.
- **Sounds.** One wheel that squeaks, heard long before he is seen. Buckles. He hums two notes, over and over.
- **Death.** He sits down against the nearest bed, straightens its blanket with one hand, and stops.

### The Night Sister
- **Look.** 3.1 high. A grey dress shaped like a hand bell, whose hem hangs 0.3 above the floor: there are no feet under it. Her headdress is a folding bed screen in three panels, white linen on a brass frame, 1.8 wide, standing round an empty dark. Her sleeves are pinned, a ring of keys hangs at her waist. In one long hand she holds the ward's last lamp, a small copy of the ward lamp. `COAT`, `LINEN`, `BRASS`, `LAMP`. From 30 blocks: a white screen over a lamp.
- **Behaviour.** She glides along the runner on her round and stops at each bed. When fought she stays near the middle of a bay, so her lamp throws every shadow outward onto the cloth. The cloth is her weapon.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Lamp swing | Lamp drawn back, its light goes white, amber half ring. 16 ticks | 3.5, half circle | 1.4 | 45 | Parry: her light gutters and she reels for 40 ticks | Yes |
| Long shadow | A hand's shadow grows on 3 curtains near hunters, orange hatching on the floor before them. 24 ticks | from the cloth 3 into the aisle (\|x\| 5 to 7), 4 wide | 1.3 | 110 | Go to the runner, or bring down the curtain first: any blow on that cloth | No |
| Hush | She raises a finger to the screen; a white ring runs out over the floor, 0.4 high. 28 ticks | 12, all round | 1.0, no healing at all for 5 s | 200 | Jump it, dodge through it, or stand behind a pier or bed | No |
| Rounds | Twice in all, at 75% and 35%: she bows over a bed and her lamp turns gold. 60 ticks | none | none; one Bedridden wakes there | twice | Strike her for 0.15 of her health in that time and it sleeps on | No |

- **At half health she puts out her own lamp** and slips behind the curtains for at most 8 seconds. Every curtain in the ward still glows, except the one she stands behind. Strike that cloth and she falls out of it, reeling for 60 ticks. Otherwise she comes out of it with a lamp swing (20 ticks of warning, not 16).
- **Numbers.** Speed 0.26. Posture 2.0. The two Bedridden of *Rounds* are the two of the last group, so the count stays 15. If she dies before a round, they wake by themselves.
- **Sounds.** Keys. No footsteps. A lamp handle that squeaks as it swings. She says "Shh", close to the ear, and nothing else.
- **Death.** The three panels fold shut, one after another. The dress goes down like a bell set on a table, with one low note. Her lamp stays standing, lit, where she fell.

### The twist: Grave Hush, tied to the lamps
Today hunters heal half as much on every undead floor. Here that holds **only where the ward lamp is out.** Under a lit lamp (the whole bay), in side rooms and in the lobby, healing is normal. So the light is worth fighting for, and the Snuffers are worth hunting first. The System says it once, on the first lamp lost: "Grave Hush: you heal half as much out of the light."

## 7. The fight, minute by minute
At most 6 awake for one hunter. The groups are small so that two of them together still fit. Wake lines run across the whole floor, back walks included.

| No. | Where | Who | Woken by | The room |
|---|---|---|---|---|
| 1 | Bays 3, 4 | 3 Bedridden, beds 3 west, 4 east, 4 west | z 62; one after another, 5 s apart or as each falls | Great curtain one runs shut at z 42. Shadows sit up one at a time |
| 2 | The crossing | 2 Snuffers | Coming within 14, or z 34 | They stand at the station putting out its candles. Lamps 5 and 6 are at stake |
| 3 | Bays 7, 8 | Turner, 1 Bedridden (7 west) | z 20 | He starts at z 0 and charges south down the runner at once; the lane ends at the station |
| 4 | Bays 7 to 9 | 1 Snuffer, 2 Bedridden (8 east, 9 west) | The moment | Dark, but for one dim lamp and the floor lights |
| 5 | The wash | Turner, 1 Snuffer | z -20 | No cloth to hide in. Six tubs to put between you and the bed. The steps stop his charge, and he reels |
| 6 | Bays 12 to 14 | Night Sister, then 2 Bedridden | z -44 | Cloth on both sides is hers. The runner is safe from it |

- **0:00 to 0:30.** The car, the view, the walk in. Nothing attacks. In bay 2 one shadow breathes.
- **0:30 to 1:10.** Group 1. The first Bedridden takes 30 ticks to sit up, right beside the runner, so the rule is learned.
- **1:10 to 1:50.** The crossing. Great curtain one opens again when group 2 is down.
- **1:50 to 2:40.** The wheel squeaks beyond the station before he is seen. Group 3.
- **2:40 to 3:40.** The moment, then group 4. Its Snuffer's death brings back two lamps.
- **3:40 to 4:30.** The wash.
- **4:30 to 5:40.** The last ward and the Sister.
- **Aim:** 4 to 6 minutes for one hunter of level 106, 3 to 4 for four.
- **Party of four.** The same 15. Up to 10 awake, *Long shadow* takes one curtain for each hunter (at most 4), and the Turner aims at the hunter farthest away. Health grows with the party as the shared base decides.
- **Nobody is left waiting.** If a hunter runs past sleeping groups, they stay asleep and their numbers stay lit on the board. When none is awake for 90 seconds, the nearest sleeping group wakes and comes. A monster that finds no way for 5 seconds steps through the nearest curtain and comes out of one within 12 blocks of a hunter.
- **The win.** All 15 down. The lamps come back from north to south, 6 ticks apart, each with a small clear tone. They run the whole way to the lift, and both great curtains open. The board is dark except for one number, 1, in violet.

## 8. The moment: the lamps go out
**Trigger.** A living hunter is north of z 3 and group 3 is down. If the hunter crosses first, it waits for the last of group 3. If all hunters stay south, it waits. It happens once. The lamp that is kept is the one in the bay of the hunter farthest north, and always 7, 8 or 9. Written here for bay 8.

| Second | Seen | Heard |
|---|---|---|
| 0.0 | Nothing. The board far ahead flickers once | Every sound of the ward stops: no breathing, no wheels, no drip |
| 1.0 | Lamp 14, 72 blocks ahead, goes out | A heavy switch, far off, and its echo |
| 2.2 | Lamp 13 | Nearer |
| 3.3 | Lamp 12. The board is now the only light at that end | Nearer |
| 4.3 | Lamp 11. The wash turns grey | The echo is shorter |
| 5.2 | Lamp 10 | |
| 6.0 | Lamp 9, the next bay. Its curtains stay lit, each with a lying shadow | Loud, overhead |
| 6.0 to 8.5 | Nothing at all. Lamp 8 swings very slightly | Its chain creaks |
| 8.5 | Behind the hunter: 2, 3, 4, 5, 6, 7, only 4 ticks apart, rushing up from the lift | Six quick blows that end right behind |
| 10.0 | Lamp 8 flickers three times and holds, at a third of its light | A low hum |
| 11.0 | On every curtain of bays 7 to 9 the shadows stand up, all in the same second | Twelve beds' springs |
| 12.0 | All the heads turn to the hunter | One breath, drawn in together |
| 13.0 | Great curtain two runs shut at z -18. All shadows but two lie down again | Rings on a rail, left to right |
| 14.0 | Behind great curtain two a lamp passes from west to east. It throws the shadow of a woman with a screen for a head, as tall as the cloth (9) | Keys |
| 15.5 | The two shadows that are left sit up (30 ticks, as always). A Snuffer steps to the edge of the light and shuts its cone | Click |
| 17.0 | Group 4 fights | The ward's sounds come back |

- Nothing can hurt a hunter from 0 to 15.5, and nobody's camera or feet are held. It can be walked through.
- The light: only light blocks are taken away or put back, 5 a lamp, never all in one tick.
- With "distortion effects" off, lamp 8 dims without flickering. It never flickers faster than 3 times a second.

## 9. Sound and air
- **Background.** A room tone like a far-off fan. Breathing from beds, always from a place that has a lying shadow. A drip in the east walk. A clock in the night parlour that ticks but does not move.
- **By part.** The wards are dull and close: cloth swallows sound. The wash rings. The crossing has one call bell that trembles when group 2 is awake.
- **The bell of floor 1** is not used. The call bells here are smaller and higher, so the thread stays clear for floor 19.
- **Music.** None until the Sister. Then two low held notes, the same two the Turner hummed.
- **Particles.** Dust in the light of lit lamps only, so an unlit bay is empty air. Steam in the wash, below knee height near fighting. A thread of smoke from each lamp put out.
- **Fog.** Warm black (0.05, 0.042, 0.035). Starts at 40 and ends at 230, so the board is seen from the lift. During the moment it eases to 24 and 150 over 60 ticks, and the board still shows. It never comes closer than that.
- **Light colour without shaders** (as `DeepMood` does): (0.27 + 1.00 lit, 0.25 + 0.80 lit, 0.24 + 0.55 lit).

## 10. Building notes
- **Blocks.** About 100,000: floors 13,000, arcades and piers 27,000, vault and ribs 21,000, back walks 20,000, side rooms 5,000, crossing and wash 8,000, lobby and board 4,000, light and barrier 2,000. Well under the 250,000 allowed.
- **Reuse.** `SculptHalls.bed`, the materials and shapes of `Sculpt`; `Halls.Plan` and `Job` for laying in slices; `HallProp` for the hall model and passing things; `DeepMood` for light and fog; the car from `SculptProps.car`; `DeepBoss.mark`, `swing`, `burnt` and `circle` as the pattern for warnings (not a boss bar or phases); parry and posture from `Combat`; Grave Hush from `SpireTwists`.
- **Cover is real.** Barriers stand where beds, lockers, cots, tubs and the station are drawn. Rails and cloth have none. Barrier under a bed is 1 high, so a hunter can jump onto it.
- **For floor 19.** Write the module as methods of its own, with no floor 2 places in them: `cubicle(x, z, side, number, pose)`, `wardLamp(x, z)`, `bay(n)`. Floor 19 calls the same ones with a turn and a tilt.
- **Hard parts.**
  1. *Shadows on cloth.* One figure in 6 poses, blended, laid flat on three faces of the curtain. Try this first, in one bay, with and without shaders.
  2. *Light that changes.* 65 light blocks. Take out one lamp's 5 in a tick. Measure the frame time of the moment.
  3. *Pushing a bed.* The bed is part of the Turner's model, not another entity. His box grows forward only while he charges.
  4. *Curtains and walking.* Monsters path as if cloth were air. The Bedridden walk around beds, not under them; "back under a bed" is a short fade behind the curtain.
  5. *The kept view.* Check from the car that the board is whole, at a view distance of 12 chunks (it is 172 blocks away).
- **Order.** (1) One full bay with lamp, cubicles and shadows, looked at with shaders. (2) All blocks and light; walk both ways; check the light rule. (3) The other models, the great curtains, the board. (4) Bedridden, Snuffer, groups 1 and 2. (5) The moment, lamps out and back. (6) Turner, wash, Sister, the win. (7) Sounds and fog.
- **Pictures to take.** From the car; bay 3; the crossing from the south; bay 8 at seconds 0, 6, 10, 12 and 14; the wash; the Sister in bay 13; the missing bed; the win looking south. Each with and without shaders.
- **Things to test.** The light rule. The moment with all hunters in a back walk. A hunter who runs straight to the board. Death and return in the middle of the moment. Four hunters.

## 11. Choices made (for the owner to change)
1. The great sight at the far end is a **board of 240 numbered lights**. One drops for each monster put down, and number 1 never does.
2. **Two great curtains** shut off the 180-block view after it has been shown once.
3. **"The shadow tells the truth":** a sitting shadow is a real monster, and can be struck through the cloth for double.
4. The dark is never full: **small lights in the floor and under the beds always burn.**
5. **Grave Hush** holds only where the lamps are out, where today it covers the whole floor.
6. Four kinds of monster, 15 in all, two of them heavy porters who **charge with a bed.**
7. The **Night Sister** closes the floor. She is a heavy, not an elite, and gives no extra reward.
8. The **wash** and the **crossing** break the ward in two places, so only 9 of 15 bays have beds.
9. Bed 1, the king's own, is **missing from bay 14.** Only the marks show it.
10. The **upper tier** of beds and the locked cell can be seen and never entered.
11. The hall is 61 wide, not 60, so the runner has a middle block.
12. No music until the last fight.

## 12. As built: where it leaves the plan (for the owner to change)
1. Snuffers do not hop between curtains.
2. The Bedridden back off after a grab instead of going under a bed. (Changed 2026-12-25: they do crawl under the beds, section 13.)
3. Turners go round cots but do not shove them. (Changed 2026-12-25: they haul a bed out across the aisle, section 13. The loose cots still stand still.)
4. A shut curtain only sways when touched; it cannot be drawn open. The great curtains can be walked through.
5. The nurses' station has a stove, bell posts and keys instead of a glass room, which hid the board from the car.
6. In the moment the shadows of the two living sleepers (8E and 9W) stay lying down while the others stand up: a clue.
7. A dimmed lamp's model stays bright; only its light drops.
8. Healing is also whole in front of the board.
9. The Sister's two Bedridden wake one by one after her death.
10. Toe tags have three digits; the board's small numbers are partly only strokes.
11. The hall is one model with fine detail hidden beyond 58 blocks, not five models.
12. Grave Hush here is the floor's own twist: the general one for undead floors stays away. Healing is halved where a lamp is out, and stopped for 5 s by the Sister's wave.

## 13. Mob overhaul (2026-12-25)
Built from `docs/MOB-OVERHAUL.md` with nobody asked, and compiled only: **no test, no game run and no picture yet.** Every line is a choice the owner may change. "Power" is a share of the creature's usual blow.

**The Bedridden**
- *Drags and bites.* The ankle grab now holds with the shared grab: 16 ticks of pulling tight, then 24 ticks backwards towards the nearest curtain (4 to 5 blocks), with two bites on the way (power 0.45 each, Rot each). Together that is the old single drag's 0.9.
- *Ways out.* Parry the grab, dodge, strike it yourself, or have a friend strike it. The shared rule lets nobody be seized twice in 6 seconds; a grab in that time only throws you back 2 blocks.
- *Under the beds.* It slips in at a curtain, goes flat along the wall under the beds of its side, and comes out within 9 blocks of a hunter, out of their sight if it can. The cloth it comes out of sways about half a second before, and the grab after it has its usual warning. After a grab it leaves the same way. Not in the crossing or the wash, which have no beds. At most once in 10 seconds.
- *On foot* it goes to a hunter's side instead of straight at them, and circles at 4.6 blocks between grabs.

**The Snuffer**
- *Low sweep* (power 1.0, reach 4.4, no safe spot close in). A white wall as high as an ankle stands in a half ring for 20 ticks, then the pole goes round. It can only be jumped, or left: no parry. White means "jump", as with the Sister's wave. Below half health the pole comes back once more 14 ticks later. About every 7 seconds.
- *Steps back* 3 blocks after each thrust, straight or slantwise, where there is room. Circles at 4.6 between attacks.
- *Snuff* goes to whoever stands back, up to 9 blocks. Its ring and cone are a third wider, as the area now is.

**The Turner** (once his own bed is broken; before that he charges whoever is farthest)
- *Throws a patient.* With a hunter 6.5 to 20 blocks off he fetches a Bedridden from up to 12 blocks away, lifts it and throws it. Warning: an orange ring from tick 8, let go at tick 26, landing 10 to 22 ticks later. Power 1.3 in 2.1 blocks. The Bedridden then stands beside you. About every 11 seconds.
- *With no Bedridden near* (always so in the wash) he throws a mattress rolled up in its straps, with the same numbers.
- *Answer:* strike the patient while he holds it. It drops, and he reels for 26 ticks.
- *Hauls a bed across.* On an orange line, a bed rolls out through a curtain behind you and across the aisle (22 ticks of warning, power 1.0, throws you along with it). It then stands there for 5 seconds and pushes you off; jump over it. He comes on 1.7 times as fast meanwhile. Where there are no curtains, the bed comes from him and rolls past you. About every 13 seconds.
- The bed is a copy: no block changes, and the beds and loose cots in the ward stay where they are. It pushes hunters away but is not solid, so shots and monsters pass through.
- He answers whoever stays behind him, as heavy ones do, though he is narrower than the common rule asks. Not while he charges, throws or reels.

**The Night Sister**
- *Burning oil.* From 4.5 to 18 blocks: her lamp goes round once and throws burning oil at each hunter in sight, three at most. One hunter alone gets a second pool 3 blocks behind them. Orange rings from tick 5, thrown at tick 20, landing 8 to 22 ticks later. Power 1.0 and Burn in 2 blocks, then the pool burns for 4 seconds. About every 10 seconds.
- *Swaps with her shadow.* Pressed for more than a second, or with a hunter 9 to 24 blocks away, her shadow stands up across from her for 16 ticks; then she is there and the shadow is left behind, fading. If a hunter is within 3.8 she swings at once, with 20 ticks of warning. About every 9 seconds.
- *Between blows* she circles at 4.4 instead of standing in front of you.
- She does not kick back at whoever is behind her: swapping places is her answer.

**All four.** Every old push now uses the shared throw-back. Long shadow and Hush throw people too. If an attack is broken off before it lets fly, its new warnings vanish and nothing lands. (Bed drop and Snuff still land once they have begun, as before.)

**To look at when playing:** whether the low sweep's bar and the pole move together; the Bedridden in the Turner's hands; whether the standing bed's push feels fair; the way a Bedridden takes past the lockers.
