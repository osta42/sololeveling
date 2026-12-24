#!/usr/bin/env bash
# Writes hollowcrown/build/blocks-cp.txt, the class path the drawing tools need. Once per worktree.
cd "$(git rev-parse --show-toplevel)"; mkdir -p hollowcrown/build/blocks hollowcrown/run
[ -s hollowcrown/build/blocks-cp.txt ] && exit 0
echo "allprojects { afterEvaluate { p -> if (p.name=='hollowcrown') p.tasks.register('printCp') { doLast { new File(System.getenv('CPOUT')).text = p.sourceSets.main.runtimeClasspath.files.findAll { !it.path.endsWith('main') || it.path.contains('resources') }.join(';') } } } }" > hollowcrown/build/blocks/cp.gradle
export CPOUT="$(pwd -W 2>/dev/null || pwd)/hollowcrown/build/blocks-cp.txt"
bash hollowcrown/tools/slot.sh "$(ls -d "$HOME"/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle | head -1)" --offline -q -I hollowcrown/build/blocks/cp.gradle :hollowcrown:printCp :hollowcrown:compileJava :hollowcrown:processResources
