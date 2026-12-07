# Question 1 — Tuition payments

## Part C.A — Pattern identification

The implementation uses the Strategy pattern. `PaymentProcessor` holds its current strategy in the `selected` field. The field's type, `PaymentStrategy`, defines one operation, `processPayment(double amount)`. Three classes implement it: `CreditCardPayment`, `PayPalPayment`, and `BankTransferPayment`. Each owns the confirmation message for its payment method.

## Part C.B — Design justification

A student can pay by credit card and then switch to PayPal while the client keeps the same processor. Calling `setPaymentType("PAYPAL")` looks up the PayPal strategy and changes the object referenced by `selected`. The next call to `processPayment` delegates to that object. Its only guard checks whether the client has selected a method yet.

In the original design, introducing a method meant editing the conditional chain that processed every payment. Here, the processor resolves a name only when the client selects a method. Each strategy controls its own formatting, so a change to the bank transfer message is confined to `BankTransferPayment`. The strategies append the supplied `double` just as the original code did. For example, a PayPal payment of `-10.0` still produces `PayPal payment: $-10.0`.

## Part D — Apple Pay and Google Pay

Add `ApplePayPayment` and `GooglePayPayment`, each implementing `PaymentStrategy.processPayment(double)` and returning the confirmation for its method. Register the two objects in the `PaymentProcessor()` constructor under agreed client-facing names, for example `APPLE_PAY` and `GOOGLE_PAY`. That constructor is the only existing implementation code that needs editing. Both names then work through the existing case-insensitive lookup in `setPaymentType` and the existing delegation in `processPayment`. Extend `PaymentProcessorTest` to check each confirmation and a switch between the two on one processor.
