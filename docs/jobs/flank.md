# Flankers (`JobFlank`)

Written 2026-12-25 for the mob overhaul. Compiled, not tested in the game. 47 creatures, listed in `mob_jobs.json`.

## What they do
1. **Circle.** By turns they circle out of reach and press in their own way. A group spreads evenly round its hunter, and the places wander slowly, so you cannot face them all.
2. **Round to the back.** The special move: run round the hunter (never through them) to behind where they look. Keep turning to it and it never gets there: it then attacks from the front.
3. **Warning.** A growl (beasts) or a ringing blade (others), its own voice, a ring at its feet, light at its head and a trail of light to you, in the colour of its wound.
4. **Two blows.** The first pushes nobody. The second throws back by the creature's size and leaves its family's wound. Each can be parried; a parry breaks off the move.
5. **Away.** It runs back out and stays there for a moment.

| | Quick | Slow |
|---|---|---|
| Circle | 5.5 blocks out, 2.5 to 4.5 s, then presses 2.5 to 4 s | 4.5 blocks out, 1.5 to 3 s, then presses 4 to 6.5 s |
| Warning | 14 ticks | 20 ticks |
| Coming in | a leap | strides |
| Blows | 0.45 and 0.6 of its usual blow, 10 ticks apart; slips round to your side for the second | 0.6 and 0.9, 14 ticks apart |
| Away | 7.5 blocks | 5 blocks |
| Pause | 4.5 to 7.5 s | 6.5 to 10.5 s |

Half its width is added to every distance.

**Slow:** komodo dragon, straddler, skeleton thrasher, fallen knight, revenant, anubis, both mummies, wither skeleton, zombified piglin, zombie lackey, elite zombie warrior, wrapped, and anything over 2 blocks wide. All others are quick.

## Choices (change them freely)
- Ten ticks between the quick blows, not fewer: the game swallows a second blow of the same creature before that.
- Umvuthana and umvuthana raptors get the move but not the circling: I believe their own mod already makes them circle (from memory, not checked).
- Mounted creatures, and those carrying a rider, do not use the move.

## How it works
`JobFlankSteer` rests a creature's own walking, looking and striking, tick by tick; the game gives them back by itself within five ticks. Places to go must have ground (or water for swimmers), room for the creature, a real path, and be in sight of the hunter, which keeps guests inside their room.

## Not certain
- Creatures whose attack goals name no "move" or "look" flag keep their own attack going meanwhile.
- Other mods' own attack animations are not played: the blow shows as an arm swing, a slash of light and a sound.
