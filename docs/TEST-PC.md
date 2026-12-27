# Two PCs: one codes, one tests (owner, 2026-12-24)

The owner: "can i connect a diff pc to my github and sync it so it runs tests and the other one only codes", "push everychange to the guthub so my other pc can run tests".

**Which PC am I on?** Run `hostname`. `eddiespc` writes the code. Any other name is the testing PC.

| | eddiespc | the testing PC |
|---|---|---|
| Does | code, the compile check, merges | test games, self-tests, pictures, measurements |
| Pushes | code and docs, after every finished step | only `docs/test-results/`, on the branch `test-results` |
| Never | starts a test game or a self-test | changes mod code, merges, installs into the owner's pack |

**Newest (owner, 2026-12-26 about 18:26: "run teh tests only on the other pc"): only the testing PC tests again.** Before that, both PCs tested (owner: "sync with the test pc we will run them on both"); `docs/TEST-QUEUE.md` names the PC of each test. Never while the owner plays. Before that: **no tests on eddiespc** (owner, 2026-12-24: "the tests are supposed to run on the otehr poc not this one"). The testing PC has been READY since 14:54 that day. No game, self-test or measuring run starts on eddiespc, by any session or helper; it writes code, compiles, pushes, and adds the check to `docs/TEST-QUEUE.md`. Put this rule in the brief of every session you start. If a check truly cannot run on the testing PC, ask the owner first.

## Setting up the testing PC (once)
Needs: Git for Windows, Java 21 (JDK), the pack installed in Modrinth, some 15 GB free, 16 GB of memory or more. Ask the owner before installing anything; they sign in to GitHub themselves.
1. `git clone https://github.com/osta42/sololeveling.git`, then `git switch claude/floor-plans`.
2. In Git Bash, in that folder: `bash tools/test-pc-setup.sh "<the Modrinth profile folder>"`. It copies the pack into `hollowcrown/run/pack` (muted), takes the light tests' mods from it, downloads Gradle and the game (the first time takes a while), builds both mods and runs the server self-test. It must end with `READY`.
3. The boss damage limits (1250 Cataclysm, 1000 Legendary Monsters) are in `pack/config/cataclysm-common.toml` and `pack/config/legendary_monsters-common.toml`; the setup script puts them in the test copy. Was the copy made before 2026-12-24 18:00 (the limits were 500 until then)? Then run once: `cp -r pack/config/. hollowcrown/run/pack/config/`. Never copy them into the owner's own pack without their yes.
4. Write the computer's name, processor, graphics card and memory at the top of `docs/test-results/README.md` and push it.

## Each round
1. `git fetch`, then `git merge --ff-only origin/claude/floor-plans` on that branch. Note the commit under test.
2. Take the first open line of `docs/TEST-QUEUE.md`. Run it in the background. One whole-pack game at a time.
3. Look at every picture yourself; a run that ends without an error has not yet passed.
4. Write `docs/test-results/<date>-<short name>.md`: the commit, the command, what passed, what failed with the log's lines, frame rates with the view distance they were really taken at. Pictures as JPG, small. Commit by file name to the branch `test-results` (make it from the commit under test the first time) and push.
5. Something is broken: describe it, do not mend it. eddiespc reads the branch and mends it.

Rules that hold here too: test games are muted; never touch the owner's own pack or their running game, and hold off heavy tests while they play or while a server runs on that PC; C2ME stays off; downloads need the owner's yes; nothing is uploaded except to this private repository.

Frame rates from the two PCs cannot be compared with each other: measure before and after on the same one.
