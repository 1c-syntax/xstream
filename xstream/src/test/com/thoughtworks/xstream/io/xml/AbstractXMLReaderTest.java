/*
 * Copyright (C) 2004, 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2008, 2011, 2012, 2013, 2015, 2018, 2019 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 07. March 2004 by Joe Walnes
 */
package com.thoughtworks.xstream.io.xml;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.io.HierarchicalStreamReader;

import static org.assertj.core.api.Assertions.assertThat;


public abstract class AbstractXMLReaderTest extends AbstractReaderTest {

    public static String XML_1_1_HEADER = "<?xml version=\"1.1\"?>";

    @Test
    public void testChildTagsCanBeMixedWithOtherNodes() throws Exception {
        final HierarchicalStreamReader xmlReader = createReader(
            "<!-- xx --><a> <hello/> <!-- x --> getValue <world/></a>");

        assertThat(xmlReader.hasMoreChildren()).isTrue();
        xmlReader.moveDown();
        assertThat(xmlReader.getNodeName()).isEqualTo("hello");
        xmlReader.moveUp();

        assertThat(xmlReader.hasMoreChildren()).isTrue();
        xmlReader.moveDown();
        assertThat(xmlReader.getNodeName()).isEqualTo("world");
        xmlReader.moveUp();

        assertThat(xmlReader.hasMoreChildren()).isFalse();
        xmlReader.close();
    }

    @Test
    public void testTextCanBeExtractedFromTag() throws Exception {
        final HierarchicalStreamReader xmlReader = createReader(
            "<root><a>some<!-- ignore me --> getValue!</a><b><![CDATA[more&&more;]]></b></root>");

        xmlReader.moveDown();
        assertThat(xmlReader.getValue()).isEqualTo("some getValue!");
        xmlReader.moveUp();

        xmlReader.moveDown();
        assertThat(xmlReader.getValue()).isEqualTo("more&&more;");
        xmlReader.moveUp();
        xmlReader.close();
    }

    @Test
    public void testReturnsEmptyStringForEmptyTags() throws Exception {
        final HierarchicalStreamReader xmlReader = createReader("<root></root>");

        final String text = xmlReader.getValue();
        assertThat(text).isNotNull();
        assertThat(text).isEqualTo("");
        xmlReader.close();
    }

    @Test
    public void testCanReadCDATAWithEmbeddedTags() throws Exception {
        final String content = "<tag>the content</tag>";
        final HierarchicalStreamReader xmlReader = createReader("<string><![CDATA[" + content + "]]></string>");
        assertThat(xmlReader.getValue()).isEqualTo(content);
        xmlReader.close();
    }

    @Test
    public void testIsXXEVulnerableWithExternalGeneralEntity() throws Exception {
        final HierarchicalStreamReader xmlReader = createReader(""
            + "<?xml version=\"1.0\"?>\n"
            + "<!DOCTYPE root [\n"
            + "<!ELEMENT string (#PCDATA)>\n"
            + "<!ENTITY content SYSTEM \"file:src/test/$Package.java\">\n"
            // +"<!ENTITY content SYSTEM \"file:pom.xml\">\n"
            // +"<!ENTITY content SYSTEM \"file:/etc/passwd\">\n"
            + "]><string>&content;</string>");
        assertThat(xmlReader.getValue()).isEqualTo("");
        xmlReader.close();
    }

    @Test
    public void testIsXXEVulnerableWithExternalParameterEntity() throws Exception {
        final HierarchicalStreamReader xmlReader = createReader(""
            + "<?xml version=\"1.0\"?>\n"
            + "<!DOCTYPE root [\n"
            + "<!ELEMENT string (#PCDATA)>\n"
            + "<!ENTITY % content SYSTEM \"file:src/test/$Package.java\">\n"
            // +"<!ENTITY % content SYSTEM \"file:pom.xml\">\n"
            // +"<!ENTITY % content SYSTEM \"file:/etc/passwd\">\n"
            + "%content;\n"
            + "]><string>test</string>");
        assertThat(xmlReader.getValue()).isEqualTo("test");
        xmlReader.close();
    }

    // valid chars of Java names: sharp s, auml, ash, omega, cyrillic D, runic W, euro
    private final static String specialCharsInJavaNames = "\u00df\u00e4\u00e6\u03a9\u0414\u16a5\u20ac";

    protected String getSpecialCharsInJavaNamesForXml10() {
        return specialCharsInJavaNames;
    }

    protected String getSpecialCharsInJavaNamesForXml11() {
        return specialCharsInJavaNames;
    }

    protected final String getSpecialCharsInJavaNamesForXml10_4th() {
        return specialCharsInJavaNames.substring(0, specialCharsInJavaNames.length() - 2);
    }

    @Test
    public void testSupportsFieldsWithSpecialChars() throws Exception {
        final StringBuilder sb = new StringBuilder();
        final String specialCharsInJavaNames = getSpecialCharsInJavaNamesForXml10();
        for (final char c : specialCharsInJavaNames.toCharArray()) {
            try (final HierarchicalStreamReader xmlReader = createReader(String.format("<%c>Yes</%c>", c, c))) {
                assertThat(xmlReader.getValue()).isEqualTo("Yes");
                sb.append(c);
            } catch (final Exception e) {
                ; // failed
            }
        }
        assertThat(sb.toString()).isEqualTo(specialCharsInJavaNames);
    }

    @Test
    public void testSupportsFieldsWithSpecialCharsInXml11() throws Exception {
        final StringBuilder sb = new StringBuilder();
        final String specialCharsInJavaNames = getSpecialCharsInJavaNamesForXml11();
        for (final char c : specialCharsInJavaNames.toCharArray()) {
            try (final HierarchicalStreamReader xmlReader = createReader(String
                .format("%s<_%c>Yes</_%c>", XML_1_1_HEADER, c, c))) {
                assertThat(xmlReader.getValue()).isEqualTo("Yes");
                sb.append(c);
            } catch (final Exception e) {
                ; // failed
            }
        }
        assertThat(sb.toString()).isEqualTo(specialCharsInJavaNames);
    }

    @Test
    public void testNonUnicodeCharacterInValue() throws Exception {
        final HierarchicalStreamReader xmlReader = createReader("<string>&#xffff;</string>");
        assertThat(xmlReader.getValue()).isEqualTo("\uffff");
        xmlReader.close();
    }

    @Test
    public void testNonUnicodeCharacterInCDATA() throws Exception {
        final String content = "\uffff";
        final HierarchicalStreamReader xmlReader = createReader("<string><![CDATA[" + content + "]]></string>");
        assertThat(xmlReader.getValue()).isEqualTo(content);
        xmlReader.close();
    }

    @Test
    public void testISOControlCharactersInValue() throws Exception {
        final HierarchicalStreamReader xmlReader = createReader("<string>hello&#x4;-&#x96;world</string>");
        assertThat(xmlReader.getValue()).isEqualTo("hello\u0004-\u0096world");
        xmlReader.close();
    }

    @Test
    public void testArbitraryProcessingInstructionIsIgnored() throws Exception {
        final HierarchicalStreamReader reader = createReader("<?ignore -->? > ignore ?><string>XStream</string>");
        assertThat(reader.getValue()).isEqualTo("XStream");
        reader.close();
    }

    // inherits tests from superclass
}
