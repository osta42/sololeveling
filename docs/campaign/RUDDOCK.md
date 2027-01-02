# Ruddock: the one blow and the fight

Built 2027-01-01 in `campaign/` (`Ruddock.java`, `client/RuddockModel.java`, `tools/RuddockSkin.java`). Chapter 1, scenes 4 and 9. He is level 14 with about 410 health and never dies here.

**Scene 4, the square** (`Ruddock.toll`): he walks up, asks, and strikes once. No answer, parry or first blow changes it. Half a heart is left, the hunter lies on the ground for 4.5 seconds with dark edges to their sight, and cannot be killed in that time. He reads the air beside his left shoulder, says his lines and leaves. The step `toll` ends by itself.

**Scene 9, the pit** (`Ruddock.pit`): three parts, by his health.

| Part | Health | What he does |
|---|---|---|
| The collector | to 66% | Always opens with it, and stands his ground at dash range. The dash from the square, now with a sign: he sinks, draws the blade back, and it glints 0.3 s before he comes. His line is fixed 0.2 s before. Near him, two cuts |
| The pit | to 33% | Also cuts ropes: a ring shows where the slate lands, 1.9 s later. On him it takes a tenth of his health and stops him |
| The empty window | the rest | Three quick dashes, then his guard is open for 2.8 s: blows count 1.4 times |

- **The first parried dash stops the world for 1.2 seconds**, once in the story.
- What he takes of a whole health bar, before armour: dash 32%, cut 15%, slate 36%. Full armour takes off 35% of that; many falls take off some too ([FIGHTS.md](FIGHTS.md)). A cut shows itself for 0.7 s.
- No blow takes more than 15% of his health, so each part is seen. While his guard is up blows count 0.4 times, while he is open or reels 1.4 times.
- **Nobody dies there.** The hunter wakes where they came down with full health, he stands where he stood and keeps the part he had come to, and Tess says a line: a new one for each of the first five falls, then what it was that got them.
- Beaten he kneels, the step `ruddock` ends (500 XP), and the talk `ruddock` opens.

To try: `/campaign toll`, `/campaign ruddock` (the hunter's place then is where they wake).

Tests: `bash hollowcrown/tools/test-game.sh :campaign:runRuddockServer` (33 checks). Pictures: `:campaign:runTessShotsClient`.

**Still open:** the numbers have not been played by a person; the crane and hanging loads come with the Pit itself (now the slate falls out of the air); his steelyard; the choice of scene 10.
