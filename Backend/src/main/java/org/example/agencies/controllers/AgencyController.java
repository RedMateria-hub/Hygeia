package org.example.agencies.controllers;

import jakarta.validation.Valid;
import org.example.agencies.dtos.*;
import org.example.agencies.services.AgencyService;
import org.example.clients.dtos.ClientDTO;
import org.example.users.dtos.EmployeeDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agencies")
public class AgencyController {

    private final AgencyService agencyService;

    public AgencyController(AgencyService agencyService) {
        this.agencyService = agencyService;
    }

    @PostMapping("/create-agency")
    public ResponseEntity<AgencyDTO> createAgency(@Valid @RequestBody AgencyCreateDTO dto) {
        AgencyDTO createdAgency = agencyService.createAgency(dto);
        return new ResponseEntity<>(createdAgency, HttpStatus.CREATED);
    }

    @GetMapping("/get-agency/{agencyId}")
    public ResponseEntity<AgencyDTO> getAgencyById(@PathVariable Long agencyId) {
        AgencyDTO agency = agencyService.getAgencyById(agencyId);
        return ResponseEntity.ok(agency);
    }

    @GetMapping("/get-all-agencies")
    public ResponseEntity<List<AgencyDTO>> getAllAgencies() {
        List<AgencyDTO> agencies = agencyService.getAllAgencies();
        return ResponseEntity.ok(agencies);
    }

    @PutMapping("/update-agency/{agencyId}")
    public ResponseEntity<AgencyDTO> updateAgency(
            @PathVariable Long agencyId,
            @Valid @RequestBody AgencyCreateDTO dto
    ) {
        AgencyDTO updatedAgency = agencyService.updateAgency(agencyId, dto);
        return ResponseEntity.ok(updatedAgency);
    }

    @DeleteMapping("/delete-agency/{agencyId}")
    public ResponseEntity<Void> deleteAgency(@PathVariable Long agencyId) {
        agencyService.deleteAgency(agencyId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<AgencyDTO>> searchAgenciesByName(
            @RequestParam(required = false) String name
    ) {
        if (name == null || name.isBlank()) {
            return ResponseEntity.ok(agencyService.getAllAgencies());
        }

        return ResponseEntity.ok(agencyService.searchAgenciesByName(name));
    }

    @PutMapping("/{agencyId}/add-agent/{agentId}")
    public ResponseEntity<AgencyDTO> addAgentToAgency(
            @PathVariable Long agencyId,
            @PathVariable Long agentId
    ) {
        AgencyDTO updatedAgency = agencyService.addAgentToAgency(agencyId, agentId);
        return ResponseEntity.ok(updatedAgency);
    }

    @DeleteMapping("/{agencyId}/remove-agent/{agentId}")
    public ResponseEntity<AgencyDTO> removeAgentFromAgency(
            @PathVariable Long agencyId,
            @PathVariable Long agentId
    ) {
        AgencyDTO updatedAgency = agencyService.removeAgentFromAgency(agencyId, agentId);
        return ResponseEntity.ok(updatedAgency);
    }

    @PutMapping("/{agencyId}/add-employee/{employeeId}")
    public ResponseEntity<AgencyDTO> addEmployeeToAgency(
            @PathVariable Long agencyId,
            @PathVariable Long employeeId
    ) {
        AgencyDTO updatedAgency = agencyService.addEmployeeToAgency(agencyId, employeeId);
        return ResponseEntity.ok(updatedAgency);
    }

    @DeleteMapping("/{agencyId}/remove-employee/{employeeId}")
    public ResponseEntity<AgencyDTO> removeEmployeeFromAgency(
            @PathVariable Long agencyId,
            @PathVariable Long employeeId
    ) {
        AgencyDTO updatedAgency = agencyService.removeEmployeeFromAgency(agencyId, employeeId);
        return ResponseEntity.ok(updatedAgency);
    }

    @PutMapping("/{agencyId}/add-client/{clientId}")
    public ResponseEntity<AgencyDTO> addClientToAgency(
            @PathVariable Long agencyId,
            @PathVariable Long clientId
    ) {
        AgencyDTO updatedAgency = agencyService.addClientToAgency(agencyId, clientId);
        return ResponseEntity.ok(updatedAgency);
    }

    @DeleteMapping("/{agencyId}/remove-client/{clientId}")
    public ResponseEntity<AgencyDTO> removeClientFromAgency(
            @PathVariable Long agencyId,
            @PathVariable Long clientId
    ) {
        AgencyDTO updatedAgency = agencyService.removeClientFromAgency(agencyId, clientId);
        return ResponseEntity.ok(updatedAgency);
    }

    @GetMapping("/{agencyId}/employees")
    public ResponseEntity<List<EmployeeDTO>> getEmployeesByAgency(@PathVariable Long agencyId) {
        return ResponseEntity.ok(agencyService.getEmployeesByAgencyId(agencyId));
    }

    @GetMapping("/{agencyId}/clients")
    public ResponseEntity<List<ClientDTO>> getClientsByAgency(@PathVariable Long agencyId) {
        return ResponseEntity.ok(agencyService.getClientsByAgencyId(agencyId));
    }

    @GetMapping("/search-employees")
    public ResponseEntity<List<EmployeeDTO>> searchEmployees(@RequestParam String query) {
        return ResponseEntity.ok(agencyService.searchEmployees(query));
    }

    @GetMapping("/search-clients")
    public ResponseEntity<List<ClientDTO>> searchClients(@RequestParam String query) {
        return ResponseEntity.ok(agencyService.searchClients(query));
    }
}