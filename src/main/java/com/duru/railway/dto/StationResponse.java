package com.duru.railway.dto;

import com.duru.railway.model.Station;

public record StationResponse(Long id, String name, String city) {

    public static StationResponse from(Station station) {
        return new StationResponse(station.getId(), station.getName(), station.getCity());
    }
}
