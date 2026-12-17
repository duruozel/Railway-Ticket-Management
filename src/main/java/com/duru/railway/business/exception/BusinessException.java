package com.duru.railway.business.exception;

// İş kuralı ihlalleri için: "koltuk dolu", "sefer kalkmış" gibi
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
