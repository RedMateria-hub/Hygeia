package org.example.users.controllers;

import jakarta.validation.Valid;
import org.example.users.dtos.AgencyAdminCreateDTO;
import org.example.users.dtos.AgencyAdminDTO;
import org.example.users.dtos.ResetPasswordDTO;
import org.example.users.services.AgencyAdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/agency-admins")
public class AgencyAdminController {

    private final AgencyAdminService agencyAdminService;

    public AgencyAdminController(AgencyAdminService agencyAdminService) {
        this.agencyAdminService = agencyAdminService;
    }

    @GetMapping("/get-all-agency-admins")
    public ResponseEntity<List<AgencyAdminDTO>> getAllAgencyAdmins() {
        return ResponseEntity.ok(agencyAdminService.getAllAgencyAdmins());
    }

    @GetMapping("/my-agency-conversation-recipients")
    public ResponseEntity<List<AgencyAdminDTO>> getAgencyAdminsForCurrentAgencyConversations() {
        return ResponseEntity.ok(agencyAdminService.getAgencyAdminsForCurrentAgencyConversations());
    }

    @GetMapping("/get-agency-admin/{id}")
    public ResponseEntity<AgencyAdminDTO> getAgencyAdminById(@PathVariable Long id) {
        return ResponseEntity.ok(agencyAdminService.getAgencyAdminById(id));
    }

    @PostMapping("/create-agency-admin")
    public ResponseEntity<AgencyAdminDTO> createAgencyAdmin(@Valid @RequestBody AgencyAdminCreateDTO dto) {
        AgencyAdminDTO createdAgencyAdmin = agencyAdminService.createAgencyAdmin(dto);
        return new ResponseEntity<>(createdAgencyAdmin, HttpStatus.CREATED);
    }

    @PutMapping("/update-agency-admin/{id}")
    public ResponseEntity<AgencyAdminDTO> updateAgencyAdmin(@PathVariable Long id,
                                                            @RequestBody AgencyAdminDTO dto) {
        return ResponseEntity.ok(agencyAdminService.updateAgencyAdmin(id, dto));
    }

    @DeleteMapping("/delete-agency-admin/{id}")
    public ResponseEntity<Void> deleteAgencyAdmin(@PathVariable Long id) {
        agencyAdminService.deleteAgencyAdmin(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody ResetPasswordDTO request) {
        agencyAdminService.resetPassword(request.getUserId(), request.getNewPassword());
        return ResponseEntity.ok("Password reset successful");
    }
}
