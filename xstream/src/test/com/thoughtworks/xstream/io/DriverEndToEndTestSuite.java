/*
 * Copyright (C) 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2011, 2013, 2014, 2016, 2018, 2019, 2021 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 30. April 2005 by Joe Walnes
 */
package com.thoughtworks.xstream.io;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.thoughtworks.acceptance.AbstractAcceptanceTest;
import com.thoughtworks.acceptance.objects.SampleLists;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.converters.UnmarshallingContext;
import com.thoughtworks.xstream.converters.collections.CollectionConverter;
import com.thoughtworks.xstream.io.binary.BinaryStreamDriver;
import com.thoughtworks.xstream.io.json.JettisonMappedXmlDriver;
import com.thoughtworks.xstream.io.xml.Dom4JDriver;
import com.thoughtworks.xstream.io.xml.DomDriver;
import com.thoughtworks.xstream.io.xml.JDom2Driver;
import com.thoughtworks.xstream.io.xml.KXml2DomDriver;
import com.thoughtworks.xstream.io.xml.KXml2Driver;
import com.thoughtworks.xstream.io.xml.MXParserDomDriver;
import com.thoughtworks.xstream.io.xml.MXParserDriver;
import com.thoughtworks.xstream.io.xml.SimpleStaxDriver;
import com.thoughtworks.xstream.io.xml.StandardStaxDriver;
import com.thoughtworks.xstream.io.xml.StaxDriver;
import com.thoughtworks.xstream.io.xml.WstxDriver;
import com.thoughtworks.xstream.io.xml.XomDriver;
import com.thoughtworks.xstream.io.xml.Xpp3DomDriver;
import com.thoughtworks.xstream.io.xml.Xpp3Driver;
import com.thoughtworks.xstream.io.xml.XppDomDriver;
import com.thoughtworks.xstream.io.xml.XppDriver;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;


public class DriverEndToEndTestSuite {

    @ParameterizedTest(name = "{0}_Object")
    @MethodSource("drivers")
    void testObject(final String testName, final HierarchicalStreamDriver driver) {
        testObject(driver);
    }

    @ParameterizedTest(name = "{0}_Stream")
    @MethodSource("drivers")
    void testStream(final String testName, final HierarchicalStreamDriver driver) {
        testStream(driver);
    }

    private void testObject(final HierarchicalStreamDriver driver) {
        final XStream xstream = new XStream(driver);
        xstream.allowTypesByWildcard(AbstractAcceptanceTest.class.getPackage().getName() + ".*objects.**");
        xstream.allowTypesByWildcard(this.getClass().getName() + "$*");
        xstream.registerConverter(new CollectionConverter(xstream.getMapper()) {

            @Override
            public Object unmarshal(final HierarchicalStreamReader reader, final UnmarshallingContext context) {
                if (reader.peekNextChild() == null) {
                    return new ArrayList<>();
                }
                return super.unmarshal(reader, context);
            }

        });

        final SampleLists<String, Boolean> in = new SampleLists<>();
        in.good.add("one");
        in.good.add("two");
        in.good.add("three");
        in.bad.add(Boolean.TRUE);
        in.bad.add(Boolean.FALSE);
        final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        xstream.toXML(in, buffer);
        final Object out = xstream.fromXML(new ByteArrayInputStream(buffer.toByteArray()));

        assertThat(out).isEqualTo(in);
    }

    private void testStream(final HierarchicalStreamDriver driver) {
        final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        final HierarchicalStreamWriter writer = driver.createWriter(buffer);
        writer.startNode("root");
        writer.startNode("child1");
        writer.startNode("baby");
        writer.endNode();
        writer.endNode();
        writer.startNode("child2");
        writer.addAttribute("A", "a");
        writer.setValue("v");
        writer.endNode();
        writer.endNode();
        writer.close();

        final HierarchicalStreamReader reader = driver.createReader(new ByteArrayInputStream(buffer.toByteArray()));
        assertThat(reader.getNodeName()).isEqualTo("root");
        assertThat(reader.hasMoreChildren()).isTrue();
        reader.moveDown();
        assertThat(reader.getNodeName()).isEqualTo("child1");
        assertThat(reader.getAttributeCount()).isEqualTo(0);
        assertThat(reader.getAttribute("foo")).isNull();
        assertThat(reader.hasMoreChildren()).isTrue();
        reader.moveUp();
        assertThat(reader.hasMoreChildren()).isTrue();
        reader.moveDown();
        assertThat(reader.getNodeName()).isEqualTo("child2");
        assertThat(reader.getAttributeCount()).isEqualTo(1);
        assertThat(reader.getAttribute("A")).isEqualTo("a");
        assertThat(reader.getAttribute("foo")).isNull();
        // Assert.assertNull(reader.getAttribute(1));
        // Assert.assertNull(reader.getAttributeName(1));
        assertThat(reader.hasMoreChildren()).isFalse();
        reader.moveUp();
        assertThat(reader.hasMoreChildren()).isFalse();
        reader.close();
    }

    private static Stream<Arguments> drivers() {
        final List<HierarchicalStreamDriver> driverList = new ArrayList<>();
        driverList.add(new BinaryStreamDriver());
        driverList.add(new Dom4JDriver());
        driverList.add(new DomDriver());
        driverList.add(new JDom2Driver());
        driverList.add(new KXml2DomDriver());
        driverList.add(new KXml2Driver());
        driverList.add(new StaxDriver());
        driverList.add(new StandardStaxDriver());
        driverList.add(new SimpleStaxDriver());
        driverList.add(new WstxDriver());
        driverList.add(new XomDriver());
        driverList.add(new MXParserDomDriver());
        driverList.add(new MXParserDriver());
        driverList.add(new Xpp3DomDriver());
        driverList.add(new Xpp3Driver());
        driverList.add(new XppDomDriver());
        driverList.add(new XppDriver());
        driverList.add(new JettisonMappedXmlDriver());
        final List<Arguments> result = new ArrayList<>();
        for (final HierarchicalStreamDriver driver : driverList) {
            result.add(arguments(getShortName(driver), driver));
        }
        return result.stream();
    }

    private static String getShortName(final HierarchicalStreamDriver driver) {
        String result = driver.getClass().getName();
        result = result.substring(result.lastIndexOf('.') + 1);
        return result;
    }

}
