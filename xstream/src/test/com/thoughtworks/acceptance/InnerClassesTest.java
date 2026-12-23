/*
 * Copyright (C) 2005, 2006 Joe Walnes.
 * Copyright (C) 2006, 2007, 2014, 2015, 2018, 2022 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 31. January 2005 by Joe Walnes
 */
package com.thoughtworks.acceptance;

import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.security.WildcardTypePermission;

import static org.assertj.core.api.Assertions.assertThat;

public class InnerClassesTest extends AbstractAcceptanceTest {

    @Test
    public void testSerializedInnerClassMaintainsReferenceToOuterClass() {
        xstream.allowTypes(Outer.class, Outer.Inner.class);

        final Outer outer = new Outer("THE-OUTER-NAME", "THE-INNER-NAME");
        final Outer.Inner inner = outer.getInner();

        assertThat(inner.getMessage()).isEqualTo("Hello from THE-INNER-NAME (inside THE-OUTER-NAME)");

        final String xml = xstream.toXML(inner);

        final String expectedXml = ""
            + "<com.thoughtworks.acceptance.Outer_-Inner>\n"
            + "  <innerName>THE-INNER-NAME</innerName>\n"
            + "  <outer-class>\n"
            + "    <inner reference=\"../..\"/>\n"
            + "    <outerName>THE-OUTER-NAME</outerName>\n"
            + "  </outer-class>\n"
            + "</com.thoughtworks.acceptance.Outer_-Inner>";
        assertThat(xml).isEqualTo(expectedXml);

        final Outer.Inner newInner = (Outer.Inner)xstream.fromXML(xml);

        assertThat(newInner.getMessage()).isEqualTo("Hello from THE-INNER-NAME (inside THE-OUTER-NAME)");
    }

    @SuppressWarnings("unused")
    public static class OuterType {
        // JDK 18+ (JDK-8277604): javac emits the synthetic this$0 field only for inner
        // classes that reference the enclosing instance. The forceOuterReference()
        // accessors below keep the field (and thus the outer-class references of the
        // expected XML) on every supported JDK release. They are never called and add
        // no fields. They use a qualified this on purpose: reading a private final
        // field initialized with a constant would be constant-folded by javac and
        // would not keep the field.
        private final String outerName = "Outer Name";
        public InnerType inner = new InnerType();
        private final InnerType.Dynamic1 dyn1 = inner.new Dynamic1();
        private final InnerType.Dynamic1.Dynamic2 dyn2 = dyn1.new Dynamic2();
        private final InnerType.Dynamic3 dyn3 = inner.new Dynamic3(dyn1);

        public class InnerType {
            private final String innerName = "Inner Name";

            private String forceOuterReference() { // keeps this$0 (JDK-8277604)
                return String.valueOf(OuterType.this);
            }

            public class Dynamic1 {
                private final String name1 = "Name 1";

                private String forceOuterReference() { // keeps this$0 (JDK-8277604)
                    return String.valueOf(InnerType.this);
                }

                public class Dynamic2 {
                    private final String name2 = "Name 2";

                    private String forceOuterReference() { // keeps this$0 (JDK-8277604)
                        return String.valueOf(Dynamic1.this);
                    }
                }
            }

            public class Dynamic3 extends Dynamic1.Dynamic2 {
                private final String name3 = "Name 3";
                private final Dynamic1.Dynamic2 dyn4;

                private String forceOuterReference() { // keeps this$0 (JDK-8277604)
                    return String.valueOf(InnerType.this);
                }

                public Dynamic3(final Dynamic1 outer) {
                    outer.super();
                    class Dynamic4 extends Dynamic1.Dynamic2 {
                        private final String name4 = "Name 4";
                        private final Dynamic5 dyn5 = new Dynamic5();

                        private String forceOuterReference() { // keeps this$0 (JDK-8277604)
                            return String.valueOf(Dynamic3.this);
                        }

                        class Dynamic5 {
                            private final String name5 = "Name 5";

                            private String forceOuterReference() { // keeps this$0 (JDK-8277604)
                                return String.valueOf(Dynamic4.this);
                            }
                        }

                        Dynamic4(final Dynamic1 outer) {
                            outer.super();
                        }
                    }
                    dyn4 = new Dynamic4(outer);
                }
            }
        }
    }

    @Test
    public void testNestedDynamicTypes() {
        xstream.alias("inner", OuterType.InnerType.class);

        final OuterType outer = new OuterType();
        xstream.alias("Dynamic4", outer.dyn3.dyn4.getClass());
        xstream.addPermission(new WildcardTypePermission(true, InnerClassesTest.class.getName() + "*"));

        final String expectedXml = ""
            + "<inner>\n"
            + "  <innerName>Inner Name</innerName>\n"
            + "  <outer-class>\n"
            + "    <outerName>Outer Name</outerName>\n"
            + "    <inner reference=\"../..\"/>\n"
            + "    <dyn1>\n"
            + "      <name1>Name 1</name1>\n"
            + "      <outer-class reference=\"../../..\"/>\n"
            + "    </dyn1>\n"
            + "    <dyn2>\n"
            + "      <name2>Name 2</name2>\n"
            + "      <outer-class reference=\"../../dyn1\"/>\n"
            + "    </dyn2>\n"
            + "    <dyn3>\n"
            + "      <name2>Name 2</name2>\n"
            + "      <outer-class reference=\"../../dyn1\"/>\n"
            + "      <name3>Name 3</name3>\n"
            + "      <dyn4 class=\"Dynamic4\">\n"
            + "        <name2>Name 2</name2>\n"
            + "        <outer-class defined-in=\"com.thoughtworks.acceptance.InnerClassesTest$OuterType$InnerType$Dynamic1$Dynamic2\" reference=\"../../../dyn1\"/>\n"
            + "        <name4>Name 4</name4>\n"
            + "        <dyn5>\n"
            + "          <name5>Name 5</name5>\n"
            + "          <outer-class reference=\"../..\"/>\n"
            + "        </dyn5>\n"
            + "        <outer-class reference=\"../..\"/>\n"
            + "      </dyn4>\n"
            + "      <outer-class-1 reference=\"../../..\"/>\n"
            + "    </dyn3>\n"
            + "  </outer-class>\n"
            + "</inner>";

        assertBothWays(outer.inner, expectedXml);
    }
}

class Outer {

    private final Inner inner;
    private final String outerName;

    public Outer(final String outerName, final String innerName) {
        inner = new Inner(innerName);
        this.outerName = outerName;
    }

    public Inner getInner() {
        return inner;
    }

    public class Inner {
        private final String innerName;

        public Inner(final String innerName) {
            this.innerName = innerName;
        }

        public String getMessage() {
            return "Hello from " + innerName + " (inside " + outerName + ")";
        }
    }
}
