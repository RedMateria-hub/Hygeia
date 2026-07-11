package org.example.roles.services;

import org.example.exceptions.InvalidRequestException;
import org.example.roles.entities.Role;
import org.example.roles.enums.Permission;
import org.example.users.entities.AgencyAdmin;
import org.example.users.entities.User;
import org.example.users.services.CurrentUserService;
import org.springframework.stereotype.Service;

@Service
public class PermissionService {

    private final CurrentUserService currentUserService;

    public PermissionService(CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
    }

    public void require(Permission permission) {
        AgencyAdmin agencyAdmin = currentUserService.getCurrentAgencyAdmin();
        Role role = agencyAdmin.getRole();

        if (role == null || role.getPermissions() == null || !role.hasPermission(permission)) {
            throw new InvalidRequestException("You do not have permission: " + permission);
        }
    }

    public void requireAny(Permission... permissions) {
        AgencyAdmin agencyAdmin = currentUserService.getCurrentAgencyAdmin();
        Role role = agencyAdmin.getRole();

        if (role == null || role.getPermissions() == null) {
            throw new InvalidRequestException("You do not have the required permissions.");
        }

        for (Permission permission : permissions) {
            if (role.hasPermission(permission)) {
                return;
            }
        }

        throw new InvalidRequestException("You do not have one of the required permissions.");
    }

    public void requireIfCurrentUserIsAgencyAdmin(Permission permission) {
        User currentUser;

        try {
            currentUser = currentUserService.getCurrentUser();
        } catch (RuntimeException ex) {
            return;
        }

        if (currentUser instanceof AgencyAdmin agencyAdmin) {
            Role role = agencyAdmin.getRole();

            if (role == null || role.getPermissions() == null || !role.hasPermission(permission)) {
                throw new InvalidRequestException("You do not have permission: " + permission);
            }
        }
    }
}
