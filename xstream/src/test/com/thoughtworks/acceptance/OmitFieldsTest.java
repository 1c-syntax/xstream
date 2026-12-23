/*
 * Copyright (C) 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2010, 2012, 2013, 2014, 2018, 2020, 2021, 2024 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 20. June 2005 by Joe Walnes
 */
package com.thoughtworks.acceptance;

import org.junit.jupiter.api.Test;

import com.thoughtworks.acceptance.objects.StandardObject;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.converters.ConversionException;
import com.thoughtworks.xstream.mapper.Mapper;
import com.thoughtworks.xstream.mapper.MapperWrapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


public class OmitFieldsTest extends AbstractAcceptanceTest {

    public static class Thing extends StandardObject {
        private static final long serialVersionUID = 200506L;
        transient String alwaysIgnore;
        String sometimesIgnore;
        String neverIgnore;
    }

    @Test
    public void testTransientFieldsAreOmittedByDefault() {
        final Thing in = new Thing();
        in.alwaysIgnore = "a";
        in.sometimesIgnore = "b";
        in.neverIgnore = "c";

        final String expectedXml = ""
            + "<thing>\n"
            + "  <sometimesIgnore>b</sometimesIgnore>\n"
            + "  <neverIgnore>c</neverIgnore>\n"
            + "</thing>";

        xstream.alias("thing", Thing.class);

        final String actualXml = xstream.toXML(in);
        assertThat(actualXml).isEqualTo(expectedXml);

        final Thing out = xstream.fromXML(actualXml);
        assertThat(out.alwaysIgnore).isNull();
        assertThat(out.sometimesIgnore).isEqualTo("b");
        assertThat(out.neverIgnore).isEqualTo("c");
    }

    @Test
    public void testAdditionalFieldsCanBeExplicitlyOmitted() {
        final Thing in = new Thing();
        in.alwaysIgnore = "a";
        in.sometimesIgnore = "b";
        in.neverIgnore = "c";

        final String expectedXml = "" //
            + "<thing>\n"
            + "  <neverIgnore>c</neverIgnore>\n"
            + "</thing>";

        xstream.alias("thing", Thing.class);
        xstream.omitField(Thing.class, "sometimesIgnore");

        final String actualXml = xstream.toXML(in);
        assertThat(actualXml).isEqualTo(expectedXml);

        final Thing out = xstream.fromXML(actualXml);
        assertThat(out.alwaysIgnore).isNull();
        assertThat(out.sometimesIgnore).isNull();
        assertThat(out.neverIgnore).isEqualTo("c");
    }

    public static class DerivedThing extends Thing {
        private static final long serialVersionUID = 200603L;
        String derived;
    }

    @Test
    public void testInheritedFieldsCanBeExplicitlyOmittedThroughFacade() {
        final DerivedThing in = new DerivedThing();
        in.alwaysIgnore = "a";
        in.sometimesIgnore = "b";
        in.neverIgnore = "c";
        in.derived = "d";

        final String expectedXml = ""
            + "<thing>\n"
            + "  <neverIgnore>c</neverIgnore>\n"
            + "  <derived>d</derived>\n"
            + "</thing>";

        xstream.alias("thing", DerivedThing.class);
        xstream.omitField(Thing.class, "sometimesIgnore");

        final String actualXml = xstream.toXML(in);
        assertThat(actualXml).isEqualTo(expectedXml);

        final DerivedThing out = xstream.fromXML(actualXml);
        assertThat(out.alwaysIgnore).isNull();
        assertThat(out.sometimesIgnore).isNull();
        assertThat(out.neverIgnore).isEqualTo("c");
        assertThat(out.derived).isEqualTo("d");
    }

    @Test
    public void testFieldsOfDerivedTypesCanBeExplicitlyOmittedThroughFacade() {
        final DerivedThing in = new DerivedThing();
        in.alwaysIgnore = "a";
        in.sometimesIgnore = "b";
        in.neverIgnore = "c";
        in.derived = "d";

        final String expectedXml = ""
            + "<thing>\n"
            + "  <sometimesIgnore>b</sometimesIgnore>\n"
            + "  <neverIgnore>c</neverIgnore>\n"
            + "</thing>";

        xstream.alias("thing", DerivedThing.class);
        xstream.omitField(DerivedThing.class, "derived");

        final String actualXml = xstream.toXML(in);
        assertThat(actualXml).isEqualTo(expectedXml);

        final DerivedThing out = xstream.fromXML(actualXml);
        assertThat(out.alwaysIgnore).isNull();
        assertThat(out.sometimesIgnore).isEqualTo("b");
        assertThat(out.neverIgnore).isEqualTo("c");
        assertThat(out.derived).isNull();
    }

    public static class AnotherThing extends StandardObject {
        private static final long serialVersionUID = 200506L;
        String stuff;
        String cheese;
        String myStuff;
        String myCheese;
    }

    @Test
    public void testFieldsCanBeIgnoredUsingCustomStrategy() {
        final AnotherThing in = new AnotherThing();
        in.stuff = "a";
        in.cheese = "b";
        in.myStuff = "c";
        in.myCheese = "d";

        final String expectedXml = "" //
            + "<thing>\n"
            + "  <stuff>a</stuff>\n"
            + "  <cheese>b</cheese>\n"
            + "</thing>";

        class OmitFieldsWithMyPrefixMapper extends MapperWrapper {
            public OmitFieldsWithMyPrefixMapper(final Mapper wrapped) {
                super(wrapped);
            }

            @Override
            public boolean shouldSerializeMember(final Class<?> definedIn, final String fieldName) {
                return !fieldName.startsWith("my");
            }
        }

        xstream = new XStream() {
            @Override
            protected MapperWrapper wrapMapper(final MapperWrapper next) {
                return new OmitFieldsWithMyPrefixMapper(next);
            }
        };

        xstream.allowTypes(AnotherThing.class);
        xstream.alias("thing", AnotherThing.class);

        final String actualXml = xstream.toXML(in);
        assertThat(actualXml).isEqualTo(expectedXml);

        final AnotherThing out = xstream.fromXML(actualXml);
        assertThat(out.stuff).isEqualTo("a");
        assertThat(out.cheese).isEqualTo("b");
        assertThat(out.myStuff).isNull();
        assertThat(out.myCheese).isNull();
    }

    @Test
    public void testDeletedElementCanBeOmitted() {
        final String expectedXml = ""
            + "<thing>\n"
            + "  <meanwhileDeletedIgnore>c</meanwhileDeletedIgnore>\n"
            + "  <sometimesIgnore>b</sometimesIgnore>\n"
            + "  <neverIgnore>c</neverIgnore>\n"
            + "</thing>";

        xstream.alias("thing", Thing.class);
        xstream.omitField(Thing.class, "meanwhileDeletedIgnore");

        final Thing out = xstream.fromXML(expectedXml);
        assertThat(out.sometimesIgnore).isEqualTo("b");
        assertThat(out.neverIgnore).isEqualTo("c");
    }

    @Test
    public void testDeletedElementWithReferenceCanBeOmitted() {
        final String expectedXml = ""
            + "<thing>\n"
            + "  <meanwhileDeletedIgnore reference=\"..\"/>\n"
            + "  <sometimesIgnore>b</sometimesIgnore>\n"
            + "  <neverIgnore>c</neverIgnore>\n"
            + "</thing>";

        xstream.alias("thing", Thing.class);
        xstream.omitField(Thing.class, "meanwhileDeletedIgnore");

        final Thing out = xstream.fromXML(expectedXml);
        assertThat(out.sometimesIgnore).isEqualTo("b");
        assertThat(out.neverIgnore).isEqualTo("c");
    }

    @Test
    public void testDeletedElementWithClassAttributeCanBeOmitted() {
        final String expectedXml = ""
            + "<thing>\n"
            + "  <meanwhileDeletedIgnore class=\"thing\"/>\n"
            + "  <sometimesIgnore>b</sometimesIgnore>\n"
            + "  <neverIgnore>c</neverIgnore>\n"
            + "</thing>";

        xstream.alias("thing", Thing.class);
        xstream.omitField(Thing.class, "meanwhileDeletedIgnore");

        final Thing out = xstream.fromXML(expectedXml);
        assertThat(out.sometimesIgnore).isEqualTo("b");
        assertThat(out.neverIgnore).isEqualTo("c");
    }

    @Test
    public void testDeletedAttributeCanBeOmitted() {
        final String expectedXml = ""
            + "<thing meanwhileDeletedIgnore='c'>\n"
            + "  <sometimesIgnore>b</sometimesIgnore>\n"
            + "  <neverIgnore>c</neverIgnore>\n"
            + "</thing>";

        xstream.alias("thing", Thing.class);
        xstream.omitField(Thing.class, "meanwhileDeletedIgnore");

        final Thing out = xstream.fromXML(expectedXml);
        assertThat(out.sometimesIgnore).isEqualTo("b");
        assertThat(out.neverIgnore).isEqualTo("c");
    }

    @Test
    public void testAttributeCanBeOmitted() {
        final String expectedXml = "<thing neverIgnore=\"c\"/>";

        xstream.alias("thing", Thing.class);
        xstream.useAttributeFor(String.class);
        xstream.omitField(Thing.class, "sometimesIgnore");

        final Thing in = new Thing();
        in.alwaysIgnore = "a";
        in.sometimesIgnore = "b";
        in.neverIgnore = "c";
        assertThat(xstream.toXML(in)).isEqualTo(expectedXml);

        final Thing out = xstream.fromXML(expectedXml);
        assertThat(out.sometimesIgnore).isNull();
        assertThat(out.neverIgnore).isEqualTo("c");
    }

    @Test
    public void testExistingFieldsCanBeExplicitlyOmittedAtDeserialization() {
        final String actualXml = ""
            + "<thing>\n"
            + "  <sometimesIgnore>foo</sometimesIgnore>\n"
            + "  <neverIgnore>c</neverIgnore>\n"
            + "</thing>";

        xstream.alias("thing", Thing.class);
        xstream.omitField(Thing.class, "sometimesIgnore");

        final Thing out = xstream.fromXML(actualXml);
        assertThat(out.alwaysIgnore).isNull();
        assertThat(out.sometimesIgnore).isNull();
        assertThat(out.neverIgnore).isEqualTo("c");
    }

    @Test
    public void testExistingFieldsInDerivedClassesCanBeExplicitlyOmittedAtDeserialization() {
        final String actualXml = ""
            + "<thing>\n"
            + "  <sometimesIgnore>b</sometimesIgnore>\n"
            + "  <neverIgnore>c</neverIgnore>\n"
            + "  <derived>foo</derived>\n"
            + "</thing>";

        xstream.alias("thing", DerivedThing.class);
        xstream.omitField(DerivedThing.class, "derived");

        final DerivedThing out = xstream.fromXML(actualXml);
        assertThat(out.alwaysIgnore).isNull();
        assertThat(out.sometimesIgnore).isEqualTo("b");
        assertThat(out.neverIgnore).isEqualTo("c");
        assertThat(out.derived).isNull();
    }

    @Test
    public void testExistingInheritedFieldsCanBeExplicitlyOmittedAtDeserialization() {
        final String actualXml = ""
            + "<thing>\n"
            + "  <sometimesIgnore>foo</sometimesIgnore>\n"
            + "  <neverIgnore>c</neverIgnore>\n"
            + "  <derived>d</derived>\n"
            + "</thing>";

        xstream.alias("thing", DerivedThing.class);
        xstream.omitField(Thing.class, "sometimesIgnore");

        final DerivedThing out = xstream.fromXML(actualXml);
        assertThat(out.alwaysIgnore).isNull();
        assertThat(out.sometimesIgnore).isNull();
        assertThat(out.neverIgnore).isEqualTo("c");
        assertThat(out.derived).isEqualTo("d");
    }

    @Test
    public void testIgnoreUnknownElementsMatchingPattern() {
        final String actualXml = ""
            + "<thing>\n"
            + "  <sometimesIgnore>foo</sometimesIgnore>\n"
            + "  <neverIgnore>c</neverIgnore>\n"
            + "  <foobar>f</foobar>\n"
            + "  <derived>d</derived>\n"
            + "</thing>";

        xstream.alias("thing", DerivedThing.class);
        xstream.omitField(Thing.class, "sometimesIgnore");
        xstream.ignoreUnknownElements("foo.*");

        final DerivedThing out = xstream.fromXML(actualXml);
        assertThat(out.alwaysIgnore).isNull();
        assertThat(out.sometimesIgnore).isNull();
        assertThat(out.neverIgnore).isEqualTo("c");
        assertThat(out.derived).isEqualTo("d");

        try {
            xstream.fromXML(actualXml.replaceAll("foobar", "unknown"));
            fail("Thrown " + ConversionException.class.getName() + " expected");
        } catch (final ConversionException e) {
            final String message = e.getMessage();
            assertThat(e.getMessage().substring(0, message.indexOf('\n')).endsWith(DerivedThing.class.getName()
                + ".unknown")).as(message).isTrue();
        }
    }

    @Test
    public void testIgnoreAllUnknownElements() {
        final String actualXml = ""
            + "<thing>\n"
            + "  <foobar>f</foobar>\n"
            + "  <nested>\n"
            + "    <inner>i</inner>\n"
            + "  </nested>\n"
            + "  <sometimesIgnore>a</sometimesIgnore>\n"
            + "  <neverIgnore>c</neverIgnore>\n"
            + "  <derived>d</derived>\n"
            + "</thing>";

        xstream.alias("thing", Thing.class);
        xstream.ignoreUnknownElements();

        final Thing out = xstream.fromXML(actualXml);
        assertThat(out.alwaysIgnore).isNull();
        assertThat(out.sometimesIgnore).isEqualTo("a");
        assertThat(out.neverIgnore).isEqualTo("c");
    }

    @Test
    public void testIgnoreNonExistingElementsMatchingTypeAlias() {
        xstream.alias("thing", Thing.class);
        xstream.ignoreUnknownElements("string");
        final Thing thing = new Thing();
        final String provided = "" //
            + "<thing>\n"
            + "  <string>string 1</string>\n"
            + "</thing>";
        final String expected = "<thing/>";
        assertWithAsymmetricalXml(thing, provided, expected);
    }

    @Test
    public void testIgnoredElementIsNotInstantiated() {
        xstream.alias("thing", Thing.class);
        xstream.ignoreUnknownElements("int");
        final Thing thing = new Thing();
        final String provided = "" //
            + "<thing>\n"
            + "  <int>invalid</int>\n"
            + "</thing>";
        final String expected = "<thing/>";
        assertWithAsymmetricalXml(thing, provided, expected);
    }

    static class ThingAgain extends Thing {
        private static final long serialVersionUID = 200712L;
        @SuppressWarnings("hiding")
        String sometimesIgnore;

        void setHidden(final String s) {
            super.sometimesIgnore = s;
        }

        String getHidden() {
            return super.sometimesIgnore;
        }
    }

    @Test
    public void testAnOmittedFieldMakesADefinedInAttributeSuperfluous() {
        final ThingAgain in = new ThingAgain();
        in.alwaysIgnore = "a";
        in.setHidden("b");
        in.neverIgnore = "c";
        in.sometimesIgnore = "d";

        xstream.alias("thing", ThingAgain.class);
        xstream.omitField(ThingAgain.class, "sometimesIgnore");

        final String expectedXml = ""
            + "<thing>\n"
            + "  <sometimesIgnore>b</sometimesIgnore>\n"
            + "  <neverIgnore>c</neverIgnore>\n"
            + "</thing>";

        final String actualXml = xstream.toXML(in);
        assertThat(actualXml).isEqualTo(expectedXml);

        final ThingAgain out = xstream.fromXML(expectedXml);
        assertThat(out.alwaysIgnore).isNull();
        assertThat(out.getHidden()).isEqualTo("b");
        assertThat(out.neverIgnore).isEqualTo("c");
        assertThat(out.sometimesIgnore).isNull();
    }

    public static class Member {
        public String name;
    }

    public static class Parent {
        public Member member;
    }

    public static class Child extends Parent {
        @SuppressWarnings("hiding")
        public Member member;

        public void setHidden(final Member member) {
            super.member = member;
        }

        public Member getHidden() {
            return super.member;
        }
    }

    @Test
    public void testIgnoredHiddenElementsAreNotReferenced() {
        final Member member = new Member();
        member.name = "junit";
        final Child child = new Child();
        child.setHidden(child.member = member);

        xstream.alias("child", Child.class);
        xstream.omitField(Child.class, "member");

        final String expectedXml = ""
            + "<child>\n"
            + "  <member>\n"
            + "    <name>junit</name>\n"
            + "  </member>\n"
            + "</child>";

        final String actualXml = xstream.toXML(child);
        assertThat(actualXml).isEqualTo(expectedXml);

        final Child out = xstream.fromXML(expectedXml);
        assertThat(out.member).isNull();
        assertThat(out.getHidden().name).isEqualTo("junit");
    }

    public static class Wrapper {
        public Member member;
        public Parent parent;
    }

    @Test
    public void testIgnoredElementsAreNotReferenced() {
        final Member member = new Member();
        member.name = "junit";
        final Parent parent = new Parent();
        final Wrapper wrapper = new Wrapper();
        parent.member = wrapper.member = member;
        wrapper.parent = parent;

        xstream.alias("wrapper", Wrapper.class);
        xstream.omitField(Wrapper.class, "member");

        final String expectedXml = ""
            + "<wrapper>\n"
            + "  <parent>\n"
            + "    <member>\n"
            + "      <name>junit</name>\n"
            + "    </member>\n"
            + "  </parent>\n"
            + "</wrapper>";

        final String actualXml = xstream.toXML(wrapper);
        assertThat(actualXml).isEqualTo(expectedXml);

        final Wrapper out = xstream.fromXML(expectedXml);
        assertThat(out.member).isNull();
        assertThat(out.parent.member.name).isEqualTo("junit");
    }

    @Test
    public void testReferencedElementsCanBeOmitted() {
        final Member member = new Member();
        member.name = "junit";
        final Wrapper wrapper = new Wrapper();
        wrapper.member = member;

        xstream.alias("wrapper", Wrapper.class);
        xstream.omitField(Wrapper.class, "member2");

        final String expectedXml = ""
            + "<wrapper>\n"
            + "  <member>\n"
            + "    <name>junit</name>\n"
            + "  </member>\n"
            + "  <member2 reference=\"../member\"/>\n"
            + "</wrapper>";

        final Wrapper out = xstream.fromXML(expectedXml);
        assertThat(out.member.name).isEqualTo("junit");
    }

    @Test
    public void testReferencedElementsCanBeIgnored() {
        final Member member = new Member();
        member.name = "junit";
        final Wrapper wrapper = new Wrapper();
        wrapper.member = member;

        xstream.alias("wrapper", Wrapper.class);
        xstream.ignoreUnknownElements();

        final String expectedXml = ""
            + "<wrapper>\n"
            + "  <member>\n"
            + "    <name>junit</name>\n"
            + "  </member>\n"
            + "  <member2 reference=\"../member\"/>\n"
            + "</wrapper>";

        final Wrapper out = xstream.fromXML(expectedXml);
        assertThat(out.member.name).isEqualTo("junit");
    }

    @Test
    public void testOmitFormerOuterClass() {
        final Thing in = new Thing();
        in.alwaysIgnore = "a";
        in.sometimesIgnore = "b";
        in.neverIgnore = "c";

        final String expectedXml = ""
            + "<thing>\n"
            + "  <sometimesIgnore>b</sometimesIgnore>\n"
            + "  <neverIgnore>c</neverIgnore>\n"
            + "</thing>";

        xstream.alias("thing", Thing.class);
        xstream.aliasField("outer-class", Thing.class, "alwaysIgnore");

        final String actualXml = xstream.toXML(in);
        assertThat(actualXml).isEqualTo(expectedXml);

        final String legacyXml = ""
            + "<thing>\n"
            + "  <outer-class>\n"
            + "    <member>some value</member>"
            + "  </outer-class>\n"
            + "  <sometimesIgnore>b</sometimesIgnore>\n"
            + "  <neverIgnore>c</neverIgnore>\n"
            + "</thing>";

        final Thing out = xstream.fromXML(legacyXml);
        assertThat(out).isEqualTo(in);
    }
}
