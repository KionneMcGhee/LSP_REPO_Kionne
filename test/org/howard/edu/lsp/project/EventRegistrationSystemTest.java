package org.howard.edu.lsp.project;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/** Exercises the service through the same public operations available to an application. */
class EventRegistrationSystemTest {
    /** Fixed instant used to test schedule boundaries. */
    private static final Instant NOW = Instant.parse("2026-12-07T18:00:00Z");
    /** Isolated catalog for the current test. */
    private EventRegistrationSystem system;
    /** Original listing for the research fair. */
    private EventDetails original;
    /** The one-seat research fair. */
    private Event event;
    /** First attendee in the fixture. */
    private Attendee maya;
    /** Second attendee in the fixture. */
    private Attendee jo;

    /** Creates the fixture that JUnit initializes before each test. */
    EventRegistrationSystemTest() { }

    /** Creates two attendees and a one-seat event for each independent test. */
    @BeforeEach
    void setUp() {
        system = new EventRegistrationSystem(Clock.fixed(NOW, ZoneOffset.UTC));
        original = new EventDetails("Research fair", "Student posters", "Founders Library",
                NOW.plusSeconds(7200), 1);
        event = system.createEvent(Role.STAFF, "FAIR", original);
        maya = system.createAttendee("A1", "Maya", "Hall", "maya@example.edu");
        jo = system.createAttendee("A2", "Jo", "Lee", "jo@example.edu");
    }

    /** Checks initialization, identifier normalization and the public event listing. */
    @Test
    void newEventIsOpenAndRetrievable() {
        Event saved = system.getEvent(" FAIR ");
        assertEquals("FAIR", saved.id());
        assertEquals(EventStatus.OPEN, saved.status());
        assertEquals("Research fair", saved.details().name());
        assertEquals("Student posters", saved.details().description());
        assertEquals("Founders Library", saved.details().location());
        assertEquals(NOW.plusSeconds(7200), saved.details().startsAt());
        assertEquals(1, saved.details().capacity());
        assertTrue(system.attendeesForEvent("FAIR").isEmpty());
    }

    /** Confirms that identity conflicts preserve the original directory and catalog entries. */
    @Test
    void duplicateIdsDoNotOverwriteRecords() {
        assertThrows(EventSystemException.class, () -> system.createEvent(Role.STAFF, " FAIR ", original));
        assertThrows(EventSystemException.class,
                () -> system.createAttendee("A1", "Other", "Name", "other@example.edu"));
        assertEquals(event, system.getEvent("FAIR"));
        Attendee saved = system.getAttendee("A1");
        assertEquals("A1", saved.id());
        assertEquals("Maya", saved.firstName());
        assertEquals("Hall", saved.lastName());
        assertEquals("maya@example.edu", saved.email());
    }

    /** Ensures event management requires staff authorization and rejected calls are atomic. */
    @Test
    void nonStaffCannotManageEvents() {
        assertThrows(EventSystemException.class, () -> system.createEvent(null, "NEW", original));
        assertThrows(EventSystemException.class, () -> system.createEvent(Role.ATTENDEE, "NEW", original));
        assertThrows(EventSystemException.class, () -> system.getEvent("NEW"));
        assertThrows(EventSystemException.class, () -> system.updateEvent(Role.ATTENDEE, "FAIR", original));
        assertThrows(EventSystemException.class, () -> system.closeEvent(Role.ATTENDEE, "FAIR"));
        assertThrows(EventSystemException.class, () -> system.cancelEvent(Role.ATTENDEE, "FAIR"));
        assertEquals(event, system.getEvent("FAIR"));
    }

    /** Checks missing identifiers on reads, edits, both report directions and reservations. */
    @Test
    void unknownRecordsProduceDomainErrors() {
        assertThrows(EventSystemException.class, () -> system.getEvent("missing"));
        assertThrows(EventSystemException.class, () -> system.getAttendee("missing"));
        assertThrows(EventSystemException.class, () -> system.updateEvent(Role.STAFF, "missing", original));
        assertThrows(EventSystemException.class, () -> system.closeEvent(Role.STAFF, "missing"));
        assertThrows(EventSystemException.class, () -> system.cancelEvent(Role.STAFF, "missing"));
        assertThrows(EventSystemException.class, () -> system.register("missing", "A1"));
        assertThrows(EventSystemException.class, () -> system.register("FAIR", "missing"));
        assertThrows(EventSystemException.class, () -> system.cancelRegistration(UUID.randomUUID()));
        assertThrows(EventSystemException.class, () -> system.attendeesForEvent("missing"));
        assertThrows(EventSystemException.class, () -> system.eventsForAttendee("missing"));
        assertTrue(system.attendeesForEvent("FAIR").isEmpty());
    }

    /** Exercises invalid listing fields and directory input without leaving partial records. */
    @Test
    void incompleteRecordsAreRejected() {
        assertThrows(EventSystemException.class, () -> system.createEvent(Role.STAFF, " ", original));
        assertThrows(EventSystemException.class, () -> system.createEvent(Role.STAFF, "E", null));
        assertThrows(EventSystemException.class, () -> new EventDetails("", "Talk", "Quad", NOW, 1));
        assertThrows(EventSystemException.class, () -> new EventDetails("Fair", null, "Quad", NOW, 1));
        assertThrows(EventSystemException.class, () -> new EventDetails("Fair", "Talk", " ", NOW, 1));
        assertThrows(EventSystemException.class, () -> new EventDetails("Fair", "Talk", "Quad", null, 1));
        assertThrows(EventSystemException.class,
                () -> system.createAttendee("A3", null, "Lee", "lee@example.edu"));
        assertThrows(EventSystemException.class,
                () -> system.createAttendee("A3", "Alex", "Lee", "two@@example.edu"));
        assertThrows(EventSystemException.class, () -> system.getAttendee("A3"));
        assertThrows(EventSystemException.class, () -> system.cancelRegistration(null));
    }

    /**
     * Checks the lower bound of the seat limit.
     * @param capacity invalid capacity
     */
    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void eventNeedsPositiveCapacity(int capacity) {
        assertThrows(EventSystemException.class,
                () -> new EventDetails("Fair", "Talk", "Quad", NOW, capacity));
    }

    /** Verifies all editable fields and confirms reports resolve the latest event record. */
    @Test
    void editBeforeStartPreservesIdentityAndRoster() {
        system.register("FAIR", "A1");
        EventDetails revised = new EventDetails("Career fair", "Alumni panel", "Blackburn",
                NOW.plusSeconds(3600), 2);
        Event edited = system.updateEvent(Role.STAFF, "FAIR", revised);
        assertEquals(revised, system.getEvent("FAIR").details());
        assertEquals("FAIR", edited.id());
        assertEquals(EventStatus.OPEN, edited.status());
        assertEquals(List.of(edited), system.eventsForAttendee("A1"));
        assertEquals(original, event.details());
        system.register("FAIR", "A2");
        assertEquals(List.of(maya, jo), system.attendeesForEvent("FAIR"));
        assertThrows(EventSystemException.class, () -> system.updateEvent(Role.STAFF, "FAIR", original));
        assertEquals(revised, system.getEvent("FAIR").details());
        assertEquals(edited, system.updateEvent(Role.STAFF, "FAIR", revised));
    }

    /**
     * Tests edits exactly at the start and after the start.
     * @param offset original start time relative to the fixed clock, in seconds
     */
    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void editAtOrAfterOriginalStartFails(int offset) {
        EventDetails started = new EventDetails("Talk", "Discussion", "Hall", NOW.plusSeconds(offset), 1);
        Event saved = system.createEvent(Role.STAFF, "TALK", started);
        assertThrows(EventSystemException.class, () -> system.updateEvent(Role.STAFF, "TALK", original));
        assertEquals(saved, system.getEvent("TALK"));
    }

    /** Tests that an edit cannot move an event to the current instant. */
    @Test
    void revisedStartMustBeFuture() {
        EventDetails tooEarly = new EventDetails("Fair", "Posters", "Quad", NOW, 1);
        assertThrows(EventSystemException.class, () -> system.updateEvent(Role.STAFF, "FAIR", tooEarly));
        assertEquals(event, system.getEvent("FAIR"));
    }

    /** Checks registration identity, time, status and the two roster views. */
    @Test
    void registrationHoldsOneSeatForOnePerson() {
        Registration seat = system.register(" FAIR ", " A1 ");
        assertNotNull(seat.id());
        assertEquals("FAIR", seat.eventId());
        assertEquals("A1", seat.attendeeId());
        assertEquals(NOW, seat.registeredAt());
        assertEquals(RegistrationStatus.ACTIVE, seat.status());
        assertEquals(List.of(maya), system.attendeesForEvent("FAIR"));
        assertEquals(List.of(event), system.eventsForAttendee("A1"));
        assertTrue(system.eventsForAttendee("A2").isEmpty());
    }

    /** Distinguishes a duplicate registration from reaching capacity with a different person. */
    @Test
    void duplicateCannotUseAnOtherwiseAvailableSeat() {
        EventDetails two = new EventDetails("Lab", "Robotics", "Lab A", NOW.plusSeconds(500), 2);
        system.createEvent(Role.STAFF, "LAB", two);
        var first = system.register("LAB", "A1");
        assertThrows(EventSystemException.class, () -> system.register("LAB", "A1"));
        var second = system.register("LAB", "A2");
        assertNotEquals(first.id(), second.id());
        assertEquals(List.of(maya, jo), system.attendeesForEvent("LAB"));
    }

    /** Proves cancellation frees exactly one seat, including when a client retries cancellation. */
    @Test
    void cancelReleasesExactlyOneSeat() {
        Registration seat = system.register("FAIR", "A1");
        assertThrows(EventSystemException.class, () -> system.register("FAIR", "A2"));
        Registration canceled = system.cancelRegistration(seat.id());
        assertEquals(RegistrationStatus.CANCELED, canceled.status());
        assertEquals(seat.registeredAt(), canceled.registeredAt());
        assertTrue(system.eventsForAttendee("A1").isEmpty());
        system.register("FAIR", "A2");
        assertEquals(canceled, system.cancelRegistration(seat.id()));
        assertThrows(EventSystemException.class, () -> system.register("FAIR", "A1"));
        assertEquals(List.of(jo), system.attendeesForEvent("FAIR"));
    }

    /** A returning attendee occupies one seat under the original registration identity. */
    @Test
    void returningAttendeeReusesCanceledRecord() {
        Registration first = system.register("FAIR", "A1");
        system.cancelRegistration(first.id());
        Registration second = system.register("FAIR", "A1");
        assertEquals(first.id(), second.id());
        assertEquals(RegistrationStatus.ACTIVE, second.status());
        assertEquals(List.of(maya), system.attendeesForEvent("FAIR"));
    }

    /** Closing preserves a roster and blocks new bookings even when seats become available. */
    @Test
    void closingFreezesNewRegistrations() {
        var seat = system.register("FAIR", "A1");
        Event closed = system.closeEvent(Role.STAFF, "FAIR");
        assertEquals(EventStatus.CLOSED, closed.status());
        assertEquals(List.of(closed), system.eventsForAttendee("A1"));
        assertEquals(List.of(maya), system.attendeesForEvent("FAIR"));
        system.cancelRegistration(seat.id());
        assertThrows(EventSystemException.class, () -> system.register("FAIR", "A2"));
        assertTrue(system.attendeesForEvent("FAIR").isEmpty());
    }

    /** Canceling one event removes only that event from participant schedules. */
    @Test
    void cancelEventReleasesOnlyItsOwnRoster() {
        Event other = system.createEvent(Role.STAFF, "TALK", original);
        system.register("FAIR", "A1");
        system.register("TALK", "A1");
        assertEquals(List.of(event, other), system.eventsForAttendee("A1"));
        system.closeEvent(Role.STAFF, "FAIR");
        Event canceled = system.cancelEvent(Role.STAFF, "FAIR");
        assertEquals(EventStatus.CANCELED, canceled.status());
        assertEquals(canceled, system.cancelEvent(Role.STAFF, "FAIR"));
        assertEquals(List.of(other), system.eventsForAttendee("A1"));
        assertEquals(List.of(maya), system.attendeesForEvent("TALK"));
        assertTrue(system.attendeesForEvent("FAIR").isEmpty());
        assertThrows(EventSystemException.class, () -> system.register("FAIR", "A2"));
        assertThrows(EventSystemException.class, () -> system.updateEvent(Role.STAFF, "FAIR", original));
        assertThrows(EventSystemException.class, () -> system.closeEvent(Role.STAFF, "FAIR"));
    }

    /** Reports are immutable point-in-time views, so callers cannot change future availability. */
    @Test
    void externalRosterCannotAlterCapacity() {
        system.register("FAIR", "A1");
        var before = system.attendeesForEvent("FAIR");
        assertThrows(UnsupportedOperationException.class, before::clear);
        system.cancelEvent(Role.STAFF, "FAIR");
        assertEquals(List.of(maya), before);
        assertTrue(system.attendeesForEvent("FAIR").isEmpty());
    }

    /**
     * Verifies the last seat can be awarded only once when two requests arrive together.
     * @throws Exception if the test workers fail or time out
     */
    @Test
    void concurrentRequestsCannotOverbook() throws Exception {
        var start = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(2);
        try {
            var one = pool.submit(requestSeat("A1", start));
            var two = pool.submit(requestSeat("A2", start));
            start.countDown();
            assertNotEquals(one.get(5, TimeUnit.SECONDS), two.get(5, TimeUnit.SECONDS));
            assertEquals(1, system.attendeesForEvent("FAIR").size());
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * Prepares a contender for the final seat.
     * @param attendeeId participant competing for the seat
     * @param start latch shared by both contenders
     * @return a task reporting whether registration succeeded
     */
    private Callable<Boolean> requestSeat(String attendeeId, CountDownLatch start) {
        return () -> {
            start.await();
            try {
                system.register("FAIR", attendeeId);
                return true;
            } catch (EventSystemException rejected) {
                assertEquals("Event is full", rejected.getMessage());
                return false;
            }
        };
    }
}
