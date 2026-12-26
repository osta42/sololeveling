# Gate s3: The Parted Sea
Rank S. Lord: Old Fathom, the Lamp Below. Planned 2026-12-26; built the same day, compiled, never run in a game. **Where section 19 differs from what stands before it, section 19 is how it is.** Drawing: `s3-parted-sea.svg` / `.png`. Scene it keeps: `docs/shots/gates/worlds/6-parted-sea.png`. Name, Lord, idea and ending come from the rulebook. Everything else is Claude's default, for the owner to change (section 18).<br>
**How to read the numbers.** Places are (x, y, z) from the middle: x east, z south, y 0 at hunters' feet on the Lord's ground. 20 ticks are one second. "1.0" of health is an ordinary monster of the gate's level. "Share" is what goes into `power(share)`. **W40** means: on the skin of the west wall of water at z 40, 0.8 blocks inside it, feet on the bed; **E40** the same in the east.

## 1. In one paragraph
The hunters stand on a grey beach at daybreak that never became day. The sea begins at their feet, and it has been cut in two. A stair goes down into the cut. Beside them on the sand stands a brass air pump, its handle going up and down with nobody at it, and from it a hose runs down the stair and out of sight. They follow the hose. At first the water stands knee high to left and right, then as high as a house, then as a tower, and things swim in it, level with their eyes. Now and then the whole sea draws a breath and leans in. Fish the length of a man shoot from one wall to the other. Something like a ship's rope reaches out and takes hold. And in the east wall, always a little ahead, a small warm lamp goes with them. At the bottom, sixty blocks under the waves, the hose ends at an iron weight before a drowned gate. The lamp grows large. A diver twice as high as a house door walks out of the wall with the sea pouring off him. He was sent down to see the last one across, and he is still waiting. The sea leans in on him by thirds. When he falls the pump stops. The sea closes over, takes the hunters up through its whole depth, and they stand on the shore, and it is morning.<br>
**The story, told by things only.** The sea was parted once, for a crossing. Everybody went over but one. All footprints on the road go north. The man with the lamp was to come last and let the sea go. One small print is missing (section 13), so he never did. Nobody says any of this.

## 2. Layout
A road down the sea bed: beach, four terraces, each 13 deeper, then the Lord's ground. 236 blocks from end to end. The sea's surface is at y 64 everywhere.
| Mark | Area | z | y | Dry width | Walls | Purpose |
|---|---|---|---|---|---|---|
| S | The Shore | 118 to 98 | 66 | 92 | none | Entry (0, 66, 102). Pump (-8, 66, 106). Chest (8, 66, 106). Safe |
| - | Five stairs: Ebb, Second, Third, Fourth, Last | 98 to 84; 64 to 51; 29 to 16; -6 to -19; -39 to -52 | from terrace to terrace | 30 | 0 to 12; 25; 38; 51; 64 | 1 down for 1 on, over the full width. The Weir stands across the last at z -50 |
| T1 | The Stakes | 84 to 64 | 52 | 48 | 12 | Old mooring posts, two boats on their sides. The lesson |
| T2 | see arrangements | 51 to 29 | 39 | 48 | 25 | |
| T3 | see arrangements | 16 to -6 | 26 | 48 | 38 | |
| T4 | see arrangements | -19 to -39 | 13 | 48 | 51 | |
| L | The Lamp Floor | -52 to -106 | 0 | round, radius 30, about (0, -78) | 64 | The Lord's ground; `heart()` (0, 0, -78) |
| G | The Drowned Gate | -106 to -112 | 0 | opening 18 | 64 | Pillars at x -13 and 13, 8 thick, 34 high; lintel y 34 to 42; its lamp, 6 across, at y 38 |
| - | Beyond | -112 and on | 0 | 18 | 64 | A drawn road into mist, a far row of small lights. `WALL` in the opening. Nobody ever gets there |
- **Main way** (gold): along the hose, down the middle. 180 blocks from the entry to the heart.
- **From the entry** (eyes at y 67.6, z 102). *Near:* the pump, its hose going over the lip. *The fight:* the terraces like a great stair, one behind the other. *Far, 211 blocks:* the gate's green lamp. The line of sight passes over every lip: the steepest is T1's at 22.3 degrees, the shallowest T3's at 21.1, and the middle of the Lamp Floor lies at 20.6. **Do not move the entry south, or the view is lost.**
- **No edge to fall from.** `fallBelow()` -12 is only a net. What replaces a fall is the skin of the sea (section 3). **Backs to rest against:** boats, the wreck, reef heads, the four mooring stones. Never the sea.
- **Four mooring stones** on the Lamp Floor at (-8, -70), (8, -70), (-8, -90), (8, -90): 2.4 wide, 3 high, a brass ring on each. Outside prismarine, inside `WALL`, so that the lee behind them stays when hunters dig. **The Shot,** an iron weight with a valve wheel, at (0, 0, -66): the hose ends here, and his own begins. `WALL` 3 x 3 x 2 round it.
### The two arrangements
The road winds the other way, the terraces change places, the side way is another place.
| | Arrangement 0, "Down by the stern" | Arrangement 1, "Down by the bow" |
|---|---|---|
| Road swings | east first, then west (`a` = 1) | west first, then east (`a` = -1) |
| T2 | **The Kelp Stand:** 26 kelp stems, 9 to 14 high, all leaning north as in a current that is not there | **The Coral Steps:** 34 corals, 2 to 7 high, orange, rose and green, in three heads one walks between |
| T3 | **The Wreck:** a ship lies down the slope, half in the west wall, her masts over the road | **The Kelp Stand** |
| T4 | **The Coral Steps** | **The Wreck:** the same ship standing on her bow at (24, 13, -29), 46 high, her stern leaning into the east wall |
| Side way | **Through the ship.** In by a sprung plank at (-20, 39, 33), down three broken decks, out at the bow (-20, 13, -23). Hull x -34 to -20, 56 long, 12 high, 10 wide inside. Portholes on the sea | **The Eel Gallery.** A tunnel in the reef: (-26, 39, 35), (-33, 35, 24), (-33, 26, 4), (-30, 18, -12), (-17, 13, -23). 6 wide, 5 high, with a chamber 12 x 12 x 8 at (-38, 26, 4). Windows on the sea |

Both side ways pass T3 by and are empty in a plain gate but for the thing to find. A hunter who takes one comes out behind the group on T4.

## 3. The sea: how it stands, moves and closes
**There is not one block of water in this gate.** The sea is a drawn shape, solid to the eye as in the scene, and its edge is a formula that server and client both know. No block moves during the fight.
### The edge
One class, `GateS3Sea`, plain arithmetic, used by the builder, the server and the art:
- Middle of the road: `M(z) = a * 8 * sin(2 pi (102 - z) / 160)` for z from -58 to 102, else 0. In arrangement 0 that is 7.1 at z 74, 5.2 at 40, 0 at 22, -4.9 at 5, -7.8 at -12, -7.3 at -29, -3.9 at -45, -1.9 at -52.
- Half width at the bed: `H(z)` = 15 on stairs, 24 on terraces (eased over the outer 4 blocks of each), on the Lamp Floor `max(14, sqrt(900 - (z + 78)^2))`, 14 beyond z -105.
- **The cap `C`** of the sea's part there: how far from the middle the water is held back at most. Everything the sea ever does is one change of a cap.
- Lean, for a height h over the bed and T = 64 - bed: `L = 0.1 h - 7 (T / 64) (h / T)^5`. Out as it rises, then curling in over the road at the top. **The skin** stands at `x = M ± (min(H, C) + L)`.
### What is drawn
- Five shapes `sea1` to `sea5`, each a prop at (0, 0, 0), for z 98 to 62, 62 to 26, 26 to -10, -10 to -46, -46 to -118. `reach` 200.
- Each is cut into **slices 9 long** (4, 4, 4, 4, 8), each slice and side into bones 24 high. A bone holds 4 x 12 tiles, 2.25 x 2 x 4.5 deep, so it is drawn from the graphics card as one piece.
- Tiles as in the scene: `SEA`, one in four `SEAL` (lighter, glowing faintly), in patches by smooth noise. Three tones of `SEA`: deeper is darker. Their surface waves in and out by 0.4 at foot height and up to 3 above 20, so what one can touch is where the skin is.
- **Foot:** a line of foam 0.4 high. **Crest:** 24 bones a side, foam tiles and long drops hanging inward, y 62 to 68, rocking by 3 degrees. **Ends of a part** (the slices beside another part) have tiles on their north and south faces too, 16 deep. When one part closes and the next does not, that face is the new end wall.
- **The surface:** `seatop`, tiles 12 x 12 at y 64 from the crests out to x ±150 and north to z -200, plus two flaps 24 wide that slide in under them as the crests move.
- **Moving a slice:** the art moves the bone in x by `min(H, C)` at its middle less its H, and turns it about y so that it follows its neighbours. Slices also sway by 0.15, a slow wave from north to south.
### How a cap is sent
`FloorProp.state` of a part: bits 0 to 5 the cap before, 6 to 11 the cap now, 12 to 19 the time it takes in steps of 5 ticks, bit 20 "slice after slice from the north, 5 ticks apart" (only the ending). `cap = value - 5`, so 0 is shut (-5, the walls overlap) and 36 is wide open. Both sides reckon the cap from `state` and `since` with one smooth step. A new move begins from the cap of that moment, rounded.
### What the skin does (server, every tick)
| Who | What happens |
|---|---|
| A hunter whose middle is within 0.5 of the skin or past it | **Taken by the current:** thrown 5 blocks toward the middle, `stage.hurt` 0.03, a slap of water. Not again for 20 ticks; pushed gently (0.25 a tick) meanwhile |
| The same, while the wall is moving in | The same throw. A wall never crushes: opposite skins are never nearer than 20 while a fight goes on |
| A hunter more than 3 past it (a dash, wings) | Set back at (M(z), bed, z), 0.05 of health |
| Shadows, pets, thrown things | Pushed out, never hurt |
| Our swimmers | Free to pass. While in the wall nothing can hurt them, for 100 ticks at most when a hunter is within 20 |
| Our walkers | Pushed out at 0.4 a tick |
- Places that are dry although behind the skin: the hull and the gallery with 1 block round them, as boxes and a line with a radius: `GateS3Sea.dry(x, y, z)`.
- **The backstop:** `WALL` 2.5 outside the widest skin, bed to 8 up, all along both sides, and along the waterline of the beach left and right of the stair. Only for tests, path finding and lag. It is never changed in the fight. **What hunters build** in the way is swallowed: the drawn sea is solid and the skin keeps everyone off it. So are corals and posts: that is why nothing has to be cleared. **An eye inside the sea** sees no front faces of the tiles, only the sky below the horizon, painted in the sea's own dark teal. It lasts for a tick or two.
### The Breath
While hunters fight on a terrace, its part breathes: every 38 s a deep intake is heard, foam runs along the ground where the wall will come to (40 ticks), then cap 24 to 19 in 60 ticks, held for 120, back in 80. In those 120 ticks the swimmers have a shorter way: Stitchfish cross twice as often. Red gate: every 24 s, to 17.
### Closing for good
Only on the Lamp Floor (section 9), and behind the hunters in the last phase, part by part from the shore: `sea1` to `sea4`, cap to -5 in 200 ticks, each after a warning of 200. Whoever is still there is taken along: 20 ticks before the walls meet they are set down at (0, 0, -58). Also anyone who stands on the shore then.
### The Weir
A purge keeps the last stair shut: a curtain of standing water, 30 wide, 16 high, at z -50, two halves (`weir`, one prop). Its own skin 1.5 thick, any height, both sides. At 16 high it leaves the gate's lamp in sight from the shore. `opened`: the halves draw into the walls in 60 ticks and the light of the Lamp Floor falls up the stair.

## 4. Drawing
[s3-parted-sea.svg](s3-parted-sea.svg): both arrangements from above, the long section, the cut through the Lamp Floor with the sea's three widths, the Lord beside a hunter, the creatures, the key.

## 5. Materials and light
| Part | Blocks |
|---|---|
| Sea bed | `sandstone`, `dripstone_block`, `packed_mud`, `tuff` in patches of noise. **No sand or gravel: they would fall when hunters dig** |
| Wet way, 9 to 13 wide round the hose | `dark_prismarine`, one in four `prismarine_bricks`, as islands and not as a road |
| Stairs | `smooth_sandstone_stairs`, `dark_prismarine_stairs` in the wet way |
| Banks at the walls' feet, up to 4 high, outer 8 blocks | `dripstone_block`, `tuff`, `calcite` |
| Lamp Floor | rings of `dark_prismarine` and `polished_tuff`; every 6 blocks a ring of `waxed_oxidized_cut_copper`. Gate and mooring stones: `prismarine_bricks`, `tuff_bricks`, corners `polished_blackstone_bricks` |
| Ship; reef and gallery | `dark_oak_planks`, ribs `stripped_dark_oak_log`, decks `spruce_planks`, plate `waxed_weathered_copper`; `calcite`, `dripstone_block`, `dead_brain_coral_block` (living coral dies without water: none of it) |
| Beach | `sandstone`, `smooth_sandstone`, `packed_mud`; a cliff of `tuff` and `stone` behind |

**Light.** Accent: **lamp gold `#ffe6a0`**, on the Lord, the lamp in the wall and the thing to find, and nowhere else. The rest is sea green `#60ffe0`: gate lamp, points in the water, caps on every sixth coral (`BIOL`).
- `UNSEEN` lights 4 above the bed every 6 blocks over all dry ground, 12 on the floor at least; two rows 10 up on the Lamp Floor. `light()`: red 0.36 + 0.78 lit, green 0.50 + 0.72 lit, blue 0.53 + 0.62 lit. Fog `#2c5a62`, from 45 to 270. `sight()` 16.
- **Warnings are orange `#ff7a1e`,** strong on sand and on green tile. Where the sea will come: white foam and a line of `#d0f4ec`.
- **Sky, before.** `dome(0x041a20, 0x0a323c, 0x5c8c94, 0x33606c, 0x1a3442)`: below the horizon it is deep water. A pale disc behind cloud at yaw 180, height 16, size 5, `0x60b8d8d4`, glow 14. Two banks of cloud, `0x903a5c66` and `0xB0284650`, drifting apart by 0.03 and -0.02. No stars.
- **Sky, after** (section 12): `dome(0x0a323c, 0x2c6670, 0xf4c89c, 0x9cc0cc, 0x5a8cb0)`, the sun's disc `0xFFFFF0C8`, size 3, rising from -2 to 5 at yaw 160, glow 12 of `0x80FFC880`. Fog `#c8a88c`. The art keeps a field `morning` (0 to 1), set from the state of `sea5`, and mixes sky, fog and light by it.

## 6. Carved models
| Model | Size | Count | Moves | Boxes |
|---|---|---|---|---|
| `hall`: kelp, corals, posts, boats, hose from pump to Shot, ship's rigging, gate's lamp and rings, road beyond. What differs between the arrangements hangs on two bones, `a0` and `a1`; the prop's `state` is the arrangement and the art hides the other | all | 1 | Kelp sways, gate's lamp pulses | 5,600 |
| `sea1` to `sea5` with foot, crest, end faces | section 3 | 5 | yes | 7,000 |
| `seatop` and flaps | 300 x 300 | 1 | slow swell | 640 |
| `deep`: what swims in the walls: one whale 38 long, one 24, six shoals of 7, two rays, 40 drifting glints; dark and 0.4 thick, on the skin as in the scene, each following the edge formula | whole sea | 1 | yes, only above 14 from the bed | 900 |
| `lamp`: the lamp in the wall, with a dark shape behind it that is never clear | 1.4 | 1 | walks along the wall | 60 |
| `weir` 30 x 16; `pump`, brass, two cylinders, beam handle, wheel, 3 x 2 x 3; `shot`, weight, valve wheel, gauge, 2.4 x 2.6; `small`, the thing to find, 0.7 | - | 1 each | halves open once; never stops; wheel; its light | 260, 180, 110, 70 |
| `net`, `spear`, `wave`, `foamline`, `needle` for attacks | sections 7, 9 | 0 to 4 | yes | 700 |
| `veil`: the tube of sea for the ending | 5.2 across, 66 high | 1 a hunter | fish go past | 520 |
| Creatures: Stitchfish 90, Hawser 170, Drift Bell 130, Keelback 190, Figurehead 420, Mantle 340, Old Fathom 900 | sections 7, 9 | 6 to 8 awake | yes | 2,240 |

In view at once: 15 things and at most 8 creatures, 14 of them moving. **About 18,300 boxes** (limit 24,000).

## 7. Creatures
30 in all for one hunter: 12 Stitchfish, 6 Hawsers, 6 Drift Bells, 4 Keelbacks and two elites, the Figurehead and the Mantle. Together 39 ordinary monsters' worth of health. All are `FloorMob`. Those that live in the walls sleep on the skin, half seen, 0.8 inside: that is where one can walk up to them.<br>
**In common.** They pick hunters by `nearest()`. After a blow they give ground. Swimmers move by hand without gravity along the edge formula, and get gravity back whenever a move is broken off. No attack begins in the first 20 ticks after a Breath starts to move. **Called fish are not creatures:** those of All Hands, Draw In and the Lamp Floor are the prop `needle` and a lane with the warning, blow and parry of Stitch. They count nowhere and are gone in the other wall.
### Stitchfish (weak, 0.6; blow 0.9; twelve): "they sew the sea shut"
**Look.** A fish like a sail needle: 1.9 long, black-silver, a bill of 0.9, an eye of green light, and behind it a thread of light that comes from its mouth and never ends. Hitbox 1.0 x 1.0. From 30 blocks: a spark that goes from wall to wall. **Job:** swim and flank. It circles inside the wall, 6 to 14 along from its hunter, and changes walls to come from behind. Every third crossing it misjudges the wall and lands on the road for 50 ticks. **Death.** It goes stiff, stands in the ground like a dropped needle, the thread goes out from end to end. 24 ticks. **Sounds.** A finger on a wet glass, rising.
| Attack | Warning | Reach | Share | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| **Stitch** | Foam boils at one spot of the skin, a thin orange lane goes over the road, a rising whistle, 16 ticks; aim is fixed for the last 6 | Right across, 1.0 wide, at chest height, 0.9 a tick | 0.7 | 80 ticks | Step out of the lane. Parried, it lies on the road for 60 ticks | Yes | - |
| **Thread** | The line it left glows for 80 ticks, 0.9 above ground | its length, once | 0.15, and slowed for 20 ticks | - | Wait, go round, or walk through and break it | No | - |
| **Tack** | Lying on the road it bends like a bow, 14 ticks | hop of 3 | 0.5 | 40 ticks | Step aside | Yes | Bleed |
### Hawser (soldier, 1.0; blow 1.0; six): "it takes hold"
**Look.** An eel grown like a ship's rope: three strands twisted, thick as a barrel, tarred and hung with weed. The head opens in three like an eye splice coming apart, pale inside. 7.5 long, of which 1 to 7 come out of the wall. Hitbox of the head 1.6 x 1.6; blows count on the whole length (`hurt` is passed on from three touchable places along it). **Job:** grab. It keeps to one place of the wall and moves 10 to 16 along it when struck three times. If no hunter is within 10 of a wall for 8 s, it comes out and crawls over the road for 6 s. **Death.** The strands untwist, one after the other, and slide back into the sea. 30 ticks. **Sounds.** A rope under load; a creak before every move.
| Attack | Warning | Reach | Share | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| **Take Hold** | The skin bulges, the head comes out 1 and draws back, two red lines on the ground, 18 ticks | lane 8 x 1.6 from the wall | 0.5; then `Holds.seize` for 26 ticks, to 1.5 before the skin; `toss` 6 along the road, 0.5 | 160 ticks | Sidestep, or parry: it hangs over the road for 70 ticks, a third more hurt. A friend's blow frees the one it holds | Yes | - |
| **Trip Rope** | Its head goes over the road and bites the ground, the rope lies at the ankles, 20 ticks | then it sweeps 9 along the road, up to 10 from the wall | 0.8 | 120 ticks | Parry, or step more than 10 from that wall | Yes | Dent |
### Drift Bell (weak, 0.6; blow 0.8; six): "it rings for the others"
**Look.** A jellyfish like a ship's bell: green copper, 1.6 across, light inside, a clapper of flesh, a skirt of eight thin arms. It hangs in the air at 3 above the ground. Hitbox 1.5 x 2.0. **Job:** cast, and burst at the end. It stays 6 to 10 from the hunter and behind a Keelback if there is one. A stagger stops either. **Death by a blow.** The bell cracks, one clear note, the light runs out on the ground. 24 ticks. **Sounds.** One bell, muffled, `block.bell.use` at 0.5.
| Attack | Warning | Reach | Share | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| **Toll** | It swings three times, wider each time, 24 ticks, orange ring under it | ring 3.0 (`markExactly`) | 0.8 | 150 ticks | Leave the ring. **At the stroke all Stitchfish within 16 cross at once.** After it, it sinks to 0.8 above ground for 50 ticks | No | - |
| **Swell** | Under 40% of health it fills with light and comes down over the nearest hunter, 34 ticks, the ring grows with it | ring 3.6 | 1.2 | dies of it | Kill it first (then nothing happens), or leave. **Its burst also takes 15% from every Keelback and elite in the ring and breaks a guard** | No | Frost |
### Keelback (heavy, 2.5; blow 1.2; four): "the wall that walks"
**Look.** A crab under a piece of a ship: broken planks, a gunport with its lid, a stump of keel along the back. 2.6 wide, 1.9 high, one great claw and one small. Asleep it is a piece of wreck, with one row of breathing bubbles. Hitbox 2.4 x 1.8. **Job:** guard, and throw. It walks sideways, always between the hunter and the nearest Hawser or Drift Bell. **Planks up:** for 80 ticks at most, then not for 120: from ahead (70 degrees to each side) 30% of a blow counts; from the side and above everything; at most 15% of its health is saved. **Death.** The planks slide off, and what was under them is small and pale, and goes into the sand. 36 ticks. **Sounds.** Timber and stones.
| Attack | Warning | Reach | Share | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| **Claw** | The great claw opens and lifts, 16 ticks | 3.4, 110 degrees | 1.0 | 40 ticks | Parry: it tips on its edge for 40 ticks, belly free, a third more hurt | Yes | - |
| **Keel** | Backs up 3, scrapes the sand twice, orange lane, 22 ticks | 14 x 2.8, 0.7 a tick, through everybody | 1.3 | 180 ticks | Leave the lane. It runs on into the sea and is back at the same place after 40 ticks | Yes | Dent |
| **Shot** | The gunport lid lifts, a click, a ring under the hunter, 24 ticks and the flight | to 18, ring 1.8, `Fight.hurl` of `polished_blackstone` 0.7 | 0.9 | 140 ticks | Leave the ring, or parry the shot | Direct hit only | - |
### The Figurehead (elite, 6.0; blow 1.4; one)
**Look.** She stood at the bow. A woman of dark oak, 4.6 high, her paint gone but for one side of the face; hair and dress carved as if in the wind; from the knees down a carved wave, with which she glides. No hands: her arms end in the scroll they were carved into. She carries the bowsprit under one arm, 6 long, like a lance. The bow of the ship has a pale place in her shape. Asleep she kneels and is a piece of the ship. Hitbox 1.5 x 4.4. Bar: `YELLOW`. **Job:** charge, and lead. **Death.** She goes to the bow, or to the sea if there is none, stands as she was carved, and is wood. 60 ticks; she stays, as a prop.
| Attack | Warning | Reach | Share | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| **Bowsprit** | Draws the pole back level, wood groans, 18 ticks | 6.5 x 1.4 | 1.0 | 35 ticks | Sidestep or parry | Yes | Bleed |
| **Figure's Turn** | Turns her whole body half round, 20 ticks | 5, 220 degrees | 0.9 | 50 ticks | Parry, or step in to 1.5 | Yes | - |
| **Under Sail** | Leans forward, a wind comes from behind her, orange lane, 24 ticks | 18 x 2.4, 0.9 a tick | 1.3 | 200 ticks | Leave the lane. At its end the pole sticks in the bed for 60 ticks: **the opening**, a quarter more hurt | Yes, same opening | - |
| **All Hands** | Lifts her face, a ship's horn, 30 ticks | everyone within 20 | - | 400 ticks | Two called fish cross at each hunter, one Keelback runs its Keel. A parry or stagger in the 30 ticks stops it | - | - |
| **Broadside** | From half health. Four gunports in the wreck (in arrangement 1, four holes in the wall) open one after the other, 26 ticks each, an orange lane before each | 4 lanes 2.4 wide right over the terrace, 12 ticks apart | 0.8 | 360 ticks | Stand between lanes: they are 4 apart | No | - |
### The Mantle (elite, 6.5; blow 1.4; one)
**Look.** A ray, 7 across and 0.5 thick, dark above and pale below, with a lattice of green lights in the pale like a town seen from the air. Tail 6 long with a barb. It comes out of one wall, crosses under the open sky and goes into the other, and water falls from its edges. Hitbox 3.0 x 1.2. Bar: `BLUE`. **Job:** fly. In the wall for 80 ticks at most between attacks. **Death.** It lands like a cloth. The town of lights goes out, street by street. 60 ticks.
| Attack | Warning | Reach | Share | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| **Crossing** | Its lights show through the skin where it will come out, an orange lane, 26 ticks | right across, 6 wide, 1.4 up, 0.8 a tick | 1.2 | 90 ticks | Leave the lane. **Lead it into a mast or a reef head higher than 3: it falls and lies for 70 ticks** | No | - |
| **Barb** | Hovers at 3, the tail rises over its back, 18 ticks | 6 x 1.2 | 1.0 | 60 ticks | Parry: the tail sticks in the ground for 45 ticks | Yes | Venom |
| **Nightfall** | Hangs 7 above the hunter, its shade on the ground, the lights go out, 32 ticks | ring 4.4 | 1.5 | 220 ticks | Leave the shade. It lies flat for 60 ticks after: **the opening** | No | - |
| **Undertow** | Beats its wings over the road, water dust runs to the nearer wall, 24 ticks | 14 round | 0, a pull of 0.1 a tick for 50 ticks to that wall | 260 ticks | Walk against it, or stand in the lee of a mast or reef. Hawsers use it | No | - |
### How they work together
1. **Bell and needle:** a Toll makes all Stitchfish cross. Silence the bell, or stand where their lanes do not meet.
2. **Keelback and Hawser:** the Keelback stands before the root of a Hawser that holds somebody. Go round it.
3. **Bell against Keelback:** a swollen bell breaks its planks and hurts it. Bring the bell to it.
4. **The Breath and everything in the walls:** the terrace is 10 narrower for six seconds. Fight in the middle.
5. **Mantle and Hawser:** Undertow brings hunters into reach of Take Hold. At most one Take Hold at a time for one hunter, two for three and four.

## 8. The three clears
### Purge
Each terrace has two groups: the second wakes when at most one of the first is left. So `areas()` is 8, and at most 6 are awake for one hunter. `count()` applies to Stitchfish, Hawsers and Bells; `elites(1)` to the two elites.
| Group | Wakes | Arrangement 0 | Arrangement 1 |
|---|---|---|---|
| 1 (T1) | a hunter past z 82 | 3 Stitchfish: W78, E74, W70 | 4 Stitchfish: W80, E76, W70, E67 |
| 2 (T1) | 1 left of group 1 | 2 Stitchfish E80, E68; Keelback (8, 52, 67) | Keelback (-7, 52, 67); Bell (-9, 54, 74) |
| 3 (T2) | past z 52 | 2 Hawsers W46, E38; 2 Stitchfish E48, W34 | 3 Bells (-14, 41, 44), (-4, 41, 38), (4, 41, 45); Hawser E36 |
| 4 (T2) | 1 left of 3 | 2 Bells (4, 41, 36), (10, 41, 44); Keelback (6, 39, 31) | **Mantle** W42; 2 Stitchfish E48, E32 |
| 5 (T3) | past z 17 | 2 Hawsers E12, E0; 2 Stitchfish E6, E-3 | 3 Hawsers W10, E8, E-2; 2 Stitchfish W0, E13 |
| 6 (T3) | 1 left of 5 | **Figurehead** (-14, 26, -2); Keelback (-2, 26, -4); Bell (2, 28, 4) | Keelback (5, 26, -3); Bell (8, 28, 6) |
| 7 (T4) | past z -18 | 3 Bells (-12, 15, -24), (-4, 15, -30), (-14, 15, -34); 2 Hawsers W-30, E-26 | 2 Stitchfish W-22, W-34; Keelback (4, 13, -30); 2 Hawsers E-21, W-28 |
| 8 (T4) | 1 left of 7 | **Mantle** E-32; Keelback (-7, 13, -37); 3 Stitchfish W-27, E-22, W-36 | **Figurehead** (13, 13, -34); Keelback (8, 13, -37); 2 Stitchfish W-25, E-37; Bell (2, 15, -24) |
- **The lamp in the wall** goes with the hunters from T1 on, in the east wall, 12 ahead of the first of them, 4 above the bed on T1 and 1 lower with each terrace, a third larger each time. It cannot be reached or struck. After each terrace it stops, turns to the hunters for 3 s, and goes on. Server: `lamp.state` is the number of the next stop (1 to 9, every 20 blocks of z), the art walks it there in 80 ticks.
- **Time, one hunter of the level:** T1 1:40, T2 2:20, T3 2:40, T4 3:00, ways and rests 1:40, the Lord 7:00 to 8:00. About 19 minutes. With the time limit (21 minutes, set by the base) that is tight, and meant to be. All eight down: the Weir opens. The Lord rises when a hunter is within 18 of the heart.
### Hunt
The first group of each terrace only (1, 3, 5, 7): 16 creatures in arrangement 0, 18 in arrangement 1. They need not be killed. `ambushes()` is false: he comes his own way.
1. **He is the lamp in the wall** from the start. He leaves the wall on the terrace where most hunters are, 20 ticks after the lamp stops and turns gold-white, 8 to 14 from the nearest, only on terraces, and not while 4 or more creatures are awake.
2. Outside he uses the first phase's attacks (1 to 5). After 60 s, or after losing 11% of his health, he walks back into the wall. 15 s later he is out again, at another place. In the wall he cannot be hurt.
3. At two thirds of his health he goes down to the Lamp Floor for good. The Weir opens. The lamp waits before the gate. Phases 2 and 3 are fought there as in a purge.
### Hold
What is defended: **the Shot** (`anchor` (0, 0, -66) in both arrangements). If it is lost, the hose is cut. No creatures on the way down, the Weir is open, the terraces do not breathe. The base's clock starts at the seal, so **the first wave sleeps in the walls until a hunter is within 30 of the Shot, or 45 s have passed.** Six waves: **1:** 4 Stitchfish (both walls of the Lamp Floor). **2:** 3 Stitchfish, 2 Hawsers (walls, z -60 to -74). **3:** 1 Keelback, 3 Stitchfish, 1 Bell (last stair). **4:** 3 Bells, 2 Hawsers, 1 Keelback (out of the gate's mist). **5:** the Mantle, 3 Stitchfish, 1 Hawser (east wall). **6:** the Figurehead, 2 Keelbacks, 2 Bells (last stair). **7, red only:** the guest, 4 Stitchfish (west wall). Between waves the floor breathes once: cap 25 for 100 ticks. Stitchfish and Hawsers harm the Shot only while on the road within 3 of it: a Stitchfish makes its third-crossing rest there, a Hawser lays itself round it. Then the Lord comes for it. He walks to it when no hunter is within 10.

## 9. The Lord: Old Fathom, the Lamp Below
**Look.** Exactly the figure of the scene, drawn at `scale()` 2.0. To the top of the helmet 9.7, lamp 12.4, spear 14.5. A diver's suit of dark leather, chest and boots of green copper, a copper helmet with a round barred window lit from inside, two small green lights at the sides, coral grown out of the back of the collar like a mane, a net for a cloak. A long rod of coral bends from the crown of the helmet and holds a lamp before the window. In his right hand a harpoon as long as a mast, with a hose slung from its shaft to his left hand and on to the Shot. **There is nobody behind the window: only light, and water up to the middle of the glass.** Body 3.6 x 9.4. From 40 blocks: a lamp, a round head, a spear. Bar: `WHITE`.
**Numbers.** `GateLord.lord(Rank.S, 1.6, 0.24)`: 60 ordinary monsters' health. Slow: a hunter who walks is faster. He makes up for it with his reach and the walls. `turns()` 100, `waking()` 130, `dying()` 120. He cannot be staggered in the wall or in a turn. `lord()` puts him down at (18, 0, -78) and the art draws him 13 farther east until tick 95, so he never stands in `WALL`; for attack 6 the server moves him by hand with `noPhysics`, and gives it back on every way out of it.<br>
**He comes** (130 ticks, purge; in a hold and a hunt from 40 on):
| Tick | Seen | Heard |
|---|---|---|
| 0 to 20 | The lamp in the wall is at E-78 and stops. The gate's lamp dims. It turns to the hunters and grows: he is coming nearer in the water | The pump, slower. Lead boots under water, far, two |
| 60 | The skin bulges 4 out. Every fish on that side turns and leaves | The sea holds its breath |
| 80 | The spear's point comes through, then the lamp, then the round window | One great slap of water |
| 95 to 120 | He steps out to (18, 0, -78) with the sea running off him, two steps | Boots on stone. Dust jumps |
| 125 | He lifts the lamp and looks at each hunter in turn. It is not the one | The bell of the pump, once |
### The phases
| | 1, "On the line" | 2, "The sea leans in" | 3, "The last one across" |
|---|---|---|---|
| Health | 100 to 67% | 67 to 33% | 33 to 0% |
| Cap of the floor | 30 (60 wide) | 23 in 200 ticks (46 wide) | 16 in 200 ticks (32 wide) |
| He | walks, and holds his ground | goes in and out of the walls | has torn off his hose, holds the lamp on the spear's end. Walks at 0.28, never leaves the floor |
| New | attacks 1 to 5 | 6, 7, 8 | 9, 10. Lure and Through the Wall are gone |
| The place | the skin; a called fish every 30 s | nearer walls, three false lamps | behind the hunters the sea falls shut, terrace by terrace, at 33, 27, 20 and 13% |

**Turn to 2** (100 ticks): he drives the spear into the ground, takes the hose in both hands and leans back; the walls come. **Turn to 3:** he looks at the hose, and pulls it out of the Shot. Air screams out of it. He takes the lamp down from its rod. The light in the window drops, the water in it rises to the top. He stands straighter. From the shore comes thunder: the first part has shut.
### Attacks
All warnings are orange on the ground unless said. Rest is the time until he may begin again.
| # | Attack | Phase | Warning | Reach | Share | Answer | Parry | Wound | Opening after it |
|---|---|---|---|---|---|---|---|---|---|
| 1 | **Long Thrust.** The mast of a spear, straight ahead | all | Draws it back past his hip, chain rattles, lane, 22 | 9 x 2 | 1.2 | Sidestep, or parry | Yes | Bleed | Parried: the point is in the stone for 50 ticks. Else 24 |
| 2 | **Round the Mast.** Swings the shaft in a circle | all | Holds it out level, turns his hips, band on the ground, 22 | 2.5 to 8, 240 degrees | 1.0 | Step in to him (under 2.5 it passes over), or parry | Yes | - | 24 |
| 3 | **Lead Boot.** Lifts a boot, waits, lets it fall | all | Boot up, the lamp swings, ring, 28 | ring 4.6 exact | 1.5 | Leave the ring | No | Dent | The boot is stuck: he pulls for **55 ticks** and cannot turn |
| 4 | **Cast and Haul.** Throws the spear on its hose at whoever stands farthest | all | Weighs it over his shoulder, thin lane, 26, fixed for the last 8 | 26 x 1.4 | 0.8, then hauled to 4 before him in 24 ticks, `seize` 16, `toss` 7 along the road, 0.6 | Sidestep or parry. **A friend's blow on him or on the taut hose frees the one on it** | Yes | - | Missed: he hauls it in for **60 ticks**. A blow on the hose now pulls him on one knee: 70 |
| 5 | **The Lure.** The lamp swings slowly. Whoever looks at it goes to it | 1, 2 | All sound goes but a hum; the lamp turns gold-white, 30 | 18 round, sees within 45 degrees of a hunter's look | pull 0.12 a tick for 45 ticks; then **Snap:** the window opens, 4.5, 100 degrees, 1.3 | **Turn your back on it and walk.** Or parry the Snap | Snap only | Unmoored | Window open **50 ticks**: blows from ahead a third more |
| 6 | **Through the Wall.** Walks into the sea. Three lamps in the walls. One is he | 2 | 60 to 90 ticks in the wall. His own lamp has fish fleeing from it and no reflection on the floor. Then bulge and lane, 28 | right across, 5 wide, 0.9 a tick | 1.4 | Leave the lane | No | - | On one knee, **60 ticks** |
| 7 | **Draw In.** Hauls the sea in, hand over hand | 2, 3 | Plants the spear, both hands on the hose (in 3: on the spear), foam line where the walls will stop, 40 | cap 17 in phase 2, 10 in phase 3; 50 ticks in, 60 held, 60 back. Touched by the moving wall: 0.8. Three called fish cross (phase 2) | 0.8 | Go to the middle, near him | No | - | He stands bent for the 60 held: **strike** |
| 8 | **The Cloak.** Tears off his net and throws it over the hunter who has struck him most | 2 | Reaches back, the net opens over his head, ring, 26 | ring 3.4 exact, up to 16 off | 0.4 and rooted for 50 ticks | Leave the ring. In it: **a friend's one blow cuts the net;** alone, three strikes. He walks to the net for a Long Thrust | No | - | Without his net his back takes a quarter more for 200 ticks |
| 9 | **Crush Depth.** Lets the whole weight of the sea come down | 3 | Plants the lamp on the spear before him, every other light goes out, 60; gold ring | everyone **outside** 7 of the lamp | 1.6 | Run **to** the lamp, and to him | No | Unmoored | He holds the sea up for the hunters within. After it, on both knees for **80 ticks**: the greatest opening |
| 10 | **The Last Wave.** Calls it out of the gate | 3 | Turns his back, lifts the spear, a white line stands in the gate and grows, 44 | whole width, 5 high, from z -104 to -54, 0.45 a tick | 1.3, carried 8 south | Stand in the lee of a **mooring stone** (5 behind it, 3 wide), or of him (4 behind) | No | - | He leans against his own wave: **50 ticks** |
- **How often.** No attack twice running. 3, 5, 6, 7, 8, 9, 10 each at most once in 14, 22, 24, 26, 20, 30, 28 s. Quiet at least 30 ticks between two in phase 1, 24 in 2, 20 in 3. **Kick** for those behind him: as the base has it.
- **Never two things with no way out.** 7, 9 and 10 do not begin while a wall is moving or a net lies. While 9 warns no fish cross. If a hunter is more than 12 from the lamp of 9, its warning is 80 ticks. **Better with a party:** 4 (free the one on the hose), 5 (one turned away can strike), 8 (one blow against three). One hunter has an answer to each. **Parries:** 1, 2, 4 and the Snap of 5. **Never out of reach:** in the wall 90 ticks at most (but for the hunt's rests); if a hunter cannot be walked to for 6 s he uses 4 or 6.
### How the place joins the fight
1. **The valve.** The wheel on the Shot can be struck or used. Three times within 4 s shuts his air: in phases 1 and 2, while he plays 5 or 7, that breaks the attack off, the hose jumps, and he fights for breath for **70 ticks** (own act, `CHOKE`). Then it is stiff for 45 s. In a hold, too. In phase 3 the wheel turns freely and does nothing.
2. **The walls** are his doors, and theirs to fear. In phase 3 the floor is 32 wide. **The mooring stones** give lee from the wave, stop Long Thrust and the lane of Cast, and nothing else.
3. **The road behind.** At 33% `sea1` shuts, at 27% `sea2`, 20% `sea3`, 13% `sea4`. The last makes a wall of water where the stair was. Each time a gust from the south, foam over the floor, and 20 ticks in which he, too, turns his head.
4. **The deep watches.** From phase 2 the whale comes down to the height of the Lamp Floor and stands in the west wall. In phase 3 every fish in the sea is there, all facing him, and none of them moves.

## 10. Twists and the red gate
- **Darkness.** The green of the walls, the foam foot and his lamp still show: `BIOL`, `SEAL` and `FOAM` shine of themselves. The lamp in the wall is the best guide.
- **Double elites.** A second Figurehead and a second Mantle. Each takes the place of two Stitchfish of its group and wakes when the first is at half health.
- **No natural healing.** Nothing changes. The skin's 3% now matters. **Time limit.** From half the time on, the terraces breathe to 17 instead of 19.
- **Burst on death.** Stitchfish that die on the road burst there: kill them as they lie near a Keelback. Creatures in the wall burst harmlessly.
- **Red gate.** The sea has the red tide: `SEAL` tiles and all green points turn rust red `#e0603c` (the art hides one set of bones and shows the other), sky and fog redder by a tenth. The Breath comes every 24 s and to 17. Rank S has three phases already, so in place of a fourth **he begins with Through the Wall and has it, the false lamps and the Cloak from phase 1.** Caps 27, 20, 14 instead of 30, 23, 16; Draw In still ends at 10. Spoils are the base's.
- **The guest: Coralssus** (`cataclysm:coralssus`), as wide as a boat and of the same sea. In arrangement 0 he waits in the ship's hold at (-27, 26, 4), in arrangement 1 in the gallery's chamber (-38, 26, 4). Put down when group 4 is down or a hunter enters the side way (hunt: when he is first seen on T3; hold: wave 7). He need not be killed. **If the mod is missing,** a second Figurehead stands there. To check first: his size against 10 wide and 7 high, and whether he breaks planks.

## 11. Acts and bones, for the art
Acts from `FIRST` = 10: thrust 10, round 11, boot 12, cast 13, haul 14, hold 15, lure 16, snap 17, into the wall 18, in the wall 19, through 20, draw 21, cloak 22, crush 23, wave 24, choke 25. Bones: `body`, `chest`, `helm`, `window`, `rod1` to `rod4`, `lamp`, `armL`, `foreL`, `armR`, `foreR`, `legL`, `shinL`, `legR`, `shinR`, `spear`, `net` in 4, `mane`, `hose0` to `hose19`, `air`.
- He walks as under water on land: heavy, a pause with every foot down, the lamp a quarter of a second behind him. The hose is drawn by his art from the Shot (known place) in a hanging curve to his left hand; hidden in phase 3. In the wall all bones but `lamp` are hidden; the lamp lies on the skin.

## 12. The ending, second by second
`endingTicks()` 420. It starts with his last blow. Nothing can hurt anyone. The sound of the pump has gone through the whole gate, one stroke every 3 s (section 15). It is the first thing that ends.
| Second | Seen | Heard |
|---|---|---|
| 0.0 | He stands still. The spear falls, slowly, and lies. At 1.0 he goes down on one knee, then sits, like someone tired | **The pump stops.** For the first time it is quite silent |
| 2.5 | He sets the lamp on the ground before him and puts a hand round it | A small click of brass |
| 3.5 | He looks at the hunters, and then past them, up the road. **If the thing was found** (section 13), a second, very small gold light stands beside his. He looks at that | - |
| 4.5 | He turns the lamp down. The window goes dark. The suit sinks into itself; clear water runs out of it. There was nobody in it | Water, a little |
| 5.5 | The gate's lamp goes out. The crests of the sea begin to lean | A sigh, over the whole sky |
| 6.0 | Beyond the gate the walls meet: white, far away, coming | Thunder that does not stop |
| 7.0 | A `veil` stands round every hunter: a tube of clear water from the bed to the surface. `sea5` shuts from the north; any part of the road still open shuts too | Everything goes soft, as with the head under water |
| 7.5 to 11.0 | They are lifted, 0.95 a tick, up through the whole depth. The tiles go from black-green to pale. Shoals go round them. The whale goes by, close, and up with them for a while. **One gold lamp rises beside them, or two** | A heart, slow. The whale, once |
| 11.0 | White foam; then they stand on the beach, at (-3 to 3, 66, 112), looking north. The sea is whole. The last seam of foam runs toward them down the middle | A breath drawn: their own. Wind. Gulls |
| 13.0 to 16.0 | The seam arrives as one long wave, comes up the sand to three blocks before their feet, and goes back. At 14.0 the first edge of the sun: fog, sky and light turn to morning in 4 s | One wave |
| 17.0 | Far out, the lamp, or two lamps side by side, going north over the water, smaller | - |
| 19.0 | The pump's handle comes down once more, half way, and rests | One stroke |
| 21.0 | The chest rises at (8, 66, 106) | The base's |

**How it is made.** Tick 140: every hunter off the shore is set to the free column nearest to them (within 3; if a roof was built over them, to (0, 0, -60) and spread by 3), dismounted, and gets a `veil` there. From 150 to 219 `setDeltaMovement(0, 0.95, 0)`, `hurtMarked`, no fall. At 220 or y 62, whichever is first, `teleportTo` the beach, yaw 180. Whoever is on the shore stays there and sees it from there. At 222 a line of `WALL` closes the waterline from x -46 to 46, y 66 to 71 (558 blocks), so nobody walks off the beach on to the drawn sea. `seatop` gets a fifth bone for the seam and the wave.

## 13. The thing to find
In the side way, in the farthest corner from the light, lies **a second helmet, small enough for a child,** its window still faintly gold. Arrangement 0: in the ship's stern cabin, (-31, 37, 29), behind a fallen locker. Arrangement 1: in a niche of the gallery's chamber, (-43, 26, 8). It hums when a hunter is within 6. Used or struck, `stage.find(hunter)`: its light comes out, goes once round the finder, through the nearest wall, and into the sea. From then on **two lamps** go along in the wall, a large and a small one, and the ending has two. In phase 3 he once stops, for 40 ticks, and looks at the small light: an opening nobody was promised. Nothing on the way points to it but this: the footprints. Every pair goes down the road, and one very small pair turns off to the side way.

## 14. The gate stone
`stone()`: `DARK_PRISMARINE`, `PRISMARINE_BRICKS`, `WAXED_OXIDIZED_COPPER`. Colour of the gate `0x3CC0B8`. `leak()`: `ParticleTypes.FALLING_WATER`: it drips out of the ring in any weather. 16 high, as rank S.

## 15. Sound and air
- **The pump,** the gate's heartbeat: every 60 ticks, for everyone, `block.piston.extend` at 0.5 and 8 ticks later `block.fire.extinguish` at 0.4, soft. Louder near the pump and near his hose. In phase 2 every 45, in phase 3 every 30, uneven, though nothing is connected to it any more. Then section 12.
- **The walls:** `ambient.underwater.loop` at 0.7 and `weather.rain` at 0.5, louder within 8 of a skin. **The Breath:** `entity.breeze.inhale` at 0.5 for all; going back, `entity.breeze.idle_air` at 0.5. **The deep:** every 40 to 70 s far off: `entity.elder_guardian.ambient` at 0.5 or `ambient.underwater.loop.additions.rare`.
- **Skin:** `entity.player.splash.high_speed`. **Stitchfish:** `block.amethyst_block.resonate` at 1.8, `item.trident.throw` at 1.8. **Hawser:** `block.wood.step` at 0.5 four times, `entity.fishing_bobber.retrieve` at 0.5. **Keelback:** `block.barrel.open` at 0.5, `block.stone.break`. **Figurehead:** `entity.boat.paddle_land` at 0.5, horn `item.goat_horn.sound.2` at 0.6. **Mantle:** `entity.phantom.flap` at 0.5. **Fathom:** boots `block.anvil.land` at 0.5 and low; chain `block.chain.step`; Lure `block.beacon.ambient` at 1.6; Draw In `block.grindstone.use` at 0.5; Crush Depth `entity.warden.sonic_charge` at 0.6; the wave `entity.generic.splash` at 0.5. He never speaks. No music until he steps out of the wall, and none in the ending.
- **Particles,** at most 80: `FALLING_WATER` from the crests, `CLOUD` at the feet of the walls, `SPLASH` where something goes through. Footprints are flat boxes in `hall`.

## 16. Budget and building notes
**Blocks,** about: terraces, 4 thick, 19,000; stairs 13,000; Lamp Floor, gate, stones and banks 23,000; beach and cliff 14,000; ship 6,000; reef and gallery 5,000; backstops and unseen lights 6,000. **In all 86,000** of 250,000. The sea costs none.
Room: x -60 to 60, y -8 to 90, z -118 to 118. `lordReach()` 18, `enemies()` 30, `areas()` 8. Reach: `sea*`, `seatop`, `deep`, `lamp` 200; `weir`, `veil`, `wave` 70. Creatures of the walls: `reach` as their length.
**In `tick`:** caps, skins, the Breath, the lamp's stops, valve, closing terraces. All of it arithmetic for at most 4 hunters and 8 creatures.
**Files.** `GateS3` (place, clears, ending), `GateS3Sea` (edge, caps, skin), `GateS3Shapes`, `GateS3Deep` (the six creatures), `GateS3Fathom`, `client/GateS3Art`, `assets/gates3/`. Words: `gates3.name`, `gates3.lord`, `entity.solo_leveling.gs3_stitchfish`, `_hawser`, `_bell`, `_keelback`, `_figurehead`, `_mantle`, `_fathom`.
**Reuse.** Tile walls, whale, coral, ship, gate and the whole of Fathom from `tools/GateConcept.java` (`partedSea`, `whale`, `ship`, `fathom`), as boxes; its materials as new `Sculpt.mat` constants inside `GateS3Shapes`. The haul from `HeadSurgeon.HAUL`. A lane as in `JobCharge`.
**Hard parts,** in the order to build: 1. `GateS3Sea` and `sea5` alone, one prop, caps 30, 23, 16, shut: do not go on until it moves without a gap. 2. The bed and all five parts; walk it. 3. Skin. 4. Weir, `seatop`, view from the entry. 5. `hall`, ship, gallery. 6. Stitchfish, Hawser, then the rest. 7. Fathom, phase by phase. 8. The ending. 9. `deep`, lamp, sound.
**If time is short,** leave out in this order: Broadside, Undertow, the rays in `deep`, the rust-red set. Never the ending, the pump or the lamp in the wall.
**Views for the test:** entry; down the Ebb Stair; T2 to T4 in both; inside ship and gallery; the Weir shut and open; Lamp Floor from (0, 1.6, -56) at each cap; the same place as the scene; every creature in every attack; ending at seconds 3, 7, 9, 12, 15, 18; seat of the small helmet.<br>
**From the base nothing has to be changed.** To know:
1. Shapes have no clear drawing (`entitySolid`), so the sea is opaque, as in the scene. A clear kind of shape in the base would allow light through the crests; it is a wish, not a need. `fog()`, `sky()` and `light()` are given nothing of the fight. The art must keep its own field, set where it poses `sea5`.
2. A part of the sea is lit by one light, that of its own place (0, 1.2, 0): put an `UNSEEN` there; the darkening with depth is in the tiles. The hold's clock starts at the seal, 170 blocks from the Shot: hence the sleeping first wave.
3. The base always sets the chest facing west, and revives the fallen 1.5 west of it: hence the chest stands east of the hunters. Exit and return are at `entry()`, which here is the shore, so both are right after the sea has closed. The panel will count 8 parts in a purge. The base puts whoever leaves the room at the entry: in phase 3 the road from there is shut, hence the set-down at (0, 0, -58).

## 17. To check
- [ ] No gap shows between slices at any cap, nor between two parts when one is shut; no two faces in one plane. The skin is where the water looks to be, at foot height, within half a block, at rest and moving, also with 150 ms of lag.
- [ ] A dash, leap, wings, a grapple or a blink into the sea brings the hunter back out within a second, and never into a block. Nobody is caught between walls, in the hull, in the gallery or behind the Weir; the drawn sea does not reach into hull or gallery.
- [ ] Hunters who build a tower, a roof or a wall cannot stand in the sea's way, nor stop the ending. Every creature in a wall can be struck by a sword within 5 s, and has gravity again after each broken move.
- [ ] One hunter can answer each of the ten attacks; Crush Depth with the lamp 12 away; the wave from every place of a floor 32 wide. The valve breaks the Lure and Draw In, and only those. A Lord who dies in the wall, in a turn or while holding somebody lets everything go.
- [ ] A hunter who logs off, or dies, in the last phase or in the veil comes back on the beach. A third-person camera at a wall (it stops at the backstop, 2.5 behind the skin) does not look into nothing. Whether a pack creature, a pet or a summoned shadow left in the sea comes out.
- [ ] Frames: from the entry and in phase 3, without and with shaders, 100 a second. The parts have about 150 moving bones: if that is too many, make slices 18 long. Coralssus in hold and chamber: size, doors, blocks, own bar. The time for one hunter against the 21 minutes of the time limit.

## 18. Choices made
1. **The road goes down.** The scene shows only the bottom. Starting on the beach makes the walls grow with every step, gives a view of the whole gate at once, and lets the ending bring hunters back to where they began.
2. **No water blocks; no block moves.** The sea is a formula and a shape. **The skin throws hunters out** for 3% and never crushes or drowns. It could hurt more.
3. **The sea is 64 deep,** not 86 as in the scene, and the gate 42 high instead of 56, so that beach and road fit into the room.
4. **He is not evil.** He holds the sea open for the last one, and is a danger to anyone who is not that one. In Crush Depth his lamp is the safe place. **The suit is empty.** The other way: a face.
5. **The pump on the shore** is the heartbeat of the gate, and its silence the start of the ending. **The child's helmet** and the second lamp. Kinder than the rest of the gate; it can be left out without changing the fight.
6. **Eight groups on four terraces,** the second waking as the first falls. **The road shuts behind the hunters** in the last phase. Nobody can run back to the shore.
7. **Two elites of very different kinds:** wood and duty, water and flight. Names of all creatures are placeholders. **In a red gate** he gets the second phase's tricks at once, since a fourth phase is not allowed. **No music in the ending.**

## 19. As built (2026-12-26)
Files: `GateS3` (gate, groups, waves, ending), `GateS3Sea` (the edge), `GateS3Place` (blocks), `GateS3Shapes`, `GateS3Bodies` (models), `GateS3Run` (caps, skin, Breath, lamp, valve, lanes), `GateS3Deep` (six creatures), `GateS3Fathom`, `client/GateS3Art`, `assets/gates3`. Compiled only: nobody has seen it move.
**Counted by calculation:** 27 shapes, about 13,500 boxes (limit 24,000). The number of blocks was not counted; estimated 95,000 of 250,000.
### Real blocks (the owner's rule of 2026-12-26)
Bed, stairs, banks, beach, cliff, Lamp Floor, mooring stones, drowned gate, reef, gallery and **both** ships are blocks. The ship that stands on her bow, the stems of the larger corals and the mooring posts were to be carved and are blocks now. Corals are dead coral with orange and pink terracotta and copper, for living coral dies without water; small dead corals grow on the bed. Carved on top: coral arms, kelp (it sways), masts and sails, two small boats, hose, footprints, rings and lamps, and the sea itself, because it moves.
### Different from the plan
1. **The sea** is cut into 48 slices 4.5 long, one bone a side and slice, whole height. So there are 96 moving bones, not 150. The parts' props stand at their own terraces, `seatop`, `deep` and `lamp` at (0, 13, -28): things are drawn only within 200 blocks of their place.
2. **The sea goes round the ship and the reef** on the west side for z 44 to -34, in place of dry boxes behind the skin. Nothing comes out of the wall there. Fish that cross to that side land on the road; places of section 8 that lay there are in the east wall. In arrangement 1 the same holds for the standing ship, z -38 to -22 in the east.
3. **Hawser:** only its head can be struck, not its whole length. **Keelback:** its run ends at the sea's edge; it does not go in and come back. **Mantle:** the Barb is two acts, coming near and the blow.
4. **Broadside** in arrangement 1 comes from the standing ship on T4, from the wall elsewhere.
5. **Hold:** the guest of a red gate stands in the side way from the start; it does not come with wave 7. The first wave's wait is the base's. A Hawser does not lay itself round the Shot; a Stitchfish does leap to it when nobody is within 10.
6. **Double elites:** the second ones are added; no Stitchfish are left out for them.
7. **Small helmet** at (-31, 39, 31) and (-36, 26, 7), guest at (-27, 26, 4) and (-33, 26, 4), because of how ship and gallery came out.
8. **Lamp:** the server sends from, to, wall, look and time, not a stop's number. The light of the place follows `stage.mood`: 0 day, 1 Crush Depth, 2 dusk, 3 under water, 4 morning.
9. **The whale of the ending** is seen as a dark flank and one eye on the inside of the `veil`, for the tube is not clear.
### To see first in a game
The seams between slices and parts at every cap; whether the skin is where the water looks to be; the ending's lift; his walk in and out of the wall; Coralssus in the hold and the chamber. Section 17 still stands as a whole.
Looked up in its jar: Coralssus breaks only blocks of its own tag, which is iron bars alone; this gate has none. No bar of its own was found.
