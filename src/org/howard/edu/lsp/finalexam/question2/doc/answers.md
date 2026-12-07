# Question 2 — Document generation

## Part C — Patterns and justification

**Factory Method.** The abstract class `DocumentCreator` declares `createDocument()`. Each concrete creator overrides that method to construct its corresponding product. For example, `PdfDocumentCreator` returns a new `PdfDocument`. All three products implement `Document`, so after the format lookup, `DocumentGenerator.generate(String)` uses the same two calls for every format: `creator.createDocument()` and `document.generate()`. This puts the choice of concrete product in the creator and the generation message in the product. Changing the PDF message only requires editing `PdfDocument`.

**Singleton.** In the supplied code, constructing a second generator also constructed a second counter. That produced counts of two and one after three successful generations. In the refactoring, `DocumentRegistry` has a private constructor and creates its sole instance in a private static final field. Each generator obtains that instance through `getInstance()`. Reading the count through either generator reaches the same counter.

**How they work together.** A creator supplies a document. The generator asks the document to generate its message and then calls `registry.recordDocument()` once. A failed lookup throws before that call, as would an exception during creation or generation. Keeping the count in this common workflow means that format-specific classes do not have to remember to update it. The count test takes a starting reading, generates three documents through two generators, and compares the change, so earlier tests can use the same registry.

## Part D — HTML and CSV

Add `HtmlDocument` and `CsvDocument`, both implementing `Document.generate()` with their respective generation messages. Add `HtmlDocumentCreator` and `CsvDocumentCreator` as subclasses of `DocumentCreator`. Each overrides `createDocument()` to return an instance of its product.

In the `DocumentGenerator()` constructor, register the keys `HTML` and `CSV` with their creators. These entries give the existing `generate(String)` method access to both formats. Existing products and creators require no edits. Every generator already obtains the singleton registry and records successful generation in one place, so `DocumentRegistry` also requires no edits. Extend `DocumentGeneratorTest` to verify the two messages and a shared count increase of two when different generators produce one of each.
