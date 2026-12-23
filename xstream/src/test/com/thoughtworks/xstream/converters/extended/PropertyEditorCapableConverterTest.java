/*
 * Copyright (C) 2007, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 20. September 2007 by Joerg Schaible
 */
package com.thoughtworks.xstream.converters.extended;

import java.beans.PropertyEditorSupport;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.thoughtworks.acceptance.objects.Software;
import com.thoughtworks.xstream.converters.SingleValueConverter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


/**
 * @author J&ouml;rg Schaible
 */
public class PropertyEditorCapableConverterTest {

    public static class SoftwarePropertyEditor extends PropertyEditorSupport {

        @Override
        public String getAsText() {
            final Software software = (Software)getValue();
            return software.vendor + ":" + software.name;
        }

        @Override
        public void setAsText(final String text) throws IllegalArgumentException {
            final int idx = text.indexOf(':');
            setValue(new Software(text.substring(0, idx), text.substring(idx + 1)));
        }

    }

    @Test
    public void testCanBeUsedForCustomTypes() {
        final Software software = new Software("Joe Walnes", "XStream");
        final SingleValueConverter converter = new PropertyEditorCapableConverter(SoftwarePropertyEditor.class,
            Software.class);
        assertThat(converter.canConvert(Software.class)).isTrue();
        assertThat(converter.toString(software)).isEqualTo("Joe Walnes:XStream");
        assertThat(converter.fromString("Joe Walnes:XStream")).isEqualTo(software);
    }

    @Test
    public void testConcurrentConversion() throws InterruptedException {
        final SingleValueConverter converter = new PropertyEditorCapableConverter(SoftwarePropertyEditor.class,
            Software.class);

        final Map<Throwable, String> exceptions = new HashMap<Throwable, String>();
        // JUnit3's getName() is unavailable; the group name is not asserted
        final ThreadGroup tg = new ThreadGroup("testConcurrentConversion") {
            @Override
            public void uncaughtException(final Thread t, final Throwable e) {
                exceptions.put(e, t.getName());
                super.uncaughtException(t, e);
            }
        };

        final Map<String, Software> references = new HashMap<String, Software>();
        final int[] counter = new int[1];
        counter[0] = 0;
        final Thread[] threads = new Thread[10];
        for (int i = 0; i < threads.length; ++i) {
            final String name = "JUnit Thread:" + i;
            references.put(name, new Software("JUnit Thread", Integer.toString(i)));
            threads[i] = new Thread(tg, name) {

                @Override
                public void run() {
                    int i = 0;
                    try {
                        synchronized (this) {
                            notifyAll();
                            wait();
                        }
                        final Software software = references.get(Thread.currentThread().getName());
                        while (i < 1000 && !interrupted()) {
                            final String formatted = converter.toString(software);
                            Thread.yield();
                            assertThat(converter.fromString(formatted)).isEqualTo(software);
                            ++i;
                        }
                    } catch (final InterruptedException e) {
                        fail("Unexpected InterruptedException");
                    }
                    synchronized (counter) {
                        counter[0] += i;
                    }
                }

            };
        }

        for (final Thread thread : threads) {
            synchronized (thread) {
                thread.start();
                thread.wait();
            }
        }

        for (final Thread thread : threads) {
            synchronized (thread) {
                thread.notifyAll();
            }
        }

        Thread.sleep(1000);

        for (final Thread thread : threads) {
            thread.interrupt();
        }
        for (final Thread thread : threads) {
            synchronized (thread) {
                thread.join();
            }
        }

        assertThat(exceptions.size()).as("Exceptions have been thrown: " + exceptions).isEqualTo(0);
        assertThat(counter[0] >= threads.length).as("Each thread should have made at least 1 conversion").isTrue();
    }

}
