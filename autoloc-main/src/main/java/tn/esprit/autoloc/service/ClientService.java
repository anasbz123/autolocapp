package tn.esprit.autoloc.service;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.repository.ClientRepository;
import tn.esprit.autoloc.web.dto.*;
import tn.esprit.autoloc.web.mapper.ClientMapper;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClientService {
    private final ClientRepository repository;
    private final ClientMapper mapper;

    @Transactional
    public ClientResponseDto ajouter(ClientRequestDto request) {
        var client = mapper.toEntity(request);
        client.setNom(client.getNom().trim());
        client.setPrenom(client.getPrenom().trim());
        client.setEmail(normaliser(client.getEmail()));
        client.setTelephone(normaliser(client.getTelephone()));
        client.setDateInscription(LocalDate.now());
        return mapper.toResponse(repository.save(client));
    }
    public ClientResponseDto consulter(Long id) {
        return mapper.toResponse(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable : " + id)));
    }
    private String normaliser(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.trim();
    }
}
