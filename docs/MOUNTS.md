# Mounts that travel with you: `/mount` and waystones

Owner, 2026-12-29: "can we also make a command to teleport mounts thru waystones i have a pet dragon". Branch `claude/mount-call`; Solo Leveling 2.93.0, installed 2026-12-29 23:23, class `Mounts`. No new world.

## What the Waystones mod does by itself (21.1.48, read from its code)
| Animal | Comes along? |
|---|---|
| The mount you are **riding and steering** | Yes, always, other riders too, also to another dimension |
| **On a lead** you hold, within 10 blocks | Yes (`transportLeashed = "ENABLED"`, as the pack has it) |
| A tamed pet **standing** within 10 blocks (wolves, cats, dragons; not horses) | Only with `transportPets = "ENABLED"`; the pack has `"DISABLED"` |
| A **sitting** pet, a horse nobody rides, anything farther away | No |

The setting is in `config/waystones-common.toml`, `[teleports]`. It is left as it is: it takes along **every** pet that stands near, not only the dragon. On the friends' server it is the server's own file that counts.

Waystones puts everything on the same spot half a block from the stone, so a big dragon lands in the stone or in a wall.

## What was added
- **`/mount`**: your own dragon or horse comes to you, from any distance and any dimension. For every player, no cheats needed.
  - `/mount` calls the one you rode last; if you never rode any, the nearest.
  - `/mount list` shows all of yours and where they are; click one to call it.
  - `/mount <name or number>` calls that one.
- **Room to stand** (after a waystone): a mount that was just teleported and stands in something solid is put on the nearest free ground with its riders. One that has room is left alone.

## Choices (change them by telling a session; the numbers are constants at the top of `Mounts`)
| Choice | Now |
|---|---|
| Where it may be used | Anywhere, not only after a waystone trip |
| Not in | Gates and the Spire's floors: those are fought on foot |
| Cost | None |
| Wait between two calls | 30 seconds (`COOLDOWN`), only after a call that worked |
| What counts as a mount | Every tamed Saint's Dragon, horse, donkey, mule, llama and camel that has an owner, and any other tamed animal its owner has ridden. Wolves and cats do not |
| A sitting dragon | Comes too, and stays sitting where it lands |
| Landing of a called mount (owner, 2026-12-30: "it should teleport directly to the player"; 2.93.2) | Right at you: beside you and touching, in front if it fits; at most 3 blocks of air between, 3 up or down (`GAP`, `STEP`). Level ground first, then slopes, water and among leaves; if there is no such place, on the very spot you stand on. Never in lava. Only in a space too small for it, or with you high in the air, nothing moves and you are told |
| Landing after a waystone or in a wall | The nearest free ground within 24 blocks, 6 up or down (`REACH`, `RISE`), as before |
| Someone else is riding it | It stays with them |

## How nothing is doubled or lost
- The world keeps a list (`data/solo_leveling_mounts.dat`) of each mount's owner, name and last place. It is only an address book: the animal is **never** made from a copy. Its old place is loaded for a moment (at most 15 seconds, then let go by itself) and the animal itself is moved, the way a Nether portal moves it, so name, level, health, saddle, armour and chest come along.
- If it is not found within 10 seconds you are told where it was last seen.
- Dead mounts leave the list. So does a dragon put into the dragon mod's own binder; let out, it is back on it.
- A mount tamed before this version is on the list once it has been loaded near anyone.

## Known
- Someone below the level a dimension asks for (Nether 30, End 60) who rides through a waystone into it is held back by the System, but Waystones has already sent the mount. `/mount` brings it back.
- On Ignivorus the rider sits some 12 blocks ahead of its middle; room is looked for the dragon, not for the rider.

## On a server
The server does all of it, so it needs the jar. A player's game needs it for the texts.

## Tests
- In every self-test, `SelfTestMounts.run`: ownership, passengers, no room, another dimension, exactly one afterwards, everything saved with the animal the same; with `-PwithDragons` all eight real dragons.
- `bash hollowcrown/tools/test-game.sh -PwithDragons -PwithWaystones :runMountCheckServer`: the same, then mounts left in unloaded land called back (and that land looked at again for a second one), and ridden trips through real waystones. Jars in `libs/dragons` and `libs/waystones`, copied from the pack. To see what `transportPets` does, set it to `"ENABLED"` in `run/mounts/config/waystones-common.toml`; the log says who came along.
