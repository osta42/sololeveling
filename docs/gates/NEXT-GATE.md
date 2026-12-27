# The next gate: a brief for a session that has built one before

The owner, 2026-12-26: "Yes start them all"; they want "brand new custom designs", quality like the descent, enough variety, scaled by rank, and the new mob combat. You have full creative freedom inside `README.md`. No quizzes: choose, and write each choice in the gate's plan so the owner can change it.

1. **Branch:** commit what is open, `git fetch`, then in your own worktree `git switch -c claude/gate-<id> origin/claude/gates-guests` (it is claude/gates-40 and what the pack's Lords need). No new worktree on eddiespc (disk).
2. **Plan:** `docs/gates/<id>.md` with its concept picture, like the gates before. Your row in `README.md` is the start, not a limit. Check that no name of a Lord or creature is taken (`grep -rn '"entity.solo_leveling\.g' src/main/resources/assets/gate*/lang`).
3. **Build:** `BUILDING.md`. Only files of your own gate; what the shared base lacks, ask me. Both arrangements, every clear its rank can roll, the Lord's phases, its entrance and its ending.
4. **Learned from the first games:**
   - Creatures begin in free air (the base moves one that does not, a few blocks at most). What waits in a wall or under the floor needs `noPhysics` until it comes out.
   - The hunter arrives at the entry and looks north: the first view must be worth it, with no wall within ten blocks in front.
   - A view must not look into a wall, nor out of the place, unless that is meant.
   - A Lord's strength stays under its rank's ceiling (`GateLords.MOST`), the chest is `GateSpoils`' business.
   - Anything kept per stage goes in a `StageMap`, never a `WeakHashMap`. No blow may assume a target, sector or part was chosen: the picture views call every act directly. A timer that moves a hunter must ask `stage.won` first: s3 carried hunters back under the sea after the win.
   - **A Lord of the pack** (`stage.lord("mod:id", x, y, z, yaw)`): it brings its own body and moves; you give it the place. Its entrance, phases by its health, what the place does at each phase, and the answer the fight asks for are your gate's code (`lord`, `tick`, `turned`, which the base also calls for a pack Lord as its health goes, and `stage.after`), so that it feels made for here. `lord(...)` returns null where its mod is missing, as in the light test games: then an elite of yours must rise instead, so the gate can always be won. It breaks no block and drops nothing (`GateGuests`). What was measured of it is in `README.md`.
5. **Check:** `bash tools/floor-compile.sh`, the walk check, and `bash tools/gate-preview/run.sh <id>` with every picture looked at beside the concept. Compiles and previews take turns by themselves; memory is short while games run, so never go around the locks.
6. **Do not:** start a game or a self-test (I run them all, several gates to a game), install, download, merge into another branch, stash, or touch the owner's game.
7. **Commit and push after each step.** Usage may run out: go on from your last commit.

**Done when** it compiles, the checks pass, the pictures are as good as the concept, and the branch is pushed. Then tell me in a few lines: the commit, what is new in it, what only a game can show.
