/*
 * Copyright (C) 2006 Joe Walnes.
 * Copyright (C) 2006, 2007, 2008, 2014, 2016, 2017, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 25. June 2006 by Guilherme Silveira
 */
package com.thoughtworks.acceptance;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.apache.commons.lang3.SystemUtils;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.thoughtworks.acceptance.objects.StandardObject;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.HierarchicalStreamDriver;
import com.thoughtworks.xstream.io.xml.Dom4JDriver;
import com.thoughtworks.xstream.io.xml.DomDriver;
import com.thoughtworks.xstream.io.xml.JDom2Driver;
import com.thoughtworks.xstream.io.xml.KXml2DomDriver;
import com.thoughtworks.xstream.io.xml.KXml2Driver;
import com.thoughtworks.xstream.io.xml.StandardStaxDriver;
import com.thoughtworks.xstream.io.xml.StaxDriver;
import com.thoughtworks.xstream.io.xml.WstxDriver;
import com.thoughtworks.xstream.io.xml.XomDriver;
import com.thoughtworks.xstream.io.xml.XppDomDriver;
import com.thoughtworks.xstream.io.xml.XppDriver;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;


/**
 * @author Sanjiv Jivan
 * @author Guilherme Silveira
 * @author J&ouml;rg Schaible
 */
public class EncodingTestSuite {

    public static class TestObject extends StandardObject {
        private static final long serialVersionUID = 200801L;
        private String data;
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("encodingData")
    void test(final String testName, final HierarchicalStreamDriver driver, final String encoding)
            throws IOException {
        final String headerLine = encoding != null ? "<?xml version=\"1.0\" encoding=\"" + encoding + "\"?>\n" : "";
        final String xmlData = headerLine // force code format
            + "<test>\n"
            + "  <data>J\u00f6rg</data>\n"
            + "</test>";

        final XStream xstream = new XStream(driver);
        xstream.allowTypes(TestObject.class);
        xstream.alias("test", TestObject.class);
        final TestObject obj = new TestObject();
        obj.data = "J\u00f6rg";

        final ByteArrayOutputStream bos = new ByteArrayOutputStream();
        final OutputStreamWriter writer = encoding != null
            ? new OutputStreamWriter(bos, encoding)
            : new OutputStreamWriter(bos);
        xstream.toXML(obj, writer);
        writer.close();

        final String generated = encoding != null ? bos.toString(encoding) : bos.toString();
        assertThat(generated.indexOf(obj.data) > 0).as("'" + obj.data + "' was not found").isTrue();

        final Object restored = xstream.fromXML(new ByteArrayInputStream(encoding != null
            ? xmlData.getBytes(encoding)
            : xmlData.getBytes()));
        assertThat(restored).isEqualTo(obj);
    }

    /**
     * Replaces the former JUnit 3 TestSuite construction: one invocation per
     * driver and encoding variant, named exactly like the old TestCase instances. On
     * non-Windows systems without the xstream.test.encoding.all property this yields
     * 11 drivers x 2 encodings = 22 invocations (the oracle count).
     */
    private static Stream<Arguments> encodingData() {
        final List<Arguments> result = new ArrayList<>();
        for (final HierarchicalStreamDriver driver : drivers()) {
            final String testName = getShortName(driver);
            final String allEncodingTests = System.getProperty("xstream.test.encoding.all");
            if ("true".equals(allEncodingTests)) {
                // Native encoding normally fails on most systems!!
                result.add(arguments(testName + "Native", driver, null));
                // System encoding fails on US-ASCII systems, like Codehaus Bamboo
                final String systemEncoding = System.getProperty("file.encoding");
                result.add(arguments(testName + "With" + systemEncoding + "SystemEncoding", driver, systemEncoding));
            }
            result.add(arguments(testName + "WithUTF_8Encoding", driver, "UTF-8"));
            result.add(arguments(testName + "WithIS0_8859_1Encoding", driver, "ISO-8859-1"));
        }
        return result.stream();
    }

    private static List<HierarchicalStreamDriver> drivers() {
        final List<HierarchicalStreamDriver> result = new ArrayList<>();
        result.add(new Dom4JDriver());
        result.add(new DomDriver());
        result.add(new JDom2Driver());
        result.add(new StaxDriver());
        if (!SystemUtils.IS_OS_WINDOWS) {
            result.add(new StandardStaxDriver());
            result.add(new WstxDriver());
        }
        result.add(new KXml2DomDriver());
        result.add(new KXml2Driver());
        result.add(new XppDomDriver());
        result.add(new XppDriver());
        result.add(new XomDriver());
        return result;
    }

    private static String getShortName(final HierarchicalStreamDriver driver) {
        String result = driver.getClass().getName();
        result = result.substring(result.lastIndexOf('.') + 1);
        return result;
    }

}
