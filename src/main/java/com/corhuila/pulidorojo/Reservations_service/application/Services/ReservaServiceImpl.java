package com.corhuila.pulidorojo.Reservations_service.application.Services;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corhuila.pulidorojo.Reservations_service.domain.models.Reservas;
import com.corhuila.pulidorojo.Services_service.domain.models.Servicios;
import com.corhuila.pulidorojo.Reservations_service.infraestructure.repositories.IReservasRepository;
import com.corhuila.pulidorojo.Services_service.infraestructure.repositories.IserviciosRepository;
import com.corhuila.pulidorojo.Vehicle_service.infraestructure.repositories.IVehiculoRepository;
import com.corhuila.pulidorojo.Vehicle_service.domain.models.Vehiculo;

@Service
public class ReservaServiceImpl implements IReservaService {

    @Autowired
    private IReservasRepository repository;

    @Autowired
    private IserviciosRepository serviciosRepository;

    @Autowired
    private IVehiculoRepository vehiculoRepository;

    // Precios fijos de vehículos
    public static final Map<String, Integer> PRECIOS_VEHICULO = Map.of(
            "Carro", 15000,
            "Moto", 8000,
            "Camioneta", 20000);

    @Override
    @Transactional(readOnly = true)
    public List<Reservas> findAll() {
        return (List<Reservas>) repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Reservas> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    @Transactional
    public Reservas save(Reservas reserva) {
        // Obtener el precio del vehículo
        Integer precioVehiculo = PRECIOS_VEHICULO.get(reserva.getTipo_vehiculo());

        // Buscar el servicio por nombre
        List<Servicios> servicios = serviciosRepository.findByName(reserva.getTipo_servicio());

        if (!servicios.isEmpty()) {
            Servicios servicio = servicios.get(0); // Toma el primer servicio

            // Si el servicio está activo, sumar el precio del vehículo y el servicio
            if (servicio.isEstadoService()) {
                Double precioFinal = precioVehiculo + servicio.getPrecioService();
                reserva.setPrecio(precioFinal);

                // Asignar la fecha proporcionada (si está disponible)
                if (reserva.getFecha() == null) {
                    reserva.setFecha(LocalDate.now()); // Si no se proporcionó fecha, usar la actual
                }
                // Si la hora es null, se deja como null (no se asigna hora actual)

                // Asociar el vehículo a la reserva
                if (reserva.getVehiculo() != null && reserva.getVehiculo().getId() != null) {
                    Vehiculo vehiculo = vehiculoRepository.findById(reserva.getVehiculo().getId())
                            .orElseThrow(() -> new RuntimeException("Vehículo no encontrado"));
                    reserva.setVehiculo(vehiculo);
                }

                // Guardar la reserva con el precio, tiempos y vehículo asignados
                return repository.save(reserva);
            } else {
                throw new RuntimeException("El servicio no está disponible.");
            }
        } else {
            throw new RuntimeException("Servicio no encontrado.");
        }
    }

    @Override
    @Transactional
    public void update(Reservas reserva, Long id) {
        Optional<Reservas> reservaActual = repository.findById(id);
        if (reservaActual.isPresent()) {
            Reservas res = reservaActual.get();
            res.setTipo_vehiculo(reserva.getTipo_vehiculo());
            res.setTipo_servicio(reserva.getTipo_servicio());
            res.setPrecio(reserva.getPrecio());
            res.setHora(reserva.getHora()); // Asignar la hora de la reserva
            res.setFecha(reserva.getFecha()); // Asignar la fecha de la reserva
            repository.save(res);
        } else {
            System.out.println("Reserva no encontrada");
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public List<Reservas> findByEstado(String estado) {
        return repository.findByEstado(estado);
    }

    @Override
    public void actualizarEstadoReserva(Long reservaId, String nuevoEstado) {
        Optional<Reservas> reservaOpt = repository.findById(reservaId);
        if (reservaOpt.isPresent()) {
            Reservas reserva = reservaOpt.get();
            reserva.actualizarEstado(nuevoEstado);
            repository.save(reserva);
        } else {
            throw new RuntimeException("Reserva no encontrada");
        }
    }
}
