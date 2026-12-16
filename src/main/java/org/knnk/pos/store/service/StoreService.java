package org.knnk.pos.store.service;

import java.util.List;
import java.util.UUID;
import org.knnk.pos.common.context.StoreAccessGuard;
import org.knnk.pos.common.web.NotFoundException;
import org.knnk.pos.store.domain.Employee;
import org.knnk.pos.store.domain.Register;
import org.knnk.pos.store.domain.Store;
import org.knnk.pos.store.dto.EmployeeDtos.CreateEmployeeRequest;
import org.knnk.pos.store.dto.EmployeeDtos.EmployeeResponse;
import org.knnk.pos.store.dto.RegisterDtos.CreateRegisterRequest;
import org.knnk.pos.store.dto.RegisterDtos.RegisterResponse;
import org.knnk.pos.store.dto.StoreDtos.CreateStoreRequest;
import org.knnk.pos.store.dto.StoreDtos.StoreResponse;
import org.knnk.pos.store.repo.EmployeeRepository;
import org.knnk.pos.store.repo.RegisterRepository;
import org.knnk.pos.store.repo.StoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StoreService {

    private final StoreRepository storeRepository;
    private final RegisterRepository registerRepository;
    private final EmployeeRepository employeeRepository;
    private final StoreAccessGuard storeGuard;

    public StoreService(StoreRepository storeRepository, RegisterRepository registerRepository,
            EmployeeRepository employeeRepository, StoreAccessGuard storeGuard) {
        this.storeRepository = storeRepository;
        this.registerRepository = registerRepository;
        this.employeeRepository = employeeRepository;
        this.storeGuard = storeGuard;
    }

    public StoreResponse createStore(CreateStoreRequest req) {
        Store s = new Store();
        s.setCode(req.code());
        s.setName(req.name());
        s.setAddress(req.address());
        s.setTimezone(req.timezone());
        s = storeRepository.save(s);
        return toResponse(s);
    }

    @Transactional(readOnly = true)
    public List<StoreResponse> listStores() {
        return storeRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public StoreResponse getStore(UUID id) {
        storeGuard.check(id);
        return toResponse(
                storeRepository.findById(id).orElseThrow(() -> new NotFoundException("Store not found: " + id)));
    }

    public RegisterResponse createRegister(CreateRegisterRequest req) {
        storeGuard.check(req.storeId());
        storeRepository.findById(req.storeId())
                .orElseThrow(() -> new NotFoundException("Store not found: " + req.storeId()));
        Register r = new Register();
        r.setStoreId(req.storeId());
        r.setCode(req.code());
        r.setName(req.name());
        return toRegisterResponse(registerRepository.save(r));
    }

    @Transactional(readOnly = true)
    public List<RegisterResponse> listRegisters(UUID storeId) {
        storeGuard.check(storeId);
        return registerRepository.findByStoreId(storeId).stream().map(this::toRegisterResponse).toList();
    }

    public EmployeeResponse createEmployee(CreateEmployeeRequest req) {
        storeGuard.check(req.storeId());
        storeRepository.findById(req.storeId())
                .orElseThrow(() -> new NotFoundException("Store not found: " + req.storeId()));
        Employee e = new Employee();
        e.setStoreId(req.storeId());
        e.setFirstName(req.firstName());
        e.setLastName(req.lastName());
        e.setEmail(req.email());
        e.setRole(req.role());
        return toEmployeeResponse(employeeRepository.save(e));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> listEmployees(UUID storeId) {
        storeGuard.check(storeId);
        return employeeRepository.findByStoreId(storeId).stream().map(this::toEmployeeResponse).toList();
    }

    private StoreResponse toResponse(Store s) {
        return new StoreResponse(s.getId(), s.getCode(), s.getName(), s.getAddress(), s.getTimezone(), s.isActive());
    }

    private RegisterResponse toRegisterResponse(Register r) {
        return new RegisterResponse(r.getId(), r.getStoreId(), r.getCode(), r.getName(), r.isActive());
    }

    private EmployeeResponse toEmployeeResponse(Employee e) {
        return new EmployeeResponse(e.getId(), e.getStoreId(), e.getFirstName(), e.getLastName(), e.getEmail(),
                e.getRole(), e.isActive());
    }
}
