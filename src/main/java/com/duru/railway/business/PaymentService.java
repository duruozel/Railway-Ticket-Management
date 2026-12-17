package com.duru.railway.business;

import java.math.BigDecimal;

import com.duru.railway.dto.PaymentRequest;

// Ödeme almanın "ne"si. "Nasıl"ı (simülasyon, gerçek banka...) uygulayan sınıfa kalır.
public interface PaymentService {

    boolean pay(PaymentRequest request, BigDecimal amount);
}
