package com.bulcartech.web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import com.bulcartech.web.security.LoginSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, LoginSuccessHandler loginSuccessHandler) throws Exception {
        http
                // 1. Configuración de protección de rutas
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/error", "/css/**", "/js/**", "/img/**",
                                "/api/pagos/webhook", "/api/pagos/retorno", "/pagos/pagado",
                                "/pagos/pendiente", "/pagos/error").permitAll() // Rutas públicas
                        .anyRequest().authenticated() // CUALQUIER otra ruta requiere inicio de sesión
                )
                // 2. Configuración del formulario de Login
                .formLogin(form -> form
                        .loginPage("/login") // Le decimos a Spring Security cuál es nuestra vista HTML
                        //.successHandler(loginSuccessHandler)    RESTAURAR SI FALLA
                        .defaultSuccessUrl("/dashboard", true)
                        .permitAll())
                // 3. Configuración del Logout
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/pagos/webhook"))
                .logout(logout -> logout
                        .logoutUrl("/logout") // URL para cerrar sesión
                        .logoutSuccessUrl("/login?logout") // A dónde ir tras cerrar sesión
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll());

        return http.build();
    }



    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
