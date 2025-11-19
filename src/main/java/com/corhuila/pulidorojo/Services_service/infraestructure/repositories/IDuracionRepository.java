package com.corhuila.pulidorojo.Services_service.infraestructure.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.corhuila.pulidorojo.Services_service.domain.models.Duracion;

public interface IDuracionRepository extends JpaRepository<Duracion, Long> {

    Optional<Duracion> findByReservasId(Long reservaId);

}
