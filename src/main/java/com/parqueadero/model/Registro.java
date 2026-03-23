package com.parqueadero.model;

import java.util.Date;

public class Registro {
    private int id;
    private int vehiculoId;
    private int celdaId;
    private Date fechaEntrada;
    private Date fechaSalida;
    private double valorPagado;
    private String estado;

    public Registro() {}

    public Registro(int id, int vehiculoId, int celdaId, Date fechaEntrada,
                    Date fechaSalida, double valorPagado, String estado) {
        this.id = id;
        this.vehiculoId = vehiculoId;
        this.celdaId = celdaId;
        this.fechaEntrada = fechaEntrada;
        this.fechaSalida = fechaSalida;
        this.valorPagado = valorPagado;
        this.estado = estado;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(int vehiculoId) { this.vehiculoId = vehiculoId; }
    public int getCeldaId() { return celdaId; }
    public void setCeldaId(int celdaId) { this.celdaId = celdaId; }
    public Date getFechaEntrada() { return fechaEntrada; }
    public void setFechaEntrada(Date fechaEntrada) { this.fechaEntrada = fechaEntrada; }
    public Date getFechaSalida() { return fechaSalida; }
    public void setFechaSalida(Date fechaSalida) { this.fechaSalida = fechaSalida; }
    public double getValorPagado() { return valorPagado; }
    public void setValorPagado(double valorPagado) { this.valorPagado = valorPagado; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}