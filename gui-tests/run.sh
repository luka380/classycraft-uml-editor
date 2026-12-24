#!/bin/sh
# Runs inside the container. Works on a copy, so that the build outside is not touched.
set -eu

cp -r /source/.mvn /source/mvnw /source/pom.xml /source/src /source/examples .

# The second screen is small, to see whether every window fits on it.
Xvfb :99 -screen 0 1600x900x24 -screen 1 800x600x24 -nolisten tcp &
export DISPLAY=:99
for _ in $(seq 50); do
    [ -e /tmp/.X11-unix/X99 ] && break
    sleep 0.1
done
openbox &
DISPLAY=:99.1 openbox &

sh ./mvnw --batch-mode --no-transfer-progress -Pgui verify "$@"
