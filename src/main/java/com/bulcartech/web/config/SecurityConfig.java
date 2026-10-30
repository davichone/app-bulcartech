package com.bulcartech.web.config;

import com.bulcartech.web.security.LoginRateLimitFilter;
import com.bulcartech.web.security.LoginSuccessHandler;
import com.bulcartech.web.security.AccessPolicy;
import static com.bulcartech.web.security.Permission.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@org.springframework.scheduling.annotation.EnableScheduling
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            LoginSuccessHandler loginSuccessHandler,
            LoginRateLimitFilter loginRateLimitFilter, AccessPolicy policy, SessionRegistry sessions) throws Exception {

        http
                // 1. Filtro de protección contra fuerza bruta y ataques de diccionario en login
                .addFilterBefore(loginRateLimitFilter, UsernamePasswordAuthenticationFilter.class)

                // 2. Cabeceras de seguridad HTTP (Hardening defensivo contra Clickjacking, MIME sniffing, HSTS)
                .headers(headers -> headers
                        .frameOptions(frame -> frame.deny())
                        .contentTypeOptions(Customizer.withDefaults())
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .maxAgeInSeconds(31536000)
                        )
                )

                // 3. Control de acceso y autorización basada en roles (RBAC)
                .authorizeHttpRequests(auth -> auth
                        // Rutas estáticas y públicas
                        .requestMatchers("/", "/login", "/error", "/health", "/css/**", "/js/**", "/img/**",
                                "/api/pagos/webhook", "/api/pagos/retorno", "/pagos/pagado",
                                "/pagos/pendiente", "/pagos/error").permitAll()

                        .requestMatchers("/acceso-denegado", "/sin-permisos", "/cuenta/contrasena").authenticated()
                        .requestMatchers("/administracion/usuarios/**").access(policy.require(USERS_MANAGE))
                        .requestMatchers("/dashboard").access(policy.require(DASHBOARD_VIEW))
                        .requestMatchers("/finanzas/**").access(policy.require(FINANCE_MANAGE))
                        .requestMatchers("/inventario/ajustes/**", "/inventario/transferencias/**", "/inventario/productos/**")
                        .access(policy.require(INVENTORY_MANAGE))
                        .requestMatchers(HttpMethod.GET, "/inventario/stock", "/inventario/stock/**", "/inventory/stock")
                        .access(policy.require(STOCK_VIEW))
                        .requestMatchers(HttpMethod.GET, "/inventario/kardex").access(policy.require(KARDEX_VIEW))
                        .requestMatchers("/ventas/devoluciones/**", "/ventas/*/anular-confirmada")
                        .access(policy.require(SALES_SUPERVISE))
                        .requestMatchers("/ventas/pagos-pasarela/**").access(policy.require(PAYMENT_HISTORY_VIEW))
                        .requestMatchers(HttpMethod.GET, "/ventas/*/editar").access(policy.require(SALES_WRITE))
                        .requestMatchers(HttpMethod.GET, "/ventas", "/ventas/**").access(policy.require(SALES_VIEW))
                        .requestMatchers(HttpMethod.POST, "/ventas/**").access(policy.require(SALES_WRITE))
                        .requestMatchers(HttpMethod.GET, "/compras", "/compras/**").access(policy.require(PURCHASES_VIEW))
                        .requestMatchers(HttpMethod.POST, "/compras/**").access(policy.require(PURCHASES_MANAGE))
                        .requestMatchers(HttpMethod.GET, "/clientes/*/editar", "/clientes/consultar-documento")
                        .access(policy.require(CLIENTS_MANAGE))
                        .requestMatchers(HttpMethod.GET, "/clientes", "/clientes/**").access(policy.require(CLIENTS_VIEW))
                        .requestMatchers(HttpMethod.POST, "/clientes/**").access(policy.require(CLIENTS_MANAGE))
                        .requestMatchers(HttpMethod.GET, "/proveedores/*/editar").access(policy.require(SUPPLIERS_MANAGE))
                        .requestMatchers(HttpMethod.GET, "/proveedores", "/proveedores/**").access(policy.require(SUPPLIERS_VIEW))
                        .requestMatchers(HttpMethod.POST, "/proveedores/**").access(policy.require(SUPPLIERS_MANAGE))
                        .requestMatchers(HttpMethod.GET, "/produccion/**").access(policy.require(PRODUCTION_VIEW))
                        .requestMatchers(HttpMethod.POST, "/produccion/**").access(policy.require(PRODUCTION_RECORD))
                        .requestMatchers(HttpMethod.GET, "/extraccion/**").access(policy.require(EXTRACTION_VIEW))
                        .requestMatchers(HttpMethod.POST, "/extraccion/**").access(policy.require(EXTRACTION_RECORD))
                        .anyRequest().denyAll()
                )

                // 4. Formulario de Login seguro
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler(loginSuccessHandler)
                        .permitAll()
                )

                // 5. Configuración de Logout seguro
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/pagos/webhook"))
                .exceptionHandling(errors -> errors.accessDeniedPage("/acceso-denegado"))
                .sessionManagement(session -> session.maximumSessions(-1).sessionRegistry(sessions).expiredUrl("/login?expired"))
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SessionRegistry sessionRegistry() { return new SessionRegistryImpl(); }

    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() { return new HttpSessionEventPublisher(); }
}
