# The story: the king who would not die

Owner, 2026-12-24: "completely overhaul the quest book and storyline as much as you please ... guiding/well encouraged but not MANDATORY"; "the hollowcrowj region names could be overhauled. Hallow crown don't fit"; "And then it just turns into a regular forever world after the ending". No quiz: every choice here is a default the owner can change.

## In short
A king lay dying, and his surgeon promised he would not. The Citadel was built round his bed as a hospital. The treatment took its strength from the land, ring by ring, so a land's level is how deep the sickness has soaked in. Mourners came for a funeral that never happened; they are still there.

The System is his night bell. Every night he rings for someone to come and let him go. Nobody strong enough could hear it, so the bell learned to teach them. The hunter only learns this on floors 19 and 20.

When the First Patient rests, the bell stops. The powers stay. **From then on it is an ordinary forever world:** nothing closes, nothing resets, nothing calls.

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

## Told in the world
- The start message: a bell is ringing at the centre, "you may answer it, or not".
- One line on the first visit to each land.
- One line on a hunter's first clear of each floor (`spire.solo_leveling.note.1` to `.20`).
- The Citadel's last boss, and the ending.
- The quest book, below.

## The quest book (`tools/GenQuests.java`): 15 chapters, 209 pages
**The Bell** (the story): I The Bell, II The Sickening Road, III Kingswake, IV The Infirmary (floors 1 to 10), V The Patient (11 to 20), VI The Forever World.
**The Hunter:** Gates, Raids and Ranks; Five Ways to Fight; Arms of a Hunter; The Great Hunts.
**Side Books:** The Smithy, Honest Work, Hunter's Kitchen, The Wide World, Dragons.

- **Nothing is mandatory.** Nothing in the pack asks for a page. A line between pages is drawn only where the later one cannot be done first; anything done early counts.
- **Every page pays a share of the level the hunter is on** (10 to 100%, `/system reward <player> <percent>`), so a page left for later loses nothing. Big pages add Reward Boxes, Mana Vials and Skill Runes.
- **Five optional trials of the descent** (gears): a floor alone, a floor in under four minutes, a floor as a party with nobody falling, the Head Surgeon alone, the First Patient alone. A replayed floor counts.
- A floor's page counts for hunters who fought that floor or a deeper one. The Citadel's pages count for the whole world.
- This replaces the 2026-12-21 quiz answer "plain guide, no story voice": grey italics are the story, white text is still a plain guide.
- FTB Quests shows only what is in `lang/en_us.snbt`. The generator writes that file whole now; before, it went stale and still promised forty floors.
