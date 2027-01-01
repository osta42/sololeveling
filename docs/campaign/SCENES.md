# Scenes: the stage, and chapter 1 on it

For whoever builds a scene next. Code: `campaign/src/main/java/com/huntercampaign/scenes/`, client: `client/Scene*`. Texts: `data/hunter_campaign/talk/scene_*.json`. What is **(kept back)** stands in SEALED.md only.

## How a scene is written

A scene is one step of the road (`steps/*.json`), written as a list of beats. The stage plays it for every hunter who is at that step.

```java
Scene s = Scene.of("toll").needs("town.square", "town.square"); // only played where that spot is built; a jump begins at the second
s.sky(1500L, 200, 23400L, 11500L);          // the sky goes on to 1500 in 200 ticks, unless it lies between the last two already
s.lead("tess", "town.square", 7.0);         // she walks ahead and waits for the hunter; over when both are there
s.say("tess", "scene_toll", "quiet");       // a line in passing, and time to read it
s.talk("tess", "scene_toll");               // a talk, waited for
s.until("use bag", p -> p.used("bag"));     // waits for the hunter: cannot be skipped, never runs out
s.done();                                   // XP, journal, next step
s.add();
```

| Beat | What |
|---|---|
| `mark(name)` | A safe point. Whoever leaves the game goes on at the last one, so what follows must set up all it needs |
| `act(p -> ...)` | At once. Also when skipped |
| `stand(p -> ...)` | At once, **and again when the scene goes on at a later mark**: goal line, lists, way marks, a wreck that lies there |
| `pause(ticks)`, `run(name, longest, start, over, end)` | For as long as it takes. `end` also runs when it was skipped, so put what must be true there |
| `until(name, over)` | Only the hunter can end it |
| `when("ruddock.end=work", w -> ...)` | Beats that are only played if the story holds this when they are reached |
| `bring`, `walk`, `send`, `lead`, `leave`, `look`, `hold`, `free` | People. Who: `tess`, any name of `people/Look`, `toll_man1`, `toll_man2`. `hold` takes a name of `people/Stance` |
| `say`, `talk(who, file)`, `talk(who, file, "word")` | The third form is a talk that must end in that word: whoever walks away can use the person, or come back, and go on |
| `aim(goal)`, `list(lines)`, `way(spots or "@who")` | Another goal line than the step's own; boxes under it (`Play.tick(i, done)`); the quiet mark |
| `card`, `dark(hold, fade)`, `bell(loud)`, `sound`, `sky`, `rain` | |

`Play p` is the running scene: `p.spot(name)`, `p.at(spot, near)`, `p.actor(who)`, `p.prop(entity, at, yaw)` (gone with the scene), `p.used(what)`, `p.give(stack)`, `p.notes` (forgotten with the scene), `p.story()` (kept), `p.closing` (undone when the scene is over or cut off), `p.bare(true)` (nothing on the screen but the world).

**A thing to be taken or used:** `p.prop(Thing.of(level, "sack", stack, "A sack of flour", Thing.BLOCK), at, yaw)`, then `s.until("use sack", p -> p.used("sack"))`. The beat's name must begin with `use` and the thing's name.

## What the stage promises

- **Never stuck.** Somebody who cannot walk there is set down there. Somebody missing is made. A spot that is not built is logged once and the scene goes on. A beat that throws is left behind.
- **Skip** (Backspace, can be changed): everything up to the next thing only the hunter can do. A talk that must end in an answer still asks.
- **Leaving the game** closes the scene (props, people, cart and light are cleaned up) and it goes on at the last mark. The mark is saved as the story word `scene.mark`.
- **The view is the hunter's.** No scene turns the camera; black lasts three seconds at most.
- **Falls.** `p.wake = spot` and nobody dies in this scene. The fights of `foes/` and Ruddock have wakes of their own.
- **Time** only goes forwards, glides, and only if the scene needs another hour. In field tests the sky keeps a time of its own (`Sky.hour`), so tests that share a world do not feel it.
- Talk nodes without an answer ("me", "nothing", "in", "enormous", "go", "wait") close by themselves after three seconds.

## Trying things

- `/campaign field`: a bare field with every spot of chapter 1, here. `/campaign start`: the story from its beginning.
- `/campaign play STEP [MARK]`: to that step, at that mark, standing where it begins. `/campaign skip`.
- Test: `bash hollowcrown/tools/test-game.sh :campaign:runFieldServer -Pfield=scenes`: the whole chapter three times, once for each answer of scene 10, each with other ways, falls, skipping, leaving and side stories.
- The same three times in the real town, road and Pit: `-Pfield=scenesreal` on flat ground; on the real land of seed 3220 `:campaign:runViewsClient -Pviews=scenesland -Pdir=land` (about 12 minutes; `campaign/run/land` needs the land mods and their config), with a picture at every beat in `campaign/run/land/screenshots/land-*.png`. There the hunter looks for a way on foot block by block (`ScenesFeet`); a place without one is a fault, and so is anybody who has to be set down because they found none.
- The guards of the Pit: `-Pfield=sceneswatch` measures how long they walk from post to post (`PitWatch`). Its first part also runs in `scenesreal`.
- Pictures: `:campaign:runViewsClient -Pviews=scenes`, in `campaign/run/views/screenshots/scene-*.png`.

A new hunter in a world where `road.cart` is built starts at scene 1 by themselves.

## Chapter 1: choices made (all can be changed)

- **The cart** is put together from the game's own blocks (boards, wool, a lantern). It slows down while Tess still talks, so the talk is never cut off by the road. The hunter sits beside her and looks about freely; nobody can get down. Esc out of the talk counts as saying nothing.
- **Light at night:** the cart's lantern hangs in sight of the bench, and after the fall it lies burning by the load. Light a scene puts in the air goes when the scene does (`glow`).
- **The first window** is the scene's own (`Scenes.greet`): three lines, six seconds, nothing to press.
- **The System's own guide line waits** while the story runs (raids and fog would be a second goal). Where it stood is kept in the word `scene.guide` and given back when the chapter is over (`Stage.guide`).
- **Nobody else in the same test game:** run `-Pfield=scenes` alone; the people test takes the same named people.
- **The System keeps still until scene 2.** Its greeting, the daily quest box and the bars are off the screen during the ride, and come when the hunter gets up in the ditch.
- **Five weapons:** sword, axe, bow with 48 arrows, staff, shield with a short blade. Taking one takes the others away. The staff is the pack's novice wand if the spell mod is there.
- **The real places.** The cart and the wreck are the road's own blocks: the cart of blocks goes when the hunter sits down in the one that moves, and the wreck comes when they wake in the ditch. Where the road runs is read off its trodden blocks (`Others.trace`), so it may be laid anew. Twelve chimneys and the long table stand from scene 11 on (`Others.grown`).
- **Waking in the ditch,** the hunter looks wherever there is most to see towards Tess and the road, never at the bank in front of them (`Chapter1.wakes`).
- **Snow or rain:** the land where the story begins is cold, so it snows there. No line of ours says which of the two falls.
- **Walking in a scene:** people plan farther than in the field. Who gets stuck on a sill steps off it; only after five seconds without getting on are they set down where they were to go (`Cast.SET_DOWN` tells the test).
- **The bed:** the real post house has only a frame, so Tess also gives a bed there, and the list gets a fifth line. Fire and light count only in the same room, so a neighbour's hearth does not tick a box.
- **Marrit** comes out of her cage by herself as soon as the last bar is gone, and mends the weapon beside its door. If a fight cuts her talk off, she begins again when the hunter stands by her for seven seconds.
- **The post house** is ready with a door, a roof over the bed and a block round it, a light, a fire (campfire, furnace, hearth) and a bed. How it looks is the builder's own business. Tess gives a stone axe and a stone pickaxe.
- **Midnight comes by itself** once the hunter stands at the post (13 seconds of sky). Nobody has to wait or sleep.
- **Bell post, answers:** what it is like (low, sad, calling) only changes what Osbert says.
- **The Pit:** four boxes in any order: the ten in the shed, Marrit, the Weigher, the ledger. The ledger is for after the Weigher. Marrit repairs the weapon and puts Sharpness III (bows: Power III) on it.
- **Scene 10:** they speak one after the other, and can be heard again before deciding. *Works it off:* the widow leaves, two toll men stand at the gate. *The town judges:* the widow stays. *Walks:* he says a little of the road, and gives his map with Emptyfold on it.
- **The table:** thirteen people, a tune of our own on note blocks, Marrit asleep. Nobody mentions the twelve chimneys; the word is `town.chimneys=12`.
- **The last picture** waits until the hunter has looked at her for a second and a half, or twenty seconds.

**Side stories** (open from scene 5 on; a small gold mark over whoever has something; one dim line under the goal):

| | Words | Pays |
|---|---|---|
| The wrong map (Posy) | `side.map` = 1, back, done; `side.maps` = places seen | 25 XP and a find at each, 75 at the end, her map of the town |
| A pot worth stealing (the cook) | `side.pot` = asked, badger or tell, then `done.badger`, `done.told`, `done.quiet` | 120 XP, food. Telling or not pays the same |
| Letters not sent (Ivo's bag) | `side.letters` = open, done; `side.letter.NAME` = given, kept | 20 XP each, given or kept, 50 at the end |

Places for them can be set by the builders: `side.map.1` to `.3`, `side.pot`. Without them they lie on the nearest open ground to the hill, the street's end, the bend and the back of the inn; where that was is kept (`side.at.1` to `.3`, `side.at.pot`).
