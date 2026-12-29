package tn.esprit.autoloc;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.domain.Enum.*;
import java.math.BigDecimal;
import java.time.LocalDate;

final class TestFixtures {
    static Agence agence(String nom) {
        var a = new Agence();
        a.setNom(nom); a.setVille("Tunis"); a.setAdresse("Rue " + nom); a.setTelephone(nom);
        return a;
    }
    static Vehicule vehicule(String immat, String marque, String modele, CategorieVehicule categorie,
                              String tarif, StatutVehicule statut, Agence agence) {
        var v = new Vehicule();
        v.setImmatriculation(immat); v.setMarque(marque); v.setModele(modele); v.setCategorie(categorie);
        v.setTarifJournalier(new BigDecimal(tarif)); v.setStatut(statut); v.setAgence(agence);
        return v;
    }
    static Client client(String nom) {
        var c = new Client();
        c.setNom(nom); c.setPrenom("Amine"); c.setDateInscription(LocalDate.of(2026, 1, 1));
        return c;
    }
    static Reservation reservation(Client client, Vehicule vehicule) {
        var r = new Reservation();
        r.setClient(client); r.setVehicule(vehicule);
        r.setDateDebut(LocalDate.of(2026, 6, 10)); r.setDateFin(LocalDate.of(2026, 6, 15));
        r.setStatutReservation(StatutReservation.CONFIRMEE);
        return r;
    }
}
