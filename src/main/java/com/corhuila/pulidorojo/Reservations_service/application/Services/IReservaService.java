package com.corhuila.pulidorojo.Reservations_service.application.Services;

import java.util.List;
import java.util.Optional;

import com.corhuila.pulidorojo.Reservations_service.domain.models.Reservas;


public interface IReservaService {

    public List<Reservas> findAll();

    public Optional<Reservas> findById(Long id);

    public Reservas save(Reservas reserva);

    public void update(Reservas reserva, Long id);

    public void delete(Long id);

    List<Reservas> findByEstado(String estado);

    void actualizarEstadoReserva(Long reservaId, String nuevoEstado);

}
