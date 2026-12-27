package payment;

import exception.PaymentFailedException;

public class CardPayment extends Payment {

    private String cardNumber;

    public CardPayment(double amount, String cardNumber) {
        super(amount);
        this.cardNumber = cardNumber;
    }

    @Override
    public boolean process() throws PaymentFailedException {
        if (cardNumber.length() < 8) {
            throw new PaymentFailedException("Invalid card number");
        }
        System.out.println("Charging card ending " + cardNumber.substring(cardNumber.length() - 4));
        return true;
    }
}
