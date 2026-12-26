# Gate d1: The Kiln Village

Rank D. 88 x 88 x 52 blocks. Lord: **The Potter**. Planned 2026-12-26. Drawing: `d1-kiln-village.svg` / `.png`. The look comes from `docs/shots/gates/worlds/d1-kiln-village.png` (`tools/GateConceptD1.java`). All below is Claude's default, for the owner to change (section 16).
**How to read the numbers.** Places are (x, z) from the middle: x east, z south, y 0 at hunters' feet. 20 ticks are a second. Health is in ordinary monsters of the level. Power is the share given to `swing` or `mark`: 1.0 is that creature's usual blow. Mark radii are the numbers given to `mark`, which lands a third wider.

## 1. In one paragraph
A village stands in the pit its clay came from. Everyone in it is dead, and the Potter has made them all again. They wait in rows on the steps of the pit, unfinished, thumb marks for eyes, and their heads follow the hunters. The kilns have never been let go cold, so the rain above has never been able to fall. The hunters come through the lanes between white cottages and bottle kilns. The clay people get up. Cut them and they close again. But one stood too near a kiln: it hisses, turns from grey to orange, cracks, and goes to pieces at a blow. From then on the hunters know. In the Yard sits the Potter on a stone wheel that runs like a top, with a kiln's chimney for a hood and a cutting wire between two great hands. When the Potter falls the fires go out one by one. Then it rains, and the dead are let go back to earth.

## 2. The rule of the place: wet heals, baked breaks
Every creature of clay is in one of three states. It is seen in four ways at once, so nobody needs to read anything:

| | Wet | Drying | Baked |
|---|---|---|---|
| Colour | dark blue-grey, pale wet glints | dull buff, no glints | bright orange, cracks that glow |
| Shape | sags; drops fall from hands and elbows | stiffens | upright, sharp edges, a hand gone |
| Air | drips | steam, more and more | sparks from the cracks |
| Sound | squelch, slap | hiss, rising | clink at each step, like crockery |
| A hunter's blow | 0.55 of it counts | all of it | 2.2 times |
| Left alone for 2.5 s | closes up: 6% of its health a second | no | no |
| How it fights | slow, long arms, holds on, sinks and comes up behind | the same | fast, sharp, leaves Bleeding |

**The kilns bake.** The ground before each mouth is a round of fired orange tile, 11 blocks across, against the brown mud of everywhere else: that is where the heat is. Clay that stands on it dries in about 1.5 s and is baked in 3 (crocks 4). It loses heat again at a quarter of that pace.

**No exact footwork.** They come at whoever they fight, so a lone hunter only has to stand on the tiles and let them come. The rounds lie across the way: nobody can miss one. And each kiln has a **damper**, an iron lever beside its mouth: a click or a blow opens it, the kiln breathes out for 2 s, and all clay within 9 blocks before it is baked at once. Ten seconds later it can be used again; its fire is low until then. The breath never hurts hunters. Any fire of the hunters' own dries clay too.

**Broken crockery flies.** A baked one that breaks throws its pieces 2.6 blocks: baked neighbours lose 40% of their health and may go too, wet ones lose 10%. It never hurts hunters.

## 3. Layout
Same for both arrangements: the Cut, the pit, the Yard Gate, the Yard, the Mother Kiln.

| Part | Where | What |
|---|---|---|
| The Cut | x -4 to 4, z 30 to 40; entry (0, 35) | A slot through the south face of the pit, banded clay on both sides. The first look: over the roofs stand three bottle kilns and, behind them, the Mother Kiln, 36 high |
| The village | x -29 to 29, z 3 to 31, height 0 | Lanes of mud and packed mud between six cottages, two small kilns, drying racks, stacks of ware |
| The Yard Gate | x -3 to 3, z -1 to 3 | A gap in a wall of mud brick with crocks on it. In a purge it is stopped up with wet clay until all are down; then the clay dries, cracks and falls |
| The Yard | circle of radius 19 round (0, -18), height 0 | The Lord's ground: mud, a stone kick-wheel laid in the middle, three kilns at the rim. The middle, 8 blocks across, is out of all heat |
| The Mother Kiln | (0, -37), radius 8, 36 high | Its mouth, 5 wide, looks south into the Yard |
| The pit | all round, steps 3 high | Banded terracotta, 9 to 18 high. On the first three steps of the Yard, some 70 people of clay |

**Arrangement 0, the Row.** One lane bends through the village: from the Cut west, north past the first kiln, east to the Gate. Kiln A (-21, 18) looks east across the lane, kiln B (12, 9) looks west across the way to the Gate. Second way: by the drying green in the east. Yard kilns at (-17, -8) and (17, -28).

**Arrangement 1, the Round.** Two kilns stand back to back in the middle, A (-5, 17) looking west and B (5, 17) looking east, and one lane runs round them. Both sides lead to the Gate; one group stands on each. Yard kilns at (-17, -28) and (17, -8).

Rest one's back: the Cut; the drying green; the dead corners beside each kiln.

## 4. Materials and light
| Where | Blocks |
|---|---|
| Lanes, Yard | packed mud, mud, coarse dirt, brown and light grey terracotta, clay in wet patches |
| Rounds of heat | bricks, orange terracotta, red terracotta, cut red sandstone in rings, so the edge is plain |
| Pit | bands of terracotta: plain, orange, brown, white, light grey, red; packed mud on the treads |
| Kilns | bricks, mud bricks, granite and polished granite, a band of deepslate tiles; iron bars in the mouth, lit campfires and shroomlight behind them; a campfire over hay on the top for tall smoke |
| Cottages | white terracotta and calcite between posts of stripped dark oak, foot of mud brick, roof of brick, granite and mud brick stairs, a chimney |
| Ware | decorated pots, flower pots, cauldrons of water, barrels, carved pots on the racks |
| Middle of the Yard | smooth stone, polished andesite, stone slabs |

**Accent: kiln orange**, always from a mouth, a window or a crack. Against it a cool blue-grey day under cloud. **Warnings are glaze blue (0x58C8FF)**, since orange would drown in the firelight. No lava, no iron hall, nothing hangs: that is `s1`.

**Sky:** bruise-blue cloud in three banks, one bright slit over the horizon that never widens. Fog 0x8C7E78, far.

## 5. Carved models
| Shape | What | Boxes about | Moves |
|---|---|---|---|
| `potter`, `potter_fired`, `potter_china` | the Lord wet, baked, glazed | 330 each | all |
| `neighbour`, `_dry`, `_fired` | a neighbour in three states | 60 to 80 | all |
| `crock`, `_dry`, `_fired` | a crock in three states | 80 to 100 | all |
| `carrier`, `_dry`, `_fired` | the Water Carrier (twist) | 110 | all |
| `likeness`, `_dry`, `_fired` | a hunter in clay | 70 | all |
| `crowd` | the people on the steps, one prop | 700 | heads; at the end all sink |
| `sitter` | the hidden one, at the table | 60 | head, hand |
| `damper` | lever beside a kiln | 25 | lever |
| `flame` | what is behind the bars | 20 | flickers, leaps out, dies |
| `thumb` | the Potter's thumb out of the air | 25 | comes down |
| `rack` | drying rack with ware | 90 | no |
| `plug` | wet clay in the Gate, hands in it | 60 | dries, falls |
| `rain`, `bowl` | the ending | 160, 14 | falls; fills |

Three states of one body are one drawing in three palettes with other surfaces, so they can never drift apart. In view at once: at most 25, moving 10.

## 6. Creatures: 11 for one hunter, two kinds
### Neighbour (7; health 1.0, damage 1.0, speed 0.23, baked 0.30). Jobs: burrow, grab; baked: leap
A person as thumbs make one: heavy forearms, no mouth, a seam down the middle, an apron or a shawl pressed on. 2 blocks tall.

| Attack | State | Warning | Blow | Way back |
|---|---|---|---|---|
| Slap | wet | 14, the arm swells and draws back | reach 3.8, arc 80, 0.9, parry | 16, the arm hangs long |
| Cling | wet | 18, both arms open, a groan | reach 2.8, 0.5, parry stops it; holds 1.4 s, then pushes off 4 blocks | 20 |
| Sink | wet | 14, it melts to a puddle | the puddle runs behind the hunter (1.5 s at most), rises in 14 with a ring round it, then Slap. Not on the tiles | none |
| Cut twice | baked | 12, it snaps its own hand to a blade | 3.0, 0.5 and 0.7, ten ticks apart, parry; the second leaves Bleeding | 14 |
| Rush | baked | 14, leans, cracks flare | 6 blocks, 0.9, parry | 18, it nearly falls over |

Wet ones hang back in a half circle; two press at a time. Dies wet: slumps to a heap. Dies baked: goes to pieces.

### Crock (4; health 1.6, damage 1.0, speed 0.19). Jobs: shoot, charge
A lidded storage jar on short legs, as high as a hunter, somebody's knees drawn up inside: two eyes under the lid.

| Attack | State | Warning | Blow | Way back |
|---|---|---|---|---|
| Slip | wet | 16, lid up, belly swells | a lump in an arc, radius 1.8, 0.8, slows for 2 s | 16 |
| Coals | baked | 16, light under the lid | three embers side by side, radius 1.3, 0.45 each; Burn | 16 |
| Roll | both | 20, it tips over and spins on the spot; the lane is drawn | 13 blocks, 1.2, once each, parry | against a wall it lies stunned for 2 s. **Baked, it breaks itself** |

Keeps 6 to 10 blocks off and steps back when pressed.

### How they work together
Neighbours hold and stand behind; crocks slow and roll through. All of it is weaker on the tiles: no sinking, and everything there soon breaks. But what breaks well also cuts well: baking four at once with no room behind you is the mistake to make once.

### The Water Carrier (only with Double Elites; health 6, damage 1.5, speed 0.22; blue bar). Jobs: guard, pick
2.9 blocks, a yoke over the shoulders with two great jars of water. **Yoke:** warning 18, all round, reach 3.8, 1.0, parry. **Slosh:** warning 18, a fan of water 7 long, 0.6, throws 5, cannot be parried, and all baked clay in it is wet again. It goes to whoever is baked first. Dries in 5 s; baked, its water has boiled away and it can only swing. One stands in each group in place of a neighbour.

## 7. The fight, for each clear
### Purge (7 minutes)
1. **Before the first kiln (group 1, 5: 3 neighbours, 2 crocks).** One neighbour stands on the tiles with its hands to the fire, half dry. It wakes when hunters come within 13 blocks, takes three steps and is baked before their eyes. That is the lesson. The others wake with it.
2. **Before the Gate (group 2, 6: 4 neighbours, 2 crocks)**, at the second kiln.
3. Both down: the clay in the Gate dries from the edges in, cracks, falls. The Potter does not look up.
4. **The Yard.** Within 14 blocks of the middle the wheel stops humming; section 8.

### Hunt
The Gate stands open and the Potter is out from the start, first in the lanes. Six neighbours and crocks are about (3 and 3). At half health the Potter goes back to the Yard on the wheel. The Potter needs lanes 3 wide: all are. Losing its prey, it comes out of the ground beside a hunter (the base's ambush).

### Twists (rank D)
- **Darkness:** the fires are what is seen by: windows and cracks show who is where. Nothing else changes.
- **Double Elites:** two Water Carriers.

## 8. The Potter
Health of rank D (14), damage 1.6, speed 0.26, 4 blocks to the brow, 5.6 with the chimney, 2 wide. White bar. **Outline:** a chimney over a wide body with four arms, on a round stone.
From the waist down thrown like a pot, ring on ring, standing on a stone wheel that runs on its point and leans into turns. Two great arms fight. Two thin ones, held high, go on finishing a jug and a bowl all through the fight. Fire behind the thumb marks of the face. No mouth.

**The moment.** The Potter sits with the back to the Gate. The wheel slows (you hear it: the hum goes down a tone each half second). All heads on the steps turn. The head turns right round, then the body under it. The two thin arms lift the jug out of harm's way. The great hands take the wire from the belt and pull it tight: one clear high note. 3 s, nothing can be hurt.

**Wet and baked.** The Potter obeys the rule of the place. Wet: 0.6 of a blow counts, and after 4 s without one 0.5% of full health comes back each second, never past half once half is lost. About 3.5 s on the tiles in all, or a breath of a kiln and one second more, bakes the Potter: orange, stiff, a quarter slower, 1.6 times the hurt, no healing, for 12 s. Then **Shed**. A hunter who ignores the kilns wins too, in about twice the time.

| Attack | Warning | Blow | Opening after |
|---|---|---|---|
| **Wire** | 16; the wire sings, a glint runs along it | reach 5.2, arc 160, 1.0, parry; Bleeding | 20; parried 40 |
| **Thumbs** | 22 each, 12 apart, three times | a thumb as big as a door comes down where a hunter stood: radius 1.9, 1.1. In a party each hunter has one of their own | 24, arms sunk in the air |
| **Top** | 24; draws the arms in, the wheel screams, the lane is drawn | runs 17 blocks through everyone, 1.3, parry. On tiles it takes in heat six times as fast | 44, giddy; against a wall 60 |
| **Raise** | 40, both hands in the ground up to the elbow | pulls two neighbours out, wet. Every 25 s, never more than may be awake; they pay nothing | the whole time |
| **Shed** (baked for 12 s) | 26; the cracks run together, white | the shell flies off: radius 4.2, 1.3 | 30, wet again and soft |
| **Knead** (from half) | 18; both hands open | seizes one hunter (0.5 first, parry stops it), presses them on the turning wheel for 1.5 s and lets fly, 8 blocks. A friend's blow frees them | 36 |

**The turn, at half (90 ticks, nothing can be hurt): the Likeness.** Both hands into the wheel head. The Potter throws, quickly and well, one figure for each hunter: their size, a hood, a cape, a sword. It is the first good work of the day, and the thin arms hold still to look. Each goes for its own hunter. Health 1.4, wet, bakes like the rest. **Cut** (12, reach 3.2, 0.8, parry), **Three cuts** (0.5, 0.5, 0.8), **Roll away** when struck: it fights as hunters do.

A party does better with: Thumbs apart, Knead broken by a friend, one at the damper while another draws the Potter to the tiles.

## 9. How the place joins in
Kilns: section 2. Their rounds reach 11 of the Yard's 19 blocks from the rim, three sides out of four, so the Top nearly always crosses one if the hunter stands with a kiln at their back. A breath from a kiln breaks off Raise and Knead. The crowd watches: when the Potter is baked they lift their hands to their faces, for as long as it lasts.

## 10. The red gate: China
Phase 2 begins at half; the Likeness then comes at three quarters. All three kilns breathe at once on the Potter, who does not shed but spreads the arms. Out of it comes porcelain: white, cobalt vines painted by the thin arms, hair cracks. It no longer heals and can no longer be baked; full hurt; a fifth faster. New: **Chime**, a flick against its own belly: a disc of radius 3.2 (24 ticks), then a ring from 5 to 9 (40 ticks), 1.1 each: step out, then back in. A kiln's breath crazes the glaze: 6% of its health, and 40 ticks open. Spoils a tier up, by the base.

## 11. The ending: it rains (260 ticks)
| Ticks | Seen and heard |
|---|---|
| 0 to 70 | The wheel slows and wobbles. The great arms try to hold the body together. The kilns fall silent, nearest first: the fire sinks behind the bars, the smoke breaks off. The Mother Kiln is last, at 60. Everything is grey |
| 78 | One drop, heard, on an empty pot |
| 90 | Rain, all at once, everywhere. The first in this village since the kilns were lit |
| 96 to 200 | The people on the steps lift their faces. Then, row by row from the top, they soften, sink and are earth. Baked ones first go dark with wet, then follow |
| 110 to 190 | The Potter goes down ring by ring into the wheel. Last are the two thin hands, holding up the bowl. They set it on the stone and open |
| 200 | The slit in the sky widens. The wheel stops |
| 215 to 260 | The rain thins; light under the cloud. The bowl is full to the brim. The chest rises in the middle |

## 12. The hidden thing: the one who does not turn
All heads follow the hunters but one. In one cottage the door stands open (arrangement 0 the south-west one, 1 the south-east one). A table laid for two. A neighbour sits at it with an empty bowl held out in both hands and does not look round. It is no creature and never fights. Touch its hand, or strike it if you must: it sets the bowl down, lays its head on its arm and sleeps. That is the find. In the ending it goes last, after the Potter.

## 13. The gate stone, sounds
**Stone:** mud bricks, packed mud, bricks; decorated pots at its foot; smoke and red clay dust drift out.
**Sounds**, all the game's own, pitched: wheel `GRINDSTONE_USE` low; wet `MUD_STEP`, `SLIME_BLOCK_BREAK`, `HONEY_BLOCK_SLIDE`; drying `FIRE_EXTINGUISH`; baked `DECORATED_POT_STEP`, `DECORATED_POT_SHATTER`; wire `AMETHYST_BLOCK_RESONATE`; kiln `BLAZE_SHOOT` low, `CAMPFIRE_CRACKLE`; rain `WEATHER_RAIN`. Quiet otherwise: no music, fires and dripping.

## 14. Building notes
Order: `GateD1Place` (blocks, both arrangements, kiln and crowd places), `GateD1Shapes`, `GateD1Bodies`, `GateD1Clay` (the rule, shared by all creatures), `GateD1Folk`, `GateD1Potter`, `GateD1Fight` (kilns, clears, ending), `GateD1`, `client/GateD1Art`. As built: about 26,000 blocks, 15,800 boxes.
Hard parts: a Lord that glides but keeps to the ground (it walks by the game's own way-finding and only looks as if it ran on a wheel); heat that is counted by place, not by blocks; the crowd as one prop.

## 15. What only a game can show
Whether orange tile reads as heat at once; whether 3 s of baking feels right; whether the Top is fair in the lanes in a hunt; frame rate with the smoke of five kilns.

## 16. Choices made
- Baked is dangerous as well as weak. If that confuses, make baked slower instead.
- The breath of a kiln never hurts hunters: this gate teaches one thing.
- The wait before a wet creature heals (2.5 s) and its share of a blow (0.55) are the two numbers that decide how much kilns matter.
- Two groups count as the one area of rank D, so that no more than six wake together. The panel shows two.
- A third body (the Likeness) and the Carrier exist beside the two kinds: one only in the Lord's turn, the other only with its twist.
- The Potter's work is good at the end only once, and it is a copy of you.
- No water is laid: rain is drawn, puddles are clay.

## 17. As built, where it differs from the plan
Checked on 2026-12-26 without a game: both arrangements walked, and the place, creatures and poses drawn outside the game from the gate's own code and looked at.

- **Kilns.** The Mother Kiln stands at (0, -39), two blocks further back, so the Yard is wider before it. All other kilns look straight east or west, never slantwise: brick steps look clean that way. First arrangement: (-17, -8) and (18, -20) in the Yard, (-21, 18) and (12, 9) in the lanes. Second: (-18, -20) and (17, -8), then (-8, 17) and (8, 17), the Round. The drawing in section 3 shows the old places.
- **The Round** has its two kilns 16 apart, not 12, so that the Potter can pass between them in a hunt.
- **Behind the way in** the land goes up at once (6, 9, 12 high), so nothing is seen past the rim.
- **Sizes.** About 26,000 blocks (90,000 allowed) and 15,800 boxes for everything carved (24,000 allowed).
- **Heat.** A kiln still dries what stands on its tiles while its own fire is low after a breath. Dry times on the tiles: neighbour and Likeness 3 s, crock 4 s, Water Carrier 5 s, Potter 3.5 s.
- **Shed** reaches 5.0 blocks, not 4.2: the Potter's own body takes up two of them.
- **The chest** stands four blocks south of the wheel, because the wheel stays where the Potter went into it. The last bowl stands beside the wheel.
- **A stagger** always ends the puddle and the kneading.
- **Hunt:** 4 neighbours and 2 crocks are about, not 3 and 3: two throwers at a time are enough while the Potter hunts.
- **Chime:** the inner disc has radius 4.3, not 3.2, again for the size of the body. The ring from 5 to 9 is as planned.
- No clear, twist, creature or attack of the plan is left out.
