#!/usr/bin/env bash
# Runs Gradle; on failure, publishes the reason as a check annotation.
set -uo pipefail
./gradlew --build-cache --parallel "$@" 2>&1 | tee gradle-ci.log && exit 0
msg=$({ grep -E '^e: ' gradle-ci.log; grep -A25 'What went wrong' gradle-ci.log; } | head -40 | sed 's/%/%25/g' | sed ':a;N;$!ba;s/\n/%0A/g')
echo "::error title=Gradle::$msg"
exit 1
