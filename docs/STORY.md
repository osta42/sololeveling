# The story: the king who would not die

**What holds now (27 December 2026).** The owner that night: "you can do whatver you want, whatever you think is best for the story of the land"; "run another session for the best story and quest book overhaul that is super deep and has alot of lore to explore". That replaces the choice of 24 December of "almost no story". **The deep story is written and not built yet;** the game as installed is what the second half of this page describes.

| Page | What is in it |
|---|---|
| [story/LORE.md](story/LORE.md) | the whole truth: people, timeline, every region, boss, floor and gate, eleven mysteries and their answers. Spoils everything |
| [story/PIECES.md](story/PIECES.md) | 124 books, letters, signs and songs, word for word, with where each lies |
| [story/QUESTBOOK.md](story/QUESTBOOK.md) | the quest book, second edition, page by page |
| [story/NAMES.md](story/NAMES.md) | names and short lines for boss bars, keepsakes and places |
| [story/BUILDING.md](story/BUILDING.md) | how and in which order it is built and tested |

**Everything below this line, and all four pages above, gives the story away. The owner wants to play it fresh with friends: builders read it, the owner need not, and nobody quotes it to them.**

## The story in short
King Hale fell ill, was afraid, and asked his surgeon for one more night, because his little girl was on the road. The surgeon promised, left out the word "tonight" when he told it, and has kept the promise for 213 winters. The Citadel was built round the bed, and the strength for it was taken from the land, ring by ring: a land's level is how much has been taken there. The girl came on the third day and was sent away. She waits in the ash to this day, on her knees, because mourners may not rise while the passing bell rings. The bell is her father, ringing for her to come in.

What is poured into him he gives away again at night, down the bell-wire, to whoever can hear it. That is the System, and a hunter's levels are his gift. When the First Patient rests, the bell stops, and she can get up. The powers stay: he left them to you.

## How it is told
- **The place tells it first,** as before: a bell, a castle with a hospital under it, a king who will not die, then silence and flowers. A player who reads nothing loses nothing.
- **Whoever wants more finds it:** pieces to read lie in the lands, the camps, the ash, the Citadel, and in the chest of each floor. Witnesses contradict each other, and a careful reader can work out who is right.
- No text opens by itself, no speeches, nothing written inside the floors and gates.
- **The quest book has a section of its own for the story:** seven acts, one line from the first day to the ending, through the lands, gates, the ash and its Lords, the valley, the Citadel and the descent; each page gives the reason for the next (owner, 27 December). Still nothing is mandatory.
- The quest book's grey lines speak in one voice, that of the night porter. White text is a plain guide.
- **For several players.** Whatever is read, seen or worked out is each hunter's own; nothing is used up, nobody comes too late, and answers never stand where a friend could stumble over them.
- The king's name is given nowhere in the game. It is a riddle.

## After the ending
**It is an ordinary forever world:** nothing closes, nothing resets, nothing calls.

## Names
The mod's id, its files and the saved ids stay `hollow_crown`; only what a player reads changed, so no world is broken by it. Signs already built in a generated world keep their old words.

| Was | Is now | Why |
|---|---|---|
| Hollow Crown | **Kingswake** | a wake held for a king who never died |
| Greenmarch | **the Halemark** | whole land, the start |
| Ashfields | **the Fallows** | nobody sows here |
| Hollow Reach | **the Palereach** | the colour goes first |
| Stormbelt | **the Feverwold** | his fever was sent here |
| Dreadmere | **the Dirgemoor** | the songs soaked in |
| Crownlands, the Greywaste | **the Ashen Vigil** | where the mourners wait |
| Spire Grounds, the valley | **the Stillvale** | nothing has moved on since |
| The fog wall | **the Shroud** | |
| The dark forest and mountains | **the Wakewood** | |
| Royal Pass, Frost Road, Ember Road, Verdant Way | **King's Road, Bearers' Road, Physic Road, Mourners' Way** | the four who came to bury him |

The 20 camps:

| Way | Shroud | Foot | Mouth | Gate |
|---|---|---|---|---|
| West | Herald's Gate | Caravan's End | Kneeling Camp | Petition Gate |
| North | Bearers' Wall | Coldmine Camp | Litter Camp | Bearers' Gate |
| East | Lancet Tower | Candle Altar | Bitterroot Camp | Physic Gate |
| South | Veil Cloister | Gravepit Camp | Weepers' Camp | Mourners' Gate |

Between the ways: Tollbell Camp, Huntsman's Rest, Saltrock Camp, the Last Toll.

---
# As built and installed today
## What the world does (Solo Leveling 2.68.0, Hollow Crown 0.19.0)
**The bell** (`KingsBell`, sound made in `BellSound`, on the Ambient slider)
- Out in the lands: one faint stroke at midnight. Nether and End: nothing.
- Inside the Shroud: every 150 seconds, loudness 10% at the wall to 45% at the Citadel, up to 60% once the lift is open; it comes from the centre.
- On the descent: every 75 seconds, from below, 39% on floor 1 to 93% on floor 19. Silent on floor 20.
- One loud stroke for the whole server when a boss of the Citadel falls for the first time.
- One last stroke for everyone when floor 20 is first cleared. Never again after that.
- `/system bell <percent>` strikes it once for the one who asks.

**The valley** (`Bloom`): after the ending white flowers come up all through the Stillvale, spreading out from round whoever walks there. Each chunk blooms once. Only grass, fern and bare turf give way; paths, other flowers and anything built are left alone. `/hollowcrown citadel rest` does it without the descent. Thickness (owner, 2026-12-24: "Make them thicker", Hollow Crown 0.19.2): 40 to 97 in a hundred grass blocks in the open, 74 on average (41 before), 8 to 31 under the trees; the numbers are in `Bloom.thick`.

**The Citadel's bells** (`CitadelFights`): a bell stands where each boss fell. Ringing it brings that boss back three seconds later.
- The Citadel stays cleared and the lift stays open whatever happens.
- The boss's chest is filled again only if someone in the fight had never beaten that boss.
- A boss beaten again does not answer for a day (20 minutes). Losing costs no wait.

**Words left:** the start message, the short message when the lift opens, "the bell has stopped" at the end, and at most one short line on a page of the quest book. The lines per land and per floor (2.67.0) are gone.

## The quest book today (`tools/GenQuests.java`): 15 chapters, 209 pages
**The Bell** (the story): I The Bell, II The Sickening Road, III Kingswake, IV The Infirmary (floors 1 to 10), V The Patient (11 to 20), VI The Forever World.
**The Hunter:** Gates, Raids and Ranks; Five Ways to Fight; Arms of a Hunter; The Great Hunts.
**Side Books:** The Smithy, Honest Work, Hunter's Kitchen, The Wide World, Dragons.

- **Nothing is mandatory.** Nothing in the pack asks for a page. A line between pages is drawn only where the later one cannot be done first; anything done early counts.
- **Every page pays a share of the level the hunter is on** (10 to 100%, `/system reward <player> <percent>`), so a page left for later loses nothing. Big pages add Reward Boxes, Mana Vials and Skill Runes.
- **Five optional trials of the descent** (gears): a floor alone, a floor in under four minutes, a floor as a party with nobody falling, the Head Surgeon alone, the First Patient alone. A replayed floor counts.
- A floor's page counts for hunters who fought that floor or a deeper one. The Citadel's pages count for the whole world.
- This replaces the 2026-12-21 quiz answer "plain guide, no story voice": grey italics are the story (one short line at most), white text is a plain guide.
- FTB Quests shows only what is in `lang/en_us.snbt`. The generator writes that file whole now; before, it went stale and still promised forty floors.
