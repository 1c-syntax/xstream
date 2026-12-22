/*
 * Copyright (C) 2004, 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2008, 2011, 2012, 2013, 2015, 2018, 2019 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 21. March 2019 by Joerg Schaible, extracted from AbstractreaderTest
 */
package com.thoughtworks.xstream.io.xml;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.io.HierarchicalStreamReader;

import static org.assertj.core.api.Assertions.assertThat;


public abstract class AbstractReaderTest {

    protected abstract HierarchicalStreamReader createReader(String xml) throws Exception;

    /**
     * Shim for the JUnit 3 lifecycle: subclasses override setUp() and call
     * super.setUp(). After the JUnit 5 migration the base class has no lifecycle
     * of its own: this method stays unannotated (no @BeforeEach here on purpose)
     * and empty; the annotated overrides live in the subclasses.
     */
    protected void setUp() throws Exception {
        // no-op
    }

    @Test
    public void testStartsAtRootTag() throws Exception {
        final HierarchicalStreamReader reader = createReader("<hello/>");
        assertThat(reader.getNodeName()).isEqualTo("hello");
        reader.close();
    }

    @Test
    public void testCanNavigateDownChildTagsByIndex() throws Exception {
        final HierarchicalStreamReader reader = createReader("<a><b><ooh/></b><b><aah/></b></a>");
    
        assertThat(reader.getLevel()).isEqualTo(1);
        assertThat(reader.getNodeName()).isEqualTo("a");
    
        assertThat(reader.hasMoreChildren()).isTrue();
    
        reader.moveDown(); // /a/b
    
        assertThat(reader.getLevel()).isEqualTo(2);
        assertThat(reader.getNodeName()).isEqualTo("b");
    
        assertThat(reader.hasMoreChildren()).isTrue();
    
        reader.moveDown(); // a/b/ooh
        assertThat(reader.getLevel()).isEqualTo(3);
        assertThat(reader.getNodeName()).isEqualTo("ooh");
        assertThat(reader.hasMoreChildren()).isFalse();
        reader.moveUp(); // a/b
    
        assertThat(reader.getLevel()).isEqualTo(2);
        assertThat(reader.hasMoreChildren()).isFalse();
    
        reader.moveUp(); // /a
    
        assertThat(reader.getLevel()).isEqualTo(1);
        assertThat(reader.hasMoreChildren()).isTrue();
    
        reader.moveDown(); // /a/b[2]
    
        assertThat(reader.getLevel()).isEqualTo(2);
        assertThat(reader.getNodeName()).isEqualTo("b");
    
        assertThat(reader.hasMoreChildren()).isTrue();
    
        reader.moveDown(); // a/b[2]/aah
    
        assertThat(reader.getLevel()).isEqualTo(3);
        assertThat(reader.getNodeName()).isEqualTo("aah");
        assertThat(reader.hasMoreChildren()).isFalse();
    
        reader.moveUp(); // a/b[2]
    
        assertThat(reader.getLevel()).isEqualTo(2);
        assertThat(reader.hasMoreChildren()).isFalse();
    
        reader.moveUp(); // a
        assertThat(reader.getLevel()).isEqualTo(1);
    
        assertThat(reader.hasMoreChildren()).isFalse();
    
        reader.close();
    }

    @Test
    public void testAttributesCanBeFetchedFromTags() throws Exception {
        final HierarchicalStreamReader reader = createReader(""
            + "<hello one=\"1\" two=\"2\">"
            + "  <child three=\"3\"/>"
            + "</hello>"); // /hello
    
        assertThat(reader.getAttribute("one")).isEqualTo("1");
        assertThat(reader.getAttribute("two")).isEqualTo("2");
        assertThat(reader.getAttribute("three")).isNull();
    
        reader.moveDown(); // /hello/child
        assertThat(reader.getAttribute("one")).isNull();
        assertThat(reader.getAttribute("two")).isNull();
        assertThat(reader.getAttribute("three")).isEqualTo("3");
    
        reader.close();
    }

    @Test
    public void testKeepsWhitespaceAroundText() throws Exception {
        final HierarchicalStreamReader reader = createReader("<root> hello world </root>");
    
        assertThat(reader.getValue()).isEqualTo(" hello world ");
        reader.close();
    }

    @Test
    public void testReturnsLastResultForHasMoreChildrenIfCalledRepeatedlyWithoutMovingNode() throws Exception {
        final HierarchicalStreamReader reader = createReader("<row><cells></cells></row>");
    
        assertThat(reader.getNodeName()).isEqualTo("row");
        assertThat(reader.hasMoreChildren()).isTrue(); // this is OK
        assertThat(reader.hasMoreChildren()).isTrue(); // this fails
        reader.close();
    }

    @Test
    public void testExposesAttributesKeysAndValuesByIndex() throws Exception {
        final HierarchicalStreamReader reader = createReader("<node hello='world' a='b' c='d'><empty/></node>");
    
        assertThat(reader.getAttributeCount()).isEqualTo(3);
    
        assertThat(reader.getAttributeName(0)).isEqualTo("hello");
        assertThat(reader.getAttributeName(1)).isEqualTo("a");
        assertThat(reader.getAttributeName(2)).isEqualTo("c");
    
        assertThat(reader.getAttribute(0)).isEqualTo("world");
        assertThat(reader.getAttribute(1)).isEqualTo("b");
        assertThat(reader.getAttribute(2)).isEqualTo("d");
    
        reader.moveDown();
        assertThat(reader.getNodeName()).isEqualTo("empty");
        assertThat(reader.getAttributeCount()).isEqualTo(0);
        reader.close();
    }

    @Test
    public void testExposesAttributesKeysAsIterator() throws Exception {
        final HierarchicalStreamReader reader = createReader("<node hello='world' a='b' c='d'><empty/></node>");
    
        final Set<String> expected = new HashSet<>();
        expected.add("hello");
        expected.add("a");
        expected.add("c");
    
        final Set<String> actual = new HashSet<>();
        Iterator<String> iterator;
    
        iterator = reader.getAttributeNames();
        while (iterator.hasNext()) {
            actual.add(iterator.next());
        }
        assertThat(actual).isEqualTo(expected);
    
        // again, to check iteration is repeatable
        iterator = reader.getAttributeNames();
        while (iterator.hasNext()) {
            actual.add(iterator.next());
        }
        assertThat(actual).isEqualTo(expected);
        reader.close();
    }

    @Test
    public void testAllowsValueToBeReadWithoutDisturbingChildren() throws Exception {
        final HierarchicalStreamReader reader = createReader("<root><child></child><sibling>text2</sibling></root>"); // at:
                                                                                                                         // /root
    
        assertThat(reader.getNodeName()).isEqualTo("root");
        assertThat(reader.getValue()).isEqualTo("");
        assertThat(reader.hasMoreChildren()).isTrue();
    
        reader.moveDown(); // at: /root/child
        assertThat(reader.getNodeName()).isEqualTo("child");
        assertThat(reader.getAttribute("something")).isNull();
        assertThat(reader.getValue()).isEqualTo("");
    
        assertThat(reader.hasMoreChildren()).isFalse(); // <--- This is an awkward one for pull parsers
    
        reader.moveUp(); // at: /root
    
        assertThat(reader.hasMoreChildren()).isTrue();
    
        reader.moveDown(); // at: /root/sibling
        assertThat(reader.getNodeName()).isEqualTo("sibling");
        assertThat(reader.getValue()).isEqualTo("text2");
        assertThat(reader.hasMoreChildren()).isFalse();
        reader.moveUp(); // at: /root
    
        assertThat(reader.hasMoreChildren()).isFalse();
        reader.close();
    }

    @Test
    public void testExposesTextValueOfCurrentElementButNotChildren() throws Exception {
        final HierarchicalStreamReader reader = createReader("<root>hello<child>FNARR</child></root>");
    
        assertThat(reader.getValue()).isEqualTo("hello");
        reader.moveDown();
        assertThat(reader.getValue()).isEqualTo("FNARR");
        reader.moveUp();
        reader.close();
    }

    @Test
    public void testCanReadLineFeedInString() throws Exception {
        final HierarchicalStreamReader reader = createReader("<string>a\nb</string>");
        assertThat(reader.getValue()).isEqualTo("a\nb");
        reader.close();
    }

    @Test
    public void testCanReadEncodedAttribute() throws Exception {
        final HierarchicalStreamReader reader = createReader("<string __attr='value'/>");
        assertThat(reader.getAttribute("_attr")).isEqualTo("value");
        reader.close();
    }

    @Test
    public void testCanReadAttributeWithEncodedWhitespace() throws Exception {
        final HierarchicalStreamReader reader = createReader("<string attr='  A\r\t\nB  C&#x9;&#xa;&#xd;  '/>");
        assertThat(reader.getAttribute("attr")).isEqualTo("  A   B  C\t\n\r  ");
        reader.close();
    }

    @Test
    public void testCanSkipStructures() throws Exception {
        final HierarchicalStreamReader reader = createReader(
            "<a><b1><c><string><![CDATA[skip]]></string></c></b1><b2><aah/></b2><b3>OK</b3></a>");
        reader.moveDown();
        reader.moveDown();
        assertThat(reader.getNodeName()).isEqualTo("c");
        assertThat(reader.getLevel()).isEqualTo(3);
    
        reader.moveUp();
        assertThat(reader.getLevel()).isEqualTo(2);
        reader.moveUp();
        assertThat(reader.getLevel()).isEqualTo(1);
    
        reader.moveDown();
        assertThat(reader.getNodeName()).isEqualTo("b2");
        assertThat(reader.getLevel()).isEqualTo(2);
    
        reader.moveUp();
        assertThat(reader.getLevel()).isEqualTo(1);
    
        reader.moveDown();
        assertThat(reader.getNodeName()).isEqualTo("b3");
        assertThat(reader.getLevel()).isEqualTo(2);
        assertThat(reader.getValue()).isEqualTo("OK");
    
        reader.moveUp();
        assertThat(reader.getLevel()).isEqualTo(1);
    
        reader.close();
    }

    @Test
    public void testNullCharacterInValue() throws Exception {
        final HierarchicalStreamReader reader = createReader("<string>X&#x0;Y</string>");
        assertThat(reader.getValue()).isEqualTo("X\u0000Y");
        reader.close();
    }
}
