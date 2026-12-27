# Story, piece 2: the quest book, second edition

**PC:** eddiespc, light test client and server (not the whole pack). **Branch:** `claude/story`, commit 8759f94c. **Versions:** Solo Leveling 2.81.0, Hollow Crown 0.19.4. Nothing installed, nothing merged. No spoilers in here.

**PASSED.** 18 chapters, 233 pages.

| Test | Result |
|---|---|
| The generator's check | 0 faults |
| All 686 ids of the installed book (pages, tasks, rewards, chapters) are still there | yes, none gone |
| Every chapter opened at 1600x900 and 854x480 | nothing overlaps; four long pages opened in both sizes: nothing cut, the longest scrolls |
| Pages that show only once they are done | not seen before, seen after (one page tried, the end of a chapter) |

**Changed after looking:** an empty line between the blocks of a page; no fan of eleven lines across the questions.

**Left out until what they ask for is built:** `fw_beacons`, `re_fires`, `re_ash`, `re_ash_all`, `re_town`, and the chapters for the valley, the ash and its Lords, and the secrets.

**Not tested:** whether a page pays its reward (the command is unchanged since the installed book), a world with finished pages opened with the new file (the ids were compared instead), a team of two real players, icons of mods the light client does not have (purple question marks in the pictures).
