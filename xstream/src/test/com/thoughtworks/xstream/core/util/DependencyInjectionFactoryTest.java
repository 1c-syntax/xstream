/*
 * Copyright (C) 2007, 2009, 2010, 2011, 2012, 2014, 2016 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 30. March 2007 by Joerg Schaible
 */
package com.thoughtworks.xstream.core.util;

import java.util.BitSet;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.converters.ErrorWriter;
import com.thoughtworks.xstream.converters.reflection.ObjectAccessException;

import static org.assertj.core.api.Assertions.assertThat;


public class DependencyInjectionFactoryTest {
    @Test
    public void testDependencyInjectionWithMatchingParameterSequence() {
        final BitSet used = new BitSet();
        final Exception exception = DependencyInjectionFactory.newInstance(used, ObjectAccessException.class,
            "The message", this, new RuntimeException("JUnit"));
        assertThat(exception instanceof ObjectAccessException).isTrue();
        assertThat(((ErrorWriter)exception).get("message")).isEqualTo("The message");
        assertThat(((ErrorWriter)exception).get("cause-message")).isEqualTo("JUnit");
        assertThat(used.get(0)).isTrue();
        assertThat(used.get(1)).isFalse();
        assertThat(used.get(2)).isTrue();
    }

    @Test
    public void testWillUseDefaultConstructor() {
        final BitSet used = new BitSet();
        final String string = DependencyInjectionFactory.newInstance(used, String.class, this);
        assertThat(string).isEqualTo("");
        assertThat(used.get(0)).isFalse();
    }

    @Test
    public void testWillMatchNullValue() {
        final BitSet used = new BitSet();
        final Exception exception = DependencyInjectionFactory.newInstance(used, ObjectAccessException.class,
            new TypedNull<String>(String.class), this, new RuntimeException("JUnit"));
        assertThat(exception instanceof ObjectAccessException).isTrue();
        assertThat(((ErrorWriter)exception).get("message")).isNull();
        assertThat(((ErrorWriter)exception).get("cause-message")).isEqualTo("JUnit");
        assertThat(used.get(0)).isTrue();
        assertThat(used.get(1)).isFalse();
        assertThat(used.get(2)).isTrue();
    }

    @Test
    public void testWillMatchPrimitives() {
        final BitSet used = new BitSet();
        final String string = DependencyInjectionFactory.newInstance(used, String.class, "JUnit".getBytes(), 1, this,
            4);
        assertThat(string).isEqualTo("Unit");
        assertThat(used.get(0)).isTrue();
        assertThat(used.get(1)).isTrue();
        assertThat(used.get(2)).isFalse();
        assertThat(used.get(3)).isTrue();
    }

    @Test
    public void testWillUseArbitraryOrder() {
        final BitSet used = new BitSet();
        final Exception exception = DependencyInjectionFactory.newInstance(used, ObjectAccessException.class,
            new RuntimeException("JUnit"), this, "The message");
        assertThat(exception instanceof ObjectAccessException).isTrue();
        assertThat(((ErrorWriter)exception).get("message")).isEqualTo("The message");
        assertThat(((ErrorWriter)exception).get("cause-message")).isEqualTo("JUnit");
        assertThat(used.get(0)).isTrue();
        assertThat(used.get(1)).isFalse();
        assertThat(used.get(2)).isTrue();
    }

    @Test
    public void testWillMatchMostSpecificDependency() {
        final BitSet used = new BitSet();
        final Exception exception = DependencyInjectionFactory.newInstance(used, ObjectAccessException.class,
            new RuntimeException("JUnit"), new IllegalArgumentException("foo"), this, "The message");
        assertThat(exception instanceof ObjectAccessException).isTrue();
        assertThat(((ErrorWriter)exception).get("message")).isEqualTo("The message");
        assertThat(((ErrorWriter)exception).get("cause-message")).isEqualTo("foo");
        assertThat(used.get(0)).isFalse();
        assertThat(used.get(1)).isTrue();
        assertThat(used.get(2)).isFalse();
        assertThat(used.get(3)).isTrue();
    }

    @Test
    public void testWillMatchFirstMatchingDependency() {
        final BitSet used = new BitSet();
        final Exception exception = DependencyInjectionFactory.newInstance(used, ObjectAccessException.class,
            new RuntimeException("JUnit"), "The message", "bar", new IllegalArgumentException("foo"), this);
        assertThat(exception instanceof ObjectAccessException).isTrue();
        assertThat(((ErrorWriter)exception).get("message")).isEqualTo("The message");
        assertThat(((ErrorWriter)exception).get("cause-message")).isEqualTo("foo");
        assertThat(used.get(0)).isFalse();
        assertThat(used.get(1)).isTrue();
        assertThat(used.get(2)).isFalse();
        assertThat(used.get(3)).isTrue();
        assertThat(used.get(4)).isFalse();
    }

    static class Thing {
        // The dependency type was the JUnit 3 TestCase base class while this test
        // extended it; it is the test class itself now, keeping the constructor
        // matching semantics.
        final DependencyInjectionFactoryTest testCase;
        final int first;
        final int second;

        public Thing() {
            this(1, 2, null);
        }

        public Thing(final Number num) {
            this(num.intValue(), 8 * num.intValue(), null);
        }

        public Thing(final String str, final DependencyInjectionFactoryTest testCase) {
            this(str.length(), 4 * str.length(), testCase);
        }

        public Thing(final Number num, final DependencyInjectionFactoryTest testCase) {
            this(num.intValue(), 4 * num.intValue(), testCase);
        }

        public Thing(final int first, final int second, final DependencyInjectionFactoryTest testCase) {
            this.first = first;
            this.second = second;
            this.testCase = testCase;
        }

        DependencyInjectionFactoryTest getTestCase() {
            return testCase;
        }

        int getFirst() {
            return first;
        }

        int getSecond() {
            return second;
        }
    }

    @Test
    public void testWillMatchArbitraryOrderForOneAvailableConstructorOnly() {
        final BitSet used = new BitSet();
        final Thing thing = DependencyInjectionFactory.newInstance(used, Thing.class, this, 1, 2);
        assertThat(thing.getTestCase()).isSameAs(this);
        assertThat(thing.getFirst()).isEqualTo(1);
        assertThat(thing.getSecond()).isEqualTo(2);
        assertThat(used.get(0)).isTrue();
        assertThat(used.get(1)).isTrue();
        assertThat(used.get(2)).isTrue();
    }

    @Test
    public void testWillSelectMatchingConstructor() {
        BitSet used = new BitSet();
        Thing thing = DependencyInjectionFactory.newInstance(used, Thing.class, this, 1);
        assertThat(thing.getTestCase()).isSameAs(this);
        assertThat(thing.getFirst()).isEqualTo(1);
        assertThat(thing.getSecond()).isEqualTo(4);
        assertThat(used.get(0)).isTrue();
        assertThat(used.get(1)).isTrue();

        used = new BitSet();
        thing = DependencyInjectionFactory.newInstance(used, Thing.class, this, "a");
        assertThat(thing.getTestCase()).isSameAs(this);
        assertThat(thing.getFirst()).isEqualTo(1);
        assertThat(thing.getSecond()).isEqualTo(4);
        assertThat(used.get(0)).isTrue();
        assertThat(used.get(1)).isTrue();
    }

    @Test
    public void testWillSelectMatchingConstructorForFirstMatchingArguments() {
        BitSet used = new BitSet();
        Thing thing = DependencyInjectionFactory.newInstance(used, Thing.class, this, 1, "foo");
        assertThat(thing.getTestCase()).isSameAs(this);
        assertThat(thing.getFirst()).isEqualTo(1);
        assertThat(thing.getSecond()).isEqualTo(4);
        assertThat(used.get(0)).isTrue();
        assertThat(used.get(1)).isTrue();
        assertThat(used.get(2)).isFalse();

        used = new BitSet();
        thing = DependencyInjectionFactory.newInstance(used, Thing.class, this, "foo", 1);
        assertThat(thing.getTestCase()).isSameAs(this);
        assertThat(thing.getFirst()).isEqualTo(3);
        assertThat(thing.getSecond()).isEqualTo(12);
        assertThat(used.get(0)).isTrue();
        assertThat(used.get(1)).isTrue();
        assertThat(used.get(2)).isFalse();
    }
}
