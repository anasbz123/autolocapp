package tn.esprit.autoloc;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.domain.Enum.*;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.service.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.assertj.core.api.Assertions.*;
import static tn.esprit.autoloc.TestFixtures.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:persistence;MODE=MySQL;DB_CLOSE_DELAY=-1")
@Transactional
class AteliersPersistenceTests {
    @Autowired AgenceRepository agences;
    @Autowired VehiculeRepository vehicules;
    @Autowired ClientRepository clients;
    @Autowired ReservationRepository reservations;
    @Autowired MaintenanceRepository maintenances;
    @Autowired EmployeRepository employes;
    @Autowired EquipementRepository equipements;
    @Autowired ContratRepository contrats;
    @Autowired PaiementRepository paiements;
    @Autowired RHservice rh;
    @Autowired RechercheService recherches;
    @Autowired EntityManager em;
    Agence tunis, autre;
    Vehicule petit, suv, berline, utilitaire;
    Client client;
    Reservation reservation;

    @BeforeEach
    void preparer() {
        tunis = agences.save(agence("Centre"));
        autre = agences.save(agence("Nord"));
        petit = vehicules.save(vehicule("A", "Renault", "Clio", CategorieVehicule.CITADINE, "49.90", StatutVehicule.DISPONIBLE, tunis));
        suv = vehicules.save(vehicule("B", "Toyota", "Corolla Cross", CategorieVehicule.SUV, "120", StatutVehicule.DISPONIBLE, tunis));
        berline = vehicules.save(vehicule("C", "Toyota", "Corolla", CategorieVehicule.BERLINE, "80", StatutVehicule.LOUE, tunis));
        utilitaire = vehicules.save(vehicule("D", "Renault", "Trafic", CategorieVehicule.UTILITAIRE, "100", StatutVehicule.MAINTENANCE, tunis));
        tunis.getVehicules().addAll(List.of(petit, suv, berline, utilitaire));
        client = clients.save(client("Ben Ali"));
        clients.save(client("Ben Ali")); // Les noms et la date d'inscription peuvent être identiques.
        reservation = reservations.save(reservation(client, petit));
        var m = new Maintenance();
        m.setVehicule(utilitaire); m.setDescription("Vidange");
        m.setDateDebut(LocalDate.of(2026, 6, 1)); m.setDateFin(LocalDate.of(2026, 6, 10));
        maintenances.save(m);
        em.flush();
    }

    @Test void keywordsRecherchesSimplesEtPartielles() {
        assertThat(recherches.parMarque("Toyota")).hasSize(2);
        assertThat(recherches.parCategorie(CategorieVehicule.SUV)).extracting("idVehicule").containsExactly(suv.getIdVehicule());
        assertThat(recherches.disponibles()).hasSize(2);
        assertThat(recherches.parVille("Tunis")).hasSize(2);
        assertThat(recherches.marqueContient("oy")).hasSize(2);
        assertThat(recherches.modeleCommence("Cor")).hasSize(2);
        assertThat(recherches.nomAgenceTermine("tre")).extracting("idAgence").containsExactly(tunis.getIdAgence());
    }

    @Test void keywordsTarifsEtCombinaisonsAvecBornes() {
        assertThat(recherches.tarifSuperieur(new BigDecimal("100"))).extracting("idVehicule").containsExactly(suv.getIdVehicule());
        assertThat(recherches.tarifInferieur(new BigDecimal("50"))).extracting("idVehicule").containsExactly(petit.getIdVehicule());
        assertThat(recherches.tarifMinimum(new BigDecimal("80"))).hasSize(3);
        assertThat(recherches.marqueDisponible("Toyota")).extracting("idVehicule").containsExactly(suv.getIdVehicule());
        assertThat(recherches.suvOuBerline()).extracting("idVehicule").containsExactlyInAnyOrder(suv.getIdVehicule(), berline.getIdVehicule());
        assertThat(recherches.marqueTarifInferieur("Renault", new BigDecimal("100"))).extracting("idVehicule").containsExactly(petit.getIdVehicule());
    }

    @Test void keywordsDatesEtTris() {
        var debut = LocalDate.of(2026, 6, 10);
        var fin = LocalDate.of(2026, 6, 15);
        assertThat(recherches.debutApres(debut.minusDays(1))).hasSize(1);
        assertThat(recherches.debutApres(debut)).isEmpty();
        assertThat(recherches.finAvant(fin.plusDays(1))).hasSize(1);
        assertThat(recherches.finAvant(fin)).isEmpty();
        assertThat(recherches.maintenanceEntre(debut, debut)).hasSize(1); // BETWEEN inclusif
        assertThatThrownBy(() -> recherches.maintenanceEntre(fin, debut)).isInstanceOf(IllegalArgumentException.class);
        assertThat(recherches.disponiblesTarifCroissant()).extracting("idVehicule").containsExactly(petit.getIdVehicule(), suv.getIdVehicule());
        assertThat(recherches.tarifDecroissant()).extracting("idVehicule")
                .containsExactly(suv.getIdVehicule(), utilitaire.getIdVehicule(), berline.getIdVehicule(), petit.getIdVehicule());
    }

    @Test void jpqlJointuresEtCompteursIncluentLesZeros() {
        assertThat(vehicules.getVehiculesByAgence(tunis.getIdAgence())).hasSize(4);
        assertThat(vehicules.getVehiculesByAgence(autre.getIdAgence())).isEmpty();
        assertThat(reservations.getReservationsByClient(client.getIdClient())).containsExactly(reservation);
        assertThat(vehicules.countVehiculesByAgence())
                .anySatisfy(row -> { assertThat(row[0]).isEqualTo(tunis.getIdAgence()); assertThat(row[1]).isEqualTo(4L); })
                .anySatisfy(row -> { assertThat(row[0]).isEqualTo(autre.getIdAgence()); assertThat(row[1]).isEqualTo(0L); });
        assertThat(reservations.countReservationsByClient()).extracting(row -> row[1]).containsExactlyInAnyOrder(1L, 0L);
    }

    @Test void transfertEmployeExigeDesaffectationEtPersiste() {
        var e = new Employe(); e.setNom("Ali"); e.setPrenom("Sami"); e.setAgence(tunis);
        employes.save(e); tunis.getEmploye().add(e);
        assertThatThrownBy(() -> rh.affecterEmploye(e.getIdEmploye(), autre.getIdAgence())).isInstanceOf(BusinessConflictException.class);
        rh.desaffecterEmploye(e.getIdEmploye());
        assertThat(tunis.getEmploye()).doesNotContain(e);
        em.flush(); em.clear();
        assertThat(employes.findById(e.getIdEmploye()).orElseThrow().getAgence()).isNull();
        rh.affecterEmploye(e.getIdEmploye(), autre.getIdAgence());
        assertThat(agences.findById(autre.getIdAgence()).orElseThrow().getEmploye()).hasSize(1);
        em.flush(); em.clear();
        assertThat(employes.findById(e.getIdEmploye()).orElseThrow().getAgence().getIdAgence()).isEqualTo(autre.getIdAgence());
    }

    @Test void affectationVehiculeMetAJourLesDeuxCotes() {
        assertThat(tunis.getVehicules()).contains(petit);
        rh.affecterVehicule(petit.getIdVehicule(), autre.getIdAgence());
        assertThat(tunis.getVehicules()).doesNotContain(petit);
        assertThat(autre.getVehicules()).containsExactly(petit);
        em.flush(); em.clear();
        assertThat(vehicules.findById(petit.getIdVehicule()).orElseThrow().getAgence().getIdAgence()).isEqualTo(autre.getIdAgence());
    }

    @Test void equipementAjoutIdempotentEtRetraitPersistant() {
        var equipement = new Equipement(); equipement.setLibelle("Siège bébé"); equipements.save(equipement);
        rh.affecterEquipement(petit.getIdVehicule(), equipement.getIdEquipement());
        rh.affecterEquipement(petit.getIdVehicule(), equipement.getIdEquipement());
        assertThat(petit.getEquipements()).containsExactly(equipement);
        assertThat(equipement.getVehicules()).containsExactly(petit);
        em.flush(); em.clear();
        assertThat(vehicules.findById(petit.getIdVehicule()).orElseThrow().getEquipements()).hasSize(1);
        rh.desaffecterEquipement(petit.getIdVehicule(), equipement.getIdEquipement());
        assertThat(equipements.findById(equipement.getIdEquipement()).orElseThrow().getVehicules()).isEmpty();
        em.flush(); em.clear();
        assertThat(vehicules.findById(petit.getIdVehicule()).orElseThrow().getEquipements()).isEmpty();
    }

    @Test void montantsDatesEtSuppressionEnCascadeDesPaiements() {
        var contrat = new Contrat();
        contrat.setReservation(reservation); contrat.setDateSignature(LocalDate.of(2026, 6, 9));
        contrat.setMontantTotal(new BigDecimal("249.50"));
        var paiement = new Paiement();
        paiement.setContrat(contrat); paiement.setMontant(new BigDecimal("49.90"));
        paiement.setDatePaiement(LocalDate.of(2026, 6, 9)); paiement.setModePaiement(ModePaiement.CARTE);
        contrat.getPaiements().add(paiement); contrats.saveAndFlush(contrat);
        Long idPaiement = paiement.getIdPaiement();
        em.clear();
        var relu = paiements.findById(idPaiement).orElseThrow();
        assertThat(relu.getMontant()).isEqualByComparingTo("49.90");
        assertThat(relu.getDatePaiement()).isEqualTo(LocalDate.of(2026, 6, 9));
        assertThat(relu.getModePaiement()).isEqualTo(ModePaiement.CARTE);
        contrats.deleteById(contrat.getIdContrat()); em.flush(); em.clear();
        assertThat(paiements.existsById(idPaiement)).isFalse();
        assertThat(reservations.existsById(reservation.getIdReservation())).isTrue();
    }
}
