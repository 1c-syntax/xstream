/*
<<<<<<< HEAD:xstream/src/test/com/thoughtworks/acceptance/ConcurrentTypesTest.java
 * Copyright (C) 2012, 2015, 2017, 2018, 2021, 2022, 2023 XStream Committers.
=======
 * Copyright (C) 2012, 2015, 2017, 2018, 2022, 2023, 2026 XStream Committers.
>>>>>>> a53eed40 (Add converter for CopyOnWriteArray types. Closes #463.):xstream/src/test/com/thoughtworks/acceptance/Concurrent15TypesTest.java
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 17. July 2018 by Joerg Schaible, renamed from Concurrent15TypesTest
 */
package com.thoughtworks.acceptance;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import com.thoughtworks.acceptance.objects.Original;
import com.thoughtworks.acceptance.objects.Replaced;
import com.thoughtworks.xstream.converters.collections.MapConverter;

import static org.assertj.core.api.Assertions.assertThat;


public class ConcurrentTypesTest extends AbstractAcceptanceTest {

    @Test
    public void testConcurrentHashMap() {
        final ConcurrentHashMap<String, String> map = new ConcurrentHashMap<>();
        map.put("walnes", "joe");
        final String xml = xstream.toXML(map);
        final String expected = ""
            + "<concurrent-hash-map>\n"
            + "  <entry>\n"
            + "    <string>walnes</string>\n"
            + "    <string>joe</string>\n"
            + "  </entry>\n"
            + "</concurrent-hash-map>";
        assertThat(expected).isEqualTo(xml);
        final ConcurrentHashMap<String, String> out = xstream.fromXML(xml);
        assertThat(out.toString()).isEqualTo("{walnes=joe}");
    }

    public static class DerivedConcurrentHashMap extends ConcurrentHashMap<Object, Object> {
        private static final long serialVersionUID = 1L;
    }

    @Test
    public void testDerivedConcurrentHashMap() {
        xstream.alias("derived-map", DerivedConcurrentHashMap.class);
        xstream.registerConverter(new MapConverter(xstream.getMapper(), DerivedConcurrentHashMap.class));

        final Map<Object, Object> map = new DerivedConcurrentHashMap();
        map.put("test", "JUnit");

        final String xml = ""
            + "<derived-map>\n"
            + "  <entry>\n"
            + "    <string>test</string>\n"
            + "    <string>JUnit</string>\n"
            + "  </entry>\n"
            + "</derived-map>";

        assertBothWays(map, xml);
    }

    @Test
    public void testAtomicBoolean() {
        final AtomicBoolean atomicBoolean = new AtomicBoolean();
        assertBothWays(atomicBoolean, "<atomic-boolean>" + atomicBoolean + "</atomic-boolean>");
    }

    @Test
    public void testAtomicBooleanWithOldFormat() {
        assertThat(xstream.fromXML("" //
            + "<java.util.concurrent.atomic.AtomicBoolean>\n" //
            + "  <value>1</value>\n" //
            + "</java.util.concurrent.atomic.AtomicBoolean>").toString()).isEqualTo(new AtomicBoolean(true).toString());
    }

    @Test
    public void testAtomicInteger() {
        final AtomicInteger atomicInteger = new AtomicInteger(42);
        assertBothWays(atomicInteger, "<atomic-int>" + atomicInteger + "</atomic-int>");
    }

    @Test
    public void testAtomicIntegerWithOldFormat() {
        assertThat(xstream.fromXML("" //
            + "<java.util.concurrent.atomic.AtomicInteger>\n" //
            + "  <value>42</value>\n" //
            + "</java.util.concurrent.atomic.AtomicInteger>").toString()).isEqualTo(new AtomicInteger(42).toString());
    }

    @Test
    public void testAtomicLong() {
        final AtomicLong atomicLong = new AtomicLong(42);
        assertBothWays(atomicLong, "<atomic-long>" + atomicLong + "</atomic-long>");
    }

    @Test
    public void testAtomicLongWithOldFormat() {
        assertThat(xstream.fromXML("" //
            + "<java.util.concurrent.atomic.AtomicLong>\n" //
            + "  <value>42</value>\n" //
            + "</java.util.concurrent.atomic.AtomicLong>").toString()).isEqualTo(new AtomicInteger(42).toString());
    }

    @Test
    public void testAtomicReference() {
        final AtomicReference<String> atomicRef = new AtomicReference<>("test");
        assertBothWays(atomicRef, ("" //
            + "<atomic-reference>\n" //
            + "  <value class='string'>test</value>\n" //
            + "</atomic-reference>").replace('\'', '"'));
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testAtomicReferenceWithOldFormat() {
        assertThat(((AtomicReference<String>)xstream.fromXML("" //
            + "<java.util.concurrent.atomic.AtomicReference>\n" //
            + "  <value class='string'>test</value>\n" //
            + "</java.util.concurrent.atomic.AtomicReference>")).get()).isEqualTo(new AtomicReference<>("test").get());
    }

    @Test
    public void testEmptyAtomicReference() {
        final AtomicReference<?> atomicRef = new AtomicReference<>();
        assertBothWays(atomicRef, "<atomic-reference/>");
    }

    @Test
    public void testAtomicReferenceWithAlias() {
        xstream.aliasField("junit", AtomicReference.class, "value");
        final AtomicReference<String> atomicRef = new AtomicReference<>("test");
        assertBothWays(atomicRef, ("" //
            + "<atomic-reference>\n" //
            + "  <junit class='string'>test</junit>\n" //
            + "</atomic-reference>").replace('\'', '"'));
    }

    @Test
    public void testAtomicReferenceWithReplaced() {
        xstream.alias("original", Original.class);
        xstream.alias("replaced", Replaced.class);
        final AtomicReference<Original> atomicRef = new AtomicReference<>(new Original("test"));
        assertBothWays(atomicRef, ("" //
            + "<atomic-reference>\n" //
            + "  <value class='original' resolves-to='replaced'>\n"
            + "    <replacedValue>TEST</replacedValue>\n"
            + "  </value>\n" //
            + "</atomic-reference>").replace('\'', '"'));
    }

    @Test
    public void testCopyOnWriteArrayList() {
        final CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<String>(Arrays.asList("A", "B", "C"));
        assertBothWays(list, ("" //
            + "<copy-on-write-array-list>\n"
            + "  <string>A</string>\n"
            + "  <string>B</string>\n"
            + "  <string>C</string>\n"
            + "</copy-on-write-array-list>").replace('\'', '"'));
    }

    @Test
    public void testCopyOnWriteArrayListFormatJavaRuntime() {
        final CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<String>(Arrays.asList("A", "B", "C"));
        assertThat(xstream.<CopyOnWriteArrayList<String>>fromXML(("" //
            + "<java.util.concurrent.CopyOnWriteArrayList serialization='custom'>\n"
            + "  <java.util.concurrent.CopyOnWriteArrayList>\n"
            + "    <default/>\n"
            + "    <int>3</int>\n"
            + "    <string>A</string>\n"
            + "    <string>B</string>\n"
            + "    <string>C</string>\n"
            + "  </java.util.concurrent.CopyOnWriteArrayList>\n"
            + "</java.util.concurrent.CopyOnWriteArrayList>").replace('\'', '"'))).isEqualTo(list);
    }

    @Test
    public void testCopyOnWriteArraySet() {
        final CopyOnWriteArraySet<String> set = new CopyOnWriteArraySet<String>(Arrays.asList("A"));
        assertBothWays(set, ("" //
            + "<copy-on-write-array-set serialization='xstream'>\n"
            + "  <string>A</string>\n"
            + "</copy-on-write-array-set>").replace('\'', '"'));
    }

    @Test
    public void testCopyOnWriteArraySetFormatFromOldJavaRuntime() {
        final CopyOnWriteArraySet<String> set = new CopyOnWriteArraySet<String>(Arrays.asList("A", "B", "C"));
        // Versions before 8.482, 11.0.30, 17.0.18, 21.0.10 and 25.0.2
        assertThat(xstream.<CopyOnWriteArraySet<String>>fromXML(("" //
            + "<java.util.concurrent.CopyOnWriteArraySet>\n"
            + "  <al serialization='custom'>\n"
            + "    <java.util.concurrent.CopyOnWriteArrayList>\n"
            + "      <default/>\n"
            + "      <int>3</int>\n"
            + "      <string>B</string>\n"
            + "      <string>A</string>\n"
            + "      <string>C</string>\n"
            + "    </java.util.concurrent.CopyOnWriteArrayList>\n"
            + "  </al>\n"
            + "</java.util.concurrent.CopyOnWriteArraySet>").replace('\'', '"'))).isEqualTo(set);
    }

    @Test
    public void testCopyOnWriteArraySetFormatFromNewerJavaRuntime() {
        final CopyOnWriteArraySet<String> set = new CopyOnWriteArraySet<String>(Arrays.asList("A", "B", "C"));
        // Versions since 8.482, 11.0.30, 17.0.18, 21.0.10 and 25.0.2
        assertThat(xstream.<CopyOnWriteArraySet<String>>fromXML(("" //
            + "<java.util.concurrent.CopyOnWriteArraySet serialization='custom'>\n"
            + "  <unserializable-parents/>\n"
            + "  <java.util.concurrent.CopyOnWriteArraySet>\n"
            + "    <default>\n"
            + "      <al serialization='custom'>\n"
            + "        <java.util.concurrent.CopyOnWriteArrayList>\n"
            + "          <default/>\n"
            + "          <int>3</int>\n"
            + "          <string>C</string>\n"
            + "          <string>A</string>\n"
            + "          <string>B</string>\n"
            + "        </java.util.concurrent.CopyOnWriteArrayList>\n"
            + "      </al>\n"
            + "    </default>\n"
            + "  </java.util.concurrent.CopyOnWriteArraySet>\n"
            + "</java.util.concurrent.CopyOnWriteArraySet>").replace('\'', '"'))).isEqualTo(set);
    }
}
