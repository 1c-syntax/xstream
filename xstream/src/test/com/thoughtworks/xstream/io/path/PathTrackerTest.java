/*
 * Copyright (C) 2004, 2005 Joe Walnes.
 * Copyright (C) 2006, 2007, 2011, 2018 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 07. March 2004 by Joe Walnes
 */
package com.thoughtworks.xstream.io.path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;


public class PathTrackerTest {

    private PathTracker pathTracker;

    @BeforeEach
    protected void setUp() throws Exception {
        // small initial capacity to ensure resizing works
        pathTracker = new PathTracker(1);
    }

    @Test
    public void testExposesXpathLikeExpressionOfLocationInWriter() {

        assertThat(pathTracker.getPath()).isEqualTo(new Path(""));
        assertThat(pathTracker.depth()).isEqualTo(0);

        // <root>
        pathTracker.pushElement("root");
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/root"));
        assertThat(pathTracker.depth()).isEqualTo(1);
        assertThat(pathTracker.peekElement()).isEqualTo("root");

        // <childA>
        pathTracker.pushElement("childA");
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/root/childA"));
        assertThat(pathTracker.depth()).isEqualTo(2);
        assertThat(pathTracker.peekElement()).isEqualTo("childA");
        // </childA>
        pathTracker.popElement();
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/root"));
        assertThat(pathTracker.depth()).isEqualTo(1);
        assertThat(pathTracker.peekElement()).isEqualTo("root");

        // <childB>
        pathTracker.pushElement("childB");
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/root/childB"));
        assertThat(pathTracker.depth()).isEqualTo(2);
        assertThat(pathTracker.peekElement()).isEqualTo("childB");

        // <grandchild>
        pathTracker.pushElement("grandchild");
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/root/childB/grandchild"));
        assertThat(pathTracker.depth()).isEqualTo(3);
        assertThat(pathTracker.peekElement(0)).isEqualTo("grandchild");
        assertThat(pathTracker.peekElement(-1)).isEqualTo("childB");
        assertThat(pathTracker.peekElement(-2)).isEqualTo("root");
        // </grandchild>
        pathTracker.popElement();
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/root/childB"));
        assertThat(pathTracker.depth()).isEqualTo(2);
        assertThat(pathTracker.peekElement()).isEqualTo("childB");

        // </childB>
        pathTracker.popElement();
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/root"));
        assertThat(pathTracker.depth()).isEqualTo(1);
        assertThat(pathTracker.peekElement()).isEqualTo("root");

        // </root>
        pathTracker.popElement();
        assertThat(pathTracker.getPath()).isEqualTo(new Path(""));
        assertThat(pathTracker.depth()).isEqualTo(0);

    }

    @Test
    public void testAddsIndexIfSiblingOfSameTypeAlreadyExists() {

        // <root>
        pathTracker.pushElement("root");

        // <child>
        pathTracker.pushElement("child");
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/root/child"));
        // </child>
        pathTracker.popElement();

        // <child>
        pathTracker.pushElement("child");
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/root/child[2]"));
        assertThat(pathTracker.peekElement()).isEqualTo("child[2]");
        // </child>
        pathTracker.popElement();

        // <another>
        pathTracker.pushElement("another");
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/root/another"));
        // </another>
        pathTracker.popElement();

        // <child>
        pathTracker.pushElement("child");
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/root/child[3]"));
        assertThat(pathTracker.peekElement()).isEqualTo("child[3]");
        // </child>
        pathTracker.popElement();

        // ...
    }

    @Test
    public void testAssociatesIndexOnlyWithDirectParent() {

        // <root>
        pathTracker.pushElement("root");

        // <child>
        pathTracker.pushElement("child");

        // <child>
        pathTracker.pushElement("child");
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/root/child/child"));
        // </child>
        pathTracker.popElement();

        // <child>
        pathTracker.pushElement("child");
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/root/child/child[2]"));
        // </child>
        pathTracker.popElement();

        // </child>
        pathTracker.popElement();

        // <child>
        pathTracker.pushElement("child");

        // <child>
        pathTracker.pushElement("child");
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/root/child[2]/child"));
        // </child>
        pathTracker.popElement();

        // <child>
        pathTracker.pushElement("child");
        assertThat(pathTracker.getPath()).isEqualTo(new Path("/root/child[2]/child[2]"));

        // ...
    }

}
