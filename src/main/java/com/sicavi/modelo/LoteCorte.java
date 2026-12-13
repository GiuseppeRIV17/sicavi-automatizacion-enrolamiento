package com.sicavi.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class LoteCorte {
    private long id;
    private String codigoLote;
    private LocalDate fechaCorte;
    private LocalDate periodoInicioAplicado;
    private String passwordAplicada;
    private String estatus = "ABIERTO"; // ABIERTO, CONSOLIDADO, CANCELADO
    private int totalRegistros;
    private String creadoPor;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaConsolidacion;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getCodigoLote() { return codigoLote; }
    public void setCodigoLote(String codigoLote) { this.codigoLote = codigoLote; }
    public LocalDate getFechaCorte() { return fechaCorte; }
    public void setFechaCorte(LocalDate fechaCorte) { this.fechaCorte = fechaCorte; }
    public LocalDate getPeriodoInicioAplicado() { return periodoInicioAplicado; }
    public void setPeriodoInicioAplicado(LocalDate periodoInicioAplicado) { this.periodoInicioAplicado = periodoInicioAplicado; }
    public String getPasswordAplicada() { return passwordAplicada; }
    public void setPasswordAplicada(String passwordAplicada) { this.passwordAplicada = passwordAplicada; }
    public String getEstatus() { return estatus; }
    public void setEstatus(String estatus) { this.estatus = estatus; }
    public int getTotalRegistros() { return totalRegistros; }
    public void setTotalRegistros(int totalRegistros) { this.totalRegistros = totalRegistros; }
    public String getCreadoPor() { return creadoPor; }
    public void setCreadoPor(String creadoPor) { this.creadoPor = creadoPor; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public LocalDateTime getFechaConsolidacion() { return fechaConsolidacion; }
    public void setFechaConsolidacion(LocalDateTime fechaConsolidacion) { this.fechaConsolidacion = fechaConsolidacion; }
}