package com.corhuila.pulidorojo.Reservations_service.infraestructure.schedulers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.corhuila.pulidorojo.Services_service.domain.models.Constantes;
import com.corhuila.pulidorojo.Services_service.domain.models.Duracion;
import com.corhuila.pulidorojo.Reservations_service.infraestructure.repositories.IReservasRepository;
import com.corhuila.pulidorojo.Services_service.infraestructure.repositories.IDuracionRepository;
import com.corhuila.pulidorojo.Services_service.application.Services.IDuracionService;

@Component
public class ServicioAutomaticoSchedulers {

    @Autowired
    private IDuracionService duracionService;

    @Autowired
    private IReservasRepository reservasRepository;

    @Autowired
    private IDuracionRepository duracionRepository;

    private static final int TIEMPO_MAXIMO_MINUTOS = Constantes.TIEMPO_MAXIMO_MINUTOS;

    @Scheduled(fixedRate = 1000) // Ejecutar cada segundo
    public void verificarReservas() {
        LocalDateTime ahora = LocalDateTime.now();
        String horaActual = ahora.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        System.out.println("[SCHEDULER] Verificando reservas a las: " + horaActual);

        reservasRepository.findAll().forEach(reserva -> {
            LocalDate fechaReserva = reserva.getFecha();
            LocalTime horaReserva = reserva.getHora();
            if (fechaReserva == null || horaReserva == null) {
                // Si la fecha o la hora es null, omitir esta reserva
                return;
            }
            LocalDateTime inicioTeorico = LocalDateTime.of(fechaReserva, horaReserva);

            Duracion duracion = duracionService.findByReservaId(reserva.getId()).orElse(null);
            boolean yaIniciado = duracion != null;
            boolean yaFinalizado = duracion != null && duracion.getFinServicio() != null;

            // Usar hora real de inicio si existe
            LocalDateTime inicioReal = (duracion != null && duracion.getInicioServicio() != null)
                    ? duracion.getInicioServicio()
                    : inicioTeorico;
            LocalDateTime finReal = inicioReal.plusMinutes(TIEMPO_MAXIMO_MINUTOS);

            // Establecer estado como "Reservado" si aún no ha iniciado
            if (!yaIniciado && ahora.isBefore(inicioTeorico)) {
                if (!"Reservado".equals(reserva.getEstado())) {
                    System.out
                            .println("[SCHEDULER] Cambiando estado a 'Reservado' para reserva ID: " + reserva.getId());
                    reserva.actualizarEstado("Reservado");
                    reservasRepository.save(reserva);

                    // Actualizar el estado en la entidad Duracion
                    Duracion nuevaDuracion = new Duracion();
                    nuevaDuracion.setReservas(reserva);
                    nuevaDuracion.setEstado("Reservado");
                    duracionRepository.save(nuevaDuracion);
                }
            }

            // Establecer estado como "Lavandose" si ya ha iniciado pero no ha finalizado
            if (yaIniciado && !yaFinalizado && ahora.isAfter(inicioReal) && ahora.isBefore(finReal)) {
                if (!"Lavandose".equals(reserva.getEstado())) {
                    System.out
                            .println("[SCHEDULER] Cambiando estado a 'Lavandose' para reserva ID: " + reserva.getId());
                    reserva.actualizarEstado("Lavandose");

                    reservasRepository.save(reserva);
                    if (duracion != null) {
                        duracion.setEstado("Lavandose");
                        duracionRepository.save(duracion);
                    }
                }
            }

            // Iniciar el servicio solo cuando la fecha y hora actuales coincidan o hayan
            // pasado
            if (!yaIniciado && !ahora.isBefore(inicioTeorico)) {
                duracionService.iniciarServicio(reserva.getId());
                System.out.println("[SCHEDULER] Servicio INICIADO automáticamente para reserva ID: " + reserva.getId());
            }

            // Finalizar el servicio automáticamente solo si se ha superado el tiempo máximo
            // (usando hora real)
            if (yaIniciado && !yaFinalizado && ahora.isAfter(finReal)) {
                duracionService.finalizarServicio(reserva.getId(), false); // Finalización automática
            }
        });
    }
}
