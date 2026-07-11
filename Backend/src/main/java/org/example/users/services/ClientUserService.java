package org.example.users.services;

import org.example.agencies.entities.Agency;
import org.example.clients.entities.Client;
import org.example.clients.entities.CompanyClient;
import org.example.clients.repositories.ClientRepository;
import org.example.common.FileStorageService;
import org.example.exceptions.InvalidRequestException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.users.dtos.ClientUserCreateDTO;
import org.example.users.dtos.ClientUserDTO;
import org.example.users.entities.ClientUser;
import org.example.users.mappers.ClientUserMapper;
import org.example.users.repositories.ClientUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ClientUserService {

    private final ClientUserRepository clientUserRepository;
    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;
    private final CurrentUserService currentUserService;

    public ClientUserService(ClientUserRepository clientUserRepository,
                             ClientRepository clientRepository,
                             PasswordEncoder passwordEncoder,
                             FileStorageService fileStorageService,
                             CurrentUserService currentUserService) {
        this.clientUserRepository = clientUserRepository;
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
        this.fileStorageService = fileStorageService;
        this.currentUserService = currentUserService;
    }

    public List<ClientUserDTO> getAllClientUsers() {
        if (currentUserService.isAgencyAdmin()) {
            Long currentAgencyId = currentUserService.getCurrentAgencyId();

            return clientUserRepository.findAll()
                    .stream()
                    .filter(clientUser -> clientUserBelongsToAgency(clientUser, currentAgencyId))
                    .map(ClientUserMapper::toDTO)
                    .collect(Collectors.toList());
        }

        if (currentUserService.isClientUser()) {
            Long currentClientId = currentUserService.getCurrentClientId();

            return clientUserRepository.findByClientClientId(currentClientId)
                    .stream()
                    .map(ClientUserMapper::toDTO)
                    .collect(Collectors.toList());
        }

        throw new InvalidRequestException("You are not allowed to view client users.");
    }

    public ClientUserDTO getClientUserById(Long id) {
        ClientUser clientUser = clientUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client user not found with id: " + id));

        ensureCurrentUserCanAccessClientUser(clientUser);

        return ClientUserMapper.toDTO(clientUser);
    }

    @Transactional
    public ClientUserDTO createClientUser(ClientUserCreateDTO dto) {
        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + dto.getClientId()));

        boolean firstClientUser = clientUserRepository.findByClientClientId(client.getClientId()).isEmpty();
        ensureCurrentUserCanCreateClientUserForClient(client, firstClientUser);

        if (firstClientUser) {
            dto.setSuperAdmin(true);
        }

        ClientUser clientUser = ClientUserMapper.toEntity(dto, client);
        clientUser.setPasswordHash(passwordEncoder.encode(dto.getPassword()));

        ClientUser savedClientUser = clientUserRepository.save(clientUser);
        return ClientUserMapper.toDTO(savedClientUser);
    }

    @Transactional
    public ClientUserDTO updateClientUser(Long id, ClientUserDTO dto) {
        ClientUser existingClientUser = clientUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client user not found with id: " + id));

        ensureCurrentUserCanManageClientUser(existingClientUser);

        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + dto.getClientId()));

        ensureCurrentUserCanCreateClientUserForClient(client, false);

        ClientUserMapper.updateEntityFromDTO(dto, existingClientUser, client);

        ClientUser updatedClientUser = clientUserRepository.save(existingClientUser);
        return ClientUserMapper.toDTO(updatedClientUser);
    }

    @Transactional
    public void deleteClientUser(Long id) {
        ClientUser clientUser = clientUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client user not found with id: " + id));

        ensureCurrentUserCanManageClientUser(clientUser);

        if (clientUser.getUserId().equals(currentUserService.getCurrentUserId())) {
            throw new InvalidRequestException("You cannot delete your own account from here.");
        }

        clientUserRepository.delete(clientUser);
    }

    @Transactional
    public void resetPassword(Long clientUserId, String newPassword) {
        Long currentUserId = currentUserService.getCurrentUserId();

        if (!currentUserId.equals(clientUserId)) {
            throw new InvalidRequestException("You can only reset your own password.");
        }

        ClientUser clientUser = clientUserRepository.findById(clientUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Client user not found with id: " + clientUserId));

        clientUser.setPasswordHash(passwordEncoder.encode(newPassword));
        clientUserRepository.save(clientUser);
    }

    @Transactional
    public ClientUserDTO uploadProfilePicture(Long clientUserId, MultipartFile file) {
        ClientUser clientUser = clientUserRepository.findById(clientUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Client user not found with id: " + clientUserId));

        ensureCurrentUserCanAccessClientUser(clientUser);

        if (file == null || file.isEmpty()) {
            throw new InvalidRequestException("Profile picture cannot be empty.");
        }

        String contentType = file.getContentType();

        if (contentType == null || !contentType.startsWith("image/")) {
            throw new InvalidRequestException("Only image files are allowed.");
        }

        String fileUrl = fileStorageService.storeProfilePicture(file, clientUserId);

        clientUser.setProfilePictureUrl(fileUrl);
        clientUser.setProfilePictureFilename(file.getOriginalFilename());
        clientUser.setProfilePictureContentType(contentType);

        ClientUser savedClientUser = clientUserRepository.save(clientUser);

        return ClientUserMapper.toDTO(savedClientUser);
    }

    public List<ClientUserDTO> getClientUsersByClientId(Long clientId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        ensureCurrentUserCanAccessClient(client);

        return clientUserRepository.findByClientClientId(clientId)
                .stream()
                .map(ClientUserMapper::toDTO)
                .collect(Collectors.toList());
    }

    private void ensureCurrentUserCanAccessClientUser(ClientUser clientUser) {
        if (currentUserService.isClientUser()) {
            Long currentClientId = currentUserService.getCurrentClientId();

            if (clientUser.getClient() == null ||
                    !clientUser.getClient().getClientId().equals(currentClientId)) {
                throw new InvalidRequestException("You can only access users from your own client account.");
            }

            return;
        }

        if (currentUserService.isAgencyAdmin()) {
            Long currentAgencyId = currentUserService.getCurrentAgencyId();

            if (!clientUserBelongsToAgency(clientUser, currentAgencyId)) {
                throw new InvalidRequestException("You can only access client users from your own agency.");
            }

            return;
        }

        throw new InvalidRequestException("You are not allowed to access this client user.");
    }

    private void ensureCurrentUserCanManageClientUser(ClientUser clientUser) {
        if (currentUserService.isAgencyAdmin()) {
            Long currentAgencyId = currentUserService.getCurrentAgencyId();

            if (!clientUserBelongsToAgency(clientUser, currentAgencyId)) {
                throw new InvalidRequestException("You can only manage client users from your own agency.");
            }

            return;
        }

        if (currentUserService.isClientUser()) {
            ClientUser currentClientUser = currentUserService.getCurrentClientUser();

            if (!currentClientUser.isSuperAdmin()) {
                throw new InvalidRequestException("Only client super admins can manage client users.");
            }

            if (clientUser.getClient() == null || currentClientUser.getClient() == null ||
                    !clientUser.getClient().getClientId().equals(currentClientUser.getClient().getClientId())) {
                throw new InvalidRequestException("You can only manage users from your own client account.");
            }

            return;
        }

        throw new InvalidRequestException("You are not allowed to manage this client user.");
    }

    private void ensureCurrentUserCanCreateClientUserForClient(Client client, boolean firstClientUser) {
        if (!currentUserService.isAuthenticated()) {
            if (firstClientUser) {
                return;
            }

            throw new InvalidRequestException("You must be authenticated to create additional users for this client.");
        }

        ensureCurrentUserCanAccessClient(client);

        if (currentUserService.isClientUser()) {
            ClientUser currentClientUser = currentUserService.getCurrentClientUser();

            if (!currentClientUser.isSuperAdmin()) {
                throw new InvalidRequestException("Only client super admins can create client users.");
            }

            if (!isCompanyClient(currentClientUser.getClient())) {
                throw new InvalidRequestException("Only company client super admins can create additional client users.");
            }
        }
    }

    private boolean isCompanyClient(Client client) {
        if (client == null || client.getClientId() == null) {
            return false;
        }

        Client loadedClient = clientRepository.findById(client.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + client.getClientId()));

        return loadedClient instanceof CompanyClient;
    }

    private void ensureCurrentUserCanAccessClient(Client client) {
        if (currentUserService.isClientUser()) {
            Long currentClientId = currentUserService.getCurrentClientId();

            if (client.getClientId() == null || !client.getClientId().equals(currentClientId)) {
                throw new InvalidRequestException("You can only access your own client account.");
            }

            return;
        }

        if (currentUserService.isAgencyAdmin()) {
            Long currentAgencyId = currentUserService.getCurrentAgencyId();

            boolean belongsToAgency = client.getAgencies()
                    .stream()
                    .anyMatch(agency -> agency.getAgencyId().equals(currentAgencyId));

            if (!belongsToAgency) {
                throw new InvalidRequestException("You can only access clients from your own agency.");
            }

            return;
        }

        throw new InvalidRequestException("You are not allowed to access this client.");
    }

    private boolean clientUserBelongsToAgency(ClientUser clientUser, Long agencyId) {
        if (clientUser.getClient() == null || clientUser.getClient().getAgencies() == null) {
            return false;
        }

        for (Agency agency : clientUser.getClient().getAgencies()) {
            if (agency.getAgencyId().equals(agencyId)) {
                return true;
            }
        }

        return false;
    }
}
