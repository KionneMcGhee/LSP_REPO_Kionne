package org.howard.edu.lsp.finalexam.question2;

import java.util.concurrent.atomic.AtomicInteger;

/** Holds the shared count of successfully generated documents. */
public final class DocumentRegistry {
    private static final DocumentRegistry INSTANCE = new DocumentRegistry();
    private final AtomicInteger documentCount = new AtomicInteger();

    private DocumentRegistry() {
    }

    /**
     * Returns the application's registry.
     * @return the same registry on every call
     */
    public static DocumentRegistry getInstance() {
        return INSTANCE;
    }

    /** Records one successful generation. */
    public void recordDocument() {
        documentCount.incrementAndGet();
    }

    /**
     * Reads the number of successful generations across all generators.
     * @return the shared document count
     */
    public int getDocumentCount() {
        return documentCount.get();
    }
}
