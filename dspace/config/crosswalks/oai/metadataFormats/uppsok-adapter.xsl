<?xml version="1.0" encoding="UTF-8" ?>
<!--
    The contents of this file are subject to the license and copyright
    detailed in the LICENSE and NOTICE files at the root of the source tree.
    Developed by DSpace @ Lyncode.
-->
<xsl:stylesheet
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:doc="http://www.lyncode.com/xoai"
    xmlns:dc="http://purl.org/dc/elements/1.1/"
    version="1.0" exclude-result-prefixes="doc">
    <xsl:import href="uppsok.xsl"/>

    <xsl:template name="adapter-set-markers">
        <xsl:for-each select="doc:metadata/doc:element[@name='dc']/doc:element[@name='setspec']/doc:element[@name='uppsok']/doc:element/doc:field[@name='value']">
            <dc:uppsok><xsl:value-of select="." /></dc:uppsok>
        </xsl:for-each>
    </xsl:template>
</xsl:stylesheet>
