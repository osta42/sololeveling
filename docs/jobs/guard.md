# Guards (2026-12-25, not tested)
All 20 on the `guard` list share these moves; sizes follow the creature's width and height. The Citadel's own moves, where it has them, come first (docs/jobs/citadel.md).

- **Walking.** While hunters are farther off than its reach, a guard stands between them and a weaker ally within 12 blocks: casters and shooters first, then the nearest with less health. Without one it walks as its own mod made it. Up close it always fights in its own way.
- **Raised guard.** 0.7 s to raise (a clank, a wall of pale blue light growing upwards), then up to 4.2 s at three fifths of its walking speed. It turns slowly: a hunter who runs round it gets past.
  - From ahead (about 80 degrees to each side) 30% of a blow lands. From the side everything lands.
  - An ally close behind it, with the guard between it and the hunter, takes 60%.
  - It breaks by a blade or shot from behind, by posture (what the shield stops counts as posture in full), or once it has stopped 15% of the guard's health. The wall gets thinner as it wears out.
  - Broken from behind or worn out: it stands open for 1.3 s. Broken by posture: the usual stagger.
- **Sweep.** Half of the time instead of the guard if somebody is near, and always after a guard that held. 1.1 s of warning: an orange arc on the ground, exactly as far as it reaches (half its width and 3.4 blocks), 80 degrees to each side. It stops turning for the last half second. The blade passes from one side to the other, 1.25 of its blow, throws 1.4 times its usual distance, and can be parried.
- Then 6 to 9.5 s until the next.

## Never unkillable
- If the creature's own shield stops the blow, ours does nothing to it. A creature already blocking in its own way gets only the sweep.
- One guard stops at most 15% of its health, whoever it covers. A caster's shield and a guard never work on the same blow, and casters do not shield guards.
- Not known: shields other mods build in without telling the game (they lower the damage before anyone can see it). There both can count, for the 4 s and the 15% above.
