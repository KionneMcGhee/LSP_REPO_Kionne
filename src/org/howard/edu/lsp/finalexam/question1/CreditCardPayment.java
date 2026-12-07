package org.howard.edu.lsp.finalexam.question1;

/** Produces the confirmation for a Credit Card tuition payment. */
final class CreditCardPayment implements PaymentStrategy {
    /** {@inheritDoc} */
    @Override
    public String processPayment(double amount) {
        return "Credit Card payment: $" + amount;
    }
}
