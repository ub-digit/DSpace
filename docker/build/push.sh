#!/bin/bash
set -e
cd -- "$(dirname -- "${BASH_SOURCE[0]}")"

./push_dev.sh "$@"
./push_prod.sh "$@"
