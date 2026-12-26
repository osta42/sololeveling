# Gate a7: The Sky Whalers

Rank A. Lord: Skerrow, the Harpooner. 160 blocks across. Planned 2026-12-26. **Where the build differs from this plan: section 18.** Drawing: `a7-sky-whalers.svg` / `.png`. Look: `tools/GateConceptA7.java`, picture `docs/shots/gates/worlds/a7-sky-whalers.png`. Everything here is Claude's default, for the owner to change (section 17).

**How to read the numbers.** Places are (x, z) from the middle of the Longreach's deck: x grows east, z south. y 0 is where feet stand there. 20 ticks are one second. Health and power are multiples of an ordinary monster of the gate's level (power 1.0 is that creature's usual blow).
## 1. In one paragraph
Night. The hunters stand on a small flat boat, and it lies still, though what it floats on is cloud. Black ships lie on that cloud with their sails rolled up and yellow lamps along their sides. Over them the northern lights hang in curtains, green below and violet above. And something is singing, very low and very slowly. Then the dark behind the largest ship moves, and it is a whale. She is ninety blocks long. A chain runs from the band round her body to a windlass on the ship. This fleet went out for one night, long ago, to catch the lights. It found that the lights are what the whales sing. So it tied up four of them and has bottled their songs ever since, and the whales can no longer sing the morning up. That is why the night does not end. One goes from deck to deck over boarding bridges. On each ship one whale lies on a chain, and the chain hangs on one green pin. Three blows, and the pin is out. She goes over the ship once, and nobody of the crew keeps his feet. Later, when Skerrow stands on his deck with the great chain round his waist, the freed ones come alongside, one after another, and wait for a hand. When he falls, he does what he never did: he lets go of the line. Then they sing, all four. They rise through their own light and go; and it gets light.

**Told by things only.** The place says it four times: the bottled lights on the Stillroom's racks fade to nothing where no whale is near; the ship's log lies open at "one night"; the whale-lamps burn green when a whale is near; and in the side way stands one small bottle that nobody ever sold (section 13).
## 2. The heart: the whales
**They are never harmed.** No weapon touches one, no creature strikes at one, no blood, no wound, no bones, no meat, no oil. What holds them is a padded iron band and a harness round the body. Nothing hunters do can hit them: they are drawn, not creatures (nothing to aim at, no health). The irons of the fleet are for ships' sides, decks and hunters.

| Whale | Long | Where she is held | Her voice |
|---|---|---|---|
| **The Mother** | 90 | Beside the Longreach, above the side way, y 27 | Lowest; the ground hums |
| **First** | 42 | At the ship in slot 1 | Middle, rising |
| **Second** | 42 | At the ship in slot 2 | Middle, falling |
| **Third**, the youngest | 34 | At the ship in slot 3 | High; answers first |

Look: a long dark blue body, pale pleated belly, wings longer than a whale's of the sea, knobs on the head like a sprinkle of stars, a road of lights along the side, a calm eye with a glint. Breathing, slow tail, eye that blinks. Lights brighten with the voice.
### Freeing one: the act
1. **The green pin.** Beside each windlass one iron pin stands in the chain, glowing green, a ring of green light on the deck round it. It is the only green thing on deck. Struck or used **three times** (6 ticks apart at least), it goes up a notch each time with a clear, rising note. It does not go back. Anybody can do it, at any time, also in the middle of a fight.
2. **The chain runs out** (30 ticks): the windlass spins, sparks, roar. The band springs open and drops into the cloud.
3. **She goes over** (from tick 34). She dips, comes up and passes over that ship from side to side, close enough to feel. At tick 70 the wind of her tail comes down: **every creature awake on that ship is thrown down and stands open for 90 ticks** and takes a quarter more; marks and things in the air are gone. Hunters only feel the wind. So the pin is worth keeping until a group is awake.
4. **She stays.** She circles the fleet, far out, singing. **From now on whoever falls from that ship or the next is brought up by her:** set down where they left the deck, without the usual loss.
5. **She comes back once,** in the fight with Skerrow (section 11): she rises beside the Longreach, her brow at the rail, a green ring on the planks before it. **Lay a hand on it** (use, or strike: it counts as a touch) and she goes over the deck. Skerrow goes down on a knee for 100 ticks. If nobody comes within 20 seconds she sinks again and comes back 30 seconds later, as often as needed. Each freed whale helps once: 0 to 3 times in the fight.

Nobody has to. With no whale freed the gate can be won; it is longer and harder. When Skerrow falls, every pin that is still in springs out by itself.
### The song
Always there, never a tune that ends. One voice begins, another answers from where that whale is, 6 to 11 seconds apart. The aurora brightens with each call. It is made of the game's own sounds, very low (section 14). In phase 3 the Mother sings, and one hears that all before was only breathing.
## 3. The place: a fleet on the cloud
Black hulls on a sea of cloud. The cloud's top is at y -7; the hulls sink into it and it heaves slowly along them. **The ships never move.** That they float is told by the cloud, the ropes that slacken and tighten, the lamps that swing, and the whole sky that leans a degree to and fro. Nothing falls here and nothing sails.

`room()` x -82..82, y -30..62, z -82..82. `entry()` (0, 4, 70). `heart()`, `chest()` (0, 0, 0). `fallBelow()` -11, `fallCost()` 0.10. `sight()` 14.

| Mark | Area | Where (arrangement 0) | Size | y | Purpose |
|---|---|---|---|---|---|
| A | **The Tender** | (0, 70) | 19 x 16 | 4 | Arrival. A flat boat with a lamp on a pole, coils, the log on a barrel. Safe |
| B | **The Patience**, a catching ship | slot 1 | 40 x 17 | 2 | Six whale-boats, keel up on trestles and in rows: cover |
| C | **The Stillroom**, where songs are bottled | slot 2 | 40 x 17 | 0 | Racks of glass with green and violet light, 3 high: lanes between them |
| D | **The Ropewalk** | slot 3 | 44 x 17 | 0 | Hanging sails, coils as high as a man, nets: one does not see far |
| E | **The Longreach** | (0, 0) | 72 x 29 | 0 / 3 | The Lord's ground. Main deck 27 x 49, flat; three masts; quarterdeck at the north end, 3 up, stairs 15 wide |
| F | **The Quiet One**, the first ship | side way | 36 x 15 | 3 | Lies in frost, masts broken off short, no lamps. Room for the guest |
| G | **The Boats** | side way | 5 boats | 3 to 0 | Moored nose to tail, boards between |
| - | **The Last Boards** | (0, -54) to (0, -36) | 5 x 18 | 0 to 3 | From the Ropewalk up to the Longreach's stern. In a purge only two beams lie there until all groups are down |

Slots: 1 (-50, 36), 2 (-50, -20), 3 (4, -62), the last lying from west to east.
### From ship to ship, so that it always works
- **A boarding bridge is real blocks,** 4 wide, boards on two beams, steps of half a block at most, posts and rope at both sides. It lies there from the beginning and nothing takes it away. **No jump, no swinging, no riding anywhere** on the way to win: hunters, their summons and every creature walk over with the game's own way-finding. Where it meets a ship there is a gap of 4 in the bulwark and the deck behind is free for 3 blocks.
- The ropes at the sides are drawn and sway; the posts are real.
- Only the Last Boards are laid during the fight: board after board from the Ropewalk's side, 3 ticks apart, placed as real blocks where nobody can stand yet. They are never taken up again.
- Ships, bridges, boats: all still. A deck that carried people would need moving floors, which the base does not have, and which would fail for creatures.
- Falling: section 2, point 4. A creature that would step off stops at the edge.
### Two arrangements
| | 0 | 1 (everything mirrored, x to -x, and besides:) |
|---|---|---|
| Slot 1 | the Patience | the Stillroom |
| Slot 2 | the Stillroom | the Ropewalk |
| Slot 3 | the Ropewalk | the Patience |
| Side way | the Quiet One first (50, 26), then the Boats to slot 3 | the Boats first, then the Quiet One (50, -28) |
| Main way | about 235 blocks | about 235 |
| Side way | about 170, skips slots 1 and 2 | about 170 |
| Hidden thing | in the Quiet One's cabin | the same, now at the far end |

**From the entrance.** *Near:* the lamp on its pole, a coil, the log. *The fight:* the Longreach's black bow 34 blocks off, lamps along it, three masts. *The great thing:* the Mother over it, lit from above by the lights and from below by the lamps. *Far:* more ships, small and lit, that cannot be reached; the cloud to the edge of the sky; the aurora.
## 4. The sea and the sky, exactly
| Layer | What | How far off | Movement |
|---|---|---|---|
| Sky | Dome nearly black to deep blue; 700 stars; **four curtains of aurora,** each a green foot with a violet top behind it | the sky | Folds wander; brightness follows the song |
| Far ships | 7, carved, each with 9 lamps | 100 to 190 | Rock 1 degree |
| The cloud | 90 heaps of blocky cloud, flat on top, dark blue, their crests touched with green | 0 to 230, y -13 to -6 | Each heaves 0.7 up and down; a slow swell runs from west to east |
| Whales | 4 | 14 to 90 | Section 2 |
| Hawsers | ship to ship, sagging | | slacken and tighten |

- The whole sky leans 1.2 degrees to and fro in 14 seconds; in Down by the Head, 5.
- **Breath:** near each whale a slow cloud of white now and then, from the blowhole.
- **By phase:** 1 the lights stand quiet, mostly green. 2 they are drawn towards the Longreach and turn violet. 3 the Mother sings: green, violet and a thread of rose run across the whole sky.
## 5. Materials, light
| Part | Blocks |
|---|---|
| Hull | `black_terracotta`, `blackstone`, wales of `stripped_dark_oak_log`, below the cloud `polished_basalt`; lamps let into the side: `shroomlight` behind `dark_oak_trapdoor`, one in seven |
| Decks | `spruce_planks` with every sixth seam `dark_oak_planks`: light enough to read a mark on; bulwark `dark_oak_planks` with `dark_oak_slab` on it, `dark_oak_fence` |
| Masts, yards | `dark_oak_log`, `stripped_dark_oak_log`; sails rolled up: `black_wool`, `gray_wool` |
| Stillroom | `iron_bars`, `chain`, `verdant_froglight`, `pearlescent_froglight`, `green_stained_glass`, `purple_stained_glass`, `copper` pots |
| Ropewalk | `brown_wool`, `stripped_oak_log`, `gray_wool` sails hanging, `cobweb` none |
| Quiet One | the same hull with `packed_ice`, `snow_block`, `powder` none (nobody sinks in), `blue_ice` at the rail |
| Lamps | `lantern` on posts and hanging; the Longreach has 14 |

- **Accent: whale green, `#46F0A4`.** The rule: **green helps, orange strikes.** Green is the pin, the ring before a brow, the way a freed whale will come. Every mark that hurts is orange `#FF7A2A`. Lamps are yellow-white so that neither is mistaken.
- **Light.** Phase 1: red 0.42, green 0.62, blue 0.66 under the sky, lamps warm. 2: 0.52, 0.48, 0.74. 3: 0.52, 0.72, 0.74. The deck always stays readable: never below 0.38.
- **Red gate:** the lights are red with a rose top, the cloud wine-dark; the pins stay green. **Darkness twist:** the aurora is a thin band low in the north, light times 0.62; pins, brows and marks as bright as ever.
## 6. Carved models
| Shape | Size | Count | Moves | Boxes |
|---|---|---|---|---|
| `hall`: cloud, far ships, hawsers, shrouds, bridge ropes, lamps that swing | whole gate | 1 | most | 3,800 |
| `mother` | 90 | 1 | all | 1,300 |
| `kin` | 42 / 34 | 3 | all | 700 |
| `pin`, `brow`, `iron`, `casks`, `band`, `anchor`, `bottle` | - | 1 to 12 | some | 500 |
| Slicker, Lampwing, Bight | section 7 | 6 awake | all | 130, 90, 120 |
| The Cooper, the Figurehead | section 7 | 2 | all | 260, 240 |
| `thole` | 8.4 high | 1 | all | 560 |
## 7. Creatures
24 in all for one hunter: 9 Slickers, 7 Lampwings, 6 Bights, 2 elites (and 5 in the side way). They are the crew that signed on for one night: there is nobody in the coats any more. What works on a ship goes on working. Shared parent `GateA7Creature`: never a step where there is no deck; two may attack at once, the others circle.
### Slicker (soldier, 1.0; speed 0.25; jobs: flank, grab)
**Look.** An oilskin coat, wide hat and sea boots, 2.1 high, and nobody inside: between hat and collar burns a small yellow lamp flame. Boat-hook in both hands, 3 long. Asleep it hangs on its own hook like a coat on a nail. Hitbox 0.8 x 2.0. They come from two sides.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Gaff | Hook drawn back, 13 ticks | 3.4, 90 deg | 0.9 | 50 | Step back | Yes: open 40 | - |
| Fish for | Hook laid out long, orange lane, 18 ticks | 6 x 1.6 | 0.5, then drawn to it and 0.6 | 160 | Out of the lane | Yes: it is pulled off its own feet, 50 | Bleed 1 |

**Death.** The flame goes out, and the coat comes down empty. 24 ticks.
### Lampwing (weak, 0.55; flies; jobs: fly, burst)
**Look.** A storm lantern with two wings of black sailcloth, 1.8 across, a wire handle for a head. Asleep it hangs in the rigging or on a post among real lanterns; it does not swing. Hitbox 0.8 x 0.8. Circles 6 to 9 off, 3 to 4 up.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Swoop | Wings shut, lamp flares, thin orange line, 15 ticks | line 13 x 1.2 | 0.6 | 90 | Side step | Yes: it lies for 45 | - |
| Drop the wick | Hangs over a hunter, ticking; ring 1.8, 24 ticks | below it | 0.8, fire stays 50 ticks | 170 | Leave the ring | No | - |

**Death.** The glass breaks, the flame climbs out and is gone. 22 ticks.
### Bight (soldier, 1.1; speed 0.22; jobs: burrow, grab)
**Look.** A coil of rope as high as a hip that has stood up: loops for a body, the free end raised like a snake, an iron hook at the tip. Asleep it is a coil, and there are real ones about. Hitbox 1.2 x 1.5.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Lash | The end draws back, creaking, 13 ticks | 3.8, 70 deg | 0.8 | 55 | Step back | Yes: it is in a knot, 45 | - |
| Under the boards | It runs down between two planks; ring 1.7 with a hump of rope running under the deck towards the farthest hunter, 26 ticks | within 16 | 0.9 | 170 | Leave the ring | No. It stands loose after it for 30 | - |
| Round turn | Only a hunter within 3: lays a loop, ring 1.5, 18 ticks | ring | 0.3, held 24 ticks, 0.5 | 200 | Leave the ring; a friend's blow frees | - | Unmoored 1 |

**Death.** It runs out: the whole length goes overboard in one second. 26 ticks.
### The Cooper (elite, 6.0; damage 1.3; speed 0.21; bar yellow; jobs: charge, shoot)
**Look.** 4.8 high. An oilskin far too small over a body of casks: one great one for the belly, two for the chest, small ones for shoulders and knees, hoops loose about it; a cooper's mallet of two blocks; the lamp flame small in a bung-hole. Hitbox 2.4 x 4.6.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Drive the hoop | Mallet high, 24 ticks, ring 2.8 before it | ring | 1.4 | 80 | Leave the ring, or parry | **Yes: a hoop springs,** 60 open, 25% more | Dent 1 |
| Roll out | Sits down in itself and becomes a barrel, 22 ticks, lane | 15 x 2.8 | 1.2, throws 5 | 170 | Out of the lane. It brings up against the bulwark or a mast: 55 open | No | - |
| Broach | Three small casks thrown high, rings 1.7, 24 ticks | up to 18 | 0.8 | 140 | Between them | - | - |

**Death.** One hoop goes, then all; the staves stand a moment as if they were still a cask. 60 ticks.
### The Figurehead (elite, 5.0; damage 1.1; speed 0.27; bar purple; jobs: leap, cast)
**Look.** 4.4 high. From the bow of a ship nobody remembers: a woman's figure of oak, white and blue paint nearly gone, hair and gown carved back as if by the wind, hands crossed on her breast, and below the knee the stem of the ship like a great curved tail, on which she stands and slides. Her mouth is open. Hitbox 1.6 x 4.2.

| Attack | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|
| Stem | Leans back, planks groan, 15 ticks | 4.6, 110 deg | 0.9 | 55 | Parry, or back | Yes: 40 | - |
| Ram | Lies down forward, lane, 24 ticks | up to 12 x 2.4 | 1.3, throws 5 | 140 | Out of the lane | Yes: her nose is in the deck, 55 | Dent 1 |
| False song | Head back, three rings of orange go out from her, 20 ticks apart | rings, r 3, 6, 9, each 1.6 wide | 0.7 each | 220 | Step over into the ring that has just passed; or **three blows while she sings** end it: 60 open | - | Unmoored 1 |

**Death.** Paint comes off in flakes, then she is only wood, and looks out ahead. 50 ticks.

**How they work together.** Bights hold the ground one would step back to. Slickers drag hunters out of cover. Lampwings make them look up. The Cooper needs a long deck, the Figurehead a wide one.
## 8. The way there: purge
`areas()` is 6.

| Time | Group | Where | What wakes it | How the place joins in |
|---|---|---|---|---|
| 0:00 | - | Tender | the seal | A call, far off, and one from very near |
| 0:40 | **1:** 3 Slickers, 2 Lampwings | slot 1, near half | a hunter within 13 | Coats on hooks, lanterns among lanterns |
| 1:40 | **2:** 2 Bights, 1 Slicker, 1 Lampwing | slot 1, far half | group 1 down to one, or within 9 | **First pin** stands between both halves |
| 3:00 | **3:** 2 Slickers, 2 Lampwings, 1 Bight | slot 2, first half | within 13 | **Second pin** at mid-ship |
| 4:20 | **4:** the Cooper | slot 2, second half | group 3 down to one, or within 10 | A whale's pass throws it down too |
| 6:00 | **5:** 2 Bights, 2 Lampwings, 1 Slicker | slot 3, first half | within 13 | **Third pin** |
| 7:20 | **6:** the Figurehead, 2 Slickers, 1 Bight | slot 3, by the Last Boards | group 5 down to one, or within 10 | She stands where the boards are missing |
| +1:30 | **7:** 2 Slickers, 2 Bights, 1 Lampwing | the Quiet One | within 11 | No lamp but theirs |
| 9:00 | - | - | all six down | **`opened`:** the Last Boards are laid |
| 9:20 | **Skerrow** | (0, 4) | a hunter within 26 of the heart, so on the quarterdeck stairs | He has had his back to them the whole time. He turns round |
| 16:00 | - | - | he falls | section 12 |

For a party `count` on groups 1, 3 and 5. If nothing has been awake for 25 seconds and somebody has left the Tender, the nearest group that counts wakes.
## 9. Hunt and hold
**Hunt** (groups 1, 3, 5, 6; the Last Boards are laid from the beginning). Skerrow stands on the Longreach, looks across, throws an iron with a line and hauls himself over the rail. `ambushes()` is false. Every 18 to 24 seconds an iron comes down 7 blocks beside a hunter, on deck wide enough (orange ring 2.2, 26 ticks, power 0.6 to whoever stands in it); 20 ticks later he comes in over the side on the line. He leaves the same way after 25 seconds, or when he has lost a tenth of his health in one visit. From phase 2 he stays on the Longreach. A freed whale's pass on a ship brings him down like the crew.

**Hold** (5 waves, 6 in a red gate). `anchor()` (0, 0, 6): **the Capstan.** The Mother's chain goes through it, and hunters have jammed its brake open: as long as it turns, chain runs out. The crew wants to stop it. Real blocks (`stripped_dark_oak_log`, `dark_oak_trapdoor`), bars drawn, turning slowly. In a hold the three kin are chained **at the Longreach itself**, two to port and one to starboard, their pins at the rail: hunters choose the wave to spend each on. Creatures come over the bulwark, 30 ticks of warning, first from two sides, then from four.

| Wave | Creatures | Wave | Creatures |
|---|---|---|---|
| 1 | 3 Slickers, 1 Lampwing | 4 | 2 Slickers, 2 Bights, 2 Lampwings |
| 2 | 2 Bights, 2 Lampwings | 5 | the Cooper, 1 Bight, 2 Lampwings |
| 3 | 2 Slickers, 1 Bight, 2 Lampwings | 6, red | the Figurehead, 2 Slickers |

Then the chain's end is there, and Skerrow has hold of the last link. He turns to the Capstan only if nobody has been within 14 of him for 8 seconds.
## 10. Twists
Always one. **Darkness:** section 5. **Double elites:** a second Cooper and a second Figurehead, each waiting for the first to go down. **No natural healing:** as it is. **Time limit** (not in a hold): the curtains of light go out one after the other as the time runs out. **Burst on death:** the base's blast; Lampwings go at once.
## 11. Skerrow, the Harpooner
**Look: the drawn figure** (`thole()` in the concept), 8.4 blocks to the crown of his hat. Wide apart on two sea boots, as on a deck that heels. A stiff black oilskin like a bell, torn at the hem. Rope wound round his chest, many turns. A cape, a wide hat, under it two green eyes and a beard that is half hair, half rope's ends with iron rings in it. On his back seven irons in a fan. Right hand: the great iron, eight blocks. **Left hand: a fist that has closed round the line so long ago that rope and hand are one.** From an iron ring at his belt the Mother's chain goes across the deck to the windlass. From 40 blocks: a hat, a fan of spears, a chain. Hitbox 2.0 x 7.4.

**Manner.** Patient. He watches the line more than the hunters, gives it slack, takes it in, talks to it under his breath. He is not cruel; he said he would hold on till morning. `GateLord.lord(Rank.A, 1.6, 0.25)`; his health is the ceiling of rank A, so the fight is long by what happens in it. Bar green. He walks the main deck only (|x| up to 11, z -21 to 21), 5 to 8 off, a quarter round after each attack, never the same three times. `throwing()` 5.
### Attacks
| # | Attack | On | Warning | Reach | Power | Rest | Answer | Parry | Wound |
|---|---|---|---|---|---|---|---|---|---|
| 1 | **Gaff.** The long iron's shaft across, and back | 1 2 3 | 15 ticks; second 14 later | 7.4, 120 deg | 0.7, 0.8 | 40 | Parry both, or back off, or a mast between | Yes, each. Both: 40 open | - |
| 2 | **The Long Iron.** He throws it down the deck, and hauls it home on its line | 1 2 3 | Arm goes back, orange lane, 28 ticks; the line glows 20 ticks before he hauls | 30 x 1.8 out; the same lane back | 1.3; 0.7 and drawn 6 blocks to him | 110 | Out of the lane, and stay out. **If a mast is in the lane it sticks there: 70 open** | Yes: it goes wide, 50 | Bleed 1 |
| 3 | **Rain of Irons.** Five from his back, straight up | 1 2 | Looks up; ring 1.9 under each hunter, the rest round about, 30 ticks | rings | 1.0 | 190 | Leave the rings | No. They stay standing 10 s: the Gaff and the chain stop at them | Dent 1 |
| 4 | **Drag the Chain.** The Mother's chain, held short, sweeps over the deck like the hand of a clock, 150 degrees | 1 2 | Chain rises, tightens, hums, 26 ticks; an orange line at its start, an arrow of sparks the way it will go | r 3 to 13, 44 ticks | 0.9, throws 4 | 180 | In to him, or behind it, or behind a standing iron | Yes: it jumps back round his legs, 60 | - |
| 5 | **Down by the Head.** He leans on the chain with all his weight and the ship buries her bow | 2 (3) | The whole sky tilts; casks break loose at the stern; five of nine lanes marked, 44 ticks | lanes 3 wide along the whole deck, two runs, the second in the others | 1.0, throws 4 | 380 | The free lanes; behind a mast is free too. **He holds on and does nothing else: strike him** | No | - |
| 6 | **Hand over Hand.** Iron into a mast, and he comes over on the line, feet first | 2 3 | Line taut, ring 3.4 where he lands, 28 ticks | up to 20 | 1.3 | 170 | Leave the ring: 45 open | No | Unmoored 1 |
| 7 | **In Tow.** He makes fast to the farthest hunter and walks off | 2 3 | The line's loop swings over his hat, orange line to them, 24 ticks | 20 | 0.4; towed 50 ticks; then 0.7 | 240 | Break the line of sight behind a mast. Towed: another's blow on him frees them and he is open 60. Alone: strike him, two blows part the line | The first throw, yes | Unmoored 1 |
| 8 | **All Hands Lost.** Every iron he has, out in a star, and again between | 3 | Kneels, all seven lift, eight lanes from him, 32 ticks; the next eight 24 ticks later; then the first eight | 8 lanes x 1.8, to the rail | 1.1 | 420 | Between the lanes, a small step each time. After it: **80 open, 25% more** | No | - |

A party handles In Tow better; the star is wider between lanes farther out, so nobody needs to be near him.
### Phases
- **1. He gives her line.** Attacks 1 to 4. The lights stand quiet.
- **2. He takes it in** (turn, 60 ticks). He winds the chain round his arm; the Mother is drawn down and nearer, her side at the rail, trembling. The lights turn violet and lean towards the ship. New: 5, 6, 7. Two Slickers and a Lampwing come over the side once.
- **3. She sings** (turn, 80 ticks). A call that is felt in the feet. His hat goes overboard; under it is grey hair. Beside the windlass **the last pin lights up.** While it is in, he still has 4 and 5. **Three blows on it:** the chain runs out, he will not let go of it and is dragged across the deck on his knees to the rail: **140 ticks open, 25% more.** She is free, and 4 and 5 are gone for good. He stands up with only an iron and an empty hand. New: 8.
- **Freed whales come alongside** from the second minute, one at a time, 45 seconds apart (section 2, point 5). The hint is a sound: a breath close by, and green on the rail.
- **If hunters fall behind:** he never leaves the main deck; quarterdeck and bow are out of reach of 1 and 4.
- **Red gate** (rank A gets no fourth phase): Rain of Irons brings eight; Down by the Head has a third run; All Hands Lost four stars; a sixth wave; the guest.
## 12. The end: the whales sing, and go
420 ticks. Nobody can be hurt.

| Seconds | What is seen | What is heard |
|---|---|---|
| 0 | He stands with the line in his fist and looks along it. One finger after another opens | The rope runs out through his hand |
| 2 | The line is gone. He sits down on the deck, like someone after a long day, and puts his iron beside him; then there is a coat, and a hat. Every pin still in springs out; the bands open | Four clear notes |
| 4 | All four come up round the ship, close, brows at the rail, eyes on the hunters. They stay for three breaths | Breath |
| 7 | **They sing.** The curtains come down out of the sky to the masts and stand round the ship like a room of light. All bottles on the Stillroom's racks go dark: their songs are out | The whole song, for the first time with an ending: 24 calls that go upward |
| 12 | They rise, the Mother last, in a wide turn round the masts, and take the light with them. The youngest goes over the deck once more, low, for no reason | It gets less, and higher |
| 17 | Stars. Dark. Then a line of rose along the edge of the cloud. The ships' lamps go out, one after another, from the far ones to the near | Nothing; then the small sound of water |
| 20 | Morning, cold and clear. The cloud is white. The hulls are only wood | the chest |

It stays morning until the hunters leave. Very far off, now and then, one call.
## 13. The thing to find
One small bottle on the shelf in the Quiet One's cabin, with a light in it no bigger than a spark, and the only cork in the gate that was never sealed. On every rack of the Stillroom the bottles are labelled; this one says nothing. Used, the cork comes out, the spark goes up through the roof, and from far away the youngest whale answers it, the only time a whale answers something that is not a whale. `stage.find(hunter)` 60 ticks later.
## 14. The gate stone, and sound
`stone()`: `BLACK_TERRACOTTA`, `DARK_OAK_PLANKS`, `VERDANT_FROGLIGHT`. Colour `0x46F0A4`. `leak()`: `GLOW`; `drift`: threads of green and violet that rise along the ring like a curtain, and every 12 seconds a call, very soft. `dress`: a chain from its top to the ground, a lantern beside its foot.

**The song** (`GateA7Song`): each call is two or three of the game's sounds at once, from where that whale is: `ambient.underwater.loop.additions.rare`, `entity.elder_guardian.ambient`, `entity.dolphin.ambient_water`, `block.conduit.ambient`, all at pitch 0.5 to 0.8, the Mother with `block.beacon.ambient` 0.5. Loudness by distance, never above 0.6 of a creature's blow.
**Others** (pitch): pin `block.amethyst_block.hit` 0.8, 1.0, 1.3; chain runs out `block.chain.fall`, `item.trident.riptide_3` 0.6; pass `entity.phantom.flap` 0.5, `item.elytra.flying`; boards `block.wood.place` 0.8; Slicker `item.armor.equip_leather` 0.7; Lampwing `block.lantern.hit` 1.3; Bight `block.wool.step`, `entity.leash_knot.place` 0.7; Cooper `block.barrel.close` 0.6; Figurehead `block.wood.break` 0.6, `entity.allay.ambient_without_item` 0.5. Skerrow: 1 `item.trident.throw` 0.6; 2 `item.trident.riptide_1` 0.7, `item.trident.hit_ground`; 4 `block.chain.place` 0.5; 5 `block.wood.break` 0.5, `block.barrel.open` 0.5; 7 `entity.leash_knot.place` 0.6; 8 `item.trident.return` 0.5.
## 15. For the builder
- **Blocks, about 45,000** of 200,000. In a fight only the Last Boards change (90).
- **Files.** `GateA7` (plan, groups, waves, clears, ending), `GateA7Place` (canvas, ships, bridges, both arrangements), `GateA7Whales` (server: pins, what each whale does, who is thrown down; the brow), `GateA7Paths` (where a whale is at a moment: shared with the art), `GateA7Song`, `GateA7Shapes`, `GateA7Bodies`, `GateA7Creature`, `GateA7Creatures`, `GateA7Elites`, `GateA7Thole`, `client/GateA7Art`, `client/GateA7Poses`, `assets/gatea7/`.
- **How whales move.** The base sends a thing's place only every second. So `mother` and `kin` stand at the heart and never move; their state says what they do, and the art draws them where `GateA7Paths` says, from state and time. The server asks the same class where the brow is and when the wind comes down.
- **Order.** 1 sea, sky, whales. 2 ships and bridges. 3 Skerrow. 4 crew. 5 pins and passes. 6 ending. 7 clears, twists, red.
- **If time is short,** leave out Hand over Hand, then the far ships, never the ending.
- **Hard parts.** (a) Whales must not pass through masts: every path is checked against the ships. (b) The deck must be readable at night. (c) The chain between Skerrow and the windlass is drawn from him to a place that stands still. (d) Leaning the sky must not make anyone ill: one number.
## 16. To check, and what the base lacks
1. Do creatures cross the bridges? Do the wide ones (Cooper 2.4 on 4)?
2. Is the green pin understood without a word? If not: a line of text at the first.
3. Frame rate with all four whales near.
4. Is the song tiring after a quarter of an hour? One number for its loudness.
5. Is a hunter ever struck by a cask behind a mast?
6. The guests: arrangement 0 `mowziesmobs:frostmaw`, arrangement 1 `cataclysm:coralssus`; ids to be looked up in the jars. If the mod is missing, a Cooper or a Figurehead stands there.

**The base lacks:** a floor that carries people (so ships are still); a long sound that can be faded; `GateSky.roll` leans only north to south (so the ship pitches and does not heel).
## 17. Choices made
1. **The whales hold the light, not oil.** A whaling fleet without killing: it bottles songs. No blood is needed to say what is wrong here.
2. **A whale is not a creature** in the game's sense, so nothing can ever hurt one, not even by mistake.
3. **Freeing is optional and pays twice:** at once on that ship, and once more against Skerrow.
4. **One pin, one colour, three blows.** No bar to fill, no key to find.
5. **All ships are still, all ways are boards.** "On ropes" in the overview became: the ropes hold the boards. A way that must always work is walked.
6. **The Longreach pitches in the sky, not in the blocks.**
7. **He is dragged, not beaten, by her going:** she does not attack him. He could let go.
8. **He lets go at the end by himself.**
9. Names (Skerrow, the ships, Slicker, Lampwing, Bight, the Cooper, the Figurehead, the attacks) are placeholders. A thole is the pin an oar works against.
## 18. As built
2026-12-26, branch `claude/gate-a7`. Everything in sections 2 to 14 is there unless it is named here. No game has run it yet.

**In numbers:** about 23,600 blocks; 14,100 boxes in 17 shapes (11 things, 6 creatures); 24 creatures and 5 on the Quiet One; the Lord's eight attacks and three phases; purge, hunt and hold in both arrangements. The strength is the base's: health and attack are held to rank A's ceiling when a creature is put down, and nothing here raises them later. Loot is `GateSpoils` only.

**Checked without a game** (`tools/gate-preview/run.sh a7`, its own lines in `tools/gate-preview/gates/a7.txt`, and small programs that are not kept):
- Each of the ten bridges by itself, both ways, for bodies 0.8, 1.2, 1.6 and 2.4 wide, no step above 0.6: all 80 pass. The first try had a whole block's step at the stern of the ship in slot 2, which only showed when a bridge was walked alone.
- Every group can be walked to; the heart too once the Last Boards are laid.
- Pins, chains, wind, both turns, the Mother's going and the whole ending, tick by tick, in 36 rolls (3 clears, 3 twists, red or not, 2 arrangements), with nobody in the gate: no error, every lamp and bottle dark at the end.
- All poses, things and views looked at.

**Different from the plan:**
1. The Tender lies two blocks lower (feet -2), so that hulls and whales tower over whoever comes in.
2. The wind of a freed whale comes 96 ticks after the third blow, not 70: she needs the time to get round the masts.
3. **Down by the Head:** four of eight lanes in each run. The middle lane has the masts in it and is always free.
4. **A hunter on the quarterdeck, the bow or the boards** is out of his reach, but no longer for nothing: Rain of Irons comes down there too, in every phase.
5. A hunter can jump the rope before the Last Boards and balance over on the two beams early. Nothing is there yet: he rises only when all six groups are down.
6. A Lampwing or a Slicker that comes over the side in phase 2 pays nothing.
7. Hulls are black concrete, polished blackstone and black terracotta in long runs, with one dark oak wale.
8. The hall's state also tells the art which arrangement it is (2000) and how much time is left (1000 to 1255).

**Left out:** the cloud stays blue in the morning (a shape's colours cannot change); on a rack and a post a dark bottle and a dead lamp are other blocks (tinted glass, a chain).

**Only a game can show:** the fights and whether warnings are long enough; whether creatures really follow over the bridges; being towed; the hunter's health given back after a fall from a freed ship; the song, and whether it tires; the sky under a shader pack; the red gate's wine-dark sky, darkness and the curtains of the time limit (the preview has no roll); the frame rate with four whales and a sea of 9,500 boxes; the guests, which need their mods.

**What the base lacks:** as in section 16; and the preview cannot be told a roll (red, twist, time left), so those skies cannot be looked at.
