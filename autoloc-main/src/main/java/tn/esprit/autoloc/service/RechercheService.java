package tn.esprit.autoloc.service;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.Enum.*;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.web.dto.*;
import tn.esprit.autoloc.web.mapper.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RechercheService {
    private final VehiculeRepository vehicules;
    private final AgenceRepository agences;
    private final ReservationRepository reservations;
    private final MaintenanceRepository maintenances;
    private final CatalogueMapper catalogueMapper;
    private final ReservationMapper reservationMapper;

    // Atelier Keywords : uniquement des méthodes dérivées, sans JPQL.
    public List<VehiculeResponseDto> parMarque(String marque) { return convertir(vehicules.findByMarque(marque)); }
    public List<VehiculeResponseDto> parCategorie(CategorieVehicule categorie) { return convertir(vehicules.findByCategorie(categorie)); }
    public List<VehiculeResponseDto> disponibles() { return convertir(vehicules.findByStatut(StatutVehicule.DISPONIBLE)); }
    public List<AgenceResponseDto> parVille(String ville) { return agences.findByVille(ville).stream().map(catalogueMapper::agence).toList(); }
    public List<VehiculeResponseDto> marqueContient(String texte) { return convertir(vehicules.findByMarqueContaining(texte)); }
    public List<VehiculeResponseDto> modeleCommence(String texte) { return convertir(vehicules.findByModeleStartingWith(texte)); }
    public List<AgenceResponseDto> nomAgenceTermine(String texte) { return agences.findByNomEndingWith(texte).stream().map(catalogueMapper::agence).toList(); }
    public List<VehiculeResponseDto> tarifSuperieur(BigDecimal tarif) { return convertir(vehicules.findByTarifJournalierGreaterThan(tarif)); }
    public List<VehiculeResponseDto> tarifInferieur(BigDecimal tarif) { return convertir(vehicules.findByTarifJournalierLessThan(tarif)); }
    public List<VehiculeResponseDto> tarifMinimum(BigDecimal tarif) { return convertir(vehicules.findByTarifJournalierGreaterThanEqual(tarif)); }
    public List<VehiculeResponseDto> marqueDisponible(String marque) { return convertir(vehicules.findByMarqueAndStatut(marque, StatutVehicule.DISPONIBLE)); }
    public List<VehiculeResponseDto> suvOuBerline() { return convertir(vehicules.findByCategorieIn(List.of(CategorieVehicule.SUV, CategorieVehicule.BERLINE))); }
    public List<VehiculeResponseDto> marqueTarifInferieur(String marque, BigDecimal tarif) { return convertir(vehicules.findByMarqueAndTarifJournalierLessThan(marque, tarif)); }
    public List<ReservationResponseDto> debutApres(LocalDate date) { return reservationMapper.toResponses(reservations.findByDateDebutAfter(date)); }
    public List<ReservationResponseDto> finAvant(LocalDate date) { return reservationMapper.toResponses(reservations.findByDateFinBefore(date)); }
    public List<MaintenanceResponseDto> maintenanceEntre(LocalDate debut, LocalDate fin) {
        if (debut.isAfter(fin)) throw new IllegalArgumentException("La date de début doit précéder la date de fin.");
        return maintenances.findByDateFinBetween(debut, fin).stream().map(catalogueMapper::maintenance).toList();
    }
    public List<VehiculeResponseDto> disponiblesTarifCroissant() { return convertir(vehicules.findByStatutOrderByTarifJournalierAsc(StatutVehicule.DISPONIBLE)); }
    public List<VehiculeResponseDto> tarifDecroissant() { return convertir(vehicules.findAllByOrderByTarifJournalierDesc()); }
    private List<VehiculeResponseDto> convertir(List<Vehicule> resultats) { return resultats.stream().map(catalogueMapper::vehicule).toList(); }
}
