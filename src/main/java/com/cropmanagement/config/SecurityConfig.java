package com.cropmanagement.config;

import com.cropmanagement.security.CustomUserDetailsService;
import com.cropmanagement.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .authorizeHttpRequests(auth -> auth

                        // ==========================
                        // Public APIs
                        // ==========================

                        .requestMatchers("/api/auth/**", "/error").permitAll()

                        // WebSocket
                        .requestMatchers("/ws-auction", "/ws-auction/**").permitAll()

                        // ==========================
                        // Admin APIs
                        // ==========================

                        .requestMatchers("/api/admin/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET,
                                "/api/auction-requests/pending")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PUT,
                                "/api/auction-requests/**")
                        .hasRole("ADMIN")

                        // Admin manages auctions
                        .requestMatchers(HttpMethod.POST,
                                "/api/auctions/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PUT,
                                "/api/auctions/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE,
                                "/api/auctions/**")
                        .hasRole("ADMIN")

                                // ==========================
// Buyer APIs
// ==========================

                                .requestMatchers(HttpMethod.GET,
                                        "/api/crops/available")
                                .hasAnyRole("BUYER", "ADMIN")

                                .requestMatchers(HttpMethod.GET,
                                        "/api/crops/search/**")
                                .hasAnyRole("BUYER", "ADMIN")

                                .requestMatchers(HttpMethod.GET,
                                        "/api/auctions/**")
                                .hasAnyRole("BUYER", "ADMIN")

                                .requestMatchers(HttpMethod.POST,
                                        "/api/bids/**")
                                .permitAll()

                                .requestMatchers(HttpMethod.GET,
                                        "/api/bids/**")
                                .hasAnyRole("BUYER", "ADMIN")

                        // ==========================
                        // Farmer APIs
                        // ==========================

                        .requestMatchers("/api/crops/**")
                        .hasRole("FARMER")

                        .requestMatchers(HttpMethod.POST,
                                "/api/auction-requests")
                        .hasRole("FARMER")

                        .requestMatchers(HttpMethod.GET,
                                "/api/auction-requests/my")
                        .hasRole("FARMER")

                        .requestMatchers(HttpMethod.GET,
                                "/api/dashboard/farmer")
                        .hasRole("FARMER")

                        // ==========================
                        // Everything else
                        // ==========================

                        .anyRequest()
                        .authenticated()
                )
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }
}