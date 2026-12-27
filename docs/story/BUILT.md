# The story as it is built

What stands in the code, for whoever builds on. No word of a piece in here, but places and page names: still, not for the owner.
Order of work and tests: `BUILDING.md`. Results: branch `test-results`, `docs/test-results/2026-12-27-story-*.md`.

## The parts
| Part | Where |
|---|---|
| Texts to files | `tools/GenLore.java` reads `PIECES.md`, `QUESTBOOK.md` (nudges, envelopes) and `places.json`; writes `lore/pieces.json`, `lore/questions.json` and the words into `solo_leveling_lore/lang`. Run it after every change; it stops at a fault |
| What a hunter has | `Lore`: bits by the id's own number. `LoreKeep`: what lies in the world. Loose leaves: `Lore.leaf`, called on a raid's clear |
| Pages | `client/LoreScreen`, `LoreText`, `RecordsPage`, `LoreHud`, `Reading` (three sizes, plain paper, notes on or off) |
| Quest book | `tools/GenQuests.java` reads its words from `QUESTBOOK.md`; `check <lists>` prints faults and what still waits, `check <lists> all` does the same for the whole book as it will be, `story` (or `story all`) prints the acts to read through |
| Tests | self-test (`SelfTestLore`), `runHouseServer` (what lies in the world, in the real land), `runLoreShotsClient`, `-PwithQuests runQuestShotsClient` |

## To put down one more piece
1. Find a spot: `bash hollowcrown/tools/find-desks.sh` for the Citadel, `... sites` for camps and the ash (add the place to `PLACES` in `SiteFinder.java`, with the thing it should lie by).
2. In `places.json`: `"spot": "x y z facing [room]", "built": true` in the Citadel; `"spot": "place x y z facing"` elsewhere, x and z from the middle of the camp or `Waste` site, y as it is today. The ground is looked for up to 8 higher or lower.
3. `java tools/GenLore.java`, `java tools/GenQuests.java`, `runHouseServer`.

Quest pages come by themselves: a page is written once its milestone's advancement file exists, a question's page once all its pieces are built. The acts of the Story close up over what is missing, in their places, their lines, their numbers and the arrow to the next act, and open again when it comes.

## Milestones
`Milestones.award(ServerPlayer player, String id)` is the one public method to call when a deed leaves no trace in the hunter's saved progress: `Milestones.award(player, "vale_road")`. A name that has no advancement does nothing: no error, no line in the log. `vale_road` and `vale_roads` are there. **When the valley's chapter goes into the generator** (one line, `table(new Chapter("valley", ...), "## The Town That Isn't There")`), its pages `ev_road` and `ev_roads` must still wait for the valley's places: their two files exist already, so add the chapter only together with `vale_first`.

## Choices, and where to change them
- **A piece that finds no room** (a player built there) comes with the loose leaves instead: `LoreKeep.put`, `Lore.leaf`.
- **Guarded rooms** of the Citadel: readable once this hunter has cleared the room, or in a peaceful world: `LoreKeep.quiet`.
- **Nobody can take a piece** but an operator in creative; then it stays away: `LoreKeep.took`.
- **Fifteen leaves, by raid:** the first three clears in a ring give that ring's three, later ones what is missing: `Lore.LANDS`.
- `sp_pages2` asks for floors 11 to 20 only (`lore_floors_11`), as its text says; `lore_floors_20` is all twenty (`re_floors`).
- `sp_quiet` and `fw_open` are not shown until done, as their titles would tell; so the last act is not in the list before the ending. The words of the act before it can be read early: `hide_details_until_startable` was tried, and FTB Quests 2101.1.42 saves it but nothing in the mod reads it (seen in a picture and in its code). `hide_until_deps_complete` would work, but takes the whole page out of the line until the one before is done; the owner's or the story session's choice.
- **The acts are numbered as they stand in the book:** while the act of the ash waits, the one after it is Act III. The files keep their names (`story1` to `story7`).
- `fw_open` pointed to the ideas "below"; they stand in a chapter of their own now, and the line says where.
- New pages of the Story whose pay the design does not name pay 10.
- First Steps, row by row: level 5, points, skill, D rank; daily, seven days, home, hunt; Nether, level 50, End.
- The fourth question is asked without its last witness until that place is built.
- Signs: spruce with bright white letters (glowing: plain white is dark grey on a sign).
- The index in Records is 124 wide and says "7/15", so that every set has its whole name.
