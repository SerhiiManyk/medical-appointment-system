package com.serhiimanyk.backend.config;

import com.serhiimanyk.backend.security.CustomUserDetailsService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of("http://localhost:5173"));
        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            DaoAuthenticationProvider authenticationProvider,
            HttpSessionSecurityContextRepository repository,
            CookieCsrfTokenRepository csrfTokenRepository) throws Exception {

        http.csrf(csrf -> csrf
                .csrfTokenRepository(csrfTokenRepository)
                .csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler())
        );
        http.cors(Customizer.withDefaults());
        http.securityContext(securityContext ->
                securityContext.securityContextRepository(repository)
        );
        http.authorizeHttpRequests(authorizeRequests -> authorizeRequests


                .requestMatchers(HttpMethod.POST, "/api/patients").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/patients").hasRole("DOCTOR")
                .requestMatchers(HttpMethod.GET, "/api/patients/**").hasAnyRole("DOCTOR", "PATIENT")
                .requestMatchers(HttpMethod.PUT, "/api/patients/**").hasRole("PATIENT")
                .requestMatchers(HttpMethod.DELETE, "/api/patients/**").hasRole("PATIENT")

                .requestMatchers(HttpMethod.POST, "/api/doctors/*/timeslots").hasRole("DOCTOR")

                .requestMatchers(HttpMethod.GET,
                        "/api/doctors/*/timeslots/available",
                        "/api/doctors/*/timeslots/available/**",
                        "/api/doctors/*/timeslots/schedule"
                ).hasAnyRole("DOCTOR", "PATIENT")

                .requestMatchers(HttpMethod.GET, "/api/doctors/*/timeslots/**").hasRole("DOCTOR")
                .requestMatchers(HttpMethod.PATCH, "/api/doctors/*/timeslots/*/block").hasRole("DOCTOR")
                .requestMatchers(HttpMethod.DELETE, "/api/doctors/*/timeslots/*").hasRole("DOCTOR")

                .requestMatchers(HttpMethod.GET, "/api/doctors", "/api/doctors/**")
                .permitAll()

                .requestMatchers(HttpMethod.POST, "/api/doctors").hasRole("DOCTOR")
                .requestMatchers(HttpMethod.PUT, "/api/doctors/**").hasRole("DOCTOR")
                .requestMatchers(HttpMethod.DELETE, "/api/doctors/**").hasRole("DOCTOR")

                .requestMatchers(HttpMethod.POST, "/api/appointments")
                .hasRole("PATIENT")

                .requestMatchers(HttpMethod.GET, "/api/appointments/patient/**")
                .hasAnyRole("PATIENT", "DOCTOR")

                .requestMatchers(HttpMethod.GET, "/api/appointments/doctor/**")
                .hasRole("DOCTOR")

                .requestMatchers(HttpMethod.GET, "/api/appointments/*")
                .hasAnyRole("PATIENT", "DOCTOR")

                .requestMatchers(HttpMethod.PATCH, "/api/appointments/*/cancel")
                .hasAnyRole("PATIENT", "DOCTOR")

                .requestMatchers(HttpMethod.PATCH, "/api/appointments/*/complete")
                .hasRole("DOCTOR")

                .requestMatchers(HttpMethod.PATCH, "/api/appointments/*/reschedule")
                .hasAnyRole("PATIENT", "DOCTOR")

                .requestMatchers(HttpMethod.DELETE, "/api/appointments/*")
                .hasRole("DOCTOR")

                .requestMatchers("/error").permitAll()

                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()

                .anyRequest().authenticated());
        http.authenticationProvider(authenticationProvider);

        http.logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .logoutSuccessHandler((request, response, authentication) ->
                        response.setStatus(HttpServletResponse.SC_OK)
                )
        );

        return http.build();
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(BCryptPasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public HttpSessionSecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public SessionAuthenticationStrategy sessionAuthenticationStrategy() {
        return new ChangeSessionIdAuthenticationStrategy();
    }

    @Bean
    public CookieCsrfTokenRepository csrfTokenRepository() {
        return CookieCsrfTokenRepository.withHttpOnlyFalse();
    }
}
