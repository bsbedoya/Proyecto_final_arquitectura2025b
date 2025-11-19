package com.corhuila.pulidorojo.Services_service.infraestructure.repositories;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.corhuila.pulidorojo.Services_service.domain.models.Servicios;

public interface IserviciosRepository extends CrudRepository<Servicios, Long> {

    List<Servicios> findByName(String name);
}
