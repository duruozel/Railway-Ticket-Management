package com.duru.railway.business.impl;

import java.security.SecureRandom;

import org.springframework.stereotype.Component;

import com.duru.railway.business.PnrGenerator;

// 6 karakterlik PNR üretir, ör. "K7M2QX". Karışabilecek karakterler (0, O, 1, I) kullanılmaz.
@Component
public class RandomPnrGenerator implements PnrGenerator {

    private static final String CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LENGTH = 6;

    private final SecureRandom random = new SecureRandom();

    @Override
    public String generate() {
        StringBuilder pnr = new StringBuilder();
        for (int i = 0; i < LENGTH; i++) {
            int index = random.nextInt(CHARACTERS.length());
            pnr.append(CHARACTERS.charAt(index));
        }
        return pnr.toString();
    }
}
