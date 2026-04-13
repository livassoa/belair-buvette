package fr.belair.buvette.domain.event;

import java.time.Instant;

/**
 * Emitted to remind festivaliers to hydrate.
 * Can be a regular hourly notification or an enhanced 30-minute notification
 * for festivaliers with high alcohol consumption.
 */
public class HydrationNotificationEvent implements DomainEvent {

    public enum Type {
        REGULAR,
        ENHANCED
    }

    private final String festivalierId;
    private final String message;
    private final Type type;
    private final Instant occurredAt;

    public HydrationNotificationEvent(String festivalierId, String message, Type type) {
        this.festivalierId = festivalierId;
        this.message = message;
        this.type = type;
        this.occurredAt = Instant.now();
    }

    public String getFestivalierId() {
        return festivalierId;
    }

    public String getMessage() {
        return message;
    }

    public Type getType() {
        return type;
    }

    @Override
    public Instant occurredAt() {
        return occurredAt;
    }
}
