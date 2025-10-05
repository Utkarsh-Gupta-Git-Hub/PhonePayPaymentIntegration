package com.phonepay.payment.Dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.phonepay.payment.model.PaymentOrder;

import java.util.Optional;


public interface Orderjpa extends JpaRepository<PaymentOrder,Long>{

    public Optional<PaymentOrder> findByMerchantOrderId(String merchantOrderId);
}
