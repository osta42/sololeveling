# Strays in the ash's places
Branch `claude/ash-places-quiet`, 68d63077, cut from 306f384c. For the next round. Nothing installed. Tested on eddiespc.

**Did it matter? By the code, yes, for the Lords.** Any blow by a creature on its ground woke a sleeping Lord (`FloorMob.hurt`), and a wounded Lord counts as a fight begun. This was read, not seen happening before the change. The guests of the Caravanserai and the Waiting Town turn on nobody for a stray (only a hunter's blow angers the inn's guests), but strays could walk in after a hunter.

## What changed
- Strays (everyday creatures and elites) over the edge of an ash place drop their hunter and walk out; 10 blocks in they are gone. Once a second, from the places' own list, so new places have it by themselves. The old small ruins have no file of their own and no such edge.
- None come out for a hunter who stands in a place, nor do the game's own monsters in a place's cellars.
- A stray's blow does nothing to a Lord, in both mods.

## Tests
- Waste check, three runs with the final code: open-graves, rays-shoal, waiting-town, caravanserai: the stray 15 blocks in is gone, the one 3 blocks in has turned back, no fight begun, a stray's blow takes nothing from either Lord. All passed each time.
- Solo Leveling's self-test (every built Lord, with a new check for a stray's blow), three times running: 1184 passed, 0 failed; Vael's own 20 passed each time.
- **The waste check as a whole still ends "failed: 3", each time the same:** 38 of 39 companies, the short one is 74, `kings-barrow`. Its `guarded` always says no and its guards only rise when the piece there is taken, so the check can never find them standing. That code is in 306f384c and not touched here; the check was not run on 306f384c itself. The mend belongs in `WasteCheck.company` (skip or raise it), for the valley's session.
- An earlier run failed for the Lords too: the test stood too far off for them to rise. The test was corrected, not the mod.

## Not tested
Both mods in one game with this change, elites as strays (same code, only an everyday creature was put in), the pack's own creatures, a client, two players, the cellars' silence.
