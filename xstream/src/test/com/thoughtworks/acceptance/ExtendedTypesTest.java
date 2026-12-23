/*
 * Copyright (C) 2003, 2004, 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2008, 2012, 2014, 2016, 2017, 2018, 2020, 2022 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 01. October 2003 by Joe Walnes, merged with Extended14TypesTest and Extended17TypesTest
 */
package com.thoughtworks.acceptance;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Currency;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.TimeZone;
import java.util.regex.Pattern;

import javax.security.auth.Subject;
import javax.security.auth.x500.X500Principal;

import org.jdom2.Element;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.converters.extended.SqlTimestampConverter;
import com.thoughtworks.xstream.testutil.TestFixtureJar;
import com.thoughtworks.xstream.testutil.TimeZoneChanger;

import static org.assertj.core.api.Assertions.assertThat;


public class ExtendedTypesTest extends AbstractAcceptanceTest {

    @Override
    @BeforeEach
    protected void setUp() throws Exception {
        super.setUp();
        xstream.allowTypes(Element.class, Color.class);

        // Ensure that this test always run as if it were in the EST timezone.
        // This prevents failures when running the tests in different zones.
        // Note: 'EST' has no relevance - it was just a randomly chosen zone.
        TimeZoneChanger.change("EST");
    }

    @Override
    @AfterEach
    protected void tearDown() throws Exception {
        TimeZoneChanger.reset();
        super.tearDown();
    }

    @Test
    public void testAwtColor() {
        final Color color = new Color(0, 10, 20, 30);

        final String expected = ""
            + "<awt-color>\n"
            + "  <red>0</red>\n"
            + "  <green>10</green>\n"
            + "  <blue>20</blue>\n"
            + "  <alpha>30</alpha>\n"
            + "</awt-color>";

        assertBothWays(color, expected);
    }

    @Test
    public void testSqlTimestamp() {
        assertBothWays(new Timestamp(1000), "<sql-timestamp>1970-01-01 00:00:01</sql-timestamp>");
    }

    @Test
    public void testSqlTimestampWithFraction() {
        final Timestamp timestamp = new Timestamp(1234);
        timestamp.setNanos(78900);
        assertBothWays(timestamp, "<sql-timestamp>1970-01-01 00:00:01.0000789</sql-timestamp>");
    }

    @Test
    public void testSqlTimestampWithLocalTimeZone() {
        xstream.registerConverter(new SqlTimestampConverter(TimeZone.getDefault()));
        final Timestamp timestamp = new Timestamp(1234);
        timestamp.setNanos(78900);
        assertBothWays(timestamp, "<sql-timestamp>" + timestamp.toString() + "</sql-timestamp>");
    }

    @SuppressWarnings("deprecation")
    @Test
    public void testSqlTime() {
        assertBothWays(new Time(14, 7, 33), "<sql-time>14:07:33</sql-time>");
    }

    @SuppressWarnings("deprecation")
    @Test
    public void testSqlDate() {
        assertBothWays(new Date(78, 7, 25), "<sql-date>1978-08-25</sql-date>");
    }

    @Test
    public void testFile() throws IOException {
        // using temp file to avoid OS specific or directory layout issues
        final File absFile = File.createTempFile("bleh", ".tmp");
        absFile.deleteOnExit();
        assertThat(absFile.isAbsolute()).isTrue();
        String expectedXml = "<file>" + absFile.getPath() + "</file>";
        assertFilesBothWay(absFile, expectedXml);

        // test a relative file now
        final File relFile = new File("bloh.tmp");
        relFile.deleteOnExit();
        assertThat(relFile.isAbsolute()).isFalse();
        expectedXml = "<file>" + relFile.getPath() + "</file>";
        assertFilesBothWay(relFile, expectedXml);
    }

    private void assertFilesBothWay(final File f, final String expectedXml) {
        final String resultXml = xstream.toXML(f);
        assertThat(resultXml).isEqualTo(expectedXml);
        final File resultObj = xstream.fromXML(resultXml);
        assertThat(resultObj).isEqualTo(f);
        // now comes the part that fails without a specific converter
        // in the case of a relative file, this will work, because we run the comparison test from the same working
        // directory
        assertThat(resultObj.getAbsolutePath()).isEqualTo(f.getAbsolutePath());
        // needed because File's equals method only
        // compares the path getAttribute, at least in the
        // win32 implementation
        assertThat(resultObj.isAbsolute()).isEqualTo(f.isAbsolute());
    }

    @Test
    public void testLocale() {
        assertBothWays(new Locale("zh", "", ""), "<locale>zh</locale>");
        assertBothWays(new Locale("zh", "CN", ""), "<locale>zh_CN</locale>");
    }

    @Test
    public void testCanHandleJDomElement() {
        // The jdom2 serialization form references the Content superclass state and the
        // Namespace serialization proxy, so those types have to be allowed as well.
        xstream.allowTypes(org.jdom2.Content.class);
        xstream.allowTypes("org.jdom2.Namespace$NamespaceSerializationProxy");

        final Element element = new Element("JUnit");

        final String expected = ""
            + "<org.jdom2.Element serialization=\"custom\">\n"
            + "  <unserializable-parents/>\n"
            + "  <org.jdom2.Content>\n"
            + "    <default>\n"
            + "      <ctype>Element</ctype>\n"
            + "    </default>\n"
            + "  </org.jdom2.Content>\n"
            + "  <org.jdom2.Element>\n"
            + "    <default>\n"
            + "      <name>JUnit</name>\n"
            + "      <namespace resolves-to=\"org.jdom2.Namespace$NamespaceSerializationProxy\">\n"
            + "        <pprefix></pprefix>\n"
            + "        <puri></puri>\n"
            + "      </namespace>\n"
            + "    </default>\n"
            + "    <int>0</int>\n"
            + "    <int>0</int>\n"
            + "    <int>0</int>\n"
            + "  </org.jdom2.Element>\n"
            + "</org.jdom2.Element>";

        assertBothWays(element, expected);
    }

    @Test
    public void testLocaleWithVariant() {
        assertBothWays(new Locale("zh", "CN", "cc"), "<locale>zh_CN_cc</locale>");
        assertBothWays(new Locale("zh", "", "cc"), "<locale>zh__cc</locale>");
    }

    @Test
    public void testCurrency() {
        assertBothWays(Currency.getInstance("USD"), "<currency>USD</currency>");
    }

    @Test
    public void testGregorianCalendar() {
        final Calendar in = Calendar.getInstance();
        in.setTimeZone(TimeZone.getTimeZone("AST"));
        in.setTimeInMillis(44444);
        final String expected = ""
            + "<gregorian-calendar>\n"
            + "  <time>44444</time>\n"
            + "  <timezone>AST</timezone>\n"
            + "</gregorian-calendar>";
        final Calendar out = assertBothWays(in, expected);
        assertThat(out.getTime()).isEqualTo(in.getTime());
        assertThat(out.getTimeZone()).isEqualTo(TimeZone.getTimeZone("AST"));
    }

    @Test
    public void testGregorianCalendarCompat() { // compatibility to 1.1.2 and below
        final Calendar in = Calendar.getInstance();
        in.setTimeInMillis(44444);
        final String oldXML = "" + "<gregorian-calendar>\n" + "  <time>44444</time>\n" + "</gregorian-calendar>";
        final Calendar out = xstream.fromXML(oldXML);
        assertThat(out.getTime()).isEqualTo(in.getTime());
        assertThat(out.getTimeZone()).isEqualTo(TimeZone.getTimeZone("EST"));
    }

    @Test
    public void testRegexPattern() {
        // setup
        final Pattern pattern = Pattern.compile("^[ae]*$", Pattern.MULTILINE | Pattern.UNIX_LINES);
        final String expectedXml = ""
            + "<java.util.regex.Pattern>\n"
            + "  <pattern>^[ae]*$</pattern>\n"
            + "  <flags>9</flags>\n"
            + "</java.util.regex.Pattern>";

        // execute
        final String actualXml = xstream.toXML(pattern);
        final Pattern result = xstream.fromXML(actualXml);

        // verify
        assertThat(actualXml).isEqualTo(expectedXml);
        assertThat(result.pattern()).isEqualTo(pattern.pattern());
        assertThat(result.flags()).isEqualTo(pattern.flags());

        assertThat(result.matcher("oooo").matches()).as("regex should not hava matched").isFalse();
        assertThat(result.matcher("aeae").matches()).as("regex should have matched").isTrue();
    }

    @Test
    public void testSubject() {
        xstream.allowTypes(Subject.class);
        xstream.allowTypeHierarchy(Principal.class);

        final Subject subject = new Subject();
        final Principal principal = new X500Principal("c=uk, o=Thoughtworks, ou=XStream");
        subject.getPrincipals().add(principal);
        final String expectedXml = ""
            + "<auth-subject>\n"
            + "  <principals>\n"
            + "    <javax.security.auth.x500.X500Principal serialization=\"custom\">\n"
            + "      <javax.security.auth.x500.X500Principal>\n"
            + "        <byte-array>MDYxEDAOBgNVBAsTB1hTdHJlYW0xFTATBgNVBAoTDFRob3VnaHR3b3JrczELMAkGA1UEBhMCdWs=</byte-array>\n"
            + "      </javax.security.auth.x500.X500Principal>\n"
            + "    </javax.security.auth.x500.X500Principal>\n"
            + "  </principals>\n"
            + "  <readOnly>false</readOnly>\n"
            + "</auth-subject>";

        assertBothWays(subject, expectedXml);
    }

    @Test
    public void testCharset() {
        final Charset charset = Charset.forName("utf-8");
        final String expectedXml = "<charset>UTF-8</charset>";

        assertBothWays(charset, expectedXml);
    }

    @Test
    public void testPathOfDefaultFileSystem() {
        assertBothWays(Paths.get("../a/relative/path"), "<path>../a/relative/path</path>");
        assertBothWays(Paths.get("/an/absolute/path"), "<path>/an/absolute/path</path>");

        final Path absolutePath = Paths.get("target").toAbsolutePath();
        String absolutePathName = absolutePath.toString();
        if (File.separatorChar != '/') {
            absolutePathName = absolutePathName.replace(File.separatorChar, '/');
        }
        final Path path = Paths.get(absolutePath.toUri());
        assertBothWays(path, "<path>" + absolutePathName + "</path>");
    }

    @Test
    public void testPathWithSpecialCharacters() {
        assertBothWays(Paths.get("with space"), "<path>with space</path>");
        assertBothWays(Paths.get("with+plus"), "<path>with+plus</path>");
        assertBothWays(Paths.get("with&ampersand"), "<path>with&amp;ampersand</path>");
        assertBothWays(Paths.get("with%20encoding"), "<path>with%20encoding</path>");
    }

    @Test
    public void testPathOfNonDefaultFileSystem() throws IOException {
        final Map<String, String> env = new HashMap<>();
        env.put("create", "true");
        final URI uri = URI
            .create("jar:" + TestFixtureJar.get().toPath().toUri().toString());

        try (final FileSystem zipfs = FileSystems.newFileSystem(uri, env)) {
            final String entry = "/com/thoughtworks/proxy/kit/SimpleReference.class";
            final Path path = zipfs.getPath(entry);
            assertBothWays(path, "<path>" + uri.toString() + "!" + entry + "</path>");
        }
    }

    @Test
    public void testPathIsImmutable() {
        final Path[] array = new Path[2];
        array[0] = array[1] = Paths.get("same");
        assertBothWays(array, "" //
            + "<path-array>\n" //
            + "  <path>same</path>\n" //
            + "  <path>same</path>\n" //
            + "</path-array>");
    }

    @Test
    public void testEmptyOptional() {
        final Optional<Object> optional = Optional.empty();
        assertBothWays(optional, "<optional/>");
    }

    @Test
    public void testOptional() {
        final Optional<String> optional = Optional.of("test");
        assertBothWays(optional, ("" //
            + "<optional>\n" //
            + "  <value class='string'>test</value>\n" //
            + "</optional>").replace('\'', '"'));
    }

    @Test
    public void testOptionalWithAlias() {
        final Optional<String> optional = Optional.of("test");
        xstream.aliasField("junit", Optional.class, "value");
        assertBothWays(optional, ("" //
            + "<optional>\n" //
            + "  <junit class='string'>test</junit>\n" //
            + "</optional>").replace('\'', '"'));
    }

    @Test
    public void testOptionalIsRerenceable() {
        @SuppressWarnings("unchecked")
        final Optional<Object>[] array = new Optional[3];
        array[0] = array[2] = Optional.of("test");
        array[1] = Optional.empty();
        assertBothWays(array, ("" //
            + "<optional-array>\n" //
            + "  <optional>\n" //
            + "    <value class='string'>test</value>\n" //
            + "  </optional>\n" //
            + "  <optional/>\n" //
            + "  <optional reference='../optional'/>\n" //
            + "</optional-array>").replace('\'', '"'));
    }

    @Test
    public void testOptionalWithOldFormat() {
        assertThat(xstream.<Optional<String>>fromXML("" //
            + "<java.util.Optional>\n" //
            + "  <value class='string'>test</value>\n" //
            + "</java.util.Optional>")).isEqualTo(Optional.of("test"));
    }

    @Test
    public void testEmptyOptionalDouble() {
        final OptionalDouble optional = OptionalDouble.empty();
        assertBothWays(optional, "<optional-double></optional-double>");
    }

    @Test
    public void testEmptyOptionalDoubleWithOldFormat() {
        assertThat(xstream.<OptionalDouble>fromXML("" //
            + "<java.util.OptionalDouble>\n" //
            + "  <isPresent>false</isPresent>\n" //
            + "  <value>NaN</value>\n" //
            + "</java.util.OptionalDouble>")).isEqualTo(OptionalDouble.empty());
    }

    @Test
    public void testOptionalDouble() {
        final OptionalDouble optional = OptionalDouble.of(1.8);
        assertBothWays(optional, "<optional-double>1.8</optional-double>");
    }

    @Test
    public void testOptionalDoubleIsImmutable() {
        final OptionalDouble[] array = new OptionalDouble[3];
        array[0] = array[2] = OptionalDouble.of(1.8);
        array[1] = OptionalDouble.empty();
        assertBothWays(array, "" //
            + "<optional-double-array>\n" //
            + "  <optional-double>1.8</optional-double>\n" //
            + "  <optional-double></optional-double>\n" //
            + "  <optional-double>1.8</optional-double>\n" //
            + "</optional-double-array>");
    }

    @Test
    public void testOptionalDoubleWithOldFormat() {
        assertThat(xstream.<OptionalDouble>fromXML("" //
            + "<java.util.OptionalDouble>\n" //
            + "  <isPresent>true</isPresent>\n" //
            + "  <value>1.8</value>\n" //
            + "</java.util.OptionalDouble>")).isEqualTo(OptionalDouble.of(1.8));
    }

    @Test
    public void testEmptyOptionalInt() {
        final OptionalInt optional = OptionalInt.empty();
        assertBothWays(optional, "<optional-int></optional-int>");
    }

    @Test
    public void testEmptyOptionalIntWithOldFormat() {
        assertThat(xstream.<OptionalInt>fromXML("" //
            + "<java.util.OptionalInt>\n" //
            + "  <isPresent>false</isPresent>\n" //
            + "  <value>0</value>\n" //
            + "</java.util.OptionalInt>")).isEqualTo(OptionalInt.empty());
    }

    @Test
    public void testOptionalInt() {
        final OptionalInt optional = OptionalInt.of(42);
        assertBothWays(optional, "<optional-int>42</optional-int>");
    }

    @Test
    public void testOptionalIntIsImmutable() {
        final OptionalInt[] array = new OptionalInt[3];
        array[0] = array[2] = OptionalInt.of(42);
        array[1] = OptionalInt.empty();
        assertBothWays(array, "" //
            + "<optional-int-array>\n" //
            + "  <optional-int>42</optional-int>\n" //
            + "  <optional-int></optional-int>\n" //
            + "  <optional-int>42</optional-int>\n" //
            + "</optional-int-array>");
    }

    @Test
    public void testOptionalIntWithOldFormat() {
        assertThat(xstream.<OptionalInt>fromXML("" //
            + "<java.util.OptionalInt>\n" //
            + "  <isPresent>true</isPresent>\n" //
            + "  <value>42</value>\n" //
            + "</java.util.OptionalInt>")).isEqualTo(OptionalInt.of(42));
    }

    @Test
    public void testEmptyOptionalLong() {
        final OptionalLong optional = OptionalLong.empty();
        assertBothWays(optional, "<optional-long></optional-long>");
    }

    @Test
    public void testEmptyOptionalLongWithOldFormat() {
        assertThat(xstream.<OptionalLong>fromXML("" //
            + "<java.util.OptionalLong>\n" //
            + "  <isPresent>false</isPresent>\n" //
            + "  <value>0</value>\n" //
            + "</java.util.OptionalLong>")).isEqualTo(OptionalLong.empty());
    }

    @Test
    public void testOptionalLong() {
        final OptionalLong optional = OptionalLong.of(2344556678888786L);
        assertBothWays(optional, "<optional-long>2344556678888786</optional-long>");
    }

    @Test
    public void testOptionalLongIsImmutable() {
        final OptionalLong[] array = new OptionalLong[3];
        array[0] = array[2] = OptionalLong.of(2344556678888786L);
        array[1] = OptionalLong.empty();
        assertBothWays(array, "" //
            + "<optional-long-array>\n" //
            + "  <optional-long>2344556678888786</optional-long>\n" //
            + "  <optional-long></optional-long>\n" //
            + "  <optional-long>2344556678888786</optional-long>\n" //
            + "</optional-long-array>");
    }

    @Test
    public void testOptionalLongWithOldFormat() {
        assertThat(xstream.<OptionalLong>fromXML("" //
            + "<java.util.OptionalLong>\n" //
            + "  <isPresent>true</isPresent>\n" //
            + "  <value>2344556678888786</value>\n" //
            + "</java.util.OptionalLong>")).isEqualTo(OptionalLong.of(2344556678888786L));
    }

}
