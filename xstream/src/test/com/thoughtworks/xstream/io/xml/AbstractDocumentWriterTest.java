/*
 * Copyright (C) 2006, 2007, 2008, 2009, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 19. October 2006 by Joerg Schaible
 */
package com.thoughtworks.xstream.io.xml;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.io.copy.HierarchicalStreamCopier;
import com.thoughtworks.xstream.io.xml.xppdom.XppDom;

import static org.assertj.core.api.Assertions.assertThat;


public abstract class AbstractDocumentWriterTest<E> {

    private final HierarchicalStreamCopier copier = new HierarchicalStreamCopier();
    protected DocumentWriter<E> writer;

    /**
     * Shim for the JUnit 3 lifecycle: subclasses override setUp() and call
     * super.setUp(). After the JUnit 5 migration the base class has no lifecycle
     * of its own: this method stays unannotated (no @BeforeEach here on purpose)
     * and empty; the annotated overrides live in the subclasses.
     */
    protected void setUp() throws Exception {
        // no-op
    }

    protected abstract DocumentReader createDocumentReaderFor(E node);

    protected void assertDocumentProducedIs(final XppDom expected) {
        assertDocumentProducedIs(new XppDom[]{expected});
    }

    protected boolean equals(final XppDom node1, final XppDom node2) {
        if (node1.getName().equals(node2.getName())) {
            final String value1 = node1.getValue();
            final String value2 = node2.getValue();
            if (value1 == null && value2 == null || value1.equals(value2)) {
                final Set<String> set1 = new HashSet<>(Arrays.asList(node1.getAttributeNames()));
                final Set<String> set2 = new HashSet<>(Arrays.asList(node2.getAttributeNames()));
                if (set1.equals(set2)) {
                    final XppDom[] children1 = node1.getChildren();
                    final XppDom[] children2 = node2.getChildren();
                    if (children1.length == children2.length) {
                        for (int i = 0; i < children1.length; i++) {
                            if (!equals(children1[i], children2[i])) {
                                return false;
                            }
                        }
                        return true;
                    }
                }
            }
        }
        return false;
    }

    protected void assertDocumentProducedIs(final XppDom[] expected) {
        for (final XppDom element : expected) {
            copier.copy(new XppDomReader(element), writer);
        }
        final List<E> nodes = writer.getTopLevelNodes();
        final Deque<XppDom> deque = new ArrayDeque<>(Arrays.asList(expected));
        assertThat(nodes.size()).isEqualTo(expected.length);
        for (final E node : nodes) {
            try (final XppDomWriter xpp3 = new XppDomWriter()) {
                copier.copy(createDocumentReaderFor(node), xpp3);
                assertThat(equals(deque.pollFirst(), xpp3.getConfiguration())).isTrue();
            }
        }
    }

    @Test
    public void testProducesDomElements() {
        final XppDom root = new XppDom("hello");
        root.setValue("world");
        assertDocumentProducedIs(root);
    }

    @Test
    public void testSupportsNestedElements() {
        final XppDom a = new XppDom("a");

        XppDom b = new XppDom("b");
        b.setValue("one");
        a.addChild(b);

        b = new XppDom("b");
        b.setValue("two");
        a.addChild(b);

        final XppDom c = new XppDom("c");
        a.addChild(c);
        final XppDom d = new XppDom("d");
        d.setValue("three");
        c.addChild(d);

        assertDocumentProducedIs(a);
    }

    @Test
    public void testSupportsAttributes() {
        final XppDom person = new XppDom("person");
        person.setAttribute("firstname", "Joe");
        person.setAttribute("lastname", "Walnes");
        assertDocumentProducedIs(person);
    }

    @Test
    public void testAttributesAreResettedForNewNode() {
        final XppDom[] roots = new XppDom[2];
        final XppDom person = roots[0] = new XppDom("person");
        person.setAttribute("firstname", "Joe");
        person.setAttribute("lastname", "Walnes");
        final XppDom project = roots[1] = new XppDom("project");
        project.setAttribute("XStream", "Codehaus");

        assertDocumentProducedIs(roots);
    }

    @Test
    public void testSupportsEmptyNestedTags() {
        final XppDom parent = new XppDom("parent");
        parent.addChild(new XppDom("child"));

        assertDocumentProducedIs(parent);
    }

    protected void assertDocumentProducedIs(final XppDom expected, final XppDom tree) {
        try (XppDomReader reader = new XppDomReader(tree)) {
            copier.copy(reader, writer);
        }

        final List<E> nodes = writer.getTopLevelNodes();
        assertThat(nodes.size()).isEqualTo(1);
        for (final E node : nodes) {
            try (final XppDomWriter xpp3 = new XppDomWriter()) {
                copier.copy(createDocumentReaderFor(node), xpp3);
                assertThat(equals(expected, xpp3.getConfiguration())).isTrue();
            }
        }
    }
}
