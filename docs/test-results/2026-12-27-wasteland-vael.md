# Vael and his ground, `rays-shoal`

Testing PC, 27 December. `NEXT-FOR-THE-TESTING-PC.md` read as of 027c897b. Branch `claude/wasteland-vael`, **ea39a393**, with `claude/wasteland` 2ccd30c9 merged in. No shared file changed. As built: the file heads of `AshLordVael` and `WasteSiteRaysShoal`.

**Finished and passed. Ready for the 10:30 joining, after `claude/wasteland`.** Nothing installed. New worlds only.

| Test | Result |
|---|---|
| Server self-test, `-Pgates=c3`, new world | 1,110 passed, 0 failed; his own 20 rules passed ("Vael PASSED": a line of its own, a failure there does not turn the main line) |
| Places, land, ring on paper | passed: 2 chests in reach, 0 loose blocks |
| Frame's own check (`runAshServer`) | passed |
| Duel on the server, four kinds of hunter | won each time, 175 to 253 s |
| **Whole pack, new world, shaders on: every attack, one hunter** | won in **112 s**; took 1,189 in 9 blows, fell once; heaviest 231 of 256 health |
| **The same with two** (the second simulated, cannot be hurt) | won in **139 s** against 43,200 health; one freed the other once; spoils for both |
| Errors in the log | nothing new of ours but the harmless "Missing entity icon settings" lines |

Pictures of all attacks, by day and some by night, looked at with shaders: the warnings are clear.

## Found and mended after the builder's report
**His sign could not be seen from far.** It was drawn only while he exists, and he rises only when a hunter is within 176 blocks. The plume now goes round the pool until then, and stands higher. Photographed at 90 blocks by day and night; at 200 and 320 nothing shows, the ash haze hides it in the light game. **The mend was run in the light game only** (after the whole-pack run); the self-tests were not repeated for it.
The other grounds' signs were not looked at. A sign that asks for the Lord himself would have the same fault: worth a look at the Lords still to come.

## For the owner to choose
1. **How hard he hits.** Two or three hits fell a hunter in ordinary gear. In one light run the leap did 304 against 254 health, a whole life at once; not seen again in the pack (at most 231 of 256).
2. **How long he lasts:** about two to three minutes alone in plain gear.

## To know
- A Hunt of the System can begin in the middle of a Lord's fight and send creatures onto his ground (seen once).
- He flashes red all through his death; the shared drawing code does that. Standing inside him, a hit fills the screen with red for a moment, he is that large.
- Texts by the builder, for the story session: "Black Cloth", "From the ground of Vael, the Ash Ray.", "Strike the cloth!". The lectern under the pier waits for its piece.

## Not tested
Two real clients; a person playing; his sounds by ear; frame rate.
