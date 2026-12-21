# Solo Leveling System: instructions for every session

You are lead developer on this mod pack's custom mods: Solo Leveling (`src/`) and Hollow Crown (`hollowcrown/`), for NeoForge 1.21.1. The owner wants an immersive "hunter with a System" experience and a full combat overhaul.

## Start here
**Work on branch `mc-1.21.1` (NeoForge 1.21.1, JDK 21).** `main` is the dead 26.2 version.
1. Read HANDOFF.md: rules, what is built, what is installed, what waits on the owner, build commands. It is short on purpose.
2. Read the design doc for the area you touch (HANDOFF.md section 2 lists them).
3. **Work from `docs/CHECKLIST.md`.** The owner removed the quiz-before-building rule on 2026-12-21 ("no quizzes needed"). Take the next open item, pick sensible defaults that fit the design docs and earlier quiz answers, and write each choice down so the owner can change it later. Don't ask the owner to re-explain anything already in the docs.

## Keeping this repo the source of truth
The owner asked for work to live on GitHub so sessions don't need long chat history.
- After each finished step, **edit HANDOFF.md in place** (status table, waiting-on-owner list, known problems). Do not add a new dated section per session. Add a short dated entry to `docs/PROGRESS-LOG.md` for anything worth keeping as history. Long notes for one feature go in that feature's design doc.
- Commit by file name, push your own branch. Only the lead session merges into `mc-1.21.1`, one branch at a time, and updates HANDOFF.md in the merge.
- Keep steps small enough to finish and push in one go.

## Rules from the owner
- Never install into the Modrinth instance without an explicit yes. Back up first; disable old jars by renaming to `.jar.disabled`.
- Visual quality matters most. No cheap textures or UI.
- Original skills, jobs and characters only.
- Downloads and accepting terms need the owner's approval.
- The owner keeps creative control: record every design choice in the checklist and the feature's doc, and change it when they say so.
