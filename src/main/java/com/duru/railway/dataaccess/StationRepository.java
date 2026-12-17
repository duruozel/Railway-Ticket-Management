package com.duru.railway.dataaccess;

import org.springframework.data.jpa.repository.JpaRepository;

import com.duru.railway.model.Station;

public interface StationRepository extends JpaRepository<Station, Long> {

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);
}
