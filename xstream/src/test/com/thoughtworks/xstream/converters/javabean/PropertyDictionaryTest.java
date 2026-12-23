/*
 * Copyright (C) 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2011, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 12. April 2005 by Joe Walnes
 */
package com.thoughtworks.xstream.converters.javabean;

import java.beans.PropertyDescriptor;
import java.util.Iterator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;


public class PropertyDictionaryTest {

    private PropertyDictionary propertyDictionary;

    @BeforeEach
    protected void setUp() throws Exception {
        propertyDictionary = new PropertyDictionary();
    }

    /**
     * Test class: three serializable properties, one with a all capital name, two others non serializable, one
     * readable, one writable, and another and a lonely field
     */
    class SomeClass {
        private String a;

        private String URL;

        private String c;

        private String d;

        @SuppressWarnings("unused")
        private String e;

        @SuppressWarnings("unused")
        private String f;

        public String getA() {
            return a;
        }

        public void setA(final String a) {
            this.a = a;
        }

        public String getURL() {
            return URL;
        }

        public void setURL(final String url) {
            URL = url;
        }

        public String getC() {
            return c;
        }

        public void setC(final String c) {
            this.c = c;
        }

        public String getD() {
            return d;
        }

        public void setE(final String e) {
            this.e = e;
        }
    }

    @Test
    public void testListsFieldsInClassInDefinitionOrder() {
        final Iterator<BeanProperty> beanProperties = propertyDictionary.serializablePropertiesFor(SomeClass.class);
        assertThat(beanProperties.next().getName()).isEqualTo("URL");
        assertThat(beanProperties.next().getName()).isEqualTo("a");
        assertThat(beanProperties.next().getName()).isEqualTo("c");
        assertThat(beanProperties.hasNext()).as("No more fields should be present").isFalse();

        final Iterator<PropertyDescriptor> propertyDesc = propertyDictionary.propertiesFor(SomeClass.class);
        assertThat(propertyDesc.next().getName()).isEqualTo("URL");
        assertThat(propertyDesc.next().getName()).isEqualTo("a");
        assertThat(propertyDesc.next().getName()).isEqualTo("c");
        assertThat(propertyDesc.next().getName()).isEqualTo("d");
        assertThat(propertyDesc.next().getName()).isEqualTo("e");
        assertThat(propertyDesc.hasNext()).as("No more fields should be present").isFalse();
    }

    /**
     * Test subclassing and private properties
     */
    class SpecialClass extends SomeClass {
        private String brilliant;

        public String getBrilliant() {
            return brilliant;
        }

        public void setBrilliant(final String brilliant) {
            this.brilliant = brilliant;
        }

        public String getPrivate() {
            return null;
        }

        @SuppressWarnings("unused")
        private void setPrivate(final String string) {

        }
    }

    @Test
    public void testIncludesFieldsInSuperClasses() {
        final Iterator<BeanProperty> beanProperties = propertyDictionary.serializablePropertiesFor(SpecialClass.class);
        assertThat(beanProperties.next().getName()).isEqualTo("URL");
        assertThat(beanProperties.next().getName()).isEqualTo("a");
        assertThat(beanProperties.next().getName()).isEqualTo("brilliant");
        assertThat(beanProperties.next().getName()).isEqualTo("c");
        assertThat(beanProperties.hasNext()).as("No more fields should be present").isFalse();

        final Iterator<PropertyDescriptor> propertyDesc = propertyDictionary.propertiesFor(SpecialClass.class);
        assertThat(propertyDesc.next().getName()).isEqualTo("URL");
        assertThat(propertyDesc.next().getName()).isEqualTo("a");
        assertThat(propertyDesc.next().getName()).isEqualTo("brilliant");
        assertThat(propertyDesc.next().getName()).isEqualTo("c");
        assertThat(propertyDesc.next().getName()).isEqualTo("d");
        assertThat(propertyDesc.next().getName()).isEqualTo("e");
        assertThat(propertyDesc.next().getName()).isEqualTo("private");
        assertThat(propertyDesc.hasNext()).as("No more fields should be present").isFalse();
    }
}
