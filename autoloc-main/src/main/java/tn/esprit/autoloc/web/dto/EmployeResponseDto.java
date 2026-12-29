package tn.esprit.autoloc.web.dto;
import tn.esprit.autoloc.domain.Enum.Role;
public record EmployeResponseDto(Long idEmploye, String nom, String prenom, Role role, Long idAgence) {}
