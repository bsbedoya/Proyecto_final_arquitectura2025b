package com.corhuila.pulidorojo.Services_service.domain.models;

import java.io.Serializable;

import jakarta.persistence.*;

@Entity
@Table(name = "services")
public class Servicios implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(name = "name_service", length = 200, nullable = false)
    private String name;

    @Column(name = "descripcion", length = 500)
    private String descripcion;

    @Column(name = "precio_service", nullable = false)
    private Double precioService;

    @Column(name = "estado_service", nullable = false)
    private boolean estadoService;

    @Column(name = "url_img", length = 500)
    private String urlImg;

    public Double getPrecioService() {
        return precioService;
    }

    public void setPrecioService(Double precioService) {
        this.precioService = precioService;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public boolean isEstadoService() {
        return estadoService;
    }

    public void setEstadoService(boolean estadoService) {
        this.estadoService = estadoService;
    }

    public String getUrlImg() {
        return urlImg;
    }

    public void setUrlImg(String urlImg) {
        this.urlImg = urlImg;
    }
}