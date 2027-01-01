# Tess, the companion: how she works

Built first, because a companion who is a nuisance ruins everything else (`NEEDS.md`, section 7). Code: `campaign/` (its own mod, `hunter_campaign`, for the campaign pack only). Every choice is Claude's until the owner changes it.

## The rules
| Rule | How |
|---|---|
| **Never in the way** | You walk through her. In a fight your clicks pass through her. She shoots past you, never through you, and barely knocks foes back |
| **Never waited for** | Keeps up with a sprint, opens doors, climbs ladders, swims. More than 32 blocks behind, or stuck for five seconds, she turns up again behind your back |
| **Never dies** | No blow takes more than a fifth of her, at any land's level. Beaten, she kneels for 30 seconds, or until you hold use on her for a second and a half |
| **Never takes a kill** | XP is paid to who lands the last blow, so she always leaves it to you |
| **Helps as much at level 80 as at level 2** | Each hit is 6 percent of the foe's whole health, 0.5 percent of a boss's |
| **Leaves the peaceful alone** | Only monsters and what is after one of you. Never a cow you hit, never somebody's animal |

Falls, drowning and suffocation do not hurt her. You cannot hurt her.

## Talking
Use on her opens a talk: low on the screen in the System's look, letters one by one, answers with 1 to 6, the mouse or the arrows. The world goes on; a hit on you closes it. Now and then she says a line in passing above the hotbar.

Talks are files: `campaign/src/main/resources/data/hunter_campaign/talk/`. The test reads them all for roads to nowhere, unreachable parts and lines over 160 letters.

## Her look
A person's body, so all of the game's movements fit, with a green road coat, red scarf, braid, one leather shoulder, bracers and a quiver. The picture is painted by `campaign/tools/TessSkin.java` at four dots to the unit.

## Testing
- `bash hollowcrown/tools/test-game.sh :campaign:runTessServer`: a field with a wall, a ladder and water, no window.
- `bash hollowcrown/tools/test-game.sh :campaign:runTessShotsClient`: pictures of her and of a talk.
- In a game, with cheats: `/campaign tess`, `/campaign talk cart`, `/campaign set <name> <word>`.

## Open
- A horse of her own beside yours (chapter 2).
- How she feels over an hour of real play: only the owner can say.
