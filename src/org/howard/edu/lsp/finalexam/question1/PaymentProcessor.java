package org.howard.edu.lsp.finalexam.question1;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Selects a tuition payment method and delegates payments to it. */
public class PaymentProcessor {
    private final Map<String, PaymentStrategy> methods = new HashMap<>();
    private PaymentStrategy selected;

    /** Creates a processor with no payment method selected. */
    public PaymentProcessor() {
        methods.put("CREDIT", new CreditCardPayment());
        methods.put("PAYPAL", new PayPalPayment());
        methods.put("BANK", new BankTransferPayment());
    }

    /**
     * Selects the payment method for subsequent payments.
     * @param paymentType case-insensitive payment method name
     * @throws IllegalArgumentException if the name is unsupported
     */
    public void setPaymentType(String paymentType) {
        PaymentStrategy method = paymentType == null ? null
                : methods.get(paymentType.toUpperCase(Locale.ROOT));
        if (method == null) {
            throw new IllegalArgumentException("Unsupported payment type");
        }
        selected = method;
    }

    /**
     * Processes an amount using the currently selected method.
     * @param amount the amount supplied by the client
     * @return the selected method's confirmation message
     * @throws IllegalStateException if no method has been selected
     */
    public String processPayment(double amount) {
        if (selected == null) {
            throw new IllegalStateException("Select a payment type first");
        }
        return selected.processPayment(amount);
    }
}
