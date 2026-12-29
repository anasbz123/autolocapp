package tn.esprit.autoloc.web.mapper;
import org.mapstruct.*;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ClientMapper {
    @Mapping(target = "idClient", ignore = true)
    @Mapping(target = "numPermis", ignore = true)
    @Mapping(target = "dateInscription", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    Client toEntity(ClientRequestDto request);
    ClientResponseDto toResponse(Client client);
}
