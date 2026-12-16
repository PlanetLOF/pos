package org.knnk.pos.common.context;

import java.util.UUID;

/**
 * Request-scoped store context, resolved from the X-Store-Id header or the
 * JWT store_id claim. Services compare operation store ids against it.
 */
public final class StoreContextHolder {

    private static final ThreadLocal<UUID> CURRENT = new ThreadLocal<>();

    private StoreContextHolder() {
    }

    public static void set(UUID storeId) {
        CURRENT.set(storeId);
    }

    public static UUID get() {
        return CURRENT.get();
    }

    public static void clear() {
        CURRENT.remove();
    }
}
