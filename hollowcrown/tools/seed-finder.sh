#!/usr/bin/env bash
# Scores world seeds for the single player campaign (SeedFinder.java) in a small server with the pack's terrain mods only.
#   bash hollowcrown/tools/seed-finder.sh                      30 minutes, going on from where the last run stopped
#   bash hollowcrown/tools/seed-finder.sh -Pminutes=240        so many minutes
#   bash hollowcrown/tools/seed-finder.sh -Pfrom=1 -Pcount=5000
#   bash hollowcrown/tools/seed-finder.sh -Pseeds=12,-34,56    these seeds, told in full even when they fail
#   bash hollowcrown/tools/seed-finder.sh -PworldSeed=12 -Pseeds=12   after a seed is chosen: runs in a real world of that seed
#                                                              and checks that the earlier run saw the same land (check.txt)
#   -Pthreads=10: more threads (half the processors otherwise, at low priority).   COPY_ONLY=1: only copy the mods and settings
#   REAL="<a save folder>": also hold the sampler against a world the whole pack made (its level.dat and some region files are copied)
# Results in hollowcrown/run/seeds: best.txt, seeds.tsv, failed.tsv, check.txt, biomes.txt. Stopping it loses at most one batch.
here="$(cd "$(dirname "$0")" && pwd)"
PACK="${PACK:-C:/Users/kitsc/custom mods/sl-performance/hollowcrown/run/pack}" # only read
run="$here/../run/seeds"

# What shapes the overworld, found by reading every jar of the pack (data/*/worldgen and neoforge.mods.toml):
#   Terralith (biome layout, noises), Tectonic (terrain; its own pack lies over the others), Regions Unexplored (biomes put in
#   through Lithostitched), Snowy Biomes Enhanced (three noises of its own), Underground Rivers (wraps the final density),
#   Lithostitched (the library of them all; brings Apollib inside its jar), Streams Reflowing (rivers and lakes, laid later:
#   for the finished chunks of the self-check; the sampler does not see them).
# Regions Unexplored stays out: the campaign uses the game's own blocks (owner, 2026-12-31). WITH_RU=1 brings it back.
jars=(Terralith_ tectonic- better-snowy-biome- underground-rivers- lithostitched- StreamsReflowing-)
[ -n "$WITH_RU" ] && jars+=(regions-unexplored-)
[ -n "$NO_STREAMS" ] && unset "jars[5]" # NO_STREAMS=1: without Streams Reflowing, should it not start in the test server
configs=(tectonic.json terralith.json lithostitched.json regions_unexplored streamsreflowing streamsreflowing.properties)

mkdir -p "$run/mods" "$run/config" || exit 1
rm -f "$run/mods/"*.jar
for name in "${jars[@]}"; do
  found=("$PACK/mods/$name"*.jar)
  [ ${#found[@]} -eq 1 ] && [ -f "${found[0]}" ] || { echo "FAIL: not exactly one $name*.jar in $PACK/mods"; exit 1; }
  cp "${found[0]}" "$run/mods/" || exit 1
done
for name in "${configs[@]}"; do
  rm -rf "${run:?}/config/$name"
  cp -r "$PACK/config/$name" "$run/config/" || { echo "FAIL: no $name in $PACK/config"; exit 1; }
done
# Terralith and Snowy Biomes both bring the noise "erosion"; in the whole pack Terralith loads later and wins. With fewer mods
# the order could turn, so it is fixed here.
printf '[dependencyOverrides]\nterralith = ["+mr_better_snowybiome"]\n' > "$run/config/fml.toml"
if [ -n "$REAL" ]; then
  rm -rf "$run/real"; mkdir -p "$run/real"
  cp "$REAL/level.dat" "$run/real/" || exit 1
  # the biggest region files outside the made centre (region -7 to 6 is 3,584 blocks)
  ls -S "$REAL/region" | awk -F. '$4 == "mca" && ($2 < -7 || $2 > 6 || $3 < -7 || $3 > 6)' | head -12 | while read -r file; do cp "$REAL/region/$file" "$run/real/"; done
  echo "$(ls "$run/real" | wc -l) files of the real world copied"
fi
echo "in $run/mods:"; ls "$run/mods"; echo "in $run/config:"; ls "$run/config"
[ -n "$COPY_ONLY" ] && exit 0
cd "$here/../.." || exit 1
LIMIT="${LIMIT:-12h}" exec bash "$here/test-game.sh" :hollowcrown:runSeedFinderServer "$@"
