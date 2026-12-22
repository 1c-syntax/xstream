/*
 * Copyright (C) 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2010, 2011, 2013, 2014, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 08. May 2005 by Joe Walnes
 */
package com.thoughtworks.acceptance;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.TreeMap;
import java.util.TreeSet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.core.JVM;

import static org.assertj.core.api.Assertions.assertThat;


public class TreeMapAndTreeSetTest extends AbstractAcceptanceTest {

    public static class MyComparator implements Comparator<String> {
        @SuppressWarnings("unused")
        private final String something = "stuff";

        @Override
        public int compare(final String o1, final String o2) {
            return o1.compareTo(o2);
        }
    }

    public static class UnusedComparator implements Comparator<String> {

        private final static Comparator<String> THROWING_COMPARATOR = new Comparator<String>() {

            @Override
            public int compare(final String o1, final String o2) {
                throw new UnsupportedOperationException();
            }

        };

        @Override
        public int compare(final String o1, final String o2) {
            return o1.compareTo(o2);
        }

        private Object readResolve() {
            return THROWING_COMPARATOR;
        }
    }

    @Override
    @BeforeEach
    protected void setUp() throws Exception {
        super.setUp();
        xstream.alias("my-comparator", MyComparator.class);
        xstream.alias("unused-comparator", UnusedComparator.class);
    }

    @Test
    public void testTreeMapWithComparator() {
        final TreeMap<String, String> map = new TreeMap<>(new MyComparator());
        map.put("benny", "hill");
        map.put("joe", "walnes");

        final String expected = ""
            + "<tree-map>\n"
            + "  <comparator class=\"my-comparator\">\n"
            + "    <something>stuff</something>\n"
            + "  </comparator>\n"
            + "  <entry>\n"
            + "    <string>benny</string>\n"
            + "    <string>hill</string>\n"
            + "  </entry>\n"
            + "  <entry>\n"
            + "    <string>joe</string>\n"
            + "    <string>walnes</string>\n"
            + "  </entry>\n"
            + "</tree-map>";

        final TreeMap<String, String> result = assertBothWays(map, expected);
        assertThat(result.comparator().getClass()).isEqualTo(MyComparator.class);
    }

    @Test
    public void testTreeMapWithoutComparator() {
        final TreeMap<String, String> map = new TreeMap<>();
        map.put("benny", "hill");
        map.put("joe", "walnes");

        final String expected = ""
            + "<tree-map>\n"
            + "  <entry>\n"
            + "    <string>benny</string>\n"
            + "    <string>hill</string>\n"
            + "  </entry>\n"
            + "  <entry>\n"
            + "    <string>joe</string>\n"
            + "    <string>walnes</string>\n"
            + "  </entry>\n"
            + "</tree-map>";

        final TreeMap<String, String> result = assertBothWays(map, expected);
        assertThat(result.comparator()).isNull();
    }

    @Test
    public void testEmptyTreeMap() {
        final TreeMap<String, String> map = new TreeMap<>();

        final String expected = "<tree-map/>";
        final TreeMap<String, String> result = assertBothWays(map, expected);
        assertThat(result.comparator()).isNull();
    }

    @Test
    public void testTreeMapDoesNotUseComparatorAtDeserialization() {
        if (JVM.hasOptimizedTreeMapPutAll()) {
            final TreeMap<String, String> map = new TreeMap<>(new UnusedComparator());
            map.put("john", "doe");
            map.put("benny", "hill");
            map.put("joe", "walnes");

            final String expected = ""
                + "<tree-map>\n"
                + "  <comparator class=\"unused-comparator\"/>\n"
                + "  <entry>\n"
                + "    <string>benny</string>\n"
                + "    <string>hill</string>\n"
                + "  </entry>\n"
                + "  <entry>\n"
                + "    <string>joe</string>\n"
                + "    <string>walnes</string>\n"
                + "  </entry>\n"
                + "  <entry>\n"
                + "    <string>john</string>\n"
                + "    <string>doe</string>\n"
                + "  </entry>\n"
                + "</tree-map>";

            assertThat(xstream.toXML(map)).isEqualTo(expected);
            final TreeMap<String, String> result = xstream.fromXML(expected);
            assertThat(result.comparator()).isSameAs(UnusedComparator.THROWING_COMPARATOR);
            assertThat(new ArrayList<>(result.entrySet())).isEqualTo(new ArrayList<>(map.entrySet()));
        }
    }

    @Test
    public void testTreeSetWithComparator() {
        final TreeSet<String> set = new TreeSet<>(new MyComparator());
        set.add("hi");
        set.add("bye");

        final String expected = ""
            + "<sorted-set>\n"
            + "  <comparator class=\"my-comparator\">\n"
            + "    <something>stuff</something>\n"
            + "  </comparator>\n"
            + "  <string>bye</string>\n"
            + "  <string>hi</string>\n"
            + "</sorted-set>";

        final TreeSet<String> result = assertBothWays(set, expected);
        assertThat(result.comparator().getClass()).isEqualTo(MyComparator.class);
    }

    @Test
    public void testTreeSetWithoutComparator() {
        final TreeSet<String> set = new TreeSet<>();
        set.add("hi");
        set.add("bye");

        final String expected = ""
            + "<sorted-set>\n"
            + "  <string>bye</string>\n"
            + "  <string>hi</string>\n"
            + "</sorted-set>";

        final TreeSet<String> result = assertBothWays(set, expected);
        assertThat(result.comparator()).isNull();
    }

    @Test
    public void testEmptyTreeSet() {
        final TreeSet<String> set = new TreeSet<>();

        final String expected = "<sorted-set/>";
        final TreeSet<String> result = assertBothWays(set, expected);
        assertThat(result.comparator()).isNull();
    }

    @Test
    public void testTreeSetDoesNotUseComparatorAtDeserialization() {
        if (JVM.hasOptimizedTreeSetAddAll()) {
            final TreeSet<String> set = new TreeSet<>(new UnusedComparator());
            set.add("guy");
            set.add("hi");
            set.add("bye");

            final String expected = ""
                + "<sorted-set>\n"
                + "  <comparator class=\"unused-comparator\"/>\n"
                + "  <string>bye</string>\n"
                + "  <string>guy</string>\n"
                + "  <string>hi</string>\n"
                + "</sorted-set>";

            assertThat(xstream.toXML(set)).isEqualTo(expected);
            final TreeSet<String> result = xstream.fromXML(expected);
            assertThat(result.comparator()).isSameAs(UnusedComparator.THROWING_COMPARATOR);
            assertThat(new ArrayList<>(result)).isEqualTo(new ArrayList<>(set));
        }
    }

    @Test
    public void testTreeSetRemoveWorksProperlyAfterDeserialization() {
        final TreeSet<String> set = new TreeSet<>();
        set.add("guy");
        set.add("hi");
        set.add("bye");

        final TreeSet<String> result = xstream.fromXML(xstream.toXML(set));
        assertThat(result.remove("hi")).isTrue();
    }
}
