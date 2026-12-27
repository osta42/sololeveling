# The build of the day

**Commit to use: `claude/tonight-trial` d0939d75. Passed.** Solo Leveling 2.81.1 and Hollow Crown 0.20.1: the build installed at 12:01 (306f384c) plus `claude/valley-places-quiet` d8749d53 and `claude/ash-places-quiet` 68d63077, and new numbers. It holds `claude/tonight` bdb957b1. Nothing merged into `mc-1.21.1`. No spoilers in here.

## The two jars, built from d0939d75 in a clean tree
| Jar | SHA-256 |
|---|---|
| `.claude/worktrees/build-2.81.1/build/libs/solo-leveling-system-1.21.1-neoforge-2.81.1.jar` | `4d96681b8cd9ba6f7c828bbd4f76defda131c8feec550bc004a5801ddcaed1bb` |
| `.claude/worktrees/build-2.81.1/hollowcrown/build/libs/hollow-crown-1.21.1-neoforge-0.20.1.jar` | `b2f1f9052bbf84b5dfecf4931c8f1ae093eda1421c84df152ab20345a275bd5a` |

- **Other files of `pack/`:** none have changed since 306f384c. Quest book and key list stay as installed.
- **Party Map 1.0.0 stays.** The ping does not replace it. The whole-pack run had it beside both mods; it found both maps.
- **A world begun with 2.81.0 goes on.** Worlds made with 306f384c were continued with the mended code: the valley's check passed, saved progress included; in the place check everything lay where it was. Its 8 failures come from the check's own first run, the same 8 as this morning without any change of build. No change of land, places or saved data in the code.

## Tests of the mended build
The code of both mods was the same in every row; the last three ran after the numbers were changed.

| Test | Result |
|---|---|
| Server self-test, `-Pgates=none`, new world | 1184 passed, 0 failed |
| Client self-test | 457 passed, 0 failed |
| Valley (`runValeServer`), Westgate's captain, barrow, a Lord's ground | all passed |
| Places | 106 passed, 0 failed |
| Two games win a Lord with the quest book, host strikes first / guest strikes first | 27 passed, 0 failed, each |
| A stray creature's blow, both mods in one game | leaves the Lord asleep |
| Whole pack, new world, shader, this Solo Leveling jar | 11 of 11 pieces; 1676 errors, as before, nothing new of ours |
| Valley and places in a world of 2.81.0 | see above |

In the whole-pack run Hollow Crown comes from the compiled source, as that test is built; its 367 classes are the same as in the jar, byte for byte.

**Failed on the way, both times the test's own doing:** it put a Lord back to sleep in the middle of a fight, which never happens in play, and he would not fall in 400 seconds (not traced further); and it stood both hunters so near that he woke by himself.

## Nobody looked at
Real play; the mends with elites as strays; the second Lord, barrow and Westgate with two connected games; the pack's own creatures there; frame rate. The 48 gates passed on 890be05b, before the mends, whose code touches no gate.

## Before the mends: 306f384c

**Commit to use: `claude/tonight-trial` 306f384c. Passed.** It holds all of `claude/tonight` f24f861d, so `claude/tonight` can simply move forward to it. **Needs a new world.** Nothing installed, nothing merged into `mc-1.21.1`. No spoilers in here. Whoever took 23c74352 earlier: take 306f384c instead, it mends one page of the quest book.

## What is in
`gates-next` 9e2e0abf with `scroll-buff`, `party-ping`, `wasteland` (Waiting Town, Windmill Row, Unfinished King, Open Graves, Rays' Shoal, Steam Terraces, Caravanserai, the beacons with their great baskets), two Lords, `valley-journey-build` (everyday life, road fights), Stone Yard, Westgate, Old Kings' Barrow, and the story: 96 of 124 things to read, 27 chapters, 270 pages.

**Not in, finished, next round:** the Cistern Deep (`claude/wasteland-cistern` 801fd4df). The tip of `claude/wasteland` contains it since 09:30, so do not merge that tip into today's state.

## Tests
306f384c differs from 23c74352 only in one line of the quest book (`story7.snbt`), the generator that writes it and a note. The rows say which of the two each test ran on.

| Test | On | Result |
|---|---|---|
| **Two games win a Lord, with the quest book** | both | **25 passed, 0 failed, each time** |
| Quest book pictures, hidden pages at five stages | 306f384c | all passed |
| Server self-test, `-Pgates=none`, new world | 23c74352 | 1181 passed, 0 failed |
| Client self-test | 23c74352 | 457 passed, 0 failed |
| Places, bath and bed, baskets, barrow, captain, roads; new world | 23c74352 | 106 passed, 0 failed |
| The barrow (`runAshServer -Pbarrow`), a Lord's ground (`runAshServer`) | 23c74352 | all passed |
| Whole pack, one start, new world, shader | 23c74352 | 11 of 11 pieces in place; 1676 errors, as many as before; one new line, another mod's beehive recipe |
| Great baskets over a real restart | 23c74352 | the world still knows which one has had its fire |
| Generators | 306f384c | 0 faults |

## What failed
- **Mended in 306f384c:** the last page of the story waited for the new page of the great baskets, and stayed hidden without saying why. It asks for the last floor only now, as the design says. Found by the quest book run on 23c74352, which failed twice there.
- **Not a fault of the game:** the place check on the kept world showed 8 failures of 107. That check is written for a new world: its first run walls in one piece and raises the ground under another on purpose, and the second run finds them so. Only its line about the baskets was wanted.

## Open
- The killer's bonus for an elite goes to one hunter only, an old rule; the question lies with the owner.
- The secrets chapter stays closed.
- 28 things to read have no place yet.

## Nobody looked at
- Anybody really playing it. In the two-player Lord test the test deals the blows and nobody can be hurt; how hard the Lords, the captain and the barrow's guards are is not known.
- The second Lord with two connected games; the barrow, the Westgate and the baskets with two connected games (tested with stand-ins only).
- A basket burning in the whole pack with a shader; the pack's own creatures in the barrow; Lootr there; frame rate at the new places.
- The gates' own self-tests on this state (`-Pgates=none`).
- An old world: not tried, and not meant to work.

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
