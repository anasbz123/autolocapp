package tn.esprit.autoloc.web.controller;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.RechercheService;
import tn.esprit.autoloc.web.dto.*;
import tn.esprit.autoloc.domain.Enum.CategorieVehicule;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/recherches")
@RequiredArgsConstructor
public class RechercheController {
    private final RechercheService service;
    @GetMapping("/vehicules/marque")
    public List<VehiculeResponseDto> marque(@RequestParam String marque) { return service.parMarque(marque); }
    @GetMapping("/vehicules/categorie")
    public List<VehiculeResponseDto> categorie(@RequestParam CategorieVehicule categorie) { return service.parCategorie(categorie); }
    @GetMapping("/vehicules/disponibles")
    public List<VehiculeResponseDto> disponibles() { return service.disponibles(); }
    @GetMapping("/agences/ville")
    public List<AgenceResponseDto> ville(@RequestParam String ville) { return service.parVille(ville); }
    @GetMapping("/vehicules/marque-contient")
    public List<VehiculeResponseDto> contient(@RequestParam String texte) { return service.marqueContient(texte); }
    @GetMapping("/vehicules/modele-commence")
    public List<VehiculeResponseDto> commence(@RequestParam String texte) { return service.modeleCommence(texte); }
    @GetMapping("/agences/nom-termine")
    public List<AgenceResponseDto> termine(@RequestParam String texte) { return service.nomAgenceTermine(texte); }
    @GetMapping("/vehicules/tarif-superieur")
    public List<VehiculeResponseDto> superieur(@RequestParam(defaultValue = "100") BigDecimal tarif) { return service.tarifSuperieur(tarif); }
    @GetMapping("/vehicules/tarif-inferieur")
    public List<VehiculeResponseDto> inferieur(@RequestParam(defaultValue = "50") BigDecimal tarif) { return service.tarifInferieur(tarif); }
    @GetMapping("/vehicules/tarif-minimum")
    public List<VehiculeResponseDto> minimum(@RequestParam(defaultValue = "80") BigDecimal tarif) { return service.tarifMinimum(tarif); }
    @GetMapping("/vehicules/marque-disponible")
    public List<VehiculeResponseDto> marqueDisponible(@RequestParam String marque) { return service.marqueDisponible(marque); }
    @GetMapping("/vehicules/suv-ou-berline")
    public List<VehiculeResponseDto> categories() { return service.suvOuBerline(); }
    @GetMapping("/vehicules/marque-tarif-inferieur")
    public List<VehiculeResponseDto> marqueTarif(@RequestParam String marque, @RequestParam(defaultValue = "100") BigDecimal tarif) { return service.marqueTarifInferieur(marque, tarif); }
    @GetMapping("/reservations/debut-apres")
    public List<ReservationResponseDto> apres(@RequestParam LocalDate date) { return service.debutApres(date); }
    @GetMapping("/reservations/fin-avant")
    public List<ReservationResponseDto> avant(@RequestParam LocalDate date) { return service.finAvant(date); }
    @GetMapping("/maintenances/fin-entre")
    public List<MaintenanceResponseDto> entre(@RequestParam LocalDate debut, @RequestParam LocalDate fin) { return service.maintenanceEntre(debut, fin); }
    @GetMapping("/vehicules/disponibles-tarif-croissant")
    public List<VehiculeResponseDto> croissant() { return service.disponiblesTarifCroissant(); }
    @GetMapping("/vehicules/tarif-decroissant")
    public List<VehiculeResponseDto> decroissant() { return service.tarifDecroissant(); }
}
