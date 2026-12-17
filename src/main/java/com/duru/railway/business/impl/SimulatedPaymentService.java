package com.duru.railway.business.impl;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.duru.railway.business.PaymentService;
import com.duru.railway.dto.PaymentRequest;

// Gerçek para çekmez. Sunumda başarısız ödemeyi gösterebilmek için:
// kart numarası 0000 ile bitiyorsa ödeme reddedilir, diğer tüm kartlar kabul edilir.
@Service
public class SimulatedPaymentService implements PaymentService {

    @Override
    public boolean pay(PaymentRequest request, BigDecimal amount) {
        return !request.cardNumber().endsWith("0000");
    }
}
