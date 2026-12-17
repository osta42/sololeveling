# Hollow Crown: the fog wall

Section notes for the fog wall and its skill. The design rules are in docs/HOLLOW_CROWN.md, "The fog wall".

## References and what is taken from each (2026-12-17)

Researched on the web; nothing was downloaded and no one's files are used. Technique and style only.

| Reference | Where to look | What is taken from it |
|---|---|---|
| Haboob dust walls (real) | https://science.howstuffworks.com/nature/climate-weather/storms/haboob.htm and https://cloudatlas.wmo.int/en/imgviewer-5613.txt | Why a wall reads as a wall: a hard, dark leading face at the ground, rounded lobes with clefts between them above it, and a height far greater than the land in front. The wall's outline and its dark foot come from this. |
| San Francisco marine layer (real) | https://earthobservatory.nasa.gov/images/79119 | A fog bank seen from far has a nearly level top with a few torn wisps above it. Used for the far view: an even top line, not a jagged one. |
| Elden Ring fog (FromSoftware's own talk) | https://www.4gamer.net/games/463/G046388/20220826111/ | Distant fog in that game is flat sheets with drifting noise, placed in front of the sky; it is not a true volume. That is the cheap way, and it is the way used here. |
| Diablo 3 scrolling smoke | https://jangafx.com/insights/diablo-3-vfx-experiments | One cloud picture drawn several times at different sizes and speeds gives depth and slow churning for almost no cost. The wall is several nested sheets doing exactly this. |
| Twilight Forest's locked biomes | https://github.com/TeamTwilight/twilightforest/tree/1.21.1/src/main/java/twilightforest/client/renderer | The best-known Minecraft example of "you may not be here yet": the effect is per player and stops for a player who has earned it. Also its trick of drawing drifting sheets round the camera when inside. |
| The game's own world border | built into Minecraft | Fades in as the player comes near, and is drawn without ever cutting through the camera. The same hand-over is used when stepping into the fog. |
| Fog Looks Good Now (mod) | https://modrinth.com/mod/WuGVWUF2 | Inside the fog, the view distance and fog colour are changed, instead of drawing more sheets. That is what makes "within the wall" thick and costs nothing. |
| Particle Rain (mod) | https://modrinth.com/mod/particle-rain | A few large, slow mist puffs low on the ground at the wall's foot. Kept sparse: its denser fog is known to be slow. |
| Mad Max: Fury Road storm | https://www.fxguide.com/?p=58491 | Style only: scale comes from tall columns and faint light flickering deep inside. A faint, slow, cold glow inside the wall is taken from it. |
| Distant Horizons' drawing interface | https://distant-horizons-f74d0f.gitlab.io/com/seibel/distanthorizons/api/interfaces/render/IDhApiRenderableBoxGroup.html | For later: the way to keep far land from showing through the fog when Distant Horizons is installed. |

Looked for and found nothing useful: Betweenlands, Misty World, Aether, Alex's Caves, Dark Souls fog door mods, Death Stranding, Silent Hill, The Mist.

## The look in one paragraph
From far away: a pale grey bank with a level top, taller than anything near it, darker at its foot. Closer: rounded lobes that slowly churn, in several layers that slide past each other as the hunter moves. At the foot: mist creeping over the ash. Stepping in: the world closes to a few blocks of grey, with sheets of thicker fog drifting past. When the skill is earned: the wall rises off the ground and thins away, for that hunter only.

## Decisions by the owner
- 2026-12-17: the wall shows only within the player's render distance, whatever that is set to. A wall drawn to the horizon was tried and rejected (pictures showed a drum floating in the sky).

What is built, tested and still open: HANDOFF.md, "Hollow Crown: the fog wall and its skill".
