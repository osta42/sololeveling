# The campaign in the whole pack

Tried on 1 January 2027 by the builder `campaign-pack`: the campaign, Solo Leveling 2.93.3 and Hollow Crown 0.21.1 as built from this branch, in a copy of Hunter-Pack-1.21.1 (309 mods) under `campaign/run/pack`. Nothing was installed. Repeat all of it, or one part, with `bash campaign/tools/pack-trial.sh` (its first lines say how).

Left out of the copy: **Essential** (loads more of itself and asks for its terms) and **Dynamic FPS** (slows a window that is not in front). Both are in the owner's game and were therefore not tried.

## What was played

| Part | How | Result |
|---|---|---|
| Start | title screen after 2½ minutes, 309 mods | no crash, nothing of ours in the log as an error |
| `look`: chapter 1 on the real land of seed 3220, every mod's HUD | a real hunter, set from step to step; pictures without and with the pack's shaders | goal, parts, marks, talks, journal readable in both |
| `chapter1` | the chapter's own test, all three ways to end it, flat ground | **206 passed, 0 failed** |
| `chapter2` | the same | **108 passed, 0 failed** |
| `chapter3` | the same | **117 passed, 0 failed** |
| `chapter4` | the same, both ends | **98 passed, 0 failed** |
| `chapter5` | the same, all three ways | **40 passed, 0 failed** |
| `ash`: wall of fog and chapter 6 | real land, a real hunter | every step leads to the next. **Vael fought for real:** 27,000 health, 73 seconds |
| `castle`: chapter 7 | the same, level 95 | **all six lords of the Citadel fought for real,** 24 to 88 seconds each (the last one's end is taken from the game's own message, the robot did not note it); every fall is noticed by itself and the road goes on |
| a real death before the castle | | one wakes at the last fire, on the same step |
| `bell`: chapter 8 | the same, level 160 on the floors as Solo Leveling's own trial has it | **floors 1, 5, 10, 12, 15, 18, 19 and 20 fought for real,** 2½ to 6 minutes each; way home, bell and last supper played to the end of the story |
| `map`: the finished map (docs/campaign/MAP.md) | a real player set down at 16 places, then past the edge of the made land | see below |

**Fought for real** means: the robot strikes real blows with plain gear of that level and no skills, never dodges, and cannot die: a blow that would have felled it is counted instead (the second lord did it 23 times, the others 1 to 7 times). On the floors, `DeepTrial` takes shares of a guard's health with each blow.

**Only counted as won:** the floors between those eight (`Floors.setCleared`), and whatever chapters 1 to 5 would have left behind (the words of one way through: `words=work`; `town` and `walk` were not played in the pack).

**The wall of fog:** a hunter of level 80 ran at it for 17 seconds and was thrown back each time (4 blocks in, the other side is 50 further). Then the story gave the level, and the same hunter went through on foot. The step itself gives the levels up to 85 that are still missing when one stands before it, so nobody is stuck there.

**Fights of chapters 1 to 5 were harder here than they will be:** these runs were made before the change of 1 January that keeps Solo Leveling's wounds (fixed damage on top of blows measured in shares of health) away from the campaign's own creatures. The duel of chapter 4 took its clumsy test hunter 7 minutes and 7 falls, its good one 53 seconds.

**The old ending and ours:** the floors stay silent, our people wait at the lift, and nothing of ours opens before the hunter is in the open again. One thing crosses: the System's own box ("All 20 floors are quiet") waits behind level-ups and quests in its queue and came up two minutes late, in the town, while the bell was to be rung.

# The finished map in the whole pack

The copy tried is the map of 12:55 on 1 January, before the free spots at the yard and the camp; the pack opens it without a question. View distance 10 (the owner plays at 8). Every place stands where it should.

| Arriving at | Longest tick, ms | Middle tick, ms | Land newly made |
|---|---|---|---|
| the world itself, the cart | 2090 (once 12 s while it opens) | 70 | none |
| the town, the Pit | 111, 108 | 31, 27 | none |
| Emptyfold, Madder, the yard | 81, 243, 204 | 19 to 27 | none |
| the way to the camp, the camp | 250, 105 | 30 to 33 | none |
| chapter 6: edge, inn, street, shoal, foot | 1153, 80, 932, 43, 82 | 10 to 19 | 2, 2, 39, 32, 9 chunks |
| chapters 7 and 8: vale, before the castle, its hall | 68, 275, 130 | 16 to 22 | 5, 15, 30 chunks |
| the hill over the town | 126 | 19 | none |

- **The new land of chapters 6 to 8 lies 10 to 12 chunks off, in the corners of the view.** `MapMaker.land` makes that strip round (14 chunks to every side), and a view is square. Since then it is made square.
- **Tried again in the evening with the map as it is now** (free spots, square land): passed, no land newly made at any of the 16 places, 71 to 212 frames a second past the edges, the heap never over 6.2 of 8 GB. The numbers in the table are the older map's.
- **The seams cannot be found.** Past the edge of the made land the pack makes its own, with all its mods: at 14 edges round the five places, 3332 columns, the ground steps 0.35 blocks on average from old to new land and 0.38 between two columns inside the old; steps higher than 4 blocks are 1.3% and 2.0%. Measured in heights only; kinds of land and trees were seen in a few pictures, not compared.
- **Whoever leaves the made land waits for it:** single ticks of 1 to 4 seconds while it is made, 15 seconds once.
- **No monster stood within 40 blocks of the places of chapters 1 to 5**, by day. In the Ash and the castle there were some, as meant.
- In the land of chapters 6 to 8 Hollow Crown and Solo Leveling offer their own tasks on the right of the screen ("Clear ..."), to a hunter who stands near.

## What broke, and is mended

| What was seen | Why | Mended in |
|---|---|---|
| **No title card was shown, "CHAPTER ONE" and all the rest** | each HUD layer lies 200 further to the front, and the game sees no further than the last one; the card went a fixed 600 forward and was out of sight behind the eye. With few mods nobody can notice | `GoalHud.above`, used by the card and by the blackouts |
| The goal line stood in the middle of Solo Leveling's own boxes: a hunt, a gate, the Descent's floor | both begin a third down the screen under the minimap | `GoalHud.top`: the goal goes under that column. Needs one field in Solo Leveling (`CombatHud.leftBottom`); without it the line stands where it did |
| The arm, with a guide book in it, hung in the opening scene on the cart | a mod that draws arms itself does not ask the event that hides them; a new world of the pack starts with six guide books in the bar | `ScenesClient` turns the hand off while the screen is bare; `Chapter1` picks an empty place in the bar |
| Skeletons, creepers and a dozen kinds of other mods stood in Threescore, on the cart's road and in the Pit | they spawn in any dark | `places/Quiet`: nothing hostile comes up by itself within 56 blocks of a place of chapters 1 to 5. The land between, and everything behind the wall of fog, keeps its monsters |

Edits to files of others, all tiny: `scenes/Chapter1.java` (the empty hand), `client/GoalHud.java`, `client/ScenesClient.java`. Shared: `campaign/build.gradle` (the run `packTrialClient`), `src/.../client/CombatHud.java` (one field).

All four were seen mended in pictures of the pack.

## What collides and is not ours to mend

- **"Punchy Moves: a new version is out, Update Now"** lies over the top right corner whenever a screen is open, and every talk is one. It goes with a click on "Ignore", or when that mod is updated.
- **Six guide books** of other mods lie in the bar of every new hunter. **Settled 2027-01-01:** they go into the bag once, when chapter 1 begins.
- **"Cascades: 0"** in the top left corner: a line of the mod Particular. The minimap hides it; while the HUD is bare, in talks and in the journal it is there to read.
- **Gates and hunts of the System open anywhere,** in the castle during a scene too ("A RANK S GATE has opened, 58 blocks south"). Nothing of the story broke on it. **Settled 2027-01-01** (lead's choice, `places/Calls`): while the story goes on none is called within 72 blocks of its places, in a talk or while the screen is bare; it comes about ten seconds after. What is open already stays open.
- Advancements, daily quests and level-ups of the System come up during talks, at the top in the middle; they cover nothing of ours.
- A level tag and a health bar stand over story people one looks at (Ruddock as an equal: "Lv. 14, D").

## Keys
Journal **Home**: nobody else has it. Skip **Backspace**: only JEI has it too, and only inside recipe screens.

## The log
No mixin of ours failed, no model, texture or sound of ours is missing. The only complaints with our names are from the minimap ("Missing entity icon settings"), which it makes for every mod's creatures.

The game process died **while closing** in two of the runs (`home`, `chapter4`; code 0xC0000409), after the world was saved and after the test had given its result. Other runs closed cleanly. Why is not known, and nothing in the log names a mod.

## Memory and frame rate
Measured at 1600 × 900 with view distance 8 and `-Xmx8G`, on this PC, with another test game running beside it most of the time.

| | Frames a second | The slowest hundredth |
|---|---|---|
| Threescore, the Pit, without shaders | 34 to 132 | 6 to 51 |
| the same with the pack's shaders | 22 to 125, in the town 40 to 90 | 7 to 64 |
| the places on the finished map, view distance 10 | 25 to 98 | 7 to 36 |
| chapters 6 and 7, fights included | 60 to 170 | 20 to 45 |
| the floors | 40 to 90 | 13 to 33 |

The server needs 8 to 20 ms for a tick in most scenes and up to 45 in the fullest ones on fresh land (50 are allowed); far more only while land or places are being made, with single stops of 10 seconds and more then. The heap stays under the 8 GB, the whole game takes about 13 to 14.5 GB of committed memory on real land, 14.5 to 15.4 with shaders, 9 to 11.5 on the flat test fields. Building the places on fresh land takes long and holds the game while it does: the town 180 s, its road 30 s, the Pit 20 s, the camp 130 s; Emptyfold is made piece by piece beside the game in 250 s. So the land has to come ready made.

## For whoever repeats this
- The test's hunter is no real player and has no line to a client; AppleSkin asks for it on every tick and the server fell. `client/PackTrial.wired` gives it one that leads nowhere.
- Sinytra Connector does not find the unchanged game in a development run and takes everything down with it. `setup` copies that jar from the launcher, `build.gradle` names it.
- The pack needs the shared slot `a` and 14 GB free, and waits while the owner plays.

## Open
- Nobody has looked at all this with human eyes and hands: how the combat of the pack feels in our fights, and whether the lords of the Citadel, other mods' bosses, are too quick to fall at level 95.
- The System's box after the last floor.
- Chapters 2 to 5 were played in the pack on flat ground only, not in their real places.
- The ways `town` and `walk` through chapters 6 to 8 in the pack; a second player; Essential and Dynamic FPS.
- Chapters 3 to 5 once more with the milder wounds, (the map as it is made now has been visited, not played).
- The story played on the finished map in the whole pack: only its places were visited there.
