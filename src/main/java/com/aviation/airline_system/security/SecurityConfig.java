package com.aviation.airline_system.security;

import com.aviation.airline_system.security.jwt.JwtAuthenticationFilter;
import com.aviation.airline_system.security.jwt.JwtProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

    /**
     * Базовая конфигурация безопасности:
     * - Basic Auth
     * - CSRF токен (в cookie XSRF-TOKEN, клиент отправляет в заголовке X-XSRF-TOKEN)
     * - Авторизация по ролям на уровне конечных точек
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        http
                // Для API делаем state-less, но CSRF сохраняем в cookie (без server-side session)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        // Регистрация доступна без CSRF, чтобы можно было создать первого пользователя.
                        // Все остальные небезопасные запросы (POST/PUT/DELETE) защищены CSRF токеном.
                        .ignoringRequestMatchers(
                                "/api/auth/register",
                                "/api/auth/login",
                                "/api/auth/refresh",
                                "/auth/register",
                                "/auth/login",
                                "/auth/refresh"
                        )
                )
                .authorizeHttpRequests(auth -> auth
                        // Получить CSRF токен можно без авторизации
                        .requestMatchers(HttpMethod.GET, "/api/csrf").permitAll()
                        // Регистрация: без авторизации
                        .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()
                        // JWT login/refresh: без авторизации
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/refresh").permitAll()
                        // Алиасы без /api
                        .requestMatchers(HttpMethod.POST, "/auth/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/refresh").permitAll()
                        // Проверка текущего пользователя
                        .requestMatchers(HttpMethod.GET, "/api/auth/me").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/auth/me").hasAnyRole("USER", "ADMIN")

                        // ===== READ (USER/ADMIN) =====
                        .requestMatchers(HttpMethod.GET, "/api/flights/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/airports/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/aircraft/**").hasAnyRole("USER", "ADMIN")

                        // Пользователь может создать пассажира и получить пассажира по id
                        .requestMatchers(HttpMethod.POST, "/api/passengers").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/passengers/*").hasAnyRole("USER", "ADMIN")

                        // Бронирования: бизнес-операции доступны USER/ADMIN
                        .requestMatchers(HttpMethod.POST, "/api/bookings/book").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/bookings/*/cancel").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/bookings/passenger/*").hasAnyRole("USER", "ADMIN")

                        // ===== ADMIN ONLY =====
                        .requestMatchers("/api/bookings/**").hasRole("ADMIN")
                        .requestMatchers("/api/passengers/**").hasRole("ADMIN")
                        // Любые остальные изменения в справочниках/рейсах — только ADMIN
                        .requestMatchers("/api/**").hasRole("ADMIN")

                        // Остальное — авторизация требуется
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults());

        // JWT Bearer auth (access token)
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
