/*
 * Copyright (C) 2006 Joe Walnes.
 * Copyright (C) 2006, 2007, 2009, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 04. June 2006 by Joe Walnes
 */
package com.thoughtworks.xstream.io.binary;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


public class TokenTest {

    private Token.Formatter tokenFormatter;
    private ByteArrayOutputStream buffer;
    private DataOutput out;

    @BeforeEach
    protected void setUp() throws Exception {
        tokenFormatter = new Token.Formatter();
        buffer = new ByteArrayOutputStream();
        out = new DataOutputStream(buffer);
    }

    @Test
    public void testDoesNotSupportNegativeIds() {
        final Token.StartNode token = new Token.StartNode(-5);
        try {
            writeOneToken(token);
            fail("Expected exception");
        } catch (final IOException expectedException) {
            // expected exception
        }
    }

    @Test
    public void testUsesOneExtraByteForIdsThatCanBeRepresentedAsByte() throws IOException {
        final Token.StartNode token = new Token.StartNode(255);
        writeOneToken(token);
        assertThat(buffer.size()).isEqualTo(2); // One byte already written for token type.
        assertThat(readOneToken()).isEqualTo(token);
    }

    @Test
    public void testUsesTwoExtraBytesForIdsThatCanBeRepresentedAsShort() throws IOException {
        final Token.StartNode token = new Token.StartNode(30000);
        writeOneToken(token);
        assertThat(buffer.size()).isEqualTo(3); // One byte already written for token type.
        assertThat(readOneToken()).isEqualTo(token);
    }

    @Test
    public void testUsesFourExtraBytesForIdsThatCanBeRepresentedAsShort() throws IOException {
        final Token.StartNode token = new Token.StartNode(Integer.MAX_VALUE);
        writeOneToken(token);
        assertThat(buffer.size()).isEqualTo(5); // One byte already written for token type.
        assertThat(readOneToken()).isEqualTo(token);
    }

    @Test
    public void testUsesEightExtraBytesForIdsThatCanBeRepresentedAsLong() throws IOException {
        final Token.StartNode token = new Token.StartNode(324234325543L);
        writeOneToken(token);
        assertThat(buffer.size()).isEqualTo(9); // One byte already written for token type.
        assertThat(readOneToken()).isEqualTo(token);
    }

    @Test
    public void testUsesOneExtraByteForUtf8StringsWith1ByteCharacters() throws IOException {
        final Token.Value token = new Token.Value("12345");
        writeOneToken(token);
        assertThat(buffer.size()).isEqualTo(8); // One byte already written for token type and two for the length.
        assertThat(readOneToken()).isEqualTo(token);
    }

    @Test
    public void testUsesOneExtraByteForUtf8StringsWith2ByteCharacters() throws IOException {
        final Token.Value token = new Token.Value("\u0391\u03b8\u03ae\u03bd\u03b1"); // Athens
        writeOneToken(token);
        assertThat(buffer.size()).isEqualTo(13); // One byte already written for token type and two for the length.
        assertThat(readOneToken()).isEqualTo(token);
    }

    @Test
    public void testUsesIdForStringsWithMoreThen64KBytes() throws IOException {
        final StringBuffer builder = new StringBuffer();
        for (int i = 0; i++ < 8000;) {
            builder.append("\u0391\u03b8\u03ae\u03bd\u03b1"); // Athens
        }
        final String string = builder.toString();
        assertThat(string.length()).isEqualTo(40000); // 5 chars, but each char 2 bytes in UTF-8
        final Token.Value token = new Token.Value(string);
        writeOneToken(token);
        assertThat(buffer.size()).isEqualTo(80014); // > 65k
        assertThat(readOneToken()).isEqualTo(token);
    }

    private Token readOneToken() throws IOException {
        return tokenFormatter.read(new DataInputStream(new ByteArrayInputStream(buffer.toByteArray())));
    }

    private void writeOneToken(final Token token) throws IOException {
        tokenFormatter.write(out, token);
    }

}
