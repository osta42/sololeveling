# Are the fights fair?

Measured and tuned 2027-01-01, chapters 1 to 5. Every number here comes from a **simulated** hunter. It is an estimate of a person, not a person: it can say that a fight is far too hard or over in a quarter of a minute, not that it feels right. Nobody has played these fights by hand since.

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
- Level as the story gives it at that step; an iron sword, Sharpness 3 from the Weigher on; no armour; eight loaves, eaten when health is low. **No class and no skills.** That makes the hunter weaker than most real ones from level 40 on.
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
- **Classes and skills.** A hunter with a class does more than this one. Against the bosses single blows are capped, so the duel stays a duel, but many small hits in an opening will end fights sooner than the table says.
- **Bow, staff, shield** and armour are not measured. The axe was tried on Ruddock alone (5 runs a hand) and came out about like the sword.
- **The hands are guesses.** Reaction times are in the range people have; how often a sign is missed is not measured on anybody.
- **Lag.** On a server every sign is shorter by the way to it and back.
- The hunter glides between the storeys of the lofts, and sees through smoke, dust and the dark of the Lodger's last part.
- Leaving the game in the middle of Ruddock, the Lodger or Motley still begins that fight from its first part.
- **Aiming ahead.** Ruddock's slate and two blows of chapters 3 and 5 aim by the hunter's speed as the server knows it; for real players that is next to nothing, so they probably fall where one stands. Not tried with a real one.
- Chapters 6 to 8 are not measured. Their falls are counted for the easing already; their blows would have to ask `Ease.blow`.
