/*
 * Copyright (C) 2011, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 11. August 2011 by Joerg Schaible.
 */

package com.thoughtworks.xstream.io.xml.xppdom;

import java.util.Comparator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


/**
 * Tests {@link XppDomComparator}.
 *
 * @author J&ouml;rg Schaible
 */
public class XppDomComparatorTest {
    // ~ Instance fields --------------------------------------------------------

    private ThreadLocal<String> xpath;
    private XppDomComparator comparator;

    // ~ Methods ----------------------------------------------------------------

    @BeforeEach
    protected void setUp() throws Exception {
        xpath = new ThreadLocal<>();
        comparator = new XppDomComparator(xpath);
    }

    private void assertEquals(final Comparator<XppDom> comparator, final XppDom o1, final XppDom o2) {
        if (comparator.compare(o1, o2) != 0) {
            fail("Cpmarator claims '" + o1 + "' to be different from '" + o2 + "'");
        }
    }

    /**
     * Tests comparison of empty document.
     *
     * @throws Exception unexpected
     */
    @Test
    public void testEqualsEmptyDocuments() throws Exception {
        final String xml = "<dom/>";
        final XppDom dom1 = XppFactory.buildDom(xml);
        final XppDom dom2 = XppFactory.buildDom(xml);
        assertEquals(comparator, dom1, dom2);
        assertThat(xpath.get()).isNull();
    }

    /**
     * Tests comparison of different values.
     *
     * @throws Exception unexpected
     */
    @Test
    public void testSortsElementsWithDifferentValue() throws Exception {
        final XppDom dom1 = XppFactory.buildDom("<dom>value1</dom>");
        final XppDom dom2 = XppFactory.buildDom("<dom>value2</dom>");
        assertThat(comparator.compare(dom1, dom2)).isEqualTo(-1);
        assertThat(xpath.get()).isEqualTo("/dom::text()");
        assertThat(comparator.compare(dom2, dom1)).isEqualTo(1);
        assertThat(xpath.get()).isEqualTo("/dom::text()");
    }

    /**
     * Tests comparison of a value and null.
     *
     * @throws Exception unexpected
     */
    @Test
    public void testSortsElementsWithValueAndNull() throws Exception {
        final XppDom dom1 = XppFactory.buildDom("<dom/>");
        final XppDom dom2 = XppFactory.buildDom("<dom>value</dom>");
        assertThat(comparator.compare(dom1, dom2)).isEqualTo(-1);
        assertThat(xpath.get()).isEqualTo("/dom::text()");
        assertThat(comparator.compare(dom2, dom1)).isEqualTo(1);
        assertThat(xpath.get()).isEqualTo("/dom::text()");
    }

    /**
     * Tests comparison of attributes.
     *
     * @throws Exception unexpected
     */
    @Test
    public void testEqualsAttributes() throws Exception {
        final String xml = "<dom a='1' b='2'/>";
        final XppDom dom1 = XppFactory.buildDom(xml);
        final XppDom dom2 = XppFactory.buildDom(xml);
        assertEquals(comparator, dom1, dom2);
        assertThat(xpath.get()).isNull();
    }

    /**
     * Tests comparison of attributes in different order.
     *
     * @throws Exception unexpected
     */
    @Test
    public void testEqualsAttributesInDifferentOrder() throws Exception {
        final XppDom dom1 = XppFactory.buildDom("<dom a='1' b='2'/>");
        final XppDom dom2 = XppFactory.buildDom("<dom b='2' a='1'/>");
        assertEquals(comparator, dom1, dom2);
        assertThat(xpath.get()).isNull();
    }

    /**
     * Tests comparison of same attributes with different values.
     *
     * @throws Exception unexpected
     */
    @Test
    public void testSortsSameAttributes() throws Exception {
        final XppDom dom1 = XppFactory.buildDom("<dom a='1' b='2'/>");
        final XppDom dom2 = XppFactory.buildDom("<dom a='2' b='1'/>");
        assertThat(comparator.compare(dom1, dom2)).isEqualTo(-1);
        assertThat(xpath.get()).isEqualTo("/dom[@a]");
        assertThat(comparator.compare(dom2, dom1)).isEqualTo(1);
        assertThat(xpath.get()).isEqualTo("/dom[@a]");
    }

    /**
     * Tests comparison of different attributes.
     *
     * @throws Exception unexpected
     */
    @Test
    public void testSortsDifferentAttributes() throws Exception {
        final XppDom dom1 = XppFactory.buildDom("<dom a='1'/>");
        final XppDom dom2 = XppFactory.buildDom("<dom b='1'/>");
        assertThat(comparator.compare(dom1, dom2)).isEqualTo(-1);
        assertThat(xpath.get()).isEqualTo("/dom[@a?]");
        assertThat(comparator.compare(dom2, dom1)).isEqualTo(1);
        assertThat(xpath.get()).isEqualTo("/dom[@b?]");
    }

    /**
     * Tests comparison of different number of attributes.
     *
     * @throws Exception unexpected
     */
    @Test
    public void testSortsAccordingNumberOfAttributes() throws Exception {
        final XppDom dom1 = XppFactory.buildDom("<dom/>");
        final XppDom dom2 = XppFactory.buildDom("<dom a='1'/>");
        assertThat(comparator.compare(dom1, dom2)).isEqualTo(-1);
        assertThat(xpath.get()).isEqualTo("/dom::count(@*)");
        assertThat(comparator.compare(dom2, dom1)).isEqualTo(1);
        assertThat(xpath.get()).isEqualTo("/dom::count(@*)");
    }

    /**
     * Tests comparison of document with children.
     *
     * @throws Exception unexpected
     */
    @Test
    public void testEqualsDocumentsWithChildren() throws Exception {
        final String xml = "<dom><a/></dom>";
        final XppDom dom1 = XppFactory.buildDom(xml);
        final XppDom dom2 = XppFactory.buildDom(xml);
        assertEquals(comparator, dom1, dom2);
        assertThat(xpath.get()).isNull();
    }

    /**
     * Tests comparison of different number of children.
     *
     * @throws Exception unexpected
     */
    @Test
    public void testSortsAccordingNumberOfChildren() throws Exception {
        final XppDom dom1 = XppFactory.buildDom("<dom/>");
        final XppDom dom2 = XppFactory.buildDom("<dom><a/></dom>");
        assertThat(comparator.compare(dom1, dom2)).isEqualTo(-1);
        assertThat(xpath.get()).isEqualTo("/dom::count(*)");
        assertThat(comparator.compare(dom2, dom1)).isEqualTo(1);
        assertThat(xpath.get()).isEqualTo("/dom::count(*)");
    }

    /**
     * Tests comparison of different elements.
     *
     * @throws Exception unexpected
     */
    @Test
    public void testSortsElementsByName() throws Exception {
        final XppDom dom1 = XppFactory.buildDom("<dom><a/></dom>");
        final XppDom dom2 = XppFactory.buildDom("<dom><b/></dom>");
        assertThat(comparator.compare(dom1, dom2)).isEqualTo(-1);
        assertThat(xpath.get()).isEqualTo("/dom/a[0]?");
        assertThat(comparator.compare(dom2, dom1)).isEqualTo(1);
        assertThat(xpath.get()).isEqualTo("/dom/b[0]?");
    }

    /**
     * Tests comparison of different nth elements.
     *
     * @throws Exception unexpected
     */
    @Test
    public void testSortsElementsByNthName() throws Exception {
        final XppDom dom1 = XppFactory.buildDom("<dom><a/><b/><c/><a/></dom>");
        final XppDom dom2 = XppFactory.buildDom("<dom><a/><b/><c/><b/></dom>");
        assertThat(comparator.compare(dom1, dom2)).isEqualTo(-1);
        assertThat(xpath.get()).isEqualTo("/dom/a[1]?");
        assertThat(comparator.compare(dom2, dom1)).isEqualTo(1);
        assertThat(xpath.get()).isEqualTo("/dom/b[1]?");
    }

    /**
     * Tests comparison sorts attributes before elements.
     *
     * @throws Exception unexpected
     */
    @Test
    public void testSortsAttributesBeforeElements() throws Exception {
        final XppDom dom1 = XppFactory.buildDom("<dom x='a'><a/></dom>");
        final XppDom dom2 = XppFactory.buildDom("<dom x='b'><b/></dom>");
        assertThat(comparator.compare(dom1, dom2)).isEqualTo(-1);
        assertThat(xpath.get()).isEqualTo("/dom[@x]");
        assertThat(comparator.compare(dom2, dom1)).isEqualTo(1);
        assertThat(xpath.get()).isEqualTo("/dom[@x]");
    }

    /**
     * Tests comparison will reset XPath after recursion.
     *
     * @throws Exception unexpected
     */
    @Test
    public void testWillResetXPathAfterRecursion() throws Exception {
        final XppDom dom1 = XppFactory.buildDom("<dom><a><b>foo</b></a><c x='1'/></dom>");
        final XppDom dom2 = XppFactory.buildDom("<dom><a><b>foo</b></a><c x='2'/></dom>");
        assertThat(comparator.compare(dom1, dom2)).isEqualTo(-1);
        assertThat(xpath.get()).isEqualTo("/dom/c[0][@x]");
        assertThat(comparator.compare(dom2, dom1)).isEqualTo(1);
        assertThat(xpath.get()).isEqualTo("/dom/c[0][@x]");
    }

    /**
     * Tests comparison of empty document.
     *
     * @throws Exception unexpected
     */
    @Test
    public void testCompareWithoutReference() throws Exception {
        comparator = new XppDomComparator();
        final String xml = "<dom/>";
        final XppDom dom1 = XppFactory.buildDom(xml);
        final XppDom dom2 = XppFactory.buildDom(xml);
        assertEquals(comparator, dom1, dom2);
        assertThat(xpath.get()).isNull();
    }
}
