/*
 * Copyright (C) 2008, 2009, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 21. November 2008 by Joerg Schaible
 */
package com.thoughtworks.xstream.persistence;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;


/**
 * @author J&ouml;rg Schaible
 * @author Guilherme Silveira
 */
public class FilePersistenceStrategyTest {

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
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        assertThat(strategy.getName("guilherme")).isEqualTo("string@guilherme.xml");
    }

    @Test
    public void testConcatenatesXmlExtensionWhileExtractingAKey() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        assertThat(strategy.extractKey("string@guilherme.xml")).isEqualTo("guilherme");
    }

    @Test
    public void testEscapesNonAcceptableCharacterWhileExtractingAKey() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        assertThat(strategy.extractKey("string@..%2Fguilherme.xml")).isEqualTo("../guilherme");
    }

    @Test
    public void testEscapesNonAcceptableCharacterWhileGettingAFilename() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        assertThat(strategy.getName("../guilherme")).isEqualTo("string@..%2Fguilherme.xml");
    }

    @Test
    public void testEscapesUTF8NonAcceptableCharacterWhileGettingAFilename() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        assertThat(strategy.getName("\u5377guilherme")).isEqualTo("string@\u5377guilherme.xml");
    }

    @Test
    public void testEscapesUTF8NonAcceptableCharacterWhileExtractingAKey() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        assertThat(strategy.extractKey("string@\u5377guilherme.xml")).isEqualTo("\u5377guilherme");
    }

    @Test
    public void testEscapesPercentageWhileGettingAFilename() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        assertThat(strategy.getName("%guilherme")).isEqualTo("string@%25guilherme.xml");
    }

    @Test
    public void testEscapesPercentageWhileExtractingAKey() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        assertThat(strategy.extractKey("string@%25guilherme.xml")).isEqualTo("%guilherme");
    }

    @Test
    public void testEscapesNullKeyWhileGettingAFileName() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        assertThat(strategy.getName(null)).isEqualTo("null@null.xml");
    }

    @Test
    public void testRestoresTypeOfKey() throws MalformedURLException {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        // extractKey's static type is K=String but it returns a URL at runtime (the
        // strategy casts the converter result unchecked); cast to Object so that no
        // checkcast to String is emitted, exactly like the former junit3
        // assertEquals(Object, Object) comparison
        assertThat((Object) strategy.extractKey(
            "url@http%3A%2F%2Fxstream.codehaus.org.xml")).isEqualTo(new URL("http://xstream.codehaus.org"));
    }

    @Test
    public void testEscapesNullKeyWhileExtractingKey() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        assertThat(strategy.extractKey("null@null.xml")).isNull();
    }

    @Test
    public void testWritesASingleFile() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        final File file = new File(baseDir, "string@guilherme.xml");
        assertThat(file.isFile()).isTrue();
    }

    @Test
    public void testWritesTwoFiles() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        strategy.put("silveira", "anotherCuteString");
        assertThat(new File(baseDir, "string@guilherme.xml").isFile()).isTrue();
        assertThat(new File(baseDir, "string@silveira.xml").isFile()).isTrue();
    }

    @Test
    public void testRemovesAWrittenFile() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        assertThat(new File(baseDir, "string@guilherme.xml").isFile()).isTrue();
        final String aCuteString = strategy.remove("guilherme");
        assertThat(aCuteString).isEqualTo("aCuteString");
        assertThat(new File(baseDir, "string@guilherme.xml").exists()).isFalse();
    }

    @Test
    public void testRemovesAnInvalidFile() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        final String aCuteString = strategy.remove("guilherme");
        assertThat(aCuteString).isNull();
    }

    @Test
    public void testHasZeroLength() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        assertThat(strategy.size()).isEqualTo(0);
    }

    @Test
    public void testHasOneItem() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        assertThat(strategy.size()).isEqualTo(1);
    }

    @Test
    public void testHasTwoItems() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        strategy.put("silveira", "anotherCuteString");
        assertThat(strategy.size()).isEqualTo(2);
    }

    @Test
    public void testIsNotEmpty() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        assertThat(strategy.size()).as("Map should not be empty").isEqualTo(1);
    }

    @Test
    public void testDoesNotContainKey() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        assertThat(strategy.containsKey("guilherme")).isFalse();
    }

    @Test
    public void testContainsKey() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        assertThat(strategy.containsKey("guilherme")).isTrue();
    }

    @Test
    public void testGetsAFile() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        assertThat(new File(baseDir, "string@guilherme.xml").isFile()).isTrue();
        final String aCuteString = strategy.get("guilherme");
        assertThat(aCuteString).isEqualTo("aCuteString");
    }

    @Test
    public void testGetsAnInvalidFile() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        final String aCuteString = strategy.get("guilherme");
        assertThat(aCuteString).isNull();
    }

    @Test
    public void testRewritesASingleFile() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        final File file = new File(baseDir, "string@guilherme.xml");
        assertThat(file.isFile()).isTrue();
        strategy.put("guilherme", "anotherCuteString");
        assertThat(strategy.get("guilherme")).isEqualTo("anotherCuteString");
    }

    @Test
    public void testIsEmpty() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        assertThat(strategy.size()).as("Map should be empty").isEqualTo(0);
    }

    @Test
    public void testContainsAllItems() {
        final Map<String, String> original = new HashMap<String, String>();
        original.put("guilherme", "aCuteString");
        original.put("silveira", "anotherCuteString");
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        strategy.put("silveira", "anotherCuteString");
        for (final String key : original.keySet()) {
            assertThat(strategy.containsKey(key)).isTrue();
        }
    }

    @Test
    public void testIteratesOverEntryAndChecksItsKeyWithAnotherInstance() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        strategy.put("silveira", "anotherCuteString");
        final FilePersistenceStrategy<String, String> built = new FilePersistenceStrategy<String, String>(baseDir);
        for (final Iterator<Map.Entry<String, String>> iter = strategy.iterator(); iter.hasNext();) {
            final Map.Entry<String, String> entry = iter.next();
            assertThat(built.containsKey(entry.getKey())).isTrue();
        }
    }

    @Test
    public void testRemovesAnItemThroughIteration() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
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
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        strategy.put("guilherme", "anotherCuteString");
        assertThat(strategy.get("guilherme")).isEqualTo("anotherCuteString");
    }

    @Test
    public void testPutReturnsTheOldValueWhenRewritingAFile() {
        final FilePersistenceStrategy<String, String> strategy = new FilePersistenceStrategy<String, String>(baseDir);
        strategy.put("guilherme", "aCuteString");
        assertThat(strategy.put("guilherme", "anotherCuteString")).isEqualTo("aCuteString");
    }

}
