# Story, pieces 6 and 7, hidden pages, two real players

**PC:** eddiespc. **Branch:** `claude/story`, commit 3f87dff2. **Versions:** Solo Leveling 2.81.0, Hollow Crown 0.19.4. Nothing installed, nothing merged. No spoilers in here.

**PASSED**, in light games and in one start of the whole pack.

| Test | Result |
|---|---|
| Two connected games, one party, one FTB team (`tools/party-trial.sh story`, with the quest book) | 25 passed, 0 went wrong |
| Places in the real land (`runHouseServer`): 87 of 124 things to read are down, 26 of them at the camps and in the ash | 77 passed, 0 failed |
| Server self-test | 1077 passed, 0 failed |
| Client self-test | 425 passed, 0 failed |
| Reading pages and Records | 8 passed, 0 failed |
| Book: which pages show before the castle falls, after it, after floors 3, 10 and 20 | 5 of 5 right, looked at in 1600x900 and 854x480 |
| Generator | 23 chapters, 249 pages, 0 faults |

The server self-test, client self-test, reading pages and two-player trial ran shortly before the last changes to the book's lines, where three chapters open, a footer line in Records and a few places; the place check and the book pictures ran after them.

**What two players showed**
- One reads: the page opens on that screen only, and only that hunter has it. Each has to read for themself.
- A page held up appears for the party only; a look opens it and it is then in that hunter's Records too. Out of the party nothing is seen.
- One finishes a question: the other's envelope stays shut, asked for or not, in one FTB team too, and the answer is never sent to that game.
- A quest page pays each of the two, once, by their own level; nobody is paid by the other's click.
- In one FTB team the book's pages are the team's together: what one has done is done for both.

**Found and mended**
- FTB Quests counts a page, and its deed with it, only once every page before it is done. A chapter that waits for a page of another chapter would have stayed hidden for good after one page left out there. Such pages now wait for the deed itself.
- With only its first page showing, a chapter opened at its empty middle. It opens at its first pages now.

**Choices** (in `docs/story/BUILT.md`)
- The side pages in the chapters of floors wait too, each for its floor.
- A gate's hidden thing counts for the finder and for those within 24 blocks; the item is the finder's.
- Gates cleared before this version are only a number and cannot be told apart, so The Season starts empty in an old world.
- Three new gate pages have no line to the page they belong to: it would cross three rows.

**Not tested:** a gate really cleared by hand and then seen in Records (the counting is tested, and the clear in the self-test runs on an old kind of gate); three or four players; a finished world opened with the new book.

## The whole pack, one start

The shared test copy of the pack, never the owner's instance; a new world; both mods from commit 3f87dff2, our quest book. The copy's own jar and book were put back after it. `tools/story-pack.sh`.

- Loaded, and three pieces lay in their places in the new world (3 of 3). Records, The Season, the questions, a paper page, a stone and the book were looked at with the pack's own fonts and the Complementary shader, in both window sizes: nothing cut, nothing overlaps.
- **Errors in the log: 1673, against 2166 in the copy's run of 26 December 18:26** (its older jars). New kinds:
  - 110 more lines "Missing entity icon settings", the ones looked at all for our newer gate creatures (972 against 862). FTB Library writes one per creature; harmless.
  - "Failed to open OpenAL device", once: the game found no sound device, so this run was without sound. Not looked into further; no line of ours in it.
  - Nothing else new: the other lines that differ carry only a changing number, and their count is the same (448 and 34).
- The run needs its memory: it waited 18 minutes for 14 GB beside other sessions' servers, so the second try asked for 11 GB and held the second test slot for itself meanwhile (05:13 to about 05:21).
- Not looked at in the pack: frame rate, sound, more than one player, and the floors.
