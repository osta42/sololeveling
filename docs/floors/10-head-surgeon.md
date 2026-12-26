# Floor 10: the Head Surgeon

The hall and the first version of the fight are in `docs/HOLLOW_CROWN.md`. Code: `HeadSurgeon`, the `Surgeon` part of `client/DeepRender`, his body in `SculptBodies.surgeon()`.

## Mob overhaul (2026-12-25)

**Compiled only. Nothing here has been seen in a game.** Every number and choice below is Claude's pick, for the owner to change. Shares are of his usual blow (1.0 lands for about 105 on Skyforged with Protection 10).

| Attack | What it does | Share | Warning |
|---|---|---|---|
| Scalpel | Two cuts, both parried; each cut that lands: Bleed | 0.7, then 1.0 | 12 ticks |
| Saw | Wide sweep, 6.8 blocks, parried | 1.5 | 22 |
| **Hook** (changed) | Flies 22 blocks on a real chain. It hauls in the first hunter it hits, holds them up for 1.3 s while he turns to another hunter, and throws them at that one: both are hurt | 0.6; thrown 1.2 | 20, the lane is drawn |
| Hook, one hunter alone | Struck down into the floor and thrown across the hall. Near the rim he turns to the middle first, not to the channel | 0.6 + 0.9 | the same |
| **Needle** (changed) | Stabbed through the floor: an area 3.2 blocks wide each way, two Venom, slow, and a pool for 5 s. It was a narrow line | 1.1 | 21, he stops turning at 9 |
| **Lantern** (changed) | One burning coal for **each** hunter, seen in the air; the floor burns where it lands | 1.0 | 22 |
| **Rolling saw** (new) | The blade leaves his arm and rolls across the hall at the chosen hunter, bites the rim, rolls on past another hunter, then home. A parry works | 1.3 first stretch, 1.0 after | 15 for the first lane; each next lane is drawn while the blade runs the one before |
| **Ceiling rail** (new) | A brass rail comes down out of the dome. He hangs from it, crosses over everyone's heads and drops by the hunter standing back | 1.6 | 34 or more, a ring where he lands |
| Kick (shared code) | Whoever stays behind him for two seconds. He now draws his knee up and kicks back with the heel | 0.7 | 14 |
| Ceiling arms, jar | As before, stronger; the jar's green is drawn as wide as it lands | 1.2, 1.4 | 26 and 38, 40 |

- **Whom he attacks:** the shared choice, anew for each attack. Also, when one hunter is within 7 blocks and another is more than 9 away, half of his attacks go to the farthest one, by hook, lantern, blade or rail.
- **How often:** the blade at most every 13 s, the rail every 15 s (8 s while the lamp is out).
- **Breaking arms:** the blade belongs to the saw arm, the hauling and holding to the hook arm. Damage in those moments counts against the arm, so a hunter alone can cut themself loose by breaking it. While the blade is out he cannot do anything else: the best time to hit him. The rail needs no arm.
- **Getting free:** parry the hook, a friend's hit while held, a stagger, or the arm breaking. Whoever was held in the last six seconds is only pulled in and gets the scalpel.
- **Knocked off the rail:** a stagger, or his health reaching half, drops him; then nothing lands in the ring.
- **Pushes:** all go through `Fight.throwBack`, but for two on purpose: the hook's haul, and the green channel that spits hunters back in.
- **There was no knife storm** in his code, though the brief names one. The only 0.35 was the channel's burn. It stays, as a small repeated one.

### New parts of his body
A chain of 24 links, a flying hook, the rolling bone saw (3 blocks tall), the rail with its rods, and its carriage: about 220 boxes, hidden unless used. The hall's four statues are made from the same body, and leave them out.

### To look at when it is first played
- The chain and hook on the held hunter; whether the arm points the right way.
- Whether his two upper arms seem to hold the carriage, and whether the rail's rods show an end up in the dome.
- The blade turning the right way round and staying inside its lane.
