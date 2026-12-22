/*
 * Copyright (C) 2019 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 24. February 2019 by Joerg Schaible
 */
package com.thoughtworks.xstream.io.xml;

import java.io.StringReader;

import javax.xml.namespace.QName;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.io.HierarchicalStreamReader;

import static org.assertj.core.api.Assertions.assertThat;


/**
 * @author J&ouml;rg Schaible
 */
public abstract class AbstractStaxReaderTest extends AbstractXMLReaderTest {
    /**
     * Create the StaxDriver of the current implementation.
     *
     * @param qnameMap the namespace mapping
     * @return the new StAX driver
     */
    protected abstract StaxDriver createDriver(QNameMap qnameMap);

    @Override
    protected HierarchicalStreamReader createReader(final String xml) throws Exception {
        return createReader(new QNameMap(), xml);
    }

    private final HierarchicalStreamReader createReader(final QNameMap qnameMap, final String xml) {
        return createDriver(qnameMap).createReader(new StringReader(xml));
    }

    @Test
    public void testUsingDifferentNamespacesSameAliases() {
        final QNameMap qnameMap = new QNameMap();
        qnameMap.setDefaultNamespace("uri:outer");
        qnameMap.registerMapping(new QName("uri:inner:string", "item"), "aStr");
        qnameMap.registerMapping(new QName("uri:inner:int", "item"), "anInt");

        final String xml = "" //
            + "<handler xmlns=\"uri:outer\">"
            + /**/ "<item xmlns=\"uri:inner:string\">foo</item>"
            + /**/ "<item xmlns=\"uri:inner:int\">42</item>"
            + /**/ "<protocol>"
            + /**//**/ "<yField>YField</yField>"
            + /**/ "</protocol>"
            + "</handler>";

        try (final HierarchicalStreamReader xmlReader = createReader(qnameMap, xml)) {
            assertThat(xmlReader.getNodeName()).isEqualTo("handler");
            xmlReader.moveDown();
            assertThat(xmlReader.getNodeName()).isEqualTo("aStr");
            assertThat(xmlReader.getValue()).isEqualTo("foo");
            xmlReader.moveUp();
            xmlReader.moveDown();
            assertThat(xmlReader.getNodeName()).isEqualTo("anInt");
            assertThat(xmlReader.getValue()).isEqualTo("42");
            xmlReader.moveUp();
            xmlReader.moveDown();
            assertThat(xmlReader.getNodeName()).isEqualTo("protocol");
            xmlReader.moveDown();
            assertThat(xmlReader.getNodeName()).isEqualTo("yField");
            assertThat(xmlReader.getValue()).isEqualTo("YField");
            xmlReader.moveUp();
            xmlReader.moveUp();
            xmlReader.moveUp();
        }
    }

    @Test
    public void testNamespacesAtRoot() {
        final QNameMap qnameMap = new QNameMap();
        qnameMap.registerMapping(new QName("uri:outer", "root"), "root");
        qnameMap.registerMapping(new QName("uri:inner:string", "item"), "aStr");
        qnameMap.registerMapping(new QName("uri:inner:int", "item"), "anInt");

        final String xml = "" //
            + "<root xmlns=\"uri:outer\" xmlns:s=\"uri:inner:string\" xmlns:i=\"uri:inner:int\">"
            + /**/ "<s:item>foo</s:item>"
            + /**/ "<i:item>42</i:item>"
            + /**/ "<y>?</y>"
            + "</root>";

        try (final HierarchicalStreamReader xmlReader = createReader(qnameMap, xml)) {
            assertThat(xmlReader.getNodeName()).isEqualTo("root");
            xmlReader.moveDown();
            assertThat(xmlReader.getNodeName()).isEqualTo("aStr");
            assertThat(xmlReader.getValue()).isEqualTo("foo");
            xmlReader.moveUp();
            xmlReader.moveDown();
            assertThat(xmlReader.getNodeName()).isEqualTo("anInt");
            assertThat(xmlReader.getValue()).isEqualTo("42");
            xmlReader.moveUp();
            xmlReader.moveDown();
            assertThat(xmlReader.getNodeName()).isEqualTo("y");
            assertThat(xmlReader.getValue()).isEqualTo("?");
            xmlReader.moveUp();
            xmlReader.moveUp();
        }
    }

    @Test
    public void testPrefixDefinitionsAreIgnoredWhenReadingXML() {
        final QNameMap qnameMap = new QNameMap();
        qnameMap.registerMapping(new QName("uri:outer", "root", "A"), "root");
        qnameMap.registerMapping(new QName("uri:inner:string", "item", "B"), "aStr");
        qnameMap.registerMapping(new QName("uri:inner:int", "item", "C"), "anInt");

        final String xml = "" //
            + "<root xmlns=\"uri:outer\" xmlns:s=\"uri:inner:string\" xmlns:i=\"uri:inner:int\">"
            + /**/ "<s:item>foo</s:item>"
            + /**/ "<i:item>42</i:item>"
            + /**/ "<y>?</y>"
            + "</root>";

        try (final HierarchicalStreamReader xmlReader = createReader(qnameMap, xml)) {
            assertThat(xmlReader.getNodeName()).isEqualTo("root");
            xmlReader.moveDown();
            assertThat(xmlReader.getNodeName()).isEqualTo("aStr");
            assertThat(xmlReader.getValue()).isEqualTo("foo");
            xmlReader.moveUp();
            xmlReader.moveDown();
            assertThat(xmlReader.getNodeName()).isEqualTo("anInt");
            assertThat(xmlReader.getValue()).isEqualTo("42");
            xmlReader.moveUp();
            xmlReader.moveDown();
            assertThat(xmlReader.getNodeName()).isEqualTo("y");
            assertThat(xmlReader.getValue()).isEqualTo("?");
            xmlReader.moveUp();
            xmlReader.moveUp();
        }
    }
}
