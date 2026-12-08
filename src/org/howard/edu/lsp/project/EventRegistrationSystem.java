package org.howard.edu.lsp.project;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Manages the campus event catalog, attendee directory and seat reservations.
 * Each operation completes under one lock so competing requests for the last seat
 * see a consistent roster. Returned records are immutable snapshots.
 */
public final class EventRegistrationSystem {
    /** Source of reservation and scheduling times. */
    private final Clock clock;
    /** Catalog indexed by normalized event identifier. */
    private final Map<String, Event> events = new LinkedHashMap<>();
    /** Directory indexed by normalized attendee identifier. */
    private final Map<String, Attendee> attendees = new LinkedHashMap<>();
    /** Seat records in reservation creation order. */
    private final Map<UUID, Registration> registrations = new LinkedHashMap<>();

    /** Opens an empty catalog using the current UTC clock. */
    public EventRegistrationSystem() {
        this(Clock.systemUTC());
    }

    /**
     * Opens an empty catalog using the given clock for scheduling and reservations.
     * @param clock source of current time
     */
    public EventRegistrationSystem(Clock clock) {
        this.clock = Fields.required(clock, "Clock");
    }

    /**
     * Adds an open event to the catalog.
     * @param role role of the authenticated caller
     * @param id unique event identifier
     * @param details event listing
     * @return the new event
     * @throws EventSystemException if authorization, fields or uniqueness checks fail
     */
    public synchronized Event createEvent(Role role, String id, EventDetails details) {
        requireStaff(role);
        Event event = new Event(id, details, EventStatus.OPEN);
        if (events.putIfAbsent(event.id(), event) != null) {
            throw new EventSystemException("Event ID already exists: " + event.id());
        }
        return event;
    }

    /**
     * Retrieves the current event record.
     * @param id event identifier
     * @return the matching event
     * @throws EventSystemException if the event is missing
     */
    public synchronized Event getEvent(String id) {
        return lookup(events, Fields.text(id, "Event ID"), "Event");
    }

    /**
     * Replaces a listing before the original start time while protecting occupied seats.
     * @param role role of the authenticated caller
     * @param id event identifier
     * @param details replacement listing, including its new start time
     * @return the revised event
     * @throws EventSystemException if the change is unauthorized or invalid
     */
    public synchronized Event updateEvent(Role role, String id, EventDetails details) {
        requireStaff(role);
        Event old = getEvent(id);
        Fields.required(details, "Event details");
        var now = clock.instant();
        if (!now.isBefore(old.details().startsAt()) || !now.isBefore(details.startsAt())) {
            throw new EventSystemException("Both the original and revised start must be in the future");
        }
        if (old.status() == EventStatus.CANCELED) {
            throw new EventSystemException("Cannot edit a canceled event");
        }
        if (details.capacity() < activeCount(old.id())) {
            throw new EventSystemException("Capacity cannot be lower than the active roster");
        }
        return saveEvent(new Event(old.id(), details, old.status()));
    }

    /**
     * Stops further registrations while retaining the existing roster.
     * @param role role of the authenticated caller
     * @param id event identifier
     * @return the closed event
     * @throws EventSystemException if unauthorized, missing or already canceled
     */
    public synchronized Event closeEvent(Role role, String id) {
        requireStaff(role);
        Event event = getEvent(id);
        if (event.status() == EventStatus.CANCELED) {
            throw new EventSystemException("A canceled event cannot be closed");
        }
        return saveEvent(new Event(event.id(), event.details(), EventStatus.CLOSED));
    }

    /**
     * Cancels an event and releases its active registrations in one operation.
     * @param role role of the authenticated caller
     * @param id event identifier
     * @return the canceled event
     * @throws EventSystemException if unauthorized or the event is missing
     */
    public synchronized Event cancelEvent(Role role, String id) {
        requireStaff(role);
        Event event = getEvent(id);
        registrations.replaceAll((key, seat) -> seat.eventId().equals(event.id())
                && seat.status() == RegistrationStatus.ACTIVE ? seat.canceled() : seat);
        return saveEvent(new Event(event.id(), event.details(), EventStatus.CANCELED));
    }

    /**
     * Adds a person to the attendee directory.
     * @param id unique attendee identifier
     * @param firstName given name
     * @param lastName family name
     * @param email contact email
     * @return the new attendee
     * @throws EventSystemException if the identifier exists or a field is invalid
     */
    public synchronized Attendee createAttendee(String id, String firstName, String lastName, String email) {
        Attendee person = new Attendee(id, firstName, lastName, email);
        if (attendees.putIfAbsent(person.id(), person) != null) {
            throw new EventSystemException("Attendee ID already exists: " + person.id());
        }
        return person;
    }

    /**
     * Retrieves a person from the directory.
     * @param id attendee identifier
     * @return the matching attendee
     * @throws EventSystemException if the attendee is missing
     */
    public synchronized Attendee getAttendee(String id) {
        return lookup(attendees, Fields.text(id, "Attendee ID"), "Attendee");
    }

    /**
     * Reserves a seat. A returning attendee reactivates the same registration ID.
     * @param eventId selected event
     * @param attendeeId attendee requesting the seat
     * @return the active registration
     * @throws EventSystemException if a record is missing, the roster is closed,
     *         the event is full or the attendee already holds a seat
     */
    public synchronized Registration register(String eventId, String attendeeId) {
        Event event = getEvent(eventId);
        Attendee attendee = getAttendee(attendeeId);
        if (event.status() != EventStatus.OPEN) {
            throw new EventSystemException("Event is not open for registration");
        }
        Registration previous = registrations.values().stream()
                .filter(r -> r.eventId().equals(event.id()) && r.attendeeId().equals(attendee.id()))
                .findFirst().orElse(null);
        if (previous != null && previous.status() == RegistrationStatus.ACTIVE) {
            throw new EventSystemException("Attendee already holds a seat");
        }
        if (activeCount(event.id()) >= event.details().capacity()) {
            throw new EventSystemException("Event is full");
        }
        UUID id = previous == null ? UUID.randomUUID() : previous.id();
        Registration seat = new Registration(id, event.id(), attendee.id(), clock.instant(),
                RegistrationStatus.ACTIVE);
        registrations.put(id, seat);
        return seat;
    }

    /**
     * Releases a seat. Repeating a cancellation leaves the roster unchanged.
     * @param id registration identifier
     * @return the canceled registration
     * @throws EventSystemException if the registration is missing
     */
    public synchronized Registration cancelRegistration(UUID id) {
        Registration seat = lookup(registrations, Fields.required(id, "Registration ID"), "Registration");
        Registration canceled = seat.canceled();
        registrations.put(id, canceled);
        return canceled;
    }

    /**
     * Lists everyone currently holding a seat at the event.
     * @param eventId event identifier
     * @return immutable attendee roster in registration record order
     * @throws EventSystemException if the event is missing
     */
    public synchronized List<Attendee> attendeesForEvent(String eventId) {
        Event event = getEvent(eventId);
        return registrations.values().stream()
                .filter(r -> r.eventId().equals(event.id()) && r.status() == RegistrationStatus.ACTIVE)
                .map(r -> attendees.get(r.attendeeId())).toList();
    }

    /**
     * Lists events for which an attendee currently holds a seat.
     * @param attendeeId attendee identifier
     * @return immutable list of current event snapshots in registration record order
     * @throws EventSystemException if the attendee is missing
     */
    public synchronized List<Event> eventsForAttendee(String attendeeId) {
        Attendee attendee = getAttendee(attendeeId);
        return registrations.values().stream()
                .filter(r -> r.attendeeId().equals(attendee.id()) && r.status() == RegistrationStatus.ACTIVE)
                .map(r -> events.get(r.eventId())).toList();
    }

    /**
     * Counts only seats that still occupy capacity.
     * @param eventId normalized event identifier
     * @return occupied seat count
     */
    private long activeCount(String eventId) {
        return registrations.values().stream()
                .filter(r -> r.eventId().equals(eventId) && r.status() == RegistrationStatus.ACTIVE)
                .count();
    }

    /**
     * Saves an immutable replacement for an existing catalog record.
     * @param event updated event
     * @return saved snapshot
     */
    private Event saveEvent(Event event) {
        events.put(event.id(), event);
        return event;
    }

    /**
     * Limits event management to staff.
     * @param role role supplied by the trusted caller
     */
    private static void requireStaff(Role role) {
        if (role != Role.STAFF) {
            throw new EventSystemException("Staff access is required");
        }
    }

    /**
     * Resolves a verified identifier or reports a domain error.
     * @param <K> identifier type
     * @param <V> record type
     * @param records records keyed by identifier
     * @param key identifier to look up
     * @param label record type for error reporting
     * @return matching record
     */
    private static <K, V> V lookup(Map<K, V> records, K key, String label) {
        V value = records.get(key);
        if (value == null) {
            throw new EventSystemException(label + " not found: " + key);
        }
        return value;
    }
}
