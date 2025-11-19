package com.corhuila.pulidorojo.Services_service.infraestructure.Rest.Controllers;

import java.util.Optional;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.corhuila.pulidorojo.Services_service.domain.models.Duracion;
import com.corhuila.pulidorojo.Services_service.application.Services.IDuracionService;

@CrossOrigin(origins = { "http://localhost:4200" })
@RestController
@RequestMapping("/api/duracion")
public class DuracionRestController {

    @Autowired
    private IDuracionService duracionService;

    @PostMapping("/{reservaId}/iniciar")
    public ResponseEntity<Duracion> iniciar(@PathVariable Long reservaId) {
        return ResponseEntity.ok(duracionService.iniciarServicio(reservaId));
    }

    @PostMapping("/{reservaId}/finalizar")
    public ResponseEntity<Duracion> finalizar(@PathVariable Long reservaId) {
        return ResponseEntity.ok(duracionService.finalizarServicio(reservaId));
    }

    @GetMapping("/reserva/{reservaId}")
    public ResponseEntity<Duracion> getByReservaId(@PathVariable Long reservaId) {
        Optional<Duracion> duracion = duracionService.findByReservaId(reservaId);
        return duracion.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/reserva")
    public ResponseEntity<List<Duracion>> findAllDuraciones() {
        return ResponseEntity.ok(duracionService.findAllDuraciones());
    }
}
