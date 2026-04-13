package fr.belair.buvette.domain.model;

import fr.belair.buvette.domain.event.DomainEvent;
import fr.belair.buvette.domain.event.OrderAcknowledgedEvent;
import fr.belair.buvette.domain.event.OrderChangeAcceptedEvent;
import fr.belair.buvette.domain.event.OrderReadyEvent;
import fr.belair.buvette.domain.exception.InsufficientPreparedItemsException;
import fr.belair.buvette.domain.exception.NoTransferableItemException;
import fr.belair.buvette.domain.policy.PreparationTimingPolicy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Aggregate root representing a buvette order.
 *
 * <p>An order is placed by a festivalier, acknowledged by the barman, prepared item by item,
 * then marked as ready for collection. The barman may also accept a change request if at
 * least one prepared item can be transferred to another order.
 *
 * <p>All state-transition invariants are enforced here as first-class business rules.
 * Domain events are collected and can be retrieved via {@link #pullPendingEvents()}.
 */
public class Order {

    private final String id;
    private final String festivalierId;
    private final List<OrderItem> items;
    private OrderStatus status;
    private final List<DomainEvent> pendingEvents;

    public Order(String id, String festivalierId, List<OrderItem> items) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id must not be blank");
        if (festivalierId == null || festivalierId.isBlank())
            throw new IllegalArgumentException("festivalierId must not be blank");
        if (items == null || items.isEmpty())
            throw new IllegalArgumentException("an order must contain at least one item");
        this.id = id;
        this.festivalierId = festivalierId;
        this.items = new ArrayList<>(items);
        this.status = OrderStatus.PLACED;
        this.pendingEvents = new ArrayList<>();
    }

    // -------------------------------------------------------------------------
    // State transitions
    // -------------------------------------------------------------------------

    /**
     * The barman acknowledges the order: transitions it to {@link OrderStatus#ACKNOWLEDGED},
     * calculates the estimated preparation time, and emits an {@link OrderAcknowledgedEvent}
     * to notify the festivalier that preparation has started.
     *
     * @param policy the preparation timing policy used to calculate the estimated time
     * @throws IllegalStateException if the order is not in {@link OrderStatus#PLACED} state
     */
    public void acknowledge(PreparationTimingPolicy policy) {
        if (status != OrderStatus.PLACED) {
            throw new IllegalStateException(
                    "Order can only be acknowledged when in PLACED state, but current state is: " + status);
        }
        status = OrderStatus.ACKNOWLEDGED;
        int prepTime = policy.calculatePreparationTime(items);
        pendingEvents.add(new OrderAcknowledgedEvent(id, prepTime));
    }

    /**
     * The barman marks the order as ready for collection: transitions it to
     * {@link OrderStatus#READY} and emits an {@link OrderReadyEvent} to notify the festivalier.
     *
     * @throws IllegalStateException             if the order is not in {@link OrderStatus#ACKNOWLEDGED} state
     * @throws InsufficientPreparedItemsException if not all items in the order have been prepared
     */
    public void markReady() {
        if (status != OrderStatus.ACKNOWLEDGED) {
            throw new IllegalStateException(
                    "Order can only be marked ready when in ACKNOWLEDGED state, but current state is: " + status);
        }
        boolean allPrepared = items.stream().allMatch(OrderItem::isPrepared);
        if (!allPrepared) {
            throw new InsufficientPreparedItemsException(
                    "Cannot mark order as ready: not all items have been prepared");
        }
        status = OrderStatus.READY;
        pendingEvents.add(new OrderReadyEvent(id));
    }

    /**
     * The barman accepts a change request: at least one prepared item is transferred out,
     * the preparation time is recalculated for the remaining (unprepared) items, and an
     * {@link OrderChangeAcceptedEvent} is emitted to notify the festivalier of the new
     * estimated preparation time.
     *
     * @param policy the preparation timing policy used to recalculate the estimated time
     * @throws IllegalStateException       if the order is not in {@link OrderStatus#ACKNOWLEDGED} state
     * @throws NoTransferableItemException if no item has been prepared (nothing to transfer)
     */
    public void acceptChangeRequest(PreparationTimingPolicy policy) {
        if (status != OrderStatus.ACKNOWLEDGED) {
            throw new IllegalStateException(
                    "Change request can only be accepted when in ACKNOWLEDGED state, but current state is: " + status);
        }
        boolean hasTransferable = items.stream().anyMatch(OrderItem::isPrepared);
        if (!hasTransferable) {
            throw new NoTransferableItemException(
                    "Cannot accept change request: no prepared item can be transferred");
        }
        List<OrderItem> remainingItems = items.stream()
                .filter(item -> !item.isPrepared())
                .toList();
        int newPrepTime = policy.calculatePreparationTime(remainingItems);
        pendingEvents.add(new OrderChangeAcceptedEvent(id, newPrepTime));
    }

    // -------------------------------------------------------------------------
    // Item preparation
    // -------------------------------------------------------------------------

    /**
     * Records that a specific item (identified by its type) has been prepared by the barman.
     * All items with the given type will be marked as prepared.
     *
     * @param itemType the type of the item that has been prepared
     */
    public void recordItemPrepared(String itemType) {
        items.stream()
                .filter(item -> item.getType().equals(itemType))
                .forEach(OrderItem::markAsPrepared);
    }

    // -------------------------------------------------------------------------
    // Domain event collection
    // -------------------------------------------------------------------------

    /**
     * Returns and clears all domain events that have been accumulated since the last call.
     *
     * @return an unmodifiable snapshot of pending domain events
     */
    public List<DomainEvent> pullPendingEvents() {
        List<DomainEvent> snapshot = Collections.unmodifiableList(new ArrayList<>(pendingEvents));
        pendingEvents.clear();
        return snapshot;
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    public String getId() {
        return id;
    }

    public String getFestivalierId() {
        return festivalierId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
