/*
 * Copyright (C) 2003, 2004, 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2009, 2013, 2018, 2019, 2021 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 26. September 2003 by Joe Walnes, merged with Basic15TypesTest
 */
package com.thoughtworks.acceptance;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.data.Offset.offset;


public class BasicTypesTest extends AbstractAcceptanceTest {

    @Test
    public void testPrimitiveNumbers() {
        assertBothWays(Integer.valueOf(99), "<int>99</int>");
        assertBothWays(Integer.valueOf(-99), "<int>-99</int>");
        assertBothWays(Integer.valueOf(0), "<int>0</int>");
        assertBothWays(Float.valueOf(-123.45f), "<float>-123.45</float>");
        assertBothWays(Double.valueOf(-1234567890.12345), "<double>-1.23456789012345E9</double>");
        assertBothWays(Long.valueOf(123456789123456L), "<long>123456789123456</long>");
        assertBothWays(Short.valueOf((short)123), "<short>123</short>");
    }

    @Test
    public void testDifferentBaseIntegers() {
        assertThat(xstream.<Integer>fromXML("<int>0xFF</int>")).isEqualTo(Integer.valueOf(255));
        assertThat(xstream.<Integer>fromXML("<int>#FF</int>")).isEqualTo(Integer.valueOf(255));
        assertThat(xstream.<Integer>fromXML("<int>010</int>")).isEqualTo(Integer.valueOf(8));
        assertThat(xstream.<Long>fromXML("<long>01777777773427777777773</long>")).isEqualTo(Long.valueOf(01777777773427777777773L));
    }

    @Test
    public void testNegativeIntegersInHex() {
        assertThat(xstream.<Byte>fromXML("<byte>0xFF</byte>")).isEqualTo(Byte.valueOf((byte)-1));
        assertThat(xstream.<Short>fromXML("<short>0xFFFF</short>")).isEqualTo(Short.valueOf((short)-1));
        assertThat(xstream.<Integer>fromXML("<int>0xFFFFFFFF</int>")).isEqualTo(Integer.valueOf(-1));
        assertThat(xstream.<Long>fromXML("<long>0xFFFFFFFFFFFFFFFF</long>")).isEqualTo(Long.valueOf(-1));
    }

    @Test
    public void testNegativeIntegersInOctal() {
        assertThat(xstream.<Byte>fromXML("<byte>0377</byte>")).isEqualTo(Byte.valueOf((byte)-1));
        assertThat(xstream.<Short>fromXML("<short>0177777</short>")).isEqualTo(Short.valueOf((short)-1));
        assertThat(xstream.<Integer>fromXML("<int>037777777777</int>")).isEqualTo(Integer.valueOf(-1));
        assertThat(xstream.<Long>fromXML("<long>01777777777777777777777</long>")).isEqualTo(Long.valueOf(-1));
    }

    @Test
    public void testOtherPrimitives() {
        assertBothWays(Character.valueOf('z'), "<char>z</char>");
        assertBothWays(Boolean.TRUE, "<boolean>true</boolean>");
        assertBothWays(Boolean.FALSE, "<boolean>false</boolean>");
        assertBothWays(Byte.valueOf((byte)44), "<byte>44</byte>");
    }

    @Test
    public void testNullCharacter() {
        assertThat(xstream.<Character>fromXML("<char null=\"true\"/>")).isEqualTo(Character.valueOf('\0')); // pre XStream 1.3
        assertBothWays(Character.valueOf('\0'), "<char></char>");
    }

    @Test
    public void testStrings() {
        assertBothWays("hello world", "<string>hello world</string>");
        assertBothWays("-0770", "<string>-0770</string>");
    }

    @Test
    public void testStringBuffer() {
        final StringBuffer buffer = new StringBuffer();
        buffer.append("woo");
        final String xml = xstream.toXML(buffer);
        assertThat(xml).isEqualTo("<string-buffer>woo</string-buffer>");
        final StringBuffer out = xstream.fromXML(xml);
        assertThat(out.toString()).isEqualTo("woo");
    }

    @Test
    public void testBigInteger() {
        final BigInteger bigInteger = new BigInteger("1234567890123456");
        assertBothWays(bigInteger, "<big-int>1234567890123456</big-int>");
    }

    @Test
    public void testBigDecimal() {
        final BigDecimal bigDecimal = new BigDecimal("1234567890123456.987654321");
        assertBothWays(bigDecimal, "<big-decimal>1234567890123456.987654321</big-decimal>");
    }

    @Test
    public void testNull() {
        assertBothWays(null, "<null/>");
    }

    @Test
    public void testNumberFormats() {
        assertThat(xstream.<Double>fromXML("<double>1</double>").doubleValue()).isCloseTo(1.0, offset(0.001));
        assertThat(xstream.<Float>fromXML("<float>1</float>").floatValue()).isCloseTo(1.0f, offset(0.001f));
    }

    @Test
    public void testUUID() {
        final UUID uuid = UUID.randomUUID();
        assertBothWays(uuid, "<uuid>" + uuid + "</uuid>");
    }

    @Test
    public void testStringBuilder() {
        final StringBuilder builder = new StringBuilder();
        builder.append("woo");
        final String xml = xstream.toXML(builder);
        assertThat(xml).isEqualTo("<string-builder>woo</string-builder>");
        final StringBuilder out = xstream.fromXML(xml);
        assertThat(out.toString()).isEqualTo("woo");
    }
}
