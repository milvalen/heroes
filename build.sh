#!/bin/sh
set -eu
cd "$(dirname "$0")"
lib=libs/heroes_task_lib-1.0-SNAPSHOT.jar
mkdir -p out
javac --release 17 -cp "$lib" -d out src/programs/*.java
jar --create --file obf.jar -C out programs
javac --release 17 -cp "$lib:obf.jar" -d out/tests test/ArmyTest.java test/BattleTest.java test/PathTest.java
for test in ArmyTest BattleTest PathTest; do
    java -ea -cp "$lib:obf.jar:out/tests" "$test"
done
