# The finished map

2027-01-01, by the builder `map`. A saved world of seed 3220 in which every place of the campaign already stands, so that nobody waits for land or for building. Every choice here is Claude's until the owner changes it.

## How it is made

`bash campaign/tools/make-map.sh` (from the beginning: `... make-map.sh new`). It needs the terrain mods, which are not in git: in `campaign/run/map/mods`, or a folder named with `MODS=`.

- A test game without a window (`:campaign:runMapServer`, class `places/MapMaker`), ten minutes at a time, as often as it takes. Stopped in between, it goes on where it was (`progress.txt`).
- **Hollow Crown runs in that game.** It makes the overworld 800 blocks high and sets the land round the middle of the world. Made without it, the land would be another one, and a world made that way would not fit the real pack.
- Land is asked for with chunk tickets, at most 96 chunks at once. Nothing waits for a chunk.
- Place by place: land with twelve chunks more on every side, then the place's own builder, ten seconds for water and sand to settle, then each spot is looked at (free, dry, firm ground below), then it is saved.
- At the end the test game's own traces are taken out: its far off test field, its forced chunks, its game rules. The world is then a survival world on its first morning, commands off, and a new hunter wakes beside the cart of chapter 1.

The map lies in `campaign/run/map/world`, the names of all spots in `campaign/run/map/spots.txt`. Neither goes into git.

## What it holds

| Place | Chapter | Where |
|---|---|---|
| Threescore, the road to it, the Pit | 1 | -30141, -3165 |
| Emptyfold | 2 | -25085, 1314 |
| Madder | 3 | -19275, -1500 |
| The yard | 4 | -13310, 850 |
| The camp before the wall | 5 | -3108, -52 |
| The way from the wall to the castle | 6 to 8 | land only; Hollow Crown builds there itself |

**How a chapter knows that its place stands:** each place writes its spots into the world (`data/hunter_campaign_spots`), and what it must remember of its ground beside it (`hunter_campaign_town`, `_pit`, `_chapter2`, `_madder` and so on). Only chapter 2 ever makes land or builds by itself, and it does neither once the spot `c2.gate` is there. The story of a hunter is stored with the hunter, so a new one begins chapter 1.

## Measured, 2027-01-01

The map on `origin/claude/campaign` with the later town (800af040). 20,386 chunks, 249 MB. Making all of it took about 28 minutes of land and a few seconds of building, with the rivers planned before.

| Place | Chunks | Land, rivers planned before | Longest tick | Building | Spots |
|---|---|---|---|---|---|
| Threescore, road, Pit | 3380 | 13 min | 18 s | 3.6 s | 170 |
| Emptyfold | 1976 | 5 min | 28 s | 0.7 s | 85 |
| Madder | 1368 | 3 min | 18 s | 1.6 s | 183 |
| The yard | 1591 | 4 min | 35 s | 1.2 s | 161 |
| The camp | 1428 | 2 min | 25 s | 1.0 s | 139 |
| The wall to the castle | 10643 | 1 min | 8 s | none | from Hollow Crown |

These times were taken with other test games running on the same PC. The very first map, without planned rivers, had ticks of up to 153 s.

Every spot was looked at. What the check calls a fault is a seat, a lamp, a bed, a moth in the air and the like, where nobody stands on their feet, except what is listed under "open".

**Arriving at the places on the finished map**, a hunter set there from far off, view distance 10: no chunk is made anywhere. The longest tick, in ms: cart 120, town square 163, Pit 57, before Emptyfold 116, its gate 190, the line to Madder 170, its square 102, the way to the yard 120, its gate 70, the way to the camp 205, its gate 195, the edge of the Ash 671, the inn 252, the street 47, the shoal 117, the foot 80, the vale 139, the castle 114, its hall 41, the hill 231. The middle tick is 2 to 10 ms. Other measurements of the same points were between 42 and 276 ms; once the town took 1661 ms, and the way to Emptyfold 1055 ms when the hunter came from chapter 1.

**The world's folder `streamsreflowing` belongs to the map.** It holds the planned rivers. Without it the river mod plans them again on the first visit, and the game stands still meanwhile.

**The land had a village of its own in the middle of Threescore** (96 pieces, twelve villagers, an iron golem). The picture runs make land without villages, so nobody had seen it. The map is made without villages. A world that is not made from this map still has it there.

## Made again in part

`make-map.sh again emptyfold` (or `threescore`, `madder`, `yard`) makes one place from its bare land on, after its builder was changed. A place that stands is never changed by a newer builder. For the camp and the ending: `new`, which keeps the planned rivers.

## The chapters in sequence

`bash campaign/tools/sequence.sh` works on a copy in `campaign/run/sequence`; the map itself is never played on. Part 0 loads the map and arrives everywhere. Parts 1 to 8 are a chapter each, with the change to the next one and its first scenes. Without arguments one hunter and one world are handed on from part to part; with numbers each part begins alone. Logs: `campaign/run/sequence-<n>.txt`.

**What plays:** chapters 1 to 5 are driven by the chapters' own test hunters, on the real land instead of the flat field. At every seam the sequence's own hunter goes by the marks alone, on foot where there is a way and lifted on where there is none. The wall of fog is the real one.

**What is helped or only said to be won:**
- Carts and rides over thousands of blocks are changes of scene in the chapters themselves. Nobody walked the whole land between two places.
- In chapters 6 to 8 the ending's own test sets the hunter from spot to spot in the scenes; only the longer ways go by the marks.
- The six of the castle and the floors of the Descent are only said to be won. No fight against them was played here.
- The fog is lifted by the test, because the main mod's own tick for it leaves test hunters out. The level it asks for was reached by playing.
- The test hunter has no gear and no points in any stat. Nothing here says how hard a fight is.

**The last whole run (2027-01-01, 13:32:58 to 14:01:44, one hunter from the first step to the last):** every step of chapters 1 to 8 was reached in its order and no part had to begin anew. No place was built again. 315 checks were green; four were red, in three places:
- Chapter 1: one of the ten in the Pit vanishes six blocks before the drain, every time the same one. Probably the rule that sets down whoever is stuck while nobody looks.
- Chapter 7: the letter of a side story was not yet given when the test asked for it; the hunter had it later. Beginning with chapter 7 alone this check is green.
- Chapter 8: whoever was chosen was not seen by the lift. In the whole run before that they were there. Cause not found.

The Lord of chapter 6 was there on the real shoal, and the scene went on only after he was beaten. The test's blows are a fixed share of his health, so this says nothing about how hard he is.

## How it would be shipped

Copy `world` into the instance's `saves` folder under the name the owner wants, with `streamsreflowing` in it. The world carries its own seed. **Nothing of this is installed; that needs the owner's yes.** The mods that shape land must be the same as the ones the map was made with, or there is a seam where the made land ends.

## Open

- **Not tried in the full pack.** The map was made with the terrain mods only. Structures, ores, caves and creatures of the pack's other mods are missing in the land that is made, and appear where land is made later.
- **The land between the places is not made.** Whoever leaves the made land on their own waits for it as in any world. Each place has twelve chunks round it; a longer view distance reaches beyond that.
- **No villages in the made land.** Worlds that are not made from this map still have one in the middle of Threescore.
- **A place that stands keeps the state of its builder.** After a change to a builder: `make-map.sh again <place>`.
- **Long ticks far from the middle of the world:** `Ride.java` in the main mod asks every five seconds for the lift's car at 0, 0, even with nobody near, and so loads that land and waits for it. While the rivers there are not planned this was the longest wait of all. Asking first whether the chunk is loaded would end it.
- **Wounds of the main mod against shares of health.** The campaign's creatures measure their blows as shares of the hunter's health, the main mod adds wounds with fixed damage on top (`Wounds.onStruck`, three in ten blows from a creature of level 25 on). No chapter test lets these wounds run.
- **Spots to look at:** `yard.tips.tess` inside a block, `yard.haul.6.b` in iron bars, `yard.rim` in stone, `c5.crowd.12` in a fence, `c5.day.c5_mother` in a potted flower; `c5.start` and `ash.inn` slightly not free.
