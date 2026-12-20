/*
 * Copyright (C) 2026 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 */
package com.thoughtworks.xstream.mapper;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.ForbiddenClassException;
import com.thoughtworks.xstream.security.NoTypePermission;

import junit.framework.TestCase;

/**
 * Regression tests for CachingMapper: the success marker cached by checkPermissions caused
 * (F1) a ClassCastException in realClass for the same type name and (F2) a silent bypass
 * of permission revocation (addPermission(NoTypePermission.NONE)). Latent upstream, made
 * reachable in the fork by the CVE-2026-154293 fix (RecordConverter calls
 * mapper.checkPermissions for record classes).
 */
public class CachingMapperTest extends TestCase {

    public static class Bean {
        private String value;

        public Bean() {
        }

        public Bean(final String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    public record RecA(RecB field) {
    }

    public record RecB(String value) {
    }

    /** F1 (T1): checkPermissions success followed by realClass for the same name must not throw CCE. */
    public void testCheckPermissionsThenRealClassSameName() {
        final XStream xs = new XStream();
        xs.allowTypes(Bean.class);
        final Mapper mapper = xs.getMapper();
        mapper.checkPermissions(Bean.class);
        final Class<?> resolved = mapper.realClass(Bean.class.getName());
        assertSame(Bean.class, resolved);
    }

    /** F1 (T2): two documents on the same XStream instance — the second must not throw CCE. */
    public void testTwoDocumentsOnSameInstance() {
        final XStream xs = new XStream();
        xs.allowTypes(RecA.class, RecB.class);
        final String doc1 = xs.toXML(new RecA(new RecB("hi")));
        final Object o1 = xs.fromXML(doc1);
        assertEquals(new RecA(new RecB("hi")), o1);
        final String doc2 = xs.toXML(new RecB("there"));
        final Object o2 = xs.fromXML(doc2);
        assertEquals(new RecB("there"), o2);
    }

    /** F2 (T5): permission revocation must not be bypassed via the cache (nested-record path). */
    public void testPermissionRevocationNotBypassedByCache() {
        final XStream xs = new XStream();
        xs.allowTypes(RecA.class, RecB.class);
        final String doc1 = xs.toXML(new RecA(new RecB("hi")));
        xs.fromXML(doc1);
        xs.addPermission(NoTypePermission.NONE);
        try {
            // nested record: RecordConverter.classForName calls mapper.checkPermissions
            // directly — pre-fix, the cached success marker causes a silent bypass (F2)
            xs.fromXML(xs.toXML(new RecA(new RecB("there"))));
            fail("ForbiddenClassException expected after addPermission(NoTypePermission.NONE)");
        } catch (final ForbiddenClassException expected) {
            // the revocation is enforced — ok
        }
    }
}
