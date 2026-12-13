package com.sicavi.modelo;

import java.util.ArrayList;
import java.util.List;

public class CatalogoCurso {
    private int id;
    private String claveCurso;
    private String nombreCurso;
    private String claveGrupoMoodle;
    private int ordenColumna = 1;
    private boolean obligatorioNi;
    private boolean obligatorioIb;
    private boolean obligatorioOpd;
    private boolean activo = true;
    private List<ReglaCategoriaCurso> reglasCategoria = new ArrayList<>();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getClaveCurso() { return claveCurso; }
    public void setClaveCurso(String claveCurso) { this.claveCurso = claveCurso; }
    public String getNombreCurso() { return nombreCurso; }
    public void setNombreCurso(String nombreCurso) { this.nombreCurso = nombreCurso; }
    public String getClaveGrupoMoodle() { return claveGrupoMoodle; }
    public void setClaveGrupoMoodle(String claveGrupoMoodle) { this.claveGrupoMoodle = claveGrupoMoodle; }
    public int getOrdenColumna() { return ordenColumna; }
    public void setOrdenColumna(int ordenColumna) { this.ordenColumna = ordenColumna; }
    public boolean isObligatorioNi() { return obligatorioNi; }
    public void setObligatorioNi(boolean obligatorioNi) { this.obligatorioNi = obligatorioNi; }
    public boolean isObligatorioIb() { return obligatorioIb; }
    public void setObligatorioIb(boolean obligatorioIb) { this.obligatorioIb = obligatorioIb; }
    public boolean isObligatorioOpd() { return obligatorioOpd; }
    public void setObligatorioOpd(boolean obligatorioOpd) { this.obligatorioOpd = obligatorioOpd; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public List<ReglaCategoriaCurso> getReglasCategoria() { return reglasCategoria; }
    public void setReglasCategoria(List<ReglaCategoriaCurso> reglasCategoria) { this.reglasCategoria = reglasCategoria; }
}
