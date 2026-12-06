package payment;

public class CashOnDelivery extends Payment {

    public CashOnDelivery(double amount) {
        super(amount);
    }

    @Override
    public boolean process() {
        System.out.println("Cash on Delivery selected. Payment will be collected at the time of delivery.");
        return true;
    }

}
