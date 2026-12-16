package org.knnk.pos.common.audit;

import java.time.Instant;
import java.util.UUID;
import org.knnk.pos.common.web.PageResponse;
import org.springframework.data.domain.Pageable;
import org.knnk.pos.common.context.StoreContextHolder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Records security-relevant mutations. Joins the caller's transaction when
 * one is active, so an audit row is only kept if the action itself commits.
 */
@Service
public class AuditService {

    private final AuditLogRepository repository;

    public AuditService(AuditLogRepository repository) {
        this.repository = repository;
    }

    public void record(String action, String entityType, UUID entityId, String details) {
        AuditLog log = new AuditLog();
        log.setStoreId(StoreContextHolder.get());
        log.setActor(currentActor());
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setDetails(details);
        repository.save(log);
    }

    public PageResponse<AuditLogResponse> list(UUID storeId, Pageable pageable) {
        var page = storeId == null
                ? repository.findAll(pageable)
                : repository.findByStoreId(storeId, pageable);
        return PageResponse.of(page, log -> new AuditLogResponse(log.getId(), log.getStoreId(), log.getActor(),
                log.getAction(), log.getEntityType(), log.getEntityId(), log.getDetails(), log.getCreatedAt()));
    }

    public record AuditLogResponse(UUID id, UUID storeId, String actor, String action, String entityType,
                                   UUID entityId, String details, Instant createdAt) {
    }

    private String currentActor() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return "anonymous";
        }
        return authentication.getName();
    }
}
