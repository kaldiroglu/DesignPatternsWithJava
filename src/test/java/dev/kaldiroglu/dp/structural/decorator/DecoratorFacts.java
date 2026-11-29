package dev.kaldiroglu.dp.structural.decorator;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

/**
 * Helpers for the Decorator tests: capture what a run prints, list the types in a package,
 * read source code, and spell a count the way the printed text spells it.
 */
public final class DecoratorFacts {

    private static final List<String> WORDS = List.of(
            "zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine",
            "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen");

    private DecoratorFacts() {
    }

    /** Runs the action and returns what it printed, with \n line ends. */
    public static String printedBy(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    /**
     * Every top-level type in a package, loaded. All classpath roots are scanned, because the
     * same package name exists under both {@code target/classes} and {@code target/test-classes}.
     */
    public static List<Class<?>> typesIn(String packageName) {
        try {
            List<URL> roots = Collections.list(DecoratorFacts.class.getClassLoader()
                    .getResources(packageName.replace('.', '/')));
            List<Class<?>> types = new ArrayList<>();
            for (URL root : roots) {
                try (Stream<Path> files = Files.list(Path.of(root.toURI()))) {
                    for (Path file : files.sorted().toList()) {
                        String name = file.getFileName().toString();
                        if (name.endsWith(".class") && !name.contains("$")) {
                            Class<?> type = Class.forName(
                                    packageName + '.' + name.substring(0, name.length() - 6));
                            if (!types.contains(type)) {
                                types.add(type);
                            }
                        }
                    }
                }
            }
            if (types.isEmpty()) {
                throw new IllegalStateException("no types found in " + packageName);
            }
            return types;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** The concrete classes of a package that are subtypes of {@code parent}, the parent excluded. */
    public static List<Class<?>> concreteSubtypesIn(String packageName, Class<?> parent) {
        return typesIn(packageName).stream()
                .filter(type -> type != parent && parent.isAssignableFrom(type))
                .filter(type -> !type.isInterface() && !Modifier.isAbstract(type.getModifiers()))
                .toList();
    }

    /** The source of a class under src/main/java, with every comment removed. */
    public static String codeOf(Class<?> type) {
        try {
            String text = Files.readString(Path.of("src/main/java",
                    type.getName().replace('.', '/') + ".java"));
            text = text.replaceAll("(?s)/\\*.*?\\*/", "");
            return text.replaceAll("//[^\\n]*", "");
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The body of a method in a class's source, comments removed, whitespace collapsed. */
    public static String bodyOf(Class<?> type, String methodName) {
        String code = codeOf(type);
        int start = code.indexOf(methodName + "(");
        if (start < 0) {
            throw new IllegalStateException(methodName + " not found in " + type.getSimpleName());
        }
        int open = code.indexOf('{', start);
        int depth = 0;
        for (int i = open; i < code.length(); i++) {
            if (code.charAt(i) == '{') {
                depth++;
            } else if (code.charAt(i) == '}' && --depth == 0) {
                return code.substring(open, i + 1).replaceAll("\\s+", " ");
            }
        }
        throw new IllegalStateException("unbalanced braces in " + type.getSimpleName());
    }

    /** A count as a lower-case English word, as the printed text writes it. */
    public static String word(int count) {
        return WORDS.get(count);
    }

    /** The same word with a capital first letter, for the start of a sentence. */
    public static String capitalized(int count) {
        String word = word(count);
        return Character.toUpperCase(word.charAt(0)) + word.substring(1);
    }
}
