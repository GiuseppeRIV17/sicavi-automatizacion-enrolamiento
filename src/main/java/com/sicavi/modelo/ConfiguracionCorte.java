package com.sicavi.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ConfiguracionCorte {
    private int id = 1;
    private LocalDate periodoInicio;
    private LocalDate periodoFin;
    private String passwordPeriodo;
    private String prefijoReinscripcion = "R";
    private String prefijoCurpNi = "NI";
    private String prefijoCurpIb = "IB";
    private String prefijoIdIb = "0622_";
    private int anchoIdIb = 6;
    private long consecutivoInicialNi = 80000000001L;
    private String actualizadoPor;
    private LocalDateTime fechaActualizacion;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public LocalDate getPeriodoInicio() { return periodoInicio; }
    public void setPeriodoInicio(LocalDate periodoInicio) { this.periodoInicio = periodoInicio; }
    public LocalDate getPeriodoFin() { return periodoFin; }
    public void setPeriodoFin(LocalDate periodoFin) { this.periodoFin = periodoFin; }
    public String getPasswordPeriodo() { return passwordPeriodo; }
    public void setPasswordPeriodo(String passwordPeriodo) { this.passwordPeriodo = passwordPeriodo; }
    public String getPrefijoReinscripcion() { return prefijoReinscripcion; }
    public void setPrefijoReinscripcion(String prefijoReinscripcion) { this.prefijoReinscripcion = prefijoReinscripcion; }
    public String getPrefijoCurpNi() { return prefijoCurpNi; }
    public void setPrefijoCurpNi(String prefijoCurpNi) { this.prefijoCurpNi = prefijoCurpNi; }
    public String getPrefijoCurpIb() { return prefijoCurpIb; }
    public void setPrefijoCurpIb(String prefijoCurpIb) { this.prefijoCurpIb = prefijoCurpIb; }
    public String getPrefijoIdIb() { return prefijoIdIb; }
    public void setPrefijoIdIb(String prefijoIdIb) { this.prefijoIdIb = prefijoIdIb; }
    public int getAnchoIdIb() { return anchoIdIb; }
    public void setAnchoIdIb(int anchoIdIb) { this.anchoIdIb = anchoIdIb; }
    public long getConsecutivoInicialNi() { return consecutivoInicialNi; }
    public void setConsecutivoInicialNi(long consecutivoInicialNi) { this.consecutivoInicialNi = consecutivoInicialNi; }
    public String getActualizadoPor() { return actualizadoPor; }
    public void setActualizadoPor(String actualizadoPor) { this.actualizadoPor = actualizadoPor; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
}

