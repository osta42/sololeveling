# The way to the castle: fights on every road, and the town the castle was built from

**Spoilers: this page gives story away.** The owner wants to play it fresh. In chat, `HANDOFF.md` and `CHECKLIST.md` say only what is planned, built and tested.

**State, 27 December 2026: V2 and the Westgate of V3 are built (sections 9.2 and 9.3), V1 on `claude/valley-journey-build`; the rest is a plan.**
 The testing PC builds the fights (V1); the places may be built on either computer (owner, that night: "Yes, code here too"). Nothing goes into the owner's pack without their own yes.

**The storyline leads** (owner, 27 December). The story session leads all sessions; place names here stay as they are unless it is told. Names, history and every written text come from `docs/story/` on `claude/story-lore-82d3de`; where this plan and the story disagree, the story is right. Two rules of it matter most here: no text tells the king's name, and a ruin speaks through things, not through signs that explain. Checked against `LORE.md` and the valley's pieces in `PIECES.md` as pushed that night.

The owner's words: "make sure there is lots of mobs and stuff to figh on the way into valley to teh castle. i fdound aside from camps there wasnt alot of abient structuers or things to do and explore. using the new story being written and the new stuff for the greywaste. lets do the saem for the valley. not just chaging everything but building upon the base and applying much needed depth and action on the journey to the castle".

Every design choice below is Claude's default; section 11 lists the ones the owner may want to change. Map: `valley-journey/map.png`. Sister plan: `WASTELAND.md`. Story: `docs/story/LORE.md` (story session).

## 1. Why it felt empty
Read from the code, not from a save:
- **By day nothing lives there.** All four valley biomes list only the ordinary night monsters (spider, zombie, skeleton, creeper, a few endermen and witches) and no animals. The camps are the only creatures of our own.
- **The road is long.** From the camp at the forest's foot to the castle's meadow is 1,900 to 2,600 blocks, depending on the road, with two camps on it before the gate camp. Between them: nothing to fight.
- **There is almost nothing to find.** Three stone rings, six lookouts, ten small chests. That was the owner's own choice on 23 December ("no ruins, no landmarks"). **The words above replace it.** From a random spot the nearest camp or ring is 230 blocks off on average; only 19 spots in 100 have one within 120 blocks.

## 2. What stays
This adds to the valley; it does not remake it.
- The land, the woods, the meadows, the green, the four roads, the side trails, the stone rings, the lookouts, the ten chests, the camps and their fights: **unchanged.**
- **No water**, and no new colour. The Wakewood's mountains keep their shape.
- **The Citadel stays the main sight.** Nothing is taller than the trees round it except the Lantern Tower (26). The eight open views to the castle stay open.
- Large stretches of plain nature stay. Still no carts, no lone giant trees, nobody living there.
- Only Minecraft's own blocks, as in the ash.

## 3. The idea: Evenholm
The lore already says what stood here. The valley had a town, **Evenholm**, on the river **Sallow**. Between the ninth and the twenty-fifth winter it was **taken down, house by house, to build the Citadel**, and the river was led away. That is why the valley is green, dry and empty, and why its only great building is the castle.

**So the ruins are not a town that fell. They are a town that was carried off.** Clean footings with the doorsteps still in place, cellars open to the sky, a gatehouse with one side taken, stacks of numbered stone never collected. The Citadel's walls have lintels with house numbers in them (LORE, section 5); here are the doorways they came from.

What moved into the gap is what one fights. Nothing here has moved on since: guards still guard gates with no wall, hounds still wait for the hunt.

**Each road has its own part,** so that four journeys are four different ones:

| Road | What stood there | What one fights | Feel |
|---|---|---|---|
| **King's Road**, west | the town: its gate, streets, school | soldiers of the Regent, knights, thrashers | open ground, lines and shields, seen from afar |
| **Bearers' Road**, north | sledges, great beasts, the old kings' barrow | hounds, wolves, draugr | packs that circle; fast |
| **Physic Road**, east | the physicians' garden and fever lodge | the sick, flies, things grown too large | deep wood, close, from the sides |
| **Mourners' Way**, south | weavers, singers, wreath makers | spirits, wraiths, a choir | sound first, then shapes |

## 4. The action
### 4.1 The everyday life of the valley
As `WasteHostiles.LIFE`, by our own code and not by the biome lists, so that it also happens by day.

| | Ash (now) | Valley and Wakewood |
|---|---|---|
| A new meeting, by day | about every 90 s | **about every 40 s** |
| By night | about every 45 s | about every 25 s |
| How many at once round one hunter | 4 | **8**; 12 for a party |
| Size of a group | 1 to 3 | 2 to 5 |

- They come from cover: 24 to 40 blocks off, out of a wood or from behind a rise, never in plain sight and never behind the hunter's back within 16.
- None within 60 blocks of a held camp, within 40 of the causeway's foot, or while a hunter stands still at a lookout for more than 10 s: **looking at the castle stays quiet.**
- One rare elite for each road and one for the Wakewood, about once in ten minutes there, three days' rest after its fall.

### 4.2 Thirty-two road fights
Eight on each road, at fixed spots: four in the Wakewood, four in the valley. **On average one fight every 240 to 320 blocks,** on top of the everyday life. Distances from the centre:

| Road | Wakewood | Valley |
|---|---|---|
| King's | 1450, 1320, 1190, 1060 | 840, 715, 600, 490 |
| Bearers' | 1465, 1310, 1175, 1050 | 835, 700, 585, 475 |
| Physic | 1440, 1330, 1180, 1065 | 845, 720, 595, 470 |
| Mourners' | 1455, 1300, 1200, 1055 | 830, 705, 590, 480 |

- 3 to 6 creatures each, growing inwards. On each road one of the eight has an elite, and no two neighbours are of the same kind.
- **Six kinds, so that it is not the same fight 32 times:**

| Kind | What happens |
|---|---|
| **Road block** | they stand across the road in a line, archers behind |
| **Ambush** | the road looks empty; they come from both sides once a hunter is between them. Warned: birds go up, a branch cracks |
| **Patrol** | they walk 80 blocks of the road up and down |
| **Watchers** | archers on a rock or a ledge, two guards below |
| **Quarrel** | two kinds fight each other; whoever comes may wait and take the winners |
| **Den** | three small ones; kill one and the large one comes out |

- **They come back after one day of play (20 minutes),** for the whole world, never while a hunter is within 100 blocks. So the way back is mostly clear and the next trip is not.
- **A road cleared:** all eight of a road within one day gives a System box and one Reward Box to each hunter who was in at least four of them. Once a day for each road.
- Nobody is forced: a hunter on a mount can ride past. They give up after 48 blocks.

### 4.3 Three events
- **The stone train.** The last load of Evenholm is still on its way. By day, one in the world: two pack beasts laden with numbered stones and six guards walk from the Westgate to the causeway, about 9 minutes. It can be attacked anywhere on the way. The beasts carry a strongbox. If it arrives, it turns into dust at the foot of the ramp. Gone for two days either way. The beasts themselves are never hostile.
- **The muster.** On about one night in three, after a stroke of the king's bell, the nearest road place calls its people out: three waves of 4 to 6 within 40 blocks, ten seconds apart, the last with an elite. A System line warns first; walking 80 blocks away ends it. A strongbox at the end.
- **The hunt.** In the northern half, at night: a horn, then hounds from one side, then from two. They stop at any camp's fire. Kill the horn's owner and the rest run.

Never two events at once, never in a camp fight, never within 100 blocks of the Citadel.

### 4.4 Strength
The land's level does it, as everywhere: about 93 at the forest's outer edge, 95 at the valley's mouth, 99 at the causeway.
- Ordinary creatures here are **stronger than those in the ash and weaker than the Citadel's own,** rank for rank. The builder measures both and writes the numbers down.
- **Captains** (section 5) about 12,000 health and 150 attack for one hunter, six tenths more health for each one after the first. For comparison, the ash's weakest Lord has 26,000 and 190. First guesses until played.

### 4.5 After the ending
When the First Patient rests the valley flowers (built). **From then on it is quiet by day:** no everyday monsters, no stone train; instead rabbits, foxes, deer if a mod has them, birds. Nights, road fights and the places stay as they are, so there is still something to do. It is the first change here in two hundred winters, and one can see it.

## 5. The sixteen places
Found by a search over the finished land: free of roads, trails, camps, stone rings and lookouts, and as even as possible. **Checked by arithmetic, not in the game.** The land rises or falls by 5 blocks at most within any of them. "Reach" is a circle.

| No. | Place | x, z | Reach | Road, from its edge |
|---|---|---|---|---|
| 1 | `westgate` | -674, 130 | 42 | King's, 42 |
| 2 | `stone-yard` | -476, 28 | 20 | King's, 8 |
| 3 | `schoolhouse` | -722, -110 | 24 | King's, 98 |
| 4 | `sledge-yard` | -98, -770 | 40 | Bearers', 36 |
| 5 | `lantern-tower` | -56, -590 | 16 | Bearers', 31 |
| 6 | `kings-barrow` | 52, -500 | 26 | Bearers', 35 |
| 7 | `physic-garden` | 502, -62 | 42 | Physic, 50 |
| 8 | `fever-house` | 616, -188 | 24 | Physic, 149 |
| 9 | `root-cellar` | 472, 238 | 18 | Physic, 192 |
| 10 | `choir-steps` | -128, 742 | 40 | Mourners', 74 |
| 11 | `weavers-hall` | 16, 790 | 28 | Mourners', 21 |
| 12 | `wreath-house` | -80, 526 | 20 | Mourners', 45 |
| 13 | `hunting-lodge` | -404, -530 | 28 | far from any |
| 14 | `stopped-dial` | 268, -710 | 30 | far from any |
| 15 | `green-maze` | 298, 550 | 38 | far from any |
| 16 | `night-bridge` | -602, 268 | 30 | far from any |

With them the mean way to something is 125 blocks instead of 230, and 52 spots in 100 have something within 120 blocks instead of 19. The small finds (section 6) come on top.

**Four great ones, one on each road, each with a captain and a rule of its own.** Captains are creatures of the pack with a name, a size and set strength. What makes the fight is the place.

- **1. The Westgate** (King's Road). Evenholm's west gate: two towers, one taken down to the third course; behind it two streets of footings, doorsteps, the Court with its **pump, the one thing the clerk of works did not take** (piece `h06`), a market cross. The streets are Long Street and Crooked Row, as on floor 18: whoever has walked the painted town below will know the corners. **Below:** nine cellars joined into a street, 60 long, with three ways down. *Guards:* 4 groups, on the gate, in the market, two below. *Captain, the Gate Sergeant:* he fights in the gateway and calls for the portcullis. It falls between him and whoever hangs back; the two winches on the towers raise it. **Up there one is out of his reach but in the archers'.**
- **4. The Sledge Yard** (Bearers' Road). Great stables of dark timber, half roofed, pens as high as a house, harness for something far too large, a ramp and a loading stage. The king's sledge stood here; its beast now lies on the bridge as the Frostmaw. *Captain, the Kennel Master:* six pens round the ring. He opens one every 20 s. **Bar a pen first (a lever at each) and it stays shut;** bar all six and he comes alone and angry.
- **7. The Physic Garden** (Physic Road). The house of physicians' walled garden: four terraces, a long glasshouse with most panes gone, beds in rows, all grown wild and over the walls. *Captain, the Gardener:* a huge growth in the glasshouse. It heals from four root beds; **each can be cut or burnt with a torch from the brazier at the door.** Pollen clouds drift slowly and never fill the whole house.
- **10. The Choir Steps** (Mourners' Way). An open-air singing place cut into the slope: twelve curved rows, a stage, two wings. *Captain, the Choirmaster:* cannot be hurt while his four voices sing, each at a different corner and height. Each voice silenced changes the music and takes one of his spells. **They start again after 40 s,** so a party splits up and one hunter plans a round.

**Eight smaller ones on or near the roads**

| Place | What it is | Why go in | Guards |
|---|---|---|---|
| **2. The Stone Yard** | hundreds of cut stones in stacks, numbered; two cranes; a counting hut. The road runs past | climb the stacks; the hut's chest; a doorway standing alone with its number | 5, an overseer |
| **3. The Schoolhouse** | two rooms and a bell gable, desks in rows, a map of the town laid in the floor in coloured stone | the map shows where the other places are: it marks the nearest three | 3 |
| **5. The Lantern Tower** | the town's lantern tower, 26 high, broken at the top. It was the last to be taken, because the king could see it from his window, and it was never finished. A stair outside and one inside | climb it. Lighting its basket marks all sixteen places for the hunters there. Best view of the castle in the north | climbers; an archer on top |
| **6. The Old Kings' Barrow** | a long green mound with a stone door; three chambers below | the kings before him, who were allowed to die. **All seven things of a funeral lie here as they should:** what the ash is missing, shown whole. The old kings have their names cut in the stone; the last place is empty and has none | 4 in the last chamber, who do not rise unless something is taken |
| **8. The Fever Lodge** | a long low house in the wood, beds, a drying loft, a cellar with a second way out | two floors in the dark, close quarters | 6, rising in twos |
| **9. The Root Cellars** | a door in a bank under great roots; three round rooms | a spiders' den. The way in is narrow, the way out is not | a brood and its mother |
| **11. The Weavers' Hall** | a hall of twelve looms, tall windows, a dye court with dry vats in every colour | the king's pall was made here. Upper gallery; one loom still has a cloth on it | 5 |
| **12. The Flower Market** (`wreath-house`) | a round market of stone stalls, flower beds and drying racks. The flowers have never faded. The wreath that became the Void Blossom was sent from here (piece `h17`) | cut one and four of the makers come for it | 0 or 4 |

**Four far from the roads, for whoever goes looking**

| Place | What it is | Why go in | Guards |
|---|---|---|---|
| **13. The Hunting Lodge** | the king's lodge deep in the wood, one wing open, trophies, kennels | upper floor, gun room without guns, a cellar. The hunt (4.3) starts here | hounds and their leader |
| **14. The Stopped Dial** | a sundial 50 across laid in pale stone, its pointer 14 high. **Its shadow is dark stone and always shows the same hour** | four small bells stand round it. Rung in the order the hours run, starting at the hour shown, four in the afternoon, they open a stair under the pointer | none above; 3 stone guards below |
| **15. The Green Maze** | clipped hedges 4 high, gone wild, 66 across, a summer house in the middle | three rings, two dead ends with chests. From the middle a gate opens straight out | small hunters inside that one hears first |
| **16. The Night Bridge** | the bridge over the Sallow, five arches, lamps on it, standing in a meadow; below it a ferry stair and a boathouse | walk under it: a door in the third pier. Morrow's first landing | 4, at night 7 |

**How they look.** Pale stone brick, calcite, andesite, mossy brick, dark oak and spruce, slate-grey roofs where any are left. Overgrown by the valley's own plants, vines, moss, roots, flowers in the joints. Old and quiet, not burnt and not black: that is the ash. Every place has one clear outline from the road, one thing to climb, one thing below or hidden, and lamps few and warm.

### 5.1 Room for the story: one written piece in each place
Words: `docs/story/PIECES.md`, set 7, `e01` to `e16` (story session). **One lectern or wall spot in each, free and reachable on foot, never in a chest, never behind a guard who only rises once.** Where it stands, and what the piece asks of the build:

| Place | Piece and spot | The build must show |
|---|---|---|
| Westgate | e01, inside the arch | paper pasted three deep; doorways without doors |
| Stone Yard | e02, the counting hut | a row of doorsteps set aside behind the hut, worn hollow in the middle |
| Schoolhouse | e03, the teacher's desk | the town map in the floor, one stone for each house, whole and unlifted |
| Sledge Yard | e04, the harness room | so a harness room; the winter sledge's empty stand, scraped stone before it |
| Lantern Tower | e05, the top landing | the stair broken into; the top landing can still be reached |
| Old Kings' Barrow | e06, cut round the third chamber | all seven things laid out; the last bed made up, no name |
| Physic Garden | e07, the glasshouse door | the brazier beside it, lit; four root beds |
| Fever Lodge | e08, the drying loft | the way out through the cellar is a drain |
| Root Cellars | e09, the second room, on a jar | children's things in the first room, none in the last |
| Choir Steps | e10, the stage | seven stands for singers, one never used |
| Weavers' Hall | e11, the upper gallery | black cloth on one loom; dry washing troughs |
| Flower Market | e12, the middle stall | flowers in bud and in bloom, none faded |
| Hunting Lodge | e13, the upper floor | few trophies, none large |
| Stopped Dial | e14, on the step | **the dark stone shadow stands at FOUR IN THE AFTERNOON.** The bell puzzle starts at four |
| Green Maze | e15, the summer house | a bench and a swing at the wrong turnings, beside the two chests |
| Night Bridge | e16, the room in the third pier | **all five lamps on the arches lit** |

### 5.2 Milestones for the quest book
`docs/story/QUESTBOOK.md`, chapter `valley`, 18 pages. Hidden, counted for each hunter, everyone who was there: `vale_first`, `vale_all`, `vale_<name>` for the sixteen; `vale_captain_westgate`, `_sledge_yard`, `_physic_garden`, `_choir_steps`; `vale_pair_king`, `_bearers`, `_physic`, `_mourners` (both smaller places of a road seen); `vale_road` (a road quiet, in at least four of its eight fights), `vale_roads` (each road quiet once); `vale_train`, `vale_hunt`. **`Milestones.java` belongs to the story's builder until `claude/story` is reported finished:** the valley only calls them, and an unknown one must do nothing. V1 calls `vale_road` and `vale_roads`.

## 6. Small things between
### 6.1 Rocks and little ruins in the foliage
The owner's own idea: "just adding random rock foramtions and little ruins throughout the folaige i think would help for a bit more sense of sotry". It fits the story as it is: a town that was carried off leaves its edges behind.

**Little ruins: about 150 in the valley, 80 in the Wakewood.** 2 to 7 blocks across, no chest, no guard, nothing to read. A corner of wall two courses high, one doorstep, half an arch, a hearth with a birch growing through it, a line of kerbstones, a gatepost, three steps, a paved patch, a broken column, a garden wall under ivy.
- **They are not scattered evenly. They follow the old streets.** Kerbs and wall stubs near the Westgate lie in the same few directions, thick to the west and south-west, thinner outward. A hunter who notices can walk along a street that is not there. In the north they are kennels and sheds, in the east garden walls, in the south market stalls of stone, in the Wakewood shrines, boundary stones and charcoal burners' huts.
- Sunk 1 to 2 blocks, moss and roots over them, always half in a bush, fern or tree. From ten blocks off one sees that something is there, not what.

**Rock formations: about 120 in the valley, 120 in the Wakewood.** At least twelve shapes, 4 to 16 across, 2 to 9 high, never the same one twice in sight: leaning slabs, a split boulder one can walk through, stacked tors, a ledge with a dry hollow under it, a ring of fallen blocks, a long low rib, a balanced stone, a small arch.
- Stone, andesite, tuff and mossy cobble in the valley, the forest's dark slate in the Wakewood, in tilted beds. Fern, moss and flowers grow in the cracks. They grow out of the ground, never lie on it like a dropped ball.
- More on slopes, ridges and towards the mountains; few in the open meadow; none in the eight views of the castle.
- **They serve the fights:** cover, a ledge for Watchers, a gap for an Ambush. The 32 road fights choose their spots by them.

Placed by position with their own rule, like the valley's trees, so they cost little. About every ninth ruin or rock has something small: a flower that grows nowhere else, a candle, a nest, a coin pot. All of it Minecraft's own blocks. If the story session wants a kind of ruin gone or changed, that is one line in the list of shapes.

### 6.2 Finds
- **Forty finds** off the roads, none within 60 blocks of another: a doorstep with nothing behind it, a stair of six steps, a dry well, a numbered lintel in the grass, a row of gateposts, a mossy statue base, a bench round an old tree, a hunter's cold camp, a small grave with a name, a hedge gate. About one in four has a small chest; one in five has two or three creatures at it.
- **Twelve in the Wakewood** in the same way: hollow stumps with a find, a hanging cage, a charcoal burner's ring, a shrine with a lamp.
- **Six new side trails** to places 3, 8, 9, 13, 15 and 16, made with the old search and as half lost as the old ones.

### 6.3 Signposts and street lamps
The owner: "sign posts with dorections perhaps? and old street lamps too maybe? as long as the build designs are polished liek they have been".

**Signposts: the ten there are, and fourteen new ones.** Same make as the old ones (`ValleyWayside.sign`: the arrow points the true way), so all 24 read as one set.
- One where each side trail to a new place leaves a road, one at each great place's way in, the rest where a hunter has to choose. Two or three boards: the place, its distance in blocks, the Citadel or the next camp.
- Three are older than the others, of stone, and still name streets: *Long Street*, *Crooked Row*, *Quay Street*. They point the true way to where those streets were.
- Two in the Wakewood on each road, where it bends out of sight.
- The four places far from the roads have a board only at their trail's fork, none on the way: the last stretch is for finding.

**Street lamps of Evenholm: about 60.** They stand along the vanished streets of 6.1, so that they draw the town's plan where no wall is left.
- **One design in five states:** whole; leaning; the head hanging by its chain; broken off at half height; only the foot, under moss. Slim, 4 high, stone foot, dark iron post, a lantern in a cage; never a bare fence post with a lantern on top.
- **About one in six still burns,** warm, and nobody lights them. Those on a street are lit in a row that leads somewhere: to the Westgate, the Night Bridge, the Lantern Tower. By night a hunter can follow them from one to the next.
- By day they are found by their outline, by night by their light. A lit one never stands within sight of a lookout's view of the castle, and no more than six burn within 96 blocks.
- The fourteen lantern posts on the roads stay as they are.

**Before either is copied across the valley, one sample of each stands in the game,** is looked at by day, by night and with a shader pack, and is mended until it is as good as the camps. The same goes for the first five little ruins and the first five rocks.

## 7. Finding them
The Greywaste's way (`WASTELAND.md`, section 3), with the same code: a quiet System line with the nearest place not yet seen, and MARK ON MAP. Here every four minutes at most. The Schoolhouse's map and the Lantern Tower mark more. No beacons and no pillars of light: the valley is small enough to see things, and the castle is the beacon.

## 8. Rewards
Below the ash's Lords and the Citadel in every line. **For a party (story session, the lead):** every hunter has their own roll of every chest, the events' strongboxes included, and can read every written piece, also whoever comes later. A captain's first win counts for each hunter by themself.

| | Captain, first win | Again | Strongbox (events) |
|---|---|---|---|
| Reward Boxes | 1 | 0 | 0 |
| Greater Mana Vials | 2 | 1 | 1 |
| Skill Rune | 25 in 100 | 0 | 5 in 100 |
| Stacks of the gates' rank B table | 3 | 1 | 1 |

- Captains come back after 3 days (an hour of play). No graded metal, no finished gear, no Skill Scrolls.
- **Chests in places:** great ones 1 vault, 2 ruin, 2 cache; the others 1 ruin, 1 cache; the Barrow and the Dial 1 vault. Tables `hollow_crown:waste/chests/*` as they are; the finds use `valley/cache`.
- `SystemLoot` counts any table with "chest" in its path. The builder rolls 1,000 journeys and writes down what one hunter carries home from a whole road, against one floor of the descent. **It must be less than floor 1 gives.**
- **Written pieces:** section 5.1.

## 9. Order of building
**Branch `claude/valley-journey-build`,** cut from the newest `claude/wasteland` once its piece 1 is in, with `claude/valley-journey` merged in. It shares that piece's frame (places found by class name, pointing, operator commands). Same new world, same Hollow Crown version if they end together, else the next one.

| Piece | What | Needs |
|---|---|---|
| **V1. The action** | everyday life, 32 road fights, their return, the cleared road | **nothing: no new land, no new blocks. May start at once, from the newest `claude/gates-next`** |
| **V2. The frame** | section 9.1: rows, captains, marks, trails, and the Stone Yard as sample | wasteland piece 1 |
| **V3. The Westgate** | first great place, shows that it all holds | V2 |
| **V4. Choir Steps, Weavers' Hall, Wreath House** | the southern road whole | V3 |
| **V5. Sledge Yard, Lantern Tower, Old Kings' Barrow** | the northern road | V3 |
| **V6. Physic Garden, Fever Lodge, Root Cellars** | the eastern road | V3 |
| **V7. Schoolhouse, Night Bridge, Stopped Dial** | | V3 |
| **V8. Green Maze, Hunting Lodge** | | V3 |
| **V9. Rocks, little ruins, signposts, street lamps** (6.1, 6.3) | may come right after V2: it changes every step of the way | V2 |
| **V10. The finds, the three events, the quiet after the ending** | | V4 to V9 |
| **V11. Each road walked whole** | as a player, on foot, day and night; numbers and pictures for the owner | all |

**If usage or time gets short after V2 (story session, the lead):** the Westgate first, then the Old Kings' Barrow, then the Choir Steps, before anything else of V4 to V8. The quest book's Story section leans on three things, each for every hunter who was there: any place seen, any captain beaten, **the barrow's third chamber reached** (`vale_kings_barrow`: given there and not on arrival, unlike the other fifteen; seeing the barrow still counts for `vale_first`, `vale_all` and `vale_pair_bearers`). Any captain also gives `vale_captain`. Who the captains were: `LORE.md`, section 8.

**Who builds:** V1 the testing PC. V2 on, whoever writes their name into point 7 on `test-results` first, so that nothing is built twice.

V1 and V2 one session each; V4 to V8 up to three at a time, each in its own worktree and branch. Every piece is finished, tested and pushed before the next, so that work can stop anywhere. **If the week's usage gets short: V1 first.** It gives the most for the least.

**Files.** New: `ValeHostiles`, `ValeRoads`, `ValeEvents`, `WasteSite<Name>` for each place. Touched: `ValleyPaths` (trails), `ValleyWayside` (boards), `Marks`, `Valley.woods` (clearings round places). `WasteHostiles` is a pattern to copy from; its helpers may be opened up, its list and **its saved bits may not be touched. The valley gets a saved number of its own.**

**Creatures** (from `families.json`; the builder checks each in the pack and gives each a vanilla stand-in as `WasteHostiles.Who` does):
- King's: `legendary_monsters:haunted_guard`, `haunted_knight`; `born_in_chaos_v1:skeleton_thrasher`, `door_knight`, `fallen_chaos_knight` (elite)
- Bearers': `born_in_chaos_v1:dread_hound`, `dire_hound_leader` (elite); `enderzoology:dire_wolf`; `cataclysm:draugr`, `elite_draugr`, `royal_draugr`
- Physic: `enderzoology:infested_zombie`; `born_in_chaos_v1:zombie_bruiser`, `corpse_fly`, `bloody_gadfly`, `swarmer`; `mowziesmobs:foliaath`
- Mourners': `born_in_chaos_v1:restless_spirit`, `missioner`, `firelight`; `graveyard:wraith`, `acolyte`
- Wakewood: `species:leaf_hanger`, `bewereager`; `born_in_chaos_v1:zombie_lumberjack`, `mother_spider` (elite)

**Known traps**
- The valley's deep forest ran at **14 frames a second** with shaders, measured while another game was running (`valley-land.md`). More creatures cost more: no more than 20 of ours within 96 blocks of a hunter, places and events together. Measure before and after V1.
- `Region.RANGE_INNER` and `Valley.locked`: nothing is built on a locked column. The Wakewood gets creatures and finds only, no new ground.
- The Citadel takes its level from the ground at 280, 0, and the camps read `Terrain`: footings must not change either.
- Rocks and little ruins keep 5 blocks from any path, 25 from a camp and clear of the places, and are never an unclimbable wall across a trail.
- Trees come after the land: a place needs its clearing in `Valley.woods`, or an oak stands in the schoolroom.
- `Bloom` flowers only grass; it must not grow on a place's paving. It also tells the valley that the ending has come.
- Camps count their own creatures: a patrol must never wander into a camp fight.
- Creatures that burn by day need the flag the Graveyard's have (`canBurn=0`), or a road block is ash at sunrise.
- Creatures' own block breaking is off here as in the ash (`EntityMobGriefingEvent`).

**Tests for each piece**
1. Server and client self-test: no failures. Two seeds alike.
2. Without the game (`PlaceCheck`): every chest and guard reached on foot, nothing floats, no pit without a way out. Locked columns compared: 0 different (`LockCheck`).
3. V1: one road walked on foot by day in the whole pack: how many fights, how long between them, how long in all, how often killed, in ordinary gear of the level and in the best. **Wanted: never more than 60 s of walking without something happening, and a road in 12 to 18 minutes.** Then the same on the way back within the day.
4. All eight camps taken with the road fights on.
5. Pictures of each place: from the road, from the way in, inside, by night, with and without a shader pack. **Look and improve; the first version is not the end.**
   Two hunters at one chest and one written piece, the second an hour later: both are paid, both can read.
6. A captain won alone and by two; his rule seen to work; no way to skip it by accident.
7. Frame rate at each place against the same spot before: no more than a tenth less.
8. A report on `test-results` after every piece: what passed, what failed, what nobody looked at.

**Limits:** a place at most 80,000 blocks set and 15 flickering lights. **Stop at 92 percent of the week's usage,** all sessions together, nothing new after 88 (owner).

### 9.1 V2, ready to start
Read on 27 December, 02:45, from the base while it was being written (`claude/wasteland`, not pushed): **check every name below against the pushed code and `HOW-TO-ADD.md` first.** The base already does most of what V2 was for: `Places.PLAN` takes rows anywhere on the map, finds a class `WasteSite<Name>` by its name, and `ValleyFlora` keeps trees off inner places (`Places.nearInner`). So the valley writes no list of its own; section 9's `ValePlaces` and `ValeSite<Name>` are dropped.

What is left, in this order, each step pushed by itself:
1. **Sixteen rows** in `Places.PLAN` with x, z and reach from section 5. Guard ids: the next free block after the ash's, or the valley's own store if the base has one. A place without a class is not in the game, so the rows alone change nothing. Test: two seeds, `LockCheck` 0 different.
2. **The ground stays.** A valley place builds footings and does not shape land. If `WasteSite` shapes by default, turn it off for these. The camps and the ground at 280, 0 must keep their heights.
3. **Captains.** `LordGround.Lord` already takes any creature with health and attack. Missing until proved otherwise: return after 72,000 ticks instead of 144,000, health for a party, a hook for the place's rule. First rule to build and test: the Westgate's portcullis.
4. **Marks:** the nearest three (Schoolhouse), all sixteen (Lantern Tower), for the hunters there only.
5. **Six trails and the boards** (sections 6 and 6.3), in `ValleyPaths` and `ValleyWayside`.
6. **The Stone Yard as sample:** the smallest place by a road, whole, with e02, looked at and mended. It shows that everything above holds. V3 then builds the Westgate.

**For noon on 27 December:** V2 with the Stone Yard is a whole thing. Begin the Westgate only if both are finished and there are three hours left. A place that is not finished stays out by leaving its class out.

### 9.2 V2 as it is built (branch `claude/valley-v2`, 27 December)
**The rows.** Guard ids in the plan's order: 0 to 32 given out, 33 to 59 free, 60 the test place.

**The Stone Yard** (`ValeSiteStoneYard`). Two gateposts to the road, one broken, a lamp on the other; eight numbered stacks, each of one house's stone, each with a low corner as the way up; roof slates and roof beams in stacks of their own; a treadwheel crane with three stones still on the chain; a second crane whose jib came down across a stack; the front door of number 9 on two props, with bare earth where its step was; the counting hut, half its roof gone; seven doorsteps in a row behind it.
- **For `e02`:** an empty lectern in the hut, 12 west, 1 up, 5 south of the middle (world -488, 103, 33), the reader stands east of it. For `places.json` of the story: `"spot": "stone-yard -12 103 5 east"`. From it one looks through the back window at the doorsteps.
- Chests: `ruin` in the hut, `cache` at the end of the gap between the two eastern stacks.
- Guards (id 4): a Haunted Knight as overseer, three Haunted Guards, a Skeleton Thrasher.
- The boards on the stacks carry only numbers (1, 2, 3, 4, 5, 7, 9, 12); 9 is the house of `e02`. Nothing else is written there.

**Trails and boards.** All six trails, a short one from the road to the Stone Yard, and thirteen posts are written down; each trail and each board is there only when its place has a class. Today that is the Stone Yard's alone.
- Only the Schoolhouse's trail leaves a road. The other five leave an old side trail that already comes near, so they are 40 to 160 blocks long and not 200 to 400.
- The Lantern Tower and the Old Kings' Barrow share a post, as do the Choir Steps and the Weavers' Hall.
- New boards say the distance in tens of blocks; the ten old ones are unchanged.

**Checked on 27 December:** locked columns 0 of 3,057,861 different, castle 0, 1,130 valley columns changed; with every trail and board switched on still 0 locked. Two seeds alike at the yard. PlaceCheck: both chests, the lectern and all five guards reached on foot. Guard check on a server with the game's own stand-ins passed. Self-tests: server 1,046/0 (without the gates), client 424/0. Pictures in the game by day and night. **Not checked:** the pack's own creatures there, shader packs, frame rate, a person playing; the other trails and boards only by numbers.

**Again on the merged code (5c851f1d, with `claude/wasteland` 14df5f40):** self-tests server 1,046/0 (without the gates), client 424/0; places, land and ring good; castle 0 different. Locked columns: 50 different near x 2870, z -90, all of them from `claude/wasteland` itself (its version alone gives the same 50); the valley adds none. **They are meant** (wasteland session: loose ash in the roads' beds became solid tuff). Against the baseline of `claude/wasteland` 167d2bff: 0 locked, 0 castle columns different.

**What did not fit in 6.3:**
 two posts in the Wakewood on each road stand on locked columns, and with them it would be more than fourteen. They are not built. The three stone posts with street names wait for the Westgate and the lamps.

### V1 as built (27 December 2026)
In the code: `ValeRules` (every number and creature), `ValeHostiles` (everyday life, quiet places, after the ending), `ValeRoads` (the thirty-two road fights), and in Solo Leveling `ValleyRoads` (the reward). Checked by `ValeCheck`: `bash hollowcrown/tools/test-game.sh :hollowcrown:runValeServer`, with the creatures' own mods and pictures `:hollowcrown:runValeShotsClient`, in the whole pack `:hollowcrown:runPackValeClient`.

- The roads wind: from one fight to the next it is 151 to 528 blocks on foot, 247 on average. The longest stretches have a held camp between.
- A meeting is never far off: after 50 s by day (31 by night) without one, the next look brings it. Walked at 5 blocks a second without fighting, the four roads take 6.2 to 8.6 minutes and never go a minute with nothing.
- In a quarrel every blow takes 6 in 100 of the other's life, whoever strikes, so one side has won after about twenty seconds. They turn on a hunter who strikes or comes within 7.
- **Strength.** Each creature's own health and attack, its weapon counted in, are lifted to its rank's; what is more already stays. The land's level multiplies the whole. At level 97 to 100 in the world:

| Rank | Own health / attack | At level 97 to 100 | Citadel (own health with its half more; least attack) |
|---|---|---|---|
| Small | 28 / 6 | 1,600 / 28 | attack 60 |
| Ordinary | 40 / 9 | 2,300 / 41 | draugr 42 / 95 |
| Strong | 70 / 12 | 4,000 to 5,600 / 54 to 59 | haunted guard 75 / 95 |
| Elite | 120 / 15 | 6,800 / 72 | 225 and more / 170 to 210 |

  The ash's everyday creatures have 10 to 50 health of their own and 1 to 10 attack, 23 and 4 on average. The heaviest in its companies (150 to 200) have more than anything here.

### 9.3 V3, the Westgate, as it is built (branch `claude/valley-westgate`, 27 December)
**What stands** (`ValeSiteWestgate` holds the guards and the captain's rule, `WestgateBuild` every block). The gate looks west; the trail from the road comes round to it. The northern tower is whole but for one corner: guardroom, winch room, a room above, the top. The southern one was taken down to the third course, its winch stands on it in the open. Between them the arch with the portcullis in its slot, three steps up into the town. The town wall is only footings. Behind: Long Street, the Court with its pump and whole paving, Crooked Row, the market with a stepped cross, Quay Street as kerbs that run out in the grass. 24 house footings, doorways without doors, nothing with a roof. 13,042 blocks, vanilla only.
- **Below:** nine cellars knocked through into one street under the eastern houses. Ways down: a cellar whose floor has fallen in, with its own stair (north); a hatch with a ladder in a kitchen floor (east); broad steps from the market (south).
- **For `e01`:** an empty lectern in a niche of the arch's southern wall, 22 west, 3 down, 1 north of the middle (world -696, 101, 129), the reader stands north of it. For `places.json`: `"spot": "westgate -22 101 -1 north"`. White and grey cloths hang round it for the pasted paper, because no vanilla block is a blank sheet. No chest and no fight is needed for it.
- **For `h06`:** the pump is at the middle of the Court, 14 east, 19 north of the middle. Nothing hangs on it yet.
- **Chests:** `vault` in the seventh cellar behind a grille, `ruin` in the third cellar and in the winch room, `cache` in the ninth cellar and in a house between the streets. Plain loot tables, as at the Stone Yard: an own roll for each hunter comes from the pack's Lootr, not from us.
- **Guards** (four groups): gate 2 + 2 archers on the gate and the tower; market 3 + 1 in the Court; below 3; below 3 with two Door Knights by the vault.
- **Stone street posts:** Long Street, Crooked Row, Quay Street, on free columns inside the reach. The names are floor 18's.

**The Gate Sergeant** (a Haunted Knight half as large again, 12,000 health, 150 attack, back after 72,000 ticks).
- He keeps to his post behind the arch and sees 9 blocks until somebody strikes him or comes close, so the lectern can be read in peace.
- He calls when somebody hangs back (over 11 blocks off, over 5 off beyond the portcullis, or more than 5 above him), and in any case once below 67% and once below 34% of his health. Two seconds later it falls. Whoever stands under it is put to one side.
- While it is down: no blow from the other side or from the towers reaches him, two archers stand up on the gate, and with nobody on his side he gets back at most 5% of his health each time.
- One winch lifts it three blocks for 15 seconds, both raise it for good. By itself it comes up after 40 seconds. The town wall is gone, so one can always walk round.
- After a win, a defeat, everybody leaving, or a restart it hangs in its slot again.
- Four short lines over the hotbar say what the winches do. They are instructions, not story; change them in `assets/waste_westgate/lang/en_us.json`.
- **First win**, for every hunter there: a Reward Box, two greater Mana Vials, one in four a Skill Rune, three things of rank B. **Again:** one vial, one thing (`ValeCaptains`, for all four captains to come).

**Changed in the common frame, which other places use too**
- `LordGround`: a Lord's weapon counted only after his attack had been set, so a stand-in with a sword struck for 300 instead of 150.
- `Affixes`: the Lord of a place can no longer roll Regenerating. As an ordinary creature he could: 180 health a second, more than one hunter does.
- `Combat`: the Lord of a place stands as firm as a gate's Lord, whatever creature it is. Else he staggered after 400 of posture, at 12,000 health.
- `SelfTest`: the raid test clears the small magma cubes and slimes that the camp test before it can leave on the same spot. It failed in two of ten runs that way (six checks at once), without any fault in the raids. The check now names whom it counts.
- `block-check.sh`: starts from empty classes. A place left over from another version was built into the "before" as well and so compared with itself.
- New hooks: `WasteSite.risen`, `Explored.captain`.
- `ValleyPaths`: a trail from the King's Road to the front of the gate.

**Where the plan was wrong or silent**
- No trail to the gate was planned; the road passes 42 blocks north of the place's edge and the gate faces away from it.
- "The portcullis falls between him and whoever hangs back" cannot shut anybody out by itself, because the town wall is gone. Hence the rule about blows.
- "Each hunter with their own roll" is true only with Lootr.
- `vale_*` milestones do not exist. `Explored` notes the place as seen and `gate-sergeant` as beaten; nothing else is called.

**Checked on 27 December, on the code merged with `claude/valley-v2` 26f04914:**
- Blocks, against 26f04914: locked columns 0 of 3,057,861 different, castle 0, 4,159 valley columns changed. Two seeds alike.
- `check-all.sh places land roads westgate`: nothing afloat or out of reach, no slope steeper, roads whole. `westgate` is new (`GateWalk`): straight through the arch both ways, both winches from both sides with the portcullis down, the cellars by each way down alone, out again from every spot one can get to. Nine ledges outside the battlements one leaves only by a fall.
- `runAshServer -Pwestgate`, again with `-Pkeep` for a restart (`WestgateCheck`): waking, edge, one and two hunters, the fall, one winch, both winches, rising by itself, win, spoils, return, a hunter alone shut out every time, everybody leaving, death, restart, guards. With the game's own creatures as stand-ins.
- Self-tests: server 1,068/0 without the gates, client 424/0. One of sixteen server runs failed at the known rare one of Lord Crake (a second hunter's health); it now recorded why: he stood at height 79 with the hunters at 280, 201 blocks off, and sees 200. The frame's own check and a whole duel with the ash's newest Lord passed.
- Pictures in the game by day and night (`hollowcrown/tools/gate-views.txt`, `gate-below-views.txt` for those without the game).
- The nearest road fight of V1 (King's Road, 715) stays at least 61 blocks from the middle.

**Again on the code merged with the newest `claude/wasteland` (58616d27), new test world:** server 1,070/0 without the gates, client 424/0, the frame's own check, the captain and the restart run all passed; places, land, ring, roads, westgate good.

**Not checked:** the pack's own Haunted Knight, guards and Door Knights here; how hard the fight feels with real skills; Lootr's own rolls; shader packs; frame rate; a person playing.

**Left for later:** street lamps, little ruins and rocks, the stone train, the other places.

### 9.4 The Old Kings' Barrow, as it is built (branch `claude/valley-barrow`, 27 December)
**What stands** (`ValeSiteKingsBarrow` holds its rule, `BarrowBuild` every block). A long green mound, 11 high at the door and lower towards its tail, 45 long, kerbstones round its foot, seven standing stones along the ridge, an old thorn on the tail. The door looks north to the bend of the Bearers' Road: a shallow forecourt of tall stones with dry walling between them, a lintel, the door's one great leaf drawn aside. Behind it three flights go down in one straight line, so that from the first chamber one sees the fire of the third.
- **First chamber:** standing stones, stamped earth, a roof of slabs each laid a little further in. Oswin, and Brannoc in his boat.
- **Second:** pale plaster under a timber vault. Edrith (bright cloth, flowers, a music box), Corvan (every blanket in the house, a stove).
- **Third:** eight sides, a dark dome on pale ribs. Merrit, Isoldra, Theodric, and beside him the eighth: a smooth stone with nothing on it, a made bed, a folded cloth.
- **The seven things** stand round the third chamber, clockwise from the door: pall (north-east), stone (east), crossing (south-east), fire (south), tears (south-west), grave (west), name (north-west, beside the way out). Order as in `e06`.
- **Names:** seven waxed signs, word for word from `docs/story/NAMES.md`. Nothing else is written there.

**For `e06`:** an empty lectern before the stone full of letters, 7 west, 9 down, 10 south of the middle (world 45, 90, -490), the reader stands south of it. For `places.json`: `"spot": "kings-barrow -7 90 10 south"`. No chest and no fight is needed for it.

**The third chamber reached, for `vale_kings_barrow`:** `Explored.reached(player, "kings-barrow")`, in both mods; the listener hears `reached/kings-barrow`. Saved with each hunter under `hc_vale_known`, kind `reached`. It is given within a second to everybody who stands in the chamber itself, not on its stair, not on the mound above. As a milestone, in the style of the others: `new Milestone("vale_kings_barrow", p -> Explored.reached(p, "kings-barrow"))`. Seeing the place is still `seen/kings-barrow`. No milestone is called from here.

**The four guards** (id 10): a Royal Draugr, an Elite Draugr, two Draugr. They lie under four carved slabs of the third chamber. **Taken means: that chamber's one chest was opened with a right click, or broken.** Looking into it is opening it. They rise for a hunter who has not beaten them yet; for one who has, never again. While they are up, opening it brings no more. A creative or peaceful game does not wake them. Nothing else wakes them.

**Chest:** one, `vault`, on the middle line before the fire (section 8 gives the barrow one vault and nothing else).

**Trail and board.** The board (post by the road at 11, -588) was planned and names the barrow now. **A trail was not planned;** one of 20 blocks leads from the road's bend to the forecourt (`ValleyPaths.LEADS`).

**Choices made here, to change as you like**
- Seven stones on the ridge, one for each king; the thorn; the personal things on the beds.
- The stone with the letters shows carving, no word. The guards' slabs are carved and lie flat, nothing warns of them in words.
- Water: twelve blocks under the boat in the third chamber, closed on all sides. `block-check.sh` therefore names twelve columns "with water". Outside there is none.
- Some of the light below is the game's own unseen light block, so that no monster is born in a dark corner.

**Changed in what others use too**
- `Explored` (both mods): `reached`, the listener's `reached/<place>`; in the Hollow Crown `reachedBy`.
- `ValleyPaths`: the trail. `Proof`: the barrow as a site for comparing seeds. `check-all.sh`: `barrow` (`BarrowWalk`). `build.gradle`: `runAshServer -Pbarrow` (`BarrowCheck`), again with `-Pkeep` after a restart.

**Checked, all on commit 417e34ae** (later commits change documents only)

| Check | Result |
|---|---|
| `check-all.sh places land roads barrow` | 11,321 blocks, nothing afloat or out of reach; roads and land well; 22 of 22 on foot, and out again from all 4,251 places to stand |
| `block-check.sh compare` against 58616d27 | locked columns 0 different, castle columns 0 different; 1,692 valley columns changed |
| `runProofServer`, seeds 1 and 2, site `kings-barrow` | the same checksum, af1a2b9888ea4789 |
| `runAshServer -Pbarrow`, then `-Pkeep` | all passed, both: walking, looking and clicking wake nobody, the chest wakes four, the third chamber is kept for each hunter over a restart, the door alone does not count |
| `runSelftestServer -Pgates=none`, new world | 1,070 passed, 0 failed |
| `runSelftestClient` | 424 passed, 0 failed |
| Pictures in the game, day and night | 38, looked at; vanilla look, no shaders |

**Not checked:** the pack's own Draugr (vanilla monsters stood in), Lootr, shader packs, frame rate, a person playing it. The weakest to look at: from the road's west side trees and bushes hide much of the mound.

**Again on the code merged with the newest `claude/valley-westgate` and `claude/wasteland`, commit 49f87956.** Changed in it: the pall. It was black before a dark wall and not to be recognised; now the black cloth lies over a pale bier three blocks high, its folds hang down over the edge, the wall behind it is pale and a lamp stands beside it. Results: `places land ring roads westgate barrow` all good (11,338 blocks, 22 of 22 on foot, out again from all 4,242 places to stand); against 5a41c91a without the barrow's class 0 locked and 0 castle columns different; seeds 1 and 2 alike at the barrow (697b3a10ec395c58) and at the Westgate (4520ed59fee04b09); the barrow's check, its restart, the Westgate's captain and the frame's check all passed; server 1,070/0 without the gates on a new world, client 424/0; 19 pictures of the front and the third chamber looked at. `-Psites` of `runProofServer` takes one name, not a list: with a list it checks nothing and still ends well.

### 9.5 The Choir Steps, as they are built (branch `claude/valley-choir`, 27 December)
**What stands** (`ValeSiteChoirSteps` holds guards, music and the captain's rule, `ChoirBuild` every block). A half bowl of twelve curved rows, open to the west: six low ones, a walk, six high ones, and above them a walk of columns with a pointed arch and its bell. Below lies a round floor, then the stage with a panelled front and a broken back wall. The ground here is lowest in the west and rises only four blocks to the east, so the rows stand in a grass bank of their own; nothing of the land was moved. Pale stone (calcite, diorite, andesite, a little quartz), moss, vines, flowers, an old oak where the south-eastern rows have slumped.
- **Northern wing:** a tower of three floors, the top one open, under what is left of a slate roof. **Southern wing:** a ruin without a roof, a birch in it.
- **Below the stage:** a vaulted room for costumes and music, a cellar beside it, a stair down from each wing.
- **Ways in:** a vaulted passage under the high rows from the road (east), a lane on the north side, one on the south side, and round the back wall.
- **The stage:** seven stands in a row for singers. The middle one is new, pale wood, its candles never lit; the others are worn, one has lost its board. Nothing is written there.

**For `e10`:** an empty lectern on the stage's northern end, 24 west, 2 up, 9 north of the middle (world -152, 104, 733), the reader stands north of it. For `places.json`: `"spot": "choir-steps -24 104 -9 north"`. It is 17 blocks from the captain, who sees 5 far: nobody has to fight to read it.

**The captain, the Choirmaster** (`choirmaster`, the pack's `graveyard:acolyte`, a vindicator where that mod is missing; 12,000 health, 150 attack, back after 72,000 ticks). He stands on a stone in the middle of the floor and hums. The first blow, however hard, only wakes him.
- **Four voices** (hooded figures that glow through walls) stand on the tower's top, on the highest row in the north-east, on the slumped rows in the south and in the cellar: 13 and 10 and 4 up, 8 down. Each sings one of four parts, notes over its head. While one sings, a blow on him does nothing: a chime, a thread of light from each voice that still sings, and a line with their number.
- **Three blows from within ten blocks silence a voice,** whatever they are dealt with; faster than 0.4 s apart they count as one. Its part drops out of the music and its spell is gone.
- **The forty seconds count from the voice silenced last.** So a hunter alone has forty for each part of the round. When they are over, every silent voice sings again.
- **His spells,** each shown on the ground before it strikes: a high note falls on a hunter (tower), a ring runs out over the floor, jump (north-east), a straight line, step aside (south), a low note that drags at the feet (cellar). They hurt 0.7, 0.5, 0.8 and 0.15 of his attack; armour counts, parrying does not. With all four silent he has none, leaves his stone and fights with his blade.
- **Nothing of it is a block and nothing is saved:** after a win, a defeat, everybody leaving or a restart there is nothing to put right.
- **The music** is written for this place: six lines of eight beats and one of silence, half a second to a beat, played with the game's flute, chime, harp and didgeridoo notes from where each voice stands. It follows the game's slider for jukeboxes and note blocks.

**Told to the player** (`assets/waste_choir_steps/lang`), above the hotbar:

| When | Line |
|---|---|
| the fight begins | Nothing hurts him while his four voices sing. Go to each and strike it. |
| a blow on him in vain | Nothing hurts him yet. Voices still singing: 3. |
| a voice struck from too far | Too far away. Go up to the voice and strike it. |
| a voice falls silent | One voice is silent for 40 seconds. Still singing: 3. |
| the last one | All four are silent. For 40 seconds you can hurt him. |
| ten seconds left | The voices sing again in 10 seconds. |
| they sing again | The voices sing again. |

**Guards** (ids 19, 20, 21): the plan names none, these are chosen from section 9's southern creatures. Four on the high rows (three wraiths, an acolyte), three by the southern wing and three below the stage (two acolytes and a wraith each). **Restless spirits do not work here:** by day, in dry weather, their own mod takes them away as soon as they stand under open sky. The road fights that use them (SPIRIT in ValeRules) should be looked at for the same.

**Chests:** five: a vault below the stage, a ruin chest on the tower's second floor and one in the southern wing, two small ones in the cellar and in a cupboard of the passage.

**Trails and board.** The board (post by the road near -28, 780) was planned and names the Choir Steps now, not the Weavers' Hall. **Trails were not planned;** two lead there: from that post to the passage, and a few steps from the old side trail in the north to the northern lane (`ValleyPaths.LEADS`).

**Choices made here, to change as you like**
- The seats look west because the ground is lowest there; the slumped corner with the oak; the tower.
- Who the captain and the voices are, three blows, ten blocks, five blocks of sight, forty seconds counted from the last voice.
- Candles burn at the stage's edge, by the middle stair and at three voices' stones, so that the place can be read at night.

**Changed in what others use too**
- `ValleyPaths.LEADS`: the two trails. `Proof`: the place as a site for comparing seeds. `check-all.sh`: `choir` (`ChoirWalk`). `build.gradle`: `runAshServer -Pchoir` (`ChoirCheck`), again with `-Pkeep` after a restart; the ordinary ash check stays out of the way then. `Shots`: five scripted views of the fight (`tools/choir-fight-views.txt`).
- The captain's frame, `ValeCaptains` and what the Westgate and the barrow use are untouched.

**Checked on commit f335bd14** (later commits change documents only; the rows marked * ran on 531c7d5a, which differs from it in one number of the captain's walk and in no block)

| Check | Result |
|---|---|
| `check-all.sh places land ring roads westgate barrow choir` * | 30,621 blocks, nothing loose, afloat or out of reach; land, ring and roads well; every row, both wings, the room below, the voices and the lectern on foot, each way in alone, and out again from all 9,080 places to stand |
| A hunter's round (`ChoirWalk`) * | no way between two voices is longer than 105 blocks, 24 s at a walk |
| `block-check.sh compare` against 5a41c91a * | locked columns 0 different, castle columns 0 different; 6,111 valley columns changed |
| `runProofServer`, seeds 1 and 2, site `choir-steps` | the same checksum, 00d910943e391f5a |
| `runAshServer -Pchoir`, then `-Pkeep`, with vanilla stand-ins | all passed, both |
| the same two with the pack's Graveyard and Born in Chaos in the game | all passed, both |
| `runSelftestServer -Pgates=none`, new world | 1,070 passed, 0 failed |
| `runSelftestClient` | 424 passed, 0 failed |
| Pictures in the game, day and night, five of them of the fight with the pack's creatures | 31, looked at; vanilla look, no shaders |

**Not checked:** a person playing the fight or hearing the music (only that each part is played and falls silent is checked), the lines above the hotbar in a picture, the whole pack at once, Lootr, shader packs, frame rate. The solo win in the check is a simulated hunter who needs the walking times above and strikes for 300 every 0.6 s: 186 s, two rounds. The weakest to look at: from the road, 100 blocks off, trees leave only the arch to be seen; at night the rows are dark.

### 9.6 The places are quiet ground for the everyday monsters (27 December)
`ValeHostiles.toPlace` reads the places' own list, so every later place is covered without another line. None comes out within 14 blocks of an edge (`QUIET_PLACE`) or near a boss fight that is on; one that strays in lets go and turns back, ten blocks in it is gone (`QUIET_DEEP`); a hunter inside a place meets none. Before, they stood among the Choirmaster and began his fight: his check failed in 4 of 6 runs. After: 5 of 5 passed. `ValeCheck` asks for them in every built place. Branch `claude/valley-places-quiet` holds the mend alone, `claude/valley-next` the Choir Steps with it.

## 10. What the plan leaves out
No new carved Lords, no new blocks, no new gear, no change to the camps, the Citadel, the land's shape, the mountains or the ending, no quest pages (story session).

## 11. For the owner to change
| Choice | Now | Instead, for example |
|---|---|---|
| How many fights on a road | eight fixed, a meeting every 40 s besides | six and every 60 s; or ten |
| How fast they come back | after one day of play, 20 minutes | only once for each hunter, as in the ash |
| Captains | four, creatures of the pack with a place that makes the fight | carved Lords of our own, as in the ash: about as much work again as all sixteen places |
| Ruins | sixteen places, 52 finds, some 230 little ruins and 240 rocks | only the four great ones |
| Looking at the castle | lookouts and the causeway's foot are quiet | monsters everywhere |
| After the ending | quiet by day, monsters at night | nothing changes |
| The town | Evenholm, carried off to build the Citadel (from the lore). **All ruins, no street of standing houses (owner, 27 December: "Keep it all ruins")** | |
