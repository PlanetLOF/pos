package org.knnk.pos.common.context;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Resolves the active store for a request. Runs after the Spring Security
 * filter chain so JWT claims are available as a fallback to the header.
 */
@Component
@Order(0)
public class StoreContextFilter extends OncePerRequestFilter {

    public static final String STORE_HEADER = "X-Store-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(STORE_HEADER);
        UUID storeId = null;
        if (header != null && !header.isBlank()) {
            try {
                storeId = UUID.fromString(header);
            } catch (IllegalArgumentException ex) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid X-Store-Id header");
                return;
            }
        }
        if (storeId == null) {
            storeId = fromJwt();
        }
        StoreContextHolder.set(storeId);
        try {
            chain.doFilter(request, response);
        } finally {
            StoreContextHolder.clear();
        }
    }

    private UUID fromJwt() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            String claim = jwtAuth.getToken().getClaimAsString("store_id");
            if (claim != null && !claim.isBlank()) {
                try {
                    return UUID.fromString(claim);
                } catch (IllegalArgumentException ignored) {
                    return null;
                }
            }
        }
        return null;
    }
}
