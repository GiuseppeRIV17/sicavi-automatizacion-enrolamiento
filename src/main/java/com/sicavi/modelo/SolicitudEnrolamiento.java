package com.sicavi.modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SolicitudEnrolamiento {
    private long id;
    private long loteId;
    private Integer ooadRemitenteId;
    private String archivoOrigen;
    private Integer filaOrigen;
    private String estatusRegistro = "PENDIENTE"; // PENDIENTE, CON_ALERTAS, VALIDO, CONSOLIDADO
    private String tipoAsignacion = "PENDIENTE";  // PENDIENTE, NUEVO, YA_INSCRITO, REINSCRIPCION, DUPLICADO_LOTE, OPD_MANUAL
    private int subindiceAsignado = 1;
    private String observacionesSistema;
    private String observacionesUsuario;
    private String usuarioAsignado;
    private String passwordAsignada;
    private boolean asignadoManualmente;
    private String programa;
    private String tipoPrograma; // NI, IB, OPD
    private String nombre;
    private String apellido;
    private String correoLimpio;
    private String correoSicavi;
    private String ooad;
    private String categoria;
    private String curpLimpia;
    private String curpSicavi;
    private String sexo;
    private LocalDateTime fechaCreacion;
    private List<SolicitudCurso> cursos = new ArrayList<>();

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getLoteId() { return loteId; }
    public void setLoteId(long loteId) { this.loteId = loteId; }
    public Integer getOoadRemitenteId() { return ooadRemitenteId; }
    public void setOoadRemitenteId(Integer ooadRemitenteId) { this.ooadRemitenteId = ooadRemitenteId; }
    public String getArchivoOrigen() { return archivoOrigen; }
    public void setArchivoOrigen(String archivoOrigen) { this.archivoOrigen = archivoOrigen; }
    public Integer getFilaOrigen() { return filaOrigen; }
    public void setFilaOrigen(Integer filaOrigen) { this.filaOrigen = filaOrigen; }
    public String getEstatusRegistro() { return estatusRegistro; }
    public void setEstatusRegistro(String estatusRegistro) { this.estatusRegistro = estatusRegistro; }
    public String getTipoAsignacion() { return tipoAsignacion; }
    public void setTipoAsignacion(String tipoAsignacion) { this.tipoAsignacion = tipoAsignacion; }
    public int getSubindiceAsignado() { return subindiceAsignado; }
    public void setSubindiceAsignado(int subindiceAsignado) { this.subindiceAsignado = subindiceAsignado; }
    public String getObservacionesSistema() { return observacionesSistema; }
    public void setObservacionesSistema(String observacionesSistema) { this.observacionesSistema = observacionesSistema; }
    public String getObservacionesUsuario() { return observacionesUsuario; }
    public void setObservacionesUsuario(String observacionesUsuario) { this.observacionesUsuario = observacionesUsuario; }
    public String getUsuarioAsignado() { return usuarioAsignado; }
    public void setUsuarioAsignado(String usuarioAsignado) { this.usuarioAsignado = usuarioAsignado; }
    public String getPasswordAsignada() { return passwordAsignada; }
    public void setPasswordAsignada(String passwordAsignada) { this.passwordAsignada = passwordAsignada; }
    public boolean isAsignadoManualmente() { return asignadoManualmente; }
    public void setAsignadoManualmente(boolean asignadoManualmente) { this.asignadoManualmente = asignadoManualmente; }
    public String getPrograma() { return programa; }
    public void setPrograma(String programa) { this.programa = programa; }
    public String getTipoPrograma() { return tipoPrograma; }
    public void setTipoPrograma(String tipoPrograma) { this.tipoPrograma = tipoPrograma; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public String getCorreoLimpio() { return correoLimpio; }
    public void setCorreoLimpio(String correoLimpio) { this.correoLimpio = correoLimpio; }
    public String getCorreoSicavi() { return correoSicavi; }
    public void setCorreoSicavi(String correoSicavi) { this.correoSicavi = correoSicavi; }
    public String getOoad() { return ooad; }
    public void setOoad(String ooad) { this.ooad = ooad; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getCurpLimpia() { return curpLimpia; }
    public void setCurpLimpia(String curpLimpia) { this.curpLimpia = curpLimpia; }
    public String getCurpSicavi() { return curpSicavi; }
    public void setCurpSicavi(String curpSicavi) { this.curpSicavi = curpSicavi; }
    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public List<SolicitudCurso> getCursos() { return cursos; }
    public void setCursos(List<SolicitudCurso> cursos) { this.cursos = cursos; }
}