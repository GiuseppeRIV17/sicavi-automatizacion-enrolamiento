package com.sicavi.modelo;

public class Usuario {
    private int usuarioId;
    private int rolId;
    private Integer dependenciaId; // Integer para permitir nulos (ej. si es Admin)
    private String login;
    private String password;
    private String nombreMostrar;
    private String correo;
    private int activo;

    // Constructor vacío
    public Usuario() {}

    // Getters y Setters
    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }

    public int getRolId() { return rolId; }
    public void setRolId(int rolId) { this.rolId = rolId; }

    public Integer getDependenciaId() { return dependenciaId; }
    public void setDependenciaId(Integer dependenciaId) { this.dependenciaId = dependenciaId; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getNombreMostrar() { return nombreMostrar; }
    public void setNombreMostrar(String nombreMostrar) { this.nombreMostrar = nombreMostrar; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public int getActivo() { return activo; }
    public void setActivo(int activo) { this.activo = activo; }
}