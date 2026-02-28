package com.nareshit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.nareshit.filter.JwtAuthenticationFilter;
import com.nareshit.serviceImpl.UserRegisterServiceimpl;


@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserRegisterServiceimpl userRegisterServiceImpl;

    @Autowired
    private JwtAuthenticationFilter appFilter;

    /**
     *  BCrypt password encoder bean
     * Used to securely hash and verify passwords.
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     *  Configures authentication provider with custom UserDetailsService and encoder
     */
    @Bean
    public DaoAuthenticationProvider authProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userRegisterServiceImpl);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }
  
    /**
     *  Expose AuthenticationManager bean for login/authentication process
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     *  Security filter chain configuration
     * - CSRF disabled (for REST APIs)
     * - Public endpoints: /api/login, /api/userRegister
     * - Protected endpoints: /api/greet/**, /api/getAllBooks/**
     * - Stateless session policy (for JWT)
     * - Adds custom filter before UsernamePasswordAuthenticationFilter
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/userlogin", "/api/userregisters").permitAll()
                .requestMatchers("/api/getAllCustmers", "/api/getAllBooks" ,"/api/getCustBook/**","/api/savebooks", "/api/getAllreviews").authenticated()
                .anyRequest().authenticated())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationProvider(authProvider())
            .addFilterBefore(appFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
