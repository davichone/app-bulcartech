package com.bulcartech.web.api.android.auth.config;

import tools.jackson.databind.ObjectMapper;
import com.bulcartech.web.api.android.auth.dto.ApiErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import com.nimbusds.jose.jwk.source.ImmutableSecret;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Base64;
import java.util.Collection;
import java.util.List;

@Configuration
public class AndroidApiSecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(AndroidApiSecurityConfig.class);
    private static final String API_PATTERN = "/api/android/v1/**";
    private static final String LOGIN_PATH = "/api/android/v1/auth/login";

    @Bean
    @Order(1)
    public SecurityFilterChain androidApiSecurityFilterChain(
            HttpSecurity http,
            JwtDecoder jwtDecoder,
            JwtAuthenticationConverter jwtAuthenticationConverter,
            AuthenticationEntryPoint androidAuthenticationEntryPoint,
            AccessDeniedHandler androidAccessDeniedHandler) throws Exception {
        http
                .securityMatcher(API_PATTERN)
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, LOGIN_PATH).permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(androidAuthenticationEntryPoint)
                        .accessDeniedHandler(androidAccessDeniedHandler))
                .oauth2ResourceServer(resourceServer -> resourceServer
                        .authenticationEntryPoint(androidAuthenticationEntryPoint)
                        .accessDeniedHandler(androidAccessDeniedHandler)
                        .jwt(jwt -> jwt
                                .decoder(jwtDecoder)
                                .jwtAuthenticationConverter(jwtAuthenticationConverter)));
        return http.build();
    }

    @Bean
    public AuthenticationManager androidAuthenticationManager(AuthenticationConfiguration configuration)
            throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecretKey androidJwtSecretKey(@Value("${android.api.jwt.secret:}") String configuredSecret) {
        if (configuredSecret == null || configuredSecret.isBlank()) {
            log.warn("ANDROID_JWT_SECRET no está configurada; se usará una clave temporal que cambiará al reiniciar.");
            return generateTemporaryKey();
        }

        final byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(configuredSecret);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("ANDROID_JWT_SECRET debe ser una clave Base64 válida.", exception);
        }
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException("ANDROID_JWT_SECRET debe representar al menos 32 bytes.");
        }
        return new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder androidJwtEncoder(SecretKey androidJwtSecretKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(androidJwtSecretKey));
    }

    @Bean
    public JwtDecoder androidJwtDecoder(SecretKey androidJwtSecretKey) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(androidJwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("bulcartech-api"));
        return decoder;
    }

    @Bean
    public JwtAuthenticationConverter androidJwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(this::roleAuthorities);
        return converter;
    }

    @Bean
    public AuthenticationEntryPoint androidAuthenticationEntryPoint(ObjectMapper objectMapper) {
        return (request, response, exception) -> writeError(
                objectMapper, response, 401, "UNAUTHORIZED", "Se requiere un token válido.");
    }

    @Bean
    public AccessDeniedHandler androidAccessDeniedHandler(ObjectMapper objectMapper) {
        return (request, response, exception) -> writeError(
                objectMapper, response, 403, "FORBIDDEN", "No tienes permiso para realizar esta acción.");
    }

    private Collection<GrantedAuthority> roleAuthorities(Jwt jwt) {
        String role = jwt.getClaimAsString("role");
        if (role == null || role.isBlank()) {
            return List.of();
        }
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    private void writeError(ObjectMapper objectMapper, jakarta.servlet.http.HttpServletResponse response,
                            int status, String code, String message) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), new ApiErrorResponse(code, message));
    }

    private SecretKey generateTemporaryKey() {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("HmacSHA256");
            keyGenerator.init(256);
            return keyGenerator.generateKey();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("No se pudo generar la clave temporal para JWT.", exception);
        }
    }
}
