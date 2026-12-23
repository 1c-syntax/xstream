/*
 * Copyright (C) 2020 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 12. Mar 2020 by Zezeng Wang
 */

package com.thoughtworks.xstream.converters.basic;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;


/**
 * Tests {@link StringConverter}.
 */
public class StringConverterTest {

    /**
     * Tests use of own map implementation for cache.
     */
    @Test
    public void testOwnMapImplementationForCache() {
        // Using the parameter map constructor
        final Map<String, String> map = new ConcurrentHashMap<>();
        final StringConverter converter = new StringConverter(map);
        assertThat(converter.fromString(new String("JUnit"))).isSameAs(converter.fromString("JUnit")); // cached value
        assertThat(map.size()).isEqualTo(1);
    }

    /**
     * Tests cache limitation for string length.
     */
    @Test
    public void testCacheLimitationBasedOnStringLength() {
        // Using the int constructor
        final StringConverter converter = new StringConverter(4);
        assertThat(converter.fromString(new String("Test"))).isSameAs(converter.fromString("Test")); // cached value
        assertThat(converter.fromString(new String("JUnit"))).isNotSameAs(converter.fromString("JUnit")); // non-cached value
    }

    /**
     * Tests no cache.
     */
    @Test
    public void testNoCache() {
        final StringConverter converter = new StringConverter(null);
        assertThat(converter.fromString(new String("JUnit"))).isNotSameAs(converter.fromString("JUnit")); // non-cached value
    }

    /**
     * Tests own map implementation and string length limit for cache.
     */
    @Test
    public void testOwnMapImplementationAndStringLegnthLimitForCache() {
        // Using the map and int constructor
        final Map<String, String> map = new ConcurrentHashMap<>();
        final StringConverter converter = new StringConverter(map, 4);
        assertThat(converter.fromString(new String("Test"))).isSameAs(converter.fromString("Test")); // cached value
        assertThat(converter.fromString(new String("JUnit"))).isNotSameAs(converter.fromString("JUnit")); // non-cached value
        assertThat(map.size()).isEqualTo(1);
    }
}
