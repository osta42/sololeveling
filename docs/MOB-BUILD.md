# Building the mob overhaul: guide for the parallel sessions

The plan is `docs/MOB-OVERHAUL.md`: read sections 2 and 3, and the table of your creatures. The shared code below is finished
(Solo Leveling 2.76.0). Many sessions work at once, each on its own files.

## Rules
- **Run no tests, no game, no self-test, no picture run.** The owner said so on 2026-12-25; they test themself. Compile only, with
  `bash tools/floor-compile.sh` (it waits its turn). Compile seldom: write everything, then compile once or twice. Never start gradle any other way.
- Touch only the files your brief names. Never touch `DeepBoss`, `FloorMob`, `FloorStage`, `Fight`, `Holds`, `Wounds`, `Threat`, `Hurled`, `MobRules`,
  `MobJobs`, `CitadelSpoils`, `Mobs`, `Combat`, `SelfTest`, `en_us.json` of solo_leveling, `mob_jobs.json`, version files, `HANDOFF.md`, `CHECKLIST.md`, `PROGRESS-LOG.md`.
  If shared code lacks something, write a private helper in your own file and say so in your report.
- Never install anything, never touch the Modrinth folder, never stop a program you did not start: the owner is playing.
- Original looks and names only. Good quality matters most: every new attack gets a proper movement, not a reused one.
- Commit by file name (no `git add -A`, no stash), end the message with `Co-Authored-By: Claude Opus 5.6 <noreply@anthropic.com>`, push your own branch. Merge nothing.
- With no tests, read your own diff once from top to bottom before committing: division by zero, null hunters, act numbers used twice, an act that never ends,
  a creature left without gravity or invulnerable when its move is broken off (stagger, death, no target, unload).
- Report: branch name, what each creature got, what you could not check, and any choice you made (each choice also goes into your doc file).

## What the shared code does already
- `nearest()` in `DeepBoss` now returns the hunter **chosen** for this attack (chosen anew after each attack; groups split up). `closest()` is the nearest one: use it for waking up.
  To aim a move at someone else on purpose: `prey(hunter)`. `hunters(reach)` lists all. A far attack should go to whoever stands back.
- `swing(reach, arc, power)` throws hunters back by the creature's size. `mark(x, y, z, radius, ticks, power, colour, then)` is a third wider than its number, full in the inner half,
  60% outside, a splash of 25% beyond, and throws people out from the middle; `markExactly` keeps the number. **Whatever you draw by hand for a `mark` must be `radius * WIDER`.**
- `kicks()`: creatures at least 1.6 wide answer whoever stays behind them. Override to change; do not write your own.
- Health for a bigger party, damage numbers, armour, hits that count: done. `power` 1.0 is the creature's usual blow; heavy ones 1.3 to 1.6; quick ones 0.5 to 0.7; ticks 0.15. Do not raise attack numbers.

## Tools
- `Fight.hurt(player, source, amount)`: hurts without the game's own (random) push. Source `mob.damageSources().mobAttack(mob)` can be parried; `Fight.area(mob)` cannot.
  In a `DeepBoss`/`FloorMob`: amount is `power(share)`. For other mods' creatures: `MobJobs.power(mob, share)`.
- `Fight.throwBack(player, fromX, fromZ, blocks, up)` (up about 0.35); `Fight.blocks(mob)` is the creature's usual distance.
  Replace `player.knockback(` and hand-made pushes (`setDeltaMovement`) in your files with it, unless the push is a pull or a special move.
- `Fight.burst(mob, x, y, z, radius, amount, blocks)`: an area now, with splash. Draw its warning first.
- `Fight.hurl(mob, from, to, blockState, size, amount, radius[, wound])`: throws a copy of a block in an arc; lands with a splash; `.landed` runs code where it lands. Never remove a real block.
- `Fight.fling(entity, to, speed)`: a living thing thrown so that it lands about there (allies, leaps of other mods' creatures). `Fight.arc(...)`: the speed for your own things.
- `Holds`: strike first (`mobAttack`, so a parry stops it); if it landed and `Holds.can(player)`, call `Holds.seize(mob, player, ticks, ahead, up, then)`; in `then` usually
  `Holds.toss(mob, player, blocks, amount)`, which aims at another hunter if one is that way. A friend's hit, a stagger and six seconds between grabs are handled.
  While `Holds.of(mob) != null` play the holding pose; when it is null before your throw, the hold was broken: end the act. Hold for 20 to 40 ticks.
- `Wounds.add(player, Wounds.Kind.BLEED, mob, 1)` after a blow that landed. Kinds: BLEED, ROT, VENOM, BURN, FROST, UNMOORED, DENT. Not on every blow: one or two attacks per creature.
- `Fx`, `circle(level, x, y, z, radius, colour, count)`, `sound(...)`, `parried(player)`, `lunge(speed, up)`, `patch(...)` as before.

## Floor creatures: what done looks like
- Every row of your floor in section 4 is built: the new attacks and the new movement, for every creature.
- Creatures no longer all walk straight at you: they circle, keep a distance, take turns, back off after a blow, as the table says. Never into a wall, off a ledge, or out of the hall; respect the floor's own nav and water rules.
- Each new attack: its own act number (check `FIRST + n` is free), its own animation in `client/FloorNNArt.java` with a wind-up, the blow and a way back to rest, sounds, and a warning of at least 12 ticks (heavy ones 20).
- Bones that a new move needs may be added in the floor's shapes file; keep the box limits in `docs/floors/BUILDING.md`.
- Words, if any, in `assets/floorNN/lang/en_us.json`. Notes in the floor's page `docs/floors/NN-*.md`, under a heading "Mob overhaul (2026-12-25)": a line per creature with the choices you made.

## Jobs for other mods' creatures: what done looks like
- One class per job, `JobX implements MobJobs.Job`; creature lists are in `mob_jobs.json`, read by `MobJobs`. Read `MobJobs` first: `begin` returns an `Act` (a class of yours with `tick(age)` and `stop()`), `roam` is for walking between moves.
- It works for every creature on the list, from a small one to one five blocks wide: scale by `getBbWidth()`/`getBbHeight()`. Their animations cannot be changed: show moves with movement, `mob.swing`, turning, particles (`Fx`, `Fight`), sounds and thrown things.
- Warn first (at least 12 ticks, 20 for heavy ones), seen and heard. Let the creature's own AI rest while a move runs (`getNavigation().stop()`, and set its look), and give it back in `stop()`.
- Never change blocks. Check for free space before a leap, a blink or coming up. Never leave gravity off, invisibility on or `noPhysics` on after `stop()`; no permanent attributes.
- Creatures of the Hollow Crown's rooms and floors' guests use the same jobs: keep them inside the room they are in (check line of sight to where you send them).
- Notes in your own file `docs/jobs/<job>.md`.
