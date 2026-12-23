/*
 * Copyright (C) 2006, 2007, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 15. March 2006 by Joerg Schaible
 */
package com.thoughtworks.xstream.io;

import java.io.IOException;
import java.io.StringWriter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.io.xml.CompactWriter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


/**
 * @author J&ouml;rg Schaible
 */
public class StatefulWriterTest {

    private StatefulWriter writer;
    private StringWriter stringWriter;

    @SuppressWarnings("resource")
    @BeforeEach
    protected void setUp() throws Exception {
        stringWriter = new StringWriter();
        writer = new StatefulWriter(new CompactWriter(stringWriter));
    }

    @Test
    public void testDelegatesAllCalls() {
        writer.startNode("junit");
        writer.addAttribute("test", "true");
        writer.setValue("foo");
        writer.endNode();
        writer.close();
        assertThat(stringWriter.toString()).isEqualTo("<junit test=\"true\">foo</junit>");
    }

    @Test
    public void testKeepsBlance() {
        writer.startNode("junit");
        writer.endNode();
        try {
            writer.endNode();
            fail("Thrown " + StreamException.class.getName() + " expected");
        } catch (final StreamException e) {
            assertThat(e.getCause() instanceof IllegalStateException).isTrue();
        }
    }

    @Test
    public void testCanOnlyWriteAttributesToOpenNode() {
        try {
            writer.addAttribute("test", "true");
            fail("Thrown " + StreamException.class.getName() + " expected");
        } catch (final StreamException e) {
            assertThat(e.getCause() instanceof IllegalStateException).isTrue();
        }
        writer.startNode("junit");
        writer.setValue("text");
        try {
            writer.addAttribute("test", "true");
            fail("Thrown " + StreamException.class.getName() + " expected");
        } catch (final StreamException e) {
            assertThat(e.getCause() instanceof IllegalStateException).isTrue();
        }
        writer.endNode();
        try {
            writer.addAttribute("test", "true");
            fail("Thrown " + StreamException.class.getName() + " expected");
        } catch (final StreamException e) {
            assertThat(e.getCause() instanceof IllegalStateException).isTrue();
        }
    }

    @Test
    public void testCanWriteAttributesOnlyOnce() {
        writer.startNode("junit");
        writer.addAttribute("test", "true");
        try {
            writer.addAttribute("test", "true");
            fail("Thrown " + StreamException.class.getName() + " expected");
        } catch (final StreamException e) {
            assertThat(e.getCause() instanceof IllegalStateException).isTrue();
        }
        writer.endNode();
    }

    @Test
    public void testCanWriteValueOnlyToOpenNode() {
        try {
            writer.setValue("test");
            fail("Thrown " + StreamException.class.getName() + " expected");
        } catch (final StreamException e) {
            assertThat(e.getCause() instanceof IllegalStateException).isTrue();
        }
        writer.startNode("junit");
        writer.endNode();
        try {
            writer.setValue("test");
            fail("Thrown " + StreamException.class.getName() + " expected");
        } catch (final StreamException e) {
            assertThat(e.getCause() instanceof IllegalStateException).isTrue();
        }
    }

    @Test
    public void testCannotOpenNodeInValue() {
        writer.startNode("junit");
        writer.setValue("test");
        try {
            writer.startNode("junit");
            fail("Thrown " + StreamException.class.getName() + " expected");
        } catch (final StreamException e) {
            assertThat(e.getCause() instanceof IllegalStateException).isTrue();
        }
    }

    @Test
    public void testCanCloseInFinally() {
        try {
            writer.endNode();
            fail("Thrown " + StreamException.class.getName() + " expected");
        } catch (final StreamException e) {
            writer.close();
        }
    }

    @Test
    public void testCannotWriteAfterClose() {
        writer.close();
        try {
            writer.startNode("junit");
            fail("Thrown " + StreamException.class.getName() + " expected");
        } catch (final StreamException e) {
            assertThat(e.getCause() instanceof IOException).isTrue();
        }
        try {
            writer.addAttribute("junit", "test");
            fail("Thrown " + StreamException.class.getName() + " expected");
        } catch (final StreamException e) {
            assertThat(e.getCause() instanceof IOException).isTrue();
        }
        try {
            writer.setValue("test");
            fail("Thrown " + StreamException.class.getName() + " expected");
        } catch (final StreamException e) {
            assertThat(e.getCause() instanceof IOException).isTrue();
        }
        try {
            writer.endNode();
            fail("Thrown " + StreamException.class.getName() + " expected");
        } catch (final StreamException e) {
            assertThat(e.getCause() instanceof IOException).isTrue();
        }
        try {
            writer.flush();
            fail("Thrown " + StreamException.class.getName() + " expected");
        } catch (final StreamException e) {
            assertThat(e.getCause() instanceof IOException).isTrue();
        }
    }

    @Test
    public void testCanCloseTwice() {
        writer.close();
        writer.close();
    }

    @Test
    public void testCaresAboutNestingLevelWritingAttributes() {
        writer.startNode("junit");
        writer.addAttribute("test", "true");
        writer.startNode("junit");
        writer.addAttribute("test", "true");
        writer.endNode();
        writer.endNode();
    }
}
