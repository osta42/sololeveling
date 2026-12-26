#!/usr/bin/env bash
# Everything that must pass on the merged version before it is installed (docs/TEST-QUEUE.md, T35). Run each part in the
# background, from different worktrees at the same commit: the pack part's trial jar must not be built while a light game runs here.
#   bash tools/final-round.sh light "<sgexpansion worktree>"                      the self-tests of both mods
#   bash tools/final-round.sh pack  "<sgexpansion worktree>" "<shared pack>"      lift, creatures, bosses, looks
# Logs: run/final/*.log. The last lines say what did not pass.
cd "$(git rev-parse --show-toplevel)"; mkdir -p run/final
part="$1"; sgx="$2"; pack="$3"; out="run/final"; bad=""
export JAVA_HOME="${JAVA_HOME:-/c/Program Files/Eclipse Adoptium/jdk-21.0.13.9-hotspot}"
gradle="$(ls -d "$HOME"/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle | head -1)"
jar() { ls -t "$1"/build/libs/*-neoforge-*.jar | grep -v sources | head -1; }
# game <name> <what the log must hold> <arguments>: a run passes when it holds that and no failure
# ONLY="sl-server sgx-client": just those
game() {
  [ -z "$ONLY" ] || case " $ONLY " in *" $1 "*) ;; *) return ;; esac
  local name="$1" want="$2" log="$out/$1.log"; shift 2
  bash hollowcrown/tools/test-game.sh "$@" > "$log" 2>&1; local code=$?
  grep -aE "$want" "$log" | sed 's/^\[[^]]*\] \[[^]]*\] \[[^]]*\]: //' | cut -c1-200 | sort | uniq | tail -14
  # Silent Gear loads one broken trait on purpose in its own tests: that one line is no failure
  if [ $code -ne 0 ] || ! grep -qaE "$want" "$log" || grep -avF "1 failed to load: [silentgear:invalid_trait_for_testing]" "$log" | grep -qaE '\bFAIL\b|NOT WON|[^0-9][1-9][0-9]* failed|crash report|Game crashed'; then
    bad="$bad $name"; echo "NOT PASSED: $name (exit $code)"; grep -aE '\bFAIL\b|[^0-9][1-9][0-9]* failed|crash report|Caused by' "$log" | cut -c1-220 | head -12
  else echo "passed: $name"; fi
}
"$gradle" --offline -q -p "$sgx" jar > "$out/sgx-jar-$part.log" 2>&1 || { echo "the expansion does not build"; exit 1; }
new="$(jar "$sgx")"; echo "expansion: $new"
if [ "$part" = light ]; then
  for d in oldgear spells; do [ -d "libs/$d" ] && { rm -f libs/$d/silent-gear-expansion-*.jar; cp "$new" "libs/$d/"; } || { echo "libs/$d is missing"; exit 1; }; done
  game sl-server '(PASSED|FAILED): ' runSelftestServer
  game sl-server-spells '(PASSED|FAILED): ' -PwithSpells runSelftestServer
  game sl-old-gear 'old gear\] RESULT' -PwithOldGear runOldGearServer
  game sl-gear-check 'RESULT|(PASSED|FAILED): ' -PwithOldGear runGearCheckServer
  for o in plain withSpells withLooks noCurios; do
    game "sgx-server-$o" 'SUMMARY|RESULT' -p "$sgx" $([ $o = plain ] || echo "-P$o") runSelftestServer
  done
  game sl-client 'SUMMARY' runSelftestClient -PwithTooltips -PwithJei -PwithPuffish
  game sgx-client 'SUMMARY|RESULT' -p "$sgx" -PwithJei -PwithSpells runSelftestClient
  game sgx-looks 'runelooktest\] RESULT' -p "$sgx" -PwithLooks -PwithPunchy runRuneLookClient
  game sl-floors 'RESULT (NOT )?WON' runDeepClient -Ponly=f02-fight,f12-fight
else
  mkdir -p "$pack/replaced-jars"
  mv "$pack"/mods/silent-gear-expansion-*.jar "$pack/replaced-jars/" 2>/dev/null; cp "$new" "$pack/mods/"
  cp -r "$pack/config" "$out/pack-config-before" 2>/dev/null; cp -r pack/config/. "$pack/config/"
  grep -q 'retire = true' "$pack/config/solo_leveling-old-gear.toml" || { echo "the old-gear switch is off"; bad="$bad old-gear-switch"; }
  "$gradle" --offline -q jar > "$out/sl-jar.log" 2>&1 || { echo "Solo Leveling does not build"; exit 1; }
  cp "$(jar .)" "$out/"; export JAR="$PWD/$out/$(basename "$(jar .)")"; echo "Solo Leveling: $JAR"
  step() { [ -z "$ONLY" ] || case " $ONLY " in *" $1 "*) ;; *) return ;; esac; local name="$1"; shift; "$@" > "$out/$name.txt" 2>&1; tail -${KEEP:-25} "$out/$name.txt" | cut -c1-220
    if ! grep -qE "$want" "$out/$name.txt" || grep -qE '\bFAIL|[^0-9][1-9][0-9]* failure|[^0-9][1-9][0-9]* failed' "$out/$name.txt"; then bad="$bad $name"; echo "NOT PASSED: $name"; else echo "passed: $name"; fi; }
  want='PASSED'; step lift bash hollowcrown/tools/boss-trial.sh "$pack" lift
  want='PASSED'; KEEP=60 step creatures env -u JAR bash tools/mob-trial.sh "$pack"
  want='PASSED'; step deep bash hollowcrown/tools/boss-trial.sh "$pack" deep
  want='PASSED'; step citadel bash hollowcrown/tools/boss-trial.sh "$pack"
  want='RESULT'; step looks bash hollowcrown/tools/rune-looks-pack.sh "$pack"
fi
[ -z "$bad" ] && echo "FINAL ROUND ($part): ALL PASSED" || echo "FINAL ROUND ($part): NOT PASSED:$bad"
