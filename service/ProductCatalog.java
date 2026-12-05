package service;

import model.Product;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import exception.ProductNotFoundException;

public class ProductCatalog {

    public final Map<String, Product> products = new HashMap<>();

    public void add(Product p) {
        products.put(p.getSku(), p);
    }

    public Product get(String sku) {
        Product p = products.get(sku);

        if (p == null) {
            throw new ProductNotFoundException(sku);
        }

        return p;
    }

    public Collection<Product> all() {
        return products.values();
    }

}
