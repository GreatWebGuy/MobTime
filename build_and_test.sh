#!/bin/bash
# Compile and run all tests (via the mise "test" task). Exits non-zero if anything fails.
set -euo pipefail
cd "$(dirname "$0")"

mise run test -- "$@"
