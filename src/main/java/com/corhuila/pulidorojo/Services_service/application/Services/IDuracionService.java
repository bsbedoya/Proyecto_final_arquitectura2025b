package com.corhuila.pulidorojo.Services_service.application.Services;

import java.util.Optional;
import java.util.List;

import com.corhuila.pulidorojo.Services_service.domain.models.Duracion;

public interface IDuracionService {

    public Duracion iniciarServicio(Long reservaId);

    public Duracion finalizarServicio(Long reservaId);

    public Duracion finalizarServicio(Long reservaId, boolean esManual);

    public Optional<Duracion> findByReservaId(Long reservaId);

    public List<Duracion> findAllDuraciones();
}
