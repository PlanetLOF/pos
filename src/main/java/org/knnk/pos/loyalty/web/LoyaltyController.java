package org.knnk.pos.loyalty.web;
import jakarta.validation.Valid; import java.util.List; import java.util.UUID;
import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*;
import org.knnk.pos.loyalty.dto.LoyaltyDtos.*; import org.knnk.pos.loyalty.service.LoyaltyService;
@RestController @RequestMapping("/api/v1/loyalty")
public class LoyaltyController {
    private final LoyaltyService service; public LoyaltyController(LoyaltyService service) { this.service = service; }
    @PostMapping("/customers") @ResponseStatus(HttpStatus.CREATED) public CustomerResponse createCustomer(@Valid @RequestBody CreateCustomerRequest req) { return service.createCustomer(req); }
    @GetMapping("/customers") public org.knnk.pos.common.web.PageResponse<CustomerResponse> listCustomers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) { return service.listCustomers(org.knnk.pos.common.web.PageRequests.newestFirst(page, size)); }
    @GetMapping("/customers/{customerId}/account") public LoyaltyAccountResponse account(@PathVariable UUID customerId) { return service.getAccount(customerId); }
    @PostMapping("/points") @ResponseStatus(HttpStatus.CREATED) public PointsTransactionResponse points(@Valid @RequestBody PointsRequest req) { return service.applyPoints(req); }
    @GetMapping("/customers/{customerId}/history") public List<PointsTransactionResponse> history(@PathVariable UUID customerId) { return service.history(customerId); }
}
