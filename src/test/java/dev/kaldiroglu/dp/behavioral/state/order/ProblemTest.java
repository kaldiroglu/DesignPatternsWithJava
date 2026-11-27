package dev.kaldiroglu.dp.behavioral.state.order;

import dev.kaldiroglu.dp.behavioral.state.order.problem.enumStates.*;
import dev.kaldiroglu.dp.behavioral.state.order.problem.flags.*;
import dev.kaldiroglu.dp.behavioral.state.order.problem.switching.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;

import dev.kaldiroglu.dp.behavioral.state.Printed;

import static dev.kaldiroglu.dp.behavioral.state.Printed.codeOf;
import static org.junit.jupiter.api.Assertions.*;

/**
 * The three designs of Part 1: flags, a switch, and enum constants. Every figure the Part 1
 * slides quote about them is asserted here.
 */
class ProblemTest {

    private static final String SOURCE =
            "src/main/java/dev/kaldiroglu/dp/behavioral/state/order/problem/";

    @Test
    @DisplayName("stage one keeps four boolean flags, which make sixteen combinations for five statuses")
    void fourFlagsSixteenCombinations() {
        List<Field> flags = Arrays.stream(FlagOrder.class.getDeclaredFields())
                .filter(f -> f.getType() == boolean.class)
                .toList();

        assertEquals(4, flags.size());
        assertEquals(16, 1 << flags.size());
        assertEquals(5, Status.values().length, "only five of the combinations are real statuses");
    }

    @Test
    @DisplayName("stage one works: an order is paid, shipped and delivered")
    void flagsWork() {
        FlagOrder order = new FlagOrder();
        order.pay();
        order.ship("TR-1");
        order.deliver();

        assertEquals(List.of("paid", "shipped TR-1", "delivered"), order.events());
        assertThrows(IllegalStateException.class, order::cancel);
    }

    @Test
    @DisplayName("stage one refunds a paid order that is cancelled")
    void flagsRefund() {
        FlagOrder order = new FlagOrder();
        order.pay();
        order.cancel();

        assertEquals(List.of("paid", "cancelled, refund issued"), order.events());
        assertThrows(IllegalStateException.class, () -> order.ship("TR-1"));
    }

    @Test
    @DisplayName("stage two has exactly one status, and refuses what that status does not allow")
    void switchingOrder() {
        SwitchingOrder order = new SwitchingOrder();
        assertEquals(Status.PLACED, order.status());

        order.pay();
        order.ship("TR-1");
        assertEquals(Status.SHIPPED, order.status());

        IllegalStateException refused = assertThrows(IllegalStateException.class, order::cancel);
        assertEquals("cannot cancel a shipped order", refused.getMessage());

        order.deliver();
        assertEquals(Status.DELIVERED, order.status());
        assertEquals(List.of("paid", "shipped TR-1", "delivered"), order.events());
    }

    @Test
    @DisplayName("stage two's switches have no default, so a missing status does not compile")
    void switchesHaveNoDefault() {
        String code = codeOf(SOURCE + "switching/SwitchingOrder.java");

        assertEquals(4, code.split("switch \\(status\\)", -1).length - 1,
                "pay, ship, deliver and cancel each switch on the status");
        assertFalse(code.contains("default"));
    }

    @Test
    @DisplayName("stage three works for the first shipment: three failures send the parcel back")
    void enumFirstShipment() {
        EnumOrder order = new EnumOrder();
        order.pay();
        order.ship("TR-1");
        order.failDelivery();
        order.failDelivery();
        assertEquals(OrderStatus.SHIPPED, order.status());

        order.failDelivery();

        assertEquals(OrderStatus.PAID, order.status());
        assertEquals("back to the warehouse", order.events().getLast());
    }

    @Test
    @DisplayName("stage three counts the second shipment's failures as 4, 5 and 6, and the parcel never goes back")
    void enumSecondShipmentHasNoLimit() {
        EnumOrder order = new EnumOrder();
        order.pay();
        order.ship("TR-1");
        order.failDelivery();
        order.failDelivery();
        order.failDelivery();
        order.ship("TR-2");
        order.failDelivery();
        order.failDelivery();
        order.failDelivery();

        List<String> secondShipment = order.events()
                .subList(order.events().indexOf("shipped TR-2") + 1, order.events().size());
        assertEquals(List.of("delivery attempt 4 failed", "delivery attempt 5 failed",
                "delivery attempt 6 failed"), secondShipment);
        assertEquals(OrderStatus.SHIPPED, order.status(), "still shipped: no limit");

        // And it goes on: the check is == 3, so no later failure reaches it either.
        order.failDelivery();
        assertEquals(OrderStatus.SHIPPED, order.status());
    }

    @Test
    @DisplayName("stage three keeps the shipment's data in the order, because a constant is shared")
    void theDataLivesInTheOrder() {
        List<String> orderFields = Arrays.stream(EnumOrder.class.getDeclaredFields())
                .filter(f -> !Modifier.isStatic(f.getModifiers()))
                .map(Field::getName)
                .toList();

        assertTrue(orderFields.containsAll(List.of("trackingNumber", "failedAttempts")));
        assertEquals(5, OrderStatus.values().length);
        assertTrue(Arrays.stream(OrderStatus.class.getDeclaredFields())
                .allMatch(f -> Modifier.isStatic(f.getModifiers())), "the enum has no instance fields of its own");
    }

    /** Reads or writes one of EnumOrder's package-private fields from this test's package. */
    private static Field orderField(String name) throws NoSuchFieldException {
        Field field = EnumOrder.class.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    @Test
    @DisplayName("stage three: resetting failedAttempts to 0 before the second shipment fixes the bug")
    void aResetFixesTheSecondShipment() throws Exception {
        EnumOrder order = new EnumOrder();
        order.pay();
        order.ship("TR-1");
        order.failDelivery();
        order.failDelivery();
        order.failDelivery();
        orderField("failedAttempts").setInt(order, 0);   // the line PAID.ship does not have
        order.ship("TR-2");
        order.failDelivery();
        order.failDelivery();
        order.failDelivery();

        List<String> secondShipment = order.events()
                .subList(order.events().indexOf("shipped TR-2") + 1, order.events().size());
        assertEquals(List.of("delivery attempt 1 failed", "delivery attempt 2 failed",
                "delivery attempt 3 failed", "back to the warehouse"), secondShipment);
        assertEquals(OrderStatus.PAID, order.status());
    }

    @Test
    @DisplayName("stage three: back at the warehouse the order is PAID, but it still holds the old tracking number")
    void theTrackingNumberOutlivesTheShipment() throws Exception {
        EnumOrder order = new EnumOrder();
        order.pay();
        order.ship("TR-1");
        order.failDelivery();
        order.failDelivery();
        order.failDelivery();

        assertEquals(OrderStatus.PAID, order.status());
        assertEquals("TR-1", orderField("trackingNumber").get(order));
        assertEquals(3, orderField("failedAttempts").getInt(order));
    }

    @Test
    @DisplayName("stage three's OrderStatus is an enum whose constants have their own methods")
    void enumConstantsHaveTheirOwnMethods() throws Exception {
        assertTrue(OrderStatus.class.isEnum());
        Class<?> paidBody = OrderStatus.PAID.getClass();
        assertNotEquals(OrderStatus.class, paidBody);
        assertEquals(OrderStatus.class, paidBody.getSuperclass());
        assertNotNull(paidBody.getDeclaredMethod("ship", EnumOrder.class, String.class));
        assertNotNull(OrderStatus.SHIPPED.getClass().getDeclaredMethod("failDelivery", EnumOrder.class));
    }

    @Test
    @DisplayName("stage one's Main prints the flags order paid, shipped and delivered")
    void stageOneMainOutput() {
        assertEquals(List.of("Stage one, four flags:   [paid, shipped TR-1, delivered]"),
                Printed.by(() -> dev.kaldiroglu.dp.behavioral.state.order.problem.flags.Main.main(new String[0])));
    }

    @Test
    @DisplayName("stage two's Main prints that the switch refuses to cancel a shipped order")
    void stageTwoMainOutput() {
        assertEquals(List.of("Stage two, one switch:   cannot cancel a shipped order"),
                Printed.by(() -> dev.kaldiroglu.dp.behavioral.state.order.problem.switching.Main.main(new String[0])));
    }

    @Test
    @DisplayName("stage three's Main prints the first shipment back at the warehouse, then a second shipment with attempts 4 to 8")
    void stageThreeMainOutput() {
        List<String> lines = Printed.by(() -> dev.kaldiroglu.dp.behavioral.state.order.problem.enumStates.Main.main(new String[0]));

        assertEquals(List.of(
                "Stage three, first shipment:  [paid, shipped TR-1, delivery attempt 1 failed, "
                        + "delivery attempt 2 failed, delivery attempt 3 failed, back to the warehouse] -> PAID",
                "Stage three, second shipment: [shipped TR-2, delivery attempt 4 failed, "
                        + "delivery attempt 5 failed, delivery attempt 6 failed, "
                        + "delivery attempt 7 failed, delivery attempt 8 failed] -> SHIPPED",
                "The count was not reset, so it never equals 3 again: the courier has no limit."),
                lines);
    }

    @Test
    @DisplayName("SecondShipmentMain prints the second shipment's failures as attempts 4 to 8")
    void secondShipmentMainOutput() {
        assertEquals(List.of(
                "Stage three, second shipment: [shipped TR-2, delivery attempt 4 failed, "
                        + "delivery attempt 5 failed, delivery attempt 6 failed, "
                        + "delivery attempt 7 failed, delivery attempt 8 failed] -> SHIPPED",
                "The count was not reset, so it never equals 3 again: the courier has no limit."),
                Printed.by(() -> SecondShipmentMain.main(new String[0])));
    }
}
