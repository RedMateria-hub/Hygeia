package org.example.users.controllers;

import jakarta.validation.Valid;
import org.example.users.dtos.EmployeeCreateDTO;
import org.example.users.dtos.EmployeeDTO;
import org.example.users.dtos.ResetPasswordDTO;
import org.example.users.services.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/get-all-employees")
    public ResponseEntity<List<EmployeeDTO>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    @GetMapping("/get-employee/{id}")
    public ResponseEntity<EmployeeDTO> getEmployeeById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    @PostMapping("/create-employee")
    public ResponseEntity<EmployeeDTO> createEmployee(@Valid @RequestBody EmployeeCreateDTO dto) {
        EmployeeDTO createdEmployee = employeeService.createEmployee(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdEmployee);
    }

    @PutMapping("/update-employee/{id}")
    public ResponseEntity<EmployeeDTO> updateEmployee(@PathVariable Long id, @RequestBody EmployeeDTO dto) {
        return ResponseEntity.ok(employeeService.updateEmployee(id, dto));
    }

    @DeleteMapping("/delete-employee/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{employeeId}/add-shift/{shiftId}")
    public ResponseEntity<EmployeeDTO> addShiftToEmployee(@PathVariable Long employeeId,
                                                          @PathVariable Long shiftId) {
        EmployeeDTO updatedEmployee = employeeService.addShiftToEmployee(employeeId, shiftId);
        return ResponseEntity.ok(updatedEmployee);
    }

    @DeleteMapping("/{employeeId}/remove-shift/{shiftId}")
    public ResponseEntity<EmployeeDTO> removeShiftFromEmployee(@PathVariable Long employeeId,
                                                               @PathVariable Long shiftId) {
        EmployeeDTO updatedEmployee = employeeService.removeShiftFromEmployee(employeeId, shiftId);
        return ResponseEntity.ok(updatedEmployee);
    }

    @PostMapping("/{employeeId}/add-client/{clientId}")
    public ResponseEntity<EmployeeDTO> addClientToEmployee(@PathVariable Long employeeId,
                                                           @PathVariable Long clientId) {
        return ResponseEntity.ok(employeeService.addClientToEmployee(employeeId, clientId));
    }

    @DeleteMapping("/{employeeId}/remove-client/{clientId}")
    public ResponseEntity<EmployeeDTO> removeClientFromEmployee(@PathVariable Long employeeId,
                                                                @PathVariable Long clientId) {
        return ResponseEntity.ok(employeeService.removeClientFromEmployee(employeeId, clientId));
    }

    @PostMapping("/{employeeId}/add-agency/{agencyId}")
    public ResponseEntity<EmployeeDTO> addAgencyToEmployee(@PathVariable Long employeeId,
                                                           @PathVariable Long agencyId) {
        return ResponseEntity.ok(employeeService.addAgencyToEmployee(employeeId, agencyId));
    }

    @DeleteMapping("/{employeeId}/remove-agency/{agencyId}")
    public ResponseEntity<EmployeeDTO> removeAgencyFromEmployee(@PathVariable Long employeeId,
                                                                @PathVariable Long agencyId) {
        return ResponseEntity.ok(employeeService.removeAgencyFromEmployee(employeeId, agencyId));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody ResetPasswordDTO request) {
        employeeService.resetPassword(request.getUserId(), request.getNewPassword());
        return ResponseEntity.ok("Password reset successful");
    }
}
