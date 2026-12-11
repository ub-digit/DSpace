#
# The contents of this file are subject to the license and copyright
# detailed in the LICENSE and NOTICE files at the root of the source
# tree and available online at
#
# http://www.dspace.org/license/
#

# To build use root as context for (easier) access to solr cfgs
# docker build --build-arg SOLR_VERSION=9.8 -f ./dspace/src/main/docker/dspace-solr/Dockerfile .
# This will be published as dspace/dspace-solr:$DSPACE_VERSION

ARG SOLR_VERSION=9.8

# NOTE: Cannot use the "-slim" image because it doesn't include the extra modules needed for DSpace (e.g. icu4j)
FROM docker.io/solr:${SOLR_VERSION}

ENV CONFIGSET_PATH=/opt/solr/server/solr/configsets

# Customize SOLR_OPTS to enable "<lib>" tags in solrconfig.xml files
# Also set several environment variables to save configset paths used below
ENV SOLR_OPTS="-Dsolr.config.lib.enabled=true"
    
USER root

# Copy configurations from the external 'solrconfigs' build context
COPY --from=solrconfigs authority/conf $CONFIGSET_PATH/authority/conf
COPY --from=solrconfigs oai/conf $CONFIGSET_PATH/oai/conf
COPY --from=solrconfigs search/conf $CONFIGSET_PATH/search/conf
COPY --from=solrconfigs statistics/conf $CONFIGSET_PATH/statistics/conf
COPY --from=solrconfigs qaevent/conf $CONFIGSET_PATH/qaevent/conf
COPY --from=solrconfigs suggestion/conf $CONFIGSET_PATH/suggestion/conf
COPY --from=solrconfigs audit/conf $CONFIGSET_PATH/audit/conf

COPY docker-entrypoint.sh /usr/local/bin/gub-docker-entrypoint.sh
ENTRYPOINT ["gub-docker-entrypoint.sh"]

RUN chown -R solr:solr /opt/solr/server/solr/configsets

USER solr
