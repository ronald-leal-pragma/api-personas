package org.pragma.apipersonas.web.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Controlador para endpoints protegidos que requieren autenticación OAuth2/JWT.
 * Ejemplos de uso con tokens de Cognito.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /**
     * Endpoint para obtener información del usuario autenticado (flujo OIDC login).
     * Accesible después de hacer login con Cognito.
     *
     * @param principal Usuario OIDC autenticado
     * @return Información del usuario
     */
    @GetMapping("/user-info")
    public Map<String, Object> getUserInfo(@AuthenticationPrincipal OidcUser principal) {
        Map<String, Object> userInfo = new HashMap<>();

        if (principal != null) {
            userInfo.put("username", principal.getName());
            userInfo.put("email", principal.getEmail());
            userInfo.put("claims", principal.getClaims());
            userInfo.put("attributes", principal.getAttributes());
            userInfo.put("authorities", principal.getAuthorities());
        }

        return userInfo;
    }

    /**
     * Endpoint para validar token JWT (flujo resource server).
     * Requiere header: Authorization: Bearer {token}
     *
     * @param jwt Token JWT validado por Spring Security
     * @return Claims del token
     */
    @GetMapping("/token-info")
    public Map<String, Object> getTokenInfo(@AuthenticationPrincipal Jwt jwt) {
        Map<String, Object> tokenInfo = new HashMap<>();

        if (jwt != null) {
            tokenInfo.put("subject", jwt.getSubject());
            tokenInfo.put("issuer", jwt.getIssuer());
            tokenInfo.put("issuedAt", jwt.getIssuedAt());
            tokenInfo.put("expiresAt", jwt.getExpiresAt());
            tokenInfo.put("claims", jwt.getClaims());
            tokenInfo.put("tokenValue", jwt.getTokenValue().substring(0, 20) + "...");
        }

        return tokenInfo;
    }

    /**
     * Endpoint protegido de ejemplo - solo usuarios autenticados.
     */
    @GetMapping("/protected")
    public Map<String, String> protectedEndpoint() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Este es un endpoint protegido");
        response.put("status", "success");
        response.put("timestamp", String.valueOf(System.currentTimeMillis()));
        return response;
    }

    /**
     * Endpoint que requiere scope específico (ejemplo: 'email').
     * Para validar scopes necesitarás ajustar SecurityConfiguration.
     */
    @GetMapping("/admin")
    public Map<String, String> adminEndpoint() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Endpoint de administrador - requiere permisos especiales");
        response.put("status", "success");
        return response;
    }
}
