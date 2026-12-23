/*
 * Copyright (C) 2007, 2016, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 10. April 2007 by Guilherme Silveira
 */
package com.thoughtworks.xstream.converters.reflection;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.converters.ConversionException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


public class SortableFieldKeySorterTest {

    @Test
    public void testDoesNotAffectUnregisteredTypes() {
        final SortableFieldKeySorter sorter = new SortableFieldKeySorter();
        sorter.registerFieldOrder(Mother.class, new String[]{"field2", "field1"});
        sorter.registerFieldOrder(Child.class, new String[]{"field2", "field1"});
        final Map<FieldKey, Field> originalMap = buildMap(Base.class);
        final Map<FieldKey, Field> map = sorter.sort(Base.class, originalMap);
        assertThat(map).isEqualTo(originalMap);
    }

    @Test
    public void testIgnoresUnknownFields() {
        final SortableFieldKeySorter sorter = new SortableFieldKeySorter();
        final String[] fieldOrder = new String[]{"whatever", "field2", "field1", "field3"};
        sorter.registerFieldOrder(Child.class, fieldOrder);
        final Map<FieldKey, Field> originalMap = buildMap(Child.class);
        final Map<FieldKey, Field> map = sorter.sort(Child.class, originalMap);
        final Field[] fields = map.values().toArray(new Field[map.size()]);
        assertThat(fields.length).isEqualTo(fieldOrder.length - 1);
        for (int i = 1; i < fieldOrder.length; i++) {
            assertThat(fields[i - 1].getName()).isEqualTo(fieldOrder[i]);
        }
    }

    @Test
    public void testComplainsIfSomeFieldIsNotSpecified() {
        final SortableFieldKeySorter sorter = new SortableFieldKeySorter();
        sorter.registerFieldOrder(Base.class, new String[]{"field3"});
        try {
            sorter.sort(Base.class, buildMap(Base.class));
            fail();
        } catch (final ConversionException ex) {
            assertThat(ex.get("sort-type")).isEqualTo(Base.class.getName());
        }
    }

    @Test
    public void testSortsMapAccordingToDefinedFieldOrder() {
        final SortableFieldKeySorter sorter = new SortableFieldKeySorter();
        final String[] fieldOrder = new String[]{"field2", "field1", "field3"};
        sorter.registerFieldOrder(Child.class, fieldOrder);
        final Map<FieldKey, Field> originalMap = buildMap(Child.class);
        final Map<FieldKey, Field> map = sorter.sort(Child.class, originalMap);
        final Field[] fields = map.values().toArray(new Field[map.size()]);
        assertThat(fields.length).isEqualTo(fieldOrder.length);
        for (int i = 0; i < fieldOrder.length; i++) {
            assertThat(fields[i].getName()).isEqualTo(fieldOrder[i]);
        }
    }

    private Map<FieldKey, Field> buildMap(final Class<?> type) {
        final Map<FieldKey, Field> map = new LinkedHashMap<>();
        Class<?> cls = type;
        while (!cls.equals(Object.class)) {
            final Field[] fields = cls.getDeclaredFields();
            for (int i = 0; i < fields.length; i++) {
                final Field field = fields[i];
                if (field.isSynthetic() && field.getName().startsWith("$jacoco")) {
                    continue;
                }
                map.put(new FieldKey(field.getName(), cls, i), field);
            }
            cls = cls.getSuperclass();
        }
        return map;
    }

    static class Base extends Mother {
        String field3;
    }

    static class Child extends Base {}

    static class Mother {
        String field1, field2;
    }

}
