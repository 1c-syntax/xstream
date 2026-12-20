/*
 * Copyright (C) 2004 Joe Walnes.
 * Copyright (C) 2006, 2007, 2018, 2026 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 14. May 2004 by Joe Walnes
 */
package com.thoughtworks.xstream.converters.reflection;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import org.mockito.InOrder;

import junit.framework.TestCase;

public abstract class AbstractReflectionProviderTest extends TestCase {

    protected ReflectionProvider reflectionProvider;

    public abstract ReflectionProvider createReflectionProvider();

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        reflectionProvider = createReflectionProvider();
    }

    public void testConstructsStandardClass() {
        assertCanCreate(OuterClass.class);
    }

    public void testConstructsStaticInnerClass() {
        assertCanCreate(PublicStaticInnerClass.class);
    }

    public static class WithFields {
        @SuppressWarnings("unused")
        private int a;
        private int b = 2;

        public int getParentB() {
            return b;
        }
    }

    public void testVisitsEachFieldInClass() {
        // setup
        final ReflectionProvider.Visitor visitor = mock(ReflectionProvider.Visitor.class);

        // execute
        reflectionProvider.visitSerializableFields(new WithFields(), visitor);

        // verify
        verify(visitor).visit(eq("a"), eq(int.class), eq(WithFields.class), any());
        verify(visitor).visit(eq("b"), eq(int.class), eq(WithFields.class), any());
        verifyNoMoreInteractions(visitor);
    }

    public static class SubClassWithFields extends WithFields {
        @SuppressWarnings("unused")
        private int c;
    }

    public void testVisitsEachFieldInHeirarchy() {
        // setup
        final ReflectionProvider.Visitor visitor = mock(ReflectionProvider.Visitor.class);

        // execute
        reflectionProvider.visitSerializableFields(new SubClassWithFields(), visitor);

        // verify
        verify(visitor).visit(eq("a"), eq(int.class), eq(WithFields.class), any());
        verify(visitor).visit(eq("b"), eq(int.class), eq(WithFields.class), any());
        verify(visitor).visit(eq("c"), eq(int.class), eq(SubClassWithFields.class), any());
        verifyNoMoreInteractions(visitor);
    }

    public static class SubClassWithHiddenFields extends WithFields {
        private int b = 3;

        public int getChildB() {
            return b;
        }
    }

    public void testVisitsFieldsHiddenBySubclass() {
        // setup
        final ReflectionProvider.Visitor visitor = mock(ReflectionProvider.Visitor.class);

        // execute
        reflectionProvider.visitSerializableFields(new SubClassWithHiddenFields(), visitor);

        // verify — order of the two visit("b") calls preserved from the jmock original (.id/.after)
        final InOrder inOrder = inOrder(visitor);
        inOrder.verify(visitor).visit(eq("b"), eq(int.class), eq(WithFields.class), any());
        inOrder.verify(visitor).visit(eq("b"), eq(int.class), eq(SubClassWithHiddenFields.class), any());
        verify(visitor).visit(eq("a"), any(), any(), any());
        verifyNoMoreInteractions(visitor);
    }

    public void testWritesHiddenFields() {
        final SubClassWithHiddenFields o = new SubClassWithHiddenFields();
        reflectionProvider.writeField(o, "b", Integer.valueOf(10), null);
        reflectionProvider.writeField(o, "b", Integer.valueOf(20), WithFields.class);
        assertEquals(10, o.getChildB());
        assertEquals(20, o.getParentB());
    }

    protected void assertCanCreate(final Class<?> type) {
        final Object result = reflectionProvider.newInstance(type);
        assertEquals(type, result.getClass());
    }

    protected void assertCannotCreate(final Class<?> type) {
        try {
            reflectionProvider.newInstance(type);
            fail("Should not have been able to newInstance " + type);
        } catch (final ObjectAccessException goodException) {
        }
    }

    public static class PublicStaticInnerClass {}

}

class OuterClass {}
