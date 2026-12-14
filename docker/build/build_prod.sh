#!/bin/bash
set -e
cd -- "$(dirname -- "${BASH_SOURCE[0]}")"

source ./image_names.sh
docker build -t "$PRODUCTION_IMAGE" -f ../../Dockerfile ../..
