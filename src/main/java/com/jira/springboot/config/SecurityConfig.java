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
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebSecurity
@EnableWebMvc

public class SecurityConfig implements WebMvcConfigurer {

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

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/auth/**")
                .allowedOrigins("http://localhost:3000")
                .allowedMethods("GET", "PUT", "DELETE", "POST")
                .allowedHeaders("Access-Control-Allow-Origin", "Authorization")
                .allowCredentials(true).maxAge(3600);
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // Disable CSRF for stateless APIs
                .authorizeHttpRequests(auth -> auth
                                .requestMatchers("/auth/login", "/auth/welcome").permitAll()
                                .requestMatchers("/auth/user/userProfile").permitAll()
                                .requestMatchers("/auth/addNewUser", "/auth/updateUser").hasRole("ADMIN")
                                .requestMatchers("/auth/generateToken").hasAnyRole("USER","ADMIN")
                                .requestMatchers("/case/get-officers/**", "/case/update-case/**").permitAll()
                                .requestMatchers("/case/get-cases/**", "/case/get-case/**").permitAll()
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
