# Gate e1: The Last Lamp
Rank E. Lord: Wick, the Lampkeeper. 62 x 62 x 74 blocks, of which hunters use a ring and a deck 52 across. Planned 2026-12-26. Drawing: `e1-last-lamp.svg` / `.png`. Look: `docs/shots/gates/worlds/e1-last-lamp.png`. The idea, the twist of the fight and the ending come from `README.md`. Everything else is Claude's choice, for the owner to change (section 13).

**How to read the numbers.** Places are (x, y, z) from the middle, which is the lamp itself: x grows east, z grows south, y 0 is where hunters' feet are at the way in. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level. "Share" is what a blow is given as `power(share)`.

## 1. In one paragraph
You stand on the gallery of a lighthouse at night. There is no sea, only fog, flat and pale to the horizon, with the masts of ships standing in it that never came in. Above you a great lamp turns under a copper dome, and two arms of amber light go round and round over the stones. High on the lamp's own balcony somebody very tall walks round with it, a flame burning through his hat. Then hands come over the rail. You strike, and your blade goes through grey air. The light comes round; the thing stands there in its real colours, solid, surprised. Now it can be hurt. So you learn to walk with the light. When the rail is quiet the keeper comes down. He will not let the lamp go out. When he falls it does, slowly, pointing east; and exactly where it pointed, the sun comes up. The fog sinks, and there was a sea there all along, quite calm, and the ships are coming in.

## 2. The one rule
**What the fog made can only be hurt in the light.** This holds for both creatures and for Wick.

- The light is two arms, opposite each other, each 48 degrees wide, turning about the lamp. They reach over everything: gallery, deck and the fog outside.
- An arm begins at the lamp's drum (4.2 from the middle) and has no end. It has no shadows: what stands behind something is still in the light. So a hunter never has to guess.
- **One sum decides.** `GateE1Light` holds the angle, speed and width in one number that goes to every client. The server asks it whether a creature stands in the light; the client draws the light from the same number with the same code. What is drawn is what counts. A creature is in the light as soon as its body touches the edge.
- **How it looks:** the stones under an arm are lit in their own colours, three times as bright as beside it, with a bright line on each edge; a thin wall of light stands on each edge from the ground up to the lens; a bright core goes out from the lens to the horizon. Where an arm crosses the fog outside, the fog glows. It can be read from every place on the tower, and one can see it coming.
- **How they look:** in the fog, blue-grey shapes with pale eyes, trailing mist. In the light, their real colours, bright. The change is at once and at the same tick on which they can be hurt. The first time in a while that light finds one, it flinches for 14 ticks.
- A blow that finds only fog makes a dull sound and a puff of mist. The first three times a line says: "Your blade finds only fog."
- **Walk with the light.** Before the Lord an arm needs 24 seconds for a turn: 5.5 blocks a second at the gallery, so a hunter can run along in it. On the deck it is a slow walk.
- **Six storm lamps** on posts, four on the gallery and two on the deck. Use or strike one: it burns for 14 seconds and lights a ring of 4.5 blocks, drawn and counted in the same way. Then it cools for 16. In its last two seconds it flickers.

## 3. Layout
| Area | Place | Size | Ground | For |
|---|---|---|---|---|
| A The landing | (0, 0, 21) | 7 across | 0 | Way in. A barrel hoist, coils of rope; the lamp straight ahead and above |
| B The gallery | ring, 16.5 to 25.5 from the middle | 9 wide, 51 across | 0 | The whole first fight. Rail outside, the deck's wall inside |
| C The lamp deck | round, to 16.5 | 33 across | 4 | Wick's ground. A compass rose in the paving, a rail round it |
| D The lamp | drum 4.2 wide, dome at 28 | 26 high | 4 | The one great thing. Not to be entered |
| E The keeper's balcony | round the drum, 4.2 to 6.4 | | 10 | Only he walks here, until he comes down |
| F The boat ledge | outside the rail, five steps down | 5 x 6 | -4 | Hidden. Nothing marks it |
| Below | shaft, rocks, cottage, jetty | to 30 out | -41 | Seen only in the ending |

- **The way:** from the landing round the gallery to a stair, up to the deck. No jump is needed anywhere.
- **Falling:** a rail 1.5 high stands everywhere. Who gets over it falls into the fog and is set back at -7 for a tenth of their health. The boat ledge is the only ground below 0.
- **From the way in** one sees, near: the rail of the deck and a storm lamp; then the lamp, turning, with Wick against the glass; far: fog, masts, stars.

### Two arrangements
| | 0, The Long Way Round | 1, The Two Stairs |
|---|---|---|
| Stairs to the deck | one, 5 wide, in the north | two, 3 wide, in the west and the east |
| Storm lamps, gallery (degrees from south, to the east) | 50, 130, 230, 310 | 40, 145, 215, 320 |
| Storm lamps, deck | 90, 270 | 45, 225 |
| Boat ledge | in the east | in the west |
| Bell and signal mast | bell west, mast north-west | bell east, mast north-east |
| The light turns | with the clock | against it |
| Creatures hang | wide apart, most in the north | most by the two stairs |

## 4. Materials and light
Nearly everything is Minecraft blocks.
- **Tower:** calcite and smooth quartz as limewash, diorite where it is worn, bands of red nether brick, polished deepslate at the foot of the drum. Under the gallery three steps of corbels, dressed with weathered cut copper.
- **Paving:** polished andesite, stone bricks, a few polished deepslate, kept dark so the light has something to do. On the deck a rose of eight points in calcite with a ring of cut copper.
- **Copper:** dome, eaves, edges and posts in waxed weathered and oxidised copper, all waxed.
- **Rails:** dark oak fence between posts of polished blackstone wall with a lantern on every sixth.
- **Below:** andesite, tuff, stone and moss; a cottage of calcite with a dark oak roof and one lit window.
- **Light:** the lamp; small lanterns, turned low; the storm lamps. The gate's light colour is blue-grey and never black, so the ground can be read between two arms.
- **Accent:** amber, `0xFFC860`. **Warnings: crimson, `0xFF3048`**, because amber is the light and must mean only "here it can be hurt".

## 5. Carved shapes
| Shape | Boxes, about | Moves |
|---|---|---|
| `hall` | 900 | Ships far out in the fog (sway; come in at the end), flags, chains, the boat, gulls |
| `beam` | 330 | The lens: turns with the light. The light itself, the fog and the sea are drawn here |
| `storm` | 40 | A storm lamp's head: dark, burning, cooling |
| `gate` | 60 | The grating before a stair: sinks when the way opens |
| `wick`, `wicklit` | 420 each | Wick; also as a thing, on the balcony before he comes down |
| `deckhand`, `deckhandlit` | 130 each | |
| `rower`, `rowerlit` | 190 each | Boat, oars and man |
| `night` | 30 | The little lamp on the boat ledge |
| `oil` | 20 | Burning oil (red gate) |
| `sweep` | 1 | Marks the sector of the Burning Glass |
| `hat` | 40 | What is left of him |

**Clear light in this base:** carved shapes are always solid. The arms, the fog and the sea are therefore drawn by this gate's own art, as plain coloured faces, while its things are drawn. No shared file is changed for it.

## 6. Creatures: eight for one hunter
Five Deckhands and three Rowers. Both hang outside the rail in the fog until their turn. At first three come; when two are down four may be there at once, and at the end five (two more for each hunter more). Whoever hangs nearest to a hunter comes first.

### The Deckhand: takes hold and pulls
**Look:** 2.1 blocks, a wide low hat, long arms that reach the knees, a tattered coat; a coil of rope. In the light: tarred blue coat, a red neckerchief, skin like tallow. **Numbers:** health 0.7, damage 1.0, speed 0.25.
**Moves:** climbs over the rail, hands first. Two press at a time; the others go round their hunter at 6 blocks, spread out, and prefer places outside the light. After a blow it steps back.

| Attack | Warning | What | Share | Answer |
|---|---|---|---|---|
| Cold Hand | 13 ticks, arm drawn far back, an arc on the ground | A long slap, reach 2.7, 100 degrees; leaves Frost | 0.6 | Parry, or step back |
| Heaving Line | 18 ticks, a rope swung overhead, a strip on the ground, 4 to 10 blocks | Whoever is first in the strip is pulled 4 to 5 blocks towards it: out of the light | 0.4 | Parry, or step aside. It stands 22 ticks with an empty line: hit it |

### The Rower: circles, rams, runs aground
**Look:** a rowing boat 4 blocks long, sailing on air, and one man in it, who is grey to the waist and boat below that. In the light: green paint, a white line, a yellow oilskin. **Numbers:** health 1.0, damage 1.1.
**Moves:** rows round the tower outside the rail, over the fog, until it is abreast of its hunter.

| Attack | Warning | What | Share | Answer |
|---|---|---|---|---|
| Ram | 26 ticks: it turns its bow, a bell, a lane on the ground right across | Straight over the rail and along the lane, 2.4 wide; throws whoever it meets | 1.2 | Step out of the lane; or parry, and it runs aground at once |
| Oar | 14 ticks, oar drawn back | Only aground: reach 3.2, 150 degrees | 0.8 | Parry or step back |

**Aground:** after a ram it lies on the stones. It cannot get off before the light has passed over it (or 11 seconds). Then it is hurt a quarter more. That is its opening, and it always comes.

**Together:** the lines pull hunters into the lanes, and out of the light. **Dying:** in the light they come apart into mist from the feet up; the hat falls last.

## 7. Wick, the Lampkeeper
**Look:** 3.7 blocks to the brow, 4.6 to the tip of his flame. A candle in a coat. The body is tallow, run down and grown wide at the foot, where it stands in a pool of itself; no legs, he glides. A dark oilskin with three capes and an ochre lining. A beard of wax, two hollows with light in them. His own flame has burnt through the crown of his hat. In his right hand a lamplighter's pole, longer than he is, with a brass bell to put flames out. Shears, keys and an oil can. From 40 blocks: the brim, the flame, the hook of the pole.
In the fog he is a grey shape like the others, but his flame can always be seen.
**Numbers:** health of a rank E Lord (10), damage 1.6, speed 0.25, thrown distance 4 (the deck is small).

**Before:** he walks round on the balcony with the lamp and wipes the glass. **He comes down** when the way is open and a hunter comes up: he looks, steps off, and lands north of the lamp.

| Attack | Warning | What | Share | Parry | Answer |
|---|---|---|---|---|---|
| The Long Pole | 18 ticks, pole drawn round behind him, arc on the ground | A sweep, reach 4.6, 150 degrees; one time in three a second one back, 14 ticks later | 1.0, then 0.6 | yes: he staggers for 24 ticks | Parry, or go inside or outside its reach |
| Snuff | 24 ticks, the bell lifted high; a ring 2.4 wide where the hunter stood | The bell comes down. It puts out any storm lamp under it | 1.4 | no | Leave the ring. The bell sticks for 44 ticks: the first opening, he is hurt a quarter more. Lure him into it where the light will be |
| Burning Glass | 38 ticks: he hooks the lamp's chain, the light stops, goes thin and red; a sector of 120 degrees is marked in crimson | The thin beam sweeps through the sector once, in 44 ticks. Leaves Burn | 1.3 | no | Run out of the sector. While he holds the chain his own flame lights him: 6% of his health breaks his hold, and nothing comes |

- **After the Burning Glass** the light opens again exactly on him and stands still for 70 ticks, while he hangs on the chain. This is the great opening.
- **For a party:** the sector is laid round the hunter who is farthest away. That one leads the beam off, the others break his hold. One hunter alone runs, and has the great opening.
- **Below half health** the lamp turns half again as fast.
- He never puts the great lamp out, and never fights with it dark.
- **Dying:** he lets go of the pole, straightens, and goes down like a candle: the coat sinks, the flame last. The hat stays.

**Red gate (a second phase):** he trims his own wick with the shears; the flame turns white, the lamp turns the other way and faster. New: **Lamp Oil**, 20 ticks, three flasks in a fan (share 0.8, can be parried); each leaves burning oil 2.2 wide for 6 seconds, which hurts to stand in, and gives light. (A rank E gate never rolls red today; the phase is there if the owner changes that, and for the test run.)

## 8. The fight
Rank E can roll only the purge, and no twist.

| Time | What |
|---|---|
| 0:00 | The landing. Fog horn, far off. Nothing for 4 seconds: time to look up |
| 0:05 | Three Deckhands climb over the rail. The first blow finds fog; the light comes round |
| 0:50 | The first Rower rams across the gallery |
| 2:30 | The eighth is down. The gratings sink. On the balcony he has stopped walking |
| 2:45 | On the deck. He steps off |
| 3:05 | First Burning Glass. After that one about every 25 seconds |
| 5:00 | He goes down |

Hunters who dig: the gratings, the drum and the storm lamps' posts cannot be dug. The rest may be.

## 9. The ending, second by second (13 seconds)
| Second | Seen and heard |
|---|---|
| 0 | He lets go of the pole. The light slows |
| 0 to 2 | It drifts on until one arm points east, and stands still. The other fades |
| 2 to 4 | The last arm grows thin and goes out: a long hiss, a thread of smoke. The storm lamps and lanterns go out, one after another. It is dark blue, and quiet for the first time |
| 4.5 | A grey line in the east, just where the arm pointed |
| 5 to 9 | The fog sinks. First the masts have hulls; then the tower has a foot, with rocks, a cottage, a jetty. Under it all lies the sea, quite flat |
| 7 | A ship's horn. Another answers |
| 7 to 13 | The sun comes up. The ships move, sails full, all towards the harbour. Gulls |
| 13 | The chest rises north of the lamp |

Nothing hurts from second 0 on. The sea stays for as long as the hunters do.

## 10. The thing to find
A gap in the rail, on the side where nobody has to go. Five steps lead down outside the wall to a ledge, just above the fog. There hangs the keeper's own boat, rigged and ready, with a packed bag in it: he once meant to leave. Beside it burns a very small lamp. Put it out (use it or strike it), and the boat's rope runs loose: one piece from the gate's chest table. In the ending that boat is on the water, on its way home, empty.

## 11. Sound, air and stone
- **Sound** (the game's own, tuned): a fog horn every 25 to 40 seconds, a goat horn played very low; the lamp's gear, a soft grinding that goes faster with the light; wind; a bell for the Ram; a bowstring and rope for the line; for Wick, wax and fire, and a brass bell for his Snuff.
- **Air:** wisps drift over the rail; the fog's top moves in slow swells at -9. Fog colour is that of the horizon.
- **Sky:** deep blue, many stars, a thin haze on the horizon; at the end grey, rose, gold.
- **The gate stone:** a ring of calcite and copper, 5 blocks tall. Fog runs out of it along the ground, and every few seconds an amber light goes round inside it.

## 12. Building notes
- Blocks: about 25,000 (limit 60,000). No falling blocks, no fluids: the sea is drawn.
- Order: light and its sums; place; walk check; shapes; creatures; Wick; art; ending.
- Hard parts: the light on the ground must follow every step and stair (it is cut out of the blocks' own faces, once worked out for each arrangement); the Rower must clear both rails; nobody may be left hanging outside.
- Checks without a game: both arrangements walked, all hanging places and lanes free; server's and client's light compared at many thousand points; every shape and pose drawn.

## 13. Choices made, for the owner to change
1. The rule holds for the Lord too, and light casts no shadows.
2. Two arms, not one: a wait of 12 seconds at most, usually far less.
3. Storm lamps, so that waiting is never the only thing to do.
4. The light only ever helps, except in the Burning Glass, and then it is thin and crimson.
5. Warnings are crimson.
6. Wick is a candle, not a man; he is seen from the start and comes down late.
7. No line is spoken. The only words are "Your blade finds only fog."
8. The sun rises where the lamp last pointed.
9. The hidden thing is a boat he never used.
10. A second phase for red gates, though rank E does not roll them now.

## 14. What was built, and where it differs
Built whole, 2026-12-26: `GateE1*.java`, `client/GateE1Art.java`, `client/GateE1Glow.java`, `assets/gatee1/`.

**Size:** 21,500 blocks (of 60,000), 5,145 boxes (of 24,000).

**Differs from the plan**
- **Gratings** are real iron bars that break away row by row. There is no carved `gate`.
- **Rail lights** are candles, so that they can go out one after another in the ending. The posts are blackstone walls.
- **Light on the stones** is about two and a half times as bright as beside it, not three: white walls burnt out.
- **Burning oil** hurts within 2.2 blocks and lights 3.2.
- **The last turn** of the lamp takes 62 ticks and its going out 28 (planned 50 and 40): it must reach the east from any angle.
- **If Wick is torn from the chain** by anything, the light opens on him for 2 seconds and turns on.
- Iron bars, chains, candles and lanterns are not brightened by the beam: their outlines are not their pictures.
- The hold and the hunt are never rolled at rank E. A trial that asks for them gets simple waves of Deckhands, and Wick on open stairs.

**Checked without a game** (a copy of the preview tool of `claude/gate-preview`, with the light added)
- Both arrangements: FloorCheck without a fault; heart, chest and all eight creatures reached on foot; nobody hangs in a block; from every angle round the tower a Rower has a free lane.
- The light: 19,045 places on both floors in 40 states of the lamp. The light drawn and the light counted were the same at every one.
- Begin, opening, Lord, red phase and ending ran without an error in all three clears, plain and red: every candle goes out, and the lamp stops within a degree of east.
- All views, creatures, things and poses drawn and looked at.

**Only a game can show:** the fight and its numbers and length; the climb over the rail and the ram in motion; the light under shader packs, and its cost in frames; how the fog meets water and particles; sounds; whether the crimson is read in time inside the amber.
