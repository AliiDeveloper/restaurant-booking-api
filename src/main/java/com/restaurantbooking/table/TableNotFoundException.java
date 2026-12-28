package com.restaurantbooking.table;

public class TableNotFoundException extends RuntimeException {

    public TableNotFoundException(Long id) {
        super("Table " + id + " does not exist");
    }
}
