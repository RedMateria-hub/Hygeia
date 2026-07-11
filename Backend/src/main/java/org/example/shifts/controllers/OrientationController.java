package org.example.shifts.controllers;

import jakarta.validation.Valid;
import org.example.shifts.dtos.OrientationCreateDTO;
import org.example.shifts.dtos.OrientationDTO;
import org.example.shifts.services.OrientationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shifts/orientations")
public class OrientationController {

    private final OrientationService orientationService;

    public OrientationController(OrientationService orientationService) {
        this.orientationService = orientationService;
    }

    @GetMapping("/get-all-orientations")
    public ResponseEntity<List<OrientationDTO>> getAllOrientations() {
        return ResponseEntity.ok(orientationService.getAllOrientations());
    }

    @GetMapping("/get-orientation/{id}")
    public ResponseEntity<OrientationDTO> getOrientationById(@PathVariable Long id) {
        return ResponseEntity.ok(orientationService.getOrientationById(id));
    }

    @PostMapping("/create-orientation")
    public ResponseEntity<OrientationDTO> createOrientation(@Valid @RequestBody OrientationCreateDTO dto) {
        OrientationDTO createdOrientation = orientationService.createOrientation(dto);
        return new ResponseEntity<>(createdOrientation, HttpStatus.CREATED);
    }

    @PutMapping("/update-orientation/{id}")
    public ResponseEntity<OrientationDTO> updateOrientation(@PathVariable Long id,
                                                            @Valid @RequestBody OrientationCreateDTO dto) {
        return ResponseEntity.ok(orientationService.updateOrientation(id, dto));
    }

    @DeleteMapping("/delete-orientation/{id}")
    public ResponseEntity<Void> deleteOrientation(@PathVariable Long id) {
        orientationService.deleteOrientation(id);
        return ResponseEntity.noContent().build();
    }
}
