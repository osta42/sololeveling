# The people who do not fight

Built 2027-01-01, package `people/`, drawn by `client/PeopleRender.java`. Every choice is Claude's until the owner changes it.

## Who there is
| Name in code | Who | To be known by |
|---|---|---|
| `osbert` | Osbert Tull, 74, bell-ringer, deaf | Bald, white tufts, big nose, faded plum livery with two rows of bright brass, white stockings, a cloth in his hand |
| `marrit` | Marrit Cobb, smith | Broad, bare arms, rust-red kerchief, burnt leather apron, hammer |
| `greer` | Greer Averill | Long pale grey riding coat with a short cape, dark hat with a heron's feather, sabre. Smiles |
| `ansel` | The widow Ansel | All in black, grey shawl, a basket of herbs |
| `posy` | Posy, 8 | Two ginger braids that stick out, mustard dress, boots too large, a rolled map under her arm, ink to the wrists |
| `cook` | The cook | The belly, the white cap, the moustache, the ladle |
| `folk1` to `folk12` | The nine chimneys: thatcher, washerwoman, goatherd, Old Nan, baker, schoolmistress, baker's boy, little girl with a doll, ferryman without a ferry, one-armed gatekeeper, young mother with her baby, sexton | Each has a hat, tool, height or colour of their own |
| `folk13` to `folk22` | Home from the Pit: slate splitter, crane woman, carpenter, two twins, tailor, weaver, thatcher's girl, water boy, old clerk | The same |

Few names, as the outline wants: the townspeople are called by what they do. Children: Posy, `folk7`, `folk8`, `folk21`.

## For scenes: what they can be told
```java
Folk osbert = People.make(level, "osbert", Spots.get(level, "town.bellpost")); // there, standing, waiting to be told
osbert.hold(Stance.PALM);                          // a pose, until another one
osbert.walk(spot).hold(Stance.SIT);                // goes there, then sits; osbert.there() says when
osbert.walk(at, yaw, 2.2);                         // pace: 1 a stroll (2 blocks a second), 2.2 as fast as a hunter walks
osbert.face(hunter);  osbert.face(point);  osbert.face(yaw);
osbert.place(spot);                                // at once
osbert.hide(true);                                 // not to be seen or touched
osbert.quiet(true);                                // opens no talk and says nothing in passing
osbert.stay();                                     // stops here
osbert.free();                                     // back to his own day
```
- **`make` leaves them standing where they are put.** Only `free()` sends them into their own day. Whoever exists already is moved, never doubled.
- Told things are saved with them. So a scene that ends must call `free()`, or `People.free(level)` for everybody.
- Nobody keeps a scene waiting: whoever cannot get somewhere turns up there after four seconds of standing still.
- `SIT`, `EAT` and `ASLEEP` look for a stair or slab at that spot and sit on it; without one, `SIT` is on the ground.
- `People.get(level, who)`: them, or null when they are not loaded.
- `People.town(level, freed)`: everybody who lives in Threescore now, at their own day; `freed` adds Marrit and `folk13` to `folk22`. Call it as often as you like. It needs `town.home.*` or `town.square`. Greer never comes with it.
- `People.gather(level, "town.table.", Stance.EAT, List.of("osbert", ...))`: each to the next spot of that name, in this order.
- `People.leaves(level, "ansel")`: gone from the town until `People.home(level, "ansel")`.
- `People.TALKS.put("cook", hunter -> ... ? "scene_pot" : null)`: another talk than their usual one, asked each time.
- Something of the game's own in the hand: `setItemSlot(MAINHAND, ...)`.

Stances: `STAND ARMS_FOLDED HANDS_BACK HEAD_DOWN LISTEN LOOK_UP WAVE POINT SHRUG CHAT HAT PALM CHEER COUNT SIT GROUND EAT ASLEEP KNEEL POLISH HAMMER STIR SWEEP DRAW GARDEN READ LEAN CARRY`, and with a blade `READY WIND LUNGE CUT BACKCUT PARRY REEL YIELD`. `HAT` is a touch to the hat and lasts about 1.6 seconds; `LISTEN` lifts the head.

## Their days
- Up between 6 and 7:15, home between 18:15 and 19:15, children an hour sooner. At home means behind their door: they go to `town.home.N`, a door closes, and they are out of sight until morning.
- By day in stays of 75 seconds: at their work if they have one (`town.bellpost`, `town.smithy`, `town.inn`, `town.founders`, `town.gate`, Ansel's garden at `town.home.2`), else on a `town.walk.*` nobody else has. Two who stand near each other talk. Evenings round `town.inn`.
- **Rain** sends most of them home or under the inn's roof, if `town.inn` has one over it. Osbert stays out, and so do Marrit, the goatherd, the ferryman, the gatekeeper and the sexton.
- They look at who comes near. Osbert only notices who stands in front of him.
- **Lines in passing:** at most one voice every nine seconds, each person at most once in three to four minutes. They change with the story's word `where` (`ditch`, `bell`, `people`) and with `ruddock.end`.
- Spoken to, the six named ones open `talk/folk_NAME.json`; the others say a line. All their lines are in `talk/folk_town.json`.
- Nothing hurts, pushes, names, leads or carries them off. They let a hunter walk through them.

## Their bodies
- `people/Look.java` says in one line each how somebody looks; `client/FolkParts.java` builds the boxes, `tools/FolkSkin.java` paints them, `client/FolkPose.java` moves them. Elbows and knees bend.
- Change somebody: edit their line, `bash campaign/tools/folk.sh`, and look at them without a game: `bash campaign/tools/folk.sh view out.png 240 330 6 8 osbert:STAND:25 osbert:POLISH:-40`.
- **For a fight later** (Greer): the boss's own entity implements `Posed` with `who()` = "greer" and registers `PeopleRender::new`. The blade stances are there; a blow lands as with Ruddock: `LUNGE` after 3 ticks, `CUT` after 8 to 11.
- **Somebody new for a later chapter:** a line in `Look`, a line in `People.LIVES`, lines in a talk. Their days can hang on other spots than `town.` (`Day.place`).

## Trying it
`/people make osbert`, `/people all`, `/people stance osbert palm`, `/people town`, `/people town freed`, `/people free`.
Test: `bash hollowcrown/tools/test-game.sh :campaign:runFieldServer -Pfield=people`. It runs in the End, so that it takes nobody from the scenes' tests. Pictures: `:campaign:runViewsClient -Pviews=people`.
