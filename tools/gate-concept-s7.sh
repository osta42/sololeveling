#!/usr/bin/env bash
# Pictures of gate s7 from its own city and its own shapes: tools/gate-concept-s7.sh <folder> <scale> <samples> [scene ...]
set -e
cd "$(dirname "$0")/.."
out=build/concept-s7; rm -rf "$out"; mkdir -p "$out/src"
sed -e '/^package/d' -e '/^import static/d' -e 's/GateS7Shapes/ShapesS7/g' -e 's/SculptProps s/GateConceptS7 s/g' -e 's/Sculpt\.Mat/BossConcept.Mat/g' -e 's/Sculpt\.\([A-Z]*\)/BossConcept.\1/g' \
   -e 's/GateS7Ground/com.sololeveling.GateS7Ground/g' -e 's/^public final class ShapesS7 {/public final class ShapesS7 extends BossConcept {/' -e 's/private ShapesS7() {/static Mat mat(int st, double g, double sp, int... h) { return BossConcept.mat(st, g > 1 ? .5 + g * .16 : g * .42, sp, h); }\n   ShapesS7() {/' src/main/java/com/sololeveling/GateS7Shapes.java > "$out/src/ShapesS7.java"
javac -d "$out" tools/BossConcept.java tools/GateConcept.java tools/GateConceptS7.java "$out/src/ShapesS7.java" src/main/java/com/sololeveling/GateS7Ground.java
exec bash tools/preview-turn.sh java -Xmx1500m -cp "$out" GateConceptS7 "$@"
