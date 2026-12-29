package tn.esprit.autoloc;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.domain.Enum.*;
import tn.esprit.autoloc.repository.*;
import static tn.esprit.autoloc.TestFixtures.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Pas de transaction de test : vérifie le mapping LAZY avec open-in-view=false.
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:api;MODE=MySQL;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class AteliersApiTests {
    @Autowired MockMvc mvc;
    @Autowired ClientRepository clients;
    @Autowired ReservationRepository reservations;
    @Autowired VehiculeRepository vehicules;
    @Autowired AgenceRepository agences;
    @Autowired EmployeRepository employes;
    @Autowired EquipementRepository equipements;
    @Autowired PlatformTransactionManager transactionManager;
    @Autowired EntityManager em;
    Long clientId, reservationId, vehiculeId, agenceId, autreAgenceId, employeId, equipementId;

    @BeforeEach void preparer() {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            reservations.deleteAll();
            employes.deleteAll();
            vehicules.deleteAll();
            equipements.deleteAll();
            clients.deleteAll();
            agences.deleteAll();
            em.flush();
            em.clear();
            var agence = agences.save(agence("Centre"));
            var autre = agences.save(agence("Nord"));
            agenceId = agence.getIdAgence(); autreAgenceId = autre.getIdAgence();
            var v = vehicules.save(vehicule("API", "Toyota", "Corolla", CategorieVehicule.BERLINE, "80", StatutVehicule.DISPONIBLE, agence));
            vehiculeId = v.getIdVehicule();
            var c = clients.save(client("Ben Ali")); clientId = c.getIdClient();
            reservationId = reservations.save(reservation(c, v)).getIdReservation();
            var e = new Employe(); e.setNom("Ali"); e.setPrenom("Sami"); e.setAgence(agence);
            employeId = employes.save(e).getIdEmploye();
            var equipement = new Equipement(); equipement.setLibelle("GPS");
            equipementId = equipements.save(equipement).getIdEquipement();
        });
    }

    @Test void creationClientCompletEtConsultation() throws Exception {
        var response = mvc.perform(post("/api/clients").contentType("application/json")
                .content("{\"nom\":\"Amor\",\"prenom\":\"Lina\",\"email\":\"lina@example.com\",\"telephone\":\"22123456\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.idClient").isNumber())
                .andExpect(jsonPath("$.email").doesNotExist()).andReturn();
        mvc.perform(get(response.getResponse().getHeader("Location")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nom").value("Amor"))
                .andExpect(jsonPath("$.telephone").value("22123456"));
    }

    @Test void creationSansEmailTelephonePermisEtNomsDupliques() throws Exception {
        for (int i = 0; i < 2; i++) {
            mvc.perform(post("/api/clients").contentType("application/json")
                    .content("{\"nom\":\"Ben Ali\",\"prenom\":\"Amine\"}"))
                    .andExpect(status().isCreated()).andExpect(jsonPath("$.telephone").doesNotExist());
        }
        assertThat(clients.findAll()).hasSize(3).allSatisfy(c -> {
            assertThat(c.getDateInscription()).isNotNull();
            assertThat(c.getEmail()).isNull();
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"nom\":\" \",\"prenom\":\"Ali\"}",
            "{\"nom\":\"Ali\"}",
            "{\"nom\":\"Ali\",\"prenom\":\"Sami\",\"email\":\"incorrect\"}"
    })
    void validationClient(String json) throws Exception {
        mvc.perform(post("/api/clients").contentType("application/json").content(json)).andExpect(status().isBadRequest());
    }

    @Test void emailDupliqueRetourneConflit() throws Exception {
        String json = "{\"nom\":\"Ali\",\"prenom\":\"Sami\",\"email\":\"sami@example.com\"}";
        mvc.perform(post("/api/clients").contentType("application/json").content(json)).andExpect(status().isCreated());
        mvc.perform(post("/api/clients").contentType("application/json").content(json)).andExpect(status().isConflict());
    }

    @Test void reservationsAplatiesEtFiltrees() throws Exception {
        for (String url : new String[]{"/api/reservations", "/api/reservations/client/" + clientId,
                "/api/jpql/clients/" + clientId + "/reservations"}) {
            mvc.perform(get(url)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].idReservation").value(reservationId))
                    .andExpect(jsonPath("$[0].nomClient").value("Ben Ali"))
                    .andExpect(jsonPath("$[0].marque").value("Toyota"))
                    .andExpect(jsonPath("$[0].statut").value("CONFIRMEE"))
                    .andExpect(jsonPath("$[0].client").doesNotExist())
                    .andExpect(jsonPath("$[0].vehicule").doesNotExist());
        }
    }

    @Test void transfertEmployeEtEquipementParHttp() throws Exception {
        mvc.perform(put("/api/employes/" + employeId + "/agence/" + autreAgenceId)).andExpect(status().isConflict());
        mvc.perform(delete("/api/employes/" + employeId + "/agence")).andExpect(status().isOk())
                .andExpect(jsonPath("$.idAgence").doesNotExist());
        mvc.perform(put("/api/employes/" + employeId + "/agence/" + autreAgenceId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.idAgence").value(autreAgenceId));
        mvc.perform(put("/api/vehicules/" + vehiculeId + "/agence/" + autreAgenceId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.idAgence").value(autreAgenceId));
        mvc.perform(put("/api/vehicules/" + vehiculeId + "/equipements/" + equipementId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.equipementIds[0]").value(equipementId));
        mvc.perform(delete("/api/vehicules/" + vehiculeId + "/equipements/" + equipementId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.equipementIds").isEmpty());
    }

    @Test void erreurs404EtParametresInvalides() throws Exception {
        mvc.perform(get("/api/clients/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/reservations/client/999999")).andExpect(status().isNotFound());
        mvc.perform(put("/api/vehicules/" + vehiculeId + "/equipements/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/recherches/vehicules/categorie?categorie=INCONNU")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/recherches/reservations/debut-apres?date=pas-une-date")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/recherches/maintenances/fin-entre?debut=2026-06-15&fin=2026-06-01")).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "/vehicules/marque?marque=Toyota", "/vehicules/categorie?categorie=BERLINE",
        "/vehicules/disponibles", "/agences/ville?ville=Tunis",
        "/vehicules/marque-contient?texte=oy", "/vehicules/modele-commence?texte=Cor",
        "/agences/nom-termine?texte=tre", "/vehicules/tarif-superieur",
        "/vehicules/tarif-inferieur", "/vehicules/tarif-minimum",
        "/vehicules/marque-disponible?marque=Toyota", "/vehicules/suv-ou-berline",
        "/vehicules/marque-tarif-inferieur?marque=Toyota",
        "/reservations/debut-apres?date=2026-06-01", "/reservations/fin-avant?date=2026-06-30",
        "/maintenances/fin-entre?debut=2026-06-01&fin=2026-06-30",
        "/vehicules/disponibles-tarif-croissant", "/vehicules/tarif-decroissant"
    })
    void dixHuitRoutesKeywordsAccessibles(String url) throws Exception {
        mvc.perform(get("/api/recherches" + url)).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
    }

    @Test void routesJpqlEtCompteurs() throws Exception {
        mvc.perform(get("/api/jpql/agences/" + agenceId + "/vehicules")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idVehicule").value(vehiculeId));
        mvc.perform(get("/api/jpql/statistiques/vehicules-par-agence")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value(1)).andExpect(jsonPath("$[1].nombre").value(0));
        mvc.perform(get("/api/jpql/statistiques/reservations-par-client")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(clientId)).andExpect(jsonPath("$[0].nombre").value(1));
    }
}
