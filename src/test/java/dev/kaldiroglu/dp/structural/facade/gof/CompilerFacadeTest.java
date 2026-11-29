package dev.kaldiroglu.dp.structural.facade.gof;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The point of this class.
 * <p>
 * GoF's own example. The compiler subsystem has a scanner, a parser, a node builder and a
 * family of code generators; most clients want none of that and one method. These tests
 * measure both halves of the solution's promise — the simple path, and the fact that it does
 * not block the direct one.
 */
class CompilerFacadeTest {

    /** The grammar is assignment, addition, subtraction and return — nothing else. */
    private static final String SOURCE = """
            x = 3
            y = 4
            z = x + y - 1
            return z
            """;

    /** What the stack-machine generator, the facade's default, writes for SOURCE. */
    private static final List<String> STACK_CODE = List.of(
            "PUSH 3", "STORE x", "PUSH 4", "STORE y",
            "LOAD x", "LOAD y", "ADD", "PUSH 1", "SUB", "STORE z",
            "LOAD z", "RETURN");

    /** What the RISC generator writes for SOURCE: one new register for every value. */
    private static final List<String> RISC_CODE = List.of(
            "LOADI R0, 3", "STORE x, R0", "LOADI R1, 4", "STORE y, R1",
            "LOAD R2, x", "LOAD R3, y", "ADD R4, R2, R3", "LOADI R5, 1", "SUB R6, R4, R5",
            "STORE z, R6", "LOAD R7, z", "RET R7");

    @Test
    @DisplayName("one call replaces the whole subsystem")
    void oneCall() {
        BytecodeStream output = new Compiler().compile(SOURCE);

        // The one-argument compile uses the stack-machine generator.
        assertEquals(STACK_CODE, output.instructions());
    }

    @Test
    @DisplayName("the facade's own interface is small — that is the whole idea")
    void theFacadeIsSmall() {
        long publicMethods = Arrays.stream(Compiler.class.getDeclaredMethods())
                .filter(m -> java.lang.reflect.Modifier.isPublic(m.getModifiers()))
                .count();

        assertEquals(2, publicMethods, "compile(source), and compile(source, generator)");
    }

    @Test
    @DisplayName("the diagram's note is true: two public methods over nine subsystem classes")
    void nineSubsystemClasses() throws Exception {
        // Reads the compiled package, so a class added or removed changes the count.
        Path dir = Path.of(Compiler.class.getResource("Compiler.class").toURI()).getParent();
        Set<String> notSubsystem = Set.of("Compiler", "Client", "RiscClient");
        List<String> subsystem;
        try (Stream<Path> files = Files.list(dir)) {
            subsystem = files.map(p -> p.getFileName().toString())
                    .filter(n -> n.endsWith(".class") && !n.contains("$"))
                    .map(n -> n.substring(0, n.length() - ".class".length()))
                    .filter(n -> !notSubsystem.contains(n))
                    .filter(n -> isPublic(n))
                    .sorted()
                    .toList();
        }

        assertEquals(List.of("BytecodeStream", "CodeGenerator", "Parser", "ProgramNode",
                "ProgramNodeBuilder", "RiscCodeGenerator", "Scanner",
                "StackMachineCodeGenerator", "Token"), subsystem);
    }

    private static boolean isPublic(String simpleName) {
        try {
            Class<?> type = Class.forName(Compiler.class.getPackageName() + "." + simpleName);
            return Modifier.isPublic(type.getModifiers());
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    @DisplayName("a client that needs more can still reach the subsystem directly")
    void theSubsystemStaysReachable() {
        // GoF consequence 3, p. 188: "It doesn't prevent applications from using subsystem
        // classes if they need to." This is the difference between a facade and a wall.
        BytecodeStream output = new BytecodeStream();
        CodeGenerator risc = new RiscCodeGenerator(output);

        Scanner scanner = new Scanner(SOURCE);
        ProgramNodeBuilder builder = new ProgramNodeBuilder();
        new Parser().parse(scanner, builder);
        builder.getRootNode().traverse(risc);

        assertEquals(RISC_CODE, output.instructions());
    }

    @Test
    @DisplayName("and the facade itself offers the same choice, one level up")
    void theFacadeExposesTheChoiceItself() {
        BytecodeStream stack = new BytecodeStream();
        BytecodeStream risc = new BytecodeStream();

        new Compiler().compile(SOURCE, new StackMachineCodeGenerator(stack));
        new Compiler().compile(SOURCE, new RiscCodeGenerator(risc));

        // Same source, two back ends — the facade widened rather than blocked.
        assertEquals(STACK_CODE, stack.instructions());
        assertEquals(RISC_CODE, risc.instructions());
    }

    @Test
    @DisplayName("the subsystem classes know nothing about the facade")
    void theSubsystemDoesNotDependOnTheFacade() {
        // A facade depends on its subsystem, never the other way round. If it were mutual,
        // the subsystem could not be used without it.
        for (Class<?> type : new Class<?>[]{Scanner.class, Parser.class,
                ProgramNodeBuilder.class, RiscCodeGenerator.class}) {
            for (Method m : type.getDeclaredMethods()) {
                assertTrue(m.getReturnType() != Compiler.class,
                        type.getSimpleName() + " refers back to the facade");
                assertTrue(Arrays.stream(m.getParameterTypes()).noneMatch(p -> p == Compiler.class),
                        type.getSimpleName() + " takes the facade as a parameter");
            }
        }
    }
}
