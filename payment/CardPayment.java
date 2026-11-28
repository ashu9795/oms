package payment;

public class CardPayment extends Payment {

    private String cardNumber;

    public CardPayment(double amount, String cardNumber) {
        super(amount);
        this.cardNumber = cardNumber;
    }

    @Override
    public boolean process() {
        System.out.println("Charging card ending " + cardNumber.substring(cardNumber.length() - 4));
        return true;
    }
}
