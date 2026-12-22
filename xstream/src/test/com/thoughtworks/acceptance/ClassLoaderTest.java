/*
 * Copyright (C) 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2013, 2014, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 07. March 2005 by Joe Walnes
 */
package com.thoughtworks.acceptance;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.mapper.CannotResolveClassException;
import com.thoughtworks.xstream.testutil.TestFixtureJar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


public class ClassLoaderTest extends AbstractAcceptanceTest {

    @Test
    public void testAllowsClassLoaderToBeOverriden() throws Exception {
        final String name = "com.thoughtworks.proxy.kit.SimpleReference";
        final String xml = "<com.thoughtworks.proxy.kit.SimpleReference/>";
        xstream.allowTypes(name);
        try {
            xstream.fromXML(xml);
            fail("Thrown " + CannotResolveClassException.class.getName() + " expected");
        } catch (final CannotResolveClassException e) {
            assertThat(e.getMessage()).isEqualTo(name);
        }

        final File fixtureJar = TestFixtureJar.get();
        @SuppressWarnings("resource")
        final ClassLoader classLoader = new URLClassLoader(new URL[]{fixtureJar.toURI().toURL()}, getClass()
            .getClassLoader());
        // will not work, since class has already been cached
        xstream.setClassLoader(classLoader);

        try {
            xstream.fromXML(xml);
            fail("Thrown " + CannotResolveClassException.class.getName() + " expected");
        } catch (final CannotResolveClassException e) {
            assertThat(e.getMessage()).isEqualTo(name);
        }

        xstream = createXStream();
        xstream.setClassLoader(classLoader);
        xstream.allowTypes(name);
        assertThat(xstream.fromXML(xml).getClass().getName()).isEqualTo(name);

        xstream = createXStream();
        xstream.allowTypes(name);
        try {
            xstream.fromXML(xml);
            fail("Thrown " + CannotResolveClassException.class.getName() + " expected");
        } catch (final CannotResolveClassException e) {
            assertThat(e.getMessage()).isEqualTo(name);
        }
    }
}
