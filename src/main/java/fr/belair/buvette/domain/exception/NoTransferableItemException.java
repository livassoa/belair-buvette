package fr.belair.buvette.domain.exception;

/**
 * Thrown when the barman attempts to accept a change request but no prepared item
 * in the order can be transferred to another order.
 */
public class NoTransferableItemException extends RuntimeException {

    public NoTransferableItemException(String message) {
        super(message);
    }
}
