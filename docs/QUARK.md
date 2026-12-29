# Quark: what is off, and why

Owner, 2026-12-25: go through Quark and turn off what the pack does not need ("Yes, turn them off" to this list). Set in `config/quark-common.toml`; the copy to ship is `pack/config/quark-common.toml`. Installed 13:53, backup `backups/before-quark-trim-20261225-1353`. Not run in a game yet.

Quark itself stays: Lushier requires it, and Forgotten, Wraith and Foxhound are in our monster families.

| Off | Why |
|---|---|
| Backpack | Traveler's Backpack |
| Totem Of Holding | Corpse |
| Inventory Sorting, Easy Transferring, Automatic Tool Restock | Inventory Profiles Next |
| Simple Harvest, Hoe Harvesting | RightClickHarvest |
| Food Tooltips (part of Improved Tooltips) | AppleSkin |
| Auto Walk Keybind, Back Button Keybind, Camera | no key set in the pack |
| Pickarang, Tiny Potato, Abacus, Parrot Eggs, Grab Chickens, Poison Potato Usage, Usage Ticker | filler |
| Variant Animal Textures: Enable Pig, Enable Cow (owner, 2026-12-29) | Quark skins are 64x32, the Fresh Animations extension models for pigs and cows need 64x64: eyes on the legs, see-through sides. Fresh Animations has its own variants. Turn back on only if that extension pack goes |

**Never turn off** Midori, Glimmering Weald, Crabs, Stonelings, Azalea Wood, Ancient Wood: Lushier uses their blocks and items. World features stay so new land matches land already generated.

**Open for the owner**
- Ancient Tomes and Matrix Enchanting: off in the owner's pack since 2026-12-25 13:57, with Solo Leveling 2.71.0 (their words: "screw the puzzle table").
- Automatic Recipe Unlock: on. Part of the stall on joining (`docs/PERFORMANCE.md`); off may bring recipe pop-ups back.
