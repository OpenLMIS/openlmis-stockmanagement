#!/bin/bash
# Runs every test in the build container, then compares the tests by name with scripts/baseline-tests.txt
# WARNING: removes the database container and its data
cd "$(dirname "$0")/.." || exit 1
export LC_ALL=C
mkdir -p build

[ -f .env ] || curl -fsSL -o .env https://raw.githubusercontent.com/OpenLMIS/openlmis-ref-distro/master/settings-sample.env || exit 1

docker compose down -v >/dev/null 2>&1
docker compose up -d db log || exit 1
for _ in $(seq 60); do docker compose exec -T db pg_isready -qh localhost && break; sleep 2; done

log=../openlmis-test-all.log
# or a build that stops early counts the reports of the last run
rm -rf build/test-results
# its own cache folder, because the Gradle of the IDE locks .gradle; the container works as root, so give the files back
docker compose run --rm -T stockmanagement sh -c "
  ./gradlew --no-daemon --project-cache-dir /tmp/gradle clean test integrationTest jacocoTestReport --continue; rc=\$?
  chown -R $(id -u):$(id -g) build node_modules; exit \$rc" > "$log" 2>&1
rc=$?
docker compose down -v >/dev/null 2>&1

mkdir -p build
python3 scripts/list-tests.py > build/tests.txt
missing=$(comm -23 scripts/baseline-tests.txt build/tests.txt)
new=$(comm -13 scripts/baseline-tests.txt build/tests.txt)
count() { grep -c . <<< "$1"; }
[ -z "$missing" ] || sed 's/^/- /' <<< "$missing"
[ -z "$new" ] || sed 's/^/+ /' <<< "$new"
echo "gradle=$rc baseline=$(grep -c . scripts/baseline-tests.txt) now=$(grep -c . build/tests.txt) missing=$(count "$missing") new=$(count "$new")"
if [ $rc = 0 ] && [ -z "$missing" ] && ! grep -q ' FAILED$' build/tests.txt; then echo "ALL GREEN"; else echo "NOT GREEN, see $log"; exit 1; fi
