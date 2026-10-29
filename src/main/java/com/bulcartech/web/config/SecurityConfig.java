package com.bulcartech.web.config;

import com.bulcartech.web.security.LoginRateLimitFilter;
import com.bulcartech.web.security.LoginSuccessHandler;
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
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            LoginSuccessHandler loginSuccessHandler,
            LoginRateLimitFilter loginRateLimitFilter) throws Exception {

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

                        // Módulos de alta sensibilidad restringidos por rol
                        .requestMatchers("/finanzas/**", "/gastos/**", "/caja-banco/**", "/cuentas-por-cobrar/**", "/cuentas-por-pagar/**")
                        .hasAnyRole("DEVELOPER", "ADMIN", "GERENTE")

                        .requestMatchers("/ajuste-inventario/**", "/transferencias/**")
                        .hasAnyRole("DEVELOPER", "ADMIN", "ALMACENERO")

                        // Cualquier otra ruta del sistema requiere sesión activa
                        .anyRequest().authenticated()
                )

                // 4. Formulario de Login seguro
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler(loginSuccessHandler)
                        .permitAll()
                )

                // 5. Configuración de Logout seguro
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/pagos/webhook"))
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
}
