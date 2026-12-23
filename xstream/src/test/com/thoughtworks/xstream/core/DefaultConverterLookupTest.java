/*
 * Copyright (C) 2006 Joe Walnes.
 * Copyright (C) 2006, 2007 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 * 
 * Created on 06. March 2004 by Mauro Talevi
 */
package com.thoughtworks.xstream.core;

import java.util.BitSet;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.converters.Converter;
import com.thoughtworks.xstream.converters.SingleValueConverterWrapper;
import com.thoughtworks.xstream.converters.basic.StringConverter;
import com.thoughtworks.xstream.converters.collections.BitSetConverter;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Guilherme Silveira
 */
public class DefaultConverterLookupTest {

	@Test
	public void testCanReplaceWithHigherPriority() {
		
		// this test actually depends on the keyset implementation of the corresponding cache map.
		final DefaultConverterLookup lookup = new DefaultConverterLookup();
		Converter currentConverter = new SingleValueConverterWrapper(new StringConverter());
		lookup.registerConverter(new BitSetConverter(), XStream.PRIORITY_VERY_HIGH);
		lookup.registerConverter(currentConverter, -100);
		lookup.lookupConverterForType(String.class);
		lookup.lookupConverterForType(BitSet.class);
		assertThat(lookup.lookupConverterForType(String.class)).isEqualTo(currentConverter);
		Converter newConverter = new SingleValueConverterWrapper(new StringConverter());
		lookup.registerConverter(newConverter, 100);
		assertThat(lookup.lookupConverterForType(String.class)).isEqualTo(newConverter);
	}

}
