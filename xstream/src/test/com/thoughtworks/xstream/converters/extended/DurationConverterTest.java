/*
 * Copyright (C) 2007, 2019 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 * 
 * Created on 21. September 2007 by Joerg Schaible
 */
package com.thoughtworks.xstream.converters.extended;

import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.Duration;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.converters.SingleValueConverter;

import static org.assertj.core.api.Assertions.assertThat;


/**
 * @author John Kristian
 */
public class DurationConverterTest {
    private static final String[] STRINGS = {"-P1Y2M3DT4H5M6.7S", "P1Y", "PT1H2M"};

    @Test
    public void testConversion() throws Exception {
        final SingleValueConverter converter = new DurationConverter();
        DatatypeFactory factory = DatatypeFactory.newInstance();
	for (String s : STRINGS) {
	    Duration o = factory.newDuration(s);
	    assertThat(converter.toString(o)).isEqualTo(s);
	    assertThat(converter.fromString(s)).isEqualTo(o);
	}
    }

}
