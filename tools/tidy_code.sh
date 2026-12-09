#!/usr/bin/env bash
# Format the code (Spotless) and commit everything as a refactoring commit.
set -euo pipefail
cd "$(dirname "$0")/.."

mise exec -- ./gradlew spotlessApply --console=plain
./build_and_test.sh

if [ -z "$(git status --porcelain)" ]; then
    echo "Nothing to tidy."
    exit 0
fi

git add -A
git commit -m "$(bash tools/create-commit-message.sh completely_safe refactor "Tidy code (format)")"
