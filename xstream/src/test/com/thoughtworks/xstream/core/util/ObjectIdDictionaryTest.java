/*
 * Copyright (C) 2004 Joe Walnes.
 * Copyright (C) 2006, 2007, 2008, 2010, 2011, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 30. May 2004 by Joe Walnes
 */
package com.thoughtworks.xstream.core.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;


public class ObjectIdDictionaryTest {

    @Test
    public void testMapsIdsToObjectReferences() {
        final ObjectIdDictionary<String> dict = new ObjectIdDictionary<String>();
        final Object a = new Object();
        final Object b = new Object();
        final Object c = new Object();
        dict.associateId(a, "id a");
        dict.associateId(b, "id b");
        dict.associateId(c, "id c");
        assertThat(dict.lookupId(a)).isEqualTo("id a");
        assertThat(dict.lookupId(b)).isEqualTo("id b");
        assertThat(dict.lookupId(c)).isEqualTo("id c");
    }

    @Test
    public void testTreatsObjectsThatAreEqualButNotSameInstanceAsDifferentReference() {
        final ObjectIdDictionary<String> dict = new ObjectIdDictionary<String>();
        // Намеренно конструкторы: два РАЗНЫХ объекта Integer (разная identity),
        // valueOf вернул бы один и тот же кэшированный объект.
        final Integer a = new Integer(3);
        final Integer b = new Integer(3);
        dict.associateId(a, "id a");
        dict.associateId(b, "id b");
        assertThat(dict.lookupId(a)).isEqualTo("id a");
        assertThat(dict.lookupId(b)).isEqualTo("id b");
    }

    @Test
    public void testEntriesAreGarbageCollected() throws InterruptedException {
        final ObjectIdDictionary<String> dict = new ObjectIdDictionary<String>();

        int counter = 0;
        for (; counter < 1000; ++counter) {
            final String s = new String("JUnit " + counter); // enforce new object
            assertThat(dict.containsId(s)).as("Failed in (" + counter + ")").isFalse();
            dict.associateId(s, "X");
            if (counter % 50 == 49) {
                System.gc();
                Thread.sleep(10);
            }
        }
        final int size = dict.size();
        assertThat(dict.size() < 250).as("Dictionary did not shrink; " + counter + " distinct objects; " + size
            + " size").isTrue();
    }
}
