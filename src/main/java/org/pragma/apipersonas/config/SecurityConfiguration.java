package org.pragma.apipersonas.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfiguration {

    @Value("${app.security.cognito.domain}")
    private String cognitoDomain;

    @Value("${app.security.cognito.logout-redirect-uri}")
    private String logoutRedirectUri;

    @Value("${app.security.cognito.user-pool-client-id}")
    private String userPoolClientId;

    @Value("${spring.security.oauth2.client.provider.cognito.issuer-uri}")
    private String issuerUri;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        CognitoLogoutHandler cognitoLogoutHandler = new CognitoLogoutHandler(cognitoDomain, logoutRedirectUri, userPoolClientId);

        http
                // Deshabilitar CSRF para APIs REST (habilitar si sirves formularios HTML)
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/api/**", "/personas/**")
                )
                .authorizeHttpRequests(authz -> authz
                        // Endpoints públicos
                        .requestMatchers("/", "/health", "/actuator/health", "/login**", "/error").permitAll()

                        // API endpoints protegidos - requieren JWT válido
                        .requestMatchers("/api/auth/**").authenticated()
                        .requestMatchers("/personas/**").authenticated()

                        // Cualquier otra petición requiere autenticación
                        .anyRequest().authenticated()
                )
                // OAuth2 Login para flujo web interactivo (Cognito Hosted UI)
                .oauth2Login(Customizer.withDefaults())

                // OAuth2 Resource Server para validar tokens JWT en APIs
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults())
                )

                // Logout handler personalizado para Cognito
                .logout(logout -> logout.logoutSuccessHandler(cognitoLogoutHandler))

                // Session policy para APIs (stateless)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                );

        return http.build();
    }

    /**
     * Bean para decodificar y validar tokens JWT de AWS Cognito.
     * Usa el issuer-uri configurado para obtener las claves públicas (JWKS).
     */
    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withIssuerLocation(issuerUri).build();
    }
}


