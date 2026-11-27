package dev.kaldiroglu.dp.behavioral.visitor.checkout.problem.typeTests;

import dev.kaldiroglu.dp.behavioral.visitor.checkout.problem.common.Book;
import dev.kaldiroglu.dp.behavioral.visitor.checkout.problem.common.Electronics;
import dev.kaldiroglu.dp.behavioral.visitor.checkout.problem.common.Food;
import dev.kaldiroglu.dp.behavioral.visitor.checkout.problem.common.Item;
import dev.kaldiroglu.dp.behavioral.visitor.checkout.problem.common.Rates;

import java.util.List;

/**
 * Stage three: one class for the tax, which tests the type of each item.
 * <p>
 * Each branch calls a private method that knows one kind of item.
 * <p>
 * Correct for every item the shop sold when it was written. The last branch charges the
 * standard rate, so an item kind added later is taxed without any error — a gift card is
 * charged 20 percent, and nothing tells the developer that a branch is missing.
 */
public final class TypeTestTax {

    public int taxOf(Item item) {
        if (item instanceof Book book) {
            return taxOfBook(book);
        } else if (item instanceof Food food) {
            return taxOfFood(food);
        } else if (item instanceof Electronics electronics) {
            return taxOfElectronics(electronics);
        } else {
            return standardTax(item);
        }
    }

    private int taxOfBook(Book book) {
        return book.price() * Rates.BOOK_TAX / 100;
    }

    private int taxOfFood(Food food) {
        return food.price() * Rates.FOOD_TAX / 100;
    }

    private int taxOfElectronics(Electronics electronics) {
        return electronics.price() * Rates.ELECTRONICS_TAX / 100;
    }

    private int standardTax(Item item) {
        return item.price() * Rates.STANDARD_TAX / 100;
    }

    public int total(List<Item> cart) {
        return cart.stream().mapToInt(this::taxOf).sum();
    }
}
