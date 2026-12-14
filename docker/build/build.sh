#!/bin/bash
set -e
cd -- "$(dirname -- "${BASH_SOURCE[0]}")"

./build_dev.sh "$@"
./build_prod.sh "$@"
