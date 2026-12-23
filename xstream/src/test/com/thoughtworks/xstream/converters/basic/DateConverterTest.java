/*
 * Copyright (C) 2004, 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2008, 2009, 2012, 2014, 2015, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 22. February 2004 by Joe Walnes
 */
package com.thoughtworks.xstream.converters.basic;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.converters.ConversionException;
import com.thoughtworks.xstream.core.JVM;
import com.thoughtworks.xstream.testutil.TimeZoneChanger;

import static org.assertj.core.api.Assertions.assertThat;


public class DateConverterTest {

    private DateConverter converter = new DateConverter();

    @BeforeEach
    protected void setUp() throws Exception {

        // Ensure that this test always run as if it were in the IST timezone.
        // This prevents failures when running the tests in different zones.
        // Note: 'IST' has no relevance - it was just a randomly chosen zone
        // without daylight saving.
        TimeZoneChanger.change("IST");
    }

    @AfterEach
    protected void tearDown() throws Exception {
        TimeZoneChanger.reset();
    }

    @Test
    public void testRetainsDetailDownToMillisecondLevel() {
        // setup
        final Date in = new Date();

        // execute
        final String text = converter.toString(in);
        final Date out = (Date)converter.fromString(text);

        // verify
        assertThat(out).isEqualTo(in);
        assertThat(out.toString()).isEqualTo(in.toString());
        assertThat(out.getTime()).isEqualTo(in.getTime());
    }

    @Test
    public void testUnmarshalsOldXStreamDatesThatLackMillisecond() {
        converter = new DateConverter((TimeZone)null); // use default TZ
        final Date expected = (Date)converter.fromString("2004-02-22 15:16:04.0 EST");

        assertThat(converter.fromString("2004-02-22 15:16:04.0 EST")).isEqualTo(expected);
        assertThat(converter.fromString("2004-02-22 15:16:04 EST")).isEqualTo(expected);
        assertThat(converter.fromString("2004-02-22 15:16:04EST")).isEqualTo(expected);

        TimeZone.setDefault(TimeZone.getTimeZone("EST")); // Need correct local time, no TZ info in string
        assertThat(converter.fromString("2004-02-22 15:16:04.0 PM")).isEqualTo(expected);
        assertThat(converter.fromString("2004-02-22 15:16:04PM")).isEqualTo(expected);
    }

    @Test
    public void testUnmarshalsDatesWithDifferentTimeZones() {
        converter = new DateConverter(true); // Needed by JDK 5 running on Codehaus' Bamboo installation
        final Date expected = (Date)converter.fromString("2004-02-22 15:16:04.0 EST");

        assertThat(converter.fromString("2004-02-22 15:16:04.0 EST")).isEqualTo(expected);
        assertThat(converter.fromString("2004-02-22 15:16:04.0 GMT-05:00")).isEqualTo(expected);
        assertThat(converter.fromString("2004-02-22 20:16:04.0 UTC")).isEqualTo(expected);
        assertThat(converter.fromString("2004-02-23 01:46:04.0 IST")).isEqualTo(expected);
        assertThat(converter.fromString("2004-02-23 01:46:04.0 GMT+05:30")).isEqualTo(expected);

        if (JVM.canParseISO8601TimeZoneInDateFormat()) {
            // W3C subset of ISO 8601 date time representations
            assertThat(converter.fromString("2004-02-22T15:16:04-05:00")).isEqualTo(expected);
            assertThat(converter.fromString("2004-02-22T20:16:04Z")).isEqualTo(expected);
            assertThat(converter.fromString("2004-02-22T20:16:04.0Z")).isEqualTo(expected);
            expected.setTime(expected.getTime() - 4000);
            assertThat(converter.fromString("2004-02-22T15:16-05:00")).isEqualTo(expected);
        }
    }

    @Test
    public void testUnmarshalsDateWithDifferentDefaultTimeZones() throws ParseException {
        converter = new DateConverter((TimeZone)null); // use default TZ
        final Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2004, Calendar.FEBRUARY, 23, 1, 46, 4);
        final Date date = cal.getTime();
        final String strIST = converter.toString(date);
        assertThat(strIST).isEqualTo("2004-02-23 01:46:04.0 IST");
        // select arbitrary TZ
        TimeZone.setDefault(TimeZone.getTimeZone("EST"));
        // compare parsed date with JDK implementation
        Date dateRetrieved = (Date)converter.fromString(strIST);
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S z");
        Date simpleDate = f.parse(strIST);
        assertThat(dateRetrieved).isEqualTo(simpleDate);
        // DateConverter does not get influenced by change of current TZ ...
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Berlin"));
        dateRetrieved = (Date)converter.fromString(strIST);
        assertThat(dateRetrieved).isEqualTo(simpleDate);
        // ... as well as the SimpleDateFormat
        f = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S z");
        simpleDate = f.parse(strIST);
        assertThat(dateRetrieved).isEqualTo(simpleDate);
        assertThat(f.parse("2004-02-22 20:16:04.0 UTC")).isEqualTo(date);
        // 'date' was created for IST time zone, so let parser return in IST
        f.setTimeZone(TimeZone.getTimeZone("IST"));
        simpleDate = f.parse(strIST);
        assertThat(simpleDate).isEqualTo(date);
        assertThat(f.parse("2004-02-22 20:16:04.0 UTC")).isEqualTo(date);
    }

    @Test
    public void testIsThreadSafe() throws InterruptedException {
        final List<String> results = Collections.synchronizedList(new ArrayList<String>());
        final DateConverter converter = new DateConverter();
        final Object monitor = new Object();
        final int numberOfCallsPerThread = 20;
        final int numberOfThreads = 20;

        // spawn some concurrent threads, that hammer the converter
        final Runnable runnable = new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < numberOfCallsPerThread; i++) {
                    try {
                        converter.fromString("2004-02-22 15:16:04.0 EST");
                        results.add("PASS");
                    } catch (final ConversionException e) {
                        results.add("FAIL");
                    } finally {
                        synchronized (monitor) {
                            monitor.notifyAll();
                        }
                    }
                }
            }
        };
        for (int i = 0; i < numberOfThreads; i++) {
            new Thread(runnable).start();
        }

        // wait for all results
        while (results.size() < numberOfThreads * numberOfCallsPerThread) {
            synchronized (monitor) {
                monitor.wait(100);
            }
        }

        assertThat(results.contains("PASS")).as("Nothing suceeded").isTrue();
        assertThat(results.contains("FAIL")).as("At least one attempt failed").isFalse();
    }

    @Test
    public void testDatesInNonLenientMode() {
        final String[] dateFormats = new String[]{"yyyyMMdd", "yyyy-MM-dd'T'HH:mm:ss'Z'", "yyyy-MM-dd"};
        converter = new DateConverter("yyyy-MM-dd'T'HH:mm:ss.S'Z'", dateFormats);
        final Date expected = (Date)converter.fromString("2004-02-22T15:16:04.0Z");
        assertThat(converter.fromString("2004-02-22T15:16:04Z")).isEqualTo(expected);
    }

    @Test
    public void testDatesInLenientMode() {
        converter = new DateConverter("yyyy-MM-dd HH:mm:ss.S z", new String[0], true);
        final Date expected = (Date)converter.fromString("2004-02-22 15:16:04.0 IST");
        assertThat(converter.fromString("2004-02-21 39:16:04.0 IST")).isEqualTo(expected);
    }

    @Test
    public void testDatesIn70sInTimeZoneGMT() throws ParseException {
        converter = new DateConverter((TimeZone)null); // use default TZ

        final String pattern = "yyyy-MM-dd HH:mm:ss.S z";
        final SimpleDateFormat format;

        format = new SimpleDateFormat(pattern, Locale.UK);
        format.setTimeZone(TimeZone.getTimeZone("GMT"));

        final String[] expected = new String[]{
            "1970-01-01 11:20:34.0 GMT", "1971-01-01 11:20:34.0 GMT", "1972-01-01 11:20:34.0 GMT",
            "1973-01-01 11:20:34.0 GMT", "1974-01-01 11:20:34.0 GMT",};

        final String[] actual = new String[expected.length];
        for (int i = 0; i < actual.length; i++) {
            final String converted = converter.toString(format.parseObject(expected[i]));
            // Note, XStream's string representation of the date is in IST
            actual[i] = format.format(converter.fromString(converted));
        }

        assertThat(Arrays.asList(actual).toString()).isEqualTo(Arrays.asList(expected).toString());
    }

    @Test
    public void testDatesWithAmbiguous3LetterTimeZones() {
        TimeZone.setDefault(TimeZone.getTimeZone("Australia/Brisbane")); // EST also used e.g. for America/Toronto
        final Date expected = new Date(0);
        assertThat(converter.fromString(converter.toString(expected))).isEqualTo(expected);
    }

    @Test
    public void testDatesWithEpoche() {
        final Calendar cal = Calendar.getInstance();
        cal.setTimeZone(TimeZone.getTimeZone("UTC"));
        assertThat(cal.get(Calendar.ERA)).isEqualTo(GregorianCalendar.AD);
        cal.clear();
        cal.set(1, Calendar.JANUARY, 1);
        cal.add(Calendar.MILLISECOND, -1);
        final Date date = cal.getTime();
        assertThat(converter.toString(date)).isEqualTo("0001-12-31 BC 23:59:59.999 UTC");
        assertThat(converter.fromString("0001-12-31 BC 23:59:59.999 UTC")).isEqualTo(date);
        cal.add(Calendar.MILLISECOND, 1);
        assertThat(converter.fromString("0001-01-01 AD 00:00:00.000 UTC")).isEqualTo(cal.getTime());
    }

    @Test
    public void testDatesWithEnglishLocaleOfDefault() {
        converter = new DateConverter(null, "EEEE, dd MMMM yyyy z", null, Locale.ENGLISH, TimeZone.getTimeZone("UTC"),
            false);
        final Calendar cal = Calendar.getInstance();
        cal.setTimeZone(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2000, Calendar.JANUARY, 1);
        final Date date = cal.getTime();
        assertThat(converter.toString(date)).isEqualTo("Saturday, 01 January 2000 UTC");
        assertThat(converter.fromString("Saturday, 01 January 2000 UTC")).isEqualTo(date);
    }

    @Test
    public void testDatesWithGermanLocale() {
        converter = new DateConverter(null, "EEEE, dd MMMM yyyy z", null, Locale.GERMAN, TimeZone.getTimeZone("UTC"),
            false);
        final Calendar cal = Calendar.getInstance();
        cal.setTimeZone(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2000, Calendar.JANUARY, 1);
        final Date date = cal.getTime();
        assertThat(converter.toString(date)).isEqualTo("Samstag, 01 Januar 2000 UTC");
        assertThat(converter.fromString("Samstag, 01 Januar 2000 UTC")).isEqualTo(date);
    }
}
