package com.duru.railway.business.exception;

public class EmailAlreadyExistsException extends AlreadyExistsException {

    public EmailAlreadyExistsException(String email) {
        super("Bu e-posta zaten kayıtlı: " + email);
    }
}
