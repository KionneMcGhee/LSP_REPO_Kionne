package org.howard.edu.lsp.finalexam.question2;

/** Creates Word documents for the shared generation workflow. */
final class WordDocumentCreator extends DocumentCreator {
    /** {@inheritDoc} */
    @Override
    Document createDocument() {
        return new WordDocument();
    }
}
