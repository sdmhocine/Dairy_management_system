package com.giplait.inventory.application.service;

import com.giplait.inventory.application.dto.ClientDTO;
import com.giplait.inventory.domain.model.Client;
import com.giplait.inventory.domain.repository.ClientRepository;
import com.giplait.inventory.infrastructure.persistence.dao.ClientDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ClientService {

    private static final Logger logger = LoggerFactory.getLogger(ClientService.class);
    private final ClientRepository clientRepository;

    public ClientService() {
        this.clientRepository = new ClientDAO();
    }

    public ClientDTO createClient(ClientDTO dto) {
        logger.info("Création du client: {}", dto.getCode());

        if (clientRepository.existsByCode(dto.getCode())) {
            throw new IllegalArgumentException("Le code client " + dto.getCode() + " existe déjà");
        }

        Client client = dto.toClient();
        Client saved = clientRepository.save(client);

        if (saved == null) return null;
        return new ClientDTO(saved);
    }

    public ClientDTO updateClient(ClientDTO dto) {
        logger.info("Mise à jour du client: {}", dto.getCode());

        Optional<Client> existing = clientRepository.findById(dto.getId());
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("Client non trouvé");
        }

        Client client = dto.toClient();
        Client updated = clientRepository.save(client);

        return updated != null ? new ClientDTO(updated) : null;
    }

    public Optional<ClientDTO> getClientById(Long id) {
        return clientRepository.findById(id).map(ClientDTO::new);
    }

    public List<ClientDTO> getAllActiveClients() {
        return clientRepository.findAllActive().stream()
                .map(ClientDTO::new)
                .collect(Collectors.toList());
    }

    public List<ClientDTO> getAllClients() {
        return clientRepository.findAll().stream()
                .map(ClientDTO::new)
                .collect(Collectors.toList());
    }

    public List<ClientDTO> searchClients(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllActiveClients();
        }
        return clientRepository.findByName(searchTerm.trim()).stream()
                .map(ClientDTO::new)
                .collect(Collectors.toList());
    }

    public boolean deleteClient(Long id) {
        try {
            clientRepository.delete(id);
            return true;
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression", e);
            return false;
        }
    }

    public long count() {
        return clientRepository.count();
    }
}