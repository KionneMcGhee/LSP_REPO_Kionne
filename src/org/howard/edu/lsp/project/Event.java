package org.howard.edu.lsp.project;

/**
 * Immutable event record returned to callers.
 * @param id unique campus event identifier
 * @param details schedule, venue and seat limit
 * @param status current registration policy
 */
public record Event(String id, EventDetails details, EventStatus status) {
    /** Requires a complete event record. */
    public Event {
        id = Fields.text(id, "Event ID");
        Fields.required(details, "Event details");
        Fields.required(status, "Event status");
    }
}
