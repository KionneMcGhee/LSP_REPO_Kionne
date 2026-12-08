package org.howard.edu.lsp.project;

/**
 * An individual eligible to participate in events.
 * @param id unique attendee identifier
 * @param firstName given name
 * @param lastName family name
 * @param email contact email
 */
public record Attendee(String id, String firstName, String lastName, String email) {
    /** Normalizes the required fields and checks the shape of the email address. */
    public Attendee {
        id = Fields.text(id, "Attendee ID");
        firstName = Fields.text(firstName, "First name");
        lastName = Fields.text(lastName, "Last name");
        email = Fields.text(email, "Email");
        if (!email.matches("[^\\s@]+@[^\\s@]+")) {
            throw new EventSystemException("Email must contain a local part and a domain");
        }
    }
}
