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

## State on 2026-12-17 (session stopped early: usage limit)
Written and compiling, NOT yet seen in the game by anyone:
- `hollowcrown/.../FogWall.java`: the rules. Ring 2,980 to 3,020. Warning 28 blocks out, thrown outwards in the fog, set back outside when deeper than 6 blocks or mounted, 15% of max health a second after 2 seconds inside, ender pearls and chorus fruit refused, drops and Corpse-mod corpses moved to the outer edge (corpse part untested: no Corpse mod in the test run). Per-player flag `hollow_crown:fog_lifted`. `/hollowcrown fog lift|restore <players>`. Creative and spectator pass.
- `hollowcrown/.../client/FogRender.java` and `assets/hollow_crown/shaders/core/fog_wall.*`: the drawing (five sheets, ground mist, thick fog within, lifting animation).
- `hollowcrown/.../client/FogShots.java`: test run `gradle --offline :hollowcrown:runFogShotsClient`, pictures `hollowcrown/run/shots/screenshots/hc-fog-*.png`, log lines "[fog test]".
- Solo Leveling: `Mistward.java` (skill free at level 85, quest set at the fog's first warning, linked to Hollow Crown by reflection), five System messages (kinds 60 to 64), three self-test checks. Not shown on the Status screen's Skills page (no room for a fifth passive).

Next: look at the pictures from the first run and tune the look; run Solo Leveling's self-tests; run both mods in one game (put the Solo Leveling jar in `hollowcrown/run/shots/mods`); send the owner pictures; write the section in HANDOFF.md. Not handled: Distant Horizons showing land through the fog, shader packs, the no-fly zone still at 1,000 blocks (Rings.java).
