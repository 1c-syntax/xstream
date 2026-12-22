/*
 * Copyright (C) 2010, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created 18.11.2010 by Joerg Schaible.
 */
package com.thoughtworks.xstream.core.util;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.converters.reflection.ObjectAccessException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


public class CloneablesTest {
    @Test
    public void testCloneOfCloneable() {
        final TypedNull<String> stringNull = new CloneableTypedNull<String>(String.class);
        final TypedNull<String> stringNullClone = Cloneables.clone(stringNull);
        assertThat(stringNullClone.getType()).isSameAs(String.class);
    }

    @Test
    public void testCloneOfNotCloneable() {
        final TypedNull<String> stringNull = new TypedNull<String>(String.class);
        assertThat(Cloneables.clone(stringNull)).isNull();
    }

    @Test
    public void testCloneOfUncloneable() {
        final TypedNull<String> stringNull = new UncloneableTypedNull<String>(String.class);
        try {
            Cloneables.clone(stringNull);
            fail("Thrown " + ObjectAccessException.class.getName() + " expected");
        } catch (final ObjectAccessException e) {
            assertThat(e.getCause() instanceof NoSuchMethodException).isTrue();
        }
    }

    @Test
    public void testPossibleCloneOfCloneable() {
        final TypedNull<String> stringNull = new CloneableTypedNull<String>(String.class);
        final TypedNull<String> stringNullClone = Cloneables.cloneIfPossible(stringNull);
        assertThat(stringNullClone.getType()).isSameAs(String.class);
    }

    @Test
    public void testCloneOfStringArray() {
        assertThat(Arrays.asList(Cloneables.clone(new String[]{"string"})))
            .isEqualTo(Arrays.asList(new String[]{"string"}));
    }

    @Test
    public void testCloneOfPrimitiveArray() {
        final int[] clone = Cloneables.clone(new int[]{1});
        assertThat(clone.length).isEqualTo(1);
        assertThat(clone[0]).isEqualTo(1);
    }

    @Test
    public void testPossibleCloneOfNotCloneable() {
        final TypedNull<String> stringNull = new TypedNull<String>(String.class);
        assertThat(Cloneables.cloneIfPossible(stringNull)).isSameAs(stringNull);
    }

    static final class CloneableTypedNull<T> extends TypedNull<T> implements Cloneable {
        CloneableTypedNull(final Class<T> type) {
            super(type);
        }

        @Override
        public Object clone() throws CloneNotSupportedException {
            return super.clone();
        }
    }

    static final class UncloneableTypedNull<T> extends TypedNull<T> implements Cloneable {
        UncloneableTypedNull(final Class<T> type) {
            super(type);
        }
    }
}
