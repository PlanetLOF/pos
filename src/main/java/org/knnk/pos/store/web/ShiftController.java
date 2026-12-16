package org.knnk.pos.store.web;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.knnk.pos.store.dto.ShiftDtos.CloseShiftRequest;
import org.knnk.pos.store.dto.ShiftDtos.OpenShiftRequest;
import org.knnk.pos.store.dto.ShiftDtos.ShiftResponse;
import org.knnk.pos.store.service.ShiftService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class ShiftController {

    private final ShiftService service;

    public ShiftController(ShiftService service) {
        this.service = service;
    }

    @PostMapping("/shifts")
    @ResponseStatus(HttpStatus.CREATED)
    public ShiftResponse openShift(@Valid @RequestBody OpenShiftRequest req) {
        return service.openShift(req);
    }

    @PostMapping("/shifts/{shiftId}/close")
    public ShiftResponse closeShift(@PathVariable UUID shiftId, @Valid @RequestBody CloseShiftRequest req) {
        return service.closeShift(shiftId, req);
    }

    @GetMapping("/shifts/{shiftId}")
    public ShiftResponse getShift(@PathVariable UUID shiftId) {
        return service.getShift(shiftId);
    }

    @GetMapping("/stores/{storeId}/shifts")
    public List<ShiftResponse> listShifts(@PathVariable UUID storeId) {
        return service.listShifts(storeId);
    }
}
