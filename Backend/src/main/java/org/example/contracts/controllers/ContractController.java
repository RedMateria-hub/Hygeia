package org.example.contracts.controllers;

import jakarta.validation.Valid;
import org.example.contracts.dtos.ContractCreateDTO;
import org.example.contracts.dtos.ContractDTO;
import org.example.contracts.services.ContractService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contracts")
public class ContractController {

    private final ContractService contractService;

    public ContractController(ContractService contractService) {
        this.contractService = contractService;
    }

    @GetMapping("/get-all-contracts")
    public ResponseEntity<List<ContractDTO>> getAllContracts() {
        return ResponseEntity.ok(contractService.getAllContracts());
    }


    @GetMapping("/employee/my-contracts")
    public ResponseEntity<List<ContractDTO>> getCurrentEmployeeContracts() {
        return ResponseEntity.ok(contractService.getContractsForCurrentEmployee());
    }

    @GetMapping("/get-contract/{id}")
    public ResponseEntity<ContractDTO> getContractById(@PathVariable("id") Long contractId) {
        return ResponseEntity.ok(contractService.getContractById(contractId));
    }

    @PostMapping("/create-contract")
    public ResponseEntity<ContractDTO> createContract(@Valid @RequestBody ContractCreateDTO dto) {
        ContractDTO createdContract = contractService.createContract(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdContract);
    }

    @PutMapping("/update-contract/{id}")
    public ResponseEntity<ContractDTO> updateContract(@PathVariable("id") Long contractId,
                                                      @Valid @RequestBody ContractCreateDTO dto) {
        return ResponseEntity.ok(contractService.updateContract(contractId, dto));
    }

    @PatchMapping("/set-contract-active-status/{id}/active")
    public ResponseEntity<ContractDTO> setContractActiveStatus(@PathVariable("id") Long contractId,
                                                               @RequestParam boolean active) {
        return ResponseEntity.ok(contractService.setContractActiveStatus(contractId, active));
    }

    @DeleteMapping("/delete-contract/{id}")
    public ResponseEntity<Void> deleteContract(@PathVariable("id") Long contractId) {
        contractService.deleteContract(contractId);
        return ResponseEntity.noContent().build();
    }
}
