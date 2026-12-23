/*
 * Copyright (C) 2004 Joe Walnes.
 * Copyright (C) 2006, 2007, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 02. September 2004 by Joe Walnes
 */
package com.thoughtworks.xstream.core.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;


public class FastStackTest {

    @Test
    public void test() {
        final FastStack<String> stack = new FastStack<String>(2);

        stack.push("a");
        stack.push("b");
        stack.push("c");
        stack.push("d");

        assertThat(stack.peek()).isEqualTo("d");
        assertThat(stack.peek()).isEqualTo("d");
        assertThat(stack.pop()).isEqualTo("d");
        assertThat(stack.pop()).isEqualTo("c");
        stack.popSilently();
        assertThat(stack.peek()).isEqualTo("a");
        assertThat(stack.pop()).isEqualTo("a");
    }
}
