package com.jira.springboot.config;

import com.jira.springboot.filter.JwtAuthFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity

public class SecurityConfig {

    @Value("${spring.datasource.url}") // Injects the datasource URL from application.properties
    private String url;

    private final JwtAuthFilter authFilter;

    public SecurityConfig(JwtAuthFilter authFilter) {
        this.authFilter = authFilter;
    }

//    @Bean
//    public UserDetailsService userDetailsService() {
//        return new UserService(); // Ensure UserService implements UserDetailsService
//    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // Disable CSRF for stateless APIs
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/login","/auth/welcome").permitAll()
                        .requestMatchers( "/auth/addNewUser", "/auth/generateToken", "/auth/updateUser").permitAll()
                        .requestMatchers("/case/get-officers/**", "/case/update-case/**").permitAll()
                                .requestMatchers( "/case/get-cases/**", "/case/get-case/**").permitAll()
                                .requestMatchers("/auth/admin/**").hasRole("ADMIN")
                                .requestMatchers("/auth/**").hasRole("ADMIN")
                              //  .requestMatchers("/auth/user/**").access(new WebExpressionAuthorizationManager("hasRole('ADMIN') && hasRole('USER')"))
//
                        //.anyRequest().permitAll()
                       .anyRequest().authenticated() // Protect all other endpoints

                )
                .sessionManagement(sess -> sess
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS) // No sessions
                )
               // .authenticationProvider(authenticationProvider()) // Custom authentication provider
                .addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class);
   //     .formLogin(withDefaults()); // <-- Use withDefaults() for form-based; // Add JWT filter

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // Password encoding
    }

//    @Bean
//    public AuthenticationProvider authenticationProvider() {
//        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
//        authenticationProvider.setUserDetailsService(userDetailsService());
//        authenticationProvider.setPasswordEncoder(passwordEncoder());
//        return authenticationProvider;
//    }



//    @Bean
//    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
//        return config.getAuthenticationManager();
//    }

    @Bean
    public AuthenticationManager authManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder builder = http.getSharedObject(AuthenticationManagerBuilder.class);
        builder.inMemoryAuthentication()
                .withUser("admin@gmail.com")
                .password(passwordEncoder().encode("Admin-1298"))
                .roles("USER", "ADMIN");
        return builder.build();
    }
}
