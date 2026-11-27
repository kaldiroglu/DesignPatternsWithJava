package dev.kaldiroglu.dp.behavioral.visitor.checkout;

import dev.kaldiroglu.dp.behavioral.visitor.checkout.problem.common.*;
import dev.kaldiroglu.dp.behavioral.visitor.checkout.problem.overloads.OverloadedTax;
import dev.kaldiroglu.dp.behavioral.visitor.checkout.problem.typeTests.GiftCardMain;
import dev.kaldiroglu.dp.behavioral.visitor.checkout.problem.typeTests.TypeTestShipping;
import dev.kaldiroglu.dp.behavioral.visitor.checkout.problem.typeTests.TypeTestTax;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static dev.kaldiroglu.dp.behavioral.visitor.Printed.codeOf;
import static org.junit.jupiter.api.Assertions.*;

/**
 * The three designs of Part 1: each item computes its own tax, one class with an overload
 * per kind, and one class with type tests. Every figure the Part 1 slides quote is asserted
 * here.
 */
class ProblemTest {

    private static final String SOURCE =
            "src/main/java/dev/kaldiroglu/dp/behavioral/visitor/checkout/problem/typeTests/";

    /** A book for 40, food for 100 and electronics for 500. */
    static List<Item> threeItems() {
        return List.of(new Book("Novel", 40), new Food("Coffee", 100),
                new Electronics("Headphones", 500));
    }

    /** The same cart, and a gift card for 100. */
    static List<Item> withGiftCard() {
        List<Item> cart = new ArrayList<>(threeItems());
        cart.add(new GiftCard("Gift card", 100));
        return List.copyOf(cart);
    }

    @Test
    @DisplayName("the rates are books 5%, food 1% and electronics 20%")
    void theRates() {
        assertEquals(5, Rates.BOOK_TAX);
        assertEquals(1, Rates.FOOD_TAX);
        assertEquals(20, Rates.ELECTRONICS_TAX);
        assertEquals(20, Rates.STANDARD_TAX);
    }

    @Test
    @DisplayName("stage one: each item computes its own tax, 2 + 1 + 100 = 103")
    void eachItemComputesItsOwnTax() {
        var book = new dev.kaldiroglu.dp.behavioral.visitor.checkout.problem.methods.Book("Novel", 40);
        var food = new dev.kaldiroglu.dp.behavioral.visitor.checkout.problem.methods.Food("Coffee", 100);
        var electronics = new dev.kaldiroglu.dp.behavioral.visitor.checkout.problem.methods.Electronics("Headphones", 500);

        assertEquals(2, book.tax());
        assertEquals(1, food.tax());
        assertEquals(100, electronics.tax());
        assertEquals(103, book.tax() + food.tax() + electronics.tax());
        assertEquals(50, book.shippingCost() + food.shippingCost() + electronics.shippingCost());
        assertEquals("Novel 40 (tax 2)", book.receiptLine());
    }

    @Test
    @DisplayName("stage one: every operation is a method on every item, three operations in three classes")
    void everyOperationOnEveryItem() {
        List<String> operations = Arrays.stream(
                        dev.kaldiroglu.dp.behavioral.visitor.checkout.problem.methods.Item.class.getDeclaredMethods())
                .map(Method::getName)
                .filter(name -> !name.equals("name") && !name.equals("price"))
                .sorted()
                .toList();
        assertEquals(List.of("receiptLine", "shippingCost", "tax"), operations);
    }

    @Test
    @DisplayName("stage two: overloads are chosen at compile time, so the cart's tax is 128 and not 103")
    void overloadsChargeTheStandardRate() {
        OverloadedTax tax = new OverloadedTax();

        assertEquals(128, tax.total(threeItems()));
        // Called with the exact static type, each overload is correct. The loop never does that.
        assertEquals(2, tax.taxOf(new Book("Novel", 40)));
        assertEquals(1, tax.taxOf(new Food("Coffee", 100)));
        Item book = new Book("Novel", 40);
        assertEquals(8, tax.taxOf(book), "a book held as an Item is taxed at 20 percent");
    }

    @Test
    @DisplayName("stage three: type tests give the correct tax, 103, for the three items")
    void typeTestsAreCorrectForKnownItems() {
        assertEquals(103, new TypeTestTax().total(threeItems()));
        assertEquals(50, new TypeTestShipping().total(threeItems()));
    }

    @Test
    @DisplayName("stage three: a gift card falls into the else branch, so tax is 123 and shipping 60")
    void theGiftCardFallsIntoTheElse() {
        TypeTestTax tax = new TypeTestTax();

        assertEquals(List.of(2, 1, 100, 20), withGiftCard().stream().map(tax::taxOf).toList());
        assertEquals(123, tax.total(withGiftCard()));
        assertEquals(60, new TypeTestShipping().total(withGiftCard()));
    }

    @Test
    @DisplayName("stage three's Item is not sealed, so the compiler cannot list the kinds of item")
    void theItemIsNotSealed() {
        assertFalse(Item.class.isSealed());
        String code = codeOf(SOURCE + "TypeTestTax.java");
        assertEquals(3, code.split("instanceof", -1).length - 1);
        assertTrue(code.contains("else {"));
    }

    @Test
    @DisplayName("stage three: each branch calls a private method for one kind of item")
    void eachBranchCallsAPrivateMethod() throws NoSuchMethodException {
        for (var m : List.of(
                TypeTestTax.class.getDeclaredMethod("taxOfBook", Book.class),
                TypeTestTax.class.getDeclaredMethod("taxOfFood", Food.class),
                TypeTestTax.class.getDeclaredMethod("taxOfElectronics", Electronics.class),
                TypeTestTax.class.getDeclaredMethod("standardTax", Item.class))) {
            assertTrue(java.lang.reflect.Modifier.isPrivate(m.getModifiers()), m.getName());
        }
        String code = codeOf(SOURCE + "TypeTestTax.java");
        for (String call : List.of("return taxOfBook(book);", "return taxOfFood(food);",
                "return taxOfElectronics(electronics);", "return standardTax(item);")) {
            assertTrue(code.contains(call), call);
        }
    }

    @Test
    @DisplayName("stage two's Main: held as its own type each item's tax is correct (103); held as an Item, 128")
    void stageTwoMainOutput() {
        assertEquals(List.of(
                "Each item held as its own type, so taxOf(Book), taxOf(Food) and taxOf(Electronics) are called:",
                "  Novel       40  tax   2",
                "  Coffee     100  tax   1",
                "  Headphones 500  tax 100",
                "  total tax 103",
                "Each item held as an Item, as in the cart, so taxOf(Item) is called:",
                "  Novel       40  tax   8",
                "  Coffee     100  tax  20",
                "  Headphones 500  tax 100",
                "  total tax 128"),
                dev.kaldiroglu.dp.behavioral.visitor.Printed.by(() ->
                        dev.kaldiroglu.dp.behavioral.visitor.checkout.problem.overloads.Main.main(new String[0])));
    }

    @Test
    @DisplayName("stage three's Main prints tax 103 and shipping 50 for three items")
    void stageThreeMainOutput() {
        assertEquals(List.of("Stage three, type tests: tax 103, shipping 50"),
                dev.kaldiroglu.dp.behavioral.visitor.Printed.by(() ->
                        dev.kaldiroglu.dp.behavioral.visitor.checkout.problem.typeTests.Main.main(new String[0])));
    }

    @Test
    @DisplayName("GiftCardMain prints tax 123 and shipping 60 once a gift card is added")
    void giftCardMainOutput() {
        assertEquals(List.of(
                "A gift card for 100 is added. It has no tax and is not shipped.",
                "Stage three, type tests: tax 123, shipping 60 (the else branch charges the standard rates)"),
                dev.kaldiroglu.dp.behavioral.visitor.Printed.by(() -> GiftCardMain.main(new String[0])));
    }

    @Test
    @DisplayName("stage one's Main prints each item's line, then tax 103 and shipping 50")
    void stageOneMainOutput() {
        assertEquals(List.of("Novel 40 (tax 2)", "Coffee 100 (tax 1)", "Headphones 500 (tax 100)",
                        "Tax 103, shipping 50",
                        "Three operations, written in each of the three item classes."),
                dev.kaldiroglu.dp.behavioral.visitor.Printed.by(() ->
                        dev.kaldiroglu.dp.behavioral.visitor.checkout.problem.methods.Main.main(new String[0])));
    }
}
