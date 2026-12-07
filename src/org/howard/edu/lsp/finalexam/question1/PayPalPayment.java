package org.howard.edu.lsp.finalexam.question1;

/** Produces the confirmation for a PayPal tuition payment. */
final class PayPalPayment implements PaymentStrategy {
    /** {@inheritDoc} */
    @Override
    public String processPayment(double amount) {
        return "PayPal payment: $" + amount;
    }
}
