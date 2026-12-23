/*
 * Copyright (C) 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 03. October 2005 by Joerg Schaible
 */
package com.thoughtworks.xstream.converters.extended;

import java.sql.Timestamp;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.testutil.TimeZoneChanger;

import static org.assertj.core.api.Assertions.assertThat;


/**
 * @author Chung-Onn Cheong
 * @author J&ouml;rg Schaible
 */
public class ISO8601SqlTimestampConverterTest {
    private ISO8601SqlTimestampConverter converter;

    @BeforeEach
    protected void setUp() throws Exception {
        converter = new ISO8601SqlTimestampConverter();

        // Ensure that this test always run as if it were in the EST timezone.
        // This prevents failures when running the tests in different zones.
        // Note: 'EST' has no relevance - it was just a randomly chosen zone.
        TimeZoneChanger.change("EST");
    }

    @AfterEach
    protected void tearDown() throws Exception {
        TimeZoneChanger.reset();
    }

    @Test
    public void testISO8601SqlTimestamp() {
        final XStream xs = new XStream();
        xs.registerConverter(converter);

        final long currentTime = System.currentTimeMillis();

        final Timestamp ts1 = new Timestamp(currentTime);
        final String xmlString = xs.toXML(ts1);

        final Timestamp ts2 = xs.<Timestamp>fromXML(xmlString);

        assertThat(ts2).as("ISO Timestamp Converted is not the same ").isEqualTo(ts1);
        assertThat(ts2.getTime() / 1000 * 1000
            + ts2.getNanos() / 1000000).as("Current time not equal to converted timestamp").isEqualTo(currentTime);
    }

    @Test
    public void testISO8601SqlTimestampWith1Milli() {
        final XStream xs = new XStream();
        xs.registerConverter(converter);

        final long currentTime = System.currentTimeMillis() / 1000 * 1000 + 1;

        final Timestamp ts1 = new Timestamp(currentTime);
        final String xmlString = xs.toXML(ts1);

        final Timestamp ts2 = xs.<Timestamp>fromXML(xmlString);

        assertThat(ts2).as("ISO Timestamp Converted is not the same ").isEqualTo(ts1);
        assertThat(ts2.getTime() / 1000 * 1000
            + ts2.getNanos() / 1000000).as("Current time not equal to converted timestamp").isEqualTo(currentTime);
    }

    @Test
    public void testISO8601SqlTimestampWithNanos() {
        final XStream xs = new XStream();
        xs.registerConverter(converter);

        final Timestamp ts1 = new Timestamp(System.currentTimeMillis());
        ts1.setNanos(987654321);
        final String xmlString = xs.toXML(ts1);

        final Timestamp ts2 = xs.<Timestamp>fromXML(xmlString);

        assertThat(ts2).as("ISO Timestamp Converted is not the same ").isEqualTo(ts1);
        assertThat(ts2.getNanos()).as("Nanos are not equal").isEqualTo(ts1.getNanos());
    }

    @Test
    public void testTimestampWithoutFraction() {
        final String isoFormat = "1993-02-14T13:10:30-05:00";
        final Timestamp out = (Timestamp)converter.fromString(isoFormat);
        assertThat(converter.toString(out)).isEqualTo("1993-02-14T13:10:30.000000000-05:00");
    }
}
