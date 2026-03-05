#!/usr/bin/env sh
# Downloads the libraries WattWise needs into lib/ from Maven Central.
set -e
cd "$(dirname "$0")/.."
mkdir -p lib
BASE=https://repo1.maven.org/maven2

fetch() {
  if [ ! -f "lib/$2" ]; then
    echo "Downloading $2"
    curl -fsSL -o "lib/$2" "$BASE/$1/$2"
  fi
}

fetch com/mysql/mysql-connector-j/8.0.33 mysql-connector-j-8.0.33.jar
fetch org/netbeans/external/AbsoluteLayout/RELEASE210 AbsoluteLayout-RELEASE210.jar
fetch junit/junit/4.13.2 junit-4.13.2.jar
fetch org/hamcrest/hamcrest-core/1.3 hamcrest-core-1.3.jar
fetch com/h2database/h2/2.2.224 h2-2.2.224.jar
echo "Libraries are ready in lib/"
