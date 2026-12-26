# Floor 5: The Mortuary

Undead, elite floor, level 122. 100 x 100 x 60 blocks. Elite: the Mortician. Planned and built 2026-12-24; not yet seen in the game. Section 12 says how the building differs from this plan. Everything here is Claude's default, for the owner to change (section 11).

Drawing: `05-mortuary.png` (from `05-mortuary.svg`).

**How places are written.** The middle of the round floor is x 0, z 0; x grows east, z grows south. Height 0 is where feet stand on the bottom floor. Hours are those of a clock lying on the floor: 12 is north, 6 is south under the lift. Each hour is 30 degrees of wall.

## 1. In one paragraph
The lift stops part of the way down a round white tower. The gate opens on a balcony, and the far wall is nothing but drawers, from the floor far below to the dome far above, each with a brass handle and a brass tag. At the top, straight ahead, one drawer is larger than the rest and lit with gold: number 00001, never used. At the bottom, small and alone, a square figure with a chest of drawers on its back works at a slab and does not look up. The hunter walks down round the wall, past drawers that are not all shut. The dead there carry their own trays as shields, or cling to the handles overhead. When the last of them falls, the figure turns round. It fights with a drawer hook, pulls long drawers out across the floor, and hangs a numbered tag on the hunter. At half its health it sets its load down, stands up twice as thin and far taller than it looked, and every drawer in the tower opens. When it is beaten it lies down in a drawer, and the drawer shuts itself.

## 2. Layout

| Area | Size | Height | Purpose |
|---|---|---|---|
| Landing | 14 wide, 10 deep, at 6 o'clock | 24 | Arrival. Balcony with a low rail; the whole tower is seen from here |
| Main walk | 5 wide, about 210 long, against the wall (35 to 40 from the middle) | 24 down to 0 | The main way. Leaves the landing westward: 9, 12, 3 o'clock, foot just before 5 |
| Washing floor | round, 80 across | 0 | The elite fight. Drain ring 48 across, slab at z -7, down-hatch at z -20 |
| Ramp | the walk's last 80 degrees, 2:20 to 5 o'clock, solid beneath | 6 to 0 | Part of the fight: raised ground, but not safe |
| Porters' passage | 3 wide, 3 high, about 126 long, inside the wall on the east | 24 down to 0 | Second way: behind the drawers, from the landing's east side to a door at 12 o'clock |
| Upper walk | 5 wide, about 110 long, east side | 24 up to 46 | A visit, not a way on: it ends at Drawer 00001 |
| Drawer 00001 | niche 5 wide, 4 high, 3 deep, balcony 12 x 5 | 46 | What the floor is about; where the moment begins |
| Lower gate | 7 wide at 6 o'clock, under the landing | 0 | Shut until the win; then the car waits here |
| Dome | ribs from 52, highest point 60 | 52 to 60 | Closes the view upward; the chute in its middle is where the dead come down from the wards |

**Slopes.** The main walk falls 1 in 9, the passage 1 in 5, the upper walk 1 in 5. All are half blocks, so nobody jumps. The landing is level for its whole width.

**From the lift door, three depths.** Near: the balcony rail, a rolling ladder, and one open drawer at arm's length with a sheet hanging out. Middle: the well, three covered litters on chains, the corpse lamp, the Mortician at the slab. Far: the north wall, 80 blocks off, with 26 rows of drawers and Drawer 00001 high up and straight ahead, lit gold on a cold wall.

**The wall.** 72 columns of drawers, 5 degrees each, 26 rows, 2 blocks a row. Doors, landing and walks take some: about 1,700 are left. Most are shut. About one in twenty stands open a hand's width and is dark inside. Six are wide open and empty with the tag turned to its back: that body has been sent down (to 8, 11 or 14).

**Places to rest one's back.** The landing; two alcoves in the main walk at 9 and 12 o'clock (3 deep, a porter's bench and a lamp); the passage. In the fight: a long drawer that has run out stands for 5 seconds and is waist-high cover.

**Leaving.** The way back up would be 210 blocks. So the car goes down one stage on the win: chains run, it lands behind the lower gate, the gate opens. The car waits there its usual 10 minutes.

**Falling into the well.**
- Before the Mortician wakes: 15% of full health, and the hunter is set back on the walk at the nearest edge. Jumping is therefore no shortcut.
- During the fight: 15% of full health, and the hunter stays on the washing floor.
- Falling never takes the last half heart.

**No safe place to snipe from.** Four rules together:
1. The Mortician cannot be hurt while still at work at the slab. The fight begins only when somebody stands on the washing floor and the garrison is down.
2. When it wakes, a gate of three drawers slides across the walk at height 6. Anyone higher up has 5 seconds; then the drawers behind them push them over the rail (the usual fall). The passage stays open downward for a hunter who arrives late; its door at the foot lets people out, not in.
3. A blow or shot from a hunter standing more than 3 blocks above the Mortician's feet does a quarter of its damage. In phase one it is seen: the Mortician turns the cabinet to it, with a clang and sparks. In phase two a drawer front shoots out and takes it.
4. On the ramp, standing in one spot for 4 seconds makes the drawers at that spot shove (section 6).

## 3. Drawing
`05-mortuary.svg`: plan of heights 0 to 24, section, small plan of heights 24 to 60, outlines, the clock, the tag, key. The passage is dashed grey, as is the upper walk.

## 4. Materials and light
The floor is **pale**, unlike the floors round it: white tile, pewter, cold light. That is how one picture tells it apart, and it keeps the ground readable with shaders.

| Where | Blocks |
|---|---|
| Washing floor | `polished_diorite` and `calcite` in rings, joints of `deepslate_tiles` every 8 blocks; darker outside the drain ring (`polished_tuff`) |
| Drain ring | 2 wide, 1 deep: water under `waxed_weathered_copper_grate`, flush, walked over |
| Slab | `smooth_quartz_slab` on `polished_tuff`, brass edge (carved) |
| Down-hatch | round lid 6 across, `waxed_exposed_cut_copper`, rim of `waxed_cut_copper`; shut and solid |
| Wall behind the drawers | `polished_deepslate`, with ledges of `tuff_bricks` every 6 blocks up |
| Walk | `tuff_brick_slab` and `tuff_bricks`, underside `polished_blackstone_bricks` on corbels every 15 degrees |
| Runner on the walk | 3 wide, `red_nether_brick_slab`, worn away in patches |
| Rail | `polished_blackstone_wall` posts every 6 blocks, copper bar between (carved) |
| Landing | `polished_andesite`, border of `waxed_cut_copper` |
| Passage | `deepslate_bricks`, `dark_oak_planks` floor, backs of drawers in `spruce_planks` |
| Dome | `deepslate_tiles` between 12 ribs of `waxed_oxidized_cut_copper`; the chute `blackstone`, black |
| Drawer 00001 | `gold_block` frame, `red_wool` lining, `smooth_quartz` back |

**The floor's own materials:** white tile, pewter, waxed linen. **Accent light:** corpse-lamp turquoise, `#58d8c8`.

**Light sources**
- The corpse lamp, height 44: a brass ring 18 across with 12 glass globes. Its light is `light` blocks at 15, in the air at height 40 and again hidden at 14, so that it reaches the floor.
- `soul_lantern` on brackets: every 30 degrees along the walk, two at each alcove, four round the slab.
- `sea_lantern` under the grate at each hour of the drain ring: a ring of light that marks the inner fighting floor in any shader.
- Two gilded lamps with `ochre_froglight` at Drawer 00001: the only warm light in the tower.
- `light` blocks at 9 every 8 blocks over the outer floor. Aim: no place on the washing floor under light level 8.

**Warnings have one colour.** Whatever the drawers will do is lit orange (`#ff9238`) on the floor and at the edges of the drawer front. Turquoise never means danger.

## 5. Carved models

| Model | Size | Count | Moves |
|---|---|---|---|
| Drawer wall, baked as one (frame, front, handle, card, tag) | 80 across, 52 high | 1 | No |
| Drawer block: 6 drawers of one hour, one row | 21 wide, 2 high, runs out 2.5 | 48 (12 hours, 4 rows: heights 4, 12, 20, 30) | Yes, at most 8 at once |
| Long drawer: tray on five telescoping rails | 3 wide, 1.2 high, runs out 24 | 4 kept, reused | Yes |
| Walk gate: three drawers over each other | 5 wide, 3 high | 1 | Once |
| Corpse lamp | 18 across, 3 high | 1 | Sways slightly |
| Litter on chains, a covered body on it | 7 x 3, chains to the dome | 3 | Turn slowly |
| Rolling ladder on a brass rail | 2 wide, 14 high | 3 | One rolls by itself, group 1 |
| Drawer 00001, open bed inside, folded sheet, tag | 5 x 4 x 3 | 1 | Opens in the moment |
| Slab with drain, tray of tags, punch and mallet | 6 x 3 x 1.2 | 1 | No |
| Scales, buckets, folded linen, card boxes on the walk | up to 1.5 | 8 | No |
| Dome ribs' ends, winch and chute mouth | 12 across | 1 | Winch turns on the win |
| Lift car and gates | as built | 1 | As built |
| The cabinet, set down (phase two) | 3.4 x 3.4 x 1.6 | 1 | Drawers rattle, breaks |

In view at once: about 45, of which at most 16 move.

### The brass toe tag (the thread for floors 8, 11 and 14)
**Shape.** Brass (`BRASS`, rim `GOLD`), upright, the two top corners cut off, a round hole, a loop of waxed linen string. True size on a body: 0.3 wide, 0.47 high, 0.04 thick. On drawers it hangs from the handle at the same size. Where a floor wants it read from afar, draw it at three times that, no more.

**Number.** Five stamped digits, always five: `08164`, not `8164`. One count for the whole hospital, in the order people died. A number belongs to a person and is never used again. The drawer has no number; the tag tells who lies in it.

**Mark.** One small punched mark below the number says where the body was sent. It needs no words.

| Floor | Numbers | Mark | Why |
|---|---|---|---|
| 14 | 00003 to 19999 | a flame | The oldest. When the drawers were full they were burned |
| 8 | 20000 to 31999 | a sprout | Then somebody found a use for them |
| 11 | 32000 to 39999 | a six-armed star | Then they were kept whole, in case |
| 5 | 40000 to 48112 | a plain line | Still in their drawers, waiting to be sent |

**Rules for the other floors.** Take numbers only from your own row, any you like, never the same one twice on a floor. Never use the three below:
- **00001** is the king's. His drawer was made first and is still empty. The others died so that it stays so.
- **00002** is the Mortician's own. The first to die for him, and still at work.
- **48113** and up are the hunters'. The Mortician hands them out in this fight.

On floor 5 a tag turned to its back means the body has gone down. The lines of numbers get higher toward the bottom of the tower.

## 6. Monsters
Ordinary monster of level 122, by today's code: about 1,030 health and a blow of 27 (from 20 health and 5 damage). Damage below is before armour. "Yes" under parry means a weapon or limb strikes.

The garrison is 8: three Traybearers, three Drawn, two Vigils. No more than 4 are awake at once for one hunter on the main way.

### Traybearer (soldier, health 1.0, 3 of them)
**Look.** 2.3 blocks tall. A body in waxed linen, tied at ankles, waist and brow, walking behind its own steel tray, which it holds upright like a door: 1.2 wide, 2.1 high. From 30 blocks: a bright steel rectangle with two feet. Tag on the tray's handle.

**Behaviour.** Keeps the tray toward the nearest hunter and comes on slowly. Blows on the tray from in front do a fifth. It asks the hunter to go round it, to parry the shove, or to stagger it: a stagger or a parry drops the tray for 3 seconds. A second hunter behind it hits in full.

| Attack | Warning | Reach | Damage | Cooldown | Answer | Parry |
|---|---|---|---|---|---|---|
| Shove | leans back, tray scrapes the floor, 16 ticks | 3, front | 1.0 (27), knocks back 3 | 60 | parry, or step aside | Yes |
| Tray fall | lifts the tray overhead, linen creaks, shadow on the floor, 22 ticks | 4 long, 1.5 wide | 1.6 (43) | 140 | step aside; the tray then lies flat 2 s and it is open | No |

On the walk the shove never throws anyone over the rail: knock-back is turned along the walk.

**Sounds.** Dragging steel, a dull gong when the tray is struck. **Death.** The strings part, the linen sinks empty, the tray falls flat and rings.

### Drawn (ambusher, health 0.5, 3 of them)
**Look.** A long pale body, 2.6 from hands to heels, seen on all fours: arms longer than its legs, hands closed round drawer handles, head hanging back so that the face is upside down. Linen only round the eyes. From 30 blocks: a pale letter X on the drawers.

**Behaviour.** Waits on the wall 5 to 8 blocks above the walk, inside an open drawer with only the hands showing. Climbs the wall sideways, faster than a hunter walks. Drops, strikes, and goes back up after two blows. It asks the hunter to look up and to hit it in the short time it is down. An arrow or thrown blow on the wall knocks it off and leaves it lying 2 seconds.

| Attack | Warning | Reach | Damage | Cooldown | Answer | Parry |
|---|---|---|---|---|---|---|
| Drop | drawer rattles, dust falls, circle on the floor, 20 ticks | 1.6 round | 1.0 (27) | 120 | leave the circle | No |
| Rake | arms go wide, a dry breath in, 12 ticks | 2.8, front | 0.7 (19), twice, 8 ticks apart | 50 | parry the first; the second is then lost | Yes |

**Sounds.** Handles clinking in a row, which tells where it is. **Death.** Folds up like a dry spider; the tag rolls off along the floor.

### Vigil (support, health 0.8, 2 of them)
**Look.** 3.2 tall and very narrow, a mourner in a grey veil to the ground, no face, no arms seen, holding over its head a bowl on a pole with one turquoise flame. From 30 blocks: a candle taller than a man.

**Behaviour.** Keeps 10 to 14 blocks off, behind the others. While its flame burns, a garrison monster that falls within 14 blocks gets up again after 6 seconds with 40% health, once each. A turquoise thread runs from the flame to the body, so that the reason is seen. If the Vigil dies first, they stay down. It asks the hunter to choose whom to kill first.

| Attack | Warning | Reach | Damage | Cooldown | Answer | Parry |
|---|---|---|---|---|---|---|
| Wax | bows, bowl hisses, circle on the floor, 20 ticks | circle 2.2, up to 16 off | 0.8 (22), slowed 2 s | 80 | leave the circle | No |
| Hush | flame shrinks to a point, all sound drops, 24 ticks | ring 6 round itself | 0.5 (14), pushes 5 back | 160, only if a hunter is within 5 | walk out, or stagger it | No |

**Sounds.** A single held note, very low, that stops when it dies. **Death.** The flame goes up in a thin line, the veil falls and nobody is in it.

### The family's twist, reshaped
Grave Hush (hunters heal half as much) stays, but it now has a cause that can be put out: it holds while a Vigil lives or the Mortician's cabinet is whole. When none is left, healing is normal again and the corpse lamp brightens a little.

### The Mortician (elite, health 7.0, about 7,200)
**Who.** The hospital's keeper of the dead, and its second death. Not cruel: tidy. Hunters are simply not yet filed. "They" in all text.

**Phase one, loaded.** 5.2 blocks high, 3.6 wide. A squat, bent figure under an upright cabinet of nine drawers strapped to its back, higher and wider than itself: a walking piece of furniture. Short thick legs, pewter-grey waxcloth, a skirt of some forty brass tags that rings at each step. The face is a smooth oval of white porcelain with one black slot across it, the size of a drawer's card, and no card in it. In the right hand the drawer hook: a steel pole 6 long with a bent end, for the high rows.

**Phase two, unloaded.** The same figure without the load: 5.5 tall, barely 1.2 wide at the shoulder, straight as a candle, a grey veil trailing 3 blocks, hands to the ankles. The slot in the face glows turquoise.

**Against the Head Surgeon (floor 10).** The Surgeon is a black, slim body with brass arms that spread like a spider, amber light and a lens. The Mortician is first a pale **square**, then a pale **line**: no extra arms, no brass face, no amber, no blades. The Surgeon cuts; the Mortician pulls, shuts and puts away.

**Behaviour.** Phase one is slow: they walk at 0.8 of a hunter's walk and let the room do the reaching. Phase two is fast and never in one place long. They stay within 34 blocks of the middle. No blow, however big, skips the change at half health.

1.0 = 55 damage. The heaviest is 69; the limit for this floor is 71.

| Phase | Attack | Warning | Reach | Damage | Cooldown | Answer | Parry |
|---|---|---|---|---|---|---|---|
| 1 | **Hook sweep** | pole drawn back, tags ring, 16 ticks | 7, 160 degrees | 0.8 (44) | 70 | parry, or be inside 2 blocks | Yes |
| 1, 2 | **Long drawer**: they hook the air toward the wall and a drawer runs out 24 blocks across the floor | handle rattles, front lit orange, the lane drawn on the floor, 24 ticks | lane 3 wide, 24 long, from the wall inward | 1.0 (55), carried 4 blocks along | 110 | leave the lane; afterwards use the drawer as cover | No |
| 1, 2 | **Drawer shuts**: what ran out goes home after 5 s | rattle and orange edge, 14 ticks | the tray itself | 0.3 (17), carried along to the wall | with the above | do not stand on it | No |
| 1 | **Set down**: they turn and fall back on the cabinet | feet stamp twice, big ring on the floor, 24 ticks | circle 5 | 1.25 (69) | 200 | run out, then strike: they are stuck for 3 s and take a quarter more | No |
| 1, 2 | **Tag**: a tag is punched and thrown | one mallet blow, a bright number in the air, 16 ticks | 20, flies straight | 0.25 (14) and the hunter is tagged 12 s | 240 | step aside or parry; parried, it flies back and they stand still 2 s | Yes |
| 2 | **Two strokes** with the hook, high then low | 14 ticks, then 12 | 6, 120 degrees | 0.6 (33) each | 60 | parry each | Yes |
| 2 | **Slip**: they step back into a drawer, and come out of another with both hands | the rattle runs round the wall for 40 ticks and stops at the right hour; the front glows orange 20 ticks | lane 3 wide, 12 long | 1.0 (55) | 280 | follow the sound; parry the hands | Yes |
| 2 | **Emptying**: high drawers open and drop what is in them | drawer slides, circles on the floor, 26 ticks | 4 circles of 2.4 | 0.7 (39) | 180, until the cabinet breaks | leave the circles; one in four holds a Drawn | No |
| 2 | **Filed**: they reach for the tagged hunter | arms spread, the slot flares, a drawer at the nearest hour opens fully, 24 ticks | 4, front | 0.4 (22), then shut in a drawer | twice in the fight, at 25% and 10% health | parry or step out; if caught, see below | Yes |
| any | **Shove** (the ramp) | drawers behind the hunter rattle, orange edge, 20 ticks | 3 out from the wall, one hour wide | 0.5 (28), pushed off the ramp | when a hunter stays 4 s in one spot | keep moving | No |

**Tagged.** The number hangs over the hunter for all to see: 48113 for the first, one higher each time. Long drawers, Emptying and Filed choose the tagged hunter. With nobody tagged they take the nearest. A tag is a warning as much as a curse: the hunter knows who is next.

**Filed.** The hunter lies in a dark drawer, 1 high, with a slit of light and the noise of the fight. Six blows from inside open it, or two from a friend outside, or it opens by itself after 5 seconds. It does no damage while shut, so a lone hunter is never lost to it. The Mortician stands with a hand on the front for that time and punches the tag.

**Long drawers, where.** From eight of the twelve hours: 7 to 2. Not from 3, 4 and 5 (the ramp) nor 6 (the gate). Each hour has two runners, 7 degrees either side of its middle; 12 uses only the western one, since the passage door is by the other. Phase one: one at a time. Phase two: two at once, crossing, never more than 40% of the floor under warning.

**The cabinet, set down in phase two.** It stands where the Mortician was at the change, at most 12 from the middle. Six blows by any weapon break it, like the tubes of floor 20. Then Emptying ends and the Hush lifts. Its worth is told by its look: turquoise light flickers in its nine drawers each time one empties above.

**Called Drawn.** Those that fall out of Emptying have 0.25 health, at most 2 at once and 4 in all. They are not needed for the win.

**More hunters.** With three or four: two are tagged at a time, one more long drawer in phase two, Emptying makes 6 circles.

**Sounds.** Tags ringing at each step (heard before they are seen), wood creaking under weight, one mallet blow per tag. No voice, ever. **Death:** section 7, last lines.

## 7. The fight, minute by minute
Aim: 6 to 7 minutes for one hunter of level 122.

| Time | What happens |
|---|---|
| 0:00 | Gate opens. The tower, the lit drawer, the figure below. Tap of a mallet: one tag, every 6 seconds |
| 0:15 | Down the walk, past the first soul lantern. A rolling ladder starts by itself and stops 12 blocks on: the eye is led to **group 1** (8 o'clock, height 20): a Traybearer in the way, a Drawn above it. Wakes at 14 blocks |
| 1:00 | Alcove at 9 o'clock. **Group 2** (half past 10, height 15): a Traybearer in front, a Vigil behind. The first body gets up again, and the thread shows why. Wakes at 16 |
| 1:50 | Alcove at 12. **Group 3** (just before 1 o'clock, height 9): two Drawn on the wall, one ahead and one behind the hunter. Wakes at 10 |
| 2:30 | The foot. **Group 4** on the washing floor's south-east (half past 4): Traybearer and Vigil. Wakes when somebody passes height 2. The Mortician works on, 30 blocks away, back turned |
| 3:15 | The last of the eight falls. The mallet stops. The Mortician lays it down, turns round, looks, and takes the hook from the slab (3 s; cannot be hurt). The walk gate shuts |
| 3:20 | **Phase one**, 100% to 50%. Hook sweep and Set down near, long drawers and tags far. About 1:30 |
| 4:50 | **The moment** (section 8), 7 seconds |
| 5:00 | **Phase two**, 50% to 0. Slip, two strokes, crossing drawers, Emptying until the cabinet breaks. Filed at 25% and 10%. About 1:40 |
| 6:40 | They fall |

**The second way.** Hunters who take the porters' passage meet group 3 inside it instead, at the halfway lamp: the Drawn push drawers out from behind. Groups 1 and 2, if left standing, come down the walk to the washing floor 20 seconds after a hunter sets foot there, and group 4 waits for them. So nothing is left over for the win, and skipping them means meeting them together: up to 6 awake.

**Who sleeps.** A garrison monster also wakes when it is hurt, with its group. Nothing on the walk follows a hunter back to the landing.

**The end.** They sink to one knee. All called Drawn drop. The nearest drawer slides out by itself, slowly. They look at it, lie down on the tray, draw the veil straight and fold their hands. The drawer closes. A card slides into the slot of its front, and a tag drops on its handle: **00002**. Then every open drawer in the tower shuts, from bottom to top, in 3 seconds; the last sound is Drawer 00001. The lamp steadies, the chains run, the lower gate opens. The body is a scene of 120 ticks; the win counts as soon as they fall.

## 8. The moment
**Trigger.** The Mortician reaches 50% health. Whatever attack is going on ends; long drawers that are out go home. They cannot be hurt and neither can hunters for these 7 seconds.

| Second | Seen | Heard |
|---|---|---|
| 0.0 | They stop, unbuckle two straps, bend, and set the cabinet upright on the floor | Two buckles; a heavy wooden thud; tags settle |
| 1.2 | They stand up. And go on standing up, to 5.5. The veil unfolds | Nothing. Even the room tone and the water stop |
| 2.0 | High in the north, by the gold light, Drawer 00001 rattles once | One handle, clear, from above |
| 2.6 | It slides open. It is empty: a made bed, red lining, a folded sheet | A long, well-oiled slide |
| 3.2 | From there the opening runs down the tower in a spiral, hour by hour, four rows, 48 drawer blocks. Turquoise light falls out of each | Drawers, faster and faster, the pitch sinking as it comes down and round the hunter's head |
| 5.2 | It reaches the floor's row and passes behind the hunter. Linen hangs from the drawers; some hands show | The last six fall in step: one slam each |
| 5.8 | The slot in the porcelain face lights up. All the drawers draw back to a hand's width, dark | One deep closing note through the whole tower |
| 7.0 | They step backward into the wall and are gone: the first Slip | The rattle begins to run |

The camera is never taken from the hunter. If no hunter looks north, the slide of 2.6 comes from there loud enough to turn a head. The spiral runs down the whole wall, so it is seen whichever way one looks.

## 9. Sound and air
- **Background.** A low room tone, water under the grates, slow drips, now and then a drawer settling somewhere above. The mallet at the slab, every 6 seconds, fainter from the landing: it stops when they wake.
- **Music.** None until they wake; then low strings and a struck metal plate on the beat of the drawers. If the pack has no fitting piece, no music: the drawers are the rhythm.
- **Particles.** Cold mist lying on the washing floor outside the drain ring, knee-high and thin (never over a warning). Dust falling from drawers that are about to act. Few motes in the lamp's cone.
- **Fog.** Pale grey-green, `#1b2a2b`, from 70 blocks to 140: the far wall is slightly veiled, never hidden.
- **Vanilla sounds to start from.** Drawer: `BARREL_OPEN` with `IRON_TRAPDOOR_OPEN`, low. Long drawer: `CHAIN_STEP`, `PISTON_EXTEND`, end stop `ANVIL_LAND` at 0.5. Tag: `CHAIN_PLACE` high. Mallet: `ANVIL_USE`, short, 1.4. Vigil: `AMETHYST_BLOCK_RESONATE` at 0.5.

## 10. Building notes
**Blocks.** Wall behind the drawers 38,000; outer casing round passage and shaft 9,000; washing floor and what is below 10,000; dome 14,000; walks, landing, ramp 9,000; `light` and barriers 3,000. About 83,000, a third of the limit. Hollow behind the wall wherever the passage does not run.

**Reused.** `DeepBoss` whole: attacks with a clock, marks on the floor, phase floor, sleep and wake, bar. `HallProp` with states for drawers, `passing` for long drawers and Emptying, the tube's six blows for the cabinet and for a filed drawer, `CAR`. `HeadSurgeon.ceiling` is Emptying's pattern. `Halls` for laying in slices. `Combat.staggered` and parry as they are. `Sculpt` materials `BRASS`, `GOLD`, `STEEL`, `LINEN`, `TUBE`; new: porcelain, pewter, corpse-lamp glow. `SpireTwists` for the Hush.

**New, and worth sharing with other floors**
- *Lane mark:* `DeepBoss.mark` knows circles only. A lane (start, direction, length, width) is needed here; floors 3 and 14 may want it.
- *Health of the elite:* today `Floors.crown` doubles health and adds two affixes. With an elite of our own this must be left out, or 7.0 becomes 14.0. As a boss kind it needs base health 465 and damage 13.1; as an ordinary kind, base 140 and 10.2.
- *Where a floor's car waits after the win* may differ from where it arrived.
- *Tag model* as one shared shape, with number and mark as inputs.

**Hard parts**
1. **The drawer wall.** About 1,700 fronts at 5 boxes each are 8,500 boxes. They are flat panels on 72 facets, set 0.4 in front of the stepped round blocks, which hides the steps. Bake into one buffer per hour and cull hours behind the viewer. If the frame rate drops under 100, rows above height 30 lose card and tag (2 boxes). Try this first: the floor stands or falls with it.
2. **Long drawers push players.** Move the hunter by their own speed along the lane, as the hook of floor 10 does, not by collision. When it stands, it needs a body: a row of barriers for 5 seconds, laid only where nobody stands.
3. **Filed.** 8 real cells, 1 x 1 x 3, behind the fronts at the bottom row (hours 7 to 2). Put the hunter in; the game makes them crawl by itself in a space 1 high. Always put them back 3 blocks in front, also when they log out, fall or the floor ends.
4. **Slip.** Hidden and untouchable inside the wall, at most 60 ticks, then always out. Never two in a row.
5. **The Drawn on the wall.** Not real climbing: they move along a rail of points (angle, height) on the drawer face and leave it to drop.

**Checks for the floor's own test:** nobody can stand on the walk above height 6 during the fight; falls never kill; filed hunters always come out; the garrison left behind comes down; the win comes with all 9 down.

**Order.** 1 blocks and walks. 2 drawer wall, frame rate. 3 lamp and light, seen with shaders. 4 Traybearer, Drawn, Vigil. 5 Mortician phase one, lanes. 6 drawer blocks and the moment. 7 phase two, cabinet, Filed. 8 the end scene, lower gate. 9 props, sound, fog.

## 11. Choices made
1. **The lift arrives part of the way down (24 up), not at the bottom.** One sees the tower both ways and walks down to the elite.
2. **The fight is on the bottom floor and the last quarter of the walk.** The rest of the walk is shut while it lasts.
3. **Pale tile and turquoise light**, where the other floors are dark.
4. **The Mortician:** a square with a chest of drawers on its back, then a tall thin line. White porcelain face with an empty card slot. Never speaks. "They".
5. **Hunters get a number** (48113 and up) and the tagged one is hunted.
6. **Hunters can be shut in a drawer**, twice at most, 5 seconds at most, without damage inside. The most frightening idea here; easy to leave out.
7. **Drawer 00001 is the king's and empty**, and 00002 is the Mortician.
8. **Numbers and marks of the tag** for floors 8, 11 and 14, and who was burned, planted and frozen first.
9. **Grave Hush can be lifted** by killing the Vigils and breaking the cabinet.
10. **Shots from above do a quarter.** A hard rule against sniping, but a visible one.
11. **The car comes down to the bottom after the win**, so nobody walks back up.
12. **The upper walk holds no monster and no treasure**, only the king's drawer and the view.
13. **The end is quiet:** the Mortician files themself.

## 12. As built (2026-12-24)
Files: `Floor05` (plan, blocks, views, events), `Floor05Tower` (all measures and blocks, plain Java), `Floor05Shapes` (carving), `Floor05Room` (drawers, tags, cells, falls, gate, cabinet), `Floor05Dead` (garrison), `Floor05Mortician`, `client/Floor05Art`. 73,972 blocks; the drawer wall and all fittings are one shape of about 12,300 boxes in some 400 bones.

**Left out**
- *The car coming down after the win.* The base has no place for it yet (`Ride`, `Floors.deepen`). Until then the lower gate opens after the win, and whoever steps into it stands on the landing again, before the car.
- *Music*, and the lamp growing brighter once the Hush is lifted. A line of words says it instead: "The Grave Hush is lifted."
- In phase two no drawer front catches a shot from above: a clang and sparks say that it did a quarter.

**Different from the plan**
- Rake's two blows are 12 ticks apart, not 8: the game lets nobody be hurt twice within 10 ticks. A parry of the first still loses the second.
- The cabinet stands exactly where it is set down, however far from the middle that is.
- Set down holds them about 3 seconds, and the 25% more ends if a stagger frees them sooner.
- Slip takes them into the wall at an hour's middle, never at 12, where the porters' door is near.
- Hunters above when the fight begins have 5 seconds, on the landing 10, and are then pushed over the rail. Whoever is still above 2 seconds later is set down at the ramp's foot for the same 15%.
- A hunter who has been on the washing floor and goes back into the porters' passage is set before its door again.
- The floor has rings and one cross of dark joints; joints at every hour looked untidy.
- The garrison's places, as degrees clockwise from the south: 62 and 66, 130 and 140, 202 and 212 on the walk; 310 and 318 on the floor.

**Grave Hush is this floor's own twist** (`ownTwist()`): healing is halved in `Floor05.onHeal`, not in `tick`, since only the heal event can take half of a heal. The floor menu says how to lift it.

**Being shut in a drawer always ends:** after 100 ticks, 6 blows inside or 2 outside; when the Mortician falls, the floor is won, or the hunter dies, leaves or logs out. Should all of that fail, a look every second lets out anyone lying in a cell no fight is keeping shut.

**The tag for floors 8, 11 and 14:** `Floor05.toeTag(s, x, y, z, size, number, mark)` with `Floor05.PLANTED`, `FROZEN`, `BURNED` or `KEPT`. It hangs from the point given, faces +z, and `size` is its height in the shape's units.

**Checked without the game:** both ways down lead to the slab, each alone; the shut gate closes the walk; the car's place is free; all nine stand in free air within reach; every cell is closed on six sides; most poses of each figure were looked at as drawings. **Not checked:** anything that needs the game: the fight itself, frame rate, light with and without shaders, sound, two or more hunters.

## Mob overhaul (2026-12-25)
Built on Solo Leveling 2.76.0; compiled, never played or looked at. Where a number here differs from section 6, this one counts. All choices are Claude's, for the owner to change.

- **Traybearer.**
  - *Thrown tray* (new): wound up 20 ticks beside its body, then flat over the floor like a disc, 15 blocks or to the first wall, and back to its hands on its cord. It strikes on both ways (0.9 out, 0.5 home). It throws at whoever stands 5.5 to 15 blocks off, every 10 s at most. Parried, the tray falls and it stands open as after a parried shove. It has no cover while the tray is away.
  - *Brace* (new): three blows on the tray within 3 s and it sets the edge on the floor. For 26 ticks almost nothing passes from the front (a twentieth); then it heaves at whoever is still there (0.8). Go round, step back or parry. Every 10 s at most.
  - *Movement:* after a blow it backs away behind its tray, then steps sideways, never turning its back. If a Vigil is near, it stands between the Vigil and the hunter instead of coming on.
- **Drawn.**
  - *Rake:* the second blow leaves one Rot.
  - *Movement:* after two blows it climbs back up and goes 12 to 20 degrees round the wall before it drops again. Where it cannot climb (washing floor, passage, those called from drawers) it springs back 5 blocks and circles at 6.5.
  - *Pounce* (new): from there it leaps onto a marked circle (1.4, a third wider as all circles, 0.9), 19 ticks of warning. Only through free air and in sight.
- **Vigil.**
  - *Wax hardens:* each wax that lands is a coat for 10 s, seen dripping from the hunter and counted in words. The third sets: rooted for 1.5 s, and the count begins again. The splash round the circle gives no coat.
  - *Spill* (new): takes turns with the one large pool. The bowl swings left, right and forward; three small circles (1.4, 0.5 each) before, on and behind the hunter, at 16, 24 and 32 ticks.
  - *Hush* now reaches 8 blocks, as drawn, with a splash beyond.
  - *Movement:* stays 4 blocks behind the nearest of its own, on the far side from the hunter. Alone, or with a hunter within 6, it backs away as before.
- **The Mortician.**
  - *Lift* (new, both phases): lane 6.4 long, 22 ticks of warning, 0.5. The hook takes one hunter for 34 ticks while they turn to the nearest drawer, then flings them at it. Within 13 blocks of the wall that drawer opens as they fly. Further off they are thrown 9 blocks and a long drawer is called to where they come down, with its usual warning. Another hunter about that way is aimed at instead (shared rule). A parry stops it; a friend's blow frees the hunter and makes the Mortician stumble. Every 11 s at most, and not within 0.9 blocks.
  - *Cross* (new, both phases): back into the wall, load and all, and out of a drawer behind the hunter who stands farthest off. The rattle and the orange front tell where; stepping out strikes 6 blocks along a marked lane (0.6). When a hunter is more than 11 away or someone has kept close for a while; every 13 s at most, and never straight after a Slip.
  - *Far attacks:* the long drawer and Slip go to whoever stands farthest off, unless a tagged hunter is there.
  - *Movement:* in phase two they circle at 5 blocks between attacks, changing direction.
  - They answer whoever stays behind them, in phase two as well, but not while they lie on their load, hold somebody or are in the wall.
- **Throws.** All old pushes use the shared throw-back. On the walk the garrison's throws still go along it, never over the rail. Kept as they were: the drawers that push watchers off the walk above, and the drawer that carries a hunter home to the wall, since that is a pull.
- **Left as it was:** the width of drawer lanes (only circles grew), and the heavy blows' numbers.
