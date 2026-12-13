package com.sicavi.modelo;

public class EquivalenciaColumna {
    private int id;
    private String campoDestino;
    private String aliasNormalizado;
    private String aliasOriginal;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCampoDestino() { return campoDestino; }
    public void setCampoDestino(String campoDestino) { this.campoDestino = campoDestino; }
    public String getAliasNormalizado() { return aliasNormalizado; }
    public void setAliasNormalizado(String aliasNormalizado) { this.aliasNormalizado = aliasNormalizado; }
    public String getAliasOriginal() { return aliasOriginal; }
    public void setAliasOriginal(String aliasOriginal) { this.aliasOriginal = aliasOriginal; }
}