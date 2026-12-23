/*
 * Copyright (C) 2004, 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2009, 2010, 2011, 2014, 2015, 2018, 2021 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 30. July 2011 by Joerg Schaible by merging AbstractCircularReferenceTest,
 * AbstractDuplicateReferenceTest, AbstractNestedCircularReferenceTest and
 * AbstractReplacedReferenceTest.
 */
package com.thoughtworks.acceptance;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.thoughtworks.acceptance.objects.StandardObject;
import com.thoughtworks.acceptance.someobjects.WithNamedList;
import com.thoughtworks.xstream.converters.ConversionException;
import com.thoughtworks.xstream.converters.basic.AbstractSingleValueConverter;
import com.thoughtworks.xstream.converters.enums.SimpleEnum;
import com.thoughtworks.xstream.core.AbstractReferenceMarshaller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


public abstract class AbstractReferenceTest extends AbstractAcceptanceTest {
    @Override
    @BeforeEach
    protected void setUp() throws Exception {
        super.setUp();
        xstream.alias("person", Person.class);
        xstream.alias("thing", Thing.class);
        xstream.allowTypesByWildcard(AbstractReferenceTest.class.getName() + "$*");
    }

    @Test
    public void testReferencesAreWorking() {

        final Thing sameThing = new Thing("hello");
        final Thing anotherThing = new Thing("hello");

        final List<Thing> list = new ArrayList<>();
        list.add(sameThing);
        list.add(sameThing);
        list.add(anotherThing);

        final String xml = xstream.toXML(list);
        final List<Thing> result = xstream.fromXML(xml);

        assertThat(result).isEqualTo(list);
    }

    @Test
    public void testReferencesAreTheSameObjectWhenDeserialized() {

        final Thing sameThing = new Thing("hello");
        final Thing anotherThing = new Thing("hello");

        final List<Thing> list = new ArrayList<>();
        list.add(sameThing);
        list.add(sameThing);
        list.add(anotherThing);

        final String xml = xstream.toXML(list);
        final List<Thing> result = xstream.fromXML(xml);

        final Thing t0 = result.get(0);
        final Thing t1 = result.get(1);
        final Thing t2 = result.get(2);

        assertThat(t1).isSameAs(t0);

        t0.field = "bye";

        assertThat(t0.field).isEqualTo("bye");
        assertThat(t1.field).isEqualTo("bye");
        assertThat(t2.field).isEqualTo("hello");

    }

    public static class Thing extends StandardObject {
        private static final long serialVersionUID = 201107L;
        public String field;

        public Thing(final String field) {
            this.field = field;
        }
    }

    public static class MultRef<T> {
        @SuppressWarnings("unchecked")
        public T s1 = (T)new Object();
        public T s2 = s1;
    }

    @Test
    public void testMultipleReferencesToObjectsWithNoChildren() {
        final MultRef<?> in = new MultRef<>();
        assertThat(in.s2).isSameAs(in.s1);

        final String xml = xstream.toXML(in);
        final MultRef<?> out = xstream.fromXML(xml);

        assertThat(out.s2).isSameAs(out.s1);
    }

    @Test
    public void testReferencesNotUsedForImmutableValueTypes() throws URISyntaxException {
        final MultRef<URI> in = new MultRef<>();
        in.s1 = new URI("urn:xstream:1.5");
        in.s2 = in.s1;

        final String xml = xstream.toXML(in);
        final MultRef<Integer> out = xstream.fromXML(xml);

        // the MultRef<Integer> declaration is a deliberate lie (the fields deserialize
        // back as URI); cast to Object so that no checkcast to Integer is emitted,
        // exactly like the former junit3 assertEquals(Object, Object) comparison
        assertThat((Object) out.s2).isEqualTo(out.s1);
        assertThat((Object) out.s2).isNotSameAs(out.s1);
    }

    @Test
    public void testReferencesUsedForMutableValueTypes() {
        final MultRef<StringBuffer> in = new MultRef<>();
        in.s1 = new StringBuffer("hi");
        in.s2 = in.s1;

        final String xml = xstream.toXML(in);
        final MultRef<StringBuffer> out = xstream.fromXML(xml);

        final StringBuffer buffer = out.s2;
        buffer.append("bye");

        assertThat(out.s1.toString()).isEqualTo("hibye");
        assertThat(out.s2).isSameAs(out.s1);
    }

    @Test
    public void testReferencesToImplicitCollectionIsNotPossible() {
        xstream.alias("strings", WithNamedList.class);
        xstream.addImplicitCollection(WithNamedList.class, "things");
        @SuppressWarnings("unchecked")
        final WithNamedList<String>[] wls = new WithNamedList[]{
            new WithNamedList<String>("foo"), new WithNamedList<String>("bar")};
        wls[0].things.add("Hello");
        wls[0].things.add("Daniel");
        wls[1].things = wls[0].things;

        try {
            xstream.toXML(wls);
            fail("Thrown "
                + AbstractReferenceMarshaller.ReferencedImplicitElementException.class.getName()
                + " expected");
        } catch (final AbstractReferenceMarshaller.ReferencedImplicitElementException e) {
            // OK
        }
    }

    @Test
    public void testReferencesToElementsOfImplicitCollectionIsPossible() {
        xstream.alias("strings", WithNamedList.class);
        xstream.addImplicitCollection(WithNamedList.class, "things");
        @SuppressWarnings("unchecked")
        final WithNamedList<Object>[] wls = new WithNamedList[]{
            new WithNamedList<String>("foo"), new WithNamedList<String>("bar")};
        wls[0].things.add("Hello");
        wls[0].things.add("Daniel");
        wls[1].things.add(wls[0]);

        final String xml = xstream.toXML(wls);
        final WithNamedList<Object>[] out = xstream.fromXML(xml);

        assertThat(out[1].things.get(0)).isSameAs(out[0]);
    }

    @Test
    public void testReferencesToElementsOfNthImplicitCollectionIsPossible() {
        xstream.alias("strings", WithNamedList.class);
        xstream.addImplicitCollection(WithNamedList.class, "things");
        @SuppressWarnings("unchecked")
        final WithNamedList<Object>[] wls = new WithNamedList[]{
            new WithNamedList<String>("foo"), new WithNamedList<String>("bar"), new WithNamedList<String>("foobar")};
        wls[1].things.add("Hello");
        wls[1].things.add("Daniel");
        wls[2].things.add(wls[1]);

        final String xml = xstream.toXML(wls);
        final WithNamedList<Object>[] out = xstream.fromXML(xml);

        assertThat(out[2].things.get(0)).isSameAs(out[1]);
    }

    @Test
    public void testThrowsForInvalidReference() {
        final String xml = "" //
            + "<list>\n"
            + "  <thing>\n"
            + "    <field>Hello</field>\n"
            + "  </thing>\n"
            + "  <thing reference=\"foo\">\n"
            + "</list>";

        try {
            xstream.fromXML(xml);
            fail("Thrown " + ConversionException.class.getName() + " expected");
        } catch (final ConversionException e) {
            assertThat(e.get("reference")).isEqualTo("foo");
        }
    }

    public static class Person {
        public String firstname;
        public Person likes;
        public Person loathes;

        public Person(final String name) {
            firstname = name;
        }
    }

    static class LinkedElement {
        String name;
        LinkedElement next;

        LinkedElement(final String name) {
            this.name = name;
        }
    }

    static class TreeElement {
        StringBuffer name;
        TreeElement left;
        TreeElement right;

        TreeElement(final StringBuffer name) {
            this.name = name;
        }

        TreeElement(final String name) {
            this.name = new StringBuffer(name);
        }
    }

    @Test
    public void testCircularReference() {
        final Person bob = new Person("bob");
        final Person jane = new Person("jane");
        bob.likes = jane;
        jane.likes = bob;

        final String xml = xstream.toXML(bob);

        final Person bobOut = xstream.fromXML(xml);
        assertThat(bobOut.firstname).isEqualTo("bob");
        final Person janeOut = bobOut.likes;

        assertThat(janeOut.firstname).isEqualTo("jane");

        assertThat(janeOut).isSameAs(bobOut.likes);
        assertThat(janeOut.likes).isSameAs(bobOut);
    }

    @Test
    public void testCircularReferenceToSelf() {
        final Person bob = new Person("bob");
        bob.likes = bob;

        final String xml = xstream.toXML(bob);

        final Person bobOut = xstream.fromXML(xml);
        assertThat(bobOut.firstname).isEqualTo("bob");
        assertThat(bobOut.likes).isSameAs(bobOut);
    }

    @Test
    public void testDeepCircularReferences() {
        final Person bob = new Person("bob");
        final Person jane = new Person("jane");
        final Person ann = new Person("ann");
        final Person poo = new Person("poo");

        bob.likes = jane;
        bob.loathes = ann;
        ann.likes = jane;
        ann.loathes = poo;
        poo.likes = jane;
        poo.loathes = ann;
        jane.likes = jane;
        jane.loathes = bob;

        final String xml = xstream.toXML(bob);
        final Person bobOut = xstream.fromXML(xml);
        final Person janeOut = bobOut.likes;
        final Person annOut = bobOut.loathes;
        final Person pooOut = annOut.loathes;

        assertThat(bobOut.firstname).isEqualTo("bob");
        assertThat(janeOut.firstname).isEqualTo("jane");
        assertThat(annOut.firstname).isEqualTo("ann");
        assertThat(pooOut.firstname).isEqualTo("poo");

        assertThat(bobOut.likes).isSameAs(janeOut);
        assertThat(bobOut.loathes).isSameAs(annOut);
        assertThat(annOut.likes).isSameAs(janeOut);
        assertThat(annOut.loathes).isSameAs(pooOut);
        assertThat(pooOut.likes).isSameAs(janeOut);
        assertThat(pooOut.loathes).isSameAs(annOut);
        assertThat(janeOut.likes).isSameAs(janeOut);
        assertThat(janeOut.loathes).isSameAs(bobOut);
    }

    public static class WeirdThing implements Serializable {
        private static final long serialVersionUID = 201107L;
        public transient Object anotherObject;
        final NestedThing nestedThing = new NestedThing();

        private void readObject(final ObjectInputStream in) throws IOException, ClassNotFoundException {
            in.defaultReadObject();
            anotherObject = in.readObject();
        }

        private void writeObject(final ObjectOutputStream out) throws IOException {
            out.defaultWriteObject();
            out.writeObject(anotherObject);
        }

        private class NestedThing implements Serializable {
            private static final long serialVersionUID = 201107L;

            private void readObject(final ObjectInputStream in) throws IOException, ClassNotFoundException {
                in.defaultReadObject();
            }

            private void writeObject(final ObjectOutputStream out) throws IOException {
                out.defaultWriteObject();
            }

        }
    }

    @Test
    public void testWeirdCircularReference() {
        // I cannot fully explain what's special about WeirdThing, however without ensuring that
        // a reference is only
        // put in the references map once, this fails.

        // This case was first noticed when serializing JComboBox, deserializing it and then
        // serializing it again.
        // Upon the second serialization, it would cause the Sun 1.4.1 JVM to crash:
        // Object in = new javax.swing.JComboBox();
        // Object out = xstream.fromXML(xstream.toXML(in));
        // xstream.toXML(out); ....causes JVM crash on 1.4.1

        // WeirdThing is the least possible code I can create to reproduce the problem.

        // This also fails for JRockit 1.4.2 deeply nested, when it tries to set the final field
        // AbstractNestedCircularReferenceTest$WeirdThing$NestedThing$this$1.

        // setup
        final WeirdThing in = new WeirdThing();
        in.anotherObject = in;

        final String xml = xstream.toXML(in);
        // System.out.println(xml + "\n");

        // execute
        final WeirdThing out = xstream.fromXML(xml);

        // verify
        assertThat(out.anotherObject).isSameAs(out);
    }

    public static class TreeData implements Serializable {
        private static final long serialVersionUID = 201107L;
        String data;
        TreeData parent;
        List<TreeData> children;

        public TreeData(final String data) {
            this.data = data;
            children = new ArrayList<>();
        }

        private TreeData(final TreeData clone) {
            data = clone.data;
            parent = clone.parent;
            children = clone.children;
        }

        public void add(final TreeData child) {
            child.parent = this;
            children.add(child);
        }

        @Override
        public int hashCode() {
            final int prime = 31;
            int result = 1;
            result = prime * result + (children == null ? 0 : children.hashCode());
            result = prime * result + (data == null ? 0 : data.hashCode());
            return result;
        }

        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if (!(obj instanceof TreeData)) {
                return false;
            }
            final TreeData other = (TreeData)obj;
            if (children == null) {
                if (other.children != null) {
                    return false;
                }
            } else if (!children.equals(other.children)) {
                return false;
            }
            if (data == null) {
                if (other.data != null) {
                    return false;
                }
            } else if (!data.equals(other.data)) {
                return false;
            }
            return true;
        }

        protected Object writeReplace() {
            if (getClass() == TreeData.class) {
                return this;
            }
            return new TreeData(this);
        }
    }

    public abstract void testReplacedReference();

    public void replacedReference(final String expectedXml) {
        final TreeData parent = new TreeData("parent");
        parent.add(new TreeData("child") {
            private static final long serialVersionUID = 201107L;
            // anonymous type
        });

        xstream.alias("element", TreeData.class);
        xstream.alias("anonymous-element", parent.children.get(0).getClass());

        assertThat(xstream.toXML(parent)).isEqualTo(expectedXml);
        final TreeData clone = xstream.fromXML(expectedXml);
        assertThat(clone).isEqualTo(parent);
    }

    static class Email extends StandardObject {
        private static final long serialVersionUID = 201107L;
        String email;
        final Email alias;

        Email(final String email) {
            this(email, null);
        }

        Email(final String email, final Email alias) {
            this.email = email;
            this.alias = alias;
        }
    }

    static class EmailList extends StandardObject {
        private static final long serialVersionUID = 201107L;
        List<Email> addresses = new ArrayList<>();
        Email main;
    }

    @Test
    public void testReferenceElementInImplicitCollection() {
        final EmailList emails = new EmailList();
        emails.addresses.add(new Email("private@joewalnes.com"));
        emails.addresses.add(new Email("joe@joewalnes.com"));
        emails.addresses.add(new Email("joe.walnes@thoughtworks.com"));
        emails.addresses.add(new Email("joe@thoughtworks.com", emails.addresses.get(2)));
        emails.main = emails.addresses.get(1);

        xstream.addImplicitCollection(EmailList.class, "addresses", "address", Email.class);
        final String xml = xstream.toXML(emails);
        assertThat(xstream.<EmailList>fromXML(xml)).isEqualTo(emails);
    }

    static class EmailArray extends StandardObject {
        private static final long serialVersionUID = 201107L;
        Email[] addresses;
        Email main;
    }

    @Test
    public void testReferenceElementInImplicitArrays() {
        final EmailArray emails = new EmailArray();
        final Email alias = new Email("joe.walnes@thoughtworks.com");
        emails.addresses = new Email[]{
            new Email("private@joewalnes.com"), new Email("joe@joewalnes.com"), alias, new Email("joe@thoughtworks.com",
                alias)};
        emails.main = emails.addresses[1];

        xstream.addImplicitArray(EmailArray.class, "addresses", "address");
        final String xml = xstream.toXML(emails);
        assertThat(xstream.<EmailArray>fromXML(xml)).isEqualTo(emails);
    }

    @Test
    public void testImmutableInstancesAreNotReferenced() {
        xstream.addImmutableType(Thing.class, false);

        final Thing sameThing = new Thing("hello");
        final Thing anotherThing = new Thing("hello");

        final List<Thing> list = new ArrayList<>();
        list.add(sameThing);
        list.add(sameThing);
        list.add(anotherThing);

        final String xml = xstream.toXML(list);
        final List<Thing> result = xstream.fromXML(xml);

        final Thing t0 = result.get(0);
        final Thing t1 = result.get(1);
        result.get(2);

        assertThat(t1).isEqualTo(t0);
        assertThat(t1).isNotSameAs(t0);
    }

    @Test
    public void testImmutableInstancesCanBeDereferenced() {

        final Thing sameThing = new Thing("hello");
        final Thing anotherThing = new Thing("hello");

        final List<Thing> list = new ArrayList<>();
        list.add(sameThing);
        list.add(sameThing);
        list.add(anotherThing);

        final String xml = xstream.toXML(list);

        xstream.addImmutableType(Thing.class, false);

        try {
            xstream.fromXML(xml);
            fail("Thrown " + ConversionException.class.getName() + " expected");
        } catch (final ConversionException e) {
            assertThat(e.get("referenced-type")).isEqualTo(Thing.class.getName());
        }

        xstream.addImmutableType(Thing.class, true);

        final List<Thing> result = xstream.fromXML(xml);

        final Thing t0 = result.get(0);
        final Thing t1 = result.get(1);
        final Thing t2 = result.get(2);

        assertThat(t1).isSameAs(t0);
        assertThat(t2).isNotSameAs(t0);
        assertThat(t2).isEqualTo(t0);
    }

    private static class ThingConverter extends AbstractSingleValueConverter {

        @Override
        public boolean canConvert(final Class<?> type) {
            return type == Thing.class;
        }

        @Override
        public Object fromString(final String str) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String toString(final Object obj) {
            return ((Thing)obj).field;
        }
    }

    @Test
    public void testImmutableEnumInstancesCanBeDereferenced() {

        final Thing green = new Thing("GREEN");
        final List<Thing> list = new ArrayList<>();
        list.add(green);
        list.add(green);

        xstream.allowTypes(SimpleEnum.class);
        xstream.alias("simple", Thing.class);
        xstream.registerConverter(new ThingConverter());
        final String xml = xstream.toXML(list);

        xstream.alias("simple", SimpleEnum.class);

        try {
            xstream.fromXML(xml);
            fail("Thrown " + ConversionException.class.getName() + " expected");
        } catch (final ConversionException e) {
            assertThat(e.get("referenced-type")).isEqualTo(SimpleEnum.class.getName());
        }

        xstream.addImmutableType(SimpleEnum.class, true);

        final List<SimpleEnum> result = xstream.fromXML(xml);

        final SimpleEnum se0 = result.get(0);
        final SimpleEnum se1 = result.get(1);

        assertThat(se1).isSameAs(se0);
    }
}
