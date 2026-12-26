package com.restaurantbooking.reservation;

import static org.assertj.core.api.Assertions.assertThat;

import com.restaurantbooking.table.DiningTable;
import java.util.List;
import org.junit.jupiter.api.Test;

class TableAssignmentTest {

    // Table number, capacity
    private final DiningTable tableFor2 = new DiningTable(1, 2);
    private final DiningTable tableFor6 = new DiningTable(4, 6);
    private final DiningTable tableFor8 = new DiningTable(5, 8);

    @Test
    void choosesTheSmallestTableThatFits() {
        List<DiningTable> freeTables = List.of(tableFor2, tableFor8, tableFor6);

        assertThat(TableAssignment.chooseTable(freeTables, 3)).contains(tableFor6);
    }

    @Test
    void choosesTableWithTheExactCapacity() {
        List<DiningTable> freeTables = List.of(tableFor2, tableFor8, tableFor6);

        assertThat(TableAssignment.chooseTable(freeTables, 6)).contains(tableFor6);
    }

    @Test
    void returnsEmptyWhenNoTableFits(){
        List<DiningTable> freeTables = List.of(tableFor2, tableFor8, tableFor6);
        assertThat(TableAssignment.chooseTable(freeTables, 9)).isEmpty();

    }

    @Test 
    void ignoresInactiveTables(){
    List<DiningTable> freeTables = List.of(tableFor2, tableFor8, tableFor6);
    tableFor6.deactivate();
    assertThat(TableAssignment.chooseTable(freeTables, 6)).contains(tableFor8);

    }

}