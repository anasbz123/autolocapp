package tn.esprit.autoloc.service;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.repository.*;

@Service
@Transactional
@RequiredArgsConstructor
public class RHservice {
    private final EmployeRepository employeRepository;
    private final AgenceRepository agenceRepository;
    private final VehiculeRepository vehiculeRepository;
    private final EquipementRepository equipementRepository;

    public Employe desaffecterEmploye(Long idEmploye) {
        Employe employe = employe(idEmploye);
        if (employe.getAgence() != null) {
            employe.getAgence().getEmploye().remove(employe);
            employe.setAgence(null);
        }
        return employeRepository.save(employe);
    }
    public Employe affecterEmploye(Long idEmploye, Long idAgence) {
        Employe employe = employe(idEmploye);
        Agence agence = agence(idAgence);
        if (employe.getAgence() != null) {
            throw new BusinessConflictException("Désaffectez l'employé avant une nouvelle affectation.");
        }
        employe.setAgence(agence);
        agence.getEmploye().add(employe);
        return employeRepository.save(employe);
    }
    public Vehicule affecterVehicule(Long idVehicule, Long idAgence) {
        Vehicule vehicule = vehicule(idVehicule);
        Agence agence = agence(idAgence);
        if (vehicule.getAgence() != null) vehicule.getAgence().getVehicules().remove(vehicule);
        vehicule.setAgence(agence);
        if (!agence.getVehicules().contains(vehicule)) agence.getVehicules().add(vehicule);
        return vehiculeRepository.save(vehicule);
    }
    public Vehicule affecterEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = vehicule(idVehicule);
        Equipement equipement = equipement(idEquipement);
        vehicule.getEquipements().add(equipement);
        equipement.getVehicules().add(vehicule);
        return vehiculeRepository.save(vehicule);
    }
    public Vehicule desaffecterEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = vehicule(idVehicule);
        Equipement equipement = equipement(idEquipement);
        vehicule.getEquipements().remove(equipement);
        equipement.getVehicules().remove(vehicule);
        return vehiculeRepository.save(vehicule);
    }
    private Employe employe(Long id) {
        return employeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employé introuvable : " + id));
    }
    private Agence agence(Long id) {
        return agenceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Agence introuvable : " + id));
    }
    private Vehicule vehicule(Long id) {
        return vehiculeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable : " + id));
    }
    private Equipement equipement(Long id) {
        return equipementRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Équipement introuvable : " + id));
    }
}
