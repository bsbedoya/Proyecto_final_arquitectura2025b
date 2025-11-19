package com.corhuila.pulidorojo.Vehicle_service.infraestructure.repositories;

import org.springframework.data.repository.CrudRepository;

import com.corhuila.pulidorojo.Vehicle_service.domain.models.Vehiculo;

public interface IVehiculoRepository extends CrudRepository<Vehiculo, Long> {
    // Aquí puedes agregar métodos personalizados si es necesario
    // Por ejemplo, para buscar vehículos por placa o marca
    // Optional<Vehiculo> findByPlaca(String placa);
    // List<Vehiculo> findByMarca(String marca);
    // List<Vehiculo> findByModelo(String modelo);
}
