if test "$1" = ""
then
  source "$(dirname -- "${BASH_SOURCE[0]}")/.env"
else
  GUB_DSPACE_VERSION=$1
fi

PRODUCTION_IMAGE=docker.ub.gu.se/dspace:dspace-10_x-${GUB_DSPACE_VERSION}
DEVELOPMENT_IMAGE=docker.ub.gu.se/dspace:dspace-10_x-dev # No versioned image to save space, needs docker compose pull

