package org.example.shifts.controllers;

import jakarta.validation.Valid;
import org.example.shifts.dtos.ShiftCreateDTO;
import org.example.shifts.dtos.ShiftDTO;
import org.example.shifts.dtos.ShiftStatusUpdateDTO;
import org.example.shifts.services.ShiftService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shifts/regular-shifts")
public class ShiftController {

    private final ShiftService shiftService;

    public ShiftController(ShiftService shiftService) {
        this.shiftService = shiftService;
    }

    @GetMapping("/get-all-shifts")
    public ResponseEntity<List<ShiftDTO>> getAllShifts() {
        return ResponseEntity.ok(shiftService.getAllShifts());
    }

    @GetMapping("/get-shift/{id}")
    public ResponseEntity<ShiftDTO> getShiftById(@PathVariable Long id) {
        return ResponseEntity.ok(shiftService.getShiftById(id));
    }

    @PostMapping("/create-shift")
    public ResponseEntity<ShiftDTO> createShift(@Valid @RequestBody ShiftCreateDTO dto) {
        ShiftDTO createdShift = shiftService.createShift(dto);
        return new ResponseEntity<>(createdShift, HttpStatus.CREATED);
    }

    @PutMapping("/update-shift/{id}")
    public ResponseEntity<ShiftDTO> updateShift(@PathVariable Long id,
                                                @Valid @RequestBody ShiftCreateDTO dto) {
        return ResponseEntity.ok(shiftService.updateShift(id, dto));
    }

    @DeleteMapping("/delete-shift/{id}")
    public ResponseEntity<Void> deleteShift(@PathVariable Long id) {
        shiftService.deleteShift(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ShiftDTO> updateShiftStatus(
            @PathVariable Long id,
            @RequestBody ShiftStatusUpdateDTO dto) {

        ShiftDTO updated = shiftService.updateShiftStatus(id, dto.getShiftStatus());
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{shiftId}/assign-employee/{employeeId}")
    public ResponseEntity<ShiftDTO> assignEmployeeToShift(
            @PathVariable Long shiftId,
            @PathVariable Long employeeId
    ) {
        ShiftDTO updatedShift = shiftService.assignEmployeeToShift(shiftId, employeeId);
        return ResponseEntity.ok(updatedShift);
    }
}