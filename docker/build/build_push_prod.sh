#!/bin/bash
set -e
cd -- "$(dirname -- "${BASH_SOURCE[0]}")"

./build_prod.sh "$@"
./push_prod.sh "$@"
