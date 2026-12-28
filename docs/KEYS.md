# The pack's default keys

Owner, 2026-12-25: "fix the default keybinds config for anyone with the pack". Built in Solo Leveling 2.69.0 (T25: not passed), mended in 2.69.2; test T28.

**The list is `pack/config/hunter-pack-keys.txt`** (187 keys; goes to `config/` in the pack). Solo Leveling reads it at start (`client/PackKeys`, `client/KeyLayout`); without the file nothing changes. No other mod is needed.
- A new player starts with the list. "Reset" in the Controls menu returns to it.
- Someone who already has the pack is moved to it once for each `layout` number. A key moves only if it still has the mod's own default or a value the pack once shipped (`| was ...`); a key the player changed stays. Which layout a player has is in `local/solo_leveling/keys-layout.txt`, not in `config`, so that it does not travel with the pack. **Leave `local/` out when exporting the pack.**
- **Punchy and Punchy Moves make ten of their keys only while the resources load**, and then put back what the player had saved. So `KeyMappingMixin` gives a key made after the list was read its default in the constructor, and the once-only move runs a second time, one second after the loading screen has gone; only then are the options saved. Saving earlier dropped the lines of keys that did not exist yet (T25).
- The Controls menu marks any two keys on one letter, even if they are never active together. For the keys shared with the dragon that is switched off, also against keys that only work in menus or on tooltips (JEI, FTB Quests' editor, Silent Gear's tooltip).
- To change a default: edit the line, add the old value behind `| was`, raise `layout`.

**The layout** is the owner's own `options.txt` of 2026-12-24, with these changes (picked for the owner, free to change):
| Key | Now | Why |
|---|---|---|
| Dragon: first ability, melee mode, channelled ability | R, X, G (were Ctrl+R, Ctrl+X, Ctrl+G) | Ctrl is sprint. While it is held, NeoForge gives Ctrl+X all of X, so a sprinting hunter lost skill 2, the weapon art and the Curios page. The remap of 2026-12-24 caused this. |
| Dragon: ability debug | none (was F7) | F7 is the camera editor |
| Alex's Caves special ability | `[` (was none) | mounts and armour sets of that mod could not use it |
| Ping for the party (new, `docs/PARTY-PING.md`) | Insert | every letter is taken; nothing in the pack uses Insert (Home, End and Right Ctrl are the dragon mod's own defaults, Caps Lock leaves chat in capitals) |

**Layout 2 (2026-12-27, owner: "unbind anything that is a stupid keybind so there is no conflicts"):** no key any more for Essential's wardrobe, menu, friends, screenshots, emote wheel and chat peek (B, G, H, I, R, Z: each clashed with a gameplay key), the dragon's Flex (4, clashed with the hotbar), and the menus and extras nobody needs a key for: shader pack list (O), social interactions (P), Xaero's settings (]), YAML configs (F12), Presence Footsteps (F10), Jade's config, liquids, recipes, uses and narrator (keypad 0, 2 to 5). O, F10 and F12 are free. Changed in the owner's own options too (backup `before-key-cleanup-20261227-1718`). The list now also names Essential's zoom (its own default C is skill 3), the staff spells key and a few empty ones. Tested 2026-12-27 on 2.82.0: the owner's whole pack, Essential included, started once with no options and no `local` folder; every key present had the list's value (the quest book's extended info, F1, was added after that run). To share the pack: export `config/` with it, leave out `options.txt` and `local/`.

**Layout 3 (2026-12-27, owner: "Yes, zoom on V"):** zoom V (was keypad /), Cataclysm's ability P (was V).

**Sharing a letter:** R, X, G, H and Left Alt are the dragon's while riding a Saint's Dragon and the hunter's (weapon art, skill 2, Curios, Hunter Board, dodge) everywhere else. R also swings the dragon mod's own blades on foot. The Controls menu shows no clash for these pairs.

**Left on purpose:** `,` `.` `;` are helmet, chest and boots abilities of Cataclysm and of Legendary Monsters alike: one key for each piece, whichever is worn. Ctrl shortcuts of JEI and the quest book work in menus only. **Open for the owner:** Parry and the skill set swap are on the mouse's side buttons (4 and 5); a mouse without them has no parry until the player picks a key.

Also open (T25, on the testing PC's settings): Puffish Skills on keypad 1 and the lindworm on keypad 4 share a key with Jade, and Cataclysm's chestplate ability has none. They stay as they are, because the list does not know whether the player chose them.
