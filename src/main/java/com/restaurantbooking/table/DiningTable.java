package com.restaurantbooking.table;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class DiningTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "table_number", nullable = false, unique = true)
    private int number;

    @Column(nullable = false)
    private int capacity;

    @Column(nullable = false)
    private boolean active;

    /** Required by JPA. */
    protected DiningTable() {
    }

    public DiningTable(int number, int capacity) {
        this.number = number;
        this.capacity = capacity;
        this.active = true;
    }

    public Long getId() {
        return id;
    }

    public int getNumber() {
        return number;
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }

    public void update(int number, int capacity, boolean active) {
        this.number = number;
        this.capacity = capacity;
        this.active = active;
    }
}
