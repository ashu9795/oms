package payment;

public class UpiPayment extends Payment {
    private String uipId;

    public UpiPayment(double amount, String uipId) {
        super(amount);
        this.uipId = uipId;
    }

    @Override

    public boolean process() {
        System.out.println("Processing UPI payment for ID: " + uipId);
        return true;
    }

}
