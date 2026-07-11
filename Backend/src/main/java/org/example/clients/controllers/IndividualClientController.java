package org.example.clients.controllers;

import org.example.clients.dtos.IndividualClientCreateDTO;
import org.example.clients.dtos.IndividualClientDTO;
import org.example.clients.services.IndividualClientService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients/individual-clients")
public class IndividualClientController {

    private final IndividualClientService individualClientService;

    public IndividualClientController(IndividualClientService individualClientService) {
        this.individualClientService = individualClientService;
    }

    @GetMapping("/get-all-individual-clients")
    public ResponseEntity<List<IndividualClientDTO>> getAllIndividualClients() {
        return ResponseEntity.ok(individualClientService.getAllIndividualClients());
    }

    @GetMapping("/get-individual-client/{id}")
    public ResponseEntity<IndividualClientDTO> getIndividualClientById(@PathVariable Long id) {
        return ResponseEntity.ok(individualClientService.getIndividualClientById(id));
    }

    @PostMapping("/create-individual-client")
    public ResponseEntity<IndividualClientDTO> createIndividualClient(
            @RequestBody IndividualClientCreateDTO createDTO) {
        IndividualClientDTO createdClient = individualClientService.createIndividualClient(createDTO);
        return new ResponseEntity<>(createdClient, HttpStatus.CREATED);
    }

    @PutMapping("/update-individual-client/{id}")
    public ResponseEntity<IndividualClientDTO> updateIndividualClient(
            @PathVariable Long id,
            @RequestBody IndividualClientCreateDTO updateDTO) {
        return ResponseEntity.ok(individualClientService.updateIndividualClient(id, updateDTO));
    }

    @DeleteMapping("/delete-individual-client/{id}")
    public ResponseEntity<Void> deleteIndividualClient(@PathVariable Long id) {
        individualClientService.deleteIndividualClient(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<IndividualClientDTO>> searchIndividualClientsByName(
            @RequestParam(required = false) String name
    ) {
        if (name == null || name.isBlank()) {
            return ResponseEntity.ok(individualClientService.getAllIndividualClients());
        } else {
            return ResponseEntity.ok(individualClientService.searchIndividualClientsByName(name));
        }
    }

    @PutMapping("/{clientId}/add-employee/{employeeId}")
    public ResponseEntity<IndividualClientDTO> addEmployeeToIndividualClient(
            @PathVariable Long clientId,
            @PathVariable Long employeeId) {

        return ResponseEntity.ok(
                individualClientService.addEmployeeToIndividualClient(clientId, employeeId)
        );
    }

    @DeleteMapping("/{clientId}/remove-employee/{employeeId}")
    public ResponseEntity<IndividualClientDTO> removeEmployeeFromIndividualClient(
            @PathVariable Long clientId,
            @PathVariable Long employeeId) {

        return ResponseEntity.ok(
                individualClientService.removeEmployeeFromIndividualClient(clientId, employeeId)
        );
    }

    @PutMapping("/{clientId}/add-agency/{agencyId}")
    public ResponseEntity<IndividualClientDTO> addAgencyToIndividualClient(
            @PathVariable Long clientId,
            @PathVariable Long agencyId) {

        return ResponseEntity.ok(
                individualClientService.addAgencyToIndividualClient(clientId, agencyId)
        );
    }

    @DeleteMapping("/{clientId}/remove-agency/{agencyId}")
    public ResponseEntity<IndividualClientDTO> removeAgencyFromIndividualClient(
            @PathVariable Long clientId,
            @PathVariable Long agencyId) {

        return ResponseEntity.ok(
                individualClientService.removeAgencyFromIndividualClient(clientId, agencyId)
        );
    }

    @PutMapping("/{clientId}/add-shift/{shiftId}")
    public ResponseEntity<IndividualClientDTO> addShiftToIndividualClient(
            @PathVariable Long clientId,
            @PathVariable Long shiftId) {

        return ResponseEntity.ok(
                individualClientService.addShiftToIndividualClient(clientId, shiftId)
        );
    }

    @DeleteMapping("/{clientId}/remove-shift/{shiftId}")
    public ResponseEntity<IndividualClientDTO> removeShiftFromIndividualClient(
            @PathVariable Long clientId,
            @PathVariable Long shiftId) {

        return ResponseEntity.ok(
                individualClientService.removeShiftFromIndividualClient(clientId, shiftId)
        );
    }
}