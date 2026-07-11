package org.example.users.controllers;


import jakarta.validation.Valid;
import org.example.users.dtos.ClientUserCreateDTO;
import org.example.users.dtos.ClientUserDTO;
import org.example.users.dtos.ResetPasswordDTO;
import org.example.users.services.ClientUserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/client-users")
public class ClientUserController {

    private final ClientUserService clientUserService;

    public ClientUserController(ClientUserService clientUserService) {
        this.clientUserService = clientUserService;
    }

    @GetMapping("/get-all-client-users")
    public ResponseEntity<List<ClientUserDTO>> getAllClientUsers() {
        return ResponseEntity.ok(clientUserService.getAllClientUsers());
    }

    @GetMapping("/get-client-user/{id}")
    public ResponseEntity<ClientUserDTO> getClientUserById(@PathVariable Long id) {
        return ResponseEntity.ok(clientUserService.getClientUserById(id));
    }

    @PostMapping("/create-client-user")
    public ResponseEntity<ClientUserDTO> createClientUser(@Valid @RequestBody ClientUserCreateDTO dto) {
        ClientUserDTO createdClientUser = clientUserService.createClientUser(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdClientUser);
    }

    @PutMapping("/update-client-user/{id}")
    public ResponseEntity<ClientUserDTO> updateClientUser(@PathVariable Long id,
                                                          @RequestBody ClientUserDTO dto) {
        return ResponseEntity.ok(clientUserService.updateClientUser(id, dto));
    }

    @DeleteMapping("/delete-client-user/{id}")
    public ResponseEntity<Void> deleteClientUser(@PathVariable Long id) {
        clientUserService.deleteClientUser(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody ResetPasswordDTO request) {
        clientUserService.resetPassword(request.getUserId(), request.getNewPassword());
        return ResponseEntity.ok("Password reset successful");
    }

    @GetMapping("/get-by-client/{clientId}")
    public ResponseEntity<List<ClientUserDTO>> getClientUsersByClientId(@PathVariable Long clientId) {
        return ResponseEntity.ok(clientUserService.getClientUsersByClientId(clientId));
    }
}
