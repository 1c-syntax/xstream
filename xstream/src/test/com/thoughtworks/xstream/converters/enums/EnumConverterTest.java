/*
 * Copyright (C) 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2008, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 18. March 2005 by Joe Walnes
 */
package com.thoughtworks.xstream.converters.enums;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.XStream;

import static org.assertj.core.api.Assertions.assertThat;


/**
 * @author Joe Walnes
 * @author Bryan Coleman
 */
public class EnumConverterTest {

    private XStream xstream;

    @BeforeEach
    protected void setUp() throws Exception {
        xstream = new XStream();
        xstream.alias("simple", SimpleEnum.class);
        xstream.alias("polymorphic", PolymorphicEnum.class);
    }

    @Test
    public void testRepresentsEnumAsSingleStringValue() {
        final String expectedXml = "<simple>GREEN</simple>";
        final SimpleEnum in = SimpleEnum.GREEN;
        assertThat(xstream.toXML(in)).isEqualTo(expectedXml);
        assertThat(xstream.<SimpleEnum>fromXML(expectedXml)).isEqualTo(in);
    }

    @Test
    public void testRepresentsPolymorphicEnumAsSingleStringValue() {
        final String expectedXml = "<polymorphic>B</polymorphic>";
        final PolymorphicEnum in = PolymorphicEnum.B;
        assertThat(xstream.toXML(in)).isEqualTo(expectedXml);
        assertThat(xstream.<PolymorphicEnum>fromXML(expectedXml)).isEqualTo(in);
    }

    @Test
    public void testDeserializedEnumIsTheSameNotJustEqual() {
        assertThat(xstream.<SimpleEnum>fromXML(xstream.toXML(SimpleEnum.GREEN))).isSameAs(SimpleEnum.GREEN);
        assertThat(xstream.<PolymorphicEnum>fromXML(xstream.toXML(PolymorphicEnum.B))).isSameAs(PolymorphicEnum.B);
    }

    @Test
    public void testResolvesSpecializedPolymorphicEnum() {
        PolymorphicEnum in;
        PolymorphicEnum out;

        in = PolymorphicEnum.A;
        out = xstream.<PolymorphicEnum>fromXML(xstream.toXML(in));
        assertThat(((Fruit)out).fruit()).isEqualTo("apple"); // see Bug ID: 6522780

        in = PolymorphicEnum.B;
        out = xstream.<PolymorphicEnum>fromXML(xstream.toXML(in));
        assertThat(((Fruit)out).fruit()).isEqualTo("banana"); // see Bug ID: 6522780
    }

}
