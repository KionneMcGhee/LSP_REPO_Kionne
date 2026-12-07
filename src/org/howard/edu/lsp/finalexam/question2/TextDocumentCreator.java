package org.howard.edu.lsp.finalexam.question2;

/** Creates Text documents for the shared generation workflow. */
final class TextDocumentCreator extends DocumentCreator {
    /** {@inheritDoc} */
    @Override
    Document createDocument() {
        return new TextDocument();
    }
}
