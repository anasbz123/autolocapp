package tn.esprit.autoloc.web.dto;
import java.math.BigDecimal;
import java.util.Set;
import tn.esprit.autoloc.domain.Enum.*;
public record VehiculeResponseDto(Long idVehicule, String immatriculation, String marque,
        String modele, CategorieVehicule categorie, BigDecimal tarifJournalier,
        StatutVehicule statut, Long idAgence, Set<Long> equipementIds) {}
