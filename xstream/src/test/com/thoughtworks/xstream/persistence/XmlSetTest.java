/*
 * Copyright (C) 2006 Joe Walnes.
 * Copyright (C) 2007, 2008, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 28. June 2006 by Guilherme Silveira
 */
package com.thoughtworks.xstream.persistence;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;


public class XmlSetTest {
    private MockedStrategy strategy;

    @BeforeEach
    public void setUp() throws Exception {
        strategy = new MockedStrategy();
    }

    @Test
    public void testWritesASingleObject() {
        final XmlSet<String> set = new XmlSet<String>(strategy);
        set.add("guilherme");
        assertThat(strategy.map.containsValue("guilherme")).isTrue();
    }

    @Test
    public void testWritesTwoObjects() {
        final XmlSet<String> set = new XmlSet<String>(strategy);
        set.add("guilherme");
        set.add("silveira");
        assertThat(strategy.map.containsValue("guilherme")).isTrue();
        assertThat(strategy.map.containsValue("silveira")).isTrue();
    }

    @Test
    public void testRemovesAWrittenObject() {
        final XmlSet<String> set = new XmlSet<String>(strategy);
        set.add("guilherme");
        assertThat(strategy.map.containsValue("guilherme")).isTrue();
        final boolean changed = set.remove("guilherme");
        assertThat(changed).isTrue();
        assertThat(strategy.map.containsValue("guilherme")).isFalse();
    }

    @Test
    public void testRemovesAnInvalidObject() {
        final XmlSet<String> set = new XmlSet<String>(strategy);
        final boolean removed = set.remove("guilherme");
        assertThat(removed).isFalse();
    }

    @Test
    public void testHasZeroLength() {
        final XmlSet<String> set = new XmlSet<String>(strategy);
        assertThat(set.size()).isEqualTo(0);
    }

    @Test
    public void testHasOneItem() {
        final XmlSet<String> set = new XmlSet<String>(strategy);
        set.add("guilherme");
        assertThat(set.size()).isEqualTo(1);
    }

    @Test
    public void testHasTwoItems() {
        final XmlSet<String> set = new XmlSet<String>(strategy);
        set.add("guilherme");
        set.add("silveira");
        assertThat(set.size()).isEqualTo(2);
    }

    @Test
    public void testIsNotEmpty() {
        final XmlSet<String> set = new XmlSet<String>(strategy);
        set.add("guilherme");
        assertThat(set.isEmpty()).as("set should not be empty").isFalse();
    }

    @Test
    public void testDoesNotContainKey() {
        final XmlSet<String> set = new XmlSet<String>(strategy);
        assertThat(set.contains("guilherme")).isFalse();
    }

    @Test
    public void testContainsKey() {
        final XmlSet<String> set = new XmlSet<String>(strategy);
        set.add("guilherme");
        assertThat(set.contains("guilherme")).isTrue();
    }

    @Test
    public void testGetsAnObject() {
        final XmlSet<String> set = new XmlSet<String>(strategy);
        set.add("guilherme");
        final Object onlyValue = set.iterator().next();
        assertThat(onlyValue).isEqualTo("guilherme");
    }

    @Test
    public void testIsEmpty() {
        final XmlSet<String> set = new XmlSet<String>(strategy);
        assertThat(set.isEmpty()).as("set should be empty").isTrue();
    }

    @Test
    public void testClearsItsObjects() {
        final XmlSet<String> set = new XmlSet<String>(strategy);
        set.add("guilherme");
        set.add("silveira");
        set.clear();
        assertThat(set.size()).isEqualTo(0);
    }

    @Test
    public void testPutsAllAddsTwoItems() {
        final Set<String> original = new HashSet<String>();
        original.add("guilherme");
        original.add("silveira");
        final XmlSet<String> set = new XmlSet<String>(strategy);
        set.addAll(original);
        assertThat(set.size()).isEqualTo(2);
    }

    @Test
    public void testContainsASpecificValue() {
        final XmlSet<String> set = new XmlSet<String>(strategy);
        set.add("guilherme");
        assertThat(set.contains("guilherme")).isTrue();
    }

    @Test
    public void testDoesNotContainASpecificValue() {
        final XmlSet<String> set = new XmlSet<String>(strategy);
        assertThat(set.contains("zzzz")).isFalse();
    }

    @Test
    public void testEntrySetContainsAllItems() {
        final Set<String> original = new HashSet<String>();
        original.add("guilherme");
        original.add("silveira");
        final XmlSet<String> set = new XmlSet<String>(strategy);
        set.add("guilherme");
        set.add("silveira");
        assertThat(set.containsAll(original)).isTrue();
    }

    // actually an acceptance test?
    @Test
    public void testIteratesOverEntryAndChecksWithAnotherInstance() {
        final XmlSet<String> set = new XmlSet<String>(strategy);
        set.add("guilherme");
        set.add("silveira");
        final XmlSet<String> built = new XmlSet<String>(strategy);
        for (final String entry : set) {
            assertThat(built.contains(entry)).isTrue();
        }
    }

    @Test
    public void testIteratesOverEntrySetContainingTwoItems() {
        final XmlSet<String> set = new XmlSet<String>(strategy);
        set.add("guilherme");
        set.add("silveira");
        final Set<String> built = new HashSet<String>();
        for (final String entry : set) {
            built.add(entry);
        }
        assertThat(built).isEqualTo(set);
    }

    @Test
    public void testRemovesAnItemThroughIteration() {
        final XmlSet<String> set = new XmlSet<String>(strategy);
        set.add("guilherme");
        set.add("silveira");
        for (final Iterator<String> iter = set.iterator(); iter.hasNext();) {
            final String entry = iter.next();
            if (entry.equals("guilherme")) {
                iter.remove();
            }
        }
        assertThat(set.contains("guilherme")).isFalse();
    }

    private static class MockedStrategy implements PersistenceStrategy<Long, String> {

        private final Map<Long, String> map = new HashMap<Long, String>();

        @Override
        public Iterator<Map.Entry<Long, String>> iterator() {
            return map.entrySet().iterator();
        }

        @Override
        public int size() {
            return map.size();
        }

        @Override
        public String get(final Object key) {
            return map.get(key);
        }

        @Override
        public String put(final Long key, final String value) {
            return map.put(key, value);
        }

        @Override
        public String remove(final Object key) {
            return map.remove(key);
        }

    }

}
