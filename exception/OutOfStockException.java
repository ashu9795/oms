package exception;

public class OutOfStockException extends Exception {
    private final String sku;
    private final int available;

    public OutOfStockException(String sku, int available) {
        super("Product with SKU " + sku + " is out of stock. Available quantity: " + available);
        this.sku = sku;
        this.available = available;
    }

    public String getSku() {
        return sku;
    }

    public int getAvailable() {
        return available;
    }

}