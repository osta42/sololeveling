# Clash audit (pack-wide fit, item 1)

2026-12-19, 222 active mods in `Hunter-Pack-1.21.1`. Read from the jars and configs; nothing changed in the pack. Each finding needs the owner's yes before anything is turned off.

## Found
| # | Clash | Evidence | Suggested fix |
|---|---|---|---|
| 1 | **End terrain: Stellarity and Nullscape** both replace `noise_settings/end.json` and `dimension/the_end.json`, the same kind of fight that floated the overworld | jar contents | Keep Stellarity (its boss, the Empress of Light, is on our boss list); disable Nullscape |
| 2 | **Top-left corner:** the System's level box draws over Xaero's minimap | owner's screenshots 2026-12-19 21:38 | Move the level box under the minimap, or the minimap to the right |
| 3 | **Two boxes for one creature:** Jade's look-at box and the System target frame both show a creature's name and health | both installed, both on | Jade keeps blocks only; creatures get the System frame |
| 4 | **Two player-animation systems:** Punchy Moves (third-person animation, shoulder camera, emotes) and Better Combat both animate the player through the animation libraries | mod descriptions | Play-test; if attack swings fight, turn off Punchy Moves' attack animations and keep its emotes |
| 5 | **c2me (alpha)** runs world generation on many threads; alpha-quality, and generation lag and odd terrain were seen this week | jar version `0.4.0-alpha` | Test a session without it; keep it out if spawn lag goes away |
| 6 | **Three liches:** Graveyard, BOMD and Threateningly Mobs each have one, listed alike on the boss ladder | boss tag | Give each a distinct display name through our language file (no jar edits) |
| 7 | **Two fast-travel systems:** Waystones and the camp travel map | both installed | Design call: keep both, or keep only camps |
| 8 | **Two witch huts:** Dungeons and Taverns replaces the vanilla hut, Epic Witch Huts adds another | jar contents | Minor; keep both |

## Checked, no clash
- Nether terrain: only Incendium replaces it.
- Overworld terrain: settled by the Hollow Crown overlay (Tectonic + Terralith); Infinity Cave removed.
- Better Snowy Biome: its terrain is overridden, but its 73 snowy-biome changes still apply. Keep.
- Structory is for 1.21 (pack formats 48 to 107), despite "26.2" in the file name.
