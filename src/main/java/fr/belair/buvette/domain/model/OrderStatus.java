package fr.belair.buvette.domain.model;

/**
 * Lifecycle states of an order.
 */
public enum OrderStatus {
    /** Initial state: order has been placed by the festivalier. */
    PLACED,
    /** The barman has acknowledged the order and preparation has started. */
    ACKNOWLEDGED,
    /** All items are prepared and the festivalier can collect the order. */
    READY
}
