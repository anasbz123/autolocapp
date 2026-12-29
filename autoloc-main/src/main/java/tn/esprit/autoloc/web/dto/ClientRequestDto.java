package tn.esprit.autoloc.web.dto;
import jakarta.validation.constraints.*;

public record ClientRequestDto(
        @NotBlank @Size(max = 50) String nom,
        @NotBlank @Size(max = 50) String prenom,
        @Email @Size(max = 50) String email,
        @Size(max = 50) String telephone) {}
