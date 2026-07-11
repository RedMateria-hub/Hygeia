package org.example.users.services;

import org.example.users.entities.AgencyAdmin;
import org.example.users.entities.ClientUser;
import org.example.users.entities.Employee;
import org.example.users.entities.User;
import org.example.users.repositories.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        String authority;

        if (user instanceof AgencyAdmin) {
            authority = "ROLE_AGENCY_ADMIN";
        } else if (user instanceof Employee) {
            authority = "ROLE_EMPLOYEE";
        } else if (user instanceof ClientUser) {
            authority = "ROLE_CLIENT";
        } else {
            authority = "ROLE_USER";
        }

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities(authority)
                .build();
    }
}
