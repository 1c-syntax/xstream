/*
 * Copyright (C) 2006 Joe Walnes.
 * Copyright (C) 2007, 2008, 2009, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 06. July 2006 by Guilherme Silveira
 */
package com.thoughtworks.xstream.persistence;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


public class XmlArrayListTest {
    private MockedStrategy<String> strategy;

    @BeforeEach
    public void setUp() throws Exception {
        strategy = new MockedStrategy<String>();
    }

    @Test
    public void testWritesASingleObject() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        assertThat(strategy.map.containsValue("guilherme")).isTrue();
    }

    @Test
    public void testWritesASingleObjectInANegativePosition() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        try {
            xmlList.add(-1, "guilherme");
            fail();
        } catch (final IndexOutOfBoundsException ex) {
            // ok
        }
    }

    @Test
    public void testWritesASingleObjectInFirstPosition() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        assertThat(strategy.map.containsKey(Integer.valueOf(0))).isTrue();
    }

    @Test
    public void testWritesTwoObjects() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        xmlList.add("silveira");
        assertThat(strategy.map.containsValue("guilherme")).isTrue();
        assertThat(strategy.map.containsValue("silveira")).isTrue();
        assertThat(strategy.map.containsKey(Integer.valueOf(0))).isTrue();
        assertThat(strategy.map.containsKey(Integer.valueOf(1))).isTrue();
    }

    @Test
    public void testWritesTwoObjectsGuaranteesItsEnumerationOrder() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        xmlList.add("silveira");
        assertThat(strategy.map.get(Integer.valueOf(0))).isEqualTo("guilherme");
        assertThat(strategy.map.get(Integer.valueOf(1))).isEqualTo("silveira");
    }

    @Test
    public void testWritesASecondObjectInAPositionHigherThanTheListsSize() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        try {
            xmlList.add("silveira");
            xmlList.add(3, "guilherme");
            fail();
        } catch (final IndexOutOfBoundsException ex) {
            // ok
        }
    }

    @Test
    public void testRemovesAWrittenObject() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        assertThat(xmlList.remove("guilherme")).isTrue();
        assertThat(strategy.map.containsValue("guilherme")).isFalse();
    }

    @Test
    public void testRemovesAWrittenObjectImplyingInAChangeInTheList() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        final boolean changed = xmlList.remove("guilherme");
        assertThat(changed).isTrue();
    }

    @Test
    public void testRemovesAnInvalidObjectWithoutAffectingTheList() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        final boolean removed = xmlList.remove("guilherme");
        assertThat(removed).isFalse();
    }

    @Test
    public void testHasZeroLengthWhenInstantiated() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        assertThat(xmlList.size()).isEqualTo(0);
    }

    @Test
    public void testHasOneItem() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        assertThat(xmlList.size()).isEqualTo(1);
    }

    @Test
    public void testHasTwoItems() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        xmlList.add("silveira");
        assertThat(xmlList.size()).isEqualTo(2);
    }

    @Test
    public void testIsNotEmpty() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        assertThat(xmlList.isEmpty()).isFalse();
    }

    @Test
    public void testDoesNotContainKey() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        assertThat(xmlList.contains("guilherme")).isFalse();
    }

    @Test
    public void testContainsKey() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        assertThat(xmlList.contains("guilherme")).isTrue();
    }

    @Test
    public void testGetsAnObject() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        final Object onlyValue = xmlList.iterator().next();
        assertThat(onlyValue).isEqualTo("guilherme");
    }

    @Test
    public void testGetsTheFirstObject() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        assertThat(xmlList.get(0)).isEqualTo("guilherme");
    }

    @Test
    public void testGetsTheSecondObject() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        xmlList.add("silveira");
        assertThat(xmlList.get(1)).isEqualTo("silveira");
    }

    @Test
    public void testInsertsAnObjectInTheMiddleOfTheList() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        xmlList.add("silveira");
        xmlList.add(1, "de azevedo");
        assertThat(xmlList.get(0)).isEqualTo("guilherme");
        assertThat(xmlList.get(1)).isEqualTo("de azevedo");
        assertThat(xmlList.get(2)).isEqualTo("silveira");
    }

    @Test
    public void testIteratingGuaranteesItsEnumeration() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        xmlList.add("silveira");
        final Iterator<String> it = xmlList.iterator();
        assertThat(it.next()).isEqualTo("guilherme");
        assertThat(it.next()).isEqualTo("silveira");
    }

    @Test
    public void testIsEmpty() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        assertThat(xmlList.isEmpty()).isTrue();
    }

    @Test
    public void testClearsItsObjects() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        xmlList.add("silveira");
        xmlList.clear();
        assertThat(xmlList.size()).isEqualTo(0);
    }

    @Test
    public void testPutsAllAddsTwoItems() {
        final Set<String> original = new HashSet<String>();
        original.add("guilherme");
        original.add("silveira");
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.addAll(original);
        assertThat(xmlList.size()).isEqualTo(2);
    }

    @Test
    public void testContainsASpecificValue() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        assertThat(xmlList.contains("guilherme")).isTrue();
    }

    @Test
    public void testDoesNotContainASpecificValue() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        assertThat(xmlList.contains("zzzz")).isFalse();
    }

    @Test
    public void testEntrySetContainsAllItems() {
        final Set<String> original = new HashSet<String>();
        original.add("guilherme");
        original.add("silveira");
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        xmlList.add("silveira");
        assertThat(xmlList.containsAll(original)).isTrue();
    }

    // actually an acceptance test?
    @Test
    public void testIteratesOverEntryAndChecksWithAnotherInstance() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        xmlList.add("silveira");
        final XmlArrayList<String> built = new XmlArrayList<String>(strategy);
        for (Object entry : xmlList) {
            assertThat(built.contains(entry)).isTrue();
        }
    }

    @Test
    public void testIteratesOverEntrySetContainingTwoItems() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        xmlList.add("silveira");
        final List<String> built = new ArrayList<String>();
        for (String entry : xmlList) {
            built.add(entry);
        }
        assertThat(built).isEqualTo(xmlList);
    }

    @Test
    public void testRemovesAnItemThroughIteration() {
        final XmlArrayList<String> xmlList = new XmlArrayList<String>(strategy);
        xmlList.add("guilherme");
        xmlList.add("silveira");
        for (final Iterator<String> iter = xmlList.iterator(); iter.hasNext();) {
            final Object entry = iter.next();
            if (entry.equals("guilherme")) {
                iter.remove();
            }
        }
        assertThat(xmlList.contains("guilherme")).isFalse();
    }

    private static class MockedStrategy<V> implements PersistenceStrategy<Integer, V> {

        private final Map<Integer, V> map = new HashMap<Integer, V>();

        @Override
        public Iterator<Map.Entry<Integer, V>> iterator() {
            return map.entrySet().iterator();
        }

        @Override
        public int size() {
            return map.size();
        }

        @Override
        public V get(final Object key) {
            return map.get(key);
        }

        @Override
        public V put(final Integer key, final V value) {
            return map.put(key, value);
        }

        @Override
        public V remove(final Object key) {
            return map.remove(key);
        }

    }

}
