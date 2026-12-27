# Story, piece 2: the quest book, new layout

**PC:** eddiespc, light test client and server (not the whole pack). **Branch:** `claude/story`, commit 948cce30; brought up to date for 3f87dff2. **Versions:** Solo Leveling 2.81.0, Hollow Crown 0.19.4. Nothing installed, nothing merged. No spoilers in here. (Replaces the report on 8759f94c, the layout before.)

**PASSED.** 23 chapters, 249 pages now (242 in the first report), 29 of them in the Story. With everything built: 41 in the Story.

| Test | Result |
|---|---|
| The generator's check, for the book as it is and with every act whole | 0 faults each |
| All 209 keys of the first edition; every page, task and reward id of the last version | all there; only the id of the ended chapter is gone |
| Server self-test | 1075 passed, 0 failed |
| Client self-test | 425 passed, 0 failed |
| Reading pages, all 124 pieces in three sizes | 8 passed, 0 failed |
| Every chapter opened at 1600x900 and 854x480 | nothing overlaps; the acts are one line each; six pages opened in both sizes, nothing cut, the longest scrolls |
| Pages that show only once they are done | not seen before, seen after |
| A milestone awarded by its name, to a real player | comes once; an unknown name does nothing |

**For other sessions:** `Milestones.award(ServerPlayer player, String id)`, for example `Milestones.award(player, "vale_road")`. An unknown name returns false: no error, no crash. `vale_road` and `vale_roads` exist; their pages are not in the book.

**Choices made while building** (all in `docs/story/BUILT.md`)
- The act of the ash waits, so the acts after it are numbered one lower until it comes: no hole in the numbers.
- One sentence of `fw_open` pointed to ideas "below"; they stand in another chapter now, so it says where.
- New pages without a named pay give 10.

**Decided by the story session, and built**
- The pages of the last acts and of every floor stay out of the book until their turn. Checked before the castle falls, after it, and after floors 3, 10 and 20: 5 of 5 right.
- Four new subtitles; two chapters have new titles.

**Left out until what they ask for is built:** 14 pages (`va_first`, `va_beacon`, `lo_start`, `lo_seventh`, `ev_first`, `fw_beacons`, `st_lords3`, `st_lords6`, `st_cortege`, `st_captain`, `st_barrow`, `st_kneel`, `re_ash_all`, `re_town`), and with them the chapters that would hold nothing.

**Tested since:** two real players in one team, each paid by a page; the whole pack (`2026-12-27-story-6-7-two-players.md`).

**Not tested:** a world with finished pages opened with the new file (ids compared instead).
