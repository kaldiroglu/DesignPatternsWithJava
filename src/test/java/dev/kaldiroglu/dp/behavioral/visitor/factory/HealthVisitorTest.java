package dev.kaldiroglu.dp.behavioral.visitor.factory;

import dev.kaldiroglu.dp.behavioral.visitor.Printed;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The health check: everyone who has worked more than five years, every manager's
 * psychological state, and the boss if the boss is over fifty.
 */
class HealthVisitorTest {

    @Test
    @DisplayName("an employee with more than five years is checked, and one with five is not")
    void moreThanFiveYears() {
        HealthVisitor visitor = new HealthVisitor();

        assertEquals(List.of("Checking the health status of employee: 1 Ayse"),
                Printed.by(() -> new Employee(1, "Ayse", 6, "Sales").accept(visitor)));
        assertEquals(List.of(),
                Printed.by(() -> new Engineer(2, "Burhan", 5, "Production", "p").accept(visitor)));
    }

    @Test
    @DisplayName("every manager gets a psychological check, and a director is a manager")
    void managers() {
        HealthVisitor visitor = new HealthVisitor();

        assertEquals(List.of("Checking the psychological status of manager: 4 Metin",
                        "Checking the health status of employee: 4 Metin"),
                Printed.by(() -> new Manager(4, "Metin", 14, "Production", "Production").accept(visitor)));
        assertEquals(List.of("Checking the psychological status of manager: 5 Salih"),
                Printed.by(() -> new Director(5, "Salih", 3, "Management", "Management", 4500).accept(visitor)));
    }

    @Test
    @DisplayName("salaries are whole numbers: year times 500, plus 3000 for a manager; a director adds 3000 again and the bonus")
    void salaries() {
        assertEquals(3000, new Employee(1, "Ali", 6, "Sales").calculateSalary());
        assertEquals(10000, new Manager(4, "Metin", 14, "Production", "Production").calculateSalary());
        assertEquals(17500, new Director(5, "Zeynep", 14, "Management", "Management", 4500).calculateSalary());
    }

    @Test
    @DisplayName("the boss is checked when over fifty, and not at fifty")
    void theBoss() {
        HealthVisitor visitor = new HealthVisitor();

        assertEquals(List.of("Checking the health status of boss: Memet Emmi"),
                Printed.by(() -> new Boss("Memet Emmi", 52).accept(visitor)));
        assertEquals(List.of(), Printed.by(() -> new Boss("Young", 50).accept(visitor)));
    }

    @Test
    @DisplayName("Boss is not an Employee, and Employee and its four subclasses share one visit method")
    void oneVisitForFiveClasses() {
        assertEquals(Object.class, Boss.class.getSuperclass());
        assertFalse(java.lang.reflect.Modifier.isAbstract(Employee.class.getModifiers()));
        assertFalse(Employee.class.isAssignableFrom(Boss.class));

        List<Class<?>> subclasses = List.of(Engineer.class, Secretary.class, Manager.class, Director.class);
        assertTrue(subclasses.stream().allMatch(Employee.class::isAssignableFrom));
        assertTrue(Manager.class.isAssignableFrom(Director.class));

        List<Class<?>> visited = Arrays.stream(Visitor.class.getDeclaredMethods())
                .<Class<?>>map(m -> m.getParameterTypes()[0]).toList();
        assertEquals(2, visited.size());
        assertTrue(visited.containsAll(List.of(Employee.class, Boss.class)));
        assertTrue(Arrays.stream(Visitor.class.getDeclaredMethods()).map(Method::getName)
                .allMatch("visit"::equals));
    }

    @Test
    @DisplayName("with one visit for five classes, the visitor tests instanceof Manager and casts")
    void theTypeTestComesBack() {
        String code = Printed.codeOf(
                "src/main/java/dev/kaldiroglu/dp/behavioral/visitor/factory/HealthVisitor.java");

        assertEquals(1, code.split("instanceof Manager", -1).length - 1, "one type test");
        assertEquals(1, code.split("\\(Manager\\) employee", -1).length - 1, "and one cast");
    }

    @Test
    @DisplayName("getDepartment gives where a manager works; the department managed has no getter, and Employee has public setters")
    void whatTheClassesShow() throws Exception {
        Manager metin = new Manager(4, "Metin", 14, "Production", "Quality");
        assertEquals("Production", metin.getDepartment(), "where the manager works");
        assertTrue(Arrays.stream(Manager.class.getMethods())
                        .noneMatch(m -> m.getName().toLowerCase().contains("managed")),
                "no public method gives the department managed");
        assertTrue(java.lang.reflect.Modifier.isProtected(
                Manager.class.getDeclaredField("departmentManaged").getModifiers()));

        for (String setter : List.of("setNo", "setName", "setYear", "setDepartment")) {
            Method m = Arrays.stream(Employee.class.getDeclaredMethods())
                    .filter(x -> x.getName().equals(setter)).findFirst().orElseThrow();
            assertTrue(java.lang.reflect.Modifier.isPublic(m.getModifiers()), setter);
        }
    }
}
