package com.sicavi.modelo;

import java.time.LocalDateTime;

public class BitacoraImportacion {
    private long id;
    private long loteId;
    private Long solicitudId;
    private String archivo;
    private String hoja;
    private Integer filaExcel;
    private String tipoAlerta;
    private String detalle;
    private boolean resuelto;
    private LocalDateTime fechaRegistro;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getLoteId() { return loteId; }
    public void setLoteId(long loteId) { this.loteId = loteId; }
    public Long getSolicitudId() { return solicitudId; }
    public void setSolicitudId(Long solicitudId) { this.solicitudId = solicitudId; }
    public String getArchivo() { return archivo; }
    public void setArchivo(String archivo) { this.archivo = archivo; }
    public String getHoja() { return hoja; }
    public void setHoja(String hoja) { this.hoja = hoja; }
    public Integer getFilaExcel() { return filaExcel; }
    public void setFilaExcel(Integer filaExcel) { this.filaExcel = filaExcel; }
    public String getTipoAlerta() { return tipoAlerta; }
    public void setTipoAlerta(String tipoAlerta) { this.tipoAlerta = tipoAlerta; }
    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
    public boolean isResuelto() { return resuelto; }
    public void setResuelto(boolean resuelto) { this.resuelto = resuelto; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}