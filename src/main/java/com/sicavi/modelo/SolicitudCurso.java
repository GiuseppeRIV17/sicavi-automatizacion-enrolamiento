package com.sicavi.modelo;

public class SolicitudCurso {
    private long id;
    private long solicitudId;
    private int cursoId;
    private String origen = "SOLICITADO"; // SOLICITADO, OBLIGATORIO_PROGRAMA, AUTORIZADO_MANUAL
    private CatalogoCurso curso;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getSolicitudId() { return solicitudId; }
    public void setSolicitudId(long solicitudId) { this.solicitudId = solicitudId; }
    public int getCursoId() { return cursoId; }
    public void setCursoId(int cursoId) { this.cursoId = cursoId; }
    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }
    public CatalogoCurso getCurso() { return curso; }
    public void setCurso(CatalogoCurso curso) { this.curso = curso; }
}
