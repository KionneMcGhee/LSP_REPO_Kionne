package org.howard.edu.lsp.project;

/** Role supplied by the caller's trusted identity layer. */
public enum Role {
    /** University staff authorized to manage events. */
    STAFF,
    /** A participant without event management privileges. */
    ATTENDEE
}
