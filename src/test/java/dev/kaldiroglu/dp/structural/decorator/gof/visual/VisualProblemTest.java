package dev.kaldiroglu.dp.structural.decorator.gof.visual;

import dev.kaldiroglu.dp.structural.decorator.DecoratorFacts;
import dev.kaldiroglu.dp.structural.decorator.gof.visual.problem.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The subclassing design works. These tests prove it works, and then measure what it
 * costs — which is the only honest way to argue for a solution.
 */
class VisualProblemTest {

    private static final String TEXT = "hello there";
    private static final String PACKAGE = "dev.kaldiroglu.dp.structural.decorator.gof.visual.problem";

    @Test
    @DisplayName("each subclass draws what its name promises")
    void subclassesDrawCorrectly() {
        assertEquals("""
                +-----+
                |hello|
                |there|
                +-----+""", TextView.render(new BorderedTextView(5, 2, TEXT)));

        assertEquals("""
                hello^
                therev""", TextView.render(new ScrolledTextView(5, 2, TEXT)));
    }

    @Test
    @DisplayName("two embellishments in two orders need two more subclasses, and they look different")
    void orderNeedsItsOwnSubclass() {
        String scrollbarInside = TextView.render(new BorderedScrolledTextView(5, 2, TEXT));
        String scrollbarOutside = TextView.render(new ScrolledBorderedTextView(5, 2, TEXT));

        assertEquals("""
                +------+
                |hello^|
                |therev|
                +------+""", scrollbarInside);

        assertEquals("""
                +-----+^
                |hello|#
                |there|#
                +-----+v""", scrollbarOutside);
    }

    @Test
    @DisplayName("an embellishment cannot be added to an object that already exists")
    void embellishmentIsFixedAtConstruction() {
        TextView plain = new TextView(5, 2, TEXT);

        // There is no operation on `plain` that can give it a border. The only way to get
        // one is to build a different object of a different class, losing any state the
        // original had. The choice of embellishment is made at compile time by whoever
        // writes the `new`, not at run time by whoever knows what the user wants.
        TextView bordered = new BorderedTextView(5, 2, TEXT);

        assertTrue(plain.width() < bordered.width());
        assertEquals(5, plain.width());
    }

    @Test
    @DisplayName("the scrollbar is implemented three times, and the run says so")
    void scrollbarIsDuplicated() {
        // Every class that declares drawScrollbar draws its own scrollbar from its own copy
        // of the code. A change to how a scrollbar looks is a change in each of them, and the
        // compiler will not tell you if you miss one.
        List<Class<?>> withScrollbar = DecoratorFacts.typesIn(PACKAGE).stream()
                .filter(type -> Arrays.stream(type.getDeclaredMethods())
                        .anyMatch(method -> method.getName().equals("drawScrollbar")))
                .toList();
        assertEquals(List.of(BorderedScrolledTextView.class, ScrolledBorderedTextView.class,
                ScrolledTextView.class), withScrollbar);

        String printed = DecoratorFacts.printedBy(() -> Main.main(new String[0]));
        assertTrue(printed.contains("the scrollbar is written out\n"
                + DecoratorFacts.word(withScrollbar.size()) + " times."), printed);
    }

    @Test
    @DisplayName("the run's class counts are counted from the package")
    void mainCountsWhatItPrints() {
        List<Class<?>> subclasses = DecoratorFacts.typesIn(PACKAGE).stream()
                .filter(type -> type != TextView.class && TextView.class.isAssignableFrom(type))
                .toList();
        long embellishments = subclasses.stream()
                .filter(type -> type.getSuperclass() == TextView.class)
                .count();

        // One class per embellishment in every order, plus the plain view: for two
        // embellishments that is the view and its four subclasses.
        assertEquals(1 + subclasses.size(), classesFor((int) embellishments));
        int more = classesFor((int) embellishments + 1) - classesFor((int) embellishments);
        assertEquals(11, more);

        String printed = DecoratorFacts.printedBy(() -> Main.main(new String[0]));
        assertTrue(printed.contains(DecoratorFacts.capitalized(subclasses.size()) + " subclasses for "
                + DecoratorFacts.word((int) embellishments) + " embellishments"), printed);
        assertTrue(printed.contains("A third embellishment would need "
                + DecoratorFacts.word(more) + " more classes."), printed);
    }

    /** The plain view plus one class for every non-empty selection of n, in every order. */
    private static int classesFor(int n) {
        int total = 1;
        for (int k = 1; k <= n; k++) {
            int arrangements = 1;
            for (int i = 0; i < k; i++) {
                arrangements *= n - i;
            }
            total += arrangements;
        }
        return total;
    }
}
