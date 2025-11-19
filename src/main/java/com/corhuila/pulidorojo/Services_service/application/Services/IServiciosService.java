package com.corhuila.pulidorojo.Services_service.application.Services;

import java.util.List;
import java.util.Optional;

import com.corhuila.pulidorojo.Services_service.domain.models.Servicios;

public interface IServiciosService {

    public List<Servicios> findAll();

    public Optional<Servicios> findById(Long id);

    public Servicios save(Servicios services);

    public void update(Servicios service, Long id);

    public void delete(Long id);

}
