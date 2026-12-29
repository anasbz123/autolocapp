package tn.esprit.autoloc.service;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.web.dto.*;
import tn.esprit.autoloc.web.mapper.*;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpqlService {
    private final VehiculeRepository vehicules;
    private final ReservationRepository reservations;
    private final CatalogueMapper catalogueMapper;
    private final ReservationMapper reservationMapper;

    public List<VehiculeResponseDto> vehiculesParAgence(Long id) {
        return vehicules.getVehiculesByAgence(id).stream().map(catalogueMapper::vehicule).toList();
    }
    public List<ReservationResponseDto> reservationsParClient(Long id) {
        return reservationMapper.toResponses(reservations.getReservationsByClient(id));
    }
    public List<CompteurDto> vehiculesParAgence() { return compter(vehicules.countVehiculesByAgence()); }
    public List<CompteurDto> reservationsParClient() { return compter(reservations.countReservationsByClient()); }
    private List<CompteurDto> compter(List<Object[]> lignes) {
        return lignes.stream().map(l -> new CompteurDto(((Number) l[0]).longValue(), ((Number) l[1]).longValue())).toList();
    }
}
