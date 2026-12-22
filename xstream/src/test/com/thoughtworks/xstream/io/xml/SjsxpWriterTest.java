/*
 * Copyright (C) 2007, 2008, 2009, 2011, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 30. September 2011 by Joerg Schaible, renamed from SjsxpStaxWriterTest
 */
package com.thoughtworks.xstream.io.xml;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;

import static org.assertj.core.api.Assertions.assertThat;


public final class SjsxpWriterTest extends AbstractStaxWriterTest {
    final static String className = "com.sun.xml.internal.stream.XMLOutputFactoryImpl";

    private static final boolean AVAILABLE = isAvailable();

    @BeforeAll
    static void assumeAvailable() {
        Assumptions.assumeTrue(AVAILABLE, "optional dependency not available");
    }

    private static boolean isAvailable() {
        // Only try to run this test case if the Sjsxp XMLOutputFactoryImpl is available
        try {
            Class.forName(className);
            return true;
        } catch (final ClassNotFoundException e) {
            return false;
        }
    }

    @Override
    protected void assertXmlProducedIs(String expected) {
        if (!staxDriver.isRepairingNamespace()) {
            expected = expected.replaceAll(" xmlns=\"\"", "");
        }
        expected = expected.replaceAll("<(\\w+)([^>]*)/>", "<$1$2></$1>");
        expected = expected.replace("&#xd;", "\r");
        // attributes are not properly escaped
        expected = expected.replace("&#xa;", "\n");
        expected = expected.replace("&#x9;", "\t");
        expected = getXMLHeader() + expected;
        assertThat(buffer.toString()).isEqualTo(expected);
    }

    @Override
    protected String getXMLHeader() {
        return "<?xml version=\"1.0\" ?>";
    }

    @Override
    protected StaxDriver getStaxDriver() {
        return new SjsxpDriver();
    }
}
