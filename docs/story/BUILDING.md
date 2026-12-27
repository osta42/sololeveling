# Building the story

For the testing PC. Texts: `PIECES.md`. Quest book: `QUESTBOOK.md`. Truth: `LORE.md`. **State, 27 December 2026: pieces 1 to 7 built on `claude/story` (camps, and the ash as far as its places stand today); how, and what was chosen: `BUILT.md`.** From before the building: What the code looks like was read on the branch `claude/story-lore-82d3de` (cut from 9a1b89e1); nothing here was compiled.

**Spoilers: for builders only.** The owner wants to play it fresh with friends. Reports say "piece 3 done, 26 of 26 readable, one fault mended", with pictures of screens whose text is not a story text (use a test text), never what a piece says or means.

## 1. Rules
- **Books, lecterns, signs and named items of the game itself. No custom block.**
- Never in the way: nothing asks a hunter to read, nothing opens by itself, no chat lines.
- **It is made for a new world now** (owner, 27 December), as the wasteland and the valley are. Still, pieces are put down on the server when a hunter comes near, as the Citadel's added chests are, and not by the land's generator: so they also reach a world that a player already has, and can be mended later without another new world.
- What a player built or placed is never replaced.
- **Several players first.** Every hunter gets every piece, also in a party, also after somebody else was there first, also when they join in week three. Answers to riddles are sent only to the hunter who may see them, and never stand in the quest book, on a block, in chat or in the server's log.
- Old progress stays: no quest key changes, no saved key is reused.
- The six floors' and gates' rule stands: no text inside them.

## 2. How it works
**One source.** `tools/GenLore.java` reads `PIECES.md` and writes `src/main/resources/data/solo_leveling/lore/pieces.json` (id, set, form, writer, title, text, questions) and the words into the language file. It stops with an error if an id is there twice, a sign has a line over 15 letters or more than four lines, or a piece has no place in `places.json`.

**Places** are a file of their own, written by hand while building: `lore/places.json`, piece to place name, offset, facing, and what it lies on. Positions in the ash are offsets from `Waste.site(name)`; the height is looked up in the world.

**`Lore.java`** (Solo Leveling) keeps what a hunter has read: two longs or a byte string in their saved data, one bit for each piece **by its id's fixed number**, never by its place in the list. `Lore.count(set)` counts only pieces that exist in this build.

**Putting down (`LoreKeep`).** The model is `CitadelLoot.onPlayerTick` with `Clears`: when a hunter is within 64 blocks of a loaded place whose piece is not down, and the cell is air over a solid block, it is set once and noted in the world's saved data. Where a place of the wasteland or valley has been built with a lectern kept free for its piece, that one is used. If the cell is taken: try the four beside it, else note the piece as **carried** and let set 1's way deliver it. A piece must never be lost.
- *book:* on a lectern that already stands in that room if it is empty (`LecternBlock.tryPlaceBook`), else on a new lectern. The book is an ordinary written book with a mark (`custom_data` `solo_leveling:lore`).
- *sign:* a waxed sign, as `WasteRoadside` writes them.
- *thing:* the named item on a lectern cannot be; it stands in an item frame, fixed and invulnerable.
- Breaking, taking and burning are stopped for marked pieces, for everybody but operators in creative. Look at how `Citadel` and `Camps` protect their ground first; it may be done already there.

**Reading.** Right click on a marked lectern, sign or frame: the click is taken over, the piece is noted for this hunter, and Solo Leveling opens the game's own book page (`BookViewScreen` with `BookAccess`) from the language file, by a small packet with the piece's number. So a sign can be read as a page too, and nobody needs a copy in their bag.

**Loose leaves (set 1).** On a raid's clear (`Raids`, where `raid.cleared` is counted), every hunter paid for it gets the next leaf of that ring they have not read; if the ring has no more, one from a ring further out, else nothing. It is an item in hand: a real written book, marked, noted as read when opened, and noted also if lost: the Records have it from the moment it is given.

**Floors (set 5).** In `Floors`, where the hunter's own chest is filled: the floor's piece if they have not got it, first clear or replay. Same kind of item.

**`z1`** goes to each hunter on the ride a minute after floor 20 is won; to those who won it before the update, at their next login, once. **`z2`** on the lectern of the Pale Kneel, which stands there only after floor 20 (LORE.md, 27 December): the letter is laid on it then, never elsewhere, and shows its second half; the first half stays in the file. **The stone (`v22`, `z3`):** using any item with a custom name on the stone: trimmed, letters only, no case; compared with the hash of the word, so that it stands in no language file. Right: **only this hunter** is shown the page `z3` (the word is taken from what they wrote) and gets `king_named`; the stone in the world does not change; one more lily of the valley comes up on a free spot of earth at its foot, for every eye, up to twelve. Wrong: the sound of a chisel, heard by that hunter. The item is not used up. Nothing about it goes into chat or log.

**Records page:** `QUESTBOOK.md` section 5, with the eleven envelopes, the nudges, the text sizes and *Show it to the party*. The server checks each request: an envelope's text is sent only if this hunter has read its pieces; a held-up page only to members of `Party.sameParty`, only by somebody who has read it, at most one every ten seconds. **Gate kinds:** a 48 bit number for each hunter, set where `GateRecord.cleared` is called.

**Quest file properties** seen in FTB Quests 2101.1.42 (names read in the jar, behaviour not tried): `invisible` (the secrets), `hide_text_until_complete` (`sp_quiet`, `fw_open`), `images` in a chapter. Try them on one page first. If an invisible page does not show itself when done, leave it visible with `hide_text_until_complete` and the title "Not yet".

## 3. Order: small pieces, best first
Each can be finished, tested and pushed alone, and is good to have even if nothing follows. Branch **`claude/story`**, from the newest `claude/gates-next` with `claude/story-lore-82d3de` merged in. **By noon, 27 December, if the usage lasts: pieces 1 to 5.** The rest follows as wasteland and valley are finished. Solo Leveling takes the next free version, Hollow Crown only from piece 3 on, if it needs a change at all.

| Piece | What | Its own tests |
|---|---|---|
| **1. The reading machine** | `GenLore`, `Lore`, the packet and the book page, Records, `/system lore list, give, read, forget` for operators. Set 5 in the floors' chests. No place in the world yet | self-test: 124 pieces, ids once, all signs fit, bits survive saving, death and a new version of the list with one more in the middle; a floor's chest gives its piece once, a replay gives the missing one; two hunters: one reads, the other's Records stay as they were; a page held up is seen by the party and by nobody else; pictures of the longest and shortest piece in all three text sizes, of Records empty, half and full, at two window sizes |
| **2. The quest book: the Story** | the seven acts as a group of their own (pages whose place or Lord is not built are left out and the line closes up over them), grey lines, new texts, groups, `lands` split off, the Reading List without what is not there, sorting and shapes | the generator's check: 0 faults; every key of today still there (compare with the old files); the Story reads as one line, with what is in the build and with everything; a world with finished pages keeps them; pictures of every chapter at two window sizes: nothing overlaps, no text cut |
| **3. The house** | set 4 in the Citadel, on its own lecterns | on a **copy** of an old world and in a new one: all 26 stand, each reached on foot, none in a wall; guarded rooms: only after the clear; a lectern with a player's book in it stays; two hunters read the same one; nobody can take it |
| **4. Loose leaves** | set 1 through raids | three raids in one ring give three different leaves, a fourth gives none twice; a party: each their own |
| **5. Eleven Questions** | the chapter, `lore_q*`, nudges, envelopes. `qu_4` with `v24` since the cistern stands | an envelope cannot be opened before, and can after; two hunters in one FTB team: one finishes the page, the other's envelope stays shut; no answer is found by the quest book's search or in its files; each question can be finished with what is in the build |
| **6. Fires, and the ash of today** | set 2, and v01 to v18 at the places that stand today | as piece 3, in old land and new; heights right in both; a hut built on the spot stays; signs readable from the side one comes from |
| **7. The Season** | clears by gate, five pages, 48 lines in Records | one gate cleared twice counts once; red and plain are the same gate; old saves open |
| **8. The new ash** | v19 to v33 and the pages of `vigil` and `lords`, each when its place or Lord is there. **Waits for the wasteland branch, place by place** | a page is in the file only if its place is; no page that cannot be done |
| **8b. The town** | set 7, the chapter `valley`, each page when its place or event is there. **Waits for the valley branch** | as piece 8 |
| **9. The seventh thing** | the king's stone, `z1`, `z2`, `z3`, `lo_seventh` | right word in three spellings, wrong word, empty name; two hunters: the second sees one flower and a gap, and can still do it; the word is in no language file and no log |
| **10. Secrets, pictures behind the chapters** | nine secrets, eleven pictures | each secret once; none visible before; pictures looked at, with text over them |
| **11. Everything together** | whole pack, two real clients, a full read-through in the game by somebody who has not read `LORE.md` | below |

Pieces 1 and 2 can run beside each other. 3, 4, 5 after 1. Everything that can be seen gets looked at and improved: the first version is not the end. The owner cares most about how it looks.

**Tests at the end**
1. Server and client self-test: no failures.
2. One hunter with **every** piece given by command: all of Records, the eleven answers, all pages finish. Nothing stands at 123 of 124.
2b. **An evening for three:** three hunters in a party, one of whom joins late, through a camp, a raid, two floors, a Lord and the Citadel: each reads, sees and is paid; nobody is shown anything unasked.
3. An old save (copy), played with these jars, saved, opened again: levels, pages, clears as before.
4. Time: looking for pieces costs under 0.05 ms a tick with four hunters in the Citadel.
5. A text check: no `Hollow Crown`, `Greywaste`, `Dreadmere` or other old name in any word a player sees; the king's name nowhere.
6. A report to `test-results` after every piece: what passed, what failed, what nobody looked at.

**Shared files.** `Milestones`, `StatusScreen`, `Net`, `Floors`, `Raids`, `GateRecord` and the language file: only one session at a time touches them; the wasteland's sessions must not. `GenQuests.java` belongs to this work alone.

**Limits.** Stop at **92 percent** of the week's usage, all sessions together; begin no new piece after 88. Commit and push after every piece. No install and no merge into `mc-1.21.1` without the owner's own yes.

## 4. Known traps
- The Citadel's own rooms carry room numbers for ever (`docs/overhaul/enemies.md`); use those, do not count again.
- Some of the rooms named may have no lectern today: then set one, if the cell is free.
- `Terrain.height` is right for the land, not for a floor in a ruin: ask the world for the first free cell near the offset.
- A lectern's book can be taken by its page's own button: with the click taken over, the game's lectern page never opens. A hopper or a comparator may still see the book.
- `LoreKeep` must not load chunks.
- A written book's page holds about 14 lines of 19 letters; let the generator break by the real width (`minecraft:default` font, 114 pixels), and `---` in the source always starts a page.
- Italic, bold and strike come from `*` and `**` in the source; keep nothing else.
- FTB reads titles from `lang/en_us.snbt` only.
