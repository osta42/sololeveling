# camp-rules: Solo Leveling and the 20 camps

Branch `claude/camp-rules-9fd1ce`. No version bump, nothing installed.

## What changed
- **20 camps, not 28.** The last camp milestone is `camps_20` (`Milestones.java`, its advancement file). The quest "Every Fire Lit" reads "Secure all 20 camps". The steps for `-waste` and `-mid` are gone from `Camps.garrison`; the land's level comes from the distance to the centre, so it needed no change. The self-tests use camps that exist.
- **Guards' own places.** Solo Leveling reads `CampBuild.spots(int)` by reflection, once per camp and world. Guard 0 is the elite, guard i stands at place i, any beyond the list stand on the old rings. If a place does not take a monster (a block in the way, or its ground more than 1 block above the camp's), that monster searches the rings exactly as before, not the other guards' places. A monster brought back into the camp mid-fight uses the same rule.
- **Without places nothing changes.** Null, an empty list, no Hollow Crown, or an older one without `spots` all give the old rings. `dress` and `secure` are read separately, so a missing `spots` does not cost a camp its look. A list with a place more than 48 blocks out is refused whole, with a line in the log.
- **Camp state is saved by name** (`solo_leveling_camps`), not by place in the list.

## Old worlds
- **A world saved with 28 camps** is read through the old order (`Camps.OLD_ORDER`): each camp that still exists keeps its own state, rolled family and players' blocks. The eight camps that are gone keep their entry in the file, unused. After the first save the file is by name.
- **The other way does not work.** An older Solo Leveling cannot read the names and would show every camp as held. Going back needs the backup of the world.
- **Quest progress is kept.** All quest, task and reward ids are the same as before; the quest's key in `GenQuests.java` is still `ex_camps28` for that reason. A hunter who already has 20 camps gets `camps_20` at the next check.
- The camp builds in chunks that already exist stay as they were. A new world is still needed for the land.

## Choices made for the owner
| Choice | Where to change it |
|---|---|
| Garrisons stay 8 edge, 12 foot, 18 mouth, 20 gate, and the elite. The camps' 9 and 13 places match | `Camps.garrison` |
| Camp quests at 3, 10 and 20 camps, same rewards | `Milestones.java`, `tools/GenQuests.java` |
| A guard whose place is blocked goes to the rings, so no camp has fewer guards | `Camps.stand` |

The pack's quest files were edited by hand (three lines). `GenQuests.java` was run on a copy: `exploring.snbt` comes out the same but for line endings. The generator already differed from the pack in other files before this work, so do not copy its whole output over the pack.

## The two camp tools
- `stand-check.sh` compiles the mod itself now and needs only `make-cp.sh` once. It knows all four sizes and the land under a camp, and lists every named place that does not take a monster. It does not know loose ash, plants or finds.

      bash hollowcrown/tools/make-cp.sh
      bash hollowcrown/tools/slot.sh bash hollowcrown/tools/stand-check.sh

- `camp-trial.sh` takes `TRIAL_CAMPS=all` for the 20 (about ten minutes of play). It also checks that the garrison is whole, that Solo Leveling took the camp's places, and that at least half the guards stand at theirs. The walk to the waygate starts 7 blocks outside each camp's own reach.

      TRIAL_CAMPS=all bash hollowcrown/tools/camp-trial.sh "<the new Solo Leveling jar>"

## Checked
- **Passed:** `gradle build` of the root project.
- **Passed:** `stand-check.sh` on all 20 camps: 2272 bodies, none touching a block, none on a roof, farthest 12.0 from the waygate. The camps here are still the empty stubs of `outer-lands`.
- **Passed:** the same check on a scratch copy where four edge camps name nine places, one of them on the waygate: the bad place was reported, the other places took every monster.
- **Passed:** `CampTrial` compiles against this branch.

**Untested.** The owner stopped all testing on 2026-12-23, late evening, while playing. To run when testing is allowed again:
1. `runSelftestServer`: never got as far as its tests. It holds every new check: guards' places, a blocked place, a 28-camp save, saving by name, no Hollow Crown.
2. `runSelftestClient`: stopped before its end, with 332 passes and no failure up to there. It has not finished, so it does not count as passed.
3. `camp-trial.sh`, in its new form, has never been run in a game.
4. A real world saved with 28 camps, opened with this version; and this version with an older Hollow Crown.

## For the lead
- After the merge run both tools above. **A place under a roof or on a platform does not count as open ground**: the guard goes to the rings. `stand-check.sh` lists these as "(n up)"; the fix is to move the place in that camp's class.
- Still saying 28 camps, not mine to edit: `docs/QUESTS.md` line 41 (`camps_3/10/28`), `docs/NAMES.md`, `docs/CAMP_DESIGN.md`, `docs/HOLLOW_CROWN.md`, `docs/FABLE-QC-PROMPT.md`.
- The quest folder must be copied into the pack together with the new Solo Leveling jar. The old quest asks for `camps_28`, which no longer exists.
