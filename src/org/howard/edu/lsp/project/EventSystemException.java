package org.howard.edu.lsp.project;

/** Reports a rejected request to the event registration system. */
public final class EventSystemException extends RuntimeException {
    /** Serialization version for the exception. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a domain error with a reason suitable for the caller.
     * @param message reason the operation failed
     */
    public EventSystemException(String message) {
        super(message);
    }
}
