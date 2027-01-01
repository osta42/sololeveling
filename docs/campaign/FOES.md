# Ruddock's people: how they fight, and how to use them

Built 2027-01-01 in `campaign/`: package `foes/`, `client/Foe*`, `client/FoesClient.java`, `tools/FoeSkin.java`, talks `foe_*.json`. Chapter 1, scenes 2, 7 and 8. Every choice is Claude's until the owner changes it.

## What holds for all of them
- **Nobody dies.** A beaten toll man sits down, says what he has lost, and runs; in the Pit he stays lying there. Ruddock has said so himself: his men came home "without their teeth".
- **Each blow shows itself first,** with a glint and a scrape a third of a second before it lands, as Ruddock's does. What is learned here opens his fight.
- **Two never strike at once:** at least a second and a half lies between the blows of two different men.
- Blows take a share of the hunter's whole health, so they weigh the same at level 1 and at level 9. Full armour takes 35% off.
- **Tess** wears them down by 6% a hit (the Weigher 0.6%) and never lands the last one.
- **Falling costs no progress.** The hunter wakes at a place the fight names, whole. Who is beaten stays beaten, and the one who did it keeps his wounds. The Weigher goes back to the half he was in.

## Who they are
| Kind | Known by | What he teaches | How |
|---|---|---|---|
| `toll_sword` | Bald, bare arms, apron, cleaver | **Step aside** | Both arms over his head, 1.3 s; his line is fixed in the last 0.35 s. Missed, his blade sticks in the ground for 1.8 s and he takes half as much again |
| `toll_shield` | Iron hat, somebody's front door, number 16 | **Break his guard** | From the front nothing gets through, but the fourth blow breaks his guard for 2.5 s (1.7 times the damage). He turns slowly: from behind everything lands |
| `toll_waiter` | Thin, hood, cloth over his mouth | **Parry** | Slips every blow and answers it 1.1 s later with one straight thrust. Parried he stands open for 2.5 s. Dodged, for a good half second. Left alone for four seconds he strikes first |
| `toll_cold` | Everything he owns worn at once, lantern on a pole, red nose | **Look first, there are three ways** | See below |
| `toll_overseer` | Tall hat, whistle, one eyeglass | | Hardly fights. Without him nobody whistles |
| `weigher` | As wide as two, a steelyard three blocks long | **Jump** | See below |

What they take of a whole health bar: cleaver 26%, door 12%, club 16%, thrust 24%, the Weigher's blow 34%, his ring 20%, his sweep 24%.

## The Weigher
Level 9, about 260 health, a bar on the screen. He heaves the beam over his head (1.5 s) and brings it down: a ring of sparks and thrown earth runs 11 blocks along the ground at about 8 blocks a second. One jumps it; it cannot be parried, as it is nobody's blade. Close by he also sweeps (can be parried). **After every third blow he leans on the beam for three seconds** and takes 1.6 times the damage. Below half he strikes twice running, and two rings are on their way at once. No blow takes more than 12% of him.

## The man with the cold
He sneezes every 20 seconds, a second's "ah... ah..." before it, and then sees nothing for two and a half.

| Way | How | `foes.cold` | What one gets |
|---|---|---|---|
| Talk | He speaks first when he sees somebody. Soup (any) or two kind questions | `friend` | `foes.drain=known`; a warning six seconds before every whistle in the Pit |
| Sneak | Past him while he sneezes | `sneaked` | The keys, and his coat |
| Fight | Asked for, or by walking past him to his face | `beaten` | The keys |

Crouched he notices one only from 7 blocks instead of 11. All three pay the same. **The keys** open the chain in the shed at once. **The coat,** worn, makes guards see only 60% as far.

## The Pit's guards
- **Posts:** `pit.guard.1` and on, in pairs (1 and 2, 3 and 4). Every second pair of posts stands empty. **At the whistle all move on by one pair,** 65 seconds from one whistle to the next, so the empty half is always known.
- **Sight:** 18 blocks, about 130 degrees, never through walls. Crouched half as far, in the dark 60%, in the coat 60%; these multiply. Over his head a "?" grows from grey to gold, then "!". Going by within two blocks upright is heard.
- **Unsure,** he stops and looks. Out of sight again it fades. Sure, he shouts, and those within 12 blocks come.
- **From behind, unseen,** a blow counts three times and wakes nobody.
- **Out of sight for six seconds** in a fight, he gives up and goes back to his post.
- **Whistle after being seen:** three men from `pit.gate`, and they go where the hunter was last. Unseen: one, if a man is missing. Never more than three over the first number.
- **The overseer** (`pit.overseer`) sees 24 blocks. Seeing somebody he whistles at once. Beaten, the whistle and the newcomers stop.

## The shed
Ten on one chain at `pit.shed`. Hold use on any of them: three seconds, with the keys at once. Then they ask where to go:
- **Up the drain:** one after the other they run to `pit.drain`, each counted in `pit.freed`. But it is heard: the next whistle brings three.
- **Wait:** nobody hears it, but at every whistle one man is sent to look in. If he gets there they are on the chain again. Nobody is ever lost; one frees them again.

`pit.freed` in full: 10 from the shed, 11 when the Weigher is down (the cutters about the Pit lay down their tools), 1 for Marrit, which whoever frees her must add: `Foes.freed(hunter, 1)`.

## What it pays
**Always 900 in all,** whatever way one takes: each on the road 30, the man with the cold 50, a guard 30, the overseer 60, the Weigher 250, each person freed 10. It never goes over 900, so newcomers cannot be farmed. Whoever went unseen gets the rest at the end of the step `pit`.

## For other builders
| Call | What it does |
|---|---|
| `Foes.make(level, kind, spot)` and with a level at the end | One of them as a `Mob`, standing there, in no fight until struck |
| `Foes.road(hunter, wake)` | The three of scene 2 from `road.tollmen.1` to `.3`, one after the other. `wake`: where one comes to after a fall (behind the wheel) |
| `Foes.cold(hunter, spot)` | The man with the cold; does the rest himself |
| `Foes.weigher(hunter, spot)` | The Weigher; begins when the hunter is within 10 blocks |
| `Watch.begin(hunter)`, `Watch.end(hunter)` | Guards, overseer and whistle. Falls lead to `pit.wake`. Ends by itself once the story is at `ruddock` |
| `Shed.fill(hunter)` | The ten on the chain |
| `Foes.onWon("road" / "cold" / "weigher" / "overseer", hunter -> ...)` | Set in an `init`. Without one for the road, the step `tollmen` ends by itself |
| `Watch.onWhistle(hunter -> ...)`, `Watch.until(hunter)`, `Watch.noise(hunter)` | At each whistle; ticks to the next; something was heard |
| `Foes.freed(hunter, n)` | So many more are free |
| `Foes.wake(hunter, fight, at, talk, occasion)`, `Foes.noWake(hunter, fight)` | Switches waking instead of dying on and off, for any fight |
| `Shed.bodies = (level, number, spot) -> Mob` | Other bodies for the ten. Everything else goes by a mark on them, so any `Mob` will do |

**Story words:** `foes.cold` (friend, sneaked, beaten), `foes.drain` (known), `foes.weigher` (met, beaten), `foes.overseer` (beaten), `foes.shed` (chained, free, wait, going, gone), `pit.freed`, `foes.falls`, `foes.xp`; `foes.wake`, `foes.watch`, `foes.settled`, `foes.soup` are its own business. **Talk acts:** `foes.cold.soup`, `.friend`, `.fight`, `foes.shed.go`, `.wait`.

**What the Pit has to give:** at least eight `pit.guard` posts, in pairs that can be walked between; cover to crouch behind between them; flat ground of about 20 blocks for the Weigher; a way on foot from `pit.shed` to `pit.drain`.

## Bodies and pictures
Painted by `tools/FoeSkin.java` (its head says how), four dots to the unit, each on a sheet of its own. What holds them together: a small brass weight on the breast and slate dust to the knee.
- Test: `bash hollowcrown/tools/test-game.sh :campaign:runFieldServer -Pfield=foes`
- Pictures: `bash hollowcrown/tools/test-game.sh :campaign:runViewsClient -Pviews=foes`
