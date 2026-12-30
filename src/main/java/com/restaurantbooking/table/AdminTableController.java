package com.restaurantbooking.table;

import com.restaurantbooking.SecurityConfiguration;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = SecurityConfiguration.STAFF_LOGIN)
@RequestMapping("/api/admin/tables")
public class AdminTableController {

    private final TableService service;

    public AdminTableController(TableService service) {
        this.service = service;
    }

    @GetMapping
    public List<TableResponse> findAll() {
        return service.findAll().stream().map(TableResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TableResponse create(@Valid @RequestBody CreateTableRequest request) {
        return TableResponse.from(service.create(request));
    }

    @PutMapping("/{id}")
    public TableResponse update(@PathVariable Long id, @Valid @RequestBody UpdateTableRequest request) {
        return TableResponse.from(service.update(id, request));
    }
}
