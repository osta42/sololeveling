#!/usr/bin/env bash
# Puts tested jars and pack files into the owner's profile. Only on the owner's yes, and only with jars that passed.
#   bash tools/install-update.sh "<profile>" <Solo Leveling jar> <expansion jar>        shows what it would do, changes nothing
#   GO=yes bash tools/install-update.sh ...                                              does it
# Backed up first: the worlds (outside OneDrive, they are 5 GB), the replaced jars, all of config, options.txt.
cd "$(git rev-parse --show-toplevel)"; p="$1"; sl="$2"; sgx="$3"; stop() { echo "STOPPED: $*"; exit 1; }
[ -d "$p/mods" ] && [ -f "$sl" ] && [ -f "$sgx" ] || stop "a path is wrong"
case "$sl$sgx" in *TRIAL*) stop "that is a trial jar" ;; esac
for j in "$sl" "$sgx"; do unzip -l "$j" | grep -qE '(MobTrial|BossTrial|QcTrial|ChestFinder|UpdateTrial)' && stop "$j holds a trial class"; done
inuse() { powershell -NoProfile -Command "@(Get-CimInstance Win32_Process | Where-Object { \$_.Name -like 'java*' -and \$_.CommandLine -match 'Hunter-Pack-1' }).Count" | tr -d '\r'; }
n="$(inuse)"; [ "$n" = 0 ] || stop "the owner's game is open ($n)"
v() { basename "$1" | sed -E 's/.*neoforge-([0-9.]+)\.jar/\1/'; }
stamp="before-sl-$(v "$sl")-sge-$(v "$sgx")-$(date +%Y%m%d-%H%M)"
keep="$p/backups/$stamp"; worlds="/c/Users/kitsc/custom mods/world-backups/$stamp"
old="$(cd "$p/mods" && ls solo-leveling-system-*.jar silent-gear-expansion-*.jar)"; count() { ls "$p"/mods/*.jar | wc -l; }
before=$(count); free=$(df --output=avail -k /c | tail -1); need=$(du -sk "$p/saves" "$p/config" | awk '{s+=$1} END {print s}')
[ "$free" -gt $((need + 5000000)) ] || stop "too little room for the backup"
[ "$(echo "$old" | wc -l)" = 2 ] || stop "expected one active jar of each: $old"
files="config/cataclysm-common.toml config/solo_leveling-old-gear.toml config/ftbquests/quests/lang/en_us.snbt $(cd pack && ls config/ftbquests/quests/chapters/*.snbt)"
echo "replaces: "$old; echo "with: $(basename "$sl") $(basename "$sgx")"; echo "pack files: "$files; echo "backup: $keep"; echo "worlds: $worlds ($((need / 1024)) MB)"; echo "active jars now: $before"
[ "$GO" = yes ] || { echo "nothing changed (GO=yes does it)"; exit 0; }
mkdir -p "$keep" "$worlds" || stop "no backup folder"
cp -rp "$p/saves" "$worlds/" && cp -rp "$p/config" "$p/options.txt" "$keep/" || stop "the backup failed, nothing was changed"
for j in $old; do cp -p "$p/mods/$j" "$keep/" || stop "the backup failed, nothing was changed"; done
diff -rq "$p/saves" "$worlds/saves" && diff -rq "$p/config" "$keep/config" || stop "the backup differs, nothing was changed"
[ "$(inuse)" = 0 ] || stop "the game was opened meanwhile, nothing was changed"
for j in $old; do mv "$p/mods/$j" "$p/mods/$j.disabled" || stop "could not rename $j"; done
cp "$sl" "$sgx" "$p/mods/"; for f in $files; do mkdir -p "$(dirname "$p/$f")"; cp "pack/$f" "$p/$f" || echo "NOT COPIED: $f"; done
bad=0; for j in "$sl" "$sgx"; do cmp "$j" "$p/mods/$(basename "$j")" || bad=1; done; for f in $files; do cmp "pack/$f" "$p/$f" || bad=1; done
after=$(count); [ "$before" = "$after" ] || { echo "active jars: $before before, $after after"; bad=1; }
[ $bad = 0 ] && echo "INSTALLED and compared, $after active jars. Backup: $keep and $worlds" || echo "INSTALLED WITH A DIFFERENCE, look above"
