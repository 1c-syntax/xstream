/*
 * Copyright (C) 2014 XStream Committers.
 * All rights reserved.
 *
 * Created on 18. November 2022 by Joerg Schaible
 */
package com.thoughtworks.xstream.security;

import java.io.Serializable;

import org.junit.jupiter.api.Test;

import com.thoughtworks.acceptance.AliasTest;
import com.thoughtworks.acceptance.objects.Software;
import com.thoughtworks.xstream.XStream;

import static org.assertj.core.api.Assertions.assertThat;


/**
 * Tests the {@link WildcardTypePermission}.
 *
 * @author J&ouml;rg Schaible
 */
public class WildcardTypePermissionTest {

    private static class ATeam {}

    private static class BTeam {}

    private static class Cteam {
        class Inner {}
    }

    @Test
    public void testSingleCharacterPattern() {
        final TypePermission permission = new WildcardTypePermission(WildcardTypePermissionTest.class.getName()
            + "$?Team");
        assertThat(permission.allows(ATeam.class)).as("Permission denied " + ATeam.class.getName()).isTrue();
        assertThat(permission.allows(BTeam.class)).as("Permission denied " + BTeam.class.getName()).isTrue();
        assertThat(permission.allows(Cteam.class)).as("Permission allowed " + Cteam.class.getName()).isFalse();
    }

    @Test
    public void testSinglePackagePattern() {
        final TypePermission permission = new WildcardTypePermission("com.thoughtworks.acceptance.*");
        assertThat(permission.allows(AliasTest.class)).as("Permission denied " + AliasTest.class.getName()).isTrue();
        assertThat(permission.allows(Software.class)).as("Permission allowed " + Software.class.getName()).isFalse();
    }

    @Test
    public void testSinglePackagePatternInBetween() {
        final TypePermission permission = new WildcardTypePermission("com.*.acceptance.*");
        assertThat(permission.allows(AliasTest.class)).as("Permission denied " + AliasTest.class.getName()).isTrue();
        assertThat(permission.allows(Software.class)).as("Permission allowed " + Software.class.getName()).isFalse();
    }

    @Test
    public void testMultiplePackagePattern() {
        final TypePermission permission = new WildcardTypePermission("com.thoughtworks.acceptance.**");
        assertThat(permission.allows(AliasTest.class)).as("Permission denied " + AliasTest.class.getName()).isTrue();
        assertThat(permission.allows(Software.class)).as("Permission denied " + Software.class.getName()).isTrue();
        assertThat(permission.allows(XStream.class)).as("Permission allowed " + XStream.class.getName()).isFalse();
    }

    @Test
    public void testSinglePackagePatternExcludesAnonymousTypes() {
        @SuppressWarnings("serial")
        final Serializable s = new Serializable() {};
        @SuppressWarnings("serial")
        class S implements Serializable {}
        final TypePermission permission = new WildcardTypePermission("com.thoughtworks.xstream.security.*");
        assertThat(permission.allows(ATeam.class)).as("Permission denied " + ATeam.class.getName()).isTrue();
        assertThat(permission.allows(Cteam.Inner.class)).as("Permission denied " + Cteam.Inner.class.getName()).isTrue();
        assertThat(permission.allows(WildcardTypePermissionTest.class)).as("Permission denied "
            + WildcardTypePermissionTest.class.getName()).isTrue();
        assertThat(permission.allows(s.getClass())).as("Permission allowed " + s.getClass().getName()).isFalse();
        assertThat(permission.allows(S.class)).as("Permission allowed " + S.class.getName()).isFalse();
    }

    @Test
    public void testMultiplePackagePatternExcludesAnonymousTypes() {
        @SuppressWarnings("serial")
        final Serializable s = new Serializable() {};
        @SuppressWarnings("serial")
        class S implements Serializable {}
        final TypePermission permission = new WildcardTypePermission("com.thoughtworks.xstream.**");
        assertThat(permission.allows(ATeam.class)).as("Permission denied " + ATeam.class.getName()).isTrue();
        assertThat(permission.allows(Cteam.Inner.class)).as("Permission denied " + Cteam.Inner.class.getName()).isTrue();
        assertThat(permission.allows(WildcardTypePermissionTest.class)).as("Permission denied "
            + WildcardTypePermissionTest.class.getName()).isTrue();
        assertThat(permission.allows(s.getClass())).as("Permission allowed " + s.getClass().getName()).isFalse();
        assertThat(permission.allows(S.class)).as("Permission allowed " + S.class.getName()).isFalse();
    }

    @Test
    public void testSinglePackagePatternExplicitlyIncludeAnonymousTypes() {
        @SuppressWarnings("serial")
        final Serializable s = new Serializable() {};
        @SuppressWarnings("serial")
        class S implements Serializable {}
        final TypePermission permission = new WildcardTypePermission(true, "com.thoughtworks.xstream.security.*");
        assertThat(permission.allows(ATeam.class)).as("Permission denied " + ATeam.class.getName()).isTrue();
        assertThat(permission.allows(Cteam.Inner.class)).as("Permission denied " + Cteam.Inner.class.getName()).isTrue();
        assertThat(permission.allows(WildcardTypePermissionTest.class)).as("Permission denied "
            + WildcardTypePermissionTest.class.getName()).isTrue();
        assertThat(permission.allows(s.getClass())).as("Permission denied " + s.getClass().getName()).isTrue();
        assertThat(permission.allows(S.class)).as("Permission denied " + S.class.getName()).isTrue();
    }

    @Test
    public void testMultiplePackagePatternExplicitlyIncludeAnonymousTypes() {
        @SuppressWarnings("serial")
        final Serializable s = new Serializable() {};
        @SuppressWarnings("serial")
        class S implements Serializable {}
        final TypePermission permission = new WildcardTypePermission(true, "com.thoughtworks.xstream.**");
        assertThat(permission.allows(ATeam.class)).as("Permission denied " + ATeam.class.getName()).isTrue();
        assertThat(permission.allows(Cteam.Inner.class)).as("Permission denied " + Cteam.Inner.class.getName()).isTrue();
        assertThat(permission.allows(WildcardTypePermissionTest.class)).as("Permission denied "
            + WildcardTypePermissionTest.class.getName()).isTrue();
        assertThat(permission.allows(s.getClass())).as("Permission denied " + s.getClass().getName()).isTrue();
        assertThat(permission.allows(S.class)).as("Permission denied " + S.class.getName()).isTrue();
    }
}
