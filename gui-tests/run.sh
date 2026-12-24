#!/bin/sh
# Runs inside the container. Works on a copy, so that the build outside is not touched.
set -eu

cp -r /source/.mvn /source/mvnw /source/pom.xml /source/src /source/examples .

# start_screen NUMBER SIZE: a virtual screen with a window manager
start_screen() {
    Xvfb ":$1" -screen 0 "$2x24" -nolisten tcp &
    for _ in $(seq 50); do
        [ -e "/tmp/.X11-unix/X$1" ] && break
        sleep 0.1
    done
    DISPLAY=":$1" openbox &
}

# The second screen is small, to see whether every window fits on it. It needs a server of its own:
# two window managers on one server share the keyboard, and each can take it away from the other.
start_screen 99 1600x900
start_screen 98 800x600

DISPLAY=:99 sh ./mvnw --batch-mode --no-transfer-progress -Pgui verify "$@"
