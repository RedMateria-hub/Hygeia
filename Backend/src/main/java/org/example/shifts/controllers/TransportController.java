package org.example.shifts.controllers;

import jakarta.validation.Valid;
import org.example.shifts.dtos.TransportCreateDTO;
import org.example.shifts.dtos.TransportDTO;
import org.example.shifts.services.TransportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shifts/transports")
public class TransportController {

    private final TransportService transportService;

    public TransportController(TransportService transportService) {
        this.transportService = transportService;
    }

    @PostMapping("/create-transport")
    public ResponseEntity<TransportDTO> createTransport(@Valid @RequestBody TransportCreateDTO dto) {
        TransportDTO createdTransport = transportService.createTransport(dto);
        return new ResponseEntity<>(createdTransport, HttpStatus.CREATED);
    }

    @GetMapping("/get-all-transports")
    public ResponseEntity<List<TransportDTO>> getAllTransports() {
        List<TransportDTO> transports = transportService.getAllTransports();
        return ResponseEntity.ok(transports);
    }

    @GetMapping("/get-transport/{id}")
    public ResponseEntity<TransportDTO> getTransportById(@PathVariable Long id) {
        TransportDTO transport = transportService.getTransportById(id);
        return ResponseEntity.ok(transport);
    }

    @PutMapping("/update-transport/{id}")
    public ResponseEntity<TransportDTO> updateTransport(@PathVariable Long id,
                                                        @Valid @RequestBody TransportCreateDTO dto) {
        TransportDTO updatedTransport = transportService.updateTransport(id, dto);
        return ResponseEntity.ok(updatedTransport);
    }

    @DeleteMapping("/delete-transport/{id}")
    public ResponseEntity<Void> deleteTransport(@PathVariable Long id) {
        transportService.deleteTransport(id);
        return ResponseEntity.noContent().build();
    }
}
