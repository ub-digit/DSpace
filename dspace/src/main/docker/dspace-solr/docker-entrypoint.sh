#!/bin/bash
#
# The contents of this file are subject to the license and copyright
# detailed in the LICENSE and NOTICE files at the root of the source
# tree and available online at
#
# http://www.dspace.org/license/
#

set -e

if [[ "$#" -eq 0 || "${1:0:1}" == '-' ]]; then
    init-var-solr
    for core in authority oai search statistics qaevent suggestion audit; do
        configset="$CONFIGSET_PATH/$core"
        core_dir="/var/solr/data/$core"
        if [[ -d "$core_dir" ]]; then
            cp -R "$configset/conf" "$core_dir/"
        else
            precreate-core "$core" "$configset"
        fi
    done
    exec solr-fg "$@"
fi

exec "$@"
