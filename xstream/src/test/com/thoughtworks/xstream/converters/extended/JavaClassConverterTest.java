/*
 * Copyright (C) 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2014, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 16. February 2005 by Joe Walnes
 */
package com.thoughtworks.xstream.converters.extended;

import org.junit.jupiter.api.Test;

import com.thoughtworks.acceptance.AbstractAcceptanceTest;

import static org.assertj.core.api.Assertions.assertThat;


public class JavaClassConverterTest extends AbstractAcceptanceTest {

    @Test
    public void testHandlesPrimitivesAndWrappers() {
        assertBothWays(int.class, "<java-class>int</java-class>");
        assertBothWays(Integer.class, "<java-class>java.lang.Integer</java-class>");

        assertBothWays(boolean.class, "<java-class>boolean</java-class>");
        assertBothWays(Boolean.class, "<java-class>java.lang.Boolean</java-class>");

        assertBothWays(void.class, "<java-class>void</java-class>");
        assertBothWays(Void.class, "<java-class>java.lang.Void</java-class>");
    }

    public static class A {}

    @Test
    public void testHandlesArrays() {
        assertBothWays(A[].class,
            "<java-class>[Lcom.thoughtworks.xstream.converters.extended.JavaClassConverterTest$A;</java-class>");
        assertBothWays(int[].class, "<java-class>[I</java-class>");
    }

    @Test
    public void testHandlesMultidimensioanlArrays() {
        assertBothWays(A[][].class,
            "<java-class>[[Lcom.thoughtworks.xstream.converters.extended.JavaClassConverterTest$A;</java-class>");
        assertBothWays(A[][][][].class,
            "<java-class>[[[[Lcom.thoughtworks.xstream.converters.extended.JavaClassConverterTest$A;</java-class>");

        assertBothWays(int[][].class, "<java-class>[[I</java-class>");
        assertBothWays(int[][][][].class, "<java-class>[[[[I</java-class>");
    }

    public static class B {}

    @Test
    public void testResolvesUnloadedClassThatIsAnArray() {
        // subtleties in classloaders make this an awkward one
        final String input =
                "<java-class>[Lcom.thoughtworks.xstream.converters.extended.JavaClassConverterTest$B;</java-class>";
        final Class<?> result = xstream.<Class<?>>fromXML(input);
        assertThat(result.getName()).isEqualTo("[Lcom.thoughtworks.xstream.converters.extended.JavaClassConverterTest$B;");
        assertThat(result.isArray()).as("Should be an array").isTrue();
        assertThat(result
            .getComponentType()
            .getName()).isEqualTo("com.thoughtworks.xstream.converters.extended.JavaClassConverterTest$B");
    }

    @Test
    public void testHandlesJavaClassArray() {
        xstream.registerConverter(new JavaClassConverter(xstream.getMapper()) {});

        final Class<?>[] classes = new Class[]{ //
            Object.class, //
            Comparable.class, //
            null, //
            Throwable.class //
        };

        assertBothWays(classes, ""
            + "<java-class-array>\n"
            + "  <java-class>object</java-class>\n"
            + "  <java-class>java.lang.Comparable</java-class>\n"
            + "  <null/>\n"
            + "  <java-class>java.lang.Throwable</java-class>\n"
            + "</java-class-array>");
    }
}
