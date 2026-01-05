#!/usr/bin/env sh
# Compiles WattWise and runs the unit tests without NetBeans.
set -e
cd "$(dirname "$0")/.."
sh scripts/fetch-libs.sh >/dev/null
CP="lib/mysql-connector-j-8.0.33.jar:lib/AbsoluteLayout-RELEASE210.jar:lib/junit-4.13.2.jar:lib/hamcrest-core-1.3.jar:lib/h2-2.2.224.jar"
rm -rf build/test-run
mkdir -p build/test-run/classes build/test-run/test-classes
javac -nowarn -d build/test-run/classes -cp "$CP" src/*.java
cp -r src/illustrations src/fonts build/test-run/classes/
javac -nowarn -d build/test-run/test-classes -cp "$CP:build/test-run/classes" test/*.java
TESTS=$(cd test && ls *Test.java | sed 's/\.java$//')
java -Djava.awt.headless=true -cp "$CP:build/test-run/classes:build/test-run/test-classes" org.junit.runner.JUnitCore $TESTS
