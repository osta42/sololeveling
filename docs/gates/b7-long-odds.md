# Gate b7: The Long Odds
Rank B. Lord: the Croupier. 128 x 128 blocks with the river; the boat is 43 wide and 90 long, on two decks. Planned 2026-12-26. Drawing: `b7-long-odds.svg` / `.png`. Look: `docs/shots/gates/worlds/b7-long-odds.png`. The place, the dealt rule, the turned bet and the ending come from `README.md`. Everything else is Claude's choice, for the owner to change (section 15).

**How to read the numbers.** Places are (x, y, z): x grows east, z grows south, y 0 is where hunters' feet are. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level. "Share" is what a blow is given as `power(share)`.

## 1. In one paragraph
Night on a wide black river. You stand on a raft, and the raft is towed by a boat: a paddle wheel as big as a house, red and dripping, and over it three rows of lit windows, a sign of bulbs, two chimneys with crowns. A piano is playing. The banks go by, dark; there is a landing with five lamps, somebody could get off there. A little later the same landing goes by again. Nobody gets off the Long Odds: the game is not over, and while it is not over the house stays open. The guests played until only their clothes were left, and those still play. In the round hall in the bow stands the one who deals. He has a roulette wheel where his face should be, and he always wins, because he makes the rules. But they are the rules of the table, and he stands at it too. When he falls the house closes. The lamps go out from the stern to the bow, the great wheel runs down, and the landing with five lamps comes alongside, and stays.

## 2. The one idea: the rule holds for him as well
**He deals a card. What is on it holds for everybody at the table, hunters and house.** Whoever breaks it, pays. He knows the cards and means to catch you with them; you can catch him.

| Card | Its sign | The rule | A hunter pays | How he is made to pay |
|---|---|---|---|---|
| **The Boot** | a boot, white | *Keep moving.* | Standing within 1.3 blocks of one spot for 50 ticks. From tick 20 a ring closes round your feet | He glides without rest. Stand behind one of his own chip towers: he runs into it, and stands. A parried rake stops him too |
| **The Wheel** | a wheel, red and black | *Not on the lit colour.* | Every 9 seconds the ball runs, and one colour of the floor lights up for 50 ticks. Whoever is on it at the bell | He stands where the fight puts him. Let him begin a blow while he is on the lit colour: then he cannot step off |
| **The Eye** | an open eye, blue | *Guard your back.* | Being hit from behind. His cards come back the way they went | Any blow or shot into his back. He turns slowly, and not at all while a heavy blow runs |
| **The Coin** | a coin with a flame, gold | *Do not be the one who holds it.* | Someone holds the hot coin. After 8 seconds it bursts | Any hit passes it on: strike or shoot him and he has it. He passes it back by hitting you. It cannot go back within one second |

**So that it can be read in the middle of a fight**
1. **The card hangs over his own head**, one and a half blocks wide, turned to you. Whoever looks at him sees the rule.
2. The same card stands 9 blocks high on the north wall of the hall, lit.
3. The signs are pictures, each with its own colour. Red and black are only ever the floor.
4. When he deals, one short line on the screen: "The Boot: keep moving." It comes again, to you alone, when you are about to pay: "Move!"
5. **The thing the rule is about warns by itself**: the ring at your feet, the lit floor, the coin's ticking.
6. Two seconds pass between the card and the rule. **The first time a hunter breaks a card, in the whole fight, costs nothing**: a bell, the line, no more.

**What it costs a hunter: never anything of their own.** The house plays with its own chips. To pay is a burst of 0.5, no push, and one black chip on the house's pile.

**The two piles.** Left of the great card lies the house's pile, right of it yours. They can be seen from everywhere, and each payment is said: "House 1, you 2."
- **He pays:** a violet chip on your pile; he stands open for 40 ticks and takes a third more.
- **Your pile is full (3):** he is broke. He goes down on his knees, turns out his pockets, 110 ticks open. The pile goes.
- **The house's pile is full (3, and one more for each hunter after the first):** *The house collects* (section 8). It can be avoided whole. The pile goes.
- He cannot pay twice within 5 seconds, a hunter not within 3.

**Fair for one hunter.** No card needs a second person. The Eye is the one that is harder alone: that is why his heavy blows hold him still for a second and a half, long enough to walk round him.

## 3. Layout
| Area | Place | Size | For |
|---|---|---|---|
| A The raft | (0, 0, 58) | 17 x 12 | The way in. The wheel turns before you, the boat over it |
| B The gangway and the after deck | from (±16, 0, 54) to (0, 0, 27) | 4 wide | Past the wheel, so near that it wets you |
| C The saloon | (0, 0, 13) | 33 x 22, 14 high | First fight. Tables, a bar, a piano that plays by itself, a balcony round it, two flights of stairs |
| D The arcade | (0, 0, -9) | 33 x 20, 7 high | Four rows of machines |
| E The cabinets | (0, 8, -9) | 33 x 20, 6 high | Over the arcade: one long table, sofas, doors to the gallery |
| F The gallery | x ±18 to ±20, y 8 | 3 wide | Outside, over the river |
| G The hall | (0, 0, -36) | 34 across, 21 high | The Croupier's ground: the floor is a wheel of twelve fields, red and black |
| H The bow | (0, 0, -57) | small | A flagstaff and the dark |

- **Nobody has to jump.** Who goes over the rail falls 4 blocks toward the river and is set back for a tenth of their health.
- **Three depths:** the great wheel; the lit house; the banks, that go by.

### Two arrangements
| | 0 | 1 |
|---|---|---|
| The gangway | in the west | in the east |
| Second fight | in the arcade: straight on under the balcony | in the cabinets: up the stairs |
| Way to the hall | through the arcade's north door | out onto the gallery, down a stair outside, in by the hall's side door |
| Side way | the cabinets | the arcade |
| The bar, the piano, the lifeboat | one side | the other |

## 4. Materials, light, colour
Mostly Minecraft blocks: birch planks and stripped birch for the white house, mangrove and dark oak for hull and wainscot, spruce for decks, green, red and black concrete and wool for the hall's floor, red and green carpet, yellow panes, froglights and lanterns, real water for the river. Gold, iron or anything worth digging is not laid.
- **Accent:** the green of the table, `0x3FC98A`. The lamps are warm gold.
- **Warnings: violet, `0xC890FF`.** Neither the gold, nor the green, nor red and black. All blows warn in violet.
- **Night:** indigo sky, a moon in the north-east, stars, low dark hills. Fog from 40 blocks, blue. Shadows are blue, never black.
- **Red gate:** a red moon, and red lamps.

## 5. The river goes by
The boat cannot really sail. So the banks do: hills, poplars, a church, a mill, the landing with five lamps, going past from north to south, about 3 blocks a second. **It is always the same church and the same landing**, every hundred seconds. Foam runs back along the hull. The wheel turns, water runs off its boards.

## 6. Carved shapes
| Shape | Boxes, about | Moves |
|---|---|---|
| `hall` | 3,500 | Fittings of the whole boat: gilt lines, sign, chandeliers, bottles, chimneys' crowns, foam. The bulbs of the sign run |
| `paddle` | 500 | The great wheel |
| `shore` | 1,800 | Banks; at the end the landing, which comes alongside |
| `machine`, `table`, `piano`, `chandelier` | 60 to 200 each | Reels, keys |
| `card` | 250 | The great card, four signs and a back; turns over |
| `floating` | in the Lord | The card over his head |
| `chips` | 60 | One pile: as many as its number |
| `red`, `black` | 60 each | The lit fields |
| `ball` | 20 | Runs round the rail |
| `tower` | 80 | A chip tower: falls, stands, is knocked over |
| `thrown` | 20 | A card in flight |
| `cups` | 60 | Three great cards, face down (section 8, phase 2) |
| `wave` | 200 | The house collects |
| `grille`, `lifeboat`, `till`, `leaving` | 60 to 200 | Doors; hidden thing; the hold; the guests going ashore |
| creatures | 200 to 500 each | |

## 7. Creatures: three kinds and an elite
They wake as a hunter comes within 12 blocks, never more than six for one hunter.

**The punter** (evening clothes with nobody in them, and for a head a die; 0.7 x 2.0; health 1.0, damage 1.0, speed 0.29). *Its work: to come at you, and tell you how.* Eight. **Before each attack the die rolls, and what is on top is what comes:**
- 1 or 2: it trips over its own feet. 34 ticks open.
- 3 or 4, *cane*: 12 ticks of warning, share 0.9, parry.
- 5, *lunge*: a line of 6 blocks, 15 ticks, share 1.0, parry.
- 6, *double*: cane twice, 12 and 24 ticks, share 0.9 each.

**The stake** (a pile of chips on two short legs; 0.9 x 1.7; health 1.3, damage 1.0, speed 0.25). *Its work: to stand in the way and to roll you down.* Five.
- **Its height is its health:** every chip lost is seen.
- *Roll:* it lies down on its edge and rolls 9 blocks, 18 ticks of warning, share 1.0. Against a wall or table it falls over: 40 ticks open.
- *Spill:* near by, it lets its chips fall in a ring 2.2 wide, 16 ticks of warning, share 0.8. Not to be parried.

**The sleight** (a pair of white gloves with a pack of cards; flies, 0.8 x 0.8; health 0.6, damage 0.8). *Its work: to throw, and to be elsewhere.* Five.
- *Fan:* three cards from up to 13 blocks, 16 ticks of warning, share 0.6 each, parry.
- *Now you see it:* struck, or a hunter within 3 blocks: it claps, and is 6 blocks away. Not again for 5 seconds.

**The Pit Boss** (elite; 1.4 x 3.2; health 7.0, damage 1.5, speed 0.24). A doorman whose waistcoat does not close, because there is a machine in his chest. **He pulls his own arm, and three reels turn:** for 34 ticks one sees them stop, one after the other.
- Three hammers, *slam:* both fists, a circle of 3 before him, share 1.5; then 36 ticks open.
- Three coins, *payout:* coins from his chest in a cone 8 long, share 0.35 up to four times.
- Three arrows, *shown out:* a run of 9 blocks, share 1.3, parry; against a wall 44 ticks open.
- Mixed: nothing. He looks down at himself, 50 ticks open.
- **Three hits while the reels turn: TILT.** He stands and shakes, 60 ticks open.

19 for one hunter: saloon 4 punters, 2 stakes, 2 sleights; second fight Pit Boss, 2 punters, 2 stakes, 2 sleights; side way 2 punters, 1 stake, 1 sleight. In a red gate the side way holds a guest, the Ferrous Wroughtnaut; without that mod a second Pit Boss.

## 8. The Lord: the Croupier
6 blocks, 1.5 wide; health and armour as every B Lord; two phases (red: three). Thin, in a green waistcoat, tails and spats. For a face a wheel, with an ivory ball in it that runs when he thinks. Behind his head a ruff of nine great cards. In his hand the rake, as long as he is.

| Attack | Warning | What it does | How to answer | After it |
|---|---|---|---|---|
| **Rake** | 20 ticks: it goes back, a violet bow on the floor | Everything within 5.6 blocks, 200 degrees. Share 1.3 | Out of reach, or parry | **30 open**; parried 50 |
| **Deal** | 16 ticks: five violet lines | Five cards fly out 15 blocks. Share 0.6. They stick at the end, and 30 ticks later come back to his hand on the same lines | Stand between the lines, and look round. A parried card stays away | 20 |
| **Chips** | 26 ticks: three violet rings | Three towers of chips fall, share 1.1, circle 1.7. **They stand there for 14 seconds**: cover from his cards, and he runs into them | Step aside | 16 |
| **Draw in** | 20 ticks: the rake over a hunter, a line to him | From 6 to 12 blocks: he hooks one and draws them to him, and after 30 ticks throws them over the table. Share 0.9 | Parry the hook; **another hunter's blow frees at once**; alone: hit him three times while he holds you | 34 |
| **The house collects** | 50 ticks: he pushes the pile into the middle, a bell | A wall of chips goes over the whole floor from north to south, share 1.4, with two gaps 5 wide, marked in white from the first tick | Into a gap | 40 |
| **Find the lady** (from phase 2) | | He folds up into three great cards, face down. They change places four times, then lie still. Strike the right one within 6 seconds: he falls out of it and **pays**. The wrong one bursts: share 0.6, and he is behind you with the rake (a full warning) | Watch the one with the bent corner | |

- **Dealing** takes 36 ticks. He stands, and he can be hurt.
- **Phase 1:** one card at a time, a new one every 32 seconds, none twice before all four were seen.
- **Phase 2, "Double down":** two cards at once, one left and one right over his head. And Find the lady.
- **Red gate, phase 3, "Everything":** both piles are full at 2.
- He cannot be stuck: a hunter away over 24 blocks, and he goes after them, or in the hall waits by his card.
- He is never still long enough to be only shot at: after 6 seconds without a hunter within 9 blocks he comes.

## 9. The clears
- **Purge:** saloon, second fight; then the brass grille before the hall folds up. For one hunter about 13 minutes in all: 4, 4, and 5 for him.
- **Hunt:** he walks the boat from the start, with half the guests about. The Boot, the Eye and the Coin hold everywhere, the Wheel only in the hall. At the second phase he goes back to his table.
- **Hold:** in the hall. In its middle stands the **till**, with what the guests put in. The house wants it. Six waves come by the doors. When it is held the till sinks into the floor and he comes himself.
- Side way: need not be cleared. It has the way to the hidden thing.

## 10. The hidden thing
On the gallery, over the river, hangs a small boat, half let down. In it a blanket, a child's shoe box with bread in it, two oars, a lantern that was never lit. *Somebody meant to leave.* Use it: the lantern burns. In the ending it is let down and rows away by itself, ahead of all others. One piece of the gate's spoils for the finder.

## 11. The ending
| Tick | What happens |
|---|---|
| 0 | The wheel in his face runs down. The ball falls into the green field: nobody's |
| 30 | He lays the rake on the table. His clothes sink together |
| 60 | A bell, twice. "The house is closed." |
| 70 to 170 | **The lamps go out, from the stern to the bow**, a row at a time |
| 80 to 200 | The great wheel turns more slowly, and stops. The piano loses its tune |
| 120 to 220 | The banks slow down. The landing with five lamps comes alongside. A soft knock through the whole boat |
| 200 to 300 | Small lights go down the plank, one after another, up the bank and away |
| 220 on | It gets light: grey, then rose. The first bird |

340 ticks. The chest stands in the middle of the table.

## 12. Sounds and words
Only the game's own sounds with other pitch. The piano: note blocks, a tune of our own of 16 bars, a little out of tune, from the saloon. Rolling dice: bone and wood. Chips: stone buttons and chain. Cards: page turns. The ball: a wooden click that slows down. The coin: a clock, faster and faster. Boat: a horn at the beginning of the Lord's fight.

Words: names of gate, Lord and creatures; "The Boot: keep moving." "The Wheel: not on the lit colour." "The Eye: guard your back." "The Coin: pass it on."; "Move!" "Off that colour!" "From behind." "You hold it: hit him!"; "House %s, you %s."; "The house pays." "The house is broke." "The house collects."; "Double down." "Everything."; "The house is closed."; "Somebody meant to leave."

## 13. Numbers against the limits of rank B
| | Limit | Here |
|---|---|---|
| Size | 130 | 128 |
| Blocks | 160,000 | about 65,000, half of it river |
| Kinds, creatures for one hunter | 3 and an elite, 19 | the same |
| Areas before the Lord | 2 and a side way | the same |
| Phases, attacks | 2 (red 3), 6 | the same; the cards besides |
| Carved | 24,000 | about 13,000 |
| In view, moving | 45, 15 | about 35, 15 |

## 14. What is kept fair
- Nothing here takes, moves or uses up anything a hunter owns.
- Every card can be answered by melee, bow and spell alike.
- The cards never punish hitting him.
- The payment of 0.5 cannot kill: it leaves one heart.
- With two cards at once, their demands never contradict each other.

## 15. Claude's choices, for the owner to change
1. The rules hold for the Lord too. That is what "bets can be turned" means here.
2. Four cards. More can be added, each needs a sign, a warning and a way to make him pay.
3. A first breach of each card is free.
4. Piles of three; the price is damage, never items.
5. Heads: a die for the guests, a roulette wheel for the Lord.
6. The die and the reels show what comes. The fight against the guests is reading, too.
7. The banks go by and repeat.
8. Violet for warnings.
9. The hold is in the hall and is about the till.
10. The guest of a red gate is the Ferrous Wroughtnaut.
11. No real game of chance: nothing is staked, and no luck decides over a hunter's loot.
12. The names punter, stake, sleight, Pit Boss: words of the trade.

## 16. For whoever builds it
`GateB7` (the gate), `GateB7Place` (blocks), `GateB7Table` (one fight: cards, piles, ball, coin, towers, ending), `GateB7Folk` (punter, stake, sleight), `GateB7Boss` (Pit Boss), `GateB7Croupier`, `GateB7Bodies`, `GateB7Shapes`, `client/GateB7Art`.

`GateB7Shapes` carves the fittings, `GateB7Bodies` the creatures and the signs. Pictures: `bash tools/gate-preview/run.sh b7`; what it should show is in `tools/gate-preview/gates/b7.txt`.

## 17. As built, 2026-12-26
Everything of sections 1 to 12 is built. No game has been run. What came out otherwise:
- **The green round the fields belongs to nobody, so it is lit with either colour.** Without that the rim and the middle would always be safe and the Wheel no rule.
- **He catches himself by the Boot in two ways only:** he runs into one of his own towers, or his rake is parried. He never simply stands.
- **While he collects, folds up or changes phase the cards rest.** One thing at a time to read.
- **The house collects only when he is in the hall.** In a hunt he waits with it until he is back.
- How many waves a hold has, the base decides (five in the offline check); a sixth is ready.
- Paying costs half a share, never more than leaves one heart, and not again within 3 seconds.
- Each card has its own sign and colour, and shows in four ways: the great cards at the north wall, the card over his head (hung lower and beside him where the ceiling is low), a line of text, and a sound. The boot is white, the wheel red, the eye blue, the coin amber.
- The sign with the wheel and four cards stands 7 blocks higher than in the concept, on struts: from the raft the paddle wheel would hide it.
- The windows are orange glass with drawn curtains, light behind them. They go out with the lamps, from the stern to the bow.
- The hall's felt is real wool with thin carved felt on it, so that the fields have straight edges.
- The punter's hat stays where it is while the die rolls under it.
- The wall of chips is as wide as the round hall is where it stands: it grows toward the middle.
- In the second arrangement a hunt has him in the cabinets upstairs. He is too tall for the stairs; he fights there until his second phase, and then stands at his table.

Offline: both arrangements, all three clears: heart, chest, anchor and every creature reached on foot. In a purge the hall is shut until the second fight is won. Blocks about 51,000 of 160,000, carved about 9,000 of 24,000.

**Only a game can show:** whether the rule is read in time in the middle of a fight, and whether 40 ticks before it holds are enough; whether two cards at once are too much for one hunter; how often he catches himself; whether the grace of the first breach is noticed; the draw-in near a rail; the ending's timing; how bright the lit fields are with shaders; the smoke, foam and banks in motion.
