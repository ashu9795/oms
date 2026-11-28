package payment;

import exception.PaymentFailedException;

public abstract class Payment {

    private final double amount;

    public Payment(double amount) {
        this.amount = amount;
    }

    public abstract boolean process() throws PaymentFailedException;

    public void printReceipt() {
        System.out.println("Paid Rs." + amount + " via " + getClass().getSimpleName());
    }

}
