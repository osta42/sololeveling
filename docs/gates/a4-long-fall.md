# Gate a4: The Long Fall

Rank A. Lord: Ostrand, the Architect. 160 blocks across. Planned 2026-12-26. **Where the build differs from this plan: section 18.** Drawing: `a4-long-fall.svg` / `.png`. Look: `tools/GateConceptA4.java`, picture `docs/shots/gates/worlds/a4-long-fall.png`. Everything here is Claude's default, for the owner to change (section 17).

**How to read the numbers.** Places are (x, z) from the middle of the Drawing Floor: x grows east, z grows south, r is the distance from the middle. y 0 is where feet stand. 20 ticks are one second. Health and power are multiples of an ordinary monster of the gate's level (power 1.0 is that creature's usual blow).
## 1. In one paragraph
Hunters step out onto a garden path. There is a gate, a hedge, a mat, and a front door standing in a piece of wall. Behind the door there is nothing but sky, and the sky is going up. Clouds as big as hills climb past on every side. Paper, shingles and books stream upward. The curtains hang towards heaven. A tower has been falling here for a hundred years. It came apart long ago, but nobody told it to land, so its rooms fall side by side, calm as islands, and one can walk from one to the next: a reading room, a stairwell lying on its side, a garden with a fountain whose water never comes back. In the middle hangs one round floor, white as a sheet, with the tower drawn on it in blue. When the last of the household is down, a flight of stairs flies in, piece after piece, and locks. Ostrand stands on the nib of a pen. His coat is his own drawings, blown upward, and where a head would be he wears the tower as he drew it: whole, white, its lights on. What he draws in blue becomes so. He takes the floor away in pieces and puts it back otherwise. Then the gate falls through a storm. Then out of the cloud's underside, and there below, for the first time, is the ground. When he falls, nobody corrects the drawing any more. White mist, no wind, one soft bump. The mist goes off. It is a ruin on a green hill, with grass on it, early in the morning.

**Told by things only.** The place says it three times: everything light goes up, the drawing on the floor is of a tower that is whole, and one child's drawing of a crooked tower lies under a stone in the side way (section 13).
## 2. The feeling: falling without moving
Nothing the hunters stand on ever moves. **Everything else does, upward.** This is the gate; it is built and looked at first.

| Layer | What | How far off | Speed, blocks a tick |
|---|---|---|---|
| Sky | Dome of colours; four thin bands of far cloud climb from below the horizon to above and fade | the sky | 0.5 to 1.5 degrees a second |
| Far cloud | 16 heaps of blocky cloud, 40 to 90 wide | 90 to 210 | 1.1 to 1.9 |
| Wreckage | 10 pieces of real blocks (a chimney, half a stair, a wall with a window, a beam floor), turning over slowly. They are lighter than the tower, so they fall behind it | 45 to 80 | 0.35 to 0.7 |
| Small things | 110 sheets, books, shingles, laths, a chair, a hat | 6 to 70 | 0.4 to 1.1, tumbling |
| Air | 46 thin white streaks round whoever looks | 4 to 26 | 2.4 |

- **Nothing goes through a floor.** Small things and streaks keep to columns with open air, asked of the client's own height map; where there is a floor, none is drawn.
- **All cloth hangs upward**: curtains, banners, bell rope, tablecloths, ivy, the creatures' ribbons, his coat. Drawn ones flutter with one wind, `sin(age * .3 + place)`.
- **The body feels it a little.** Hunters have Jump Boost I while inside, without icon or particles, renewed every 2 seconds, so it ends by itself. Falling off costs the usual tenth.
- **Cloud banks.** Every 45 to 60 seconds the gate falls through a cloud: 1 second to close, 4 seconds white, 1 second to open. Sight never goes under 26 blocks in a fight. Rush of wind, then silence, then the light again. `GateA4Air.veil(mood, ticks)` says how thick it is; the art alone uses it.
- **Three weathers, one for each phase** (section 5): high clear morning, inside a storm, under the cloud with the land below.
- **Sound:** a low steady wind (`item.elytra.flying`, 0.10 volume, 0.6 pitch) renewed for each hunter every 9 seconds. It has been there since the first step. One notices it only when it stops.
## 3. The place: a tower pulled apart
As in a drawing where all parts of a thing hang apart in their order. In the middle of the view its storeys hang one over another, y 43 to 170, lit, leaning, turning slowly by 3 degrees; those are carved, far away, and cannot be reached. What is walked on is built of blocks.

`room()` x -82..82, y -30..60, z -82..82. `entry()` (0, 6, 70). `heart()`, `chest()` (0, 0, 0). `fallBelow()` -24, `fallCost()` 0.10. `sight()` 14.

| Mark | Area | Where (arrangement 0) | Size | y | Purpose |
|---|---|---|---|---|---|
| A | **The Doorstep** | (0, 70) | 21 x 20 | 6 | Arrival. Garden gate, path, hedge, lamp; the front door in 13 blocks of wall, open on the sky. Safe |
| B | **The Reading Room** | slot 1 | round, r 15 | 3 | Two thirds of a round wall 10 high with tall windows; shelves as cover; the side towards the middle torn off |
| C | **The Stairwell, lying down** | slot 2 | a tube 42 long, 16 wide inside | -2 | One walks on its wall. Steps wind round overhead; windows in the floor, with cloud rushing up under the feet |
| D | **The Garden Court** | slot 3 | 34 x 26 | 0 | Lawn, four round-cut trees, hedges, benches, the fountain |
| E | **The Drawing Floor** | (0, 0) | r 27 | 0 | The Lord's ground: the core, r 13, which never moves, and six sectors round it, r 13 to 27 |
| F | **The Belfry** | side way | 17 x 17 | 10 / 4 | Four pillars, a roof frame, the great bell. Room for the guest |
| G | **The Fallen Spire** | side way | 72 long | 8 to 2 | The green copper roof, lying. One walks along its back to the weather vane |
| - | **The Last Flight** | (0, -49) to (0, -28) | 5 x 21 | 0 | Three pieces of stair. Built in place; in a purge they fly off when the gate seals, and come back when the way is won |

Slots: 1 (-48, 40), 2 (-52, -18), 3 (0, -62). Rooms are joined by gangways 4 wide with rope sides, sloping by half blocks: walked without a jump.
### Two arrangements
| | 0 | 1 (everything mirrored, x to -x, and besides:) |
|---|---|---|
| Slot 1 | Reading Room | Garden Court |
| Slot 2 | Stairwell, north to south | Reading Room |
| Slot 3 | Garden Court | Stairwell, west to east, its south side torn open to the Last Flight |
| Side way | Belfry high up (50, 38), then the Spire falling away to the garden | the Spire first, out to its vane, then the Belfry, low, at (-48, -38) |
| Main way | about 230 blocks | about 235 |
| Side way | about 190, skips slots 1 and 2 | about 200 |
| Hidden thing | in the Belfry's corner | behind the weather vane |

**From the entrance.** *Near:* path, hedge, the door in its bit of wall, 9 blocks to the left of the line of sight's middle, so the view stays free. *The fight:* 43 blocks off, a little below, the white round floor with its blue drawing, whole and empty. *The great thing:* the storeys over it, and the green roof 170 up. *Far:* cloud climbing on every side. In a purge, the first thing hunters see is the Last Flight letting go and sailing off.
## 4. How pieces move, exactly
**A piece is one list of real blocks** (`GateA4Pieces`), known to server and client alike. While it lies in its place it *is* those blocks. While it moves it is one entity, `piece`, whose art draws those very blocks, with their own models and textures, as one body. So nothing changes its look when it takes off or lands.

| Pieces | Blocks each | Kinds |
|---|---|---|
| Six sectors, 60 degrees each, r 13.5 to 27 | 700 to 1,000 | **flat** (y 0, a low torn wall at the rim); **raised** (steps of half blocks from r 14 to r 20, then a terrace at y 3 with a windowed wall at the rim); **shard** (r 14 to 25, 34 degrees wide, bare) |
| Three flights | 90 | the Last Flight |
| Columns | 35 | round pillars 7 high, brought down by attack 4 |

**A piece goes** (`GateA4Works.leave`):
1. **Struck out.** A blue hatch is drawn over it, line by line, 60 ticks; chalk squeaks; its edge lets dust go, upward. Its neighbours stay.
2. **Swept.** On tick 60 a gust comes up through it: everyone still on it, hunter or creature, is thrown (`Fight.fling`) to the nearest free place on the core, r 9. No harm in it. For 10 ticks nobody can stand there: whoever steps on is set over again. After 20 more ticks whoever is still there (held, stuck) is put on the core by hand.
3. **Exchanged.** The entity appears exactly over the blocks. Then the blocks go, 130 a tick, six to eight ticks, from the rim inward. Nobody sees it: the entity shows the same blocks in the same place.
4. **Gone.** It sinks half a block, tilts, and sails off outward and up or down in 50 ticks.

**A piece comes** (`dock`): its outline in blue light, 40 ticks; the entity sails in and settles with a small rebound, 50 ticks; blocks are laid under it, 130 a tick, from the core outward; whoever is inside its space by then is lifted to its top; 12 ticks later the entity is taken away. A thud, chalk dust.

- **One queue, 130 changes a tick at most,** for everything. Only one sector goes at a time, only one comes; at least five sectors lie still in phases 1 and 2, at least four shards in phase 3.
- **The core never moves.** Hold's anchor, chest, heart, and the place hunters are set back on are all there.
- **Digging:** the Drawing Floor, the Last Flight and the Doorstep cannot be dug. The rooms can. What hunters build on a sector goes with the sector.
- `safe`: never a sector and never a gangway. `back`: the core once the Lord has risen, else the Doorstep.
## 5. Materials, light and sky
| Part | Blocks |
|---|---|
| Walls | `bricks` with 1 in 8 `granite`; bands, window frames, torn tops `stone_bricks`, `cracked_stone_bricks`, `polished_andesite` |
| Floors | `spruce_planks`, `dark_oak_planks` as borders; beams `stripped_spruce_log`; undersides torn: `bricks`, `cobblestone`, hanging `chain` and beam ends |
| Drawing Floor | `smooth_quartz` with 1 in 7 `calcite`; the plan in `lapis_block`; the rim `stone_bricks`; steps `smooth_quartz_slab` |
| Roofs | `waxed_oxidized_cut_copper` with ribs of `waxed_weathered_cut_copper`; ball and vane drawn |
| Garden | `grass_block`, `dirt_path`, `oak_leaves` and `azalea_leaves` kept from falling (persistent), `oak_log`, `stone_brick_wall` |
| Reading Room | `bookshelf`, `chiseled_bookshelf`, red `carpet`, `lectern`, `lantern` |
| Windows | `glass_pane`; in the Stairwell's floor `FloorBlocks.CLEAR_ICE`, which shows no frame |

- **Accent: drawing blue, `#6fd0ff`.** The one rule to learn: **a blue line says: something will stand here. An orange line, `#ff7a2a`, says: something will strike here.** Orange stands out on white and on wood.
- **Light.** Phase 0 and 1: red 0.90, green 0.92, blue 0.96, lamps warm. Storm: 0.55, 0.60, 0.70, with lightning. Under the cloud: 0.80, 0.74, 0.70. Lanterns in every room.
- **Sky.** *Clear* (moods 0, 1): `0xDCE8F4, 0xE6EEF6, 0xF4F2F0, 0x9CC8EA, 0x2C6CB6`, sun at yaw 125, 34 high. *Storm* (2): `0x20283A, 0x2E3850, 0x46526A, 0x36415A, 0x1E2638`; lightning every 7 to 13 seconds, two flashes; rain, which falls slower than the tower and so climbs. *Under the cloud* (3): lid of grey `0x8E8C96`, a strip of gold along the horizon, and **the land**: fields, a river, woods, drawn, 330 blocks down at first and 120 when he falls. Its height is his health. *Morning* (4): `0x7FA06A, 0xA8C08E, 0xFFE9CE, 0xBFDCEC, 0x7FB4E0`.
- **Red gate:** the clear sky is a red dawn, the paper is the red of old plans, drawing lines white: `0xE8E0D8`. **Darkness twist:** night in the first weather, stars rushing up, all light times 0.6.
## 6. Carved models
| Shape | Size | Count | Moves | Boxes |
|---|---|---|---|---|
| `hall`: storeys above, clouds, small things, streaks, all cloth, bell, fountain, land, meadow's hills | whole gate | 1 | nearly all | 4,500 |
| `piece`: nothing of its own; its art draws real blocks | up to 27 | 1 to 6 | all | 1 |
| `wreck`: the same for the ten turning wrecks | 9 | 10 | all | 1 |
| `lines`: blue outline and hatch of a sector or door; `bob`, `sheet`, `drawing`, `anchor` | - | 1 to 4 | all | 500 |
| Foldling, Lintel, Hod | section 7 | 6 awake | all | 50, 130, 120 |
| Old Scaffold, the Winding Stair | section 7 | 2 | all | 300, 320 |
| `ostrand` | 8.6 high | 1 | all | 520 |
## 7. Creatures
24 in all for one hunter: 9 Foldlings, 6 Hods, 7 Lintels, 2 elites. They are the household: what a house has, left alone with nothing to hold up. Shared parent `GateA4Creature`: never a step where there is no floor; two may attack at once, the others circle.
### Foldling (weak, 0.5; flies; jobs: fly, flank)
**Look.** A drawing folded into a swift, 1.4 across, blue inside, white outside, no face. Asleep it lies flat, a sheet of paper that does not blow away. From 30 blocks: a scrap that turns against the wind. Hitbox 0.9 x 0.7. Circles 6 to 8 off, 3 to 4 up. Two dive at one time.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Dart | Folds itself narrow, hangs still, a thin orange line, 15 ticks | line 14 x 1.2 | 0.6 | 90 | Side step | Yes: it crumples and lies for 45 ticks | - |
| Paper cut | Comes in close and goes round the hunter once, 20 ticks, rustling faster | 2.6 round | 0.5 | 150 | Hit it, or step away | Yes, the same | Bleed 1 |

**Death.** It comes unfolded, one crease after another, and the wind takes the sheet up. 26 ticks.
### Lintel (soldier, 1.2; speed 0.22; jobs: guard, grab)
**Look.** A door frame that walks: two stone jambs, a lintel, a panelled door with a brass knob, 2.9 high. Asleep it is a door frame, and there are real ones about. Behind its door, when that is open, there is sky. Hitbox 1.5 x 2.9.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Shut (guard) | Door closes, it squares up | from the front 30% lands, 5 s at most | - | 160 | Go round. A blow from behind, or 15% of its health stopped, breaks it: door flies open, 45 ticks | - | - |
| Slam | Door swings back, creaks, 14 ticks | 3.2, 90 deg | 0.9 | 60 | Step back | Yes: open 40 ticks | - |
| Come in | Door opens wide, wind blows in, two orange lines, 22 ticks | lane 6 x 2.2 | 0.4, held 20 ticks, thrown 6, 0.5 | 200 | Out of the lane | The first blow: no hold | Unmoored 1 |

**What goes in at one door comes out at another:** if a second Lintel is awake within 18, the hunter is thrown out of *that* one. **Death.** The keystone drops, the jambs fall apart, the door stands a second longer, and falls flat. 30 ticks.
### Hod (soldier, 1.0; speed 0.24; job: shoot)
**Look.** A bricklayer's hod grown legs: a wooden trough full of bricks on a pole, two stilts of scaffold tube, a rag knotted round, streaming up. 2.3 high. Hitbox 1.0 x 2.2. Keeps 8 to 15 off.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Lay one | Leans back, a brick rattles, 14 ticks | 22, ring 1.5 | 0.8 | 60 | Walk on | It flies: yes | - |
| Three courses | Stamps, three rings side by side, 24 ticks | 20, 3 rings 1.5 | 0.7 | 150 | Between two | - | - |
| Tip | Somebody within 3.5: tips the whole load out, 17 ticks, ring 2.4 | ahead | 1.0 | 130 | Back off. **It is empty for 50 ticks:** it runs, and takes a third more | No | Dent 1 |

**Death.** The trough turns over; the bricks go up, not down. 26 ticks.
### Old Scaffold (elite, 6.0; damage 1.3; speed 0.22; bar yellow; jobs: charge, leap)
**Look.** A scaffold that lost its wall and went looking for it: four long legs of lashed poles, three decks of planks between, ladders, buckets on ropes that hang upward, one lantern. 6.4 high, 4 wide. One can run through under it. Hitbox 3.0 x 5.8; `kicks()` false.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Drop the gangway | A plank bridge tips up on its front, chains rattle, 26 ticks, lane | 9 x 2.6 | 1.4 | 80 | Out of the lane | **Yes: the bridge breaks,** 60 ticks open, 25% more | Dent 1 |
| Four feet | It lifts one leg after another, four rings 1.7, 12 ticks apart, each 18 ticks before | where hunters stand near it | 0.9 | 110 | Stand under its middle | No | - |
| Move house | Folds flat, lantern swings, 24 ticks, ring 3.6 where it will come down | up to 18 | 1.3, throws 6 | 170 | Leave the ring; then it unfolds for 40 ticks | No | - |
| Loose tools | Shakes, six small rings round it, 20 ticks | rings 1.3 within 8 | 0.6 | 140 | Between the rings, or under it | No | - |

**Death.** One lashing goes, then all: decks slide down the poles, the lantern last. 60 ticks.
### The Winding Stair (elite, 5.0; damage 1.0; speed 0.24; bar yellow; jobs: burst, burrow)
**Look.** A spiral stair without a tower: fourteen stone steps round an iron newel, 5.6 high, an iron rail along the outside that ends in a curl. It goes by turning, like a screw. Hitbox 1.6 x 5.4.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Unwind | Draws itself tight, grinding, 24 ticks, ring | all round 5.4 | 1.2 | 120 | Get out, or parry | Yes. After it the steps hang loose: 55 ticks open | - |
| Rail | The rail's end uncurls, 14 ticks | 5.6, 70 deg | 0.7 | 60 | Parry | Yes | Bleed 1 |
| Upstairs | Stamps; six rings 1.5 in a row towards the hunter, 5 ticks apart, 18 ticks before each | 13 | 0.9 | 130 | Step aside | No | - |
| Down and up | Screws itself through the floor; ring 3.0 with grit dancing in it, 26 ticks | the farthest hunter within 20 | 1.3 | 200 | Leave the ring | No | Unmoored 1 |

**Death.** It winds down into one flat round of steps, like a closed fan. 50 ticks.

**How they work together.** Lintels stand in front and send hunters to another place. Hods shoot at who stands still. Foldlings come from the side of the open air. The Scaffold makes one move, the Stair makes one stay away.
## 8. The way there: purge
`areas()` is 6.

| Time | Group | Where | What wakes it | How the place joins in |
|---|---|---|---|---|
| 0:00 | - | Doorstep | the seal | The Last Flight lets go: three pieces of stair sail off, and wait beside the garden, turning |
| 0:40 | **1:** 4 Foldlings, 1 Hod | slot 1, its near half | a hunter within 13 | Foldlings lie about as sheets among real paper |
| 1:30 | **2:** 2 Lintels, 1 Hod, 1 Foldling | slot 1, its far half | group 1 down to one, or within 9 | Doorways are the only gaps between the shelves; two are not doorways |
| 3:00 | **3:** 2 Lintels, 2 Hods, 1 Foldling | slot 2, first half | within 13 | First cloud bank about here |
| 4:20 | **4:** Old Scaffold | slot 2, second half | group 3 down to one, or within 10 | In the Stairwell it cannot leap high: Move house is short |
| 6:00 | **5:** 3 Foldlings, 1 Hod, 1 Lintel | slot 3, near half | within 13 | The fountain's basin is cover |
| 7:20 | **6:** the Winding Stair, 2 Lintels, 1 Hod | slot 3, by the Last Flight | group 5 down to one, or within 10 | It stands where the stair is missing |
| +1:30 | **7:** 2 Hods, 1 Lintel, 2 Foldlings | the Belfry | within 11 | The bell sounds when struck and wakes nobody |
| 9:00 | - | - | all six down | **`opened`:** the three flights sail in and lock, one after the other, 25 ticks apart |
| 9:20 | **Ostrand** | (0, -6) | a hunter within 18 of the heart | A blue line comes down out of the sky and draws him, from the nib up; then he is there |
| 16:00 | - | - | he falls | section 12 |

For a party `count` on groups 1, 3 and 5. If nothing has been awake for 25 seconds and somebody has left the Doorstep, the nearest group that counts wakes.
## 9. Hunt and hold
**Hunt** (groups 1, 3, 5, 6; the Last Flight stays). Ostrand is drawn on the Drawing Floor while the hunters look on from the Doorstep. He folds up flat like a plan, and the sheet goes up on the wind. `ambushes()` is false: every 18 to 24 seconds a blue figure is drawn 7 blocks beside a hunter, on ground wide enough, 30 ticks, and he steps out of it. He leaves after 25 seconds, or when he has lost a tenth of his health in one visit. In phases 2 and 3 he stays on the Drawing Floor, where hunters come to him; no sector goes while nobody is there.

**Hold** (5 waves, 6 in a red gate). `anchor()` (0, 0, 5): **the First Stone,** a cut block with a year on it and a dried garland, on two trestles, blue light under it. As long as it is not laid, the tower is not begun, and cannot be finished. Creatures come up over the rim on gusts, 30 ticks of warning, first from two sides, then from four.

| Wave | Creatures | Wave | Creatures |
|---|---|---|---|
| 1 | 4 Foldlings | 4 | 2 Lintels, 2 Hods, 2 Foldlings |
| 2 | 2 Lintels, 2 Foldlings | 5 | Old Scaffold, 1 Hod, 2 Foldlings |
| 3 | 2 Hods, 1 Lintel, 2 Foldlings | 6, red | the Winding Stair, 2 Lintels |

Then Ostrand is drawn at (0, -9). The anchor is on the core and stays in every phase; he turns to it only if nobody has been within 14 of him for 8 seconds.
## 10. Twists
Always one. **Darkness:** section 5; blue and orange lines burn brighter. **Double elites:** a second Scaffold and a second Stair, each waiting for the first to go down. **No natural healing:** as it is. **Time limit** (not in a hold): the land is seen below from the beginning and comes nearer as the time runs out. **Burst on death:** the base's blast; Foldlings go at once.
## 11. Ostrand, the Architect
**Look: the drawn figure** (`architect()` in the concept), 8.6 blocks tall. He has no legs: his long dark body ends in a brass ferrule and the steel nib of a pen, and he stands on its point; where he goes a thin blue line stays on the floor for a second. A narrow waistcoat, white shirt-front, brass buttons. Six blueprints for a coat on each side, blown up and back like the feathers of a wing. Rolled plans on his back. White cuffs, ink-black hands. **For a head, between two wings of a high collar, the tower as he drew it: white, whole, four storeys, green roof, little flag, all windows lit,** two of them larger. Right hand: the great T-square, six blocks long. Left hand: a plumb line with a brass bob. From 40 blocks: a blue fan with a small lit tower in it. Hitbox 2.0 x 7.4.

**Manner.** Busy, courteous, not listening. He looks at the pieces more than at the hunters, holds his square against things, is not satisfied. He needs no floor: over a gap he stands on the line he draws, never farther than r 23. `GateLord.lord(Rank.A, 1.6, 0.24)`; his health is the ceiling of rank A (`GateLords.limit`), so the fight is long by what happens in it. Bar blue. Keeps 5 to 7 off, goes a quarter round after each attack, never the same three times. `throwing()` 5, in phase 3 4.
### Attacks
| # | Attack | On | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|---|---|
| 1 | **Rule a Line.** The square's edge across, then back | 1 2 3 | Square goes back level, its edge lights, 15 ticks; second blow 14 later | 7.4, 120 deg | 0.7, 0.8 | 40 | Parry both, or back off 8, or stand behind a column | Yes, each. Both: 40 ticks open | - |
| 2 | **Set Square.** Straight down from overhead | 1 2 3 | Raised high, 25 ticks, lane | 9 x 2.6 | 1.5 | 70 | Out of the lane, or parry | Yes. Missed or parried, its head is in the floor: **50 ticks open** | - |
| 3 | **True as a Plumb.** The bob goes round him on its line, twice; then out, at the farthest hunter | 1 2 3 | Bob lifts and hums, 24 ticks; ring drawn at 6.2 and 10.8 | band r 6.2 to 10.8, 44 ticks; then ring 2.4 | 0.8; 1.0 | 130 | Go in to him or out; jump does not help | Each pass, yes: the line winds round him, 45 ticks open | Dent 1, the last |
| 4 | **Colonnade.** Columns come down on their marks, and stay | 1 2 | He taps the floor; one ring 2.0 under each hunter, three more round about, 28 ticks | rings | 1.1 | 200 | Leave the ring. **They are cover** for 16 s: Rule a Line and the bob stop at them. Set Square breaks one, and is stuck 25 ticks longer | No | - |
| 5 | **Strike Out.** He crosses out a sector and it goes (section 4) | 1 2 3 | Turns to it, square held out, hatch drawn, 60 ticks. **He looks away for 45 ticks: open** | the sector | 0 | 300 | Walk off it | - | - |
| 6 | **Elevation.** A whole wall, 41 long and 6 high, is stood up at the rim and slides across | 2 3 | Wall sails in, 40 ticks; two blue lanes 3.6 wide show where its doorways will pass | the whole floor, 110 ticks | 1.1, once | 260 | Stand in a doorway's lane | No. **He pushes it with both hands: open, 25% more, from behind** | - |
| 7 | **Roll Up.** A sheet of his coat closes round one hunter, and he holds them rolled like a plan | 3 | Sheet spread wide, two orange lines, 22 ticks | lane 7 x 2.6 | 0.5; held 34 ticks; thrown 7, 0.8 | 220 | Step aside, or parry the first. **A friend's blow opens it: 60 ticks open** | The first, yes | Unmoored 1 |
| 8 | **Let Go.** He cuts the line that comes down from the sky. The floor drops faster than the hunters: everyone floats | 3 | Line shown, bright, 40 ticks; snip. Lifted 6 high, sinking for 70 ticks. Blue rings 2.6 on the core, one for each hunter and one more | all of r 28 but the blue rings | 1.3 | 520 | Steer down into a blue ring. **Then he kneels, holding the ends: 80 ticks, 30% more** | No | - |

**For a party more than for one:** 3 (one draws the bob, others strike the side he leaves), 4 (more columns), 6 (someone goes round behind him), 7 (a friend's blow). **For one alone** each has its own answer.
### Phase 1: "It wants a correction" (100 to 67%, clear morning)
Attacks 1 to 5. All six sectors flat. A sector struck out comes back after 14 seconds, the same.
### Phase 2: "It wants another storey" (67 to 33%, in the storm)
Attacks 1 to 6. Sectors 0, 2, 4 come back raised. From now on a sector that is struck out comes back in its other kind, flat or raised, after 9 seconds: the ground is never the same twice. Terraces are 3 up: a place to breathe, not to stay, since he strikes those out first when somebody is on them.
### Phase 3: "It wants less" (33 to 0%, under the cloud, the land below)
Attacks 1, 2, 3, 5, 6, 7, 8. Sectors are gone; shards take their place, four or five of six. Every 16 seconds one goes, after one has come. Two walls in Elevation, the second across the first, 50 ticks later. The land comes nearer with his health.
### The turn to a phase
120 ticks (`turns()`), nothing hurts anybody. 0: he stops, looks up. 8 to 40: the wind lifts everyone off the sectors and sets them on the core. 20: the cloud closes, sight 12. 30 to 100: all sectors that change go, others come, behind the white, 130 blocks a tick. 100: the cloud opens on another weather.
### The red gate
No new phase. 1. Two sectors that are neighbours go at once. 2. Let Go comes twice, one after the other, with fewer rings the second time. 3. Rule a Line has a third stroke. 4. **The guest** stands in the Belfry: Kobolediator in arrangement 0, the Regalhart in 1. If its mod is missing, a second Winding Stair or Old Scaffold (as strong as the first: section 18).
## 12. The ending
340 ticks (`endingTicks`).

| Second | Seen | Heard |
|---|---|---|
| 0.0 | He holds his square against the sky once more. The lights in his head go out, from the top storey down | A pencil, laid down |
| 1.5 | His sheets come off, one by one, and go up. The body folds; the little white tower stays on the floor where he stood | Paper |
| 2.0 | Cloud closes from below, thick and quiet. Sight goes to 7 | The wind, there since the first step, gets less |
| 3 to 9 | White. **Under it the grass is laid** (section 15). What went up sinks now: a few sheets come down past the hunters, slowly | Less, and less. Then nothing at all |
| 9.0 | **One soft bump.** The view dips a hand's breadth. Dust | Something heavy set down on earth; a bell, once, by itself |
| 10.5 | The mist thins and goes off sideways, for the first time not upward. Green. Hills. The rooms lie about on them as ruins; the storeys that hung above lie sunk in the meadow, ivy on them; the fountain falls | A blackbird. Then others |
| 14.0 | Low sun, long meadow, flowers on the Drawing Floor. The curtains hang down | the chest |

It stays morning until the hunters leave. They can walk out on the grass.
## 13. The thing to find
A child's drawing: a house, a sun, and a crooked tower with smoke coming out. It lies on the floor under a round stone, **the only paper in the gate that does not go up.** Used, the stone rolls off, and the drawing sails up past all the storeys, turning, until it is gone. `stage.find(hunter)` 60 ticks later.
## 14. The gate stone, and sound
`stone()`: `BRICKS`, `STONE_BRICKS`, `WAXED_OXIDIZED_CUT_COPPER`. Colour `0x6FD0FF`. `leak()`: `CLOUD`; `drift`: it goes **up**, fast, along the ring, with a white flake now and then. `dress`: a doormat before it: brown carpet.

**Sounds** (volume, pitch), all the game's own. Chalk: `block.calcite.place` 1.6 quick. A piece goes: `block.grindstone.use` 0.5, `entity.breeze.inhale` 0.6. A piece lands: `item.mace.smash_ground` 0.6, `block.stone.place` 0.5. Foldling `item.book.page_turn` 1.5. Lintel `block.wooden_door.open` 0.6, `.close` 0.7. Hod `block.mud_bricks.hit` 0.8. Scaffold `block.scaffolding.step` 0.6, `block.ladder.step` 0.5. Stair `block.grindstone.use` 0.8. Ostrand: 1 `item.trident.throw` 0.6; 2 `block.anvil.land` 0.6; 3 `entity.breeze.idle_air` 0.7; 4 `block.basalt.fall` 0.5; 6 `block.piston.extend` 0.5; 7 `item.book.page_turn` 0.5; 8 one `entity.sheep.shear` 0.6, then all sound stops for 2 seconds.
## 15. For the builder
- **Blocks, about 45,000** of 200,000: the rest of the sight is drawn and moves. In a fight 130 a tick at most, in the ending 200.
- **The land of the ending.** Height at (x, z): the feet of the rooms near it, less one, weighted by distance to the fourth power, out to r 74; base -2. Columns already filled are left. About 25,000 blocks in 125 ticks behind the white, from the middle outward; grass, flowers and moss last. Beyond r 70, hills drawn in `hall`.
- **Files.** `GateA4` (plan, groups, waves, clears, ending), `GateA4Place` (canvas, rooms, both arrangements, land), `GateA4Pieces` (lists of blocks), `GateA4Works` (queue, moving, state), `GateA4Air` (times of cloud and weather, shared with the art), `GateA4Shapes`, `GateA4Bodies`, `GateA4Creature`, `GateA4Creatures`, `GateA4Elites`, `GateA4Ostrand`, `client/GateA4Art`, `client/GateA4Poses`, `client/GateA4Blocks` (draws real blocks), `assets/gatea4/`.
- **Order.** 1 the fall: sky, cloud, small things, streaks. 2 rooms. 3 pieces that move. 4 Ostrand. 5 creatures. 6 ending. 7 clears, twists, red.
- **If time is short,** leave out Loose tools, then the raised kind of sectors, never the ending.
- **Hard parts.** (a) Real blocks in an entity: right light, no seam at the exchange. (b) Small things must not go through floors. (c) Let Go must be steerable. (d) Nobody left in the air when a sector goes: always the core.
- **Views:** `views()` has the Doorstep, each room, the Belfry, the Spire, the Drawing Floor, a high view, every creature and every attack of Ostrand.
## 16. To check, and what the base lacks
1. The exchange of blocks and entity: is there a flash, a change of light? With and without shaders.
2. Frame rate with six pieces moving in a turn, and in the storm.
3. Sickness: does the rushing air tire? One number (`GateA4Air.SPEED`) slows all of it.
4. Nobody hangs over a gap or inside a sector after a turn; a hunter who builds a bridge out to the storeys only finds air.
5. Let Go with one hunter, without leap or dodge.
6. Creatures on gangways: do Lintel and Scaffold (3 wide on 4) get across? They need not: each group fights where it stands.
7. Hunt: he steps out only where there is room for him.
8. The guests, as in `README.md`.

**The base lacks:** an entity that draws real blocks as one body (made here, in the art; other gates could use it). No hook for a sound that goes on; it is renewed.
## 17. Choices made
1. **Up is the only direction.** Nothing is ever seen to fall down before the ending, so that falling itself is what surprises when it stops.
2. **The hunters are not thrown off the tower**; falling off costs a tenth, as elsewhere.
3. **The core never moves.** A Lord's ground that could vanish whole would be fairer to the name and worse to play.
4. **Blue is what will stand, orange what will strike.** Everything he does follows it.
5. **Clear, storm, land:** each phase is a weather, and the change of ground happens inside a cloud.
6. **Real blocks move as real blocks,** not as a carved copy.
7. **The storeys overhead are carved, not built:** they turn, and they have to be gone at the end.
8. **He is not cruel.** As long as it falls it is not broken.
9. **He has no helpers.**
10. Names (Ostrand, Foldling, Lintel, Hod, Old Scaffold, the Winding Stair, the attacks) are placeholders.
## 18. As built (2026-12-26)
Where this differs from the sections above, this holds. The whole gate is written and compiles. **It has never run in a game.**

**Looked at without a game** (a small ray-tracer in a scratch folder, which reads the gate's own code; it is not in the repository):
- Both arrangements walked from the entry: core, all three rooms, Belfry and Spire are reached. 37,961 and 37,737 blocks.
- Every place where a group stands has floor under and room over each kind of creature, the Scaffold too.
- The hall, all carved shapes, the main poses of every creature and Ostrand, the clear, storm, land and landed weathers. Corrected after looking: the gangway went under the floor, gaps between the hills, too little rushing past close by, the square too short for its marks.
- Reach of the square, the bob's round and the gangway compared with what the code strikes.
- Changes of ground counted: the largest turn is about 12,600 blocks, 55 ticks of the 66 there are behind the white.

| Section | Planned | Built |
|---|---|---|
| 2 | Clouds 90 to 210 off, wrecks 45 to 80 | Clouds 138 to 230, wrecks 90 to 130, so that neither passes through the storeys or the rooms |
| 2 | Small things out to 70 | A box of 58 blocks that goes with whoever looks: more of them close by |
| 4 | 130 changes a tick at most | 130; behind the white of a turn 230; at the landing about 190 |
| 4 | Sectors of 700 to 1,000 blocks | Shard 681, flat 1,326, raised 1,964. A raised one takes about 15 ticks to be taken up |
| 5 | Rain in the storm | Left out. The white streaks are all that shows the wind |
| 5 | Red gate: red paper and white drawing lines | Only the sky, the clouds and the light are red; paper and lines stay blue |
| 6 | `wreck` as an entity of its own | Drawn by the hall: ten fewer entities |
| 11 | Wall 27 long | 41 long, doorways 10 to either side of its middle; it covers the whole floor |
| 11 | Let Go: silence for 2 seconds | Left out |
| 11 | Red gate: the stand-in guest has 1.5 times the health | The same health: the base's ceiling for the rank |
| 12 | 320 ticks | 340 |
| 12 | A blackbird; moss and ivy on the ruins | The game has no blackbird: soft high parrot calls. No moss or ivy |
| 15 | About 25,000 blocks for the land | About 11,800 columns of grass, with earth under steps, behind the white; hills drawn from r 64 |

**Strength and spoils** (owner, 2026-12-26: never stronger or richer than the Citadel): health and attack are what the base allows when a creature is put down, and nothing here raises either afterwards. Ostrand is made long by columns, walls and ground that goes. Everything given comes from `GateSpoils`.

**Never drawn yet, not even outside a game:** pieces on their way (`GateA4Blocks`), the sky with its banks, lightning and veil, the darkness twist and the red sky; the pictures used the same colours, not that code.

**Only a game can show:** the exchange of real blocks and body (flash, light, shaders); frame rate; whether the rush tires the eyes; steering in Let Go; how the creatures find their way over steps and gangways; the hunt; the guests; the loudness of the wind; the balance of everything.

**The base lacks:** a body that draws real blocks (`client/GateA4Blocks` does it here, about 110 lines, and nothing in it belongs to this gate but the list of cells); a sound that goes on and can be faded (the wind is renewed every 9 seconds and stopped by packet); `FloorArt.sky`, `fog` and `light` are not given the stage's state, so the height of the land is learned from the hall's own number.
