# The story as it is built

What stands in the code, for whoever builds on. No word of a piece in here, but places and page names: still, not for the owner.
Order of work and tests: `BUILDING.md`. Results: branch `test-results`, `docs/test-results/2026-12-27-story-*.md`.

## The parts
| Part | Where |
|---|---|
| Texts to files | `tools/GenLore.java` reads `PIECES.md`, `QUESTBOOK.md` (nudges, envelopes) and `places.json`; writes `lore/pieces.json`, `lore/questions.json` and the words into `solo_leveling_lore/lang`. Run it after every change; it stops at a fault |
| What a hunter has | `Lore`: bits by the id's own number. `LoreKeep`: what lies in the world. Loose leaves: `Lore.leaf`, called on a raid's clear |
| Pages | `client/LoreScreen`, `LoreText`, `RecordsPage`, `LoreHud`, `Reading` (three sizes, plain paper, notes on or off) |
| Quest book | `tools/GenQuests.java` reads its words from `QUESTBOOK.md`; `check <lists>` prints faults and what still waits |
| Tests | self-test (`SelfTestLore`), `runHouseServer` (what lies in the world, in the real land), `runLoreShotsClient`, `-PwithQuests runQuestShotsClient` |

## To put down one more piece
1. Find a spot: `bash hollowcrown/tools/find-desks.sh` for the Citadel, `... sites` for camps and the ash (add the place to `PLACES` in `SiteFinder.java`, with the thing it should lie by).
2. In `places.json`: `"spot": "x y z facing [room]", "built": true` in the Citadel; `"spot": "place x y z facing"` elsewhere, x and z from the middle of the camp or `Waste` site, y as it is today. The ground is looked for up to 8 higher or lower.
3. `java tools/GenLore.java`, `java tools/GenQuests.java`, `runHouseServer`.

Quest pages come by themselves: a page is written once its milestone's advancement file exists, a question's page once all its pieces are built.

## Choices, and where to change them
- **A piece that finds no room** (a player built there) comes with the loose leaves instead: `LoreKeep.put`, `Lore.leaf`.
- **Guarded rooms** of the Citadel: readable once this hunter has cleared the room, or in a peaceful world: `LoreKeep.quiet`.
- **Nobody can take a piece** but an operator in creative; then it stays away: `LoreKeep.took`.
- **Fifteen leaves, by raid:** the first three clears in a ring give that ring's three, later ones what is missing: `Lore.LANDS`.
- `sp_pages2` asks for floors 11 to 20 only (`lore_floors_11`), as its text says; `lore_floors_20` is all twenty (`re_floors`).
- `sp_quiet` and `fw_open` are not shown until done, as their titles would tell.
- The fourth question is asked without its last witness until that place is built.
- Signs: spruce with bright white letters (glowing: plain white is dark grey on a sign).
- The index in Records is 124 wide and says "7/15", so that every set has its whole name.
