package org.knnk.pos.common.audit;

import java.util.UUID;
import org.knnk.pos.common.context.StoreAccessGuard;
import org.knnk.pos.common.context.StoreContextHolder;
import org.knnk.pos.common.web.PageRequests;
import org.knnk.pos.common.web.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/audit-logs")
public class AuditLogController {

    private final AuditService service;
    private final StoreAccessGuard storeGuard;

    public AuditLogController(AuditService service, StoreAccessGuard storeGuard) {
        this.service = service;
        this.storeGuard = storeGuard;
    }

    @GetMapping
    public PageResponse<AuditService.AuditLogResponse> list(@RequestParam(required = false) UUID storeId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        UUID context = StoreContextHolder.get();
        UUID effectiveStore = storeId;
        if (context != null) {
            storeGuard.check(storeId);
            effectiveStore = context;
        }
        return service.list(effectiveStore, PageRequests.newestFirst(page, size));
    }
}
