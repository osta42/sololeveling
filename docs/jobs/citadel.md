# The Citadel's creatures: their own moves

Built 2026-12-25 on Solo Leveling 2.76.0 (plan: `docs/MOB-OVERHAUL.md`, section 5). Compiled only; **nothing here has been seen in a game yet**.
Switch: `mobs.citadel_moves` in the config. The moves come on top of what each creature's own mod does.

| File | What is in it |
|---|---|
| `CitadelMoves` | Which creature has which moves, by entity id |
| `CitadelRoomMoves` | The room creatures |
| `CitadelBossMoves` | The six fights (nine creatures: the Gate Warden is one of four) |
| `CitadelMoveShared` | Moves several of them make: grab, boulder, leap, lunge, flank, turning blow, volley, blink, combination, wave, rain, rings |
| `CitadelMoveKit` | Tools: choosing, places, things shown, warnings, blows |
| `CitadelMoveRooms` | The rooms' corners, copied from the Hollow Crown's `CitadelHostiles`, and the bosses' places from `CitadelFights` |

**If a guarded room is added or its corners change in the Hollow Crown, change `CitadelMoveRooms` too.** A room it does not know is held by walls, floor and sight only.

## Room creatures

| Creature | Moves | Between moves |
|---|---|---|
| Mutant Zombie | Grabs, holds 1.3 s, throws up to 8 blocks; throws a piece of the floor at whoever stands more than 2 blocks higher or 7 blocks off; turning blow | - |
| Mutant Skeleton | Springs back, fan of five bones, then a second fan at somebody else: Bleed | Keeps 11 blocks away |
| Mutant Enderman | Three blocks of end stone, each at another hunter; blinks behind whoever stands back; grabs and throws; turning blow. Unmoored | - |
| Mutant Creeper | Leaps up to 15 blocks; the blast (3.4 blocks and a splash) throws 7 blocks and breaks nothing | - |
| Haunted Guard | Shield charge up to 9 blocks, throws 5 | Stands between the hunter and the nearest of the others. Whoever is behind its shield takes half of what comes through it; not while it is staggered, nor another guard |
| Beheaded Knight | 12-block lunge: Bleed; throws its head, which comes back and can strike again | Circles at 5 blocks |
| Haunted Knight | Alone or in front: a lunge. The second of a pair: runs round and strikes from behind. Rot | The second keeps to the side its mate is not on |
| Resurrected Knight | Leaping slam, 3 blocks and a splash: Rot; turning blow | - |
| Guard, Knight's Armour | Two wide sweeps, the second with Dent, then a step back | The second keeps beside the first |
| Wandering Eye | Thin lines to every hunter it sees; after 1.3 s the one who moved least is chosen; the beam holds still 0.35 s before it fires. Unmoored | Keeps 13 blocks away |
| Fractured | Runs round and strikes twice, or two sidesteps and a dash through: Bleed | Circles at 4 blocks; rests less than the others |
| Draugr | Runs round, strikes twice, springs away: Rot | Comes at an angle, each from its own side |
| Elite Draugr | Throws one axe, then one at somebody else: Bleed | - |
| Royal Draugr | Horn: all the others it can see go for one hunter for 5 s, a little faster; that hunter is marked red. Otherwise the two sweeps, with Rot | - |
| Amethyst Crab | Pincer grab and throw; a line of seven crystals out of the floor, then another line at somebody else; turning blow | - |

## The six bosses

All: whoever stays behind one for 2 seconds gets a turning blow (warned 0.7 s; 8 blocks). Whoever stands 8 blocks or more away is the target of 65% of the moves.
Near ones get **rings**: a wide blow (4 to 5 blocks, splash) after 1.1 s, then two or three rings going out. A ring can be jumped, or avoided by standing inside or outside it.

Since 2026-12-27 the Ferrous Wroughtnaut and Ignis no longer stand at the Citadel (owner: "remove him and ignis from the cirtadel jsut do the plant for the river"): the Void Blossom bars the causeway from west, east and south, the Frostmaw from the north. Their moves stay in the code, for wherever else they are met.

| Boss | For whoever stands back | Besides rings | Wound |
|---|---|---|---|
| Ferrous Wroughtnaut | Iron breaks out of the floor in two lines | - | Dent |
| Frostmaw | Three lumps of ice | Grabs and throws | Frost |
| Ignis | Fire under your feet four times; leap | - | Burn |
| Void Blossom | Thorns under your feet five times; two lines of thorns. It never moves | - | Venom |
| Possessed Paladin | Swords from above, four times; 15-block charge | - | Rot |
| Aptrgangr | Two great slabs; a line of graves | Grabs and throws | Rot |
| Fractured Apostle | Two fans of seven shards; blinks behind you | - | Bleed |
| Withered Abomination | Two blackstone boulders; leap | - | Rot |
| Maledictus | Tridents from above, five times; leap; two lines | Grabs and throws | Rot |

## Rules in the code
- A move begins only when the creature is not in an attack of its own mod's making and is awake (asked through its mod's own words: `getAttackState`, `getAnimationTick`, `isActive` and so on).
- While a move lasts its walking, looking and jumping goals rest. They come back when it ends or is broken off, and what it had in the air or on the floor goes with it. No gravity, invisibility or attribute is ever changed.
- Every step, dash, leap and blink needs floor, room for the body and a place inside its room. One that was lured out may only move nearer to it.
- Areas do not reach through walls.
- Blocks, bones, axes and heads that are shown are never saved with the world and vanish by themselves.

## Choices the owner may change
- A room creature's parryable blow always does at least its rank's full blow (that is how `CitadelSpoils.blow` works), so the first of two quick strikes is as strong as the second.
- Bosses' boulders cannot be parried, only avoided; room creatures' can.
- The Haunted Guard's cover is half. Bosses begin a move every 3 to 5.5 s, room creatures every 4.5 to 8 s (Fractured 3.5 to 6), and at most a third of a group at once (`MobJobs`).
- Guests on the descent's floors keep their general job; only creatures in the Citadel's own rooms have these.

## Found in shared code, not changed
- `CitadelSpoils.raised` lifts a small part of a blow from the three Legendary Monsters bosses (Paladin, Apostle, Abomination) as if it were one of their mod's fixed numbers: a splash of 25% from `Fight.burst` or `Hurled` can come out at up to 160%. The moves here avoid it (never below half a blow). `JobBoss` and anything else that uses `Fight.burst` for those three will meet it. A way out: leave `amount` alone in `blow` when the source has no direct entity or a `Hurled`, as the room creatures' branch does.
