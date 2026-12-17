# Overnight work: shared rules and briefs (2026-12-17)

Read this first, then your own brief. Only the decided items below are built tonight. Anything marked open waits for the owner's quiz.

## Shared rules (all sessions)
- Work in your own worktree and branch from `mc-1.21.1`. Push your branch. **Do not merge into `mc-1.21.1` and do not push to it.** The owner merges in the morning.
- Touch only the files your brief names. If you need another file, stop and write it in your notes instead.
- Commit by file name, never `git add -A` or `git commit -a`.
- No downloads, no jar installs into the Modrinth instance, no accepting terms. Installs need the owner's yes.
- No new custom mods. If you think one is needed, write it in your notes and stop.
- Game windows: only session 2 may run a client test. The others use headless runs (`runSelftestServer`, `runProofServer`).
- Update the notes of your own section only (docs or HANDOFF lines headed with your name), then commit and push.
- Finish with a short report: what is built, what was tested and how, what is not verified, and anything you need the owner to decide.

## Session 1: Party system and monster families
Owner's defaults (accepted 2026-12-17): party of 4 max, invite and open join, ready check before any shared fight, XP split evenly inside a party and by contribution between parties, a spectator stays where they are if they leave mid-fight.
- New files: `src/main/java/com/sololeveling/Party.java`, a family data file under `src/main/resources/data/solo_leveling/` (monster families as a datapack-style JSON or tag, see docs/NEXT_QUIZZES.md section 2 for the families).
- Build: the party data (members, leader, ready check), commands to invite and join, and a server self-test covering the party rules. No UI beyond chat and the existing System message box.
- Do not change Spire, Hollow Crown or raids code. Other sessions depend on the party API, so keep it small and documented in its file header.

## Session 2: Themed bars and nameplate levels
Owner's choices: health, hunger and armour bars in full System skin (dark frame, coloured fill with a gleam, a label, vanilla positions kept). Enemy level above each hostile's head, coloured by how far above or below the hunter it is.
- New files: `src/main/java/com/sololeveling/client/Bars.java` and `src/main/java/com/sololeveling/client/Nameplates.java`. Registration lines only in `client/SoloLevelingClient.java`.
- Do not change `client/SystemHud.java` or `client/StatusScreen.java` beyond a one-line hook if needed.
- Test: run `runSelftestClient` once (you are the only client run tonight) and look at the screenshots of the bars and a nameplate. Report what you saw; do not claim it looks right unless you looked.

## Session 3: Verdant waterfalls (Hollow Crown)
Owner's choice: finish the stepped falls down Verdant's river.
- Files: only under `hollowcrown/src/main/java/com/hollowcrown/` (mainly `Terrain.java`) and `hollowcrown/` tools. Do not touch `src/` (Solo Leveling).
- The falls code already exists in `Terrain.java` (pools, lips, water). Finish it, check the falls on the terrain with `runProofServer` (two seeds must still match inside the region), and render a picture with `tools/RenderView.java` if it helps.
- Keep the two-seed proof passing. Report the numbers.

## Session 4: Silent Gear leftovers (separate repo)
Owner's choice: build the Twinblades visuals and weapon skills by Silent Gear type, in that order. Arts on the skill bar is NOT part of tonight (it touches Solo Leveling).
- Repo: `C:\Users\kitsc\custom mods\sgexpansion`, branch `mc-1.21.1`. Work only inside that repo.
- Read its own HANDOFF.md first. Keep its server self-test and client test passing.
- If the Twinblades visuals need a Solo Leveling change, stop and write it in your notes.

## Not tonight (open or waiting)
Spire floors, camps, found dungeons, gates, Sovereign, Create removal, Saint's Dragons, Nether and End access, the Croptopia download, all balancing. These need quizzes or a yes first, or wait for the party system to merge.
