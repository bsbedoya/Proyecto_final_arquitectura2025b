package com.corhuila.pulidorojo.Vehicle_service.application.services;

import java.util.List;

import com.corhuila.pulidorojo.Vehicle_service.domain.models.Vehiculo;
public interface IVehiculoService {

    public List<Vehiculo> findAll();

    public Vehiculo findById(Long id);

    public Vehiculo save(Vehiculo vehiculo);

    public void delete(Long id);

}
