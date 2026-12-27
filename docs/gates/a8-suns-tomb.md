# Gate a8: The Sun's Tomb

Rank A. Pack Lord: `cataclysm:ancient_remnant`. Built on the testing PC from the draft of eddiespc (`claude/draft-a8`: the ground and the sun's path). All names are placeholders.

![The Sun's Tomb](../shots/gates/worlds/a8-suns-tomb.png)

## The story
They were afraid of the first evening. So the sun was fetched down on a litter and a tomb built that never lets it lie: eight stone arms round a court, handing it on from palm to palm, so that it cannot set. The sky has been dark ever since, with all its stars out, over a desert that has had noon for a thousand years. One hand has fallen off and lies beside the way in. The household still weeps, polishes and carries sunshades. The digger of the grave is still waiting for the body.

## What it asks
**Stay in the shade, and the shade moves.**
- The paving tells it: gold is sunlight, blue is shade. The gate reckons real shadows, from where the sun is, over the walls, towers, stones and arms that stand there. When it moves, every shadow moves.
- About 2.5 seconds in the light do nothing, then it smokes and hisses, and after 5 seconds it takes 3% of a hunter's health each second. Shade cools four times as fast as light heats.
- The household's gold is hard while the light is on it: they take **half**. In the shade it is cold and dull, and they take all. So draw them into the shade.
- With the Lord there the light **breaks**: a bell four times in 3.2 seconds, the sky whitens, violet rings round those who stand in the light. Then it strikes whoever is not in shade (24%).
- The stones of the court are the shade, and also the answer to its Lord: what charges into one stands stunned, but the stone breaks, to half its height, then to nothing. Six stones, twelve such chances, and less shade each time.
- What is large throws shade too: the Canopist's sunshade, and the Lord itself.

Warnings are violet, because everything here is gold and the shade is blue.

## The place
161 long and 125 wide. Two arrangements: the way leads through the roofed hall in the west or in the east, the side way lies on the other side, the court's six stones stand differently, and the sun starts in another hand.

| Part | Where (z, south is +) | What |
|---|---|---|
| The way in | 70 to 51 | between two towers of 27 blocks; the fallen hand beside it |
| Forecourt (area 1) | 51 to 33 | four standing stones; the anchor of a hold |
| Bier | 32 to 8 | the litter the sun was brought on, on a platform nobody needs to climb |
| Hall (area 2) | 30 to 10 | six pillars, holes in the roof, so patches of light on the floor |
| Side way | 30 to 10, other side | folded sunshades, two scarabs or a red gate's guest, the hidden thing |
| Court of hours (area 3) | 7 to -9 | a sundial that cannot tell the time |
| Door | -14 | seven bronze slats with a shut eye: sinks when the three areas are down |
| The court | round 0, -40, radius 25 | six stones, seven arms of 35 blocks round it, the sun 52 up |

## Who is there
| | Health | What it does | The answer |
|---|---|---|---|
| Gilded Mourner | 1.1 | a wide cut; or two cuts, the second just when one would strike back | parry; wait for the second |
| Mirrorman | 1.5 | in the light: a beam 15 long, warned of for 30 ticks; near: a blow with the mirror | shade: he then has no beam, and one that is overtaken by a shadow stands open |
| Ember Scarab | 1.0 | rolls its ball 9 blocks straight on; bites | have a wall behind you: it lands on its back |
| Canopist (elite) | 6 | a sweep all round, a thrust 7 long with the sunshade shut | its shade is yours as well, until it shuts it |

A purge has 6 + 8 + 8 creatures and 2 in the side way (24, two of them Canopists; more for more hunters), never more than 6 awake for one hunter.

## The Lord
The **Ancient Remnant** rises at the north end of the court. It brings its own moves; ours are what the place does:

| Phase | The sun | Besides |
|---|---|---|
| 1 | goes from hand to hand | the light breaks about every 20 seconds, then it is handed on |
| 2 | is thrown right across the court: at the middle of its way there is hardly any shade | drops of it fall where hunters stand (violet ring, 1.7 s) |
| 3 | nobody holds it: it circles low over the court, once in 55 seconds, with long shadows that sweep round | the light breaks every 16 seconds, drops go on |

- **Running into stones:** from Cataclysm's code it stuns itself when its charge hits a wall. No word of that reaches us, so the gate watches how it stops: from a run to nearly nothing beside a stone. The stone then breaks (by the gate's code, since guests may not change blocks), it loses 3% and half its posture and is slowed for 4 seconds.
- Arrows do nothing to it unless it is stunned: archers wait for that, or hold the household off.
- `ambushes()` is off: it is 4.35 wide, and the base does not ask whether it fits.
- **Without the mod:** the **Undertaker of the Sun**, ours, 7.4 blocks tall and 3.6 wide: a coffin of stone on legs, with a spade. Charge (into a stone: its doors fly open, 5 seconds, a third more damage), cleave (9.6 long), sweep of the spade (7 round), three heaps of stone. It takes a fifth less while its doors are shut.

## Three ways to clear
- **Purge:** three areas, each time one is down the sun is handed on; then the door, the court.
- **Hunt:** the Lord stands in the court of hours from the start; at its second phase it goes to the court. Nine creatures instead of 24.
- **Hold:** the jar with the last night in it, in the forecourt; waves from both sides; the Lord comes from the hall's side, and the four stones there do what the six of the court do.
- **Red:** the guest `cataclysm:coralssus` in the side way (a Canopist without the mod).

## The ending (16 seconds)
The last bell. The hands open and let go. The sun lifts, goes west over the dunes, and sets. The sky goes orange, then blue. The hands close, like hands that sleep, and the shade lies everywhere. In the side way a small lamp is lit.

## The hidden thing
In the side way a clay lamp that was never lit stands among folded sunshades. Whoever lights it: "A lamp, never lit. Someone here had hoped for evening."

## As built
The world picture is made from the preview (arrangement 1, view `high`); there was no concept picture for this gate.

Checked with the preview, 26 December 2026, no game run:
- compiles; 2,234 boxes of 24,000; 71,865 and 71,862 blocks of 200,000
- both arrangements, each as PURGE (24 creatures), HUNT (9) and HOLD (20 in waves): heart, anchor and chest are reached on foot, every creature of every group can be walked to, the canopist and the stand-in Lord (3.6 wide) reach both the heart and the entry
- all 48 views and all sheets of creatures and things looked at. Put right after that: arms that swung inward, the spade's slant in every act, the shut umbrella, the dead scarab in the air, a patchy sun, grey blocks in the teal bands, dark dunes, cameras behind stones

The preview shades things that glow and holds the sun in place in views that only change the mood, so "night" and "setting" still show it there.

Only a game can show:
- the Ancient Remnant itself: whether its charge into a stone is noticed (by its sudden stop), whether it is then stunned, and whether it fits the doors and the way in (4.35 wide; the walk check used the stand-in, 3.6 wide)
- what the moving shadows cost in frame rate, as paving is changed block by block
- whether five seconds of sun before the burning feels fair, and whether shade is easy to read
- the flare with shaders on, and whether the sun and the hands are still drawn from the far end
- sounds, particles, and the guest creature
