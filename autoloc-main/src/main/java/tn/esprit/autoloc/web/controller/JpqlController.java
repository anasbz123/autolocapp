package tn.esprit.autoloc.web.controller;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.JpqlService;
import tn.esprit.autoloc.web.dto.*;
import java.util.List;

@RestController
@RequestMapping("/api/jpql")
@RequiredArgsConstructor
public class JpqlController {
    private final JpqlService service;
    @GetMapping("/agences/{id}/vehicules")
    public List<VehiculeResponseDto> vehicules(@PathVariable Long id) { return service.vehiculesParAgence(id); }
    @GetMapping("/clients/{id}/reservations")
    public List<ReservationResponseDto> reservations(@PathVariable Long id) { return service.reservationsParClient(id); }
    @GetMapping("/statistiques/vehicules-par-agence")
    public List<CompteurDto> vehiculesParAgence() { return service.vehiculesParAgence(); }
    @GetMapping("/statistiques/reservations-par-client")
    public List<CompteurDto> reservationsParClient() { return service.reservationsParClient(); }
}
