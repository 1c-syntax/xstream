/*
 * Copyright (C) 2019, 2021 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 05. May 2019 by Joerg Schaible, renamed from StackTraceElementConverter9Test
 */
package com.thoughtworks.xstream.converters.extended;

import org.junit.jupiter.api.Test;

import com.thoughtworks.acceptance.AbstractAcceptanceTest;

import static org.assertj.core.api.Assertions.assertThat;


/**
 * @author J&ouml;rg Schaible
 */
public class StackTraceElementConverter09Test extends AbstractAcceptanceTest {

    private final StackTraceElementConverter.StackTraceElementFactory factory =
            new StackTraceElementConverter.StackTraceElementFactory();

    @Test
    public void testWithBuiltInClassLoaderAndInternalModule() {
        final StackTraceElement trace = factory.create(null, "deCologne", null, "com.blah.SomeClass", "someMethod", "SomeClass.java", 22);
        final String expectedXml = "<trace>deCologne/com.blah.SomeClass.someMethod(SomeClass.java:22)</trace>";
        final StackTraceElement unmarshalled = assertBothWays(trace, expectedXml);
        assertThat(unmarshalled.getClassLoaderName()).isNull();
        assertThat(unmarshalled.getModuleVersion()).isNull();
        assertThat(unmarshalled.getModuleName()).isEqualTo("deCologne");
    }

    @Test
    public void testWithBuiltInClassLoaderAndModule() {
        final StackTraceElement trace = factory.create(null, "deCologne", "47.11", "com.blah.SomeClass", "someMethod", "SomeClass.java", 22);
        final String expectedXml = "<trace>deCologne@47.11/com.blah.SomeClass.someMethod(SomeClass.java:22)</trace>";
        final StackTraceElement unmarshalled = assertBothWays(trace, expectedXml);
        assertThat(unmarshalled.getClassLoaderName()).isNull();
        assertThat(unmarshalled.getModuleVersion()).isEqualTo("47.11");
        assertThat(unmarshalled.getModuleName()).isEqualTo("deCologne");
    }

    @Test
    public void testWithClassLoaderAndModule() {
        final StackTraceElement trace = factory.create("Eau", "deCologne", "47.11", "com.blah.SomeClass", "someMethod", "SomeClass.java", 22);
        final String expectedXml = "<trace>Eau/deCologne@47.11/com.blah.SomeClass.someMethod(SomeClass.java:22)</trace>";
        final StackTraceElement unmarshalled = assertBothWays(trace, expectedXml);
        assertThat(unmarshalled.getClassLoaderName()).isEqualTo("Eau");
        assertThat(unmarshalled.getModuleVersion()).isEqualTo("47.11");
        assertThat(unmarshalled.getModuleName()).isEqualTo("deCologne");
    }

    @Test
    public void testWithClassLoaderAndUnnamedModule() {
        final StackTraceElement trace = factory.create("Eau", null, null, "com.blah.SomeClass", "someMethod", "SomeClass.java", 22);
        final String expectedXml = "<trace>Eau//com.blah.SomeClass.someMethod(SomeClass.java:22)</trace>";
        final StackTraceElement unmarshalled = assertBothWays(trace, expectedXml);
        assertThat(unmarshalled.getClassLoaderName()).isEqualTo("Eau");
        assertThat(unmarshalled.getModuleVersion()).isNull();
        assertThat(unmarshalled.getModuleName()).isNull();
    }
}
