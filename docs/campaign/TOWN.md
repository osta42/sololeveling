# Threescore and the hedge road

Built from code by `places/Town*.java` and `places/Road.java`. In the game: `/campaign build town`, `/campaign build road`. Every choice here is Claude's until the owner changes it.

## The idea
A town for sixty families in which nine are left. It slopes up from the lake to the east, so that from the hill south of it every roof can be seen, and the nine that smoke can be counted. Nothing burned and nobody fought here: people left one house after the other, so the houses near the square are only shut, those further out have holes in the roof, and the last ones have fallen in.

## The plan
Middle of the square: -30141, -3165 (`SEED.md`). Coordinates below count from there: first east, then south.

| | Where |
|---|---|
| **Square** | 0, 0. Founders' post (fifteen strokes on each side, sixty in all), well, bell post with an empty hook, two market stalls, room for the long table |
| **South street** | To the south gate at 28, 62, past the town's sign at 15, 66, up the hill at 49, 105 (26 blocks high, made for the view) |
| **North street** | Towards the Toll Pit; the toll comes in this way |
| **East street** | Inwards; the last lamp, and the place where somebody may stand |
| **West street** | Down to the lake and a landing stage |
| **Four lanes** | Trodden earth behind the streets |
| **The Patient Kettle** | The inn, north-west of the square: taproom, kitchen with a bare hook over the fire, beds upstairs |
| **The smithy** | North-east of the square: M. Cobb, Iron and edges. Cold |
| **The post house** | East of the square, boarded up |
| **The hedge road** | From 170, 151 between hedges and a wet ditch, over the hill |
| **The Pit's road** | From the north street's end through the wood to -82, -251, where the Pit's own road begins. Its last bend, with a brazier and a stool, is at -92, -225 |

## The houses
About forty. Streets are drawn first; then houses are set along them from fifteen shapes, each where it fits, with its door to the street. Shapes differ in size, one to three storeys, ridge along or towards the street, an upper floor that leans out, a wing, a lean-to with firewood, dormers, a porch, stone or timber; then six colours, three slates, and the state: **lived in, shut, let go, fallen in**. Lived-in houses have a hearth, a table, beds and the tools of a trade (widow, weaver, map maker, baker, ringer, farmer, fisher, carpenter); the others what was left behind, and what has grown through it.

Nine chimneys smoke: eight homes and the inn. All is chance by coordinates, so it is the same every time.

## How it grows
`Town.stage(level, n)` or `Town.grow(level, part...)`: only the blocks that differ are changed, so what the player has built elsewhere stays.

| Stage | Parts | What one sees |
|---|---|---|
| 0 | none | As it is found, nine chimneys |
| 1 | `homes`, `table` | The evening of scene 11: three more homes (twelve chimneys), the long table with fourteen seats |
| 2 | `homes`, `smithy` | Afterwards: the table is put away, the forge burns (a thirteenth chimney) |

Later chapters add a name to `Town.PARTS` and draw it where `this.parts.contains(...)` says so; see "What later chapters change".

**The post house is built once.** After that neither building the town again nor a stage touches it or its yard (`TownWorks.posthouse`).

## What later chapters change
The chapters only keep words (`town.chimneys`, `c2.wat`, ...). `chapters/TownLater` reads them once a second and lets the town show them. A chapter that wants something here writes its word and nothing else.

**When:** houses change only while every hunter is more than 200 blocks from the square or in another world. The town is drawn beside the game and put there some seconds later. Nothing is drawn anew for the rest, so it also works in a finished map that comes with the town built. People come out of their own door when nobody looks.

**What the player has changed stays.** A house with a block of theirs in it, a filled chest, or a good part broken out is theirs and is passed over; the next one is taken. Any other block of theirs in the way is left standing. The post house is never touched.

| Since | Word | What one sees | Chimneys |
|---|---|---|---|
| End of chapter 1 | | The long table is put away, the forge burns | 13 |
| Chapter 2 | `c2.wat=town` | The school: the shut house nearest to the square with room for a class. Board, benches, slates, books, and beside the door a pale sign with dark letters that can be read from the street. Wat lives there, the schoolmistress teaches | +1 |
| | `c2.bar=town` | The door man has a house and holds the inn's door | +1 |
| | | Ivo's post cap on a nail by the post house door, once the hunter comes by with it in the bag (not if it is worn or enchanted) | |
| Chapter 3 | `hesper.with=yes` | The empty grey stall becomes the doctor's: yellow and white over it, bottles, a stool. Two posts between inn and well for Madder's six cloths | |
| | `c3.home=yes` | Hesper stands there by day and lives with Ansel | |
| Chapter 4 | `c4.end=broken` | Five houses: the rigger, the sorter with the bellows boy, the carter, the man with the spoon, the yard's cook | +5 |
| | `c4.end=rung` | Two: the carter and the man with the spoon | +2 |
| Chapter 5 | `ivo.end=home` | Ivo lives in the post house and stands at the street's end | |
| After the end | `ivo.end=stays` or `leads` | The same | |
| | `c2.wat=greer` and `e.trust=yes` | Wat comes after all, and the school opens | +1 |

**For others:** `Town.add(level, names)` adds parts (`Town.PARTS`) and houses (`Town.DOORS`, each with a door number of its own, `town.home.13` and up; kept as `school@23`, the house's number). `People.TURNS` gives somebody another life than `People.lives`, asked each time. `People.settles(level, who, door)` moves somebody here. About eighteen houses are free for this, nine are used at most.

**Choices:**
- Those of the yard keep their faces and trades; each says which smoke is theirs.
- The cloths hang on a line of their own, so that they are never where the long table stands in chapter 8. Chapter 3 finds them hung and does not look for a place.
- Hesper also walks with the hunter since chapter 3. In Threescore she is at her stall instead; on the road she is at the hunter's side again (`Chapter3Hesper.keep`).
- The long table stands only in chapter 1 and on the last evening.
- After the last evening everybody gets up from the table some time.

## For the scenes
- **The bed:** `town.posthouse.bed` stands in the gap where a bed belongs, head to the back wall; the sky is open above it.
- **The loose board** is a spruce hatch in the back wall over the bed's head, one block over the feet of `town.posthouse.board`, where the spot looks. Opened by hand, it shows a barrel behind it, empty for now: the post bag goes in there.
- **The doorway** has two hatches for boards; they swing or break.
- **The cart that drives** stands at `road.cart` (feet on the bench, heading west). `Road.cart(level, false)` takes it away, `Road.wreck(level, false)` the one in the ditch.
- **The toll men** come from the hill's side, twenty steps from the ditch.

## Choices
- The land is raised a little: the town's slope (5 blocks), the hill (26). The meadow is flat as a table there, and there was no hill to see it from.
- Cracks and holes in the ground under the town are filled; the gorge east of it stays.
- The inn counts as one of the nine.
- No story twist stands in the scenery.

## Tests
- Field test `town` (own flat field): every spot set, free, on the ground and walkable, every sign standing; nine and twelve chimneys; about forty roofs; the same blocks when built again, after stage 1 and back, and after the carts are taken away and brought back; the post house left alone. Nothing is left out of the comparison.
- Field test `townlater`: the town from nine chimneys through the words of every chapter, both ways of the choices: chimneys counted against the word, spots, people at home and in no wall, cloths, table and trophy clear of each other, a chest and a block of the player kept, nothing changed while the hunter is there, the same when drawn anew and after saving.
- A view in `town-views.txt` with stage 2 shows the town as late as it gets, 3 the last evening. A name like `door-13-in` counts from that house's door: steps out of it, up, steps beside it.
- The line for the cloths needs fourteen free steps; where the land has none, chapter 3 looks for its own place as before.
- Pictures with `-Pviews=town -Pdir=land` run the same spot check, the second build and the stage round trip on the real land of seed 3220.
- Town and road each draw only on their own columns (`TownKit.bounds`); what crosses that border is cut off, so keep new things clear of it.
