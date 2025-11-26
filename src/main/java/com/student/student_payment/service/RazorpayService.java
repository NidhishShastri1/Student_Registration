package com.student.student_payment.service;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;

@Service
public class RazorpayService {
    private final RazorpayClient client;

    public RazorpayService(@Value("${razorpay.key_id}") String keyId,
                           @Value("${razorpay.key_secret}") String keySecret) throws Exception {
        this.client = new RazorpayClient(keyId, keySecret);
    }

    public Order createOrder(double amount, String currency, String receipt) throws Exception {
        JSONObject options = new JSONObject();
        options.put("amount", (int) Math.round(amount * 100));
        options.put("currency", currency);
        options.put("receipt", receipt);
        options.put("payment_capture", 1);
        return client.orders.create(options);
    }
}
