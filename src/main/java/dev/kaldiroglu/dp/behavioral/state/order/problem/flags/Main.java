package dev.kaldiroglu.dp.behavioral.state.order.problem.flags;

/**
 * Stage one: four flags. An order is paid, shipped and delivered.
 */
public final class Main {

    public static void main(String[] args) {
        FlagOrder flags = new FlagOrder();
        flags.pay();
        flags.ship("TR-1");
        flags.deliver();
//        flags.pay(); // Problem
//        flags.ship("TR-2"); // Problem
        System.out.println("Stage one, four flags:   " + flags.events());
    }
}
