/*
 * Copyright (C) 2020, 2021 XStream committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 19. August 2020 by Julia Boes
 */

package com.thoughtworks.xstream.converters.extended;

import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import com.thoughtworks.acceptance.AbstractAcceptanceTest;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.converters.ConversionException;
import com.thoughtworks.xstream.security.ForbiddenClassException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


/**
 * Unit test for Record serialisation/deserialisation.
 *
 * @author <a href="mailto:julia.boes@oracle.com">Julia Boes</a>
 * @author <a href="mailto:chris.hegarty@oracle.com">Chris Hegarty</a>
 */
public class RecordConverterTest extends AbstractAcceptanceTest {

    /** Test where the single object is a record. */
    public record RecordRectangle(String height, int width, long x, double y) {}

    static final RecordRectangle RR = new RecordRectangle("ten", 20, 5L, 1.0);
    static final String RR_XML = """
            <com.thoughtworks.xstream.converters.extended.RecordConverterTest_-RecordRectangle>
              <height>ten</height>
              <width>20</width>
              <x>5</x>
              <y>1.0</y>
            </com.thoughtworks.xstream.converters.extended.RecordConverterTest_-RecordRectangle>
            """.strip();

    @Test
    public void testBasicRecord() {
        final String xml = RR_XML;
        final var expectedObject = RR;
        assertBothWays(expectedObject, xml);
    }

    /** Test where the component record object is an array of records. */
    public record RecordWithArray(RecordRectangle[] recordArray) {}

    static final RecordWithArray RWA = new RecordWithArray(new RecordRectangle[]{RR});
    static final String RWA_XML = """
            <com.thoughtworks.xstream.converters.extended.RecordConverterTest_-RecordWithArray>
              <recordArray>
                <com.thoughtworks.xstream.converters.extended.RecordConverterTest_-RecordRectangle>
                  <height>ten</height>
                  <width>20</width>
                  <x>5</x>
                  <y>1.0</y>
                </com.thoughtworks.xstream.converters.extended.RecordConverterTest_-RecordRectangle>
              </recordArray>
            </com.thoughtworks.xstream.converters.extended.RecordConverterTest_-RecordWithArray>
            """.strip();

    @Test
    public void testRecordWithArray() {
        final String xml = RWA_XML;
        final var expectedObject = RWA;
        assertBothWays(expectedObject, xml);
    }

    /** Test where the component record object is the declared type. */
    public record RecordOfRecord(RecordRectangle r) {}

    static final RecordRectangle RR2 = new RecordRectangle("five", 6, 7L, 8.9);
    static final RecordOfRecord ROR = new RecordOfRecord(RR2);
    static final String ROR_XML = """
            <com.thoughtworks.xstream.converters.extended.RecordConverterTest_-RecordOfRecord>
              <r class="com.thoughtworks.xstream.converters.extended.RecordConverterTest$RecordRectangle">
                <height>five</height>
                <width>6</width>
                <x>7</x>
                <y>8.9</y>
              </r>
            </com.thoughtworks.xstream.converters.extended.RecordConverterTest_-RecordOfRecord>
            """.strip();

    @Test
    public void testRecordOfRecord() {
        final String xml = ROR_XML;
        final var expectedObject = ROR;
        assertBothWays(expectedObject, xml);
    }

    /** Test where the component record object is NOT the declared type. */
    public interface Larry {
        int i();
    }

    public record Moe(int i) implements Larry {}

    public record Curly(Larry aLarry) {}

    static final Curly CURLY = new Curly(new Moe(5));
    static final String CURLY_XML = """
            <com.thoughtworks.xstream.converters.extended.RecordConverterTest_-Curly>
              <aLarry class="com.thoughtworks.xstream.converters.extended.RecordConverterTest$Moe">
                <i>5</i>
              </aLarry>
            </com.thoughtworks.xstream.converters.extended.RecordConverterTest_-Curly>
            """.strip();

    @Test
    public void testRecordOfRecordWithSubtypes() {
        final String xml = CURLY_XML;
        final var expectedObject = CURLY;
        assertBothWays(expectedObject, xml);
    }

    /** Test where the record has an explicit constructor. */
    public record RecordWithConstructor(String height, int width, long x, double y) {
        public RecordWithConstructor(String height) {
            this(height, 20, 5, 1.0);
        }
    }

    static final RecordWithConstructor RWC = new RecordWithConstructor("ten");
    static final String RWC_XML = """
            <com.thoughtworks.xstream.converters.extended.RecordConverterTest_-RecordWithConstructor>
              <height>ten</height>
              <width>20</width>
              <x>5</x>
              <y>1.0</y>
            </com.thoughtworks.xstream.converters.extended.RecordConverterTest_-RecordWithConstructor>
            """.strip();

    @Test
    public void testRecordWithConstructor() {
        final String xml = RWC_XML;
        final var expectedObject = RWC;
        assertBothWays(expectedObject, xml);
    }

    /**
     * Test where non-primitive record component is omitted during serialisation. The components' default value null is
     * inserted during deserialisation.
     */
    public record RecordOmittedNonPrimitive(
            byte b, short s, int i, long l, float f, double d, char c, boolean bool, String str) {}

    static final RecordOmittedNonPrimitive RONP = new RecordOmittedNonPrimitive((byte)0, (short)0, 0, 0l, 0.0f, 0.0d,
        '\u0000', false, null);
    static final String RONP_XML = """
            <com.thoughtworks.xstream.converters.extended.RecordConverterTest_-RecordOmittedNonPrimitive>
              <b>0</b>
              <s>0</s>
              <i>0</i>
              <l>0</l>
              <f>0.0</f>
              <d>0.0</d>
              <c></c>
              <bool>false</bool>
            </com.thoughtworks.xstream.converters.extended.RecordConverterTest_-RecordOmittedNonPrimitive>
            """.strip();
    // String str is omitted because is is null

    @Test
    public void testRecordOmittedNonPrimitive() {
        final String xml = RONP_XML;
        final var expectedObject = RONP;
        assertBothWays(expectedObject, xml);
    }

    /**
     * Test where primitive record component values are missing in the xml. In this case the default values of the
     * respective types are inserted during deserialisation.
     */
    public record RecordOmittedPrimitive(
            byte b, short s, int i, long l, float f, double d, char c, boolean bool, String str) {}

    static final RecordOmittedPrimitive ROP = new RecordOmittedPrimitive((byte)0, (short)0, 0, 0l, 0.0f, 0.0d, '\u0000',
        false, null);
    static final String ROP_XML = """
            <com.thoughtworks.xstream.converters.extended.RecordConverterTest_-RecordOmittedPrimitive>
            </com.thoughtworks.xstream.converters.extended.RecordConverterTest_-RecordOmittedPrimitive>
            """.strip();

    @Test
    public void testDeserializeRecordOmittedPrimitive() {
        final String xml = ROP_XML;
        final var expectedObject = ROP;
        final var xstream = new XStream();
        xstream.allowTypesByRegExp("com.thoughtworks.xstream.converters.extended.RecordConverterTest.*");
        var fromXML = (RecordOmittedPrimitive)xstream.fromXML(xml);
        assertThat(fromXML).isEqualTo(expectedObject);
    }

    public record Empty() {}

    static final String EMPTY_XML = """
            <com.thoughtworks.xstream.converters.extended.RecordConverterTest_-Empty/>
            """.strip();

    @Test
    public void testEmpty() {
        final String xml = EMPTY_XML;
        final var expectedObject = new Empty();
        assertBothWays(expectedObject, xml);
    }

    static final String EMPTY_XML_2 = """
            <com.thoughtworks.xstream.converters.extended.RecordConverterTest_-Empty>
            </com.thoughtworks.xstream.converters.extended.RecordConverterTest_-Empty>
            """.strip();

    @Test
    public void testEmpty2() {
        final String xml = EMPTY_XML_2;
        final var expectedObject = new Empty();
        final var xstream = new XStream();
        xstream.allowTypesByRegExp("com.thoughtworks.xstream.converters.extended.RecordConverterTest.*");
        var fromXML = (Empty)xstream.fromXML(xml);
        assertThat(fromXML).isEqualTo(expectedObject);
    }

    public record Point(int x, int y) {}

    static final String POINT_XML = """
            <com.thoughtworks.xstream.converters.extended.RecordConverterTest_-Point>
              <y>2</y>
              <x>1</x>
            </com.thoughtworks.xstream.converters.extended.RecordConverterTest_-Point>
            """.strip();
    // values of x and y reversed

    @Test
    public void testDeserializeOfPoint() {
        final String xml = POINT_XML;
        final var expectedObject = new Point(1, 2);
        final var xstream = new XStream();
        xstream.allowTypesByRegExp("com.thoughtworks.xstream.converters.extended.RecordConverterTest.*");
        var fromXML = (Point)xstream.fromXML(xml);
        assertThat(fromXML).isEqualTo(expectedObject);
    }

    @Test
    public void testArrayOfPoints() {
        Point[] points = new Point[100];
        IntStream.range(0, 100).forEach(i -> points[i] = new Point(i, i + 100));
        final var xstream = new XStream();
        xstream.allowTypesByRegExp("com.thoughtworks.xstream.converters.extended.RecordConverterTest.*");
        var deserPoints = (Point[])xstream.fromXML(xstream.toXML(points));
        IntStream.range(0, 100).forEach(i -> assertThat(deserPoints[i]).isEqualTo(points[i]));
    }

    public record PositivePoint(int x, int y) {
        public PositivePoint { // compact syntax
            if (x < 0)
                throw new IllegalArgumentException("negative x:" + x);
            if (y < 0)
                throw new IllegalArgumentException("negative y:" + y);
        }
    }

    static final String POSITIVE_POINT_BAD_X_XML = """
            <com.thoughtworks.xstream.converters.extended.RecordConverterTest_-PositivePoint>
              <x>-1</x>
              <y>2</y>
            </com.thoughtworks.xstream.converters.extended.RecordConverterTest_-PositivePoint>
            """.strip();
    // the value of x is negative (illegal) !

    @Test
    public void testDeserializeOfPositivePointBadX() {
        final String xml = POSITIVE_POINT_BAD_X_XML;
        final var xstream = new XStream();
        xstream.allowTypesByRegExp("com.thoughtworks.xstream.converters.extended.RecordConverterTest.*");
        var e = expectThrows(IllegalArgumentException.class, () -> xstream.fromXML(xml));
        assertThat(e.getMessage()).isEqualTo("negative x:-1");
    }

    static final String POSITIVE_POINT_BAD_Y_XML = """
            <com.thoughtworks.xstream.converters.extended.RecordConverterTest_-PositivePoint>
              <x>1</x>
              <y>-2</y>
            </com.thoughtworks.xstream.converters.extended.RecordConverterTest_-PositivePoint>
            """.strip();
    // the value of y is negative (illegal) !

    @Test
    public void testDeserializeOfPositivePointBadY() {
        final String xml = POSITIVE_POINT_BAD_Y_XML;
        final var xstream = new XStream();
        xstream.allowTypesByRegExp("com.thoughtworks.xstream.converters.extended.RecordConverterTest.*");
        var e = expectThrows(IllegalArgumentException.class, () -> xstream.fromXML(xml));
        assertThat(e.getMessage()).isEqualTo("negative y:-2");
    }

    /**
     * Regression test for CVE-2026-154293: the class attribute of a record component must be checked by the
     * security framework BEFORE the class is loaded, and loading must not initialize the static block of a
     * forbidden class.
     */
    @Test
    public void testComponentClassAttributeIsSecurityChecked() {
        SecurityEvilGadget.initialized = false;
        final var xstream = new XStream();
        xstream.allowTypesByRegExp("com.thoughtworks.xstream.converters.extended.RecordConverterTest.*");
        final String xml = """
                <com.thoughtworks.xstream.converters.extended.RecordConverterTest_-RecordRectangle>
                  <height class="com.thoughtworks.xstream.converters.extended.SecurityEvilGadget">10</height>
                </com.thoughtworks.xstream.converters.extended.RecordConverterTest_-RecordRectangle>
                """.strip();
        try {
            xstream.fromXML(xml);
            fail("ForbiddenClassException expected");
        } catch (final ForbiddenClassException e) {
            // expected: SecurityEvilGadget is not covered by the allow-list
        }
        assertThat(SecurityEvilGadget.initialized).as("Static initializer of a forbidden class must not be executed").isFalse();
    }

    static <T extends Throwable> T expectThrows(Class<T> throwableClass, Runnable task) {
        try {
            task.run();
            throw new AssertionError("Exception not thrown");
        } catch (ConversionException ce) {
            Throwable cause = ce.getCause();
            if (!throwableClass.isInstance(cause)) {
                throw new RuntimeException("expected: " + throwableClass + ", actual: " + cause);
            }
            return throwableClass.cast(cause);
        }
    }
}
