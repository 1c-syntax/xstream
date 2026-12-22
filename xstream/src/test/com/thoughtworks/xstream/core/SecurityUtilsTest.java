/*
 * Copyright (C) 2026 XStream committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 */

package com.thoughtworks.xstream.core;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.converters.Converter;
import com.thoughtworks.xstream.converters.UnmarshallingContext;
import com.thoughtworks.xstream.security.InputManipulationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Regression tests for CVE-2026-154294: collection updates faster than one second must accumulate into the
 * DoS budget as well (previously only whole seconds were counted, so a series of sub-second updates bypassed
 * the collectionUpdateLimit).
 */
public class SecurityUtilsTest {

    private static final class StubContext implements UnmarshallingContext {
        private final Map<Object, Object> data = new HashMap<Object, Object>();

        public Object get(final Object key) {
            return data.get(key);
        }

        public void put(final Object key, final Object value) {
            data.put(key, value);
        }

        public Iterator<Object> keys() {
            return data.keySet().iterator();
        }

        public Object convertAnother(final Object current, final Class<?> type) {
            throw new UnsupportedOperationException();
        }

        public Object convertAnother(final Object current, final Class<?> type, final Converter converter) {
            throw new UnsupportedOperationException();
        }

        public Object currentObject() {
            return null;
        }

        public Class<?> getRequiredType() {
            return null;
        }

        public void addCompletionCallback(final Runnable work, final int priority) {
        }
    }

    private StubContext newContextWithLimit(final int limitSeconds) {
        final StubContext context = new StubContext();
        context.put(XStream.COLLECTION_UPDATE_LIMIT, Integer.valueOf(limitSeconds));
        context.put(XStream.COLLECTION_UPDATE_MILLIS, Long.valueOf(0));
        return context;
    }

    /** A series of sub-second updates (~300 ms each) must accumulate the budget and be intercepted. */
    @Test
    public void testSubSecondCollectionUpdatesAccumulate() {
        final StubContext context = newContextWithLimit(1);
        try {
            for (int i = 0; i < 4; i++) {
                SecurityUtils.checkForCollectionDoSAttack(context, System.currentTimeMillis() - 300);
            }
            fail("InputManipulationException expected");
        } catch (final InputManipulationException e) {
            assertThat(e.getMessage().contains("exceeds 1 seconds")).as("Message must keep the seconds semantics")
                .isTrue();
        }
    }

    /** Within the limit no exception must be thrown (protection against over-triggering). */
    @Test
    public void testWithinLimitNotTriggered() {
        final StubContext context = newContextWithLimit(5);
        for (int i = 0; i < 4; i++) {
            SecurityUtils.checkForCollectionDoSAttack(context, System.currentTimeMillis() - 10);
        }
        // no exception expected — reaching the end of the loop is the green result
    }
}
