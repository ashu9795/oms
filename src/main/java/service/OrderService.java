package service;

import exception.OutOfStockException;
import exception.PaymentFailedException;
import model.Order;
import model.OrderStatus;
import model.Product;
import payment.Payment;
import payment.PaymentType;
import repository.OrderRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import exception.OutOfStockException;
import exception.PaymentFailedException;
import model.Order;
import model.OrderStatus;
import model.Product;
import payment.CardPayment;
import payment.CashOnDelivery;
import payment.Payment;
import payment.PaymentType;
import payment.UpiPayment;
import repository.MongoOrderRepository;
import repository.OrderRepository;
import service.EmailNotifier;
import service.Notifier;

public class OrderService {

    return switch(type)
    {
            case UPI -> new UpiPayment(amount, detail);
            case CREDIT_CARD -> new CardPayment(amount, detail);
            case CASH_ON_DELIVERY -> new CashOnDelivery(amount);
        };
}}
