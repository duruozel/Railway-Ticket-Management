package com.duru.railway.dataaccess;

import org.springframework.data.jpa.repository.JpaRepository;

import com.duru.railway.model.Train;

public interface TrainRepository extends JpaRepository<Train, Long> {

    boolean existsByNumber(String number);

    boolean existsByNumberAndIdNot(String number, Long id);
}
