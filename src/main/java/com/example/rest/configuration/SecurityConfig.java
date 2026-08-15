package com.example.rest.configuration;

import com.example.rest.security.JwtAuthenticationFilter;
import com.example.rest.security.RestAuthenticationEntryPoint;
import com.example.rest.service.JwtService;
import com.example.rest.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static com.example.rest.util.Constants.API_BASE;

@Configuration
public class SecurityConfig {
    private static final String AUTH_PATHS = API_BASE + "/auth/**";
    private static final String LOGOUT_ALL_PATH = API_BASE + "/auth/logout-all";
    private static final String[] STATIC_RESOURCES =
            {"/", "/index.html", "/login.html", "/register.html", "/profile.html",
             "/js/**", "/css/**", "/favicon.ico"};

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtService jwtService,
                                                   UserService userService,
                                                   RestAuthenticationEntryPoint restAuthenticationEntryPoint) {
        JwtAuthenticationFilter jwtAuthenticationFilter =
                new JwtAuthenticationFilter(jwtService, userService);

        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(LOGOUT_ALL_PATH).authenticated()
                        .requestMatchers(AUTH_PATHS).permitAll()
                        .requestMatchers(STATIC_RESOURCES).permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(ex ->
                        ex.authenticationEntryPoint(restAuthenticationEntryPoint))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
