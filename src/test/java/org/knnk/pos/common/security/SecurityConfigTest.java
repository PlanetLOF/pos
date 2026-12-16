package org.knnk.pos.common.security;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

class SecurityConfigTest {

    @Test
    void mapsRolesClaimToRoleAuthorities() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claim("sub", "cashier")
                .claim("roles", List.of("CASHIER", "MANAGER"))
                .build();

        var authentication = new SecurityConfig().jwtAuthenticationConverter().convert(jwt);

        List<String> authorities = authentication.getAuthorities().stream().map(a -> a.getAuthority()).toList();
        assertTrue(authorities.contains("ROLE_CASHIER"));
        assertTrue(authorities.contains("ROLE_MANAGER"));
    }
}
