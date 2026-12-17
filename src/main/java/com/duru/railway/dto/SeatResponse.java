package com.duru.railway.dto;

// status: AVAILABLE (boş), TAKEN (dolu veya başkası kilitlemiş), MINE (benim kilitlediğim)
public record SeatResponse(Long id, int seatNumber, String status) {
}
