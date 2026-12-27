# Fuller gate chests

Owner, 2026-12-27: "how is the loot chest situatioj? there should be a decent amount depending on the gate". Before that, 2026-12-26: "make sure the gates hold loot corresponding to the rank, and don't outclass the citadel in loot power or difficulty". Both hold. The numbers are Claude's, for the owner to change. Built in 2.79.2, see the end.

**Before (2.79.0, `GateSpoils`):** 1 or 2 runes, one Reward Box, sometimes a scroll, and 2 (E, D), 3 (C, B) or 4 (A, S) stacks from the rank's table; 5 in a red S gate. Each hunter has a chest of their own. It looks empty.

| | E | D | C | B | A | S |
|---|---|---|---|---|---|---|
| Stacks from the rank's table, today | 2 | 2 | 3 | 3 | 4 | 4 |
| **from now on** | 4 | 5 | 6 | 7 | 8 | 9 |
| Stacks from the table one rank below (new) | 0 | 1 | 2 | 2 | 3 | 3 |
| Reward Boxes, today 1 | 1 | 1 | 1 | 2 | 2 | 2 |
| Mana vials: the kind that fits the rank (new) | 1 | 1 | 2 | 2 | 2 | 2 |
| **The gate's own things** (new) | 1 stack | 1 | 1 | 2 | 2 | 2 |

- **Depending on the gate:** each of the 48 names two or three things that belong to its place (honey and wax in the Amber Court, lanterns in the Lantern Night, amethyst, ship's timber and so on), so that two gates of one rank do not pay the same. Things that already exist in the game or the pack, of the rank's worth, nothing new to draw.
- **A harder clear pays:** hunt and hold one stack more. A red gate stays one tier up, as today, and adds one stack.
- **Unchanged, because these are what power is made of:** Skill Runes, scrolls and their odds; no graded metal, no finished gear, no Guardbreaker, no catalyst. The dearest things (netherite ingot, enchanted golden apple, nether star, totem, enderite, cursium, witherite, obsidian heart) come **at most once each and at most two kinds** in one chest, in today's amounts; the added stacks are gear metals, food, gems and building things.
- **Below the Citadel:** a boss there gives 3 Reward Boxes, 3 Supreme vials, 4 stacks of graded endgame metal and 2 finished pieces; a gate never reaches any of those. The self-test keeps watching it, with the new rows too.
- The tables have six or seven entries now: widen them to at least twelve, only with ids that are in the pack. The lands' small finds (`GateStage`, the one hidden thing in each gate) take one or two stacks, as they do today, not the whole new chest.
- **Check:** roll 1,000 chests for each rank, red and not: number of stacks, never an empty chest, everything fits 27 slots, no missing item, the limits above. One picture of an open chest of ranks E, B and S.

## As built (2.79.2)

- `GateSpoils`: the rows above are `PICKS`, `LOWER`, `BOXES`, `VIALS`, `OWN`; the tables have 15 to 22 entries. A red gate reads the whole row one tier up and adds one stack; red S keeps the S row plus one. Hunt and hold add one more, red or not. Runes and scrolls go by the gate's rank, as before.
- Vials: Minor for E and D, Greater for C and B, Supreme for A and S (two; a Citadel boss gives three).
- Nothing comes twice in one chest. The dear limit counts over both tables. An entry whose mod is missing is passed over for another of the table, then of the tables below.
- **Each gate's own things** are `own()` in its `Gate<ID>.java`: 33 gates name three, 15 two; at least two are the game's own, so a chest is as full without the pack.
- The hidden thing gives one stack out of what the old, smaller chest would hold (`GateSpoils.find`).
- The four first environments (gates found before 2026-12-26) have no things of their own: a table stack takes that place.
- **Checked 2026-12-27** (bdade3c3, light game): self-test 1,085 passed, 0 failed, with 1,000 chests for each rank, red and not. Pictures of open chests of e1 (8 stacks), b1 (14) and s1 (18) looked at: nothing missing, nothing crowded. (The title of fddc9618 claimed this before it had been run.)
