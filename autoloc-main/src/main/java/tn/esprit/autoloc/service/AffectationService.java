package tn.esprit.autoloc.service;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.web.dto.*;
import tn.esprit.autoloc.web.mapper.CatalogueMapper;

// Le mapping est effectué avant la fermeture de la transaction (collections LAZY).
@Service
@Transactional
@RequiredArgsConstructor
public class AffectationService {
    private final RHservice rh;
    private final CatalogueMapper mapper;
    public EmployeResponseDto desaffecterEmploye(Long id) { return mapper.employe(rh.desaffecterEmploye(id)); }
    public EmployeResponseDto affecterEmploye(Long id, Long agence) { return mapper.employe(rh.affecterEmploye(id, agence)); }
    public VehiculeResponseDto affecterVehicule(Long id, Long agence) { return mapper.vehicule(rh.affecterVehicule(id, agence)); }
    public VehiculeResponseDto affecterEquipement(Long id, Long equipement) { return mapper.vehicule(rh.affecterEquipement(id, equipement)); }
    public VehiculeResponseDto desaffecterEquipement(Long id, Long equipement) { return mapper.vehicule(rh.desaffecterEquipement(id, equipement)); }
}
