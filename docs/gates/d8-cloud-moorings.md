# Gate d8: Cloud Moorings

Rank D. Lord: Cumulonimbus of the pack (`legendary_monsters:cloud_golem`), here **The Standing Warning**. Where its mod is missing, an original Lord of the same name stands in. Every choice here is Claude's default, for the owner to change. Colour: pale sky `0x9CD4F0`. **Warnings: magenta `0xFF3CA0`**: nothing else here is pink-red.

A harbour for boats that sail on cloud. Long before evening somebody hung out the storm warning, two black cones on the signal mast, and no boat was let go. The storm did not come and the warning was never taken down. So the storm had to be there. The boats still pull at their ropes.

## The one rule: lightning takes the highest
About every nine seconds the storm feels for the highest thing. 44 ticks of crackling, a magenta ring on whoever stands highest; for the last 14 ticks the ring no longer follows. Then it strikes: 18% of a hunter's health, 2.2 blocks round.
- **Stand on the low step** (2 below the deck) and no hunter is the highest: it takes the **copper mast nearest to the Lord** instead. If he is within 5 blocks of that mast he is earthed: 5 seconds slow and open (a quarter more damage), and he loses 3 of 100.
- **From half his health the swell comes** between two strikes: the cloud rises over the low step (40 ticks of warning along the whole step, then 30 ticks). Who is still down there loses 12% and is thrown up onto the deck. So: down for the lightning, up for the swell.
- One hunter alone can always step out of the ring instead. A party can choose who is highest.

## Layout
x east, z south, y 0 the decks. Hunters arrive in the south, look north over open cloud at the round deck, the signal mast and the storm behind it.

| Place | Middle | Size | Floor |
|---|---|---|---|
| Landing (entry) | 0, 31 | 5 round | 0 |
| The quay (the one area) | -19, 13 (arrangement 1: 19, 13) | 20 by 16, a low step along its outer side, 2 copper masts, the harbour office | 0, -2 |
| The Turning Deck, the Lord's ground | 0, -14 | flat to 12.5, one stair round it, the low step from 14 to 18 | 0, -1, -2 |
| Three copper masts on the deck | 9.5 from its middle | 7 high, lightning rod on top | |
| The signal mast with its two cones, and the last ferry | north of the deck | | |
| Hidden: a jetty with one bench | the far side from the quay | | 0 |

Ways: landing, walkway, quay, walkway, deck. Rails on every edge but where a boat lies. Stairs, never a jump. Under everything tall piles go down into the cloud. A fall costs a tenth.

Real blocks: decks, piles, rails, masts, the office, crates, bollards. Carved: boats, ferry, cones, bolt, swell, everything alive. Painted on the sky, each round from where the hunter stands: the sea of cloud and the storm tower.

## Creatures: ten, and the Lord
At most six awake.
- **Fender** (charges; health 0.9, damage 0.9): a ball of old rope and cork that kept boats off the pier. *Roll*: 16 ticks, a lane of 9, it comes rolling and throws you; it stops at an edge. Parried, it spins on the spot, open. *Lash*: 14 ticks, its loose end whips round, 3.4 wide.
- **Oilskin** (grabs; health 1.0, damage 1.0): a harbour hand's coat and hat with nobody in them, and a boathook. *Hook*: 18 ticks, a lane of 7, pulls you to it, up from the low step or off your ground. *Jab*: 13 ticks. It keeps its distance and gives ground.

Both can be parried. They work together: one pulls you up into the lightning, the other pushes.

## The stand-in Lord: The Standing Warning
Four blocks tall: a cloud with an anvil for a head, light moving in its belly, a harbour master's coat of rain, the signal mast's two black cones in one hand. Rank D, one phase and a turn at half.

| Attack | Warning | |
|---|---|---|
| Fork | 18 ticks, sweep of the mast, can be parried | 1.0 |
| Gust | 22 ticks, a cone 9 long | 0.6, throws far |
| Hail | 24 ticks each, three rings | 0.7 |
| Downpour | 24 ticks, it goes up as cloud and comes down as rain in a ring | 1.3, then open |

At half it goes black, the sky too, and the swell begins.

## Clears
Purge: the quay, then the deck. Hunt: the Lord walks from the start with a third of the creatures. Lightning in both, wherever he is.

## The ending: the boats sail (14 seconds)
The cones come down the mast. The storm tower tears open and it is evening, gold and rose. One rope after another slips; sails are shaken out; the boats turn and go, west, lamps lit. The ferry last, with its bell.

## To find
On the jetty nobody looks at, a bench, a small suitcase on it and a ticket: "One, single. For yesterday." One piece of the gate's spoils.

## As built (testing PC, 2026-12-26)
The picture `docs/shots/gates/worlds/d8-cloud-moorings.png` is the built place from the preview tool, not a concept drawn before it.

- **Files:** `GateD8` (what happens when), `GateD8Place` (ground), `GateD8Storm` (lightning, the copper masts, the swell), `GateD8Hands` (fender, oilskin), `GateD8Warning` (stand-in Lord), `GateD8Shapes`, `GateD8Bodies`, `client/GateD8Art`, `client/GateD8Clouds` (the painted cloud).
- **Checked without a game:** it compiles; walk check for both arrangements, purge and hunt, without a fault: heart, chest and every creature can be walked to, the Lord goes over all of it; 4,786 of 90,000 blocks, 7,946 of 24,000 boxes. Every view, creature and prop was drawn and looked at.
- **The cloud** was first carved from boxes. However they were laid it looked like stone or paper, so the far cloud is painted with soft rounds, about 160 of them, and those behind the hunter are skipped. The Lord and the swell, which one comes near to, are cut into small upright columns, as blocks are.
- **The oilskin's boathook** is thrown on a line and comes back.

**What only a game can show:**
- Whether the painted cloud moves rightly as one walks (the preview has one fixed eye for it), how it looks from the low step and in a fall, and what it costs in frame rate.
- Whether the pack's Cumulonimbus stays on the deck, and whether standing by a copper mast really earths him; whether his own moves leave time for lightning and swell.
- Whether lightning on whoever is highest is understood without being told, alone and in a party.
- Pushes near the edges: how often one falls off, and whether the way back is quick enough.
- The end: boats clear of the masts and of each other as they turn west; sounds.
