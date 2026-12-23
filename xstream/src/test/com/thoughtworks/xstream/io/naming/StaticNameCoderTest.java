/*
 * Copyright (C) 2019 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 7. March 2019 by John Bergqvist
 */
package com.thoughtworks.xstream.io.naming;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;


public class StaticNameCoderTest {

    @Test
    public void testMappingIsNotSharedBetweenNodesAndAttributes() {
        final Map<String, String> nodes = new HashMap<>();
        final Map<String, String> attributes = new HashMap<>();
        nodes.put("node1", "A");
        attributes.put("attribute1", "B");

        final NameCoder nameCoder = new StaticNameCoder(nodes, attributes);

        assertThat(nameCoder.encodeNode("node1")).isEqualTo("A");
        assertThat(nameCoder.encodeNode("attribute1")).isEqualTo("attribute1");
        assertThat(nameCoder.encodeAttribute("attribute1")).isEqualTo("B");
        assertThat(nameCoder.encodeAttribute("node1")).isEqualTo("node1");
    }

    @Test
    public void testMappingIsSharedWhenAttributesAreNull() {
        final Map<String, String> nodes = new HashMap<>();
        nodes.put("node1", "A");
        nodes.put("attribute1", "B");

        final NameCoder nameCoder = new StaticNameCoder(nodes, null);

        assertThat(nameCoder.encodeNode("node1")).isEqualTo("A");
        assertThat(nameCoder.encodeNode("attribute1")).isEqualTo("B");
        assertThat(nameCoder.encodeAttribute("attribute1")).isEqualTo("B");
        assertThat(nameCoder.encodeAttribute("node1")).isEqualTo("A");
    }

    @Test
    public void testMappingIsSymmetrical() {
        final Map<String, String> nodes = new HashMap<>();
        final Map<String, String> attributes = new HashMap<>();
        nodes.put("node1", "A");
        attributes.put("attribute1", "B");

        final NameCoder nameCoder = new StaticNameCoder(nodes, attributes);

        assertThat(nameCoder.decodeNode(nameCoder.encodeNode("node1"))).isEqualTo("node1");
        assertThat(nameCoder.decodeAttribute(nameCoder.encodeAttribute("attribute1"))).isEqualTo("attribute1");
    }

    @Test
    public void testUnmappedNodesAndAttributes() {
        final Map<String, String> nodes = new HashMap<>();
        final Map<String, String> attributes = new HashMap<>();
        nodes.put("node1", "A");
        attributes.put("attribute1", "B");

        final NameCoder nameCoder = new StaticNameCoder(nodes, attributes);

        assertThat(nameCoder.encodeNode("node1")).isEqualTo("A");
        assertThat(nameCoder.encodeNode("node2")).isEqualTo("node2");
        assertThat(nameCoder.encodeAttribute("attribute1")).isEqualTo("B");
        assertThat(nameCoder.encodeAttribute("attribute2")).isEqualTo("attribute2");
    }

    @Test
    public void testParametersByReference() {
        final Map<String, String> nodes = new HashMap<>();
        final Map<String, String> attributes = new HashMap<>();
        nodes.put("node1", "A");
        attributes.put("attribute1", "B");

        final NameCoder nameCoder = new StaticNameCoder(nodes, attributes);

        nodes.put("node2", "C");
        attributes.put("attribute2", "D");

        assertThat(nameCoder.encodeNode("node1")).isEqualTo("A");
        assertThat(nameCoder.encodeAttribute("attribute1")).isEqualTo("B");
        assertThat(nameCoder.encodeNode("node2")).isEqualTo("node2");
        assertThat(nameCoder.encodeAttribute("attribute2")).isEqualTo("attribute2");
    }
}
