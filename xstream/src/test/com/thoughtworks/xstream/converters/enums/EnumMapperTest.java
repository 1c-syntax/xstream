/*
 * Copyright (C) 2008, 2014, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 12. February 2008 by Joerg Schaible
 */
package com.thoughtworks.xstream.converters.enums;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.annotations.XStreamAsAttribute;

import static org.assertj.core.api.Assertions.assertThat;


/**
 * @author J&ouml;rg Schaible
 */
public class EnumMapperTest {

    private XStream xstream;

    @BeforeEach
    protected void setUp() throws Exception {
        xstream = new XStream();
        xstream.alias("simple", SimpleEnum.class);
        xstream.alias("polymorphic", PolymorphicEnum.class);
        xstream.allowTypesByWildcard(getClass().getName() + "$*");
    }

    static class Bowl {
        Fruit fruit;
    }

    @Test
    public void testSupportsDefaultImplementationToBeAnEnum() {
        xstream.alias("bowl", Bowl.class);
        xstream.addDefaultImplementation(PolymorphicEnum.class, Fruit.class);
        final String expectedXml = "" // force format
            + "<bowl>\n"
            + "  <fruit>B</fruit>\n"
            + "</bowl>";
        final Bowl in = new Bowl();
        in.fruit = PolymorphicEnum.B;
        assertThat(xstream.toXML(in)).isEqualTo(expectedXml);
        final Bowl out = xstream.<Bowl>fromXML(expectedXml);
        assertThat(PolymorphicEnum.B).isSameAs(out.fruit);
    }

    static class TypeWithEnums {
        PolymorphicEnum poly;
        @XStreamAsAttribute
        SimpleEnum simple;
        BigEnum big;
    }

    @Test
    public void testSupportsEnumAsAttribute() {
        xstream.alias("type", TypeWithEnums.class);
        xstream.useAttributeFor(PolymorphicEnum.class);
        xstream.autodetectAnnotations(true);
        final String expectedXml = "" // force format
            + "<type poly=\"B\" simple=\"GREEN\">\n"
            + "  <big>C3</big>\n"
            + "</type>";
        final TypeWithEnums in = new TypeWithEnums();
        in.poly = PolymorphicEnum.B;
        in.simple = SimpleEnum.GREEN;
        in.big = BigEnum.C3;
        assertThat(xstream.toXML(in)).isEqualTo(expectedXml);
        final TypeWithEnums out = xstream.<TypeWithEnums>fromXML(expectedXml);
        assertThat(PolymorphicEnum.B).isSameAs(out.poly);
        assertThat(SimpleEnum.GREEN).isSameAs(out.simple);
    }

    @Test
    public void testEnumsAreImmutable() {
        final List<Enum<?>> in = new ArrayList<Enum<?>>();
        in.add(SimpleEnum.GREEN);
        in.add(SimpleEnum.GREEN);
        in.add(PolymorphicEnum.A);
        in.add(PolymorphicEnum.A);
        final String expectedXml = ""
            + "<list>\n"
            + "  <simple>GREEN</simple>\n"
            + "  <simple>GREEN</simple>\n"
            + "  <polymorphic>A</polymorphic>\n"
            + "  <polymorphic>A</polymorphic>\n"
            + "</list>";
        assertThat(xstream.toXML(in)).isEqualTo(expectedXml);
        assertThat(xstream.<List<Enum<?>>>fromXML(expectedXml)).isEqualTo(in);
    }
}
