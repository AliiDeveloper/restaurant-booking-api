package com.restaurantbooking.table;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Manages the tables. Existing reservations do not change when their table does. */
@Service
public class TableService {

    private final DiningTableRepository repository;

    public TableService(DiningTableRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<DiningTable> findAll() {
        return repository.findAll(Sort.by("number"));
    }

    @Transactional
    public DiningTable create(CreateTableRequest request) {
        return repository.save(new DiningTable(request.number(), request.capacity()));
    }

    @Transactional
    public DiningTable update(Long id, UpdateTableRequest request) {
        DiningTable table = repository.findById(id).orElseThrow(() -> new TableNotFoundException(id));
        table.update(request.number(), request.capacity(), request.active());
        return repository.saveAndFlush(table);
    }
}
