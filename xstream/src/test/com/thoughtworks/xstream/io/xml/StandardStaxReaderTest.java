/*
 * Copyright (C) 2015, 2017, 2018, 2019 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 29. September 2015 by Joerg Schaible
 */
package com.thoughtworks.xstream.io.xml;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.io.HierarchicalStreamReader;

import static org.assertj.core.api.Assertions.assertThat;


public class StandardStaxReaderTest extends AbstractStaxReaderTest {

    @Override
    protected StaxDriver createDriver(final QNameMap qnameMap) {
        return new StandardStaxDriver(qnameMap);
    }

    @Override
    protected String getSpecialCharsInJavaNamesForXml10() {
        return super.getSpecialCharsInJavaNamesForXml10_4th();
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
