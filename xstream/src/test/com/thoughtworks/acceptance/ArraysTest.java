/*
 * Copyright (C) 2003, 2004, 2005, 2006 Joe Walnes.
 * Copyright (C) 2006, 2007, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 * 
 * Created on 03. October 2003 by Joe Walnes
 */
package com.thoughtworks.acceptance;

import org.junit.jupiter.api.Test;

import com.thoughtworks.acceptance.objects.StandardObject;

import static org.assertj.core.api.Assertions.assertThat;


public class ArraysTest extends AbstractAcceptanceTest {

    @Test
    public void testStringArray() {
        String[] array = new String[]{"a", "b", "c"};

        String expected = "" //
            + "<string-array>\n"
            + "  <string>a</string>\n"
            + "  <string>b</string>\n"
            + "  <string>c</string>\n"
            + "</string-array>";

        assertBothWays(array, expected);
    }

    @Test
    public void testPrimitiveArray() {
        int[] array = new int[]{1, 2};

        String expected = "" //
            + "<int-array>\n"
            + "  <int>1</int>\n"
            + "  <int>2</int>\n"
            + "</int-array>";

        assertBothWays(array, expected);
    }

    @Test
    public void testBoxedTypeArray() {
        Integer[] array = new Integer[]{Integer.valueOf(1), Integer.valueOf(2)};

        String expected = "" //
            + "<java.lang.Integer-array>\n"
            + "  <int>1</int>\n"
            + "  <int>2</int>\n"
            + "</java.lang.Integer-array>";

        assertBothWays(array, expected);
    }

    public static class X extends StandardObject {
        private static final long serialVersionUID = 200310L;
        String s = "hi";
    }

    @Test
    public void testCustomObjectArray() {

        X[] array = new X[]{new X(), new X()};

        String expected = ""
            + "<com.thoughtworks.acceptance.ArraysTest_-X-array>\n"
            + "  <com.thoughtworks.acceptance.ArraysTest_-X>\n"
            + "    <s>hi</s>\n"
            + "  </com.thoughtworks.acceptance.ArraysTest_-X>\n"
            + "  <com.thoughtworks.acceptance.ArraysTest_-X>\n"
            + "    <s>hi</s>\n"
            + "  </com.thoughtworks.acceptance.ArraysTest_-X>\n"
            + "</com.thoughtworks.acceptance.ArraysTest_-X-array>";

        assertBothWays(array, expected);
    }

    @Test
    public void testArrayOfMixedTypes() {

        Object[] array = new Number[]{Long.valueOf(2), Integer.valueOf(3)};

        String expected = "" //
            + "<number-array>\n"
            + "  <long>2</long>\n"
            + "  <int>3</int>\n"
            + "</number-array>";

        assertBothWays(array, expected);

    }

    @Test
    public void testEmptyArray() {
        int[] array = new int[]{};

        String expected = "<int-array/>";

        assertBothWays(array, expected);

    }

    @Test
    public void testUninitializedArray() {
        String[] array = new String[4];
        array[0] = "zero";
        array[2] = "two";

        String expected = "" //
            + "<string-array>\n"
            + "  <string>zero</string>\n"
            + "  <null/>\n"
            + "  <string>two</string>\n"
            + "  <null/>\n"
            + "</string-array>";

        assertBothWays(array, expected);

    }

    @Test
    public void testArrayInCustomObject() {
        ObjWithArray objWithArray = new ObjWithArray();
        objWithArray.strings = new String[]{"hi", "bye"};
        xstream.alias("owa", ObjWithArray.class);
        String expected = "" //
            + "<owa>\n"
            + "  <strings>\n"
            + "    <string>hi</string>\n"
            + "    <string>bye</string>\n"
            + "  </strings>\n"
            + "</owa>";
        assertBothWays(objWithArray, expected);
    }

    @Test
    public void testNullArrayInCustomObject() {
        ObjWithArray objWithArray = new ObjWithArray();
        xstream.alias("owa", ObjWithArray.class);
        String expected = "<owa/>";
        assertBothWays(objWithArray, expected);
    }

    public static class ObjWithArray extends StandardObject {
        private static final long serialVersionUID = 200310L;
        String[] strings;
    }

    @Test
    public void testDeserializingObjectWhichContainsAPrimitiveLongArray() {
        String xml = "" //
            + "<owla>"
            + "  <bits class=\"long-array\">"
            + "    <long>0</long>"
            + "    <long>1</long>"
            + "    <long>2</long>"
            + "  </bits>"
            + "</owla>";

        xstream.alias("owla", ObjectWithLongArray.class);

        ObjectWithLongArray o = xstream.fromXML(xml);

        assertThat(o.bits[0]).isEqualTo(0);
        assertThat(o.bits[1]).isEqualTo(1);
        assertThat(o.bits[2]).isEqualTo(2);
    }

    public static class ObjectWithLongArray {
        long[] bits;
    }

    @Test
    public void testMultidimensionalArray() {
        int[][] array = new int[3][2];
        array[0][0] = 2;
        array[0][1] = 4;
        array[1][0] = 8;
        array[1][1] = 16;
        array[2] = new int[3];
        array[2][0] = 33;
        array[2][1] = 66;
        array[2][2] = 99;

        String expectedXml = ""
            + "<int-array-array>\n"
            + "  <int-array>\n"
            + "    <int>2</int>\n"
            + "    <int>4</int>\n"
            + "  </int-array>\n"
            + "  <int-array>\n"
            + "    <int>8</int>\n"
            + "    <int>16</int>\n"
            + "  </int-array>\n"
            + "  <int-array>\n"
            + "    <int>33</int>\n"
            + "    <int>66</int>\n"
            + "    <int>99</int>\n"
            + "  </int-array>\n"
            + "</int-array-array>";

        String actualXml = xstream.toXML(array);
        assertThat(actualXml).isEqualTo(expectedXml);

        int[][] result = xstream.fromXML(actualXml);
        assertThat(result[0][0]).isEqualTo(2);
        assertThat(result[0][1]).isEqualTo(4);
        assertThat(result[1][0]).isEqualTo(8);
        assertThat(result[1][1]).isEqualTo(16);
        assertThat(result[2][2]).isEqualTo(99);
        assertThat(result.length).isEqualTo(3);
        assertThat(result[0].length).isEqualTo(2);
        assertThat(result[1].length).isEqualTo(2);
        assertThat(result[2].length).isEqualTo(3);
    }

    public static class Thing {}

    public static class SpecialThing extends Thing {}

    @Test
    public void testMultidimensionalArrayOfMixedTypes() {
        xstream.alias("thing", Thing.class);
        xstream.alias("special-thing", SpecialThing.class);

        Object[][] array = new Object[2][2];
        array[0][0] = new Object();
        array[0][1] = "a string";
        array[1] = new Thing[2];
        array[1][0] = new Thing();
        array[1][1] = new SpecialThing();
        String expectedXml = ""
            + "<object-array-array>\n"
            + "  <object-array>\n"
            + "    <object/>\n"
            + "    <string>a string</string>\n"
            + "  </object-array>\n"
            + "  <thing-array>\n"
            + "    <thing/>\n"
            + "    <special-thing/>\n"
            + "  </thing-array>\n"
            + "</object-array-array>";

        String actualXml = xstream.toXML(array);
        assertThat(actualXml).isEqualTo(expectedXml);

        Object[][] result = xstream.fromXML(actualXml);
        assertThat(result[0][0].getClass()).isEqualTo(Object.class);
        assertThat(result[0][1]).isEqualTo("a string");
        assertThat(result[1][0].getClass()).isEqualTo(Thing.class);
        assertThat(result[1][1].getClass()).isEqualTo(SpecialThing.class);
    }

    public static class NoOneLikesMe extends StandardObject {
        private static final long serialVersionUID = 200502L;
        private int name;

        public NoOneLikesMe(int name) {
            this.name = name;
        }
    }

    @Test
    public void testHandlesArrayClassesThatHaveNotYetBeenLoaded() {
        // Catch weirdness in classloader.
        // Resolved by using Class.forName(x, false, classLoader), instead of classLoader.loadClass(x);
        String xml = ""
            + "<com.thoughtworks.acceptance.ArraysTest_-NoOneLikesMe-array>\n"
            + "  <com.thoughtworks.acceptance.ArraysTest_-NoOneLikesMe>\n"
            + "    <name>99</name>\n"
            + "  </com.thoughtworks.acceptance.ArraysTest_-NoOneLikesMe>\n"
            + "</com.thoughtworks.acceptance.ArraysTest_-NoOneLikesMe-array>";
        NoOneLikesMe[] result = xstream.fromXML(xml);
        assertThat(result.length).isEqualTo(1);
        assertThat(result[0].name).isEqualTo(99);
    }

}
