// File: src/main/java/com/fintech/engine/RuntimeEngine.java
package com.fintech.engine;

import com.fintech.core.RuleFunctor;
import javax.tools.*;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.net.URI;
import java.security.SecureClassLoader;
import java.util.*;

public class RuntimeEngine {

    public static RuleFunctor compileAndLoad(String className, String sourceCode) throws Exception {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException("System Java Compiler not found. Ensure you are running under a JDK, not a JRE.");
        }

        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        Map<String, ByteArrayOutputStream> classBytes = new HashMap<>();

        ForwardingJavaFileManager<JavaFileManager> fileManager = new ForwardingJavaFileManager<>(
                compiler.getStandardFileManager(diagnostics, null, null)) {
            @Override
            public JavaFileObject getJavaFileForOutput(Location location, String className, 
                                                       JavaFileObject.Kind kind, FileObject sibling) {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                classBytes.put(className, baos);
                return new SimpleJavaFileObject(URI.create("string:///" + className.replace('.', '/') + kind.extension), kind) {
                    @Override public OutputStream openOutputStream() { return baos; }
                };
            }
        };

        SimpleJavaFileObject sourceFile = new SimpleJavaFileObject(
                URI.create("string:///" + className.replace('.', '/') + JavaFileObject.Kind.SOURCE.extension), JavaFileObject.Kind.SOURCE) {
            @Override public CharSequence getCharContent(boolean ignoreEncodingErrors) { return sourceCode; }
        };

        JavaCompiler.CompilationTask task = compiler.getTask(null, fileManager, diagnostics, null, null, Collections.singletonList(sourceFile));
        boolean success = task.call();

        if (!success) {
            StringBuilder sb = new StringBuilder("Compilation Failed:\n");
            for (Diagnostic<? extends JavaFileObject> diagnostic : diagnostics.getDiagnostics()) {
                sb.append(String.format("Line %d: %s\n", diagnostic.getLineNumber(), diagnostic.getMessage(Locale.ENGLISH)));
            }
            throw new IllegalArgumentException(sb.toString());
        }

        SecureClassLoader classLoader = new SecureClassLoader(RuntimeEngine.class.getClassLoader()) {
            @Override
            protected Class<?> findClass(String name) throws ClassNotFoundException {
                ByteArrayOutputStream baos = classBytes.get(name);
                if (baos == null) return super.findClass(name);
                byte[] bytes = baos.toByteArray();
                return defineClass(name, bytes, 0, bytes.length);
            }
        };

        return (RuleFunctor) classLoader.loadClass(className).getDeclaredConstructor().newInstance();
    }
}