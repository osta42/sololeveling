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

The map on `origin/claude/campaign` as of chapter 2's second round. 17,521 chunks, 233 MB.

| Place | Chunks | Land, rivers planned before | Longest tick | Building | Spots |
|---|---|---|---|---|---|
| Threescore, road, Pit | 3380 | about 11 min | 30 s | 4.9 s | 169 |
| Emptyfold | 1976 | 5 min | 28 s | 0.7 s | 85 |
| Madder | 1368 | 3 min | 19 s | 0.8 s | 153 |
| The yard | 1591 | 4 min | 35 s | 1.2 s | 161 |
| The camp | 1428 | 2 min | 25 s | 1.0 s | 139 |
| The wall to the castle | 7778 | 45 s | 0.9 s | none | from Hollow Crown |

These times were taken with other test games running on the same PC. The very first map, without planned rivers, had ticks of up to 153 s.

Every spot was looked at. What the check calls a fault is a seat, a lamp, a bed, a moth in the air and the like, where nobody stands on their feet, except what is listed under "open".

**Arriving at the places on the finished map**, a hunter set there from far off, view distance 10: no chunk is made anywhere, and the longest tick at twenty points from the cart to the castle's hall was between 11 and 378 ms, the middle one 2 to 10 ms.

**The world's folder `streamsreflowing` belongs to the map.** It holds the planned rivers. Without it the river mod plans them again on the first visit, and the game stands still meanwhile.

**The land had a village of its own in the middle of Threescore** (96 pieces, twelve villagers, an iron golem). The picture runs make land without villages, so nobody had seen it. The map is made without villages. A world that is not made from this map still has it there.

## Made again in part

`make-map.sh again emptyfold` (or `threescore`, `madder`, `yard`) makes one place from its bare land on, after its builder was changed. A place that stands is never changed by a newer builder. For the camp and the ending: `new`, which keeps the planned rivers.

## The chapters in sequence

`bash campaign/tools/sequence.sh` works on a copy in `campaign/run/sequence`; the map itself is never played on.

## How it would be shipped

Copy `world` into the instance's `saves` folder under the name the owner wants. **Nothing of this is installed; that needs the owner's yes.** The mods that shape land must be the same as the ones the map was made with, or there is a seam where the made land ends.

OPEN
