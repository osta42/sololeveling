# Draws the pack's picture and icon from art.html with the browser, without a window.
cd "$(dirname "$0")"; E="/c/Program Files (x86)/Microsoft/Edge/Application/msedge.exe"; D="$(cygpath -m "$PWD")"; T="$(cygpath -m "$(mktemp -d)")"
shot() { "$E" --headless --disable-gpu --hide-scrollbars --no-first-run --user-data-dir="$T/$1" --force-device-scale-factor=1 --window-size=$2 --virtual-time-budget=40000 --screenshot="$D/$3" "file:///${D// /%20}/art.html?$1" >/dev/null 2>&1; }
shot wide 2560,1440 hunter-campaign.png & shot icon 1024,1024 hunter-campaign-icon.png & wait; ls -la *.png
