package fr.belair.buvette.domain.event;

import java.time.Instant;

/** Marker interface for all domain events produced by the buvette domain. */
public interface DomainEvent {

    /** The moment at which this event occurred. */
    Instant occurredAt();
}
