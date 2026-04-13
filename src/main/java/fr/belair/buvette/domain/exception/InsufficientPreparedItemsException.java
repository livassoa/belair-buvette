package fr.belair.buvette.domain.exception;

/**
 * Thrown when the barman attempts to mark an order as ready
 * but not all items have been prepared yet.
 */
public class InsufficientPreparedItemsException extends RuntimeException {

    public InsufficientPreparedItemsException(String message) {
        super(message);
    }
}
