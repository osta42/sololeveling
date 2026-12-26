# Floor 4: The Kennels

Beasts, level 117, 120 x 120 x 40. Drawing: `04-kennels.svg` (picture: `04-kennels.png`). Follows `docs/floors/README.md`. Everything here is Claude's default unless the README says it is the owner's.

Places are counted from the middle of the feeding pit: x east, z south, y up, with y 0 the hunters' floor. "r" is the distance from the middle. "Bearing" is a compass angle: 0 north, 90 east, 180 south (the lift), 270 west.

## 1. In one paragraph
The gate slides open on a smell of straw and wet iron. Straight ahead, through a barred gate, is a pit under a great brass wheel hung with meat. Behind it, across the whole hall, stands a black cage as tall as a house. The straight way is barred, so the hunter must walk round, between two rings of cages. Every one of them is torn open, and every bar is bent outward. Something runs along the inner side of the bars at the hunter's pace, claws ticking on iron, and stops when they stop. Then a shutter clanks up ahead, and it is out. At the far end the great cage is empty. The stone in it is still warm. While the hunter looks at it, the kennel goes quiet, and when it finds its voice again it is on both sides. After that every shutter stands open. The way to the pit is short, nothing is fenced off any more, and the last of them come down to be fed.

## 2. Layout
The hall is round, r 60 to the outside of the wall; behind the great cage the wall steps out to stay two thick. All rings are level at y 0. Only the pit is lower. The bowl shape comes from the cages: 5 high inside, 8 in the middle, 15 outside, 24 at the great cage, so each ring is seen over the one before it.

| Mark | Area | Where | Size | Purpose |
|---|---|---|---|---|
| A | Lift bay | x -6 to 6, z 46 to 58 | 12 x 12, 9 high | Arrival, safe. The car stands at z 52; hunters enter at z 48 |
| B | Outer walk | r 40 to 47 | 7 wide, open above | The long way round. West arc lit, east arc dim |
| C | Outer ring | r 47 to 57 | 13 cages and the Keeper's post, each 10 deep, about 18 wide, two storeys (7 + 7) | Open fronts to stand in; upper storey is out of reach |
| D | Great cage | x -17 to 17, z -57 to -46 | 34 x 11, 24 high | The moment |
| E | Middle ring | r 32 to 40 | 14 cages, 8 deep, 11 to 14 wide, 8 high | The fence between hunter and pack |
| F | Middle walk | r 25 to 32 | 7 wide | The Yoked's run |
| G | Inner ring | r 19 to 25 | 5 cages, 6 deep, 17 to 22 wide, 5 high | Low, all open on both sides |
| H | Pit rim | r 14 to 19 | 5 wide | Look before going down |
| I | Feeding pit | r 0 to 14 | 28 across, floor y -4 | The last fight |
| K | Keeper's post | outer cage at bearing 100 | 10 x 18, 7 high | A room with nobody in it, on the second way |

**Gates in the middle ring** (each fills one of its 16 places of 22.5 degrees, clear opening 9 wide):
- **North gate**, bearing 0, faces the great cage. Always open. Arch 8 high.
- **South gate**, bearing 180, faces the lift. Barred, so the pit is seen but not reached. It has no arch, only two posts, so nothing hides the wheel. It opens after group 3.

**Six through-cages in the middle ring**, bearings 45, 90, 135, 225, 270 and 315. The outer face is bent open. The inner face has a feeding shutter 5 wide and 4 high, which rises to let the pack out and shuts 3 s after the last of them. After group 3 all six stay open for good. The other eight middle cages (22.5, 67.5, 112.5, 157.5, 202.5, 247.5, 292.5, 337.5) are bent open to the outer walk only: a hunter can put their back in one, and each holds one thing to see (section 5).

**Gaps in the inner ring**, 7 wide, open above: bearings 90, 180 and 270. The five cages are at 0, 45, 135, 225 and 315.

**The pit** has straight walls, 4 high. Two ramps go down opposite each other, from x 14 to x 6 and from x -14 to x -6, 6 wide (z -3 to 3), eight blocks of half steps for four of drop. They line up with the inner gaps at 90 and 270. A drop from the rim costs no health. Either ramp leads back up.

- **Main way** (gold): lift, left along the outer walk by the west, great cage, north gate, middle walk by the east, inner gap at 90, east ramp, pit. About 225 blocks. The red runner, 5 wide, marks it as far as the great cage's sill, torn and pulled about in the last 30 blocks.
- **Second way** (grey): lift, right along the outer walk by the east, past the Keeper's post, to the great cage. Then north gate, middle walk by the west, inner gap at 270, west ramp. Same length, two lamps in three out.
- **Way home:** the south gate is open by then: pit, inner gap at 180, south gate, lift. About 50 blocks.
- **Places to rest one's back:** any outer cage, the eight middle cages without a shutter, the Keeper's post, the lift bay. No beast wakes while the hunter stands in the lift bay for the first time.

**From the lift door.** Near: the barred south gate, black against light. Middle: the wheel, 22 across, turning very slowly over the pit with eight shapes on hooks. Far, under the wheel and wider than it: the great cage, with a red lamp glowing low inside and the black leaf shape of the hole in its bars.

## 3. Drawing
`04-kennels.svg`: plan from above on the 10-block grid, section from north to south through the lift, the pit and the great cage, and the bend and the claw marks with measures.

## 4. Materials and light
The floor's own materials: **mud brick**, **straw**, **black iron**. Accent light: **heat-lamp red**, a deep rose red, never orange (14 and 16 are the fire floors). It is only ever low and inside a cage. The walks are lit cold and grey from above, so hunters read the ground and a red glow means "something lived here".

| Block | Where |
|---|---|
| `deepslate_tiles`, `cracked_deepslate_tiles` | Walks; every tenth ring of blocks `polished_deepslate` |
| `mud_bricks`, `packed_mud` (1 in 6) | Cage back walls and partitions, first 3 rows of the outer wall |
| `deepslate_bricks`, `cracked_deepslate_bricks` | Outer wall above that, pit wall |
| `polished_basalt` upright | Posts at every cage corner, 1 x 1; 2 x 2 at gates and the great cage |
| `polished_blackstone_bricks` | Lintels, cage roofs, the 16 roof ribs |
| `waxed_exposed_cut_copper`, `waxed_oxidized_cut_copper` | Bands on lintels, the wheel's track, drain edges |
| `waxed_oxidized_copper_grate` | The three feeding grates (3 x 3), the pit's drain (r 3), the roof's vent |
| `hay_block` on its side, `coarse_dirt`, `rooted_dirt` | Cage floors, in worn drifts and never as a full sheet; the block is replaced in the floor, so everything stays level |
| `bone_block`, 1 or 2 a cage | Set into the floor and the foot of walls |
| `tuff_bricks`, `polished_tuff` | Vault between ribs, pit floor |
| `red_wool` | The runner, 5 wide, `waxed_cut_copper` edges where whole |
| `barrier` | Behind every carved bar, so bars stop bodies and arrows |
| `dark_oak_planks` | The Keeper's post |

**Light sources**
- **The vent** in the crown of the roof, r 0 to 8, y 38: `sea_lantern` above the copper grate. A cold shaft falls on wheel and pit.
- **Rib lamps:** 16 caged lamps on short chains at r 43, y 12, over the outer walk (`pearlescent_froglight` inside a carved cage). On the west arc all are lit; on the east one in three. Eight more at r 28, y 10, all lit.
- **Heat lamps:** a carved brass hood over `shroomlight`, tinted red by the model's own glow. One in each of eight outer cages and all five inner cages, three in the great cage. y 4 over the floor.
- **Keeper's post:** one `lantern`, warm.
- **Unseen `light` blocks**, level 9 to 11, every 6 blocks along both walks, the rim and the pit floor at y 3, for shaders. The east arc has level 7, not less.

## 5. Carved models
Drawn like the built halls: one hall model for what stands still, a few small props for what moves. No iron-bar blocks anywhere; every bar is carved, 0.35 thick, one a block, on a barrier.

| Model | Size | Count | Moves |
|---|---|---|---|
| Feeding wheel: brass ring, 8 spokes, hub, chains to the roof | 22 across, at y 20 | 1 | Turns once in 90 s; once in 30 s in group 5 |
| Meat on a hook: ribs and flank in sackcloth, no recognisable animal | 1.6 x 1.6 x 5 | 8 | Sway; three can fall |
| Bent cage face: 5 to 7 bars pushed out, tips splayed | 3.5 wide, 4.5 high opening | 37 | No (part of the hall model) |
| Whole cage faces, straight bars | as the cage | 1 set | No |
| Feeding shutter: seven flat slats in brass runners, a counterweight | 5 x 4 x 0.3 | 6 | Rises in 16 ticks |
| South gate: two leaves of bars | 4.5 x 7 each | 2 | Swing open in 40 ticks |
| Lever post, brass handle shaped like a haunch bone | 0.6 x 1.8 | 3 | Handle, 8 ticks |
| Haunch on a chain, over each feeding grate | 1.2 x 2.5 | 3 | Falls |
| Caged lamp; heat lamp | 0.9; 1.4 across | 24; 16 | No |
| Things to see in the eight shut cages: a chewed bucket; a drip stand with the tube bitten through; a row of cut collars; a nest of surgeon's gloves; a feeding trough licked through to the metal; a wall scored with day marks, by claw; a stretcher; a small bed with a blanket | 1 to 3 | 8 | No |
| Keeper's post: desk, stool, coat, and a board with 33 leash hooks, all empty, the last as thick as an arm | 6 wide | 1 | No |
| Great bend and claw marks | section 8 | 1 | Heat haze |

The bent faces: 13 outer, 14 middle, 5 inner on both sides (10). That is 37. The great bend is counted apart. The cages number 33 with the great one, and so do the hooks on the Keeper's board.

In view at once: at most 32 drawn models, 14 moving, monsters included.

## 6. Monsters
Three kinds, 14 in all: nine Shorn, three Harks, two Yoked. At level 117 an ordinary monster (1.0) has about 980 health and hits for about 16 before armour. The heaviest blow here is 40; the limit is 47 (half of the Surgeon's 95).

**The floor's twist, reshaped.** Hunting Ground gave every monster Speed I. Here only a beast that no hunter is looking at has it. Line in the game: "What you are not looking at runs faster." "Looked at" means within 60 degrees of the middle of a hunter's view and within 40 blocks, bars or no bars.

**Shared rules**
- At most 6 awake for one hunter, 2 more for each other hunter, never over 12.
- At most 2 may be in an attack on the same hunter at once. The others circle at 5 to 9 blocks.
- They choose a side: each waiting beast takes the free quarter round the hunter farthest from the others.
- A beast within 20 blocks of fresh meat on the floor goes to it and eats for 4 s. It takes half as much again while eating (the Yoked eats for 2 s).

### The Shorn (weak, 0.7; nine)
**Look.** A lean running beast, 1.3 at the shoulder and 2.6 long, with forelegs a third longer than the hind ones, so the back slopes. It was shaved for treatment: grey-pink skin in square patches between strips of coarse black hair along the spine. Black stitches cross the ribs. A cut leather muzzle strap swings under the jaw, and a brass ring is set through one ear. The head is long and narrow, with no visible eyes until it is near; then two small white points. **From 30 blocks:** the slope of the back, and the strip of hair standing up like a saw.

**Behaviour.** It is never alone. It runs behind the bars at the hunter's pace, up to 7 blocks a second, stops when they stop, and drags its claws along the iron. Out of its cage it circles, and goes for whoever has their back to it. When its partner dies it backs off to 12 blocks for 3 s, then comes back.

| Attack | Warning | Reach | Damage | Cooldown | Answer | Parry |
|---|---|---|---|---|---|---|
| Snap | Drops its head, a click of teeth, 12 ticks | 2.5 | 0.8 (13) | 2 s | Step back or parry | Yes |
| Leap | Hind legs fold, hair rises, a rising whine, 16 ticks | 4 to 8, a straight line 1.2 wide | 1.2 (19) | 7 s | Sidestep; it slides 2 blocks and is open for 15 ticks | Yes |
| Hamstring, only from behind | A scrape of claws from its own place, 14 ticks | 2.5 | 0.6 (10), and Slowness I for 2 s | 9 s | Turn round: if it is looked at, it breaks off | Yes |

**Numbers.** Health 0.7 (about 680). Body 1.1 wide, 1.4 high. 6.2 blocks a second, 7.4 unseen. Step height 1.
**Sounds.** Claws on iron, panting through the nose, a short double bark when it has the hunter's back.
**Death.** The forelegs go first and it slides on its chest. The ear ring rings on the stone. It fades to dust in 30 ticks.

### The Hark (weak, 0.6; three)
**Look.** A blind climber, 1.6 long, hanging head down from a cage roof by four hooked hands. The skull is smooth, with bandage wound where eyes would be. The ears are the beast: two thin funnels of skin, each 1.4 across, lit pink from behind by the heat lamps. Its chest is a drum that swells before it cries. **From 30 blocks:** two pale dishes in the dark, turning.

**Behaviour.** It hunts by sound. It hears a sprint or a blow at 16 blocks, a walk at 8, a crouched hunter at 3. The ears turn toward what it hears a full second before anything else, so it can be crept up on. It hangs at y 6 to 7, under the lower lintels of the outer and middle cages, and moves along the bars, up to 10 blocks from its place. It can be shot there. A hunter with only a sword waits: after each cry it drops to y 2 to listen, for 3 s. After three cries, or at half health, it falls and fights on the ground.

| Attack | Warning | Reach | Damage | Cooldown | Answer | Parry |
|---|---|---|---|---|---|---|
| Cry | Ears fold back, chest swells, a drawn breath, 24 ticks | Ring growing to 9 along the floor | 0.5 (8). Every Shorn within 30 leaps next, with no wait | 10 s | Strike it before the cry ends, or stand behind a post or wall: it needs a clear line | No |
| Drop | Lets go with its hands, straw falls below it, 16 ticks | A circle of 1.8 under it | 1.0 (16) | 8 s | Leave the shadow | No |
| Rake, on the ground | An arm goes back, 12 ticks | 2.2 | 0.7 (11) | 2.5 s | Parry, or crouch and walk round it | Yes |

**Numbers.** Health 0.6 (about 590). Body 0.9 by 1.0. 4 blocks a second hanging, 3.5 on the ground. Any blow of 10% of its health stops the cry.
**Sounds.** Wet clicks, quicker as it finds the hunter. The cry is one falling howl with a rattle under it.
**Death.** The ears close over its head like two hands, and it drops.

### The Yoked (heavy, 2.5; two)
**Look.** A bull-shouldered hauler, 2.8 high and 4 long, low behind and huge in front, with split hooves and a blunt, plated brow. It never got wholly out of its cage. The frame of the door went with it: a square yoke of black iron round its neck and shoulders, 3 wide, five broken bars standing forward from it like tusks. The skin has grown over the iron at the edges. Steam comes from the nose. **From 30 blocks:** a walking piece of cage.

**Behaviour.** Slow and patient. It walks at the hunter and keeps to the middle of the walk. It cannot turn while charging. If the charge ends on a wall, a post or a cage it is caught by its own bars for 3 s, takes half as much again, and shows its unarmoured back. In front the yoke takes 40% off each blow. It uses only the walks, the gates, the inner gaps and the ramps, never a cage.

| Attack | Warning | Reach | Damage | Cooldown | Answer | Parry |
|---|---|---|---|---|---|---|
| Charge | Paws three times, bars scrape sparks, a bellow, 30 ticks; a line on the floor | 18 long, 3 wide | 2.5 (40), thrown 5 | 9 s | Step aside, best with iron behind you | No, too heavy |
| Hook | Head goes down and to one side, iron groans, 20 ticks | Half circle in front, 4 | 1.8 (28) | 4 s | Parry, or go the way its head went | Yes |
| Stamp | Rears, 22 ticks; a ring on the floor | Circle of 5 | 1.2 (19) | 11 s | Get out of the ring | No |

**Numbers.** Health 2.5 (about 2,440). Body 2.4 wide, 2.8 high. Walks 3.2 blocks a second, charges 11. Step height 1.2.
**Sounds.** Heavy breath and loose iron, heard round the ring 25 blocks before it is seen.
**Death.** It kneels. The yoke stands upright in the floor when the beast has gone, for 10 s, empty.

## 7. The fight, minute by minute
Aim: 4 to 5 minutes for one hunter of level 117. Each group waits for the one before it to be down to one beast. The first two stand ready on the west and on the east arc, and use whichever the hunter takes. Bearings are for the west; the east mirrors them.

| Group | When | Where | Who | How the room joins in |
|---|---|---|---|---|
| 1 | 0:20 | Outer walk, bearing 225 | 2 Shorn | From the lift bay on they are only running shadows in the middle walk. At bearing 210 the shutter at 225 goes up with a clank and they come out in front |
| 2 | 1:00 | Outer walk, bearing 292 | 2 Shorn, 1 Hark | The Hark hangs from the outer ring's lintel. The Shorn come from the shutters at 270 and 315, one behind and one ahead |
| 3 | 1:50 | Before the great cage | 2 Shorn, 1 Hark | Begins with the moment. One Shorn from each side along the outer walk. The Hark is on the north gate's arch |
| (open) | when 3 is down | Whole floor | | All shutters go up, one after another round the ring, 8 ticks apart. The south gate swings open |
| 4 | 2:45 | Middle walk, bearing 45 | 1 Yoked, 1 Shorn | The Yoked comes round the bend. The Shorn uses the inner cages to get behind |
| 5 | 3:30 | Pit | 1 Yoked, 2 Shorn, 1 Hark | The wheel speeds up. The Yoked stands at the drain with its back to the hunter, eating |

- **If the hunter goes another way** after group 3 (south gate, or by the west), groups 4 and 5 stay where they are and turn to meet them. Group 5 also wakes if a hunter steps on a ramp or drops into the pit.
- **Falling meat, in the pit.** While group 5 lives the wheel lets a load go every 14 s, three in all. A shadow with a red edge for 30 ticks, a chain running out, then a blow of 1.2 (19) in a circle of 2.5, for beasts as well. The meat lies 6 s, and the pack goes to it.
- **Feeding levers.** Three on the way: outer walk at bearings 250 and 110, middle walk at 70, each beside its grate. A right click drops the haunch after 24 ticks. Once each. A clear hint: the lever is brass in lamp light, and the first one is met with group 1's last beast still about.
- **No stragglers.** A beast that has been awake 45 s with no hunter within 16 blocks comes straight to the nearest. A beast that has not moved 1 block in 3 s while it wants to is set down at the nearest waypoint out of view.
- **Four hunters.** Same 14 beasts, health as the party rules already give. Groups 1 and 2 then come from both arcs, half on each.
- **The win.** The wheel stops. The vent's light grows a little. All lamps on the east arc come on, and the way back to the lift is straight and lit.

## 8. The moment: the biggest cage is empty
**Trigger.** Group 2 is down to one beast or none, and a hunter is within 14 blocks of the great cage's sill (0, -46) and looking at it. If nobody looks, it runs 6 s after they come that near. Once a visit.

| Second | Seen | Heard |
|---|---|---|
| 0 | The lamps over the outer walk dim to half, from both sides toward the cage | Every sound of the kennel stops at once |
| 1 | The three heat lamps in the cage brighten | Their hum, alone |
| 2 to 4 | Heat haze over the nest. Thin steam rises along the sill. Straw at the middle settles slowly, as if a weight had just been lifted from it | Iron ticking as it cools |
| 5 | A small part of a bent bar's edge glows dull red, then fades | A drip hisses |
| 6 | Hunters at the sill get warm air: the screen's edge turns faintly rose. No harm | One long breath of wind, up through the vent |
| 7 to 8 | Nothing moves | Nothing |
| 9 | Far down both arcs, white points of eyes, one pair on each side | One bark on the left. The answer on the right |
| 10 | The lamps come back and group 3 comes | The kennel's noise returns, twice as near |

After it the cage may be walked through. It stays warm: haze and lamps for as long as the floor stands. Its stone has kept a heat no beast of this floor could give, and nothing explains it.

**The bend and the marks** (this floor's end of the thread to 15). Nothing says what lived here. No name, no board, no line from the System.
- **Bars** of the great cage: 0.8 thick, 2.4 apart, 24 high. No others on the floor are that thick.
- **The opening** is a leaf, not a round hole: 5 wide at the sill, **8 at its widest, 5 above the floor, and closes to a point at 13**. A long, low body with narrow head and high, folded back went through it.
- **It leans.** Three bars went east by up to 5, two went west by up to 3. Whatever pushed led with its left shoulder. At their widest the bars stand out 3 blocks from the face, toward the walk.
- **Two bars are bitten**, at 6 and 7 above the floor, with a double row of dents 0.5 apart in an arc 2.2 across.
- **Claw marks** are always four grooves side by side, 0.7 apart (2.1 from first to last), up to 5 long and 0.3 deep, and one short groove (1.5) behind, off-centre to the inside. On the **left** forefoot the third groove, counted from the inside, **stops at half length: a broken claw**. The right foot has all four.
- **Where:** left and right foot on the sill, dragging out; left foot twice on the west wall, 9 above the floor, higher than a beast without wings could reach; three old sets on the back wall under them, smaller (0.4 apart), as from a younger animal.
- **The nest:** straw pressed flat in a ring 10 across, with a sweep 7 long beside it, as from a tail.
- **One trace of violet:** a dry smear a hand wide on the innermost bent bar, with the faintest glow. Drake's blood, for whoever has seen 13 or 15 and comes back.
- **At 15,** the grown animal should show the same leaf-shaped stance, lead with the left, and have the third claw of the left forefoot broken. Scale the marks by 2.5 to 3 for her size there.

## 9. Sound and air
- **Under everything:** a low draught in the vent, chains, and straw. Every 8 to 20 s a far sound from a place at least 25 blocks off and out of view: a bucket rolling, a shake of bars, a sneeze.
- **The pack is heard from where it is.** Claws on iron are played at the beast's own place, one tick for each bar it passes, so the ear can follow it. Volume carries 24 blocks.
- **Shutters:** a chain for 12 ticks, then the clank. Always before a beast comes out.
- **The wheel:** a slow wooden creak, once each eighth of a turn, so also in 11-second steps.
- **No bell** on this floor. The bell belongs to 1 and 19.
- **Particles:** straw dust in the vent's light; breath from beasts; steam at the great cage; flies as single dark specks round the wheel. At most 60 alive.
- **Fog:** thin and brown-grey, from 45 blocks, never full before 95. The great cage must be read from the lift.

## 10. Building notes
**Blocks laid, about 100,000** of the 250,000 allowed.

| Part | About |
|---|---|
| Floor, two thick, and pit | 26,000 |
| Outer wall, two thick, 24 high | 18,000 |
| Vault, two thick, and 16 ribs | 33,000 |
| Outer ring, two storeys | 7,000 |
| Middle and inner rings | 5,000 |
| Great cage, lift bay, Keeper's post | 5,000 |
| Barriers and unseen light | 6,000 |

**From the code.** `SculptHalls` for the round hall and vault (as `grandTheatre`), `Halls.Plan` and its slices, `HallProp` for hall model, shutters, gate and falling loads (as `STRIKE`), `SculptProps.car` for the lift, the dust and circle warnings of `DeepBoss`, `Combat` for parries. New materials needed in `Sculpt`: mud, straw, hide, stitched skin, red heat lamp.

**Room for bodies.** No opening a beast uses is under 3 wide and 4 high, and none the Yoked uses is under 6 wide. All cage corners inside are cut with one slanted block. Nothing solid stands on a walk: levers sit in a post's niche, meat has no body, runner and straw are part of the floor.

**Hard parts**
1. **Path-finding in rings.** Free search round a curved fence is dear and gets stuck. Lay a fixed net of waypoints instead: 32 on the outer walk, 24 on the middle, 12 on the rim, and one at each side and in the middle of each through-cage, gap and ramp. Beasts take the shortest way over the net and only steer freely within 8 blocks of a hunter with clear floor between.
2. **Barriers and sight.** The game counts a barrier as blocking sight. The pack must know hunters through bars, and "looked at" must work through them: test the net and the angle, not a ray. The Hark's cry does use a ray, against posts and walls but not bars.
3. **The Yoked in a curve.** A 7-wide ring at r 25 to 32 gives a straight run of about 31 blocks for a body 2.4 wide. The charge is 18 and starts only when its whole line lies on the walk.
4. **The Hark's hanging.** Not climbing: it slides along fixed lines at y 6 to 7, drawn upside down. Lowering to y 2 is a move of its own.
5. **Claw grooves 0.3 deep.** Lay the sill and the marked walls one block lower or farther back as barrier, and draw their stone with the grooves in it.

**Order.** 1 hall and vault, walk it. 2 cages, bars, bends. 3 lights, with and without shaders. 4 waypoints and the Shorn, group 1. 5 shutters, group 2, the Hark. 6 great cage and the moment. 7 the Yoked, group 4. 8 wheel, levers, pit. 9 sounds, the Keeper's post, things to see.

**To check in the test batch.** A Shorn sent from every waypoint to every other arrives. The Yoked goes down and up both ramps. Two hunters on opposite arcs both meet groups 1 and 2. Going back to the lift and waiting does not stall the floor. The hall runs at 100 frames.

## 11. Choices made
1. **The straight way is barred** until group 3 is down. The hunter sees the pit first and reaches it last.
2. **Hunting Ground is changed:** only beasts nobody looks at are faster, in place of all of them.
3. **Three monsters:** the Shorn (pack), the Hark (blind listener), the Yoked (heavy, wearing its cage). Names are placeholders. 14 in all.
4. **Red heat lamps** are the floor's colour, over cold grey light.
5. **The feeding levers and falling meat** can be used against the beasts.
6. **The east way is darker** and has the Keeper's post; it gives a story, not a reward.
7. **The thread to 15:** a leaf-shaped bend that leans east, and a broken third claw on the left forefoot. Never explained.
8. **The animals were patients too:** shaved, stitched and bandaged, but no open wounds. It can be made milder or harsher.
9. **The meat on the wheel** is wrapped in sackcloth and cannot be told for any animal.

## 12. As built, and where it left the plan
Code: `Floor04` (the hall in blocks, views), `Floor04Ground` (all measures), `Floor04Shapes` (what is carved), `Floor04Beasts`, `Floor04Net` (their ways), `Floor04Fight` (groups, doors, moment, meat), `client/Floor04Art` and `client/Floor04Moves` (motion, air). 73,000 blocks, 11,100 carved boxes.

1. **The Hark hangs by its own leash** from an iron track that runs round the cages, in place of clinging to the bars. The chain gets longer when it lets itself down. It sleeps 3 up, listens 1.7 up and cries from 4.6, so a sword just reaches it.
2. **The Hark comes down for good** after three cries, at half health, by its own drop, or when nobody has been within 20 blocks for 25 s. The plan had it climb again.
3. **Wounding it by a tenth of its health** during the 24 ticks before a cry stops the cry.
4. **The Yoked charges** at any hunter it has a clear, broad line to; it stops at the pit's edge by itself.
5. **Falling meat** takes 15% of whoever stands under it, hunter or beast, so that it means the same at every level (the plan: a blow of 1.2).
6. **Group 5** also wakes 35 s after group 4 is dead, so that nobody waits for it.
7. **A Shorn woken through the bars** is let out by the nearest shutter within 3 s.
8. **With several hunters** the groups still come on the side the first hunter took. The split over both arcs is not built.
9. **Left out:** the rose edge on the screen at the great cage (the fog there turns rose instead), heat haze, flies round the wheel, and the wheel's creak at each eighth of a turn (it creaks every 11 s).
10. **Eyes far down both arcs** at second 9 of the moment are the two Shorn of group 3 themselves.
11. **Hunting Ground** keeps its name in the menu, with this floor's own line. The family's general speed is not laid here; only the faster run of a beast nobody looks at (a fifth faster).

## 13. Mob overhaul (2026-12-25)
Follows `docs/MOB-OVERHAUL.md`. Built and compiled; **not played or tested**. Every number here can be changed in `Floor04Beasts`. No attack numbers were raised.

**The Shorn**
- **Rend** (new): low and jaws open for 14 ticks behind a short red line, then it bites (0.6, Bleed, Slowness II for 16 ticks) and shakes twice, at 20 and 26. The first shake adds Bleed; the second only if another Shorn is within 6 blocks of the hunter. Getting 3.4 blocks away ends it, and a parry stops the bite. Used when the pack is near, and every other time by one alone.
- **Snap** leaves Bleed only when another Shorn is near: one alone bruises, two wound.
- **Movement:** of those after one hunter, half come from the front and half run a bow round to the back. One alone changes sides after each attack. Those waiting their turn stay on their half. After a snap, hamstring or rend it backs off to 5.5 blocks for about a second.

**The Hark**
- **Shriek** (new): a cone 12 long and 42 degrees wide at one hunter, drawn on the floor for 22 ticks. Little damage (0.5), but the hunter's view jumps a few degrees to and fro for 2 seconds. Walls and posts stop it, bars do not. Losing a tenth of its health during the warning stops it, as with the cry.
- **Climb** (new): from the ground it leaps to the nearest chain track (14 ticks of crouching first), runs along it hand over hand for at most 3 seconds, and drops. Two times in three it lands 4.5 blocks away on the side the hunter is not facing, else over their head. About every 11 seconds. It can do this below half health too.
- After a rake it backs off a little.
- It cannot climb out of the pit: there is no track down there. The track is also missing at the lift and before the great cage.

**The Yoked**
- **Toss** (new): bars go down for 22 ticks behind a yellow line, then it hooks one hunter (0.6), holds them on its bars for a second and throws them 7 blocks over its back (0.8 to whoever they hit). A parry, a friend's blow or a stagger prevents it. It may charge them straight after.
- **Wheel and second charge** (new): a charge that hits no wall ends in a turn on its haunches (20 ticks, the new line drawn from tick 12), then a second run after 14 more ticks. It picks a hunter the first run missed, if there is a clear way to one. After two runs it rests as before. Running into iron still catches it for 3 seconds, on either run.

**Shared:** the leap, cry, hook and charge now throw with `Fight.throwBack`. The drop and the stamp use `mark`, which draws its own wider ring. The cry's ring and the wheel's falling meat keep their size, because what is drawn is exactly what hits.

**To look at when playing:** whether the shaking view is unpleasant; whether the hunter sits well on the Yoked's bars; whether a lone Shorn runs round too much.
