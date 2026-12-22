/*
 * Copyright (C) 2004, 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2009, 2011, 2013, 2017, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 08. May 2004 by Joe Walnes
 */
package com.thoughtworks.acceptance;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.converters.ConversionException;
import com.thoughtworks.xstream.io.StreamException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


public class ErrorTest extends AbstractAcceptanceTest {

    public static class Thing {
        String one;
        int two;
    }

    @Override
    @BeforeEach
    protected void setUp() throws Exception {
        super.setUp();
        xstream.alias("thing", Thing.class);
    }

    @Test
    public void testUnmarshallerThrowsExceptionWithDebuggingInfo() {
        try {
            xstream.fromXML(""
                + "<thing>\n"
                + "  <one>string 1</one>\n"
                + "  <two>another string</two>\n"
                + "</thing>");
            fail("Error expected");
        } catch (final ConversionException e) {
            assertThat(e.get("cause-exception")).isEqualTo("java.lang.NumberFormatException");
            assertThat(e.get("cause-message")).isEqualTo("For input string: \"another string\"");
            assertThat(e.get("class")).isEqualTo(Integer.class.getName());
            assertThat(e.get("path")).isEqualTo("/thing/two");
            assertThat(e.get("line number")).isEqualTo("3");
            assertThat(e.get("required-type")).isEqualTo("java.lang.Integer");
            assertThat(e.get("class[1]")).isEqualTo(Thing.class.getName());
        }
    }

    @Test
    public void testInvalidXml() {
        try {
            xstream.fromXML(""//
                + "<thing>\n"
                + "  <one>string 1</one>\n"
                + "  <two><<\n"
                + "</thing>");
            fail("Error expected");
        } catch (final ConversionException e) {
            assertThat(e.get("cause-exception")).isEqualTo(StreamException.class.getName());
            assertThat(e.get("cause-message")).isNotNull(); // depends on parser
            assertThat(e.get("path")).isEqualTo("/thing/two");
            assertThat(e.get("line number")).isEqualTo("3");
        }
    }

    @Test
    public void testNonExistingMember() {
        try {
            xstream.fromXML("" //
                + "<thing>\n"
                + "  <one>string 1</one>\n"
                + "  <three>3</three>\n"
                + "</thing>");
            fail("Error expected");
        } catch (final ConversionException e) {
            assertThat(e.get("field")).isEqualTo("three");
            assertThat(e.get("path")).isEqualTo("/thing/three");
            assertThat(e.get("line number")).isEqualTo("3");
        }
    }

    @Test
    public void testNonExistingMemberMatchingAlias() {
        try {
            xstream.fromXML("" //
                + "<thing>\n"
                + "  <string>string 1</string>\n"
                + "</thing>");
            fail("Error expected");
        } catch (final ConversionException e) {
            assertThat(e.get("path")).isEqualTo("/thing/string");
            assertThat(e.get("line number")).isEqualTo("2");
        }
    }
}
