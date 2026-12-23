/*
 * Copyright (C) 2011, 2013, 2014, 2018, 2019 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 30. July 2011 by Joerg Schaible
 */

package com.thoughtworks.xstream.converters.extended;

import java.io.StringReader;
import java.io.StringWriter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.thoughtworks.acceptance.objects.OpenSourceSoftware;
import com.thoughtworks.acceptance.objects.Software;
import com.thoughtworks.acceptance.someobjects.X;
import com.thoughtworks.acceptance.someobjects.Y;
import com.thoughtworks.xstream.converters.ConversionException;
import com.thoughtworks.xstream.converters.SingleValueConverterWrapper;
import com.thoughtworks.xstream.converters.basic.IntConverter;
import com.thoughtworks.xstream.converters.basic.StringConverter;
import com.thoughtworks.xstream.converters.collections.ArrayConverter;
import com.thoughtworks.xstream.converters.reflection.ReflectionConverter;
import com.thoughtworks.xstream.converters.reflection.ReflectionProvider;
import com.thoughtworks.xstream.converters.reflection.SunUnsafeReflectionProvider;
import com.thoughtworks.xstream.core.ClassLoaderReference;
import com.thoughtworks.xstream.core.DefaultConverterLookup;
import com.thoughtworks.xstream.core.TreeMarshaller;
import com.thoughtworks.xstream.core.TreeUnmarshaller;
import com.thoughtworks.xstream.core.util.DefaultDriver;
import com.thoughtworks.xstream.io.HierarchicalStreamDriver;
import com.thoughtworks.xstream.io.HierarchicalStreamReader;
import com.thoughtworks.xstream.io.xml.CompactWriter;
import com.thoughtworks.xstream.io.xml.PrettyPrintWriter;
import com.thoughtworks.xstream.mapper.ArrayMapper;
import com.thoughtworks.xstream.mapper.ClassAliasingMapper;
import com.thoughtworks.xstream.mapper.DefaultImplementationsMapper;
import com.thoughtworks.xstream.mapper.DefaultMapper;
import com.thoughtworks.xstream.mapper.Mapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


/**
 * Tests {@link ToAttributedValueConverter}.
 *
 * @author jos / last modified by $Author$
 */
public class ToAttributedValueConverterTest {
    private HierarchicalStreamDriver driver;
    private DefaultConverterLookup converterLookup;
    private ReflectionProvider reflectionProvider;
    private Mapper mapper;

    @BeforeEach
    protected void setUp() throws Exception {
        final ClassAliasingMapper classAliasingMapper = new ClassAliasingMapper(new DefaultMapper(
            new ClassLoaderReference(getClass().getClassLoader())));
        classAliasingMapper.addClassAlias("x", X.class);
        classAliasingMapper.addClassAlias("software", Software.class);
        classAliasingMapper.addClassAlias("open-source", OpenSourceSoftware.class);
        mapper = new DefaultImplementationsMapper(new ArrayMapper(classAliasingMapper));

        reflectionProvider = new SunUnsafeReflectionProvider();
        driver = DefaultDriver.create();

        converterLookup = new DefaultConverterLookup();
        converterLookup.registerConverter(new SingleValueConverterWrapper(new StringConverter()), 0);
        converterLookup.registerConverter(new SingleValueConverterWrapper(new IntConverter()), 0);
        converterLookup.registerConverter(new ArrayConverter(mapper), 0);
        converterLookup.registerConverter(new ReflectionConverter(mapper, reflectionProvider), -1);
    }

    /**
     * Tests conversion with field defined in converted class.
     */
    @Test
    public void testWithValueInConvertedClass() {
        converterLookup.registerConverter(new ToAttributedValueConverter(Software.class, mapper, reflectionProvider,
            converterLookup, "name"), 0);

        final Software name = new Software(null, "XStream");
        final StringWriter writer = new StringWriter();
        @SuppressWarnings("resource")
        final CompactWriter compactWriter = new CompactWriter(writer);
        new TreeMarshaller(compactWriter, converterLookup, mapper).start(name, null);
        compactWriter.flush();
        assertThat(writer.toString()).isEqualTo("<software>XStream</software>");

        try (final HierarchicalStreamReader reader = driver.createReader(new StringReader(writer.toString()))) {
            assertThat(new TreeUnmarshaller(null, reader, converterLookup, mapper).start(null)).isEqualTo(name);
        }
    }

    /**
     * Tests conversion with field defined in superclass.
     */
    @Test
    public void testWithValueInSuperclass() {
        converterLookup.registerConverter(new ToAttributedValueConverter(OpenSourceSoftware.class, mapper,
            reflectionProvider, converterLookup, "name", Software.class), 0);

        final Software software = new OpenSourceSoftware("Codehaus", "XStream", "BSD");
        final StringWriter writer = new StringWriter();
        try (final CompactWriter compactWriter = new CompactWriter(writer)) {
            new TreeMarshaller(compactWriter, converterLookup, mapper).start(software, null);
            compactWriter.flush();
        }
        assertThat(writer.toString()).isEqualTo("<open-source vendor=\"Codehaus\" license=\"BSD\">XStream</open-source>");

        try (final HierarchicalStreamReader reader = driver.createReader(new StringReader(writer.toString()))) {
            assertThat(new TreeUnmarshaller(null, reader, converterLookup, mapper).start(null)).isEqualTo(software);
        }
    }

    /**
     * Tests conversion distinguishes between different types.
     */
    @Test
    public void testWillDistinguishBetweenDifferentTypes() {
        converterLookup.registerConverter(new ToAttributedValueConverter(Software.class, mapper, reflectionProvider,
            converterLookup, "name"), 0);
        converterLookup.registerConverter(new ToAttributedValueConverter(OpenSourceSoftware.class, mapper,
            reflectionProvider, converterLookup, "license"), 0);

        final Software[] software = new Software[]{
            new Software("Microsoft", "Windows"), new OpenSourceSoftware("Codehaus", "XStream", "BSD")};
        final StringWriter writer = new StringWriter();
        try (final PrettyPrintWriter prettyPrintWriter = new PrettyPrintWriter(writer)) {
            new TreeMarshaller(prettyPrintWriter, converterLookup, mapper).start(software, null);
            prettyPrintWriter.flush();
        }
        assertThat(writer.toString()).isEqualTo(""
            + "<software-array>\n"
            + "  <software vendor=\"Microsoft\">Windows</software>\n"
            + "  <open-source vendor=\"Codehaus\" name=\"XStream\">BSD</open-source>\n"
            + "</software-array>");

        try (final HierarchicalStreamReader reader = driver.createReader(new StringReader(writer.toString()))) {
            final Software[] array = (Software[])new TreeUnmarshaller(null, reader, converterLookup, mapper).start(
                null);
            assertThat(array[0]).isEqualTo(software[0]);
            assertThat(array[1]).isEqualTo(software[1]);
        }
    }

    /**
     * Tests conversion with null in field value.
     */
    @Test
    public void testWithNullValueDeserializedAsEmptyString() {
        converterLookup.registerConverter(new ToAttributedValueConverter(Software.class, mapper, reflectionProvider,
            converterLookup, "name"), 0);

        final Software software = new Software(null, null);
        final StringWriter writer = new StringWriter();
        try (final CompactWriter compactWriter = new CompactWriter(writer)) {
            new TreeMarshaller(compactWriter, converterLookup, mapper).start(software, null);
            compactWriter.flush();
        }
        assertThat(writer.toString()).isEqualTo("<software/>");

        try (final HierarchicalStreamReader reader = driver.createReader(new StringReader(writer.toString()))) {
            assertThat(((Software)new TreeUnmarshaller(null, reader, converterLookup, mapper).start(null)).name)
                .isEqualTo("");
        }
    }

    /**
     * Tests conversion with null in field value.
     */
    @Test
    public void testWithoutValueField() {
        converterLookup.registerConverter(new ToAttributedValueConverter(Software.class, mapper, reflectionProvider,
            converterLookup, null), 0);

        final Software software = new Software("Codehaus", "XStream");
        final StringWriter writer = new StringWriter();
        try (final CompactWriter compactWriter = new CompactWriter(writer)) {
            new TreeMarshaller(compactWriter, converterLookup, mapper).start(software, null);
            compactWriter.flush();
        }
        assertThat(writer.toString()).isEqualTo("<software vendor=\"Codehaus\" name=\"XStream\"/>");

        try (final HierarchicalStreamReader reader = driver.createReader(new StringReader(writer.toString()))) {
            assertThat(new TreeUnmarshaller(null, reader, converterLookup, mapper).start(null)).isEqualTo(software);
        }
    }

    /**
     * Tests conversion with complex value field.
     */
    @Test
    public void testWithComplexValueField() {
        converterLookup.registerConverter(new ToAttributedValueConverter(X.class, mapper, reflectionProvider,
            converterLookup, "innerObj"), 0);

        final X x = new X(42);
        x.aStr = "xXx";
        x.innerObj = new Y();
        x.innerObj.yField = "inner";
        final StringWriter writer = new StringWriter();
        try (final CompactWriter compactWriter = new CompactWriter(writer)) {
            new TreeMarshaller(compactWriter, converterLookup, mapper).start(x, null);
            compactWriter.flush();
        }
        assertThat(writer.toString()).isEqualTo("<x aStr=\"xXx\" anInt=\"42\"><yField>inner</yField></x>");

        try (final HierarchicalStreamReader reader = driver.createReader(new StringReader(writer.toString()))) {
            assertThat(new TreeUnmarshaller(null, reader, converterLookup, mapper).start(null)).isEqualTo(x);
        }
    }

    @Test
    public void testFailsWhenFieldCannotBeWrittenAsAttribute() {
        converterLookup.registerConverter(new ToAttributedValueConverter(X.class, mapper, reflectionProvider,
            converterLookup, "aStr"), 0);

        final X x = new X(42);
        x.aStr = "xXx";
        x.innerObj = new Y();
        x.innerObj.yField = "inner";
        final StringWriter writer = new StringWriter();
        try (final CompactWriter compactWriter = new CompactWriter(writer)) {
            new TreeMarshaller(compactWriter, converterLookup, mapper).start(x, null);
            fail("Thrown " + ConversionException.class.getName() + " expected");
        } catch (final ConversionException e) {
            assertThat(e.getMessage().contains("innerObj")).isTrue();
        }
    }
}
