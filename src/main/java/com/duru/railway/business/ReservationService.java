package com.duru.railway.business;

import java.util.List;

import com.duru.railway.dto.PaymentRequest;
import com.duru.railway.dto.ReservationRequest;
import com.duru.railway.dto.ReservationResponse;
import com.duru.railway.dto.TicketLookupResponse;

public interface ReservationService {

    ReservationResponse create(ReservationRequest request, String userEmail);

    ReservationResponse getMyReservation(Long id, String userEmail);

    ReservationResponse pay(Long id, PaymentRequest request, String userEmail);

    List<ReservationResponse> getMyTickets(String userEmail);

    ReservationResponse cancelMyTicket(Long id, String userEmail);

    List<ReservationResponse> getAllTickets();

    ReservationResponse cancelByAdmin(Long id);

    TicketLookupResponse lookupByPnr(String pnr, String lastName);
}
