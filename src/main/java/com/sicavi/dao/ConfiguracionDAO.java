package com.sicavi.dao;

import com.sicavi.conexion.Conexion;
import com.sicavi.modelo.CatalogoCurso;
import com.sicavi.modelo.ConfiguracionCorte;
import com.sicavi.modelo.ReglaCategoriaCurso;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ConfiguracionDAO {

    public ConfiguracionCorte obtenerConfiguracionActiva() throws SQLException {
        String sql = "SELECT * FROM configuracion_corte WHERE id = 1";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                ConfiguracionCorte cfg = new ConfiguracionCorte();
                cfg.setId(rs.getInt("id"));
                if (rs.getDate("periodo_inicio") != null) {
                    cfg.setPeriodoInicio(rs.getDate("periodo_inicio").toLocalDate());
                }
                if (rs.getDate("periodo_fin") != null) {
                    cfg.setPeriodoFin(rs.getDate("periodo_fin").toLocalDate());
                }
                cfg.setPasswordPeriodo(rs.getString("password_periodo"));
                cfg.setPrefijoReinscripcion(rs.getString("prefijo_reinscripcion"));
                cfg.setPrefijoCurpNi(rs.getString("prefijo_curp_ni"));
                cfg.setPrefijoCurpIb(rs.getString("prefijo_curp_ib"));
                cfg.setPrefijoIdIb(rs.getString("prefijo_id_ib"));
                cfg.setAnchoIdIb(rs.getInt("ancho_id_ib"));
                cfg.setConsecutivoInicialNi(rs.getLong("consecutivo_inicial_ni"));
                cfg.setActualizadoPor(rs.getString("actualizado_por"));
                return cfg;
            }
        }
        throw new SQLException("No se encontró la fila id=1 en configuracion_corte.");
    }

    public List<CatalogoCurso> obtenerCursosActivos() throws SQLException {
        Map<Integer, CatalogoCurso> mapaCursos = new LinkedHashMap<>();
        String sqlCursos = "SELECT * FROM catalogo_cursos WHERE activo = 1 ORDER BY orden_columna ASC, id ASC";
        String sqlReglas = "SELECT * FROM reglas_categoria_curso";

        try (Connection con = Conexion.getConexion()) {
            try (PreparedStatement ps = con.prepareStatement(sqlCursos);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CatalogoCurso c = new CatalogoCurso();
                    c.setId(rs.getInt("id"));
                    c.setClaveCurso(rs.getString("clave_curso"));
                    c.setNombreCurso(rs.getString("nombre_curso"));
                    c.setClaveGrupoMoodle(rs.getString("clave_grupo_moodle"));
                    c.setOrdenColumna(rs.getInt("orden_columna"));
                    c.setObligatorioNi(rs.getBoolean("obligatorio_ni"));
                    c.setObligatorioIb(rs.getBoolean("obligatorio_ib"));
                    c.setObligatorioOpd(rs.getBoolean("obligatorio_opd"));
                    c.setActivo(rs.getBoolean("activo"));
                    mapaCursos.put(c.getId(), c);
                }
            }

            try (PreparedStatement ps = con.prepareStatement(sqlReglas);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int cursoId = rs.getInt("curso_id");
                    CatalogoCurso curso = mapaCursos.get(cursoId);
                    if (curso != null) {
                        ReglaCategoriaCurso regla = new ReglaCategoriaCurso();
                        regla.setId(rs.getInt("id"));
                        regla.setCursoId(cursoId);
                        regla.setPrefijoCategoria(rs.getString("prefijo_categoria"));
                        curso.getReglasCategoria().add(regla);
                    }
                }
            }
        }
        return new ArrayList<>(mapaCursos.values());
    }

    public Map<String, String> obtenerMapaEquivalencias() throws SQLException {
        Map<String, String> equivalencias = new HashMap<>();
        String sql = "SELECT alias_normalizado, campo_destino FROM equivalencias_columnas";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                equivalencias.put(rs.getString("alias_normalizado"), rs.getString("campo_destino"));
            }
        }
        return equivalencias;
    }

    public Set<String> obtenerDominiosValidos() throws SQLException {
        Set<String> dominios = new HashSet<>();
        String sql = "SELECT dominio FROM dominios_validos";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                dominios.add(rs.getString("dominio").toLowerCase().trim());
            }
        }
        return dominios;
    }
}
