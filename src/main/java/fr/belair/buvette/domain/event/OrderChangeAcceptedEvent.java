package fr.belair.buvette.domain.event;

import java.time.Instant;

/**
 * Emitted when the barman accepts a change request on an acknowledged order.
 * Carries the recalculated estimated preparation time for the remaining items.
 */
public class OrderChangeAcceptedEvent implements DomainEvent {

    private final String orderId;
    private final int newEstimatedPreparationTimeMinutes;
    private final Instant occurredAt;

    public OrderChangeAcceptedEvent(String orderId, int newEstimatedPreparationTimeMinutes) {
        this.orderId = orderId;
        this.newEstimatedPreparationTimeMinutes = newEstimatedPreparationTimeMinutes;
        this.occurredAt = Instant.now();
    }

    public String getOrderId() {
        return orderId;
    }

    public int getNewEstimatedPreparationTimeMinutes() {
        return newEstimatedPreparationTimeMinutes;
    }

    @Override
    public Instant occurredAt() {
        return occurredAt;
    }
}
