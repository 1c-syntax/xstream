/*
 * Copyright (C) 2026 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 */
package com.thoughtworks.xstream.io.xml;

import java.io.IOException;
import java.io.Writer;
import java.util.ArrayDeque;
import java.util.Deque;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

/**
 * Minimal indenting SAX ContentHandler replacing the abandoned com.megginson.sax.DataWriter
 * (com.megginson.sax:xml-writer:0.2, test scope, jar dated 2000). Reproduces its output
 * byte-for-byte for the events fired by {@link SaxWriter} in {@link SaxWriterTest}: XML
 * declaration with a blank line on startDocument, newline plus indentation before nested
 * elements and before end elements that directly follow another element, newline after a
 * top-level end element and at endDocument.
 */
final class IndentingDataWriter extends DefaultHandler {

    private static final Object SEEN_NOTHING = new Object();
    private static final Object SEEN_ELEMENT = new Object();
    private static final Object SEEN_DATA = new Object();

    private final Writer writer;
    private final Deque<Object> stateStack = new ArrayDeque<>();
    private Object state = SEEN_NOTHING;
    private int indentStep;
    private int depth;
    private int elementLevel;

    IndentingDataWriter(final Writer writer) {
        this.writer = writer;
    }

    void setIndentStep(final int indentStep) {
        this.indentStep = indentStep;
    }

    @Override
    public void startDocument() throws SAXException {
        write("<?xml version=\"1.0\" standalone=\"yes\"?>\n\n");
    }

    @Override
    public void endDocument() throws SAXException {
        write('\n');
        try {
            writer.flush();
        } catch (final IOException e) {
            throw new SAXException(e);
        }
    }

    @Override
    public void startElement(final String uri, final String localName, final String qName, final Attributes attributes)
            throws SAXException {
        stateStack.push(SEEN_ELEMENT);
        state = SEEN_NOTHING;
        if (depth > 0) {
            write('\n');
        }
        indent();
        write('<');
        write(qName);
        write('>');
        depth++;
        elementLevel++;
    }

    @Override
    public void endElement(final String uri, final String localName, final String qName) throws SAXException {
        depth--;
        if (state == SEEN_ELEMENT) {
            write('\n');
            indent();
        }
        write("</");
        write(qName);
        write('>');
        if (elementLevel == 1) {
            write('\n');
        }
        elementLevel--;
        state = stateStack.pop();
    }

    @Override
    public void characters(final char[] ch, final int start, final int length) throws SAXException {
        state = SEEN_DATA;
        for (int i = start; i < start + length; i++) {
            switch (ch[i]) {
            case '&':
                write("&amp;");
                break;
            case '<':
                write("&lt;");
                break;
            case '>':
                write("&gt;");
                break;
            default:
                write(ch[i]);
            }
        }
    }

    private void indent() throws SAXException {
        final int count = indentStep * depth;
        for (int i = 0; i < count; i++) {
            write(' ');
        }
    }

    private void write(final char c) throws SAXException {
        try {
            writer.write(c);
        } catch (final IOException e) {
            throw new SAXException(e);
        }
    }

    private void write(final String s) throws SAXException {
        try {
            writer.write(s);
        } catch (final IOException e) {
            throw new SAXException(e);
        }
    }
}
