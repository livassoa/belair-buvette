package fr.belair.buvette.domain.aggregate;

import fr.belair.buvette.domain.event.DomainEvent;
import fr.belair.buvette.domain.event.OrderAcknowledgedEvent;
import fr.belair.buvette.domain.event.OrderChangeAcceptedEvent;
import fr.belair.buvette.domain.event.OrderReadyEvent;
import fr.belair.buvette.domain.exception.InsufficientPreparedItemsException;
import fr.belair.buvette.domain.exception.NoTransferableItemException;
import fr.belair.buvette.domain.model.ItemCategory;
import fr.belair.buvette.domain.model.Order;
import fr.belair.buvette.domain.model.OrderItem;
import fr.belair.buvette.domain.model.OrderStatus;
import fr.belair.buvette.domain.policy.PreparationTimingPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * TDD tests for the Order aggregate state transitions.
 * Covers scenarios 10-14 from the "Traiter une commande" feature.
 */
@DisplayName("Order aggregate")
class OrderAggregateTest {

    private PreparationTimingPolicy policy;

    @BeforeEach
    void setUp() {
        policy = new PreparationTimingPolicy();
    }

    // -------------------------------------------------------------------------
    // Scenario 10 – Acknowledging an order
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Scenario 10: acknowledging a PLACED order → ACKNOWLEDGED + preparation time event")
    void scenario10_acknowledgingPlacedOrder_transitionsToAcknowledgedAndEmitsEvent() {
        Order order = placedOrderWith(
                new OrderItem(ItemCategory.NON_ALCOHOLIC_BEVERAGE, "eau", 1),
                new OrderItem(ItemCategory.NON_ALCOHOLIC_BEVERAGE, "jus-orange", 1)
        );

        order.acknowledge(policy);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.ACKNOWLEDGED);

        List<DomainEvent> events = order.pullPendingEvents();
        assertThat(events).hasSize(1);
        assertThat(events.get(0)).isInstanceOf(OrderAcknowledgedEvent.class);

        OrderAcknowledgedEvent ack = (OrderAcknowledgedEvent) events.get(0);
        assertThat(ack.getOrderId()).isEqualTo("order-1");
        // 2 distinct non-alc types × 1 min = 2 min
        assertThat(ack.getEstimatedPreparationTimeMinutes()).isEqualTo(2);
    }

    @Test
    @DisplayName("Scenario 10: estimated preparation time in acknowledged event is calculated from the timing matrix")
    void scenario10_acknowledgingOrder_preparationTimeMatchesMatrix() {
        // 1 non-alc + 1 normal-alc → 1 + 2 = 3 min
        Order order = placedOrderWith(
                new OrderItem(ItemCategory.NON_ALCOHOLIC_BEVERAGE, "eau", 1),
                new OrderItem(ItemCategory.NORMAL_ALCOHOLIC_BEVERAGE, "biere", 1)
        );

        order.acknowledge(policy);

        OrderAcknowledgedEvent event = (OrderAcknowledgedEvent) order.pullPendingEvents().get(0);
        assertThat(event.getEstimatedPreparationTimeMinutes()).isEqualTo(3);
    }

    // -------------------------------------------------------------------------
    // Scenario 11 – Marking order as ready: all items prepared
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Scenario 11: marking ready when all items prepared → READY + ready event")
    void scenario11_markReadyWhenAllItemsPrepared_transitionsToReadyAndEmitsEvent() {
        OrderItem item1 = new OrderItem(ItemCategory.NON_ALCOHOLIC_BEVERAGE, "eau", 1);
        OrderItem item2 = new OrderItem(ItemCategory.SNACK, "chips", 1);
        item1.markAsPrepared();
        item2.markAsPrepared();

        Order order = acknowledgedOrderWith(item1, item2);

        order.markReady();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.READY);

        List<DomainEvent> events = order.pullPendingEvents();
        assertThat(events).hasSize(1);
        assertThat(events.get(0)).isInstanceOf(OrderReadyEvent.class);

        OrderReadyEvent readyEvent = (OrderReadyEvent) events.get(0);
        assertThat(readyEvent.getOrderId()).isEqualTo("order-1");
    }

    // -------------------------------------------------------------------------
    // Scenario 12 – Marking order as ready: items insufficiently prepared
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Scenario 12: marking ready when some items not prepared → InsufficientPreparedItemsException")
    void scenario12_markReadyWhenItemsInsufficient_throwsBusinessException() {
        OrderItem preparedItem = new OrderItem(ItemCategory.NON_ALCOHOLIC_BEVERAGE, "eau", 1);
        preparedItem.markAsPrepared();
        OrderItem unpreparedItem = new OrderItem(ItemCategory.SNACK, "chips", 1);
        // chips NOT prepared

        Order order = acknowledgedOrderWith(preparedItem, unpreparedItem);

        assertThatThrownBy(order::markReady)
                .isInstanceOf(InsufficientPreparedItemsException.class)
                .hasMessageContaining("not all items have been prepared");
    }

    @Test
    @DisplayName("Scenario 12 variant: marking ready when no items prepared → InsufficientPreparedItemsException")
    void scenario12_markReadyWhenNoItemsPrepared_throwsBusinessException() {
        Order order = acknowledgedOrderWith(
                new OrderItem(ItemCategory.NON_ALCOHOLIC_BEVERAGE, "eau", 1)
        );

        assertThatThrownBy(order::markReady)
                .isInstanceOf(InsufficientPreparedItemsException.class);
    }

    // -------------------------------------------------------------------------
    // Scenario 13 – Accepting a change request with a transferable item
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Scenario 13: change request accepted with at least one prepared item → recalculated prep time event")
    void scenario13_changeRequestAccepted_recalculatesForRemainingItems() {
        OrderItem preparedItem = new OrderItem(ItemCategory.NORMAL_ALCOHOLIC_BEVERAGE, "biere", 1);
        preparedItem.markAsPrepared(); // this item will be transferred

        OrderItem remainingItem = new OrderItem(ItemCategory.NON_ALCOHOLIC_BEVERAGE, "eau", 1);
        // eau is NOT prepared → it stays in the order

        Order order = acknowledgedOrderWith(preparedItem, remainingItem);

        order.acceptChangeRequest(policy);

        List<DomainEvent> events = order.pullPendingEvents();
        assertThat(events).hasSize(1);
        assertThat(events.get(0)).isInstanceOf(OrderChangeAcceptedEvent.class);

        OrderChangeAcceptedEvent changeEvent = (OrderChangeAcceptedEvent) events.get(0);
        assertThat(changeEvent.getOrderId()).isEqualTo("order-1");
        // Only "eau" (non-alc) remains → 1 distinct type × 1 min = 1 min
        assertThat(changeEvent.getNewEstimatedPreparationTimeMinutes()).isEqualTo(1);
    }

    @Test
    @DisplayName("Scenario 13 variant: change request with premium item transferred → new prep time for remaining items")
    void scenario13_changeRequestWithPremiumItemTransferred_correctNewPrepTime() {
        OrderItem transferredPremium = new OrderItem(ItemCategory.PREMIUM_ALCOHOLIC_BEVERAGE, "mojito", 1);
        transferredPremium.markAsPrepared();

        OrderItem remainingNormal = new OrderItem(ItemCategory.NORMAL_ALCOHOLIC_BEVERAGE, "biere", 1);
        OrderItem remainingMeal = new OrderItem(ItemCategory.MEAL, "burger", 1);

        Order order = acknowledgedOrderWith(transferredPremium, remainingNormal, remainingMeal);

        order.acceptChangeRequest(policy);

        OrderChangeAcceptedEvent changeEvent = (OrderChangeAcceptedEvent) order.pullPendingEvents().get(0);
        // Remaining: 1 meal + 1 normal-alc → 10 + max(2) = 12 min
        assertThat(changeEvent.getNewEstimatedPreparationTimeMinutes()).isEqualTo(12);
    }

    // -------------------------------------------------------------------------
    // Scenario 14 – Change request refused: no transferable item
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Scenario 14: change request refused when no item is prepared → NoTransferableItemException")
    void scenario14_changeRequestRejectedWhenNoTransferableItem_throwsBusinessException() {
        Order order = acknowledgedOrderWith(
                new OrderItem(ItemCategory.NON_ALCOHOLIC_BEVERAGE, "eau", 1),
                new OrderItem(ItemCategory.SNACK, "chips", 1)
        );
        // No items are prepared → none transferable

        assertThatThrownBy(() -> order.acceptChangeRequest(policy))
                .isInstanceOf(NoTransferableItemException.class)
                .hasMessageContaining("no prepared item can be transferred");
    }

    // -------------------------------------------------------------------------
    // Guard-rail tests for illegal state transitions
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Guard: cannot acknowledge an already ACKNOWLEDGED order")
    void guard_cannotAcknowledgeTwice() {
        Order order = acknowledgedOrderWith(
                new OrderItem(ItemCategory.NON_ALCOHOLIC_BEVERAGE, "eau", 1)
        );

        assertThatThrownBy(() -> order.acknowledge(policy))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Guard: cannot mark a PLACED order as ready (must be acknowledged first)")
    void guard_cannotMarkReadyBeforeAcknowledge() {
        Order order = placedOrderWith(
                new OrderItem(ItemCategory.NON_ALCOHOLIC_BEVERAGE, "eau", 1)
        );

        assertThatThrownBy(order::markReady)
                .isInstanceOf(IllegalStateException.class);
    }

    // -------------------------------------------------------------------------
    // recordItemPrepared helper
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("recordItemPrepared marks all items with the given type as prepared")
    void recordItemPrepared_marksMatchingItemsAsPrepared() {
        Order order = acknowledgedOrderWith(
                new OrderItem(ItemCategory.NON_ALCOHOLIC_BEVERAGE, "eau", 1),
                new OrderItem(ItemCategory.SNACK, "chips", 1)
        );

        order.recordItemPrepared("eau");

        assertThat(order.getItems())
                .filteredOn(item -> "eau".equals(item.getType()))
                .allMatch(OrderItem::isPrepared);
        assertThat(order.getItems())
                .filteredOn(item -> "chips".equals(item.getType()))
                .noneMatch(OrderItem::isPrepared);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Order placedOrderWith(OrderItem... items) {
        return new Order("order-1", "festivalier-1", List.of(items));
    }

    private Order acknowledgedOrderWith(OrderItem... items) {
        Order order = new Order("order-1", "festivalier-1", List.of(items));
        order.acknowledge(policy);
        order.pullPendingEvents(); // drain events from acknowledge
        return order;
    }
}
