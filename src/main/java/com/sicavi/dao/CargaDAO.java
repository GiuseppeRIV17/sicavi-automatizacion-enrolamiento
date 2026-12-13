package com.sicavi.dao;

import com.sicavi.conexion.Conexion;
import com.sicavi.modelo.Carga;
import com.sicavi.modelo.Dependencia;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CargaDAO {

    // Para que la OOAD vea solo lo suyo
    public List<Carga> obtenerHistorialOOAD(int usuarioId) {
        List<Carga> lista = new ArrayList<>();
        String sql = "SELECT * FROM Carga WHERE UsuarioId = ? ORDER BY SubidaEn DESC";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Carga c = new Carga();
                    c.setCargaId(rs.getInt("CargaId"));
                    c.setTipo(rs.getString("Tipo"));
                    c.setNombreOriginal(rs.getString("NombreOriginal"));
                    c.setFechaCiclo(rs.getString("FechaCiclo"));
                    c.setSubidaEn(rs.getString("SubidaEn"));
                    c.setEstado(rs.getString("Estado"));
                    c.setRutaArchivo(rs.getString("RutaArchivo"));
                    lista.add(c);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return lista;
    }

    // Para que el Admin vea todo el historial global
    public List<Carga> obtenerHistorialGlobal() {
        List<Carga> lista = new ArrayList<>();
        String sql = "SELECT c.*, d.Nombre as NombreDependencia FROM Carga c INNER JOIN Dependencia d ON c.DependenciaId = d.DependenciaId ORDER BY c.SubidaEn DESC";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Carga c = new Carga();
                c.setCargaId(rs.getInt("CargaId"));
                c.setNombreDependencia(rs.getString("NombreDependencia"));
                c.setTipo(rs.getString("Tipo"));
                c.setNombreOriginal(rs.getString("NombreOriginal"));
                c.setFechaCiclo(rs.getString("FechaCiclo"));
                c.setSubidaEn(rs.getString("SubidaEn"));
                c.setEstado(rs.getString("Estado"));
                c.setRutaArchivo(rs.getString("RutaArchivo"));
                lista.add(c);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return lista;
    }

    // NUEVO: Filtrar historial por una OOAD específica
    public List<Carga> obtenerHistorialPorDependencia(int dependenciaId) {
        List<Carga> lista = new ArrayList<>();
        String sql = "SELECT c.*, d.Nombre as NombreDependencia FROM Carga c INNER JOIN Dependencia d ON c.DependenciaId = d.DependenciaId WHERE c.DependenciaId = ? ORDER BY c.SubidaEn DESC";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, dependenciaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Carga c = new Carga();
                    c.setCargaId(rs.getInt("CargaId"));
                    c.setNombreDependencia(rs.getString("NombreDependencia"));
                    c.setTipo(rs.getString("Tipo"));
                    c.setNombreOriginal(rs.getString("NombreOriginal"));
                    c.setFechaCiclo(rs.getString("FechaCiclo"));
                    c.setSubidaEn(rs.getString("SubidaEn"));
                    c.setEstado(rs.getString("Estado"));
                    c.setRutaArchivo(rs.getString("RutaArchivo"));
                    lista.add(c);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return lista;
    }

    // NUEVO: Obtener catálogo ordenado de OOADs para el menú lateral
    public List<Dependencia> obtenerTodasOOADs() {
        List<Dependencia> lista = new ArrayList<>();
        String sql = "SELECT DependenciaId, Tipo, Nombre FROM Dependencia WHERE Tipo = 'OOAD' ORDER BY Nombre ASC";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Dependencia d = new Dependencia();
                d.setDependenciaId(rs.getInt("DependenciaId"));
                d.setTipo(rs.getString("Tipo"));
                d.setNombre(rs.getString("Nombre"));
                lista.add(d);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return lista;
    }
}