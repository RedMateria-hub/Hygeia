package org.example.clients.controllers;

import org.example.clients.dtos.CompanyClientCreateDTO;
import org.example.clients.dtos.CompanyClientDTO;
import org.example.clients.services.CompanyClientService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients/company-clients")
public class CompanyClientController {

    private final CompanyClientService companyClientService;

    public CompanyClientController(CompanyClientService companyClientService) {
        this.companyClientService = companyClientService;
    }

    @PostMapping("/create-company-client")
    public ResponseEntity<CompanyClientDTO> createCompanyClient(
            @RequestBody CompanyClientCreateDTO createDTO) {

        CompanyClientDTO createdClient = companyClientService.createCompanyClient(createDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdClient);
    }

    @GetMapping("/get-company-client/{id}")
    public ResponseEntity<CompanyClientDTO> getCompanyClientById(@PathVariable Long id) {
        CompanyClientDTO companyClient = companyClientService.getCompanyClientById(id);
        return ResponseEntity.ok(companyClient);
    }

    @GetMapping("/get-all-company-clients")
    public ResponseEntity<List<CompanyClientDTO>> getAllCompanyClients() {
        List<CompanyClientDTO> companyClients = companyClientService.getAllCompanyClients();
        return ResponseEntity.ok(companyClients);
    }

    @PutMapping("/update-company-client/{id}")
    public ResponseEntity<CompanyClientDTO> updateCompanyClient(
            @PathVariable Long id,
            @RequestBody CompanyClientCreateDTO updateDTO) {

        CompanyClientDTO updatedClient = companyClientService.updateCompanyClient(id, updateDTO);
        return ResponseEntity.ok(updatedClient);
    }

    @DeleteMapping("/delete-company-client/{id}")
    public ResponseEntity<Void> deleteCompanyClient(@PathVariable Long id) {
        companyClientService.deleteCompanyClient(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<CompanyClientDTO>> searchCompanyClientsByName(
            @RequestParam(required = false) String name
    ) {
        if (name == null || name.isBlank()) {
            return ResponseEntity.ok(companyClientService.getAllCompanyClients());
        } else {
            return ResponseEntity.ok(companyClientService.searchCompanyClientsByName(name));
        }
    }

    @PostMapping("/{clientId}/add-employee/{employeeId}")
    public ResponseEntity<CompanyClientDTO> addEmployeeToCompanyClient(
            @PathVariable Long clientId,
            @PathVariable Long employeeId) {

        CompanyClientDTO updatedClient =
                companyClientService.addEmployeeToCompanyClient(clientId, employeeId);

        return ResponseEntity.ok(updatedClient);
    }

    @DeleteMapping("/{clientId}/rempve-employee/{employeeId}")
    public ResponseEntity<CompanyClientDTO> removeEmployeeFromCompanyClient(
            @PathVariable Long clientId,
            @PathVariable Long employeeId) {

        CompanyClientDTO updatedClient =
                companyClientService.removeEmployeeFromCompanyClient(clientId, employeeId);

        return ResponseEntity.ok(updatedClient);
    }

    @PostMapping("/{clientId}/add-agency/{agencyId}")
    public ResponseEntity<CompanyClientDTO> addAgencyToCompanyClient(
            @PathVariable Long clientId,
            @PathVariable Long agencyId) {

        CompanyClientDTO updatedClient =
                companyClientService.addAgencyToCompanyClient(clientId, agencyId);

        return ResponseEntity.ok(updatedClient);
    }

    @DeleteMapping("/{clientId}/remove-agency/{agencyId}")
    public ResponseEntity<CompanyClientDTO> removeAgencyFromCompanyClient(
            @PathVariable Long clientId,
            @PathVariable Long agencyId) {

        CompanyClientDTO updatedClient =
                companyClientService.removeAgencyFromCompanyClient(clientId, agencyId);

        return ResponseEntity.ok(updatedClient);
    }

    @PostMapping("/{clientId}/add-shift/{shiftId}")
    public ResponseEntity<CompanyClientDTO> addShiftToCompanyClient(
            @PathVariable Long clientId,
            @PathVariable Long shiftId) {

        CompanyClientDTO updatedClient =
                companyClientService.addShiftToCompanyClient(clientId, shiftId);

        return ResponseEntity.ok(updatedClient);
    }

    @DeleteMapping("/{clientId}/remove-shift/{shiftId}")
    public ResponseEntity<CompanyClientDTO> removeShiftFromCompanyClient(
            @PathVariable Long clientId,
            @PathVariable Long shiftId) {

        CompanyClientDTO updatedClient =
                companyClientService.removeShiftFromCompanyClient(clientId, shiftId);

        return ResponseEntity.ok(updatedClient);
    }
}