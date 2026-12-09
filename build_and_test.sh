#!/bin/bash
# Compile and run all tests. Exits non-zero if anything fails.
set -euo pipefail
cd "$(dirname "$0")"

./gradlew build --console=plain "$@"
