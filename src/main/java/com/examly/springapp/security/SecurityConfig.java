package com.examly.springapp.security;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration cfg) throws Exception {
        return cfg.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .authorizeHttpRequests(auth -> auth
                // allow preflight
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // PUBLIC: only login + register + docs/h2
                .requestMatchers(
  "/api/auth/login",
  "/api/auth/register",
  "/api/auth/forgot-password",
  "/api/auth/reset-password"
).permitAll()

                .requestMatchers("/h2-console/**", "/swagger-ui/**", "/v3/api-docs/**", "/error").permitAll()

                // PROFILE ENDPOINTS (must be authenticated)
                .requestMatchers("/api/profile/**").authenticated()

                // AUTH ENDPOINTS
                .requestMatchers("/api/auth/me").authenticated()

                // ================== ADMIN ENDPOINTS ==================
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/workout-templates/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/workout-templates/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/workout-templates/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/workout-templates/**").hasAnyRole("ADMIN", "TRAINER", "MEMBER")

                // ================== TRAINER ENDPOINTS ==================
                .requestMatchers(HttpMethod.POST, "/api/assignments/assign/**").hasRole("TRAINER")
                .requestMatchers(HttpMethod.GET, "/api/assignments/trainer/**").hasRole("TRAINER")

                // ================== MEMBER ENDPOINTS ==================
                .requestMatchers("/api/workouts/**").hasAnyRole("MEMBER", "TRAINER")
                .requestMatchers(HttpMethod.GET, "/api/assignments/member/**").hasRole("MEMBER")
                .requestMatchers(HttpMethod.PUT, "/api/assignments/*/progress").hasRole("MEMBER")

                // fallback
                .anyRequest().authenticated()
            )
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:8081", "http://localhost:3000","https://fitness-tracker-app-frontend.vercel.app"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
