#!/usr/bin/env bash
# Repeatable verification for the Nova Maven webapp:
# compiles the servlets, runs the unit tests and packages the WAR.
set -euo pipefail

cd "$(dirname "$0")/.."

mvn -B -q clean package

war="target/ROOT.war"
if [ ! -f "$war" ]; then
  echo "Build did not produce $war" >&2
  exit 1
fi

echo "Build OK: $war ($(du -h "$war" | cut -f1))"
