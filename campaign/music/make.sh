#!/usr/bin/env bash
# Makes the campaign's music and puts it into the mod: wav (Score.java), then ogg (an ffmpeg that can write vorbis; here the one
# BlueStacks brings, FFMPEG=... for another), then a listen with the game's own decoder.   bash campaign/music/make.sh [tracks...]
cd "$(git rev-parse --show-toplevel)" || exit 1
ff="${FFMPEG:-/c/Program Files/BlueStacks_nxt/ffmpeg.exe}"; to=campaign/src/main/resources/assets/hunter_campaign/sounds/music
[ $# -eq 0 ] && set -- title town travel explore tense sad battle boss boss2 ending
mkdir -p campaign/run/music "$to"; java -Xmx3g campaign/music/Score.java campaign/run/music "$@" || exit 1
for t in "$@"; do "$ff" -hide_banner -loglevel error -y -i campaign/run/music/$t.wav -c:a vorbis -strict -2 -ac 2 -q:a 7 campaign/run/music/$t.ogg || echo "FAIL $t" & done; wait
bash campaign/music/check.sh campaign/run/music "$@" || exit 1
for t in "$@"; do cp campaign/run/music/$t.ogg "$to/"; done
