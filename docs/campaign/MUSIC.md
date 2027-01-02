# The campaign's own music

Owner, 2027-01-02: "a custom soundtrack would be nice along side the default one", then "Yes, make it all". Ten pieces, all ours, written and played by a program (`campaign/music/Score.java`); nothing was downloaded.

| Track | When | How |
|---|---|---|
| title | title screen | once, then a pause |
| town | within 70 blocks of the post house, and the friendly steps elsewhere | once, then a pause |
| travel | steps on the road | once, then a pause |
| explore | old and deep places | once, then a pause |
| tense | a scene where something is near | goes round |
| sad | the quiet, heavy scenes | once |
| battle | one of ours means the hunter, Tess or somebody of the story harm; and 6 seconds after | goes round |
| boss, boss2 | a boss bar is on the screen; boss2 for the largest | goes round |
| ending | the last scenes | once |

Most are made of one tune (`TUNE`), so that it is known again when it comes back.

**Rules (my picks, to be changed on the owner's word):**
- Under the game's own Music slider. At nought it runs on unheard.
- Never two at once. While ours plays, and for a minute after, the game's own music is silent. Then it may come, and a quiet piece of ours waits until it is over. Fights, tense and sad scenes do not wait.
- A piece that has been played to its end comes again after 3 to 5 minutes at the earliest.
- Nothing before the story has begun, and nothing in the gates, which have sounds of their own. After the story: the town's piece in town, fights with our monsters, and otherwise the game's own.

**Where:** `Tunes.java` decides on the server (each step of the story has its sound in `STEPS`), `client/TunesClient.java` plays and fades. The log says `[campaign music] town begins`.

**Making it again:** `bash campaign/music/make.sh [tracks...]` (wav, ogg, and a check with the game's own decoder). The ogg encoder is the ffmpeg that BlueStacks has on this PC; `FFMPEG=` names another. What goes round must be 1024k - 128 samples long plus 1024 more, or the game leaves a hole of 23 ms at the seam; `Score.java` does that and `check.sh` looks at it.

**Test in the pack:** `OPT=plain,music bash campaign/tools/pack-trial.sh look`.
