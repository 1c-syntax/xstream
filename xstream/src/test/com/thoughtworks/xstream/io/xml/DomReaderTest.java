/*
 * Copyright (C) 2004, 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2015, 2016, 2017, 2018, 2019 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 07. March 2004 by Joe Walnes
 */
package com.thoughtworks.xstream.io.xml;

import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.util.HashMap;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.thoughtworks.xstream.XStreamException;
import com.thoughtworks.xstream.io.HierarchicalStreamReader;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


public class DomReaderTest extends AbstractXMLReaderTest {

    // factory method
    @Override
    protected HierarchicalStreamReader createReader(final String xml) throws Exception {
        return new DomDriver().createReader(new StringReader(xml));
    }

    @Override
    protected String getSpecialCharsInJavaNamesForXml10() {
        return super.getSpecialCharsInJavaNamesForXml10_4th();
    }

    private Document buildDocument(final String xml) throws Exception {
        final DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        final DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
        final ByteArrayInputStream inputStream = new ByteArrayInputStream(xml.getBytes());
        final Document document = documentBuilder.parse(inputStream);
        return document;
    }

    @Test
    public void testCanReadFromElementOfLargerDocument() throws Exception {
        final Document document = buildDocument(""
            + "<big>"
            + "  <small>"
            + "    <tiny/>"
            + "  </small>"
            + "  <small-two>"
            + "  </small-two>"
            + "</big>");
        final Element small = (Element)document.getDocumentElement().getElementsByTagName("small").item(0);

        try (final HierarchicalStreamReader xmlReader = new DomReader(small)) {
            assertThat(xmlReader.getNodeName()).isEqualTo("small");
            xmlReader.moveDown();
            assertThat(xmlReader.getNodeName()).isEqualTo("tiny");
        }
    }

    @Override
    @Test
    public void testExposesAttributesKeysAndValuesByIndex() throws Exception {

        // overrides test in superclass, because DOM does not retain order of actualAttributes.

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
            if (!message.contains("DOCTYPE")) {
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
            if (!message.contains("DOCTYPE")) {
                throw e;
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
