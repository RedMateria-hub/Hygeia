package org.example.security.config;

import org.example.security.jwt.JwtAuthenticationFilter;
import org.example.users.services.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(CustomUserDetailsService customUserDetailsService,
                          PasswordEncoder passwordEncoder,
                          JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.customUserDetailsService = customUserDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())

                .cors(Customizer.withDefaults())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

                        // Public endpoints
                        .requestMatchers("/api/auth/**").permitAll()

                        // Public registration endpoints
                        .requestMatchers(HttpMethod.POST, "/api/agencies/create-agency").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/users/employees/create-employee").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/users/client-users/create-client-user").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/users/agency-admins/create-agency-admin").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/clients/individual-clients/create-individual-client").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/clients/company-clients/create-company-client").permitAll()

                        // Profile pictures / uploaded files
                        .requestMatchers("/uploads/**").permitAll()

                        // Conversations: all logged-in user types can access;
                        // services check whether they are part of the conversation
                        .requestMatchers("/api/conversations/**")
                        .hasAnyRole("AGENCY_ADMIN", "CLIENT", "EMPLOYEE")

                        // Shifts: all logged-in user types can access;
                        // services check what they are allowed to see/change
                        .requestMatchers("/api/shifts/**")
                        .hasAnyRole("AGENCY_ADMIN", "CLIENT", "EMPLOYEE")

                        // Contracts: agency admins can manage contracts; employees can view their own contracts.
                        // ContractService still checks exact ownership/action permissions.
                        .requestMatchers("/api/contracts/**")
                        .hasAnyRole("AGENCY_ADMIN", "EMPLOYEE")

                        // Roles: agency admins only
                        .requestMatchers("/api/roles/**")
                        .hasRole("AGENCY_ADMIN")

                        // Agencies: agency admins only
                        .requestMatchers("/api/agencies/**")
                        .hasRole("AGENCY_ADMIN")

                        // Users: all logged-in user types;
                        // services check exact ownership
                        .requestMatchers("/api/users/**")
                        .hasAnyRole("AGENCY_ADMIN", "CLIENT", "EMPLOYEE")

                        // Clients: agency admins and client users
                        .requestMatchers("/api/clients/**")
                        .hasAnyRole("AGENCY_ADMIN", "CLIENT")

                        .anyRequest().authenticated()
                )

                .authenticationProvider(authenticationProvider())

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();

        provider.setUserDetailsService(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }
}