/*
 * Copyright (C) 2004 Joe Walnes.
 * Copyright (C) 2006, 2007, 2009, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 02. September 2004 by Joe Walnes
 */
package com.thoughtworks.xstream.io.path;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;


public class PathTest {

    @ParameterizedTest(name = "{0} - {1}")
    @MethodSource("pathData")
    void testPath(final String from, final String to, final String relative, final String explicit,
            final boolean isAncestor) {
        assertThat(new Path(from).relativeTo(new Path(to))).isEqualTo(new Path(relative));
        assertThat(new Path(from).apply(new Path(relative))).isEqualTo(new Path(to));
        assertThat(new Path(from).isAncestor(new Path(to))).isEqualTo(isAncestor);
        assertThat(new Path(explicit)).isEqualTo(new Path(relative));
        assertThat(explicit).isEqualTo(new Path(relative).explicit());
        assertThat(new Path(explicit).toString()).isEqualTo(relative);
    }

    private static Stream<Arguments> pathData() {
        return Stream.of(
            arguments("/a/b/c", "/a/b/c", ".", ".", true),
            arguments("/a", "/a/b/c", "b/c", "b[1]/c[1]", true),
            arguments("/a/b/c", "/a", "../..", "../..", false),
            arguments("/a/b/c", "/a/b/X", "../X", "../X[1]", false),
            arguments("/a/b/c", "/a/X/c", "../../X/c", "../../X[1]/c[1]", false),
            arguments("/a/b/c/d", "/a/X/c", "../../../X/c", "../../../X[1]/c[1]", false),
            arguments("/a/b/c", "/a/X/c/d", "../../X/c/d", "../../X[1]/c[1]/d[1]", false),
            arguments("/a/b/c[2]", "/a/b/c[3]", "../c[3]", "../c[3]", false),
            arguments("/a", "/a[1]", ".", ".", true));
    }

}
