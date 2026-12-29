package tn.esprit.autoloc.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Client")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor


//idClient, nom, prenom, email, telephone, numPermis, dateInscription
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idClient;
    @Column(nullable = false, length = 50)
    private String nom;
    @Column(nullable = false, length = 50)
    private String prenom;
    @Column(unique = true, length = 50)
    private String email;
    @Column(length = 50)
    private String telephone;
    // Le permis est renseigné ultérieurement, avant une location.
    @Column(unique = true, length = 50)
    private String numPermis;
    @Column(nullable = false)
    private LocalDate dateInscription;
    @OneToMany(mappedBy = "client",cascade = CascadeType.PERSIST,fetch = FetchType.LAZY)
    private List<Reservation> reservations = new ArrayList<>();

}
