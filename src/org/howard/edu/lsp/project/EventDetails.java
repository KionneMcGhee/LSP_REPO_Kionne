package org.howard.edu.lsp.project;

import java.time.Instant;

/**
 * Editable information printed in the campus event listing.
 * @param name event name
 * @param description summary for prospective attendees
 * @param location venue or meeting link
 * @param startsAt scheduled start as an absolute instant
 * @param capacity maximum number of active registrations
 */
public record EventDetails(String name, String description, String location,
                           Instant startsAt, int capacity) {
    /** Validates the event listing before it can be used. */
    public EventDetails {
        name = Fields.text(name, "Event name");
        description = Fields.text(description, "Description");
        location = Fields.text(location, "Location");
        Fields.required(startsAt, "Start time");
        if (capacity < 1) {
            throw new EventSystemException("Capacity must be at least one");
        }
    }
}
