package model;

import exception.OutOfStockException;

public class Product {

    private final String sku;
    private String name;
    private double price;
    private int stock;

    public Product(String sku, String name, double price, int stock) {
        this.sku = sku;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public synchronized void reduceStock(int quantity) throws OutOfStockException {
        if (quantity > stock)
            throw new OutOfStockException(sku, stock);
        try {
            Thread.sleep(1);
        } catch (InterruptedException ignored) {
        }
        stock -= quantity;
    }

    @Override
    public String toString() {
        return name + " (" + sku + ") Rs." + price + " | stock: " + stock;
    }

}