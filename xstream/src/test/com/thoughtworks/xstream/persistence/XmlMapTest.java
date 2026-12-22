/*
 * Copyright (C) 2006 Joe Walnes.
 * Copyright (C) 2007, 2008, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 13. June 2006 by Guilherme Silveira
 */
package com.thoughtworks.xstream.persistence;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;


public class XmlMapTest {

    private MockedStrategy strategy;

    @BeforeEach
    public void setUp() throws Exception {
        strategy = new MockedStrategy();
    }

    @Test
    public void testWritesASingleObject() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        map.put("guilherme", "aCuteString");
        assertThat(strategy.map.containsKey("guilherme")).isTrue();
    }

    @Test
    public void testWritesTwoObjects() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        map.put("guilherme", "aCuteString");
        map.put("silveira", "anotherCuteString");
        assertThat(strategy.map.containsKey("guilherme")).isTrue();
        assertThat(strategy.map.containsKey("silveira")).isTrue();
    }

    @Test
    public void testRemovesAWrittenObject() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        map.put("guilherme", "aCuteString");
        assertThat(strategy.map.containsKey("guilherme")).isTrue();
        final String aCuteString = map.remove("guilherme");
        assertThat(aCuteString).isEqualTo("aCuteString");
        assertThat(strategy.map.containsKey("guilherme")).isFalse();
    }

    @Test
    public void testRemovesAnInvalidObject() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        final String aCuteString = map.remove("guilherme");
        assertThat(aCuteString).isNull();
    }

    @Test
    public void testHasZeroLength() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        assertThat(map.size()).isEqualTo(0);
    }

    @Test
    public void testHasOneItem() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        map.put("guilherme", "aCuteString");
        assertThat(map.size()).isEqualTo(1);
    }

    @Test
    public void testHasTwoItems() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        map.put("guilherme", "aCuteString");
        map.put("silveira", "anotherCuteString");
        assertThat(map.size()).isEqualTo(2);
    }

    @Test
    public void testIsNotEmpty() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        map.put("guilherme", "aCuteString");
        assertThat(map.isEmpty()).as("Map should not be empty").isFalse();
    }

    @Test
    public void testDoesNotContainKey() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        assertThat(map.containsKey("guilherme")).isFalse();
    }

    @Test
    public void testContainsKey() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        map.put("guilherme", "aCuteString");
        assertThat(map.containsKey("guilherme")).isTrue();
    }

    @Test
    public void testGetsAnObject() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        strategy.map.put("guilherme", "aCuteString");
        final String aCuteString = map.get("guilherme");
        assertThat(aCuteString).isEqualTo("aCuteString");
    }

    @Test
    public void testGetsAnInvalidObject() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        final String aCuteString = map.get("guilherme");
        assertThat(aCuteString).isNull();
    }

    @Test
    public void testRewritesASingleObject() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        map.put("guilherme", "aCuteString");
        assertThat(map.get("guilherme")).isEqualTo("aCuteString");
        map.put("guilherme", "anotherCuteString");
        assertThat(map.get("guilherme")).isEqualTo("anotherCuteString");
    }

    @Test
    public void testIsEmpty() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        assertThat(map.isEmpty()).as("Map should be empty").isTrue();
    }

    @Test
    public void testClearsItsObjects() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        map.put("guilherme", "aCuteString");
        map.put("silveira", "anotherCuteString");
        map.clear();
        assertThat(map.size()).isEqualTo(0);
    }

    @Test
    public void testPutsAllAddsTwoItems() {
        final Map<String, String> original = new HashMap<String, String>();
        original.put("guilherme", "aCuteString");
        original.put("silveira", "anotherCuteString");
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        map.putAll(original);
        assertThat(map.size()).isEqualTo(2);
    }

    @Test
    public void testContainsASpecificValue() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        final String value = "aCuteString";
        map.put("guilherme", value);
        assertThat(map.containsValue(value)).isTrue();
    }

    @Test
    public void testDoesNotContainASpecificValue() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        assertThat(map.containsValue("zzzz")).isFalse();
    }

    @Test
    public void testEntrySetContainsAllItems() {
        final Map<String, String> original = new HashMap<String, String>();
        original.put("guilherme", "aCuteString");
        original.put("silveira", "anotherCuteString");
        final Set<Map.Entry<String, String>> originalSet = original.entrySet();
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        map.put("guilherme", "aCuteString");
        map.put("silveira", "anotherCuteString");
        final Set<Map.Entry<String, String>> set = map.entrySet();
        assertThat(set.containsAll(originalSet)).isTrue();
    }

    // actually an acceptance test?
    @Test
    public void testIteratesOverEntryAndChecksItsKeyWithAnotherInstance() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        map.put("guilherme", "aCuteString");
        map.put("silveira", "anotherCuteString");
        final XmlMap<String, String> built = new XmlMap<String, String>(strategy);
        for (final Map.Entry<String, String> entry : map.entrySet()) {
            assertThat(built.containsKey(entry.getKey())).isTrue();
        }
    }

    // actually an acceptance test?
    @Test
    public void testIteratesOverEntryAndChecksItsValueWithAnotherInstance() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        map.put("guilherme", "aCuteString");
        map.put("silveira", "anotherCuteString");
        final XmlMap<String, String> built = new XmlMap<String, String>(strategy);
        for (final Map.Entry<String, String> entry : map.entrySet()) {
            assertThat(built.containsValue(entry.getValue())).isTrue();
        }
    }

    @Test
    public void testIteratesOverEntrySetContainingTwoItems() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        map.put("guilherme", "aCuteString");
        map.put("silveira", "anotherCuteString");
        final Map<String, String> built = new HashMap<String, String>();
        for (final Map.Entry<String, String> entry : map.entrySet()) {
            built.put(entry.getKey(), entry.getValue());
        }
        assertThat(built).isEqualTo(map);
    }

    @Test
    public void testRemovesAnItemThroughIteration() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        map.put("guilherme", "aCuteString");
        map.put("silveira", "anotherCuteString");
        for (final Iterator<Map.Entry<String, String>> iter = map.entrySet().iterator(); iter.hasNext();) {
            final Map.Entry<String, String> entry = iter.next();
            if (entry.getKey().equals("guilherme")) {
                iter.remove();
            }
        }
        assertThat(map.containsKey("guilherme")).isFalse();
    }

    @Test
    public void testRewritesAObject() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        map.put("guilherme", "aCuteString");
        map.put("guilherme", "anotherCuteString");
        assertThat(map.get("guilherme")).isEqualTo("anotherCuteString");
    }

    @Test
    public void testPutReturnsTheOldValueWhenRewritingAObject() {
        final XmlMap<String, String> map = new XmlMap<String, String>(strategy);
        map.put("guilherme", "aCuteString");
        assertThat(map.put("guilherme", "anotherCuteString")).isEqualTo("aCuteString");
    }

    private static class MockedStrategy implements PersistenceStrategy<String, String> {

        private final Map<String, String> map = new HashMap<String, String>();

        @Override
        public Iterator<Map.Entry<String, String>> iterator() {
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
        public String put(final String key, final String value) {
            return map.put(key, value);
        }

        @Override
        public String remove(final Object key) {
            return map.remove(key);
        }

    }

}
