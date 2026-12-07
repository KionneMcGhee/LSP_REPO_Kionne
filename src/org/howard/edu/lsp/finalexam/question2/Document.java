package org.howard.edu.lsp.finalexam.question2;

/** A document format that can describe its generation. */
interface Document {
    /**
     * Generates the format-specific message.
     * @return the generation message
     */
    String generate();
}
