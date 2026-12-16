package org.knnk.pos.common.context;

import java.util.UUID;
import org.knnk.pos.common.web.ForbiddenException;
import org.springframework.stereotype.Component;

@Component
public class StoreAccessGuard {

    /** Rejects the operation if a store context is set and does not match. */
    public void check(UUID storeId) {
        UUID context = StoreContextHolder.get();
        if (context != null && storeId != null && !context.equals(storeId)) {
            throw new ForbiddenException("Store context " + context + " cannot access store " + storeId);
        }
    }

    /** Same as {@link #check(UUID)} but succeeds if the context matches any of the stores. */
    public void checkAny(UUID... storeIds) {
        UUID context = StoreContextHolder.get();
        if (context == null || storeIds.length == 0) {
            return;
        }
        for (UUID storeId : storeIds) {
            if (context.equals(storeId)) {
                return;
            }
        }
        throw new ForbiddenException("Store context " + context + " cannot access the requested resource");
    }
}
