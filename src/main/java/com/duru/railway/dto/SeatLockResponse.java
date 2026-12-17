package com.duru.railway.dto;

import java.time.LocalDateTime;

public record SeatLockResponse(Long seatId, int seatNumber, LocalDateTime lockExpiresAt) {
}
