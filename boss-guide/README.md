# Boss Killing Guide (the in-game book)

A data pack, no mod: every hunter gets it once, on first entering a world (`advancement/spawn_loot.json`; owner, 2026-12-27: "add it to the spawn loot"). Hunters of older worlds get it once too. Another one: a book and an iron sword, or `/function boss_guide:give`. 149 bosses, 444 pages, clickable index by place and from A to Z.
Owner, 2026-12-27: "make it into a minecraft book with an index", "with all the bosses". Installed 2026-12-27 in `moonlight-global-datapacks`, the spawn gift the same evening. A first join in a test world put one book in the inventory; its pages have not been looked at in a game.

- `facts.txt`: one block per boss, read from the mods' code. PROOF says where, SURE says what is a guess. Neither is printed.
- `groups.txt`: the index. `rules.txt`: the "Good to know" pages.
- Build: `java MakeBook.java .` writes `boss-guide-datapack/`.
- Check: `java -cp gson.jar CheckBook.java <recipe json> <folder with the game's ascii.png and book.png> out.png 1 2 3` measures every line, follows every link and draws the pages named.

Choices made: the recipe, the author "The System", and leaving out health and damage numbers from the mods (the pack changes them).
When a boss changes, edit `facts.txt` and build again.
