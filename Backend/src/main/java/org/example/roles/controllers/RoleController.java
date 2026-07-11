package org.example.roles.controllers;

import jakarta.validation.Valid;
import org.example.roles.dtos.RoleCreateDTO;
import org.example.roles.dtos.RoleDTO;
import org.example.roles.enums.Permission;
import org.example.roles.services.RoleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping("/get-all-roles")
    public ResponseEntity<List<RoleDTO>> getAllRoles() {
        return ResponseEntity.ok(roleService.getAllRoles());
    }

    @GetMapping("/get-role/{id}")
    public ResponseEntity<RoleDTO> getRoleById(@PathVariable Long id) {
        return ResponseEntity.ok(roleService.getRoleById(id));
    }

    @PostMapping("/create-role")
    public ResponseEntity<RoleDTO> createRole(@Valid @RequestBody RoleCreateDTO dto) {
        RoleDTO createdRole = roleService.createRole(dto);
        return new ResponseEntity<>(createdRole, HttpStatus.CREATED);
    }

    @PutMapping("/update-role/{id}")
    public ResponseEntity<RoleDTO> updateRole(@PathVariable Long id, @Valid @RequestBody RoleCreateDTO dto) {
        return ResponseEntity.ok(roleService.updateRole(id, dto));
    }

    @DeleteMapping("/delete-role/{id}")
    public ResponseEntity<Void> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{roleId}/add-permission")
    public ResponseEntity<RoleDTO> addPermissionToRole(
            @PathVariable Long roleId,
            @RequestParam Permission permission
    ) {
        RoleDTO updatedRole = roleService.addPermissionToRole(roleId, permission);
        return ResponseEntity.ok(updatedRole);
    }

    @PatchMapping("/{roleId}/remove-permission")
    public ResponseEntity<RoleDTO> removePermissionFromRole(
            @PathVariable Long roleId,
            @RequestParam Permission permission
    ) {
        RoleDTO updatedRole = roleService.removePermissionFromRole(roleId, permission);
        return ResponseEntity.ok(updatedRole);
    }
}