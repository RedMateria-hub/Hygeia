package org.example.users.controllers;

import org.example.users.dtos.UserDTO;
import org.example.users.services.UserProfilePictureService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users/profile-picture")
public class UserProfilePictureController {

    private final UserProfilePictureService userProfilePictureService;

    public UserProfilePictureController(UserProfilePictureService userProfilePictureService) {
        this.userProfilePictureService = userProfilePictureService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserDTO> getMyProfile() {
        return ResponseEntity.ok(userProfilePictureService.getMyProfile());
    }

    @PostMapping("/me")
    public ResponseEntity<UserDTO> uploadMyProfilePicture(@RequestParam("files") MultipartFile file) {
        return ResponseEntity.ok(userProfilePictureService.uploadMyProfilePicture(file));
    }

    @DeleteMapping("/me")
    public ResponseEntity<UserDTO> removeMyProfilePicture() {
        return ResponseEntity.ok(userProfilePictureService.removeMyProfilePicture());
    }
}
