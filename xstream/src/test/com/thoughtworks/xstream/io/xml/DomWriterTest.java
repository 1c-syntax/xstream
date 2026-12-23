/*
 * Copyright (C) 2004, 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2008, 2009, 2011, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 05. September 2004 by Joe Walnes
 */
package com.thoughtworks.xstream.io.xml;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.thoughtworks.xstream.io.copy.HierarchicalStreamCopier;
import com.thoughtworks.xstream.io.xml.xppdom.XppDom;

import static org.assertj.core.api.Assertions.assertThat;


public class DomWriterTest extends AbstractDocumentWriterTest<Element> {

    private Document document;

    @Override
    @BeforeEach
    protected void setUp() throws Exception {
        super.setUp();
        final DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        final DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
        document = documentBuilder.newDocument();
        writer = new DomWriter(document);
    }

    @Override
    protected DocumentReader createDocumentReaderFor(final Element node) {
        return new DomReader(node);
    }

    // inherits tests from superclass

    @Test
    public void testCanWriteIntoArbitraryNode() {
        final Element root = document.createElement("root");
        document.appendChild(root);
        final Element a = document.createElement("a");
        root.appendChild(a);
        writer = new DomWriter(a, document, new XmlFriendlyNameCoder());

        final XppDom xppRoot = new XppDom("root");
        final XppDom xppA = new XppDom("a");
        xppRoot.addChild(xppA);
        final XppDom xppB = new XppDom("b");
        xppA.addChild(xppB);
        xppB.setAttribute("attr", "foo");

        assertDocumentProducedIs(xppA, xppB);
        try (final XppDomWriter xppDomWriter = new XppDomWriter()) {
            new HierarchicalStreamCopier().copy(createDocumentReaderFor(document.getDocumentElement()), xppDomWriter);
            assertThat(equals(xppRoot, xppDomWriter.getConfiguration())).isTrue();
        }
    }

    @Test
    public void testCanWriteIntoArbitraryNodeAgain() {
        final Element root = document.createElement("root");
        document.appendChild(root);
        final Element a = document.createElement("a");
        root.appendChild(a);
        writer = new DomWriter(a);

        final XppDom xppRoot = new XppDom("root");
        final XppDom xppA = new XppDom("a");
        xppRoot.addChild(xppA);
        final XppDom xppB = new XppDom("b");
        xppA.addChild(xppB);
        xppB.setAttribute("attr", "foo");

        assertDocumentProducedIs(xppA, xppB);
        try (final XppDomWriter xppDomWriter = new XppDomWriter()) {
            new HierarchicalStreamCopier().copy(createDocumentReaderFor(document.getDocumentElement()), xppDomWriter);
            assertThat(equals(xppRoot, xppDomWriter.getConfiguration())).isTrue();
        }
    }
}
