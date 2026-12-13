package com.sicavi.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PadronUsuarioSicavi {
    private long id;
    private String tipoPrograma; // "NI" o "IB"
    private String usuarioSicavi;
    private String passwordSicavi;
    private String nombre;
    private String apellido;
    private String correoActual;
    private String correoLimpio;
    private String ooad;
    private String categoria;
    private String curpActual;
    private String curpLimpia;
    private String sexo;
    private int subindiceActual = 1;
    private String ultimoCurso;
    private LocalDate fechaUltimoEnrolamiento;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getTipoPrograma() { return tipoPrograma; }
    public void setTipoPrograma(String tipoPrograma) { this.tipoPrograma = tipoPrograma; }
    public String getUsuarioSicavi() { return usuarioSicavi; }
    public void setUsuarioSicavi(String usuarioSicavi) { this.usuarioSicavi = usuarioSicavi; }
    public String getPasswordSicavi() { return passwordSicavi; }
    public void setPasswordSicavi(String passwordSicavi) { this.passwordSicavi = passwordSicavi; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public String getCorreoActual() { return correoActual; }
    public void setCorreoActual(String correoActual) { this.correoActual = correoActual; }
    public String getCorreoLimpio() { return correoLimpio; }
    public void setCorreoLimpio(String correoLimpio) { this.correoLimpio = correoLimpio; }
    public String getOoad() { return ooad; }
    public void setOoad(String ooad) { this.ooad = ooad; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getCurpActual() { return curpActual; }
    public void setCurpActual(String curpActual) { this.curpActual = curpActual; }
    public String getCurpLimpia() { return curpLimpia; }
    public void setCurpLimpia(String curpLimpia) { this.curpLimpia = curpLimpia; }
    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }
    public int getSubindiceActual() { return subindiceActual; }
    public void setSubindiceActual(int subindiceActual) { this.subindiceActual = subindiceActual; }
    public String getUltimoCurso() { return ultimoCurso; }
    public void setUltimoCurso(String ultimoCurso) { this.ultimoCurso = ultimoCurso; }
    public LocalDate getFechaUltimoEnrolamiento() { return fechaUltimoEnrolamiento; }
    public void setFechaUltimoEnrolamiento(LocalDate fechaUltimoEnrolamiento) { this.fechaUltimoEnrolamiento = fechaUltimoEnrolamiento; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
}
