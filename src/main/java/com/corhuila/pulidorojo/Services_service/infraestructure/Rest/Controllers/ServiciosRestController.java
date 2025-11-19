package com.corhuila.pulidorojo.Services_service.infraestructure.Rest.Controllers;

import com.corhuila.pulidorojo.Services_service.domain.models.Servicios;
import com.corhuila.pulidorojo.Services_service.application.Services.IServiciosService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200") // Para el frontend Angular
public class ServiciosRestController {

    @Autowired
    private IServiciosService serviciosService;

    // Obtener todos los servicios
    @GetMapping("/servicios")
    public List<Servicios> listarTodos() {
        return serviciosService.findAll();
    }

    // Obtener un servicio por su ID
    @GetMapping("/servicios/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        Optional<Servicios> servicio = serviciosService.findById(id);
        if (servicio.isPresent()) {
            return ResponseEntity.ok(servicio.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Servicio no encontrado");
        }
    }

    // Crear un nuevo servicio
    @PostMapping("/servicios")
    public ResponseEntity<?> crear(@RequestBody Servicios servicio) {
        try {
            servicio.setId(null); // aseguramos que sea nuevo
            Servicios nuevo = serviciosService.save(servicio);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al registrar el servicio: " + e.getMessage());
        }
    }

    // Actualizar un servicio existente
    @PutMapping("/servicios/{id}")
    public ResponseEntity<?> actualizar(@RequestBody Servicios servicio, @PathVariable Long id) {
        Optional<Servicios> existente = serviciosService.findById(id);
        if (!existente.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Servicio no encontrado");
        }

        Servicios actualizado = existente.get();
        actualizado.setName(servicio.getName());
        actualizado.setDescripcion(servicio.getDescripcion());
        actualizado.setPrecioService(servicio.getPrecioService());
        actualizado.setEstadoService(servicio.isEstadoService());
        actualizado.setUrlImg(servicio.getUrlImg());

        serviciosService.save(actualizado);
        return ResponseEntity.ok(actualizado);
    }

    // Eliminar un servicio
    @DeleteMapping("/servicios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        serviciosService.delete(id);
    }
}