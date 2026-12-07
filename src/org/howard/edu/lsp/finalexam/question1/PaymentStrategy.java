package org.howard.edu.lsp.finalexam.question1;

/** Processes a tuition payment using one payment method. */
interface PaymentStrategy {
    /**
     * Formats this method's payment confirmation.
     * @param amount payment amount, including zero or a negative value
     * @return the confirmation message
     */
    String processPayment(double amount);
}
