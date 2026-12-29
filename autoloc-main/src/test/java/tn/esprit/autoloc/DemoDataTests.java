package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import tn.esprit.autoloc.config.DemoData;
import tn.esprit.autoloc.repository.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:demo;MODE=MySQL;DB_CLOSE_DELAY=-1")
@ActiveProfiles("demo")
class DemoDataTests {
    @Autowired DemoData demo;
    @Autowired AgenceRepository agences;
    @Autowired VehiculeRepository vehicules;
    @Autowired ReservationRepository reservations;
    @Autowired EmployeRepository employes;
    @Autowired EquipementRepository equipements;

    @Test void initialisationEtRedemarrageSansDoublons() {
        assertThat(agences.count()).isEqualTo(2);
        assertThat(vehicules.count()).isEqualTo(4);
        assertThat(reservations.count()).isEqualTo(1);
        assertThat(employes.count()).isEqualTo(1);
        assertThat(equipements.count()).isEqualTo(1);
        demo.run();
        assertThat(agences.count()).isEqualTo(2);
        assertThat(vehicules.count()).isEqualTo(4);
    }
}
