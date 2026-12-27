#!/usr/bin/env bash
# Every check of the outer lands that needs no game (section 1 of docs/overhaul/outer/TESTS.md), compiled once, three at a time.
#   bash hollowcrown/tools/check-all.sh [name ...]      all of them if none is named; names are the ones in run() below
# Each result goes to hollowcrown/build/checks/<name>.txt. "ran" only means that the check came to its end: read what it found.
cd "$(git rev-parse --show-toplevel)"
out=hollowcrown/build/checks; mkdir -p "$out"; rm -rf "$out/classes"; mkdir -p "$out/classes"; : > "$out/none.txt"
bash hollowcrown/tools/make-cp.sh || exit 1
# this compiles the mod afresh and makes RenderPlace, which some checks stand on; 40 to 145 holds every room and roof
rm -rf hollowcrown/build/render-valley
YLOW=40 YHIGH=145 bash hollowcrown/tools/slot.sh bash hollowcrown/tools/render-valley.sh "$out/none.txt" "$out"
main=hollowcrown/build/render-valley/classes; [ -e "$main/com/hollowcrown/RenderPlace.class" ] || { echo "the mod did not compile"; exit 1; }
cp="$main;$(cat hollowcrown/build/blocks-cp.txt)"; t=hollowcrown/tools
javac -nowarn -Xlint:none -proc:none -encoding UTF-8 -d "$out/classes" -cp "$cp" $t/{UnderView,ReachCheck,PlaceCheck,GiantsCheck,BastionCheck,EdgeCampCheck,RuinCheck,FootCheck,FloraCheck,AshCheck,RoadCheck,RingCheck,StandCheck,GateWalk,BarrowWalk,ChoirWalk}.java 2>&1 | grep -v '^Note'
[ "${PIPESTATUS[0]}" = 0 ] || exit 1
go() { # name, class, arguments
  local name=$1 class=$2 code from=$SECONDS; shift 2
  bash $t/slot.sh java -Xmx3G -XX:+UseSerialGC -cp "$out/classes;$cp" "com.hollowcrown.$class" "$@" > "$out/$name.raw" 2>&1; code=$?
  grep -v -E 'DEBUG|INFO|WARN|SLF4J' "$out/$name.raw" > "$out/$name.txt"; rm -f "$out/$name.raw"
  [ $code = 0 ] && echo "ran     $name ($((SECONDS - from)) s)" || echo "FAILED  $name (exit $code)"
}
run() {
  case $1 in
    roads) go roads RoadCheck;;
    ring) go ring RingCheck;; # the Mourners' Ring, walked all the way round
    ring-all) JAVA_TOOL_OPTIONS=-Dhollowcrown.ringall=true go ring-all RingCheck;; # the same with signs for every planned place
    guards) go guards StandCheck;;
    edge) go edge EdgeCampCheck;;
    ruins) go ruins RuinCheck pass-edge frost-edge ember-edge verdant-edge views="$out/ruin-views.txt";;
    foot) go foot FootCheck;;
    foot-a) go foot-a RuinCheck pass-foot verdant-foot views="$out/foot-views.txt";;
    under) go under UnderView "$out/none.txt" "$out" "";;
    ruins-a) go ruins-a ReachCheck west-watchtower,east-watchtower,ash-shrine,old-crossroads,channel-bridge;;
    landmarks) go landmarks ReachCheck broken-arch,sunken-tower;;
    ruins-b) go ruins-b PlaceCheck mining-works crater-hold singing-stones roofless-hall wanderers-ring;;
    giants) go giants GiantsCheck;;
    bastion) go bastion BastionCheck plan 14 1 2  21 1 0  -2 1 2  -2 8 2  -5 -6 -2  28 17 0  27 28 9  35 1 26;;
    places) go places PlaceCheck own;; # each place with a file of its own; read it for NOT STANDING FREE, out of reach, loose, afloat
    plants) go plants FloraCheck;;
    land) go land AshCheck;;
    westgate) go westgate GateWalk;; # through the arch, to the winches, down into the cellars and out again
    barrow) go barrow BarrowWalk;; # the same for the Old Kings' Barrow
    choir) go choir ChoirWalk;; # and for the Choir Steps
    *) echo "no check called $1";;
  esac
}
[ $# -gt 0 ] || set -- under roads ring guards edge ruins foot foot-a ruins-a ruins-b landmarks giants bastion plants places land westgate barrow choir
for c in "$@"; do while [ "$(jobs -rp | wc -l)" -ge 3 ]; do sleep 1; done; run "$c" & done; wait
