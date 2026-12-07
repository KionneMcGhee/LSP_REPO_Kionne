package org.howard.edu.lsp.finalexam.question2;

/** Creates PDF documents for the shared generation workflow. */
final class PdfDocumentCreator extends DocumentCreator {
    /** {@inheritDoc} */
    @Override
    Document createDocument() {
        return new PdfDocument();
    }
}
