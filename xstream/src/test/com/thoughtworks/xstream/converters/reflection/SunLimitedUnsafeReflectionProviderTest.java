/*
 * Copyright (C) 2004 Joe Walnes.
 * Copyright (C) 2006, 2007, 2013, 2014, 2018 XStream Committers.
 * All rights reserved.
 *
 * Created on 08. January 2014 by Joerg Schaible, factored out from SunUnsafeReflectionProviderTest
 */
package com.thoughtworks.xstream.converters.reflection;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.data.Offset.offset;

public class SunLimitedUnsafeReflectionProviderTest extends AbstractReflectionProviderTest {

    // inherits tests from superclass

    @Override
    public ReflectionProvider createReflectionProvider() {
        return new SunLimitedUnsafeReflectionProvider();
    }

    protected static class WithFinalFields {
        final String finalField;
        final int finalInt;
        final long finalLong;
        final short finalShort;
        final char finalChar;
        final byte finalByte;
        final float finalFloat;
        final double finalDouble;
        final boolean finalBoolean;

        private WithFinalFields() {
            finalField = null;
            finalChar = '\0';
            finalInt = 0;
            finalLong = 0;
            finalShort = 0;
            finalByte = 0;
            finalFloat = 0.0f;
            finalDouble = 0.0;
            finalBoolean = false;
        }

    }

    @Test
    public void testCanWriteFinalFields() {
        final WithFinalFields thingy = new WithFinalFields();
        reflectionProvider.writeField(thingy, "finalField", "zero", WithFinalFields.class);
        assertThat(thingy.finalField).isEqualTo("zero");

        reflectionProvider.writeField(thingy, "finalInt", Integer.valueOf(1), WithFinalFields.class);
        assertThat(thingy.finalInt).isEqualTo(1);

        reflectionProvider.writeField(thingy, "finalLong", Long.valueOf(2), WithFinalFields.class);
        assertThat(thingy.finalLong).isEqualTo(2);

        reflectionProvider.writeField(thingy, "finalShort", Short.valueOf((short)3), WithFinalFields.class);
        assertThat(thingy.finalShort).isEqualTo((short) 3);

        reflectionProvider.writeField(thingy, "finalChar", Character.valueOf('4'), WithFinalFields.class);
        assertThat(thingy.finalChar).isEqualTo('4');

        reflectionProvider.writeField(thingy, "finalByte", Byte.valueOf((byte)5), WithFinalFields.class);
        assertThat(thingy.finalByte).isEqualTo((byte) 5);

        reflectionProvider.writeField(thingy, "finalFloat", Float.valueOf((float)0.6), WithFinalFields.class);
        assertThat(thingy.finalFloat).isCloseTo(0.6f, offset(0.0f));

        reflectionProvider.writeField(thingy, "finalDouble", Double.valueOf(0.7), WithFinalFields.class);
        assertThat(thingy.finalDouble).isCloseTo(0.7, offset(0.0));

        reflectionProvider.writeField(thingy, "finalBoolean", Boolean.valueOf(true), WithFinalFields.class);
        assertThat(thingy.finalBoolean).isEqualTo(true);

        reflectionProvider.writeField(thingy, "finalBoolean", Boolean.valueOf(false), null);
        assertThat(thingy.finalBoolean).isEqualTo(false);
    }

    protected static class Unistantiatable {
        {
            if (true) {
                throw new IllegalStateException("<init>");
            }
        }

        public Unistantiatable() {
            throw new IllegalStateException("ctor");
        }

        public Unistantiatable(final String s) {
            throw new IllegalStateException("ctor(String)");
        }
    }

    @Test
    public void testCanInstantiateWithoutInitializer() {
        assertCanCreate(Unistantiatable.class);
    }
}
