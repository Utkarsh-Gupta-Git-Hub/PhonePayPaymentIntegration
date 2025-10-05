package com.phonepay.payment.service;

import java.time.Duration;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.phonepay.payment.Dao.Orderjpa;
import com.phonepay.payment.model.PaymentOrder;
import com.phonepe.sdk.pg.common.models.request.RefundRequest;

import com.phonepe.sdk.pg.payments.v2.StandardCheckoutClient;
import com.phonepe.sdk.pg.payments.v2.models.request.StandardCheckoutPayRequest;
import com.phonepe.sdk.pg.payments.v2.models.response.StandardCheckoutPayResponse;

@Service

public class Paymentservice {
    @Autowired
    private Orderjpa jpa;
    @Value("${phonepe.redirect.url}")
    private String redirectUrl;
    private StandardCheckoutClient standardCheckoutClient;
    @Autowired
    public void setStandardCheckoutClient(StandardCheckoutClient standardCheckoutClient) {
        this.standardCheckoutClient = standardCheckoutClient;
    }
    public StandardCheckoutPayResponse startPayment() {
        Long amt = 10000l;
        // creating the mercent order id;
        String merchantOrderId = UUID.randomUUID().toString();
      StandardCheckoutPayRequest  request = StandardCheckoutPayRequest.builder().merchantOrderId(merchantOrderId)
                .expireAfter(Duration.ofSeconds(300).toSeconds())
                .amount(amt).redirectUrl(redirectUrl+merchantOrderId).build();
        // save ordee into db with pending request
        PaymentOrder order = PaymentOrder.builder().amount(amt).merchantOrderId(merchantOrderId).status("PENDING").build();
        jpa.save(order);
        return standardCheckoutClient.pay(request);
    }
    // method to up order status 
    public String doupdate(String merchantOrderId) {
        var status = standardCheckoutClient.getOrderStatus(merchantOrderId).getState();
        jpa.findByMerchantOrderId(merchantOrderId).ifPresent(order -> {
            order.setStatus(status);
            jpa.save(order);
        });
        return status;
    }
public String refundProcessed(String merchantOrderId) {
    PaymentOrder order = jpa.findByMerchantOrderId(merchantOrderId).orElseThrow(() -> new RuntimeException("Order Not found"));
    var status = standardCheckoutClient.getOrderStatus(merchantOrderId).getState();
    order.setStatus(status);
    if (("COMPLETED".equals(status)) || "PARTIALLY_REFUNDED".equals(status)) {
        String refundId = UUID.randomUUID().toString();
        RefundRequest rd = RefundRequest.builder().amount(order.getAmount()).merchantRefundId(refundId)
                .originalMerchantOrderId(merchantOrderId).build();
        standardCheckoutClient.refund(rd);
        var refundStstus = standardCheckoutClient.getRefundStatus(refundId).getState();
        order.setRefundId(refundId);
        jpa.save(order);
        if ("COMPLETED".equals(refundStstus))
            return "Refund success for order:" + merchantOrderId;
        else
            return "Refund initiated but status:" + merchantOrderId;
}
    return"Payment is not successful cannot refund";
}

}

    
    
