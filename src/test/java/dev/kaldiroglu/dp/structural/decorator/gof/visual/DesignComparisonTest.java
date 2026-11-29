package dev.kaldiroglu.dp.structural.decorator.gof.visual;

import dev.kaldiroglu.dp.structural.decorator.DecoratorFacts;
import dev.kaldiroglu.dp.structural.decorator.gof.visual.problem.BorderedScrolledTextView;
import dev.kaldiroglu.dp.structural.decorator.gof.visual.problem.ScrolledBorderedTextView;
import dev.kaldiroglu.dp.structural.decorator.gof.visual.solution.BorderDecorator;
import dev.kaldiroglu.dp.structural.decorator.gof.visual.solution.Decorator;
import dev.kaldiroglu.dp.structural.decorator.gof.visual.solution.ScrollDecorator;
import dev.kaldiroglu.dp.structural.decorator.gof.visual.solution.TextView;
import dev.kaldiroglu.dp.structural.decorator.gof.visual.solution.VisualComponent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The two designs are worth comparing only if they do the same thing. These tests prove
 * they produce identical output, so every remaining difference is a difference of design.
 */
class DesignComparisonTest {

    private static final String TEXT = "hello there";

    @Test
    @DisplayName("subclassing and decorating draw the same picture — scrollbar inside")
    void sameOutputScrollbarInside() {
        String bySubclassing = dev.kaldiroglu.dp.structural.decorator.gof.visual.problem.TextView
                .render(new BorderedScrolledTextView(5, 2, TEXT));
        String byDecorating = VisualComponent
                .render(new BorderDecorator(new ScrollDecorator(new TextView(5, 2, TEXT))));

        assertEquals(bySubclassing, byDecorating);
    }

    @Test
    @DisplayName("subclassing and decorating draw the same picture — scrollbar outside")
    void sameOutputScrollbarOutside() {
        String bySubclassing = dev.kaldiroglu.dp.structural.decorator.gof.visual.problem.TextView
                .render(new ScrolledBorderedTextView(5, 2, TEXT));
        String byDecorating = VisualComponent
                .render(new ScrollDecorator(new BorderDecorator(new TextView(5, 2, TEXT))));

        assertEquals(bySubclassing, byDecorating);
    }

    @Test
    @DisplayName("the difference is in what a third embellishment would cost")
    void costOfTheNextEmbellishment() {
        // problem package: the plain view and one subclass for each embellishment in each
        // order. solution package: the plain view, the abstract Decorator and one decorator
        // for each embellishment, whatever the order.
        List<Class<?>> problemClasses = classesIn("problem");
        List<Class<?>> solutionClasses = classesIn("solution");
        long decorators = solutionClasses.stream()
                .filter(type -> type.getSuperclass() == Decorator.class)
                .count();

        assertEquals(5, problemClasses.size());
        assertEquals(4, solutionClasses.size());
        assertEquals(2, decorators);

        // A third embellishment: every order of every selection of three, against one new
        // decorator class.
        int problemClassesForThree = 1 + 3 + 3 * 2 + 3 * 2 * 1;
        assertEquals(11, problemClassesForThree - problemClasses.size());
        assertEquals(2 + decorators, solutionClasses.size());
    }

    /** The classes of a package, without interfaces and without the runnable Main. */
    private static List<Class<?>> classesIn(String subpackage) {
        return DecoratorFacts.typesIn("dev.kaldiroglu.dp.structural.decorator.gof.visual." + subpackage)
                .stream()
                .filter(type -> !type.isInterface())
                .filter(type -> !type.getSimpleName().endsWith("Main"))
                .toList();
    }
}
