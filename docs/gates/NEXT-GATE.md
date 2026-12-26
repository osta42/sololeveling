# The next gate: a brief for a session that has built one before

The owner, 2026-12-26: "Yes start them all"; they want "brand new custom designs", quality like the descent, enough variety, scaled by rank, and the new mob combat. You have full creative freedom inside `README.md`. No quizzes: choose, and write each choice in the gate's plan so the owner can change it.

1. **Branch:** commit what is open, `git fetch`, then in your own worktree `git switch -c claude/gate-<id> origin/claude/gates-40`. No new worktree (disk).
2. **Plan:** `docs/gates/<id>.md` with its concept picture, like the gates before. Your row in `README.md` is the start, not a limit. Check that no name of a Lord or creature is taken (`grep -rn '"entity.solo_leveling\.g' src/main/resources/assets/gate*/lang`).
3. **Build:** `BUILDING.md`. Only files of your own gate; what the shared base lacks, ask me. Both arrangements, every clear its rank can roll, the Lord's phases, its entrance and its ending.
4. **Learned from the first games:**
   - Creatures begin in free air (the base moves one that does not, a few blocks at most). What waits in a wall or under the floor needs `noPhysics` until it comes out.
   - The hunter arrives at the entry and looks north: the first view must be worth it, with no wall within ten blocks in front.
   - A view must not look into a wall, nor out of the place, unless that is meant.
   - A Lord's strength stays under its rank's ceiling (`GateLords.MOST`), the chest is `GateSpoils`' business.
5. **Check:** `bash tools/floor-compile.sh`, the walk check, and `bash tools/gate-preview/run.sh <id>` with every picture looked at beside the concept. Compiles and previews take turns by themselves; memory is short while games run, so never go around the locks.
6. **Do not:** start a game or a self-test (I run them all, several gates to a game), install, download, merge into another branch, stash, or touch the owner's game.
7. **Commit and push after each step.** Usage may run out: go on from your last commit.

**Done when** it compiles, the checks pass, the pictures are as good as the concept, and the branch is pushed. Then tell me in a few lines: the commit, what is new in it, what only a game can show.
