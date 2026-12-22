/*
 * Copyright (C) 2004 Joe Walnes.
 * Copyright (C) 2006, 2007, 2015, 2016, 2019 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 29. September 2004 by James Strachan
 */
package com.thoughtworks.xstream.io.xml;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.XStreamException;
import com.thoughtworks.xstream.io.HierarchicalStreamReader;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


public class StaxReaderTest extends AbstractStaxReaderTest {
    @Override
    protected StaxDriver createDriver(final QNameMap qnameMap) {
        return new StaxDriver(qnameMap);
    }

    @Override
    protected String getSpecialCharsInJavaNamesForXml10() {
        return super.getSpecialCharsInJavaNamesForXml10_4th();
    }

    @Override
    @Test
    public void testIsXXEVulnerableWithExternalGeneralEntity() throws Exception {
        try {
            super.testIsXXEVulnerableWithExternalGeneralEntity();
        } catch (final XStreamException e) {
            final String message = e.getCause().getMessage();
            if (!message.contains("external entity")) {
                throw e;
            }
        }
    }

    @Override
    @Test
    public void testIsXXEVulnerableWithExternalParameterEntity() throws Exception {
        try {
            super.testIsXXEVulnerableWithExternalParameterEntity();
            fail("Thrown " + XStreamException.class.getName() + " expected");
        } catch (final XStreamException e) {
            final String message = e.getCause().getMessage();
            if (!message.contains("external entity")) {
                if (message.contains("com.wutka.dtd.DTDParseException")) {
                    System.err.println("BEAStaxReader was selected as default StAX driver for StaxReaderTest!");
                } else {
                    throw e;
                }
            }
        }
    }

    @Override
    @Test
    public void testISOControlCharactersInValue() throws Exception {
        final HierarchicalStreamReader xmlReader = createReader(XML_1_1_HEADER + "<string>hello&#x4;-&#x96;world</string>");
        assertThat(xmlReader.getValue()).isEqualTo("hello\u0004-\u0096world");
        xmlReader.close();
    }

    @Override
    @Test
    public void testNullCharacterInValue() throws Exception {
        // not possible, null value is invalid in XML
    }

    @Override
    @Test
    public void testNonUnicodeCharacterInValue() throws Exception {
        // not possible, character is invalid in XML
    }

    @Override
    @Test
    public void testNonUnicodeCharacterInCDATA() throws Exception {
        // not possible, character is invalid in XML
    }

    // inherits tests from superclass
}
