/*
 * Copyright (C) 2006, 2007, 2016 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 * 
 * Created on 07. November 2006 by Joerg Schaible
 */
package com.thoughtworks.xstream.converters;

import java.util.StringTokenizer;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.mapper.CannotResolveClassException;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author J&ouml;rg Schaible
 */
public class ConversionExceptionTest {

    @Test
    public void testDebugMessageIsNotNested() {
        Exception ex = new CannotResolveClassException("JUnit");
        ConversionException innerEx = new ConversionException("Inner", ex);
        ConversionException outerEx = new ConversionException("Outer", innerEx);
        StringTokenizer tokenizer = new StringTokenizer(outerEx.getMessage(), "\n\r");
        int ends = 0;
        while(tokenizer.hasMoreTokens()) {
            if (tokenizer.nextToken().startsWith("---- Debugging information ----")) {
                ++ends;
            }
        }
        assertThat(ends).isEqualTo(1);
    }
    
    @Test
    public void testInfoRetainsOrder() {
        ConversionException ex = new ConversionException("Message");
        ex.add("1st", "first");
        ex.add("2nd", "second");
        ex.add("3rd", "third");
        StringTokenizer tokenizer = new StringTokenizer(ex.getMessage(), "\n\r");
        tokenizer.nextToken();
        tokenizer.nextToken();
        assertThat(tokenizer.nextToken()).isEqualTo("message             : Message");
        assertThat(tokenizer.nextToken()).isEqualTo("1st                 : first");
        assertThat(tokenizer.nextToken()).isEqualTo("2nd                 : second");
        assertThat(tokenizer.nextToken()).isEqualTo("3rd                 : third");
    }
}
