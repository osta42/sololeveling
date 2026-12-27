# The captains wait (eddiespc, 27 December, 14:45)
`claude/captain-waits` 436abb5c, on 22853b55. Nothing installed, nothing merged. No spoilers in here.

**Passed.** A waiting captain refuses a target unless it is a hunter within his waking distance (Choir Steps 5 blocks, Westgate 9) or one who has struck him. In the frame, so it holds for later captains too. Crake and Vael keep their own rules.

| Test | With the mend | Without it |
|---|---|---|
| Choir Steps | 3 of 3 runs, 98/0 each; after a restart 3/0 | 4 failed: began at 5.6, 7.5, 9.5 and 11.5 blocks |
| Westgate | 3 of 3 runs, 59/0 each; after a restart 4/0 | 4 failed: began at 9.6, 11.5, 13.5 and 15.5 blocks |
| Server self-test (`-Pgates=none`) | 1198/0 | |
| The Lords' frame | 22/0 | |

**The Westgate had the fault too,** here with the game's own stand-in creatures. In the whole pack the testing PC did not see the Choir captain do it, in a short look; the Westgate's was not looked at there.

The checks missed it because their hunters were invulnerable, and no creature picks those. Now a hunter who can be hurt stands in plain sight at five distances outside the waking distance (15 seconds each), one block inside it, and strikes from afar.

Not tested here: two real clients (this PC lacked the memory), and the pack's own creatures; both are with the testing PC. A first round here at 14:30 failed only because two of my own runs shared one folder; it was thrown away.
