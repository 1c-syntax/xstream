package com.thoughtworks.xstream.testutil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.jar.JarOutputStream;
import java.util.zip.ZipEntry;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

/**
 * Builds a fixture jar with the test class on the fly, replacing the removed
 * proxytoys:proxytoys:0.2.1 test dependency. The class exists only inside
 * the jar and is absent from the test classpath.
 */
public final class TestFixtureJar {

    private static final String SOURCE = ""
        + "package com.thoughtworks.proxy.kit;\n"
        + "\n"
        + "public class SimpleReference {\n"
        + "    public SimpleReference instance;\n"
        + "}\n";

    private static File jar;

    private TestFixtureJar() {
    }

    public static synchronized File get() throws IOException {
        if (jar != null) {
            return jar;
        }
        final JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IOException("No Java compiler available (JDK required)");
        }
        final Path dir = Files.createTempDirectory("xstream-fixture");
        final Path src = dir.resolve("com/thoughtworks/proxy/kit/SimpleReference.java");
        Files.createDirectories(src.getParent());
        Files.writeString(src, SOURCE);
        if (compiler.run(null, null, null, "-d", dir.toString(), src.toString()) != 0) {
            throw new IOException("Fixture compilation failed");
        }
        final File result = new File("target/lib/xstream-test-fixture.jar");
        result.getParentFile().mkdirs();
        try (final OutputStream out = new FileOutputStream(result);
             final JarOutputStream jarOut = new JarOutputStream(out)) {
            jarOut.putNextEntry(new ZipEntry("com/thoughtworks/proxy/kit/SimpleReference.class"));
            jarOut.write(Files.readAllBytes(dir.resolve("com/thoughtworks/proxy/kit/SimpleReference.class")));
            jarOut.closeEntry();
        }
        jar = result;
        return jar;
    }
}
