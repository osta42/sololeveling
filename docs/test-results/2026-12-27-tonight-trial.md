# The 10:30 joining, rehearsed

**Commit to use: `claude/tonight-trial` 23c74352** (final state, last intake done). It holds all of `claude/tonight` f24f861d, so `claude/tonight` can simply move forward to it. Solo Leveling 2.81.0, Hollow Crown 0.20.0. **Needs a new world.** Nothing installed, nothing merged into `mc-1.21.1`. No spoilers in here.

**Still running at 09:12:** a Lord's ground, client self-test, quest book pictures, one start of the whole pack. Until those are through, c4b04ccc is the last state that passed everything.

## What is in
`gates-next` 9e2e0abf with `scroll-buff`, `party-ping`, `wasteland` (Waiting Town, Windmill Row, Unfinished King, Open Graves, Rays' Shoal, Steam Terraces, Caravanserai, four beacons with their great baskets), the Lords Crake and Vael, `valley-journey-build` (everyday life, 32 road fights), Stone Yard, Westgate, Old Kings' Barrow, and the story: 96 of 124 things to read, 27 chapters, 270 pages.

## Tests of 23c74352
| Test | Result |
|---|---|
| Server self-test, `-Pgates=none`, new world | 1181 passed, 0 failed |
| **Two games win Lord Crake, with the quest book** | **25 passed, 0 failed:** both have his milestone, his page, the page of Act III once a lamp is lit, a chest and a keepsake of their own |
| Places, all pieces; bath and bed, baskets, barrow, captain, roads | 106 passed, 0 failed |
| The barrow (`runAshServer -Pbarrow`) | all passed |
| Generators | 0 faults |

---

## Third state, 08:35: c4b04ccc, passed, the one to fall back on
`valley-westgate` 4aa82d98 (contains `valley-v2`; one clash, `VALLEY-JOURNEY.md`, both sides), `wasteland-vael` ea39a393, `wasteland-beacons-rest` e50215b8. e01, v23 and v29 have their places. New milestones: `lord_vael`, `vale_westgate`, `vale_captain`, `vale_captain_westgate`, `terraces_and_bed` (155). The chapters `valley` (three pages) and `lords` (two) are open.

| Test | Result |
|---|---|
| Server self-test, `-Pgates=none`, new world | 1181 passed, 0 failed |
| Client self-test | 457 passed, 0 failed |
| Places, e01, v23, v29 among them; bath and bed, second Lord, captain | 101 passed, 0 failed |
| A Lord's ground, both mods (`runAshServer`) | all passed |
| Generators | 95 of 124 things to read; 27 chapters, 268 pages, 0 faults |
| Quest book: hidden pages at five stages; `lords`, `valley`, `vigil` and seven pages in two window sizes | right; nothing cut |
| Two games win Lord Crake, with the quest book | 19 passed, 2 failed: the test asked for the page of Act III, which rightly waits for the one about the watch lamp. The test is changed and not repeated yet; his own page is therefore not yet seen as done in a real game |
| Shared kill, two games, repeated | 19 passed, 0 failed |
| Whole pack, one start, new world, shader | 11 of 11 pieces in place; 1676 errors, new only one harmless "Missing entity icon settings" for the second Lord |

**Seen:** the title of a Lord's chest was wider than its window. Mended by its session, comes with `wasteland-beacons-rest` c3f48c9a.

**Texts, for the story session:** `st_captain` names four places of captains and `ev_first` sixteen places, while one and two are built.

---

## Second state, 07:50

**138738a0. Passed.** The first one (bdbb1e82) is described further down. Nothing installed, nothing merged into `mc-1.21.1`. Needs a new world.

## Second state: what came in
`story-lore-82d3de`, `valley-journey-build` cbdfedc4 (one clash, `VALLEY-JOURNEY.md`, both sides), `wasteland` 2ccd30c9, `wasteland-mills-king` fb24a500. v19, v25 and v26 have their places; the chapter `vigil` has eight pages; `vale_first`, `vale_road`, `vale_roads`, `places_10` and seven `place_...` count (150 milestones). A chapter with fewer than three pages stays out of the book: `lords` and `valley` for now.

| Test | Result |
|---|---|
| Server self-test, `-Pgates=none`, new world | 1159 passed, 0 failed |
| Client self-test | 457 passed, 0 failed |
| Places (`runHouseServer`), v19, v25, v26, v32, e02 among them; roads made quiet | 92 passed, 0 failed |
| Generators | 92 of 124 things to read; 25 chapters, 261 pages, 0 faults |
| Two connected games win Lord Crake on his ground (`party-trial.sh lord`) | 19 passed: both have his milestone and a keepsake of their own. The test dealt the blows, nobody could be hurt; run without the quest book |
| The whole two-client trial | 257 passed, 1 failed: the test picked an elite, which pays its killer 311 XP more by an old rule. The test is changed, that part not repeated yet |
| Whole pack, one start, new world, shader | 7 of 7 pieces in place; the Open Graves' hidden room is well lit now; 1675 errors, none new of ours |

Not looked at: the Lord fight's pictures (lost), the ping on Xaero's minimap (not in `libs/`), a person playing, frame rate, sound, the 48 gates' own self-tests.

---

## First state, 06:45

**PC:** eddiespc, 27 December, 06:45. **Branch:** `claude/tonight-trial`, commit bdbb1e82. **Versions:** Solo Leveling 2.81.0, Hollow Crown 0.20.0. Nothing installed, nothing merged into `mc-1.21.1`, no other branch changed. Needs a new world. No spoilers in here.

**PASSED. `claude/tonight` can start from this branch; add only what is newer (below).**

## What is in, in this order
`claude/gates-next` 9e2e0abf, then: `scroll-buff` 771256bd, `party-ping` d2c3c102, `wasteland` 167d2bff, `wasteland-crake` 55de627d, `valley-v2` 26f04914, `story` 42160558. It compiled after each branch.

## Tests

| Test | Result |
|---|---|
| Server self-test (`-Pgates=none`), new world, final code | 1157 passed, 0 failed |
| Client self-test (before the helpers' fix and the new pictures) | 457 passed, 0 failed |
| Places (`runHouseServer`), final code, e02 and v32 among them | 82 passed, 0 failed |
| A Lord beaten counts for two who were there, not for a third (`lord_any`, `lord_crake`; inside the place check, the fight itself not fought) | passed |
| Frame of a Lord's ground, both mods (`runAshServer`, before the helpers' fix) | all passed |
| Quest book: hidden pages at five stages; Act III and the Lords' chapter looked at in two window sizes | 5 of 5 right |
| Generators | 89 of 124 things to read; 25 chapters, 253 pages, 0 faults |
| Whole pack, one start, new world, fonts and shader on | loaded; 4 of 4 pieces in place, Records, pages and book looked at |

**The pack's log:** 1676 errors, against 1673 in this night's earlier run and 2166 on 26 December. New: two of FTB's harmless "Missing entity icon settings", for the new Lord and his helper. The sound device could not be opened again, as in the earlier run: no sound was heard. The test copy has its own jar and book back.

## How each clash was solved

| With | File | Solution |
|---|---|---|
| `party-ping` | `build.gradle` | both source sets (`spellengine`, `xaero`) |
| | `GateWorldShots` | `Kind` has MAGE and MARKS; both `case` blocks |
| | version (2 files) | 2.80.0 |
| `wasteland` | `PROGRESS-LOG.md` | both |
| `wasteland-crake`, `valley-v2` | none | |
| `story` | `build.gradle` | all four runs, all three `tasks.matching` lines |
| | `SelfTest`, `SoloLevelingClient`, `StatusScreen` | as in the merge note: both sides; pages `... WORK, RECORDS, PARTY, RAIDS, BOSSES, SETTINGS, GUIDE` |
| | versions (4 files) | Solo Leveling 2.81.0, Hollow Crown 0.20.0 |
| | `HANDOFF.md`, `PROGRESS-LOG.md` | both |

**Written new on this branch:** `CitadelState.place` asks `Places.site`; e02 and v32 have their places; milestones `lord_any`, `lord_crake`, `places_1`, `beacon_1` (141 in all); the chapter `lords` in `GenQuests`; `HouseCheck` counts the valley's pieces.

## What failed, and is mended
Six raid checks failed on every new test world: the Lord's test left two helpers standing. Its own session mended it (55de627d), and it is in. On a kept world nothing showed: **run the self-test on a new `run/server/world`.**

## For the story session
- Act III has three pages, not one: with the Lord's page alone it began in the middle, and the first place and the first lamp exist.
- `lo_start` says "Six Lords" and `lords` says "Six of them are out in the ash", while one is built. True again when the others come; left as written.
- Left out: `ev_first` (the Stone Yard would allow it), `lo_alone`, `st_lords3` and all that waits for places not built.

## For the Open Graves' session
With the pack's shader the hidden room is almost black; the lectern is hard to see. A light more would help. Not changed.

## Newer than this branch, not in it, not tested with it
Looked at with git only at 06:45, not merged, not compiled:
- `claude/valley-journey-build` cbdfedc4 (V1, reported passed at 06:24): one clash, `docs/overhaul/VALLEY-JOURNEY.md`.
- `claude/wasteland` 2ccd30c9 (now with the Waiting Town and the helpers' fix): no clash. If the town has a place for a piece of the story, enter it as `docs/story/BUILT.md` says.
- `claude/valley-westgate` 3bacc53b: no clash; not reported finished when I looked.
- Windmill Row and the Unfinished King: reported at 06:36, not looked at.

Each was tried alone against this branch, not all together. After each: compile, `GenLore`, `GenQuests`, and at the end both self-tests and `runHouseServer`.

## Nobody looked at
A person playing; two real clients on the joined code; the new Lord, the yard's fight and the party's marks in the whole pack; frame rate and sound; the 48 gates' own self-tests on the joined code; an old world.
