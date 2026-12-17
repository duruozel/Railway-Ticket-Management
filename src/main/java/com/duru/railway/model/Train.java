package com.duru.railway.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "trains")
public class Train {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String number;

    @Column(nullable = false)
    private int seatCount;

    protected Train() {
    }

    public Train(String name, String number, int seatCount) {
        this.name = name;
        this.number = number;
        this.seatCount = seatCount;
    }

    public void update(String name, String number, int seatCount) {
        this.name = name;
        this.number = number;
        this.seatCount = seatCount;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getNumber() {
        return number;
    }

    public int getSeatCount() {
        return seatCount;
    }
}
