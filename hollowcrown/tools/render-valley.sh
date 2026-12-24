#!/usr/bin/env bash
# Any place in the valley drawn without the game, with the castle renderer's light and textures: makes RenderPlace from RenderCitadel.
#   bash hollowcrown/tools/render-valley.sh <view file> <out folder> [name part,...]     (views as for runShotsClient)
set -e
cd "$(git rev-parse --show-toplevel)"
work=hollowcrown/build/render-valley; mkdir -p "$work/classes" "$work/src"
[ -s hollowcrown/build/blocks-cp.txt ] || { echo "run block-check.sh once first"; exit 1; }
sed -e 's/RenderCitadel/RenderPlace/g' \
 -e 's/static final int X0 = -112, X1 = 127, Z0 = -80, Z1 = 223, Y0 = 96, Y1 = 367;/static int X0 = 0, X1 = 239, Z0 = 0, Z1 = 239, Y0 = 84, Y1 = 179;/' \
 -e 's/^      build();/      if (!a[0].equals("views")) build();/' \
 -e 's/for (int y = 90; y <= Palace.Y0; y++) {/for (int y = 0; y < 0; y++) {/' \
 -e 's/^               Citadel.column(chunk, x, z);//' \
 -e 's/^         for (int x = c\[0\] \* 16; x < c\[0\] \* 16 + 16; x++) {/&/' \
 -e 's/^      shape = new double\[vox.length\]\[\]\[\];//' \
 -e 's/^      IntStream.range(0, vox.length).parallel().forEach(n -> shape.*//' \
 -e 's/^         double yaw = Math.toRadians/         frame(cx, cz, Double.parseDouble(p[4]));\n&/' \
 -e 's/^   static void save(String file)/   static void frame(double cx, double cz, double yaw) {\n      int mx = (int) (cx - 85 * Math.sin(Math.toRadians(yaw))) >> 4, mz = (int) (cz + 85 * Math.cos(Math.toRadians(yaw))) >> 4;\n      X0 = (mx << 4) - 112; X1 = X0 + 239; Z0 = (mz << 4) - 112; Z1 = Z0 + 239;\n      build();\n      shape = new double[vox.length][][];\n      IntStream.range(0, vox.length).parallel().forEach(n -> shape[n] = vox[n].isAir() ? null : boxes(vox[n]));\n   }\n\n&/' \
 -e 's/LevelChunkSection\[24\]/LevelChunkSection[50]/; s/i < 24; i++/i < 50; i++/; s/create(0, 384)/create(-64, 800)/; s/sections\[y >> 4\]/sections[(y + 64) >> 4]/' \
 -e 's/Palace.Y0 + 1 + Double.parseDouble(p\[2\])/Terrain.height((int) Double.parseDouble(p[1]), (int) Double.parseDouble(p[3])) + Double.parseDouble(p[2])/' \
 -e 's/{0.35, 0, 0.35, 0.65, 0.7, 0.65}/{0.3, 0, 0.3, 0.7, k.getBlock() instanceof DoublePlantBlock ? 1 : 0.6, 0.7}/' \
 hollowcrown/tools/RenderCitadel.java > "$work/src/RenderPlace.java"
# the chunks are the mod's own, whole
awk '/for \(int x = c\[0\] \* 16; x < c\[0\] \* 16 \+ 16; x\+\+\) \{/ && !done {print "         Fill.inside(chunk);"; done=1} {print}' "$work/src/RenderPlace.java" > "$work/src/t" && mv "$work/src/t" "$work/src/RenderPlace.java"
cp="$(cat hollowcrown/build/blocks-cp.txt)"
javac -nowarn -Xlint:none -proc:none -encoding UTF-8 -d "$work/classes" -sourcepath hollowcrown/src/main/java -cp "$cp" "$work/src/RenderPlace.java" 2>&1 | grep -v '^Note' || true
java -Xmx5G -cp "$work/classes;$cp" com.hollowcrown.RenderPlace views "$1" "$2" "${3:-}" 2>&1 | grep -v -E 'DEBUG|INFO|WARN|SLF4J'
