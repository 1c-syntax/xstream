/*
 * Copyright (C) 2004, 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2009, 2011, 2015, 2016, 2018, 2019 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 07. March 2004 by Joe Walnes
 */
package com.thoughtworks.xstream.io.xml;

import java.io.StringReader;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.XStreamException;
import com.thoughtworks.xstream.io.HierarchicalStreamReader;
import com.thoughtworks.xstream.io.xml.xppdom.XppDom;
import com.thoughtworks.xstream.io.xml.xppdom.XppFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


public class XppDomReaderTest extends AbstractXMLReaderTest {
    @Override
    protected HierarchicalStreamReader createReader(String xml) throws Exception {
        // kXml2 fails to replace tab characters in attributes to space as required by XML spec
        if (xml.indexOf('\t') >= 0) {
            xml = xml.replace('\t', ' ');
        }
        return new KXml2DomDriver().createReader(new StringReader(xml));
    }

    @Test
    public void testCanReadFromElementOfLargerDocument() throws Exception {
        final String xml = ""
            + "<big>"
            + "  <small>"
            + "    <tiny/>"
            + "  </small>"
            + "  <small-two>"
            + "  </small-two>"
            + "</big>";

        final XppDom document = XppFactory.buildDom(xml);
        final XppDom small = document.getChild("small");

        try (final HierarchicalStreamReader xmlReader = new XppDomReader(small)) {
            assertThat(xmlReader.getNodeName()).isEqualTo("small");
            xmlReader.moveDown();
            assertThat(xmlReader.getNodeName()).isEqualTo("tiny");
        }
    }

    @Override
    @Test
    public void testExposesAttributesKeysAndValuesByIndex() throws Exception {

        // overrides test in superclass, because XppDom does not retain order of actualAttributes.

        try (final HierarchicalStreamReader xmlReader = createReader(
            "<node hello='world' a='b' c='d'><empty/></node>")) {

            assertThat(xmlReader.getAttributeCount()).isEqualTo(3);

            final Map<String, String> expectedAttributes = new HashMap<>();
            expectedAttributes.put("hello", "world");
            expectedAttributes.put("a", "b");
            expectedAttributes.put("c", "d");

            final Map<String, String> actualAttributes = new HashMap<>();
            for (int i = 0; i < xmlReader.getAttributeCount(); i++) {
                final String name = xmlReader.getAttributeName(i);
                final String value = xmlReader.getAttribute(i);
                actualAttributes.put(name, value);
            }

            assertThat(actualAttributes).isEqualTo(expectedAttributes);

            xmlReader.moveDown();
            assertThat(xmlReader.getNodeName()).isEqualTo("empty");
            assertThat(xmlReader.getAttributeCount()).isEqualTo(0);
        }
    }

    @Override
    @Test
    public void testIsXXEVulnerableWithExternalGeneralEntity() throws Exception {
        try {
            super.testIsXXEVulnerableWithExternalGeneralEntity();
            fail("Thrown " + XStreamException.class.getName() + " expected");
        } catch (final XStreamException e) {
            final String message = e.getCause().getMessage();
            if (!message.contains("resolve")) {
                throw e;
            }
        }
    }

    // inherits tests from superclass
}
