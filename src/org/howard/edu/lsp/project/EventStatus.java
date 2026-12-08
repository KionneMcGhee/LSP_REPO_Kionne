package org.howard.edu.lsp.project;

/** Registration policy for an event. */
public enum EventStatus {
    /** New registrations are permitted while seats are available. */
    OPEN,
    /** Existing registrations stand, but the roster is closed. */
    CLOSED,
    /** The event will not take place. */
    CANCELED
}
