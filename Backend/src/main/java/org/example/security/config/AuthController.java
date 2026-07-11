package org.example.security.config;

import jakarta.validation.Valid;
import org.example.clients.entities.CompanyClient;
import org.example.clients.entities.IndividualClient;
import org.example.roles.enums.Permission;
import org.example.security.dtos.AuthResponseDTO;
import org.example.security.dtos.LoginRequestDTO;
import org.example.security.jwt.JwtService;
import org.example.users.entities.AgencyAdmin;
import org.example.users.entities.ClientUser;
import org.example.users.entities.Employee;
import org.example.users.entities.User;
import org.example.users.repositories.UserRepository;
import org.example.users.services.CustomUserDetailsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService customUserDetailsService;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    public AuthController(AuthenticationManager authenticationManager,
                          CustomUserDetailsService customUserDetailsService,
                          JwtService jwtService,
                          UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.customUserDetailsService = customUserDetailsService;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        UserDetails userDetails =
                customUserDetailsService.loadUserByUsername(request.getEmail());

        String token = jwtService.generateToken(userDetails);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found after authentication."));

        Long agencyId = null;
        String agencyName = null;
        Long clientId = null;
        String clientName = null;
        Long agencyAdminRoleId = null;
        String agencyAdminRoleName = null;
        Set<Permission> permissions = new HashSet<>();
        Boolean clientSuperAdmin = null;
        String clientType = null;

        if (user instanceof AgencyAdmin agencyAdmin && agencyAdmin.getAgency() != null) {
            agencyId = agencyAdmin.getAgency().getAgencyId();
            agencyName = agencyAdmin.getAgency().getName();

            if (agencyAdmin.getRole() != null) {
                agencyAdminRoleId = agencyAdmin.getRole().getRoleId();
                agencyAdminRoleName = agencyAdmin.getRole().getName();

                if (agencyAdmin.getRole().getPermissions() != null) {
                    permissions = new HashSet<>(agencyAdmin.getRole().getPermissions());
                }
            }
        }

        if (user instanceof ClientUser clientUser && clientUser.getClient() != null) {
            clientId = clientUser.getClient().getClientId();
            clientName = clientUser.getClient().getName();
            clientSuperAdmin = clientUser.isSuperAdmin();

            if (clientUser.getClient() instanceof CompanyClient) {
                clientType = "COMPANY";
            } else if (clientUser.getClient() instanceof IndividualClient) {
                clientType = "INDIVIDUAL";
            }
        }

        String roleName = getRoleName(user);

        AuthResponseDTO response = new AuthResponseDTO(
                token,
                user.getUserId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                roleName,
                user.getProfilePictureUrl(),
                user.getProfilePictureFilename(),
                user.getProfilePictureContentType(),
                agencyId,
                agencyName,
                clientId,
                clientName,
                agencyAdminRoleId,
                agencyAdminRoleName,
                permissions,
                clientSuperAdmin,
                clientType
        );

        return ResponseEntity.ok(response);
    }

    private String getRoleName(User user) {
        if (user instanceof AgencyAdmin) {
            return "AGENCY_ADMIN";
        }

        if (user instanceof Employee) {
            return "EMPLOYEE";
        }

        if (user instanceof ClientUser) {
            return "CLIENT";
        }

        return "UNKNOWN";
    }
}