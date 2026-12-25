# T24: PASSED, the three bosses really lose health

The Possessed Paladin, the Cloud Golem and the Obliterator now lose 1,235 to 1,288 health a second under blows of 3,000. In T23 it was 23 to 33. Self-test **813 passed, 0 failed**.

**One thing to fix before the install:** the mods list still shows **2.68.4**. `gradle.properties` says 2.68.5, but `version` in `src/main/resources/META-INF/neoforge.mods.toml` was not raised. The new code is in the jar and ran in every test here.

Commit 10421f5 (`mod_version` 2.68.5), Hollow Crown 0.19.2, Legendary Monsters 2.2.4, Silent Gear Expansion 2.6.1, whole pack copy. Level 100 hunter, normal difficulty, on an obsidian platform in the air.

Everything below is `getHealth()` read right before and right after each `hurt()`, set beside `LivingDamageEvent.Post` of the same blow.

## (1) 120 blows of 3,000 in a minute, health raised to 400,000

| Boss | First blow that landed whole | Event says | Health really lost | A second | In T23 | Blows where they differ by more than 1 |
|---|---|---|---|---|---|---|
| Possessed Paladin | 2,240 | 77,288 | 77,288 | **1,288** | 33 | 0 of 112 |
| Cloud Golem | 2,070 (the second, see below) | 74,121 | 74,120 | **1,235** | 23 | 0 of 120 |
| The Obliterator | 1,875 | 76,292 | 76,292 | **1,272** | 26 | 0 of 116 |

- The limit is an average, not a wall in each second: the first two blows together took about 5,000 from each boss, then the next was worth nothing. That is how `CitadelSpoils.Pace` is written (a blow lands whole and counts against the seconds after it).
- **The Cloud Golem** counts some blows as only about 2 to 4 health, the very first among them. That is his own shell: his `hurt` turns any blow into 4 while he can be broken and is not. It explains why he is slightly below 1,250.
- Between the blows no health was lost or gained. The client showed the same health as the server.

## (2) With their own health

| | Possessed Paladin | Cloud Golem | The Obliterator |
|---|---|---|---|
| Health at the level it rolled | 11,688 | 16,511 | 14,981 |
| Dead after | 12.5 s | 12.5 s | 13.0 s |
| Death events | 1 | 1 | 1 |
| Another blow on the dead boss | refused, still 1 | refused, still 1 | refused, still 1 |
| Death animation | plays, gone after 14.0 s | falls apart, gone after 2.1 s | bursts apart, gone after 5.1 s |
| Drops, once | corrupted soul, soul great sword, skill rune | air rune, atmospheric boots, skill rune | 2 portal shards, skill rune |
| Client: health and boss bar | 0 and 0 | 0 and 0 | 0 and 0 |

In the Paladin's pictures the camera stands inside him, so they show that the animation plays, not how it looks from outside. In his second phase his bar is called "Orion, The Fractured Omen"; that is the boss mod's own name.

## (3) Blows of 60
20 blows each, health as the event says every time: Paladin 840 (44.8 at first), Golem 591 (41.4; the first 2.0, his shell), Obliterator 778 (37.5).

## (4) Parries, blocks and phase changes
Blows refused, and none of them cost health:

| Boss | Refused | When (attack state) |
|---|---|---|
| Possessed Paladin | 27 | 15 while he changes phase (26), the rest parries and blocks (0, 5, 9) |
| Cloud Golem | 5 | state 21 |
| The Obliterator | 14 | 9 in state 2, on both sides of his phase change, and 5 others (21, 32, 35, 47) |

The Paladin went to phase 2 at 5,003 of 11,688 and the Obliterator at 8,955 of 14,981. The Obliterator's third phase was not seen as one in this short fight.

## (5) `/kill` and healing
- `/kill` killed each at the first try, one death event, client at 0. The boss mod itself lets the Paladin parry `/kill` in some moments; that did not happen here.
- `heal(5000)` gave each exactly 5,000 back, and the client showed the same two seconds later.

## (6) Log and self-test
- No mixin error naming Solo Leveling or Legendary Monsters in either whole pack log.
- `runSelftestServer`: 813 passed, 0 failed.

## How it was run
No tool for this was in the repository: `T24Trial.java.txt`, copied in for each run and taken out again; no mod code was changed. My first run asked for `legendary_monsters:possessed_paladin`. The mod spells it `posessed_paladin`, and Minecraft gives a pig for an unknown name. That part is thrown away; the Paladin's numbers come from a second run that checks the class first. The fights were not in the Citadel itself and the blows came from code, not from a hand.
