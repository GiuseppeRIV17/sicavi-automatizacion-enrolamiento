package com.sicavi.modelo;

public class Carga {
    private int cargaId;
    private String nombreDependencia; // Para saber qué OOAD lo subió
    private String tipo;
    private String nombreOriginal;
    private String fechaCiclo;
    private String subidaEn;
    private String estado;
    private String rutaArchivo;

    // Getters y Setters
    public int getCargaId() { return cargaId; }
    public void setCargaId(int cargaId) { this.cargaId = cargaId; }
    public String getNombreDependencia() { return nombreDependencia; }
    public void setNombreDependencia(String nombreDependencia) { this.nombreDependencia = nombreDependencia; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getNombreOriginal() { return nombreOriginal; }
    public void setNombreOriginal(String nombreOriginal) { this.nombreOriginal = nombreOriginal; }
    public String getFechaCiclo() { return fechaCiclo; }
    public void setFechaCiclo(String fechaCiclo) { this.fechaCiclo = fechaCiclo; }
    public String getSubidaEn() { return subidaEn; }
    public void setSubidaEn(String subidaEn) { this.subidaEn = subidaEn; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getRutaArchivo() { return rutaArchivo; }
    public void setRutaArchivo(String rutaArchivo) { this.rutaArchivo = rutaArchivo; }
}