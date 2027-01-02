#!/usr/bin/env bash
# Fills an empty Modrinth instance with the campaign: the owner's pack, our three mods and the finished map. Only on the owner's yes.
#   bash campaign/tools/fill-instance.sh "<new instance>" ["<the owner's pack>"]      (pack-trial.sh setup, jars and map must have passed before)
# The owner's pack is only read. An instance that holds mods or worlds already is left alone.
cd "$(git rev-parse --show-toplevel)" || exit 1
to="$1"; from="${2:-$HOME/OneDrive/Desktop/modrinth/profiles/Hunter-Pack-1.21.1}"; tried="campaign/run/pack"; map="campaign/run/map/world"
stop() { echo "STOPPED: $*"; exit 1; }
[ -d "$to" ] && [ -d "$from/mods" ] && [ -f "$map/level.dat" ] || stop "a path is wrong"
[ "$(cd "$to" && pwd)" != "$(cd "$from" && pwd)" ] || stop "that is the owner's own pack"
[ -z "$(ls "$to/mods" "$to/saves" 2>/dev/null | grep -vE ':$|^$')" ] || stop "there are mods or worlds in $to already"
mkdir -p "$to/mods" "$to/saves"
cp "$tried"/mods/*.jar "$to/mods/" || stop "the mods"   # the very jars that were tried
for x in config defaultconfigs resourcepacks shaderpacks moonlight-global-datapacks options.txt; do [ -e "$from/$x" ] && { cp -r "$from/$x" "$to/" || stop "$x"; }; done
cp -r "$map" "$to/saves/Hunter Campaign" && rm -f "$to/saves/Hunter Campaign/session.lock" || stop "the map"
diff -rq "$tried/mods" "$to/mods" && diff -rq -x session.lock "$map" "$to/saves/Hunter Campaign" && diff -rq "$from/config" "$to/config" && echo "FILLED and compared: $(ls "$to"/mods/*.jar | wc -l) mods, $(du -sm "$to" | cut -f1) MB" || stop "a copy differs"
