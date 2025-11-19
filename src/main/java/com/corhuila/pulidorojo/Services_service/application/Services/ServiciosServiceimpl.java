package com.corhuila.pulidorojo.Services_service.application.Services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.corhuila.pulidorojo.Services_service.domain.models.Duracion;
import com.corhuila.pulidorojo.Services_service.domain.models.Servicios;
import com.corhuila.pulidorojo.Services_service.infraestructure.repositories.IDuracionRepository;
import com.corhuila.pulidorojo.Services_service.infraestructure.repositories.IserviciosRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServiciosServiceimpl implements IServiciosService {

    @Autowired
    private IserviciosRepository repository;

    @Autowired
    IDuracionRepository duracionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Servicios> findAll() {
        return (List<Servicios>) repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Servicios> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    @Transactional
    public Servicios save(Servicios servicio) {
        return repository.save(servicio);
    }

    @Override
    @Transactional
    public void update(Servicios servicio, Long id) {
        Optional<Servicios> servicioActual = repository.findById(id);
        if (servicioActual.isPresent()) {
            Servicios ser = servicioActual.get();
            ser.setName(servicio.getName());
            ser.setDescripcion(servicio.getDescripcion());
            ser.setPrecioService(servicio.getPrecioService());
            ser.setEstadoService(servicio.isEstadoService());
            ser.setUrlImg(servicio.getUrlImg());
            repository.save(ser);
        } else {
            System.out.println("No se encontró el servicio con ID: " + id);
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Optional<Duracion> duracion = duracionRepository.findByReservasId(id);
        duracion.ifPresent(duracionRepository::delete);
        repository.deleteById(id);
    }
}
