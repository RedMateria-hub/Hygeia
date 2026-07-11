package org.example.users.services;

import org.example.common.FileStorageService;
import org.example.exceptions.InvalidRequestException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.users.dtos.UserDTO;
import org.example.users.entities.User;
import org.example.users.mappers.UserMapper;
import org.example.users.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional(readOnly = true)
public class UserProfilePictureService {

    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final FileStorageService fileStorageService;

    public UserProfilePictureService(UserRepository userRepository,
                                     CurrentUserService currentUserService,
                                     FileStorageService fileStorageService) {
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
        this.fileStorageService = fileStorageService;
    }

    public UserDTO getMyProfile() {
        return UserMapper.toDTO(getCurrentUserEntity());
    }

    @Transactional
    public UserDTO uploadMyProfilePicture(MultipartFile file) {
        User user = getCurrentUserEntity();

        if (file == null || file.isEmpty()) {
            throw new InvalidRequestException("Profile picture cannot be empty.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new InvalidRequestException("Only image files are allowed as profile pictures.");
        }

        fileStorageService.deleteProfilePicture(user.getProfilePictureUrl());
        String fileUrl = fileStorageService.storeProfilePicture(file, user.getUserId());

        user.setProfilePictureUrl(fileUrl);
        user.setProfilePictureFilename(file.getOriginalFilename());
        user.setProfilePictureContentType(contentType);

        return UserMapper.toDTO(userRepository.save(user));
    }

    @Transactional
    public UserDTO removeMyProfilePicture() {
        User user = getCurrentUserEntity();

        fileStorageService.deleteProfilePicture(user.getProfilePictureUrl());
        user.setProfilePictureUrl(null);
        user.setProfilePictureFilename(null);
        user.setProfilePictureContentType(null);

        return UserMapper.toDTO(userRepository.save(user));
    }

    private User getCurrentUserEntity() {
        Long currentUserId = currentUserService.getCurrentUserId();
        return userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found with id: " + currentUserId));
    }
}
