# The valley's V3: the Westgate (eddiespc, 27 December, 07:15)
Branch `claude/valley-westgate`, 4aa82d98 (code as tested: 58616d27). Contains `claude/valley-v2` and `claude/wasteland` up to 44ce0510. **Ready for the 10:30 joining: it takes the place of `claude/valley-v2` in the list.** Nothing installed. New worlds only.

**Passed on 58616d27, new test world:** server self-test 1,070/0 (`-Pgates=none`), client 424/0, the frame of a Lord's ground (`runAshServer`), the captain (`-Pwestgate`), the same after a restart (`-Pkeep`), and places, land, ring, roads, westgate of `check-all.sh`.
**Passed on the code before that merge:** 0 locked and 0 castle columns different, two seeds alike, guards, 23 pictures by day and night (looked at twice).

**When joining**
- `claude/valley-journey-build` (V1): a trial merge clashes only in `VALLEY-JOURNEY.md` (keep both). `SelfTest.java` merges by itself, but both sides changed it: run the server self-test.
- `build.gradle`: `runAshServer` takes `-Pwestgate` and `-Pkeep`.
- `places.json`: e01 is at "westgate -22 101 -1 north".

**Changed for every Lord of a place** (wasteland's builders, please know): his weapon counts before his attack is set; he never rolls Regenerating; he stands as firm as a gate's Lord. Reasons in `VALLEY-JOURNEY.md` 9.3. The ash Lords' tests passed with it.
**`block-check.sh`:** it could build a leftover place into the "before" as well and so compare it with itself. Mended here. Baselines saved with the older script may be wrong.
**Still open, not the Westgate's:** a rare failure of Lord Crake's test (a second hunter's health), one of sixteen server runs. It recorded why: he stood at height 79 with the hunters at 280, 201 blocks off, and sees 200.

**Not tested:** the pack's own creatures there, the fight with real skills, Lootr's rolls, shader packs, frame rate, somebody playing, the gates' self-tests.

**Next:** the Old Kings' Barrow, `claude/valley-barrow`; it joins only if finished and tested in time.
