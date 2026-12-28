package com.restaurantbooking.table;

public record TableResponse(Long id, int number, int capacity, boolean active) {

    static TableResponse from(DiningTable table) {
        return new TableResponse(table.getId(), table.getNumber(), table.getCapacity(), table.isActive());
    }
}
