package tn.esprit.autoloc.web.controller;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.ClientService;
import tn.esprit.autoloc.web.dto.*;
import java.net.URI;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {
    private final ClientService service;
    @PostMapping
    public ResponseEntity<ClientResponseDto> ajouter(@Valid @RequestBody ClientRequestDto request) {
        var client = service.ajouter(request);
        return ResponseEntity.created(URI.create("/api/clients/" + client.idClient())).body(client);
    }
    @GetMapping("/{id}")
    public ClientResponseDto consulter(@PathVariable Long id) { return service.consulter(id); }
}
