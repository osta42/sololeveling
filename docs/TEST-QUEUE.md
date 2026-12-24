# Tests waiting for the testing PC

How to run them: `docs/TEST-PC.md`. eddiespc adds lines and ticks them off once it has read the result. `P` is `$PWD/hollowcrown/run/pack` in Windows form (`cygpath -m`). Build first (`./gradlew jar :hollowcrown:jar`), then `export JAR="$PWD/$(ls build/libs/solo-leveling-system-*-neoforge-*.jar | grep -v sources | tail -1)"` for every whole-pack run.

What is under test now: Solo Leveling 2.44.0 (better Citadel loot, and a reward chest on every floor of the lift) with Hollow Crown 0.17.0 (65 more chests in the Citadel). Neither is installed in the owner's pack.

- [x] **T1. Both self-tests.** `bash hollowcrown/tools/test-game.sh runSelftestServer` (expect 724 passed, 0 failed) and `bash hollowcrown/tools/test-game.sh runSelftestClient -PwithTooltips -PwithJei -PwithPuffish` (expect 333, 0).
- [x] **T2. The lift and the two boss floors in the whole pack.** `bash hollowcrown/tools/boss-trial.sh "$P" lift`, then the same with `deep`. Expect "PASSED, 0 failures" from both.
- [ ] **T3. The Citadel's bosses with the damage limits at 500.** `bash hollowcrown/tools/boss-trial.sh "$P" time`: how long Ignis and Maledictus last. Check first that the copy has 500 (`git pull`, then `cp -r pack/config/. hollowcrown/run/pack/config/`; the owner raised it from 130).
- [ ] **T4. Every floor fought to its end.** `bash hollowcrown/tools/test-game.sh runDeepClient -Ponly=f15-fight`, then f16 and f17, then the rest of 01 to 19 (not 10). Two may run at once.
- [ ] **T5. The Citadel's chests in the whole pack** **Take this one first: an install waits for it.** Pull and build first. The pictures of the chests are `loot-*.png` in the pack copy's screenshots: does each chest stand properly in its corner, not in furniture? `JAVA_TOOL_OPTIONS=-Dhollowcrown.citadelwalk=true bash hollowcrown/tools/test-game.sh :hollowcrown:runPackShotsClient -Pviews=hollowcrown/tools/loot-views.txt -Pwait=130 "-PpackDir=$P"`: every line "[citadel walk]" must say PASS, all 158 chests among them.
- [ ] **T6. Both self-tests on 2.44.0**, commands as in T1: expect 764 passed on the server and 335 on the client, 0 failed. New on the server: each of the 18 floors must leave a chest by the lift, and an unopened one must come along. Name every FAIL line. In the client's floor menu pictures: is the solo text under the floors whole at GUI scale 2, and does "+... XP + chest" fit?
- [ ] **T7. Both floor bosses' chests in the whole pack.** `bash hollowcrown/tools/boss-trial.sh "$P" lift`, then `deep`, again on 2.44.0: PASSED, 0 failures. The log lists each chest ("[solo_leveling] Floor 10 (first clear) left N finds"): N must be at most 27. Is there real Silent Gear in the chests on floors 10 and 20 (three and four finished pieces)?

The session "Whole-pack quality check" on eddiespc is still at work on the view distance and on looking over every floor; what it leaves over is listed at the end of `docs/QC-REPORT.md` and will be added here.
