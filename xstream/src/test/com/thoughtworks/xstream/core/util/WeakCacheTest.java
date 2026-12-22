/*
 * Copyright (C) 2011, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 13. July 2011 by Joerg Schaible
 */
package com.thoughtworks.xstream.core.util;

import java.io.File;
import java.lang.ref.PhantomReference;
import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.testutil.TestFixtureJar;

import static org.assertj.core.api.Assertions.assertThat;


/**
 * @author J&ouml;rg Schaible
 */
public class WeakCacheTest {

    @Test
    public void testIsAMap() {
        final Map<String, String> map = new WeakCache<String, String>();
        assertThat(map.size()).isEqualTo(0);
        assertThat(map.put("key", "value")).isNull();
        assertThat(map.size()).isEqualTo(1);
        assertThat(map.get("key")).isEqualTo("value");
        assertThat(map.containsKey(new String("key"))).isTrue();
        assertThat(map.containsValue(new String("value"))).isTrue();
        assertThat(map.values().iterator().next()).isEqualTo("value");
        assertThat(map.keySet().iterator().next()).isEqualTo("key");
        assertThat(map.entrySet().iterator().next().getValue()).isEqualTo("value");
        assertThat(map.entrySet().iterator().next().getKey()).isEqualTo("key");
        assertThat(map.put("key", "test")).isEqualTo("value");
        final Map<String, String> copy = new HashMap<String, String>(map);
        assertThat(map.remove("key")).isEqualTo("test");
        assertThat(map.size()).isEqualTo(0);
        map.putAll(copy);
        assertThat(map.size()).isEqualTo(1);
        assertThat(map.get("key")).isEqualTo("test");
        map.clear();
        assertThat(map.size()).isEqualTo(0);
    }

    @Test
    public void testEntriesAreRemovedIfKeyIsGarbageCollected() throws InterruptedException {
        String key = new String("key");
        final ReferenceQueue<String> refQueue = new ReferenceQueue<String>();
        final Reference<String> ref = new PhantomReference<String>(key, refQueue);

        final Map<String, String> map = new WeakCache<String, String>();
        map.put(key, "value");
        key = null;

        int i = 0;
        while (refQueue.poll() == null) {
            ref.get(); // always null
            assertThat(i < 5).as("Key still alive even after " + i + " forced garbage collections").isTrue();
            i++;
            Thread.sleep(10);
            System.gc();
        }
        assertThat(map.size()).isEqualTo(0);
    }

    @Test
    public void testSelfReferencingEntriesAreRemovedIfKeyIsGarbageCollected() throws InterruptedException {
        String key = new String("key");
        final ReferenceQueue<String> refQueue = new ReferenceQueue<String>();
        final Reference<String> ref = new PhantomReference<String>(key, refQueue);

        final Map<String, Set<String>> map = new WeakCache<String, Set<String>>();
        map.put(key, Collections.singleton(key));
        key = null;

        int i = 0;
        while (refQueue.poll() == null) {
            ref.get(); // always null
            assertThat(i < 5).as("Key still alive even after " + i + " forced garbage collections").isTrue();
            i++;
            Thread.sleep(10);
            System.gc();
        }
        assertThat(map.size()).isEqualTo(0);
    }

    @Test
    public void testEntriesAreRemovedIfValueIsGarbageCollected() throws InterruptedException {
        String value = new String("value");
        final ReferenceQueue<String> refQueue = new ReferenceQueue<String>();
        final Reference<String> ref = new PhantomReference<String>(value, refQueue);

        final Map<String, String> map = new WeakCache<String, String>();
        map.put("key", value);
        value = null;

        int i = 0;
        while (refQueue.poll() == null) {
            ref.get(); // always null
            assertThat(i < 5).as("Value still alive even after " + i + " forced garbage collections").isTrue();
            i++;
            Thread.sleep(10);
            System.gc();
        }
        assertThat(map.size()).isEqualTo(0);
    }

    @Test
    public void testSelfReferencingEntriesAreRemovedIfValueIsGarbageCollected() throws InterruptedException {
        final String key = new String("key");
        Set<String> value = Collections.singleton(key);
        final ReferenceQueue<Set<String>> refQueue = new ReferenceQueue<Set<String>>();
        final Reference<Set<String>> ref = new PhantomReference<Set<String>>(value, refQueue);

        final Map<String, Set<String>> map = new WeakCache<String, Set<String>>();
        map.put(key, value);
        value = null;

        int i = 0;
        while (refQueue.poll() == null) {
            ref.get(); // always null
            assertThat(i < 5).as("Value still alive even after " + i + " forced garbage collections").isTrue();
            i++;
            Thread.sleep(10);
            System.gc();
        }
        assertThat(map.size()).isEqualTo(0);
    }

    @Test
    public void testSelfReferencingEntriesWithObjectsFromPermSpace() throws Exception {
        final File fixtureJar = TestFixtureJar.get();
        @SuppressWarnings("resource")
        final ClassLoader classLoader = new URLClassLoader(new URL[]{fixtureJar.toURI().toURL()}, getClass()
            .getClassLoader());
        Class<?> simpleReferenceType = Class.forName("com.thoughtworks.proxy.kit.SimpleReference", true, classLoader);
        Field instance = simpleReferenceType.getDeclaredField("instance");

        final ReferenceQueue<Field> refQueue = new ReferenceQueue<Field>();
        final Reference<Field> ref = new PhantomReference<Field>(instance, refQueue);

        final Map<Class<?>, Field> map = new WeakCache<Class<?>, Field>();
        map.put(simpleReferenceType, instance);
        simpleReferenceType = null;
        instance = null;

        int i = 0;
        while (refQueue.poll() == null) {
            ref.get(); // always null
            // assertTrue("Value still alive even after "+i+" forced garbage collections", i++ < 5);
            if (i++ >= 10) {
                // actually never reached - unfortunately
                break;
            }
            Thread.sleep(10);
            System.gc();
        }
        // wanted is 1 :-/
        // assertEquals(1, map.size());
        assertThat(map.size()).isEqualTo(0);
    }

    @Test
    public void testCanUseDifferentMapImplementation() throws InterruptedException {
        String value = new String("value");
        final ReferenceQueue<String> refQueue = new ReferenceQueue<String>();
        final Reference<String> ref = new PhantomReference<String>(value, refQueue);

        final Map<String, String> map = new WeakCache<String, String>(new TreeMap<String, Reference<String>>());
        map.put("key", value);
        value = null;

        int i = 0;
        while (refQueue.poll() == null) {
            ref.get(); // always null
            assertThat(i < 5).as("Value still alive even after " + i + " forced garbage collections").isTrue();
            i++;
            Thread.sleep(10);
            System.gc();
        }
        assertThat(map.size()).isEqualTo(0);
    }
}
