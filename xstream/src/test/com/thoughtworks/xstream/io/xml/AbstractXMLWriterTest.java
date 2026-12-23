/*
 * Copyright (C) 2004, 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2008, 2011, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 05. September 2004 by Joe Walnes
 */
package com.thoughtworks.xstream.io.xml;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.io.HierarchicalStreamWriter;


public abstract class AbstractXMLWriterTest {

    protected HierarchicalStreamWriter writer;

    /**
     * Shim for the JUnit 3 lifecycle: subclasses override setUp() and call
     * super.setUp(). After the JUnit 5 migration the base class has no lifecycle
     * of its own: this method stays unannotated (no @BeforeEach here on purpose)
     * and empty; the annotated overrides live in the subclasses.
     */
    protected void setUp() throws Exception {
        // no-op
    }

    protected abstract void assertXmlProducedIs(String expected);

    @Test
    public void testProducesXmlElements() {
        writer.startNode("hello");
        writer.setValue("world");
        writer.endNode();

        assertXmlProducedIs("<hello>world</hello>");
    }

    @Test
    public void testSupportsNestedElements() {

        writer.startNode("a");

        writer.startNode("b");
        writer.setValue("one");
        writer.endNode();

        writer.startNode("b");
        writer.setValue("two");
        writer.endNode();

        writer.startNode("c");
        writer.startNode("d");
        writer.setValue("three");
        writer.endNode();
        writer.endNode();

        writer.endNode();

        assertXmlProducedIs("<a><b>one</b><b>two</b><c><d>three</d></c></a>");
    }

    @Test
    public void testSupportsEmptyTags() {
        writer.startNode("empty");
        writer.endNode();

        assertXmlProducedIs("<empty/>");
    }

    @Test
    public void testSupportsAttributes() {
        writer.startNode("person");
        writer.addAttribute("firstname", "Joe");
        writer.addAttribute("lastname", "Walnes");
        writer.endNode();

        assertXmlProducedIs("<person firstname=\"Joe\" lastname=\"Walnes\"/>");
    }

    @Test
    public void testAttributesAreResettedForNewNode() {
        writer.startNode("work");
        writer.startNode("person");
        writer.addAttribute("firstname", "Joe");
        writer.addAttribute("lastname", "Walnes");
        writer.endNode();
        writer.startNode("project");
        writer.addAttribute("XStream", "Codehaus");
        writer.endNode();
        writer.endNode();

        assertXmlProducedIs(
            "<work><person firstname=\"Joe\" lastname=\"Walnes\"/><project XStream=\"Codehaus\"/></work>");
    }

    @Test
    public void testEscapesXmlUnfriendlyCharacters() {
        writer.startNode("evil");
        writer.addAttribute("attr", "w0000 $ <x\"x> &!;");
        writer.setValue("w0000 $ <xx> &!;");
        writer.endNode();

        assertXmlProducedIs("<evil attr=\"w0000 $ &lt;x&quot;x&gt; &amp;!;\">w0000 $ &lt;xx&gt; &amp;!;</evil>");
    }

    @Test
    public void testEscapesWhitespaceCharactersInValue() {
        writer.startNode("evil");
        writer.setValue("  one\ntwo\rthree\r\nfour\n\r  five\tsix  ");
        writer.endNode();

        assertXmlProducedIs("" //
            + "<evil>  one\n"
            + "two&#xd;three&#xd;\n"
            + "four\n"
            + "&#xd;  five\tsix  </evil>");
    }

    @Test
    public void testEscapesWhitespaceCharactersInAttribute() {
        writer.startNode("evil");
        writer.addAttribute("attr", "  one\ntwo\rthree\r\nfour\n\r  five\tsix  ");
        writer.endNode();

        assertXmlProducedIs("<evil attr=\"  one&#xa;two&#xd;three&#xd;&#xa;four&#xa;&#xd;  five&#x9;six  \"/>");
    }

    @Test
    public void testSupportsEmptyNestedTags() {
        writer.startNode("parent");
        writer.startNode("child");
        writer.endNode();
        writer.endNode();

        assertXmlProducedIs("<parent><child/></parent>");
    }
}
