# Solo Leveling System: instructions for every session

You are lead developer on this mod (NeoForge 26.2 on `main`; being backported to NeoForge 1.21.1). The owner wants an immersive "hunter with a System" experience and a full combat overhaul.

## Start here
**Work on branch `mc-1.21.1` (the NeoForge 1.21.1 version, JDK 21); `main` is the old 26.2 version.** **2026-12-16: the pack is moving to NeoForge 1.21.1. Read the section "THE PACK IS MOVING TO NEOFORGE 1.21.1" in HANDOFF.md before anything else.**
1. Read HANDOFF.md for status, next steps and build commands.
2. Read DESIGN.md for the plan. The "Phases" table is the roadmap.
3. Continue from the first unfinished step. On 2026-12-16 that is the section "NEXT STEP: build the Hollow Crown foundation" in HANDOFF.md, with the design in docs/HOLLOW_CROWN.md. Don't ask the owner to re-explain anything.

## Keeping this repo the source of truth
The owner asked for work to live on GitHub so sessions don't need long chat history.
- After each finished step: update HANDOFF.md and DESIGN.md, commit, and `git push`.
- Keep steps small enough to finish and push in one go.

## Rules from the owner
- Never install into the Modrinth instance without an explicit yes. Back up first; disable old jars by renaming to `.jar.disabled`.
- Visual quality matters most. No cheap textures or UI.
- Original skills, jobs and characters only.
- Downloads and accepting terms need the owner's approval.
