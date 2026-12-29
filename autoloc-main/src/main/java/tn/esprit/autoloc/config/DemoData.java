package tn.esprit.autoloc.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.domain.Enum.*;
import tn.esprit.autoloc.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@Profile("demo")
@RequiredArgsConstructor
@Slf4j
public class DemoData implements CommandLineRunner {
    private final AgenceRepository agences;
    private final VehiculeRepository vehicules;
    private final ClientRepository clients;
    private final EmployeRepository employes;
    private final EquipementRepository equipements;
    private final ReservationRepository reservations;
    private final MaintenanceRepository maintenances;

    @Override
    @Transactional
    public void run(String... args) {
        if (agences.count() != 0) {
            log.info("Données de démonstration conservées : des agences existent déjà.");
            return;
        }
        Agence tunis = agence("AutoLoc Tunis", "Tunis", "1 avenue de Paris", "71000001");
        Agence sfax = agence("AutoLoc Sfax", "Sfax", "2 avenue Habib Bourguiba", "74000001");
        Vehicule clio = vehicule("100-TN-1001", "Renault", "Clio", CategorieVehicule.CITADINE, "49.90", StatutVehicule.DISPONIBLE, tunis);
        vehicule("100-TN-1002", "Toyota", "Corolla Cross", CategorieVehicule.SUV, "120.00", StatutVehicule.DISPONIBLE, tunis);
        vehicule("100-TN-1003", "Toyota", "Corolla", CategorieVehicule.BERLINE, "80.00", StatutVehicule.LOUE, sfax);
        Vehicule trafic = vehicule("100-TN-1004", "Renault", "Trafic", CategorieVehicule.UTILITAIRE, "100.00", StatutVehicule.MAINTENANCE, sfax);
        var client = new Client();
        client.setNom("Ben Ali"); client.setPrenom("Amine");
        client.setDateInscription(LocalDate.of(2026, 1, 1));
        clients.save(client);
        var employe = new Employe();
        employe.setNom("Trabelsi"); employe.setPrenom("Sami"); employe.setAgence(sfax);
        employes.save(employe); sfax.getEmploye().add(employe);
        var equipement = new Equipement();
        equipement.setLibelle("Siège bébé"); equipements.save(equipement);
        var reservation = new Reservation();
        reservation.setClient(client); reservation.setVehicule(clio);
        reservation.setDateDebut(LocalDate.of(2026, 6, 10));
        reservation.setDateFin(LocalDate.of(2026, 6, 15));
        reservation.setStatutReservation(StatutReservation.TERMINEE);
        reservations.save(reservation); client.getReservations().add(reservation);
        var maintenance = new Maintenance();
        maintenance.setVehicule(trafic); maintenance.setDescription("Vidange");
        maintenance.setDateDebut(LocalDate.of(2026, 6, 1));
        maintenance.setDateFin(LocalDate.of(2026, 6, 10));
        maintenances.save(maintenance);
        log.info("Démo : agence Tunis={}, agence Sfax={}, véhicule={}, client={}, employé={}, équipement={}",
                tunis.getIdAgence(), sfax.getIdAgence(), clio.getIdVehicule(),
                client.getIdClient(), employe.getIdEmploye(), equipement.getIdEquipement());
    }

    private Agence agence(String nom, String ville, String adresse, String telephone) {
        var agence = new Agence();
        agence.setNom(nom); agence.setVille(ville);
        agence.setAdresse(adresse); agence.setTelephone(telephone);
        return agences.save(agence);
    }

    private Vehicule vehicule(String immatriculation, String marque, String modele,
                              CategorieVehicule categorie, String tarif, StatutVehicule statut, Agence agence) {
        var vehicule = new Vehicule();
        vehicule.setImmatriculation(immatriculation); vehicule.setMarque(marque); vehicule.setModele(modele);
        vehicule.setCategorie(categorie); vehicule.setTarifJournalier(new BigDecimal(tarif));
        vehicule.setStatut(statut); vehicule.setAgence(agence);
        vehicules.save(vehicule); agence.getVehicules().add(vehicule);
        return vehicule;
    }
}
