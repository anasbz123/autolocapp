package tn.esprit.autoloc.web.controller;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.ReservationService;
import tn.esprit.autoloc.web.dto.ReservationResponseDto;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {
    private final ReservationService service;
    @GetMapping
    public List<ReservationResponseDto> consulterToutes() { return service.consulterToutes(); }
    @GetMapping("/client/{idClient}")
    public List<ReservationResponseDto> consulterParClient(@PathVariable Long idClient) { return service.consulterParClient(idClient); }
}
