/*
 * Copyright (C) 2004, 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2012, 2013 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 * 
 * Created on 23. July 2004 by Joe Walnes
 */
package com.thoughtworks.xstream.core;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;

public class JVMTest {

    @Test
    public void testDoesIgnoreLinkageErrors() {
        try {
            assertThat(JVM.loadClassForName("com.thoughtworks.xstream.core.EvilClass")).isNull();
        } catch (LinkageError error) {
            fail("Error thrown");
        }
    }
}

class EvilClass {

    static {
        evil();
    }

    static void evil() {
        throw new RuntimeException("Evil");
    }
}
