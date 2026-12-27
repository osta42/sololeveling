# The wasteland overhaul: seven Lords, fourteen more places, and land made for them

**SPOILERS: this page is for builders, not for the owner,** who wants to play it fresh with friends ("i dont weant spoilers"). Reports, `HANDOFF.md`, `CHECKLIST.md` and chat say what is built and what is broken, never who somebody really was, what a clue means or how anything ends.

**State, 27 December 2026: a plan. Nothing here is built, compiled or tested yet.** Building happens on the testing PC (section 9). Nothing goes into the owner's pack without their own yes.

The owner's words, that night: "we never added wasteland bosses and structures. wanna add more wasteland content"; "i couldnt find nay of that stuff"; "code an entire wasteland overhaul using as many sessions as you need. leaving up to 5-8 percent of usage remaing for the week"; "you can go absoluteley crazy with sessions testing and content but since its the overworld minimal custom blocks or none would be optimal"; "you can do whatver you want, whatever you think is best for the story of the land". Every design choice below is Claude's default. The owner can change any of them (section 11).

**Newest word, 27 December: "nah just go crazy for a new world. dont worry about anythign beforehand".** So this is made for a new world. Nothing has to fit worlds or land that exist already: the ground, the old places and their positions may all change. Laying places into old land, which this plan had before, is dropped.

**The storyline leads** (owner, 27 December: "the wasteland and valley sessions should work underneath the storyline session"). Names, history, reasons and every written text come from `docs/story/` on `claude/story-lore-82d3de`. Where this plan and the story disagree, the story is right and this plan is changed. Section 2a says how each place carries it.

The land is the Greywaste in the code and the **Ashen Vigil** in the game. Older pages: `OUTER_LANDS_SPEC.md`, `outer/`. Map: `wasteland/map.png`. Sketches of the seven grounds: `wasteland/lords-grounds.png`.

## 1. Why the owner found nothing
Read from their two newest worlds on 27 December, without changing them:
- **The 22 old places do stand in "New World (14)".** All 15 that were looked up have their blocks there, and 14 their chests (the fifteenth, the Broken Arch, was looked at only in part). The whole ring is generated there (Chunky).
- **In "New World (15)"** the only ash with any time spent in it is a patch about 200 by 200 blocks just inside the fog, near x 500, z 2,900. The nearest place, `rift-south` (960, 2,290), is about 750 blocks from there.
- **The ring is huge and thin.** Someone standing at a random spot is within 190 blocks (about what 12 chunks of view show) of a place 13 times in 100. The mean way to the nearest place is 450 blocks. Off the roads nothing points the way.

So more places alone would not mend it: **finding them is part one of the work** (section 3). With the 21 new places the two numbers become 24 in 100 and 317 blocks, before any pointing.

## 2. The idea
A funeral has waited here for longer than anyone remembers, because the king will not die. **Each of six Lords holds one thing the funeral needs and has never been allowed to use it.** Whoever beats all six has everything the funeral lacked. Then the procession comes, with an empty bier.

| Lord | Land | Keeps |
|---|---|---|
| **Vael, the Ash Ray** | dunes | the pall: the cloth was lost in the ash, and it wears it |
| **Hodrik Cairn** | ridges | the stone |
| **Morrow, the Dry Ferryman** | channels | the crossing |
| **Ignace, the Pyrekeeper** | craters | the fire |
| **Veda, the Last Mourner** | flats | the tears |
| **Tobit Crake, the Gravedigger** | buried land | the grave |
| **The Cortege** | flats, the `vigil-field` | the bier, and nobody on it |

### 2a. What the story asks of the land
From the draft of `LORE.md` as it stood on 27 December, 02:26 (not final; read the newest before building a piece). The Lords' names stay. Every name and text sits in the language files. The king's name is a riddle: it is never written in the game before the hunter solves it, and no builder puts it on a sign, item or file a player sees.

| Where | What the story says | What is built for it |
|---|---|---|
| Vael | the last ray of the river; it took hold of the pall the morning the water stopped, and will not let go | old pall-washers' stones and a dry jetty on the shoal; the cloth is held, not worn as a trophy |
| Cairn | he raised a cairn for every mourner who died, until there were too many, and put them on | the saddle has rows of bare rings where cairns once stood |
| Morrow | kings cross water once, unpaid; he will not hear that the river is gone | *Toll* is not for coin: he holds out his hand to help a passenger aboard |
| Ignace | he has kept every spark away since a crowd came with torches | dropped torches and trampled ground at the way in |
| Veda | the king's daughter; she listens for someone to say she may come in | in the middle of the field one child-sized kneeling stone, older than the rest; the field faces the Citadel |
| Crake | he dug the king's grave first, and lent it | the best grave of the yard is a deep one, with someone else in it |
| Cortege | bearers who were never told to set down | the end stays: the bier is set down |
| Beacons | meant to carry the news of the king's death home; **never lit** | the hunter lights only the keeper's **watch lamp** and finds the keeper's chart, which marks the places. The great basket stays dark, and burns by itself once the First Patient is at rest |
| Headstone Quarry | a king's stone with the name left out | the stone is **cut and finished but for the name**; its foot is left free for what happens when the riddle is solved |
| Cistern Deep | 61 people came out here alive | a wall with 61 strokes, a drain mouth high above it, small things they left |
| Dry Aqueduct, `dry-quay`, `rays-shoal` | one river, led away | one line in the land: the dry bed runs past all three where the ground allows |
| Steam Terraces | the old healing spring, which nobody thought worth taking | as planned: unguarded, and it heals |

Written pieces stand where the story's own list puts them (`docs/story/PIECES.md`, set 3, each with its spot; history in `LORE.md`, section 8). Each place keeps one lectern, wall or chest free for that. Three stand outside the 21 places and need a spot from the builder: **v34** a resting bench where the Mourners' Ring crosses the Mourners' Way, **v35** inside the ring of stones on top of the Black Table, **v36** in the wreck at the bottom of the Long Cut. The road, the mountain, the gorge and the carter have their history there too.

**What the frame records for each hunter,** for everybody who was there: any place seen, a watch lamp lit or visited, each Lord beaten by name. The story's code reads it.

**For a whole party, always** (story session, which leads tonight): whatever tells a piece of the story works for every hunter, also one who comes later. A book on a lectern can be read and not taken; nothing that tells something lies in a chest that is rolled once for the world; a Lord's keepsake is each hunter's own; a watch lamp that burns already still gives its marks to whoever climbs up later. New names and lines are asked of the story session, not invented.

## 3. Part one: finding things
1. **The System points the way.** In the ash the hunter gets one quiet System line: the nearest place they have not seen, its kind, direction and distance ("A great ruin, 640 blocks north-east"). On first entering, at each outer camp's waygate, and every six minutes at most; never in a fight. With Xaero installed the line ends in the same MARK ON MAP click as raids have (`RaidMarks`). A place counts as seen within 60 blocks of its edge. A setting turns the lines off.
2. **Every Lord's ground shows from far off,** as the wanderer's plume does: seen to about 340 blocks, stronger at night, one sign each (section 5). Particles only.
3. **Four beacon towers** to climb. Lighting the keeper's watch lamp at the top marks every place in its quarter of the ring for the hunters there, and the lamp burns from then on. The great fire basket above it stays dark (section 2a).
4. **The Mourners' Ring:** an ancient paved road all the way round the ash, about 17,000 blocks, that joins all 21 new places and crosses the four roads (section 4). Whoever finds it can follow it from Lord to Lord. **Signs** on it and on the four roads name the next places.
5. `/hollowcrown waste list` and `/hollowcrown waste go <place>` for operators, so that the owner can look at each one at once.

This part also covers the 22 old places.

## 4. Made for a new world
**It needs a new world.** An old one keeps what it has: "New World (14)" is generated in full and would show nothing new, and half-explored ones would show steps where old land meets new. The owner chose this.

Because the land may change, it is shaped for what stands on it, instead of the places being fitted to the land:
- **Every place shapes its own ground:** bowls for the shoal and the pyre, a real notch between two spines for Cairn, a true river bed for Morrow, a sunken graveyard for Crake, a dead level white plain for Veda. Joined to the land without a step, and shown on the way in.
- **The Mourners' Ring.** 7 wide, the funeral's own road: worn paving, sunk under drifts in places, milestones, dead lamps with a few still lit, small shrines and resting benches. It bends with the land, bridges the channels, cuts through ridges. Always readable, always walkable, never straight for long.
- **The Long Cut:** a gorge through the southern ridges, from about 520, 1,880 to 560, 2,600, 40 to 60 wide and up to 45 deep. Two rope bridges, ledges, caves in its walls, a wreck at the bottom, a way down at each end and one in the middle.
- **The Black Table:** a lone flat mountain in the western ridges (-2,350, 1,000; 110 to each side, about 90 high), the highest thing in the ash. A stair winds up it past three landings; on top a ring of stones, a chest, and the best view of the wasteland there is.
- **The 22 old places get a second pass:** the four great ones larger and richer (the Broken Arch and the Fallen Bastion above all), each medium one a second thing to find, better chests in the great ones. Their names stay, and the ids of their guards.
- **Twice as many small finds** between places, and ten new kinds, so that no 300 blocks of walking are empty.
- **Positions in section 6 are a good start, not a rule.** They were chosen to stay clear of everything. The lead session may move any place if the land gets better by it, as long as the distances hold.

## 5. The seven Lords
**How they are made:** as the gates' Lords are. Carved models with their own moves on `GateLord`, `FloorMob` and `Fight`, in Solo Leveling. A model is a creature, not a block: **no new block anywhere.** The Hollow Crown places them by id with a vanilla stand-in, so neither mod needs the other (as `WasteHostiles.Who`).

**Strength** (one hunter; the Citadel's weakest boss has 42,000 health and 270 attack; a gate Lord at most 29,400 at rank A and 37,800 at S):

| Lord | Level | Health | Attack | Tall, blocks |
|---|---|---|---|---|
| Crake | 86 | 26,000 | 190 | 4.5 |
| Vael | 87 | 27,000 | 195 | 3 high, 11 wide |
| Morrow | 88 | 28,000 | 200 | 9 on stilts |
| Cairn | 90 | 32,000 | 205 | 8 |
| Ignace | 91 | 30,000 | 215 | 6 |
| Veda | 93 | 31,000 | 220 | 9 standing |
| Cortege | 96 | 38,000 | 245 | 7 |

Set exactly, by tag, as `CitadelSpoils.level` does for its bosses; a hunter past level 100 lifts them by the same rule. **A party:** six tenths more health for each hunter after the first, once only (`Fight.company` and `GateStage.hardy` are two ways of doing it: use one). These numbers are guesses until played.

**Rules for all seven**
- Two phases, a turn at half health which no blow can skip; the Cortege has three. The turn brings something new to do, not only more damage.
- Every attack warns: 12 ticks, 20 for heavy ones, seen and heard. After each heavy one a real opening of two seconds or more. Blows of a body or a weapon can be parried; what comes from the ground or from above cannot.
- One hunter can handle everything. Each Lord has one attack that a party handles better.
- They stay on their ground. Past its reach plus 16 blocks they turn back; arrows from beyond that do nothing. With nobody there for 20 seconds the fight ends and starts whole next time.
- **They never change a block.** What breaks or rises is a carved prop or particles. Players' builds nearby are safe.
- Each comes back 6 days (two hours of play) after its fall, one in a world. Not on Peaceful. One boss bar.
- The everyday creatures and elites stay away from a Lord's ground during a fight. Those that stray into any place turn back, and their blows never wake a Lord.

### 5.1 Vael, the Ash Ray (`rays-shoal`)
**Seen from far:** a tall fin cutting slowly round through pale ash, a plume behind it. **Look:** a wide flat ray, bone-grey, torn black cloth trailing from its wings, a long tail of vertebrae, a small light under the throat.
**Ground:** a shoal of ash 64 across between dunes, five flat rocks standing out of it, a wrecked pier. **The idea: it swims in ash and not in rock.**
| Attack | What happens | Answer |
|---|---|---|
| Fin pass | the fin comes in a straight line, then cuts | step aside or parry |
| Breach | a ring grows under one hunter, it leaps out and lands wide | leave the ring; **stand on a rock and it lands on it and lies stranded 4 s: the great opening** |
| Tail lash | half circle behind it, twice | jump in close, or back off |
| Undertow | ash runs towards it for 3 s | reach a rock |
| Ash spit | three slow clouds, which dim the sight for a moment | keep moving |

**Turn:** it tears the pall loose and stays above the ash, gliding. New: *Cloak*, it drops the pall over two hunters standing close, who are held until another strikes the cloth; one alone breaks out by striking it three times. *Skim*, crossing passes, three in a row, low then high.
### 5.2 Hodrik Cairn (`cairn-saddle`)
**Seen from far:** a stone figure sitting in the notch of a black ridge, blue light between its stones. **Look:** built of grave cairns and headstones, small head, arms to the ground.
**Ground:** a saddle between two spines, ledges on both sides, four cairns. **The idea: his stones are his armour, and he runs out of them.** Heavy blows cost him stones; at none he is thin, quick and takes half as much again for 8 s, then goes to a cairn for more. **Break the cairn first and he gets nothing.** Cairns are props that can be struck.
| Attack | What happens | Answer |
|---|---|---|
| Slab fist | overhead, a crack runs on 10 blocks | sidestep; the opening after it |
| Stone row | headstones rise in a line and stand 6 s | cover from his throws |
| Throw | a boulder in an arc, aimed at whoever stands farthest | leave the ring |
| Rockslide | from the ledge above, one side of the pass | cross to the other side |
| Embrace | arms close slowly in front | get behind him |

**Turn:** he throws all his stones off, outwards in two rings with gaps, and fights on bare: twice as fast, single blows that can all be parried. The four cairns, if they still stand, crawl towards him; one that reaches him gives him an arm back.
### 5.3 Morrow, the Dry Ferryman (`dry-quay`)
**Seen from far:** a stooping figure on stilts, a lantern swinging at the height of a roof, walking up and down a dry river. **Look:** long coat, wide hat, a pole of 12 blocks, his barge dragged behind on a chain.
**Ground:** a dry river bed 26 wide between two quays with steps, a ferry house. **The idea: he still believes in the river, and when he calls it, it comes.** Water as particles and a carved sheet, no real water.
| Attack | What happens | Answer |
|---|---|---|
| Pole sweep | the whole width of the bed, knee high | jump, or stand on a jetty |
| Pole thrust | long, straight, fast | parry: it staggers him on his stilts |
| Barge haul | he pulls the chain, the barge slides along the bed | stand clear of the chain; it hits his own shins if he stands in its way |
| Toll | he points at one hunter and holds out a hand | give him a stagger within 5 s, or he throws the hunter down the bed |
| Lantern oil | burning patches | lead him through them |

**Turn:** a stilt breaks and he falls: 5 s open. He gets up in the barge. New: *Flood*, every 25 s a wave runs down the bed with 3 s of warning: up the steps, or be carried to the far end for a tenth of your health. He rides on it and strikes the quay on the way.
### 5.4 Ignace, the Pyrekeeper (`unlit-pyre`)
**Seen from far:** four fires round a black stack of logs as tall as a house. **Look:** broad, burnt robes, an iron basket of coals for a chest, a fire hook of 5 blocks.
**Ground:** a crater, 68 across, the pyre in the middle, four braziers. **The idea: he guards the fire and must never light the pyre.** Each burning brazier heals nothing but feeds one attack. Hunters put a brazier out by striking it; he goes back to light it, and while he bends down he is open.
| Attack | What happens | Answer |
|---|---|---|
| Hook and drag | the hook catches, pulls to him, then a blow | parry the hook |
| Ember fan | seven embers low, in a fan | stand between two |
| Stamp | rings of heat outwards, one for each burning brazier | put fires out first; jump |
| Coal rain | circles under each hunter, one after another | keep moving |
| Bellows | he breathes in, coals bright, then a cone | get beside him |

**Turn:** he sees what he has done: the pyre has caught. He weeps and fights with his back to it. New: heat closes in from outside and stands at 20 blocks; burning logs roll out in lanes with 2 s of warning; with his hook he throws fire off the pyre. It never burns for good: when he falls it goes out.
### 5.5 Veda, the Last Mourner (`pale-kneel`)
**Seen from far:** a black spire on white flats which turns out to be a kneeling woman under a veil. **Look:** very tall, thin, a veil to the ground that trails 10 blocks, no face.
**Ground:** a white crust with hundreds of small kneeling stones. **The idea: under the veil she cannot see. She hears.** She goes for whoever last struck her, ran or jumped. Stand still or sneak for 2 s and she loses you; a party passes her round. For one hunter: she stops and listens, and that is the opening.
| Attack | What happens | Answer |
|---|---|---|
| Hand | a slow palm where she last heard somebody | do not be there |
| Veil sweep | the train swings round behind her | jump, or stand close |
| Wail | rings run over the ground, five, uneven gaps | jump each |
| Kneel | she comes down on both knees | leave the ring; long opening |
| Quiet | all sound stops for 4 s; who moves is seized | stand still |

**Turn:** the veil comes off. Now she sees and no longer hears: her gaze, a slow pale beam, turns over the field; behind the taller stones one is hidden. Two fast hands, the veil used as a whip. Sound marks everything, for hunters as well.
### 5.6 Tobit Crake, the Gravedigger (`open-graves`)
**Seen from far:** a lantern going between tombs, the sound of a spade. **Look:** hunched, long arms, a spade like a door, a sack, a hat with candles. The smallest and the quickest.
**Ground:** a sunken graveyard, 44 real open graves one block deep, three tomb doors joined by passages below. **The idea: he has dug a grave for everyone, and shows you yours.** A headstone prop with the hunter's own name.
| Attack | What happens | Answer |
|---|---|---|
| Spade | three blows, the third late | parry the third |
| Earth | a spadeful in the face, a short dimming | step aside |
| Your grave | a ring where a grave opens under you; who stands in it is held 2 s | leave it |
| Helpers | 2 of the buried climb out (4 at most) | they fall to one heavy blow |
| Through the tomb | into one door, out of another | the candles on his hat glow in the right door 1 s before |

**Turn:** he finds one grave too many: his own. He fights from it, down and up, throwing earth in rings, and drags the names together: hunters near each other share the damage of *Your grave*. Lure him to a grave that fits and he falls in: 5 s open.

**Built, 27 December 2026** (`AshLordCrake`, `WasteSiteOpenGraves`). Choices made, change them as you like:
- His own grave: a pale ring under him and three rings of earth going outward, each with two ways through; then he comes up under a hunter. About every 19 seconds in the second phase.
- A parried third blow opens him for 2.5 seconds, a grave that fits for 5; blows count a quarter more then. The three graves that fit have a dark stone kerb. Each works again after 35 seconds.
- *Your grave* takes 80 percent of a full blow, in the second phase 1.2 blows alone, or 1.7 shared by all within 7 blocks. No blow of his takes a whole life from a hunter in ordinary gear: the strongest is 92 percent.
- The headstone rises in front of its hunter, a little to one side: it was behind them at first, where nobody saw it.
- He stays out of the passages: who hides below gets no grave.
- 41 small graves and his three are the 44. The deep one with candles is an extra.
- Alone with a plain sword and no skills he takes about 2 minutes 10, two hunters 3 minutes 20.

### 5.7 The Cortege (`vigil-field`)
**Before:** at night a far row of black lanterns walks over the ash (section 7). **How it is called:** each fallen Lord lights one of six lamps on the field, for the whole world. With all six lit a hunter tolls the hand bell on the stand at night, and it comes. It also counts Lords that fell before.
**Look:** eight veiled bearers with a bier 7 high, black cloth, candles, no body on it. **Ground:** 88 across, a stone way through the middle, stands for guests who never came.
1. **The bearers** walk the way. Four fight, four carry; those who carry are strong and slow. When four are down the bier tilts.
2. **The bier** itself moves: bells, lines of candles, a cloth that sweeps. It takes from the Lords: one attack each from the three the hunters beat fastest, in cloth and shadow.
3. **The empty place.** The bier wants somebody on it. One hunter is marked; who is lifted on it must be struck free by the others, and one alone breaks the four candles round it. The field grows darker as candles go out, never too dark to read the ground.

**The end:** the bier is set down on its stand, the lanterns are put out one by one, the ash fall over the field stops for that day. No attack may leave a hunter helpless for more than 3 s.

## 6. The places
The middles are where the plan begins (section 4: they may move). All are at least 70 blocks from an old place's build, 110 from a camp's and from each other's, 30 from a road and 45 from the wanderer's round. **Checked by arithmetic on the plan, not in the game.** "Reach" is how far the build goes from the middle, as a circle.

| No. | Place | x, z | Reach | Land |
|---|---|---|---|---|
| 1 | `vigil-field` | -1380, 2020 | 72 | flats |
| 2 | `rays-shoal` | -2380, -560 | 48 | dunes |
| 3 | `cairn-saddle` | 600, -2480 | 44 | ridges |
| 4 | `dry-quay` | 1520, 1720 | 52 | channels |
| 5 | `unlit-pyre` | -1706, 2006 | 50 | craters |
| 6 | `pale-kneel` | 1200, -2150 | 46 | flats |
| 7 | `open-graves` | 1700, 960 | 46 | buried |
| 8 | `waiting-town` | -1500, 1250 | 64 | buried |
| 9 | `dry-aqueduct` | -620, -2350 | 78 | channels |
| 10 | `headstone-quarry` | 2380, -640 | 52 | ridges |
| 11 | `caravanserai` | -2080, 300 | 36 | flats |
| 12 | `cistern-deep` | -760, 2010 | 46 | channels |
| 13 | `unfinished-king` | -1250, -2250 | 50 | dunes |
| 14 | `windmill-row` | -650, 2520 | 44 | dunes |
| 15 | `breakers-fort` | 1900, -1520 | 40 | craters |
| 16 | `steam-terraces` | -1960, -900 | 34 | craters |
| 17 | `bone-chapel` | 280, -2180 | 30 | buried |
| 18 to 21 | `beacon-north-west`, `-north-east`, `-south-east`, `-south-west` | -1850, -1700; 1600, -2050; 1233, 2152; -2229, 1471 | 16 | ridges, dunes, craters, ridges |

**Blocks: the game's own only.** No new block, none of the floors' blocks. The ash that already lies there (`AshLayers`) may drift against walls, nothing more. Real water only where it cannot run out. Weathered by rule: tops broken, drifts on the west side, footings below ground.

| Place | What it is, and its outline | Main blocks | Why go in | Guards | Chests |
|---|---|---|---|---|---|
| **Waiting Town** | the mourners' town: about 18 houses and tents grown into streets, half under ash, one tall crooked inn | dark oak, spruce, mud brick, wool in faded colours, cobble | the inn's upper floor and a cellar street that joins three houses | 4 groups of 2 or 3: townsfolk, a landlord as elite | hall 1, ruin 3, cache 4 |
| **Dry Aqueduct** | 150 long, arches 34 high across a channel, two spans down | stone brick, andesite, tuff, dripstone | walk the water course on top; a gap to climb round by scaffolds; a keeper's room in a pier | climbers on top, a heavy one at the end | hall 1, ruin 1, cache 1 |
| **Headstone Quarry** | terraces 26 deep, cranes, hundreds of headstones, one for a king, finished but for the name | deepslate, polished deepslate, tuff, chains, spruce | down five terraces to the king's stone | quarry dead on three terraces, a foreman | vault 1, ruin 2 |
| **Caravanserai** | a square walled court with a dry pool, stables, one corner tower | sandstone, cut sandstone, terracotta, acacia | the only roof on the western flats; empty and quiet by day, guests at night | night only | ruin 2, cache 2; **a safe room with beds and a fire** |
| **Cistern Deep** | seen above: a round well-house and four chimneys. Below: a pillared hall 60 long, six rooms, a sluice | prismarine brick for old damp, stone brick, copper weathered, soul lanterns, contained water | the largest dungeon out here: three levers in side rooms drain the hall and open the last door | 4 groups, an elite at the sluice | vault 1, ruin 2, rift 1 |
| **Unfinished King** | a king's statue, 80 long, lying in pieces in the dunes; the head 22 high with its crown | calcite, diorite, quartz, smooth stone, gold only in the crown's stumps | in through the neck, up inside the head to the eyes; the hand holds a chest | 3 stone guards round it | hall 1, ruin 1 |
| **Windmill Row** | three mills on a crest, sails up to 30 high, one fallen | spruce, white and grey wool, cobble, hay | each can be climbed; from the middle one the next beacon shows | small climbers, one in each | ruin 1, cache 2 |
| **Breakers' Fort** | hunters who tried to break the fog: palisade, two great stone throwers aimed at the wall | spruce logs, iron bars, cobble, craters of their shots before it | the captain's hut, the powder cellar | 3 fallen hunters and their captain | hall 1, ruin 1 |
| **Steam Terraces** | white and rust pools in steps, steam seen from far | calcite, dripstone, terracotta, contained water over campfires hidden below | **a good place: no guards, no spawns; standing in the water heals slowly** | none | cache 1 |
| **Bone Chapel** | a sunk nave, only roof and bell gable above the ash, crypt below | bone block, calcite, deepslate tile, candles | through the rose window, down to the crypt | a choir of 4 that wakes one by one | vault 1, ruin 1 |
| **Beacons** (four, each different) | a slim tower 30 high with an iron basket | the land's own stone, dark oak, iron bars | climb, light the watch lamp: section 3 | 1 or 2 near the top | cache 1 |

**The Waiting Town is built** (27 December 2026, `WasteSiteWaitingTown`). Choices made, change them as you like:
- Sixteen houses, ten tents, the inn, a square with a well, stalls and a packed cart. One street from east to west, two lanes across.
- All floors lie at one height; the ash rises five blocks to the west. In the last houses there one goes in through the gable and down.
- The inn has four floors, each a block further to the side than the one below, and is 30 blocks high. Smoke stands over it, seen from far. The empty desk for the book is under its roof.
- The cellar street lies under three houses in the south-west: two rows of cellars, a tap room and a store with one of the chests.
- Guards: three on the square and street, the landlord with one more in the inn (the buried land's rare one, `supreme_bonescaller`), three below, two at the northern tents.
- Chests: hall 1 (inn, under the roof), ruin 3 (store, a buried house, a tent), cache 5: one more than planned.

**Windmill Row is built** (27 December 2026, `WasteSiteWindmillRow`). Choices made: the three stand on a dune from north to south, sails to the west wind. The middle one is 26 high without its sails, with a wooden walk round it; the southern one has fallen, its cap and sails lie down the slope. A bakehouse oven, a cart and a dead field with a scarecrow lie on the lee side. The empty desk is on the middle mill's third floor. Guards: a climber in each mill, two mummies in the yard. Chests: ruin 1 under the middle cap, cache 2.

**The Unfinished King is built** (27 December 2026, `WasteSiteUnfinishedKing`). Choices made: the pieces lie in order from west to east, 80 long, on the timbers they came on; together they read as one figure on his back, sawn in clean lengths: breast with a seal and cloak borders, belt and sash, long robe folds, the left hand laid on the belt, and the right arm apart with a sleeve hem and an open hand of long fingers; only the hem of the robe is still rough; the head stands upright so that his face can be seen, 26 high with the crown. In at the neck, up a ladder to the mouth (empty desk) and to the eyes, which are open to look out of. He smiles a little, as the story says. The plate on the plinth is blank: his name is never written. Guards: three stone sentinels. Chests: hall 1 behind the eyes, ruin 1 on the open hand.

**The three other beacons are built** (27 December 2026, `WasteSiteBeaconNorthEast`, `-SouthEast`, `-SouthWest`; what they share is in `WasteBeacon`). Choices made: each looks different from far. North-east, in the dunes: a round pale tower with a broad ramp wound round its outside. South-east, among the craters: an open timber frame on four black stone feet with a boarded cabin and a hoist. South-west, on the ridges: a watch room on four piers on top of a crag, reached by a path cut round the rock. Lamp, chart and basket work as in the first one, and the baskets are never lit. Two small guards each, cache 1.

**The great baskets** (`GreatFires`): dark until `Clears.rest`. Then each lights itself once, when a hunter is within 500 blocks and its chunk is loaded, and is noted for the world; put out or built over, it is left alone. The fire is sent to 500 blocks, but the ash's own haze hides everything beyond about 200, the tower as well: seen clearly from 150, never from the next beacon (about 3,200 blocks off). Nobody is told. For quests: `Explored.fire(player)` in both mods, true within 60 blocks of a burning one.

**The Steam Terraces are built** (27 December 2026, `WasteSiteSteamTerraces`). Choices made: five pools in steps, ten blocks up, white stone stained by rust, a path up the west side, a small bath house at the foot. The one green tree of the ash stands by the spring. The steam is particles, seen from 340 blocks. The ash's grey water would look like empty basins there, so the spring has a biome of its own (`greywaste_spring`): the ash in everything but its pale turquoise water. Water: 2 percent of a hunter's health each second (50 seconds from nothing to full); no creature turns on a hunter who stands in it. No guards. Cache 1.

**The Cistern Deep is built** (27 December 2026, `WasteSiteCisternDeep`). Choices made: a paved yard sunk two blocks, a round well-house with a copper roof in its west (door to the north), four chimneys that let light into the hall, a crane. The stair turns twice round an open shaft, 18 blocks down. The hall is 55 long, two rows of pillars under a cross vault, with three blocks of water and a walk round it to six rooms: pumps, settling tanks, boiler in the north; keeper, valves, store in the south. The levers are in the pump, boiler and valve rooms. Each lets out one block of water, for good, and is told to everybody below; the last opens the copper gate on the hall's floor, under the eastern walk. Only the levers are remembered, so a restart in the middle does no harm. Beyond the gate: the drain's grating high in the wall, the sluice wheel, vault and rift chest, the strokes (writing set by the place itself), and the empty lectern for v24 under them, 36 east and 5 north of the middle on the floor there. Guards: three on the walk, three at the tanks, three in the store, the channels' rare one with a second in the sluice.

**The Headstone Quarry is built** (27 December 2026, `WasteSiteHeadstoneQuarry`). Choices made: the pit runs from west to east, 26 deep, pale at the rim and black at the bottom. One stair goes straight down the middle from the western rim, so the great stone is in sight all the way. Four terraces of headstones, raw at the top, half cut, smooth, black at the bottom, all turned to the pit. The great stone stands before the hole in the rock it was cut from; the face behind it is pale so that it can be seen from the rim. Three derricks, sledges, a pool where the pumps stopped, a cutters' shed. The foreman's hut (third terrace, south of the stair) has the empty desk and a window to the stone. North on the same terrace a gallery goes into the rock. Guards: three on the second terrace, three in the gallery, the foreman and one more on the third; **none on the two lowest floors**. The foreman is `dune_sentinel`. Chests: vault 1 (gallery), ruin 2 (hut, shed).

**One quiet place for the ending is built** (27 December 2026, `WasteSitePaleKneel` and `KneelChange`; no Lord, no guards, no chest, nothing to fight). Its design is the last section of `docs/story/LORE.md`: read it there, not here, if you do not mind knowing. Choices made: 17 blocks high, turned exactly to the castle, whole white blocks with layers of snow for the slopes; its own sign from far is faint, a few pale specks a second, from 70 to 340 blocks. Its one change is settled for the world at a moment when none of its chunks is loaded, or no hunter is within 200 blocks (or the server's view distance and 48 more, if that is farther); each chunk is then changed as it loads, before anybody sees it. Blocks that players built, took or put there are left alone. `Explored.kneelDesk(level)` tells where the lectern stands, null until then. Strays that wander in crumble. Checked by `KneelCheck`: `JAVA_TOOL_OPTIONS=-Dhollowcrown.kneelcheck=true ... :hollowcrown:runProofServer -Psites=none`, then again with `-Pkeep` for a real restart.

**The Caravanserai is built** (27 December 2026, `WasteSiteCaravanserai`). Choices made: 48 blocks square, gate to the road in the west, stables in the south, a tower with a copper dome in the north-east. The empty desk is in the tower room. The safe room is the south-east corner: a door, three beds and a fire. By day nobody is there. At night four guests are in the court and **harm nobody**; strike one of them and all of them fight, and the place counts as cleared once they are down. With the light they go. Chests: ruin 2, cache 2, one of them on the roof.

The Lords' grounds are places too: each has a way in that shows the fight before it starts, one hidden find (a ruin chest) and the sketch in `lords-grounds.png`. Their blocks: `rays-shoal` sandstone and bleached timber; `cairn-saddle` blackstone, cobbled deepslate; `dry-quay` mud brick, spruce, chains; `unlit-pyre` stripped dark oak logs, blackstone; `pale-kneel` calcite and white concrete powder kept still by what lies under it, candles; `open-graves` podzol, stone brick, iron bars; `vigil-field` smooth basalt, polished diorite, soul lanterns.

**Guards** come from the pack's mods as `WasteHostiles` has them, with stand-ins, named spots, ids from **32 upwards** (ids are for ever). Fallen hunters, a landlord, a foreman and a captain get vanilla bodies with armour if no fitting creature exists.

## 7. Events
Three, few and rare:
- **The procession.** On about one night in three a row of black lanterns crosses the ash 120 to 200 blocks away, from the fog inwards, and is gone when somebody comes within 40. It fights nobody. After the Cortege has fallen it is not seen again.
- **Ash squall.** In a storm, about one in four: three shapes come with the wind and one elite of that land. When they are down the wind drops for a while and a strongbox lies there.
- **The last carter.** A trader with two pack animals, on the four roads by day, one in the world. Sells food, arrows, rope, lamps, and for emeralds the way to a place not yet seen. Never fights; if somebody strikes him he goes and comes back three days later.

## 8. Rewards
Below the Citadel in every line. A Citadel boss gives 3 Reward Boxes, 3 Supreme vials, 2 runes, half a chance of a scroll, 4 stacks of graded endgame metal and 2 finished pieces.

| | A Lord, a hunter's first win | The same Lord again | The Cortege, first win |
|---|---|---|---|
| Reward Boxes | 2 | 0 | 2 |
| Supreme Mana Vials | 2 | 1 | 3 |
| Skill Runes | 1 | 0 | 2 |
| Skill Scroll | 30 in 100 | 5 in 100 | 45 in 100 |
| Stacks of the gates' rank A table | 6 | 3 | 8, from rank S |
| Dear things (`GateSpoils.DEAR`) | at most 1 | 0 | at most 2 |
| Keepsake | one, of its own | 0 | one, of its own |

- **No graded metal, no finished gear, no Guardbreaker, no catalyst.** The chest stands where the Lord fell, each hunter has their own roll.
- **Keepsakes** are ordinary Minecraft items with a name and a line of text, to hang up at home: a black cloth (banner), a small headstone, a lantern, a fire hook, a veil, a spade, a candle. No power.
- Chests in places: the four old tables, and one new, `hall`, between `ruin` and `vault` with one Reward Box in two. No table that exists is changed.
- XP as the System gives for a boss of that level.

## 9. Order of building
Branch **`claude/wasteland`**, cut from the newest `claude/gates-next` with this branch merged in. Versions: Hollow Crown 0.20.0, Solo Leveling the next free one. Every piece is finished, tested and pushed before the next begins, so that work can stop anywhere. A place or Lord whose class is missing is simply not in the game: no half-built thing ever shows.

| Piece | What | Its own tests |
|---|---|---|
| **1. Base** (alone, first) | list of new places, each shaping its own ground; builders and Lords found by class name, so that no two sessions share a file; the Mourners' Ring; the System's pointing, for old places too; far signs; operator commands; the frame for a Lord's ground (rise, bounds, reset, chest, return, party); one small beacon as the first real place | self-test; the Ring walked whole on paper; no step in the land; two seeds alike; time per chunk against before |
| **2. Crake** and `open-graves` | first whole Lord, shows that the frame holds | below |
| **3. Waiting Town** | largest place | below |
| **4. Vael**, `rays-shoal` | | |
| **5. Unfinished King, Windmill Row** | | |
| **6. Veda**, `pale-kneel` | | |
| **7. Cistern Deep** | | |
| **8. Ignace**, `unlit-pyre` | | |
| **9. Three more beacons, Steam Terraces, Caravanserai** | | |
| **10. Cairn**, `cairn-saddle` | | |
| **11. Dry Aqueduct, Headstone Quarry** | | |
| **12. Morrow**, `dry-quay` | | |
| **13. Bone Chapel, Breakers' Fort** | | |
| **14. The Cortege**, `vigil-field` | needs all six | all six lamps, called once, not by day |
| **15. The Black Table, the Long Cut** | | |
| **16. The 22 old places, second pass, and the finds** | | |
| **17. The three events** | | |
| **18. The story's pieces** in the wasteland | as `docs/story/BUILDING.md` says | every text read in the game; the king's name nowhere |
| **19. Everything together** | whole pack, `HANDOFF.md`, `CHECKLIST.md`, numbers and pictures for the owner | below |

**With the valley.** The valley's own plan (branch `claude/valley-journey`) covers the land from the castle out to 1,500 blocks (Stillvale and Wakewood); this plan covers the ash from there to the fog at 3,000. It is meant to use piece 1 too: the list of places, the pointing, the far signs and the frame for a boss's ground are written for any place on the map, not only for the ash.

**Sessions.** Piece 1 alone. After it up to four at a time, each in its own worktree and branch (`claude/wasteland-<name>`): two on Lords, two on places. One lead session there merges into `claude/wasteland`. If the week's usage gets short, finish what is begun and do not start another.

**Files.** New ones: `hollowcrown/.../WasteSite<Name>.java` (a place), `src/.../AshLord<Name>.java` and `client/AshLord<Name>Art.java` (a Lord), `assets/ashlords/`. Shared, for piece 1 and the lead only: `Waste`, `WastePiece`, `WasteHostiles`, `Marks`, `WasteWanderer`, `FloorPlan`, `FloorMob`, `SystemLoot`, version files. `Gate*.java`, `GateSpoils` and `MageNumbers` are read, not changed.

**Known traps**
- `FloorMob.shouldBeSaved` is false: a Lord vanishes with its chunk. The frame raises it again.
- `FloorMob.stage` is null outside a gate; `GateLord` was only ever used inside one. `phases` is set by `GateStage`, so the frame has to do it.
- `GateLords.limit` is not applied out here: the health above must be set after the level, once.
- `closest()` looks 120 blocks far: bound it to the ground, or a Lord goes after passers-by.
- `Mobs.onJoin` gives the land's level first.
- New heights move everything that stands on the old ones: camps, roads, old places and the wanderer's round are checked again after piece 1 (`check-all.sh`).
- `WastePiece.set` takes a square, the clearances here a circle: build inside the circle.
- `Waste.near` also moves finds and trees.
- No reading of the world while a chunk is made.

**Tests may run on both computers** (owner, 27 December: "use as many sessions as you need and you can run tests on both", "computers"). One computer tests a given commit, and the report names which. On eddiespc: sound off, test windows on the second monitor only, never beside the owner's own game.

**Tests for each piece**
1. Server and client self-test: no failures. New checks: chests roll 1,000 times below the limits of section 8; Lords' numbers as in section 5, below the Gate Warden.
2. Without the game: every chest reached on foot; nothing floats; no way without a way back; roads as before; two seeds alike.
3. Pictures: from 150 blocks, from the way in, inside, by night, with shaders off and with one shader pack. **Look at them and improve; the first version is not the end.** The owner cares most about how it looks.
4. A Lord: won alone in ordinary gear of the level and in the best gear, and by two; how long it took; each attack seen; the turn cannot be skipped by a Mage's 10,000 spell; leaves and comes back; killed only once for loot.
5. Frame rate at the place against the bare ash in the same spot: no more than a tenth less. The land itself: no more than a fifth more time per chunk than before.
6. A new world, made fresh, walked from the fog along the Ring to the first Lord as a player would.
7. A report on `test-results` after every piece: what passed, what failed, what nobody looked at.

**Room to grow:** when all pieces are done and usage is left, better before more: a second round of pictures and mending for the weakest three places, then further places in the emptiest stretches of the Ring, in the same quality.

**Limits:** a place at most 120,000 blocks set, 20 light sources that flicker; a Lord's model as the rank A gates have it.

**Stop at 92 percent of the week's usage,** all sessions together (owner: 5 to 8 percent must be left; the week ends 30 December, 19:00 on eddiespc's clock). Commit and push after every finished step. Extra paid usage stays off.

## 10. What the plan leaves out
No new blocks, no new gear or materials, no change to the fog's rules, the camps, the wanderer or the Citadel, no quest pages (story session).

## 11. For the owner to change
| Choice | Now | Instead, for example |
|---|---|---|
| How many Lords | six, and a seventh once all have fallen | the seventh free from the start |
| Coming back | after 6 days, two hours of play | once only, or a bell to call them as in the Citadel |
| Strength | 60 to 90 in 100 of the weakest Citadel boss | easier, for one hunter at 85 |
| Pointing | a line every six minutes at most | only at camps and beacons, or a compass on screen |
| Old worlds | not cared for: a new world is needed (the owner's word) | |
| The land itself | reshaped round the places, one great road, a gorge, a mountain | the land as it is |
| Steam Terraces | a safe place that heals | guards there too |
| Names | the Lords' names stay, the story gives them their history | any other |
| Beacons | the hunter lights a small lamp; the great fires wait for the end of the king's story | the hunter lights the great fires |
