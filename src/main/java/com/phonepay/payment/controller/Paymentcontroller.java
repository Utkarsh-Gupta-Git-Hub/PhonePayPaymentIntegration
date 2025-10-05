package com.phonepay.payment.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;
import com.phonepay.payment.service.Paymentservice;
import com.phonepe.sdk.pg.payments.v2.models.response.StandardCheckoutPayResponse;

@RestController
public class Paymentcontroller {
    @Autowired
    private Paymentservice paymentService;    
    @GetMapping("/home")
    public RedirectView home() {
        RedirectView rd = new RedirectView();
        rd.setUrl("/htm.html");     
        return rd ;
    }
    @GetMapping("/pay")
    public RedirectView pay() {
        StandardCheckoutPayResponse response = paymentService.startPayment();
        RedirectView rd = new RedirectView();
        rd.setUrl(response.getRedirectUrl());
         return rd ;
    }
   @GetMapping("/callback")
   public RedirectView callback(@RequestParam String merchantOrderId) {
       var status = paymentService.doupdate(merchantOrderId);
        RedirectView rd = new RedirectView();
        rd.setUrl("/htm.html");
        return rd;
   }
    @GetMapping("/refund")
    public String refund(@RequestParam String merchantOrderId) {
        return paymentService.refundProcessed(merchantOrderId);}
}
