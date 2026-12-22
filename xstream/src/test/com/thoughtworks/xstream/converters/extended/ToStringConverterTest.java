/*
 * Copyright (C) 2006 Joe Walnes.
 * Copyright (C) 2006, 2007, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 07. July 2006 by Joe Walnes
 */
package com.thoughtworks.xstream.converters.extended;

import java.util.Map;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.converters.ConversionException;
import com.thoughtworks.xstream.converters.SingleValueConverter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


/**
 * @author Paul Hammant
 */
public class ToStringConverterTest {

    @Test
    public void testClaimsCanConvertRightType() throws NoSuchMethodException {
        final SingleValueConverter converter = new ToStringConverter(Foo.class);
        assertThat(converter.canConvert(Foo.class)).isTrue();
    }

    @Test
    public void testClaimsCantConvertWrongType() throws NoSuchMethodException {
        final SingleValueConverter converter = new ToStringConverter(Foo.class);
        assertThat(converter.canConvert(Map.class)).isFalse();
    }

    @Test
    public void testClaimsCantConvertWrongType2() {
        try {
            new ToStringConverter(Map.class);
            fail("shoulda barfed");
        } catch (final NoSuchMethodException e) {
            // expected.
        }
    }

    @Test
    public void testCanConvertRightType() throws NoSuchMethodException {
        final SingleValueConverter converter = new ToStringConverter(Foo.class);
        assertThat(converter.fromString("hello") instanceof Foo).isTrue();
        assertThat(((Foo)converter.fromString("hello")).foo).isEqualTo("hello");
    }

    @Test
    public void testCanInnocentlyConvertWrongTypeToString() throws NoSuchMethodException {
        final SingleValueConverter converter = new ToStringConverter(Foo.class);
        assertThat(converter.toString("whoa")).isEqualTo("whoa");
    }

    @Test
    public void testCantConvertWrongType() throws NoSuchMethodException {
        final SingleValueConverter converter = new ToStringConverter(BadFoo1.class);
        try {
            converter.fromString("whoa");
            fail("shoulda barfed");
        } catch (final ConversionException e) {
            assertThat(e.getMessage().startsWith("Unable to target single String param constructor")).isTrue();
            assertThat(e.getCause() instanceof NullPointerException).isTrue();
        }
    }

    public static class Foo {
        final String foo;

        public Foo(final String foo) {
            this.foo = foo;
        }

        @Override
        public String toString() {
            return foo;
        }
    }

    public static class BadFoo1 {
        public BadFoo1(final String string) {
            throw new NullPointerException("abc");
        }
    }

}
