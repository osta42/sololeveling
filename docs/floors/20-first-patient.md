# Floor 20: the First Patient

The halls, the story and the first version of the fight are in `docs/HOLLOW_CROWN.md`. Code: `FirstPatient`, the `Patient` part of `client/DeepRender`, his bodies in `SculptBodies` (`bedThrone`, `crystalKing`, `risen`).

## Mob overhaul (2026-12-25)

**Compiled only. Nothing here has been seen in a game.** Every number and choice below is Claude's pick, for the owner to change. Shares are of his usual blow (1.0).

**The colours on the floor mean something:** violet unmoors whoever it hurts (the next dodge costs double), pink takes hold, amber is something heavy coming down.

| Form | Attack | What it does | Share | Warning in ticks |
|---|---|---|---|---|
| Bed | Bursts | Crystal under every hunter, three times, and more around them. Violet | 1.0; 0.6 around | 22 to 26 |
| Bed | Cross | A line of crystal at every hunter and one across. Violet | 0.8 | 22 and more |
| Bed | **Heave** (new) | Four pieces of the ward rise beside the bed and fly at the hunters in turn. Dent | 0.9 each | 30 while they rise, then a ring where each lands |
| Knight | Cleave | As before; the cut now runs on through the floor as three violet circles | 1.5; 0.6 | 24; 14 |
| Knight | Sweep | As before | 1.0 | 18 |
| Knight | Lunge | As before; a parry ends it | 1.1 | 20 |
| Knight | Quake | A line of crystal at **every** hunter, not only the chosen one. Violet | 0.8 | 34 and more |
| Knight | Beds | As before | 1.2 | 26 |
| Knight | **Slab** (new) | Digs a slab out of the floor and throws it, twice, at two different hunters. Splinters go to up to three others. Crystal grows where a slab lands. Dent | 1.3; splinters 0.6; crystal 0.5 | 24, then the ring |
| Knight | **Grasp** (new) | Closes both arms on a pink circle and seizes up to two hunters. Two: held apart, then knocked together. One: thrown at another hunter. One alone: into the floor | 0.5 to seize; 1.4 each, 1.0, or 1.2 | 18 |
| Knight | **Leap** (new) | Jumps up to 45 blocks onto a hunter who stands back; the ring is as wide as the blow | 1.6, his heaviest | 32 |
| Risen | Volley | Lances. The aimed ones hit harder than the scattered ones. Violet | 1.0; 0.7 | 24 |
| Risen | Hands | As before; they catch as wide as their circle | 0.6 | 26 |
| Risen | Crown | Three rings to jump; they now throw hunters back 4 blocks | 0.9 | 26 |
| Risen | **Rocks** (new) | A piece of the broken hall in each of his four hands, thrown at the hunters in turn. Crystal grows where they land. Dent | 1.2; crystal 0.5 | 34, then the ring |
| Risen | **Clap** (new) | Two hands come out of the island under two hunters, hold them, and bring them together. One alone is thrown onto another hunter. Whoever stands where they meet is hit too | 0.5 to seize; 1.4 each; 0.9 to 1.2 where they meet | 26; the meeting place is shown for 32 |

- **Whom he attacks:** the shared choice, anew for each attack. As the knight, when one hunter is within 7.5 blocks and another more than 9 away, every second attack goes to the farthest one.
- **How he moves:** between blows the knight goes round his hunter, blade towards them, and gives ground if they press him. Risen, he drifts along the rim towards whoever he means.
- **How often:** grasp at most every 11 s, leap every 13 s.
- **Getting free:** parry the hands as they close. While held: a blow on him from a hunter he does not hold, his stagger (knight only), or four blows from those he holds. The last is there because a party of two, both held, has no friend left to help. Torn open, the knight reels; risen, his heart is bare at once. Nobody is seized twice within 6 seconds.
- **No kick** while he changes form or is in the air.
- **Two hunters in hand** are kept by `FirstPatient` itself, because the shared `Holds` lets a creature hold one. It obeys the same switch (`mobs.grabs`).
- **Pushes:** all go through `Fight.throwBack`. The hands' lift into the air stays, as a special move.

### New parts of his body
Two arms of the king that move, four pieces of masonry beside the bed, the knight's slab, four rocks in the risen king's hands. All hidden unless used. The hall's statues of the knight leave the slab out.

### To look at when it is first played
- Whether thrown pieces seem to leave his hands: the drawn piece and the flying one are two things, and the flying one is a plain block.
- Whether held hunters hang in his hands, and whether the pull is smooth with a slow connection, above all in the clap.
- Whether a slab thrown under a gallery hits the ceiling at once.
- Whether the leap catches on pillars; if it does, he lands short and nobody is hurt. He does not leap onto the stair.
- Whether the rocks and the clap catch on the broken bays round the island.
- The hands of the island do not move with the hunters they throw: they open and let go.

## The way back up (2026-12-27)

Owner: "okay can we make a way back without commands". Until 2.82.1 the car stayed behind at the cathedral and hunters on the island could only wait ten minutes. Everything below is Claude's pick, for the owner to change. Code: `Ride.lower`, `Ride.recall`, `Floors.deepen`.

- Two seconds after he falls the car comes down on its chain out of the dark, seven seconds long, slower and slower. A ring of light shows where it will stand. Its dial works once it stands.
- It stands 13 blocks behind the island's middle, inside the 17.5 that are left when the edge has worn away, clear of the chests (up to 6 behind the middle).
- Its chain is drawn 170 blocks long there, so that nobody sees an end.
- The dial works as on every floor: the leader takes along who stands in the car, others go alone.
- As before: ten minutes, the chest's loot comes along, whoever falls off is put back.
- It goes when the floor closes. If he is felled in the cathedral (only by a command), the car that stands there is the way up.
- To see it: `bash tools/party-trial.sh home` (two games), `runDeepClient -Ponly=home` (pictures).

## Much stronger (2026-12-27, Solo Leveling 2.82.6)

Owner: "make the final boss ALOT stronger up to you how to do this". Everything below is Claude's pick, for the owner to change. Every attack keeps its full warning; no new shapes were made.

- **Numbers:** three times the health, 1.5 times the damage (`docs/GEAR.md`, last section).
- **He rests less:** 70% of the usual pause in bed, 80% down to 50% as a knight the more he is hurt, 60% risen.
- **The knight strings blows together.** After a cleave, sweep, lunge or leap another blow often follows at once, up to two in his last half. **A parry ends the string.** After a string he rests a little longer: the time to strike.
- **On the island the tubes mend him:** each gives back 0.05% of his health a second while it stands (about 300 at 600,000), never past where that form began. Cut them first. The System says so once.
- **In the last half of the island** he makes a second great attack before his heart is bare, and lances fall where hunters stand during the crown and the rocks. Breaking the clap still bares his heart at once.
- The time his heart lies open is unchanged.
- To look at in play: whether the whole fight is too long alone, and whether the crown with lances is fair.
- **Tested 2026-12-27** (`runDeepClient -Ponly=fight-20`, twice): won both times; strings of two and three blows, the mending, the second attack and the lances all seen in the log. Nobody has looked at it. The trial's hunter now strikes his heart more softly, so that the last half is reached.
- **How hard he hits**, worked out: his cleave does about 1,443 before armour to a level 160 hunter, about 505 through B gear, 404 through A, 289 through S. Full Vitality is 330 health before gear.
