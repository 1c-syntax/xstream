/*
 * Copyright (C) 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2013, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 23. January 2005 by Joe Walnes
 */
package com.thoughtworks.xstream.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.core.ClassLoaderReference;
import com.thoughtworks.xstream.core.util.CompositeClassLoader;

import static org.assertj.core.api.Assertions.assertThat;


public class DefaultClassMapperTest {
    private Mapper mapper;

    @BeforeEach
    protected void setUp() throws Exception {
        mapper = new ArrayMapper(new DefaultMapper(new ClassLoaderReference(new CompositeClassLoader())));
    }

    @Test
    public void testAppendsArraySuffixOnArrays() {
        final Class<?> arrayCls = new String[0].getClass();
        assertThat(mapper.serializedClass(arrayCls)).isEqualTo("java.lang.String-array");
    }

    @Test
    public void testAppendsMultipleArraySuffixesOnMultidimensionalArrays() {
        final Class<?> arrayCls = new String[0][0][0].getClass();
        assertThat(mapper.serializedClass(arrayCls)).isEqualTo("java.lang.String-array-array-array");
    }

    @Test
    public void testCreatesInstancesOfArrays() {
        final Class<?> arrayType = mapper.realClass("java.lang.String-array");
        assertThat(arrayType.isArray()).isTrue();
        assertThat(arrayType.getComponentType()).isEqualTo(String.class);
    }

    @Test
    public void testSupportsAllPrimitiveArrayTypes() {
        assertThat(mapper.realClass("int-array").getComponentType()).isEqualTo(int.class);
        assertThat(mapper.realClass("short-array").getComponentType()).isEqualTo(short.class);
        assertThat(mapper.realClass("long-array").getComponentType()).isEqualTo(long.class);
        assertThat(mapper.realClass("char-array").getComponentType()).isEqualTo(char.class);
        assertThat(mapper.realClass("boolean-array").getComponentType()).isEqualTo(boolean.class);
        assertThat(mapper.realClass("float-array").getComponentType()).isEqualTo(float.class);
        assertThat(mapper.realClass("double-array").getComponentType()).isEqualTo(double.class);
        assertThat(mapper.realClass("byte-array").getComponentType()).isEqualTo(byte.class);
    }

    @Test
    public void testCreatesInstancesOfMultidimensionalArrays() {
        final Class<?> arrayType = mapper.realClass("java.lang.String-array-array-array");
        assertThat(arrayType.isArray()).isTrue();
        assertThat(arrayType.getComponentType().isArray()).isTrue();
        assertThat(arrayType.getComponentType().getComponentType().isArray()).isTrue();

        assertThat(arrayType.getComponentType().getComponentType().getComponentType().isArray()).isFalse();
        assertThat(arrayType.getComponentType().getComponentType().getComponentType()).isEqualTo(String.class);

        final Class<?> primitiveArrayType = mapper.realClass("int-array-array-array");
        assertThat(primitiveArrayType.isArray()).isTrue();
        assertThat(primitiveArrayType.getComponentType().isArray()).isTrue();
        assertThat(primitiveArrayType.getComponentType().getComponentType().isArray()).isTrue();

        assertThat(primitiveArrayType.getComponentType().getComponentType().getComponentType().isArray()).isFalse();
        assertThat(primitiveArrayType.getComponentType().getComponentType().getComponentType()).isEqualTo(int.class);
    }
}
