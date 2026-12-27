package api.request;

import payment.PaymentType;

public record CreateOrderRequest(String customer,
        String sku,
        int quantity,
        PaymentType paymentType,
        String paymentDetail) {

    public String validate() {

        if (customer == null || customer.isBlank())
            return "customer is required";
        if (sku == null || sku.isBlank())
            return "sku is required";
        if (quantity <= 0)
            return "quantity must be greater than 0";
        if (paymentType == null)
            return "paymentType is required";
        return null;
    }
}