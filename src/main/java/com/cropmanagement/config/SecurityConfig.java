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
    SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {
        http.cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(
                        session -> session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .authorizeHttpRequests(auth ->
                        auth
                                //public
                                .requestMatchers("/api/auth/**")
                                .permitAll()
                                //admin
                                .requestMatchers("/api/admin/**")
                                .hasRole("ADMIN")
                                //Buyer
                                .requestMatchers(HttpMethod.GET, "/api/crops/available")
                                .hasAnyRole("BUYER", "ADMIN")

                                .requestMatchers(HttpMethod.GET, "/api/crops/search/**")
                                .hasAnyRole("BUYER", "ADMIN")

                                //Farmer
                                .requestMatchers("/api/crops/**")
                                .hasRole("FARMER")

                                .requestMatchers(HttpMethod.POST,
                                        "/api/auction-requests")
                                .hasRole("FARMER")

                                .requestMatchers(HttpMethod.GET,
                                        "/api/auction-requests/my")
                                .hasRole("FARMER")

                                .requestMatchers("/api/admin/auction-requests/**")
                                .hasRole("ADMIN")

                                .requestMatchers(HttpMethod.POST,
                                        "/api/auction-requests")
                                .hasRole("FARMER")

                                .requestMatchers(HttpMethod.GET,
                                        "/api/auction-requests/my")
                                .hasRole("FARMER")

                                .requestMatchers(HttpMethod.GET,
                                        "/api/admin/auction-requests/pending")
                                .hasRole("ADMIN")

                                .requestMatchers("/api/auctions/**")
                                .hasRole("ADMIN")

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/dashboard/farmer")
                                .hasRole("FARMER")
                                //Everything else
                                .anyRequest()
                                .authenticated())

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider();

        provider.setUserDetailsService(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }
}