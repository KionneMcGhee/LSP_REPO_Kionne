package org.howard.edu.lsp.finalexam.question1;

/** Produces the confirmation for a Bank Transfer tuition payment. */
final class BankTransferPayment implements PaymentStrategy {
    /** {@inheritDoc} */
    @Override
    public String processPayment(double amount) {
        return "Bank Transfer payment: $" + amount;
    }
}
