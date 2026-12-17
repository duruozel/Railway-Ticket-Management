package com.duru.railway.business;

import java.util.List;

import com.duru.railway.dto.SeatLockResponse;
import com.duru.railway.dto.SeatResponse;

public interface SeatService {

    List<SeatResponse> getSeats(Long tripId, String userEmail);

    SeatLockResponse lockSeat(Long seatId, String userEmail);

    int releaseExpiredLocks();
}
