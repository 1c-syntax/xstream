/*
 * Copyright (C) 2005, 2006 Joe Walnes.
 * Copyright (C) 2006, 2007 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 06. February 2005 by Joe Walnes
 */
package com.thoughtworks.xstream.core.util;

import java.util.Iterator;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;


public class PrioritizedListTest {

    private void assertNextEquals(final Object expected, final Iterator<String> iterator) {
        assertThat(iterator.hasNext()).as("Expected to pull of another item from iterator : " + expected).isTrue();
        assertThat(iterator.next()).isEqualTo(expected);
    }

    private void assertNoMore(final Iterator<?> iterator) {
        assertThat(iterator.hasNext()).as("Should be no more items in iterator").isFalse();
    }

    @Test
    public void testIteratesOverElementsInReverseOrderTheyWereAdded() {
        final PrioritizedList<String> list = new PrioritizedList<String>();
        list.add("one", 0);
        list.add("two", 0);
        list.add("three", 0);

        final Iterator<String> iterator = list.iterator();
        assertNextEquals("three", iterator);
        assertNextEquals("two", iterator);
        assertNextEquals("one", iterator);
        assertNoMore(iterator);
    }

    @Test
    public void testHandlesMultipleIsolatedIterators() {
        final PrioritizedList<String> list = new PrioritizedList<String>();
        list.add("one", 0);
        list.add("two", 0);

        final Iterator<String> iteratorOne = list.iterator();
        assertNextEquals("two", iteratorOne);

        final Iterator<String> iteratorTwo = list.iterator();
        assertNextEquals("one", iteratorOne);

        assertNextEquals("two", iteratorTwo);
        assertNextEquals("one", iteratorTwo);

        assertNoMore(iteratorTwo);
        assertNoMore(iteratorOne);
    }

    @Test
    public void testIteratesOverHighestPriorityItemsFirst() {
        final PrioritizedList<String> list = new PrioritizedList<String>();
        list.add("medium one", 0);
        list.add("high one", 1);
        list.add("low one", -1);
        list.add("very high", 4);
        list.add("low two", -1);
        list.add("medium two", 0);
        list.add("VERY VERY high", 100);
        list.add("high two", 1);
        list.add("very low", -4);
        list.add("VERY VERY low", -100);

        final Iterator<String> iterator = list.iterator();
        assertNextEquals("VERY VERY high", iterator);
        assertNextEquals("very high", iterator);
        assertNextEquals("high two", iterator);
        assertNextEquals("high one", iterator);
        assertNextEquals("medium two", iterator);
        assertNextEquals("medium one", iterator);
        assertNextEquals("low two", iterator);
        assertNextEquals("low one", iterator);
        assertNextEquals("very low", iterator);
        assertNextEquals("VERY VERY low", iterator);
        assertNoMore(iterator);
    }
}
