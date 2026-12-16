package org.knnk.pos.store.web;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.knnk.pos.store.dto.EmployeeDtos.CreateEmployeeRequest;
import org.knnk.pos.store.dto.EmployeeDtos.EmployeeResponse;
import org.knnk.pos.store.dto.RegisterDtos.CreateRegisterRequest;
import org.knnk.pos.store.dto.RegisterDtos.RegisterResponse;
import org.knnk.pos.store.dto.StoreDtos.CreateStoreRequest;
import org.knnk.pos.store.dto.StoreDtos.StoreResponse;
import org.knnk.pos.store.service.StoreService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class StoreController {

    private final StoreService service;

    public StoreController(StoreService service) {
        this.service = service;
    }

    @PostMapping("/stores")
    @ResponseStatus(HttpStatus.CREATED)
    public StoreResponse createStore(@Valid @RequestBody CreateStoreRequest req) {
        return service.createStore(req);
    }

    @GetMapping("/stores")
    public List<StoreResponse> listStores() {
        return service.listStores();
    }

    @GetMapping("/stores/{id}")
    public StoreResponse getStore(@PathVariable UUID id) {
        return service.getStore(id);
    }

    @PostMapping("/registers")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse createRegister(@Valid @RequestBody CreateRegisterRequest req) {
        return service.createRegister(req);
    }

    @GetMapping("/stores/{storeId}/registers")
    public List<RegisterResponse> listRegisters(@PathVariable UUID storeId) {
        return service.listRegisters(storeId);
    }

    @PostMapping("/employees")
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse createEmployee(@Valid @RequestBody CreateEmployeeRequest req) {
        return service.createEmployee(req);
    }

    @GetMapping("/stores/{storeId}/employees")
    public List<EmployeeResponse> listEmployees(@PathVariable UUID storeId) {
        return service.listEmployees(storeId);
    }
}
