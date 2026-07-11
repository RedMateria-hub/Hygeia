package org.example.users.services;

import org.example.exceptions.InvalidRequestException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.users.entities.AgencyAdmin;
import org.example.users.entities.ClientUser;
import org.example.users.entities.Employee;
import org.example.users.entities.User;
import org.example.users.repositories.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new InvalidRequestException("No authenticated user found.");
        }

        String email = authentication.getName();

        if (email == null || email.isBlank() || email.equals("anonymousUser")) {
            throw new InvalidRequestException("No authenticated user found.");
        }

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found."));
    }

    public Long getCurrentUserId() {
        return getCurrentUser().getUserId();
    }

    public String getCurrentUserEmail() {
        return getCurrentUser().getEmail();
    }

    public AgencyAdmin getCurrentAgencyAdmin() {
        User user = getCurrentUser();

        if (!(user instanceof AgencyAdmin agencyAdmin)) {
            throw new InvalidRequestException("Current user is not an agency admin.");
        }

        return agencyAdmin;
    }

    public Employee getCurrentEmployee() {
        User user = getCurrentUser();

        if (!(user instanceof Employee employee)) {
            throw new InvalidRequestException("Current user is not an employee.");
        }

        return employee;
    }

    public ClientUser getCurrentClientUser() {
        User user = getCurrentUser();

        if (!(user instanceof ClientUser clientUser)) {
            throw new InvalidRequestException("Current user is not a client user.");
        }

        return clientUser;
    }

    public Long getCurrentAgencyId() {
        AgencyAdmin agencyAdmin = getCurrentAgencyAdmin();

        if (agencyAdmin.getAgency() == null) {
            throw new InvalidRequestException("Current agency admin is not assigned to an agency.");
        }

        return agencyAdmin.getAgency().getAgencyId();
    }

    public Long getCurrentClientId() {
        ClientUser clientUser = getCurrentClientUser();

        if (clientUser.getClient() == null) {
            throw new InvalidRequestException("Current client user is not assigned to a client.");
        }

        return clientUser.getClient().getClientId();
    }

    public boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        return authentication != null
                && authentication.isAuthenticated()
                && authentication.getName() != null
                && !authentication.getName().isBlank()
                && !authentication.getName().equals("anonymousUser");
    }

    public boolean isAgencyAdmin() {
        return isAuthenticated() && getCurrentUser() instanceof AgencyAdmin;
    }

    public boolean isEmployee() {
        return isAuthenticated() && getCurrentUser() instanceof Employee;
    }

    public boolean isClientUser() {
        return isAuthenticated() && getCurrentUser() instanceof ClientUser;
    }
}