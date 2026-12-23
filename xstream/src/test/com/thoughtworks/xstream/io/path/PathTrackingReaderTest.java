/*
 * Copyright (C) 2004, 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2009, 2011, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 03. March 2004 by Joe Walnes
 */
package com.thoughtworks.xstream.io.path;

import java.io.Reader;
import java.io.StringReader;

import org.junit.jupiter.api.Test;
import org.xmlpull.mxp1.MXParser;

import com.thoughtworks.xstream.io.HierarchicalStreamReader;
import com.thoughtworks.xstream.io.xml.XppReader;

import static org.assertj.core.api.Assertions.assertThat;


public class PathTrackingReaderTest {

    @Test
    public void testDecoratesReaderAndTracksPath() {
        final Reader input = new StringReader("" + "<a>" + "  <b><c/></b>" + "  <b/>" + "  <d/>" + "</a>");
        @SuppressWarnings("resource")
        HierarchicalStreamReader reader = new XppReader(input, new MXParser());
        final PathTracker pathTracker = new PathTracker();

        reader = new PathTrackingReader(reader, pathTracker);
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/a"));

        reader.moveDown();
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/a/b"));

        reader.moveDown();
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/a/b/c"));

        reader.moveUp();
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/a/b"));

        reader.moveUp();
        reader.moveDown();
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/a/b[2]"));

        reader.moveUp();
        reader.moveDown();
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/a/d"));

        reader.moveUp();
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/a"));
    }

    @Test
    public void testPathsAreDecodedInTracker() {
        final Reader input = new StringReader("" + "<a>" + "  <b__1/>" + "</a>");
        @SuppressWarnings("resource")
        HierarchicalStreamReader reader = new XppReader(input, new MXParser());
        final PathTracker pathTracker = new PathTracker();

        reader = new PathTrackingReader(reader, pathTracker);
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/a"));

        reader.moveDown();
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/a/b_1"));
        assertThat(pathTracker.peekElement()).isEqualTo("b_1");

        reader.moveUp();
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/a"));
    }
}
