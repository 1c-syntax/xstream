/*
 * Copyright (C) 2014, 2018, 2022 XStream Committers.
 * All rights reserved.
 *
 * Created on 09. January 2014 by Joerg Schaible
 */
package com.thoughtworks.xstream.mapper;

import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.core.JVM;
import com.thoughtworks.xstream.core.util.QuickWriter;
import com.thoughtworks.xstream.security.AnyTypePermission;
import com.thoughtworks.xstream.security.ArrayTypePermission;
import com.thoughtworks.xstream.security.ExplicitTypePermission;
import com.thoughtworks.xstream.security.ForbiddenClassException;
import com.thoughtworks.xstream.security.NoTypePermission;
import com.thoughtworks.xstream.security.NullPermission;
import com.thoughtworks.xstream.security.PrimitiveTypePermission;
import com.thoughtworks.xstream.security.RegExpTypePermission;
import com.thoughtworks.xstream.security.TypePermission;
import com.thoughtworks.xstream.security.WildcardTypePermission;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


/**
 * Tests the {@link SecurityMapper} and the {@link TypePermission} implementations.
 *
 * @author J&ouml;rg Schaible
 */
public class SecurityMapperTest {

    private SecurityMapper mapper;
    private Map<String, Class<?>> classMap;

    @BeforeEach
    protected void setUp() throws Exception {

        classMap = new HashMap<String, Class<?>>();
        mapper = new SecurityMapper(new MapperWrapper(null) {
            @Override
            public Class<?> realClass(final String elementName) {
                return classMap.get(elementName);
            }
        });
    }

    private void register(final Class<?>... types) {
        for (final Class<?> type : types) {
            classMap.put(type.getName(), type);
        }
    }

    @Test
    public void testAnyType() {
        register(String.class, URL.class, List.class);
        mapper.addPermission(NoTypePermission.NONE);
        mapper.addPermission(AnyTypePermission.ANY);
        assertThat(mapper.realClass(String.class.getName())).isSameAs(String.class);
        assertThat(mapper.realClass(List.class.getName())).isSameAs(List.class);
        assertThat(mapper.realClass(null)).isNull();
    }

    @Test
    public void testNoType() {
        register(String.class, URL.class, List.class);
        mapper.addPermission(NoTypePermission.NONE);
        try {
            mapper.realClass(String.class.getName());
            fail("Thrown " + ForbiddenClassException.class.getName() + " expected");
        } catch (final ForbiddenClassException e) {
            assertThat(e.getMessage()).isEqualTo(String.class.getName());
        }
        try {
            mapper.realClass(null);
            fail("Thrown " + ForbiddenClassException.class.getName() + " expected");
        } catch (final ForbiddenClassException e) {
            assertThat(e.getMessage()).isEqualTo("null");
        }
    }

    @Test
    public void testNullType() {
        register(String.class, Mapper.Null.class);
        mapper.addPermission(NullPermission.NULL);
        assertThat(mapper.realClass(Mapper.Null.class.getName())).isSameAs(Mapper.Null.class);
        assertThat(mapper.realClass(null)).isNull();
        try {
            mapper.realClass(String.class.getName());
            fail("Thrown " + ForbiddenClassException.class.getName() + " expected");
        } catch (final ForbiddenClassException e) {
            assertThat(e.getMessage()).isEqualTo(String.class.getName());
        }
    }

    @Test
    public void testPrimitiveTypes() {
        register(String.class, int.class, Integer.class, char[].class, Character[].class);
        mapper.addPermission(PrimitiveTypePermission.PRIMITIVES);
        assertThat(mapper.realClass(int.class.getName())).isSameAs(int.class);
        assertThat(mapper.realClass(Integer.class.getName())).isSameAs(Integer.class);
        try {
            mapper.realClass(String.class.getName());
            fail("Thrown " + ForbiddenClassException.class.getName() + " expected");
        } catch (final ForbiddenClassException e) {
            assertThat(e.getMessage()).isEqualTo(String.class.getName());
        }
        try {
            mapper.realClass(null);
            fail("Thrown " + ForbiddenClassException.class.getName() + " expected");
        } catch (final ForbiddenClassException e) {
            assertThat(e.getMessage()).isEqualTo("null");
        }
        try {
            mapper.realClass(char[].class.getName());
            fail("Thrown " + ForbiddenClassException.class.getName() + " expected");
        } catch (final ForbiddenClassException e) {
            assertThat(e.getMessage()).isEqualTo(char[].class.getName());
        }
    }

    @Test
    public void testArrayTypes() {
        register(String.class, int.class, Integer.class, char[].class, Character[].class);
        mapper.addPermission(ArrayTypePermission.ARRAYS);
        assertThat(mapper.realClass(char[].class.getName())).isSameAs(char[].class);
        assertThat(mapper.realClass(Character[].class.getName())).isSameAs(Character[].class);
        try {
            mapper.realClass(String.class.getName());
            fail("Thrown " + ForbiddenClassException.class.getName() + " expected");
        } catch (final ForbiddenClassException e) {
            assertThat(e.getMessage()).isEqualTo(String.class.getName());
        }
        try {
            mapper.realClass(null);
            fail("Thrown " + ForbiddenClassException.class.getName() + " expected");
        } catch (final ForbiddenClassException e) {
            assertThat(e.getMessage()).isEqualTo("null");
        }
        try {
            mapper.realClass(int.class.getName());
            fail("Thrown " + ForbiddenClassException.class.getName() + " expected");
        } catch (final ForbiddenClassException e) {
            assertThat(e.getMessage()).isEqualTo(int.class.getName());
        }
    }

    @Test
    public void testExplicitTypes() {
        register(String.class, List.class);
        mapper.addPermission(new ExplicitTypePermission(String.class.getName(), List.class.getName()));
        assertThat(mapper.realClass(String.class.getName())).isSameAs(String.class);
        assertThat(mapper.realClass(List.class.getName())).isSameAs(List.class);
        try {
            mapper.realClass(null);
            fail("Thrown " + ForbiddenClassException.class.getName() + " expected");
        } catch (final ForbiddenClassException e) {
            assertThat(e.getMessage()).isEqualTo("null");
        }
    }

    @Test
    public void testNamesWithRegExps() {
        class Foo$_0 {}
        final Class<?> anonymous = new Object() {}.getClass();
        register(String.class, JVM.class, QuickWriter.class, Foo$_0.class, anonymous, DefaultClassMapperTest.class);
        mapper.addPermission(new RegExpTypePermission(".*Test", ".*\\.core\\..*", ".*SecurityMapperTest\\$.+"));
        assertThat(mapper.realClass(DefaultClassMapperTest.class.getName())).isSameAs(DefaultClassMapperTest.class);
        assertThat(mapper.realClass(JVM.class.getName())).isSameAs(JVM.class);
        assertThat(mapper.realClass(QuickWriter.class.getName())).isSameAs(QuickWriter.class);
        assertThat(mapper.realClass(Foo$_0.class.getName())).isSameAs(Foo$_0.class);
        assertThat(mapper.realClass(anonymous.getName())).isSameAs(anonymous);
        try {
            mapper.realClass(String.class.getName());
            fail("Thrown " + ForbiddenClassException.class.getName() + " expected");
        } catch (final ForbiddenClassException e) {
            assertThat(e.getMessage()).isEqualTo(String.class.getName());
        }
    }

    @Test
    public void testNamesWithWildcardPatterns() {
        class Foo$_0 {}
        class Foo$_1 {}
        final Class<?> anonymous = new Object() {}.getClass();
        register(String.class, JVM.class, QuickWriter.class, Foo$_0.class, Foo$_1.class, anonymous);
        mapper.addPermission(new WildcardTypePermission(true, "**.*_0", "**.core.*", "**.SecurityMapperTest$?"));
        assertThat(mapper.realClass(JVM.class.getName())).isSameAs(JVM.class);
        assertThat(mapper.realClass(Foo$_0.class.getName())).isSameAs(Foo$_0.class);
        assertThat(mapper.realClass(anonymous.getName())).isSameAs(anonymous);
        try {
            mapper.realClass(String.class.getName());
            fail("Thrown " + ForbiddenClassException.class.getName() + " expected");
        } catch (final ForbiddenClassException e) {
            assertThat(e.getMessage()).isEqualTo(String.class.getName());
        }
        try {
            mapper.realClass(QuickWriter.class.getName());
            fail("Thrown " + ForbiddenClassException.class.getName() + " expected");
        } catch (final ForbiddenClassException e) {
            assertThat(e.getMessage()).isEqualTo(QuickWriter.class.getName());
        }
        try {
            mapper.realClass(Foo$_1.class.getName());
            fail("Thrown " + ForbiddenClassException.class.getName() + " expected");
        } catch (final ForbiddenClassException e) {
            assertThat(e.getMessage()).isEqualTo(Foo$_1.class.getName());
        }
    }
}
