package dev.kaldiroglu.dp.behavioral.visitor.checkout.solution;

import java.util.List;

/**
 * Runs one cart through the visitors: its tax, its shipping and its receipt.
 * <p>
 * The cart: a book for 40, food for 100, electronics for 500 and a gift card for 100.
 */
public final class Main {

    public static void main(String[] args) {
        Checkout checkout = new Checkout(List.of(
                new Book("Novel", 40),
                new Food("Coffee", 100),
                new Electronics("Headphones", 500),
                new GiftCard("Gift card", 100)));
        System.out.println("Visitors: tax " + checkout.total(new TaxVisitor())
                + ", shipping " + checkout.total(new ShippingVisitor()));

        System.out.println("Receipt");
        checkout.lines(new ReceiptLineVisitor()).forEach(line -> System.out.println("  " + line));
    }
}
