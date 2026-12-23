/*
 * Copyright (C) 2011, 2012, 2018, 2025 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 11. October 2011 by Joerg Schaible
 */

package acceptance.hibernate;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.TreeMap;
import java.util.TreeSet;

import org.hibernate.Session;
import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.hibernate.util.Hibernate;

import static org.assertj.core.api.Assertions.assertThat;


/**
 * @author J&ouml;rg Schaible
 */
public class HibernateCollectionsTypeCompatibilityTest extends AbstractHibernateAcceptanceTest {

    @Test
    public void testPersistentBag() throws Exception {
        assertXmlEquals(new ArrayList<>(), newHibernateCollection(Hibernate.PersistentBag, Collections
            .emptyList()));
    }

    @Test
    public void testPersistentList() throws Exception {
        assertXmlEquals(new ArrayList<>(), newHibernateCollection(Hibernate.PersistentList, Collections
            .emptyList()));
    }

    @Test
    public void testPersistentMap() throws Exception {
        assertXmlEquals(new HashMap<>(), newHibernateCollection(Hibernate.PersistentMap, Collections
            .emptyMap()));
    }

    @Test
    public void testPersistentSet() throws Exception {
        assertXmlEquals(new HashSet<>(), newHibernateCollection(Hibernate.PersistentSet, Collections.emptySet()));
    }

    @Test
    public void testPersistentSortedMap() throws Exception {
        assertXmlEquals(new TreeMap<>(), newHibernateCollection(Hibernate.PersistentSortedMap,
            new TreeMap<>()));
    }

    @Test
    public void testPersistentSortedSet() throws Exception {
        assertXmlEquals(new TreeSet<>(), newHibernateCollection(Hibernate.PersistentSortedSet,
            new TreeSet<>()));
    }

    private Object newHibernateCollection(final Class<?> type, final Object secondArg) throws Exception {
        // since Hibernate 7.4 the collection constructors dereference the session, so a real one is required
        try (final Session session = getSessionFactory().openSession()) {
            final Constructor<?>[] ctors = type.getConstructors();
            for (final Constructor<?> ctor : ctors) {
                if (ctor.getParameterTypes().length == 2
                    && ctor.getParameterTypes()[1].isAssignableFrom(secondArg.getClass())) {
                    return ctor.newInstance(session, secondArg);
                }
            }
            throw new AssertionError("no suitable constructor found for " + type);
        }
    }

    private void assertXmlEquals(final Object reference, final Object hibernateCollection) {
        final String expectedXml = xstream.toXML(reference);
        final String loadedXml = xstream.toXML(hibernateCollection);
        assertThat(loadedXml).isEqualTo(expectedXml);
    }
}
