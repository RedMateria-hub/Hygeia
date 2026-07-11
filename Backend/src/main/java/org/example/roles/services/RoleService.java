package org.example.roles.services;

import org.example.agencies.entities.Agency;
import org.example.agencies.repositories.AgencyRepository;
import org.example.common.FileLogger;
import org.example.exceptions.InvalidRequestException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.roles.dtos.RoleCreateDTO;
import org.example.roles.dtos.RoleDTO;
import org.example.roles.entities.Role;
import org.example.roles.enums.Permission;
import org.example.roles.mappers.RoleMapper;
import org.example.roles.repositories.RoleRepository;
import org.example.users.services.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class RoleService {

    private final RoleRepository roleRepository;
    private final AgencyRepository agencyRepository;
    private final FileLogger fileLogger;
    private final CurrentUserService currentUserService;
    private final PermissionService permissionService;

    public RoleService(RoleRepository roleRepository, AgencyRepository agencyRepository,
                       FileLogger fileLogger, CurrentUserService currentUserService,
                       PermissionService permissionService) {
        this.roleRepository = roleRepository;
        this.agencyRepository = agencyRepository;
        this.fileLogger = fileLogger;
        this.currentUserService = currentUserService;
        this.permissionService = permissionService;
    }

    public List<RoleDTO> getAllRoles() {
        permissionService.require(Permission.MANAGE_ROLES);
        Long currentAgencyId = currentUserService.getCurrentAgencyId();

        return roleRepository.findByAgency_AgencyId(currentAgencyId)
                .stream()
                .map(RoleMapper::toDTO)
                .collect(Collectors.toList());
    }

    public RoleDTO getRoleById(Long roleId) {
        permissionService.require(Permission.MANAGE_ROLES);
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + roleId));

        ensureCurrentAdminBelongsToAgency(role.getAgency().getAgencyId());

        return RoleMapper.toDTO(role);
    }

    @Transactional
    public RoleDTO createRole(RoleCreateDTO dto) {
        permissionService.require(Permission.MANAGE_ROLES);
        Agency agency = agencyRepository.findById(dto.getAgencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + dto.getAgencyId()));

        ensureCurrentAdminBelongsToAgency(dto.getAgencyId());

        Role role = new Role();
        RoleMapper.mapCreateFields(dto, role, agency);

        Role savedRole = roleRepository.save(role);
        return RoleMapper.toDTO(savedRole);
    }

    @Transactional
    public RoleDTO updateRole(Long roleId, RoleCreateDTO dto) {
        permissionService.require(Permission.MANAGE_ROLES);
        Role existingRole = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + roleId));

        Agency agency = agencyRepository.findById(dto.getAgencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + dto.getAgencyId()));

        ensureCurrentAdminBelongsToAgency(existingRole.getAgency().getAgencyId());
        ensureCurrentAdminBelongsToAgency(agency.getAgencyId());

        if (existingRole.isSystemRole()) {
            throw new InvalidRequestException("System roles cannot be updated.");
        }

        RoleMapper.mapCreateFields(dto, existingRole, agency);

        Role updatedRole = roleRepository.save(existingRole);
        return RoleMapper.toDTO(updatedRole);
    }

    @Transactional
    public void deleteRole(Long roleId) {
        permissionService.require(Permission.MANAGE_ROLES);
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + roleId));

        ensureCurrentAdminBelongsToAgency(role.getAgency().getAgencyId());

        if (role.isSystemRole()) {
            throw new InvalidRequestException("System roles cannot be deleted.");
        }

        roleRepository.delete(role);
    }

    @Transactional
    public RoleDTO addPermissionToRole(Long roleId, Permission permission) {
        permissionService.require(Permission.MANAGE_ROLES);
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + roleId));

        if (role.isSystemRole()) {
            throw new InvalidRequestException("System role permissions cannot be changed.");
        }

        if (role.getPermissions().contains(permission)) {
            throw new InvalidRequestException("Role already has permission: " + permission);
        }

        ensureCurrentAdminBelongsToAgency(role.getAgency().getAgencyId());

        role.getPermissions().add(permission);

        Role savedRole = roleRepository.save(role);

        fileLogger.log("role.log", "ADD_PERMISSION_TO_ROLE",
                "Role ID=" + roleId + " Permission=" + permission);

        return RoleMapper.toDTO(savedRole);
    }

    @Transactional
    public RoleDTO removePermissionFromRole(Long roleId, Permission permission) {
        permissionService.require(Permission.MANAGE_ROLES);
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + roleId));

        if (role.isSystemRole()) {
            throw new InvalidRequestException("System role permissions cannot be changed.");
        }

        if (!role.getPermissions().contains(permission)) {
            throw new InvalidRequestException("Role does not have permission: " + permission);
        }

        ensureCurrentAdminBelongsToAgency(role.getAgency().getAgencyId());

        role.getPermissions().remove(permission);

        Role savedRole = roleRepository.save(role);

        fileLogger.log("role.log", "REMOVE_PERMISSION_FROM_ROLE",
                "Role ID=" + roleId + " Permission=" + permission);

        return RoleMapper.toDTO(savedRole);
    }

    private void ensureCurrentAdminBelongsToAgency(Long agencyId) {
        Long currentAdminAgencyId = currentUserService.getCurrentAgencyId();

        if (!currentAdminAgencyId.equals(agencyId)) {
            throw new InvalidRequestException("You can only manage your own agency.");
        }
    }
}
