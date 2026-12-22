/*
 * Copyright (C) 2006 Joe Walnes.
 * Copyright (C) 2007, 2008, 2009, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 17. June 2006 by Guilherme Silveira
 */
package com.thoughtworks.xstream.persistence;

import java.io.File;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;


/**
 * @author Guilherme Silveira
 */
public class FileStreamStrategyTest {

    private final File baseDir = new File("target/tmp");

    @BeforeEach
    protected void setUp() throws Exception {
        if (baseDir.exists()) {
            clear(baseDir);
        }
        baseDir.mkdirs();
    }

    @AfterEach
    protected void tearDown() throws Exception {
        clear(baseDir);
    }

    private void clear(final File dir) {
        final File[] files = dir.listFiles();
        for (final File file : files) {
            if (file.isFile()) {
                final boolean deleted = file.delete();
                if (!deleted) {
                    throw new RuntimeException("Unable to continue testing: unable to remove file "
                        + file.getAbsolutePath());
                }
            }
        }
        dir.delete();
    }

    @Test
    public void testConcatenatesXmlExtensionWhileGettingAFilename() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        assertThat(strategy.getName("guilherme")).isEqualTo("guilherme.xml");
    }

    @Test
    public void testConcatenatesXmlExtensionWhileExtractingAKey() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        assertThat(strategy.extractKey("guilherme.xml")).isEqualTo("guilherme");
    }

    @Test
    public void testEscapesNonAcceptableCharacterWhileExtractingAKey() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        assertThat(strategy.extractKey("_2e__2e__2f_guilherme.xml")).isEqualTo("../guilherme");
    }

    @Test
    public void testEscapesNonAcceptableCharacterWhileGettingAFilename() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        assertThat(strategy.getName("../guilherme")).isEqualTo("_2e__2e__2f_guilherme.xml");
    }

    @Test
    public void testEscapesUTF8NonAcceptableCharacterWhileGettingAFilename() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        assertThat(strategy.getName("\u5377guilherme")).isEqualTo("_5377_guilherme.xml");
    }

    @Test
    public void testEscapesUTF8NonAcceptableCharacterWhileExtractingAKey() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        assertThat(strategy.extractKey("_5377_guilherme.xml")).isEqualTo("\u5377guilherme");
    }

    @Test
    public void testEscapesUnderlineWhileGettingAFilename() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        assertThat(strategy.getName("_guilherme")).isEqualTo("__guilherme.xml");
    }

    @Test
    public void testEscapesUnderlineWhileExtractingAKey() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        assertThat(strategy.extractKey("__guilherme.xml")).isEqualTo("_guilherme");
    }

    @Test
    public void testEscapesNullKeyWhileGettingAFileName() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        assertThat(strategy.getName(null)).isEqualTo("_0_.xml");
    }

    @Test
    public void testEscapesNullKeyWhileExtractingKey() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        assertThat(strategy.extractKey("_0_.xml")).isNull();
    }

    @Test
    public void testWritesASingleFile() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        final File file = new File(baseDir, "guilherme.xml");
        assertThat(file.exists()).isTrue();
    }

    @Test
    public void testWritesTwoFiles() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        strategy.put("silveira", "anotherCuteString");
        assertThat(new File(baseDir, "guilherme.xml").exists()).isTrue();
        assertThat(new File(baseDir, "silveira.xml").exists()).isTrue();
    }

    @Test
    public void testRemovesAWrittenFile() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        assertThat(new File(baseDir, "guilherme.xml").exists()).isTrue();
        final String aCuteString = strategy.remove("guilherme");
        assertThat(aCuteString).isEqualTo("aCuteString");
        assertThat(new File(baseDir, "guilherme.xml").exists()).isFalse();
    }

    @Test
    public void testRemovesAnInvalidFile() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        final String aCuteString = strategy.remove("guilherme");
        assertThat(aCuteString).isNull();
    }

    @Test
    public void testHasZeroLength() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        assertThat(strategy.size()).isEqualTo(0);
    }

    @Test
    public void testHasOneItem() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        assertThat(strategy.size()).isEqualTo(1);
    }

    @Test
    public void testHasTwoItems() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        strategy.put("silveira", "anotherCuteString");
        assertThat(strategy.size()).isEqualTo(2);
    }

    @Test
    public void testIsNotEmpty() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        assertThat(strategy.size()).as("Map should not be empty").isEqualTo(1);
    }

    @Test
    public void testDoesNotContainKey() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        assertThat(strategy.containsKey("guilherme")).isFalse();
    }

    @Test
    public void testContainsKey() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        assertThat(strategy.containsKey("guilherme")).isTrue();
    }

    @Test
    public void testGetsAFile() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        assertThat(new File(baseDir, "guilherme.xml").exists()).isTrue();
        final String aCuteString = strategy.get("guilherme");
        assertThat(aCuteString).isEqualTo("aCuteString");
    }

    @Test
    public void testGetsAnInvalidFile() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        final String aCuteString = strategy.get("guilherme");
        assertThat(aCuteString).isNull();
    }

    @Test
    public void testRewritesASingleFile() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        final File file = new File(baseDir, "guilherme.xml");
        assertThat(file.exists()).isTrue();
        strategy.put("guilherme", "anotherCuteString");
        assertThat(strategy.get("guilherme")).isEqualTo("anotherCuteString");
    }

    @Test
    public void testIsEmpty() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        assertThat(strategy.size()).as("Map should be empty").isEqualTo(0);
    }

    @Test
    public void testContainsAllItems() {
        final Map<String, String> original = new HashMap<String, String>();
        original.put("guilherme", "aCuteString");
        original.put("silveira", "anotherCuteString");
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        strategy.put("silveira", "anotherCuteString");
        for (final String key : original.keySet()) {
            assertThat(strategy.containsKey(key)).isTrue();
        }
    }

    // actually an acceptance test?
    @Test
    public void testIteratesOverEntryAndChecksItsKeyWithAnotherInstance() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        strategy.put("silveira", "anotherCuteString");
        final FileStreamStrategy<String> built = new FileStreamStrategy<String>(baseDir);
        for (final Iterator<Map.Entry<String, String>> iter = strategy.iterator(); iter.hasNext();) {
            final Map.Entry<String, String> entry = iter.next();
            assertThat(built.containsKey(entry.getKey())).isTrue();
        }
    }

    @Test
    public void testRemovesAnItemThroughIteration() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        strategy.put("silveira", "anotherCuteString");
        for (final Iterator<Map.Entry<String, String>> iter = strategy.iterator(); iter.hasNext();) {
            final Map.Entry<String, String> entry = iter.next();
            if (entry.getKey().equals("guilherme")) {
                iter.remove();
            }
        }
        assertThat(strategy.containsKey("guilherme")).isFalse();
    }

    @Test
    public void testRewritesAFile() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        strategy.put("guilherme", "anotherCuteString");
        assertThat(strategy.get("guilherme")).isEqualTo("anotherCuteString");
    }

    @Test
    public void testPutReturnsTheOldValueWhenRewritingAFile() {
        final FileStreamStrategy<String> strategy = new FileStreamStrategy<String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        assertThat(strategy.put("guilherme", "anotherCuteString")).isEqualTo("aCuteString");
    }

}
