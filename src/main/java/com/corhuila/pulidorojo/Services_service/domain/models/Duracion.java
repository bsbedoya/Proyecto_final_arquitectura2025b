package com.corhuila.pulidorojo.Services_service.domain.models;

import java.io.Serializable;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.corhuila.pulidorojo.Reservations_service.domain.models.Reservas;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "duraciones")
public class Duracion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "reserva_id", referencedColumnName = "id")
    private Reservas reservas;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "inicio_servicio")
    private LocalDateTime inicioServicio;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "fin_servicio")
    private LocalDateTime finServicio;

    @Column(name = "duracion_real_segundos")
    private Long duracionRealSegundos;

    @Column(name = "devolucion")
    private Double devolucion;

    @Column(name = "tiempo_excedido")
    private long tiempoExcedido;

    @Column(name = "estado")
    private String estado;

    public long getTiempoExcedido() {
        return tiempoExcedido;
    }

    public void setTiempoExcedido(long tiempoExcedido) {
        this.tiempoExcedido = tiempoExcedido;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Reservas getReservas() {
        return reservas;
    }

    public void setReservas(Reservas reservas) {
        this.reservas = reservas;
    }

    public LocalDateTime getInicioServicio() {
        return inicioServicio;
    }

    public void setInicioServicio(LocalDateTime inicioServicio) {
        this.inicioServicio = inicioServicio;
    }

    public LocalDateTime getFinServicio() {
        return finServicio;
    }

    public void setFinServicio(LocalDateTime finServicio) {
        this.finServicio = finServicio;
    }

    public Long getDuracionRealSegundos() {
        return duracionRealSegundos;
    }

    public void setDuracionRealSegundos(Long duracionRealSegundos) {
        this.duracionRealSegundos = duracionRealSegundos;
    }

    public Double getDevolucion() {
        return devolucion;
    }

    public void setDevolucion(Double devolucion) {
        this.devolucion = devolucion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

}
