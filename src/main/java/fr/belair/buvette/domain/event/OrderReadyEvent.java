package fr.belair.buvette.domain.event;

import java.time.Instant;

/**
 * Emitted when all items of an order are prepared and the festivalier can collect it.
 */
public class OrderReadyEvent implements DomainEvent {

    private final String orderId;
    private final Instant occurredAt;

    public OrderReadyEvent(String orderId) {
        this.orderId = orderId;
        this.occurredAt = Instant.now();
    }

    public String getOrderId() {
        return orderId;
    }

    @Override
    public Instant occurredAt() {
        return occurredAt;
    }
}
