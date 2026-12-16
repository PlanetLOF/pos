package org.knnk.pos.ecommerce.service;
import java.time.Instant; import java.util.List; import java.util.UUID;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import org.knnk.pos.common.context.StoreAccessGuard;
import org.knnk.pos.common.web.BusinessRuleException;
import org.knnk.pos.ecommerce.adapter.EcommerceChannelAdapter;
import org.knnk.pos.common.web.NotFoundException; import org.knnk.pos.ecommerce.domain.*; import org.knnk.pos.ecommerce.dto.EcommerceDtos.*; import org.knnk.pos.ecommerce.repo.*;
@Service @Transactional
public class EcommerceService {
    private final SalesChannelRepository channelRepo; private final ChannelOrderRepository orderRepo; private final SyncJobRepository jobRepo;
    private final StoreAccessGuard storeGuard;
    private final java.util.List<EcommerceChannelAdapter> adapters;
    public EcommerceService(SalesChannelRepository channelRepo, ChannelOrderRepository orderRepo, SyncJobRepository jobRepo, StoreAccessGuard storeGuard, java.util.List<EcommerceChannelAdapter> adapters) { this.channelRepo = channelRepo; this.orderRepo = orderRepo; this.jobRepo = jobRepo; this.storeGuard = storeGuard; this.adapters = adapters; }
    public ChannelResponse createChannel(CreateChannelRequest req) {
        SalesChannel c = new SalesChannel(); c.setName(req.name()); c.setType(req.type()); c = channelRepo.save(c);
        return new ChannelResponse(c.getId(), c.getName(), c.getType(), c.isActive());
    }
    @Transactional(readOnly=true) public List<ChannelResponse> listChannels() { return channelRepo.findAll().stream().map(c -> new ChannelResponse(c.getId(), c.getName(), c.getType(), c.isActive())).toList(); }
    public ChannelOrderResponse createOrder(CreateChannelOrderRequest req) {
        if (req.storeId() != null) storeGuard.check(req.storeId());
        channelRepo.findById(req.channelId()).orElseThrow(() -> new NotFoundException("Channel not found: " + req.channelId()));
        ChannelOrder o = new ChannelOrder(); o.setChannelId(req.channelId()); o.setStoreId(req.storeId()); o.setExternalOrderId(req.externalOrderId()); o.setTotalAmount(req.totalAmount()); o.setCurrency(req.currency()); o.setStatus("RECEIVED");
        o = orderRepo.save(o); return toO(o);
    }
    @Transactional(readOnly=true) public List<ChannelOrderResponse> listOrders(UUID channelId) { return orderRepo.findByChannelId(channelId).stream().map(this::toO).toList(); }
    public SyncJobResponse createSyncJob(CreateSyncJobRequest req) {
        channelRepo.findById(req.channelId()).orElseThrow(() -> new NotFoundException("Channel not found: " + req.channelId()));
        SyncJob j = new SyncJob(); j.setChannelId(req.channelId()); j.setType(req.type()); j.setStatus("PENDING"); j.setStartedAt(Instant.now());
        j = jobRepo.save(j); return toJ(j);
    }
    public ChannelOrderResponse importOrder(UUID channelId, java.util.Map<String, Object> payload) {
        SalesChannel channel = channelRepo.findById(channelId).orElseThrow(() -> new NotFoundException("Channel not found: " + channelId));
        EcommerceChannelAdapter adapter = adapters.stream().filter(a -> a.supports(channel.getType())).findFirst()
                .orElseThrow(() -> new BusinessRuleException("No adapter registered for channel type " + channel.getType()));
        EcommerceChannelAdapter.NormalizedOrder normalized = adapter.parse(payload);
        ChannelOrder order = new ChannelOrder();
        order.setChannelId(channelId);
        order.setExternalOrderId(normalized.externalOrderId());
        order.setTotalAmount(normalized.totalAmount());
        order.setCurrency(normalized.currency());
        order.setStatus("RECEIVED");
        return toO(orderRepo.save(order));
    }
    @Transactional(readOnly=true) public List<SyncJobResponse> listJobs(UUID channelId) { return jobRepo.findByChannelId(channelId).stream().map(this::toJ).toList(); }
    private ChannelOrderResponse toO(ChannelOrder o) { return new ChannelOrderResponse(o.getId(), o.getChannelId(), o.getStoreId(), o.getExternalOrderId(), o.getStatus(), o.getTotalAmount(), o.getCurrency()); }
    private SyncJobResponse toJ(SyncJob j) { return new SyncJobResponse(j.getId(), j.getChannelId(), j.getType(), j.getStatus(), j.getStartedAt(), j.getFinishedAt(), j.getMessage()); }
}
