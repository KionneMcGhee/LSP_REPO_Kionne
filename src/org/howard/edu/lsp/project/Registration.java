package org.howard.edu.lsp.project;

import java.time.Instant;
import java.util.UUID;

/**
 * One attendee's seat record for one event.
 * @param id unique registration identifier
 * @param eventId event identifier
 * @param attendeeId attendee identifier
 * @param registeredAt time the seat was most recently reserved
 * @param status whether the seat is currently occupied
 */
public record Registration(UUID id, String eventId, String attendeeId,
                           Instant registeredAt, RegistrationStatus status) {
    /** Requires complete identifiers, timestamp and status. */
    public Registration {
        Fields.required(id, "Registration ID");
        eventId = Fields.text(eventId, "Event ID");
        attendeeId = Fields.text(attendeeId, "Attendee ID");
        Fields.required(registeredAt, "Registration time");
        Fields.required(status, "Registration status");
    }

    /**
     * Preserves the identity and reservation timestamp while releasing the seat.
     * @return canceled snapshot of this registration
     */
    Registration canceled() {
        return new Registration(id, eventId, attendeeId, registeredAt, RegistrationStatus.CANCELED);
    }
}
