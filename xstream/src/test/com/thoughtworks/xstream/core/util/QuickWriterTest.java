/*
 * Copyright (C) 2009, 2018, 2023 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 01. September 2009 by Joerg Schaible
 */
package com.thoughtworks.xstream.core.util;

import java.io.StringWriter;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;


/**
 * @author J&ouml;rg Schaible
 */
public class QuickWriterTest {

    @Test
    public void testUnbuffered() {
        final StringWriter stringWriter = new StringWriter();
        try (QuickWriter writer = new QuickWriter(stringWriter, 0)) {
            writer.write("Joe");
            assertThat(stringWriter.toString()).isEqualTo("Joe");
            writer.write(' ');
            assertThat(stringWriter.toString()).isEqualTo("Joe ");
            writer.write("Walnes".toCharArray());
            assertThat(stringWriter.toString()).isEqualTo("Joe Walnes");
        }
    }

    @Test
    public void testBufferingChar() {
        final StringWriter stringWriter = new StringWriter();
        try (QuickWriter writer = new QuickWriter(stringWriter, 1024)) {
            final char[] filler = new char[1023];
            writer.write(filler);
            assertThat(stringWriter.getBuffer().length()).as("not flushed yet").isEqualTo(0);
            writer.write(' ');
            assertThat(stringWriter.getBuffer().length()).as("not flushed yet").isEqualTo(0);
            writer.write(' ');
            assertThat(stringWriter.getBuffer().length()).as("flushed").isEqualTo(1024);
        }
    }

    @Test
    public void testBufferingCharArray() {
        final StringWriter stringWriter = new StringWriter();
        try (QuickWriter writer = new QuickWriter(stringWriter, 1024)) {
            final char[] filler = new char[1023];
            writer.write(filler);
            assertThat(stringWriter.getBuffer().length()).as("not flushed yet").isEqualTo(0);
            final char[] one = {' '};
            writer.write(one);
            assertThat(stringWriter.getBuffer().length()).as("not flushed yet").isEqualTo(0);
            writer.write(one);
            assertThat(stringWriter.getBuffer().length()).as("flushed").isEqualTo(1024);
        }
    }

    @Test
    public void testBufferingString() {
        final StringWriter stringWriter = new StringWriter();
        try (QuickWriter writer = new QuickWriter(stringWriter, 1024)) {
            final char[] filler = new char[1023];
            writer.write(filler);
            assertThat(stringWriter.getBuffer().length()).as("not flushed yet").isEqualTo(0);
            writer.write(" ");
            assertThat(stringWriter.getBuffer().length()).as("not flushed yet").isEqualTo(0);
            writer.write(" ");
            assertThat(stringWriter.getBuffer().length()).as("flushed").isEqualTo(1024);
        }
    }
}
