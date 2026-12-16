package org.knnk.pos.common.context;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

class StoreContextFilterTest {

    StoreContextFilter filter = new StoreContextFilter();

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();
        StoreContextHolder.clear();
    }

    private JwtAuthenticationToken jwtWithStore(UUID storeId) {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "none")
                .claim("store_id", storeId.toString()).build();
        return new JwtAuthenticationToken(jwt);
    }

    @Test
    void resolvesStoreFromHeaderAndClearsAfterwards() throws Exception {
        UUID storeId = UUID.randomUUID();
        var request = new MockHttpServletRequest();
        request.addHeader(StoreContextFilter.STORE_HEADER, storeId.toString());
        AtomicReference<UUID> seen = new AtomicReference<>();

        filter.doFilter(request, new MockHttpServletResponse(), (req, res) -> seen.set(StoreContextHolder.get()));

        assertEquals(storeId, seen.get());
        assertNull(StoreContextHolder.get());
    }

    @Test
    void fallsBackToJwtClaim() throws Exception {
        UUID storeId = UUID.randomUUID();
        SecurityContextHolder.getContext().setAuthentication(jwtWithStore(storeId));
        AtomicReference<UUID> seen = new AtomicReference<>();

        filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), (req, res) -> seen.set(StoreContextHolder.get()));

        assertEquals(storeId, seen.get());
    }

    @Test
    void headerWinsOverJwtClaim() throws Exception {
        UUID headerStore = UUID.randomUUID();
        SecurityContextHolder.getContext().setAuthentication(jwtWithStore(UUID.randomUUID()));
        var request = new MockHttpServletRequest();
        request.addHeader(StoreContextFilter.STORE_HEADER, headerStore.toString());
        AtomicReference<UUID> seen = new AtomicReference<>();

        filter.doFilter(request, new MockHttpServletResponse(), (req, res) -> seen.set(StoreContextHolder.get()));

        assertEquals(headerStore, seen.get());
    }

    @Test
    void rejectsMalformedHeader() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader(StoreContextFilter.STORE_HEADER, "not-a-uuid");
        var response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> fail("filter chain must not run"));

        assertEquals(400, response.getStatus());
    }
}
