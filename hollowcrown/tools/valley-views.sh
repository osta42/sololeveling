#!/usr/bin/env bash
# Prints the valley's camera list for the picture runs: name x y z yaw pitch. The same spots before and after a change.
#   bash hollowcrown/tools/valley-views.sh > hollowcrown/run/views-valley.txt
v() { # name, x, z, blocks above the ground, look at x, look at z, pitch
  awk -v n="$1" -v x="$2" -v z="$3" -v u="$4" -v tx="$5" -v tz="$6" -v p="$7" 'BEGIN{printf "%s %s +%s %s %.1f %s\n", n, x, u, z, atan2(-(tx-x), tz-z)*57.29578, p}'
}
v 01-citadel-afar -430 330 70 0 0 10
v 02-from-causeway 0 212 9 0 330 4
v 03-meadow-looking-in 215 235 8 0 20 -8
v 04-old-ring-300 -250 -215 32 -420 -330 14
v 05-avenue 3 318 8 0 214 0
v 05b-avenue-above 40 420 34 0 214 14
v 06-flower-meadow -360 180 5 -460 230 6
v 07-deep-forest 616 -110 3 590 -170 -8
v 08-wood-edge -380 -60 6 -470 -130 0
v 09-tall-trees -120 -400 5 -180 -450 -14
v 10-hills -520 -20 40 -640 -60 14
v 11-slope -330 120 18 -400 60 16
v 12-lake-east 520 -180 50 420 -140 24
v 12b-lake-east-ground 480 -150 3 540 -200 0
v 13-lake-south -120 610 46 -60 680 26
v 14-lake-north -200 -560 46 -260 -500 26
v 15-lake-west -560 260 46 -480 300 26
v 16-stream-sink 850 325 44 900 372 36
v 17-falls-end 238 868 20 190 880 22
v 18-route-west -640 -20 7 -560 0 4
v 18-route-north -20 -640 7 0 -560 4
v 18-route-east 600 20 7 520 0 4
v 18-route-south 10 640 7 0 560 4
v 21-ring-north 250 -590 14 208 -624 12
v 22-from-high 420 420 120 0 0 22
v 23-camp-west -880 40 22 -930 0 14
v 24-mountains-north 40 -720 30 0 -1100 -6
v 25-top-east 420 0 150 700 -60 40
