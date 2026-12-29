package tn.esprit.autoloc.web.mapper;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.web.dto.*;
import java.util.stream.Collectors;

@Component
public class CatalogueMapper {
    public VehiculeResponseDto vehicule(Vehicule v) {
        return new VehiculeResponseDto(v.getIdVehicule(), v.getImmatriculation(), v.getMarque(),
                v.getModele(), v.getCategorie(), v.getTarifJournalier(), v.getStatut(),
                v.getAgence() == null ? null : v.getAgence().getIdAgence(),
                v.getEquipements().stream().map(Equipement::getIdEquipement).collect(Collectors.toSet()));
    }
    public AgenceResponseDto agence(Agence a) {
        return new AgenceResponseDto(a.getIdAgence(), a.getNom(), a.getVille(), a.getAdresse(), a.getTelephone());
    }
    public EmployeResponseDto employe(Employe e) {
        return new EmployeResponseDto(e.getIdEmploye(), e.getNom(), e.getPrenom(), e.getRole(),
                e.getAgence() == null ? null : e.getAgence().getIdAgence());
    }
    public MaintenanceResponseDto maintenance(Maintenance m) {
        return new MaintenanceResponseDto(m.getIdMaintenance(), m.getDateDebut(), m.getDateFin(),
                m.getDescription(), m.getVehicule().getIdVehicule());
    }
}
