/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.sort;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;

public class SwedishBrowseOrderTest {
    @Test
    public void sortsSwedishLettersAndRetainsPrefixes() {
        SwedishBrowseOrder order = new SwedishBrowseOrder();
        order.setPluginInstanceName("title");
        List<String> keys = List.of("Z", "Å", "Ä", "Ö").stream()
            .map(letter -> order.makeSortString(letter, null)).toList();
        assertEquals(keys, keys.stream().distinct().sorted().toList());
        assertTrue(order.makeSortString("‘Åland’", "sv").startsWith(keys.get(1)));
        assertEquals(order.makeSortString("Å", "sv"), keys.get(1));
        assertEquals(order.makeSortString("É", "fr"), order.makeSortString("e", "en"));
    }
}
