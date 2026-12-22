/*
 * Copyright (C) 2005, 2006 Joe Walnes.
 * Copyright (C) 2006, 2007, 2008, 2009, 2018, 2019, 2020 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 09. December 2005 by Joe Walnes
 */
package com.thoughtworks.acceptance;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;

import org.junit.jupiter.api.Test;

import com.thoughtworks.acceptance.objects.Software;
import com.thoughtworks.acceptance.objects.StandardObject;
import com.thoughtworks.xstream.MarshallingStrategy;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.converters.ConversionException;
import com.thoughtworks.xstream.converters.ConverterLookup;
import com.thoughtworks.xstream.converters.DataHolder;
import com.thoughtworks.xstream.core.ReferenceByIdMarshaller;
import com.thoughtworks.xstream.core.ReferenceByIdUnmarshaller;
import com.thoughtworks.xstream.core.util.DefaultDriver;
import com.thoughtworks.xstream.io.HierarchicalStreamReader;
import com.thoughtworks.xstream.io.HierarchicalStreamWriter;
import com.thoughtworks.xstream.io.xml.PrettyPrintWriter;
import com.thoughtworks.xstream.mapper.Mapper;
import com.thoughtworks.xstream.testutil.CallLog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


public class MultipleObjectsInOneStreamTest extends AbstractAcceptanceTest {

    public static class Person extends StandardObject {
        private static final long serialVersionUID = 200412L;
        @SuppressWarnings("unused")
        private final String firstName;
        @SuppressWarnings("unused")
        private final String lastName;
        private Person secretary;

        public Person(final String firstName, final String lastName) {
            this.firstName = firstName;
            this.lastName = lastName;
        }

    }

    @Test
    public void testReadAndWriteMultipleObjectsInOneStream() {
        xstream.alias("person", Person.class);
        final StringWriter buffer = new StringWriter();

        // serialize
        final HierarchicalStreamWriter writer = new PrettyPrintWriter(buffer);
        writer.startNode("people");
        xstream.marshal(new Person("Postman", "Pat"), writer);
        xstream.marshal(new Person("Bob", "Builder"), writer);
        xstream.marshal(new Person("Tinky", "Winky"), writer);
        writer.endNode();
        writer.close();

        assertThat(buffer.toString()).isEqualTo(""
            + "<people>\n"
            + "  <person>\n"
            + "    <firstName>Postman</firstName>\n"
            + "    <lastName>Pat</lastName>\n"
            + "  </person>\n"
            + "  <person>\n"
            + "    <firstName>Bob</firstName>\n"
            + "    <lastName>Builder</lastName>\n"
            + "  </person>\n"
            + "  <person>\n"
            + "    <firstName>Tinky</firstName>\n"
            + "    <lastName>Winky</lastName>\n"
            + "  </person>\n"
            + "</people>");

        // deserialize
        final HierarchicalStreamReader reader = DefaultDriver
            .create()
            .createReader(new StringReader(buffer.toString()));

        assertThat(reader.hasMoreChildren()).as("should be another object to read (1)").isTrue();
        reader.moveDown();
        assertThat(xstream.<Person>unmarshal(reader)).isEqualTo(new Person("Postman", "Pat"));
        reader.moveUp();

        assertThat(reader.hasMoreChildren()).as("should be another object to read (2)").isTrue();
        reader.moveDown();
        assertThat(xstream.<Person>unmarshal(reader)).isEqualTo(new Person("Bob", "Builder"));
        reader.moveUp();

        assertThat(reader.hasMoreChildren()).as("should be another object to read (3)").isTrue();
        reader.moveDown();
        assertThat(xstream.<Person>unmarshal(reader)).isEqualTo(new Person("Tinky", "Winky"));
        reader.moveUp();

        assertThat(reader.hasMoreChildren()).as("should be no more objects").isFalse();
        reader.close();
    }

    @Test
    public void testDrivenThroughObjectStream() throws IOException, ClassNotFoundException {
        final Writer writer = new StringWriter();
        xstream.alias("software", Software.class);

        final ObjectOutputStream oos = xstream.createObjectOutputStream(writer);
        oos.writeInt(123);
        oos.writeObject("hello");
        oos.writeObject(new Software("tw", "xs"));
        oos.writeObject(null);
        oos.close();

        final String expectedXml = ""
            + "<object-stream>\n"
            + "  <int>123</int>\n"
            + "  <string>hello</string>\n"
            + "  <software>\n"
            + "    <vendor>tw</vendor>\n"
            + "    <name>xs</name>\n"
            + "  </software>\n"
            + "  <null/>\n"
            + "</object-stream>";

        assertThat(writer.toString()).isEqualTo(expectedXml);

        final ObjectInputStream ois = xstream.createObjectInputStream(new StringReader(writer.toString()));
        assertThat(ois.readInt()).isEqualTo(123);
        assertThat(ois.readObject()).isEqualTo("hello");
        assertThat(ois.readObject()).isEqualTo(new Software("tw", "xs"));
        assertThat(ois.readObject()).isNull();

        try {
            ois.readObject(); // As far as I can see this is the only clue the
                              // ObjectInputStream gives that it's done.
            fail("Expected EOFException");
        } catch (final EOFException expectedException) {
            // good
        }

        ois.close();
    }

    @Test
    public void testDrivenThroughCompressedObjectStream() throws IOException, ClassNotFoundException {
        final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        final Writer writer = new OutputStreamWriter(new DeflaterOutputStream(baos, new Deflater(
            Deflater.BEST_COMPRESSION)), "UTF-8");
        xstream.alias("software", Software.class);

        final ObjectOutputStream oos = xstream.createObjectOutputStream(writer);
        oos.writeInt(123);
        oos.writeObject("hello");
        oos.writeObject(new Software("tw", "xs"));
        oos.flush();
        oos.close();

        final byte[] data = baos.toByteArray();
        assertThat(data.length > 2).as("Too less data: " + data.length).isTrue();

        final ObjectInputStream ois = xstream
            .createObjectInputStream(new InputStreamReader(new InflaterInputStream(new ByteArrayInputStream(data),
                new Inflater()), "UTF-8"));
        assertThat(ois.readInt()).isEqualTo(123);
        assertThat(ois.readObject()).isEqualTo("hello");
        assertThat(ois.readObject()).isEqualTo(new Software("tw", "xs"));

        try {
            ois.readObject(); // As far as I can see this is the only clue the
                              // ObjectInputStream gives that it's done.
            fail("Expected EOFException");
        } catch (final EOFException expectedException) {
            // good
        }

        ois.close();
    }

    @Test
    public void testFailSafeDeserialization() throws IOException, ClassNotFoundException {
        final String xml = ""
            + "<object-stream>\n"
            + "  <string>top</string>\n"
            + "  <list>\n"
            + "    <string>first</string>\n"
            + "    <int-array>\n"
            + "      <int>1</int>\n"
            + "      <int>invalid</int>\n" // deserialization will fail here
            + "      <int>3</int>\n"
            + "    </int-array>\n"
            + "    <string>last</string>\n"
            + "  </list>\n"
            + "  <string>bottom</string>\n"
            + "</object-stream>";

        @SuppressWarnings("resource")
        final HierarchicalStreamReader reader = DefaultDriver.create().createReader(new StringReader(xml));
        final ObjectInputStream ois = xstream.createObjectInputStream(reader);
        final int level = reader.getLevel();
        assertThat(level).isEqualTo(1);
        assertThat(ois.readObject()).isEqualTo("top");
        try {
            ois.readObject();
            fail("Thrown " + ConversionException.class.getName() + " expected");
        } catch (final ConversionException e) {
            assertThat(reader.getLevel()).isEqualTo(4);
            do {
                reader.moveUp();
            } while (level != reader.getLevel());
        }
        assertThat(ois.readObject()).isEqualTo("bottom");
        ois.close();
    }

    @Test
    public void testObjectOutputStreamPropagatesCloseAndFlushEvents() throws IOException {
        // setup
        final CallLog log = new CallLog();
        @SuppressWarnings("resource")
        final Writer loggingWriter = new Writer() {
            @Override
            public void close() {
                log.actual("close");
            }

            @Override
            public void flush() {
                log.actual("flush");
            }

            @Override
            public void write(final char cbuf[], final int off, final int len) {
                // don't care about this
            }
        };

        // expectations
        log.expect("flush"); // TWO flushes are currently caused. Only one is needed, but
                             // this is no big deal.
        log.expect("flush");
        log.expect("close");

        // execute
        final ObjectOutputStream objectOutputStream = xstream.createObjectOutputStream(loggingWriter);
        objectOutputStream.flush();
        objectOutputStream.close();

        // verify
        log.verify();
    }

    @Test
    public void testObjectInputStreamPropagatesCloseEvent() throws IOException {
        // setup
        final CallLog log = new CallLog();
        final Reader loggingReader = new StringReader("<int>1</int>") {
            @Override
            public void close() {
                log.actual("close");
            }
        };

        // expectations
        log.expect("close");

        // execute
        final ObjectInputStream objectInputStream = xstream.createObjectInputStream(loggingReader);
        objectInputStream.close();

        // verify
        log.verify();
    }

    @Test
    public void testCanFilterProcessedChildren() throws Exception {
        final String xml = "" //
            + "<root>\n"
            + "  <int>5</int>\n"
            + "  <string>Huey</string>\n"
            + "  <cheese>gouda</cheese>\n"
            + "  <string>Dewey</string>\n"
            + "  <string>Louie</string>\n"
            + "  <boolean>true</boolean>\n"
            + "</root>";

        xstream = new XStream(createDriver()) {
            @Override
            public <T> T unmarshal(final HierarchicalStreamReader reader, final T root, final DataHolder dataHolder) {
                return "string".equals(reader.getNodeName()) ? super.unmarshal(reader, root, dataHolder) : null;
            };
        };
        setupSecurity(xstream);

        try (final ObjectInputStream ois = xstream.createObjectInputStream(new StringReader(xml))) {
            assertThat(ois.readObject()).isNull();
            assertThat(ois.readObject()).isEqualTo("Huey");
            assertThat(ois.readObject()).isNull();
            assertThat(ois.readObject()).isEqualTo("Dewey");
            assertThat(ois.readObject()).isEqualTo("Louie");
            assertThat(ois.readObject()).isNull();

            try {
                ois.readObject();
                fail("Expected EOFException");
            } catch (final EOFException expectedException) {
                // good
            }
        }
    }

    @Test
    public void testByDefaultDoesNotPreserveReferencesAcrossDifferentObjectsInStream() throws Exception {
        xstream.alias("person", Person.class);

        // Setup initial data: two object, one referencing another...
        Person alice = new Person("Alice", "Thing");
        Person jane = new Person("Jane", "Blah");
        jane.secretary = alice;

        // Serialize the two individual objects.
        final StringWriter writer = new StringWriter();
        final ObjectOutputStream out = xstream.createObjectOutputStream(writer);
        out.writeObject(alice);
        out.writeObject(jane);
        out.close();

        // Deserialize the two objects.
        final ObjectInputStream in = xstream.createObjectInputStream(new StringReader(writer.toString()));
        alice = (Person)in.readObject();
        jane = (Person)in.readObject();
        in.close();

        assertThat(jane.secretary).isNotSameAs(alice); // NOT SAME
    }

    static class ReusingReferenceByIdMarshallingStrategy implements MarshallingStrategy {

        private ReferenceByIdMarshaller marshaller;
        private ReferenceByIdUnmarshaller unmarshaller;

        @Override
        public void marshal(final HierarchicalStreamWriter writer, final Object obj,
                final ConverterLookup converterLookup, final Mapper mapper, final DataHolder dataHolder) {
            if (marshaller == null) {
                marshaller = new ReferenceByIdMarshaller(writer, converterLookup, mapper);
            }
            marshaller.start(obj, dataHolder);
        }

        @Override
        public Object unmarshal(final Object root, final HierarchicalStreamReader reader, final DataHolder dataHolder,
                final ConverterLookup converterLookup, final Mapper mapper) {
            if (unmarshaller == null) {
                unmarshaller = new ReferenceByIdUnmarshaller(root, reader, converterLookup, mapper);
            }
            return unmarshaller.start(dataHolder);
        }
    }

    @Test
    public void testSupportsOptionToPreserveReferencesAcrossDifferentObjectsInStream() throws Exception {
        xstream.alias("person", Person.class);
        xstream.setMarshallingStrategy(new ReusingReferenceByIdMarshallingStrategy());

        // Setup initial data: two object, one referencing another...
        Person alice = new Person("Alice", "Thing");
        Person jane = new Person("Jane", "Blah");
        jane.secretary = alice;

        // Serialize the two individual objects.
        final StringWriter writer = new StringWriter();
        final ObjectOutputStream out = xstream.createObjectOutputStream(writer);
        out.writeObject(alice);
        out.writeObject(jane);
        out.close();

        // Deserialize the two objects.
        final ObjectInputStream in = xstream.createObjectInputStream(new StringReader(writer.toString()));
        alice = (Person)in.readObject();
        jane = (Person)in.readObject();
        in.close();

        assertThat(jane.secretary).isSameAs(alice);
    }

    @Test
    public void testReadUnsignedValuesFromInputStream() throws IOException {
        final Writer writer = new StringWriter();
        final ObjectOutputStream oos = xstream.createObjectOutputStream(writer);
        oos.writeByte(1);
        oos.writeByte(-1);
        oos.writeByte(Byte.MIN_VALUE);
        oos.writeShort(1);
        oos.writeShort(-1);
        oos.writeShort(Short.MIN_VALUE);
        oos.close();

        final String expectedXml = ""
            + "<object-stream>\n"
            + "  <byte>1</byte>\n"
            + "  <byte>-1</byte>\n"
            + "  <byte>-128</byte>\n"
            + "  <short>1</short>\n"
            + "  <short>-1</short>\n"
            + "  <short>-32768</short>\n"
            + "</object-stream>";

        assertThat(writer.toString()).isEqualTo(expectedXml);

        final ObjectInputStream ois = xstream.createObjectInputStream(new StringReader(writer.toString()));
        assertThat(ois.readUnsignedByte()).isEqualTo(1);
        assertThat(ois.readUnsignedByte()).isEqualTo(255);
        assertThat(ois.readUnsignedByte()).isEqualTo(128);
        assertThat(ois.readUnsignedShort()).isEqualTo(1);
        assertThat(ois.readUnsignedShort()).isEqualTo(65535);
        assertThat(ois.readUnsignedShort()).isEqualTo(32768);

        ois.close();
    }
}
