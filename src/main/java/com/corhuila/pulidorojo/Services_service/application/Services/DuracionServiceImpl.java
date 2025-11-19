package com.corhuila.pulidorojo.Services_service.application.Services;

import java.time.LocalDateTime;
import java.util.Optional;
import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.corhuila.pulidorojo.Services_service.application.Services.IDuracionService;
import com.corhuila.pulidorojo.Services_service.domain.models.Constantes;
import com.corhuila.pulidorojo.Services_service.domain.models.Duracion;
import com.corhuila.pulidorojo.Reservations_service.domain.models.Reservas;
import com.corhuila.pulidorojo.Services_service.infraestructure.repositories.IDuracionRepository;
import com.corhuila.pulidorojo.Reservations_service.infraestructure.repositories.IReservasRepository;

@Service
public class DuracionServiceImpl implements IDuracionService {

    @Autowired
    private IReservasRepository reservasRepository;

    @Autowired
    private IDuracionRepository duracionRepository;

    private static final int TIEMPO_MAXIMO_MINUTOS = Constantes.TIEMPO_MAXIMO_MINUTOS; // Tiempo teórico de servicio
    private static final int BLOQUE_MINUTOS = 1; // Cada cuánto se cuenta un bloque de descuento
    private static final double DESCUENTO_POR_BLOQUE = 0.10; // 10% por bloque

    @Override
    public Duracion iniciarServicio(Long reservaId) {
        Reservas reserva = reservasRepository.findById(reservaId)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

        Duracion duracion = duracionRepository.findByReservasId(reservaId)
                .orElse(new Duracion());

        duracion.setReservas(reserva);
        LocalDateTime now = LocalDateTime.now();
        duracion.setInicioServicio(now);
        // Solo actualizar la hora y fecha de la reserva si la hora era null
        if (reserva.getHora() == null) {
            reserva.setHora(now.toLocalTime());
            reserva.setFecha(now.toLocalDate());
            reservasRepository.save(reserva);
        }

        // Si la reserva está en estado "Reservado" y no se ha iniciado automáticamente
        if ("Reservado".equals(reserva.getEstado())) {
            // Cambiar estado de la reserva y de la duración a "Lavandose"
            reserva.actualizarEstado("Lavandose");
            reservasRepository.save(reserva);
            duracion.setEstado("Lavandose");
        }

        // Mensaje en el scheduler cuando se inicia manualmente
        System.out.println("[SCHEDULER] Servicio INICIADO manualmente para reserva ID: " + reservaId);

        return duracionRepository.save(duracion);
    }

    @Override
    public Duracion finalizarServicio(Long reservaId, boolean esManual) {
        Reservas reserva = reservasRepository.findById(reservaId)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

        Duracion duracion = duracionRepository.findByReservasId(reservaId)
                .orElseThrow(() -> new RuntimeException("Duración no iniciada"));

        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime finServicioAutomatico = duracion.getFinServicio(); // Obtener el valor actual de finServicio

        if (!esManual) {
            finServicioAutomatico = ahora; // Guardar el tiempo de finalización automática
            duracion.setFinServicio(ahora);
        }

        // Establecer finServicio en ambos casos (manual o automático)
        if (esManual) {
            duracion.setFinServicio(ahora); // Asegurar que finServicio se actualice correctamente en la finalización
                                            // manual
        } else if (duracion.getFinServicio() == null) {
            duracion.setFinServicio(ahora); // Establecer finServicio si no está definido en la finalización automática
        }

        // Asegurarse de que el cálculo de tiempo excedido use el valor de
        // finServicioAutomatico
        if (esManual && finServicioAutomatico != null) {
            long tiempoExcedidoSegundos = Duration.between(finServicioAutomatico, ahora).getSeconds();
            duracion.setTiempoExcedido(tiempoExcedidoSegundos);
        } else {
            duracion.setTiempoExcedido(0); // Reiniciar si no aplica
        }

        if (duracion.getInicioServicio() != null) {
            long duracionSegundos = Duration.between(duracion.getInicioServicio(), ahora).getSeconds();
            duracion.setDuracionRealSegundos(duracionSegundos);
        }

        // Calcular el tiempo límite teórico a partir de la hora agendada de inicio
        LocalDateTime horaInicioTeorico = LocalDateTime.of(reserva.getFecha(), reserva.getHora());
        LocalDateTime limite = horaInicioTeorico.plusMinutes(TIEMPO_MAXIMO_MINUTOS);

        if (ahora.isAfter(limite)) {
            long minutosExcedidos = Duration.between(limite, ahora).toMinutes();
            long bloquesExcedidos = minutosExcedidos / BLOQUE_MINUTOS;

            long bloquesDescuento = Math.min(bloquesExcedidos, 10); // Máximo 10 bloques
            double porcentajeDescuento = DESCUENTO_POR_BLOQUE * bloquesDescuento;

            duracion.setDevolucion(reserva.getPrecio() * porcentajeDescuento);
        } else {
            duracion.setDevolucion(0.0);
        }

        // Cambiar el estado de la reserva a "Completado" solo si se finaliza
        // manualmente
        if (esManual) {
            reserva.actualizarEstado("Completado");
            reservasRepository.save(reserva);

            // Actualizar el estado en la entidad Duracion
            duracion.setEstado("Completado");
        }

        Duracion duracionFinalizada = duracionRepository.save(duracion);

        if (esManual) {
            System.out.println("[MANUAL] Servicio FINALIZADO manualmente para reserva ID: " + reservaId);
        } else {
            System.out.println("[SCHEDULER] Servicio FINALIZADO automáticamente para reserva ID: " + reservaId);
        }

        return duracionFinalizada;
    }

    @Override
    public Duracion finalizarServicio(Long reservaId) {
        return finalizarServicio(reservaId, true); // Por defecto, se asume que es manual
    }

    @Override
    public Optional<Duracion> findByReservaId(Long reservaId) {
        return duracionRepository.findByReservasId(reservaId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Duracion> findAllDuraciones() {
        return duracionRepository.findAll();
    }
}
