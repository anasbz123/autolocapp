package tn.esprit.autoloc.web.controller;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.AffectationService;
import tn.esprit.autoloc.web.dto.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AffectationController {
    private final AffectationService service;
    @DeleteMapping("/employes/{id}/agence")
    public EmployeResponseDto desaffecterEmploye(@PathVariable Long id) { return service.desaffecterEmploye(id); }
    @PutMapping("/employes/{id}/agence/{idAgence}")
    public EmployeResponseDto affecterEmploye(@PathVariable Long id, @PathVariable Long idAgence) { return service.affecterEmploye(id, idAgence); }
    @PutMapping("/vehicules/{id}/agence/{idAgence}")
    public VehiculeResponseDto affecterVehicule(@PathVariable Long id, @PathVariable Long idAgence) { return service.affecterVehicule(id, idAgence); }
    @PutMapping("/vehicules/{id}/equipements/{idEquipement}")
    public VehiculeResponseDto affecterEquipement(@PathVariable Long id, @PathVariable Long idEquipement) { return service.affecterEquipement(id, idEquipement); }
    @DeleteMapping("/vehicules/{id}/equipements/{idEquipement}")
    public VehiculeResponseDto desaffecterEquipement(@PathVariable Long id, @PathVariable Long idEquipement) { return service.desaffecterEquipement(id, idEquipement); }
}
