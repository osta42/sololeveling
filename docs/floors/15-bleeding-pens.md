# Floor 15: The Bleeding Pens

Drakes, elite floor, level 174, 150 x 150 x 75 blocks. Elite: the Broodmother. Planned 2026-12-24; nothing built. Drawing: `15-bleeding-pens.svg` / `.png`. The owner accepted the name, idea, size and moment. Everything else is Claude's default, for the owner to change (section 11).

Places are written (x, z): x grows east, z grows south, (0, 0) is the middle of the floor. y 0 is the arena floor, where feet stand. The arena's own middle, called M, is (0, -10).

## 1. In one paragraph
The gate opens on a blue sky. It has clouds and a flight of white birds, and it is paint: a dome of plaster over a round stone floor, put there to keep the animals calm. Under it a black drake as long as a ship lies chained by all four feet, a glass tube running from each leg. Far behind her is a low wall of glass with a warm light in it. The hunter goes round by the mews, past winged drakes hanging in canvas slings, alive. They turn their heads away, as they do when somebody comes with the needle. Half-grown ones, wings bound in linen, fight like frightened dogs, and when they are beaten they curl up and sleep. Behind the glass wall are ten cradles, six with an egg, four empty. The hunter walks out to her from there. Every groove in the floor runs toward that glass and stops thirteen blocks short. She breaks one chain at a time and reaches farther each time. When the last one goes she does not turn on the hunter. She leaps for the sky, and strikes it, and it comes down in pieces, and there is rock behind it. Then she puts herself between the hunter and the eggs, and she has her fire back.

**The story, told by things only.** The king's violet is drakes' blood. On 13 it was dug from a dead one; here it is drawn from the living, a little each day, so they are kept fed, clean and quiet. The grooves say what she wants. The third claw of her left forefoot is broken short, as on the sill of the great cage on floor 4: she got out once, and was brought here.

**Pity without gore.** No wounds, no blood on the ground, no bodies. Violet is only ever in glass. Skin under the straps is rubbed bare, and old needle marks are small silver dots in a neat row.

## 2. Layout

| Area | Where | Size | Feet at y | For |
|---|---|---|---|---|
| Balcony | x -14..14, z 36..74 | 28 x 38 | 8 | Arrival, safe. Lift at (0, 66). Its north rail looks into the arena through the great arch |
| Stairs, west and east | x 14..30 each side, z 52..60 | 16 x 8 | 8 to 0 | Half steps, no jumps |
| South walk | x -56..56, z 36..48 | 112 x 12, 14 high, 6 under the balcony | 0 | Group 1 |
| West mews | aisle x -56..-46, pens x -74..-56, z -56..36 | 28 x 92, vault 22 | 0 | Main way. Five pens, 17 wide, 18 deep. Group 2 |
| East mews | mirrored | as west | 0 | Second way. Group 4 |
| Brood room | x -56..56, z -72..-56 | 112 x 16, 18 high | 0 | Group 3. The cradles from behind |
| Brood wall | x -20..20, z -56..-52 | 40 x 4, 10 high | 0 | Ten cradles behind glass on both sides |
| North gates | x -37..-27 and 27..37, z -56..-45, through the cut corners | 10 wide, 11 high | 0 | The only ways into the arena until the win |
| Arena | round M, x -42..42, z -52..32, corners cut at 45 degrees | 84 across | 0 | The elite |
| Painted sky | over the arena, rim at y 26 | 92 across | crown 62 | Closes the view upward |

- **The four bollards** stand round M at (-26, -36), (26, -36), (-26, 16), (26, 16): stone drums 3.4 across and 4 high, each with a chain, a tube and a tap. They are the only cover in the arena. The two southern ones are newer, thicker, and lean north: they have held the most.
- **Main way** (gold), about 230 blocks: lift, west stair, south walk, west mews, brood room, north-west gate, arena.
- **Second way** (grey): the same by the east. Darker, one lamp in two, and it has the keeper's bench and the way the casks go.
- **Way home:** at the win the bars of the south gate (x -5..5, z 32..36) sink: arena, south walk, stair, lift. 90 blocks.
- **Places to rest one's back:** the balcony, any open pen, the space between two pens' pillars, a bollard.
- **The great arch** in the arena's south wall, x -20..20, y 8 to 30, is barred, with `WALL` in the bars, so nobody shoots in from the balcony. No falls on this floor: the balcony has a rail, and `fallBelow` keeps its -5.

**From the lift door.** Near: the balcony rail and a canvas sling, empty, on its hoist. Middle, 76 blocks off: the drake, her folded wings 15 high, and four chains drawn tight. Far: a line of small warm lights low down, and over everything the painted sky. The eye goes to the sky first, then sees the brush strokes. At the rail one sees the grooves.

**The grooves.** Four abreast, 1.8 apart (floor 4's marks times 2.5), the left foot's third one half as long. About forty sets, all fanning **north** from M. The farthest end 13 blocks from the glass. There the stone is worn into a shallow bowl by her chin. This is where she lies when nobody comes.

## 3. Drawing
`15-bleeding-pens.svg`: plan, long section, the four drakes beside a hunter, how far she reaches with four, three, two, one and no chains, and the twist.

## 4. Materials and light

| Part | Blocks |
|---|---|
| Painted sky, crown to rim | `blue_terracotta` 6 rows, `light_blue_terracotta`, `light_blue_concrete`, `light_blue_concrete_powder`, then `white_terracotta` at the horizon; borders ragged by `Sculpt.hash`. Clouds `white_concrete_powder` and `calcite`, long and flat |
| Behind the sky | one layer of `dark_oak_planks` (lath), one of `deepslate`; seen only through the hole |
| Rim of the sky | `polished_blackstone` cornice, `waxed_oxidized_cut_copper` band; the lamps hide behind it |
| Arena floor | `polished_tuff` and `tuff_bricks` in rings; joints every 8 of `deepslate_tiles`; the drain at M a `waxed_oxidized_copper_grate` 6 across |
| Arena wall | `deepslate_bricks`, 16 flat ribs of `polished_deepslate`, up to y 26 |
| Mews | aisle `polished_andesite`; walls `calcite` to y 5, scrubbed, then `deepslate_tiles`; posts `stripped_dark_oak_log`; vault `tuff_bricks` on ribs |
| Pens | floor `packed_mud` with `hay_block` laid level in it; front bars carved |
| Brood room | `mud_bricks`, `terracotta`, floor `smooth_sandstone`; the only warm room |
| Runner | `red_wool`, 5 wide, lift to the balcony rail, `waxed_cut_copper` edges |

**This floor's own three:** painted plaster, buff canvas (slings, straps, swaddling), scrubbed white stone. **Accent: sky blue**, `#7fb8e6`. No other floor has blue light. Violet is in glass only. Orange `#ff9a3c` is only danger.

| Source | Where | Light |
|---|---|---|
| Cove lamps, `sea_lantern` behind the cornice | every 4 blocks round the rim, y 26 | 15, washes the sky from below |
| Unseen `light`, arena | every 7 blocks at y 5 | 11: no shadow, like an overcast day |
| Copper hand lamps on the pen posts | west all 10, east 5 of 10 | `light` 12 |
| Candling lamps under the eggs | 6 | `light` 9, peach `#ffcfa8` |
| Tubes | every second band | `light` 6 |

After the sky breaks, the cove lamps on the side of the hole go out (a third of the ring) and the arena light drops from 11 to 9. The ground must still read with shaders.

## 5. Carved models

| Model | Size | Count | Moves | Boxes |
|---|---|---|---|---|
| Hung drake in a sling, 3 poses: belly band, four feet just off the ground, wings folded and strapped, S line from the neck | 6 x 4 x 4 | 6 (pens W2, W3, W5, E2, E4, E5, counted from the north) | Breathes; turns its head **away** from a hunter within 9; sling goes down at the win | 260 |
| Pen front: bars, gate, hoist, chain | 17 x 9 | 10, in the hall's shape | - | 1,500 |
| Bollard with a ratchet, a brass tap, and the tube's collar | 3.4 x 4 | 4 | Tap handle; the ring jumps when a chain goes | 160 |
| Chain with the tube lashed to it, from bollard to her foot; links 1.2 long | up to 40 | 4 | Hangs, tightens, breaks | 28 bones each, 230 |
| Tap post for a garrison drake | 0.8 x 1.6 | 4 | Handle | 60 |
| Cradle with an egg, 2.1 high, in a brass ring over a lamp; ten in one shape | 40 x 7 | 1 | An egg may stir; the shadow in it turns | 700 |
| **The canvas mother:** a drake's head in stuffed canvas, button eyes, a feeding tube in its mouth, on a counterweighted arm | 3 x 2 x 9 | 1 | Nods slowly, still | 180 |
| Painted birds, eleven, all flying one way | 3 wide | in the hall's shape | - | 90 |
| The sky's broken piece: plaster slabs with paint on one side | 14 across | 1 | Falls, lies | 300 |
| Eyas asleep | 1.6 | 4 | Breathes; lifts its head at the end | 90 |
| Keeper's bench: sponge, bucket, folded canvas, tally slate, needles in a case, shut | 4 x 2 | 1 | - | 150 |
| Hall's fittings: arch bars, rail, lamps, tubes, cornice, casks | - | 1 | - | 2,600 |

In view at once: at most 38, 16 moving. About 9,500 boxes with the drakes (limit 24,000).

**The violet tube** is that of `06-pump-house.md`, 5a, unchanged. An S line from each hung drake drops into an M pipe in a floor groove along each mews, under a copper grate. The four from her bollards are M. All run to the drain at M, and one L main falls from there, straight down: hers does not wait for the pumps. A small rack of empty casks stands in pen E1, for what goes up to floor 6. When a tap is shut its line empties as 5a says.

## 6. Monsters
1.0 at level 174 is about **2,370 health and 21.6 damage** before armour (`Mobs`). The garrison's heaviest is 2.6 (56), under half of the king's 121. The elite's heaviest is 90, under three quarters.

**What all share.** Living hide, dark and glossy (`#1d2430`, blue on the edge, wing skin plum), **heads high**, four legs and two wings, and buff canvas straps with brass buckles. Not 13's grey wingless diggers. Not 17's: thin, gilded, on thrones. Eyes pale gold.

### The twist, Hoard Fury, reshaped: the line
In the game: "Hoard Fury. A drake that tears its line is furious. Shut its tap first." No Strength for all.
1. **On the line.** Every grown drake wakes with a glass line from its collar to a post with a tap. It cannot go farther than 14 blocks from the post. It is weak: it is being bled.
2. **It tears loose** at half its health. 20 ticks: it throws up its head, the line snaps, violet light runs down its throat. From then on its blows are 25% heavier, its rests a quarter shorter, it goes anywhere and uses its wings. Warnings keep their length.
3. **Or the hunter shuts the tap** (right click, or a blow, once). The line falls off by itself. The drake stands dazed for 3 seconds. Then it is loose, but **not** furious.

A small kindness pays. The Broodmother has four lines and four taps, and it holds for her too.

### Eyas (weak, 0.5), 4 of them: "they are only young"
- **Look.** 1.3 high, 2.4 long. Head and feet too large, stub horns. Both wings bound to its sides with linen, so it runs like a hen. A brass tag with a number, 7 to 10. From 30 blocks: a white bundle on dark legs.
- **Does.** Quick (0.32), in and out, keeps close to a grown drake. It has no line. At the first blow it takes, the Broodmother lifts her head, wherever she is in view, and her chains ring.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Nip | Head low, a hiss, 12 ticks | 2.2, 70 degrees | 0.6 (13) | 34 | Step back, or parry | Yes |
| Hop | Crouches, bound wings strain, 18 ticks, gold ring | leaps 5, at most 2 up, 1.6 round | 0.9 (19) | 90 | Step aside: it rolls on its back for 25 ticks | Yes |
| Call | Alone and under half: backs to a wall and squeals, 24 ticks | the nearest grown drake within 16 comes and stands before it, taking a quarter less for 4 s | none | 200 | Strike it before the call is out, or turn to the grown one | - |

- **Sounds.** Hiss, claws on stone, a rising chirp. **It does not die.** Beaten, it turns round twice, lies down with its nose under a bound wing and sleeps. The System counts it as down. It stays there, breathing, to the end.

### Tapped (soldier, 1.0), 3 of them: "watch its line"
- **Look.** 2.8 at the shoulder, 5.5 long, neck like a heron's, wings with a hooked thumb which it walks on. A square shaved on its neck, the collar there, the violet line trailing. From 30 blocks: a black S with a violet thread.
- **Does.** On the line it circles at the end of it (0.24) and comes in to strike. Loose, it opens its wings and skims.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Snap | Neck folds back, 14 ticks | 3.6, 50 degrees | 1.0 (22) | 40 | Parry: the head hangs for 30 ticks | Yes |
| Hook | Rises on one wing, the other thumb goes out, 18 ticks | 4.2, 140 degrees | 1.3 (28) | 70 | Parry, or step inside | Yes |
| Skim, loose only | Wings spread flat, dust streams back, 22 ticks, gold lane | 13 long, 3 wide, **at 0.6 to 1.8 above the ground** | 1.6 (35) | 130 | Off the lane; or parry: it ploughs in and lies 40 ticks | Yes |

- **Sounds.** Glass ticking on stone as it walks, a low rattle in the throat. **Dies:** folds its wings one after the other, lays its neck along the ground. Fades to fine dust, 30 ticks.

### Beater (heavy, 2.5), 1: "get under its wings"
- **Look.** 4.4 at the shoulder, 8 long, wings 16 across. It has torn out of its sling: the belly band and two hoist chains still hang from it. Barrel chest, broken horn. From 30 blocks: a black cross that opens and shuts.
- **Does.** Slow (0.19). It panics rather than hunts.

| Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|
| Downbeat | One wing goes up and stays there, canvas cracks, 24 ticks, an orange half disc on that side | 7, 180 degrees | 1.9 (41) | 60 | Go to the other side, or parry | Yes |
| Fall, on the line only | Leaps up, the line jerks it short, 30 ticks, orange disc | 4.5 round | 2.6 (56) | 150 | Out. It lies on its back 50 ticks and takes half as much again | No |
| Gale, loose only | Rears, both wings back, straw runs **toward** it, 28 ticks | 14, 70 degrees in front, for 40 ticks | pushes 10; 0.5 (11) if thrown against a wall | 150 | Behind a pillar, or under its chest. Afterwards it pants for 40 ticks | No |

- **Sounds.** Canvas in a storm, hoist chains, a wheeze. **Dies:** sinks, wings spread, then draws them in.

### The Broodmother (elite, 7.0, about 16,600)
**Look.** 9 at the shoulder, 15 to the peak of her folded wings, 38 from nose to tail, 56 across the wings. Long, low body, a narrow wedge of a head carried high: folded, she has the leaf outline of the bend on floor 4. Black, with silver scars where straps have been; the wing skin plum, and light shows through it. The harness: a buff girth as broad as a bed, four cuffs with a chain and a tube each, a muzzle bridle of brass, its jaw strap long since bitten through. Left forefoot: third claw from the inside broken at half. **She always leads with the left.** From 30 blocks: two folded sails and a pair of gold eyes above them. She is not cruel and never roars at the start. She looks at the hunter as at one more who has come with a needle.

**Phase one, chained: 100% to 50%.**
**The chain rule.** The middle of her body cannot be farther than **40** from the bollard of any chain that still holds. That one line gives all her ground, and it changes shape each time:

| Chains | Broken at | Which goes | Where she can now stand (measured from M) |
|---|---|---|---|
| 4 | - | - | 4 blocks any way |
| 3 | 88% | North-east | South-west too, 15 out |
| 2 | 76% | North-west | The whole south |
| 1 | 64% | South-west | The whole south and east; still 13 short of the glass with her jaws |
| 0 | 50% | South-east | Everywhere. The moment |

So there is always a safe side, it is always smaller, and the hunter can read it off the chains. When only the southern ones hold, the safe place is before her eggs.

**Breaking one** (`HEAVE`, 70 ticks, nothing skips it). She turns away from that bollard and throws herself forward three times. Each time the links ring higher and dust jumps from the stone. She pays the hunter no heed and takes a quarter more. From the second heave an orange strip 3 wide lies from the bollard to her foot. On the third the chain parts and whips along it: 1.0 (56), no parry. If that tap was open, the tube tears and she is **furious for 8 seconds**. If it was shut, she is not.

**Shutting her tap** (each once, while its chain holds). The tube goes dark. She stops whatever she does, lowers her head and looks at the hunter for **4 seconds**. She does nothing. The hunter may strike her or not; the game says nothing about it.

1.0 = 56 before armour. Heaviest: 1.6 (90). In phase one 1.1 is the most, so fury (77) keeps under 90.

| Phase | Attack | Warning | Reach | Damage | Rest | Answer | Parry |
|---|---|---|---|---|---|---|---|
| 1, 2 | **Two rakes**, left then right | Left shoulder drops, claws scrape, 18 ticks; the second 14 later | 11, 120 degrees, left side first | 0.7 (39), 0.8 (45) | 50 | Parry each; or go to her right, then her left | Yes |
| 1, 2 | **Bite** | Neck draws into an S, eyes fixed, 22 ticks | 16, 30 degrees | 1.1 (62) | 80 | Side step: the head lies at sword height 30 ticks. Parried: 50 | Yes |
| 1, 2 | **Tail**, if someone is behind | Tail lifts, scales rattle, 20 ticks | 15, 130 degrees behind | 0.7 (39) | 90 | Parry, or stand by a hind leg | Yes |
| 1, 2 | **Loose chains**: she stamps the feet that drag one | Foot goes up, chain slides, 26 ticks, one orange strip for each broken chain | strips 18 long, 2.4 wide, fanned 35 degrees apart | 1.0 (56) | 130 | Stand between two strips | No |
| 1 | **No fire**: she tries to breathe | Throat fills with violet, jaws open, 40 ticks | - | none: it gutters, she coughs smoke | 260 | She is open for 50 ticks. Learn the sign | - |
| 2 | **Fire**: the same sign, and now it comes | Throat fills, brighter, a rising hum, 40 ticks, orange fan | 26 long, 44 degrees, turning 1.5 degrees a tick for 40 ticks | 1.5 (84) once; ground burns 4 s, 0.28 | 220 | **Behind a bollard**, or at her hind legs. Never twice at the same bollard: it glows for 10 s | No |
| 2 | **Stoop** | Leaps, 24 ticks; her shadow follows a hunter 40 ticks; then it stands still, orange ring, 24 ticks | 6 round | 1.6 (90) | 260 | Out of the ring. She lies on her chest **50 ticks**, head down, takes a quarter more | No |
| 2 | **Gale** | Rears, wings back, dust runs toward her, 30 ticks | 20, 90 degrees, 40 ticks | pushes 12; 0.4 (22) against a wall | 240 | Bollard, or under her | No |

- **Always within a sword's reach.** On the ground her body is 8 wide and 7 high, and her head and tail can be struck too (section 10). She is in the air only in Stoop, 88 ticks, once in 13 seconds or more, and it always ends on the ground beside the hunter.
- **She never aims Fire, Stoop or Gale toward the glass.** A hunter who stands before the eggs is spared those three. There she comes with claws and jaws alone, rests a third shorter, and there is a wall at the hunter's back. Nothing can harm the eggs, not even a hunter.
- **Phase two, loose: 50% to 0.** She fights from the glass and comes back to it: after each Stoop she walks home. **Below a quarter** she stays within 16 blocks of it, flies no more, lays one wing over the cradles and fights with the other side. Loose chains, Fire 14 long, rakes and bite, rests a quarter shorter. She is tired, and it shows: her head hangs between attacks.
- **Shots** from beyond 24 blocks do a quarter: she folds a wing before them.
- **Three or four hunters:** Loose chains have one strip more, Bite takes the farthest within reach, and two shadows show in Stoop, one of them true: the one with the head.
- **Sounds.** Breath like a bellows, chain, and a low double note in the throat that the Eyases answer. A true roar only once: after the sky. **Death:** section 8.

## 7. The fight, minute by minute
9 to put down: 8 in the garrison and her. Aim: 7 minutes for one hunter of level 174. At most 4 of the garrison awake at once.

| Time | What happens |
|---|---|
| 0:00 | The sky, the drake, the lights. At the rail she opens one eye, and shuts it |
| 0:20 | **Group 1**, 3 Eyas (2 before the mob overhaul), under the balcony at (-20, 42). They hide behind each other. Wakes at 12 blocks |
| 0:50 | West mews. Hung drakes turn their heads away. **Group 2** at (-51, 8): a Tapped, its post at (-55, 8) before the open pen W4, alone since the mob overhaul. Room to learn the tap. Wakes at 14 |
| 1:40 | Brood room, warm and still. The canvas mother nods. The back of the cradles, four empty, numbered 7 to 10. **Group 3** at (0, -65): the Beater, post (0, -71), and a Tapped, post (14, -71). Wakes as soon as a hunter is in the room |
| 2:30 | **Group 4**, a Tapped and an Eyas from the east mews (51, -10), post (55, -10), come in by the east door when one of group 3 is left. Whoever took the east way meets 4 first and 2 comes |
| 3:10 | All eight down: the north gates rise. She lies with her chin in the worn bowl, facing the glass, so facing the hunter who comes out beside it |
| 3:20 | A hunter within 24 of her, or 10 s in the arena: she gets up (60 ticks). The gates let in, not out. **Phase one**, about 2 minutes: four chains |
| 5:20 | **The moment** |
| 5:30 | **Phase two**, about 1:45 |
| 7:15 | She goes to the eggs |

- **Nothing left over.** The gates open only when the garrison is down. If nobody is awake for 25 seconds and hunters are past the south walk, the next group comes to them; a Tapped or the Beater that has to come tears its line first. What gets nowhere for 6 seconds is set back at its post.
- **The room joins in** by the taps, the pillars and pens (cover from Gale), the bollards, and the chains themselves.

## 8. The moment: she breaks the last chain
**Trigger.** Her health reaches 50%. She cannot be hurt, nor can hunters, until second 10. The south-east tap changes nothing here.

| Second | Seen | Heard |
|---|---|---|
| 0.0 | One chain left, drawn as straight as a rod, from the south-east bollard. She faces the glass and pulls. The candling lamps flicker | A single link, singing, higher and higher |
| 1.6 | She stops pulling. Her head goes up. She looks at the sky | The singing stops. Nothing |
| 2.6 | She turns, takes the chain in her jaws, and bites. The last tube bursts in a spray of light | One dry crack |
| 3.2 | Violet runs up her throat and out into both wings, vein by vein. They open, 56 across, for the first time | A long breath in |
| 4.2 | She leaps. Straight up, toward the painted birds. Dust rolls out over the whole floor | Two wing beats, huge |
| 5.6 | **She strikes the sky.** It cracks from rim to rim. A piece 14 across bursts; blue slabs turn as they fall. Behind them is lath, and rock | A flat, dead knock. Plaster |
| 6.2 | A third of the light round the rim goes out | Glass |
| 7.0 | She comes down on her side before the brood wall. The ground jumps. Plaster falls round her like snow | The fall. Then small pieces, a long time |
| 8.2 | She lifts her head and looks at the glass. One egg stirs. She draws a wing in front of it | The low double note, twice, softly. From inside, very faint, one answer |
| 9.4 | She turns to the hunter. Her throat is lit to the jaw | **The roar** |

Falling plaster hurts nobody: it is light, and drawn. The slabs vanish into dust where they land, but for five flat ones near M, 0.2 high, that stay, sky side up. No camera is taken. If a hunter looks elsewhere the shadow and the knock turn them. With distortion effects at 0% nothing shakes.

**The end.** At 0 her fire goes out like a lamp turned down. She turns from the hunter and **crawls toward the glass**, at most 5 seconds, over any distance up to 35 blocks. She curls round what she can reach of it, lays her chin on the sill and folds one wing over. Then her eyes close. The gold goes from her last. She does not turn to dust while a hunter is there: a prop in the same pose lies there from then on, still, and the eggs' lamps shine through the wing. The win counts from the moment she falls. After it, over 8 seconds: all taps shut one by one, the tubes go dark, six slings go down and six drakes stand on their own feet, and the four Eyases lift their heads and look the same way. As the hunter leaves by the south gate, one egg rocks, once. Nothing explains it.

## 9. Sound and air
- **Background.** Large, soft and quiet, like a stable at night: slow breath from six places, straw, a hoist chain, water in a bucket. Glass ticks once every 40 ticks along the lines. No birds are heard, though the sky has some. After the win the ticking stops.
- **Music.** None until the first chain breaks; then low strings, one voice fewer with each chain; at the sky, silence; phase two, all.
- **To start from.** Heave: `block.chain.place` at 0.5 to 1.2, `block.anvil.land` at 0.5 for the break. Wings: `entity.ender_dragon.flap` at 0.6, `entity.phantom.flap` for the Tapped. Voice: `entity.sniffer.idle` and `entity.warden.heartbeat` low, roar `entity.ravager.roar` at 0.5 under `entity.ender_dragon.growl` at 0.6. Sky: `block.decorated_pot.shatter` at 0.5, `entity.generic.explode` at 0.5. Fire: `entity.blaze.shoot` at 0.5. Eyas: `entity.fox.sniff`, `entity.parrot.ambient` at 0.6. Tap: `block.copper_trapdoor.close`.
- **Particles.** Motes in the blue light, straw dust in the mews, steam at the nostrils. After the sky: plaster dust, thinning over a minute. At most 80.
- **Fog.** Pale blue-grey, 0.10, 0.12, 0.15, from 60 to 200. After the sky darker and violet, 0.07, 0.06, 0.10. In the brood room warm, 0.11, 0.08, 0.06.

## 10. Building notes

| Blocks | About |
|---|---|
| Floors, two thick, balcony, stairs | 44,000 |
| Outer walls, mews walls, pens | 38,000 |
| Arena wall and arch | 14,000 |
| Sky, lath and rock behind, about 11,000 each | 33,000 |
| Vaults of mews, walk, brood room | 17,000 |
| `light` and barriers | 5,000 |
| **All** | **151,000** of 250,000 |

**On the base.** `Floor15` (room, blocks, fight), `Floor15Mobs`, `Floor15Mother`, `Floor15Shapes`, `client/Floor15Art`. Room x -75..74, y -10..64, z -75..74. `entry()` (0, 8, 66), `heart()` (0, 0, -10). `ownTwist()` true. The Broodmother is a `FloorMob` with a purple bar; stats 7.0, 2.6, 0.2.
- **Phases:** `form(1..5)` is chains broken plus one. She overrides `floorHealth()` with the next threshold and `spent()` with `HEAVE`, or the moment at 50%. No hit skips a chain.
- **Numbers:** rakes, Bite, Hook, Downbeat `swing` (Tail turned about by the class). Strips and lanes are rows of `mark`, 2 apart, all going off on one tick; the drawn strip hides the circles' joints. Taps are `stage.prop` with `touched`.
- **Gates** are open in `build`, so the check can walk to her. `begin` shuts them with `WALL` and a drawn gate, puts the hole in the sky back and the lights on.
- **Sky's hole:** 14 across, about 190 blocks, 40 a tick through `stage.level.setBlock`.
- **An Eyas's sleep:** it goes at `dying()` 30, and a prop in the last pose takes its place in the same tick. The same for the Broodmother.

**Hard parts**
1. **Striking a long animal.** One body box, 8 x 7, is not where her head is. Give her parts (`PartEntity`, as the game's dragon has) for head, neck and tail, in her own class, each handing its blow to her. Check early that skills and arrows find them. If they do not: Bite pulls her body 6 forward, so that the box comes to the hunter.
2. **Moving her.** No path finding at 8 wide. The arena is empty but for four drums: move by hand, slide round them, clamp by the chain rule, x within 34 of M and z -36 to 24 on the ground. Hunters inside her box are eased out sideways, never lifted.
3. **Chains.** A hanging curve of 28 links between two points, worked out on the client; its slack is 40 less the distance. A broken one trails from the foot over her last 20 positions.
4. **The moment's leap.** Moved by hand along one curve, y 0 to 44, the same on both sides from `acting()`. The shape's reach is 40: say so in `reach`.
5. **The sky.** It must read as paint from the balcony and as sky for one second first. Look at it before anything else, plain and with shaders; no `glow`, only the cove lamps.
6. **Violet fire.** `patch` burns orange or green. Draw her own violet particles and count the burn in her own class.

**Order.** 1 the hall in blocks, the sky, pictures. 2 mews, pens, hung drakes. 3 Eyas, Tapped, taps. 4 Beater, brood room, gates. 5 the Broodmother on four chains: chain rule, rakes, Bite. 6 heave, loose chains, her taps. 7 the moment. 8 phase two. 9 the end. 10 the canvas mother, bench, sound. **If the night is short,** leave out Gale of both, the second shadow and the canvas mother. Never the sky, the chain rule or the end.

**Views:** lift door; balcony rail; a hung drake; brood room; the grooves from the north-west gate; each drake in each attack; her at 4, 2 and 0 chains; the moment at seconds 3.2, 5.6 and 8.2; the last quarter; the end; from y 50 under the sky.

**To check in the batch:** she cannot reach the glass while a chain holds; no blow passes a threshold; both ways round win; the floor can be won with no tap touched; Fire is stopped by each bollard; a hunter in the air or behind the glass is not hit; nobody is under her when she lands but by their own fault; a hunter who comes late gets in; 100 frames a second from the rail.

## 11. Choices made
1. **A painted sky,** the great thing of this floor, and the moment is that she believes it. Sky blue is its colour.
2. **All she wants is the eggs.** The hunter learns it from the floor before the fight, and walks out to her from beside them.
3. **The chains are the fight.** One rule decides where she can reach. They break at 88, 76, 64 and 50%.
4. **The taps:** shut one and the drake is not furious; shut hers and she stands still for 4 seconds. The other way: no kindness, only a harder fight.
5. **The young do not die,** they fall asleep. Their numbers match the empty cradles. Can be made harsher, or the numbers left out.
6. **She dies.** The other way: she only falls asleep too, round her eggs. Easy to change, a different story.
7. **Three kinds, 8 in all, and her:** Eyas (an old word for a hawk taken from the nest), Tapped, Beater. Names are placeholders. Health 7.0, heaviest blow 90.
8. **Fire fails in phase one and works in phase two.** The sign is the same.
9. **Six drakes hang alive in slings** and cannot be fought or freed. They are let down at the win.
10. **The thread to 4:** the broken claw, leading with the left, the leaf outline, and claw marks 2.5 times as large. Never said aloud.
11. **One egg rocks at the end.** Nothing follows from it unless the owner wants it to.
12. **Her violet falls straight down** to the king; only the others' goes up in casks to floor 6.

## 12. Mob overhaul (2026-12-25)
Follows `docs/MOB-OVERHAUL.md`. Built and compiled; **not played, not tested, no pictures taken**. Where this section and section 6 differ, this one counts. Code: `Floor15Mobs`, `Floor15Mother`, poses in `Floor15Rig`.

**Eyas**
- **Pull down** (new): every young one near a hunter (two to four) runs to its own side of them, low, for 20 ticks behind a gold ring, then all spring. Each bite that lands (0.5) makes it cling. When at least two cling, one holds the hunter to the ground: 34 ticks with three, 24 with two. Then all tear at once: 1.4 and two Bleed with three, 1.0 and one Bleed with two. A parry sends that one rolling on its back. A friend's blow on the holder frees the hunter. **Alone, strike them:** a clinging one that is hit falls off, and one by itself cannot hold anybody.
- **Up and back** (new): it springs onto a ledge 1 to 3 blocks up, or, where there is none, hangs on a wall by its hind claws, screams, and comes down inside a gold ring (0.9, can be parried). The mews have few ledges, so it is mostly walls. Blocks that players put down count as ledges.
- The Eyas numbered 9 moved from group 2 to **group 1**, so three meet the hunter at the start. There are still four, and nine to put down in all.
- Hop reaches 2.1 round instead of 1.6; the ring is drawn as wide.

**Tapped**
- **Spill** (new): it throws its neck and the blood at its collar flies: three orange rings, 16 ticks (0.6), then violet pools that burn for 4 seconds (0.15 every 12 ticks, one Burn). Only on the line or furious. A torn collar also drips a small pool every 2 seconds as it walks.
- **A drake whose tap was shut neither spills nor drips.** The kindness pays a little more.
- **Swing** (new), on the line only: it leans on the glass and runs a bow round its post through where the hunter stood (1.2, can be parried: it ploughs in). Both edges of its path are drawn in gold for 16 ticks. It does not begin if a wall is in the way. It throws hunters outwards from the post.
- After a blow it draws off and goes round the hunter at 5.6 blocks, the other way each time. Hook leaves Bleed.

**Beater**
- **Snatch** (new), loose only: rears with both forefeet open for 22 ticks behind a gold fan, 5.2 long. If it lands (0.6), it carries the hunter up for 2 seconds, about 8 blocks or as high as the vault allows, over another hunter if one is within 14. Then it lets go. The hunter lands for 1.2, and whoever is within 2.4 is hurt too; an orange ring shows where. A parry, a friend's blow or a stagger prevents it. A second jump just above the floor breaks the fall.
- **Over your head** (new): crouches 16 ticks, flies over the hunter and comes down behind them in an orange ring 3.4 wide (0.9), already turning. On the line too, if the line is long enough. Not where the roof is too low.
- Between blows it goes round at 6.8 blocks.

**The Broodmother**
- **Lash** (new): whoever stays behind her for 2 seconds gets the tail low along the stone, from one side to the other (0.8, after 25 ticks) and back (0.9, 18 ticks later). 17 long, 170 degrees; both can be parried. It takes the place of the general kick. The old Tail stays, and now answers anyone behind her, not only the nearest.
- **Turning round** (new): she looks over her shoulder at the hunter she has left alone longest (more than 10 seconds), then whips round to them in about a second, and her next attack is theirs. Alone, she does it to a hunter at her back who is too far for the tail, or while the tail rests. The turn itself hurts nobody.
- She fights the hunter chosen for each attack, no longer always the nearest. **Stoop** goes to whoever stands farthest off, unless they stand before the eggs.
- Bite leaves Bleed, Fire leaves Burn.

**Numbers**, since every creature's usual blow rose:

| Attack | Was | Now |
|---|---|---|
| Beater, Fall | 2.6 | 1.6 |
| Beater, Downbeat | 1.9 | 1.5 |
| Tapped, Skim | 1.6 | 1.4 |
| Tapped, Hook | 1.3 | 1.2 |
| Burning ground, hot bollard | 0.28 | 0.15 |

- Fury still adds a quarter, but no single blow goes above 1.6.
- Fall and Stoop are true areas now: a third wider (6 and 8 blocks), the whole blow only in the inner half, a splash outside. Their rings are drawn that wide. Fans, strips and lanes keep their size: they show exactly what hits.
- All pushes use `Fight.throwBack`. The wind of both Gales stays its own push, and so does easing hunters out from under her.

**To look at when playing:** whether a hunter hangs well under the Beater's claws; whether the young sit right on a wall and not in it; whether the Tapped finds room for its swing; whether the Broodmother's quick turn is too quick for someone alone.
