#!/usr/bin/env bash
# The gates in the whole pack, in a world saved by the version before: an old gate is entered, then one the world puts by
# itself on new land is found, entered, won and left (client.GateWorldShots with a world given).
#   bash tools/gate-pack.sh "<the shared pack folder>" "<a saved world>" <Solo Leveling jar> [<Silent Gear Expansion jar>]
# ONLY=c3-purge,b4-purge bash tools/gate-pack.sh ... also fights those gates afterwards, with the Lords the pack has for them.
# ONLY=marks looks at the party's marks and presses the ping key; may stand beside gates. ONLY=marks-only: nothing else.
# The world is copied; the one given is not touched. Run it in the background. Pictures: <pack>/screenshots/gates-pack
cd "$(git rev-parse --show-toplevel)" || exit 1
pack="$1"; world="$2"; export JAR="$3"; sge="$4"; name=sl-gates-old; copy="${pack:?}/saves/$name"
[ -d "$pack/mods" ] && [ -f "$world/level.dat" ] && [ -f "$JAR" ] || { echo "give the pack folder, a saved world and the jar"; exit 1; }
mkdir -p hollowcrown/run; opts="hollowcrown/run/options.gates"; cp "$pack/options.txt" "$opts"
back() {
  cp "$opts" "$pack/options.txt"; rm -rf "${pack:?}/saves/$name"
  if [ -n "$sge" ]; then rm -f "${pack:?}/mods/$(basename "$sge")"; mv "$pack"/expansion-gates/*.jar "$pack/mods/"; rmdir "$pack/expansion-gates"; fi
}
if [ -n "$sge" ]; then mkdir -p "$pack/expansion-gates"; mv "$pack"/mods/silent-gear-expansion-*.jar "$pack/expansion-gates/"; cp "$sge" "$pack/mods/"; fi
trap back EXIT
rm -rf "${pack:?}/saves/$name"; cp -r "$world" "$copy"
sed -i 's/^soundCategory_master:.*/soundCategory_master:0.0/' "$pack/options.txt"
log=hollowcrown/run/gate-pack.log; to="$pack/screenshots/gates-pack"; mkdir -p "$to"; rm -f "$to"/gate-*.png "$pack"/screenshots/gate-*.png
export _JAVA_OPTIONS="-Dhollowcrown.shots=false -Dsololeveling.gateworlds=true -Dsololeveling.gateworlds.world=$name -Dsololeveling.gateworlds.only=$ONLY"
bash hollowcrown/tools/test-game.sh :hollowcrown:runPackShotsClient "-PpackDir=$pack" > "$log" 2>&1; code=$?
mv "$pack"/screenshots/gate-*.png "$to/" 2>/dev/null; echo "== exit $code, pictures: $(ls "$to" | wc -l)"
grep -a 'solo_leveling gateworlds\]\|FAULT' "$log" | sed 's/.*gateworlds\] //' | cut -c1-300
grep -aE 'crash report|Game crashed|Mixin apply .*failed|has failed to load|Missing or unsupported' "$log" | cut -c1-220 | sort | uniq -c | head
if [ "$ONLY" = marks-only ]; then
  [ $code = 0 ] && grep -qa "gateworlds\] done" "$log" && ! grep -qa "gateworlds\] FAULT" "$log" && [ "$(grep -ca "gateworlds\] MARKS ok" "$log")" = 7 ] && echo "PASSED: the marks in the whole pack" || { echo "FAIL: the marks in the whole pack"; exit 1; }
  exit 0
fi
# won means the new gate: entered as one of the 48, WON (never "NOT WON"), its chest full, the hunter home, no FAULT of a gate, and all 16 bosses had their turn
r="$(grep -a 'gateworlds\] RESULT rank' "$log")"; o="$(grep -a 'gateworlds\] OUT rank' "$log")"
# the gates asked for by name: every one WON, its chest full, the hunter home
asked=$(tr "," "\n" <<< "$ONLY" | grep -c "^[a-es][1-8]"); won=$(grep -a "gateworlds\] RESULT [a-es][1-8] " "$log" | grep -v "NOT WON" | grep " WON after" | grep -oE "RESULT [a-es][1-8] [A-Z]+ .*arrangement . ?(red)?" | sort -u | wc -l); home=$(grep -a "gateworlds\] OUT [a-es][1-8] " "$log" | grep "chest \[.*way out: home" | grep -oE "OUT [a-es][1-8] [A-Z]+ .*arrangement . ?(red)?" | sort -u | wc -l); echo "gates asked for: $asked, won: $won, out with a full chest: $home"
guests="$(grep -a 'gateworlds\] GUEST' "$log" | grep -c 'blocks changed')"; broke="$(grep -a "gateworlds\] GUEST" "$log" | grep "blocks changed {." | grep -vc "blocks changed {}")"; echo "bosses that had their turn: $guests of 16, that changed blocks: $broke"
[ $code = 0 ] && grep -q ' WON after' <<< "$r" && ! grep -q 'NOT WON' <<< "$r" && grep -q 'chest \[.*way out: home' <<< "$o" && ! grep -qa 'gateworlds\] FAULT' "$log" \
  && grep -qa 'gateworlds\] rank.*one of the 48: false' "$log" && grep -qa 'gateworlds\] done' "$log" && [ "$guests" -ge 16 ] && [ "$broke" = 0 ] && [ "$won" -ge "$asked" ] && [ "$home" -ge "$asked" ] && echo "PASSED: gates in the whole pack" || { echo "FAIL: gates in the whole pack"; exit 1; }
