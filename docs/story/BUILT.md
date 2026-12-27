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
| Tests | self-test (`SelfTestLore`), `runHouseServer` (what lies in the world, in the real land), `runLoreShotsClient`, `-PwithQuests runQuestShotsClient`; two real players: `ORG_GRADLE_PROJECT_withQuests=1 bash tools/party-trial.sh story` (the book copied to `run/party-host/config/ftbquests/quests` first); the whole pack: `tools/story-pack.sh` |

## To put down one more piece
1. Find a spot: `bash hollowcrown/tools/find-desks.sh` for the Citadel, `... sites` for camps and the ash (add the place to `PLACES` in `SiteFinder.java`, with the thing it should lie by).
2. In `places.json`: `"spot": "x y z facing [room]", "built": true` in the Citadel; `"spot": "place x y z facing"` elsewhere, x and z from the middle of the camp or `Waste` site, y as it is today; the valley's places go by their names too (`CitadelState.place` asks `Places`). **On a lectern that stands there already give its exact height,** or a second one is put beside it. The ground is looked for up to 8 higher or lower.
3. `java tools/GenLore.java`, `java tools/GenQuests.java`, `runHouseServer`.

Quest pages come by themselves: a page is written once its milestone's advancement file exists, a question's page once all its pieces are built. The acts of the Story close up over what is missing, in their places, their lines, their numbers and the arrow to the next act, and open again when it comes.

## Milestones
**A new place of the ash:** `place("<its name>")` in `Milestones.ALL`, its advancement file, the count in `SelfTest`; its page in `vigil` comes by itself. **A chapter needs three pages,** `lords` two, the Story's acts none (the story session, 2026-12-27); what a hidden page asks for counts already. **Roads made quiet** are kept in `vale.roads` by `ValleyRoads`.

**A new Lord of the ash:** add `lord("<name>")` to `Milestones.ALL` and its advancement file, raise the count in `SelfTest`, run `GenQuests`: its page appears in `lords`. `lord_any` counts the six of `Milestones.LORDS`, never the Cortege. Everybody Hollow Crown says was there has it. `places_1` and `beacon_1` count places of the ash only, not the valley's.

`Milestones.award(ServerPlayer player, String id)` is the one public method to call when a deed leaves no trace in the hunter's saved progress: `Milestones.award(player, "vale_road")`. A name that has no advancement does nothing: no error, no line in the log. `vale_road` and `vale_roads` are there. **When the valley's chapter goes into the generator** (one line, `table(new Chapter("valley", ...), "## The Town That Isn't There")`), its pages `ev_road` and `ev_roads` must still wait for the valley's places: their two files exist already, so the chapter stays out until it has three pages (it has had them since the Westgate, 2026-12-27). **A captain:** his name in `Milestones.CAPTAINS`, a milestone of his own, his advancement file. `terraces_and_bed` is kept by `AshRest`: a second in the water, and long enough asleep to sleep the night through, in either order.

## Choices, and where to change them
- **A piece that finds no room** (a player built there) comes with the loose leaves instead: `LoreKeep.put`, `Lore.leaf`.
- **Guarded rooms** of the Citadel: readable once this hunter has cleared the room, or in a peaceful world: `LoreKeep.quiet`.
- **Nobody can take a piece** but an operator in creative; then it stays away: `LoreKeep.took`.
- **Fifteen leaves, by raid:** the first three clears in a ring give that ring's three, later ones what is missing: `Lore.LANDS`.
- `sp_pages2` asks for floors 11 to 20 only (`lore_floors_11`), as its text says; `lore_floors_20` is all twenty (`re_floors`).
- **What comes later is not in the book until it is its turn** (story session, 27 December; the owner wants no spoilers): every page of the last two acts, every floor's page in both chapters of floors and their side pages wait, whole, for the page before (`Quest.waits` in the generator, FTB's `hide_until_deps_complete`; `TURNS` names what each side page waits for). The first floor waits for the castle. So a chapter that has nothing to show yet is not in the list. `hide_details_until_startable` does nothing in FTB Quests 2101.1.42. `sp_quiet` and `fw_open` are not shown until they are done, as their titles would tell.
- **A page counts once the pages before it are done**, however early the deed was; it then counts by itself. A page that waits for one in another chapter therefore waits for its deed (`all_started` on the task), or one page left out there would hide it for good. The two chapters of floors and the act of the lift name the page they open at (`FOCUS`), as the book would open in the empty middle of what is still hidden. Within an FTB team the pages are the team's together and the pay is each hunter's own; Records, questions and envelopes are always each hunter's own (seen with two real players).
- **At the bridge and the mine** the spots were read from the building code, as the place finder does not walk into a refuge or down a ladder; the house check names where they really lie.
- **The Season:** `GateRecord.cleared(data, rank, gate)` keeps which of the 48 gates a hunter has cleared (`sgate.kinds`, a bit for each, plain and red the same). Clears from before are only a number and cannot be told apart. The hidden thing in a gate counts for the finder and for those within 24 blocks (`GateStage.find`); its item is the finder's. The words come from `QUESTBOOK.md`, section 6, through `GenLore`
- **The acts are numbered as they stand in the book:** while the act of the ash waits, the one after it is Act III. The files keep their names (`story1` to `story7`).
- `fw_open` pointed to the ideas "below"; they stand in a chapter of their own now, and the line says where.
- New pages of the Story whose pay the design does not name pay 10.
- First Steps, row by row: level 5, points, skill, D rank; daily, seven days, home, hunt; Nether, level 50, End.
- The fourth question asks for its last witness since the Cistern Deep stands. **A question once solved stays solved** (`lore.solved`): whoever has its milestone keeps page and envelope, whatever a later build asks for. An operator who takes a piece away takes the milestone too.
- Signs: spruce with bright white letters (glowing: plain white is dark grey on a sign).
- The index in Records is 124 wide and says "7/15", so that every set has its whole name.
