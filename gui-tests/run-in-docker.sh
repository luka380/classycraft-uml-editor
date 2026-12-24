#!/bin/sh
# Runs all tests, also those that use the window, on a virtual screen. Needs only Docker.
# Arguments go to Maven, for example: gui-tests/run-in-docker.sh -Dit.test=EditorIT
set -eu

cd "$(dirname "$0")/.."
docker build --tag classycraft-gui-tests gui-tests
docker run --rm --init \
    --volume "$PWD:/source:ro" \
    --volume classycraft-gui-tests-m2:/home/tester/.m2 \
    classycraft-gui-tests sh /usr/local/bin/run-gui-tests "$@"
