package com.corhuila.pulidorojo.Reservations_service.infraestructure.repositories;

import org.springframework.data.repository.CrudRepository;
import java.util.List;
import com.corhuila.pulidorojo.Reservations_service.domain.models.Reservas;

public interface IReservasRepository extends CrudRepository<Reservas, Long> {

    List<Reservas> findByEstado(String estado);

}
