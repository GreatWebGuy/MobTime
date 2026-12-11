#!/bin/bash
# Format (locally only), compile and run all tests. Exits non-zero if anything fails.
# On CI (CI is set) nothing is reformatted: spotlessCheck runs as part of the build and fails on unformatted code.
set -euo pipefail
cd "$(dirname "$0")"

if [ -z "${CI:-}" ]; then
    mise exec -- ./gradlew spotlessApply --console=plain
fi

mise run test -- "$@"
