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
| `chapter3` `chapter4` `chapter5` | the same | @@345@@ |
| `ash`: wall of fog and chapter 6 | real land, a real hunter | every step leads to the next. **Vael fought for real:** 27,000 health, 73 seconds |
| `castle`: chapter 7 | the same, level 95 | **all six lords of the Citadel fought for real,** 24 to 88 seconds each (the last one's end is taken from the game's own message, the robot did not note it); every fall is noticed by itself and the road goes on |
| a real death before the castle | | one wakes at the last fire, on the same step |
| `bell`: chapter 8 | the same, level 160 on the floors as Solo Leveling's own trial has it | **floors 1, 5, 10, 12, 15, 18, 19 and 20 fought for real,** 2½ to 6 minutes each; way home, bell and last supper played to the end of the story |

**Fought for real** means: the robot strikes real blows with plain gear of that level and no skills, never dodges, and cannot die: a blow that would have felled it is counted instead (the second lord did it 23 times, the others 1 to 7 times). On the floors, `DeepTrial` takes shares of a guard's health with each blow.

**Only counted as won:** the floors between those eight (`Floors.setCleared`), and whatever chapters 1 to 5 would have left behind (the words of one way through: `words=work`; `town` and `walk` were not played in the pack).

**The wall of fog:** @@WALL@@ The step itself gives the levels up to 85 that are still missing when one stands before it, so nobody is stuck there.

**The old ending and ours:** the floors stay silent, our people wait at the lift, and nothing of ours opens before the hunter is in the open again. One thing crosses: the System's own box ("All 20 floors are quiet") waits behind level-ups and quests in its queue and came up two minutes late, in the town, while the bell was to be rung.

## What broke, and is mended

| What was seen | Why | Mended in |
|---|---|---|
| **No title card was shown, "CHAPTER ONE" and all the rest** | each HUD layer lies 200 further to the front, and the game sees no further than the last one; the card went a fixed 600 forward and was out of sight behind the eye. With few mods nobody can notice | `GoalHud.above`, used by the card and by the blackouts |
| The goal line stood in the middle of Solo Leveling's own boxes: a hunt, a gate, the Descent's floor | both begin a third down the screen under the minimap | `GoalHud.top`: the goal goes under that column. Needs one field in Solo Leveling (`CombatHud.leftBottom`); without it the line stands where it did |
| The arm, with a guide book in it, hung in the opening scene on the cart | a mod that draws arms itself does not ask the event that hides them; a new world of the pack starts with six guide books in the bar | `ScenesClient` turns the hand off while the screen is bare; `Chapter1` picks an empty place in the bar |
| Skeletons, creepers and a dozen kinds of other mods stood in Threescore, on the cart's road and in the Pit | they spawn in any dark | `places/Quiet`: nothing hostile comes up by itself within 56 blocks of a place of chapters 1 to 5. The land between, and everything behind the wall of fog, keeps its monsters |

Edits to files of the chapters, all tiny: `scenes/Chapter1.java` (the empty hand), `client/GoalHud.java`, `client/ScenesClient.java`. Shared: `campaign/build.gradle` (the run `packTrialClient`), `src/.../client/CombatHud.java` (one field).

## What collides and is not ours to mend

- **"Punchy Moves: a new version is out, Update Now"** lies over the top right corner whenever a screen is open, and every talk is one. It goes with a click on "Ignore", or when that mod is updated.
- **"Cascades: 0"** in the top left corner: a line of the mod Particular. The minimap hides it; while the HUD is bare, in talks and in the journal it is there to read.
- **Gates and hunts of the System open anywhere,** in the castle during a scene too ("A RANK S GATE has opened, 58 blocks south"). Nothing of the story broke on it. Open question: should they wait while a scene plays?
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
| Threescore, the Pit, without shaders | 34 to 132 | 6 to 43 |
| the same with the pack's shaders | 25 to 125, in the town 55 to 90 | 11 to 64 |
| chapters 6 and 7, fights included | 60 to 170 | 20 to 45 |
| the floors | 40 to 90 | 13 to 33 |

The server needs 8 to 20 ms for a tick in most scenes and up to 45 in the fullest ones on fresh land (50 are allowed); far more only while land or places are being made, with single stops of 10 seconds and more then. The heap stays under the 8 GB, the whole game takes about 13 to 14.5 GB of committed memory on real land, 15.2 to 15.4 with shaders, 9 to 11.5 on the flat test fields. Building the places on fresh land takes long and holds the game while it does: the town 180 s, its road 30 s, the Pit 20 s, the camp 130 s; Emptyfold is made piece by piece beside the game in 250 s. So the land has to come ready made.

## For whoever repeats this
- The test's hunter is no real player and has no line to a client; AppleSkin asks for it on every tick and the server fell. `client/PackTrial.wired` gives it one that leads nowhere.
- Sinytra Connector does not find the unchanged game in a development run and takes everything down with it. `setup` copies that jar from the launcher, `build.gradle` names it.
- The pack needs the shared slot `a` and 14 GB free, and waits while the owner plays.

## Open
- Nobody has looked at all this with human eyes and hands: how the combat of the pack feels in our fights, and whether the lords of the Citadel, other mods' bosses, are too quick to fall at level 95.
- Gates and hunts during scenes (above), and the System's box after the last floor.
- Chapters 2 to 5 were played in the pack on flat ground only, not in their real places.
- The ways `town` and `walk` through chapters 6 to 8 in the pack; a second player; Essential and Dynamic FPS.
- Places built by the chapters hold the game while they are made; whoever makes the finished map must do it once.
