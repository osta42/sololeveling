# Tests waiting for the testing PC

How to run them: `docs/TEST-PC.md`. eddiespc adds lines and ticks them off once it has read the result. `P` is `$PWD/hollowcrown/run/pack` in Windows form (`cygpath -m`). Build first (`./gradlew jar :hollowcrown:jar`), then `export JAR="$PWD/$(ls build/libs/solo-leveling-system-*-neoforge-*.jar | grep -v sources | tail -1)"` for every whole-pack run.

What is under test now: Solo Leveling 2.43.0 (2.42.1 and the Citadel's better loot; its server self-test counts 725) with Hollow Crown 0.17.0 (65 more chests in the Citadel). Neither is installed in the owner's pack.

- [x] **T1. Both self-tests.** `bash hollowcrown/tools/test-game.sh runSelftestServer` (expect 724 passed, 0 failed) and `bash hollowcrown/tools/test-game.sh runSelftestClient -PwithTooltips -PwithJei -PwithPuffish` (expect 333, 0).
- [x] **T2. The lift and the two boss floors in the whole pack.** `bash hollowcrown/tools/boss-trial.sh "$P" lift`, then the same with `deep`. Expect "PASSED, 0 failures" from both.
- [ ] **T3. The Citadel's bosses with the damage limits at 500.** `bash hollowcrown/tools/boss-trial.sh "$P" time`: how long Ignis and Maledictus last. Check first that the copy has 500 (`git pull`, then `cp -r pack/config/. hollowcrown/run/pack/config/`; the owner raised it from 130).
- [ ] **T4. Every floor fought to its end.** `bash hollowcrown/tools/test-game.sh runDeepClient -Ponly=f15-fight`, then f16 and f17, then the rest of 01 to 19 (not 10). Two may run at once.
- [ ] **T5. The Citadel's chests in the whole pack** **Take this one first: an install waits for it.** Pull and build first. The pictures of the chests are `loot-*.png` in the pack copy's screenshots: does each chest stand properly in its corner, not in furniture? `JAVA_TOOL_OPTIONS=-Dhollowcrown.citadelwalk=true bash hollowcrown/tools/test-game.sh :hollowcrown:runPackShotsClient -Pviews=hollowcrown/tools/loot-views.txt -Pwait=130 "-PpackDir=$P"`: every line "[citadel walk]" must say PASS, all 158 chests among them.
- [ ] **T6. Both self-tests on 2.43.0**, commands as in T1: expect 725 and 335 passed, 0 failed. (The server one passed on eddiespc before the tests moved.)

The session "Whole-pack quality check" on eddiespc is still at work on the view distance and on looking over every floor; what it leaves over is listed at the end of `docs/QC-REPORT.md` and will be added here.
