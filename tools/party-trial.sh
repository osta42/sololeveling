#!/usr/bin/env bash
# Two connected players go through everything a party does together: joining, the lift, creatures, deeper floors, raids, gates,
# the floor 10 boss, and what goes wrong on the way. One test game hosts a world for this computer only; the other joins it.
#   bash tools/party-trial.sh [story,fourth,join,lift,creatures,deeper,troubles,raids,gates,names,boss,support,marks,bars,last,home]
#   bash tools/party-trial.sh lord    (with Hollow Crown, in its own land: a Lord of the ash won by two, 12 GB)
#   bash tools/party-trial.sh stone   (the same land: the king's stone), then: again (that world after a restart)
# With Xaero's Minimap from the pack copied into libs/ (not committed) it runs too, and "marks" looks at the ping on it.
# Pictures: run/party-host/screenshots, run/party-guest/screenshots. Takes one test slot and 9 GB.
cd "$(git rev-parse --show-toplevel)"
S=src/main/java/com/sololeveling
clean() { rm -f $S/PartyTrial.java $S/client/PartyTrialClient.java; rm -f build/classes/java/main/com/sololeveling/PartyTrial*.class build/classes/java/main/com/sololeveling/client/PartyTrial*.class; }
trap clean EXIT
cp tools/party-trial/PartyTrial.java $S/; cp tools/party-trial/PartyTrialClient.java $S/client/
rm -rf run/party-bus run/party-host/screenshots run/party-guest/screenshots; [ "$1" = again ] || rm -rf run/party-host/saves; mkdir -p run/party-bus
gradle="$(ls -d "$HOME"/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle | head -1)"
xaero=""; ls libs/xaerominimap-*.jar >/dev/null 2>&1 && xaero="-PwithXaero"
# its settings lie on Y by default, as our "accept" does; in the pack they have another key
if [ -n "$xaero" ]; then for g in host guest; do mkdir -p run/party-$g; touch run/party-$g/options.txt; grep -q "^version:" run/party-$g/options.txt || sed -i "1i version:3955" run/party-$g/options.txt; [ -s run/party-$g/options.txt ] || echo version:3955 > run/party-$g/options.txt; sed -i "/^key_gui.xaero_minimap_settings:/d" run/party-$g/options.txt; echo "key_gui.xaero_minimap_settings:key.keyboard.keypad.divide" >> run/party-$g/options.txt; done; fi
"$gradle" --offline -q classes > run/party-build.log 2>&1 || { tail -30 run/party-build.log; echo "FAIL it does not build"; exit 1; }
crown=""; need=9; case "$1" in lord|stone|again) false;; esac || { crown="-PwithCrown"; need=11; }
NEED=$need bash hollowcrown/tools/test-game.sh runPartyHostClient ${1:+-Ponly=$1} $crown $xaero > run/party-host.log 2>&1 & host=$!
# both count as one test: the second game goes in beside the first without a slot of its own
until grep -qa "Setting user\|BUILD" run/party-host.log; do sleep 2; kill -0 $host 2>/dev/null || break; done
powershell -NoProfile -ExecutionPolicy Bypass -File hollowcrown/tools/move-window.ps1 -Seconds 300 >/dev/null 2>&1 &
timeout 60m "$gradle" --offline runPartyGuestClient $crown $xaero > run/party-guest.log 2>&1 & guest=$!
wait $host; sleep 20
kill -0 $guest 2>/dev/null && { touch run/party-bus/guest.cmd.9999; echo "the guest's game is still up"; }
wait $guest
grep -a '\[party trial\]' run/party-host.log | sed 's/^.*\[party trial\] //' | cut -c1-900
grep -aE 'crash report|Game crashed|TRIAL ERROR' run/party-host.log run/party-guest.log | head
grep -qa 'RESULT PASSED' run/party-host.log && echo "PASSED: party trial" || echo "FAIL: party trial"
