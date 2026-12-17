package com.duru.railway.dataaccess;

// Toplu sorgu sonucu: hangi seferde kaç boş koltuk var
public record AvailableSeatCount(Long tripId, Long count) {
}
