package tn.esprit.autoloc.web.mapper;
import org.mapstruct.*;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ReservationResponseDto;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ReservationMapper {
    @Mapping(target = "statut", source = "statutReservation")
    @Mapping(target = "nomClient", source = "client.nom")
    @Mapping(target = "prenomClient", source = "client.prenom")
    @Mapping(target = "marque", source = "vehicule.marque")
    @Mapping(target = "modele", source = "vehicule.modele")
    @Mapping(target = "immatriculation", source = "vehicule.immatriculation")
    ReservationResponseDto toResponse(Reservation reservation);
    List<ReservationResponseDto> toResponses(List<Reservation> reservations);
}
