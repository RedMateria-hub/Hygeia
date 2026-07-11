package org.example.users.services;

import org.example.agencies.entities.Agency;
import org.example.agencies.repositories.AgencyRepository;
import org.example.common.FileStorageService;
import org.example.exceptions.InvalidRequestException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.roles.entities.Role;
import org.example.roles.repositories.RoleRepository;
import org.example.roles.enums.Permission;
import org.example.roles.services.PermissionService;
import org.example.users.dtos.AgencyAdminCreateDTO;
import org.example.users.dtos.AgencyAdminDTO;
import org.example.users.entities.AgencyAdmin;
import org.example.users.mappers.AgencyAdminMapper;
import org.example.users.repositories.AgencyAdminRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AgencyAdminService {

    private final AgencyAdminRepository agencyAdminRepository;
    private final AgencyRepository agencyRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;
    private final CurrentUserService currentUserService;
    private final PermissionService permissionService;

    public AgencyAdminService(AgencyAdminRepository agencyAdminRepository,
                              AgencyRepository agencyRepository,
                              RoleRepository roleRepository,
                              PasswordEncoder passwordEncoder,
                              FileStorageService fileStorageService,
                              CurrentUserService currentUserService,
                              PermissionService permissionService) {
        this.agencyAdminRepository = agencyAdminRepository;
        this.agencyRepository = agencyRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.fileStorageService = fileStorageService;
        this.currentUserService = currentUserService;
        this.permissionService = permissionService;
    }

    public List<AgencyAdminDTO> getAllAgencyAdmins() {
        permissionService.require(Permission.MANAGE_ADMINS);
        Long currentAgencyId = currentUserService.getCurrentAgencyId();

        return agencyAdminRepository.findAll()
                .stream()
                .filter(agencyAdmin -> agencyAdminBelongsToAgency(agencyAdmin, currentAgencyId))
                .map(AgencyAdminMapper::toDTO)
                .collect(Collectors.toList());
    }


    public List<AgencyAdminDTO> getAgencyAdminsForCurrentAgencyConversations() {
        permissionService.require(Permission.VIEW_CONVERSATIONS);
        Long currentAgencyId = currentUserService.getCurrentAgencyId();
        Long currentUserId = currentUserService.getCurrentUserId();

        return agencyAdminRepository.findAll()
                .stream()
                .filter(agencyAdmin -> agencyAdminBelongsToAgency(agencyAdmin, currentAgencyId))
                .filter(agencyAdmin -> !agencyAdmin.getUserId().equals(currentUserId))
                .map(AgencyAdminMapper::toDTO)
                .collect(Collectors.toList());
    }

    public AgencyAdminDTO getAgencyAdminById(Long id) {
        permissionService.require(Permission.MANAGE_ADMINS);
        AgencyAdmin agencyAdmin = agencyAdminRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agency admin not found with id: " + id));

        ensureCurrentAdminCanAccessAgencyAdmin(agencyAdmin);

        return AgencyAdminMapper.toDTO(agencyAdmin);
    }

    @Transactional
    public AgencyAdminDTO createAgencyAdmin(AgencyAdminCreateDTO dto) {
        Agency agency = agencyRepository.findById(dto.getAgencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + dto.getAgencyId()));

        boolean firstAdminForAgency = agency.getAdmins() == null || agency.getAdmins().isEmpty();
        Role role;

        if (firstAdminForAgency) {
            role = getOrCreateSuperAdminRole(agency);
        } else {
            permissionService.require(Permission.MANAGE_ADMINS);

            Long currentAgencyId = currentUserService.getCurrentAgencyId();

            if (!currentAgencyId.equals(dto.getAgencyId())) {
                throw new InvalidRequestException("You can only create admins for your own agency.");
            }

            if (dto.getRoleId() == null) {
                throw new InvalidRequestException("Role ID is required when creating additional agency admins.");
            }

            role = roleRepository.findById(dto.getRoleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + dto.getRoleId()));

            validateRoleBelongsToAgency(role, agency);
        }

        AgencyAdmin agencyAdmin = AgencyAdminMapper.toEntity(dto, agency, role);
        agencyAdmin.setPasswordHash(passwordEncoder.encode(dto.getPassword()));

        AgencyAdmin savedAgencyAdmin = agencyAdminRepository.save(agencyAdmin);
        return AgencyAdminMapper.toDTO(savedAgencyAdmin);
    }

    @Transactional
    public AgencyAdminDTO updateAgencyAdmin(Long id, AgencyAdminDTO dto) {
        permissionService.require(Permission.MANAGE_ADMINS);
        AgencyAdmin existingAgencyAdmin = agencyAdminRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agency admin not found with id: " + id));

        ensureCurrentAdminCanManageAgencyAdmin(existingAgencyAdmin);

        Long currentAgencyId = currentUserService.getCurrentAgencyId();

        if (!currentAgencyId.equals(dto.getAgencyId())) {
            throw new InvalidRequestException("You can only keep agency admins inside your own agency.");
        }

        Agency agency = agencyRepository.findById(dto.getAgencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + dto.getAgencyId()));

        Role role = roleRepository.findById(dto.getRoleId())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + dto.getRoleId()));

        validateRoleBelongsToAgency(role, agency);

        AgencyAdminMapper.updateEntityFromDTO(dto, existingAgencyAdmin, agency, role);

        AgencyAdmin updatedAgencyAdmin = agencyAdminRepository.save(existingAgencyAdmin);
        return AgencyAdminMapper.toDTO(updatedAgencyAdmin);
    }

    @Transactional
    public void deleteAgencyAdmin(Long id) {
        permissionService.require(Permission.MANAGE_ADMINS);
        AgencyAdmin existingAgencyAdmin = agencyAdminRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agency admin not found with id: " + id));

        ensureCurrentAdminCanManageAgencyAdmin(existingAgencyAdmin);

        if (existingAgencyAdmin.getUserId().equals(currentUserService.getCurrentUserId())) {
            throw new InvalidRequestException("You cannot delete your own admin account from here.");
        }

        agencyAdminRepository.delete(existingAgencyAdmin);
    }

    @Transactional
    public void resetPassword(Long agencyAdminId, String newPassword) {
        Long currentUserId = currentUserService.getCurrentUserId();

        if (!currentUserId.equals(agencyAdminId)) {
            throw new InvalidRequestException("You can only reset your own password.");
        }

        AgencyAdmin agencyAdmin = agencyAdminRepository.findById(agencyAdminId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency admin not found with id: " + agencyAdminId));

        agencyAdmin.setPasswordHash(passwordEncoder.encode(newPassword));
        agencyAdminRepository.save(agencyAdmin);
    }

    @Transactional
    public AgencyAdminDTO uploadProfilePicture(Long agencyAdminId, MultipartFile file) {
        AgencyAdmin agencyAdmin = agencyAdminRepository.findById(agencyAdminId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency admin not found with id: " + agencyAdminId));

        ensureCurrentAdminCanAccessAgencyAdmin(agencyAdmin);

        if (file == null || file.isEmpty()) {
            throw new InvalidRequestException("Profile picture cannot be empty.");
        }

        String contentType = file.getContentType();

        if (contentType == null || !contentType.startsWith("image/")) {
            throw new InvalidRequestException("Only image files are allowed.");
        }

        String fileUrl = fileStorageService.storeProfilePicture(file, agencyAdminId);

        agencyAdmin.setProfilePictureUrl(fileUrl);
        agencyAdmin.setProfilePictureFilename(file.getOriginalFilename());
        agencyAdmin.setProfilePictureContentType(contentType);

        AgencyAdmin savedAgencyAdmin = agencyAdminRepository.save(agencyAdmin);

        return AgencyAdminMapper.toDTO(savedAgencyAdmin);
    }

    @Transactional
    public AgencyAdminDTO setAgencyAdminRole(Long agencyAdminId, Long roleId) {
        permissionService.require(Permission.MANAGE_ADMINS);
        AgencyAdmin agencyAdmin = agencyAdminRepository.findById(agencyAdminId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency admin not found with id: " + agencyAdminId));

        ensureCurrentAdminCanManageAgencyAdmin(agencyAdmin);

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + roleId));

        validateRoleBelongsToAgency(role, agencyAdmin.getAgency());

        agencyAdmin.setRole(role);
        AgencyAdmin savedAgencyAdmin = agencyAdminRepository.save(agencyAdmin);

        return AgencyAdminMapper.toDTO(savedAgencyAdmin);
    }


    private Role getOrCreateSuperAdminRole(Agency agency) {
        return roleRepository.findByAgency_AgencyId(agency.getAgencyId())
                .stream()
                .filter(role -> "Super Admin".equalsIgnoreCase(role.getName()))
                .findFirst()
                .orElseGet(() -> {
                    Role superAdminRole = new Role("Super Admin", agency, true);
                    superAdminRole.setPermissions(new HashSet<>(Arrays.asList(Permission.values())));
                    return roleRepository.save(superAdminRole);
                });
    }

    private void validateRoleBelongsToAgency(Role role, Agency agency) {
        if (role.getAgency() == null || agency == null || agency.getAgencyId() == null || role.getAgency().getAgencyId() == null) {
            throw new InvalidRequestException("Role or agency is not properly configured.");
        }

        if (!role.getAgency().getAgencyId().equals(agency.getAgencyId())) {
            throw new InvalidRequestException("Role must belong to the same agency as the agency admin.");
        }
    }

    private void ensureCurrentAdminCanAccessAgencyAdmin(AgencyAdmin agencyAdmin) {
        Long currentAgencyId = currentUserService.getCurrentAgencyId();

        if (!agencyAdminBelongsToAgency(agencyAdmin, currentAgencyId)) {
            throw new InvalidRequestException("You can only access agency admins from your own agency.");
        }
    }

    private void ensureCurrentAdminCanManageAgencyAdmin(AgencyAdmin agencyAdmin) {
        Long currentAgencyId = currentUserService.getCurrentAgencyId();

        if (!agencyAdminBelongsToAgency(agencyAdmin, currentAgencyId)) {
            throw new InvalidRequestException("You can only manage agency admins from your own agency.");
        }
    }

    private boolean agencyAdminBelongsToAgency(AgencyAdmin agencyAdmin, Long agencyId) {
        return agencyAdmin.getAgency() != null &&
                agencyAdmin.getAgency().getAgencyId() != null &&
                agencyAdmin.getAgency().getAgencyId().equals(agencyId);
    }
}
