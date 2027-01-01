# The campaign in the whole pack

Tried on 1 January 2027 by the builder `campaign-pack`: the campaign, Solo Leveling 2.93.3 and Hollow Crown 0.21.1 as built from this branch, in a copy of Hunter-Pack-1.21.1 (309 mods) under `campaign/run/pack`. Nothing was installed. Repeat all of it, or one part, with `bash campaign/tools/pack-trial.sh` (its first lines say how).

Left out of the copy: **Essential** (loads more of itself and asks for its terms) and **Dynamic FPS** (slows a window that is not in front). Both are in the owner's game and were therefore not tried.

## What was played

@@PLAYED@@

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

## Memory and frame rate
@@MEM@@

## For whoever repeats this
- The test's hunter is no real player and has no line to a client; AppleSkin asks for it on every tick and the server fell. `client/PackTrial.wired` gives it one that leads nowhere.
- Sinytra Connector does not find the unchanged game in a development run and takes everything down with it. `setup` copies that jar from the launcher, `build.gradle` names it.
- The pack needs the shared slot `a` and 14 GB free, and waits while the owner plays.

## Open
@@OPEN@@
