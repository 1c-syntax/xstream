/*
 * Copyright (C) 2009, 2011, 2013, 2018, 2019 XStream Committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 *
 * Created on 01. September 2009 by Joerg Schaible
 */
package com.thoughtworks.xstream.io.json;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Stream;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.thoughtworks.acceptance.someobjects.X;
import com.thoughtworks.acceptance.someobjects.Y;
import com.thoughtworks.xstream.XStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;


/**
 * Tests the {@link JsonWriter} formats.
 *
 * @author J&ouml;rg Schaible
 */
public class JsonWriterModeTest {

    private XStream xstream;
    private Object target;

    @ParameterizedTest(name = "{0}")
    @MethodSource("modeData")
    void test(final String name, final int xstreamMode, final int writerMode, final JsonWriter.Format format)
            throws JSONException {
        final X x = new X(42);
        x.aStr = "Codehaus";
        x.innerObj = new Y();
        x.innerObj.yField = "Y";

        target = new ArrayList<Object>(Arrays.asList(new Object[]{
            new Object[][]{new Object[0]}, null, Integer.valueOf(42), Long.valueOf(Long.MAX_VALUE), new Y(), x.innerObj,
            new ArrayList<Object>(), new CharSequence[]{
                "JUnit", "XStream", new StringBuffer("JSON"), new StringBuffer("JScript")}, x,}));

        xstream = new XStream();
        xstream.setMode(xstreamMode);
        xstream.alias("X", X.class);
        xstream.alias("Y", Y.class);
        xstream.alias("CharSequence", CharSequence.class);

        // toConsole(mode, format);
        final String json = toJSON(writerMode, format);
        assertValidJSON(json);
    }

    private static void assertValidJSON(final String json) throws JSONException {
        final JSONObject jsonObject = new JSONObject(json);
        assertThat(equals(jsonObject, new JSONObject(jsonObject.toString()))).isTrue();
    }

    private static boolean equals(final JSONObject object1, final JSONObject object2) {
        final String[] names = JSONObject.getNames(object1);
        try {
            if (names == null) {
                return JSONObject.getNames(object2) == null;
            }
            if (new HashSet<String>(Arrays.asList(names)).equals(new HashSet<String>(Arrays.asList(JSONObject.getNames(
                object2))))) {
		for (String name : names) {
		    if (!equals(object1.get(name), object2.get(name))) {
			return false;
		    }
		}
                return true;
            }
        } catch (final JSONException e) {
            // ignore - return false
        }
        return false;
    }

    private static boolean equals(final JSONArray array1, final JSONArray array2) {
        int length = array1.length();
        if (length == array2.length()) {
            try {
                while (length-- > 0) {
                    if (!equals(array1.get(length), array2.get(length))) {
                        return false;
                    }
                }
                return true;
            } catch (final JSONException e) {
                // ignore - return false
            }
        }
        return false;
    }

    private static boolean equals(final Object o1, final Object o2) {
        if (o1 == null && o2 == null) {
            return true;
        } else if (o1 == null && o2 != null || o1 != null && o2 == null) {
            return false;
        }
        final Class<?> type = o1.getClass();
        if (type != o2.getClass()) {
            return false;
        }
        if (type == JSONObject.class) {
            return equals((JSONObject)o1, (JSONObject)o2);
        } else if (type == JSONArray.class) {
            return equals((JSONArray)o1, (JSONArray)o2);
        }
        return o1.equals(o2);
    }

    private String toJSON(final int mode, final JsonWriter.Format format) {
        final StringWriter writer = new StringWriter(1024);
        writeJSON(writer, mode, format);
        return writer.toString();
    }

    @SuppressWarnings("unused")
    private void toConsole(final int mode, final JsonWriter.Format format) {
        System.out.println(xstream.toXML(target));
        try {
            writeJSON(new OutputStreamWriter(System.err, "UTF-8"), mode, format);
            System.err.println();
        } catch (final IOException e) {
            e.printStackTrace();
        }
    }

    private void writeJSON(final Writer writer, final int mode, final JsonWriter.Format format) {
        try (JsonWriter jsonWriter = new JsonWriter(writer, mode, format, 0)) {
            xstream.marshal(target, jsonWriter);
            jsonWriter.flush();
        }
    }

    private static Stream<Arguments> modeData() {
        final JsonWriter.Format compactFormat = new JsonWriter.Format(new char[0], new char[0],
            JsonWriter.Format.COMPACT_EMPTY_ELEMENT);
        final JsonWriter.Format prettyFormat = new JsonWriter.Format("  ".toCharArray(), "\n".toCharArray(),
            JsonWriter.Format.SPACE_AFTER_LABEL);

        final List<Arguments> result = new ArrayList<>();
        result.add(arguments("optimizedCompact", XStream.NO_REFERENCES, 0, compactFormat));
        result.add(arguments("optimizedPretty", XStream.NO_REFERENCES, 0, prettyFormat));
        result.add(arguments("optimizedCompactIEEE754", XStream.NO_REFERENCES,
            AbstractJsonWriter.IEEE_754_MODE, compactFormat));
        result.add(arguments("explicitCompact", XStream.NO_REFERENCES, AbstractJsonWriter.EXPLICIT_MODE,
            compactFormat));
        result.add(arguments("explicitCompactIEEE754", XStream.NO_REFERENCES,
            AbstractJsonWriter.EXPLICIT_MODE | AbstractJsonWriter.IEEE_754_MODE, compactFormat));
        result.add(arguments("explicitPretty", XStream.NO_REFERENCES, AbstractJsonWriter.EXPLICIT_MODE,
            prettyFormat));
        result.add(arguments("optimizedCompactWithIds", XStream.ID_REFERENCES, 0, compactFormat));
        result.add(arguments("optimizedPrettyWithIds", XStream.ID_REFERENCES, 0, prettyFormat));
        result.add(arguments("explicitCompactWithIds", XStream.ID_REFERENCES,
            AbstractJsonWriter.EXPLICIT_MODE, compactFormat));
        result.add(arguments("explicitPrettyWithIds", XStream.ID_REFERENCES,
            AbstractJsonWriter.EXPLICIT_MODE, prettyFormat));

        return result.stream();
    }
}
