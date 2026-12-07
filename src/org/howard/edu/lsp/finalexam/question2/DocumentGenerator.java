package org.howard.edu.lsp.finalexam.question2;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Generates documents by format name and records successful generations. */
public class DocumentGenerator {
    private final Map<String, DocumentCreator> creators = new HashMap<>();
    private final DocumentRegistry registry = DocumentRegistry.getInstance();

    /** Associates each supported format name with its document creator. */
    public DocumentGenerator() {
        creators.put("PDF", new PdfDocumentCreator());
        creators.put("WORD", new WordDocumentCreator());
        creators.put("TEXT", new TextDocumentCreator());
    }

    /**
     * Generates a document and records it after generation succeeds.
     * @param type case-insensitive format name
     * @return the format-specific generation message
     * @throws IllegalArgumentException if the format is unsupported
     */
    public String generate(String type) {
        DocumentCreator creator = type == null ? null
                : creators.get(type.toUpperCase(Locale.ROOT));
        if (creator == null) {
            throw new IllegalArgumentException("Unsupported document type");
        }
        Document document = creator.createDocument();
        String result = document.generate();
        registry.recordDocument();
        return result;
    }

    /**
     * Reads the count seen by every generator.
     * @return the application-wide number of successful generations
     */
    public int getDocumentCount() {
        return registry.getDocumentCount();
    }
}
