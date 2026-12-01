/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.sort;

import java.util.HexFormat;
import java.util.Locale;

import com.ibm.icu.text.CollationElementIterator;
import com.ibm.icu.text.Collator;
import com.ibm.icu.text.RuleBasedCollator;
import org.dspace.core.SelfNamedPlugin;
import org.dspace.text.filter.StripLeadingNonAlphaNum;

/**
 * Swedish primary weights for browse terms. Fixed-width weights keep the term
 * sortable as text and let a normalized prefix match longer indexed terms.
 */
public class SwedishBrowseOrder extends SelfNamedPlugin implements OrderFormatDelegate {
    private static final RuleBasedCollator COLLATOR =
        (RuleBasedCollator) Collator.getInstance(Locale.forLanguageTag("sv")).freeze();

    @Override
    public String makeSortString(String value, String language) {
        String text = value.trim();
        if (OrderFormat.TITLE.equals(getPluginInstanceName())) {
            text = new StripLeadingNonAlphaNum().filter(text);
        }
        CollationElementIterator elements = COLLATOR.getCollationElementIterator(text);
        StringBuilder key = new StringBuilder();
        for (int element = elements.next(); element != CollationElementIterator.NULLORDER; element = elements.next()) {
            int weight = CollationElementIterator.primaryOrder(element);
            if (weight != 0) {
                key.append(HexFormat.of().toHexDigits((short) weight));
            }
        }
        return key.toString();
    }
}
