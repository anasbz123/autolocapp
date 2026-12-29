package tn.esprit.autoloc.service;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.web.dto.ReservationResponseDto;
import tn.esprit.autoloc.web.mapper.ReservationMapper;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationService {
    private final ReservationRepository repository;
    private final ClientRepository clientRepository;
    private final ReservationMapper mapper;

    public List<ReservationResponseDto> consulterToutes() {
        return mapper.toResponses(repository.findAll());
    }
    public List<ReservationResponseDto> consulterParClient(Long id) {
        if (!clientRepository.existsById(id)) throw new ResourceNotFoundException("Client introuvable : " + id);
        return mapper.toResponses(repository.findByClientIdClient(id));
    }
}
