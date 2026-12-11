#!/bin/bash
set -e

source ./image_names.sh
docker push $DEVELOPMENT_IMAGE
