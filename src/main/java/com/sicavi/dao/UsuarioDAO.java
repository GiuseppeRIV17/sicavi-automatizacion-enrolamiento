package com.sicavi.dao;

import com.sicavi.conexion.Conexion;
import com.sicavi.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {

    public Usuario validarLogin(String login, String password) {
        Usuario usuario = null;
        String sql = "SELECT * FROM Usuario WHERE Login = ? AND Password = ? AND Activo = 1";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, login);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    usuario = new Usuario();
                    usuario.setUsuarioId(rs.getInt("UsuarioId"));
                    usuario.setRolId(rs.getInt("RolId"));
                    
                    int depId = rs.getInt("DependenciaId");
                    if (!rs.wasNull()) {
                        usuario.setDependenciaId(depId);
                    }
                    
                    usuario.setLogin(rs.getString("Login"));
                    usuario.setNombreMostrar(rs.getString("NombreMostrar"));
                    usuario.setCorreo(rs.getString("Correo"));
                    usuario.setActivo(rs.getInt("Activo"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en UsuarioDAO al validar login: " + e.getMessage());
        }
        return usuario;
    }
}