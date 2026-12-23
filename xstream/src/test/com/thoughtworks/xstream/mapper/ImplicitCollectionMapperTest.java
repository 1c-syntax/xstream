/*
 * Copyright (C) 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2011, 2013, 2016 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 * 
 * Created on 16. February 2005 by Joe Walnes
 */
package com.thoughtworks.xstream.mapper;

import java.util.Map;

import org.junit.jupiter.api.Test;

import com.thoughtworks.acceptance.objects.Hardware;
import com.thoughtworks.acceptance.objects.OpenSourceSoftware;
import com.thoughtworks.acceptance.objects.Product;
import com.thoughtworks.acceptance.objects.SampleLists;
import com.thoughtworks.acceptance.objects.SampleMaps;
import com.thoughtworks.acceptance.objects.Software;
import com.thoughtworks.xstream.core.ClassLoaderReference;
import com.thoughtworks.xstream.core.JVM;

import static org.assertj.core.api.Assertions.assertThat;

public class ImplicitCollectionMapperTest {

    private ImplicitCollectionMapper implicitCollections = new ImplicitCollectionMapper(
        new DefaultMapper(new ClassLoaderReference(null)), JVM.newReflectionProvider());

    @Test
    public void testAllowsFieldsToBeMarkedAsImplicitCollectionsToBeAdded() {
        implicitCollections.add(SampleLists.class, "good", null);
        assertThat(implicitCollections.getImplicitCollectionDefForFieldName(SampleLists.class, "good")).isNotNull();
        assertThat(implicitCollections.getFieldNameForItemTypeAndName(SampleLists.class, Object.class, null)).isEqualTo("good");
    }

    @Test
    public void testDoesNotMarkFieldsAsImplicitCollectionByDefault() {
        assertThat(implicitCollections.getImplicitCollectionDefForFieldName(SampleLists.class, "good")).isNull();
        assertThat(implicitCollections.getFieldNameForItemTypeAndName(SampleLists.class, Object.class, null)).isNull();
    }

    @Test
    public void testAllowsFieldsToBeMarkedBasedOnItemType() {
        implicitCollections.add(SampleLists.class, "good", Software.class);
        implicitCollections.add(SampleLists.class, "bad", Hardware.class);
        assertThat(implicitCollections.getImplicitCollectionDefForFieldName(SampleLists.class, "bad")).isNotNull();
        assertThat(implicitCollections.getImplicitCollectionDefForFieldName(SampleLists.class, "good")).isNotNull();
        assertThat(implicitCollections.getFieldNameForItemTypeAndName(SampleLists.class, Software.class, null)).isEqualTo("good");
        assertThat(implicitCollections.getFieldNameForItemTypeAndName(SampleLists.class, Hardware.class, null)).isEqualTo("bad");
    }

    @Test
    public void testIncludesSubClassesWhenCheckingItemType() {
        implicitCollections.add(SampleLists.class, "good", Software.class);
        assertThat(implicitCollections.getFieldNameForItemTypeAndName(SampleLists.class, OpenSourceSoftware.class, null)).isEqualTo("good");
        assertThat(implicitCollections.getFieldNameForItemTypeAndName(SampleLists.class, Hardware.class, null)).isNull();
    }

    @Test
    public void testAllowsFieldsToBeMarkedAsNamedImplicitCollectionsToBeAdded() {
        implicitCollections.add(SampleLists.class, "good", "good-item", Object.class);
        implicitCollections.add(SampleLists.class, "bad", null);
        Mapper.ImplicitCollectionMapping mappingGood = implicitCollections.getImplicitCollectionDefForFieldName(SampleLists.class, "good");
        assertThat(mappingGood).isNotNull();
        assertThat(mappingGood.getItemFieldName()).isEqualTo("good-item");
        assertThat(mappingGood.getItemType()).isEqualTo(Object.class);
        assertThat(mappingGood.getFieldName()).isEqualTo("good");

        Mapper.ImplicitCollectionMapping mappingBad = implicitCollections.getImplicitCollectionDefForFieldName(SampleLists.class, "bad");
        assertThat(mappingBad).isNotNull();
        assertThat(mappingBad.getItemFieldName()).isNull();
        assertThat(mappingBad.getItemType()).isNull();

        assertThat(implicitCollections.getFieldNameForItemTypeAndName(SampleLists.class, Object.class, "good-item")).isEqualTo("good");
        assertThat(implicitCollections.getFieldNameForItemTypeAndName(SampleLists.class, Object.class, null)).isEqualTo("bad");
    }

    @Test
    public void testAllowsFieldsToBeMarkedBasedOnItemFieldName() {
        implicitCollections.add(SampleLists.class, "good", "good-item", Object.class);
        implicitCollections.add(SampleLists.class, "bad", "bad-item", Object.class);
        Mapper.ImplicitCollectionMapping mappingGood = implicitCollections.getImplicitCollectionDefForFieldName(SampleLists.class, "good");
        assertThat(mappingGood).isNotNull();
        assertThat(mappingGood.getItemFieldName()).isEqualTo("good-item");
        assertThat(mappingGood.getItemType()).isEqualTo(Object.class);
        assertThat(mappingGood.getFieldName()).isEqualTo("good");

        Mapper.ImplicitCollectionMapping mappingBad = implicitCollections.getImplicitCollectionDefForFieldName(SampleLists.class, "bad");
        assertThat(mappingBad).isNotNull();
        assertThat(mappingBad.getItemFieldName()).isEqualTo("bad-item");
        assertThat(mappingBad.getItemType()).isEqualTo(Object.class);
        assertThat(mappingBad.getFieldName()).isEqualTo("bad");

        assertThat(implicitCollections.getFieldNameForItemTypeAndName(SampleLists.class, Object.class, "good-item")).isEqualTo("good");
        assertThat(implicitCollections.getFieldNameForItemTypeAndName(SampleLists.class, Object.class, "bad-item")).isEqualTo("bad");
    }

    @Test
    public void testIncludesSubClassesWhenCheckingItemTypeForNamedImplicitCollections() {
        implicitCollections.add(SampleLists.class, "good", "good-item", Software.class);
        assertThat(implicitCollections.getFieldNameForItemTypeAndName(SampleLists.class, OpenSourceSoftware.class, "good-item")).isEqualTo("good");
        assertThat(implicitCollections.getFieldNameForItemTypeAndName(SampleLists.class, Hardware.class, null)).isNull();
    }

    @Test
    public void testGetItemTypeForItemFieldName() {
        implicitCollections.add(SampleLists.class, "good", "good-item", Software.class);
        implicitCollections.add(SampleLists.class, "bad", "bad-item", Product.class);

        assertThat(implicitCollections.getItemTypeForItemFieldName(SampleLists.class, "good-item")).isEqualTo(Software.class);
        assertThat(implicitCollections.getItemTypeForItemFieldName(SampleLists.class, "bad-item")).isEqualTo(Product.class);
    }

    @Test
    public void testAllowsFieldsToBeMarkedAsImplicitMapsToBeAdded() {
        implicitCollections.add(SampleMaps.class, "good", null);
        assertThat(implicitCollections.getImplicitCollectionDefForFieldName(SampleMaps.class, "good")).isNotNull();
        assertThat(implicitCollections.getFieldNameForItemTypeAndName(SampleMaps.class, Map.Entry.class, null)).isEqualTo("good");
    }

    @Test
    public void testGetKeyFieldNameForItemFieldName() {
        implicitCollections.add(SampleMaps.class, "good", "good-item", Software.class, "name");
        implicitCollections.add(SampleMaps.class, "bad", "bad-item", Software.class, "vendor");

        assertThat(implicitCollections.getImplicitCollectionDefForFieldName(SampleMaps.class, "good").getKeyFieldName()).isEqualTo("name");
        assertThat(implicitCollections.getImplicitCollectionDefForFieldName(SampleMaps.class, "bad").getKeyFieldName()).isEqualTo("vendor");
    }
}
