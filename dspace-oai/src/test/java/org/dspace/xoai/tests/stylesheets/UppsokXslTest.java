/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.xoai.tests.stylesheets;

import static org.dspace.xoai.tests.support.XmlMatcherBuilder.xml;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import org.junit.Test;

public class UppsokXslTest extends AbstractXSLTest {

    @Test
    public void exportsSeparateSetMarkersAndTheSwedishDepartmentForTheHarvester() throws Exception {
        String metadata = """
            <metadata xmlns="http://www.lyncode.com/xoai">
              <element name="dc">
                <element name="setspec"><element name="uppsok"><element name="none">
                  <field name="value">Technology</field>
                  <field name="value">FineArt</field>
                </element></element></element>
                <element name="contributor"><element name="department">
                  <element name="eng"><field name="value">Department of Art</field></element>
                  <element name="swe"><field name="value">Konstnärliga institutionen</field></element>
                </element></element>
              </element>
            </metadata>
            """;
        byte[] input = metadata.getBytes(StandardCharsets.UTF_8);
        String publicResult = apply("uppsok.xsl").to(new ByteArrayInputStream(input));
        assertThat(publicResult, xml()
            .withNamespace("dc", "http://purl.org/dc/elements/1.1/")
            .withXPath("/*[count(dc:uppsok) = 0 and count(dc:publisher) = 1]"));

        String result = apply("uppsok-adapter.xsl").to(new ByteArrayInputStream(input));

        assertThat(result, xml()
            .withNamespace("oai_dc", "http://www.openarchives.org/OAI/2.0/oai_dc/")
            .withNamespace("dc", "http://purl.org/dc/elements/1.1/")
            .withXPath("/oai_dc:dc[count(dc:uppsok) = 2 and count(dc:publisher) = 1]")
            .withXPath("/oai_dc:dc/dc:uppsok[1]", equalTo("Technology"))
            .withXPath("/oai_dc:dc/dc:uppsok[2]", equalTo("FineArt"))
            .withXPath("/oai_dc:dc/dc:publisher", equalTo("Konstnärliga institutionen")));
    }
}
