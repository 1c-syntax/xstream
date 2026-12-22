/*
 * Copyright (C) 2004, 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2011, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 03. March 2004 by Joe Walnes
 */
package com.thoughtworks.xstream.io.path;

import java.io.StringWriter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.io.HierarchicalStreamWriter;
import com.thoughtworks.xstream.io.xml.CompactWriter;

import static org.assertj.core.api.Assertions.assertThat;


public class PathTrackingWriterTest {
    private StringWriter out;
    private HierarchicalStreamWriter writer;
    private PathTracker pathTracker;

    @BeforeEach
    protected void setUp() throws Exception {
        pathTracker = new PathTracker();
        out = new StringWriter();
        try (final HierarchicalStreamWriter originalWriter = new CompactWriter(out)) {
            writer = new PathTrackingWriter(originalWriter, pathTracker);
        }
    }

    @Test
    public void testDecoratesXmlWriterProxyingAllInvocations() {

        writer.startNode("foo");
        writer.addAttribute("att", "something");
        writer.setValue("getValue");
        writer.endNode();

        assertThat(out.toString()).isEqualTo("<foo att=\"something\">getValue</foo>");
    }

    @Test
    public void testInterceptsWhenWriterMovesLocationInDocumentAndUpdatesPathTracker() {

        assertThat(pathTracker.getPath()).isEqualTo(new Path(""));

        writer.startNode("foo");
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/foo"));

        writer.startNode("do");
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/foo/do"));

        writer.endNode();
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/foo"));

        writer.endNode();
        assertThat(pathTracker.getPath()).isEqualTo(new Path(""));
    }

    @Test
    public void testEncodesPathInTracker() {
        assertThat(pathTracker.getPath()).isEqualTo(new Path(""));

        writer.startNode("foo");
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/foo"));

        writer.startNode("b_1");
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/foo/b__1"));
        assertThat(pathTracker.peekElement()).isEqualTo("b__1");

        writer.endNode();
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/foo"));

        writer.endNode();
        assertThat(pathTracker.getPath()).isEqualTo(new Path(""));
    }
}
