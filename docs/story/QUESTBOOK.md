# The quest book, second edition

Made by `tools/GenQuests.java`. What is true behind it: `LORE.md`. What is found: `PIECES.md`. **State, 27 December 2026: 18 chapters with 233 pages built; `valley`, `vigil`, `lords`, `secrets`, `fw_beacons`, the new pages of `gates` and four of `reading` wait for what they ask for (`BUILT.md`). Spoilers: not for the owner, who wants to play it fresh.**

## 1. What stays
- **Nothing is mandatory.** Nothing in the pack asks for a page.
- Every page pays a share of the hunter's own level (`/system reward`). Anything done early counts.
- A line between two pages only where the later one cannot be done first.
- **All 209 pages keep their keys**, so nobody loses progress. Pages may move to another chapter: an id is made from the key, not from the chapter. Chapter file names of today stay too.
- Pages not named below keep text, task, reward and place exactly.

## 2. What is new
| | Today | New |
|---|---|---|
| Groups | 3 | 5 |
| Chapters | 15 | 22 |
| Pages | 209 | 298 |
| Story | one short grey line on some pages | a grey line on every page of the story, in the voice of the porter's book |
| Wasteland | none | a chapter for the ash, a chapter for its Lords |
| The way in | none | a chapter for the sixteen places and the fights of the valley |
| Lore | none | a reading list and eleven riddles |
| Secrets | none | a chapter whose pages cannot be seen until they are done |

**The five groups, in this order:** The Bell · The Ash · The Reading Room · The Hunter · Side Books.

| Order | File | Title | Group | Pages |
|---|---|---|---|---|
| 1 to 6 | `awakening`, `crown`, `kingswake`, `spire`, `patient`, `forever` | as today | The Bell | 9, 11, 14, 16, 14, 12 |
| 6b | `valley`, right after `kingswake` | The Town That Isn't There | The Bell | 18 |
| 7 | `vigil` | VII. The Ashen Vigil | The Ash | 17 |
| 8 | `lords` | VIII. Seven Things Bury a King | The Ash | 10 |
| 9 | `reading` | The Reading List | The Reading Room | 11 |
| 10 | `questions` | Eleven Questions | The Reading Room | 13 |
| 11 | `secrets` | Things Nobody Asked | The Reading Room | 10 |
| 12 to 15 | `gates`, `jobs`, `arms`, `endgame` | as today | The Hunter | `gates` +5 |
| 16 | `lands` | Rare Lands | Side Books | 12, moved out of `exploring` |
| 17 to 21 | `exploring`, `dragonkind`, `smithing`, `work`, `cooking` | as today | Side Books | `exploring` 12 fewer |

The builder counts again: the generator prints the sums, and **this table is corrected to what it prints**, not the other way round.

**Printed on 27 December 2026: 18 chapters, 233 pages.** awakening 9, crown 11, kingswake 14, spire 16, patient 14, forever 11, reading 7, questions 13, gates 12, jobs 11, arms 8, endgame 21, lands 12, exploring 15, dragonkind 31, smithing 10, work 10, cooking 8. The 209 keys of the first edition are all there (`tools/questbook-first-edition.txt`).

## 3. How it looks
- **At most 18 pages in a chapter that is new or touched, and no two nearer than 1.75.** Today's tidy grids (dragons, hunts) stay.
- **Shapes mean something, everywhere the same:** hexagon = the way of the story; gear = a dare; square = a floor; circle = something to do; **diamond = something to read; octagon = a Lord.** The first page says so in one line.
- **One picture in each new chapter** (`images` in the chapter file; the mod has them), drawn by our own tool, quiet, dark, behind the pages at about a third of full strength, never under text: the ash ring as a map with four roads (`vigil`), seven lamps in a half circle (`lords`), the ghost of a street plan (`valley`), an open night book (`reading`), a wall of small drawers (`questions`), nothing at all but one candle (`secrets`). PNG in the pack's own resource folder, no wider than 1,024. The story's six chapters each get a narrow band at the top: hedge road, five rings, the four roads, the lift shaft, the red ribbon, flowers.
- Titles at most 26 letters, subtitles at most 45. A page's text at most 70 words, in blocks of one to three lines with an empty line between.
- Grey italics are the porter speaking. White is the plain guide. A **heading in gold** only where a page holds two different things.
- Page size 1.0; 1.5 for a step of the story; 2.0 for an ending. Icons are items of the pack that show the thing.
- A chapter can be read from left to right, or from top to bottom, never both.

- **Easy to read.** Grey lines are light grey, never dark grey, on the book's dark page. No meaning hangs on colour alone: shape and words say the same. Every page says in plain white words what to do and where, even if its grey line is a joke.

## 3b. Playing with friends
FTB Quests shares pages inside an FTB team: what one member finishes is finished for all. Therefore:
- **The quest book never holds an answer.** Answers stand only in the System's own Records, which belong to one hunter. A friend who has read everything cannot spoil a riddle through the book.
- Everything is counted for each hunter (milestones). Whoever joins a world in week three can still read, see and finish all of it.
- A place counts as seen, a Lord as beaten and a gate as cleared for **every hunter who was there**, not only for the one who struck last.
- Dares "alone" mean alone in the fight, not alone on the server.
- A finished team page pays every member by their own level (`/system reward` runs for whoever takes it). The builder tests this with two hunters in a team and two without.
- **Titles that give an ending away wait:** `sp_quiet` and `fw_open` show no text, and if the mod allows it no title, before floor 20 is won.

## 4. The voice
All grey lines are by one person: **Perrin Dole, night porter.** He is polite, short, never explains, and calls the hunter "sir or miss" only on the first page. A player learns who he is on floor 1 (`f01`), and at the end (`z1`). The book's own title stays *Hunter's Handbook*; its subtitle, if the mod shows one, is *kept at the desk*.

No grey line may answer a riddle. No grey line may say a king's name was lost; only that nobody says it.

---
## I. The Bell (`awakening`, 9 pages)
Layout as today. Only grey lines are added; `aw_start` gets one new white line.

| Page | Grey line |
|---|---|
| `aw_start` A Bell in the Night | *Good evening, sir or miss. Somebody is ringing. Do sit down a moment first.* |
| `aw_level5` The Window | *I have opened a chart for you. It is only so that we both know how you're getting on.* |
| `aw_level10` It Knows Your Name | *I've your name down now. I had to ask how it's spelled.* |
| `aw_rank_d` Counted Among Hunters | *A pass for the day room. Keep it on you.* |
| `aw_stats` Spend Your Points | *Something has been left at the desk for you. No sender.* |
| `aw_skill` A Skill of Your Own | *One learns by doing the round, I always say.* |
| `aw_daily` The Daily Quest | *Something small each day. You would be surprised.* |
| `aw_streak` Seven Days | *Seven nights running. I've put a star by it.* |
| `aw_home` Somewhere to Come Back To | *He had a place like this once, with a gate that sticks.* |

New white line in `aw_start`, last: "Six-sided pages are the story, diamonds are things to read, gears are dares. Everything else is simply something to do."

## II. The Sickening Road (`crown`, 11 pages)
| Page | Grey line |
|---|---|
| `cr_land10` The Fallows | *Nobody sows here any more. They were thanked for their contribution.* |
| `cr_land30` The Palereach | *The colour is going out of things.* |
| `cr_land60` The Feverwold | *It is a fever. It isn't the land's.* |
| **`cr_land85` The Dirgemoor (new)** | *You may hear singing. I would not join in.* |
| `cr_level85` Ready for the Shroud | *That's a visitor's pass, that is. I haven't given out one of those in a while.* |
| `cr_fog` Through the Shroud | *Mind the hem.* |
| `cr_hunt` A Marked Hunt | *If you've a moment, there's a thing by the side door.* |
| `cr_raid` Somebody Else's Ruin | *Every house has its own trouble. This is somebody else's.* |
| `cr_nether` Below the World | *Not our cellar. Ours is deeper.* |
| `cr_end` Outside the World | *You won't hear me out there. I shall keep your place.* |
| `cr_level50` Halfway to a Hundred | *Half. He has asked twice how you're getting on.* |

**`cr_land85`**, hexagon, subtitle "Reach land level 85", icon `minecraft:soul_lantern`, task `land_85`, 30%, after `cr_land60`. White: "The last country before the wall of fog. Everything here is a match for a hunter in good armour, and it comes in numbers." The story row becomes six pages: x 0, 2, 4, 6, 8, 10.

## III. Kingswake (`kingswake`, 13 and 1 new)
| Page | Grey line |
|---|---|
| `kw_camp` The First Fire | *They came for a funeral. They were told: one night.* |
| `cr_heart` The Stillvale | *There was a town here. I used to buy my bread in it.* |
| `kw_warden` The Warden of the Road | *Four came to stand by the coffin. They're still standing.* |
| `kw_last` Maledictus | *Somebody had to keep the throne warm.* |
| `kw_cleared` Louder | *So why is the bell louder? Lower, if you would.* |
| `kw_paladin` | *He said nobody would pass until the king walked out. He's a man of his word.* |
| `kw_aptrgangr` | *That's the steward. He gave notice, and then he came in to work.* |
| `kw_apostle` | *Half of him prayed for one thing and half for the other.* |
| `kw_abomination` | *What was taken out. It wasn't thrown away.* |
| `ex_camps3` | *A light in a window does a great deal of good.* |
| `ex_camps10` | *Ten. I can see some of them from here, or like to think so.* |
| `ex_camps28` | *Every one. I never thought I should write that down.* |
| `kw_hoards` | *Lost property, some of it. Help yourself.* |

New: **`kw_lintels` House Numbers**, circle, "Read three pieces in the Citadel, then look at its walls", icon `minecraft:chiseled_stone_bricks`, task `lore_house_3`, 15%, at (10.25, 5). Grey: *Good stone. It had been used before.* White: "Books lie open on desks and lecterns all through the castle. Nothing asks you to read them. They are kept in your System's Records once you have."

## IV. The Infirmary (`spire`, 15 and 1 new) and V. The Patient (`patient`, 13 and 1 new)
Layout stays: floors one under the other, dares to the side. Each floor keeps its one grey line of today, except these, which then fit the voice:

| Page | Grey line |
|---|---|
| `sp_enter` floor 1 | *My old desk. Do ring if there's nobody there.* |
| `sp_3` | *Nine hundred arms, and all he wanted was a hand.* |
| `sp_5` | *That's Ambrose. He'll want to measure you.* |
| `sp_10` | *"I promised him."* (as today) |
| `sp_12` | *The beds are made. She never could leave a bed.* |
| `sp_14` | *Somebody wrote all the names down first.* |
| `sp_18` | *Every roof is right. I checked, from memory.* |
| `sp_19` | *Every bed is his. That's my bell on the desk.* |
| `sp_20` | *He only ever wanted someone to come.* (as today) |
| `sp_quiet` The Bell Stops | *It is very quiet. I had forgotten what the clock sounds like.* |

- `sp_enter` gets a white line at the end: "Something to read lies in your chest the first time you clear a floor."
- New in `spire`: **`sp_pages1` Ten Pages**, diamond, "Read the pieces of floors 1 to 10", task `lore_floors_10`, 40%, at (5, 11). Grey: *I did say it was a long night.*
- New in `patient`: **`sp_pages2` Bedside Reading**, diamond, "Read the pieces of floors 11 to 20", task `lore_floors_11` (the second ten; `lore_floors_20` is all twenty), 60% and one Skill Rune, at (5, 8). Grey: *The last one is addressed to you.*
- `sp_quiet`, white: "The story of the bell is over. Another waits in the ash, and a third in your Records, if you like that kind of thing. The valley will be in flower the next time you walk through it."

## VI. The Forever World (`forever`, 11 and 1 new)
`fw_open`: *Round finished.* All others keep their text and get no grey line: the porter has gone off duty.
New: **`fw_beacons` News from Home**, circle, "See a beacon burn, after the king is at rest", icon `minecraft:campfire`, task `beacons_after` (within 60 blocks of a burning great basket), 50%, optional, at (5, 7.5). White: "Four towers stand in the ash, and each carries a great fire basket that was never used. Go and look at one now."

---
## VII. The Ashen Vigil (`vigil`, 17 pages)
*A funeral is waiting in the ash.* Icon `minecraft:soul_lantern`. Layout: a ring. Four landmarks at the four winds, the new places round the edge as they lie on the map (north is up), four words of help in the middle. So the page is a map, and the picture behind it is the land.

White texts name what is there and how it is found. **No page needs anything but going there.** Tasks: `place_<name>` = the hunter has come within 60 blocks of its edge (the System's own "seen").

| Key | Title, subtitle | Text (grey, then white) | Icon | Pay | At |
|---|---|---|---|---|---|
| `va_first` hexagon | Ash on Your Boots · See any place in the ash | *They'll nod to you. Nod back.* / The System names the nearest place you have not seen, with its direction and distance. Off the roads nothing else will. | `minecraft:gray_dye` | 15 | 0, -1 |
| `va_beacon` hexagon | A Light on the Rim · Climb a beacon tower and light its watch lamp | *I'd forgotten we had those.* / Four towers stand between the roads. Light the small lamp at the top, and the keeper's chart marks everything in its quarter of the ring. If a friend lit it before you, climb up all the same: you get the marks too. | `minecraft:campfire` | 25 | -1.75, 0.75 |
| `va_ten` | Ten Graves Wide · See ten places | *You're getting about.* / More than forty places stand out here. Most have a chest, a few have a cellar, and one has a bed. | `minecraft:compass` | 30 | 1.75, 0.75 |
| `va_all` gear | The Whole Round · See every place in the ash | *All of it. On foot, I suppose.* / Every ruin, ground, tower and cellar inside the wall of fog. | `minecraft:filled_map` | 100, 1 Skill Rune | 0, 2.5 |
| `va_arch` | Broken Arches · West, by the King's Road | *The gallery. One cushion on the front bench.* / A stair in the second pier goes up to the ledge. | `minecraft:calcite` | 10 | -5.25, 0 |
| `va_tower` | The Sunken Tower · North, by the Bearers' Road | *She rang herself into the ground, that one.* / Go in at the window and down. | `minecraft:bell` | 10 | 0, -5.25 |
| `va_trees` | The Stone Trees · East, by the Physic Road | *Oaks. They kept the height.* / There is a hollow under the greatest root, and the fallen one can be walked through. | `minecraft:basalt` | 10 | 5.25, 0 |
| `va_bastion` | The Fallen Bastion · South, by the Mourners' Way | *They could have walked in.* / Five points, one keep, a strongroom below it. | `minecraft:chiseled_deepslate` | 10 | 0, 5.25 |
| `va_town` | The Waiting Town · South-west | *Rooms by the night.* / Houses under the ash to their gutters. Three of them share a cellar. | `minecraft:dark_oak_door` | 20 | -3.5, 3.5 |
| `va_quarry` | The Headstone Quarry · East | *Everything cut but the date.* / Five terraces down. The black one at the bottom is a king's. | `minecraft:polished_deepslate` | 20 | 5.25, -1.75 |
| `va_cistern` | The Cistern Deep · South | *There's a drain in our reservoir. I never asked where it goes.* / The largest cellar in the ash. Three levers let the water out of its hall. | `minecraft:prismarine_bricks` | 30 | -1.75, 5.25 |
| `va_king` | The Unfinished King · North-west | *It's a good likeness.* / Lying in the dunes in pieces. You can climb in at the neck and look out at the eyes. | `minecraft:quartz_pillar` | 20 | -3.5, -5.25 |
| `va_aqueduct` | The Dry Aqueduct · North | *We were always told it was borrowed.* / The way across is on top, and part of it is missing. | `minecraft:stone_bricks` | 20 | -1.75, -5.25 |
| `va_mills` | Windmill Row · South | *Fresh bread. Do be careful.* / From the middle mill one can see the next beacon. | `minecraft:hay_block` | 15 | -1.75, 7 |
| `va_fort` | The Breakers' Fort · East | *Nineteen of them. I did tell them: lower.* / Two great throwers, aimed at the fog from the inside. | `minecraft:spruce_log` | 20 | 5.25, -3.5 |
| `va_chapel` | The Bone Chapel · North | *One sermon, two hands.* / The way in is the round window in the gable. | `minecraft:bone_block` | 20 | 1.75, -5.25 |
| `va_rest` | Two Kind Places · A warm bath, and a bed for the night | *Warm water, and somebody else's soup. I am glad those are left.* / Steam Terraces, west: nothing out here will touch you in the water. Caravanserai, west: a room with a bed and a fire. | `minecraft:white_bed` | 20 | -5.25, -1.75 |

Pages of places that are not built yet are **left out of the file** until their `WasteSite` class is there; the generator holds them in a list with the piece that brings them.

## VIII. Seven Things Bury a King (`lords`, 10 pages)
*Six of them are out in the ash.* Icon `minecraft:black_banner`. Layout: half a circle of six octagons, open at the bottom; the Cortege, large, in the middle; one page above, two below.

| Key | Title, subtitle | Text | Icon | Pay | At |
|---|---|---|---|---|---|
| `lo_start` hexagon | A Pall, a Stone, a Fire · Beat any Lord of the ash | *Everything was ordered in good time. It was only that nobody needed it.* / Six Lords, each on ground of their own, each with a sign that shows from far off, best at night. They are stronger than the land around them. Each comes back after six days. | `minecraft:candle` | 30 | 0, -5 |
| `lo_crake` | Tobit Crake · The grave | *He'll have one ready for you. It is a courtesy.* / Sunken graveyard, east by south. Watch the candles on his hat: the right door glows first. Lure him to a grave that fits. | `minecraft:iron_shovel` | 40 | -4.5, 2 |
| `lo_vael` | Vael, the Ash Ray · The pall | *Do not bring cheese.* / A fin going round in pale dunes, west. It swims in ash and not in rock: stand on a rock and let it come. | `minecraft:black_wool` | 40 | -4.5, -0.5 |
| `lo_morrow` | Morrow, the Dry Ferryman · The crossing | *Back shortly.* / A lantern at the height of a roof, south-east. When he calls the river, get up the steps. | `minecraft:lantern` | 40 | -2.25, -2.5 |
| `lo_cairn` | Hodrik Cairn · The stone | *He put up one for everybody else.* / He sits in the notch of a black ridge, north. Break his cairns before he needs them. | `minecraft:cobbled_deepslate` | 40 | 2.25, -2.5 |
| `lo_ignace` | Ignace, the Pyrekeeper · The fire | *He has put out a great many matches.* / Four fires round a black stack, south-west. Put out the braziers; he has to bend down to light them. | `minecraft:blaze_rod` | 40 | 4.5, -0.5 |
| `lo_veda` | Veda, the Last Mourner · The tears | *Quietly, please. She's listening for somebody.* / Something tall on the white flats, north-east. Under the veil she hears and does not see. Stand still. | `minecraft:ghast_tear` | 40 | 4.5, 2 |
| `lo_cortege` size 2 | The Cortege · The bier, and nobody on it | *Lift, they were told. Nobody ever said: down.* / Each Lord who falls lights a lamp on the Vigil Field, south-west. When all six burn, ring the hand bell there at night. | `minecraft:black_banner` | 100, 1 Skill Rune, 2 Reward Boxes | 0, 0.5 |
| `lo_alone` gear | One Mourner · Beat any Lord of the ash alone | *I'd have come along, but there's the desk.* / Only you inside the ring, from the first blow to the last. | `minecraft:netherite_sword` | 50 | -1.75, 4.5 |
| `lo_seventh` hexagon | The Seventh Thing · Something nobody holds | *A pall, a stone, a crossing, a fire, tears, a grave. That's six. Count them again.* / Nobody holds the seventh. Everybody you might ask will tell you that they do not say it. When you know what it is, there is a stone that wants it. **If you found it out before your friends did: hush.** | `minecraft:name_tag` | 100 | 1.75, 4.5 |

`lo_seventh`: task `king_named` (this hunter has given the name to the stone at the bottom of the Headstone Quarry). What follows is theirs alone, in Records: the stone's page (`z3`) and under it the porter's line *Thank you. I never could, I'd promised. It is a good name for a country.*

**Directions in this chapter and the one before** ("south-west", "by the King's Road") are the plan's of 27 December. Places may still move: the generator takes the direction from `Waste.site` where it can, and the builder checks each against the finished map.

---
## The Town That Isn't There (`valley`, 18 pages)
*Mind the doorsteps.* Icon `minecraft:chiseled_stone_bricks`. The places and fights are those of `docs/overhaul/VALLEY-JOURNEY.md`. Layout: a map again, north up, the castle's place in the middle; each road has its great place and, outside it, a page for its two smaller ones; the four far places stand in the corners.

| Key | Title, subtitle | Text (grey, then white) | Task | Icon | Pay | At |
|---|---|---|---|---|---|---|
| `ev_first` hexagon | Somebody Lived Here · See any place of the old town | *There was a baker on that corner.* / Sixteen places stand along the four roads and away from them. The System names the nearest you have not seen. | `vale_first` | `minecraft:cobblestone_stairs` | 15 | 0, 0 |
| `ev_westgate` octagon | The Westgate · Beat the Gate Sergeant | *Papers, please. He does mean it.* / King's Road, west. When the portcullis falls between you, the winches on the towers raise it. | `vale_captain_westgate` | `minecraft:iron_bars` | 30 | -3.5, 0 |
| `ev_sledge` octagon | The Sledge Yard · Beat the Kennel Master | *He was always fond of them. It was people he couldn't do with.* / Bearers' Road, north. A barred pen stays shut. | `vale_captain_sledge_yard` | `minecraft:lead` | 30 | 0, -3.5 |
| `ev_garden` octagon | The Physic Garden · Beat the Gardener | *I'd not smell those.* / Physic Road, east. It heals from its roots, and there is a brazier at the door. | `vale_captain_physic_garden` | `minecraft:flowering_azalea` | 30 | 3.5, 0 |
| `ev_choir` octagon | The Choir Steps · Beat the Choirmaster | *From the top, he'll say. He always says it.* / Mourners' Way, south. While his voices sing, nothing hurts him. Split up, or plan a round. | `vale_captain_choir_steps` | `minecraft:note_block` | 30 | 0, 3.5 |
| `ev_king` | Slates and Stones · The Stone Yard and the Schoolhouse | *They numbered everything. Very proper.* / Both by the King's Road. The map in the schoolroom floor shows more places. | `vale_pair_king` | `minecraft:brick` | 15 | -5.25, 0 |
| `ev_bearers` | High and Low · The Lantern Tower and the Old Kings' Barrow | *One for looking out, one for lying down.* / Both by the Bearers' Road. Light the tower's basket, and all sixteen places are marked for you. | `vale_pair_bearers` | `minecraft:lantern` | 15 | 0, -5.25 |
| `ev_physic` | Beds and Roots · The Fever Lodge and the Root Cellars | *I would knock, at the second.* / Off the Physic Road, in the woods. Bring a light, and a way out. | `vale_pair_physic` | `minecraft:cobweb` | 15 | 5.25, 0 |
| `ev_mourners` | Cloth and Flowers · The Weavers' Hall and the Flower Market | *You may look. I shouldn't pick any.* / Both by the Mourners' Way. | `vale_pair_mourners` | `minecraft:white_tulip` | 15 | 0, 5.25 |
| `ev_lodge` | The Hunting Lodge · Deep in the north-western wood | *He never hit a thing. He liked the walk.* / No road goes there, only an old trail. | `vale_hunting_lodge` | `minecraft:goat_horn` | 20 | -3.5, -3.5 |
| `ev_dial` | The Stopped Dial · Far to the north-east | *Is it still that late?* / Its shadow never moves. Four bells stand round it, and the day has an order. | `vale_stopped_dial` | `minecraft:clock` | 20 | 3.5, -3.5 |
| `ev_maze` | The Green Maze · Far to the south-east | *Planted for somebody small.* / High hedges, gone wild. From the middle there is a quick way out. | `vale_green_maze` | `minecraft:oak_leaves` | 20 | 3.5, 3.5 |
| `ev_bridge` | The Night Bridge · Far to the south-west | *It still has its lamps lit. Nobody lights them.* / Five arches in a meadow. Look underneath. | `vale_night_bridge` | `minecraft:stone_brick_wall` | 20 | -3.5, 3.5 |
| `ev_road` | One Road Quiet · Win all eight fights of a road in one day | *It won't last. But it's kindly meant.* / They come back after a day. Being in at least four of the eight is enough. | `vale_road` | `minecraft:iron_sword` | 25 | -1.75, 0 |
| `ev_roads` gear | All Four Ways · Quieten each road once | *All four! And back by supper.* / Not on the same day, unless you like. | `vale_roads` | `minecraft:compass` | 60, 1 Skill Rune | 1.75, 0 |
| `ev_train` | The Last Load · Stop the stone train | *Still delivering.* / By day, now and then, two laden beasts and six guards walk from the Westgate to the castle. | `vale_train` | `minecraft:chest_minecart` | 25 | 0, -1.75 |
| `ev_hunt` | Heard, Not Called · Win the hunt | *When you hear the horn, find a fire.* / In the northern half, by night. Bring down whoever blows it. | `vale_hunt` | `minecraft:bone` | 25 | 0, 1.75 |
| `ev_all` gear | Every Doorstep · See all sixteen places | *You could deliver the post.* / All of the old town, on and off the roads. | `vale_all` | `minecraft:filled_map` | 60, 1 Skill Rune | 0, 7 |

Icons are to be real, clear items: the builder looks at each and changes one that says nothing. As in the ash, a page is left out of the file until its place or event is built.

---
## The Reading List (`reading`, 11 pages)
*Everything anybody left lying about.* Icon `minecraft:written_book`. All diamonds, two rows, the picture of the night book behind them.

| Key | Title, subtitle | Text | Task | Pay | At |
|---|---|---|---|---|---|
| `re_first` | Something to Read · Read any piece | *Oh, do you like that sort of thing? So do I.* / Books, letters, signs and songs, from the hedges of the Halemark to the last bed. Whatever you have read is kept on the System's **Records** page, for good. Nothing is ever lost, and nothing in the game asks you to. | `lore_1` | 10 | 0, 0 |
| `re_leaves` | Loose Leaves · Read all 15 of the outer lands | *Blown about. I sorted them by handwriting.* / The first raids you clear in each ring leave a page each. | `lore_leaves` | 40 | 2.5, 0 |
| `re_fires` | By the Fire · Read all 8 of the camps | *Somebody always writes something by a fire.* / Look near the fire of a camp you have secured. | `lore_fires` | 30 | 5, 0 |
| `re_ash` | Ash and Paper · Read 15 pieces of the ash | *Dry country. Keeps paper beautifully.* / Ruins, towers, cellars. Some are cut in stone. | `lore_ash_15` | 40 | 7.5, 0 |
| `re_ash_all` | The Whole Order of Service · Read every piece of the ash | *All of it, in order. I should like to have seen it held.* / Five of them lie hidden on the Lords' own ground. | `lore_ash` | 75, 1 Skill Rune | 10, 0 |
| `re_house` | House Papers · Read 13 pieces of the Citadel | *Not that you should be reading those. Left-hand drawer.* / In the rooms, on desks and lecterns. Clear a guarded room first. | `lore_house_13` | 40 | 1.25, 2.5 |
| `re_house_all` | Everything Filed · Read all 26 of the Citadel | *And in two hands, the interesting ones.* / Try the rooms nobody would think to guard. | `lore_house` | 75, 1 Skill Rune | 3.75, 2.5 |
| `re_floors` | The Night Book · Read all 20 of the descent | *Those are my colleagues.* / One in your own chest on each floor. A floor you have cleared before gives its page the next time. | `lore_floors_20` | 75 | 6.25, 2.5 |
| `re_town` | Before It Was a Meadow · Read all 16 of the Stillvale | *I knew most of them to nod to.* / One at each of the old town's places, on and off the four roads. | `lore_town` | 60 | 8.75, 2.5 |
| `re_fifty` | A Steady Reader · Read 50 pieces | *You'll ruin your eyes. I did.* / There is a good deal more. | `lore_50` | 50, 1 Reward Box | 5, 5 |
| `re_all` size 1.5 | Nobody Forgotten · Read everything | *Every one. I had thought it would have to be me.* / All of it. There is nothing more, and thank you. | `lore_all` | 100, 3 Skill Runes | 5, 7.5 |

Numbers in the file follow what exists in the build: pieces whose place is not built are not counted (`Lore.count(set)`), so a page can always be finished.

## Eleven Questions (`questions`, 13 pages)
*You need not ask. But some do.* Icon `minecraft:spyglass`. Layout: eleven diamonds in three rows (4, 4, 3), a starting page above, an ending below: rows at y 2.5, 5 and 7.5, 2.5 apart from x 0 (the third from x 1.25), start at (3.75, 0), ending at (3.75, 10). No lines between them: any order.

**How a question works.** The page shows its question at once. Its task is reading the pieces named (`lore_q1` to `lore_q11`). **The answer is never in the quest book** (section 3b). It waits in the hunter's own Records:

1. *Before:* the question, and dots, filled for pieces read. Which are missing is not said, only where: "one in the Citadel, one in the descent".
2. **A nudge**, for whoever wants one: a small button "Ask the porter", there as soon as one piece has been read. It shows the nudge below. Nothing is paid less for it.
3. *When all are read:* the page is finished and paid. Records then shows a closed envelope, **"The porter has written it down. Open?"** So a hunter can first work it out, or talk it over with friends. The envelope opens for that hunter only.

| Key | **Title** · subtitle, then in quotation marks the page's grey text | Pieces needed | In the envelope |
|---|---|---|---|
| `qu_1` | **One Word** · What did he promise? "Two people were in the room. Both wrote down what the king said. Read them side by side, slowly." | h01 h02 f20 | *Tonight.* He asked for one night. |
| `qu_2` | **No Visitors** · Did nobody come? "The chart says so. A chart is written by somebody." | h03 h04 h13 v08 v17 | *She came on the third day, and every day after.* He was told that she hadn't. She was told that he was resting. |
| `qu_3` | **Whose Sheet?** · Who hung the fog? "Three have claimed it. Two of them never touched it." | l09 h05 c03 c04 | *It has a hem.* It was cut for one man, and hung round him, and it has kept the rest of the world from being spent on him. |
| `qu_4` | **Sixty-One** · Who died in the Reservoir ward? "The order is quite clear. Now look at the numbers. They're never wrong, we were very careful about that." | h11 h12 f12, and v24 once it is built | *One.* She's in no book, so I put her in this one: Orla Penn. |
| `qu_5` | **The Fifth Arm** · What was it for? "Four hold tools. For the fifth he ordered none." | h26 f03 | *To hold his hand.* |
| `qu_6` | **A Fine View** · What does he see from his window? "He never misses a chimney. Do look up when the street was sold." | h06 h07 h08 f18 | *Paint.* And he knew it, and he let her go on, because she was so good at it. |
| `qu_7` | **Number Three** · Whose name is worn off the wall? "Somebody has been rubbing at it. Not to be rid of it." | h12 f14 f10 | *Linnet Sewell, nineteen.* That is why he can't stop. |
| `qu_8` | **The Leak** · Where does it all go? "Every evening they fill him up, and every morning there's nothing. He has had the floor up." | h09 l15 f20 | *Down the wire. To you.* Did you never wonder who was paying? |
| `qu_9` | **Forty-Eight Nights** · What are the gates? "One saw it from the stalls, one from a hole in the ground." | h22 v11 v18 | *Endings.* He ran out of strength to give, so he gave him time, and it was other people's. |
| `qu_10` | **On Their Knees** · Why does nobody get up? "They have a rule about bells. He has a reason to ring." | l14 c08 v06 h23 f19 | *He is ringing to call her in. While it rings, she may not rise.* I've sent word. I have sent word every night. |
| `qu_11` | **Not Said** · What was his name? "I can't help you with this one. I promised, as everybody did. But you've known it since the day you came." | l01 l03 c01 v13 h03 h24 | *You have it, then. Don't tell me here.* There's a stone, at the bottom of a quarry. |

**The nudges**

| | |
|---|---|
| 1 | *The same sentence, written down twice. Count the words.* |
| 2 | *Ask the lodge, not the doctor. The lodge has nothing to be proud of.* |
| 3 | *If you find a thing with a hem, you want whoever sews.* |
| 4 | *When somebody dies here, I hand out a number. How many did I hand out that day?* |
| 5 | *Think what a man can't do while he is working with both hands.* |
| 6 | *Snow that never melts. Now who would you ask about that?* |
| 7 | *It's the third in the register. And then see who comes to the wall in the mornings, and with what.* |
| 8 | *It isn't lost. It's been sent. What runs out of that room, and is warm?* |
| 9 | *Read what the lady asked, on the programme, and what she was told.* |
| 10 | *Two people, one bell. Each of them thinks it means something else.* |
| 11 | *Four letters. A word anybody is glad to be called. And you've walked across it.* |

- `qu_start` (hexagon, top): **Two Witnesses** · Read any two pieces. *They don't agree. They never do. That's how you know that somebody was there.* White: "Eleven things about this land can be worked out from what people left behind. Each page asks one. When you have read enough to know, a sealed answer waits in your Records. It is yours alone: guess first, or argue it out with your friends, and then open it. If you are stuck, the porter will give you a nudge there." Task `lore_2`, 10%.
- `qu_all` (hexagon, size 1.5, bottom): **Case Closed** · All eleven. *I have kept this desk for a long time, and nobody ever put it together. I had only the pieces myself.* 100%, 2 Skill Runes, 2 Reward Boxes. Depends on the eleven.
- Each question pays 25%.

## Things Nobody Asked (`secrets`, 10 pages)
*There is nothing here.* Icon `minecraft:candle`. All pages `invisible: true`: each shows only once it is done, wherever it lies. Until the first, a single page stands there: **`se_none` An Empty Page** · "Nothing here" · *Nothing here yet, I should say.* (a tick, 5%).

| Key | Shows when | Title and text | Task |
|---|---|---|---|
| `se_tooth` | the hunter has read `h04` and `z2` | **A Tooth in a Piece of Paper** · *I have put it with his things. Thank you for bringing it up.* | `secret_tooth` |
| `se_winter` | has read `l15` and `z1` | **What Winter Is It?** · *A pace a night, thirty thousand paces. You'll have done the sum: two hundred and thirteen. I make it a Tuesday.* | `secret_winter` |
| `se_kneel` | stood still for 20 seconds within 40 blocks of Veda before a fight, without waking her | **Quietly** · *She turned her head a little. That's more than anybody has had.* | `secret_kneel` |
| `se_bath` | stood in the Steam Terraces' water at sunrise | **The Only Cure** · *That spring was here before the house was. Nobody ever thought to put him in it.* | `secret_bath` |
| `se_soup` | was in the caravanserai at midnight, and left by day having hurt nobody | **A Place Laid** · *He'll put it on the bill.* | `secret_soup` |
| `se_cat` | saw the hollow trunk, the stranded boat and the dry well (three finds of the ash) | **Bits and Pieces** · *You do look into things.* | `secret_finds` |
| `se_night` | heard the midnight bell in the Halemark while awake and out of doors | **Very Faint** · *There. Did you hear that? That's him.* | `secret_night` |
| `se_first` | died on floor 1 | **Take a Number** · *It happens to everyone. Do sit down.* | `secret_first` |
| `se_gates` | took the hidden thing in 10 different sealed gates | **Somebody Kept This One** · *There is always one small thing that's all right, have you noticed?* | `secret_kept` |

Each pays 15%, in a row, 2 apart. Nothing anywhere says how many there are. `se_night` cannot be had any more once the bell has stopped, and that is all right: nobody is told that it exists.

---
## Gates, Raids and Ranks (`gates`, 12 and 5 new)
`ga_sealed` gets a new white text, since the four old environments are gone: "Some gates stand out in the world and wait. Behind each ring is a place of its own, forty-eight in all, eight to a rank. The ring is dressed in what lies behind it. A wipe sends you back to the moment you entered." `ga_sealed5` keeps its second half.

| Key | Title, subtitle | Text | Task | Pay | At |
|---|---|---|---|---|---|
| `ga_kinds8` | Season Ticket · Clear 8 different sealed gates | *Eight evenings out. Which did you like?* / No gate stands near its double, so travelling finds new ones. | `gate_kinds_8` | 30 | 0, 7.5 |
| `ga_kinds24` | Half the Programme · Clear 24 different sealed gates | *You've missed the interval.* / Your Records show the ones you have ended, one line each. | `gate_kinds_24` | 60, 1 Skill Rune | 2.5, 7.5 |
| `ga_kinds48` gear | Final Curtain · Clear all 48 | *Every last one let go. I'd stand up, if I still did.* / All eight of every rank. | `gate_kinds_48` | 100, 3 Skill Runes | 5, 7.5 |
| `ga_rank_s_gate` | The Greatest of Them · Clear a sealed gate of rank S | *Those were the last week of the season.* / Twenty minutes or so, for one hunter who is ready. Three phases, and the place ends round you. | `gate_s` | 50 | 7.5, 7.5 |
| `ga_kept` | One Small Thing · Find what is hidden in a sealed gate | *There's always one.* / Each gate has one thing in it that no quest and no marker mentions. | `gate_found` | 20 | 3.75, 10 |

**The gates' lines** ("your Records show the ones you have ended"): section 6.

## The Wide World (`exploring`) and Rare Lands (`lands`)
The twelve `ex_land_*` pages move to `lands`: *Twelve places worth the walk.* Icon `minecraft:cherry_sapling`, three rows of four, 2.5 apart, keys unchanged. `exploring` keeps the eight raid families, `ex_raids_all` and the six other worlds; the other worlds move up to y 4.5.

## All other chapters
`jobs`, `arms`, `endgame`, `smithing`, `work`, `cooking`, `dragonkind`: **unchanged, every word and place.** The Great Hunts may later get a line each on what the old monsters are, but they are other mods' creatures and no part of this story.

---
## 5. The System's Records page
A new page in the hunter's window (`StatusScreen.Page`, key **K**), in the window's own look: **Records**. Left: the seven sets as a list with "9 of 15". Right: titles of what has been read; a click opens it as a book again. Unread ones show as a thin empty line, so one sees that something is missing and not what. Below: the eleven questions, with their dots, nudges and envelopes (chapter Eleven Questions). Above, once: *Kept at the desk.*

When a piece is read for the first time: one soft page-turn, and for three seconds, small, at the edge of the screen, its title and "Records 24 of 121". No chat line. A setting turns that off.

**Easy on the eyes:** the reader has three sizes of text and a plain look (no italics, dark on light), kept as a setting; the game's narrator can read a page aloud; pages turn with mouse, arrow keys and wheel. What is heard is also written: the page-turn, the far bell and the horns have subtitles. All words stand in the language file, so they can be translated.

**Show it to the party:** a button on every page. Party members see a small line for ten seconds, "Maro holds up a page: *A worn penny*", and may open it from there with one click or leave it. Opened counts as read. If it comes from somewhere they have not been yet, the line says so first: "from floor 12, where you have not been". Envelopes, `z1`, `z2`, `z3` and `f20` cannot be held up. Nothing is ever shown to anybody unasked.

## 6. The programme: one line for each gate
Shown in Records under "The Season", each only once this hunter has cleared that gate. The names are the gates' own.

| Id | Line | Id | Line |
|---|---|---|---|
| e1 | The lamp was put out, and it was only morning. | d1 | The clay was let go soft again. |
| e2 | The corn was allowed to be cut. | d2 | The river was let down. |
| e3 | Nobody owes anything on that bridge now. | d3 | Evensong, and then they went to bed. |
| e4 | It rained, and every wish got wet. | d4 | The storm took its glass back. |
| e5 | The curtain. One puppet took its own bow. | d5 | The court rose. Nobody was guilty. |
| e6 | The wind dropped, and somebody could go in to supper. | d6 | Last ride. All off, please. |
| e7 | Somebody coloured it in. | d7 | The tide came in and was not told to go out. |
| e8 | They were married, and the sun came out properly. | d8 | They sailed. For yesterday, but they sailed. |
| c1 | The shutter closed, and the moon was only the moon. | b1 | The honey set. She looks quite content in it. |
| c2 | The faces were let go of. | b2 | Closing time, and it was daylight in the street. |
| c3 | Nobody came. The relief was enormous. | b3 | A ripple. The first one. |
| c4 | The herd went over the hill and was weather again. | b4 | They finished dinner. |
| c5 | The ropes were let down by hand, gently. | b5 | It went home. The jar was left on. |
| c6 | The last echo came back and sat down. | b6 | It sat down. You felt it from there, I dare say. |
| c7 | The candle was blown out by somebody very large, who said good night. | b7 | The house closed. Everyone had lost the same. |
| c8 | It got in. Two hundred years late; nobody complained. | b8 | The petals fell, and it was a hill. |
| a1 | Both sides were told that it was over. | s1 | It was finished, and it was a good one. |
| a2 | The petals landed. | s2 | The wave came down. |
| a3 | The sand ran out, and it was only time. | s3 | The sea shut the door after you. |
| a4 | It landed. There's grass on it. | s4 | Daylight. |
| a5 | It went back to being a mountain. | s5 | All of them in a line, and then: still. |
| a6 | The hedges sank. He could see out. | s6 | He bowed first. |
| a7 | They sang, and went, and you were never so glad to be left. | s7 | The minute passed. |
| a8 | It set. | s8 | Every door is shut but yours. |

## 7. Milestones the book needs
New ones in `Milestones.java` with their advancement files, hidden as today:
- **Lore:** `lore_1`, `lore_2`, `lore_50`, `lore_all`, `lore_leaves`, `lore_fires`, `lore_ash_15`, `lore_ash`, `lore_house_3`, `lore_house_13`, `lore_house`, `lore_floors_10`, `lore_floors_11`, `lore_floors_20`, `lore_q1` to `lore_q11`.
- **Valley:** `vale_first`, `vale_all`, `vale_<name>` for the sixteen, `vale_captain_<name>` (4), `vale_pair_<road>` (4), `vale_road`, `vale_roads`, `vale_train`, `vale_hunt`; `lore_town`.
- **Ash:** `place_<name>` for the 14 places above that name one, `places_1`, `places_10`, `places_all`, `beacon_1`, `beacons_after`, `terraces_and_bed`.
- **Lords:** `lord_any`, `lord_<name>` (7), `lord_alone`, `king_named`.
- **Gates:** `gate_kinds_8`, `_24`, `_48`, `gate_s`, `gate_found`. For these the clears must be remembered **by gate** from now on; today only their number is kept. Gates cleared before the update count for `ga_gate` and `ga_sealed` as ever, but not for the kinds: say so in the page's text for one version.
- **Secrets:** the nine `secret_*`.
- `land_85` exists.

All of today's, such as `spire_*`, `citadel_*`, `camps_*`: unchanged.

## 8. Choices for the owner to change
| Choice | Now | Instead |
|---|---|---|
| Porter's voice on the story pages | yes | plain guide only |
| Answers | a sealed envelope in each hunter's own Records | never; players find them alone |
| Nudges | on request | none |
| Secret chapter | says that it is empty | list the secrets as "???" |
| Rewards for reading | a share of a level, a few runes | nothing but the pages |
| Wasteland chapter as a map | pages lie as the places do | a simple list |
