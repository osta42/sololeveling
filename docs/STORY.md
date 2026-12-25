# The story: the king who would not die

Owner, 2026-12-24: "completely overhaul the quest book and storyline as much as you please ... guiding/well encouraged but not MANDATORY"; "the hollowcrowj region names could be overhauled. Hallow crown don't fit"; "And then it just turns into a regular forever world after the ending". No quiz: every choice here is a default the owner can change.

## In short
A king lay dying, and his surgeon promised he would not. The Citadel was built round his bed as a hospital. The treatment took its strength from the land, ring by ring, so a land's level is how deep the sickness has soaked in. Mourners came for a funeral that never happened; they are still there.

**How it is told (owner, 2026-12-24: "I do also like the idea of just having almost no story ... lets do it"):** hardly at all. The place tells it: a bell, a castle with a hospital under it, a king who will not die, then silence and flowers. The rest of this page is what is true, not what the game says out loud.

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

## The quest book (`tools/GenQuests.java`): 15 chapters, 209 pages
**The Bell** (the story): I The Bell, II The Sickening Road, III Kingswake, IV The Infirmary (floors 1 to 10), V The Patient (11 to 20), VI The Forever World.
**The Hunter:** Gates, Raids and Ranks; Five Ways to Fight; Arms of a Hunter; The Great Hunts.
**Side Books:** The Smithy, Honest Work, Hunter's Kitchen, The Wide World, Dragons.

- **Nothing is mandatory.** Nothing in the pack asks for a page. A line between pages is drawn only where the later one cannot be done first; anything done early counts.
- **Every page pays a share of the level the hunter is on** (10 to 100%, `/system reward <player> <percent>`), so a page left for later loses nothing. Big pages add Reward Boxes, Mana Vials and Skill Runes.
- **Five optional trials of the descent** (gears): a floor alone, a floor in under four minutes, a floor as a party with nobody falling, the Head Surgeon alone, the First Patient alone. A replayed floor counts.
- A floor's page counts for hunters who fought that floor or a deeper one. The Citadel's pages count for the whole world.
- This replaces the 2026-12-21 quiz answer "plain guide, no story voice": grey italics are the story (one short line at most), white text is a plain guide.
- FTB Quests shows only what is in `lang/en_us.snbt`. The generator writes that file whole now; before, it went stale and still promised forty floors.
