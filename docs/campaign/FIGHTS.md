# Are the fights fair?

Measured and tuned 2027-01-01: chapters 1 to 5 here, chapters 6 to 8 and what a class changes [further down](#chapters-6-to-8-and-what-a-class-changes-second-round-2027-01-01). Every number here comes from a **simulated** hunter. It is an estimate of a person, not a person: it can say that a fight is far too hard or over in a quarter of a minute, not that it feels right. Nobody has played these fights by hand since.

## What we aim at (the lead's choice; the owner can change it)

| Hand | An ordinary fight | A chapter's boss |
|---|---|---|
| Clumsy | gets through in the end | gets through in the end |
| Ordinary | first try, nearly always (8 of 10 or more) | within three tries, in 1.5 to 4 minutes |
| Good | first try | first try, mostly |

Falling never loses progress in the story. Fights get harder from chapter to chapter.

## How it is measured

`bash campaign/tools/fights.sh` (all), `... 4` (a chapter), `... 1ruddock 5bird` (single fights); `FIGHTS_RUNS=10` runs for each hand, `FIGHTS_WEAPON=axe`. Logs in `campaign/run/fights-<what>.txt`: lines with `ROW` are the table, `MORE` says what took how much health and how many signs were seen at all.

The hunter (`FightsHand.java`) walks, runs, jumps and falls by the game's own rules and strikes with the weapon's own speed. What makes it a person:

| | Clumsy | Ordinary | Good |
|---|---|---|---|
| Acts on a sign after | 0.5 s ± 0.15 | 0.4 s ± 0.1 | 0.33 s ± 0.07 |
| Notices a sign | 55% | 78% | 93% |
| A timed answer is off by | 0.2 s | 0.13 s | 0.08 s |
| Answers a blow by parry / dodge key / a step | 12 / 30 / 58% | 25 / 45 / 30% | 50 / 45 / 5% |
| Blows that land | 70% | 85% | 94% |
| Points spent | 60% | 85% | all |

- A sign met for the first time is noticed a third less often and answered half as badly again; the second time is in between. From behind it is noticed less, and while eating.
- Level as the story gives it at that step; an iron sword, Sharpness 3 from the Weigher on; no armour; eight loaves, eaten when health is low. **No class and no skills** in this first round (the second is further down). That makes the hunter weaker than most real ones from level 40 on.
- Three hands, ten runs each, each run with its own seed. With ten runs a result of 7 or 9 of 10 may be the same fight.

## Before and after

Tries: wins at the first try / within three / at all. Falls: the middle run, and the worst. Time: all fighting until it was won, falls included, the middle run. Before: 5 runs a hand, after: 10. A run was stopped after 15 falls or 25 minutes and then counts as not got through, so the times before are too short where that happened. Greer's first fall, where she stays her blade, is no lost try (before: it was counted as one). At the lamps nobody can fall; what one loses there are lamps.

| Fight | Hand | Before: tries | Falls | Time | After: tries | Falls | Time |
|---|---|---|---|---|---|---|---|
| 1 The road | clumsy | 4 / 5 / 5 of 5 | 0 (1) | 0:30 | 6 / 10 / 10 of 10 | 0 (1) | 0:37 |
|  | ordinary | 5 / 5 / 5 of 5 | 0 (0) | 0:23 | 10 / 10 / 10 of 10 | 0 (0) | 0:22 |
|  | good | 5 / 5 / 5 of 5 | 0 (0) | 0:20 | 10 / 10 / 10 of 10 | 0 (0) | 0:19 |
| 1 The man with the cold | clumsy | 5 / 5 / 5 of 5 | 0 (0) | 0:06 | 10 / 10 / 10 of 10 | 0 (0) | 0:06 |
|  | ordinary | 5 / 5 / 5 of 5 | 0 (0) | 0:05 | 10 / 10 / 10 of 10 | 0 (0) | 0:05 |
|  | good | 5 / 5 / 5 of 5 | 0 (0) | 0:04 | 10 / 10 / 10 of 10 | 0 (0) | 0:05 |
| 1 Two guards of the Pit | clumsy | 5 / 5 / 5 of 5 | 0 (0) | 0:18 | 10 / 10 / 10 of 10 | 0 (0) | 0:21 |
|  | ordinary | 5 / 5 / 5 of 5 | 0 (0) | 0:14 | 10 / 10 / 10 of 10 | 0 (0) | 0:14 |
|  | good | 5 / 5 / 5 of 5 | 0 (0) | 0:13 | 10 / 10 / 10 of 10 | 0 (0) | 0:13 |
| 1 The overseer and a waiter | clumsy | 5 / 5 / 5 of 5 | 0 (0) | 0:17 | 10 / 10 / 10 of 10 | 0 (0) | 0:20 |
|  | ordinary | 5 / 5 / 5 of 5 | 0 (0) | 0:13 | 10 / 10 / 10 of 10 | 0 (0) | 0:15 |
|  | good | 5 / 5 / 5 of 5 | 0 (0) | 0:12 | 10 / 10 / 10 of 10 | 0 (0) | 0:10 |
| **1 The Weigher** | clumsy | 0 / 3 / 4 of 5 | 2 (15) | 1:05 | 1 / 4 / 10 of 10 | 3 (6) | 1:17 |
|  | ordinary | 1 / 4 / 5 of 5 | 1 (3) | 0:38 | 4 / 10 / 10 of 10 | 1 (2) | 0:43 |
|  | good | 3 / 5 / 5 of 5 | 0 (1) | 0:26 | 8 / 10 / 10 of 10 | 0 (1) | 0:24 |
| **1 Ruddock** | clumsy | 0 / 0 / 0 of 5 | 15 (15) | 4:12 | 0 / 0 / 10 of 10 | 7 (10) | 3:56 |
|  | ordinary | 0 / 3 / 5 of 5 | 2 (7) | 1:14 | 1 / 8 / 10 of 10 | 1 (3) | 1:28 |
|  | good | 4 / 5 / 5 of 5 | 0 (1) | 0:32 | 10 / 10 / 10 of 10 | 0 (0) | 0:49 |
| **2 The Lodger** | clumsy | 0 / 0 / 0 of 5 | 15 (15) | 6:44 | 0 / 4 / 10 of 10 | 4 (10) | 4:57 |
|  | ordinary | 4 / 5 / 5 of 5 | 0 (1) | 1:44 | 8 / 10 / 10 of 10 | 0 (2) | 1:45 |
|  | good | 5 / 5 / 5 of 5 | 0 (0) | 0:50 | 10 / 10 / 10 of 10 | 0 (0) | 0:55 |
| 3 The lamps | clumsy | 5 / 5 / 5 of 5 | 0 (0) | 0:38 | 10 / 10 / 10 of 10 | 0 (0) | 2:29 |
|  | ordinary | 5 / 5 / 5 of 5 | 0 (0) | 0:39 | 10 / 10 / 10 of 10 | 0 (0) | 2:22 |
|  | good | 5 / 5 / 5 of 5 | 0 (0) | 0:39 | 10 / 10 / 10 of 10 | 0 (0) | 2:21 |
| 3 The lofts | clumsy | 5 / 5 / 5 of 5 | 0 (0) | 3:15 | 10 / 10 / 10 of 10 | 0 (0) | 3:01 |
|  | ordinary | 5 / 5 / 5 of 5 | 0 (0) | 2:07 | 10 / 10 / 10 of 10 | 0 (0) | 2:08 |
|  | good | 5 / 5 / 5 of 5 | 0 (0) | 1:39 | 10 / 10 / 10 of 10 | 0 (0) | 1:48 |
| **3 Motley** | clumsy | 0 / 0 / 3 of 5 | 9 (15) | 6:05 | 0 / 2 / 10 of 10 | 4 (5) | 2:44 |
|  | ordinary | 2 / 5 / 5 of 5 | 1 (2) | 1:20 | 2 / 9 / 10 of 10 | 1 (3) | 1:15 |
|  | good | 4 / 5 / 5 of 5 | 0 (1) | 0:34 | 6 / 10 / 10 of 10 | 0 (2) | 0:55 |
| 4 The clinkers | clumsy | 5 / 5 / 5 of 5 | 0 (0) | 0:34 | 10 / 10 / 10 of 10 | 0 (0) | 0:31 |
|  | ordinary | 5 / 5 / 5 of 5 | 0 (0) | 0:16 | 10 / 10 / 10 of 10 | 0 (0) | 0:17 |
|  | good | 5 / 5 / 5 of 5 | 0 (0) | 0:16 | 10 / 10 / 10 of 10 | 0 (0) | 0:17 |
| 4 The slag tips | clumsy | 5 / 5 / 5 of 5 | 0 (0) | 1:01 | 8 / 10 / 10 of 10 | 0 (1) | 1:05 |
|  | ordinary | 5 / 5 / 5 of 5 | 0 (0) | 0:44 | 10 / 10 / 10 of 10 | 0 (0) | 0:45 |
|  | good | 5 / 5 / 5 of 5 | 0 (0) | 0:43 | 10 / 10 / 10 of 10 | 0 (0) | 0:40 |
| **4 The Slagback** | clumsy | 3 / 5 / 5 of 5 | 0 (1) | 1:03 | 3 / 10 / 10 of 10 | 1 (1) | 1:25 |
|  | ordinary | 4 / 5 / 5 of 5 | 0 (1) | 0:54 | 7 / 10 / 10 of 10 | 0 (1) | 1:08 |
|  | good | 5 / 5 / 5 of 5 | 0 (0) | 0:45 | 10 / 10 / 10 of 10 | 0 (0) | 1:02 |
| **4 Greer** | clumsy | 2 / 5 / 5 of 5 | 1 (1) | 0:27 | 0 / 0 / 10 of 10 | 7 (8) | 4:32 |
|  | ordinary | 5 / 5 / 5 of 5 | 0 (0) | 0:16 | 3 / 8 / 10 of 10 | 2 (3) | 1:46 |
|  | good | 5 / 5 / 5 of 5 | 0 (0) | 0:13 | 10 / 10 / 10 of 10 | 0 (0) | 1:00 |
| **5 What answers** | clumsy | 0 / 0 / 0 of 5 | 15 (15) | 8:21 | 0 / 3 / 10 of 10 | 3 (6) | 3:32 |
|  | ordinary | 0 / 0 / 4 of 5 | 9 (15) | 7:07 | 2 / 9 / 10 of 10 | 1 (3) | 1:43 |
|  | good | 0 / 4 / 5 of 5 | 1 (3) | 2:46 | 5 / 10 / 10 of 10 | 1 (2) | 1:30 |

**Where the aim is not met:** a good hand wins against what answers at the first try in 5 runs of 10, not "mostly". Shorter than a minute and a half for an ordinary hand: Motley 1:15, the Slagback 1:08, and Ruddock by two seconds. A good hand needs about a minute for most bosses. The Weigher (0:43) is half way through his chapter and was not meant as its boss. Made longer by health alone they would only be duller, so they were left.

**Does it get harder?** By falls of an ordinary hand (the middle run): 1, 1, 0, 1, 0, 2, 1 for the seven bosses in the story's order. So hardly. Greer is the hardest, what answers a little easier than she is, and the Slagback and the Lodger are the easiest.

## What was wrong

- **The game crashed** when one of Ruddock's falling slates brought the hunter down, and it could have at Motley's clouds and waves: the fight cleared its list of hazards while it was going through it. Found by the first run, mended in both.
- **Ruddock's cut** showed itself for half a second and came whenever one stood near him. It is now 0.7 s.
- **The Lodger's blow from behind** left 0.75 s to hear it, turn round and see it. A slow hand could never learn the one thing the fight teaches. Now 1.1 s.
- **The lamps** could not be defended: all moths came at once and put a lamp out the moment they reached it, and every lamp lost made the next wave bigger. All hands lost about the same, some twenty. Now they come one after the other and go round the lamp for three seconds first. Lost on average: clumsy 11, ordinary 6, good 4.
- **Greer's duel** was over in a quarter of a minute, as blows landed just as well with her guard up. She is now beaten in her openings.
- **What answers** took a clumsy hand apart, and mostly an ordinary one: its kick left 0.35 s after it had chosen its spot, and its openings were worth little.

## What was changed

All in `campaign/`; Solo Leveling's classes and the rest of the pack are untouched.

| Fight | Change |
|---|---|
| All | **Quiet easing** (`Ease.java`): after the third fall in one step every blow there takes 13% less, with each further fall 13% less again, 65% at most. Nothing on the screen says so. Gone with the next step |
| Ruddock, the Lodger, Motley | The part that was reached stays reached after a fall, as it already did with the Weigher, Greer and what answers |
| Ruddock | Cut 10 to 14 ticks and 17 to 15%, slate 40 to 36%; blows on him count 0.4 while his guard is up (1.4 open, as before) |
| The Lodger | Sign of the blow from behind 15 to 22 ticks, 34 to 30% |
| The lamps | One moth after the other; three seconds round the lamp; lamps lost add two moths at most |
| Motley | Cloud fills for 38 ticks, not 30, and takes 20%, not 26; wave 18 to 15%, fire 20 to 18%, swoop 22 to 19%. One blow takes 2.4% of it in the air, 4% on the floor or at the vat (was 7% always) |
| The Slagback | One blow into its back 3 to 1.6% |
| Greer | One blow 0.6% while her guard is up (was 6.3), 4% in an opening (was 8.5). In return her signs are longer (cut 9 to 11 ticks, lunge 17 to 20, in the last part 12 to 16) and her blows lighter (lunge 27 to 22%, cut 13 to 11, late cut 20 to 17) |
| What answers | The foot comes down 13 ticks after it has chosen its spot (was 7), the beak 16 (was 10); kick 28 to 22%, beak 42 to 30, run 45 to 36, stamp 50 to 36. One opening is worth 19% (was 11), one blow in it 3.8% (was 1.8), and no more, however fast one strikes |

Left alone: the toll men, the Pit's guards, the overseer, the Weigher, the lofts, the clinkers and the slag tips.

## What is still unknown

- **Whether any of it is fun, or reads well.** Only somebody playing can say.
- **Classes and skills** were not in this first table; see the second round below.
- **Bow, staff, shield** and armour are not measured. The axe was tried on Ruddock alone (5 runs a hand) and came out about like the sword.
- **The hands are guesses.** Reaction times are in the range people have; how often a sign is missed is not measured on anybody.
- **Lag.** On a server every sign is shorter by the way to it and back.
- The hunter glides between the storeys of the lofts, and sees through smoke, dust and the dark of the Lodger's last part.
- Leaving the game in the middle of Ruddock, the Lodger or Motley keeps the part that was reached since the second round.
- **Aiming ahead.** Ruddock's slate and two blows of chapters 3 and 5 aim by the hunter's speed as the server knows it; for real players that is next to nothing, so they probably fall where one stands. Not tried with a real one.
- Chapters 6 to 8: see the second round below. In the castle's rooms, with what else stands there, nobody has fought them this way; nor as Mage or Ranger, nor with the four potions.

# Chapters 6 to 8, and what a class changes (second round, 2027-01-01)

Still a simulated hunter, still an estimate. The Lord in the dunes, the castle's six and the eight floors the story needs were made for a group by the other two mods. Until now only a robot that cannot die had fought them.

## What the hunter owns (assumed)

The story gives no gear after chapter 2, four strong potions before the last rooms of the castle (not used in the measuring), and the class trial in the lofts at level 40, which may be refused. So two hunters:

| | Well equipped ("full") | Plain |
|---|---|---|
| Chapters 1 and 2 | leather, then iron; iron sword | iron sword, no armour |
| 3 | iron, Protection 2; iron sword, Sharpness 3; class from Motley on | iron sword, Sharpness 3, no armour, no class |
| 4 and 5 | diamond, Protection 2 to 3; diamond sword | the same |
| 6 and 7 | a whole A-rank set, as Solo Leveling's own balance makes it | diamond set and sword, no class |
| 8 | a whole S-rank set, as the castle's chests may hold | the same |
| Class | Berserker, Blade Dancer, Guardian in turn; their skills and the common ones, at most level 5 | none |

**That a player has found a whole A-rank set by the dunes is a guess,** and a generous one; the truth is somewhere between the two. Levels: 87 at Vael, 92 to 98 in the castle, 100 to 112 on the floors. Mage and Ranger are not modelled.

## How these were measured

`FIGHTS_KIT=full bash campaign/tools/fights.sh 6 7 8floor10` (jars are copied from the trial pack's folder, nothing is downloaded); `FIGHTS_ALONE=off` fights them as the mods made them.

- The real creatures with the pack's settings. The lords stand on a flat field, **not in their rooms**; the floors are whole. The scenes round the fights do not play.
- **The signs of these creatures are not read one by one.** There are some forty of them, from five mods. Whether a blow is answered is drawn from the same numbers as in chapters 1 to 5 (notices × a skill share; less at the first meetings; each answer costs breath and a moment without a blow). So these tables say how much a fight forgives, not whether a certain attack can be seen coming. They are rougher than the first ones.
- Four runs a hand well equipped, three plain. 3 of 4 and 4 of 4 may be the same fight.

## Before and after

"–": not got through within 15 falls or 25 minutes. A lord of the castle keeps its wounds when the hunter falls; Vael and the floors begin again whole.

### Before (well equipped, one run a hand)

| Fight | Clumsy | Ordinary | Good |
|---|---|---|---|
| Vael | – | 3 falls, 2:22 | 1 fall, 0:58 |
| The castle's six | – for five of them; the sixth 7 falls | 3 to 13 falls | 1 to 6 falls; 0:34 to 1:19 of fighting in all |
| Floor 1 | 6 falls, 12:44 | 1 fall, 4:27 | 1 fall, 3:25 |
| Floor 5 | – | – | 8 falls, 24:39 |
| Floor 10 | – | – | 6 falls, 9:41 |
| Floor 12 | – | – | not measured |
| Floor 15 | – | – | not measured |
| Floors 18, 19, 20 | not measured | not measured | not measured |

### Well equipped, after (4 runs a hand)

First try / within three / at all, falls: middle (worst), time of all tries together.

| Fight | Clumsy | Ordinary | Good |
|---|---|---|---|
| Vael | 1 / 1 / 4, 3 (4), 4:39 | 3 / 4 / 4, 0 (1), 2:23 | 4 / 4 / 4, 0 (0), 2:10 |
| Lord 0 | 0 / 1 / 4, 4 (4), 3:22 | 2 / 3 / 4, 1 (3), 2:59 | 3 / 4 / 4, 0 (2), 2:36 |
| Lord 1 | 0 / 1 / 4, 5 (5), 3:02 | 1 / 3 / 4, 2 (4), 3:08 | 3 / 4 / 4, 0 (1), 2:56 |
| Lord 2 | 0 / 0 / 4, 3 (3), 3:08 | 3 / 4 / 4, 0 (2), 2:55 | 4 / 4 / 4, 0 (0), 2:36 |
| Lord 3 | 0 / 1 / 4, 4 (4), 2:39 | 0 / 4 / 4, 1 (2), 2:46 | 4 / 4 / 4, 0 (0), 2:25 |
| Lord 4 | 0 / 1 / 4, 4 (5), 3:12 | 2 / 4 / 4, 1 (2), 2:51 | 3 / 4 / 4, 0 (1), 2:31 |
| Lord 5 | 0 / 1 / 4, 3 (4), 3:22 | 2 / 3 / 4, 1 (3), 2:58 | 4 / 4 / 4, 0 (0), 2:42 |
| Floor 1 | 0 / 4 / 4, 1 (2), 7:46 | 2 / 3 / 4, 1 (3), 3:08 | 4 / 4 / 4, 0 (0), 2:04 |
| Floor 5 | 0 / 4 / 4, 2 (2), 9:03 | 1 / 4 / 4, 1 (1), 6:30 | 3 / 4 / 4, 0 (1), 2:33 |
| Floor 10 | 1 / 2 / 4, 3 (4), 8:30 | 1 / 4 / 4, 1 (2), 5:26 | 4 / 4 / 4, 0 (0), 1:58 |
| Floor 12 | 0 / 4 / 4, 1 (2), 12:18 | 2 / 4 / 4, 1 (2), 8:04 | 4 / 4 / 4, 0 (0), 4:33 |
| Floor 15 | 0 / 4 / 4, 2 (2), 12:02 | 2 / 4 / 4, 1 (1), 7:52 | 4 / 4 / 4, 0 (0), 3:29 |
| Floor 18 | 4 / 4 / 4, 0 (0), 9:07 | 4 / 4 / 4, 0 (0), 5:40 | 4 / 4 / 4, 0 (0), 4:25 |
| Floor 19 | 3 / 4 / 4, 0 (1), 8:30 | 4 / 4 / 4, 0 (0), 4:49 | 4 / 4 / 4, 0 (0), 4:14 |
| Floor 20 | 0 / 0 / 4, 5 (5), 11:09 | 2 / 4 / 4, 2 (2), 5:27 | 3 / 4 / 4, 0 (1), 3:44 |

### Plain, after (3 runs a hand)

| Fight | Clumsy | Ordinary | Good |
|---|---|---|---|
| Vael | 0 / 0 / 3, 4 (4), 5:59 | 3 / 3 / 3, 0 (0), 1:56 | 3 / 3 / 3, 0 (0), 1:41 |
| Lord 0 | 0 / 0 / 3, 3 (3), 3:20 | 2 / 3 / 3, 0 (1), 2:13 | 3 / 3 / 3, 0 (0), 1:50 |
| Lord 1 | 0 / 0 / 3, 4 (4), 2:48 | 0 / 3 / 3, 2 (2), 2:25 | 2 / 3 / 3, 0 (1), 2:07 |
| Lord 2 | 0 / 0 / 3, 3 (3), 3:10 | 1 / 3 / 3, 1 (1), 2:32 | 3 / 3 / 3, 0 (0), 1:56 |
| Lord 3 | 0 / 0 / 3, 3 (3), 2:33 | 0 / 3 / 3, 2 (2), 2:15 | 3 / 3 / 3, 0 (0), 1:58 |
| Lord 4 | 0 / 0 / 3, 3 (3), 2:46 | 0 / 3 / 3, 1 (1), 2:17 | 3 / 3 / 3, 0 (0), 1:57 |
| Lord 5 | 0 / 1 / 3, 3 (3), 3:01 | 1 / 3 / 3, 1 (2), 2:26 | 3 / 3 / 3, 0 (0), 2:07 |
| Floor 1 | 0 / 0 / 3, 5 (6), 6:59 | 1 / 2 / 3, 2 (3), 5:52 | 2 / 3 / 3, 0 (1), 2:10 |
| Floor 5 | 0 / 0 / 3, 7 (7), 9:51 | 0 / 0 / 3, 4 (4), 10:22 | 1 / 3 / 3, 1 (2), 5:13 |
| Floor 10 | 0 / 0 / 3, 6 (7), 10:30 | 0 / 0 / 3, 3 (5), 8:14 | 2 / 3 / 3, 0 (1), 3:30 |
| Floor 12 | 0 / 0 / 3, 9 (9), 23:45 | 0 / 0 / 3, 5 (5), 15:26 | 0 / 0 / 3, 3 (3), 15:27 |
| Floor 15 | 0 / 0 / 3, 6 (6), 12:38 | 0 / 0 / 3, 3 (4), 13:43 | 3 / 3 / 3, 0 (0), 3:56 |
| Floor 18 | 0 / 0 / 3, 6 (6), 16:07 | 0 / 0 / 3, 3 (3), 12:14 | 2 / 3 / 3, 0 (1), 4:27 |
| Floor 19 | 0 / 0 / 3, 8 (8), 13:04 | 0 / 0 / 3, 4 (5), 9:10 | 0 / 2 / 3, 2 (4), 9:25 |
| Floor 20 | 0 / 0 / 3, 6 (6), 14:26 | 0 / 1 / 2, 6 (8), 11:52 | 3 / 3 / 3, 0 (0), 4:36 |

"Lord 0" to "Lord 5": the castle's six in the order of its rooms. The times of the lords hold all tries.

**What this says.** Well equipped the aim is met nearly everywhere: everybody gets through, a good hand mostly at the first try, an ordinary one within three (Lords 0, 1, 5 and floor 1: 3 of 4 runs). A fight a good hand wins at once takes 2 to 4½ minutes. **Not met:**

- **Plain, on the floors:** an ordinary hand needs 3 to 6 falls instead of two at most (one run of three on floor 20 was not won in 25 minutes), and floors 12 and 19 are hard for a good one too. Everybody else got through. Vael and the castle are fine plain.
- Floors 12, 15 and 18 take a clumsy hand 9 to 12 minutes well equipped, plain 13 to 24.
- On floor 20 the last part begins at 40% of his life, out of reach until he opens; that is where long runs are lost. It does not hang.
- Floors 18 and 19 are easier than 12 and 15 before them when well equipped. Not evened out.

## What was wrong

1. **The game stopped when somebody alone fell on a floor.** Solo Leveling goes through its list of players when a blow strikes everybody round a place (`Fight.burst`, used by some fifty of its files; loops like it also stand in `DeepBoss`, `HeadSurgeon` and `FirstPatient`); the Descent takes a hunter who falls to another world in the middle of it, and the list is no longer the same: `ConcurrentModificationException`, the game is gone. In the campaign it is kept from happening (`Alone.afterTick`). **Outside the campaign it is still there** and wants one line in Solo Leveling: go through a copy of the list (`List.copyOf(level.players())`).
2. **One blow in two was a whole life.** Lords killed the ordinary hand every 5 to 15 seconds, and died themselves in under a minute of fighting.
3. **A floor's elite may come Regenerating by chance** (1.5% of its life a second; bosses are kept from it, elites are not). On floor 5 that is about 3,400 a second, more than one hunter does: that floor could then not be won.
4. Falls in chapters 6 to 8 were not counted for the quiet easing, although this page said so. On the floors the Descent catches the fall before the story hears of it, so they are counted in `Alone.afterTick`.
5. **Greer could be thrown off her floor** by a heavy blow (Berserker) and stood in the yard below for good, where she does not fight.

## What was changed

| Where | Change |
|---|---|
| `Alone.java` | Only while the step of the story is in chapters 6 to 8, only alone (nobody else within 96 blocks), only for these creatures. Nothing is written into them; before, after and without the story they are as they were (checked with each lord) |
| Blows on the hunter | Weigh 12 to 75% of what they did, and no single one takes more than 12 to 35% of a life. The list is `RULES` |
| The hunter's blows | On long floors count up to 2.2 times. Against Vael and the lords whoever is faster than 4 or 5 minutes is slowed, the more the stronger they are; who strikes twice as hard is still a third sooner done |
| What one brings | The less class (half) and armour (half, full at 30 points) a hunter has, the less blows weigh and the more their own count: in diamond without a class 57% less and 5.7 times, with nothing at all 85% less and 8 times |
| Easing | From the third fall in a step on blows weigh 13% less each time, as before (65% at most), and here one's own count 70% more each time (eight falls at most) |
| Regenerating | Mends a tenth, alone |
| Motley, Greer | One blow counts up to a third less for a hunter with class and armour (`Ease.brings`); for a plain one nothing changed |
| Greer | Springs back onto her floor |
| Ruddock, the Lodger, Motley, what answers | Leaving the game in the middle keeps the part that was reached (`Ease.reach`) |

## Chapters 1 to 5 with class and armour

No boss falls over in seconds: one blow there is worth a share of its life at most. With class and iron or diamond, before the change: Motley 0:54 (ordinary hand), Greer 1:07, both at the first try every time; after it 1:08 and 1:22. The others were left as they are:

| Boss | Clumsy: tries, time | Ordinary | Good |
|---|---|---|---|
| The Weigher | 0 / 3 / 6 of 6, 1:13 | 3 / 6 / 6, 0:36 | 5 / 6 / 6, 0:25 |
| Ruddock | 0 / 0 / 6, 4:26 | 2 / 6 / 6, 1:26 | 5 / 6 / 6, 0:51 |
| The Lodger | 1 / 6 / 6, 3:04 | 6 / 6 / 6, 1:19 | 6 / 6 / 6, 1:01 |
| Motley (after) | 0 / 5 / 5 of 5, 1:55 | 5 / 5 / 5, 1:08 | 5 / 5 / 5, 1:01 |
| The Slagback | 6 / 6 / 6, 1:18 | 6 / 6 / 6, 1:12 | 6 / 6 / 6, 1:02 |
| Greer (after) | 4 / 5 / 5 of 5, 2:12 | 5 / 5 / 5, 1:22 | 5 / 5 / 5, 1:06 |
| What answers | 1 / 4 / 6 of 6, 3:47 | 3 / 6 / 6, 1:49 | 5 / 6 / 6, 1:31 |

**The climb is not even.** With a class and armour chapters 2 to 4 are easier than Ruddock in chapter 1; it goes up again from chapter 5. Left so: harder blows in the middle would hit the plain hunter.

