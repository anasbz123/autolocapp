package tn.esprit.autoloc.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.esprit.autoloc.domain.Enum.ModePaiement;
import java.math.BigDecimal;
import java.time.LocalDate;

//idPaiement, montant, datePaiement, modePaiement (enum ModePaiement :
//CARTE, ESPECES, VIREMENT)
@Entity
@Getter@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "Paiment")
public class Paiement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPaiement;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montant;
    @Column(nullable = false)
    private LocalDate datePaiement;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ModePaiement modePaiement;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_contrat",nullable = false)
    private Contrat contrat;

}
