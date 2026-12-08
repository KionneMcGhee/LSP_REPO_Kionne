package org.howard.edu.lsp.project;

/** Shared validation for required event system fields. */
final class Fields {
    /** Prevents construction of this validation utility. */
    private Fields() { }

    /**
     * Reads a required text field and strips surrounding whitespace.
     * @param value supplied text
     * @param label field name for the error message
     * @return the normalized value
     */
    static String text(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new EventSystemException(label + " is required");
        }
        return value.strip();
    }

    /**
     * Reads a required object.
     * @param <T> field type
     * @param value supplied value
     * @param label field name for the error message
     * @return the supplied object
     */
    static <T> T required(T value, String label) {
        if (value == null) {
            throw new EventSystemException(label + " is required");
        }
        return value;
    }
}
