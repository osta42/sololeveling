# The valley: the Old Kings' Barrow (eddiespc, 27 December, 08:55)
Branch `claude/valley-barrow`, ec71a8ab (code as tested: 49f87956). Contains `claude/valley-westgate` and `claude/wasteland` b3284b3b. **Ready for the 10:30 joining.** A trial merge into `claude/tonight` f24f861d has no conflict (merged on paper, not compiled). Nothing installed. New worlds only. No spoilers in here.

**Passed on 49f87956:** compile; places, land, ring, roads, westgate, barrow of `check-all.sh`; 0 locked and 0 castle columns different; two seeds alike at the barrow and the Westgate; the barrow on a server and again after a restart (`runAshServer -Pbarrow`); the Westgate's captain; the frame of a Lord's ground; server self-test 1,070/0 (`-Pgates=none`, new test world); client 424/0. Pictures by day and night, looked at twice.

**For the story's builder**
- `places.json`: e06 is at "kings-barrow -7 90 10 south".
- Innermost room reached: `Explored.reached(player, "kings-barrow")`, event `reached/kings-barrow`, for each hunter, kept over a restart. Seen from outside is `seen/kings-barrow` as with every place. The milestone itself is not there yet.

**When joining:** `Explored` in both mods and root `build.gradle` are changed. Run the server self-test and `runAshServer -Pbarrow` on the joined code.
**A trap:** `runProofServer -Psites` takes one name. With a list it checks nothing and still reports success.

**Not tested:** the pack's own creatures there, Lootr, shader packs, frame rate, somebody playing, the gates' self-tests.

**Next:** the Choir Steps, `claude/valley-choir`, for the round after 10:30.
