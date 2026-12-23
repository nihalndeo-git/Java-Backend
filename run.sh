#!/usr/bin/env bash
# ./run.sh 3   runs lesson 3.   ./run.sh all   runs every written lesson.
set -euo pipefail
cd "$(dirname "$0")"
IMAGE=eclipse-temurin:21-jdk

files() {
  if [ "$1" = all ]; then
    find src -name 'L*.java' -o -name 'L*.py' | sort -t/ -k3
  else
    find src \( -name "L$(printf '%03d' "$((10#$1))")_*.java" -o -name "L$(printf '%03d' "$((10#$1))")_*.py" \)
  fi
}

local_java_is_new_enough() {
  command -v javac >/dev/null && [ "$(javac -version 2>&1 | sed -E 's/javac ([0-9]+).*/\1/')" -ge 21 ]
}

run_one() {
  echo "=== $1"
  case "$1" in
    *.py) python3 "$1" ;;
    *.java)
      if local_java_is_new_enough; then
        java "$1"
      else
        docker run --rm -v "$PWD":/repo:ro -w /repo "$IMAGE" java "$1"
      fi ;;
  esac
}

[ $# -eq 1 ] || { echo "usage: ./run.sh <lesson number>|all"; exit 2; }
list="$(files "$1")"
[ -n "$list" ] || { echo "lesson $1 is not written yet"; exit 1; }
failed=0
for f in $list; do run_one "$f" </dev/null || { echo "FAILED: $f"; failed=1; }; done
exit $failed
