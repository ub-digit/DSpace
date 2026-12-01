#!/usr/bin/env bash
set -euo pipefail

if [[ $# -ne 2 || ! $1 =~ ^(build|push)$ || ! $2 =~ ^(dev|prod)$ ]]; then
    echo "Usage: $0 {build|push} {dev|prod}" >&2
    exit 2
fi
root=$(cd "$(dirname "$0")/../.." && pwd)
repo=${IMAGE_REPOSITORY:-docker.ub.gu.se/dspace}
case "$2" in
    dev)
        tag=dspace-10.1-dev
        recipe=Dockerfile.test
        ;;
    prod)
        tag=dspace-10.1-${GUB_DSPACE_VERSION:?Set GUB_DSPACE_VERSION to the production release identifier}
        if [[ $GUB_DSPACE_VERSION == dev ]]; then
            echo "The dev tag is reserved for the development image." >&2
            exit 2
        fi
        recipe=Dockerfile
        ;;
esac
if [[ $1 == build ]]; then
    docker build --build-arg DSPACE_VERSION=dspace-10.1 -f "$root/$recipe" -t "$repo:$tag" "$root"
else
    docker push "$repo:$tag"
fi
