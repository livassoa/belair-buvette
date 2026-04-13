package fr.belair.buvette.domain.event;

import java.time.Instant;

/**
 * Emitted when the barman acknowledges an order.
 * Notifies the festivalier that their order is being prepared.
 */
public class OrderAcknowledgedEvent implements DomainEvent {

    private final String orderId;
    private final int estimatedPreparationTimeMinutes;
    private final Instant occurredAt;

    public OrderAcknowledgedEvent(String orderId, int estimatedPreparationTimeMinutes) {
        this.orderId = orderId;
        this.estimatedPreparationTimeMinutes = estimatedPreparationTimeMinutes;
        this.occurredAt = Instant.now();
    }

    public String getOrderId() {
        return orderId;
    }

    public int getEstimatedPreparationTimeMinutes() {
        return estimatedPreparationTimeMinutes;
    }

    @Override
    public Instant occurredAt() {
        return occurredAt;
    }
}
