package org.knnk.pos.ecommerce.web;
import jakarta.validation.Valid; import java.util.List; import java.util.UUID;
import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*;
import org.knnk.pos.ecommerce.dto.EcommerceDtos.*; import org.knnk.pos.ecommerce.service.EcommerceService;
@RestController @RequestMapping("/api/v1/ecommerce")
public class EcommerceController {
    private final EcommerceService service; public EcommerceController(EcommerceService service) { this.service = service; }
    @PostMapping("/channels") @ResponseStatus(HttpStatus.CREATED) public ChannelResponse createChannel(@Valid @RequestBody CreateChannelRequest req) { return service.createChannel(req); }
    @GetMapping("/channels") public List<ChannelResponse> listChannels() { return service.listChannels(); }
    @PostMapping("/orders") @ResponseStatus(HttpStatus.CREATED) public ChannelOrderResponse createOrder(@Valid @RequestBody CreateChannelOrderRequest req) { return service.createOrder(req); }
    @GetMapping("/channels/{channelId}/orders") public List<ChannelOrderResponse> listOrders(@PathVariable UUID channelId) { return service.listOrders(channelId); }
    @PostMapping("/channels/{channelId}/import-orders") @ResponseStatus(HttpStatus.CREATED) public ChannelOrderResponse importOrder(@PathVariable UUID channelId, @RequestBody java.util.Map<String, Object> payload) { return service.importOrder(channelId, payload); }
    @PostMapping("/sync-jobs") @ResponseStatus(HttpStatus.CREATED) public SyncJobResponse createJob(@Valid @RequestBody CreateSyncJobRequest req) { return service.createSyncJob(req); }
    @GetMapping("/channels/{channelId}/sync-jobs") public List<SyncJobResponse> listJobs(@PathVariable UUID channelId) { return service.listJobs(channelId); }
}
