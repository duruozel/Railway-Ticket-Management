package com.duru.railway.dto;

import com.duru.railway.model.Train;

public record TrainResponse(Long id, String name, String number, int seatCount) {

    public static TrainResponse from(Train train) {
        return new TrainResponse(train.getId(), train.getName(), train.getNumber(), train.getSeatCount());
    }
}
