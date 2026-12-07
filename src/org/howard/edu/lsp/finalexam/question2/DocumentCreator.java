package org.howard.edu.lsp.finalexam.question2;

/** Defines the factory method that concrete creators implement for each format. */
abstract class DocumentCreator {
    /**
     * Constructs a document in this creator's format.
     * @return a fresh document
     */
    abstract Document createDocument();
}
